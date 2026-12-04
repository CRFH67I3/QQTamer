package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class VideoUrlFix {
    private static final java.util.concurrent.atomic.AtomicInteger HIT = new java.util.concurrent.atomic.AtomicInteger();

    public static void hook(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("ayrk", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if (!method.isBridge() && !method.isSynthetic() && "a".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 2 && "ayvv".equals(parameterTypes[1].getName())) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                final java.lang.String str = method.getName() + method.getParameterTypes()[1].getSimpleName();
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.VideoUrlFix.1
                    protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            int iSanitize = com.tamer.qq.hooks.VideoUrlFix.sanitize(methodHookParam.args[1]);
                            if (iSanitize > 0 && com.tamer.qq.hooks.VideoUrlFix.HIT.incrementAndGet() <= 5) {
                                com.tamer.qq.hooks.HookUtil.log("videourl: fixed " + iSanitize + " addr field(s) in " + str);
                            }
                        } catch (java.lang.Throwable th) {
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("VideoUrlFix hook ok (" + str + ")");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("VideoUrlFix: ayrk.a(ayvg,ayvv) not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("VideoUrlFix init failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int sanitize(java.lang.Object obj) {
        java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj, "a", "java.util");
        if (!(objFieldOfTyped instanceof java.util.List)) {
            return 0;
        }
        java.util.Iterator it = ((java.util.List) objFieldOfTyped).iterator();
        int iFixAddr = 0;
        while (it.hasNext()) {
            iFixAddr += fixAddr(it.next());
        }
        return iFixAddr;
    }

    private static int fixAddr(java.lang.Object obj) {
        if (obj == null) {
            return 0;
        }
        java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj, "b", "java.lang.String");
        java.lang.String strBareHost = bareHost(objFieldOfTyped instanceof java.lang.String ? (java.lang.String) objFieldOfTyped : null);
        return ((strBareHost == null || !(objFieldOfTyped instanceof java.lang.String) || strBareHost.equals(objFieldOfTyped) || !com.tamer.qq.hooks.HookUtil.setFieldOfTyped(obj, "b", "java.lang.String", strBareHost)) ? 0 : 1) + fixHosts(obj, "a", strBareHost) + fixHosts(obj, "b", strBareHost);
    }

    private static int fixHosts(java.lang.Object obj, java.lang.String str, java.lang.String str2) {
        int i = 0;
        java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj, str, "java.util");
        if (objFieldOfTyped instanceof java.util.List) {
            for (java.lang.Object obj2 : (java.util.List) objFieldOfTyped) {
                if (obj2 != null && "ayrh".equals(obj2.getClass().getSimpleName())) {
                    java.lang.Object objFieldOfTyped2 = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj2, "a", "java.lang.String");
                    if (objFieldOfTyped2 instanceof java.lang.String) {
                        java.lang.String str3 = (java.lang.String) objFieldOfTyped2;
                        java.lang.String strBareHost = isSchemeWord(str3) ? str2 : bareHost(str3);
                        if (strBareHost != null && !strBareHost.equals(str3)) {
                            i = com.tamer.qq.hooks.HookUtil.setFieldOfTyped(obj2, "a", "java.lang.String", strBareHost) ? i + 1 : i;
                        }
                    }
                }
            }
        }
        return i;
    }

    private static boolean isSchemeWord(java.lang.String str) {
        return "http".equalsIgnoreCase(str) || "https".equalsIgnoreCase(str);
    }

    private static java.lang.String bareHost(java.lang.String str) {
        if (str == null) {
            return null;
        }
        if (str.regionMatches(true, 0, "https://", 0, 8)) {
            str = str.substring(8);
        } else if (str.regionMatches(true, 0, "http://", 0, 7)) {
            str = str.substring(7);
        }
        while (str.endsWith("/")) {
            str = str.substring(0, str.length() - 1);
        }
        if (str.length() <= 1 || str.indexOf(47) >= 0 || str.indexOf(46) <= 0) {
            str = null;
        }
        return str;
    }

    private VideoUrlFix() {
    }
}
