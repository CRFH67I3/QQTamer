package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class VivoPushInject {
    private static final java.lang.String ACTION_LISTENER = "com.vivo.push.IPushActionListener";
    private static final java.lang.String APP_ID = "100017339";
    private static final java.lang.String CLIENT = "com.vivo.push.PushClient";
    private static final java.lang.String CONFIG = "com.vivo.push.PushConfig";
    private static final int POLL_MAX = 12;
    private static final long POLL_MS = 15000;
    private static final java.lang.String QUERY_LISTENER = "com.vivo.push.listener.IPushQueryActionListener";
    private static final long READY_DELAY_MS = 3000;
    private static final java.lang.String SDK_VERSION = "2600";
    private static final java.lang.String UTILITY = "com.vivo.push.util.ag";
    private static volatile java.lang.String sApiKey;
    private static volatile android.content.Context sAppCtx;
    private static volatile java.lang.Thread.UncaughtExceptionHandler sGuard;
    private static volatile java.lang.String sRegId;

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        com.tamer.qq.hooks.HookUtil.log("VivoPushInject init (unverified: no vivo device in the loop)");
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_VIVO_PUSH_INJECT, false)) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject disabled by conf (vivo_push_inject off)");
            return;
        }
        java.lang.String str = qQConfig.getStr(com.tamer.qq.QQConfig.KEY_VIVO_API_KEY, null);
        if (str == null || str.length() == 0) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject disabled: conf 缺 vivo_api_key（api_key 不入源码，需写在 qq_tamer.conf 里）");
            return;
        }
        sApiKey = str;
        installSdkCrashGuard();
        armManifestCheckBypass();
        armMetaDataFake();
        hookAppOnCreate(classLoader);
    }

    private static java.lang.ClassLoader ml() {
        return com.tamer.qq.hooks.VivoPushInject.class.getClassLoader();
    }

    private static void installSdkCrashGuard() {
        final java.lang.Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = java.lang.Thread.getDefaultUncaughtExceptionHandler();
        java.lang.Thread.UncaughtExceptionHandler uncaughtExceptionHandler = new java.lang.Thread.UncaughtExceptionHandler() { // from class: com.tamer.qq.hooks.VivoPushInject.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(java.lang.Thread thread, java.lang.Throwable th) {
                if (com.tamer.qq.hooks.VivoPushInject.fromSdk(th)) {
                    com.tamer.qq.hooks.HookUtil.log("VivoPushInject swallowed SDK crash on " + thread.getName() + ": " + th);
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
        com.tamer.qq.hooks.HookUtil.log("VivoPushInject crash guard armed");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void reassertGuard() {
        try {
            java.lang.Thread.UncaughtExceptionHandler uncaughtExceptionHandler = sGuard;
            if (uncaughtExceptionHandler != null && java.lang.Thread.getDefaultUncaughtExceptionHandler() != uncaughtExceptionHandler) {
                installSdkCrashGuard();
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject crash guard re-armed (host had replaced it)");
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject reassert ex: " + th);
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
                        if (className != null && className.startsWith("com.vivo.")) {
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

    private static void armManifestCheckBypass() {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = java.lang.Class.forName(UTILITY, false, ml()).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if ("b".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 1 && parameterTypes[0] == android.content.Context.class && method.getReturnType() == java.lang.Void.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method == null) {
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject arm ① failed: no ag.b(Context)V");
                return;
            }
            method.setAccessible(true);
            de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.VivoPushInject.2
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    methodHookParam.setResult((java.lang.Object) null);
                    com.tamer.qq.hooks.HookUtil.log("VivoPushInject unverified: manifest self-check skipped (ag.b)");
                }
            });
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject armed com.vivo.push.util.ag#b hooks=1");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject arm ① failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void armMetaDataFake() {
        if (sAppCtx == null) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject arm ② deferred (no context yet)");
            return;
        }
        try {
            android.content.pm.PackageManager packageManager = sAppCtx.getPackageManager();
            if (packageManager == null) {
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject arm ② failed: pm null");
            } else {
                java.util.Set setHookAllMethods = de.robv.android.xposed.XposedBridge.hookAllMethods(packageManager.getClass(), "getApplicationInfo", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.VivoPushInject.3
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            if ((methodHookParam.args[0] instanceof java.lang.String) && com.tamer.qq.QQConfig.TARGET_PKG.equals(methodHookParam.args[0]) && methodHookParam.getResult() != null) {
                                java.lang.Object result = methodHookParam.getResult();
                                java.lang.Object objNewInstance = result.getClass().getField("metaData").get(result);
                                if (objNewInstance == null) {
                                    objNewInstance = java.lang.Class.forName("android.os.Bundle").getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
                                    result.getClass().getField("metaData").set(result, objNewInstance);
                                }
                                com.tamer.qq.hooks.VivoPushInject.putIfAbsent(objNewInstance, "com.vivo.push.app_id", com.tamer.qq.hooks.VivoPushInject.APP_ID);
                                com.tamer.qq.hooks.VivoPushInject.putIfAbsent(objNewInstance, "com.vivo.push.api_key", com.tamer.qq.hooks.VivoPushInject.sApiKey);
                                com.tamer.qq.hooks.VivoPushInject.putIfAbsent(objNewInstance, "com.vivo.push.sdk_version", com.tamer.qq.hooks.VivoPushInject.SDK_VERSION);
                                com.tamer.qq.hooks.VivoPushInject.putIfAbsent(objNewInstance, "sdk_version", com.tamer.qq.hooks.VivoPushInject.SDK_VERSION);
                            }
                        } catch (java.lang.Throwable th) {
                            com.tamer.qq.hooks.HookUtil.log("VivoPushInject meta fake ex: " + th);
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject armed ② on " + packageManager.getClass().getName() + "#getApplicationInfo hooks=" + (setHookAllMethods == null ? "?" : java.lang.String.valueOf(setHookAllMethods.size())));
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject arm ② failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void putIfAbsent(java.lang.Object obj, java.lang.String str, java.lang.String str2) throws java.lang.Throwable {
        if (obj.getClass().getMethod("get", java.lang.String.class).invoke(obj, str) == null) {
            obj.getClass().getMethod("putString", java.lang.String.class, java.lang.String.class).invoke(obj, str, str2);
        }
    }

    private static void hookAppOnCreate(java.lang.ClassLoader classLoader) {
        try {
            java.util.Set setHookAllMethods = de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(android.app.Application.class.getName(), classLoader), "onCreate", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.VivoPushInject.4
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.Object obj = methodHookParam.thisObject;
                        if ((obj instanceof android.content.Context) && com.tamer.qq.hooks.VivoPushInject.sAppCtx == null) {
                            android.content.Context unused = com.tamer.qq.hooks.VivoPushInject.sAppCtx = (android.content.Context) obj;
                            com.tamer.qq.hooks.VivoPushInject.reassertGuard();
                            final android.content.Context applicationContext = com.tamer.qq.hooks.VivoPushInject.sAppCtx.getApplicationContext() != null ? com.tamer.qq.hooks.VivoPushInject.sAppCtx.getApplicationContext() : com.tamer.qq.hooks.VivoPushInject.sAppCtx;
                            com.tamer.qq.hooks.VivoPushInject.armMetaDataFake();
                            java.lang.Thread thread = new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.VivoPushInject.4.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        java.lang.Thread.sleep(com.tamer.qq.hooks.VivoPushInject.READY_DELAY_MS);
                                    } catch (java.lang.Throwable th) {
                                    }
                                    try {
                                        com.tamer.qq.hooks.VivoPushInject.registerAndWatch(applicationContext);
                                    } catch (java.lang.Throwable th2) {
                                        com.tamer.qq.hooks.HookUtil.log("VivoPushInject register ex: " + th2);
                                    }
                                }
                            }, "vivopush-inject");
                            thread.setDaemon(true);
                            thread.start();
                            com.tamer.qq.hooks.HookUtil.log("VivoPushInject app ready, register thread started");
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("VivoPushInject onCreate ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject armed Application.onCreate hooks=" + (setHookAllMethods == null ? "?" : java.lang.String.valueOf(setHookAllMethods.size())));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject hook Application.onCreate failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void registerAndWatch(android.content.Context context) throws java.lang.NoSuchMethodException {
        java.lang.reflect.Method method;
        java.lang.String str;
        java.lang.ClassLoader classLoaderMl = ml();
        try {
            java.lang.Class<?> cls = java.lang.Class.forName(CLIENT, true, classLoaderMl);
            java.lang.Object objInvoke = cls.getMethod("getInstance", android.content.Context.class).invoke(null, context);
            logChannelFacts(context, objInvoke, cls);
            try {
                java.lang.Class<?> cls2 = java.lang.Class.forName(CONFIG, false, classLoaderMl);
                java.lang.Class<?> cls3 = java.lang.Class.forName("com.vivo.push.PushConfig$Builder", false, classLoaderMl);
                java.lang.Object objNewInstance = cls3.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
                cls3.getMethod("agreePrivacyStatement", java.lang.Boolean.TYPE).invoke(objNewInstance, java.lang.Boolean.TRUE);
                cls.getMethod("initialize", cls2).invoke(objInvoke, cls3.getMethod("build", new java.lang.Class[0]).invoke(objNewInstance, new java.lang.Object[0]));
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject initialize done");
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject initialize ex: " + th);
            }
            try {
                cls.getMethod("turnOnPush", java.lang.Class.forName(ACTION_LISTENER, false, classLoaderMl)).invoke(objInvoke, makeListener(classLoaderMl, ACTION_LISTENER, "turnOnPush"));
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject turnOnPush issued appId=100017339");
                recordToFile("turnOnPush issued");
            } catch (java.lang.Throwable th2) {
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject turnOnPush ex: " + th2);
            }
            try {
                method = cls.getMethod("getRegId", java.lang.Class.forName(QUERY_LISTENER, false, classLoaderMl));
            } catch (java.lang.Throwable th3) {
                com.tamer.qq.hooks.HookUtil.log("VivoPushInject getRegId lookup ex: " + th3);
                method = null;
            }
            for (int i = 0; i < 12; i++) {
                try {
                    java.lang.Thread.sleep(POLL_MS);
                } catch (java.lang.Throwable th4) {
                }
                reassertGuard();
                java.lang.String str2 = sRegId;
                if (str2 != null || method == null) {
                    str = str2;
                } else {
                    try {
                        final java.lang.Object[] objArr = new java.lang.Object[1];
                        method.invoke(objInvoke, java.lang.reflect.Proxy.newProxyInstance(classLoaderMl, new java.lang.Class[]{java.lang.Class.forName(QUERY_LISTENER, false, classLoaderMl)}, new java.lang.reflect.InvocationHandler() { // from class: com.tamer.qq.hooks.VivoPushInject.5
                            @Override // java.lang.reflect.InvocationHandler
                            public java.lang.Object invoke(java.lang.Object obj, java.lang.reflect.Method method2, java.lang.Object[] objArr2) {
                                if (objArr2 != null && objArr2.length == 1 && (objArr2[0] instanceof java.lang.String)) {
                                    objArr[0] = objArr2[0];
                                    return null;
                                }
                                com.tamer.qq.hooks.HookUtil.log("VivoPushInject getRegId " + method2.getName() + " " + com.tamer.qq.hooks.VivoPushInject.briefArgs(objArr2));
                                return null;
                            }
                        }));
                        str = (java.lang.String) objArr[0];
                    } catch (java.lang.Throwable th5) {
                        com.tamer.qq.hooks.HookUtil.log("VivoPushInject getRegId ex: " + th5);
                        str = str2;
                    }
                }
                if (str != null && str.length() > 0) {
                    com.tamer.qq.hooks.HookUtil.log("VivoPushInject RESULT regId=" + mask(str) + " pid=" + android.os.Process.myPid());
                    recordToFile("regId=" + str);
                    return;
                }
            }
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject poll ended without regId（未实证：pushservice 侧是否受理了未声明 CommandClientService 的包，需 vivo 真机复核）");
        } catch (java.lang.Throwable th6) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject unverified: getInstance failed: " + th6 + "（extra dex classes5.dex 未打进模块包？混淆名与 8.x SDK 不符？）");
        }
    }

    private static java.lang.Object makeListener(java.lang.ClassLoader classLoader, java.lang.String str, final java.lang.String str2) {
        try {
            return java.lang.reflect.Proxy.newProxyInstance(classLoader, new java.lang.Class[]{java.lang.Class.forName(str, false, classLoader)}, new java.lang.reflect.InvocationHandler() { // from class: com.tamer.qq.hooks.VivoPushInject.6
                @Override // java.lang.reflect.InvocationHandler
                public java.lang.Object invoke(java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) {
                    com.tamer.qq.hooks.HookUtil.log("VivoPushInject " + str2 + " cb " + method.getName() + " " + com.tamer.qq.hooks.VivoPushInject.briefArgs(objArr));
                    if ("onSuccess".equals(method.getName()) && objArr != null && objArr.length == 1 && (objArr[0] instanceof java.lang.String)) {
                        java.lang.String unused = com.tamer.qq.hooks.VivoPushInject.sRegId = (java.lang.String) objArr[0];
                        return null;
                    }
                    return null;
                }
            });
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject makeListener " + str2 + " ex: " + th);
            return null;
        }
    }

    private static void logChannelFacts(android.content.Context context, java.lang.Object obj, java.lang.Class<?> cls) {
        try {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject facts(unverified): isSupport=" + java.lang.Boolean.TRUE.equals(cls.getMethod("isSupport", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0])) + " sdkVer=" + ((java.lang.String) cls.getMethod("getVersion", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0])) + " pushserviceVer=" + pkgVersionCode(context, "com.vivo.pushservice") + " hostVer=" + pkgVersionCode(context, com.tamer.qq.QQConfig.TARGET_PKG));
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject facts ex: " + th);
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

    private static java.lang.String mask(java.lang.String str) {
        if (str == null) {
            return "null";
        }
        if (str.length() <= 12) {
            return str.length() <= 4 ? "**" : str.substring(0, 2) + "**";
        }
        return str.substring(0, 6) + "***(len=" + str.length() + ")";
    }

    private static void recordToFile(java.lang.String str) {
        try {
            android.content.Context context = sAppCtx;
            if (context != null) {
                java.io.FileWriter fileWriter = new java.io.FileWriter(new java.io.File(context.getApplicationContext() != null ? context.getApplicationContext().getFilesDir() : context.getFilesDir(), "vivo_push_inject.txt"), true);
                fileWriter.write(str + " at " + new java.util.Date() + " pid=" + android.os.Process.myPid() + "\n");
                fileWriter.close();
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VivoPushInject record ex: " + th);
        }
    }

    private VivoPushInject() {
    }
}
