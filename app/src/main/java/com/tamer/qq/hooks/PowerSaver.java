package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class PowerSaver {
    private static final java.lang.String CORE_SERVICE = "com.tencent.mobileqq.app.CoreService";
    private static final long WAKELOCK_CAP_MS = 60000;
    private static final java.lang.String[] BG_SERVICE_SUFFIXES = {"WadlProxyService", "WadlJsBridgeService", "WadlNotificationService", "YunGameService", "WinkPublishService", "ColorNoteSmallScreenService", "Ilink2Service", "Ilink2KeepAliveService"};
    private static final java.lang.String[] TOMBSTONE_STOP_SUFFIXES = {"WadlProxyService", "WadlJsBridgeService", "WadlNotificationService", "YunGameService", "WinkPublishService", "ColorNoteSmallScreenService", "Ilink2KeepAliveService"};
    private static final java.lang.String[] WL_EXEMPT_KEYWORDS = {"audio", "video", "music", "play", "player", "nav", "gps", "call"};
    private static final java.lang.String[] PUSH_EXEMPT_KEYWORDS = {"msf", "push", "notify", "qpush", "wup", "signal", "msg"};
    private static volatile boolean sKeepPush = true;
    private static final java.lang.ThreadLocal<java.lang.Boolean> sInWakeLock = new java.lang.ThreadLocal<>();
    private static final java.util.Map<java.lang.Object, java.lang.Boolean> sWlExemptCache = java.util.Collections.synchronizedMap(new java.util.IdentityHashMap());
    private static final java.util.concurrent.atomic.AtomicInteger sWlCapCount = new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.atomic.AtomicBoolean sBgStopLogged = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sTombstoneLogged = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicInteger sSvcBlockCount = new java.util.concurrent.atomic.AtomicInteger(0);
    private static volatile boolean sCoreKilledThisBg = false;
    private static final long sProcStart = android.os.SystemClock.uptimeMillis();

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean shouldBlock() {
        return android.os.SystemClock.uptimeMillis() - sProcStart < 30000;
    }

    private static int asInt(java.lang.Object obj) {
        if (obj instanceof java.lang.Integer) {
            return ((java.lang.Integer) obj).intValue();
        }
        return 0;
    }

    public static void hook(final java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        final boolean z = qQConfig.get(com.tamer.qq.QQConfig.KEY_KEEPALIVE, true);
        boolean z2 = qQConfig.get(com.tamer.qq.QQConfig.KEY_BG_SERVICES, true);
        boolean z3 = qQConfig.get(com.tamer.qq.QQConfig.KEY_WAKELOCK_CAP, true);
        boolean z4 = qQConfig.get(com.tamer.qq.QQConfig.KEY_ALARM_RELAX, false);
        final boolean z5 = qQConfig.get(com.tamer.qq.QQConfig.KEY_TOMBSTONE, false);
        sKeepPush = qQConfig.get(com.tamer.qq.QQConfig.KEY_TOMBSTONE_KEEP_PUSH, true);
        if (z || z5) {
            com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, CORE_SERVICE, "startCoreService", 1, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.PowerSaver.1
                @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
                public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    if (com.tamer.qq.hooks.PowerSaver.shouldBlock() && !com.tamer.qq.hooks.AppForeBack.isForeground()) {
                        if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.PowerSaver.sSvcBlockCount, 5, 50)) {
                            com.tamer.qq.hooks.HookUtil.log("blocked CoreService.startCoreService (background) #" + com.tamer.qq.hooks.PowerSaver.sSvcBlockCount.get());
                        }
                        methodHookParam.setResult((java.lang.Object) null);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, CORE_SERVICE, "startTempService", 0, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.PowerSaver.2
                @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
                public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    if (com.tamer.qq.hooks.PowerSaver.shouldBlock() && !com.tamer.qq.hooks.AppForeBack.isForeground()) {
                        methodHookParam.setResult((java.lang.Object) null);
                    }
                }
            });
        }
        if (z || z2) {
            installStartServiceFilter(classLoader, BG_SERVICE_SUFFIXES, z2);
        }
        if (z3) {
            installWakelockCap(classLoader);
        }
        if (z4) {
            installAlarmRelax(classLoader);
        }
        if (z5 || z) {
            com.tamer.qq.hooks.AppForeBack.addOnBackgroundEnter(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.PowerSaver.3
                @Override // java.lang.Runnable
                public void run() {
                    if (!com.tamer.qq.hooks.PowerSaver.sCoreKilledThisBg) {
                        boolean unused = com.tamer.qq.hooks.PowerSaver.sCoreKilledThisBg = true;
                        if (z) {
                            com.tamer.qq.hooks.PowerSaver.stopCoreServiceQuietly(classLoader);
                        }
                        if (z5) {
                            com.tamer.qq.hooks.PowerSaver.stopSuffixServicesQuietly(classLoader);
                        }
                    }
                }
            });
            com.tamer.qq.hooks.AppForeBack.addOnForegroundEnter(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.PowerSaver.4
                @Override // java.lang.Runnable
                public void run() {
                    boolean unused = com.tamer.qq.hooks.PowerSaver.sCoreKilledThisBg = false;
                }
            });
        }
    }

    private static void installStartServiceFilter(java.lang.ClassLoader classLoader, final java.lang.String[] strArr, final boolean z) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(android.content.ContextWrapper.class, "startService", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.PowerSaver.5
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    android.content.ComponentName component;
                    java.lang.String className;
                    java.lang.Object obj = null;
                    try {
                        if (!z || !com.tamer.qq.hooks.AppForeBack.isForeground()) {
                            if (methodHookParam.args != null && methodHookParam.args.length > 0) {
                                obj = methodHookParam.args[0];
                            }
                            if ((obj instanceof android.content.Intent) && (component = ((android.content.Intent) obj).getComponent()) != null && (className = component.getClassName()) != null) {
                                if (!com.tamer.qq.hooks.PowerSaver.sKeepPush || !com.tamer.qq.hooks.PowerSaver.isPushName(className)) {
                                    for (java.lang.String str : strArr) {
                                        if (className.endsWith(str)) {
                                            if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.PowerSaver.sSvcBlockCount, 5, 50)) {
                                                com.tamer.qq.hooks.HookUtil.log("blocked startService " + className + " #" + com.tamer.qq.hooks.PowerSaver.sSvcBlockCount.get());
                                            }
                                            methodHookParam.setResult((java.lang.Object) null);
                                            return;
                                        }
                                    }
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("startService filter installed (" + strArr.length + " suffixes, bg=" + z + ")");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("installStartServiceFilter failed: " + th);
        }
    }

    private static void installWakelockCap(java.lang.ClassLoader classLoader) {
        com.tamer.qq.hooks.HookUtil.tryHookAll(classLoader, "android.os.PowerManager$WakeLock", "acquire", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.PowerSaver.6
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                java.lang.String str = null;
                try {
                    if (!com.tamer.qq.hooks.AppForeBack.isForeground()) {
                        java.lang.Boolean bool = (java.lang.Boolean) com.tamer.qq.hooks.PowerSaver.sInWakeLock.get();
                        if (bool == null || !bool.booleanValue()) {
                            java.lang.Boolean boolValueOf = (java.lang.Boolean) com.tamer.qq.hooks.PowerSaver.sWlExemptCache.get(methodHookParam.thisObject);
                            if (boolValueOf == null) {
                                try {
                                    java.lang.Object objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(methodHookParam.thisObject, "getTag", new java.lang.Object[0]);
                                    str = objCallMethod instanceof java.lang.String ? (java.lang.String) objCallMethod : null;
                                } catch (java.lang.Throwable th) {
                                }
                                boolean zIsExempt = com.tamer.qq.hooks.PowerSaver.isExempt(str);
                                if (com.tamer.qq.hooks.PowerSaver.sWlExemptCache.size() > 256) {
                                    com.tamer.qq.hooks.PowerSaver.sWlExemptCache.clear();
                                }
                                com.tamer.qq.hooks.PowerSaver.sWlExemptCache.put(methodHookParam.thisObject, java.lang.Boolean.valueOf(zIsExempt));
                                boolValueOf = java.lang.Boolean.valueOf(zIsExempt);
                            }
                            if (!boolValueOf.booleanValue()) {
                                int length = methodHookParam.args == null ? 0 : methodHookParam.args.length;
                                if (length == 0) {
                                    com.tamer.qq.hooks.PowerSaver.sInWakeLock.set(java.lang.Boolean.TRUE);
                                    try {
                                        de.robv.android.xposed.XposedHelpers.callMethod(methodHookParam.thisObject, "acquire", new java.lang.Object[]{java.lang.Long.valueOf(com.tamer.qq.hooks.PowerSaver.WAKELOCK_CAP_MS)});
                                        com.tamer.qq.hooks.PowerSaver.sInWakeLock.set(null);
                                        if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.PowerSaver.sWlCapCount, 10, 100)) {
                                            com.tamer.qq.hooks.HookUtil.log("wakelock capped(indefinite->60000ms) tag=" + str + " #" + com.tamer.qq.hooks.PowerSaver.sWlCapCount.get());
                                        }
                                        methodHookParam.setResult((java.lang.Object) null);
                                        return;
                                    } catch (java.lang.Throwable th2) {
                                        com.tamer.qq.hooks.PowerSaver.sInWakeLock.set(null);
                                        throw th2;
                                    }
                                }
                                if (length == 1 && (methodHookParam.args[0] instanceof java.lang.Long)) {
                                    long jLongValue = ((java.lang.Long) methodHookParam.args[0]).longValue();
                                    if (jLongValue > com.tamer.qq.hooks.PowerSaver.WAKELOCK_CAP_MS) {
                                        methodHookParam.args[0] = java.lang.Long.valueOf(com.tamer.qq.hooks.PowerSaver.WAKELOCK_CAP_MS);
                                        if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.PowerSaver.sWlCapCount, 10, 100)) {
                                            com.tamer.qq.hooks.HookUtil.log("wakelock capped(" + jLongValue + "->" + com.tamer.qq.hooks.PowerSaver.WAKELOCK_CAP_MS + "ms) tag=" + str + " #" + com.tamer.qq.hooks.PowerSaver.sWlCapCount.get());
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (java.lang.Throwable th3) {
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isExempt(java.lang.String str) {
        if (str == null) {
            return false;
        }
        java.lang.String lowerCase = str.toLowerCase();
        for (java.lang.String str2 : WL_EXEMPT_KEYWORDS) {
            if (lowerCase.contains(str2)) {
                return true;
            }
        }
        if (!sKeepPush) {
            return false;
        }
        for (java.lang.String str3 : PUSH_EXEMPT_KEYWORDS) {
            if (lowerCase.contains(str3)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isPushName(java.lang.String str) {
        if (str == null) {
            return false;
        }
        java.lang.String lowerCase = str.toLowerCase();
        for (java.lang.String str2 : PUSH_EXEMPT_KEYWORDS) {
            if (lowerCase.contains(str2)) {
                return true;
            }
        }
        return false;
    }

    private static void installAlarmRelax(java.lang.ClassLoader classLoader) {
        java.lang.String[][] strArr = {new java.lang.String[]{"setExact", "set"}, new java.lang.String[]{"setExactAndAllowWhileIdle", "setAndAllowWhileIdle"}, new java.lang.String[]{"setWindow", "setWindow"}};
        for (int i = 0; i < strArr.length; i++) {
            final java.lang.String str = strArr[i][0];
            final java.lang.String str2 = strArr[i][1];
            if (!str.equals(str2)) {
                com.tamer.qq.hooks.HookUtil.tryHookAll(classLoader, "android.app.AlarmManager", str, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.PowerSaver.7
                    protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        java.lang.Object[] objArr;
                        try {
                            if (!com.tamer.qq.hooks.AppForeBack.isForeground() && (objArr = methodHookParam.args) != null && objArr.length >= 3) {
                                methodHookParam.setResult((java.lang.Object) null);
                                de.robv.android.xposed.XposedHelpers.callMethod(methodHookParam.thisObject, str2, new java.lang.Object[]{objArr[0], objArr[1], objArr[2]});
                                com.tamer.qq.hooks.HookUtil.log("alarm relaxed " + str + " -> " + str2);
                            }
                        } catch (java.lang.Throwable th) {
                        }
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void stopCoreServiceQuietly(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedHelpers.callStaticMethod(de.robv.android.xposed.XposedHelpers.findClass(CORE_SERVICE, classLoader), "stopCoreService", new java.lang.Object[0]);
            if (sBgStopLogged.compareAndSet(false, true)) {
                com.tamer.qq.hooks.HookUtil.log("background: CoreService stop requested (once per cold start)");
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("stop CoreService failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void stopSuffixServicesQuietly(java.lang.ClassLoader classLoader) {
        try {
            java.lang.Object objCallStaticMethod = de.robv.android.xposed.XposedHelpers.callStaticMethod(de.robv.android.xposed.XposedHelpers.findClass("com.tencent.qphone.base.util.BaseApplication", classLoader), "getContext", new java.lang.Object[0]);
            if (objCallStaticMethod != null) {
                boolean zCompareAndSet = sTombstoneLogged.compareAndSet(false, true);
                for (java.lang.String str : TOMBSTONE_STOP_SUFFIXES) {
                    try {
                        java.lang.String strFindServiceImplSuffix = findServiceImplSuffix(classLoader, str);
                        if (strFindServiceImplSuffix != null) {
                            if (sKeepPush && isPushName(strFindServiceImplSuffix)) {
                                if (zCompareAndSet) {
                                    com.tamer.qq.hooks.HookUtil.log("tombstone: keep push-alive " + strFindServiceImplSuffix);
                                }
                            } else {
                                de.robv.android.xposed.XposedHelpers.callMethod(objCallStaticMethod, "stopService", new java.lang.Object[]{new android.content.Intent((android.content.Context) objCallStaticMethod, (java.lang.Class<?>) de.robv.android.xposed.XposedHelpers.findClass(strFindServiceImplSuffix, classLoader))});
                                if (zCompareAndSet) {
                                    com.tamer.qq.hooks.HookUtil.log("tombstone: stopped " + strFindServiceImplSuffix);
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            }
        } catch (java.lang.Throwable th2) {
            com.tamer.qq.hooks.HookUtil.log("tombstone stops failed: " + th2);
        }
    }

    private static java.lang.String findServiceImplSuffix(java.lang.ClassLoader classLoader, java.lang.String str) {
        for (java.lang.String str2 : new java.lang.String[]{"com.tencent.gamecenter.wadl.api.impl.WadlProxyService", "com.tencent.gamecenter.wadl.biz.service.WadlJsBridgeService", "com.tencent.gamecenter.wadl.notification.WadlNotificationService", "com.tencent.mobileqq.gamecenter.yungame.YunGameService", "com.tencent.mobileqq.winkpublish.service.WinkPublishService", "com.tencent.mobileqq.colornote.smallscreen.ColorNoteSmallScreenService", "com.tencent.luggage.login.ilink2service.Ilink2KeepAliveService"}) {
            if (str2.endsWith(str)) {
                return str2;
            }
        }
        return null;
    }

    private PowerSaver() {
    }
}
