package me.sorihiko.dango.music

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import me.sorihiko.dango.DangoLogger
import me.sorihiko.dango.lyrics.Lyrics
import me.sorihiko.dango.lyrics.LyricsProvider
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * MusicPlayer2（Windows 上的桌面播放器）正在放的歌：读它开在本机的一个只读接口。
 *
 * 和 [SystemMedia] 的区别是这里直接拿到播放器自己的歌词文件（含翻译）和精确进度，
 * 不用拿歌名去音源搜索，所以轴对得准、离线也能用。
 *
 * 接口是 MusicPlayer2 里的 LyricBridge（只监听 127.0.0.1）：
 *   GET /now   当前歌曲、进度、LRC
 *   GET /cmd   播放控制（next / prev / toggle / seek）
 */
object MusicPlayer2Bridge {

    /** 这类歌曲的 nativeId 前缀；歌词模块看到就不去音源查，改问这个桥 */
    const val PREFIX = "mp2:"

    /** 设置里的开关；变了才启动 / 关掉轮询线程 */
    @Volatile var enabled = false
        set(v) {
            if (field == v) return
            field = v
            if (v) start() else stop()
        }

    /** 播放器接口的端口，要和播放器里的设置一致 */
    @Volatile var port = 18991
        set(v) {
            val p = if (v in 1024..65535) v else 18991
            if (field == p) return
            field = p
            restart()
        }

    /** 歌词偏移（ms）：正数 = 歌词往后挪，用来补传输和轮询的延迟 */
    @Volatile var offsetMs = 0L

    /** 正在放的歌（没有歌时为 null） */
    @Volatile var track: NeteaseTrack? = null
        private set
    @Volatile var playing = false
        private set

    // 进度：最近一次从播放器读到的位置 + 之后过了多久
    @Volatile private var basePos = 0L
    @Volatile private var baseAt = 0L
    @Volatile private var endMs = 0L

    // 歌词（播放器给的是 LRC 原文和翻译原文）
    @Volatile private var lrcText = ""
    @Volatile private var lrcTrans = ""

    val positionMs: Long
        get() {
            if (track == null) return 0L
            var p = basePos + (if (playing) System.currentTimeMillis() - baseAt else 0L) + offsetMs
            val end = durationMs
            if (end > 0) p = p.coerceAtMost(end)
            return p.coerceAtLeast(0L)
        }

    val durationMs: Long get() = endMs.takeIf { it > 0 } ?: track?.durationMs ?: 0L

    /** 这首歌的歌词；播放器没有歌词文件时返回 null */
    fun lyricsFor(track: NeteaseTrack): Lyrics? {
        val text = lrcText
        if (text.isBlank()) return null
        val lines = LyricsProvider.parseLrc(text)
        if (lines.isEmpty()) return null
        val trans = if (lrcTrans.isBlank()) emptyList() else LyricsProvider.parseLrc(lrcTrans)
        // 播放器把"同一时间的第二行"放进 translate：当成第二条字幕，不管 Translation 开关都显示
        return Lyrics(LyricsProvider.secondSubtitles(LyricsProvider.withTranslation(lines, trans)), "MusicPlayer2")
    }

    // ---------------------------------------------------------------- 控制

    fun next() = command("next")
    fun prev() = command("prev")
    fun togglePause() = command("toggle")

    fun seek(ms: Long) {
        val target = ms.coerceAtLeast(0L)
        //先生效再等播放器回话，免得拖完进度条歌词又跳回原来的位置
        if (track != null) {
            basePos = target
            baseAt = System.currentTimeMillis()
        }
        command("seek&ms=$target")
    }

    /**
     * 立刻问一次播放器（不等后台线程那一轮轮询）：菜单里点了"MusicPlayer2"的时候要知道它现在
     * 到底有没有在放歌。连不上通常立刻返回，不会卡住界面；返回 true = 读到了正在放的歌。
     */
    fun probe(): Boolean {
        if (!enabled) return false
        val body = try {
            httpGet("http://127.0.0.1:$port/now", 600)
        } catch (_: Exception) {
            null
        }
        if (body != null) {
            try {
                update(body)
            } catch (e: Exception) {
                DangoLogger.warn("MusicPlayer2: bad probe response: {}", e.toString())
            }
        }
        return track != null
    }

