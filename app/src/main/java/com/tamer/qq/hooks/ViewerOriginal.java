package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class ViewerOriginal {
    private static final java.lang.String CLASS_AEGA = "aega";
    private static final java.lang.String CLASS_AIO_DATA = "com.tencent.mobileqq.activity.aio.photo.AIOImageData";
    private static final java.lang.String CLASS_AYKZ = "aykz";
    private static final java.lang.String CLASS_AYTD = "aytd";
    private static final java.lang.String CLASS_MSG_PIC = "com.tencent.mobileqq.data.MessageForPic";
    private static final java.lang.String FIELD_BIG = "b";
    private static final java.lang.String FIELD_ORIG = "c";
    private static final java.lang.String FIELD_RAW_URL = "rawMsgUrl";
    private static final java.lang.String UNSET = "I:N";
    private static final java.util.concurrent.atomic.AtomicInteger sCount = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger sSkip = new java.util.concurrent.atomic.AtomicInteger();

    private static java.lang.reflect.Field stringField(java.lang.Class<?> cls, java.lang.String str) {
        try {
            for (java.lang.reflect.Field field : cls.getDeclaredFields()) {
                if (field.getName().equals(str) && field.getType() == java.lang.String.class) {
                    field.setAccessible(true);
                    return field;
                }
            }
        } catch (java.lang.Throwable th) {
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean unset(java.lang.Object obj) {
        return !(obj instanceof java.lang.String) || ((java.lang.String) obj).length() == 0 || UNSET.equals(obj);
    }

    public static void hook(final java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_PIC_RAW_ORIGINAL, true)) {
            com.tamer.qq.hooks.HookUtil.log("ViewerOriginal disabled by conf");
            return;
        }
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass(CLASS_AIO_DATA, classLoader);
            final java.lang.reflect.Field fieldStringField = stringField(clsFindClass, FIELD_BIG);
            final java.lang.reflect.Field fieldStringField2 = stringField(clsFindClass, FIELD_ORIG);
            if (fieldStringField == null || fieldStringField2 == null) {
                com.tamer.qq.hooks.HookUtil.log("ViewerOriginal hook FAILED: String b/c fields not found");
                return;
            }
            try {
                de.robv.android.xposed.XposedHelpers.findAndHookMethod(de.robv.android.xposed.XposedHelpers.findClass(CLASS_AEGA, classLoader), "a", new java.lang.Object[]{de.robv.android.xposed.XposedHelpers.findClass(CLASS_MSG_PIC, classLoader), new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ViewerOriginal.1
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        java.lang.Object objCallStaticMethod;
                        try {
                            java.lang.Object result = methodHookParam.getResult();
                            if (result != null) {
                                java.lang.Object obj = methodHookParam.args[0];
                                java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, com.tamer.qq.hooks.ViewerOriginal.FIELD_RAW_URL);
                                if ((objectField instanceof java.lang.String) && ((java.lang.String) objectField).length() != 0 && (objCallStaticMethod = de.robv.android.xposed.XposedHelpers.callStaticMethod(de.robv.android.xposed.XposedHelpers.findClass(com.tamer.qq.hooks.ViewerOriginal.CLASS_AYTD, classLoader), "a", new java.lang.Object[]{obj, 131075, null})) != null) {
                                    java.lang.Object objCallStaticMethod2 = de.robv.android.xposed.XposedHelpers.callStaticMethod(de.robv.android.xposed.XposedHelpers.findClass(com.tamer.qq.hooks.ViewerOriginal.CLASS_AYKZ, classLoader), "d", new java.lang.Object[]{objCallStaticMethod.toString()});
                                    if (objCallStaticMethod2 instanceof java.lang.String) {
                                        if (com.tamer.qq.hooks.ViewerOriginal.unset(fieldStringField2.get(result))) {
                                            fieldStringField2.set(result, objCallStaticMethod2);
                                        }
                                        fieldStringField.set(result, objCallStaticMethod2);
                                        int iIncrementAndGet = com.tamer.qq.hooks.ViewerOriginal.sCount.incrementAndGet();
                                        if (iIncrementAndGet <= 3 || iIncrementAndGet % 50 == 0) {
                                            com.tamer.qq.hooks.HookUtil.log("ViewerOriginal: viewer big->raw #" + iIncrementAndGet);
                                        }
                                    }
                                }
                            }
                        } catch (java.lang.Throwable th) {
                            int iIncrementAndGet2 = com.tamer.qq.hooks.ViewerOriginal.sSkip.incrementAndGet();
                            if (iIncrementAndGet2 <= 5 || iIncrementAndGet2 % 50 == 0) {
                                com.tamer.qq.hooks.HookUtil.log("ViewerOriginal skip #" + iIncrementAndGet2 + ": " + th);
                            }
                        }
                    }
                }});
                com.tamer.qq.hooks.HookUtil.log("hooked aega#a(MessageForPic) viewer original");
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("ViewerOriginal hook FAILED: " + th);
            }
        } catch (java.lang.Throwable th2) {
            com.tamer.qq.hooks.HookUtil.log("ViewerOriginal hook FAILED (class resolve): " + th2);
        }
    }

    private ViewerOriginal() {
    }
}
