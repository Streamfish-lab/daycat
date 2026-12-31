<!-- 发版时两个文件一起改：
     本文件 = 完整记录，写清楚改了什么、为什么改（给自己看）；
     更新日志.md = 简明版，按阶段合并、只写用户能感觉到的变化（给用户看）。 -->
## 2.2.0（修订十八 · code 319）· 阶段 0 完成：主线切到 Gradle 工程
- 仓库根新增标准 Gradle 工程：`settings.gradle.kts`、`build.gradle.kts`、`gradle.properties`（版本号单一来源 `DAYCAT_VERSION_NAME=2.2.0` / `DAYCAT_VERSION_CODE=319`）、`gradle/libs.versions.toml`（AGP 8.5.2 / Kotlin 2.0.20）、`gradle/wrapper`（腾讯镜像 gradle-8.7）、`gradlew(.bat)`、`.gitignore`（加 `.gradle/`、`captures/`、`*.iml`）、`app/`（`build.gradle.kts` + `src/main/{AndroidManifest.xml（package → namespace）, java/com/liu/dailycat/*.java（9 个）, res/, assets/www/}`）。
- `app/src/main/assets/www` 与 `app-src/assets/www` 同步到 319（cats d0..d5、m0 inpaint、sw v14、index.html md5 `77318142…`）。
- 构建：`./gradlew assembleRelease`（JDK 21 + ANDROID_HOME + KS/KS_PASS/KS_ALIAS）。`syncWebVersion` 任务把 BUILD/VCODE 写进 `index.html` 并把 `docs/index.html` 同步成同一份。沙箱实跑：BUILD SUCCESSFUL，`app/build/outputs/apk/release/app-release.apk` 3,515,853 B、versionCode 319 / 2.2.0、签名 SHA-256 `45:A0:B3:…:6F:A4`，APK 内 assets/www/index.html md5 与 app-src 一致、sw.js = schedule-v14。
- 旧的 `app-src/` + `scripts/build_apk.sh` 过渡期保留（能回退），之后以 Gradle 工程为准。
- 版本 2.2.0 / 319（切工程不算功能，versionCode 不动）。

## 2.2.0（修订十七 · code 319）· 热力图并列最多 + 暗色外观换抠底猫图 + 导出备份改成给文件
- **热力图并列最多**：`heatCardData()` 与 `openStats()` 统计时新增 `maxList`（`if(n>maxN){maxN=n;maxIso=iso;maxList=[iso];} else if(n===maxN&&n>0){maxList.push(iso);}`）；新增 `bestDayLabel(list,n)` 统一出文案（单天不变；N 天并列写「最多的一天（并列 N 天）：12月15日、12月20日 · 7 项」，多于两天写「等」，英文 `Busiest day (tied N days): Dec 15, Dec 20 · 7`）。分享图 `heatShareCanvas()` 改用这个函数；`#hmBest` 加 `data-list`，点击时若并列就循环 `data-d` 跳到下一天并把那一格滚进视野（单天行为不变）。FAQ 中英各补一句。皇冠原本就对所有 `n===maxN` 的格子都画，未改。
- **暗色外观换抠底猫图**：浅色 / 雾蓝外观那套透明底图（`cats/m0..m5.webp`）在暗色底上穿帮（摆烂的云彩空心透黑、鸭梨好大尾巴有洞、累趴了下面的灰白平面发亮）。中间试过直接用用户给的六张黑底图当暗色版（`cats/d0..d5.webp`），但暗色卡片（`--surface` #1E1B16）上纯黑 #000 的图会看出一个矩形块 → 改为把这六张黑底图**抠成透明**再作为暗色专用的一套。
  抠图（scipy）：`bg = lum<10` 的连通块（≥100px）；`band = 与 bg 连通的 lum<55 暗区 ∪ 距 bg≤2.5px 的边`；其余为 `core`。过渡带 α = `dot(rgb, fg)/|fg|²`（`fg` 取最近 core 像素色，按黑底 premultiplied 模型投影），σ=0.5 高斯平滑，α<0.03 归零；颜色 α≥0.5 用 `rgb/α` 反预乘、低于 0.5 渐变到 `fg`（去黑边）。按透明版里猫的包围盒算缩放比（≈0.84）对齐到同一位置，裁成与透明版逐张同尺寸 702×H 的 RGBA WebP（质量 90）。
  实现：`CATDARK` 数组；`CATSZ` / `CATPAD` 不动（两套同画框同尺寸 → 切主题不挪位、不跳高度）；`tdSetCat()` 每张状态建 `catimg lt` + `catimg dkonly` 两张（都带 `data-mood`），切换按 `data-mood` 切 `.on`；CSS `.stage .catimg.dkonly{display:none}`、`html[data-mode="dark"] .stage .catimg.dkonly{display:block}`、`html[data-mode="dark"] .stage .catimg.lt{display:none}`（透明图照旧带暗色 drop-shadow，不再 override）。`cats/m5d.webp` 删除。
- **摆烂云彩再修（浅色 / 雾蓝）**：`m0.webp` 上一版把云朵的洞整片填成平涂 `(250,234,238)`（约 2.4 万 px），浅色下看是一块没有渐变的色块。改用 `cv2.inpaint`（Telea，半径 9，mask = 平涂色 ±3 再膨胀 3px）按周围云彩的颜色把这一片补成渐变；α 通道不动。其余五张浅色图（m1..m5）没动。
- **sw.js**：`CACHE` `schedule-v12` → `schedule-v14`，`SHELL` 去掉 `./cats/m5d.webp`、加 `./cats/d0.webp … ./cats/d5.webp`。`build_push_zip.sh` 的 cats 拷贝改 `cats/*.webp`（原来只拷 `m*.webp`）。
- **导出备份没反应**：根因 `MainActivity.shareBackup()` 把整段 JSON 塞进 `EXTRA_TEXT`，备份一大就超出 binder 事务上限，`startActivity` 抛异常又被 `catch(Exception ignored)` 吞掉。改成先写文件 `Schedule-backup-yyyyMMdd-HHmm.json` 到 `ApkProvider.dirOf()`，`ACTION_SEND` + `application/json` + `EXTRA_STREAM=ApkProvider.uriOf(fn)` + `FLAG_GRANT_READ_URI_PERMISSION`，再走 chooser；写文件失败才退回纯文本。
- **「现在备份一份」也给文件**：原来只 `autoBackup(true)` + toast，拿不到东西。现在本地存完顺带触发 `#sExpFile` 的点击（同一套导出/分享），没有 `#sExpFile` 才退回 toast。
- 验证：headless 造两份 log（12-15、12-20 各 7 项，12-17 5 项）→ `#hmBest` 文案「Busiest day (tied 2 days): Dec 15, Dec 20 · 7」、`.hc.max` 两格、连点 data-d 按 12-15 → 12-20 → 12-15 轮换；精力 100/85/80/60/40/0 六档 × 浅色 / 雾蓝 / 暗色三主题共 18 张截图：`#tdStage` 里 12 张 img，暗色下可见的是 `cats/d0..d5`、浅色 / 雾蓝下是 `cats/m0..m5`，各档 `#catbox` 高度前后一致（200/212/212/223/263/169）；stub `AndroidBridge` 点 `#sExpFile` 与 `#bkNow` 各触发一次 `shareBackup`（bkNow 同时 `saveBackup`）。
- 版本 2.2.0 / 319（versionName 不动，只升 versionCode；装了 319 不能退回 318）。

## 2.2.0（修订十六 · code 318）· 新用户「使用说明」重写（跟着界面语言走）+ 空课表锁住切周手势
- **笔记页的「使用说明」重写**（`GUIDE_HTML` / `GUIDE_HTML_EN`，`GUIDE_VER` 2.0.0 → 2.1.0）：旧文说的是「设置 → 课表 → 导入」「填一次开学第一周」，跟现在的流程对不上。新版按现在的功能重写——课表空页两张卡片（导入课表 / AI 导入，AI 要先配 API Key）、第一周自动认、精力显示下限 0 但账不封顶、周期任务只在安排日、过去的日子留着记录（补记入口）、今天页进度点开是「完成情况」热力图、一句话建任务、子任务、小组件、精确闹钟、数据只在本机；步骤从「设置 → 课表 → 导入」改成「打开课表 → 点卡片导 → 看提示条设第一周 → 点 +」。
- **中英对应**：`isEN()` 选 `GUIDE_HTML_EN` / `GUIDE_HTML`，标题 `使用说明` / `Quick start`；`seedGuide()` 重写为 `isGuideBody(b)` 判定 + 每行都按当前语言重刷正文，所以之前英文界面下残留中文说明（或反过来）的问题一并修掉；同时升级/换语言都只改「还是内置说明」的那条，用户自己改过的正文一律不碰。
- **空课表不再能切周**：`gridShift()` 开头 `if(!(S.courses&&S.courses.length)) return`；`bindGridSwipe()` 的 `touchstart` 空课表直接 `active=false`（不跟手、不产生 translateX）；`#gwToday` 点击同样拦掉；`renderGrid()` 空态里把 `#gwPrev / #gwNext` 置 `disabled`（`.gbtn[disabled]{opacity:.3}`）、`#gwToday` 隐藏。空态只剩两张卡片和左上角「课表外观」可点，左右滑、键盘左右箭头、点箭头都改不了周次、也不会出现第二片 `.gg`。
- **篇幅压短**：说明里只留 6 个小节、中文约 450 字（原 1180 字）、英文约 1330 字符（原 2950 字符）；课表空页两张卡片的说明也各压成一行半（中文 2 行、英文 2 行，两张卡仍同高 84px）：「Excel / CSV，或粘贴表格；其他格式点进去看」「什么格式都能转，AI 读完直接导入，可撤销」。
- README 补两处（评审意见）：①「最近的更新」2.2.0 拆出「课表空页重排」和「AI 一键导入」两条，访客一眼能看到；②「已知限制」改名「已知限制与已知问题」，并补一条「2.2.0 之前删掉的每天 / 周期任务、当时没留记录的没法恢复（从 2.2.0 起会留记录）」。
- 验证：`node --check` 通过；新用户 zh/en 使用说明各 1 张 + 打开正文各 1 张 + 空课表 1 张（`截图-318/`）；`seedGuide` 用例 6 条（首次中文 / 英文无说明 / 旧中文说明+英文界面 / 旧英文说明+中文界面 / 用户改过的正文 / 已是新版但语言切了）全部符合预期；空课表模拟左滑 200px、强制点 `#gwNext`、键盘 → 周次仍「第 1 周」、`.gg` 仍 1 片、`transform` 为空，`#gSkin` 正常打开；`?demo=1` 有课表时切周正常（第 6 → 7 周）；`smoke311.py` 全过。

## 2.2.0（修订十五 · code 317）· 课表空态整块重排 + AI 入口把「要先配 API Key」写在前头
- 旧排版（并排两个实心按钮 + 各一行小字）整块拿掉，换成整页空态的标准结构：小插图 → 标题 → 一句说明 → 两张等权的入口卡片。
  - `.gempty` 内为 `svg.geart`（72 视窗的线框课表，一格用 `--accent` 提亮）+ `.geh`（17px/600/`--text` 标题）+ `.ges`（12.5px 说明）+ `.geopts`（`flex-direction:column; gap:10px; max-width:330px`）。
  - 两张卡片都是 `button.geopt`（图标 34px 圆角底块 `--accent-soft` / 标题 + 灰标签 + 两行说明 / 右箭头 `.gego`），背景、边框、阴影、字号全同，**谁都不加重点色**（上一版把 AI 标绿的问题彻底不存在）。
  - 删除 `.gbtns / .gbcol / .gbnote` 及对应的内联结构。
- 文案（中英双套，均已实测在 360px 宽下两张卡同高 84px、说明恰 2 行、无溢出）：
  - 导入课表：`Excel / CSV 文件，或者把整张表粘进来。其他格式也有办法，点进去看。`
  - AI 导入（**两种状态共用同一句**）：`什么格式都能转，AI 读完直接导入课表，导进来还能撤销。`
  - AI 标签是唯一随状态变化的地方：未配 `需先配 API Key`（EN `needs API key`），已配 `已配好`（EN `set up`）。API Key 这事儿前置到卡片上，不再让人点进去才发现没配。
- 事件照旧：`#gImp` → `openCourseImport()`，`#gAI2` → `aiOnePick()`（未配 AI 走 `openCourseAI()` 的配置引导卡）。
- 验证：Playwright 4 张截图（中/英 × 未配/已配）+ 深色主题 1 张（`截图-317/`）；点击冒烟（手动面板 / AI 未配引导面板均正常打开，无 pageerror）；`node --check` 全脚本通过。

## 2.2.0（修订十四 · code 316）· 空态两按钮拉开间距 + 各配一行说明
- `.gempty .gbtns` 列间距 10 → 26px，两列 `.gbcol`（136px，`flex-direction:column`），按钮宽 100% 等宽；
- 每个按钮下方一行 11.5px 说明，解释两者区别：去导入「Excel / CSV，或者粘贴表格文本」，AI 导入「截图、照片也行，AI 帮你整理」；没配 AI 时后半句换成「要先在设置里配好 AI」（英文：`Screenshots too — set up AI first` / `Screenshots or photos, AI sorts them`，都压成单行不换行）。
- 颜色/尺寸依旧完全一样，没有主次。

## 2.2.0（修订十三 · code 315）· 手动导入也认第一周 + 空态两按钮拉平
- **手动导入认学期起算日**：
  - 新增 `termMetaFromText(txt)`：从表格 / 粘贴 / 导出文件任意文本里找线索——① 写了开学／第一周／第 1 周的日期（`2026-09-07`、`2026年9月7日`、`9月7日`）→ 直接用；② 只写了「当前/现在/本周第 N 周」或单独一行「第N周」→ 本周周一 −(N−1)×7 天；③ `#周次 N` / `#开学 日期` 同样认。`mdToISO()` 给没年份的「9月7日」补最近年份。
  - `parseAnySheet()` 先取这份线索，再剔掉 `#` 开头的注释行（免得被当成读不出的课去报错），网格解析/文本解析缺 termStart 时补上 → 选文件、粘贴、AI 文本三条路都能带出「开学第一周」勾选卡片。
  - `parseCourseText()` 跳过学期说明行（含 学年/学期/开学/第一周/第1周 且不含星期/周X 的行），不再把「2026-2027学年第一学期 第一周 2026-09-07」当成一条没认出的课报错。
  - 普通导入「让 AI 转」里粘贴 AI 文本的分支改用 `aiParseCourseOut()`，认 `#周次 / #开学` 两行。
- **提示词都要求带出第一周**：`aiPrompt()`（整理成文本）加第 12 条——原图/原文有当前第几周或第 1 周日期就最前面写 `#周次 6` 或 `#开学 2026-09-07`；`aiPromptExcel()`（转成 Excel）加第 11 条——在表格最后单独一格写同样两行之一。`aiAskCourseText()`（AI 一键导入）此前已加。
- **空态两个按钮一视同仁**：「去导入」和「AI 导入」同一套样式（accent 实心、同宽 132px、并排居中），去掉之前给 AI 入口加的「主按钮 + 浅底次要按钮」和那行「点 AI 一键导入…」的推广小字（`.gempty .gbtns`）。
- 验证：单测 8 种线索写法 + 网格带 `#` 注释行不增加 errs + 粘贴预览出现 2026-09-07 卡片且 0 条报错；9 张新用户流程截图（未配 AI 空态 / 已配 AI 空态 / 整理中 / 成功+撤销 / 无起算日提示条 / 手动粘贴预览 / 让 AI 转页 / AI 文本解析 / 失败重试）。

