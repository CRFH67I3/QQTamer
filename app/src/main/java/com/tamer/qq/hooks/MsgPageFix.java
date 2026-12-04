package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class MsgPageFix {
    private static final int CACHE_FLOOR = 40;
    private static final int LEGACY_TRIM = 15;
    private static final int SQL_PAGE = 120;
    private static final int TRIM_PAGE = 40;
    private static java.lang.Class<?> sAzkh;
    private static final java.util.concurrent.atomic.AtomicInteger HIT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger SQL_HIT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger FALLBACK_HIT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger OPEN_CNT = new java.util.concurrent.atomic.AtomicInteger();

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        if (qQConfig != null && !qQConfig.get(com.tamer.qq.QQConfig.KEY_MSG_PAGE_FIX, false)) {
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix: off (conf msg_page_fix=0, native page widths)");
            return;
        }
        hookTroopSql(classLoader);
        hookTrim(classLoader);
        tuneCacheFloor(classLoader);
        hookFallbackLoads(classLoader);
        hookOpenDiag(classLoader);
    }

    private static void hookTrim(java.lang.ClassLoader classLoader) {
        try {
            java.lang.reflect.Method method = null;
            java.lang.reflect.Method method2 = null;
            for (java.lang.reflect.Method method3 : de.robv.android.xposed.XposedHelpers.findClass("aknw", classLoader).getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(method3.getModifiers()) && "a".equals(method3.getName())) {
                    java.lang.Class<?>[] parameterTypes = method3.getParameterTypes();
                    if (java.util.List.class.isAssignableFrom(method3.getReturnType()) && parameterTypes.length >= 2 && parameterTypes[0] == java.util.List.class && parameterTypes[1] == java.lang.Boolean.TYPE) {
                        if (parameterTypes.length == 2) {
                            method = method3;
                        } else if (parameterTypes.length == 3 && parameterTypes[2] == java.lang.Integer.TYPE) {
                            method2 = method3;
                        }
                    }
                }
            }
            if (method == null || method2 == null) {
                com.tamer.qq.hooks.HookUtil.log("MsgPageFix: aknw.a trim/retrim not found");
                return;
            }
            method.setAccessible(true);
            method2.setAccessible(true);
            final java.lang.reflect.Method retrim = method2;
            de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MsgPageFix.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.Object obj = methodHookParam.args[0];
                        if ((obj instanceof java.util.List) && ((java.util.List) obj).size() > 15 && com.tamer.qq.hooks.MsgPageFix.calledFromAzkh()) {
                            java.lang.Object objInvoke = retrim.invoke(null, obj, methodHookParam.args[1], 40);
                            methodHookParam.setResult(objInvoke);
                            if (com.tamer.qq.hooks.MsgPageFix.HIT.incrementAndGet() <= 3) {
                                com.tamer.qq.hooks.HookUtil.log("msgpage: continued list " + ((java.util.List) obj).size() + " -> " + (objInvoke instanceof java.util.List ? ((java.util.List) objInvoke).size() : -1) + " (cap 15 -> 40, azkh only)");
                            }
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix hook ok (aknw.a trim, azkh-gated)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix init failed (trim): " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean calledFromAzkh() {
        java.lang.StackTraceElement[] stackTrace = new java.lang.Throwable().getStackTrace();
        int iMin = java.lang.Math.min(stackTrace.length, 8);
        for (int i = 0; i < iMin; i++) {
            if ("azkh".equals(stackTrace[i].getClassName())) {
                return true;
            }
        }
        return false;
    }

    private static void hookTroopSql(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("azkh", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if (!method.isBridge() && !method.isSynthetic() && !java.lang.reflect.Modifier.isStatic(method.getModifiers()) && "b".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 2 && parameterTypes[0] == java.lang.String.class && parameterTypes[1] == java.lang.Integer.TYPE && method.getReturnType() == java.lang.String.class) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MsgPageFix.2
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            java.lang.Object result = methodHookParam.getResult();
                            if (result instanceof java.lang.String) {
                                java.lang.String str = (java.lang.String) result;
                                if (str.contains("order by shmsgseq desc limit 40")) {
                                    methodHookParam.setResult(str.replace("limit 40", "limit 120"));
                                    if (com.tamer.qq.hooks.MsgPageFix.SQL_HIT.incrementAndGet() <= 3) {
                                        com.tamer.qq.hooks.HookUtil.log("msgpage: troop page SQL limit 40 -> 120");
                                    }
                                }
                            }
                        } catch (java.lang.Throwable th) {
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("MsgPageFix hook ok (azkh.b)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix: azkh.b(String,int) not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix init failed (sql): " + th);
        }
    }

    private static void tuneCacheFloor(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Field field;
        try {
            java.lang.reflect.Field[] declaredFields = de.robv.android.xposed.XposedHelpers.findClass("akpx", classLoader).getDeclaredFields();
            int length = declaredFields.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    field = null;
                    break;
                }
                field = declaredFields[i];
                if ("f".equals(field.getName()) && field.getType() == java.lang.Integer.TYPE && java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    break;
                } else {
                    i++;
                }
            }
            if (field != null) {
                field.setAccessible(true);
                int i2 = field.getInt(null);
                if (i2 < 40) {
                    field.setInt(null, 40);
                    com.tamer.qq.hooks.HookUtil.log("msgpage: akpx.f " + i2 + " -> 40");
                    return;
                }
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix: akpx.f not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix init failed (cache): " + th);
        }
    }

    private static void hookFallbackLoads(java.lang.ClassLoader classLoader) {
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("aknt", classLoader);
            sAzkh = de.robv.android.xposed.XposedHelpers.findClass("azkh", classLoader);
            java.lang.reflect.Method[] declaredMethods = clsFindClass.getDeclaredMethods();
            int i = 0;
            for (java.lang.reflect.Method method : declaredMethods) {
                if (!method.isBridge() && !method.isSynthetic() && !java.lang.reflect.Modifier.isStatic(method.getModifiers())) {
                    boolean zEquals = "d".equals(method.getName());
                    boolean zEquals2 = "e".equals(method.getName());
                    if (zEquals || zEquals2) {
                        java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                        if (parameterTypes.length == 3 && parameterTypes[0] == java.lang.String.class && parameterTypes[1] == java.lang.Integer.TYPE && parameterTypes[2] == java.lang.Integer.TYPE && java.util.List.class.isAssignableFrom(method.getReturnType())) {
                            final java.lang.String str = (zEquals ? "d" : "e") + "(String,int,int)";
                            method.setAccessible(true);
                            de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MsgPageFix.3
                                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                                    try {
                                        if (methodHookParam.thisObject != null && com.tamer.qq.hooks.MsgPageFix.sAzkh.isInstance(methodHookParam.thisObject)) {
                                            java.lang.Object obj = methodHookParam.args[2];
                                            if ((obj instanceof java.lang.Integer) && ((java.lang.Integer) obj).intValue() == 15) {
                                                methodHookParam.args[2] = 40;
                                                if (com.tamer.qq.hooks.MsgPageFix.FALLBACK_HIT.incrementAndGet() <= 3) {
                                                    com.tamer.qq.hooks.HookUtil.log("msgpage: fallback " + str + " 15 -> 40");
                                                }
                                            }
                                        }
                                    } catch (java.lang.Throwable th) {
                                    }
                                }
                            });
                            i++;
                        }
                    }
                }
            }
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix hook ok (fallback loads x" + i + ")");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix init failed (fallback): " + th);
        }
    }

    private static void hookOpenDiag(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("azkh", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if (!method.isBridge() && !method.isSynthetic() && !java.lang.reflect.Modifier.isStatic(method.getModifiers())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 4 && parameterTypes[0] == java.lang.String.class && parameterTypes[1] == java.lang.Integer.TYPE && parameterTypes[2] == java.lang.Boolean.TYPE && parameterTypes[3] == java.lang.Boolean.TYPE && java.util.List.class.isAssignableFrom(method.getReturnType())) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.MsgPageFix.4
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            int iIncrementAndGet = com.tamer.qq.hooks.MsgPageFix.OPEN_CNT.incrementAndGet();
                            if (iIncrementAndGet <= 15) {
                                java.lang.Object result = methodHookParam.getResult();
                                com.tamer.qq.hooks.HookUtil.log("msgpage: open#" + iIncrementAndGet + " uin=" + methodHookParam.args[0] + " type=" + methodHookParam.args[1] + " size=" + (result instanceof java.util.List ? ((java.util.List) result).size() : -1));
                            }
                        } catch (java.lang.Throwable th) {
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("MsgPageFix hook ok (open diag)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix: azkh.a(String,int,boolean,boolean) not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("MsgPageFix init failed (diag): " + th);
        }
    }

    private MsgPageFix() {
    }
}
