package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class NestedForwardFix {
    private static final java.util.Map<java.lang.Object, java.lang.Boolean> DONE = java.util.Collections.synchronizedMap(new java.util.WeakHashMap());
    private static final java.util.Map<java.lang.Object, java.lang.Boolean> AEPM_RECREATED = java.util.Collections.synchronizedMap(new java.util.WeakHashMap());

    public static void hook(java.lang.ClassLoader classLoader) {
        com.tamer.qq.hooks.HookUtil.log("NestedForwardFix init");
        hookAepn(classLoader);
        hookAepm(classLoader);
    }

    private static void hookAepn(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass("aepn", classLoader), "a", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.NestedForwardFix.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object obj;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 1 && (obj = objArr[0]) != null && "aukb".equals(obj.getClass().getName()) && com.tamer.qq.hooks.NestedForwardFix.willSucceed(obj)) {
                            java.lang.Object obj2 = methodHookParam.thisObject;
                            java.lang.Long l = (java.lang.Long) com.tamer.qq.hooks.NestedForwardFix.fieldOfTyped(obj2, "a", "long");
                            if (l != null && l.longValue() != 0 && !java.lang.Boolean.TRUE.equals(com.tamer.qq.hooks.NestedForwardFix.DONE.get(obj2))) {
                                com.tamer.qq.hooks.NestedForwardFix.DONE.put(obj2, java.lang.Boolean.TRUE);
                                com.tamer.qq.hooks.NestedForwardFix.setLongField(obj2, "a", 0L);
                                com.tamer.qq.hooks.HookUtil.log("nested(aepn) preempt: uniseq=" + l.longValue() + " -> 0, host fallback synthesizes source from resId");
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("NestedForwardFix(aepn) ex: " + th);
                    }
                }
            });
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("NestedForwardFix hook aepn failed: " + th);
        }
    }

    private static void hookAepm(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass("aepm", classLoader), "a", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.NestedForwardFix.2
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object obj;
                    java.lang.Object objWeakRefGet;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 1 && (obj = objArr[0]) != null && "aukb".equals(obj.getClass().getName()) && com.tamer.qq.hooks.NestedForwardFix.willSucceed(obj)) {
                            java.lang.Object obj2 = methodHookParam.thisObject;
                            if (!java.lang.Boolean.TRUE.equals(com.tamer.qq.hooks.NestedForwardFix.DONE.get(obj2)) && (objWeakRefGet = com.tamer.qq.hooks.NestedForwardFix.weakRefGet(obj2)) != null) {
                                java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.NestedForwardFix.fieldOfTyped(objWeakRefGet, "f2280b", null);
                                if (!(objFieldOfTyped instanceof java.util.Collection) || ((java.util.Collection) objFieldOfTyped).isEmpty()) {
                                    com.tamer.qq.hooks.NestedForwardFix.DONE.put(obj2, java.lang.Boolean.TRUE);
                                    com.tamer.qq.hooks.HookUtil.log("nested(aepm long-text) silent-stuck hit: ret=0 body!=null but no msg bound → 有界 recreate 兜底重拉（等价手动重进）");
                                    com.tamer.qq.hooks.NestedForwardFix.scheduleRecreate(objWeakRefGet);
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("NestedForwardFix(aepm) ex: " + th);
                    }
                }
            });
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("NestedForwardFix hook aepm failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void scheduleRecreate(final java.lang.Object obj) {
        if (!java.lang.Boolean.TRUE.equals(AEPM_RECREATED.get(obj))) {
            AEPM_RECREATED.put(obj, java.lang.Boolean.TRUE);
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.NestedForwardFix.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        java.lang.Object objActivityOf = com.tamer.qq.hooks.NestedForwardFix.activityOf(obj);
                        if (objActivityOf != null) {
                            android.content.Intent intent = new android.content.Intent();
                            intent.setClassName(com.tamer.qq.QQConfig.TARGET_PKG, "com.tencent.mobileqq.msf.service.MsfService");
                            ((android.content.Context) objActivityOf).startService(intent);
                            objActivityOf.getClass().getMethod("recreate", new java.lang.Class[0]).invoke(objActivityOf, new java.lang.Object[0]);
                            com.tamer.qq.hooks.HookUtil.log("nested(aepm) recreate issued (msf kicked)");
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("nested(aepm) recreate ex: " + th);
                    }
                }
            }, 1200L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object activityOf(java.lang.Object obj) {
        java.lang.Object objFieldOfType = fieldOfType(obj, "FragmentActivity");
        if (objFieldOfType == null) {
            objFieldOfType = fieldOfType(obj, "Activity");
        }
        return objFieldOfType instanceof java.lang.ref.WeakReference ? ((java.lang.ref.WeakReference) objFieldOfType).get() : objFieldOfType;
    }

    private static java.lang.Object fieldOfType(java.lang.Object obj, java.lang.String str) {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getType().getName().contains(str)) {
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

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean willSucceed(java.lang.Object obj) {
        byte[] bArr = null;
        java.lang.Integer num = null;
        for (java.lang.reflect.Field field : obj.getClass().getDeclaredFields()) {
            if (field.getName().equals("a")) {
                field.setAccessible(true);
                try {
                    java.lang.Object obj2 = field.get(obj);
                    if (obj2 instanceof java.lang.Integer) {
                        num = (java.lang.Integer) obj2;
                    } else if (obj2 instanceof byte[]) {
                        bArr = (byte[]) obj2;
                    }
                } catch (java.lang.Throwable th) {
                }
            }
        }
        return (num == null || num.intValue() != 0 || bArr == null) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object weakRefGet(java.lang.Object obj) {
        java.lang.Object objFieldOfTyped = fieldOfTyped(obj, "a", "WeakReference");
        if (objFieldOfTyped instanceof java.lang.ref.WeakReference) {
            return ((java.lang.ref.WeakReference) objFieldOfTyped).get();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object fieldOfTyped(java.lang.Object obj, java.lang.String str, java.lang.String str2) {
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

    /* JADX INFO: Access modifiers changed from: private */
    public static void setLongField(java.lang.Object obj, java.lang.String str, long j) {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getName().equals(str) && field.getType() == java.lang.Long.TYPE) {
                    field.setAccessible(true);
                    try {
                        field.setLong(obj, j);
                        return;
                    } catch (java.lang.Throwable th) {
                        return;
                    }
                }
            }
        }
    }

    private NestedForwardFix() {
    }
}
