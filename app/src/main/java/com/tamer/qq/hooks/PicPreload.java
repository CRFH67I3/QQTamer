package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class PicPreload {
    private static final int NEIGHBORS = 8;
    private static final int SEEN_MAX = 1024;
    private static final java.util.Set<java.lang.String> SEEN = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final java.util.concurrent.atomic.AtomicBoolean IN_FLIGHT = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static boolean sRawOriginal = true;

    public static void hook(final java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        sRawOriginal = qQConfig.get(com.tamer.qq.QQConfig.KEY_PIC_RAW_ORIGINAL, true);
        try {
            final java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("adtw", classLoader);
            final java.lang.Class clsFindClass2 = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.data.MessageForPic", classLoader);
            de.robv.android.xposed.XC_MethodHook xC_MethodHook = new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.PicPreload.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object[] objArr;
                    java.lang.Object obj;
                    java.lang.Object objFieldOfTyped;
                    java.lang.Object objFieldOfTyped2;
                    try {
                        if (methodHookParam.thisObject != null && (objArr = methodHookParam.args) != null) {
                            int length = objArr.length;
                            int i = 0;
                            while (true) {
                                if (i < length) {
                                    obj = objArr[i];
                                    if (obj != null && clsFindClass2.isInstance(obj)) {
                                        break;
                                    } else {
                                        i++;
                                    }
                                } else {
                                    obj = null;
                                    break;
                                }
                            }
                            if (obj != null && (objFieldOfTyped = com.tamer.qq.hooks.PicPreload.fieldOfTyped(methodHookParam.thisObject, null, "BaseAdapter")) != null && (objFieldOfTyped2 = com.tamer.qq.hooks.PicPreload.fieldOfTyped(methodHookParam.thisObject, null, "android.content.Context")) != null) {
                                com.tamer.qq.hooks.PicPreload.schedule(classLoader, clsFindClass, clsFindClass2, objFieldOfTyped, objFieldOfTyped2, obj);
                            }
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            };
            de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "a", xC_MethodHook);
            de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "b", xC_MethodHook);
            com.tamer.qq.hooks.HookUtil.log("PicPreload init: neighbors=8 raw=" + sRawOriginal);
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("PicPreload init failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void schedule(final java.lang.ClassLoader classLoader, final java.lang.Class<?> cls, final java.lang.Class<?> cls2, final java.lang.Object obj, final java.lang.Object obj2, final java.lang.Object obj3) {
        if (IN_FLIGHT.compareAndSet(false, true)) {
            new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.PicPreload.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        com.tamer.qq.hooks.PicPreload.runBatch(classLoader, cls, cls2, obj, obj2, obj3);
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("picpreload batch ex: " + th);
                    } finally {
                        com.tamer.qq.hooks.PicPreload.IN_FLIGHT.set(false);
                    }
                }
            }, "QQTamerPicPreload").start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:77:0x016e  */
    public static void runBatch(java.lang.ClassLoader classLoader, java.lang.Class<?> cls, java.lang.Class<?> cls2, java.lang.Object obj, java.lang.Object obj2, java.lang.Object obj3) {
        int i;
        int i2;
        java.util.List list = null;
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && list == null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Method method : superclass.getDeclaredMethods()) {
                if (method.getName().equals("a") && method.getParameterTypes().length == 0 && method.getReturnType().getName().endsWith("List")) {
                    method.setAccessible(true);
                    try {
                        java.lang.Object objInvoke = method.invoke(obj, new java.lang.Object[0]);
                        list = objInvoke instanceof java.util.List ? (java.util.List) objInvoke : list;
                        break;
                    } catch (java.lang.Throwable th) {
                        break;
                    }
                }
            }
        }
        if (list != null && !list.isEmpty()) {
            int i3 = 0;
            while (true) {
                if (i3 >= list.size()) {
                    i = -1;
                    break;
                } else {
                    if (list.get(i3) == obj3) {
                        i = i3;
                        break;
                    }
                    i3++;
                }
            }
            if (i >= 0) {
                int iMax = java.lang.Math.max(0, i - 8);
                int iMin = java.lang.Math.min(list.size() - 1, i + NEIGHBORS);
                java.lang.reflect.Method methodPrefetchFactory = prefetchFactory(classLoader, cls, cls2);
                if (methodPrefetchFactory == null) {
                    com.tamer.qq.hooks.HookUtil.log("picpreload: adtw.a(Context,MessageForPic) not found");
                    return;
                }
                int i4 = 0;
                for (int i5 = iMax; i5 <= iMin; i5++) {
                    java.lang.Object obj4 = list.get(i5);
                    if (obj4 != null && cls2.isInstance(obj4)) {
                        java.lang.Long lLongField = longField(obj4, "uniseq");
                        java.lang.String str = (java.lang.String) fieldOfTyped(obj4, "frienduin", "java.lang.String");
                        java.lang.StringBuilder sb = new java.lang.StringBuilder();
                        if (str == null) {
                            str = "?";
                        }
                        java.lang.String string = sb.append(str).append(":").append(lLongField == null ? i5 : lLongField.longValue()).toString();
                        if (SEEN.size() > SEEN_MAX) {
                            SEEN.clear();
                        }
                        if (SEEN.add(string)) {
                            try {
                                com.tamer.qq.hooks.ThumbScale.setUseRawForPrefetch(com.tamer.qq.hooks.ThumbScale.decideUseRaw(obj4, sRawOriginal));
                                try {
                                    java.lang.Object objInvoke2 = methodPrefetchFactory.invoke(null, obj2, obj4);
                                    com.tamer.qq.hooks.ThumbScale.clearUseRawForPrefetch();
                                    if (objInvoke2 != null) {
                                        java.lang.Object objCallMethod = null;
                                        try {
                                            objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(objInvoke2, "isDownloadStarted", new java.lang.Object[0]);
                                        } catch (java.lang.Throwable th2) {
                                        }
                                        if (java.lang.Boolean.TRUE.equals(objCallMethod)) {
                                            i2 = i4;
                                        } else {
                                            de.robv.android.xposed.XposedHelpers.callMethod(objInvoke2, "startDownload", new java.lang.Object[0]);
                                            i2 = i4 + 1;
                                        }
                                    } else {
                                        i2 = i4;
                                    }
                                    i4 = i2;
                                } catch (java.lang.Throwable th3) {
                                    com.tamer.qq.hooks.ThumbScale.clearUseRawForPrefetch();
                                    throw th3;
                                }
                            } catch (java.lang.Throwable th4) {
                                com.tamer.qq.hooks.HookUtil.log("picpreload factory ex: " + th4);
                            }
                        } else {
                            continue;
                        }
                    }
                }
                if (i4 > 0) {
                    com.tamer.qq.hooks.HookUtil.log("picpreload: kicked " + i4 + " pics around idx=" + i);
                }
            }
        }
    }

    private static java.lang.reflect.Method prefetchFactory(java.lang.ClassLoader classLoader, java.lang.Class<?> cls, java.lang.Class<?> cls2) {
        try {
            java.lang.Class<?> clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("android.content.Context", classLoader);
            for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(method.getModifiers()) && method.getName().equals("a")) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 2 && parameterTypes[0] == clsFindClass && parameterTypes[1] == cls2) {
                        method.setAccessible(true);
                        return method;
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("picpreload factory resolve ex: " + th);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object fieldOfTyped(java.lang.Object obj, java.lang.String str, java.lang.String str2) {
        if (obj == null) {
            return null;
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if ((str == null || field.getName().equals(str)) && (str2 == null || field.getType().getName().contains(str2))) {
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

    private PicPreload() {
    }
}
