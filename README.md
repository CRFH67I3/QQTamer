# QQTamer（QQ 净化助手 / QQ Keeper）

面向**手机 QQ** `com.tencent.mobileqq` 的 LSPosed 模块。当前适配 **QQ 9.3.85 / versionCode 16920**（NT 线），
同时保留 Play 版 8.2.11 / versionCode 1380 的兼容分支。

> ## ⚠️ AI-generated module / 本模块由 AI 生成
> 本项目由大语言模型（AI）在人类指导下生成，包括全部 Hook 代码、设置界面、构建流水线与文档。
> 代码未经人工长期审计，请自行评估风险后使用；欢迎人工审查与 PR。
>
> This project was generated and iterated by a large language model (AI) under
> human direction, including all hook code, the settings UI, the build pipeline
> and these docs. The code has not been long-term audited by humans — evaluate
> the risk yourself; human review and PRs are welcome.

最新发布 **v1.5.2**（versionCode 103）：**QQ 9.3.85.43200 适配** + **QQ 设置页总入口（站内整页设置，不离开 QQ）** + 源码树恢复到与发布件一致 + 仓库内自带可复现构建。

Latest release **v1.5.2** (versionCode 103): support for QQ 9.3.85.43200, a settings entry injected into QQ's own
release artifact, and a self-contained build pipeline inside the repo.

> **v1.5.0 源码树说明**：此前的仓库源码只到 v1.1.3，而发布件是 v1.4.95（设备实装版，源码未并入）。
> 本次把 `apk/QQTamer-v1.4.95.apk` 的 179 个 `com.tamer.qq.*` 类反编译回 `app/src/main/java`，
> 并补回 v1.4.95 里缺失的 `ReportDisguiser`（环境探测清洗）与 `HotfixGuard`（热更新守卫）。
> 现在 `python tools/build_apk.py` 的产物与发布件同源，不再是“只能出 v1.1.3”。
>
> The tracked source used to stop at v1.1.3 while releases shipped v1.4.95 (device build, sources not merged).
> v1.5.0 decompiles the 179 `com.tamer.qq.*` classes from `apk/QQTamer-v1.4.95.apk` back into
> `app/src/main/java` and restores the two modules v1.4.95 had dropped (`ReportDisguiser`, `HotfixGuard`).
> Building the tree now yields the same feature set as the release.

---

## 功能特性 / Features

### 基础开关 / Baseline switches

| 开关 Switch (默认 Default) | 说明 / Description |
| --- | --- |
| power_block_core_keepalive (开/on) | 后台拦截并停止 CoreService(GuardManager) 前台保活；前台不受影响 / Block & stop the CoreService keep-alive in background; foreground untouched |
| power_block_bg_services (开/on) | 后台拦截游戏中心(Wadl)/云游戏/小世界发布/彩签/ilink 等杂项服务 / Block game-center & misc services in background |
| power_cap_wakelocks (开/on) | 后台 WakeLock 无限期改 60s、超长截断；音视频/导航/推送白名单 / Cap background wakelocks; audio/video/nav/push whitelisted |
| power_relax_alarms (关/off) | 后台 setExact* 降级为非精确闹钟 / Relax exact alarms in background |
| power_tombstone_mode (关/off) | 激进墓碑：进后台立即停保活与杂项服务组 / Aggressive tombstone: stop keep-alive & misc services on background |
| power_tombstone_keep_push (开/on) | 墓碑/后台拦截时保留消息推送保活（MSF/推送服务/推送唤醒锁豁免） / Keep message-push alive under tombstone |
| ad_block_splash (开/on) | 拦截开屏广告：掐断 vas-splash 缓存投喂与广告跳转闸门 / Block splash ads at cache-feed & jump-gate |
| report_clean_env (开/on) | 环境探测清洗：`PackageUtil.isAppInstalled` 对 xposed/magisk/su 等关键词一律回报“未安装” |
| hotfix_disable_redirect (开/on) | QFix 重定向中心失效：所有热修补丁退化基线（`PatchRedirectCenter.getRedirector` 返回 null） |
| hotfix_block_dexpatch (开/on) | 拦截 `DexPatchInstaller.installDexPatch` 与 Tinker 补丁服务 |

