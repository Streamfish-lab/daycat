# Schedule

**今天到底塞不塞得下 —— 把任务、课表、精力放上同一条时间轴的本地日程。**

**先试一下：** [在浏览器里直接打开](https://streamfish-lab.github.io/daycat/) · [带示例数据打开](https://streamfish-lab.github.io/daycat/?demo=1)（不用导课表也能看到全貌）

极简、纯本地、无广告。安卓装 APK，iPhone 用网页版（添加到主屏幕，不用装东西）。
离线优先，不注册、没有账号，数据只存在你自己的手机上。

English → [README.en.md](README.en.md)

<p align="center">
  <img src="docs/today.png" width="212" alt="今天">
  <img src="docs/day.png" width="212" alt="日程">
  <img src="docs/tasks.png" width="212" alt="任务">
</p>

<p align="center"><sub>今天 · 日程 · 任务</sub></p>

<p align="center">
  <img src="docs/grid-wake.png" width="212" alt="课表 · 唤醒风">
  <img src="docs/grid-ink.png" width="212" alt="课表 · 极简墨线">
  <img src="docs/grid-paper.png" width="212" alt="课表 · 纸质手账">
</p>

<p align="center"><sub>课表外观（图里是唤醒风 · 极简墨线 · 纸质手账，一共 7 种）</sub></p>

---

## 它解决什么问题

普通的待办清单只告诉你「还有几件事没做」。它回答的是另一个问题：**今天到底塞不塞得下**。

每件事都有精力消耗，一天从 100 分开始，做完一件扣一点，剩下的就是今天的余量。计划排得太满，早上就能看出来，而不是到晚上才发现做不完。

## 功能

- **一条时间轴** — 任务、课程、空白时间都在同一条线上，7:00–23:00 可调
- **精力预算** — 每件事按「时长 + 优先级」算消耗，一天从 100 分往下扣；日历上每天的颜色就是那天的余量
- **课表** — 底部独立的第 5 个模块：一屏 8 节、按教学周翻、左右滑切周，只显示那一周真有的课；卡片按高度自动取舍课名 / 教室 / 老师
- **课表导入** — 教务导出的 Excel / CSV 直接扔进来，网格表、明细表、混写、一格多门都能认；作息和开学日期自动读出
- **AI 导入（可选）** — 什么格式都能转，AI 读完直接导入课表、可撤销，还顺手认出「第几周」；要自己配 API Key，不配不影响其他功能
- **课表外观** — 7 种：实体卡片、纸质手账、极简墨线、便签贴纸、唤醒风、高饱和彩块、马卡龙薄荷
- **快捷添加** — 一句话建任务，日期 / 时间 / 时长 / 截止 / 提醒 / 周期 / 优先级都认，本地解析、不联网
- **三种任务** — 一次性 / 周期（每天、每周几、每月几号）/ 截止日；周期任务做完这一轮自己回来
- **子任务** — 挂在任务下，精力可平摊也可自定，勾完最后一项自动完成
- **多提醒** — 一个任务可设多个提醒，提前 1–1440 分钟自己定；走系统精确闹钟
- **桌面小组件** — 一周课表纵览，4×4 / 4×5 / 4×6 三种尺寸，配色跟主题
- **主题** — 跟随系统 / 浅色 / 深色 / 雾蓝（累计完成 30 件事解锁）
- **笔记** — 富文本、搜索、可置顶多条、手动保存
- **完成情况热力图** — 过去一年每天一格，可生成分享图；近 7 天按天取平均
- **其他** — AI 识别（可选，支持 8 家服务商）、自动排布、完成动画、内嵌思源黑体、中英双语

## 它特别在哪

- **没有服务器**。不注册、没有账号、没有云端；数据只存在你手机本地，默认唯一的联网动作是查一次版本号（不带任何信息），AI 要你自己配 Key 才会发请求。
- **能本地做的都不联网**。一句话建任务、解析课表 Excel、算精力，全在手机上完成；AI 只是可选项。
- **一份代码两个平台**。安卓的 APK 是个 WebView 壳，界面和 iPhone 网页版是同一个 HTML 文件，改一次两端同时生效。
- **提醒走系统闹钟**。不是「打开 App 才推」，是登记进系统的精确闹钟，锁屏、切后台也准时响。
- **细节不糊弄**。课表能拼回被截断 / 混写的格子；换主题或切课表外观，状态栏到底栏走同一条 0.28 秒曲线。

## 下载安装

### 安卓

**直接下载：[Releases](../../releases) → `Schedule.apk` → 安装。就这三步。**

装完就是最新的，不用额外配置。下面这些是遇到问题才需要看的。

<details>
<summary>安装时提示「未备案」</summary>

那是手机厂商对未登记工信部备案的应用做的提示，不是病毒报警。个人开发的应用没有走备案流程，所以会弹。点「继续安装」即可。
</details>

<details>
<summary>校验是不是官方包（防止别人改包重发）</summary>

签名证书 SHA-256：

```
45:A0:B3:CD:A3:03:E0:49:2C:E1:1B:4E:DC:B8:80:28:E9:9D:11:9A:12:02:5F:F7:04:F1:03:9E:A2:4B:6F:A4
```

```bash
apksigner verify --print-certs Schedule.apk
```
</details>

<details>
<summary>从源码构建</summary>

需要 JDK 17+（或 21）、Android SDK（build-tools 35.0.0 + platform android-33）。仓库根就是标准 Gradle 工程，不用另装 Gradle（wrapper 走腾讯镜像）：

```bash
export ANDROID_HOME=~/android-sdk
export KS=~/.daycat/release.jks     # 你自己的签名密钥（文件名随意）
export KS_PASS=你的密码
export KS_ALIAS=dailycat           # 可选，默认 dailycat（历史别名，不影响使用）

./gradlew assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk
```

版本号只在 `gradle.properties` 里改（`DAYCAT_VERSION_NAME` / `DAYCAT_VERSION_CODE`）：
`syncWebVersion` 会把它写进 `index.html` 的 `BUILD / VCODE`，并把 `docs/index.html` 同步成同一份。
旧的命令行打包 `scripts/build_apk.sh`（读 `app-src/`）还留着做回退，之后以 Gradle 工程为准。

没有密钥就先造一个（**生成后务必备份，丢了就无法给已有用户推送更新**）：

```bash
mkdir -p ~/.daycat
keytool -genkeypair -v -keystore ~/.daycat/release.jks -alias Schedule \
  -keyalg RSA -keysize 2048 -validity 10950 \
  -dname "CN=Your Name, O=Personal, C=CN"
```

项目结构：

```
app/                安卓工程（Gradle module，阶段 0 起的主工程）
  build.gradle.kts
  src/main/AndroidManifest.xml
  src/main/java/com/liu/dailycat/   9 个 Java（阶段 1 起逐个转 Kotlin）
  src/main/assets/www/              前端资产（与 app-src/assets/www 同一份）
  src/main/res/
gradle/ · gradlew · build.gradle.kts · settings.gradle.kts · gradle.properties   工程骨架
app-src/            旧构建（scripts/build_apk.sh）用的源码，过渡期保留作回退；内容与 app/src/main 一致
  src/com/liu/dailycat/
    MainActivity.java           WebView 宿主、JS 桥
    AlarmSync.java              闹钟登记（精确闹钟 / 闹钟式闹钟）
    Notifier.java               通知频道、发通知
    ReminderReceiver.java       到点广播
    BootReceiver.java           开机重登闹钟
    WidgetProvider.java         桌面小组件（Canvas 绘制）
    Widget45.java / Widget46.java   4×5 / 4×6 两个变体
    WidgetImageProvider.java    组件图片的 ContentProvider
    ApkProvider.java            安装包 / 分享图片的 ContentProvider（先用 content:// 借给别的应用读）
  assets/www/index.html         整个前端（单文件：HTML + CSS + JS，约 1 MB）
  assets/www/fonts/NotoSansSC.woff2   内置字体（思源黑体）
  assets/www/cats/m0..m5.webp    六张状态猫图（3 倍屏透明 WebP，按精力换；浅色 / 雾蓝外观用）
  assets/www/cats/d0..d5.webp    暗色外观专用的一套猫图（从黑底原图抠掉背景的透明版，尺寸与 m0..m5 完全一致）
  res/                          图标、布局、小组件配置
docs/
  index.html                    网页版（内容与 assets/www 相同，供 GitHub Pages 使用）
  today.png / day.png / tasks.png  README 顶部界面截图（今天 / 日程 / 任务）
  grid-wake.png / grid-ink.png / grid-paper.png   三种课表外观截图（唤醒风 / 极简墨线 / 纸质手账）
  fonts/ · cats/ · icons/ · sw.js · manifest.json · xlsx.full.min.js   网页版运行所需文件（与 assets/www 同一份）
  widget.png                    桌面小组件截图
scripts/
  build_apk.sh                  一键打包
  check_ids.py                  打包前检查 HTML 里 $() 绑定的 id 是否存在
  preview_widget.py             用 PIL 复刻组件绘制逻辑，出预览图
  selftest_widget.py            组件尺寸/排版的自测
```

界面逻辑全在 `app-src/assets/www/index.html` 这一个文件里，改界面只改它，然后同步到 `docs/index.html`（两个位置分别是安卓包和网页版的内容，必须保持一致）。
</details>

### iPhone

**不用装 App。用 Safari 打开，加到主屏幕就能用。**

1. Safari 打开 <https://streamfish-lab.github.io/daycat/>
   （微信里打不开，点右上角 `···` → 在浏览器打开）
2. 点底部中间的**分享**按钮
3. 往下滑，选**添加到主屏幕**，点「添加」

之后从主屏幕那个图标进，全屏、无地址栏、断网也能用。

<details>
<summary>iPhone 和安卓有什么区别</summary>

| | 安卓 App | iPhone 网页版 |
|---|---|---|
| 界面、数据保存、断网使用 | 一样 | 一样 |
| 到点提醒 | 系统精确闹钟，锁屏也响 | 要导出到系统日历 |
| 桌面小组件 | 有 | 没有 |
| 自动备份 | 每周自动 | 手动导出 |
| 版本更新 | 弹窗提示 | 打开时自动更新 |

让 iPhone 能准时提醒：设置 → 导出到系统日历 → 点开下载的 `Schedule.ics` → 添加到日历。

**注意**：别删主屏幕那个图标，删图标等于把数据一起删掉（iOS 的机制）。换设备前先在设置里导出备份。
</details>

## 隐私

不注册、无账号、不收集任何数据。所有内容存在设备本地的 localStorage 里。
详见 [PRIVACY.md](PRIVACY.md)。

不配置 AI 时，唯一的网络请求是「检查更新」：一个只读 GET，取回 `version.json` 里的版本号，不带任何用户数据、不上传任何内容。除此之外应用完全离线运行。

「AI 识别」默认关闭，要你自己在 设置 → AI 解析 里填 API Key 才会用：你写的句子 / 选的图片，直接发给你选的那家服务（DeepSeek、通义千问 等），不经过我们（我们也没有服务器）；不填就完全不联网。

## 已知限制与已知问题

- 只在 Android 13/14 的国产 ROM（vivo）上实测过，其它机型未逐一验证
- 提醒准时依赖系统的「精确闹钟」权限，部分 ROM 还需把电池策略设为「不受限制」
- 桌面小组件是三个固定尺寸的独立组件，**不支持拉伸和滑动翻周**（点一下打开 App）
- **iPhone 网页版没有后台提醒、没有小组件、没有自动备份**，提醒需导出到系统日历
- 没有做工信部 App 备案，安装时会有系统提示
- 没有账号和云同步，换手机先在 设置 → 数据备份 里导出备份
- **2.2.0 之前删掉的每天 / 周期任务，当时没留下记录的那些天没法再恢复**（从 2.2.0 起，过去的日子会留记录，之后删掉也还看得到）
- 「AI 识别」是可选功能，要自己配 API Key（用哪家你自己选），不配不影响任何本地功能
- 课表格式只覆盖了目前收到的几种（网格表 / 明细表 / 转置表 / `{第1-16周` / `@` / 字段式）。遇到导不进的，把文件发给作者，比截图有用得多

<details>
<summary>检查更新的机制</summary>

自动检查的时机：**启动后 8 秒**、**每次应用回到前台**、以及运行中**每 2 小时**各看一眼；
查通一次之后 6 小时内不再重复。查询失败不占用冷却，20 分钟后就会重试。

发现新版本时，首页底部会出现一条常驻提示条（可点 × 关闭）；设置页的「检查更新」也能手动触发。

**下载不跳浏览器**：点「下载并安装」由应用自己下载（带进度条），下完自动拉起系统安装器。
下载有多条线路，一条不通自动换下一条：

```
gh-proxy 加速 → GitHub 直链 → ghproxy 备用
```

全部不通时，面板上还有「用浏览器打开」和「复制下载链接」两个兜底。

判断依据是 `version.json` 里的 `code` 和当前 `versionCode` 比较（不是比字符串）：

```json
{
  "version": "2.2.0",
  "code": 319,
  "url": "https://github.com/Streamfish-lab/daycat/releases/latest/download/Schedule.apk",
  "notes": "更新说明，换行用 \n"
}
```

> `url` 是主线路；`mirrors` 是可选的备用线路数组（现在的 version.json 没写，不写也行），有的话按顺序挨个试。
> 如果里面写的是 `https://github.com/...`，前端会自动再套一层 `gh-proxy.com`
> 和 `ghproxy.net` 做备份，所以不写这两个前缀也行。

**为什么要用 gh-proxy 包一层**：GitHub Release 真正的下载域名是
`objects.githubusercontent.com`，国内经常连不上。直接给用户原始的 github.com 链接，
十有八九是打开一片白屏。

**版本文件本身的地址**放在 `MainActivity.java` 的 `UPDATE_URLS` 数组里，
依次是 jsDelivr、fastly.jsdelivr、raw.githubusercontent，一个不通换下一个。
换了仓库名要跟着改这里。

>>> 发布新版时，**仓库根目录的 `version.json` 必须一起更新，且 `code` 要等于新 APK 的
`versionCode`**。这一步漏了，所有用户都收不到更新提醒。

请求由原生 `HttpURLConnection` 发出（不是 WebView 里的 fetch），所以没有跨域问题，
也不受前端 `NET_ON` 开关影响。只发一个 GET、不带任何用户数据。
</details>

## 最近的更新

**2.2.0 · 2026 年 12 月**

- **小猫**：换成手绘版，跟着精力换六种表情；轻点冒爱心，长按像摸头
- **课表空页重排**：空课表时是两张同样式的入口卡片（导入课表 / AI 导入），AI 入口先标明「需先配 API Key」
- **AI 一键导入**：配好 AI 后选一张截图或教务 Excel，AI 读完直接导进课表，不满意能撤销；还顺手认出「第几周」
- **过去的日子固定成清单**，周期任务只在安排日出现；**完成率口径修准**，近 7 天按天取平均

每一版到底改了什么，看 [更新日志.md](更新日志.md)（给用户看的）；
实现细节和踩过的坑，看 [CHANGELOG.md](CHANGELOG.md)。

## 关于名字

应用名是 **Schedule**，包名 `com.liu.dailycat` 是最早期起的（那时项目叫 dailycat），后来应用名改了但包名保留 ——
包名一改，系统就当成另一个 App，所有已安装用户的数据都会丢，所以这个不能动。仓库地址和下载链接里的 `daycat` 是同一时期留下的，同样保持不变。

## 和 Planly 的关系

本项目 fork 自 [Planly](https://github.com/danil-kokorev/planly)（MIT），保留了它的时间轴、精力、周期任务、笔记等核心设计，在此基础上：

- 做了安卓原生壳（WebView + JS 桥：通知、闹钟、桌面组件）
- 补齐了完整中文界面（原项目以俄语/英语为主）
- 重写了提醒链路（精确闹钟权限、通知频道自愈）
- 新增课表导入、桌面一周课表小组件、单文件 HTML 打包
- 加了网页版，iPhone 可以添加到主屏幕直接用

## 开发日志

从 Planly 改到现在的完整过程，包括每一版踩过的坑和修法：[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)

如果是来做宣传片、写文案、或者要了解这个项目该怎么介绍：[docs/PRODUCT.md](docs/PRODUCT.md) ——
产品定位、能拍的点、界面清单、以及**哪些话不能说**（没有用户数、没上架商店、iPhone 版没有后台提醒）都写在那。

## License

MIT，见 [LICENSE](LICENSE)。

用到 [SheetJS](https://sheetjs.com/) 解析 Excel（Apache-2.0）。
