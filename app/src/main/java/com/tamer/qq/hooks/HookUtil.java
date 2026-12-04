package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class HookUtil {
    public static final java.lang.String TAG = "QQTamer";

    /**
     * 通知小图标：原代码用 android.R.string.connected_display_unavailable_notification_content，
     * 该常量在新版 SDK 桩里已移除，这里按名字反射读取，取不到退回 android.R.string.ok。
     */
    public static final int NOTIF_ICON = resolveNotifIcon();

    private static int resolveNotifIcon() {
        try {
            return android.R.string.class
                    .getField("connected_display_unavailable_notification_content").getInt(null);
        } catch (java.lang.Throwable th) {
            return android.R.string.ok;
        }
    }

    public interface FlexCallback {
        void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) throws java.lang.Throwable;
    }

    public static void log(java.lang.String str) {
        de.robv.android.xposed.XposedBridge.log("[QQTamer] " + str);
    }

    public static void tryHook(java.lang.ClassLoader classLoader, java.lang.String str, java.lang.String str2, java.lang.Object[] objArr, de.robv.android.xposed.XC_MethodHook xC_MethodHook) {
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass(str, classLoader);
            java.lang.Object[] objArr2 = new java.lang.Object[objArr.length + 1];
            java.lang.System.arraycopy(objArr, 0, objArr2, 0, objArr.length);
            objArr2[objArr.length] = xC_MethodHook;
            de.robv.android.xposed.XposedHelpers.findAndHookMethod(clsFindClass, str2, objArr2);
            log("hooked " + str + "#" + str2);
        } catch (java.lang.Throwable th) {
            log("hook FAILED " + str + "#" + str2 + " : " + th);
        }
    }

    public static void tryHookFlex(java.lang.ClassLoader classLoader, final java.lang.String str, final java.lang.String str2, final int i, final com.tamer.qq.hooks.HookUtil.FlexCallback flexCallback) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(str, classLoader), str2, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.HookUtil.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        if (methodHookParam.args != null && methodHookParam.args.length == i) {
                            flexCallback.fire(methodHookParam);
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("flex callback error " + str + "#" + str2 + ": " + th);
                    }
                }
            });
            log("hookedAll(" + str2 + ", argc=" + i + ") on " + str);
        } catch (java.lang.Throwable th) {
            log("hookAll FAILED " + str + "#" + str2 + " : " + th);
        }
    }

    public static void tryHookAll(java.lang.ClassLoader classLoader, java.lang.String str, java.lang.String str2, de.robv.android.xposed.XC_MethodHook xC_MethodHook) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass(str, classLoader), str2, xC_MethodHook);
            log("hookedAll " + str + "#" + str2);
        } catch (java.lang.Throwable th) {
            log("hookAll FAILED " + str + "#" + str2 + " : " + th);
        }
    }

    public static de.robv.android.xposed.XC_MethodHook returnValue(final java.lang.Object obj) {
        return new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.HookUtil.2
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                methodHookParam.setResult(obj);
            }
        };
    }

    public static boolean setFieldOfTyped(java.lang.Object obj, java.lang.String str, java.lang.String str2, java.lang.Object obj2) {
        if (obj == null) {
            return false;
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers()) && ((str == null || field.getName().equals(str)) && (str2 == null || field.getType().getName().contains(str2)))) {
                    try {
                        field.setAccessible(true);
                        field.set(obj, obj2);
                        return true;
                    } catch (java.lang.Throwable th) {
                        return false;
                    }
                }
            }
        }
        return false;
    }

    public static boolean sample(java.util.concurrent.atomic.AtomicInteger atomicInteger, int i, int i2) {
        int iIncrementAndGet = atomicInteger.incrementAndGet();
        return iIncrementAndGet <= i || iIncrementAndGet % i2 == 0;
    }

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

    public static long longField(java.lang.Object obj, java.lang.String str) {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getName().equals(str) && field.getType() == java.lang.Long.TYPE) {
                    field.setAccessible(true);
                    try {
                        return field.getLong(obj);
                    } catch (java.lang.Throwable th) {
                        return 0L;
                    }
                }
            }
        }
        return 0L;
    }

    public static java.util.List<?> messageListFrom(java.lang.Object obj) {
        if (obj == null) {
            return null;
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Method method : superclass.getDeclaredMethods()) {
                if (method.getName().equals("a") && method.getParameterTypes().length == 0 && method.getReturnType().getName().endsWith("List")) {
                    method.setAccessible(true);
                    try {
                        java.lang.Object objInvoke = method.invoke(obj, new java.lang.Object[0]);
                        return objInvoke instanceof java.util.List ? (java.util.List) objInvoke : null;
                    } catch (java.lang.Throwable th) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    public static int indexOfIdentity(java.util.List<?> list, java.lang.Object obj) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == obj) {
                return i;
            }
        }
        return -1;
    }

    private HookUtil() {
    }
}