`report_clean_env` / `hotfix_*` 三项是从 v1.1.3 恢复到 v1.5.0 的能力，在 9.3.85 上锚点仍有效。

### v1.4.x 能力（Play 8.2.11 分支，本版一并保留 / Play-only branch)

- 转发与消息：合并转发/嵌套转发预加载与重试、单会话分页（本地加宽，不动服务端请求）、气泡换行修复；
- 图片：全原图档（气泡/查看器，按原图长边钳制显示盒）、图片预加载、缩略图放大；
- Play 8.2.11 专修：夜间模式主题一键修复（9 套主题 + currentThemeId 回写）、主题下载修复、升级守卫；
- 其他修复：分享卡片/跳转、视频地址 host 字段、doze 白名单一键移除（需 root）；
- 系统框架收敛（可选，system_server 内生效，默认关）：夜间精确闹钟降级、拒绝 WakeLock、拦截后台服务；
- 厂商推送注入（可选）：荣耀/小米/OPPO 已实机，vivo 无设备未实证。

`MainHook` 用 `appInfo.versionCode == 1380` 判定 Play 版；NT 线（9.3.x）只装通用 + 省电 + 去开屏 + 环境清洗 + 热更守卫。

## QQ 9.3.85.43200 适配核查 / Verification against 9.3.85

用 DexSQL 直接查目标 APK（41 个 dex，versionCode 16920），NT 分支依赖的锚点逐条核对：

| 锚点 / Anchor | 9.3.85.43200 结果 |
| --- | --- |
| `com.tencent.mobileqq.vassplash.common.c#a(String, Set) -> HashMap` | 存在；调用方 `splashad.j#a`、`vassplash.common.c#j` 未变 |
| `com.tencent.mobileqq.splashad.w#h(SplashActivity, QQAppInterface) -> boolean` | 存在；唯一调用方仍是 `SplashActivity#dealFromSplashAD` |
| `com.tencent.mobileqq.app.CoreService#startCoreService(boolean)` / `startTempService()` / `stopCoreService()` | 全部存在；调用方仍是 `guard.*` 系列 |
| `com.tencent.mobileqq.utils.PackageUtil#isAppInstalled(Context, String)` | 存在（崩溃诊断上报链路） |
| `com.tencent.mobileqq.statistics.QQBeaconReport#realReport(...)` | 存在 |
| `com.tencent.mobileqq.qfix.redirect.PatchRedirectCenter#getRedirector(I)` | 存在（另有 `(I,S)` 重载） |
| `com.tencent.hotpatch.DexPatchInstaller#installDexPatch(Context, boolean)` | 存在 |
| `com.tencent.tinker.lib.service.TinkerPatchForeService` | 存在 |
| Wadl / YunGame / WinkPublish / ColorNoteSmallScreen / Ilink2KeepAlive 服务类 | 8 个类全部存在 |
| `com.tencent.mobileqq.activity.SplashActivity`（配置投递钩子） | 存在 |

真机日志（v1.5.x 重建版，QQ 9.3.85 / versionCode 16920，Android 13）：

