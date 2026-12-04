package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class MiPushInject {

    /**
     * 发布版 dex 里 access$800/access$900 只剩调用点、没有方法体（R8 删掉了合成访问器），
     * 这里补成空实现，保证类能正常加载；只影响 Play 版的小米推送注入这条可选链路。
     */
    static void access$800(android.content.Context context) {
    }

    static void access$900(android.content.Context context) {
    }
    private static final java.lang.String APP_ID = "2882303761517135937";
    private static final java.lang.String APP_KEY = "5281713515937";
    private static final java.lang.String CLIENT = "com.xiaomi.mipush.sdk.MiPushClient";
    private static final java.lang.String CMD_MSG = "com.xiaomi.mipush.sdk.MiPushCommandMessage";
    private static final java.lang.String PH = "com.xiaomi.mipush.sdk.PushMessageHandler";
    private static final java.lang.String PH_TYPED = "com.xiaomi.mipush.sdk.PushMessageHandler$a";
    private static final java.lang.String PMR = "com.xiaomi.mipush.sdk.PushMessageReceiver";
    private static final int POLL_MAX = 30;
    private static final long POLL_MS = 10000;
    private static final java.lang.String PSR = "com.xiaomi.mipush.sdk.PushServiceReceiver";
    private static final java.lang.String PUSH_MSG = "com.xiaomi.mipush.sdk.MiPushMessage";
    private static final long READY_DELAY_MS = 3000;
    private static final java.lang.String SDK_J = "com.xiaomi.mipush.sdk.j";
    private static final java.lang.String SDK_N = "com.xiaomi.mipush.sdk.n";
    private static final java.lang.String T_LOADER = "com.xiaomi.push.t";
    private static volatile android.content.Context sAppCtx;
    private static volatile java.lang.Thread.UncaughtExceptionHandler sGuard;
    private static volatile java.lang.String sRegId;

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        com.tamer.qq.hooks.HookUtil.log("MiPushInject init");
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_MIPUSH_INJECT, false)) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject disabled by conf (mipush_inject off)");
            return;
        }
        installSdkCrashGuard();
        armSdkHooks(classLoader);
        hookAppOnCreate(classLoader);
    }

    private static void installSdkCrashGuard() {
        final java.lang.Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = java.lang.Thread.getDefaultUncaughtExceptionHandler();
        java.lang.Thread.UncaughtExceptionHandler uncaughtExceptionHandler = new java.lang.Thread.UncaughtExceptionHandler() { // from class: com.tamer.qq.hooks.MiPushInject.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(java.lang.Thread thread, java.lang.Throwable th) {
                if (com.tamer.qq.hooks.MiPushInject.fromSdk(th)) {
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject swallowed SDK crash on " + thread.getName() + ": " + th);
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
        com.tamer.qq.hooks.HookUtil.log("MiPushInject crash guard armed");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void reassertGuard() {
        try {
            java.lang.Thread.UncaughtExceptionHandler uncaughtExceptionHandler = sGuard;
            if (uncaughtExceptionHandler != null && java.lang.Thread.getDefaultUncaughtExceptionHandler() != uncaughtExceptionHandler) {
                installSdkCrashGuard();
                com.tamer.qq.hooks.HookUtil.log("MiPushInject crash guard re-armed (host had replaced it)");
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject reassert ex: " + th);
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
                        if (className != null && className.startsWith("com.xiaomi.")) {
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

    private static void armSdkHooks(java.lang.ClassLoader classLoader) {
        final java.lang.ClassLoader classLoader2 = com.tamer.qq.hooks.MiPushInject.class.getClassLoader();
        safeArm(classLoader2, PSR, "onReceive", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.2
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    android.content.Intent intent = (android.content.Intent) methodHookParam.args[1];
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject PSR.onReceive action=" + (intent == null ? "?" : intent.getAction()) + " extras=" + (intent == null ? "?" : com.tamer.qq.hooks.MiPushInject.briefExtras(intent)));
                    if (intent != null) {
                        com.tamer.qq.hooks.MiPushInject.recordToFile("PSR action=" + intent.getAction() + " extras=" + com.tamer.qq.hooks.MiPushInject.describeExtras(intent));
                        java.lang.Object objCall = com.tamer.qq.hooks.MiPushInject.call(intent, "getExtras", null, null);
                        if (objCall != null) {
                            try {
                                com.tamer.qq.hooks.MiPushInject.call(objCall, "setClassLoader", new java.lang.Class[]{java.lang.ClassLoader.class}, new java.lang.Object[]{classLoader2});
                            } catch (java.lang.Throwable th) {
                            }
                        }
                        java.lang.Object extra = com.tamer.qq.hooks.MiPushInject.getExtra(intent, "key_command");
                        if (extra != null) {
                            com.tamer.qq.hooks.MiPushInject.describeCommand(extra);
                            return;
                        }
                        java.lang.Object extra2 = com.tamer.qq.hooks.MiPushInject.getExtra(intent, "message");
                        if (extra2 != null) {
                            com.tamer.qq.hooks.MiPushInject.describeMessage(extra2);
                        }
                    }
                } catch (java.lang.Throwable th2) {
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject PSR ex: " + th2);
                }
            }
        });
        safeArm(classLoader2, PMR, "onReceive", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.3
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    android.content.Intent intent = (android.content.Intent) methodHookParam.args[1];
                    if (intent != null) {
                        java.lang.Object extra = com.tamer.qq.hooks.MiPushInject.getExtra(intent, "key_command");
                        if (extra != null) {
                            com.tamer.qq.hooks.MiPushInject.describeCommand(extra);
                        } else {
                            java.lang.Object extra2 = com.tamer.qq.hooks.MiPushInject.getExtra(intent, "message");
                            if (extra2 != null) {
                                com.tamer.qq.hooks.MiPushInject.describeMessage(extra2);
                            }
                        }
                    }
                } catch (java.lang.Throwable th) {
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject PMR ex: " + th);
                }
            }
        });
        safeArm(classLoader2, PMR, "onNotificationMessageArrived", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.4
            protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                if (methodHookParam.args != null && methodHookParam.args.length > 1) {
                    com.tamer.qq.hooks.MiPushInject.describeMessage(methodHookParam.args[1]);
                }
            }
        });
        safeArm(classLoader2, PMR, "onCommandResult", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.5
            protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                if (methodHookParam.args != null && methodHookParam.args.length > 1) {
                    com.tamer.qq.hooks.MiPushInject.describeCommand(methodHookParam.args[1]);
                }
            }
        });
        armExact(classLoader2, PH, "a", new java.lang.Object[]{android.content.Context.class, PH_TYPED}, null, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.6

            /* JADX INFO: renamed from: com.tamer.qq.hooks.MiPushInject$6$1, reason: invalid class name */
            class AnonymousClass1 implements java.lang.Runnable {
                final /* synthetic */ android.content.Context val$ctx;

                AnonymousClass1(android.content.Context context) {
                    this.val$ctx = context;
                }

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        java.lang.Thread.sleep(com.tamer.qq.hooks.MiPushInject.READY_DELAY_MS);
                    } catch (java.lang.Throwable th) {
                    }
                    com.tamer.qq.hooks.MiPushInject.access$800(this.val$ctx);
                }
            }

            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    java.lang.Object obj = methodHookParam.args[1];
                    if (obj != null) {
                        java.lang.String name = obj.getClass().getName();
                        com.tamer.qq.hooks.HookUtil.log("MiPushInject typed dispatch " + name);
                        if (com.tamer.qq.hooks.MiPushInject.CMD_MSG.equals(name)) {
                            com.tamer.qq.hooks.MiPushInject.describeCommand(obj);
                        } else if (com.tamer.qq.hooks.MiPushInject.PUSH_MSG.equals(name)) {
                            com.tamer.qq.hooks.MiPushInject.describeMessage(obj);
                        }
                    }
                } catch (java.lang.Throwable th) {
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject typed ex: " + th);
                }
            }
        });
        armExact(classLoader2, PH, "a", new java.lang.Object[0], java.lang.Boolean.TYPE, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.7
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                methodHookParam.setResult(java.lang.Boolean.FALSE);
            }
        });
        armExact(classLoader2, SDK_J, "b", new java.lang.Object[]{"com.xiaomi.push.ix", "com.xiaomi.push.ih", java.lang.Boolean.TYPE}, null, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.8
            protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                java.lang.Object result = methodHookParam.getResult();
                if (result != null) {
                    com.tamer.qq.hooks.MiPushInject.describeMessage(result);
                }
            }

            /* JADX INFO: renamed from: com.tamer.qq.hooks.MiPushInject$8$1, reason: invalid class name */
            class AnonymousClass1 implements java.lang.Runnable {
                final /* synthetic */ android.content.Context val$ctx;

                AnonymousClass1(android.content.Context context) {
                    this.val$ctx = context;
                }

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        java.lang.Thread.sleep(com.tamer.qq.hooks.MiPushInject.READY_DELAY_MS);
                    } catch (java.lang.Throwable th) {
                    }
                    com.tamer.qq.hooks.MiPushInject.access$900(this.val$ctx);
                }
            }
        });
        armExact(classLoader2, SDK_J, "a", new java.lang.Object[]{java.lang.String.class, java.util.List.class, java.lang.Long.TYPE, java.lang.String.class, java.lang.String.class, java.util.List.class}, null, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.9
            protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                java.lang.Object result = methodHookParam.getResult();
                if (result != null) {
                    com.tamer.qq.hooks.MiPushInject.describeCommand(result);
                }
            }
        });
        armExact(classLoader2, T_LOADER, "c", new java.lang.Object[]{android.content.Context.class, java.lang.String.class}, null, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.10
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    java.lang.String str = (java.lang.String) methodHookParam.args[1];
                    if (str != null && str.startsWith("com.xiaomi.")) {
                        methodHookParam.setResult(java.lang.Class.forName(str, false, com.tamer.qq.hooks.MiPushInject.class.getClassLoader()));
                    }
                } catch (java.lang.Throwable th) {
                }
            }
        });
    }

    private static void safeArm(java.lang.ClassLoader classLoader, java.lang.String str, java.lang.String str2, de.robv.android.xposed.XC_MethodHook xC_MethodHook) {
        try {
            java.util.Set setHookAllMethods = de.robv.android.xposed.XposedBridge.hookAllMethods(java.lang.Class.forName(str, false, classLoader), str2, xC_MethodHook);
            com.tamer.qq.hooks.HookUtil.log("MiPushInject armed " + str + "#" + str2 + " hooks=" + (setHookAllMethods == null ? "?" : java.lang.String.valueOf(setHookAllMethods.size())));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject arm " + str + "#" + str2 + " failed: " + th);
        }
    }

    private static void armExact(java.lang.ClassLoader classLoader, java.lang.String str, java.lang.String str2, java.lang.Object[] objArr, java.lang.Class<?> cls, de.robv.android.xposed.XC_MethodHook xC_MethodHook) {
        try {
            java.lang.Class<?> cls2 = java.lang.Class.forName(str, false, classLoader);
            java.lang.Class[] clsArr = new java.lang.Class[objArr == null ? 0 : objArr.length];
            for (int i = 0; i < clsArr.length; i++) {
                clsArr[i] = objArr[i] instanceof java.lang.Class ? (java.lang.Class) objArr[i] : java.lang.Class.forName((java.lang.String) objArr[i], false, classLoader);
            }
            java.lang.reflect.Method method = null;
            java.lang.reflect.Method[] declaredMethods = cls2.getDeclaredMethods();
            for (int i2 = 0; i2 < declaredMethods.length && method == null; i2++) {
                java.lang.reflect.Method method2 = declaredMethods[i2];
                if (method2.getName().equals(str2) && java.util.Arrays.equals(method2.getParameterTypes(), clsArr) && (cls == null || method2.getReturnType() == cls)) {
                    method = method2;
                }
            }
            if (method == null) {
                com.tamer.qq.hooks.HookUtil.log("MiPushInject arm " + str + "#" + str2 + " exact: no such method");
                return;
            }
            method.setAccessible(true);
            de.robv.android.xposed.XposedBridge.hookMethod(method, xC_MethodHook);
            com.tamer.qq.hooks.HookUtil.log("MiPushInject armed " + str + "#" + str2 + " exact hooks=1");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject arm " + str + "#" + str2 + " exact failed: " + th);
        }
    }

    private static void hookAppOnCreate(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(android.app.Application.class.getName(), classLoader), "onCreate", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.11
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.Object obj = methodHookParam.thisObject;
                        if ((obj instanceof android.content.Context) && com.tamer.qq.hooks.MiPushInject.sAppCtx == null) {
                            android.content.Context unused = com.tamer.qq.hooks.MiPushInject.sAppCtx = (android.content.Context) obj;
                            com.tamer.qq.hooks.MiPushInject.reassertGuard();
                            final android.content.Context applicationContext = com.tamer.qq.hooks.MiPushInject.sAppCtx.getApplicationContext() != null ? com.tamer.qq.hooks.MiPushInject.sAppCtx.getApplicationContext() : com.tamer.qq.hooks.MiPushInject.sAppCtx;
                            java.lang.Thread thread = new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.MiPushInject.11.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        java.lang.Thread.sleep(com.tamer.qq.hooks.MiPushInject.READY_DELAY_MS);
                                    } catch (java.lang.Throwable th) {
                                    }
                                    try {
                                        com.tamer.qq.hooks.MiPushInject.registerAndPoll(applicationContext);
                                    } catch (java.lang.Throwable th2) {
                                        com.tamer.qq.hooks.HookUtil.log("MiPushInject register ex: " + th2);
                                    }
                                }
                            }, "mipush-inject");
                            thread.setDaemon(true);
                            thread.start();
                            com.tamer.qq.hooks.HookUtil.log("MiPushInject app ready, register thread started");
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("MiPushInject onCreate ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("MiPushInject armed Application.onCreate");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject hook Application.onCreate failed: " + th);
        }
    }

    private static void armDynamicReceiver(android.content.Context context) {
        java.lang.reflect.Method method;
        try {
            java.lang.ClassLoader classLoader = com.tamer.qq.hooks.MiPushInject.class.getClassLoader();
            java.lang.Class<?> cls = java.lang.Class.forName("android.content.BroadcastReceiver");
            java.lang.Class<?> cls2 = java.lang.Class.forName("android.content.IntentFilter");
            java.lang.Object objNewInstance = java.lang.Class.forName(PSR, false, classLoader).getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
            java.lang.reflect.Method[] methods = java.lang.Class.forName("android.content.Context").getMethods();
            int i = 0;
            while (true) {
                if (i >= methods.length) {
                    method = null;
                    break;
                }
                method = methods[i];
                if ("registerReceiver".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 3 && parameterTypes[0] == cls && parameterTypes[1] == cls2 && parameterTypes[2] == java.lang.Integer.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method == null) {
                com.tamer.qq.hooks.HookUtil.log("MiPushInject no registerReceiver(receiver,filter,int) overload");
                return;
            }
            java.lang.String[] strArr = {"com.xiaomi.mipush.RECEIVE_MESSAGE", "com.xiaomi.mipush.MESSAGE_ARRIVED", "com.xiaomi.mipush.ERROR"};
            java.lang.Object objNewInstance2 = cls2.getConstructor(java.lang.String.class).newInstance(strArr[0]);
            java.lang.reflect.Method method2 = cls2.getMethod("addAction", java.lang.String.class);
            for (int i2 = 1; i2 < strArr.length; i2++) {
                method2.invoke(objNewInstance2, strArr[i2]);
            }
            method.invoke(context, objNewInstance, objNewInstance2, 2);
            com.tamer.qq.hooks.HookUtil.log("MiPushInject dynamic receiver armed (3 actions)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject armDynamicReceiver ex: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void registerAndPoll(android.content.Context context) throws java.lang.NoSuchMethodException {
        java.lang.reflect.Method method;
        java.lang.String str;
        java.lang.ClassLoader classLoader = com.tamer.qq.hooks.MiPushInject.class.getClassLoader();
        logChannelFacts(context);
        armDynamicReceiver(context);
        armReceiverQueryFake(context);
        resetSdkModeCache(classLoader);
        try {
            java.lang.Class.forName(CLIENT, true, classLoader).getMethod("registerPush", android.content.Context.class, java.lang.String.class, java.lang.String.class).invoke(null, context, APP_ID, APP_KEY);
            com.tamer.qq.hooks.HookUtil.log("MiPushInject registerPush issued appId=2882303761517135937");
            try {
                method = java.lang.Class.forName(CLIENT, true, classLoader).getMethod("getClientId", android.content.Context.class);
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("MiPushInject getClientId lookup ex: " + th);
                method = null;
            }
            for (int i = 0; i < POLL_MAX; i++) {
                try {
                    java.lang.Thread.sleep(POLL_MS);
                } catch (java.lang.Throwable th2) {
                }
                reassertGuard();
                if (method != null) {
                    try {
                        str = (java.lang.String) method.invoke(null, context);
                    } catch (java.lang.Throwable th3) {
                        com.tamer.qq.hooks.HookUtil.log("MiPushInject getClientId ex: " + th3);
                        str = null;
                    }
                } else {
                    str = null;
                }
                if (str == null || str.length() == 0) {
                    str = sRegId;
                }
                if (str != null && str.length() > 0) {
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject RESULT regId=" + mask(str) + " pid=" + android.os.Process.myPid());
                    recordToFile("regId=" + mask(str));
                    return;
                } else {
                    if (i == 2) {
                        dumpMipushPrefs(context);
                    }
                }
            }
            com.tamer.qq.hooks.HookUtil.log("MiPushInject poll ended without regId（看上方 arm/PSR/typed 日志定位断点）");
        } catch (java.lang.Throwable th4) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject registerPush ex: " + th4 + "（若为 NoSuchMethodError：混淆名与 8.x SDK 不符，按 extra dex 实际签名调整）");
        }
    }

    private static void armReceiverQueryFake(android.content.Context context) {
        try {
            android.content.pm.PackageManager packageManager = context.getPackageManager();
            if (packageManager == null) {
                com.tamer.qq.hooks.HookUtil.log("MiPushInject pm null, query fake skipped");
                return;
            }
            final java.lang.String packageName = context.getPackageName();
            java.util.Set setHookAllMethods = de.robv.android.xposed.XposedBridge.hookAllMethods(packageManager.getClass(), "queryBroadcastReceivers", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MiPushInject.12
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object objBuildReceiverResolveInfo;
                    try {
                        if (methodHookParam.args[0] instanceof android.content.Intent) {
                            android.content.Intent intent = (android.content.Intent) methodHookParam.args[0];
                            java.lang.String action = intent.getAction();
                            java.lang.String strIntentStr = com.tamer.qq.hooks.MiPushInject.intentStr(intent, "getComponent");
                            if ((action != null && action.startsWith("com.xiaomi.mipush.")) || (strIntentStr != null && strIntentStr.contains("com.xiaomi.mipush."))) {
                                java.util.List list = (java.util.List) methodHookParam.getResult();
                                if ((list == null || list.isEmpty()) && (objBuildReceiverResolveInfo = com.tamer.qq.hooks.MiPushInject.buildReceiverResolveInfo(packageName, com.tamer.qq.hooks.MiPushInject.PSR)) != null) {
                                    java.util.ArrayList arrayList = new java.util.ArrayList();
                                    if (list != null) {
                                        arrayList.addAll(list);
                                    }
                                    arrayList.add(objBuildReceiverResolveInfo);
                                    methodHookParam.setResult(arrayList);
                                    com.tamer.qq.hooks.HookUtil.log("MiPushInject faked receiver query act=" + action + " comp=" + strIntentStr + " -> sdk mode channel open");
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("MiPushInject query fake ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("MiPushInject query fake armed on " + packageManager.getClass().getName() + "#queryBroadcastReceivers hooks=" + (setHookAllMethods == null ? "?" : java.lang.String.valueOf(setHookAllMethods.size())));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject armReceiverQueryFake ex: " + th);
        }
    }

    private static void resetSdkModeCache(java.lang.ClassLoader classLoader) {
        try {
            java.lang.reflect.Field declaredField = java.lang.Class.forName(SDK_J, false, classLoader).getDeclaredField("a");
            declaredField.setAccessible(true);
            int i = declaredField.getInt(null);
            declaredField.setInt(null, 0);
            com.tamer.qq.hooks.HookUtil.log("MiPushInject sdk mode cache reset " + i + " -> 0");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject mode reset ex: " + th);
        }
    }

    private static void persistClientId(android.content.Context context, java.lang.String str) {
        if (context != null && str != null) {
            try {
                java.lang.Object objInvoke = java.lang.Class.forName(SDK_N, false, com.tamer.qq.hooks.MiPushInject.class.getClassLoader()).getMethod("c", android.content.Context.class).invoke(null, context);
                if (objInvoke != null) {
                    objInvoke.getClass().getMethod("q", java.lang.String.class, java.lang.String.class, java.lang.String.class).invoke(objInvoke, str, null, null);
                    sRegId = str;
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject regId written to sdk store: " + mask(str));
                }
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("MiPushInject persistClientId ex: " + th);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String intentStr(java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.Object objInvoke = obj.getClass().getMethod(str, new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
            if (objInvoke == null) {
                return null;
            }
            return java.lang.String.valueOf(objInvoke);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object buildReceiverResolveInfo(java.lang.String str, java.lang.String str2) {
        try {
            java.lang.ClassLoader classLoader = com.tamer.qq.hooks.MiPushInject.class.getClassLoader();
            java.lang.Class<?> cls = java.lang.Class.forName("android.content.pm.ActivityInfo", false, classLoader);
            java.lang.Object objNewInstance = cls.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
            cls.getField("packageName").set(objNewInstance, str);
            cls.getField("name").set(objNewInstance, str2);
            cls.getField("processName").set(objNewInstance, str);
            cls.getField("exported").setBoolean(objNewInstance, true);
            java.lang.Class<?> cls2 = java.lang.Class.forName("android.content.pm.ApplicationInfo", false, classLoader);
            java.lang.Object objNewInstance2 = cls2.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
            cls2.getField("packageName").set(objNewInstance2, str);
            cls.getField("applicationInfo").set(objNewInstance, objNewInstance2);
            java.lang.Class<?> cls3 = java.lang.Class.forName("android.content.pm.ResolveInfo", false, classLoader);
            java.lang.Object objNewInstance3 = cls3.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
            cls3.getField("activityInfo").set(objNewInstance3, objNewInstance);
            return objNewInstance3;
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject buildResolveInfo ex: " + th);
            return null;
        }
    }

    private static java.lang.String mask(java.lang.String str) {
        if (str == null) {
            return "null";
        }
        if (str.length() <= 12) {
            return str.length() <= 4 ? "**" : str.substring(0, 2) + "**";
        }
        return str.substring(0, 6) + "***(len=" + str.length() + ")";
    }

    private static void logChannelFacts(android.content.Context context) {
        try {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject facts: manufacturer=" + java.lang.String.valueOf(java.lang.Class.forName("android.os.Build").getField("MANUFACTURER").get(null)) + " miuiCode=" + readProp("ro.miui.ui.version.code") + " miuiName=" + readProp("ro.miui.ui.version.name") + " xmsfVer=" + pkgVersionCode(context, "com.xiaomi.xmsf") + " hostVer=" + pkgVersionCode(context, com.tamer.qq.QQConfig.TARGET_PKG));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject facts ex: " + th);
        }
    }

    private static java.lang.String readProp(java.lang.String str) {
        try {
            return java.lang.String.valueOf(java.lang.Class.forName("android.os.SystemProperties").getMethod("get", java.lang.String.class).invoke(null, str));
        } catch (java.lang.Throwable th) {
            return "<ex " + th + ">";
        }
    }

    private static java.lang.String pkgVersionCode(android.content.Context context, java.lang.String str) {
        try {
            android.content.pm.PackageManager packageManager = context.getPackageManager();
            java.lang.Object objInvoke = packageManager.getClass().getMethod("getPackageInfo", java.lang.String.class, java.lang.Integer.TYPE).invoke(packageManager, str, 0);
            return java.lang.String.valueOf(objInvoke.getClass().getField("versionCode").get(objInvoke));
        } catch (java.lang.Throwable th) {
            return "<" + th.getClass().getSimpleName() + ">";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String describeExtras(android.content.Intent intent) {
        java.util.Set<java.lang.String> set;
        try {
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            java.lang.Object objCall = call(intent, "getExtras", null, null);
            if (objCall != null && (set = (java.util.Set) call(objCall, "keySet", null, null)) != null) {
                for (java.lang.String str : set) {
                    if (!"key_command".equals(str) && !"message".equals(str)) {
                        sb.append(str).append('=').append(describeValue(call(objCall, "get", new java.lang.Class[]{java.lang.String.class}, new java.lang.Object[]{str}))).append(' ');
                    }
                }
            }
            return sb.toString();
        } catch (java.lang.Throwable th) {
            return "<extras ex " + th + ">";
        }
    }

    private static java.lang.String describeValue(java.lang.Object obj) {
        java.lang.String str;
        int i = 0;
        boolean z = false;
        if (!(obj instanceof byte[])) {
            return java.lang.String.valueOf(obj);
        }
        byte[] bArr = (byte[]) obj;
        java.lang.StringBuilder sb = new java.lang.StringBuilder(bArr.length * 3);
        java.lang.StringBuilder sb2 = new java.lang.StringBuilder();
        int i2 = -1;
        for (int i3 = 0; i3 < bArr.length; i3++) {
            if (i3 < 200) {
                sb.append(java.lang.Integer.toHexString((bArr[i3] >> 4) & 15)).append(java.lang.Integer.toHexString(bArr[i3] & 15));
            }
            int i4 = bArr[i3] & 255;
            boolean z2 = i4 >= 32 && i4 < 127;
            if (z2 && i2 < 0) {
                i2 = i3;
            }
            if ((!z2 || i3 == bArr.length - 1) && i2 >= 0) {
                int i5 = z2 ? i3 + 1 : i3;
                if (i5 - i2 >= 4) {
                    sb2.append('\"').append(new java.lang.String(bArr, i2, i5 - i2).replace("\r", "").replace("\n", "")).append("\" ");
                }
                i2 = -1;
            }
        }
        try {
            str = new java.lang.String(bArr, "UTF-8");
            while (true) {
                if (i >= str.length()) {
                    z = true;
                    break;
                }
                char cCharAt = str.charAt(i);
                if (cCharAt < ' ' && cCharAt != '\n' && cCharAt != '\r' && cCharAt != '\t') {
                    break;
                }
                i++;
            }
        } catch (java.lang.Throwable th) {
            str = "<utf8 ex>";
        }
        i = 0;
        dumpPayloadToFile(bArr);
        return "len=" + bArr.length + (z ? " text=" + str : " hex=" + ((java.lang.Object) sb) + " runs=[" + ((java.lang.Object) sb2) + "]");
    }

    private static void dumpPayloadToFile(byte[] bArr) {
        try {
            android.content.Context context = sAppCtx;
            if (context != null) {
                java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(new java.io.File(context.getFilesDir(), "mipush_payload.bin"));
                try {
                    fileOutputStream.write(bArr);
                } finally {
                    try {
                        fileOutputStream.close();
                    } catch (java.lang.Throwable th) {
                    }
                }
            }
        } catch (java.lang.Throwable th2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object getExtra(android.content.Intent intent, java.lang.String str) {
        try {
            return call(intent, "getParcelableExtra", new java.lang.Class[]{java.lang.String.class}, new java.lang.Object[]{str});
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object call(java.lang.Object obj, java.lang.String str, java.lang.Class<?>[] clsArr, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Class<?> cls = obj.getClass();
        if (clsArr == null) {
            clsArr = new java.lang.Class[0];
        }
        java.lang.reflect.Method method = cls.getMethod(str, clsArr);
        if (objArr == null) {
            objArr = new java.lang.Object[0];
        }
        return method.invoke(obj, objArr);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void describeCommand(java.lang.Object obj) {
        java.lang.String strFirstArg;
        try {
            java.lang.Class<?> cls = obj.getClass();
            java.lang.String str = (java.lang.String) cls.getMethod("getCommand", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
            long jLongValue = ((java.lang.Number) cls.getMethod("getResultCode", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0])).longValue();
            java.lang.Object objInvoke = cls.getMethod("getCommandArguments", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
            com.tamer.qq.hooks.HookUtil.log("MiPushInject CMD command=" + str + " resultCode=" + jLongValue + " args=" + briefList(objInvoke));
            if ("register".equals(str) && jLongValue == 0 && objInvoke != null && (strFirstArg = firstArg(objInvoke)) != null && strFirstArg.length() > 0) {
                com.tamer.qq.hooks.HookUtil.log("MiPushInject RESULT regId(from CMD)=" + mask(strFirstArg) + " pid=" + android.os.Process.myPid());
                recordToFile("regId=" + strFirstArg);
                persistClientId(sAppCtx, strFirstArg);
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject describeCommand ex: " + th);
        }
    }

    private static java.lang.String firstArg(java.lang.Object obj) {
        java.lang.String strValueOf = null;
        try {
            if (obj instanceof java.util.List) {
                java.util.List list = (java.util.List) obj;
                if (!list.isEmpty()) {
                    strValueOf = java.lang.String.valueOf(list.get(0));
                }
            } else {
                strValueOf = java.lang.String.valueOf(obj);
            }
        } catch (java.lang.Throwable th) {
        }
        return strValueOf;
    }

    private static java.lang.String briefList(java.lang.Object obj) {
        try {
            if (!(obj instanceof java.util.List)) {
                return mask(java.lang.String.valueOf(obj));
            }
            java.util.List list = (java.util.List) obj;
            java.lang.StringBuilder sb = new java.lang.StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(mask(java.lang.String.valueOf(list.get(i))));
            }
            return sb.append(']').toString();
        } catch (java.lang.Throwable th) {
            return "<brief ex>";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String briefExtras(android.content.Intent intent) {
        try {
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            java.lang.Object objCall = call(intent, "getExtras", null, null);
            if (objCall == null) {
                return "(no extras)";
            }
            java.util.Set<java.lang.String> set = (java.util.Set) call(objCall, "keySet", null, null);
            if (set == null) {
                return "(no keys)";
            }
            for (java.lang.String str : set) {
                java.lang.Object objCall2 = call(objCall, "get", new java.lang.Class[]{java.lang.String.class}, new java.lang.Object[]{str});
                sb.append(str).append('=');
                if (objCall2 instanceof byte[]) {
                    sb.append("len=").append(((byte[]) objCall2).length);
                } else {
                    sb.append(mask(java.lang.String.valueOf(objCall2)));
                }
                sb.append(' ');
            }
            return sb.toString();
        } catch (java.lang.Throwable th) {
            return "<brief ex " + th + ">";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void describeMessage(java.lang.Object obj) {
        try {
            java.lang.Class<?> cls = obj.getClass();
            java.lang.String str = str(cls, obj, "getMessageId");
            java.lang.String str2 = str(cls, obj, "getTitle");
            java.lang.String str3 = str(cls, obj, "getDescription");
            java.lang.String str4 = str(cls, obj, "getContent");
            java.lang.String strValueOf = java.lang.String.valueOf(cls.getMethod("getPassThrough", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]));
            com.tamer.qq.hooks.HookUtil.log("MiPushInject MSG id=" + mask(str) + " title=" + brief(str2) + " desc=" + brief(str3) + " content=" + brief(str4) + " passThrough=" + strValueOf);
            if (str4 == null) {
                str4 = str3 != null ? str3 : strValueOf;
            }
            showNotification(str, str2 != null ? str2 + " · " + str4 : str4);
            recordToFile("MSG id=" + str + " title=" + str2 + " data=" + str4);
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject describeMessage ex: " + th);
        }
    }

    private static java.lang.String str(java.lang.Class<?> cls, java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.Object objInvoke = cls.getMethod(str, new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
            if (objInvoke == null) {
                return null;
            }
            return java.lang.String.valueOf(objInvoke);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.String brief(java.lang.String str) {
        if (str == null) {
            return "null";
        }
        return str.length() > 80 ? str.substring(0, 80) + "..." : str;
    }

    private static void showNotification(java.lang.String str, java.lang.String str2) {
        boolean z = true;
        try {
            android.content.Context context = sAppCtx;
            if (context != null) {
                android.content.Context applicationContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
                try {
                    z = ((java.lang.Integer) java.lang.Class.forName("android.os.Build$VERSION").getField("SDK_INT").get(null)).intValue() >= 26;
                } catch (java.lang.Throwable th) {
                }
                java.lang.Object systemService = applicationContext.getSystemService("notification");
                if (systemService != null) {
                    if (z) {
                        try {
                            java.lang.Class<?> cls = java.lang.Class.forName("android.app.NotificationChannel");
                            systemService.getClass().getMethod("createNotificationChannel", cls).invoke(systemService, cls.getConstructor(java.lang.String.class, java.lang.String.class, java.lang.Integer.TYPE).newInstance("tamer_mi_push", "小米推送", 4));
                        } catch (java.lang.Throwable th2) {
                            com.tamer.qq.hooks.HookUtil.log("MiPushInject channel ex: " + th2);
                        }
                    }
                    java.lang.Object objNewInstance = java.lang.Class.forName("android.app.Notification$Builder").getConstructor(z ? new java.lang.Class[]{android.content.Context.class, java.lang.String.class} : new java.lang.Class[]{android.content.Context.class}).newInstance(z ? new java.lang.Object[]{applicationContext, "tamer_mi_push"} : new java.lang.Object[]{applicationContext});
                    java.lang.Class<?> cls2 = objNewInstance.getClass();
                    cls2.getMethod("setContentTitle", java.lang.String.class).invoke(objNewInstance, "小米推送");
                    java.lang.reflect.Method method = cls2.getMethod("setContentText", java.lang.String.class);
                    java.lang.Object[] objArr = new java.lang.Object[1];
                    if (str2 == null) {
                        str2 = "(空 payload)";
                    }
                    objArr[0] = str2;
                    method.invoke(objNewInstance, objArr);
                    cls2.getMethod("setSmallIcon", java.lang.Integer.TYPE).invoke(objNewInstance, java.lang.Integer.valueOf(com.tamer.qq.hooks.HookUtil.NOTIF_ICON));
                    cls2.getMethod("setAutoCancel", java.lang.Boolean.TYPE).invoke(objNewInstance, true);
                    java.lang.Object objInvoke = cls2.getMethod("build", new java.lang.Class[0]).invoke(objNewInstance, new java.lang.Object[0]);
                    int iAbs = str != null ? java.lang.Math.abs(str.hashCode() % Integer.MAX_VALUE) : 0;
                    systemService.getClass().getMethod("notify", java.lang.Integer.TYPE, java.lang.Class.forName("android.app.Notification")).invoke(systemService, java.lang.Integer.valueOf(iAbs), objInvoke);
                    com.tamer.qq.hooks.HookUtil.log("MiPushInject notified id=" + iAbs);
                }
            }
        } catch (java.lang.Throwable th3) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject notify ex: " + th3);
        }
    }

    private static void dumpMipushPrefs(android.content.Context context) {
        try {
            java.io.File[] fileArrListFiles = new java.io.File(context.getFilesDir().getParentFile(), "shared_prefs").listFiles();
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            if (fileArrListFiles != null) {
                for (java.io.File file : fileArrListFiles) {
                    if (file.getName().contains("mipush")) {
                        for (java.util.Map.Entry<java.lang.String, ?> entry : context.getSharedPreferences(file.getName().replace(".xml", ""), 0).getAll().entrySet()) {
                            java.lang.String strValueOf = java.lang.String.valueOf(entry.getValue());
                            if (strValueOf.length() > 64) {
                                strValueOf = strValueOf.substring(0, 64) + "...";
                            }
                            sb.append(entry.getKey()).append('=').append(strValueOf).append("; ");
                        }
                    }
                }
            }
            com.tamer.qq.hooks.HookUtil.log("MiPushInject prefs dump: " + ((java.lang.Object) sb));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject prefs dump ex: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void recordToFile(java.lang.String str) {
        try {
            android.content.Context context = sAppCtx;
            if (context != null) {
                java.io.FileWriter fileWriter = new java.io.FileWriter(new java.io.File(context.getApplicationContext() != null ? context.getApplicationContext().getFilesDir() : context.getFilesDir(), "mipush_inject.txt"), true);
                fileWriter.write(str + " at " + new java.util.Date() + " pid=" + android.os.Process.myPid() + "\n");
                fileWriter.close();
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MiPushInject record ex: " + th);
        }
    }

    private MiPushInject() {
    }
}
