package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class BubbleRenderProbe {
    private static final java.util.concurrent.atomic.AtomicInteger N = new java.util.concurrent.atomic.AtomicInteger();

    public static void hook(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("com.etrump.mixlayout.ETTextView", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if ("onMeasure".equals(method.getName())) {
                    break;
                } else {
                    i++;
                }
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.BubbleRenderProbe.1
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        java.lang.Object objCallMethod;
                        int iIntValue;
                        try {
                            java.lang.Object obj = methodHookParam.thisObject;
                            java.lang.Object objCallMethod2 = de.robv.android.xposed.XposedHelpers.callMethod(obj, "getText", new java.lang.Object[0]);
                            if ((objCallMethod2 instanceof java.lang.CharSequence) && ((java.lang.CharSequence) objCallMethod2).length() >= 12 && (objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(obj, "getLayout", new java.lang.Object[0])) != null && (iIntValue = ((java.lang.Integer) de.robv.android.xposed.XposedHelpers.callMethod(objCallMethod, "getLineCount", new java.lang.Object[0])).intValue()) >= 2 && com.tamer.qq.hooks.BubbleRenderProbe.N.incrementAndGet() <= 6) {
                                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                                for (int i2 = 0; i2 < iIntValue; i2++) {
                                    sb.append('[').append(com.tamer.qq.hooks.BubbleRenderProbe.li(objCallMethod, "getLineStart", i2)).append(',').append(com.tamer.qq.hooks.BubbleRenderProbe.li(objCallMethod, "getLineEnd", i2)).append('@').append(com.tamer.qq.hooks.BubbleRenderProbe.li(objCallMethod, "getLineTop", i2)).append("] ");
                                }
                                com.tamer.qq.hooks.HookUtil.log("bubbleprobe len=" + ((java.lang.CharSequence) objCallMethod2).length() + " w=" + de.robv.android.xposed.XposedHelpers.callMethod(obj, "getWidth", new java.lang.Object[0]) + " tcls=" + objCallMethod2.getClass().getName() + " thash=" + java.lang.Integer.toHexString(java.lang.System.identityHashCode(objCallMethod2)) + " mm=" + com.tamer.qq.hooks.BubbleRenderProbe.str(obj, "getMovementMethod") + " asz=" + com.tamer.qq.hooks.BubbleRenderProbe.str(obj, "getAutoSizeTextType") + " fontid=" + com.tamer.qq.hooks.BubbleRenderProbe.fontId(obj) + " layout=" + objCallMethod.getClass().getSimpleName() + " " + ((java.lang.Object) sb) + " hy=" + de.robv.android.xposed.XposedHelpers.callMethod(obj, "hasHYFont", new java.lang.Object[0]) + " text=" + com.tamer.qq.hooks.BubbleRenderProbe.clip(java.lang.String.valueOf(objCallMethod2)));
                            }
                        } catch (java.lang.Throwable th) {
                            com.tamer.qq.hooks.HookUtil.log("bubbleprobe err " + th);
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("BubbleRenderProbe hook ok");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("BubbleRenderProbe: onMeasure not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("BubbleRenderProbe failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String str(java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.Object objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(obj, str, new java.lang.Object[0]);
            if (objCallMethod == null) {
                return "-";
            }
            java.lang.String simpleName = objCallMethod.getClass().getSimpleName();
            return simpleName.length() > 18 ? simpleName.substring(0, 18) : simpleName;
        } catch (java.lang.Throwable th) {
            return "!";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String fontId(java.lang.Object obj) {
        try {
            java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, "mFont");
            return objectField == null ? "nofont" : java.lang.String.valueOf(de.robv.android.xposed.XposedHelpers.getObjectField(objectField, "mFontId")) + "/" + de.robv.android.xposed.XposedHelpers.getObjectField(objectField, "mFontType");
        } catch (java.lang.Throwable th) {
            return "!";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int li(java.lang.Object obj, java.lang.String str, int i) {
        try {
            return ((java.lang.Integer) de.robv.android.xposed.XposedHelpers.callMethod(obj, str, new java.lang.Object[]{java.lang.Integer.valueOf(i)})).intValue();
        } catch (java.lang.Throwable th) {
            return -999;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String clip(java.lang.String str) {
        if (str == null || str.isEmpty()) {
            return "-";
        }
        java.lang.String strReplace = str.replace('\n', '|');
        return strReplace.length() > 40 ? strReplace.substring(0, 40) : strReplace;
    }

    private BubbleRenderProbe() {
    }
}