    private fun command(path: String) {
        if (!enabled) return
        val p = port
        Thread({
            try {
                httpGet("http://127.0.0.1:$p/cmd?c=$path", 400)
            } catch (_: Exception) {
            }
        }, "Dango-MP2-Cmd").apply { isDaemon = true }.start()
    }

    // ---------------------------------------------------------------- 后台轮询

    private val lock = Any()
    @Volatile private var running = false
    @Volatile private var generation = 0
    private var failures = 0

    private fun start() {
        synchronized(lock) {
            if (running) return
            running = true
            val gen = ++generation
            Thread({ loop(gen) }, "Dango-MP2").apply { isDaemon = true }.start()
        }
    }

    private fun stop() {
        synchronized(lock) {
            running = false
            ++generation
        }
        clear()
    }

    private fun restart() {
        if (!enabled) return
        synchronized(lock) {
            ++generation
            running = false
        }
        clear()
        start()
    }

    private fun loop(gen: Int) {
        failures = 0
        while (gen == generation && running) {
            val body = try {
                httpGet("http://127.0.0.1:$port/now", 600)
            } catch (_: Exception) {
                null
            }
            if (gen != generation) return
            if (body != null) {
                failures = 0
                try {
                    update(body)
                } catch (e: Exception) {
                    DangoLogger.warn("MusicPlayer2: bad response: {}", e.toString())
                }
            } else {
                failures++
                //播放器关了或者接口没开：过一会儿就把信息清掉，别一直显示最后一首
                if (failures >= 3 && track != null) clear()
            }
            try {
                Thread.sleep(if (failures > 2) 1000L else 250L)
            } catch (_: InterruptedException) {
                return
            }
        }
    }

    private fun update(body: String) {
        val o: JsonObject = try {
            JsonParser().parse(body).asJsonObject
        } catch (_: Exception) {
            return
        }
        val idle = o.get("idle")?.let { if (it.isJsonPrimitive) it.asBoolean else true } ?: true
        if (idle) {
            clear()
            return
        }

        val seq = num(o, "seq")
        val key = PREFIX + seq
        val title = str(o, "title").trim()
        if (title.isEmpty()) {
            clear()
            return
        }
        val artist = str(o, "artist").trim()
        val duration = num(o, "duration")
        val position = num(o, "position")
        val nowPlaying = o.get("playing")?.let { if (it.isJsonPrimitive) it.asBoolean else false } ?: false

        val known = track
        if (known == null || known.nativeId != key) {
            val artists = if (artist.isEmpty()) emptyList()
            else artist.split(Regex("\\s*[/,、&]\\s*|\\s+feat\\.?\\s+", RegexOption.IGNORE_CASE))
                .filter { it.isNotBlank() }
            track = NeteaseTrack(0L, title, artists, duration, "", MusicSource.NETEASE, key)
        } else if (known.durationMs != duration) {
            known.durationMs = duration
        }

        lrcText = str(o, "lrc")
        lrcTrans = str(o, "lrc_tr")
        endMs = duration
        basePos = position
        baseAt = System.currentTimeMillis()
        playing = nowPlaying
    }

    private fun clear() {
        track = null
        playing = false
        endMs = 0L
        basePos = 0L
        baseAt = 0L
        lrcText = ""
        lrcTrans = ""
    }

    // ---------------------------------------------------------------- HTTP

    private fun httpGet(url: String, timeout: Int): String? {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = timeout
            conn.readTimeout = timeout
            conn.requestMethod = "GET"
            conn.setRequestProperty("Accept", "application/json")
            val code = conn.responseCode
            if (code !in 200..299) return null
            return conn.inputStream.use { String(it.readBytes(), StandardCharsets.UTF_8) }
        } finally {
            try {
                conn.disconnect()
            } catch (_: Exception) {
            }
        }
    }

    private fun str(o: JsonObject, k: String): String {
        val e = o.get(k) ?: return ""
        return if (e.isJsonPrimitive) e.asString else ""
    }

    private fun num(o: JsonObject, k: String): Long {
        val e = o.get(k) ?: return 0L
        return try {
            if (e.isJsonPrimitive) e.asLong else 0L
        } catch (_: Exception) {
            0L
        }
    }

    /** 播放器是不是正开着接口（给界面提示用） */
    fun isConnected(): Boolean = track != null
}
