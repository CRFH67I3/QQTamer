package com.tamer.qq;

/* JADX INFO: loaded from: classes.dex */
public class MainHook implements de.robv.android.xposed.IXposedHookLoadPackage {
    private static volatile java.lang.ClassLoader sAppClassLoader;
    private static volatile com.tamer.qq.QQConfig sLiveCfg;

    interface Thunk {
        void run() throws java.lang.Throwable;
    }

    public void handleLoadPackage(de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if (com.tamer.qq.QQConfig.SYSTEM_PKG.equals(loadPackageParam.packageName) || "system".equals(loadPackageParam.packageName)) {
            final java.lang.ClassLoader classLoader = loadPackageParam.classLoader;
            final com.tamer.qq.QQConfig qQConfigLoadForHook = com.tamer.qq.QQConfig.loadForHook(new de.robv.android.xposed.XSharedPreferences(com.tamer.qq.QQConfig.MODULE_PKG, com.tamer.qq.QQConfig.PREFS_NAME));
            safe("SystemGuard", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.1
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.hooks.SystemGuard.install(classLoader, qQConfigLoadForHook);
                }
            });
            return;
        }
        if (com.tamer.qq.QQConfig.TARGET_PKG.equals(loadPackageParam.packageName)) {
            if (loadPackageParam.processName != null && !loadPackageParam.processName.equals(com.tamer.qq.QQConfig.TARGET_PKG)) {
                com.tamer.qq.hooks.HookUtil.log("skip non-main process: " + loadPackageParam.processName);
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("handleLoadPackage pkg=" + loadPackageParam.packageName + " process=" + loadPackageParam.processName);
            de.robv.android.xposed.XSharedPreferences xSharedPreferences = new de.robv.android.xposed.XSharedPreferences(com.tamer.qq.QQConfig.MODULE_PKG, com.tamer.qq.QQConfig.PREFS_NAME);
            final com.tamer.qq.QQConfig qQConfigLoadForHook2 = com.tamer.qq.QQConfig.loadForHook(xSharedPreferences);
            if (qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_DEBUG_ALIVE, false)) {
                writeAliveMarker();
            }
            try {
                java.io.File file = xSharedPreferences.getFile();
                com.tamer.qq.hooks.HookUtil.log("prefs=" + (file == null ? "null" : file.getPath()) + " canRead=" + (file != null && file.canRead()));
            } catch (java.lang.Throwable th) {
            }
            com.tamer.qq.hooks.HookUtil.log("confSrc=" + com.tamer.qq.QQConfig.sConfSource + " effective: master=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_MASTER, true) + " keepalive=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_KEEPALIVE, true) + " bgSvc=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_BG_SERVICES, true) + " wlCap=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_WAKELOCK_CAP, true) + " alarm=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_ALARM_RELAX, false) + " tombstone=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_TOMBSTONE, false) + " keepPush=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_TOMBSTONE_KEEP_PUSH, true) + " splashAd=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_SPLASH_AD, true) + " sysGuard=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_SYS_GUARD, false) + " pushInject=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_PUSH_INJECT, false) + " mipushInject=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_MIPUSH_INJECT, false) + " oppoPushInject=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_OPPO_PUSH_INJECT, false) + " vivoPushInject=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_VIVO_PUSH_INJECT, false) + " msgPageFix=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_MSG_PAGE_FIX, false) + " bubbleFix=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_BUBBLE_LINE_FIX, true) + " sharefixLog=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_SHAREFIX_LOG, false) + " alive=" + qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_DEBUG_ALIVE, false));
            if (!qQConfigLoadForHook2.get(com.tamer.qq.QQConfig.KEY_MASTER, true)) {
                com.tamer.qq.hooks.HookUtil.log("module disabled by master switch");
                return;
            }
            final java.lang.ClassLoader classLoader2 = loadPackageParam.classLoader;
            sAppClassLoader = classLoader2;
            int i = appVersionCode(loadPackageParam.appInfo);
            boolean z = i == 1380;
            com.tamer.qq.hooks.HookUtil.log("hostFlavor=" + (z ? "play" : "nt") + " versionCode=" + i);
            safe("ConfigDelivery", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.2
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.MainHook.installConfigDelivery(classLoader2, qQConfigLoadForHook2);
                }
            });
            safe("AppForeBack", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.3
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.hooks.AppForeBack.install(classLoader2);
                }
            });
            // 恢复自 v1.1.3：环境探测清洗 + 热更新守卫（v1.4.95 发布件未包含，9.3.85 上锚点仍有效）
            safe("ReportDisguiser", new com.tamer.qq.MainHook.Thunk() {
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.hooks.ReportDisguiser.hook(classLoader2, qQConfigLoadForHook2);
                }
            });
            safe("HotfixGuard", new com.tamer.qq.MainHook.Thunk() {
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.hooks.HotfixGuard.hook(classLoader2, qQConfigLoadForHook2);
                }
            });
            // QQ 设置页里的总入口（点击打开模块自己的 QQ 风格设置页）
            safe("SettingEntry", new com.tamer.qq.MainHook.Thunk() {
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.hooks.SettingEntryHook.hook(classLoader2, qQConfigLoadForHook2);
                }
            });
            if (z) {
                final java.lang.String str = (loadPackageParam.appInfo == null || loadPackageParam.appInfo.dataDir == null) ? "/data/data/com.tencent.mobileqq" : loadPackageParam.appInfo.dataDir;
                safe("ThemeDownloadFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.4
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.ThemeDownloadFix.hook(classLoader2, qQConfigLoadForHook2, str, null);
                    }
                });
                safe("UpgradeGuard", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.5
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.UpgradeGuard.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("ThumbScale", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.6
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.ThumbScale.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("ViewerOriginal", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.7
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.ViewerOriginal.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("ForwardRetryFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.8
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.ForwardRetryFix.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("NestedForwardFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.9
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.NestedForwardFix.hook(classLoader2);
                    }
                });
                safe("ForwardPreload", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.10
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.ForwardPreload.hook(classLoader2);
                    }
                });
                safe("PicPreload", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.11
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.PicPreload.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("VideoUrlFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.12
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.VideoUrlFix.hook(classLoader2);
                    }
                });
                safe("MsgPageFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.13
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.MsgPageFix.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("BubbleLineFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.14
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() throws java.lang.Throwable {
                        com.tamer.qq.hooks.BubbleLineFix.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("ShareCardFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.15
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.ShareCardFix.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("ShareJumpFix", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.16
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.ShareJumpFix.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("NightThemePush", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.17
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.NightThemePush.hook(classLoader2, qQConfigLoadForHook2, str);
                    }
                });
                safe("PowerSaver", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.18
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.PowerSaver.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("PushInject", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.19
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.PushInject.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("MiPushInject", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.20
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.MiPushInject.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("OppoPushInject", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.21
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.OppoPushInject.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                safe("VivoPushInject", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.22
                    @Override // com.tamer.qq.MainHook.Thunk
                    public void run() {
                        com.tamer.qq.hooks.VivoPushInject.hook(classLoader2, qQConfigLoadForHook2);
                    }
                });
                return;
            }
            safe("SplashAdBlocker", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.23
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.hooks.SplashAdBlocker.hook(classLoader2, qQConfigLoadForHook2);
                }
            });
            safe("PowerSaver", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.24
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    com.tamer.qq.hooks.PowerSaver.hook(classLoader2, qQConfigLoadForHook2);
                }
            });
        }
    }

    public static void onApplicationReady(android.content.Context context) {
        try {
            com.tamer.qq.QQConfig.refreshFromProvider(context, sLiveCfg);
        } catch (java.lang.Throwable th) {
            android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "provider refresh failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void deliver(android.app.Activity activity, android.content.Intent intent) {
        if (intent != null) {
            try {
                java.lang.String stringExtra = intent.getStringExtra("qq_tamer_conf");
                if (stringExtra != null && stringExtra.length() != 0) {
                    long longExtra = intent.getLongExtra("qq_tamer_gen", 0L);
                    if (sLiveCfg != null) {
                        sLiveCfg.applyFromConfText(stringExtra, longExtra, activity);
                        com.tamer.qq.hooks.HookUtil.log("config via intent, gen=" + longExtra);
                    }
                }
            } catch (java.lang.Throwable th) {
                android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "config delivery failed: " + th);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void installConfigDelivery(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        sLiveCfg = qQConfig;
        try {
            final java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass(com.tamer.qq.QQConfig.HOST_SPLASH_ACTIVITY, classLoader);
            final de.robv.android.xposed.XC_MethodHook xC_MethodHook = new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.MainHook.25
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        if (methodHookParam.thisObject instanceof android.app.Activity) {
                            com.tamer.qq.MainHook.deliver((android.app.Activity) methodHookParam.thisObject, ((android.app.Activity) methodHookParam.thisObject).getIntent());
                        }
                    } catch (java.lang.Throwable th) {
                        android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "config delivery failed: " + th);
                    }
                }
            };
            final de.robv.android.xposed.XC_MethodHook xC_MethodHook2 = new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.MainHook.26
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        if ((methodHookParam.thisObject instanceof android.app.Activity) && methodHookParam.args != null && methodHookParam.args.length > 0 && (methodHookParam.args[0] instanceof android.content.Intent)) {
                            com.tamer.qq.MainHook.deliver((android.app.Activity) methodHookParam.thisObject, (android.content.Intent) methodHookParam.args[0]);
                        }
                    } catch (java.lang.Throwable th) {
                        android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "config delivery failed: " + th);
                    }
                }
            };
            safe("hook#splash", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.27
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "onCreate", xC_MethodHook);
                }
            });
            safe("hook#onNewIntent", new com.tamer.qq.MainHook.Thunk() { // from class: com.tamer.qq.MainHook.28
                @Override // com.tamer.qq.MainHook.Thunk
                public void run() {
                    de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "onNewIntent", xC_MethodHook2);
                }
            });
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("config delivery init failed: " + th);
        }
    }

    /**
     * ApplicationInfo.versionCode 在 API 28+ 被标记废弃，新版 SDK 桩里已不可见，
     * 这里用反射读取，取不到就当 0（等价于“非 Play 版”）。
     */
    private static int appVersionCode(android.content.pm.ApplicationInfo appInfo) {
        if (appInfo == null) {
            return 0;
        }
        try {
            java.lang.reflect.Field field = android.content.pm.ApplicationInfo.class.getField("versionCode");
            return ((java.lang.Integer) field.get(appInfo)).intValue();
        } catch (java.lang.Throwable th) {
            return 0;
        }
    }

    private static void safe(java.lang.String str, com.tamer.qq.MainHook.Thunk thunk) {        try {
            thunk.run();
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log(str + " init failed: " + th);
        }
    }

    private static void writeAliveMarker() {
        try {
            java.io.File file = new java.io.File(new java.io.File("/data/data/com.tencent.mobileqq/files"), "qq_tamer_alive.txt");
            if (file.length() > 65536) {
                file.delete();
            }
            java.io.FileWriter fileWriter = new java.io.FileWriter(file, true);
            fileWriter.write("loaded at " + new java.util.Date() + " pid=" + android.os.Process.myPid() + "\n");
            fileWriter.close();
        } catch (java.lang.Throwable th) {
            android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "marker write failed: " + th);
        }
    }
}
