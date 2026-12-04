package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class ForwardRetryFix {
    private static final int MAX_RETRY = 3;
    private static final java.lang.String MSF_SERVICE = "com.tencent.mobileqq.msf.service.MsfService";
    private static final java.util.Map<java.lang.Object, int[]> RETRIES = java.util.Collections.synchronizedMap(new java.util.WeakHashMap());
    private static final long WATCHDOG_MS = 60000;

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        com.tamer.qq.hooks.HookUtil.log("ForwardRetryFix init (one-pass chain)");
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass("aepn", classLoader), "a", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ForwardRetryFix.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object obj;
                    int length;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 1 && (obj = objArr[0]) != null && obj.getClass().getName().equals("aukb")) {
                            int iIntValue = -999;
                            int i = -1;
                            java.lang.reflect.Field[] declaredFields = obj.getClass().getDeclaredFields();
                            int length2 = declaredFields.length;
                            int i2 = 0;
                            while (i2 < length2) {
                                java.lang.reflect.Field field = declaredFields[i2];
                                if (field.getName().equals("a")) {
                                    field.setAccessible(true);
                                    java.lang.Object obj2 = field.get(obj);
                                    if (obj2 instanceof java.lang.Integer) {
                                        iIntValue = ((java.lang.Integer) obj2).intValue();
                                        length = i;
                                    } else {
                                        length = obj2 instanceof byte[] ? ((byte[]) obj2).length : i;
                                    }
                                } else {
                                    length = i;
                                }
                                i2++;
                                i = length;
                            }
                            com.tamer.qq.hooks.HookUtil.log("mmfetch resp: ret=" + iIntValue + " bodyLen=" + i);
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            });
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("fetch diag init failed: " + th);
        }
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass("ayph", classLoader), "onResp", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ForwardRetryFix.2
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    int iIntValue;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 1 && objArr[0] != null) {
                            long jLongValue = Long.MIN_VALUE;
                            int i = Integer.MIN_VALUE;
                            java.lang.reflect.Field[] declaredFields = objArr[0].getClass().getDeclaredFields();
                            int length = declaredFields.length;
                            int i2 = 0;
                            while (i2 < length) {
                                java.lang.reflect.Field field = declaredFields[i2];
                                field.setAccessible(true);
                                try {
                                    java.lang.Object obj = field.get(objArr[0]);
                                    if (field.getName().equals("a") && (obj instanceof java.lang.Long)) {
                                        jLongValue = ((java.lang.Long) obj).longValue();
                                        iIntValue = i;
                                    } else {
                                        iIntValue = (field.getName().equals("b") && (obj instanceof java.lang.Integer)) ? ((java.lang.Integer) obj).intValue() : i;
                                    }
                                } catch (java.lang.Throwable th2) {
                                    iIntValue = i;
                                }
                                i2++;
                                i = iIntValue;
                            }
                            com.tamer.qq.hooks.HookUtil.log("fw legB onResp: httpRet=" + jLongValue + " code=" + i);
                        }
                    } catch (java.lang.Throwable th3) {
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("fwdchain hook ok: legB-diag");
        } catch (java.lang.Throwable th2) {
            com.tamer.qq.hooks.HookUtil.log("fwdchain legB diag init failed: " + th2);
        }
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass("aepf", classLoader), "handleMessage", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ForwardRetryFix.3
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object objFieldOfTyped;
                    java.lang.Object objActivityOf;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 1 && objArr[0] != null) {
                            java.lang.Object obj = objArr[0];
                            if (obj.getClass().getName().equals("android.os.Message")) {
                                java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, "what");
                                if ((objectField instanceof java.lang.Integer) && ((java.lang.Integer) objectField).intValue() == 0) {
                                    java.lang.Object objectField2 = de.robv.android.xposed.XposedHelpers.getObjectField(obj, "obj");
                                    if ((objectField2 instanceof java.util.List) && ((java.util.List) objectField2).isEmpty() && (objFieldOfTyped = com.tamer.qq.hooks.ForwardRetryFix.fieldOfTyped(methodHookParam.thisObject, "a", "aepe")) != null && (objActivityOf = com.tamer.qq.hooks.ForwardRetryFix.activityOf(objFieldOfTyped)) != null) {
                                        com.tamer.qq.hooks.ForwardRetryFix.kickMsf(objActivityOf);
                                        com.tamer.qq.hooks.HookUtil.log("fwdchain: cache empty, pre-request msf kick done");
                                    }
                                }
                            }
                        }
                    } catch (java.lang.Throwable th3) {
                        com.tamer.qq.hooks.HookUtil.log("fwdchain prekick ex: " + th3);
                    }
                }
            });
        } catch (java.lang.Throwable th3) {
            com.tamer.qq.hooks.HookUtil.log("fwdchain prekick init failed: " + th3);
        }
        tryFailRunnable(classLoader, "com.tencent.mobileqq.activity.aio.rebuild.MultiForwardChatPie$7", "bo-watchdog");
        tryFailRunnable(classLoader, "com.tencent.mobileqq.activity.aio.rebuild.MultiForwardChatPie$MultiMsgDownloadCallback$2", "cb-fail");
        tryOkRunnable(classLoader, "com.tencent.mobileqq.activity.aio.rebuild.MultiForwardChatPie$MultiMsgDownloadCallback$1");
        tryOkRunnable(classLoader, "com.tencent.mobileqq.activity.aio.rebuild.MultiForwardChatPie$6");
    }

    private static void tryFailRunnable(java.lang.ClassLoader classLoader, java.lang.String str, final java.lang.String str2) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(str, classLoader), "run", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ForwardRetryFix.4
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object objActivityOf;
                    int iRetryCount;
                    try {
                        java.lang.Object objPieOf = com.tamer.qq.hooks.ForwardRetryFix.pieOf(methodHookParam.thisObject, str2);
                        if (objPieOf != null && (objActivityOf = com.tamer.qq.hooks.ForwardRetryFix.activityOf(objPieOf)) != null) {
                            java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.ForwardRetryFix.fieldOfTyped(objPieOf, "b", "java.util.List");
                            if ((!(objFieldOfTyped instanceof java.util.List) || ((java.util.List) objFieldOfTyped).isEmpty()) && (iRetryCount = com.tamer.qq.hooks.ForwardRetryFix.retryCount(objActivityOf)) < 3) {
                                com.tamer.qq.hooks.ForwardRetryFix.kickMsf(objActivityOf);
                                if (com.tamer.qq.hooks.ForwardRetryFix.reissue(objPieOf, str2)) {
                                    com.tamer.qq.hooks.ForwardRetryFix.setRetry(objActivityOf, iRetryCount + 1);
                                    com.tamer.qq.hooks.ForwardRetryFix.rearmWatchdog(objPieOf);
                                    methodHookParam.setResult((java.lang.Object) null);
                                    com.tamer.qq.hooks.HookUtil.log("forward load fail(" + str2 + ") -> reissue #" + (iRetryCount + 1) + " (no recreate)");
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("forward reissue ex(" + str2 + "): " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("fwdchain hook ok: " + str2);
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("fwdchain init failed(" + str2 + "): " + th);
        }
    }

    private static void tryOkRunnable(java.lang.ClassLoader classLoader, java.lang.String str) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(str, classLoader), "run", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ForwardRetryFix.5
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object objActivityOf;
                    try {
                        java.lang.Object objPieOf = com.tamer.qq.hooks.ForwardRetryFix.pieOf(methodHookParam.thisObject, "ok");
                        if (objPieOf != null && (objActivityOf = com.tamer.qq.hooks.ForwardRetryFix.activityOf(objPieOf)) != null) {
                            com.tamer.qq.hooks.ForwardRetryFix.clearRetry(objActivityOf);
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            });
        } catch (java.lang.Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object pieOf(java.lang.Object obj, java.lang.String str) {
        if (!"cb-fail".equals(str)) {
            java.lang.Object objFieldOfTyped = fieldOfTyped(obj, "this$0", "aepe");
            return objFieldOfTyped == null ? fieldOfTyped(obj, "a", "aepe") : objFieldOfTyped;
        }
        java.lang.Object objFieldOfTyped2 = fieldOfTyped(obj, "this$0", "aepn");
        if (objFieldOfTyped2 == null) {
            objFieldOfTyped2 = fieldOfTyped(obj, "a", "aepn");
        }
        if (objFieldOfTyped2 == null) {
            return null;
        }
        return weakRefField(objFieldOfTyped2, "a", "aepe");
    }

    private static java.lang.Object weakRefField(java.lang.Object obj, java.lang.String str, java.lang.String str2) {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getName().equals(str) && field.getType().getName().contains("WeakReference")) {
                    field.setAccessible(true);
                    try {
                        java.lang.Object obj2 = field.get(obj);
                        if (!(obj2 instanceof java.lang.ref.WeakReference)) {
                            return null;
                        }
                        java.lang.Object obj3 = ((java.lang.ref.WeakReference) obj2).get();
                        if (obj3 == null || !obj3.getClass().getName().contains(str2)) {
                            return null;
                        }
                        return obj3;
                    } catch (java.lang.Throwable th) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean reissue(java.lang.Object obj, java.lang.String str) {
        java.lang.Object objInvoke;
        java.lang.reflect.Method method;
        try {
            java.lang.Object objFieldOfTyped = fieldOfTyped(obj, "a", "QQAppInterface");
            java.lang.Object objFieldOfTyped2 = fieldOfTyped(obj, "a", "SessionInfo");
            if (objFieldOfTyped == null || objFieldOfTyped2 == null) {
                com.tamer.qq.hooks.HookUtil.log("reissue(" + str + "): app/session field missing");
                return false;
            }
            java.lang.Object objFieldOfTyped3 = fieldOfTyped(obj, "g", "java.lang.String");
            java.lang.Long lLongField = longField(obj, "g");
            java.lang.Integer numIntField = intField(obj, "r");
            if (objFieldOfTyped3 == null || lLongField == null || numIntField == null) {
                com.tamer.qq.hooks.HookUtil.log("reissue(" + str + "): resId/uniseq/cbType missing");
                return false;
            }
            java.lang.String str2 = (java.lang.String) de.robv.android.xposed.XposedHelpers.callMethod(objFieldOfTyped, "getCurrentAccountUin", new java.lang.Object[0]);
            java.lang.String str3 = (java.lang.String) fieldOfTyped(objFieldOfTyped2, "a", "java.lang.String");
            java.lang.Integer numIntField2 = intField(objFieldOfTyped2, "a");
            if (str2 == null || str3 == null || numIntField2 == null) {
                com.tamer.qq.hooks.HookUtil.log("reissue(" + str + "): selfUin/peerUin/uinType missing");
                return false;
            }
            java.lang.Object objCallbackFactory = callbackFactory(obj, numIntField.intValue());
            if (objCallbackFactory == null) {
                com.tamer.qq.hooks.HookUtil.log("reissue(" + str + "): callback factory a(int) missing");
                return false;
            }
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("asrf", obj.getClass().getClassLoader());
            java.lang.reflect.Method[] declaredMethods = clsFindClass.getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    objInvoke = null;
                    break;
                }
                java.lang.reflect.Method method2 = declaredMethods[i];
                if (!method2.getName().equals("a") || !java.lang.reflect.Modifier.isStatic(method2.getModifiers()) || method2.getParameterTypes().length != 0 || !method2.getReturnType().getName().equals("asrf")) {
                    i++;
                } else {
                    method2.setAccessible(true);
                    objInvoke = method2.invoke(null, new java.lang.Object[0]);
                    break;
                }
            }
            if (objInvoke == null) {
                com.tamer.qq.hooks.HookUtil.log("reissue(" + str + "): asrf singleton accessor not found");
                return false;
            }
            java.lang.reflect.Method[] declaredMethods2 = clsFindClass.getDeclaredMethods();
            int length2 = declaredMethods2.length;
            int i2 = 0;
            while (true) {
                if (i2 >= length2) {
                    method = null;
                    break;
                }
                method = declaredMethods2[i2];
                if (method.getName().equals("a")) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 9 && "auka".equals(parameterTypes[8].getName())) {
                        break;
                    }
                }
                i2++;
            }
            if (method == null) {
                com.tamer.qq.hooks.HookUtil.log("reissue(" + str + "): asrf 9-arg a() not found");
                return false;
            }
            method.setAccessible(true);
            method.invoke(objInvoke, objFieldOfTyped, objFieldOfTyped3, str2, str3, str3, java.lang.Integer.valueOf(numIntField2.intValue()), java.lang.Long.valueOf(lLongField.longValue()), 1035, objCallbackFactory);
            return true;
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("reissue(" + str + ") ex: " + th);
            return false;
        }
    }

    private static java.lang.Object callbackFactory(java.lang.Object obj, int i) {
        try {
            for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                for (java.lang.reflect.Method method : superclass.getDeclaredMethods()) {
                    if (method.getName().equals("a")) {
                        java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                        if (parameterTypes.length == 1 && parameterTypes[0] == java.lang.Integer.TYPE && "auka".equals(method.getReturnType().getName())) {
                            method.setAccessible(true);
                            return method.invoke(obj, java.lang.Integer.valueOf(i));
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("callbackFactory ex: " + th);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void rearmWatchdog(final java.lang.Object obj) {
        try {
            java.lang.Object objFieldOfTyped = fieldOfTyped(obj, "b", "ListView");
            java.lang.Object objFieldOfTyped2 = fieldOfTyped(obj, "b", "java.lang.Runnable");
            if (objFieldOfTyped != null && objFieldOfTyped2 != null) {
                de.robv.android.xposed.XposedHelpers.callMethod(objFieldOfTyped, "removeCallbacks", new java.lang.Object[]{objFieldOfTyped2});
            }
            java.lang.Runnable runnable = new java.lang.Runnable() { // from class: com.tamer.qq.hooks.ForwardRetryFix.6
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        de.robv.android.xposed.XposedHelpers.callMethod(obj, "bo", new java.lang.Object[0]);
                    } catch (java.lang.Throwable th) {
                    }
                }
            };
            if (objFieldOfTyped != null && com.tamer.qq.hooks.HookUtil.setFieldOfTyped(obj, "b", "java.lang.Runnable", runnable)) {
                de.robv.android.xposed.XposedHelpers.callMethod(objFieldOfTyped, "postDelayed", new java.lang.Object[]{runnable, java.lang.Long.valueOf(WATCHDOG_MS)});
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("rearmWatchdog ex: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void kickMsf(java.lang.Object obj) {
        try {
            android.content.Intent intent = new android.content.Intent();
            intent.setClassName(com.tamer.qq.QQConfig.TARGET_PKG, MSF_SERVICE);
            ((android.content.Context) obj).startService(intent);
            com.tamer.qq.hooks.HookUtil.log("forward: msf kicked (pre-request)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("forward msf kick ex: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object activityOf(java.lang.Object obj) {
        java.lang.Object obj2;
        try {
            for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                    if (field.getName().equals("a")) {
                        java.lang.String name = field.getType().getName();
                        if (name.contains("WeakReference")) {
                            field.setAccessible(true);
                            java.lang.Object obj3 = field.get(obj);
                            obj2 = obj3 instanceof java.lang.ref.WeakReference ? ((java.lang.ref.WeakReference) obj3).get() : null;
                        } else if (name.contains("Activity")) {
                            field.setAccessible(true);
                            obj2 = field.get(obj);
                        } else {
                            continue;
                        }
                        if (obj2 instanceof android.app.Activity) {
                            return obj2;
                        }
                    }
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object fieldOfTyped(java.lang.Object obj, java.lang.String str, java.lang.String str2) {
        if (obj == null) {
            return null;
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getName().equals(str) && (str2 == null || field.getType().getName().contains(str2))) {
                    field.setAccessible(true);
                    try {
                        return field.get(obj);
                    } catch (java.lang.Throwable th) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private static java.lang.Long longField(java.lang.Object obj, java.lang.String str) {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getName().equals(str) && field.getType() == java.lang.Long.TYPE) {
                    field.setAccessible(true);
                    try {
                        return java.lang.Long.valueOf(field.getLong(obj));
                    } catch (java.lang.Throwable th) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private static java.lang.Integer intField(java.lang.Object obj, java.lang.String str) {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getName().equals(str) && field.getType() == java.lang.Integer.TYPE) {
                    field.setAccessible(true);
                    try {
                        return java.lang.Integer.valueOf(field.getInt(obj));
                    } catch (java.lang.Throwable th) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int retryCount(java.lang.Object obj) {
        int[] iArr = RETRIES.get(obj);
        if (iArr == null) {
            return 0;
        }
        return iArr[0];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setRetry(java.lang.Object obj, int i) {
        int[] iArr = RETRIES.get(obj);
        if (iArr == null) {
            iArr = new int[1];
            RETRIES.put(obj, iArr);
        }
        iArr[0] = i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void clearRetry(java.lang.Object obj) {
        RETRIES.remove(obj);
    }

    private ForwardRetryFix() {
    }
}
