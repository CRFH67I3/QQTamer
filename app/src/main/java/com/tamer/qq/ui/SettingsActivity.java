package com.tamer.qq.ui;

/* JADX INFO: loaded from: classes.dex */
public class SettingsActivity extends android.app.Activity {
    private android.widget.LinearLayout root;
    private android.widget.TextView themeStatus;
    private android.widget.TextView wlStatus;

    /** 原 APK 里由 javac 生成的合成访问器，反编译后调用点仍在；这里补回。 */
    static android.widget.TextView access$1000(SettingsActivity activity) {
        return activity.themeStatus;
    }

    @Override // android.app.Activity
    protected void onCreate(android.os.Bundle bundle) {
        java.lang.String str;
        super.onCreate(bundle);
        makeWorldReadable();
        int iMax = java.lang.Math.max(1, java.lang.Math.round(getResources().getDisplayMetrics().density));
        android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
        scrollView.setLayoutParams(new android.view.ViewGroup.LayoutParams(-1, -1));
        scrollView.setBackgroundColor(android.graphics.Color.parseColor("#FAFAFA"));
        this.root = new android.widget.LinearLayout(this);
        this.root.setOrientation(1);
        this.root.setPadding(iMax * 20, iMax * 24, iMax * 20, iMax * 40);
        scrollView.addView(this.root, new android.view.ViewGroup.LayoutParams(-1, -2));
        setContentView(scrollView);
        android.widget.TextView textView = new android.widget.TextView(this);
        textView.setText("QQ 净化助手 (QQTamer)");
        textView.setTextColor(android.graphics.Color.parseColor("#111111"));
        textView.setTextSize(22.0f);
        textView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        this.root.addView(textView);
        addSpace(iMax * 4);
        android.widget.TextView textView2 = new android.widget.TextView(this);
        textView2.setText("目标应用：com.tencent.mobileqq（手机 QQ 9.x / 8.2.11 Play）\n① QQ 省电/去开屏广告：进程内 Java 钩子，仅后台生效；\n② 系统框架收敛(实验)：在 system_server 按包名/夜间窗口收敛，QQ 零注入，默认关，需在 LSPosed 同时勾选\"系统框架(android)\"作用域并重启手机。\n修改任意开关后，请按各分组提示重启对应进程。");
        textView2.setTextColor(android.graphics.Color.parseColor("#666666"));
        textView2.setTextSize(13.0f);
        this.root.addView(textView2);
        addSpace(iMax * 8);
        try {
            android.content.pm.PackageInfo packageInfo = getPackageManager().getPackageInfo(com.tamer.qq.QQConfig.TARGET_PKG, 0);
            if (packageInfo != null && packageInfo.versionCode == 1380) {
                str = "宿主：手机 QQ " + packageInfo.versionName + "(" + packageInfo.versionCode + ") → Play 彩蛋组（防升级/主题修复/图片清晰度）；省电与开屏广告组不装载";
            } else {
                str = "宿主：手机 QQ " + packageInfo.versionName + "(" + packageInfo.versionCode + ") → 标准组（省电/开屏广告）";
            }
        } catch (java.lang.Throwable th) {
            str = "宿主：未检测到手机 QQ —— 开关仅写入配置，宿主侧不会生效";
        }
        android.widget.TextView textView3 = new android.widget.TextView(this);
        textView3.setText(str);
        textView3.setTextColor(android.graphics.Color.parseColor("#1E88E5"));
        textView3.setTextSize(13.0f);
        this.root.addView(textView3);
        addSpace(iMax * 16);
        addSwitch(com.tamer.qq.QQConfig.KEY_MASTER, "模块总开关", "Master switch", "关闭后模块完全休眠，等同未启用");
        section("省电", "Power saving (background-only)");
        addSwitch(com.tamer.qq.QQConfig.KEY_KEEPALIVE, "拦截后台保活服务", "Block background keep-alive", "后台期间拦截并停止 CoreService(GuardManager) 前台保活；前台不受影响");
        addSwitch(com.tamer.qq.QQConfig.KEY_BG_SERVICES, "拦截后台杂项服务", "Block misc background services", "游戏中心(Wadl)/云游戏/小世界发布/彩签/ilink 保活等服务的后台启动");
        addSwitch(com.tamer.qq.QQConfig.KEY_WAKELOCK_CAP, "截断后台 WakeLock", "Cap background wakelocks", "后台期间无限期锁改为 60 秒、超长超时截断；音视频/导航/推送场景自动放行");
        addSwitch(com.tamer.qq.QQConfig.KEY_ALARM_RELAX, "降级后台精确闹钟", "Relax background alarms", "默认关闭；开启后后台 setExact* 退化为非精确，省电但可能延迟提醒");
        addSwitch(com.tamer.qq.QQConfig.KEY_TOMBSTONE, "墓碑模式(激进)", "Tombstone mode (aggressive)", "默认关闭；进后台立刻停掉保活与杂项服务组，推送可能变慢，出问题先关它");
        addSwitch(com.tamer.qq.QQConfig.KEY_TOMBSTONE_KEEP_PUSH, "墓碑保留消息推送保活", "Keep push alive in tombstone", "默认开启；墓碑/后台拦截时豁免 MSF、推送服务与推送唤醒锁，收消息不受影响");
        section("开屏广告", "Splash ads");
        addSwitch(com.tamer.qq.QQConfig.KEY_SPLASH_AD, "拦截开屏广告", "Block splash ads", "掐断 vas-splash 缓存投喂与广告后跳转闸门；冷启动直达主页");
        section("图片清晰度（Play 8.2.11）", "Image quality (Play 8.2.11)");
        addSwitch(com.tamer.qq.QQConfig.KEY_PIC_RAW_ORIGINAL, "全原图（气泡/查看器直出原图档）", "Always original images", "rawMsgUrl 存在即走原图档并按原图长边钳制显示盒（显示不超源，不糊）；服务端 rkey 失效的历史图可能加载失败，关闭即回退 720 档");
        section("夜间模式一键修复（Play 8.2.11）", "Night mode one-click repair (Play 8.2.11)");
        android.widget.TextView textView4 = new android.widget.TextView(this);
        textView4.setText("🌙 一键恢复夜间模式主题包（重装 QQ 后点这个）");
        textView4.setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
        textView4.setBackgroundColor(android.graphics.Color.parseColor("#6A1B9A"));
        textView4.setGravity(17);
        textView4.setPadding(iMax * 12, iMax * 10, iMax * 12, iMax * 10);
        textView4.setOnClickListener(new android.view.View.OnClickListener() { // from class: com.tamer.qq.ui.SettingsActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.tamer.qq.ui.SettingsActivity.this.repairNightTheme();
            }
        });
        this.root.addView(textView4, new android.view.ViewGroup.LayoutParams(-1, -2));
        addSpace(iMax * 4);
        this.themeStatus = new android.widget.TextView(this);
        this.themeStatus.setText("重装/降级 QQ 后主题资源会随数据清空而丢失，导致夜间模式切换失败。\n点上方按钮：①把内置主题包（2920 夜间等 9 套）落位进 QQ 数据目录；②SP 写 currentThemeId=2920；③打开模块内推送开关。重开 QQ 后，钩子在冷启动时补齐主题元数据并在进程内把夜间主题推过去生效，不用再手动去 QQ 主题页选。\n若仍失败：确认已给本应用 root 授权、且 LSPosed 已对本模块勾选 QQ 作用域，再点一次并重开 QQ。");
        this.themeStatus.setTextColor(android.graphics.Color.parseColor("#888888"));
        this.themeStatus.setTextSize(12.0f);
        this.root.addView(this.themeStatus);
        addSpace(iMax * 8);
        section("系统框架收敛（实验，system_server 内生效，默认全关）", "System framework guard (experimental)");
        addSwitch(com.tamer.qq.QQConfig.KEY_SYS_GUARD, "启用系统框架收敛", "Enable system guard", "总闸；在系统框架内按包名收敛，QQ 等目标应用进程零注入；改动需重启手机");
        addSwitch(com.tamer.qq.QQConfig.KEY_SYS_ALARM, "夜间精确闹钟降级", "Night exact-alarm relax", "夜间窗口内目标应用的 WAKEUP 精确闹钟放宽为 10 分钟窗口");
        addSwitch(com.tamer.qq.QQConfig.KEY_SYS_WL, "夜间拒绝 WakeLock", "Night wakelock deny", "夜间窗口内目标应用的唤醒锁申请被忽略（熄屏防唤醒）");
        addSwitch(com.tamer.qq.QQConfig.KEY_SYS_SVC, "夜间拦截后台服务", "Night background-service block", "夜间窗口内目标应用的后台服务拉起被拦截");
        addSwitch(com.tamer.qq.QQConfig.KEY_SYS_BG_ONLY, "仅目标非前台时收敛", "Only when target in background", "关闭=只按夜间窗口；开启=夜间窗口 或 非前台时均收敛（前台判定失败则不动）");
        addSwitch(com.tamer.qq.QQConfig.KEY_SYS_KEEP_CALL, "保留推送/通话链路", "Keep push & call alive", "默认开启；msf/push/call/voip/rtc 的唤醒锁与服务一律放行，保证厂商离线推送送不了的 QQ 通话来电可达");
        section("doze 白名单（省电 · 一键 · 需 root）", "Doze whitelist (power saving, root)");
        android.widget.TextView textView5 = new android.widget.TextView(this);
        textView5.setText("⚡ 一键移出 doze 白名单（省电）");
        textView5.setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
        textView5.setBackgroundColor(android.graphics.Color.parseColor("#00695C"));
        textView5.setGravity(17);
        textView5.setPadding(iMax * 12, iMax * 10, iMax * 12, iMax * 10);
        textView5.setOnClickListener(new android.view.View.OnClickListener() { // from class: com.tamer.qq.ui.SettingsActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.tamer.qq.ui.SettingsActivity.this.removeDozeWhitelist();
            }
        });
        this.root.addView(textView5, new android.view.ViewGroup.LayoutParams(-1, -2));
        addSpace(iMax * 4);
        this.wlStatus = new android.widget.TextView(this);
        this.wlStatus.setText("移出 doze 白名单后，系统 Doze 才能在深睡时管束 QQ（省电）。\n⚠ 需要 root：本应用须在 root 管理器（Magisk 等）里被授予 root，否则点按钮会提示无权限。收 push 不受白名单影响（厂商推送是系统级），移出的代价是纯在线 IM 实时性略降；想加回：root 执行 cmd deviceidle whitelist +com.tencent.mobileqq。");
        this.wlStatus.setTextColor(android.graphics.Color.parseColor("#888888"));
        this.wlStatus.setTextSize(12.0f);
        this.root.addView(this.wlStatus);
        addSpace(iMax * 8);
        addSpace(iMax * 20);
        android.widget.TextView textView6 = new android.widget.TextView(this);
        textView6.setText("⚠ 本模块由 AI 生成，请自行评估风险。/ AI-generated; use at your own discretion.\n\n高级配置(conf 字符串键)：/data/local/tmp/qq_tamer.conf\n  sys_night_start=23:30  sys_night_end=07:30\n  sys_packages=com.tencent.mobileqq（逗号分隔，可加任意系统应用）\nQQ 侧生效：强制停止 QQ 重开；系统框架生效：重启手机。\n\n风控提示：不碰登录/MSF 协议，QQ 进程内只做 Java 层后台收敛；请勿叠加多个同类模块。\n日志：logcat/LSPosed 日志过滤 QQTamer。\n\nIf switches don't work: enable module in LSPosed (scope: QQ + Android system), force-stop QQ (system changes need reboot).");
        textView6.setTextColor(android.graphics.Color.parseColor("#999999"));
        textView6.setTextSize(12.0f);
        this.root.addView(textView6);
        syncConfigFile();
    }

    private void section(java.lang.String str, java.lang.String str2) {
        int iMax = java.lang.Math.max(1, java.lang.Math.round(getResources().getDisplayMetrics().density));
        android.widget.TextView textView = new android.widget.TextView(this);
        textView.setText(str);
        textView.setTextColor(android.graphics.Color.parseColor("#1E88E5"));
        textView.setTextSize(15.0f);
        textView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        textView.setPadding(0, iMax * 8, 0, 0);
        this.root.addView(textView);
        android.widget.TextView textView2 = new android.widget.TextView(this);
        textView2.setText(str2);
        textView2.setTextColor(android.graphics.Color.parseColor("#7FA6D9"));
        textView2.setTextSize(11.0f);
        textView2.setPadding(0, 0, 0, iMax * 8);
        this.root.addView(textView2);
    }

    private void addSwitch(final java.lang.String str, java.lang.String str2, java.lang.String str3, java.lang.String str4) {
        int iMax = java.lang.Math.max(1, java.lang.Math.round(getResources().getDisplayMetrics().density));
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(0, iMax * 10, 0, iMax * 10);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(this);
        linearLayout2.setOrientation(1);
        android.widget.TextView textView = new android.widget.TextView(this);
        textView.setText(str2);
        textView.setTextColor(android.graphics.Color.parseColor("#222222"));
        textView.setTextSize(16.0f);
        linearLayout2.addView(textView);
        android.widget.TextView textView2 = new android.widget.TextView(this);
        textView2.setText(str3);
        textView2.setTextColor(android.graphics.Color.parseColor("#AAAAAA"));
        textView2.setTextSize(11.0f);
        linearLayout2.addView(textView2);
        android.widget.TextView textView3 = new android.widget.TextView(this);
        textView3.setText(str4);
        textView3.setTextColor(android.graphics.Color.parseColor("#888888"));
        textView3.setTextSize(12.0f);
        linearLayout2.addView(textView3);
        linearLayout.addView(linearLayout2, new android.widget.LinearLayout.LayoutParams(0, -2, 1.0f));
        android.widget.Switch r0 = new android.widget.Switch(this);
        r0.setChecked(getSp().getBoolean(str, com.tamer.qq.QQConfig.defaultValueOf(str)));
        r0.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() { // from class: com.tamer.qq.ui.SettingsActivity.3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(android.widget.CompoundButton compoundButton, boolean z) {
                java.lang.String str5;
                com.tamer.qq.ui.SettingsActivity.this.getSp().edit().putBoolean(str, z).apply();
                com.tamer.qq.ui.SettingsActivity.this.getSp().edit().putLong(com.tamer.qq.QQConfig.KEY_CONF_GEN, java.lang.System.currentTimeMillis()).apply();
                com.tamer.qq.ui.SettingsActivity.this.makeWorldReadable();
                com.tamer.qq.ui.SettingsActivity.this.syncConfigFile();
                if (str.startsWith("sys_")) {
                    str5 = "已保存，需重启手机生效";
                } else {
                    str5 = "已保存，强制停止 QQ 重开后生效";
                }
                android.widget.Toast.makeText(com.tamer.qq.ui.SettingsActivity.this, str5, 0).show();
            }

            /* JADX INFO: renamed from: com.tamer.qq.ui.SettingsActivity$3$1, reason: invalid class name */
            class AnonymousClass1 implements java.lang.Runnable {
                final /* synthetic */ java.lang.StringBuilder val$status;

                AnonymousClass1(java.lang.StringBuilder sb) {
                    this.val$status = sb;
                }

                @Override // java.lang.Runnable
                public void run() {
                    com.tamer.qq.ui.SettingsActivity.access$1000(com.tamer.qq.ui.SettingsActivity.this).setText(this.val$status.toString());
                    android.widget.Toast.makeText(com.tamer.qq.ui.SettingsActivity.this, "夜间模式修复已执行，详见下方", 0).show();
                }
            }
        });
        linearLayout.addView(r0, new android.view.ViewGroup.LayoutParams(-2, -2));
        this.root.addView(linearLayout, new android.view.ViewGroup.LayoutParams(-1, -2));
    }

    private void addSpace(int i) {
        this.root.addView(new android.view.View(this), new android.view.ViewGroup.LayoutParams(1, i));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public android.content.SharedPreferences getSp() {
        return getSharedPreferences(com.tamer.qq.QQConfig.PREFS_NAME, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncConfigFile() {
        int iWaitFor;
        int iWaitFor2;
        int iWaitFor3;
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis();
        getSp().edit().putLong(com.tamer.qq.QQConfig.KEY_CONF_GEN, jCurrentTimeMillis).apply();
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (java.lang.String str : com.tamer.qq.QQConfig.BOOLEAN_KEYS) {
            if (getSp().contains(str)) {
                sb.append(str).append('=').append(getSp().getBoolean(str, com.tamer.qq.QQConfig.defaultValueOf(str))).append('\n');
            }
        }
        for (java.lang.String str2 : com.tamer.qq.QQConfig.STRING_KEYS) {
            if (getSp().contains(str2)) {
                sb.append(str2).append('=').append(getSp().getString(str2, com.tamer.qq.QQConfig.defaultStringOf(str2))).append('\n');
            }
        }
        sb.append(com.tamer.qq.QQConfig.KEY_CONF_GEN).append('=').append(jCurrentTimeMillis).append('\n');
        try {
            byte[] bytes = sb.toString().getBytes("UTF-8");
            try {
                writeConf(new java.io.File(getFilesDir(), com.tamer.qq.QQConfig.CONF_NAME), bytes);
            } catch (java.lang.Throwable th) {
            }
            try {
                java.io.File file = new de.robv.android.xposed.XSharedPreferences(com.tamer.qq.QQConfig.MODULE_PKG, com.tamer.qq.QQConfig.PREFS_NAME).getFile();
                if (file != null && file.getParentFile() != null) {
                    writeConf(new java.io.File(file.getParentFile(), com.tamer.qq.QQConfig.CONF_NAME), bytes);
                }
            } catch (java.lang.Throwable th2) {
            }
            try {
                java.io.File file2 = new java.io.File(getFilesDir(), "qq_tamer_global.tmp");
                writeConf(file2, bytes);
                try {
                    java.lang.ProcessBuilder processBuilder = new java.lang.ProcessBuilder("su", "-c", "cat '" + file2.getAbsolutePath() + "' > /data/local/tmp/" + com.tamer.qq.QQConfig.CONF_NAME + " && chmod 644 /data/local/tmp/" + com.tamer.qq.QQConfig.CONF_NAME);
                    processBuilder.redirectErrorStream(true);
                    iWaitFor = processBuilder.start().waitFor();
                } catch (java.lang.Throwable th3) {
                    android.util.Log.e(com.tamer.qq.hooks.HookUtil.TAG, "su conf sync ex: " + th3);
                    iWaitFor = -1;
                }
                android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "global conf sync rc=" + iWaitFor + " (0 = ok; 其它值/异常 = root 未授权或 su 不可用，开关可能不生效)");
                try {
                    java.lang.ProcessBuilder processBuilder2 = new java.lang.ProcessBuilder("su", "-c", "cat '" + file2.getAbsolutePath() + "' > /data/system/" + com.tamer.qq.QQConfig.CONF_NAME + " && chmod 644 /data/system/" + com.tamer.qq.QQConfig.CONF_NAME);
                    processBuilder2.redirectErrorStream(true);
                    iWaitFor2 = processBuilder2.start().waitFor();
                } catch (java.lang.Throwable th4) {
                    android.util.Log.e(com.tamer.qq.hooks.HookUtil.TAG, "system conf sync ex: " + th4);
                    iWaitFor2 = -1;
                }
                android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "system conf sync rc=" + iWaitFor2);
                try {
                    java.lang.ProcessBuilder processBuilder3 = new java.lang.ProcessBuilder("su", "-c", "mkdir -p /data/adb/qq_tamer && cat '" + file2.getAbsolutePath() + "' > " + com.tamer.qq.QQConfig.ADB_CONF_DIR + "/" + com.tamer.qq.QQConfig.CONF_NAME + " && chmod 644 " + com.tamer.qq.QQConfig.ADB_CONF_DIR + "/" + com.tamer.qq.QQConfig.CONF_NAME);
                    processBuilder3.redirectErrorStream(true);
                    iWaitFor3 = processBuilder3.start().waitFor();
                } catch (java.lang.Throwable th5) {
                    android.util.Log.e(com.tamer.qq.hooks.HookUtil.TAG, "su adb-conf sync ex: " + th5);
                    iWaitFor3 = -1;
                }
                android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "adb-conf sync rc=" + iWaitFor3);
                try {
                    java.io.File[] externalMediaDirs = getExternalMediaDirs();
                    if (externalMediaDirs != null) {
                        for (int i = 0; i < externalMediaDirs.length; i++) {
                            if (externalMediaDirs[i] != null) {
                                writeConf(new java.io.File(externalMediaDirs[i], com.tamer.qq.QQConfig.CONF_NAME), bytes);
                                break;
                            }
                        }
                    }
                } catch (java.lang.Throwable th6) {
                }
                file2.delete();
            } catch (java.lang.Throwable th7) {
                android.util.Log.e(com.tamer.qq.hooks.HookUtil.TAG, "global conf sync ex", th7);
            }
            try {
                com.tamer.qq.ConfigProvider.ensureGrant(this);
            } catch (java.lang.Throwable th8) {
                android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "provider grant failed: " + th8);
            }
        } catch (java.lang.Throwable th9) {
        }
    }

    private static java.lang.String HookUtilTag() {
        return com.tamer.qq.hooks.HookUtil.TAG;
    }

    private void writeConf(java.io.File file, byte[] bArr) {
        try {
            java.io.OutputStreamWriter outputStreamWriter = new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), "UTF-8");
            outputStreamWriter.write(new java.lang.String(bArr, "UTF-8"));
            outputStreamWriter.flush();
            outputStreamWriter.close();
            android.system.Os.chmod(file.getAbsolutePath(), 420);
        } catch (java.lang.Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeWorldReadable() {
        // LSPosed 会把模块的 SharedPreferences 重定向到 /data/misc/apexdata/<uuid>/prefs/<pkg>/，
        // 默认 0660；QQ 进程读不到就会静默回退默认值。这里按真实路径 chmod 0644。
        java.io.File prefs = null;
        try {
            java.lang.reflect.Method m = getBaseContext().getClass()
                    .getDeclaredMethod("getSharedPreferencesPath", java.lang.String.class);
            m.setAccessible(true);
            prefs = (java.io.File) m.invoke(getBaseContext(), com.tamer.qq.QQConfig.PREFS_NAME);
        } catch (java.lang.Throwable ignored) {
        }
        if (prefs == null || !prefs.exists()) {
            android.content.pm.ApplicationInfo applicationInfo = getApplicationInfo();
            if (applicationInfo != null && applicationInfo.dataDir != null) {
                prefs = new java.io.File(new java.io.File(applicationInfo.dataDir, "shared_prefs"), "qq_tamer_config.xml");
            }
        }
        if (prefs == null || !prefs.exists()) {
            return;
        }
        try {
            java.io.File dir = prefs.getParentFile();
            if (dir != null) {
                android.system.Os.chmod(dir.getAbsolutePath(), 493);   // 0755
            }
            android.system.Os.chmod(prefs.getAbsolutePath(), 420);      // 0644
            com.tamer.qq.hooks.HookUtil.log("prefs chmod ok: " + prefs);
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("prefs chmod failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void repairNightTheme() {
        new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.ui.SettingsActivity.4
            @Override // java.lang.Runnable
            public void run() {
                final java.lang.StringBuilder sb = new java.lang.StringBuilder();
                try {
                    java.io.File file = new java.io.File(com.tamer.qq.ui.SettingsActivity.this.getFilesDir(), "qq8211_theme810_pack.tar.gz");
                    if (!com.tamer.qq.ui.SettingsActivity.this.copyAsset("qq8211_theme810_pack.tar.gz", file)) {
                        sb.append("APK 内未内嵌主题包（需 v1.4.21+ 构建含 assets）");
                    } else {
                        java.io.File file2 = new java.io.File(com.tamer.qq.ui.SettingsActivity.this.getFilesDir(), "qq_theme_fix.sh");
                        if (com.tamer.qq.ui.SettingsActivity.this.writeScript(file2, com.tamer.qq.ui.SettingsActivity.this.buildThemeFixScript("/data/data/com.tencent.mobileqq", file.getAbsolutePath()))) {
                            java.lang.String strRunSuCapture = com.tamer.qq.ui.SettingsActivity.this.runSuCapture("nsenter -t 1 -m sh " + file2.getAbsolutePath());
                            sb.append("①+② 全局ns执行落位+SP直写：").append(java.lang.System.lineSeparator());
                            if (strRunSuCapture == null || strRunSuCapture.trim().length() == 0) {
                                sb.append("   （nsenter 无输出：root 未授权或 nsenter 不可用——确认已给本应用 root 授权，再点一次）").append(java.lang.System.lineSeparator());
                            } else {
                                java.lang.String[] strArrSplit = strRunSuCapture.split(java.lang.System.lineSeparator());
                                for (java.lang.String str : strArrSplit) {
                                    if (str.trim().length() > 0) {
                                        sb.append("   ").append(str.trim()).append(java.lang.System.lineSeparator());
                                    }
                                }
                            }
                            com.tamer.qq.ui.SettingsActivity.this.deleteQuietly(file2);
                        } else {
                            sb.append("① 修复脚本写入失败（files 目录不可写）");
                        }
                        try {
                            com.tamer.qq.ui.SettingsActivity.this.getSp().edit().putBoolean(com.tamer.qq.QQConfig.KEY_NIGHT_PUSH, true).putLong(com.tamer.qq.QQConfig.KEY_CONF_GEN, java.lang.System.currentTimeMillis()).apply();
                            com.tamer.qq.ui.SettingsActivity.this.makeWorldReadable();
                            com.tamer.qq.ui.SettingsActivity.this.syncConfigFile();
                            sb.append("②b 模块内推送开关 night_theme_push=true 已写入配置").append(java.lang.System.lineSeparator());
                        } catch (java.lang.Throwable th) {
                            sb.append("②b 模块内推送开关写入失败: ").append(th).append(java.lang.System.lineSeparator());
                        }
                        sb.append("③ 强停 QQ rc=").append(com.tamer.qq.ui.SettingsActivity.this.runSu("am force-stop com.tencent.mobileqq")).append(java.lang.System.lineSeparator());
                        sb.append("完成！资源已落位 + SP 已写 2920 + 模块内推送已开启。重新打开 QQ，钩子会在冷启动时把夜间主题推过去生效（无需再手动去主题页选）。若未生效：确认已给本应用 root 授权、且 LSPosed 已对本模块勾选 QQ 作用域，再点一次并重开 QQ。");
                    }
                } catch (java.lang.Throwable th2) {
                    sb.append("异常: ").append(th2);
                }
                com.tamer.qq.ui.SettingsActivity.this.themeStatus.post(new java.lang.Runnable() { // from class: com.tamer.qq.ui.SettingsActivity.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        com.tamer.qq.ui.SettingsActivity.this.themeStatus.setText(sb.toString());
                        android.widget.Toast.makeText(com.tamer.qq.ui.SettingsActivity.this, "夜间模式修复已执行，详见下方", 0).show();
                    }
                });
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeDozeWhitelist() {
        if (this.wlStatus != null) {
            this.wlStatus.post(new java.lang.Runnable() { // from class: com.tamer.qq.ui.SettingsActivity.5
                @Override // java.lang.Runnable
                public void run() {
                    com.tamer.qq.ui.SettingsActivity.this.wlStatus.setText("执行中：移出 doze 白名单…（需 root）");
                }
            });
            new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.ui.SettingsActivity.6
                @Override // java.lang.Runnable
                public void run() {
                    final java.lang.String str;
                    java.lang.String strRunSuCapture = com.tamer.qq.ui.SettingsActivity.this.runSuCapture("B=$(dumpsys deviceidle whitelist 2>/dev/null | grep -c ,com.tencent.mobileqq,); cmd deviceidle whitelist -com.tencent.mobileqq 2>&1; A=$(dumpsys deviceidle whitelist 2>/dev/null | grep -c ,com.tencent.mobileqq,); echo BEFORE=$B AFTER=$A");
                    final boolean z = strRunSuCapture != null;
                    if (!z) {
                        str = "执行失败：无 root 权限（su 不可用）。请在 root 管理器（Magisk 等）里给本应用授权 root 后再点一次。";
                    } else {
                        str = "已完成（root 执行成功）：\n" + strRunSuCapture.trim() + "\n\nBEFORE/AFTER 为 QQ 在白名单里的出现次数（1=在名单，0=不在）。AFTER=0 即已移出；AFTER 仍=1 说明系统重新加回或命令未生效。";
                    }
                    com.tamer.qq.ui.SettingsActivity.this.wlStatus.post(new java.lang.Runnable() { // from class: com.tamer.qq.ui.SettingsActivity.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            com.tamer.qq.ui.SettingsActivity.this.wlStatus.setText(str);
                            android.widget.Toast.makeText(com.tamer.qq.ui.SettingsActivity.this, z ? "白名单操作完成，详见下方" : "无 root 权限，详见下方", 0).show();
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public java.lang.String runSuCapture(java.lang.String str) {
        try {
            java.lang.ProcessBuilder processBuilder = new java.lang.ProcessBuilder("su", "-c", str);
            processBuilder.redirectErrorStream(true);
            java.lang.Process processStart = processBuilder.start();
            java.io.BufferedReader bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(processStart.getInputStream()));
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            while (true) {
                java.lang.String line = bufferedReader.readLine();
                if (line == null) {
                    processStart.waitFor();
                    return sb.toString();
                }
                sb.append(line).append(java.lang.System.lineSeparator());
            }
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public java.lang.String buildThemeFixScript(java.lang.String str, java.lang.String str2) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        sb.append("#!/system/bin/sh\n");
        sb.append("QQ=").append(str).append('\n');
        sb.append("TAR=").append(str2).append('\n');
        sb.append("echo \"NS=$(readlink /proc/self/ns/mnt)\"\n");
        sb.append("QQUID=$(stat -c %u $QQ 2>/dev/null)\n");
        sb.append("echo \"QQ_UID=$QQUID\"\n");
        sb.append("tar -xzf \"$TAR\" -C \"$QQ\" 2>&1\n");
        sb.append("echo \"TAR_RC=$?\"\n");
        sb.append("if [ -n \"$QQUID\" ]; then\n");
        sb.append("  chown -R $QQUID:$QQUID $QQ/app_theme_810\n");
        sb.append("  chmod -R 775 $QQ/app_theme_810\n");
        sb.append("else\n");
        sb.append("  chmod -R 777 $QQ/app_theme_810\n");
        sb.append("fi\n");
        sb.append("NOW=$(date +%s000)\n");
        sb.append("for f in $QQ/shared_prefs/*_theme.xml; do\n");
        sb.append("  [ -f \"$f\" ] || continue\n");
        sb.append("  sed -i 's|\\(name=\"currentThemeId_[^\"]*\"\\)>[0-9]*<|\\1>2920<|' \"$f\"\n");
        sb.append("  sed -i \"s|name=\\\"themeSetTimeKey\\\" value=\\\"[0-9]*\\\"|name=\\\"themeSetTimeKey\\\" value=\\\"$NOW\\\"|\" \"$f\"\n");
        sb.append("done\n");
        sb.append("echo \"SP=$(grep -h currentThemeId $QQ/shared_prefs/*_theme.xml 2>/dev/null | head -1)\"\n");
        sb.append("echo \"2920_DIR=$(ls -d $QQ/app_theme_810/2920 2>/dev/null)\"\n");
        sb.append("echo \"2920_OWNER=$(stat -c %u $QQ/app_theme_810/2920 2>/dev/null)\"\n");
        sb.append("echo SCRIPT_DONE\n");
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean writeScript(java.io.File file, java.lang.String str) {
        try {
            java.io.FileWriter fileWriter = new java.io.FileWriter(file);
            fileWriter.write(str);
            fileWriter.close();
            return file.length() > 0;
        } catch (java.lang.Throwable th) {
            android.util.Log.e(com.tamer.qq.hooks.HookUtil.TAG, "writeScript failed: " + th);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteQuietly(java.io.File file) {
        try {
            file.delete();
        } catch (java.lang.Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean copyAsset(java.lang.String str, java.io.File file) {
        try {
            java.lang.Object objInvoke = android.app.Activity.class.getMethod("getAssets", new java.lang.Class[0]).invoke(this, new java.lang.Object[0]);
            java.io.InputStream inputStream = (java.io.InputStream) objInvoke.getClass().getMethod("open", java.lang.String.class).invoke(objInvoke, str);
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file);
            byte[] bArr = new byte[8192];
            while (true) {
                int i = inputStream.read(bArr);
                if (i <= 0) {
                    break;
                }
                fileOutputStream.write(bArr, 0, i);
            }
            fileOutputStream.close();
            inputStream.close();
            return file.length() > 0;
        } catch (java.lang.Throwable th) {
            android.util.Log.e(com.tamer.qq.hooks.HookUtil.TAG, "copyAsset failed: " + th);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int runSu(java.lang.String str) {
        try {
            java.lang.ProcessBuilder processBuilder = new java.lang.ProcessBuilder("su", "-c", str);
            processBuilder.redirectErrorStream(true);
            java.lang.Process processStart = processBuilder.start();
            java.io.BufferedReader bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(processStart.getInputStream()));
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            while (true) {
                java.lang.String line = bufferedReader.readLine();
                if (line != null) {
                    sb.append(line).append('\n');
                } else {
                    int iWaitFor = processStart.waitFor();
                    android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "su rc=" + iWaitFor + " out=" + ((java.lang.Object) sb));
                    return iWaitFor;
                }
            }
        } catch (java.lang.Throwable th) {
            android.util.Log.e(com.tamer.qq.hooks.HookUtil.TAG, "su ex: " + th);
            return -1;
        }
    }
}
