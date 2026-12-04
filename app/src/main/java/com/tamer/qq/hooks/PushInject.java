package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class PushInject {
    private static final int APP_ID = 220711583;
    private static final java.lang.String APP_ID_KEY = "com.hihonor.push.app_id";
    private static final java.lang.String CHAN_ID = "tamer_honor_push";
    private static final java.lang.String CHAN_NAME = "荣耀推送";
    private static final java.lang.String HONOR_CALLBACK = "com.hihonor.push.sdk.HonorPushCallback";
    private static final java.lang.String HONOR_CLIENT = "com.hihonor.push.sdk.HonorPushClient";
    private static final long POLL_MS = 30000;
    private static final long READY_DELAY_MS = 3000;
    private static volatile android.content.Context sAppCtx;
    private static final java.util.concurrent.atomic.AtomicBoolean sFired = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sPmHookedStd = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.Set<java.lang.String> sPmHookedClasses = new java.util.HashSet();
    private static final java.util.Set<java.lang.Long> sSeen = new java.util.HashSet();
    private static final java.util.concurrent.atomic.AtomicInteger sInjected = new java.util.concurrent.atomic.AtomicInteger(0);

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        com.tamer.qq.hooks.HookUtil.log("PushInject init");
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_PUSH_INJECT, false)) {
            com.tamer.qq.hooks.HookUtil.log("PushInject disabled by conf (push_inject off)");
        } else {
            hookGetApplicationInfo(classLoader);
            hookAppOnCreate(classLoader);
        }
    }

    private static void installPmHook(java.lang.Class<?> cls, java.lang.ClassLoader classLoader) {
        if (cls != null) {
            final java.lang.String name = cls.getName();
            synchronized (sPmHookedClasses) {
                if (!sPmHookedClasses.contains(name)) {
                    sPmHookedClasses.add(name);
                    try {
                        de.robv.android.xposed.XposedBridge.hookAllMethods(cls, "getApplicationInfo", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.PushInject.1
                            protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                                try {
                                    if (methodHookParam.args != null && methodHookParam.args.length == 2 && (methodHookParam.args[0] instanceof java.lang.String) && com.tamer.qq.QQConfig.TARGET_PKG.equals(methodHookParam.args[0]) && (methodHookParam.getResult() instanceof android.content.pm.ApplicationInfo)) {
                                        android.content.pm.ApplicationInfo applicationInfo = (android.content.pm.ApplicationInfo) methodHookParam.getResult();
                                        if (applicationInfo.metaData == null) {
                                            applicationInfo.metaData = new android.os.Bundle();
                                        }
                                        if (!applicationInfo.metaData.containsKey(com.tamer.qq.hooks.PushInject.APP_ID_KEY)) {
                                            applicationInfo.metaData.putInt(com.tamer.qq.hooks.PushInject.APP_ID_KEY, com.tamer.qq.hooks.PushInject.APP_ID);
                                            com.tamer.qq.hooks.HookUtil.log("PushInject injected hihonor app_id=220711583 via " + name);
                                        }
                                    }
                                } catch (java.lang.Throwable th) {
                                    com.tamer.qq.hooks.HookUtil.log("PushInject app_id inject ex: " + th);
                                }
                            }
                        });
                        com.tamer.qq.hooks.HookUtil.log("PushInject armed getApplicationInfo on " + name);
                    } catch (java.lang.Throwable th) {
                        synchronized (sPmHookedClasses) {
                            sPmHookedClasses.remove(name);
                            com.tamer.qq.hooks.HookUtil.log("PushInject hook " + name + " failed: " + th);
                        }
                    }
                }
            }
        }
    }

    private static void hookGetApplicationInfo(java.lang.ClassLoader classLoader) {
        try {
            installPmHook(de.robv.android.xposed.XposedHelpers.findClass("android.app.ApplicationPackageManager", classLoader), classLoader);
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("PushInject hook ApplicationPackageManager failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hookRealPm(android.content.Context context, java.lang.ClassLoader classLoader) {
        if (sPmHookedStd.compareAndSet(false, true)) {
            try {
                android.content.pm.PackageManager packageManager = context.getPackageManager();
                if (packageManager != null) {
                    installPmHook(packageManager.getClass(), classLoader);
                }
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("PushInject realPm hook ex: " + th);
            }
        }
    }

    private static void hookAppOnCreate(final java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(android.app.Application.class.getName(), classLoader), "onCreate", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.PushInject.2
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.Object obj = methodHookParam.thisObject;
                        if ((obj instanceof android.content.Context) && com.tamer.qq.hooks.PushInject.sFired.compareAndSet(false, true)) {
                            android.content.Context unused = com.tamer.qq.hooks.PushInject.sAppCtx = (android.content.Context) obj;
                            final android.content.Context applicationContext = com.tamer.qq.hooks.PushInject.sAppCtx.getApplicationContext() != null ? com.tamer.qq.hooks.PushInject.sAppCtx.getApplicationContext() : com.tamer.qq.hooks.PushInject.sAppCtx;
                            com.tamer.qq.hooks.PushInject.hookRealPm(applicationContext, classLoader);
                            java.lang.Thread thread = new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.PushInject.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        java.lang.Thread.sleep(com.tamer.qq.hooks.PushInject.READY_DELAY_MS);
                                    } catch (java.lang.Throwable th) {
                                    }
                                    com.tamer.qq.hooks.PushInject.pollLoop(classLoader, applicationContext);
                                }
                            }, "push-inject");
                            thread.setDaemon(true);
                            thread.start();
                            com.tamer.qq.hooks.HookUtil.log("PushInject app ready, poll thread started");
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("PushInject onCreate ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("PushInject armed Application.onCreate");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("PushInject hook Application.onCreate failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Bottom block not found for handler: Throwable -> 0x00e1 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void pollLoop(java.lang.ClassLoader r8, android.content.Context r9) {
        /*
            Method dump skipped, instruction units count: 250
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.tamer.qq.hooks.PushInject.pollLoop(java.lang.ClassLoader, android.content.Context):void");
    }

    private static java.lang.Object newCallback(java.lang.ClassLoader classLoader, java.lang.Class<?> cls, android.content.Context context) {
        return java.lang.reflect.Proxy.newProxyInstance(classLoader, new java.lang.Class[]{cls}, new java.lang.reflect.InvocationHandler() { // from class: com.tamer.qq.hooks.PushInject.3
            @Override // java.lang.reflect.InvocationHandler
            public java.lang.Object invoke(java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
                int i = 0;
                java.lang.String name = method.getName();
                if ("onSuccess".equals(name)) {
                    java.lang.Object obj2 = (objArr == null || objArr.length <= 0) ? null : objArr[0];
                    if (!(obj2 instanceof java.util.List)) {
                        com.tamer.qq.hooks.HookUtil.log("PushInject onSuccess non-list: " + obj2);
                        return null;
                    }
                    java.util.List list = (java.util.List) obj2;
                    java.util.Iterator it = list.iterator();
                    while (true) {
                        int i2 = i;
                        if (it.hasNext()) {
                            java.lang.Object next = it.next();
                            try {
                                java.lang.Class<?> cls2 = next.getClass();
                                if (com.tamer.qq.hooks.PushInject.injectIfNew(((java.lang.Number) cls2.getMethod("getMsgId", new java.lang.Class[0]).invoke(next, new java.lang.Object[0])).longValue(), ((java.lang.Number) cls2.getMethod("getType", new java.lang.Class[0]).invoke(next, new java.lang.Object[0])).intValue(), (java.lang.String) cls2.getMethod("getData", new java.lang.Class[0]).invoke(next, new java.lang.Object[0]))) {
                                    i2++;
                                }
                            } catch (java.lang.Throwable th) {
                                com.tamer.qq.hooks.HookUtil.log("PushInject msg process ex: " + th);
                            }
                            i = i2;
                        } else {
                            com.tamer.qq.hooks.HookUtil.log("PushInject onSuccess: " + list.size() + " msgs, injected " + i2 + " new (total=" + com.tamer.qq.hooks.PushInject.sInjected.get() + ")");
                            return null;
                        }
                    }
                } else {
                    if ("onFailure".equals(name)) {
                        com.tamer.qq.hooks.HookUtil.log("PushInject onFailure code=" + ((objArr == null || objArr.length <= 0 || !(objArr[0] instanceof java.lang.Integer)) ? -1 : ((java.lang.Integer) objArr[0]).intValue()) + " msg=" + ((objArr == null || objArr.length <= 1) ? "?" : java.lang.String.valueOf(objArr[1])));
                        return null;
                    }
                    if ("hashCode".equals(name)) {
                        return java.lang.Integer.valueOf(java.lang.System.identityHashCode(obj));
                    }
                    if ("equals".equals(name)) {
                        return java.lang.Boolean.valueOf(obj == (objArr != null ? objArr[0] : null));
                    }
                    if ("toString".equals(name)) {
                        return "PushInjectCallback";
                    }
                    return null;
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean injectIfNew(long j, int i, java.lang.String str) {
        synchronized (sSeen) {
            if (sSeen.contains(java.lang.Long.valueOf(j))) {
                return false;
            }
            sSeen.add(java.lang.Long.valueOf(j));
            com.tamer.qq.hooks.HookUtil.log("PushInject NEW msg#" + sInjected.incrementAndGet() + " msgId=" + j + " type=" + i + " data=" + (str == null ? "<null>" : str));
            showNotification(i, str, j);
            recordToFile(i, str, j);
            return true;
        }
    }

    private static void showNotification(int i, java.lang.String str, long j) {
        java.lang.String str2;
        boolean z;
        java.lang.Object objInvoke;
        java.lang.Object objInvoke2;
        try {
            android.content.Context context = sAppCtx;
            if (context != null) {
                android.content.Context applicationContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
                java.lang.String strOptString = CHAN_NAME;
                java.lang.String strOptString2 = str == null ? "(空 payload)" : str;
                try {
                    org.json.JSONObject jSONObject = new org.json.JSONObject(str);
                    if (jSONObject.has("title")) {
                        strOptString = jSONObject.optString("title", CHAN_NAME);
                    }
                    if (jSONObject.has("body")) {
                        strOptString2 = jSONObject.optString("body", strOptString2);
                    } else if (jSONObject.has("text")) {
                        strOptString2 = jSONObject.optString("text", strOptString2);
                    }
                    str2 = strOptString2;
                } catch (java.lang.Throwable th) {
                    str2 = strOptString2;
                }
                try {
                    z = ((java.lang.Integer) java.lang.Class.forName("android.os.Build$VERSION").getField("SDK_INT").get(null)).intValue() >= 26;
                } catch (java.lang.Throwable th2) {
                    z = true;
                }
                java.lang.Object systemService = applicationContext.getSystemService("notification");
                if (systemService != null) {
                    java.lang.Class<?> cls = systemService.getClass();
                    if (z) {
                        try {
                            java.lang.Class<?> cls2 = java.lang.Class.forName("android.app.NotificationChannel");
                            java.lang.Object objNewInstance = cls2.getConstructor(java.lang.String.class, java.lang.String.class, java.lang.Integer.TYPE).newInstance(CHAN_ID, CHAN_NAME, 4);
                            cls2.getMethod("enableVibration", java.lang.Boolean.TYPE).invoke(objNewInstance, true);
                            cls2.getMethod("setShowBadge", java.lang.Boolean.TYPE).invoke(objNewInstance, true);
                            cls.getMethod("createNotificationChannel", cls2).invoke(systemService, objNewInstance);
                        } catch (java.lang.Throwable th3) {
                            com.tamer.qq.hooks.HookUtil.log("PushInject channel ex: " + th3);
                        }
                    }
                    try {
                        java.lang.Class<?> cls3 = java.lang.Class.forName("android.content.Intent");
                        java.lang.Object objNewInstance2 = cls3.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
                        cls3.getMethod("setAction", java.lang.String.class).invoke(objNewInstance2, "android.intent.action.VIEW");
                        cls3.getMethod("setPackage", java.lang.String.class).invoke(objNewInstance2, com.tamer.qq.QQConfig.TARGET_PKG);
                        cls3.getMethod("addFlags", java.lang.Integer.TYPE).invoke(objNewInstance2, 268435456);
                        objInvoke = java.lang.Class.forName("android.app.PendingIntent").getMethod("getActivity", android.content.Context.class, java.lang.Integer.TYPE, java.lang.Class.forName("android.content.Intent"), java.lang.Integer.TYPE).invoke(null, applicationContext, java.lang.Integer.valueOf((int) (j % 2147483647L)), objNewInstance2, 201326592);
                    } catch (java.lang.Throwable th4) {
                        com.tamer.qq.hooks.HookUtil.log("PushInject pendingIntent ex: " + th4);
                        objInvoke = null;
                    }
                    java.lang.Class<?> cls4 = java.lang.Class.forName("android.app.Notification");
                    if (z) {
                        java.lang.Object objNewInstance3 = java.lang.Class.forName("android.app.Notification$Builder").getConstructor(android.content.Context.class, java.lang.String.class).newInstance(applicationContext, CHAN_ID);
                        java.lang.Class<?> cls5 = objNewInstance3.getClass();
                        cls5.getMethod("setContentTitle", java.lang.String.class).invoke(objNewInstance3, strOptString);
                        cls5.getMethod("setContentText", java.lang.String.class).invoke(objNewInstance3, str2);
                        cls5.getMethod("setSmallIcon", java.lang.Integer.TYPE).invoke(objNewInstance3, java.lang.Integer.valueOf(com.tamer.qq.hooks.HookUtil.NOTIF_ICON));
                        cls5.getMethod("setOngoing", java.lang.Boolean.TYPE).invoke(objNewInstance3, false);
                        cls5.getMethod("setAutoCancel", java.lang.Boolean.TYPE).invoke(objNewInstance3, true);
                        if (objInvoke != null) {
                            cls5.getMethod("setContentIntent", objInvoke.getClass()).invoke(objNewInstance3, objInvoke);
                        }
                        objInvoke2 = cls5.getMethod("build", new java.lang.Class[0]).invoke(objNewInstance3, new java.lang.Object[0]);
                    } else {
                        java.lang.Object objNewInstance4 = java.lang.Class.forName("android.app.Notification$Builder").getConstructor(android.content.Context.class).newInstance(applicationContext);
                        java.lang.Class<?> cls6 = objNewInstance4.getClass();
                        cls6.getMethod("setContentTitle", java.lang.String.class).invoke(objNewInstance4, strOptString);
                        cls6.getMethod("setContentText", java.lang.String.class).invoke(objNewInstance4, str2);
                        cls6.getMethod("setSmallIcon", java.lang.Integer.TYPE).invoke(objNewInstance4, java.lang.Integer.valueOf(com.tamer.qq.hooks.HookUtil.NOTIF_ICON));
                        cls6.getMethod("setOngoing", java.lang.Boolean.TYPE).invoke(objNewInstance4, false);
                        cls6.getMethod("setAutoCancel", java.lang.Boolean.TYPE).invoke(objNewInstance4, true);
                        if (objInvoke != null) {
                            cls6.getMethod("setContentIntent", objInvoke.getClass()).invoke(objNewInstance4, objInvoke);
                        }
                        objInvoke2 = cls6.getMethod("build", new java.lang.Class[0]).invoke(objNewInstance4, new java.lang.Object[0]);
                    }
                    int i2 = (int) (j % 2147483647L);
                    cls.getMethod("notify", java.lang.Integer.TYPE, cls4).invoke(systemService, java.lang.Integer.valueOf(i2), objInvoke2);
                    com.tamer.qq.hooks.HookUtil.log("PushInject notified id=" + i2 + " title=" + strOptString);
                    return;
                }
                com.tamer.qq.hooks.HookUtil.log("PushInject notify: no NotificationManager");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("PushInject notify: no ctx");
        } catch (java.lang.Throwable th5) {
            com.tamer.qq.hooks.HookUtil.log("PushInject notify ex: " + th5);
        }
    }

    private static void recordToFile(int i, java.lang.String str, long j) {
        try {
            android.content.Context context = sAppCtx;
            if (context != null) {
                java.io.FileWriter fileWriter = new java.io.FileWriter(new java.io.File(context.getApplicationContext() != null ? context.getApplicationContext().getFilesDir() : context.getFilesDir(), "push_inject.txt"), true);
                fileWriter.write("msgId=" + j + " type=" + i + " at " + new java.util.Date() + " pid=" + android.os.Process.myPid() + "\ndata=" + str + "\n\n");
                fileWriter.close();
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("PushInject record ex: " + th);
        }
    }

    private PushInject() {
    }
}