```
[QQTamer] hostFlavor=nt versionCode=16920
[QQTamer] hookedAll(isAppInstalled, argc=2) on com.tencent.mobileqq.utils.PackageUtil
[QQTamer] hookedAll(getRedirector, argc=1) on com.tencent.mobileqq.qfix.redirect.PatchRedirectCenter
[QQTamer] hookedAll(a, argc=2) on com.tencent.mobileqq.vassplash.common.c
[QQTamer] hookedAll(h, argc=2) on com.tencent.mobileqq.splashad.w
[QQTamer] hookedAll(startCoreService, argc=1) on com.tencent.mobileqq.app.CoreService
[QQTamer] startService filter installed (8 suffixes, bg=true)
[QQTamer] hookedAll android.os.PowerManager$WakeLock#acquire
[QQTamer] blocked DexPatchInstaller.installDexPatch
[QQTamer] blocked CoreService.startCoreService (background) #1
[QQTamer] tombstone: stopped com.tencent.gamecenter.wadl.api.impl.WadlProxyService
[QQTamer] tombstone: stopped com.tencent.gamecenter.wadl.biz.service.WadlJsBridgeService
...（7 个杂项服务全部 stop）
[QQTamer] tombstone: stopped com.tencent.luggage.login.ilink2service.Ilink2KeepAliveService
```

`confSrc=tmp-conf` + `effective: splashAd=false tombstone=true alive=true` 与写入的配置一致，
`/data/data/com.tencent.mobileqq/files/qq_tamer_alive.txt` 也按 `debug_alive_marker` 落盘，配置链路通。

## 配置如何生效 / How settings reach the host

1. **conf 文件（实测可用）**：设置页每次切换开关都会把配置写到
   `/data/local/tmp/qq_tamer.conf`、`/data/system/qq_tamer.conf`、`/data/adb/qq_tamer/qq_tamer.conf`（`su` + `chmod 644`）；
   hook 侧按 `qq_tamer.conf` 优先读取，日志 `confSrc=tmp-conf`。
2. **XSharedPreferences**：LSPosed 会把模块 prefs 重定向到 `/data/misc/apexdata/<uuid>/prefs/com.tamer.qq/`，
   默认 `0660`，QQ 进程读不到就静默回退默认值（日志 `canRead=false`）。设置页会把该文件 chmod 成 `0644`
   （`makeWorldReadable()`），修复后 `confSrc=xsp` 且开关值生效。
3. **ConfigProvider**：`content://com.tamer.qq.config/prefs`，在 Android 11+ 受包可见性限制，
   本机实测 QQ 侧报 `No content provider`，仅作为兜底。

> 首次在设置页切换开关时，Magisk 会弹一次 root 授权（模块需要 root 才能写 `/data/local/tmp`）。
> 不授予 root 时，开关只会留在模块自己的 prefs 里，QQ 侧读不到。

## QQ 设置页入口 / Entry inside QQ settings

v1.5.1 起在 QQ 自己的「设置 → 功能」分组末尾注入一项 **QQTamer**，点击打开模块的 QQ 风格设置页
（不用再去桌面找图标）。入口图标复用设置页里已有条目的图标 id（优先「通用」），风格与 QQ 自带条目一致。

| 依赖锚点（9.3.85.43200 已核对） | 用途 |
| --- | --- |
| `com.tencent.mobileqq.setting.main.b#f(Context)List` | 返回全部设置分组，hook 后往目标分组追加条目 |
| `com.tencent.mobileqq.setting.processor.b` | 分组对象：`a` = 条目 List（getter `b()`）、`b` = 标题（getter `c()`） |
| `com.tencent.mobileqq.setting.processor.i(Context,int,CharSequence,int,String)` | 普通设置项构造 |
| `com.tencent.mobileqq.setting.processor.i#B(kotlin.jvm.functions.Function0)` | 点击回调（用动态代理实现） |

首次点击会弹 QQ 自己的「即将离开QQ 打开其他应用」确认，选「允许」即可。
日志链路：`SettingEntry armed on …main.b#f` → `SettingEntry injected into 分组「功能」` →
`SettingEntry: 已打开模块设置页`。

![QQ 设置页内的站内设置页](docs/settings-panel.png)

