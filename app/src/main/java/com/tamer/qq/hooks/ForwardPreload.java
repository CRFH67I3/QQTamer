package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class ForwardPreload {
    private static final java.util.Set<java.lang.Long> SEEN = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final int SEEN_MAX = 512;

    public static void hook(final java.lang.ClassLoader classLoader) {
        com.tamer.qq.hooks.HookUtil.log("ForwardPreload init");
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.activity.aio.item.StructingMsgItemBuilder", classLoader);
            de.robv.android.xposed.XC_MethodHook xC_MethodHook = new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ForwardPreload.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object obj;
                    java.lang.Object objFieldOfTyped;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 1) {
                            int length = objArr.length;
                            int i = 0;
                            while (true) {
                                if (i >= length) {
                                    obj = null;
                                    break;
                                }
                                obj = objArr[i];
                                if (obj != null && obj.getClass().getName().endsWith("MessageForStructing")) {
                                    break;
                                } else {
                                    i++;
                                }
                            }
                            if (obj != null && (objFieldOfTyped = com.tamer.qq.hooks.ForwardPreload.fieldOfTyped(methodHookParam.thisObject, "a", "QQAppInterface")) != null) {
                                com.tamer.qq.hooks.ForwardPreload.preloadAsync(classLoader, objFieldOfTyped, obj);
                            }
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            };
            de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "a", xC_MethodHook);
            de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "b", xC_MethodHook);
            com.tamer.qq.hooks.HookUtil.log("ForwardPreload hook ok (a/b bind)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ForwardPreload init failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void preloadAsync(final java.lang.ClassLoader classLoader, final java.lang.Object obj, java.lang.Object obj2) {
        final java.lang.Long lLongField;
        java.lang.Object objFieldOfTyped;
        final java.lang.String str;
        try {
            if (java.lang.Boolean.TRUE.equals(fieldOfTyped(obj2, "isMultiMsg", "boolean")) && (lLongField = longField(obj2, "uniseq")) != null && lLongField.longValue() != 0) {
                if (SEEN.size() > SEEN_MAX) {
                    SEEN.clear();
                }
                if (SEEN.add(lLongField) && (objFieldOfTyped = fieldOfTyped(obj2, "structingMsg", null)) != null && objFieldOfTyped.getClass().getName().contains("StructMsgForGeneralShare")) {
                    java.lang.Object objFieldOfTyped2 = fieldOfTyped(objFieldOfTyped, "mMsgServiceID", "int");
                    if ((objFieldOfTyped2 instanceof java.lang.Integer) && ((java.lang.Integer) objFieldOfTyped2).intValue() == 35 && (str = (java.lang.String) fieldOfTyped(objFieldOfTyped, "mResid", "java.lang.String")) != null && str.length() != 0) {
                        final java.lang.String str2 = (java.lang.String) fieldOfTyped(obj2, "frienduin", "java.lang.String");
                        final java.lang.Integer numIntField = intField(obj2, "istroop");
                        if (str2 != null && numIntField != null) {
                            java.lang.Thread thread = new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.ForwardPreload.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        com.tamer.qq.hooks.ForwardPreload.doPreload(classLoader, obj, str, str2, numIntField.intValue(), lLongField.longValue());
                                    } catch (java.lang.Throwable th) {
                                        com.tamer.qq.hooks.HookUtil.log("preload ex: " + th);
                                    }
                                }
                            }, "QQTamerFwdPreload");
                            thread.setDaemon(true);
                            thread.start();
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void doPreload(java.lang.ClassLoader classLoader, java.lang.Object obj, java.lang.String str, java.lang.String str2, int i, long j) {
        if (!isEmptyExpanded(classLoader, obj, j)) {
            com.tamer.qq.hooks.HookUtil.log("preload: uniseq=" + j + " already expanded, skip");
            return;
        }
        java.lang.Object objMakeCallback = makeCallback(classLoader, obj, str2, i, j);
        if (objMakeCallback != null) {
            java.lang.Object objAsrfSingleton = asrfSingleton(classLoader);
            java.lang.reflect.Method methodAsrfDownloadMethod = asrfDownloadMethod(classLoader);
            if (objAsrfSingleton == null || methodAsrfDownloadMethod == null) {
                com.tamer.qq.hooks.HookUtil.log("preload: asrf/9-arg not found");
                return;
            }
            try {
                methodAsrfDownloadMethod.invoke(objAsrfSingleton, obj, str, (java.lang.String) de.robv.android.xposed.XposedHelpers.callMethod(obj, "getCurrentAccountUin", new java.lang.Object[0]), str2, str2, java.lang.Integer.valueOf(i), java.lang.Long.valueOf(j), 1035, objMakeCallback);
                com.tamer.qq.hooks.HookUtil.log("preload: request issued uniseq=" + j + " resId=" + str);
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("preload request ex: " + th);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isEmptyExpanded(java.lang.ClassLoader classLoader, java.lang.Object obj, long j) {
        try {
            java.lang.Object objAsrfSingleton = asrfSingleton(classLoader);
            for (java.lang.Class<?> superclass = objAsrfSingleton.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                for (java.lang.reflect.Method method : superclass.getDeclaredMethods()) {
                    if (method.getName().equals("a")) {
                        java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                        if (parameterTypes.length == 2 && parameterTypes[0].getName().contains("QQAppInterface") && parameterTypes[1] == java.lang.Long.TYPE && method.getReturnType().getName().endsWith("List")) {
                            method.setAccessible(true);
                            java.lang.Object objInvoke = method.invoke(objAsrfSingleton, obj, java.lang.Long.valueOf(j));
                            return !(objInvoke instanceof java.util.List) || ((java.util.List) objInvoke).isEmpty();
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("preload cacheCheck ex: " + th);
        }
        return true;
    }

    private static java.lang.Object makeCallback(final java.lang.ClassLoader classLoader, final java.lang.Object obj, final java.lang.String str, final int i, final long j) {
        try {
            return java.lang.reflect.Proxy.newProxyInstance(classLoader, new java.lang.Class[]{de.robv.android.xposed.XposedHelpers.findClass("auka", classLoader)}, new java.lang.reflect.InvocationHandler() { // from class: com.tamer.qq.hooks.ForwardPreload.3
                @Override // java.lang.reflect.InvocationHandler
                public java.lang.Object invoke(java.lang.Object obj2, java.lang.reflect.Method method, java.lang.Object[] objArr) {
                    byte[] bArr;
                    int length;
                    if (objArr != null) {
                        try {
                            if (objArr.length == 1 && objArr[0] != null) {
                                java.lang.Object obj3 = objArr[0];
                                if (obj3.getClass().getName().equals("aukb")) {
                                    int iIntValue = -999;
                                    int i2 = -1;
                                    java.lang.reflect.Field[] declaredFields = obj3.getClass().getDeclaredFields();
                                    int length2 = declaredFields.length;
                                    int i3 = 0;
                                    while (i3 < length2) {
                                        java.lang.reflect.Field field = declaredFields[i3];
                                        if (field.getName().equals("a")) {
                                            field.setAccessible(true);
                                            java.lang.Object obj4 = field.get(obj3);
                                            if (obj4 instanceof java.lang.Integer) {
                                                iIntValue = ((java.lang.Integer) obj4).intValue();
                                                length = i2;
                                            } else {
                                                length = obj4 instanceof byte[] ? ((byte[]) obj4).length : i2;
                                            }
                                        } else {
                                            length = i2;
                                        }
                                        i3++;
                                        i2 = length;
                                    }
                                    com.tamer.qq.hooks.HookUtil.log("preload resp: uniseq=" + j + " ret=" + iIntValue + " bodyLen=" + i2);
                                    if (iIntValue == 0 && i2 > 0) {
                                        java.lang.reflect.Field[] declaredFields2 = obj3.getClass().getDeclaredFields();
                                        int length3 = declaredFields2.length;
                                        int i4 = 0;
                                        while (true) {
                                            if (i4 >= length3) {
                                                bArr = null;
                                                break;
                                            }
                                            java.lang.reflect.Field field2 = declaredFields2[i4];
                                            if (field2.getName().equals("a")) {
                                                field2.setAccessible(true);
                                                java.lang.Object obj5 = field2.get(obj3);
                                                if (obj5 instanceof byte[]) {
                                                    bArr = (byte[]) obj5;
                                                    break;
                                                }
                                            }
                                            i4++;
                                        }
                                        if (bArr != null) {
                                            if (!com.tamer.qq.hooks.ForwardPreload.isEmptyExpanded(classLoader, obj, j)) {
                                                com.tamer.qq.hooks.HookUtil.log("preload: uniseq=" + j + " expanded elsewhere, skip store");
                                            } else {
                                                com.tamer.qq.hooks.HookUtil.log("preload: uniseq=" + j + " stored=" + com.tamer.qq.hooks.ForwardPreload.unpackAndStore(classLoader, obj, bArr, str, i, j));
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (java.lang.Throwable th) {
                            com.tamer.qq.hooks.HookUtil.log("preload cb ex: " + th);
                        }
                    }
                    return null;
                }
            });
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("preload callback init ex: " + th);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int unpackAndStore(java.lang.ClassLoader classLoader, java.lang.Object obj, byte[] bArr, java.lang.String str, int i, long j) {
        java.lang.Object objInvoke;
        try {
            java.lang.Object objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(obj, "getManager", new java.lang.Object[]{20});
            if (objCallMethod == null) {
                com.tamer.qq.hooks.HookUtil.log("preload: facade null");
                return -1;
            }
            java.lang.Class<?> superclass = objCallMethod.getClass();
            java.lang.Object obj2 = null;
            while (superclass != null && obj2 == null) {
                java.lang.reflect.Method[] declaredMethods = superclass.getDeclaredMethods();
                int length = declaredMethods.length;
                int i2 = 0;
                while (true) {
                    if (i2 >= length) {
                        objInvoke = obj2;
                        break;
                    }
                    java.lang.reflect.Method method = declaredMethods[i2];
                    if (method.getName().equals("a")) {
                        java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                        if (parameterTypes.length == 3 && parameterTypes[0] == java.lang.String.class && parameterTypes[1] == java.lang.Integer.TYPE && parameterTypes[2] == java.lang.Long.TYPE && method.getReturnType().getName().endsWith("MessageForStructing")) {
                            method.setAccessible(true);
                            objInvoke = method.invoke(objCallMethod, str, java.lang.Integer.valueOf(i), java.lang.Long.valueOf(j));
                            break;
                        }
                    }
                    i2++;
                }
                superclass = superclass.getSuperclass();
                obj2 = objInvoke;
            }
            if (obj2 == null) {
                com.tamer.qq.hooks.HookUtil.log("preload: src struct missing uniseq=" + j + " (skip store)");
                return -1;
            }
            java.lang.Object objCallMethod2 = de.robv.android.xposed.XposedHelpers.callMethod(obj, "getManager", new java.lang.Object[]{18});
            if (objCallMethod2 == null) {
                com.tamer.qq.hooks.HookUtil.log("preload: proxyMgr null");
                return -1;
            }
            java.lang.Object objFieldOfTyped = fieldOfTyped(objCallMethod2, "a", "aknz");
            java.lang.Object objFieldOfTyped2 = objFieldOfTyped == null ? fieldOfTyped(objCallMethod2, null, "aknz") : objFieldOfTyped;
            if (objFieldOfTyped2 == null) {
                com.tamer.qq.hooks.HookUtil.log("preload: aknz not found");
                return -1;
            }
            for (java.lang.Class<?> superclass2 = objFieldOfTyped2.getClass(); superclass2 != null; superclass2 = superclass2.getSuperclass()) {
                for (java.lang.reflect.Method method2 : superclass2.getDeclaredMethods()) {
                    if (method2.getName().equals("a")) {
                        java.lang.Class<?>[] parameterTypes2 = method2.getParameterTypes();
                        if (parameterTypes2.length == 4 && parameterTypes2[0] == byte[].class && java.util.HashMap.class.isAssignableFrom(parameterTypes2[1])) {
                            method2.setAccessible(true);
                            java.lang.Object objInvoke2 = method2.invoke(objFieldOfTyped2, bArr, new java.util.HashMap(), obj2, null);
                            if (objInvoke2 instanceof java.util.List) {
                                return ((java.util.List) objInvoke2).size();
                            }
                            return -1;
                        }
                    }
                }
            }
            com.tamer.qq.hooks.HookUtil.log("preload: aknz 4-arg a() not found");
            return -1;
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("preload unpack ex: " + th);
            return -1;
        }
    }

    private static java.lang.Object asrfSingleton(java.lang.ClassLoader classLoader) {
        try {
            for (java.lang.reflect.Method method : de.robv.android.xposed.XposedHelpers.findClass("asrf", classLoader).getDeclaredMethods()) {
                if (method.getName().equals("a") && java.lang.reflect.Modifier.isStatic(method.getModifiers()) && method.getParameterTypes().length == 0 && method.getReturnType().getName().equals("asrf")) {
                    method.setAccessible(true);
                    return method.invoke(null, new java.lang.Object[0]);
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("preload asrfSingleton ex: " + th);
            return null;
        }
    }

    private static java.lang.reflect.Method asrfDownloadMethod(java.lang.ClassLoader classLoader) {
        try {
            for (java.lang.reflect.Method method : de.robv.android.xposed.XposedHelpers.findClass("asrf", classLoader).getDeclaredMethods()) {
                if (method.getName().equals("a")) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 9 && "auka".equals(parameterTypes[8].getName())) {
                        method.setAccessible(true);
                        return method;
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("preload asrfDownloadMethod ex: " + th);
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

    private ForwardPreload() {
    }
}