## 2.2.0（修订十二 · code 314）· 课表空态「AI 一键导入」+ AI 顺带读第几周
- 课表空页原来那颗「AI 导入」改成 **「AI 一键导入」**（新函数 `aiOnePick / aiOneRun / aiOneApply`）：配好 AI 且还没有课表时，点一下直接弹系统选文件（一个 input 同时收截图/照片/Excel/CSV/txt，按后缀分流），选完自动 读文件 → `aiAskCourseText` → 解析 → 直接写入并切到课表页定位本周，中途不用再点；底部 toast「已导入 N 门课 + 撤销」，撤销回滚 `courses / moves / periods / termStart`（`toast()` 加了第三个参数 `onUndo`，不动原有用法的 `undoSnap` 路径）。
- 不硬导的兜底：读出一门课都没有 → 面板里报错 + 「再试一次」；报错行比读出来的多、或只读出 1 门 → 退回原来的预览面板（`openCourseImport` + `__ciPrefill`）让人看一眼；用户点 × 取消则作废这次请求（`__aiOne.tok` 递增），一个字节不写。
- 已有课表 / 没配 AI 时，`aiOnePick()` 直接走原来的 `openCourseAI()` 面板与预览流程，**不自动覆盖**。
- **AI 顺带读学期周次**：`aiAskCourseText` 的提问里加了一句——图片/文件里写了「现在是第几周」或第 1 周日期，就在最前面加一行 `#周次 6` / `#开学 2026-09-07`。`aiOutMeta()` 解析这两行；`aiParseCourseOut()` 用「本周周一 −(N−1)×7 天」反推第 1 周周一（`mondayOfISO`），Excel 网格解析原本的 termStart 识别保留。普通 AI 面板也改用这个解析。
- 没读到起算日也不打断：导入后课表页 `#gTermTip` 顶部一条可点的小提示「第 1 周从哪天算还没定…去设一下」→ `openTermStartHint()`；定了就自动消失。
- 空态按钮主次分开：主按钮「AI 一键导入」（accent 实心）+「手动导入」（浅底描边）；没配 AI 时不出那行提示小字。
- 验证：`probe314` 系列覆盖 成功(带 #周次 6 → termStart 2026-11-23)/撤销/报错行过多→预览/只读出 1 门→预览/一门没有→重试/取消不写/未配 AI→引导面板/已有课表→预览；E2E（Playwright）：点空态按钮 → set_input_files → 自动导入 3 门课、24 格、toast+撤销 → 撤销回空态；旧回归 test313 / smoke311 / test311 全过。

## 2.2.0（修订十一 · code 313）· 猫的互动：轻点冒爱心 + 长按 450ms 摸头
- **A 轻点**：保留跳一下 + 换一句 + 轻震，新增点哪儿就从哪儿冒 3 颗小爱心（14px，粉色系，往上飘 0.6~0.8 秒自己消失）。跳/气泡动画从「删类→读 offsetWidth 强制重排→加类」改成 WAAPI `el.animate()`，点猫不再触发整页样式重算。
- **B 长按 450ms 摸头**：猫轻轻左右摇摆（±2.4°，1.12s 一循环，`transform-origin:50% 92%`），每 170ms 冒一颗爱心，气泡显示「呼噜呼噜…」，震动两下；松手立刻停、回正，气泡回到状态那句。
- **不和别的抢手势**：按住后手指移动超过 8px 就当在滚页面，取消长按/结束摸头；长按松开后浏览器补发的 click 不算轻点（`__catPet.skip`）；正在切状态过渡的 320ms 内不触发长按；摸头期间状态变了（mood 变）立刻收掉摸头并显示新状态台词，不和 0.28s 的高度过渡叠在一起。
- 全部只动 `.catwrap` 的 transform / 一个 `pointer-events:none` 的 `.catfx` 爱心层，不碰卡片高度、不调 `renderToday`：实测轻点/长按前后 `#catbox` 高度都是 200px，切状态仍走原来的淡入淡出。
- 减少动效（prefers-reduced-motion）时摇摆动画关闭。
- **英文示例也变英文了**：网页版 `?demo=1` 的示例数据以前一直是中文，英文界面下看到的是「英文界面 + 中文任务」。现在 `demoData()` 在英文下把文件夹 / 课程名 / 教室 / 老师 / 任务标题 / 备注 / 子任务 / 笔记全部换成英文（63 条对照表），并且 `settings.lang` 跟随当前 `LANG`（以前会把语言强制写回 zh）。README 顶部界面截图换成中英各一套，中文在前。
- 收尾清理：删掉不再用到的 CSS（`catHop` / `bubPop` 关键帧、旧像素狗的 `.dg / .dgbreathe / .dgtail / .dgeye` 整套）、`#tdZz` 残留代码、`icons/icon-1024.png`（154KB，无引用）；`docs/today.png / day.png / tasks.png` 换成现在这一版的界面截图（新猫）；`更新日志.md` 的 2.2.0 一节按「小猫 / 精力与勾选 / 过去的日子 / 完成率 / 其他」重新归类，去掉了重复条目和修 bug 的来回叙述。

## 2.2.0（修订十 · code 312）· 修回点猫的点击热区 + 状态台词不被猫台词盖住
- 311 把猫图改成绝对定位叠层后 `.stage` 高度变成 0，`.catwrap` 跟着没高度，点猫点时事件落在 `.catbox` 上，`catTalk()` 收不到——点猫没反应。现在 `.catwrap` 高度 = 当前状态图高（`--cathimg`，由 tdHeadBlock 设），热区正好等于那张猫图；六种状态实测热区矩形与图片矩形完全重合，点击都能跳一下 + 换句。
- 点了猫正在播它的台词时（3.6 秒内）切了状态，旧台词会把新状态那句盖住。现在 `tdHeadBlock` 发现状态（mood）变了就清掉 `__catSayUntil`，立刻显示状态该有的那句。

## 2.2.0（修订九 · code 311）· 精力下限只在显示 + 换猫不闪 + 勾任务不卡
- **精力计算不再封顶**：`energyLeft()` 原来是 `Math.max(4, Math.min(100, 100-used))`，剩 8 再做一个 11 精力的任务，真正的结果是 −3，但被压成 4 就丢了信息。现在计算直接返回 `100-used`（可为负），显示时才 `Math.max(0, e)`：屏幕上最低 0、进度条 0%、状态是「累趴了」；误触取消勾选后重算自然回到 8。实测：8 → 勾 11 精力任务 → 内部 −3 / 显示 0 → 取消 → 内部 8 / 显示 8。
- **换状态不闪**：六张猫图一次性建好叠在卡片底部（`.stage` 高 0，`.catimg` 绝对定位 bottom:0），闲时 `decode()` 全部解码；换状态只切 `.on` 的 opacity（.24s 淡入淡出），不再重写 innerHTML 等新图加载。帧序列检查：无空白帧、无重影、不压标题和精力行。
- **勾任务卡顿（实测 200+ 任务）**：
  - `renderToday()` 拆成 `tdHeadBlock(list)`（顶部数字/精力/猫/气泡）+ `tdCardHTML/tdCardInner`；勾选时走 `tdApplyToggle()`：只改这一张卡片的 class/内容 + 重刷顶部区块，不再重建整张 220 条清单（Layout 32ms→3ms、RecalcStyle 56ms→明显下降；单次点击脚本耗时均值 32ms→4ms）。
  - `numFlow()` 不再用「remove 类 → 读 offsetWidth 强制同步重排 → add 类」重播数字缩放，改 WAAPI `el.animate()`。
  - 新增 `saveSoon()`：勾选/子任务的写盘合并（160ms），切后台（visibilitychange）、pagehide、blur 时 `saveFlush()` 强制落盘。
  - 庆祝特效的 CSS/图片池在启动 1.8s 后 `requestIdleCallback` 预热，第一次勾不卡。

## 2.2.0（修订八 · code 310）· 猫位置对齐 + 高清图 + 气泡居中 + 卡片高度跟着猫走
- **位置不再漂移**：上一版按每张图各自的 bbox 裁剪再居中，轻松（bbox 中心 527.5）和还行（546）差了 18.5 原图像素 ≈ 4.6 CSS px，换状态时猫会左右跳。现在六张共用同一个横向画框（原图 x 102..936），只按同一比例缩放，猫的左右位置就是用户画的位置，PROBE 实测六个状态 img.x 全是 125.5。
- **模糊**：源图 1024、上一版 2x 输出（q86）在 3 倍屏上被放大 1.5 倍。改成 3x（质量 92）WebP 共 6 个独立文件 `cats/m0..m5.webp`（330KB，原 2x base64 内联 142KB 删除，index.html 从 1.22MB 降到 1.03MB）；`sw.js` CACHE 升 `schedule-v4` 并把 6 张图加进 SHELL。
- **空间**：`S` 0.251→0.28（猫整体大 11%）；竖向各自裁到猫顶，`--cath` 由 JS 按状态设为 图高+CATPAD（54，鸭梨好大那张 0）。卡片高度：摆烂 331 / 轻松 343 / 还行 343 / 有点鸭梨 354 / 累趴了 300 / 鸭梨好大 394（上一版一律 369）。`.catbox` 加 `transition:height .28s` 平滑过渡。
- **气泡居中**：默认 `left:0;right:0;margin:0 auto`（尾巴 `left:50%` 居中），悬在猫头正上方，不再挂在卡片右边缘对着空白；「鸭梨好大」仍 `bub-l` 左上、宽 128。
- 像素校验：六个状态（含 17 字长句两行气泡）气泡区域内猫/梨的不透明像素 = 0（完全不重叠）；点击 hop/pop/换句正常。

## 2.2.0（修订七 · code 309）· 新一版统一大小的猫图 + 气泡浮层
- **换图**：用户重新给了 6 张「同一画布同一大小」的 PNG（82788 摆烂 / 82789 轻松 / 82790 还行 / 82791 有点鸭梨 / 82792 鸭梨好大 / 82793 累趴了），不再按围巾/爪印面积单独缩放。
  - `build_cat_matte2.py`（白底 flood fill + 环带去白边）→ `build_cat_sprites2.py`：六张统一比例 S=0.251（CSS px / 原图像素），裁到猫；底边统一到原图 y=976 作基线（六张脚底在同一水平线）；2x WebP 共 142KB 内联（CATIMG/CATSZ 尺寸：209×131 / 138×142 / 128×142 / 128×152 / 180×236 / 185×103）。
- **布局**：今天页 `.bubble` + `.catwrap` 包进新的 `.catbox`（position:relative，flex 列、底部对齐，高 `--cath` 238px），气泡改 absolute 浮在猫区上方（不再单独占一行）；`.stage` 去掉固定 176 高，跟着图片走；`.stage img` 去掉 max-height:176。
  - 气泡默认右上；「鸭梨好大」（moodIdx 4）时 `#catbox` 加 `.bub-l` → 气泡挪到左上、`max-width:128px`、尾巴镜像（border-left + rotate(-42deg)）。实测重叠：其余五态 0%，梨那张 ≤3%。
  - renderToday 里 `document.getElementById('catbox').classList.toggle('bub-l', moodIdx(e)===4)`；点击照旧（气泡 pop + catwrap hop，实测 hop=true / 文字已换）。
  - 卡片高度 342 → 369（猫更大）；六态猫脚底都在 368，和精力一行间距 10px；卡片高固定，切换表情不跳版。
- 版本仍是 2.2.0 / 309。

## 2.2.0（修订六 · code 308）· 新猫图：六种状态 + 应用图标
- **状态猫图（今天页）**：用户用生图模型重绘 6 张状态图（uploads 82763/82764/82765/82766/82767/82784），按 MOODS 次序对应：0 摆烂(100) lazy / 1 轻松(85) easy / 2 还行(70) ok / 3 有点鸭梨(50) pear1 / 4 鸭梨好大(30) pear2 / 5 累趴了(0) tired。
  - 抠图：`build_cat_matte.py` 从四边 flood fill 去掉近白底（tol 16）+ 去小碎点（<400px）+ 边界 2px 环带按亮度估 alpha 并反解颜色（去白边）+ 0.6 高斯羽化。
  - 统一大小：以「蓝围巾面积 / 白爪印面积」为尺（坐着 4 张为 1.0）：pear2 0.61、tired 0.64、lazy 0.546，按 1/x 缩放（`build_cat_sprites.py`，premultiplied LANCZOS），再裁到 alpha bbox；每 1 原图像素 → 0.185 CSS px（常态猫 150px 高），高 ≤176 / 宽 ≤300 的框内等比放得下，超了就收（目前只有 鸭梨好大 触发：它的梨占 60% 高度，猫只能到别人的 0.63）。
  - 输出 2x 透明 WebP（共 ~150KB）内联成 `CATIMG` / `CATSZ`（data URI），删掉旧像素猫 `PXCAT/PXPAL/PXSVG/pxBuild/pxInit`（-17KB）。
  - `renderToday`：`catK='m'+moodIdx(e)`，`#tdStage` 里塞 `<img class="catimg" width=CATSZ[w,h]>`；去掉旧像素趴姿的 Zzz（`.sleepmark` JS，CSS 留着未用）。
  - CSS：`.stage img{display:block;height:auto;max-width:100%;max-height:176px;-webkit-user-drag:none;user-select:none;pointer-events:none}`；深色主题 drop-shadow 规则加上 `img`。宽度只由 width 属性给、height:auto，避免 max-width 收缩时变形。
  - 触碰照旧：点击冒到 .catwrap → catTalk()（hop 动画 + 气泡 + 震动）。浏览器实测点 img 后 `.catwrap.hop` 为 true、气泡文字已换。
- **应用图标**：`build_icon.py` 用 常态图（82770）沿用旧版式（米白 #FAF8F3 底 + 薄荷绿 #E8F0E7 圆 r=410、猫高 683 居中底在 857/1024）。输出 icons/icon-1024/512/192/180 + maskable-512（256 色量化，1024 从 410KB → 154KB）与 res/mipmap-*（48/72/96/144/192）；sw.js CACHE v2 → v3。
- 版本仍是 2.2.0 / 308。

## 2.2.0（修订五 · code 307）
- **近 7 天改回「平均」**（用户：现在的规则很多用户看不懂）：`openStats` 里 avg 改成 7 天每天完成率（`dayStat(d).r`）的平均，`x.all>0` 的日子才算（没安排的日子跳过）；标签「近 7 天合计完成率」→「近 7 天平均完成率」/ `7-day average rate`；FAQ 中英同步改。实测：6 天 100% + 今天 0% → 86%（合计口径是 82%）。
- **每周 / 每月任务过时不候（核对，无代码改动）**：浏览器里把 todayISO 依次设成 12-17(四)/12-19(六)/12-20(日)/12-21(一)/12-24(四)/12-26(六)/12-27(日)/12-28(一) 验证：`todayTasks()` 与 `onDay+anytimeOn` 都只在周四出现街舞培训、只在周六日出现给奶奶打电话，周一 12-21 / 12-28 都没有。306 的 pastList 同样只在安排日出现。无定日的每周一次（高数作业）仍是本周内每天列到做完为止、下周重新算（不攒过期）。
- 版本仍是 2.2.0 / 307。

## 2.2.0（修订四 · code 306）
- **每周 / 每月任务只在安排日出现**（用户实测：12-21 周一出现「每周 周六、周日」的 给奶奶打电话，且显示已完成）：`pastList` 里 period+periodDays / dailyDays 两支删掉了 `else if(did)` 分支（非安排日但当天有打卡记录 → 也显示）。原因：旧版本每周任务没到那天之后每天都显示，用户 12-21 周一勾了它，S.log['2026-12-21'] 有记录；305 的 pastList 把这个「非安排日的勾」当成那天的事显示了。
  - 现在：只在 hit 的日子出现（done=periodDone），打卡记录仍按周期算（那一周 12-26 / 12-27 会显示已完成）；无 periodDays 的每周 / 每月、截止任务、无日期待办 仍是「只在真正做完那天出现」，不受影响。
- 版本仍是 2.2.0 / 306。

## 2.2.0（修订三 · code 305）
- **过去的日子 = 固定清单，所有任务类型统一走 `pastList(iso)`**（用户实测：12-27 有、12-29 没有每天任务；11-29 反而有 12 月初才建的每天任务）：
  - 病根一：`anytimeOn` 对周期任务「本周期已完成就不显示」，过去的日子也照用 → 当天勾掉的每天任务从那天消失（12-27 的 崩铁日活 / ima 只剩统计里有它）。病根二：老版本建的每天任务 `since` 为空 = 「一直有」，倒推到 11 月。
  - 新增 `pastList(iso)`：① 每天（period=day / dailyDays）在 [since,until] 内每天出现，done 取当天 log/doneOn；② 每周/每月有 periodDays 的，只在该周几/几号出现，done 取 periodDone（本周期做完就标 ✓），非安排日但补记了也出现；③ 每周/每月无 periodDays、截止任务、无日期待办：只在真正做完的那天出现（S.log[iso] / doneAt），没做完的过去日子不出现；④ 排在某天的普通任务 / 系列实例：只在 t.date 那天；skip 不出现；时间轴位置沿用 onDay 规则（period 带 start / 普通任务带 start / ovr）。
  - `dayDisplayList(iso)`：过去 → `pastList`（不再读 STATS[iso].l 快照，快照是旧口径、缺已完成项）；今天 → 仍是 onDay + anytimeOn（今天视图是「待做」）。
  - `dayStatRaw(iso)`：过去 → 从 pastList 数（头部条数 / 完成率 / 日历 与列表一致）；今天仍走 dayTaskList。`dayStat` 过去也现算（原 fz 冻结值口径已过时）。`freezePastDays` 改成按新口径重写 STATS（给 doneCountOn 兜底）。
  - `renderDDL()`：day 视图翻过去日子时隐藏截止任务条（未做完的截止任务不掺进过去）。
- **老任务 `since` 回填**：`backfillSince()` 在启动时对 period/dailyDays 且 since 为空的任务，取 S.log 里该 id 最早一条记录的日期作为 since（崩铁日活 / ima → 12-01），写完 save()。
  - 编辑器 `eRepBox` 加一行「从哪天开始 / Starts on」（`#eSinceRow`，只在周期/每天时出现），保存写 `t.since`。
- **删掉的普通任务也留墓碑**：`buryTask` 从「只埋周期任务」扩到「过去的 / 做完的普通任务、做完的截止任务」（snapTask + until=今天），过去那天照样看得到。
- **归档清理前先记一笔历史**：`histCompact(t)` 写 `planly.hist.v1`（按 doneAt 那天存 id/title/dur/pri/folder/start/due），`purgeArchive` 清理前调用；`pastList` 末尾把 HIST[iso] 里没出现过的补进去（done=true）。`loadHist()` 在 loadStats 之后调用。
- 版本仍是 2.2.0 / 305。

## 2.2.0（修订二 · code 304）
- **每天 / 周期任务的一生（since → until）**：
  - 新加的每天 / 每周几 / 每月几号 / 每天固定 任务记 `since`（建好那天）；新增 `lifeAt(t,iso)`，在 `dayTaskList` / `onDay` / `anytimeOn` 三处统一过滤——新任务不会再出现在它建好之前的日子（用户实测：今天加的「记20个单词」出现在 12-27）。
  - `normalize` 带 `until`；删一条每天 / 周期任务前 `buryTask(t)` 把它记进 `S.gone`（墓碑：snapTask + since / until=今天；最多留 200 条）。`goneAt(iso)` 只对「还没存快照的老日子」返回墓碑（`iso<today`），`dayTaskList` / `onDay` / `anytimeOn` 走 `S.tasks.concat(goneAt(iso))`，完成状态照旧从 S.log 读。
  - 今天 / 未来不读墓碑（当天删了当天就没有）；有快照 `l` 的过去日子走快照；没快照的老日子走墓碑；更早之前已删且没快照没墓碑的（无记录可查）回不来。
  - `S.gone` 加进 `S` 初始值 / `load()` / `save()` / 清空数据。
- 版本仍是 2.2.0 / 304。

## 2.2.0（修订 · code 303）
- **完成率分母修正（用户实测：昨天 4 条全完成，第二天变 36%、分母 11）**：
  - `snapToday()` 原来用 `onDay(d).concat(anytimeOn(d))`（把 3 条截止任务从今天到截止日每天都算、把 4 条没排期的待办也算成了「今天」），且 `t=Math.max(旧,新)` 只升不降 → 快照 t=11（4+3+4）。
  - 现在改成 `dayTaskList(today)`（每天任务 / 那天该出现的每周每月 / 那天日期的普通任务；不含截止任务、不含没排期的待办），不再取 max，每次覆盖成当前真实值。
  - `freezePastDays()`：有 v2 快照就用快照的 t/d/dm；没有快照的老日子用 `dayStatRaw(iso)` 重算。`dayStatRaw` 加 `dm`（当天总时长）。
  - 统计迁移（`STATS.__sv=2` + `statsMigrate()`）：旧的 t/d/fz/l 全清掉重算；旧 `d` 挪 `hd`，`doneCountOn` 改成 `max(d, hd)`，热力图/连续完成的历史计数不掉。
- **过去的日子存「那天的清单」快照 + 只读**：
  - `snapTask()` / `snapToday()` 把 `dayTaskList` 那天的事（含做没做）存进 `STATS[iso].l`；冻结时保留。
  - 新增 `dayDisplayList(iso)`：过去的日子优先读快照，任务后来删了、每天任务停了，过去那天照样显示当时该做的事（例：假期删掉「背单词」，翻回上周二还看得到）。
  - 只读：`anyCardHTML` 在过去日子不渲染 `.aedit/.adel`；`wireAny` 用 `dayItemById`（快照里被删的任务也能点开详情）；`wireBlock` 加 `ro`（不能拖、不能改时长）；时间轴点空白、右下角 + 在过去日子不新建；`openTaskInfo(t,back,ro)` 只读时不出编辑/删除/跳过卡片，只给一句「过去的日子 · 只读，不能改」。
  - eSave 明确改过去的某一天（补记等）：同时清 `fz / v / l`，按当前任务表重算。
- **每天 / 周期任务加 `since`**（创建那天）：`normalize` 带出来；`qkMakeTask`、编辑新建时设今天；`dayTaskList` 只算 `iso>=since` 的日子。
- **近 7 天**：「平均完成率」→「合计完成率」= Σd ÷ Σt（不再简单平均）；`renderHead` 的「N 个待办 · 完成 N 个 · 用时」和进度条改用 `dayStat(S.date)`（和完成情况同一套数字，过去的日子不再被现算带跑）。
- FAQ「完成率是怎么算的？」中英改写（去掉「当天的截止任务算一条」，补快照 / 只读 / 合计完成率）。
- 版本仍是 2.2.0，code 302 → 303。

## 2.2.0
- 设置 → 外观 → 「语言」行小字：`切换后需重启 / Restart to apply` → `立即切换，不用重启 / Switches right away`（实测点完 150ms 后 `location.reload()` 就已换成新语言，不需要重启 App；FAQ「设置里的每一项」里「语言」那段中英一并改）。
- 设置 → 外观 → 强调色圆圈缩小：`.sw-c` 30 → 24px、`.swatches` gap 10 → 8px、选中外圈 `::after` inset -4 → -3px；加 `.sw-c::before{inset:-7px}` 把点击区补回 38px；`#sAcc` 上内边距 10 → 8、那一行下内边距 13 → 10。设置页总高 1868 → 1845px（-23px），320 宽下语言小字仍是 1 行。
- 版本号 2.2.0 / 302（2.1 系列结束，进 2.2）。
- 文档初步整理：README 修正课表内容规则（按卡片高度自动取舍，不再写「课名超过 6 个字就不显示老师」）、补「快捷添加不联网」「AI 可选」的说明与隐私例外、项目结构补 ApkProvider / fonts、检查更新的 version.json 示例改成当前格式；PRODUCT.md 修正为 7 种外观、可选 AI、前端体积、设置/任务/完成情况界面清单、截图清单；更新日志 2.2.0 那段改成「从 2.1.38 或更早升上来的也包含 2.1.39 – 2.1.99」。

## 2.1.99
- **快捷添加：只按换行拆多条**（`qkSplitTasks` 重写）：删掉「分号 / 句号 / 编号（1. 2、①、第一、）/ 连词（然后 还有 另外 接着 其次）/ 逗号带时间词」五种拆分；现在只有换行才拆（`\r\n` 归一成 `\n`），抬头行（@全体成员 / 【通知】 / 各位同学：）仍并到下一行。输入框下提示改成「一行一个任务；加多条就换行（语音的标点不会拆开）」（中英）。上限 10 条不变。
- **口语解析补漏**：
  - 「帮我记一下周六体检」被认成「记一体检」：`qkTakeDate` 第 8 条周几正则把「一下周六」的「下」当成「下周六」的前缀。改成 `exec` 循环，`pre==='下'` 且前一字符是「一」就跳过该匹配（不用 lookbehind，兼容旧 WebView）。
  - `parseQuick` 的 `due` 分支没调用 `qkTakeDuration`：「……应该得需要两个小时1月2号之前完成」里「两个小时」不进 dur，残留成标题「两个小时完成」。补上调用：现在 title「进行军事理论学习」、dur 120、due 2027-01-02。
- **常见疑问**：新增《「快速添加」那一句是怎么读的？》中英各 1 条（一行一条 / 换行加多条 / 语音标点不拆 / 普通加任务不联网、不需要 API Key）。
- 同版本号另一批（2.1.99-1/2）：删除所有数据说明压成一行；完成动画滑杆 36→28、轨道 6→5、圆点 28→21、分段框更窄；日程页去掉「已连续达标 N 天」，移进完成情况并常显（`streak()>0` 时 `.statrow.on` 高亮）；过去日子完成度封存（`dayStatRaw` / `freezePastDays`（回溯 120 天）/ `dayStat`，编辑补记时 `delete STATS[iso].fz`）；FAQ 中英 69 条、UIM 279 键对齐，英文界面残留中文清理（热力图星期与分享图在英文下改 M/W/F/S）。

## 2.1.98
- 设置页压缩（`settingsTidy` / `#setBody` 间距）：2158 → 1868px。删除所有数据并入「数据备份」卡（卡内红字 + 红按钮 + 分隔线，二次确认不变）；完成动画与动画强度合并一组；若干冗句缩句。
- 热力图「生成分享图」降权为卡片底部小文字按钮（`.hm-share`），焦点回到热力图本身。

## 2.1.94 – 2.1.97
- **热力图分享图**：`heatShareCanvas` 生成 1080×1080 分享图（标题、连续达标、本月、一共、最多的一天、热力网格、图例）。安卓走 `AndroidBridge.shareImage`（MainActivity 写文件 + FileProvider 分享；ApkProvider 的 DISPLAY_NAME 改为 uri 末段），网页版 `<a download>` 下载。
- 最多的一天改金色小皇冠（`#FFC83C`；应用内 `::after` + drop-shadow，canvas 画两遍：阴影 + 金色）。2.1.97 修「每一天都有皇冠」的花括号 bug。

## 2.1.93
- 马卡龙外观顶部按钮对齐（gridwrap padding 修正）。
- 日程页任务模式子任务小标签只显示不展开（新增 `subsTagHTML`，`subsHTML` 不再出现在日期列表）。
- 取消子任务勾选不再清空其余子任务（`setDone(t,false,true)` 加 `keepSubs`）。

## 2.1.92
- 热力图「最多的一天」从格子右上角小圆点改成格子中间小皇冠；底部「最多的一天」做成可点胶囊，点了滚动到那格。

## 2.1.91
- 课表页右上角设置齿轮只在「本周」时显示；翻到别的周仍显示「本周」胶囊。

## 2.1.90
- 去掉文件夹 chip 选中时的「···」；截止提醒默认露 2 条；折叠按钮文案改 12px；「时间轴」模式不再播入场动效；课表页右上角补设置按钮。

## 2.1.89
- 任务页顶部固定区压缩（方案 A）：标题与计数同行、图标 36→32、快捷添加条 38→32、截止提醒单行且默认露 1 条、文件夹行收紧（1 条截止时固定区 213→148px）。

## 2.1.88
- 日程列表 `.acard`、任务页 `.item`、截止提醒 `.ddlrow` 点击都改为 `openTaskInfo` 看详情。
- 修触摸点卡片打开详情后被 `.bd` 遮罩瞬间关掉：pointerup 的 tap 打开面板后浏览器补发 click 落在刚生成的遮罩上，`.bd` click 加 380ms 冷却守卫。
- 时间轴⇄任务模式切换加入场动效。

## 2.1.86
- **界面字体**：默认用内置思源黑体（`fonts/NotoSansSC.woff2`，Noto Sans SC），可切回系统字体；sw.js 缓存名 `schedule-v1` → `schedule-v2` 并把字体加进 SHELL。
- **快捷添加优先级**：句子里没说时按事实估档（截止 / 今天 / 锁时间 / 语气），预览里带理由、点一下换档；设置里可关掉自动判断；两个感叹号算 +1；语气词（赶紧 / 必须 / 别忘了 / 赶在…）从标题头尾摘掉。

## 2.1.85
- 任务卡片统一结构（今天 / 日程列表 / 任务三处共用同一套信息小标签；子任务默认折叠成进度小标签）。
- 笔记列表重做（置顶 / 按时间分组 / 字数 / 2 行摘要）；编辑页顶部与工具栏整理。
- 卡片入场动效（切页播一次）；删除卡片先淡出再重排；分组标题箭头统一成圆角 SVG 箭头。

## 2.1.84
- 马卡龙薄荷配色改成「一张卡片一个颜色」，每次打开随机洗一遍。
- 老师显示：七种外观统一同一套自适应逻辑，按卡片实际高度量着放——课名完整放下才轮到教室，教室 + 课名都放得下才轮到老师。
- 帮助文案、外观面板描述同步。

## 2.1.83
- 高饱和彩块 / 马卡龙进课表页时网格与页面底色一起淡入（`#gscroll` 0.28s ease）。

## 2.1.82
- 高饱和彩块 tabbar 跟着整页一起变白（补 tabbar 样式，与整页 0.28s 同一节奏，深色模式补一组）。

## 2.1.81
- 高饱和彩块 / 马卡龙压掉雾蓝主题给空格子描的淡边；马卡龙配色改成每次打开随机分一次、翻周不变色（高饱和仍按周洗牌）。

## 2.1.80
- vivid / macaron 左侧时间列回到两行（08:00 / 08:40）带前导零，字号对齐参考图。

## 2.1.79
- 马卡龙薄荷网格线改点状虚线；高饱和彩块卡片加 1px 描边（主色往白兑 34%）。

## 2.1.78
- 两种新外观时间列宽度 / 字号退回原样，只保留「每节一段起止时间」；「10:00~10:45」这类在 ~ 后换行。

## 2.1.77
- vivid / macaron：左侧时间列改成每节一段起止时间；块圆角 8/6 → 5px；间距收紧到 1px 缝；配色按周洗牌（2.1.81 再调）。

## 2.1.76
- 5 个老外观恢复成 2.1.74 的样子（随机配色只给 vivid / macaron）。

## 2.1.75
- 新增两种课表外观：vivid「高饱和彩块」、macaron「马卡龙薄荷」（1:1 复刻参考图）；同名同色、每次打开随机配色。

## 2.1.74
- 空课表页保持原样（「去导入」+「AI 导入」两个大按钮），中间文案改成在下面导一次就行。

## 2.1.73
- 课表页右上角「AI 导入」撤掉，挪到 设置 → 课表 → 课表详情（导入课表下面一行），附一句「只有配了 AI 才能用」。

## 2.1.72
- 面板内容改滚动触发浮现；完成情况 7 天柱子容器高度修正；热力图格子 11→14px、今天描边 2px、月份标签修正；热力图点格子附近也算点中（取最近格子）。

## 2.1.71
- 修 tabbar 滑块只有跳变没有滑动；面板内容浮现加长、等面板滑上来再开始；输入法弹起灰色遮罩修复；日历选中描边用外观强调色；热力图星期标签固定 + 左边缘渐隐；精力数字动画类用完摘掉。

## 2.1.70
- 性能（A 线）：换主题用 View Transition 交叉淡入、关掉全页颜色过渡；删 `.loadbar`；完成情况 7 天柱子用 scaleY；`.moods` 只过渡 background / color。
- 微动效：精力数字滚动、tabbar 公共滑块、面板内容依次浮现、勾完成轻震。

## 2.1.69
- 快捷添加 + 输入法适配：手机上点「快捷添加」不再自动弹键盘（桌面端照旧聚焦输入框）；viewport 加 `interactive-widget=resizes-content`；老 WebView 用 `--kb` 把面板抬到键盘上方。

## 2.1.68
- 展开 / 收起统一：课表详情箭头旋转 + 高度动画（grid 0fr↔1fr）；截止提醒折叠改成整行低调文字 + 旋转箭头；分组标题箭头统一换成圆角 SVG 箭头。

## 2.1.65
- 日历弹窗收尾：图例一行；选中圆跟当天状态色；去掉「有特定任务的日期带下划线」；热力图只用终生每日记录（S.log / STATS）；完成时把消耗的精力写进当天记录。

## 2.1.64
- 完成情况加「过去一年」热力图（连续天数 / 本月 / 一共 / 最多的一天 / 图例 / 点格子看详情）；深链 `daycat://add?text=…`（`&go=1` 直接建）→ 快速添加预填，网页版 `?add=` 同样支持。

## 2.1.62
- 已有课表再导时：面板先提示「已有一份课表」，导完弹结果页（已导入 N 条 / 覆盖原课表 / 未导入几行及原因）。

## 2.1.61
- 课表「AI 导入」挪到右上角（本周时显示，翻周变回「本周」）；「AI 导入课表」只留两条路：选截图 / 照片、选表格文件；去掉文字粘贴框。

## 2.1.60
- 快速添加面板：已配 AI 的用户多「选图识别」（选截图 → 压缩 → 发 AI → 识别成任务）。
- 课表页新增「AI 导入」（所有人看得到）：截图 / 照片 / 任意文字丢给 AI → 整理成课表 → 预览 → 导入。

## 2.1.59
- 设置 → AI 表单：删手填模型，改成一行「模型 xxx ›」；「确定」改成整行按钮；提示缩短。

## 2.1.58
- 选完服务商自动填推荐模型并说明「为什么推荐它」；选模型弹窗里推荐的带「推荐」小标。

## 2.1.57
- 快速添加：点过「AI 识别」后输入框高亮、按钮变实心、预览上方出现「AI 识别结果 · 模型名」。
- 设置 → AI 解析：填 Key 后拉 `/models` 选模型，选完收成一行「已配置 · DeepSeek · deepseek-flash」；模型不再手填。

## 2.1.56
- 未配 AI 时也显示「AI 识别」灰色入口 + 提示（点了跳设置）；AI 供应商到 8 家：DeepSeek / 通义千问 / Kimi / 智谱 GLM / MiniMax / ChatGPT / Gemini / Claude。

## 2.1.55
- AI 识别（可选，自备 API Key）：设置 → AI 解析（开关默认关 + 接口地址 + 模型 + API Key + 一键填入）；快速添加「AI 识别」按钮；`AndroidBridge.aiChat` 后台线程 POST → `window.__aiCb`；网页版走 fetch。

## 2.1.54
- 网页版 `?demo=1` 示例数据模式（只在内存，不写 localStorage；顶部「示例数据 · 退出示例」横幅）。

## 2.1.52
- 去掉「从其他 App 分享到 Schedule」（Manifest intent-filter + Java 接收 + 网页握手）。
- 长句标题提炼（标题抓关键词 ≤14 字，整句原文进备注）；快速添加面板：剪贴板有字时「从剪贴板粘贴」高亮。

## 2.1.51
- 分享接收范围放大（text/* image/* application/* */*）+ 图片 / 压缩包 / 剪贴板处理。

## 2.1.50
- 加「从其他 App 分享到 Schedule」（SEND text/plain）。

## 2.1.48
- 快捷入口那一整块样式换新。

## 2.1.47
- 快捷添加：多行输入框 + 多任务卡片 + 拆分函数 + 摘要行。

## 2.1.46
- 快捷添加日期识别补强（2027年1月5日 等）；「半」小时。

## 2.1.43
- `render()` 的 day / list 分支补 `renderDDL()`。

## 2.1.39
- 连续天数不再显示 / 跳过周期任务显示已跳过 / 启动闪屏 / 笔记末尾图片被吞。

## 2.1.38
- **今天页明暗按钮：雾蓝主题下「浅色那一侧」变成雾蓝**：
  - 设置新增 `sunTheme`（`'light'` | `'wake'`，默认 `light`），记录右上角明暗按钮的浅色一侧代表哪个主题；设置页选「雾蓝」时置 `wake`，选「浅色」或「自动」时回 `light`，选「深色」不动它，方便 `深色 ↔ 雾蓝` 快捷来回；老数据在 `load()` 里按当前 `theme` 补齐。
  - `#tdTheme` 点击改为用 `data-mode` 判断是否深色：深色时按 `sunTheme==='wake' && !mistLocked()` 回雾蓝、否则回浅色；非深色时一律去深色；toast 对应「已切到雾蓝 / 已切到浅色 / 已切到深色」；点完立刻 `pushWidgetData()` 把主题推给小组件。
  - 按钮里新增 `.ic-mist` 雾图标（四条错落横线，同款 1.7 描边、沿用旋转过渡），`html[data-theme="wake"]:not([data-mode="dark"])` 时显示雾图标并隐藏太阳；深色仍显示月亮；`applyTheme()` 同步 aria-label / title（雾蓝下为「切换 深色 / 雾蓝」）。
- **雾蓝解锁的配色不再跟主题色走**：
  - 设置里「雾蓝」按钮的文字与左边的小锁固定用雾蓝色（`.seg button.lk` 从 `var(--text-3)` 灰改成 `#5B75BA`，就绪态 `.lk.rdy` 从 `var(--accent)` 改成 `#4862A8`）；
  - 「点一下解锁」小框 `.mstrow.ready` 的背景与描边从 `var(--accent-soft)` / `var(--accent-line)` 换成固定雾蓝底 `#E1E7F6`（呼吸到 `#EEF2FB`）和雾蓝描边，「点一下解锁」文字改为 `#4661A9`；深色模式另给一套（文字 `#9FB4EC` / `#B4C5F4`，小框 `rgba(108,133,200,.20)`）。
- **解锁不再自动切主题**：`mistUnlock()` 删掉 `st.theme='wake'` 和随后的 `applyTheme()`，只记 `mistUnlocked`；设置页 `mistRefreshSettings()` 原来把 `on` 硬标到 `wake`，改成按当前 `st.theme` 点亮；动画收尾后由 `mistNudgeTheme()` 在「雾蓝」按钮上加 `.mjust` 轻点两下（雾蓝描边 + 淡底，2.2 秒），提示用户自己去点，不再弹 toast。
- **解锁动画（大繁至简 · 礼炮版，定稿）**：中间试过磨砂卡 + 进度环 + 挂锁分镜那版重动画、也试过 canvas 礼炮，最终收回到「整页雾蓝蹦出来 + 星星像礼炮一样散开」：
  - **页面**：`.mistfx > .ms-stage > .ms-bg`（`#DDE1F0` + 静态径向柔光）以解锁按钮中心为 `transform-origin`，360ms `scale .86 → 1.022 → 1` 轻弹出来；「雾蓝」`.78 → 1.06 → 1` 弹入（160ms 起）、「已解锁」淡入（340ms）；1900ms 加 `.out`，`opacity` 过渡 660ms 整页淡走；页面里没有任何静态星星；
  - **星星从「雾蓝」两字中心向四周散开**：起点取 `.ms-tx b` 的 `getBoundingClientRect()` 中心，360° 随机角度、46 颗（随 `fxScale` 在 12–64 之间缩放），10 色凹边四角星（`#C2BDE2 #CDBFE8 #B7A8E8 #8FA8DC #7E99DA #5475AC #B9C7EE #FFFFFF #D9D4F2 #A8BCEA`）；大小分三档、偏小：52% 是 6–12px 小碎星、30% 是 12–18px 中星、20% 是 18–26px 大星（最大不超过 26px）；轨道 58–248px、时长 720–1100ms、错峰 0–60ms，`cubic-bezier(.17,.67,.3,1)` 带一点抛物线下落并自转 0–150°，10% 淡入 / 55% 满亮 / 100% 淡出；
  - **流畅度（重点，三轮优化后的结论）**：
    1. 彻底不用 canvas、不用 rAF：每颗星是一个 `<i>`，背景是 10 张 64×64 的四角星 PNG data-URI（`mistWarmStars()` 用一张小画布画一次 + `toDataURL` 缓存，并用 `Image` 解码预热）；散开动画完全由 CSS `@keyframes` 驱动，只动 `transform` / `opacity`，主线程零逐帧计算；
    2. 关键坑：用 `var(--dx)` 之类变量驱动的 keyframes，浏览器没法下沉到合成线程，主线程仍要每帧重算（实测 UpdateLayoutTree 53.9ms，反而更卡）；改成**每颗星单独一条写死数值的 `@keyframes msK{i}`**（位移、旋转、时长、延迟全是字面量，注入 `<style id="msCss">`）后，才真正在合成线程跑；
    3. `mistPrewarm()` 在启动后 2 秒空闲时把星星图、keyframes、46 颗星 HTML 片段一次备好（缓存 `__mistHTML`）；打开设置页空闲 150ms 时 `mistPrepare()` 再把整棵雾蓝页 + 星星 DOM 预先挂好（stage `opacity:0`，8 秒没点自动撤掉）。点「点一下解锁」那一刻只剩给根节点加 `.run`（双 rAF 对齐起播），不建节点、不注样式、不触发布局；
  - `prefers-reduced-motion` 不放礼炮、只淡入淡出；老内核无 CSS 动画时直接显示整页；仍不自动切主题，收尾 `mistNudgeTheme()`。
- **桌面小组件适配雾蓝主题**：
  - 小组件三种尺寸（4×4 / 4×5 / 4×6）共用 `WidgetProvider.draw()`；`theme=wake` 走 `style=2` 分支，之前把卡片底色写成 `--surface` 的 `#F5F7FD`，和浅色主题的 `#FFFFFF` 肉眼几乎分不出来，看着像没适配；现在底色换成 App 里雾蓝主题的 `--bg` `#DDE1F0`，副文字 `#6B7794`，主文字 `#22283A`；
  - 今天那一列从「深色字 + 小圆点」改成雾蓝药丸（`#5B75BA` 圆角底 + 白色粗体星期字，高 16dp），一眼能看出是雾蓝；
  - 课程块保持按课程色向 `#F5F7FD` 混 66% 的柔和色（雾蓝分支原有逻辑）；浅色 / 深色分支不动；
  - 主题同步沿用 `pushWidgetData()`：启动 1.6 秒后推一次，切主题 / 明暗按钮后立刻推，其余改动 1.2 秒防抖；`MainActivity.pushWidget()` 写入 `SharedPreferences("widget")` 后调 `WidgetProvider.refreshAll()`。
- README 顶部截图更新：撤掉九节排满的课表与桌面小组件，换成唤醒风 / 极简墨线 / 纸质手账三种课表外观（`docs/grid-wake.png`、`grid-ink.png`、`grid-paper.png`）。

## 2.1.37
- 常见疑问（中英各一份）补齐这几版的新内容：
  - 「主题、强调色、语言、默认页面」一条：改成「渐变换色」，补雾蓝解锁（完成 30 件 → 进度满 → 点一下点亮）、唤醒风外观、桌面小组件跟随主题；课表外观由 4 种改为 5 种（补「唤醒风」）；
  - 关键词补 唤醒风 / 解锁 / 30 / 进度 / 点亮 / 小组件（英文补 wakeup / unlock / 30 / progress / widget）。
- 文档：README 的功能与「最近的更新」按阶段重写并补主题解锁、5 种课表外观、笔记置顶、默认页面；更新日志把 2.1.10–2.1.37 合并成阶段简述；PRODUCT.md / DEVELOPMENT.md 同步补这一轮的内容。

## 2.1.36
- **小猫卡片洗色改成不依赖 `@property` 的做法**：上一版用 `@property --mosswash/--tanwash` 让渐变里的变量插值，但 @property 要较新的 WebView，不生效时两块渐变仍然瞬变（深色下就是左上角先黑）。现在：
  - `.dogcard` 底色只留 `var(--surface)`（background-color 自然过渡），另加一层 `<div class="dwash">`（`position:absolute; z-index:-1`，父级 `isolation:isolate`）；
  - `.dwash::before` / `::after` 各自是「纯色 `background-color:var(--mosswash)/var(--tanwash)` + `radial-gradient` 遮罩（`mask-image`）」——遮罩是固定的黑/透明，颜色走 background-color，跟其它元素同一条 .28s ease 过渡，任何 WebView 都能渐变；删掉 @property 声明；
  - 实测逐帧采样：`.app` 底色、卡片 surface、苔绿洗色三者同一进度（如 108/116/109）。
- **恢复太阳/月亮旋转动画**：`theme-fade` 里 `body *{transition:… !important}` 把 `.td-hd .gear .ticon svg` 自己的 `transform .45s / opacity .28s` 盖掉了，图标改成瞬切；补一条例外规则让图标保留原过渡。
- 主题切换时 `save()` 推迟 40ms（`#tdTheme` 与 `#sTheme` 两处），让这一帧先把渐变画起来，重活不再把渐变整体往后拖。

## 2.1.35
- **各模块右上角设置按钮统一美化**：
  - 日程 / 任务 / 笔记 / 归档 页头里的圆形按钮原本是 `.ib`（34px、chip 灰底、2px 线宽），现在与「今天」页主题按钮同款：` .hd .ib ` 36px 白圆（`var(--surface)`）+ 1px `var(--sep)` 细边 + 柔影、图标 17px 线宽 1.7；雾蓝主题下柔影换冷调；
  - 设置齿轮换成更干净的 6 齿圆角轮廓（Heroicons cog-6-tooth），替换 `tdSet` 与 `bSet1~bSet4` 五处（bSet1 原来那条 path 还带着一段手改坏的坐标，线条糊成一团）。
- **修导入课表「让AI转」复制提示词时提示文案不对**：
  - 根因：文件里有两个同名全局函数 `copyText`，后面那个（复制下载链接用、写死「链接已复制，可以发到电脑上下载」）把前面带文案参数的 `copyText(txt,okMsg,failMsg)` 覆盖了；
  - 后面的改名 `copyLink`（#updCopy 调用处同步），带文案的 `copyText` 生效；`ciAiDone` 中文改为「提示词已复制，发给 AI 就行」，英文「Prompt copied — send it to your AI」；顺手去掉复制成功 toast 上那个无意义的「撤销」按钮。

## 2.1.34
- **桌面小组件跟随雾蓝主题**（`WidgetProvider`）：
  - `update()` 里原来只有「深色 / 浅色」两档（wake 被当成浅色 → 白底暖字），改成三档 `style`：0 浅色 / 1 深色 / 2 雾蓝；
  - 雾蓝配色：底色 `#F5F7FD`（同 `--surface`）、主文字 `#22283A`、次文字 `#76809C`；
  - 课程色块：雾蓝下用 `blend(col, #F5F7FD, 0.66)` 做冷白淡彩、文字 `blend(col, #1E2438, 0.58)`，不再是偏暖的纯白兑色；
  - `pushWidgetData()` 本来就带 `theme:S.settings.theme`（含 wake），切换主题 / 云雾蓝解锁后 `save()` 的防抖与 `mistUnlock()` 都会推一次，小组件会自己重画。

## 2.1.33
- **修主题切换时小猫卡片四角比中间先变黑**：`.dogcard` 的背景是两块 `radial-gradient(var(--mosswash)/var(--tanwash))`，CSS 的渐变（`background-image`）本身不能 transition，所以主题一换这两块（正好在左上角和右下角）是瞬变的，只有中间的 `var(--surface)` 在 280ms 里渐变，看着就是「四角先黑」。
  - 用 `@property --mosswash / --tanwash { syntax:'<color>'; inherits:true; ... }` 把这两个洗色变量注册成可插值的颜色，`html.theme-fade` 上给它们加上同一条 `.28s ease` 过渡，渐变每帧用插值后的颜色重算，和底色同步；
  - `theme-fade` 的 `*` 选择器原来只命中元素、不命中 `::before / ::after`，补上 `html.theme-fade body *::before/::after` 的颜色过渡（时间线的红点、日期小三角、卡片色条等伪元素也一起渐变）；
  - `.hsearch::after`（帮助页搜索条底边渐隐）和 `.ddlwrap::after`（今天页底部渐隐）原来是 `linear-gradient(var(--surface)/var(--bg), transparent)`，同样不能过渡，改成「纯色背景 + `mask-image` 渐变遮罩」，颜色走 background-color 就能跟主题一起渐变。

## 2.1.32
- **状态栏改成「页面自己画」**：不再用原生 `setStatusBarColor` 去同步颜色，而是把窗口铺到状态栏后面、状态栏透明，状态栏那一块显示的就是页面 `html / body / .app` 的背景本身——
  主题切换、切进唤醒风课表时它和页面走的是同一份 CSS 过渡，物理上不可能再出现「一截先变、一截后变」；
  - `MainActivity.onCreate`：`FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS` + `setStatusBarColor(TRANSPARENT)` + `LAYOUT_STABLE | LAYOUT_FULLSCREEN`；根视图/WebView 初始底色按 `ui.barDark` 取值，`barPaint()` 里同步根视图底色，启动那一瞬也不会闪白；
  - 新增 `Bridge.statusBarHeight()`（返回 dp），页面启动时写入 `--st`（CSS px）；`.hd / .nbar / .td-hd` 原本就用 `--st` 留白，这次补上课表页 `.gridwrap` 的 `padding-top:var(--st)`；
  - 状态栏图标深浅仍由原生控制（按底色亮度在过渡中段翻转）；底部导航栏继续用自绘 280ms 循环上色。
- 原因说明：前几版一直用原生 `setStatusBarColor` 逐帧改色，系统/ROM 对它的处理不受我们控制（ValueAnimator 会被动画缩放改速、逐帧调用也可能被系统合并成瞬变），所以总是和页面差半拍；改成透明后颜色只由页面一份来源决定。

## 2.1.31
- **状态栏变色动画改自绘，不再用 ValueAnimator**（`MainActivity` 里 `applySystemBars(int bg, boolean animate)` + `barStep` 逐帧循环）：
  - 系统设置里的「动画时长缩放 0.5x / 关闭动画」会把 ValueAnimator 的时长一起缩放甚至变成 0，状态栏就比页面快或直接瞬跳——这是「课表那条已经好了，主题切换还是不同步」的原因（浅↔深对比大，更明显）；
  - 现在用 `SystemClock.uptimeMillis()` 自己算进度：固定 280ms，同一条 `cubic-bezier(0.25,0.1,0.25,1)`（就是 CSS 的 ease，`barEase()` + `barBlend()` 逐通道混色），与页面 `theme-fade` 的 .28s ease 完全同一条时间线，不受系统动画设置影响；
  - 图标（白/深）不再在开头立即翻转，而是按当前底色亮度（`lum<0.5`）在过渡走到一半以后才翻（`barPaint` → `setBarIcons`），不会出现开头一瞬间白图标压在浅底上；
  - 中途再次切换（连点主题）：`barFrom` 取当前中间色、`barStep` 重排，仍然连贯。

## 2.1.30
- **状态栏 / 导航栏与页面背景过渡彻底对齐**（问题根源：页面里真正铺底色的 `.app` 与各 view 没有过渡，主题一换、或切进唤醒风课表时页面是瞬变的，只有原生状态栏在 280ms 里渐变）：
  - `.app` 加上 `transition:background-color .28s ease`，作为整页唯一的「底色执行者」常驻渐变；
  - `#v-today` 和唤醒风 `#v-grid` 的 `background` 改为 `transparent`（原来 `#v-grid` 显示瞬间就刷成 #DDE1F0，导致上半截状态栏还在渐变、下半截已经是蓝的）；
  - `.tabbar` 也加上 `background-color .28s ease, border-color, box-shadow` 过渡，切到唤醒风课表时底栏和状态栏一起变；
  - 主题切换：`applyTheme()` 在明暗 / 主题真的变化时给 `<html>` 挂 `theme-fade` 400ms，CSS 用 `html.theme-fade *{transition:background-color/color/border-color/fill/stroke/box-shadow .28s ease !important}` 让卡片、文字、边框、图标和底色同一条 280ms 曲线一起渐变（不是瞬切）；首次渲染不挂；
  - Android `MainActivity`：状态栏 ValueAnimator 换 `PathInterpolator(0.25,0.1,0.25,1)`（跟 CSS 的 ease 同一条曲线，不再一条快一条慢）；`applySystemBars()` 无参版本（系统切深浅色 / 配置变化）改成 animate=true 不再瞬跳；`onConfigurationChanged` 额外回调 `window.__syncBar()` 让页面按当前页重新报一次底色。

## 2.1.29
- **设置页改回原来的平铺样式**（上一版整组折叠看着怪），只保留一处优化：
  - 「桌面小组件」从独立一组并进「课表」卡片末尾（`.subcap` 小标题 + 原来的状态行和说明，DOM 里把卡片内容挪过去后删掉原来的标题和卡片）；
  - 「时间轴」单独做成可折叠一组（`.sg[data-sg="tl"]`，默认收起，状态记在 `setOpen.tl`），其他组全部恢复原来的 `.sgh` + `.card` 平铺；
  - `settingsGroup()` 换成 `settingsTidy()`，`openSettings()` 不再需要参数。
- **彩蛋：长按「关于」里的版本号 2.5 秒 → 重置雾蓝解锁状态**（`bindMistReset`，只重置 `mistUnlocked/mistHinted`，已记录的完成进度保留），方便回到未解锁状态看效果；重置后下次启动或打开设置就会重新出现提示 / 就绪条 / 点亮动效。

## 2.1.28
- **设置页改成按组折叠**（`settingsGroup(sh)` 在打开设置后把现有的「小标题 + 卡片」重组成 `.sg` 分组）：
  - 8 组：外观 / 时间轴 / 课表 / 桌面小组件 / 提醒 / 工具 / 数据备份 / 关于，每组一行可点的标题条（组名 + 一句说明 + 箭头），点一下展开再点收起；
  - 默认只展开第一组「外观」，其余收起，打开设置基本一屏能看到底；展开状态记在 `S.settings.setOpen`，下次打开保持；
  - 从雾蓝提示「去看看」进来时 `openSettings(0)` 会强制展开外观组并滚到顶部。
- **已满足 30 件的老用户进来也有小惊喜**：`mistInit()` 发现未解锁但已满 30 件且没提示过时，1.8 秒后弹「已经完成 30 件事，雾蓝主题可以点亮了 · 去看看」，仍然要自己点一下才点亮；只提示一次。
- **修「雾蓝」两个字被折断**：`.seg button` 加 `white-space:nowrap`，主题行里分段按钮的内边距略收（6px 10px），未解锁带小锁的单行显示不被截断。

## 2.1.27
- **雾蓝主题改成解锁制：累计完成 30 件事才能点亮**（只锁外观，任务、课表、笔记、提醒全都不动）：
  - 计数 `S.settings.mistSeen`：键是「任务 id @ 完成那天的日期」。勾掉一条记一件；同一条取消再勾不重复（同一天同一个键）；每天 / 每周 / 每月的周期任务每一轮是新的一天，各算一件；老版本已经勾完的任务在 `mistInit()` 里按 `doneAt` 日期补记，完成过的事项不会因为清归档而掉进度（记录只增不减，除非清空所有数据）；
  - 老用户（升级前已经勾完 ≥30 件，或正在用雾蓝）打开即满进度 / 直接视为已解锁；
  - 设置 → 主题：未解锁时「雾蓝」按钮变灰带小锁（`.seg button.lk`），主题行改成上下两行，下面新增进度条 `.mstrow`（「雾蓝主题 · 完成 30 件事解锁」+ `12 / 30` + 蓝紫渐变细条）；点灰按钮提示「再完成 N 件事，就能点亮雾蓝主题」；
  - 进度满：进度行变成可点的 `.mstrow.ready`（「雾蓝主题可以点亮了 · 点一下解锁」，accent 柔光 + 呼吸动画），雾蓝按钮变强调色（`.rdy`）；点它或点按钮即解锁；
  - 解锁动效：整屏铺一层雾蓝底色 #DDE1F0 + 居中「雾蓝 / 已解锁」，约 0.3s 后真正切到雾蓝主题（`applyTheme` + `pushWidgetData`），2s 淡出；
  - 做任务时不知不觉跨过 30：在完成动画之后 0.9s 弹一条 toast「已经完成 30 件事，雾蓝主题可以点亮了」+「去看看」按钮（直达设置），每条用户只提示一次（`mistHinted`）；
  - `applyTheme()` 兜底：主题是 wake 但还没解锁时按 auto 渲染；
  - FAQ 中英各加一条「雾蓝主题怎么解锁？」，顺手把「笔记怎么置顶」里已经删掉的「编辑页置顶按钮」说法修正。

## 2.1.26
- **应用内确认框 `appConfirm()`**，替换掉所有系统 `confirm()`（WebView 里系统弹窗会顶着一行「网址为 https://app.local 的网页显示」，又丑又像网页）：
  - 新增 `.cfmbd / .cfmbox` 居中卡片 + 底部两个圆角按钮，全部用主题变量（`--surface / --text / --text-2 / --chip-2 / --accent / --red`），
    浅色（暖白）、深色（深棕）、雾蓝（冷白）、自动跟随系统四种状态自动统一；深色下主按钮文字压深（#17140F）保证对比度；
  - `appConfirm({title,msg,ok,cancel,danger}).then(ok=>…)` 返回 Promise，`danger` 用红色主按钮（清空类操作）；
  - 笔记未保存提示改成：标题「还没保存」，按钮「不保存 / 保存」（中英双语），不再有长句和网址；
  - 一并替换：归档删除单条、清空归档、恢复备份、清空所有课程、清空所有任务和设置（全文件 `confirm(` 计数归零）；
  - 返回键：确认框开着时按返回只关掉弹窗（`cfmDismiss()`），不替你选、也不退出编辑页；关掉后仍在笔记里，可继续改。
- **修一个笔记编辑页的坑**：全局键盘快捷键（1/2/3/4、t、n、v）原来只在 `input/textarea` 里屏蔽，笔记正文是 contenteditable，
  打「10月:366」里的 1、3 会被当成切页快捷键直接跳走笔记；现在 `S.view==='note'` 时整页不响应这些快捷键。

## 2.1.25
- **笔记编辑改成手动保存**（原来 600ms 自动写盘，右上角却还有「保存」按钮，两者打架）：
  - 去掉 `queueNote()` 里的 `setTimeout(flushNote, 600)`；`queueNote()` 只标 `noteDirty=true`、刷新顶部状态；
  - `updNoteMeta()` 未保存时显示「· 未保存」，保存后「· 已保存」（1.6 秒后回到只有字数）；
  - 「保存」按钮才调 `flushNote()` 写入 `S.notes` 并 `save()`；
  - 离开编辑页（返回按钮 / 工具栏「完成」/ 系统返回键 → 统一走 `closeNote()`）：有未保存改动先 `confirm()`，
    确定＝保存，取消＝放弃；空白草稿仍会被自动丢掉；
  - `setView()` 离开 note 视图不再自动 `flushNote()`；工具栏「完成」只收键盘；「转为任务」直接读编辑框当前内容，不再顺手保存。
- **去掉笔记编辑页顶部的「置顶 / 取消置顶」按钮**（`#nPin`、`syncNotePinBtn` 一并删掉）；
  置顶仍在笔记列表卡片右上角图钉操作，可置顶多条。

## 2.1.24
- **笔记支持同时置顶多条**（数据本来就是每条各自 `pin`，这次把入口和状态做全）：
  - 笔记列表：每张卡片右上角常驻图钉按钮 `.npinbtn`（原来只有已置顶才显示图标），点它切换这一条的置顶、再点取消，
    不影响别的置顶笔记；置顶态 `.on` 用强调色 + `--accent-soft` 圆底。
  - 笔记编辑页顶部新增「置顶 / 取消置顶」按钮 `#nPin`，`openNote()` 里用 `syncNotePinBtn()` 同步文字和颜色。
  - 排序不变：置顶的都排最前，它们之间按最近修改，其余接后面。
  - 顺手修：`togglePin()` 原来把 `notePinHit` 也写了，导致点完图钉 600ms 内点卡片会被当成"刚长按过"而不打开；
    现在只有长按路径写 `notePinHit`。
  - 常见疑问中英各加一条「笔记怎么置顶？能同时置顶多条吗？」。

## 2.1.23
- **雾蓝主题的「白」压一压**：`--surface` 从纯白 `#FFFFFF` 改成带蓝的冷白 `#F5F7FD`，`--surface-2` → `#EBEFF9`；
  `--mosswash / --tanwash` 调深一档（`#E2E8F5 / #EAE6F3`），`--tabbar` 改 `rgba(240,244,253,.92)`。
  卡片（`tcard / item / acard / ncard`）、人物卡 `.dogcard`、弹窗 `.sheet`（设置、常见疑问、任务编辑、日历）、
  按钮 `.gear / .tabbar / .bubble` 都走 `var(--surface)`，一处改动全部跟着变，不再刺眼。
  （非雾蓝主题不受影响：`--surface` 仍由各自的 `:root` 定义。）

## 2.1.22
- **雾蓝主题全面再去暖**（照着深浅色那样把卡片/配色一起换掉）：
  - 精力条：`.e-bar i` 金色渐变 `#DCC39A→#B08F62` 换成蓝紫渐变 `#A8BCEA→#6C85C8`（低精力 `#E2A8A8→#C98185`），
    指针 `#C08A4E` → `#7C93CE`，内阴影换冷调；`.e-note .plan` 棕灰 `#6B6152` → `#4D5675`、`.heavy` `#B87C3C` → `#A56B3A`；
  - 阴影统一：`.dogcard / .tcard / .item / .tabbar / .bubble / .td-hd .gear / .finput / .langpick button` 的暖棕投影
    `rgba(96,84,64,…)` 换成冷调 `rgba(34,46,86,…)`；`.tabbar` 底色改 `rgba(248,250,255,.9)`；`.faqitem mark` 高亮改蓝；
  - JS 调色板按主题分冷调版：`TD_COLORS_W`（今天页任务卡左侧色条，原来橙棕/金/橄榄 → 青蓝/蓝紫/海蓝）、
    `MARK_COLORS_W`（周期任务标记）、`PC_W`（日程分组色）、`MOODS_W`（情绪标签，摆烂灰改冷灰等）；
    分别用 `tdColorOf(t)` / `periodMark` / `moodCol(i)` 取值。
  - 优先级（高=橙 / 急=红）和「现在」红线属于语义色，保留原意，只把雾蓝里的橙红微微调冷（上一版已做）。
- **唤醒风课程块别太浅**：`wakeTint` 浅色亮度 `L .70 → .64`，饱和度 `clamp(s*1.2+.08, .40, .68)`（原来 .42~.72 / L .70）。

## 2.1.21
- **新增第 4 个主题「雾蓝」**（设置 → 外观 → 主题：自动 / 浅色 / 深色 / 雾蓝）：
  - 定位：冷调浅色，底色取课表「唤醒风」同一块 `#DDE1F0`；原来的「浅色」是偏暖米白 `#FAF8F3`，保持不变；
  - CSS：新增 `:root[data-theme="wake"]` 一整套变量（surface 白、text `#22283A` / `#525C7A` / `#76809C`、
    sep/grid/chip 用冷调 rgba(34,46,86,…)、donesoft `#DFE9EC`、mosswash/tanwash 也调冷）；head 首屏底色加 `html[data-theme="wake"]`；
  - 把 6 处「系统深色才生效」的规则（`@media (prefers-color-scheme: dark)` 里的 `:root:not([data-theme="light"])`）
    都加上 `:not([data-theme="wake"])`，否则系统深色时雾蓝会被覆盖成深色；
  - JS：`applyTheme()` 里 `eff` 对 `wake` 按 `light` 算（`data-mode="light"`），`theme-color` 写 `#DDE1F0`；
    `syncSystemBar()` 在雾蓝主题下全程给原生 `#DDE1F0` 底色；
  - Java：`WidgetProvider` 里 `wake` 按浅色画桌面小组件；
  - FAQ（中英）主题说明补上「雾蓝」并加搜索词（雾蓝 / 浅蓝 / 冷色 / mist blue）。

## 2.1.20
- 删掉「实体卡片」描述里被圈住的「现在这种：」（英文同步去掉了 "The current look: "）。
- **唤醒风卡片配色还原**：之前直接用课程原色（L 42~54%），比 WakeUp 的粉彩（截图量到 L 64~80%、S 40~78%）深了一截。
  新增 `wakeTint(hex, dark)`：课程色转 HSL，浅色 L 固定 70%、S = clamp(S*1.25+0.10, .42, .72)；深色 L 42%、S = clamp(S, .30, .55)。
  结果写进 `--cc-wake / --cc-waked`，wake 外观的 `.gc.has` 用它们做底色（不再直接用 `--cc`）。
  白字加 1px 淡阴影（rgba(16,28,62,.16)）提可读性，地点/老师透明度 .88 → .92。

## 2.1.19
- **修「笔记保存后换行全没了」**（歌词笔记被压成一整段）：
  - 根因在 `cleanHTML()` 末尾那段：本来只想拆掉「颜色被取消后剩下的空 `<font>`」，写成了
    `if(!keepColor && !keepAlign){ 展开子节点、删掉自己 }`——没限定标签，`div / p / b / i / br` 全被展开，
    换行、粗体、斜体、`<br>` 全没了。现在限定 `if(tag==='FONT' && ...)`。
  - 实测：编辑器 `第一行歌词<div>第二行歌词</div><div><br></div><div>第三行</div>` 保存 → 刷新 → 重开，
    内容原样保留。（已经压平的旧笔记无法自动恢复。）
- 唤醒风描述里删掉「（复刻 WakeUp）」。
- **唤醒风与状态栏 / 底栏协调**（不加第 4 种主题，做成跟着课表页自动切）：
  - CSS：`html.grid-mode[data-gskin="wake"]` 下把 html / body / `.app` 底色换成 `#DDE1F0`（深色 `#1A1E2B`），
    `.tabbar` 改成半透明白（深色半透明深蓝），底栏不再露米白；
  - JS：新增 `syncSystemBar(dark)`，课表页 + 唤醒风时调 `AndroidBridge.setSystemBarColor('#DDE1F0' / '#1A1E2B', dark)`，
    其余情况回落到 `setSystemBar(dark)`；在 `applyTheme / setView / applyGridSkin` 里都调；
  - Java：`Bridge.setSystemBarColor(String hex, boolean dark)` + `applySystemBars(int bg, boolean dark, boolean animate)` 重载。

## 2.1.18
- **课表外观按钮对齐 + 图标打磨**：
  - `.gskin` 绝对定位的 `top:50%` 跟 flex 内容盒中心差 3px（`.gbar` 的 padding 是 2px / 8px），改 `calc(50% - 3px)`；
    另加 `padding-bottom:2px`，让 SVG 与 `‹ ›` 字形的光学中心一致。实测 `#gSkin / #gwPrev / #gwNext` 的 cy 都是 20.9。
  - 图标换成 Lucide 风格的调色板路径（4 个 r=1.2 的颜料点），线条顺滑、无断点/畸形。
- **新课表外观「唤醒风」（wake）**：照用户给的 WakeUp 截图复刻：
  - 底色：浅 `#DDE1F0`，深 `#1A1E2B`；
  - 课程块：纯课程色 body + 1.5px 白描边 + 1.5px 内圈浅描边（`inset 0 0 0 1.5px rgba(255,255,255,.38)`），圆角 7px，白字左对齐，
    空网格隐藏（`.gc` 透明无框），节次列数字改深色大字；
  - 深色版描边降到 `.30 / .14`；外观选择面板加第 5 项（带缩略预览 `.gsk-pv.pv-wake`）。

## 2.1.17
- **新增「打开时的默认页面」**（设置 → 外观 → 打开时的默认页面）：五个模块（今天 / 日程 / 任务 / 笔记 / 课表）任选，默认「今天」。
  - 存 `S.settings.startView`（`DEF` 补默认 `today`，`load()` 的 `Object.assign({},DEF,raw.settings)` 自动带到老数据）；
  - 启动时 `setView(...)`：URL 参数 `?view=` 优先，其次 `S.settings.startView`，非法值回退 today；白名单补上 `grid`。
- **新增「课表外观」4 种**（课表页左上角调色板按钮 `#gSkin` → 底部面板选择）：
  - `solid` 实体卡片（默认，原样）；`paper` 纸质手账；`ink` 极简墨线；`sticky` 便签贴纸；
  - 实现：`S.settings.gridStyle` + `html[data-gskin]`，CSS 覆盖 `.gc.has` 的内联底色（`!important` 吃 `--cc-l / --cc-d`）；
    `renderGrid()` 给每个课程块加 `--cc / --cc-l / --cc-d`，`mixHex()` 把课程色按 86% / 78% 兑进纸色（浅 #FAF8F3 / 深 #211D16）；
  - 选择面板里每项有缩略预览（`.gsk-pv.pv-*`）和说明；点选即时重绘 + 存盘，刷新后保持。
- 常见疑问（中英）「主题、强调色、语言…」一条补上「打开时的默认页面」「课表外观」的解释和搜索词（搜「课表外观」「默认页面」都能命中）。

## 2.1.16
- **「自动」主题（跟随系统）查缺补漏**：
  - 监听系统深浅色变化原来只绑了 `MediaQueryList.addEventListener`。iOS 13 及以下、旧 WebView 只有
    `addListener` —— 这类设备选「自动」后系统切深浅色页面不会跟（只能重开）。现在两种都绑；
  - `matchMedia('(prefers-color-scheme: dark)')` 提到全局 `mqDark` 保存引用，不再每次调用新建一个丢掉；
  - `visibilitychange` 回到前台时补调一次 `applyTheme()`（后台期间系统切过深浅色、change 事件没送到也能纠正）；
  - `applyTheme()` 里同步 `documentElement.style.colorScheme = eff` —— 原生控件（日期/时间选择、滚动条、输入框）
    跟实际主题走；此前固定浅色 + 系统深色时，这些控件还是深色的；
  - 今天页右上角快捷切深浅色的提示语走 `T()` 中英适配（原来英文界面也弹中文）。
  - Java 侧 `applySystemBars(dark, true)` 在 `barTarget==bg` 时直接跳过，回前台这次调用不会打断正在跑的过渡。

## 2.1.15
- **修「浅色模式下状态栏还是黑的」**：`MainActivity.applySystemBars()` 只看系统的 `uiMode`（深色/浅色），
  应用里选的主题它不知道。现在：
  - Java：拆出 `applySystemBars(boolean dark)` 重载，`Bridge` 加 `setSystemBar(boolean dark)`（`runOnUiThread`）；
  - JS：`applyTheme()` 末尾调 `nativeApp().setSystemBar(eff==='dark')`，应用里切主题状态栏/导航栏立刻跟着变
    （浅色 #FAF8F3 + 深色图标，深色 #14120E + 浅色图标）。
- **动画强度滑杆重做**：原生 `input[type=range]` 点轨道任意位置就会跳值，滑设置页时经常误触。
  换成自己画的滑杆（`.fxs` 轨道 + `.fxs-t` 圆点）：
  - 只有 `pointerdown` 落在圆点上才开始拖（`setPointerCapture`），轨道上点、划都不响应；
  - 支持 PointerEvent（现代 WebView / iOS Safari）与 touch 两套，`touch-action` 保证正常上下滚动；
  - 拖动中实时改 `fxScale`，松手 `save()` 并播一次预览。
- **修「切换深浅色时，顶部状态栏和页面不同步」**：
  - 根因一：页面背景有 `.28s` 的 CSS 过渡（`html,body{transition:background-color .28s}`），
    原生状态栏却是瞬时换色，一边渐变一边瞬切。现在 Java 用 `ValueAnimator` + `ArgbEvaluator`
    在 280ms 内把 `setStatusBarColor / setNavigationBarColor` 从当前色插到目标色，与 CSS 对齐；
    图标深浅（`SYSTEM_UI_FLAG_LIGHT_STATUS_BAR / LIGHT_NAVIGATION_BAR`）仍立即切换。
  - 根因二：`onConfigurationChanged` 调的 `applySystemBars()` 又按系统 `uiMode` 算深浅色——
    在系统里切深浅色时会把状态栏改回系统色，而应用里选的是固定主题、页面没变。
    现在 `setSystemBar()` 把最后一次主题写进 `SharedPreferences("ui").barDark`，
    `applySystemBars()` 优先读它；`onCreate` 启动时也直接沿用上次的深浅色，不会先闪一下系统色。
  - 无变化时不重设（记 `barTarget`），切强调色等重复调用 `applyTheme()` 不会打断正在跑的过渡。
  - 顺带：`applyTheme()` 把 `theme-color` meta 直接写成目标底色（原来读 `getComputedStyle(body).backgroundColor`，
    渐变途中取到的是过渡中间色，iOS Safari 地址栏会跟着歪）。

## 2.1.14
- **日程页的「完成情况」也排除跳过的周期任务**：`dayTaskList(iso)` 顶部加 `if(t.skip&&t.skip[iso]) return;` ——
  日程页头部的进度条（`0 / N`）、副标题「N 个待办 · 完成 M 个」、`dayStat/dayRate/streak`、
  点进度条打开的近 7 天统计，全部跟着 `dayTaskList` 走，一处改完全部一致。
  实测：3 个周期任务今天全跳过 + 1 个普通任务 → 日程页 `0 / 1`，不再显示「0 / 4」。
- README 顶部的课表截图换成实机截图（`docs/grid.png`，780×1716）。

## 2.1.13
- **修「周期任务跳过之后，今天页面还在」**：
  - 根因一：`normalize()` 在加载时没有保留 `skip`（顺便 `ovr`「这一次改时间」也没保留）—— 每次重开 App 跳过就丢了。
    现在按日期校验后原样保留。
  - 根因二：`todayTasks()` / `anytimeOn()` 对「无时间的周期任务」和 list 里的日期任务没有查 `skip`；
    `onDay()` 的 isSched 分支同样没查。全部补上。
  - `planEnergy()` 顶部加 `if(t.skip&&t.skip[d]) return;` —— 跳过的今天不算计划精力；
    `energyLeft()` / `energyOnDay()` 走 `todayTasks()`，自动排除。
- **跳过之后还能找回来**：「任务」页（筛选 → 周期任务）里该条标出「今天已跳过」，
  点开编辑弹窗会多一行「今天这一次已跳过 · 恢复这一次」。
- 实测：跳过前 计划 −27 → 跳过后 −16（正好少掉那条 11 精力），刷新后仍不出现，
  恢复后回到 −27、今天页重新出现。

## 2.1.12
- **修「点常见疑问弹出 `[object PointerEvent]`」**：`openHelp(presetQ)` 上轮加参数后，
  首页那个按钮是 `addEventListener('click', openHelp)` 绑的，点击事件对象被当成了搜索词。
  现在 `openHelp` 只认字符串参数，事件对象直接忽略。
- **完成动画的性能优化**（查了 MDN《优化 canvas》和 web.dev 那套：只动 transform/opacity 走合成层、
  离屏精灵 drawImage、取整坐标、质量降级）：
  - **任务块的完成动画**：原来 `donePop` 关键帧里同时动画 `background` 和 `box-shadow`——
    这两个每帧都要重绘（尤其 box-shadow 的大半径模糊），是「勾任务时卡一下」的主因。
    现在只动 `transform: scale()`，外扩那一圈改成伪元素 `::after` 的 `opacity + transform` 动画。
  - **设置里选完动画、关掉设置还卡**：`closeSheet()` 现在先 `fxStop()` 再隐藏画布；
    动画播完自动把 `#cf` 设为 `display:none`，平时不占合成层。
  - **星星 / 泡泡**：每颗星、每个泡泡的颜色是固定的，改成**离屏精灵**（画一次 64/96px 的小画布），
    每帧只 `drawImage`；坐标 `Math.round` 取整（避免亚像素抗锯齿）；泡泡不再每帧拼 rgba 字符串。
  - **彩带**：不绕中心旋转（去掉每粒子一次变换），用高度随 cos 收缩模拟翻转，直接 `fillRect`。
  - **自动降级**：任何一帧超过 33ms 连续 4 次，就把粒子数砍掉 4 成，卡的时候自己退让。
  - 实测 200% 强度下三种动画都是 16.7ms/帧（60fps）。

## 2.1.11
- **修「昨天勾掉的子任务，今天精力 95 不是 100」**：子任务原来只记 `done` 不记哪天，
  新的一天 `energyLeft` 还会把它算进来。现在子任务多一个字段 `d`（完成日期 YYYY-MM-DD），
  勾的时候写今天、取消清空；`energyLeft` / `energyOnDay` 都改走 `subDoneEnergyOn(t, iso)`，
  只认 `d === 当天` 的那几项。老数据没有 `d` 的不算进今天（升级后当天精力回到 100）。
- **画星星 / 泡泡卡顿的优化**：
  - 画布分辨率从 `devicePixelRatio`(通常 2) 降到 1 —— 412×915 的屏每帧清屏面积从 82 万像素降到 38 万（1/4）；
    画布尺寸只在真变时重设（每赋一次 `cv.width` 就重建整个位图）。
  - 去掉每帧的 `ctx.save()/restore()` 与 `translate/rotate`：彩带的四个角自己算，星星的旋转直接算顶点。
  - 预设颜色字符串（泡泡不再每帧拼 `rgba(...)` 字符串）。
  - 粒子数：星星 26→18、泡泡 22→14、彩带 70→46（100% 强度下）。
  - headless 实测平均帧间隔 16.7ms（60fps），无掉帧。
- **新增「动画强度」**（设置 → 外观 → 完成动画下面）：50% ~ 200% 滑杆，默认 100%，
  同时影响粒子数量、大小、飞散速度；松手存 `settings.fxScale` 并立刻预览一次。
- **版本/WebView 信息移回「关于」卡片外面**（页面最底部居中），不再并进卡片里。

## 2.1.10
- **设置页重排**：以前每个模块只有一句「标题 + 说明 + 控件」，一屏塞六个标题，看不出谁跟谁是一组。
  现在按组排（外观 / 时间轴 / 网格步长 / 课表 / 桌面小组件 / 提醒 / 工具 / 数据备份 / 关于）：
  灰色小组名 → 圆角卡片 → 卡片下面一句说明。主题、语言、强调色并进同一张卡；
  「桌面小组件」组的标题原来误用了「填第 1 周周一的日期」（hintTerm），现在归位到课表组的说明；
  删除全部数据收进数据组末尾；常见疑问、检查更新归入「关于」。
- **检查更新提示**：`正在检查…` → `正在检查…这需要一点时间`（网络慢要好几秒，免得用户以为没反应反复点）。
- **子任务开始消耗精力**：一个任务的总精力（energyCost）在子任务之间平摊，余数从前往后一人多 1 点。
  勾掉一个子任务就扣掉它那份；**全部勾完，这条任务自动完成**；反过来取消一个子任务，任务退回未完成。
  整条任务直接勾完成时，子任务一并勾上（忘了勾子任务也能算）；取消也一样一起放开。
- **子任务精力可自定义**：编辑任务时点子任务右边的数字就能改，其余没定的自动重新平分剩下的；
  上限是「总精力减去别人已经定下的」；全部定完却合计不平时，差额补到最后一项。
  数据存在子任务自己的 `e` 字段上，没设过的保持「跟随平摊」。
- **子任务不用进详情才能勾**：任务页的卡片、日程列表、今天页卡片、任务详情页都会列出子任务，
  点一下直接勾（「-7」这种数字就是这一项扣多少精力）。
- 常见疑问和首次引导里「子任务不占精力」的说法同步改掉（中英各一份）。
- **设置页第二轮整理（按实测反馈）**：说明文字不再作为组外的一段小字飘着，
  全部收进对应那一行下面（`.row .lbl .rs`）；删掉 8 段 `.sgnote`；组间距收紧、行高收到 42px，
  整页高度 2133 → 2027px；版本/WebView 信息收进「关于」卡片；通知检查底部的
  「查看排查步骤」整行收进卡片。
- **新增「完成动画」设置**（设置 → 外观）：彩带 / 星星 / 泡泡 / 关闭，默认彩带。
  点一下选项立刻预览；存 `settings.doneAnim`。三种都画在同一张 `#cf` 画布上
  （`playDoneFx` 分发 → confetti / fxStars / fxBubbles）；记住最后一次点屏坐标
  `__lastTap`，没有明确坐标的调用从点击处放。
- **子任务完成也播动画**：原来只有今天页整条勾完成有彩带；现在任务页、日程列表、
  今天页、详情页里勾掉一个子任务都会在勾的位置放一次。选「关闭」就完全不播。
- 常见疑问新增「完成动画有哪些？不想看怎么关？」（中英各一条），
  并把「完成动画」挂进搜索别名。
- **中英常见疑问对齐**：中文 66 条 / 10 组，英文原来 65 条 —— 课表组少了「作息一节一节填太慢」「列表里没有我的学校」「换了学校 / 换校区」3 条，已补英文；
  另修一条历史坏结构（`How do I import my schedule?` 的正文错位到 `Can I see the whole semester` 那一条里，导致两题都读不通）。
  现在两边逐组条数一致，并用脚本校验过每条都是 `[标题, 正文]` 的正常结构。
- 设置页「已导入课程」的「N 门」改为右对齐（原来 `.lbl` 左对齐，挤在中间）；实测右边缘与同卡片其它行一致（382px）。
- 通知检查底部的「收不到、不准时怎么排查」不再是打开常见疑问首页：`openHelp(presetQ)` 支持预置关键词，
  点它直接跳到常见疑问并带出「通知不准时」的搜索结果（英文版预置 `came late`），首条就是
  「到点了没响、通知不准时怎么办？」。

## 2.1.0
- **课程块外观定稿**：采用「立体卡片」方案——上面提亮、下面压暗做出体积，
  外面一道落影让它浮在网格上。纯色太平、只加投影又发灰，两层叠起来才有实体感。
  圆角 10px，块内文字从顶部起排：课名 / @教室 / 老师（跨两节以上才显示）。
- **课表整体重排**，一屏固定 8 节：
  - 行高按 `(可视高度 - 表头) / 8` 算，12 节的课表也是一屏 8 节，其余往下滚。
  - 时间列单节显示（1、2、3…），每节下面是开始和结束时间；列宽 30~36px，
    宽度让给课程列。
  - 日期栏和第一节之间留 18px 呼吸，时间列内容靠上对齐。
  - 没课区域是一层极淡网格（透明度 0.05），能看出节次但不抢眼。
  - 左右滑动跟手，松手按位移翻周；行高变量挂在轨道上，反复切周也不会退回小格子。
- **课名超过 6 个字就不再显示老师**：块只有 50px 宽，六个字已经要占三行，
  再叠一行老师会挤成一团；四个字的课照样显示老师。
- **常见疑问新增「设置里的每一项」12 条**（中英各一份），把设置页每一块
  逐项讲清楚，重点是「网格步长」——写明白它是拖时间的吸附刻度，以及到底要在
  「日程 → 时间轴模式 → 按住卡片上下拖 / 按住下边缘拖」这里才用得上。
- 常见疑问的搜索改成多关键词：按空格拆词、几个词都命中才显示，
  另给每条挂了口语别名（搜「网格补偿」「吸附」「拖」都能落到网格步长）。
- **常见疑问的搜索重做**：不再是「命中就露出来」，改成按相关度排序 ——
  标题 > 口语别名 > 所属分组 > 正文，一次只铺 15 条，多出来的点「全部展开」。
  搜「课表」第一条就是课表模块的答案，不会再让正文里偶然提一句「导入课表」的
  权限说明排到最前面。
- 输入法拼音还没上屏时（打 kebiao 那阵）不再触发搜索，不会一直闪「没找到」。
- 命中处标黄色，每条上方标出它属于哪个分组；第一条整条展开，其余先折 4 行，
  点一下看全。
- 搜不到时给一排常用词（课表 / 网格步长 / 精力 / 提醒 / 备份…），点一下直接搜。
- 英文另做一套：去掉 how / do / i 这类词，按整词匹配，不做字符二元组
  （原来搜 grid step 会把 31 条「表格 + 步骤」全命中）。
- 这一版把 2.0.76 以来课表模块的所有改动收拢，作为 2.1 的基线。

## 2.0.94
- 课程块文字改成**顶部起写**（原来垂直居中，块变大之后上面空一片）。
- 块内补齐信息：课名 → `@教室` → 老师（跨两节以上才显示老师，单节的块放不下）。
- 质感换了个方向：WakeUp 的底子不是阴影，是**背景渐变**（左上亮、右下沉）+ 一道上沿高光。
  外投影反而把卡片衬得发灰，去掉了；内联背景从 `background` 改成 `background-color`，
  让 CSS 的渐变层能叠上去。

## 2.0.93
- 修「滑几次周，行高又变回原来那种小格子」：
  行高变量原来只设在当前那一片 `.gg` 上，切周时会新建一片做平移，新片拿不到变量就掉回默认值。
  现在设在轨道 `.gtrack` 上，两片都继承。实测连滑 6 次，行高稳定在 93px。
- 课程块加细节：三层光影（外投影、内上高光、内下暗边）+ 半透明描边，
  块变大之后不再是一块死板的纯色。试过左侧亮条和顶部渐变，反而像污渍，去掉了。
- 文字配大块：课名 12.5 → 14px，教室 9.5 → 10.5px；节次号 13 → 13.5px，时间段 8 → 8.8px，
  时间列跟着 26 → 30px。

## 2.0.92
- 修「第 8 节只到屏幕中间」：行高原来是按**总节数**均分屏幕，
  12 节的课表每行只剩 58px，第 8 节就停在中间了；只有 8 节课表时才正好铺满。
  - 现在固定按 **8 节** 算行高（`(可视高度 - 表头) / 8`，下限 46px），
    不管课表有 8 节还是 12 节，一屏都是 8 节的高度，多出来的节次往下滚。
  - 12 节时行高从 58px 提到 93px，课程块明显变大，第 8 节正好压在底部导航栏上方。

## 2.0.91
- 时间列再收紧：55px → 26~32px（跟着屏宽走）。
  列宽 55px 而内容只有 18px，居中后左右各空 17px，那两片空白纯属浪费；
  现在只剩 4px 边距，省下的宽度全给 7 个课程列（每列 49 → 53px），课程块明显变宽。
- 两位数节次号（10、11）实测能完整放下，没有被截断。

## 2.0.90
- 时间列回到**单节**：1、2、3、4……每节一行，每行下面是这一节的开始和结束时间。
  一大节其实就是「第 1 节 + 第 2 节」，写「1」再配一行「08:00-08:45 / 08:55-09:40」
  反而绕；现在跟参考图一样，每节各占一行。
- 课程块仍然**跨两行合并成一大块**（grid-row 从 j1 到 j2），视觉上还是一整块，没有变碎。
- 没课的地方仍按一大节合并画格，不会退回一片细碎小格。
- 行高改成单节的量级（48~70px，跟着屏宽走），两节连上就是 166px 的块。

## 2.0.89
- 时间列按 WakeUp 的规矩改：**一大节下面列出这一格里两个小节的完整时间段**，
  比如第 1 格里是「08:00-08:45 / 08:55-09:40」。
  上一版只给了大节的首尾（08:00 / 09:40），中间那一节的时间就丢了。
- 时间列加宽到 52~64px（跟着屏宽走），字号 7.5 → 8px，两行时间段之间留 1.4 倍行距，不再挤在格线上。

## 2.0.88
- 日期栏和第一节之间补上呼吸空间：表头行从 29px 加到 43px，文字贴顶，下面空出 18px。
  之前只留 1px，日期和课程块顶在一起，看着像同一个东西。
- 时间列改成**靠上排列**（对齐 WakeUp）：数字在格子顶部、两行时间紧跟其下，下方留白；
  原来是垂直居中，整块浮在格子中间，和右边课程块的位置对不上。

## 2.0.87
- 时间列左侧只写大节序号 **1、2、3、4**，不再写成 1-2、3-4。
  一格就是一大节，序号按格数走，跟参考图那种「单数字 + 开始/结束时间」的排布一致。
- 时间列从 36~46px 收到 32~40px（数字只要 7px 宽），省下的宽度给 7 个课程列。

## 2.0.86
- 去掉日期栏下方那条空白：表头行原来套用了「一大节」的行高（109px），
  内容只有 20px，下面白了一大条。现在表头单独定高 29px，与第一行之间只剩 1px 缝。
- 课表撑满一屏：行高改成 `minmax(一大节高度, 1fr)`，
  课少的周（4 行）自动把剩余高度均分下去，课多的周维持 96px 下限往下排、超出滚动。
  之前 4 行的周只占 468px，下半屏是空的；现在撑到 711px。
- 时间列加宽到 36~46px（跟着屏宽走），「1-2」宽 19px 有 10px 边距，三行居中不再挤。

## 2.0.85
- 课表改成**一大节一格**（1-2、3-4、5-6……）：
  - 绝大多数课都是连上两节，按小节分格会碎成一片；合并之后格子少一半（8 节 → 4 行），
    每格 52×109，课名和教室都放得下，也更像一张真正的课表。
  - 节次列显示「1-2 / 08:00 / 09:40」三行，跨小节上课（比如 2-3 节）会占两行，位置仍然准确。
- 课程块内容**垂直居中**，课名 12.5px、教室 9.5px，配大格子不显空。
- **圆角从 13px 收到 8px**：13px 在 52×109 的块上接近胶囊，看着像儿童 App；
  8px 是成熟工具类产品的量级（Notion / 飞书 / 系统日历都是这个区间）。
- 没课格子的底色再压淡（0.075 → 0.052），避免几十个大格连成一片「灰海」。
- 中文换行从 `break-all` 改成 `normal + line-break:strict`，
  不再把「（上）」「（一）」和单个汉字拆到单独一行。

## 2.0.84
- 课表没课的区域改成「极淡网格」：一层几乎和背景同色的底（`--grid`，透明度 0.07），
  靠 1px 的缝切成一格格，再加 0.5px 的内描边。
  - 上一版直接留白，空得没有参照；再上一版用 `--chip` 画块，又像马赛克。
  - 现在是低对比度背景 + 高对比度课程块，既看得出节次和星期，也不抢课的眼。
  - 深浅色各有一套颜色，跟随主题自动切换。

## 2.0.83
- 课表里没课的格子不再画底色。
  原来每格都是一块圆角灰底，一整片连起来像马赛克，看着很碎；
  现在空格留白，只有有课的块带颜色，对比反而更清楚（深色模式下尤其明显）。
- 顺带去掉空格子的 `min-height`，高度完全交给行高控制，不会再多撑出空隙。

## 2.0.82
- 时间列的节次号和起止时间恢复**居中**对齐。
  上一版为了消除左边那 10px 空白，顺手把对齐改成了靠左，看着贴边太紧；
  现在只去掉空白，列内仍然居中（左右各 8px），列宽和信息密度都没变。

## 2.0.81
- 课表的格子再放大一档：行高 `clamp(50px, 13.6vw, 68px)`，412px 屏上一节 56px、
  两节连堂 113px（上一版是 97px）。8 节课正好占满一屏，12 节才需要往下滚——
  白天的课是主力，晚上想看再滚。
- **去掉时间列左边的空白**：`.gridwrap` 的 8px 左内边距和 `.gg` 的 2px 内边距全收掉，
  时间列直接贴着屏幕左边。省下的 10px 全部给 7 个课程列，每列宽了约 2px。
- 时间列内容改成靠左对齐（原来居中，左右各留一半空隙）；
  实测时间文字宽 20px、列宽 33px，不缺不溢。
- 课名字号 10.5 → 11px，配合更大的格子。

## 2.0.80
- 课表的列宽和块比例按 WakeUp 重新配了一轮，解决「课显得瘦长」「时间列有空」：
  - 时间列从固定 38px 改成 `clamp(33px, 8.6vw, 42px)`：跟着屏宽走，窄屏不再挤、宽屏不再浪费。
  - 列间距 2px → 1px，时间列的 padding 也收掉，省下来的宽度全给 7 个课程列。
  - 行高从固定 48px 改成 `clamp(42px, 11.6vw, 54px)`，和宽度同步变化。
    原来 412px 屏上两节连堂是 50×110（1:2.2，明显瘦长）；现在是 50×97（1:1.94）。
  - 360 / 390 / 412 / 480 四种宽度实测，宽高比都落在 1:1.85 ~ 1:1.98，
    不再出现小屏更瘦、大屏更方的情况。
  - 时间列字号 8 → 8.5px，节次号 12.5 → 13px；课程块内边距收紧，把宽度让给课名。

## 2.0.79
- 设置页每个模块都补了一行说明（中英各一份），讲清这项到底管什么。
  以前只有课表、提醒、小组件有，主题、语言、颜色、一天的范围、**网格步长**、工具、数据都没有，
  在详细描述里根本搜不到「网格步长」是干什么的。
- 桌面小组件那段长文案收短：原来五六行、把三种尺寸的差异和限制一口气全写完，
  现在压成一句（三种尺寸逐级多一行），红色的警示也缩成一行。
- 「导出到系统日历」下面那段说明改成小字描述，并缩短到一句半，不再夹在按钮中间显得突兀。
- 新增 `.hintd` 样式：比模块标题小一号、淡一点，一行内读完。

## 2.0.78
- 截止提醒只露 **2 条**（原来 3 条），剩下的收起来，把空间让给下面的任务列表。
- 展开按钮重做：原来是一整条灰色块横在中间，很重；现在是一个居中的小胶囊，
  文字 + 下箭头图标，展开后箭头翻上来，按下去有轻微回弹。
- 修「任务卡片粘连在一起」：
  - `.item` 一直只有背景色和圆角、**没有下间距**，几张卡片上下紧贴，
    看起来像一整块被切成条。
  - 现在每张卡片之间留 9px（实测 15px 视觉间距），圆角 12→14px，
    补了一层极浅的内高光和外投影，真正一块一块分开。

## 2.0.77
- 课表模块按 WakeUp 的手感重做了一轮：
  - **格子放大**：每节行高从约 40px（内容撑出来的）定成 54px，两节连上的课块有 110px 高，
    课名和教室都能看清了。节次多的时候上下滚动看，白天的课本来就是主力。
  - **课名/地点字号跟着放大**：课名 9.5→11px，地点 8→9px，节次号 11→12.5px。
  - **周次下面加了今天的日期**（12月13日 周日），不用退出去看今天几号。
- **左右滑动改成跟手拖动**：
  - 原来只在手指抬起时判一次方向，拖的过程画面纹丝不动，所以感觉「滑了没反应、卡卡的」。
    现在整张课表跟着手指走，松手时按位移决定翻不翻周，翻的话从手指当前位置接着滑，不会先弹回原位。
  - 判定也放宽了：横向位移超过 52px（或屏宽 15%）就切周；斜着划不再判不掉；
    竖向滚动不会误触；拖不够距离会回弹。
  - 滑到头（第 1 周 / 最后一周）给一点阻尼，滑不动但有反馈。
  - 切周动画 0.30s → 0.26s，兜底计时 420 → 340ms，连点更跟手。
- 日程页的左右切日也放宽了判定：阈值 62 → 46px，斜向容差 |dy|×2 → ×1.5。

## 2.0.76
- **底部第 5 个模块「归档」换成「课表」**：课表从日程页里的一个模式，提升成独立模块，占满一整屏。
  - 使用频率高的东西不该藏在二级开关里——原来要进日程页、再点顶部的三格图标才能看到课表。
  - 日程页顶部的模式切换相应只剩「时间轴 / 列表」两项。
  - 老的存档里如果还留着 `mode='grid'`，读出来自动归到时间轴，不会卡在空白页。
- **归档挪到任务页右上角**：紧挨搜索加了一个归档按钮，点开就是原来那个归档列表，左上角有返回。
  - 归档是低频操作，放底部常驻占位置不划算；需要时一点就到。
- **日程页的完成进度条恢复了**：以前头部挤了课表开关，地方不够，只敢在「今天」显示。
  现在位置腾出来了，翻到任何一天都能看到当天完成的几分之几。

## 2.0.75
- 课表小组件改成**固定 4 行**：第 1-2 节、3-4 节、5-6 节、7-8 节，也就是上午两格、下午两格。
  - 以前行数是按"这一周实际有课的起始节"动态算的：一周只有 3 门课就排 3 行，
    格子位置跟着漂移——同一列第 2 格这周是上午第二节、下周变成下午第一节，
    看着根本分不清某门课到底在哪个时段。
  - 现在不管这周有几门课，永远 4 行，没课的时段就空着，位置固定，扫一眼就知道在哪半天。
  - 节次标签（4×5 / 4×6 版才显示）按课程自己的起止节显示，不再拿行号的起始节顶替。
- 同一时段挤了多门课时，仍在格子里均分显示，不会被挤掉。

## 2.0.74
- 修「『现在』红线的时间对不上，切几下模块才自己变对」：
  - 真正的原因不在算法，在**时机**。Android 把 App 切到后台会冻结 WebView 里的 JS 定时器，
    而切回前台时 `focus` / `visibilitychange` 这两个事件经常不触发，
    于是页面一直按"切走之前那一刻"显示红线，根本没机会更新。
  - 现在原生 `onResume` 会主动叫一声页面（`window.__onShow`），页面收到后立即重新校准：
    同一小时内只挪红线，跨天了就整页重画。
  - 另外补了两道：`visibilitychange` 也接上；每次渲染时间轴后立刻校准一次（`requestAnimationFrame` 再补一次），
    避免首帧按还没算完的布局定位。
  - 刷新间隔从 20 秒缩短到 10 秒。

## 2.0.73
- 修「换了默认颜色，之前用紫色打的那几个字也被改成了默认色」：
  - 2.0.72 把「点默认颜色」做成了"把光标所在这一段的颜色清掉"，等于回头改了已经打出来的字，
    和前面几版下划线/删除线犯的是同一个错误。
  - 现在颜色也是一套开关：**选什么颜色，接下来打的字就用什么颜色；选「默认」，接下来打的字就不带颜色。**
    已经打出来的字一律不动，想改就选中它们再点颜色。
  - 颜色按钮左边的「A」会显示当前选中的颜色，一眼能看出现在打字是什么颜色。
- 自动输入的彩色字现在会正确保存（之前只留粗体/斜体/线，颜色会被丢掉，重开就变回默认色）。

## 2.0.72
- 颜色面板加了「默认颜色」，并说明清楚它是怎么工作的：
  - 第一个色块是一个写着「A」的圆圈，点它就是**把颜色去掉**、跟随深浅色模式自动变化。
  - 原来那一格是写死的深色值 `#2B2620`，在深色模式下几乎看不见，
    而且用户想换回默认时根本没有入口，只能凑合挑一个别的颜色。
  - 面板底部加了一行小字：「A」是默认颜色，跟随深浅色自动变化。
- 插入图片第一次点击时，先说明一次再弹系统选择器：
  - 讲清楚**本应用不申请相册或存储权限**，读不到你没选中的任何照片；
    选中的那张会压缩后存进这条笔记，只保存在本机。
  - 这不是"免责声明"，是事实：插图走的是系统文件选择器（SAF），
    Android 和 iOS 都不会因此弹出相册授权，所以确实没有任何权限可开可关。
  - 说明过一次就不再打扰，之后点「图片」直接打开选择器。

## 2.0.71
- 修「只选了删除线，打出来的字却带下划线」：
  - 原因：找"把新字搬出去该搬多远"的时候，是读元素的**内联样式**来判断哪一层带线。
    `<u>`、`<s>` 这类标签的线来自浏览器默认样式，内联样式是空的，于是那层被跳过，
    新字搬得不够远，还留在带下划线的元素里面，视觉上就带着下划线。
  - 现在改用 `getComputedStyle` 判断每一层到底带不带线，`<u>` / `<s>` 也能识别，
    一次搬到最外层。
- 顺带说明：之前几个版本遗留的老笔记里可能还有 `<u>`、`<s>` 标签，
  这一版也能正确处理。
- 用 24 步随机操作（随时开关任意格式组合、每步都打字）做了压力测试，
  每一步实际渲染出来的格式都和当时点中的按钮完全一致。

## 2.0.70
- 粗体 / 斜体也纳入同一套开关，四类行内格式（粗、斜、下划线、删除线）彻底统一：
  - 之前只有下划线/删除线是开关，粗体斜体还走浏览器的 `execCommand`。
    它会在光标处塞一堆空标签，还会把光标处原有的样式带进新打的字里——
    「取消了删除线和下划线、改点粗体，打出来却带着删除线」就是这么来的。
  - 现在四个按钮共用一份开关状态，点哪个只翻哪个，跟之前选过什么完全无关。
- 修「判断有没有线」的根本性错误：`getComputedStyle` 返回的是元素**自己声明**的值，
  祖先的线是"传播"下来的，在子元素上查不到。必须沿祖先链累加才等于眼睛看到的样子。
  之前照着单层判断，把"带线"误判成"没线"，于是跳过修正，字里就留下了删除线。
- 新打的字带不带粗体/斜体，现在由新 span 显式写 `font-weight` / `font-style` 决定，
  不再依赖继承——不然"取消了粗体"的字会从外层继承成粗的。
- 保存时保留 `font-weight: normal` / `font-style: normal`，它是"取消"的凭证；
  只留 bold 的话，存回去一打开，字又会从祖先那里继承成粗的。

## 2.0.69
- 下划线 / 删除线改成**纯开关**，彻底重做（前两版的方向都不对，都退回了）：
  - 按钮不再根据「文档里这段文字长什么样」反推，而是一个独立的开关状态：
    **选中 = 接下来打的字带这个效果；取消 = 接下来打的字不带。点一下就变，绝不卡住。**
  - 已经打出来的文字一个字都不动（想改就选中它们再点按钮）。
  - 这一条是反复出问题的根源：旧版按钮状态读的是文档样式，光标还停在老的那段带线文字里时，
    状态会被"掰"回亮起，用户明明点了取消，打的字还是带线。现在开关不跟随光标。
- 输入时把刚打的字摆正位置。这件事比想象的难，因为 CSS 的 `text-decoration` 会从祖先往下传播：
  新字只要还包在带线的元素里面，就算自己不写样式，看着照样带线。所以每次输入后会把
  刚打的那几个字从带线元素里**整个搬出来**，放到它们外面、按开关单独写样式。
- 过程中修掉的两个实现问题：
  - `Range.extractContents()` 在某些情况下会**复制**节点，之后移动的就不是同一个对象，位置和样式全乱。
    改成逐个 `appendChild` 搬节点，保证对象一致。
  - 判断"有没有线"必须用 `getComputedStyle`（含祖先传播），用内联样式判断会把带线误判成无线。

## 2.0.68
- 修「下划线 / 删除线取消不掉，点了没反应」——2.0.67 的取向错了，这次按实际手感改回来：
  - 2.0.67 把「点按钮」一律当成「只为接下来输入的文字设定格式」，取消时只开一个空槽，
    已经打出来的字一点不动。结果就是按钮灭了、文字却还带着线，**看着像点了没用**。
  - 现在两种操作分开处理：
    - **加格式** → 只作用于之后输入的文字，已经打出来的字不动（2.0.67 的诉求保留）；
    - **取消格式** → 直接把光标所在这段的这条线去掉，看得见变化，按钮跟着灭。
  - 取消只动光标所在的那一段，别处的文字一概不碰；想取消某几个字，选中它们再点。
- 这样也能避免之前那个「格式被顶替」的现象：删除线正常取消后，再点下划线不会把旧文字改成下划线。

## 2.0.67
- 改「格式按钮的作用范围」——按用户实际期望重做：**点一下按钮只决定接下来打的字用什么格式，已经打出来的字一个字都不动。**
  - 以前光标停在一段带删除线的文字里点「下划线」，那段旧文字会被直接改成下划线；
    现在的做法是在光标处开一个独立的「输入槽」，之后打的字落在槽里，只带槽的格式。
  - 具体操作：光标在一段文字中间时，把这段从光标处切成左右两半，槽插在中间——
    `<span 原格式>左半</span><span 新格式></span><span 原格式>右半</span>`。
  - 槽必须和原 span **平级**，不能嵌在它里面：CSS 的 `text-decoration` 会向下传播，
    嵌进去就算自己不写样式，字也照样带着外面的线。
- 想改**已经打出来的**文字，选中它们再点按钮（这条路径没变）。
- 过程中踩到并修掉的两个问题：
  - 空的 `<span>` 留不住光标——浏览器会把光标规范化到 span 外面，字就打在外面，
    格式完全不生效。现在槽里塞一个零宽字符占位，保存时自动过滤掉。
  - 拆分时中间那一段是 `cloneNode` 出来的，会把原样式一起复制过来，
    不显式清掉的话「取消」等于「原样保留」。
- 保存时清掉输入槽留下的空 span，正文不会积累垃圾标签。

## 2.0.66
- 修「下划线 / 删除线取消不掉」——2.0.65 遗留的硬伤，是本次主要修复：
  - 这两条线在 CSS 里其实是**同一个属性** `text-decoration` 的两个值，
    「下划线+删除线」就是 `underline line-through` 一整串。浏览器的
    `execCommand('underline')` 没办法从这串里单独摘掉一个，点了就是没反应。
  - 现在这两条线不再走 `execCommand`，改成自己读写元素的样式：按钮状态按
    **计算后的样式**判断（顺着祖先链累加，因为父级的线会向下传播、视觉上照样画出来），
    取消时直接改那个元素的 `text-decoration-line`。
  - 中途踩到一个很隐蔽的坑并已修：读样式时把 `text-decoration-line` 和
    `text-decoration` 拼在一起读，会得到重复的两份值；拼回去就成了
    `line-through line-through` —— 非法 CSS，浏览器静默忽略，表现就是「改了跟没改一样」。
  - 另一个坑：Chromium 里 `style.removeProperty('text-decoration')` 会把它拆开的
    `text-decoration-line` **一起删掉**，样式整个消失。现在一律只操作 `-line`。
- 修「光标贴在文字后面时格式挂不上去」：中文输完，Chrome 常把光标放在
  `<span>文字</span>|` 这个位置（锚点在父节点而不是文字上），
  之前找不到宿主就退回 `execCommand`，反而把整段已有的样式清空了。
  现在能识别「紧贴元素后面」的光标，直接作用在前一个行内元素上。
- 选中一段文字的其中几个字取消下划线时，现在会**只取消选中的那几个字**：
  把那一段切成「前 / 中 / 后」三份，中间那份单独去掉，前后保持原样。
- 空行点按钮依然立刻亮起（按钮的「待应用」状态没丢）。

## 2.0.65
- 笔记格式按钮改成「开关式」，符合用户预期：
  - 点一下就亮 → 表示接下来输入的文字要用这个格式；再点一下关掉。多个格式可以同时开（粗+斜）。
  - 实现上按钮亮 = `queryCommandState`（能反映浏览器的"待应用"状态）或 DOM 里确实有该标签，两者取或。
    2.0.63 只查 DOM，导致点了按钮不亮，用户不知道自己已经在加粗模式里。
- 修「在粗体里取消粗体不生效」：改用内联样式实现格式（`styleWithCSS`），
  浏览器会生成 `<span style="font-weight:normal">` 覆盖外层，状态判断才准确。
- 修「删除线保存后丢失」：
  - `<span>` 原来不在 `NOTE_TAGS` 白名单里，保存时被剥掉；现在放行，但只保留
    字重 / 字形 / 装饰三样，其余样式一律清掉，空 span 直接拆开。
  - 读取装饰样式要同时看 `text-decoration-line` 和 `text-decoration`，只读一个会漏。
- 修「回车新行继承上一行格式」：`cleanEmptyBlock()` 的清理列表补上 `span`
  （行内格式现在都用 span 表示，只拆 `b/i/u/s` 会漏）。
- 修「时间轴的『现在』红线不走」：`refreshNowLine()` 原来只在切回前台时调用，
  停在页面上不更新，和手机状态栏的时间对不上。现在加了 20 秒定时器。

## 2.0.64
- 修「选中文字时选区消失」——2.0.63 引入的回归，必须承认：
  - 上一版把 `cleanEmptyBlock()` 挂在了 `selectionchange` 上。这个事件在**每一次选区变化**都触发，
    在里面改 DOM 会让浏览器直接重置选区，所以用户长按拖选时选中会被打散。
  - 现在改成只在 `keydown` 的 `Enter` 之后 `setTimeout(...,0)` 执行一次，
    并且拆完标签后把光标重新放回当前段落。
  - 教训：`selectionchange` 回调里只读不写。
- 保留 2.0.63 的有效部分：工具栏状态改用 `selInside()` 顺着标签找，不再用 `queryCommandState`
  （它会被 `<strike>` 带错，导致点删除线时下划线也亮）；回车后的空行仍然会清掉继承的格式。

## 2.0.63
- 修「点删除线，下划线按钮跟着亮」：
  - `queryCommandState('underline')` 判断的是计算样式，`<strike>` 会把状态带错。
  - 改成 `selInside()`：顺着 DOM 往上找有没有 `U` / `STRIKE` / `B` 等标签，不再问浏览器。
- 修「回车后新行继承上一行的格式」：
  - `contenteditable` 回车时会把上一行的行内格式复制到新行，用户在新行打的字就莫名带删除线。
  - 新增 `cleanEmptyBlock()`：光标落进空段落时拆掉里面的 `b/i/u/s/font` 标签，让新行从干净状态开始。
  - 只处理空行，有字的行不碰——回到上一行继续编辑，格式保持原样（这是编辑器的正常行为）。

## 2.0.62
- 修笔记编辑器的四个根因问题（用户反馈"点了没反应"）：
  - **颜色永远无效**：`exec()` 里一律把参数包成 `<val>`，`foreColor('#C0392B')` 变成 `'<#C0392B>'`，
    命令直接失效。改为只有 `formatBlock` 包尖括号，其余命令传原值。
  - **删除线取消不掉**：`execCommand('strikeThrough')` 生成的是 `<strike>`，
    而 `NOTE_TAGS` 白名单里没有它，保存时被整段剥掉。补 `STRIKE:1`。
  - **列表退不出来**：同样是参数问题——`insertUnorderedList` 带了 `val` 时会被传成 `<null>`；
    另外光标不在正文时直接 `body.focus()` 会把光标甩到开头，命令作用错位置。
    现在改成：光标不在正文就把它放到末尾，再执行。
  - **对齐丢失**：`cleanHTML()` 会清掉所有属性，`style="text-align:center"` 一起没。
    现在清属性前先记住对齐方式和字体颜色，清完再写回去。
- 白名单补充：`HR`、`FONT`、`BLOCKQUOTE`（引用和分割线原来也会被剥掉）。
- 新增「清格式」按钮：去掉粗斜体/下划线/删除线/颜色/列表/标题，回到普通正文。
  列表用了几行想退出时，不用再一行行删。
- 笔记支持插入图片（上一版 2.0.61 的功能，一并包含）。

## 2.0.61
- 笔记支持插入图片。
  - 选图后在本地用 canvas 压缩：长边压到 1200、JPEG 质量 0.78；仍超 500KB 再压一轮（尺寸 ×0.7、质量 0.7）。
    实测 2000×1500 / 118KB 的原图，压完是 1200×900 / 33KB。
  - 笔记存在 localStorage（约 5MB 上限），插入前会算当前占用，超过 4.2MB 直接提示，不会写入失败还不吭声。
  - `cleanHTML()` 原来会把 `img` 整个剥掉（白名单里没有 IMG，而且会清空所有属性连 src 一起删）。
    现在单独放行 IMG：只接受 `data:image/...;base64,`，其余属性一律清掉——外链图片会被丢弃，避免把外部地址带进笔记。
  - 「图片」按钮排在工具栏第 2 位（样式之后）。第一版放在最后，要横向滑动才看得到，等于没做。
- 正文图片样式：`#nBody img{max-width:100%;height:auto;border-radius:10px}`。

## 2.0.60
- 顶部布局恢复原样。2.0.59 把进度条拆到单独一行，改变了用户已经习惯的位置，改回来。
  - 改为按状态显示：只有 `S.date===todayISO()`（停在今天）时才画进度条；
    翻到其它日期就把进度条收起，只保留「0 / 8」这样的数字。
  - 这样「今天」按钮出现时也不会挤：进度条本来就不占了。
  - 实测：今天 进度条 133px + 数字 23px；明天 进度条宽 0（隐藏）+ 数字；两种状态都没有横向溢出。

## 2.0.59
- 修「左上角进度条和『今天』按钮挤在一起」——上一版只调了宽度，没解决根本问题。
  - 这一行原本塞了 6 个东西：进度条、自动排、今天、三视图切换、日历、设置。窄屏下必然挤。
  - 改成进度条独占一行（横贯整行、数字在右端），按钮单独一行，间距也松开了。
- 笔记编辑器功能补齐（原来只有 5 个按钮，用户反馈"功能太少"）：
  - 新增下划线、删除线、文字颜色、列表（圆点 / 数字）、对齐（左 / 中 / 右）。
  - 点「颜色」弹 8 色板；点「列表」弹两种列表；点「对齐」弹三种对齐。
  - 「样式」弹窗从 3 项扩到 6 项：大标题 / 标题 / 小标题 / 正文 / 引用 / 分割线。
  - 工具栏改成可横向滚动，8 个按钮 + 固定的「完成」。
  - 每个按钮仍带中文小字，图标不认识也看得懂。

## 2.0.58
- 笔记编辑器工具栏重做。用户反馈"不知道那几个按钮是干嘛的"，原先是 `Aa / • / 1. / Ж / К`，
  其中 Ж / К 是俄文字母（历史上从俄语项目继承来的），中文用户完全看不懂。
  - 每个按钮改成「图标 + 中文小字」：样式 / 粗体 / 斜体 / 列表 / 编号。
  - 字母改成语义清晰的 `Aa / B / I / • / 1.`，B 和 I 是通用约定。
  - 按钮从 36px 单行改成 48px 两行，工具栏高 61px。
- 修「一进笔记粗体就是亮的」：
  - 两个原因：一是 `button.h{font-weight:700}` 让字母 Ж 本身就是粗体，看起来像选中；
    二是 `openNote()` 里没有重置工具栏状态，上一个笔记点过粗体就一直亮着。
  - 去掉 `.h/.i` 的字体样式，`openNote()` 里补一次 `syncToolbar()`。
- 修「切到非今天，顶部进度文字被挤没」：
  - `.prog .txt` 跟着 flex 收缩，「今天」按钮出现后被压到 11px 宽（正常需要 30px），"0 / 6" 显示不全。
  - 改成 `.prog{flex:1 1 auto;min-width:0}` + `.prog .txt{flex:none}`，只有进度条本身伸缩，文字固定宽度。

## 2.0.57
- 课表视图补齐信息：
  - 左侧节次列原来只有上课时间，现在加上下课时间 —— 跟教务系统对表时不用自己算。
  - 表头在星期下面加了这一周对应的日期，跨月那一格写成 `12/1`，免得看成 1 号。
  - 新增「本周」按钮：翻到别的周时出现在右上角，点一下回到当前周。
- 切周改成横向平移：每一周是一张「纸」，横向排成一条轨道（`#gtrack`，`display:flex`，每张 `flex:0 0 100%`）。
  切下一周时轨道排成 [旧的][新的]，从 `translateX(0)` 平移到 `-100%`；切上一周反过来。
  所以中途看到的是「上一张的右半 + 下一张的左半」并排，没有透明度变化。
  - 动画期间旧层保留，结束后移除，轨道归零；连续快切会先清掉残留。
  - 尊重系统「减弱动态效果」设置，开了就直切。
- 课表和任务列表也支持左右滑动了（原先只有时间轴有）。滑动判断抽成 `bindSwipe()`，
  三个视图共用一套阈值，不会和上下滚动打架。
- 修「课表模式下顶部还显示日期」：在列表滑到「明天」再切课表，顶部写着明天、课表却停在本周，
  两套状态打架。现在课表模式下顶部标题跟周次走（第 12 周 / 11月23日 – 11月29日），切回列表立刻恢复日期。
  —— `setMode()` 里补了一次 `renderHead()`，之前要等下一次整页重绘才更新。
- 课表模式下隐藏截止提醒条（`#ddlBar`）。课表是看图，不掺任务；时间轴和列表照旧。

## 2.0.56
- 新增「课表纵览」：日程页顶部原有时间轴 / 列表两个视图，加了第三个（网格图标）。
  - 按教学周铺成一张网格：左侧节次、七列星期、课程块按 `j1–j2` 跨行。
  - 每一周只显示该周全有的课：只上 1-8 周的课，翻到第 9 周自动消失，不用自己记。
  - 点任意一节看课名、教室、老师、上课周次和当前是第几周。
  - 上下箭头或左右滑动切周；切到课表时自动隐藏上方日期条，避免两套周次打架。
  - 记住上次看的视图，关掉重开还在课表。
  - 没导入课表时显示空状态，带「去导入」按钮。

## 2.0.55
- 修「同一条提醒偶尔弹两条通知」：
  - 每条提醒在系统里登记了两个闹钟（`setAlarmClock` + `setExactAndAllowWhileIdle`），互为备份。
    两个都会触发，靠 `ReminderReceiver` 去重，但窗口只有 5 分钟。
  - 平时两个几乎同时到，第二次被拦住；一旦其中一个被 Doze / 省电策略拖过 5 分钟，第二次就漏网，变成两条通知。
  - 去重键改为「提醒标识 + 计划触发时刻」，窗口放到 12 小时。带上计划时刻是为了：用户改了提醒时间后不会被上一次的记录误拦。
  - 两个备份闹钟的 `rc` 相差 500000，通知 id 现在统一，万一还是漏了也是覆盖而不是并排两条。
  - 顺带修：取消闹钟时原来只取消了第一个，第二个备份闹钟从没被取消过，删掉任务后仍可能响一声。

## 2.0.54
- 修「重复选项选『每天』时按钮不高亮」：
  - 按钮写的是 `data-r="daily"`，而点「每天」时状态存成了 `'day'`，判断永远不相等。
  - 数据是对的（任务确实变成每天重复），只是界面显示不出来。
  - 在 `syncRep()` 里把 `'day'` 归一化成 `'daily'`。
- 修「新建文件夹时输入框是一块突兀的白」：
  - 输入框用 `var(--surface)`（纯白 `#fff`），而旁边的文件夹标签是 `var(--chip)`（半透明棕），页面底色是 `#FAF8F3` 米白。
  - 改为白底 + 绿色 inset 描边 + 极轻阴影。用 `inset box-shadow` 而不是 `outline`：不占布局空间，高度和旁边标签严丝合缝，也不会被容器裁掉。

## 2.0.53
- 修「按返回键直接退出 App」：
  - 原来是 `if(web.canGoBack()) web.goBack(); else super.onBackPressed();`，
    但这是单页应用，URL 从不变化，`canGoBack()` 永远是 false，所以每次都走到退出。
  - 现在由页面接管：开着弹窗 → 关弹窗；在笔记正文 → 回笔记列表；在别的标签页 → 回「今天」；
    已经退无可退，才提示「再按一次退出」（2 秒内连按两次才真的退出）。
  - 全面屏侧滑手势走同一个入口，一起修好。
- 新增「导出到系统日历」：把任务转成 `.ics`，导入手机日历后由系统负责准时提醒。
  - 单次任务带多个 VALARM（对应多个提醒时间），周期任务用 `RRULE` 表示，已完成和过期的不导出。
  - 这是 iPhone 网页版唯一能「到点响」的办法（iOS 不允许网页应用后台定时）。
- 支持 iPhone：网页版 + 添加到主屏幕。
- 修「网页版断网打不开」：`index.html` 一直在注册 `sw.js`，但这个文件从来没存在过，每台设备都在静默失败。
  补上后应用外壳缓存到本机，断网可用。
- `xlsx.full.min.js` 改 `defer`，首屏不被 881 KB 卡住。

## 2.0.52
- 修「日程页表示当前时间的红线有时消失，切几下模块才出现」：
  - `refreshNowLine()` 在不满足条件（比如当前不在「日程」页）时会直接 `el.remove()`
    把红线的 DOM 删掉。切回「日程」页时页面并不会重绘，红线就再也回不来。
  - 现在改为只隐藏不删除，切页回来立刻还在。
- 修「今天页左上角问候语停在『夜深了』」：
  - 问候语只在整页重绘时算一次。App 在后台放一夜、或者凌晨打开过一次，
    之后一直停在那个词。
  - 现在每分钟的定时器和每次回到前台都会重算一次，跨过 5/9/12/14/18/23 点会自己变。

## 2.0.51
- 导入预览的信息更清楚：
  - 识别条数后面标出读的是哪张表（如「课程明细」），同一份 Excel 里不同工作表的结果差别很大，
    以前看不出来读的是哪张。
  - 有行被跳过时补一句说明：这些多半是实践课 / 军训 / 实习，表里只写了周次和老师，
    没有星期几和节次，本来就排不进时间轴，跳过是对的。
- 实测某同学的表：读「课程明细」得到 27 条，比读「周课表」（21 条）更细 ——
  像「资源环境与材料导论」在周课表里占一格，明细里因为第 3、4-6、7、8、9、10 周换了不同老师，
  拆成了 6 行。19 个有课格子逐格核对，全部对上，没有漏。
- 沿用 2.0.50：导入面板三段切页、「转成 Excel」提示词。

## 2.0.50
- 导入面板重做：原来是「选文件 → 读不了？手动粘贴 → 还是不行才出现 AI」一层层点，
  用户根本不知道后面还有别的路。现在顶部一条三段切页，**一打开就看到三种方式**：
  「选文件」「粘贴」「让 AI 转」，点一下直接切换。
- 新增「转成 Excel」提示词：
  - 用户的原话是「把课表转成 Excel」，但以前只给了「整理成可粘贴文本」的提示词，对不上。
  - 现在 AI 页里有两个按钮：① 复制「转成 Excel」提示词（让 AI 输出 6 列表格、不合并单元格、
    不给文件就给 CSV），拿到文件回到「选文件」导入；② 复制「整理成文本」提示词（老方案）。
  - 两个提示词都写明了：课程名称 / 星期 / 节次 / 周次 / 地点 / 教师 六列，
    一格多课要拆行，周次照原样保留。
- 沿用 2.0.48 的解析改造：按列名读、序号列和列序变化都能认、`1-16周(单)` 能算、
  节次带「上午/下午」前缀不再整块丢失、多段周次不再只取第一段。
- 时间轴默认比例 40 px/小时。

## 2.0.48
- 课表导入改成「按列名读」，不再靠猜列的位置：
  - 新增表头识别：只要前几行出现「课程/星期/节次/周次/地点/教师」这类列名（中文或英文都认），
    就按列名定位，逐行取字段。AI 转出来的表格加了序号列、换了列顺序、用 tab 还是竖线，
    都不影响解析。
  - 实测四类 AI 输出格式全部解析正确：标准竖线、带表头+序号列的 tab 表、
    列序变化+英文星期（Mon/Fri）、一格多课+多段周次。
  - 表头模式没读出内容时，自动退回原来的宽松解析，不会比之前更差。
- 周次解析再修两处：
  - `parseWeeks` 支持「1-16周(单)」「2-16周(双)」，之前这种写法直接判失败。
  - 周次列只写「1-16」（表头已经写明是周次）也能认。
- AI 提示词补 4 条规则：一格多课要拆行、不要合并单元格和序号列、
  图片/PDF 要一格一格读、周次照原样保留不要自己合并。
- 时间轴默认比例 64 → **40 px/小时**，默认视图更紧凑（设置里仍可调）。
- 回归：四张真实课表（21/22/16/13 条）解析结果与上一版一致。

## 2.0.47
- 修「课表导入漏课」——一张 19 个有课格子的表只导进 11 条：
  - 根因：不少学校的「节次」列写成「上午 1-2」「下午 5-6」「晚上 9-10」。
    `jcFrom()` 里是整串匹配 `^数字-数字$`，一带时段前缀就认不出，
    于是这一整块（同一天 5 门课）被当成「没认出节次」直接丢掉，一行丢 5 门。
  - 现在先把「上午/下午/晚上/中午/早晨/晚上/夜间/时段」剥掉再匹配；
    另外节次列是「时段」「节次」两列拼起来的时候，整串认不出会逐列再试一次。
  - 实测：某同学的表 11 条 → 21 条，19 个有课格子全部导进来了。
- 修「一周的课只在前几周出现」：
  - 根因：周次写成「3-4周,6-15周」「2周,5-8周,10-11周」时，
    旧正则要求所有段挤在同一个「周」字前面，只能吃到第一段，
    后面 6-15 周的课等于没导进来。
  - 现在逐段扫「N周」「N-M周」，每段都可以自带「周」字，周次合并去重。
  - 实测：3-4周,6-15周 → 正确算出 12 周；2-3周,5-15周 → 13 周。
- 回归：另外三张真实课表（本校理论课表、另一份学院表、第二周课表）解析结果与修复前一致，未受影响。
- 沿用 2.0.46：小组件跨天刷新、完成动画重播、自动检查节流。

## 2.0.46
- 修「过了零点、也打开了 App，小组件还是昨天的」：
  - 根因是**桌面缓存了图片**。组件图通过 `content://com.liu.dailycat.widgetimg/<id>` 交给桌面，
    文件名固定（`w<id>.webp`），内容虽然重画了，但 URI 没变，桌面就一直显示缓存的旧图。
    这也解释了为什么「装一次 APK 就对了」——安装会让桌面强制重建组件、重新读文件。
  - 现在每次重画都生成带时间戳的新文件（`w<id>_<毫秒>.webp`），URI 必然变化，桌面只能重新加载。
    旧图自动清理，只保留最近两张，不占空间。
- 修「打开 App 小组件不跟着变」：新增 `refreshWidget()` 原生接口，App 回到前台、页面重绘、
  数据变化时都会主动推一次重画（20 秒内不重复），不再只依赖闹钟和系统周期刷新。
- 至此每天的刷新有六层兜底：00:05 / 06:05 / 12:05 三个闹钟 → 系统 30 分钟周期 →
  开机广播 → 打开 App 主动推。任何一层活着就能翻页。
- 沿用 2.0.45 的两处：完成动画切页重播、笔记搜索/置顶/字数/Markdown 快捷。
- 修「自动检查更新的节流失效」：判断「要不要查」时，失败时间没有记录时是 0，
  `now - 0` 恒大于阈值，导致节流条件永远成立——表现就是每次回到前台都发一次请求。
  现在只有真的失败过才走 20 分钟重试，正常情况 2 小时一次（一天最多 12 次）。
- 自测覆盖：三条下载线路的排序与去重、节流 9 种组合、发现新版/已是最新/网络失败/坏 JSON 四种回调


## 2.0.45
- 修「完成任务后切到别的页再切回来，庆祝动画又播一遍」：`.view` 是 display:none，切页时 CSS 动画被重置回起点，切回来就从头再播。现在切页前把一次性的动画 class 摘掉，同时 justDone 只服务紧接着的那一次渲染，不再靠 1.4 秒定时器兜着
- 笔记模块（参考 Bear / Notion / memos 这类工具的做法）：
  - 列表加搜索，标题和正文一起搜，输入即过滤
  - 长按笔记卡片置顶 / 取消置顶，置顶的排最前，带小图钉和浅色底
  - 编辑时顶部显示字数（标题+正文），保存后短暂显示「已保存」
  - Markdown 快捷输入：行首打 `#` 变二级标题、`##` 变三级、`-`/`*` 变列表、`1.` 变有序列表、`>` 变引用（只在整行只有这几个符号时触发，不会误伤正常输入）
  - 引用块加了左侧竖线样式
- 英文适配复查：
  - 补上「月历 / 搜索 / 添加提醒 / 加一条 / 回到顶部」5 处无障碍标签的英文，之前英文模式下读屏软件会念中文
  - 弹窗、面板里的文案是动态拼的，之前只翻译一次，现在每次打开面板会重新走一遍翻译，中英切换后不会再残留另一种语言
  - 全站扫描结果：正文、按钮、空状态、FAQ、设置项均无中文残留（FAQ 里出现的「高数」「物化」是刻意举的课名缩写例子）
- 作息库维持 162 所不变：已支持按校名/简称搜索，覆盖 985/211 全部、山东 35 所、上海 26 所、广西 9 所。再往一千多所本科扩，很多学校查不到官方作息，填错反而把课排歪

## 2.0.44
- 修「点了去下载，跳到 GitHub 结果打不开」：改成在应用内直接下载，带进度条；下完自动拉起系统安装器，不再依赖浏览器能不能打开 GitHub
- 下载做了多线路：主线路不通自动换下一条（GitHub 直链 → gh-proxy 加速 → ghproxy 备用）；全都失败时可以一键复制链接到电脑上下载
- 修「发了新版，用户收不到提醒」：
  - 自动检查原来只在启动 5 秒后查一次、24 小时内不重复，很容易错过发版 → 改成「启动查 + 每次回到前台查 + 每 2 小时查」，间隔缩到 6 小时
  - 检查失败原来也会占掉 24 小时冷却（网络抖一下就停查一整天）→ 改成失败不记时，20 分钟后就重试
  - 版本文件（version.json）也加了备用地址，jsDelivr 不通会换 fastly / raw.githubusercontent
  - 加了 30 秒超时兜底：一次请求卡死不会导致之后再也检查不了更新
- 发现新版本时的提醒从一闪而过的 toast 改成底部常驻提示条（可关闭），点「去看看」进下载面板

## 2.0.21
- 清掉深色模式下小猫周围残留的零散小白点：16 处、共 27 个像素，都是拆图时原图抗锯齿留下的孤立小块
- 只删「贴着背景、不与猫身连通、面积小于 30」的小块；被描边包住的白色细节（围巾上的爪印、身上的高光）全部保留

## 2.0.20
- 趴着的小猫整只重做，改为从一张趴睡白猫图上逐格拆像素得来
- 拆法：8px 为一格找出原始网格（256×256）→ 在原图上补描边缺口分出背景 → 每格取真实颜色映射到调色板 → 2×2 合并成 108×71
- 比原来的 100×76 更密，蜷着睡的姿态、耳朵内侧粉、闭眼、粉鼻、ω 嘴、腮红、蓝围巾全部保留
- 浅色/深色两种模式都验证：无散落杂点、描边完整闭合、无黑洞缺口

## 2.0.19
- 趴着的小猫回退到 v2.0.7 原版（2.0.18 手绘的版本效果不理想）

## 2.0.18
- 尝试手工重画趴着的小猫（未采用，下一版回退）

## 2.0.17
- 修「点过一次小猫之后，以后每次进今天页它都会弹一下」：点击时加上的跳跃样式播完没有摘掉，页面切换时元素只是被隐藏，重新显示就重播一遍动画。现在动画结束就移除
- 气泡的弹出效果同理

## 2.0.16
- 继续修「进入今天页小猫自动弹一下」：找到两个会重播的位置——睡觉的 Z 符号有常驻漂浮动画，每次切页重建元素就重新播一遍；气泡文字变化会顶动下面的布局。两处都改成静态/固定高度
- 画面尺寸和猫的数据都没动

## 2.0.15
- 修复每次进入「今天」页小猫会自动弹一下的问题（原因是切页时 SVG 被重建，上下浮动的动画从头播放）
- 去掉了常驻的浮动动画，点击小猫的跳跃互动保留

## 2.0.14
- 清掉深色模式下小猫轮廓外侧多出的一层白色像素（坐姿 26 处 → 4 处，趴姿 37 处）
- 只删「一侧贴背景、正对面就是黑色描边」的那种 1px 白边，构成轮廓的像素没动
- 猫的形状完整，没有削角

## 2.0.13
- 深色模式的显示方案换了一种：不再给猫加亮光晕（亮光会把黑描边衬得更跳），改成一层向下的暗投影，让猫像是落在背景上
- 猫本身的像素一个都没动

## 2.0.12
- 坐姿小猫的像素数据从 v2.0.7 的安装包原样恢复，一个像素都没改（逐字符比对，差异 0）
- 趴着的小猫只改动嘴周围 23 个像素：填回 16 个空洞、清掉 4 个散落的粉点、画了 5 个像素的嘴
- 深色模式保留描边原色，只用一层极淡的外缘光让轮廓和背景分开

## 2.0.11
- 修复上一版删过头的问题：深色模式下有几处本来是白色/浅色的地方变成了黑色，现在补回来了
- 趴着的小猫嘴部按「梯形鼻子 + 左右各一个弯」重画
- 这一版只往猫身上补像素，没有再删任何东西

## 2.0.10
- 撤回 2.0.9 里"深色模式提亮描边"的做法——那样整只猫会发灰。描边恢复原来的颜色，改用一层极淡的外缘光让轮廓和背景分开
- 顺带解决深色模式下有两处纯黑像素显得突兀的问题（它们本来就是描边，之前旁边是灰棕色才显得黑）
- 趴着的小猫重新画了嘴：不是四个点，而是左右各一个弯，宽度和鼻子一致（照原图量的）

## 2.0.9
- 深色模式下小猫的轮廓恢复清晰：原来描边色和深色背景几乎同色（差 13 个亮度级），轮廓是"消失"的，现在深色模式下描边会提亮
- 清掉 54 个甩在描边外面的灰色像素（浅灰/中灰），它们在深色底上就是"撒芝麻"
- 趴着的小猫补上了 4 个像素的小嘴，形状和坐姿同款，位置对齐鼻子中心
- 浅色模式下猫的颜色一个都没改

## 2.0.8
- 修浅色模式下趴着的小猫脸部有破洞、嘴周围散着几个粉色小点的问题
- 修深色模式下站着/坐着的小猫轮廓外有一圈零散白色小像素的问题（26 处 → 3 处）
- 小猫的造型、比例、配色一点没动，只补了漏画的地方、去了描边外多出的白边
- 新增互动：点一下小猫，它会跳一下，气泡里说句话

## 2.0.7
- 修复设置页版本号一直显示 2.0.1 的问题（以前版本号写死在页面里，只改了安装包）
- 版本号改为启动时从安装包读取，打包脚本也会自动同步，以后不会再错开
- 这个问题还会连带影响「检查更新」的判断：装了最新版的人会被一直提示有新版

## 2.0.6
- 修复桌面小组件到了新的一周不自己翻周的问题（改用能穿透省电模式的精确闹钟，每天 00:05 和 12:05 各刷一次；开机后也会自动补回来）
- 课表导入支持「课名 / 教学班 / 教师 职称 / 周次 教室」这种四行一格写法，教室和老师不再混在一起
- 教师名后面的「讲师 / 副教授 / 教授」等职称统一去掉
- 一个文件里有多张表、条数打平时，优先用「上课明细」那张
- 只读出一部分课程时（错误条数 ≥ max(3, 已识别门数)），也会出现「让 AI 帮你整理」的入口

## 2.0.5
- 常见疑问里新增「课表导不进去怎么办？」（中英各一条），把 AI 兜底和手动粘贴写清楚，搜「导不进」「AI」「粘」都能找到
- 英文界面的提示词补了一句说明：星期 / 节次 / 周次三列固定用中文，那是解析格式，不是界面语言
- 设置页保持不变，新功能只在导入面板里出现

## 2.0.4
- 课表实在导不进去时，预览页下面会出现一个兜底入口：一键复制一段话，连同课表发给 AI，把 AI 整理好的结果粘回来就能导入，不用自己改 Excel
- 这个入口只在「一门课都没读出来」时才出现，能正常导入的人看不到它
- 修复「手动粘贴」入口只认明细表格式的问题（现在网格课表、一行一门课都能贴）
- 修复 `第1-2节` 这种带「第」的节次写法认不出、`每周` 被报「没认出周次」的老问题

## 2.0.3
- 课表导入再修一轮：一个格子里塞多门课（空行分隔）能正确拆开
- 文字太长被导出软件切到下面几行空单元格的，会自动拼回原来那一门课，不再冒出「4」「分:3.0」这种假课程
- 课名自己被换行截断（如 `高等数学(一` + `)(09A00010)★`）能拼回完整课名
- 新增 `场地:11J2102` `教师:韩雪` 这类「字段:值」写法的识别
- 修复 `周学时:6` 被当成「第 6 周」导致周次全错的问题
- 新增 `课程名 {第1-16周 老师 教室`（强智系统常见）、`课程名@教室`、`课程名(张老师)(201教室)` 三种写法

## 2.0.2
- 课表导入重写：能认教务系统导出的「网格课表」（星期在表头、节次在左侧），此前只能导入「一行一门课」的明细表，绝大多数同学导不进来
- 另支持「转置表格」（星期在左、节次在表头）和带「地点：/教师：/周次：」标签的写法
- 自动拆分格子里的课名、教室、老师；教室占两行（如「智能大楼」「A302」）会拼成一条，不拆成两个地点
- 从课表里读出作息时间，问你要不要一并更新节次时间
- 从课表里读出开学日期（或由「第 N 周 + 日期」反推第一周周一），问你要不要设为开学第一周
- 单双周（如 `5-19周(单)`）正确展开
- 文件里有多张表格时，自动挑能读出课程的那张
- 作息节数不足以覆盖课程时自动补齐，换学校课表不会丢课

## 2.0.1
- 新增「检查更新」：启动后 24 小时自动查一次，设置页也能手动点
- 发现新版本弹窗显示版本号、更新内容，一键打开下载页
- 修复设置页底部版本号写死的问题（现在直接读安装包信息）

## 2.0.05
- 截止任务区展开后不再溢出到导航栏，改为限高滚动 + 底部渐隐

## 2.0.04
- 截止提醒最多显示 3 条，其余折叠为「还有 N 项」
- 子任务按钮改成加号图标
- 提醒改为多选，支持一个任务多个提醒
- 新增自定义提前时间（1–1440 分钟）

## 2.0.03
- 启动页措辞改为「单机运行 · 无需注册 · 无广告 · 数据只在本机」

## 2.0.02
- 首次启动的语言选择页补充隐私与备案提示说明

## 2.0.01
- 关闭所有指向占位地址的网络请求（同步 / 检查更新），预留 `NET_ON` 开关

## 2.0.00
- 首个完整版本：中英双语、提醒链路重写、三个独立桌面小组件

## 1.9.x 及更早
- 课表导入、精力系统、周期任务、自动排布、桌面小组件多轮迭代

---

更早的迭代过程、每个 bug 的原因和修法，见 [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)。