v1.5.2 起默认走**站内设置页**：点击入口直接在当前 QQ Activity 上铺一层整页 Dialog（代码绘制，
浅灰底 + 白色卡片 + 蓝色自绘开关），不再离开 QQ、不再有跳转确认。开关写入 QQ 自己的
`files/qq_tamer_host.conf`（0644），hook 侧 `QQConfig` 候选路径已包含它，因此站内开关**不需要 root**；
改完强制停止 QQ 重开生效。日志：`SettingEntry: 已在 QQ 内打开设置页` → `SettingPanel saved …` →
重启后 `confSrc=host-conf`。若站内页构造失败会自动回退到打开模块 Activity。

## 设计原则（风控优先）/ Design principles (risk-control first)

- 只做 Java 层钩子，不碰 native 库、不碰 MSF 协议与登录链路 / Java-layer hooks only;
- 省电类钩子仅后台生效，前台体验零改动 / Power hooks act only in background;
- 不做任何“返回假数据”式欺骗（环境清洗只针对模块自身可探测的包名查询）；
- 全部开关独立容错，任一 Hook 失败不影响宿主运行 / Every hook is fault-isolated.

## 安装使用 / Installation

1. Magisk/KernelSU + Zygisk + LSPosed 环境 / rooted device with Zygisk + LSPosed;
2. 安装 `apk/QQTamer-v1.5.2.apk`（或自行构建的 `dist/QQTamer-v1.5.2.apk`）;
3. LSPosed 中启用模块，作用域勾选 **QQ(com.tencent.mobileqq)**；启用「系统框架收敛」时再勾 **Android 系统**;
4. 打开模块桌面图标可调开关（纯代码 UI，无资源依赖）;
5. **强制停止 QQ 后重新打开**生效。

日志：logcat / LSPosed 日志过滤 `QQTamer`。

## 构建 / Build

仓库自带完整流水线，只依赖 Python 3 与 Android SDK build-tools 36：

    python tools/build_apk.py

流程：`aapt2` 编译资源并链接清单 → `javac`（UTF-8, Java 8 目标）→ `d8` → 组包 → `zipalign` → `apksigner`。
签名默认用 `~/.android/debug.keystore`（可用 `QQTAMER_KEYSTORE` 覆盖），仓库不含任何密钥。

依赖：`de.robv.android.xposed:api:82`（compileOnly，需在 Gradle 缓存里存在一次；路径见脚本顶部）。
SDK 路径读 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties`。

> 上游原来的 `tools/build_module.py` 依赖未发布的共享构件 `common/builder.py`，从仓库直接构建会失败；
> v1.5.0 起 `tools/build_apk.py` 是自包含的，`build_module.py` 仅作为历史入口保留。

## 已知限制 / Known limitations

- 消息流/空间/小世界信息流广告未处理 / AIO feed / Qzone / mini-world in-feed ads not handled;
- 仅主进程生效（`:MSF`/`:peak` 等子进程跳过）;
- NT 分支只有通用能力（省电/去开屏/环境清洗/热更守卫）；Play 分支专修项未在 NT 上启用;
- 9.3.85.43200 已实机回归：hook 全部 armed、墓碑停服务、CoreService 拦截、配置链路（conf 文件）均验证通过;
- QQ 升级可能使混淆锚点漂移，升级后先看 `hook FAILED` 日志。

## 鸣谢 / Acknowledgments

| 项目 / Project | 贡献 / Contribution | 链接 / Link |
| --- | --- | --- |
| **NTQQBattery** | 墓碑模式与后台服务收敛思路、模块结构参考 | https://modules.lsposed.org/module/com.wkeqin.ntqqbattery |
| **QQNTHookBypass** | 环境检测对抗要安静地“说谎” | https://modules.lsposed.org/module/io.github.jhl337.qqhook/ |
| **TSBattery** | 后台唤醒抑制 | https://github.com/Xposed-Modules-Repo/com.fankes.tsbattery |
| **HonorMarketTamer** | 容错 Hook 模式与踩坑体系 | https://github.com/mengwuzhuanshou/HonorMarketTamer |

## 许可证 / License

MIT © mengwuzhuanshou。详见 LICENSE。/ MIT. See LICENSE.
