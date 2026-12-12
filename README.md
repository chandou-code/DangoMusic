> **这是个人修改版，不是官方 DangoMusic。**
> 基于 [Sorihiko/DangoMusic](https://github.com/Sorihiko/DangoMusic) 1.8.0 改的，只为一件事：**让游戏里的歌词跟着桌面播放器 MusicPlayer2 走**，这样听 ASMR 音声 / 本地专辑时，游戏里的 3D 歌词、驾驶舱歌词、HUD 也能同步滚字幕。
> 配套的播放器改版在 [MusicPlayer2-mp2bridge](https://github.com/chandou-code/MusicPlayer2-mp2bridge)。上游的问题跟这个分支无关，请报给上游。

<p align="center"><img src="docs/logo.png" alt="Dango Music" width="220"></p>

<h1 align="center">Dango Music</h1>

<p align="center"><em>A Minecraft mod that brings NetEase Cloud Music, QQ Music and Kugou into the game: music player, 3D in-world lyrics, cockpit lyrics, song card HUD, Dynamic Island and Listen Together.</em></p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Sorihiko/DangoMusic?style=for-the-badge&label=license&labelColor=555555&color=FF5C8A" alt="License"></a>
  <a href="https://github.com/Sorihiko/DangoMusic/stargazers"><img src="https://img.shields.io/github/stars/Sorihiko/DangoMusic?style=for-the-badge&label=stars&labelColor=555555&color=FF5C8A" alt="Stars"></a>
  <a href="https://github.com/Sorihiko/DangoMusic/releases"><img src="https://img.shields.io/github/v/release/Sorihiko/DangoMusic?style=for-the-badge&label=dango&labelColor=555555&color=FF5C8A" alt="Version"></a>
</p>

在 Minecraft 里听网易云音乐 / QQ 音乐 / 酷狗的 mod：播放器、漂浮在世界里的 3D 歌词、驾驶舱歌词、Song card、灵动岛，还能和朋友一起听歌。

> 这个分支另外接了一路：桌面上的 **MusicPlayer2** 也能当音源，歌词按播放器自己的时间轴走（见 [这个分支改了什么](#这个分支改了什么)）。

<p align="center"><img src="docs/screenshots/lyrics-3d.jpg" alt="3D 歌词" width="100%"></p>

| | | |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.jpg" alt="首页"> | <img src="docs/screenshots/playlist.jpg" alt="歌单"> | <img src="docs/screenshots/coverflow.jpg" alt="封面墙"> |

## 功能

- **播放器**（默认按 `M`，主菜单也能打开）：首页、推荐、排行榜、歌单、搜索，列表 / 封面墙两种视图；右键歌曲可以下一首播放、加到歌单、查看专辑

- **三个音源**：网易云 / QQ 音乐 / 酷狗，都在游戏内扫码登录（会员歌曲需要对应平台的会员）
- **第四个来源：MusicPlayer2**（这个分支新增）：桌面播放器在放什么，游戏里就显示什么；适合 ASMR、同人音声、本地无损这些在线音源里搜不到的东西
- **歌词**：逐字歌词，3D 歌词漂浮在世界里，带发光、抖动、文闪等效果；驾驶舱歌词贴在屏幕一侧
- **Song card / 灵动岛**：屏幕上显示正在播放，打开聊天栏可以直接拖到别的位置
- **歌手页 / 专辑页**：点歌手名看热门歌曲、专辑和简介，点专辑名看整张专辑
- **一起听歌**：分享房间码，所有人同步到同一首歌、同一秒；局域网 / 内网穿透联机时直接经房主的游戏同步，不用 Firebase、不用代理；不在同一个服务器、不是同一个 MC 版本也能经 Firebase 一起听
- 设置在播放器右上角的 ⚙ 里，按类别分开，可以绑定快捷键

## 这个分支改了什么

上游只认网易云 / QQ 音乐 / 酷狗三个在线音源，歌词靠歌名去在线音源里搜。问题出在搜不到的素材上：ASMR 音声、同人音声、广播剧、自己压的本地专辑，要么库里没有，要么搜出来的是另一首，轴对不上。

所以多接了一路本地播放器：**MusicPlayer2** 负责放歌和读它自己的 LRC，游戏负责显示和操作，两边共用同一个时间轴。播放器那边为了这个用法专门做了个仿 asmr.one 网页歌词查看器的歌词板，在自己窗口里也能看整段译文。

- **音源菜单多一项「MusicPlayer2」**：按 `M` 打开播放器，点右上角的音源按钮，三个在线音源下面多一条分隔线 +「MusicPlayer2」。左边绿点表示本机接口连通，右边小字是「已连接 / 未连接」。点一下就切回桌面播放器。
  （以前切不回去：内置播放器即使只是暂停，也算「正在播放」，一直占着那个位置，`external` 条件永远不成立。）
- **歌词直接用播放器给的那份**：`/now` 返回 LRC 原文和翻译，按播放器报的进度对齐，不拿歌名去在线音源搜。搜不到的、离线的、标题乱写的（ASMR 那种）都能对上轴。
- **同一时间的两条字幕一起显示**：ASMR 音声里两个人同时开口、或者 LRC 里一个时间标签下有两行的时候，播放器会把第二行塞进「翻译」字段。现在游戏里把它当**第二条字幕**：跟着这一句一起出来（字号 0.8 倍、同色），不受「Translation」开关影响 —— 和播放器的歌词板表现一致。
- **控制键转发**：界面上的上一首 / 下一首 / 播放暂停 / 拖进度条，都变成往播放器发的 `/cmd` 请求，不会出现两边状态各说各话。
- **3D 歌词、驾驶舱歌词、Song card、灵动岛**全部照常工作，只是数据来源换成了播放器。
- 播放器没开、或者没在放歌的时候，自动退回原来的系统媒体控件（SMTC）通道，不报错、不卡界面。

### 改了哪些文件

| 文件 | 改动 |
| --- | --- |
| `common/core/.../music/MusicPlayer2Bridge.kt` | 新增（282 行）。250ms 轮询 `127.0.0.1:18991/now`，播放中按时间外推位置；`/cmd` 转发上一首 / 下一首 / 播放暂停 / 跳转；另有 `probe()`，手动切换时立即探一次，不等下一轮轮询。 |
| `common/core/.../music/MusicPlayer.kt` | 外部播放优先走桥，拿不到再退回 SMTC；四个控制入口同样先看桥。 |
| `common/ui/.../musicui/TopBar.kt` | 音源菜单加分隔线和「MusicPlayer2」一项：连通指示点 + 状态文字，点击切回；选中态只在确实在显示播放器时高亮，不和在线音源混着显示。 |
| `common/core/.../music/MusicScreen.kt` | 新增 `switchToMusicPlayer2()`：成功提示「已切回 MusicPlayer2 播放」，失败提示「现在没在放歌，先在它那里播一首再试一次」。 |
| `common/ui/.../module/impls/music/NeteaseMusicModule.kt` | 新增 `followMusicPlayer2()`：直连开关没开就打开，`probe()` 读到歌才停掉内置播放器。 |
| `common/ui/.../module/impls/music/LyricsModule.kt` | `mp2:` 前缀的歌曲直接用桥里的 LRC，跳过在线搜索。 |
| `common/ui/.../musicui/NowPlaying.kt`、`TrackMenu.kt`、`SettingsPage.kt` | `mp2:` 歌曲的封面、右键菜单、设置项显示。 |
| `common/core/.../lyrics/LyricsProvider.kt` | `LyricLine` 加 `second`（同一时间的第二条字幕）；新增 `secondSubtitles()`：把播放器的 translate 挪到 second，顺手把没被合并的同时间行并成一句。 |
| `common/ui/.../music/SideLyrics.kt` | 驾驶舱歌词同样显示第二条字幕（Settings 加 `second`，行高和折行跟着变）。 |
| `common/core/.../lang/zh_cn.tsv` | 新增 5 条文案（英文按 key 反查，不用另加）。 |

一共 12 个文件，+484 / −37。分支上还有一笔 `chore(build)` 只留 26.2-fabric（这台机器连不上 NeoForge 仓库），纯本机构建用，想合上游时丢掉这一笔就行。

## 怎么用

1. 到配套播放器仓库下载改版 MusicPlayer2，或在它里面自己开歌词板（工具栏 → 歌词板）；
2. 播放器里正常放歌，随便什么格式、本地文件也行；
3. 游戏里按 `M`，点右上角音源按钮，选 **MusicPlayer2**；
4. 完事。之后在播放器里切歌，游戏里跟着变。

接口只监听 `127.0.0.1:18991`，两个程序都在同一台机器上就行，不需要联机、不需要账号。

更新内容见 [1.8.0 更新日志](docs/CHANGELOG-1.8.0.md)。

## 安装

在 [Releases](https://github.com/Sorihiko/DangoMusic/releases) 下载对应版本的 jar，放进 `.minecraft/mods`，进游戏按 `M`。

| Minecraft | Fabric（另需 [Fabric API](https://modrinth.com/mod/fabric-api)） | Forge / NeoForge |
|---|---|---|
| 1.8.9 | — | `+1.8.9.jar`（Forge 11.15.1.2318，或 Lunar 等客户端） |
| 1.20.1 | `+1.20.1-fabric.jar` | `+1.20.1-forge.jar`（Forge 47.x） |
| 1.21.1 | `+1.21.1-fabric.jar` | `+1.21.1-neoforge.jar` |
| 1.21.10 | `+1.21.10-fabric.jar` | `+1.21.10-neoforge.jar` |
| 1.21.11 | `+1.21.11-fabric.jar` | `+1.21.11-neoforge.jar` |
| 26.1 / 26.1.1 / 26.1.2 | `+26.1.2-fabric.jar` | `+26.1.2-neoforge.jar` |
| 26.2 | `+26.2-fabric.jar` | `+26.2-neoforge.jar` |
| 26.3 | `+26.3-fabric.jar` | `+26.3-neoforge.jar` |

26.2 / 26.3 选 Vulkan 时也能正常显示（3D 歌词会盖在手上）。配置存在 `.minecraft/config/dangomusic/`。登录信息单独存在用户目录里（Windows 是 `%APPDATA%\DangoMusic`，macOS 是 `~/Library/Application Support/DangoMusic`，Linux 是 `~/.local/share/dangomusic`），不会跟着整合包一起导出；同一台电脑上的整合包共用一份登录。

## 构建

需要 JDK 8、21、25，运行 `build-all.bat`，jar 收集到 `dist/`（JDK 不在默认位置时设置 `DANGO_JDK21` / `DANGO_JDK25`）。

<details>
<summary>启用一起听歌（Firebase）</summary>

1. 在 [Firebase 控制台](https://console.firebase.google.com/) 新建项目，开启 **匿名登录**，创建 **Realtime Database**
2. 把 `firebase.properties.example` 复制成 `common/core/src/main/resources/firebase.properties`，填上 `apiKey` 和 `databaseUrl`
3. 数据库规则（也在 [database.rules.json](database.rules.json)，限制了每个字段的类型和长度）：

```json
{
  "rules": {
    "rooms": {
      "$code": {
        ".read": "auth != null",
        ".write": "auth != null && (!data.exists() || data.child('host').val() === auth.uid || data.child('members').child(data.child('host').val()).child('lastSeen').val() < now - 600000)",
        ".validate": "$code.length <= 16 && newData.hasChildren(['host']) && (newData.child('host').val() === auth.uid || newData.child('host').val() === data.child('host').val())",
        "host": { ".validate": "newData.isString() && newData.val().length <= 128" },
        "hostName": { ".validate": "newData.isString() && newData.val().length <= 64" },
        "protocol": { ".validate": "newData.isNumber()" },
        "memberControl": { ".validate": "newData.isBoolean()" },
        "createdAt": { ".validate": "newData.isNumber()" },
        "members": {
          "$uid": {
            ".write": "auth != null && auth.uid === $uid && root.child('rooms').child($code).exists()",
            ".validate": "$uid.length <= 128 && newData.hasChildren(['lastSeen'])",
            "name": { ".validate": "newData.isString() && newData.val().length <= 64" },
            "failedTrack": { ".validate": "newData.isString() && newData.val().length <= 256" },
            "lastSeen": { ".validate": "newData.isNumber()" },
            "$other": { ".validate": false }
          }
        },
        "state": {
          "trackId": { ".validate": "newData.isNumber()" },
          "source": { ".validate": "newData.isString() && newData.val().length <= 16" },
          "nativeId": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "mediaId": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "albumId": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "name": { ".validate": "newData.isString() && newData.val().length <= 1024" },
          "artists": { ".validate": "newData.isString() && newData.val().length <= 2048" },
          "cover": { ".validate": "newData.isString() && newData.val().length <= 4096" },
          "duration": { ".validate": "newData.isNumber()" },
          "pos": { ".validate": "newData.isNumber()" },
          "playing": { ".validate": "newData.isBoolean()" },
          "at": { ".validate": "newData.isNumber()" },
          "$other": { ".validate": false }
        },
        "req": {
          ".write": "auth != null && data.parent().child('members').child(auth.uid).exists() && data.parent().child('memberControl').val() === true",
          "id": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "by": { ".validate": "newData.isString() && newData.val() === auth.uid" },
          "byName": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "op": { ".validate": "newData.isString() && newData.val().length <= 16" },
          "trackId": { ".validate": "newData.isNumber()" },
          "source": { ".validate": "newData.isString() && newData.val().length <= 16" },
          "nativeId": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "mediaId": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "albumId": { ".validate": "newData.isString() && newData.val().length <= 64" },
          "name": { ".validate": "newData.isString() && newData.val().length <= 1024" },
          "artists": { ".validate": "newData.isString() && newData.val().length <= 2048" },
          "cover": { ".validate": "newData.isString() && newData.val().length <= 4096" },
          "duration": { ".validate": "newData.isNumber()" },
          "pos": { ".validate": "newData.isNumber()" },
          "at": { ".validate": "newData.isNumber()" },
          "tracks": { ".validate": "newData.isString() && newData.val().length <= 600000" },
          "$other": { ".validate": false }
        },
        "$other": { ".validate": false }
      }
    },
    "clock": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid",
        ".validate": "newData.isNumber()"
      }
    }
  }
}
```

不配置也能构建：局域网 / 内网穿透联机时照样能经房主的游戏一起听，只是不在同一个服务器时没法一起听；只有连同一个 Firebase 项目的人才能经 Firebase 一起听。

不想用 Firebase、想自己架服务器的，可以看第三方的自建服务端 [dango-party-server](https://github.com/Tea-chabai/dango-party-server)（非官方维护）。
</details>

## 说明

使用各音乐平台的非官方接口，仅供个人学习交流，歌曲版权归各平台和版权方所有。

第三方：[Inter](https://github.com/rsms/inter)（OFL 1.1）、[JLayer](https://central.sonatype.com/artifact/javazoom/jlayer/1.0.1)（LGPL）、[JOrbis / Jogg](https://github.com/ymnk/jorbis)（LGPL 2.0+）、[ZXing](https://github.com/zxing/zxing)（Apache 2.0）、Kotlin 标准库（Apache 2.0）。

许可证：[GPL-3.0](LICENSE)
