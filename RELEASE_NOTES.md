## v1.5.2（versionCode 103）站内设置页（不离开 QQ）

- 点击 QQ 设置里的 **QQTamer** 入口，改为在 QQ 进程内直接展开整页设置（Dialog + ScrollView，全代码绘制，
  浅灰底 + 白色圆角卡片 + 蓝色 Switch），**不再跳转模块 App、不再弹「即将离开QQ」确认**。
- 配置写入 QQ 自己的 `files/qq_tamer_host.conf`（0644）：QQ 进程有写权限，hook 侧 `QQConfig` 的候选路径
  本来就包含 `/data/user/0/com.tencent.mobileqq/files/qq_tamer_host.conf`，所以站内开关**不需要 root**、
  也不用跨进程读写模块 prefs；改完强制停止 QQ 重开生效。
- 真机验证：`SettingEntry: 已在 QQ 内打开设置页` → 切换「降级后台精确闹钟」→
  `SettingPanel saved /data/user/0/com.tencent.mobileqq/files/qq_tamer_host.conf` →
  重启 QQ 后 `confSrc=host-conf gen=1796354079120`，`alarm=true` 已生效。

---

## v1.5.1（versionCode 102）QQ 设置页总入口

- **在 QQ 自己的「设置 → 功能」分组里加了一个 QQTamer 入口**，点击打开模块的 QQ 风格设置页，
  不用再去桌面找图标。入口图标复用设置页里已有条目的图标 id（优先「通用」），文案/副标题随模块走。
  锚点：`com.tencent.mobileqq.setting.main.b#f(Context)List`（分组列表）、
  `setting.processor.b`（分组，`a`=条目 List、`b`=标题）、
  `setting.processor.i(Context,int,CharSequence,int,String)` + `B(Function0)`（条目与点击回调）。
- 首次点击会弹 QQ 自己的「即将离开QQ 打开其他应用」确认，选「允许」即可。
- 真机验证（QQ 9.3.85 / 16920）：日志 `SettingEntry armed on …main.b#f` →
  打开设置页后 `SettingEntry injected into 分组「功能」` → 点击 `SettingEntry: 已打开模块设置页`，
  任务栈出现 `com.tamer.qq/.ui.SettingsActivity`。

---

## v1.5.0（versionCode 101）QQ 9.3.85.43200 适配

- **适配 QQ 9.3.85.43200（versionCode 16920）**：NT 分支依赖的锚点全部复核通过（vas-splash 缓存读取、
  `SplashActivity.dealFromSplashAD` 跳转闸门、CoreService 保活/停止、8 个杂项服务、PackageUtil、
  QQBeaconReport、PatchRedirectCenter、DexPatchInstaller、TinkerPatchForeService）。
- **源码树恢复**：仓库源码此前只到 v1.1.3，发布件却停在 v1.4.95（源码未并入）。本版把
  `apk/QQTamer-v1.4.95.apk` 的 179 个 `com.tamer.qq.*` 类反编译回 `app/src/main/java`，
  现在仓库源码与发布件同源。
- **补回两项被 v1.4.95 移除的能力**：环境探测清洗（`PackageUtil.isAppInstalled`）与热更新守卫
  （QFix 重定向中心 + DexPatch + Tinker 服务），9.3.85 上锚点仍有效；对应开关
  `report_clean_env` / `hotfix_disable_redirect` / `hotfix_block_dexpatch`。
- **自带可复现构建**：新增 `tools/build_apk.py`（aapt2 + javac + d8 + zipalign + apksigner），
  不再依赖未发布的共享构件 `common/builder.py`。
- 真机日志（同源 v1.4.95 发布件）：`hostFlavor=nt versionCode=16920`，splash / CoreService /
  startService filter / WakeLock 全部 armed，后台成功拦截 `CoreService.startCoreService`。

---

## v1.4.95（versionCode 100）

> 汇总 v1.1.5 之后所有设备版迭代。宿主：Play 版 QQ 8.2.11（versionCode 1380）；NT 9.3.x 为兼容组。

- **转发与消息**：合并转发/嵌套转发预加载与重试、单会话分页（本地加宽，不动服务端请求）、气泡换行修复。
- **图片**：全原图档（气泡/查看器，按原图长边钳制显示盒）、图片预加载、缩略图放大。
- **Play 8.2.11 专修**：夜间模式主题一键修复（9 套主题 + currentThemeId 回写）、主题下载修复、
  升级守卫、分享卡片/跳转与视频地址 host 修复。
- **省电与系统框架**：保留原后台收敛；新增 system_server 夜间收敛（闹钟/WakeLock/后台服务，默认关）
  与 doze 白名单一键移除（需 root）。
- **厂商推送注入**：荣耀/小米/OPPO 已实机，vivo 无设备未实证；纯 LSP 注入，不重签宿主。

---

Release v1.1.3（versionCode 5）

⚠ AI-generated module / 本模块由 AI 生成，代码未经人工长期审计，请自行评估风险。

## 更新内容 / What's new

- **更换签名密钥**：旧签名密钥密码曾泄露，已废弃并换新钥重新签名；与 1.1.2 及更早版本签名不兼容，
  安装前请先卸载旧版本。
- 墓碑模式新增「保留消息推送保活」开关（默认开）：MSF/推送服务/推送唤醒锁豁免，收消息不受影响。
- WakeLock 豁免判定加实例级缓存，省去重复反射。
- 前后台转换日志改为每冷启动各记一次。
- 构建引擎统一到工作区共享构件 common/。

## 环境要求 / Requirements

- 已 root + Zygisk + LSPosed
- QQ 9.3.x（实测 9.3.35 / versionCode 15560）

安装后请在 LSPosed 勾选作用域「QQ(com.tencent.mobileqq)」并强制停止 QQ 后重开。
