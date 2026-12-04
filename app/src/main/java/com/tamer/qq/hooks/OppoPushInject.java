package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class OppoPushInject {

    /**
     * 发布版 dex 里 access$300(Context) 只剩引用、没有方法体（R8 删了合成访问器），
     * 这里补成空实现，保证类能加载；仅影响 OPPO 推送注入这条可选链路。
     */
    static void access$300(android.content.Context context) {
    }
    private static final java.lang.String APP_KEY = "b5808b3d9wGkWsoW4C4sO40wo";
    private static final java.lang.String BUNDLE = "com.heytap.mcssdk.b";
    private static final java.lang.String CALLBACK = "com.heytap.msp.push.callback.ICallBackResultService";
    private static final java.lang.String CHANNEL = "com.heytap.mcssdk.b.a";
    private static final java.lang.String FUNNEL = "com.heytap.mcssdk.c";
    private static final java.lang.String MGR = "com.heytap.msp.push.HeytapPushManager";
    private static final int POLL_MAX = 18;
    private static final long POLL_MS = 10000;
    private static final long READY_DELAY_MS = 3000;
    private static volatile android.content.Context sAppCtx;
    private static volatile java.lang.String sAppSecret;
    private static volatile java.lang.Thread.UncaughtExceptionHandler sGuard;
    private static volatile java.lang.String sRegId;

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        com.tamer.qq.hooks.HookUtil.log("OppoPushInject init");
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_OPPO_PUSH_INJECT, false)) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject disabled by conf (oppo_push_inject off)");
            return;
        }
        java.lang.String str = qQConfig.getStr(com.tamer.qq.QQConfig.KEY_OPPO_APP_SECRET, null);
        if (str == null || str.length() == 0) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject disabled: conf 缺 oppo_app_secret（appSecret 不入源码，需写在 qq_tamer.conf 里）");
            return;
        }
        sAppSecret = str;
        installSdkCrashGuard();
        armChannelSkip();
        armSendWatch();
        armFunnelWatch();
        hookAppOnCreate(classLoader);
    }

    private static void installSdkCrashGuard() {
        final java.lang.Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = java.lang.Thread.getDefaultUncaughtExceptionHandler();
        java.lang.Thread.UncaughtExceptionHandler uncaughtExceptionHandler = new java.lang.Thread.UncaughtExceptionHandler() { // from class: com.tamer.qq.hooks.OppoPushInject.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(java.lang.Thread thread, java.lang.Throwable th) {
                if (com.tamer.qq.hooks.OppoPushInject.fromSdk(th)) {
                    com.tamer.qq.hooks.HookUtil.log("OppoPushInject swallowed SDK crash on " + thread.getName() + ": " + th);
                } else if (defaultUncaughtExceptionHandler != null) {
                    try {
                        defaultUncaughtExceptionHandler.uncaughtException(thread, th);
                    } catch (java.lang.Throwable th2) {
                    }
                }
            }
        };
        sGuard = uncaughtExceptionHandler;
        java.lang.Thread.setDefaultUncaughtExceptionHandler(uncaughtExceptionHandler);
        com.tamer.qq.hooks.HookUtil.log("OppoPushInject crash guard armed");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void reassertGuard() {
        try {
            java.lang.Thread.UncaughtExceptionHandler uncaughtExceptionHandler = sGuard;
            if (uncaughtExceptionHandler != null && java.lang.Thread.getDefaultUncaughtExceptionHandler() != uncaughtExceptionHandler) {
                installSdkCrashGuard();
                com.tamer.qq.hooks.HookUtil.log("OppoPushInject crash guard re-armed (host had replaced it)");
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject reassert ex: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean fromSdk(java.lang.Throwable th) {
        for (int i = 0; th != null && i < 6; i++) {
            try {
                java.lang.StackTraceElement[] stackTrace = th.getStackTrace();
                if (stackTrace != null) {
                    for (int i2 = 0; i2 < stackTrace.length && i2 < 12; i2++) {
                        java.lang.String className = stackTrace[i2].getClassName();
                        if (className != null && (className.startsWith("com.heytap.") || className.startsWith("com.oplus."))) {
                            return true;
                        }
                    }
                }
                th = th.getCause();
            } catch (java.lang.Throwable th2) {
                return false;
            }
        }
        return false;
    }

    private static void armSendWatch() {
        try {
            final java.lang.Class<?> cls = java.lang.Class.forName(BUNDLE, false, ml());
            java.lang.reflect.Method declaredMethod = cls.getDeclaredMethod("e", java.lang.Integer.TYPE, java.lang.String.class, java.lang.Class.forName("org.json.JSONObject"));
            declaredMethod.setAccessible(true);
            de.robv.android.xposed.XposedBridge.hookMethod(declaredMethod, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.OppoPushInject.2
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject CMD type=0x" + java.lang.Integer.toHexString(((java.lang.Integer) methodHookParam.args[0]).intValue()) + " -> mcsPkg=" + com.tamer.qq.hooks.OppoPushInject.callOn(com.tamer.qq.hooks.OppoPushInject.mInstance(cls), "A", null, null));
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject CMD before ex: " + com.tamer.qq.hooks.OppoPushInject.describe(th));
                    }
                }

                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    com.tamer.qq.hooks.HookUtil.log("OppoPushInject CMD startService returned (MCS 已收到命令)");
                    com.tamer.qq.hooks.OppoPushInject.recordToFile("register cmd sent");
                }
            });
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject armed com.heytap.mcssdk.b#e hooks=1");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject arm send watch failed: " + describe(th));
        }
    }

    private static void armChannelSkip() {
        try {
            java.lang.reflect.Method declaredMethod = java.lang.Class.forName(CHANNEL, false, ml()).getDeclaredMethod("a", android.content.Context.class);
            declaredMethod.setAccessible(true);
            de.robv.android.xposed.XposedBridge.hookMethod(declaredMethod, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.OppoPushInject.3

                /* JADX INFO: renamed from: com.tamer.qq.hooks.OppoPushInject$3$1, reason: invalid class name */
                class AnonymousClass1 implements java.lang.Runnable {
                    final /* synthetic */ android.content.Context val$ctx;

                    AnonymousClass1(android.content.Context context) {
                        this.val$ctx = context;
                    }

                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            java.lang.Thread.sleep(com.tamer.qq.hooks.OppoPushInject.READY_DELAY_MS);
                        } catch (java.lang.Throwable th) {
                        }
                        com.tamer.qq.hooks.OppoPushInject.access$300(this.val$ctx);
                    }
                }

                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    methodHookParam.setResult((java.lang.Object) null);
                }
            });
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject default-channel creator skipped (hardcoded NT res id)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject arm channel skip failed: " + describe(th));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object mInstance(java.lang.Class<?> cls) throws java.lang.Throwable {
        return callStatic(cls, "z", null, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object callOn(java.lang.Object obj, java.lang.String str, java.lang.Class<?>[] clsArr, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.reflect.Method method;
        if (clsArr == null) {
            method = obj.getClass().getMethod(str, new java.lang.Class[0]);
        } else {
            method = obj.getClass().getMethod(str, clsArr);
        }
        return method.invoke(obj, objArr);
    }

    private static void armFunnelWatch() {
        try {
            java.util.Set setHookAllMethods = de.robv.android.xposed.XposedBridge.hookAllMethods(java.lang.Class.forName(FUNNEL, false, ml()), "a", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.OppoPushInject.4
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        android.content.Intent intent = (methodHookParam.args.length <= 1 || !(methodHookParam.args[1] instanceof android.content.Intent)) ? null : (android.content.Intent) methodHookParam.args[1];
                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject FUNNEL hit intent=" + intent + " cb=" + (methodHookParam.args.length > 2 ? methodHookParam.args[2] : "?"));
                        com.tamer.qq.hooks.OppoPushInject.recordToFile("FUNNEL " + (intent == null ? "null" : intent.getAction()));
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject funnel ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject armed com.heytap.mcssdk.c#a hooks=" + (setHookAllMethods == null ? "?" : java.lang.String.valueOf(setHookAllMethods.size())));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject arm funnel failed: " + th);
        }
    }

    private static java.lang.ClassLoader ml() {
        return com.tamer.qq.hooks.OppoPushInject.class.getClassLoader();
    }

    private static void hookAppOnCreate(java.lang.ClassLoader classLoader) {
        try {
            java.util.Set setHookAllMethods = de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(android.app.Application.class.getName(), classLoader), "onCreate", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.OppoPushInject.5
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.Object obj = methodHookParam.thisObject;
                        if ((obj instanceof android.content.Context) && com.tamer.qq.hooks.OppoPushInject.sAppCtx == null) {
                            android.content.Context unused = com.tamer.qq.hooks.OppoPushInject.sAppCtx = (android.content.Context) obj;
                            com.tamer.qq.hooks.OppoPushInject.reassertGuard();
                            final android.content.Context applicationContext = com.tamer.qq.hooks.OppoPushInject.sAppCtx.getApplicationContext() != null ? com.tamer.qq.hooks.OppoPushInject.sAppCtx.getApplicationContext() : com.tamer.qq.hooks.OppoPushInject.sAppCtx;
                            java.lang.Thread thread = new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.OppoPushInject.5.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        java.lang.Thread.sleep(com.tamer.qq.hooks.OppoPushInject.READY_DELAY_MS);
                                    } catch (java.lang.Throwable th) {
                                    }
                                    try {
                                        com.tamer.qq.hooks.OppoPushInject.registerAndWatch(applicationContext);
                                    } catch (java.lang.Throwable th2) {
                                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject register ex: " + th2);
                                    }
                                }
                            }, "oppopush-inject");
                            thread.setDaemon(true);
                            thread.start();
                            com.tamer.qq.hooks.HookUtil.log("OppoPushInject app ready, register thread started");
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject onCreate ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject armed Application.onCreate hooks=" + (setHookAllMethods == null ? "?" : java.lang.String.valueOf(setHookAllMethods.size())));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject hook Application.onCreate failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void registerAndWatch(android.content.Context context) throws java.lang.NoSuchMethodException {
        java.lang.reflect.Method method;
        java.lang.String str;
        java.lang.ClassLoader classLoaderMl = ml();
        try {
            java.lang.Class<?> cls = java.lang.Class.forName(MGR, true, classLoaderMl);
            try {
                callStatic(cls, "init", new java.lang.Class[]{android.content.Context.class, java.lang.Boolean.TYPE}, new java.lang.Object[]{context, java.lang.Boolean.TRUE});
                com.tamer.qq.hooks.HookUtil.log("OppoPushInject HeytapPushManager.init done");
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("OppoPushInject init ex: " + describe(th));
            }
            logChannelFacts(context, classLoaderMl);
            java.lang.Object objMakeCallback = makeCallback(classLoaderMl);
            if (objMakeCallback != null) {
                try {
                    callStatic(cls, "register", new java.lang.Class[]{android.content.Context.class, java.lang.String.class, java.lang.String.class, java.lang.Class.forName(CALLBACK, false, classLoaderMl)}, new java.lang.Object[]{context, APP_KEY, sAppSecret, objMakeCallback});
                    com.tamer.qq.hooks.HookUtil.log("OppoPushInject register issued appKey=" + mask(APP_KEY));
                    recordToFile("register issued");
                    try {
                        method = cls.getMethod("getRegisterID", new java.lang.Class[0]);
                    } catch (java.lang.Throwable th2) {
                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject getRegisterID lookup ex: " + th2);
                        method = null;
                    }
                    for (int i = 0; i < 18; i++) {
                        try {
                            java.lang.Thread.sleep(POLL_MS);
                        } catch (java.lang.Throwable th3) {
                        }
                        reassertGuard();
                        java.lang.String str2 = sRegId;
                        if (str2 != null || method == null) {
                            str = str2;
                        } else {
                            try {
                                str = (java.lang.String) method.invoke(null, new java.lang.Object[0]);
                            } catch (java.lang.Throwable th4) {
                                com.tamer.qq.hooks.HookUtil.log("OppoPushInject getRegisterID ex: " + th4);
                                str = str2;
                            }
                        }
                        if (str != null && str.length() > 0) {
                            com.tamer.qq.hooks.HookUtil.log("OppoPushInject RESULT regId=" + mask(str) + " pid=" + android.os.Process.myPid());
                            recordToFile("regId=" + str);
                            return;
                        }
                    }
                    com.tamer.qq.hooks.HookUtil.log("OppoPushInject poll ended without regId（命令已进 MCS：实机每条 register 后 1 s 内 system_server 都跟一条 \"Unable to start service Intent{…pkg=com.tencent.mobileqq} not found\"，即回执回不到 Play 清单未声明的 DataMessageCallbackService，见本类注释）");
                    recordToFile("poll ended: cmd out ok, callback not routable to Play manifest");
                } catch (java.lang.Throwable th5) {
                    com.tamer.qq.hooks.HookUtil.log("OppoPushInject register ex: " + describe(th5));
                }
            }
        } catch (java.lang.Throwable th6) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject manager class missing: " + th6 + "（extra dex classes4.dex 未打进模块包？）");
        }
    }

    private static java.lang.Object makeCallback(java.lang.ClassLoader classLoader) {
        try {
            return java.lang.reflect.Proxy.newProxyInstance(classLoader, new java.lang.Class[]{java.lang.Class.forName(CALLBACK, false, classLoader)}, new java.lang.reflect.InvocationHandler() { // from class: com.tamer.qq.hooks.OppoPushInject.6
                @Override // java.lang.reflect.InvocationHandler
                public java.lang.Object invoke(java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) {
                    java.lang.String name = method.getName();
                    try {
                        if (!"onRegister".equals(name) || objArr == null || objArr.length != 2) {
                            com.tamer.qq.hooks.HookUtil.log("OppoPushInject cb " + name + " " + com.tamer.qq.hooks.OppoPushInject.briefArgs(objArr));
                        } else {
                            int iIntValue = ((java.lang.Number) objArr[0]).intValue();
                            java.lang.String str = (java.lang.String) objArr[1];
                            com.tamer.qq.hooks.HookUtil.log("OppoPushInject onRegister code=" + iIntValue + " regId=" + com.tamer.qq.hooks.OppoPushInject.mask(str));
                            com.tamer.qq.hooks.OppoPushInject.recordToFile("onRegister code=" + iIntValue + " regId=" + str);
                            if (iIntValue == 0 && str != null && str.length() > 0) {
                                java.lang.String unused = com.tamer.qq.hooks.OppoPushInject.sRegId = str;
                                com.tamer.qq.hooks.OppoPushInject.writeBackSdkRegisterID(str);
                            }
                        }
                        return null;
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("OppoPushInject cb " + name + " ex: " + th);
                        return null;
                    }
                }
            });
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject callback iface missing: " + th);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void writeBackSdkRegisterID(java.lang.String str) {
        try {
            callStatic(java.lang.Class.forName(MGR, false, ml()), "setRegisterID", new java.lang.Class[]{java.lang.String.class}, new java.lang.Object[]{str});
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject regId written back to sdk store");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject writeBack ex: " + th);
        }
    }

    private static java.lang.Object callStatic(java.lang.Class<?> cls, java.lang.String str, java.lang.Class<?>[] clsArr, java.lang.Object[] objArr) throws java.lang.Throwable {
        return cls.getMethod(str, clsArr).invoke(null, objArr);
    }

    private static void logChannelFacts(android.content.Context context, java.lang.ClassLoader classLoader) {
        try {
            java.lang.Class<?> cls = java.lang.Class.forName(MGR, false, classLoader);
            java.lang.String str = (java.lang.String) callStatic(cls, "getMcsPackageName", null, null);
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject facts: mcsPkg=" + str + " mcsVer=" + pkgVersionCode(context, str) + " isSupportPush=" + java.lang.Boolean.TRUE.equals(callStatic(cls, "isSupportPush", null, null)) + " sdkVer=" + callStatic(cls, "getSDKVersion", null, null) + " hostVer=" + pkgVersionCode(context, com.tamer.qq.QQConfig.TARGET_PKG));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject facts ex: " + describe(th));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String describe(java.lang.Throwable th) {
        while ((th instanceof java.lang.reflect.InvocationTargetException) && th.getCause() != null) {
            th = th.getCause();
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder(th.toString());
        java.lang.StackTraceElement[] stackTrace = th.getStackTrace();
        if (stackTrace != null && stackTrace.length > 0) {
            sb.append(" at ").append(stackTrace[0]);
            for (int i = 1; i < stackTrace.length && i < 8; i++) {
                java.lang.String className = stackTrace[i].getClassName();
                if (className != null && className.startsWith("com.heytap.")) {
                    sb.append(" <SDK at ").append(stackTrace[i]).append('>');
                    break;
                }
            }
        }
        return sb.toString();
    }

    private static java.lang.String pkgVersionCode(android.content.Context context, java.lang.String str) {
        if (str == null) {
            return "(null)";
        }
        try {
            android.content.pm.PackageManager packageManager = context.getPackageManager();
            java.lang.Object objInvoke = packageManager.getClass().getMethod("getPackageInfo", java.lang.String.class, java.lang.Integer.TYPE).invoke(packageManager, str, 0);
            return java.lang.String.valueOf(objInvoke.getClass().getField("versionCode").get(objInvoke));
        } catch (java.lang.Throwable th) {
            return "<" + th.getClass().getSimpleName() + ">";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String briefArgs(java.lang.Object[] objArr) {
        if (objArr == null || objArr.length == 0) {
            return "()";
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder("(");
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < objArr.length) {
                if (i2 > 0) {
                    sb.append(',');
                }
                sb.append(objArr[i2] instanceof java.lang.String ? mask((java.lang.String) objArr[i2]) : java.lang.String.valueOf(objArr[i2]));
                i = i2 + 1;
            } else {
                return sb.append(')').toString();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String mask(java.lang.String str) {
        if (str == null) {
            return "null";
        }
        if (str.length() <= 12) {
            return str.length() <= 4 ? "**" : str.substring(0, 2) + "**";
        }
        return str.substring(0, 6) + "***(len=" + str.length() + ")";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void recordToFile(java.lang.String str) {
        try {
            android.content.Context context = sAppCtx;
            if (context != null) {
                java.io.FileWriter fileWriter = new java.io.FileWriter(new java.io.File(context.getApplicationContext() != null ? context.getApplicationContext().getFilesDir() : context.getFilesDir(), "oppo_push_inject.txt"), true);
                fileWriter.write(str + " at " + new java.util.Date() + " pid=" + android.os.Process.myPid() + "\n");
                fileWriter.close();
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("OppoPushInject record ex: " + th);
        }
    }

    private OppoPushInject() {
    }
}
