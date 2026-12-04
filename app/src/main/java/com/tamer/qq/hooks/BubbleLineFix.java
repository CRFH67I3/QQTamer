package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class BubbleLineFix {
    private static java.lang.reflect.Method mGetChars;
    private static java.lang.reflect.Method mGetSpans;
    private static java.lang.reflect.Method mLength;
    private static java.lang.reflect.Method mSetSpan;
    private static java.lang.reflect.Method mSpanEnd;
    private static java.lang.reflect.Method mSpanFlags;
    private static java.lang.reflect.Method mSpanStart;
    private static java.lang.reflect.Constructor<?> mSsb;

    /* JADX WARN: Code duplicated, block: B:7:0x0011 A[Catch: Throwable -> 0x00f2, TRY_LEAVE, TryCatch #0 {Throwable -> 0x00f2, blocks: (B:3:0x0002, B:5:0x000b, B:7:0x0011), top: B:12:0x0002 }] */
    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) throws java.lang.Throwable {
        if (qQConfig == null) {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("ayhb", classLoader);
            java.lang.Class clsFindClass2 = de.robv.android.xposed.XposedHelpers.findClass("android.text.GetChars", classLoader);
            java.lang.Class clsFindClass3 = de.robv.android.xposed.XposedHelpers.findClass("android.text.Spanned", classLoader);
            java.lang.Class clsFindClass4 = de.robv.android.xposed.XposedHelpers.findClass("android.text.Spannable", classLoader);
            java.lang.Class clsFindClass5 = de.robv.android.xposed.XposedHelpers.findClass("android.text.SpannableStringBuilder", classLoader);
            mLength = java.lang.CharSequence.class.getMethod("length", new java.lang.Class[0]);
            mGetChars = clsFindClass2.getMethod("getChars", java.lang.Integer.TYPE, java.lang.Integer.TYPE, char[].class, java.lang.Integer.TYPE);
            mGetSpans = clsFindClass3.getMethod("getSpans", java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Class.class);
            mSpanStart = clsFindClass3.getMethod("getSpanStart", java.lang.Object.class);
            mSpanEnd = clsFindClass3.getMethod("getSpanEnd", java.lang.Object.class);
            mSpanFlags = clsFindClass3.getMethod("getSpanFlags", java.lang.Object.class);
            mSetSpan = clsFindClass4.getMethod("setSpan", java.lang.Object.class, java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Integer.TYPE);
            mSsb = clsFindClass5.getConstructor(java.lang.CharSequence.class);
            de.robv.android.xposed.XposedBridge.hookMethod(clsFindClass.getMethod("subSequence", java.lang.Integer.TYPE, java.lang.Integer.TYPE), new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.BubbleLineFix.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object obj = methodHookParam.thisObject;
                    int iIntValue = ((java.lang.Integer) methodHookParam.args[0]).intValue();
                    int iIntValue2 = ((java.lang.Integer) methodHookParam.args[1]).intValue();
                    try {
                        int iIntValue3 = ((java.lang.Integer) com.tamer.qq.hooks.BubbleLineFix.mLength.invoke(obj, new java.lang.Object[0])).intValue();
                        int i = iIntValue < 0 ? 0 : iIntValue;
                        int i2 = iIntValue2 > iIntValue3 ? iIntValue3 : iIntValue2;
                        if (i < i2) {
                            if (i != 0 || i2 != iIntValue3) {
                                char[] cArr = new char[i2 - i];
                                com.tamer.qq.hooks.BubbleLineFix.mGetChars.invoke(obj, java.lang.Integer.valueOf(i), java.lang.Integer.valueOf(i2), cArr, 0);
                                java.lang.Object objNewInstance = com.tamer.qq.hooks.BubbleLineFix.mSsb.newInstance(new java.lang.String(cArr));
                                java.lang.Object[] objArr = (java.lang.Object[]) com.tamer.qq.hooks.BubbleLineFix.mGetSpans.invoke(obj, java.lang.Integer.valueOf(i), java.lang.Integer.valueOf(i2), java.lang.Object.class);
                                if (objArr != null) {
                                    for (java.lang.Object obj2 : objArr) {
                                        int iIntValue4 = ((java.lang.Integer) com.tamer.qq.hooks.BubbleLineFix.mSpanStart.invoke(obj, obj2)).intValue() - i;
                                        int iIntValue5 = ((java.lang.Integer) com.tamer.qq.hooks.BubbleLineFix.mSpanEnd.invoke(obj, obj2)).intValue() - i;
                                        if (iIntValue4 < 0) {
                                            iIntValue4 = 0;
                                        }
                                        if (iIntValue5 > cArr.length) {
                                            iIntValue5 = cArr.length;
                                        }
                                        if (iIntValue4 < iIntValue5) {
                                            com.tamer.qq.hooks.BubbleLineFix.mSetSpan.invoke(objNewInstance, obj2, java.lang.Integer.valueOf(iIntValue4), java.lang.Integer.valueOf(iIntValue5), com.tamer.qq.hooks.BubbleLineFix.mSpanFlags.invoke(obj, obj2));
                                        }
                                    }
                                }
                                methodHookParam.setResult(objNewInstance);
                            }
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("BubbleLineFix hook ok");
        } else {
            try {
                if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_BUBBLE_LINE_FIX, true)) {
                    com.tamer.qq.hooks.HookUtil.log("BubbleLineFix: off (conf bubble_line_fix=0, host subSequence stays)");
                } else {
                    java.lang.Class clsFindClass6 = de.robv.android.xposed.XposedHelpers.findClass("ayhb", classLoader);
                    java.lang.Class clsFindClass7 = de.robv.android.xposed.XposedHelpers.findClass("android.text.GetChars", classLoader);
                    java.lang.Class clsFindClass8 = de.robv.android.xposed.XposedHelpers.findClass("android.text.Spanned", classLoader);
                    java.lang.Class clsFindClass9 = de.robv.android.xposed.XposedHelpers.findClass("android.text.Spannable", classLoader);
                    java.lang.Class clsFindClass10 = de.robv.android.xposed.XposedHelpers.findClass("android.text.SpannableStringBuilder", classLoader);
                    mLength = java.lang.CharSequence.class.getMethod("length", new java.lang.Class[0]);
                    mGetChars = clsFindClass7.getMethod("getChars", java.lang.Integer.TYPE, java.lang.Integer.TYPE, char[].class, java.lang.Integer.TYPE);
                    mGetSpans = clsFindClass8.getMethod("getSpans", java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Class.class);
                    mSpanStart = clsFindClass8.getMethod("getSpanStart", java.lang.Object.class);
                    mSpanEnd = clsFindClass8.getMethod("getSpanEnd", java.lang.Object.class);
                    mSpanFlags = clsFindClass8.getMethod("getSpanFlags", java.lang.Object.class);
                    mSetSpan = clsFindClass9.getMethod("setSpan", java.lang.Object.class, java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Integer.TYPE);
                    mSsb = clsFindClass10.getConstructor(java.lang.CharSequence.class);
                    de.robv.android.xposed.XposedBridge.hookMethod(clsFindClass6.getMethod("subSequence", java.lang.Integer.TYPE, java.lang.Integer.TYPE), new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.BubbleLineFix.1
                        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                            java.lang.Object obj = methodHookParam.thisObject;
                            int iIntValue = ((java.lang.Integer) methodHookParam.args[0]).intValue();
                            int iIntValue2 = ((java.lang.Integer) methodHookParam.args[1]).intValue();
                            try {
                                int iIntValue3 = ((java.lang.Integer) com.tamer.qq.hooks.BubbleLineFix.mLength.invoke(obj, new java.lang.Object[0])).intValue();
                                int i = iIntValue < 0 ? 0 : iIntValue;
                                int i2 = iIntValue2 > iIntValue3 ? iIntValue3 : iIntValue2;
                                if (i < i2) {
                                    if (i != 0 || i2 != iIntValue3) {
                                        char[] cArr = new char[i2 - i];
                                        com.tamer.qq.hooks.BubbleLineFix.mGetChars.invoke(obj, java.lang.Integer.valueOf(i), java.lang.Integer.valueOf(i2), cArr, 0);
                                        java.lang.Object objNewInstance = com.tamer.qq.hooks.BubbleLineFix.mSsb.newInstance(new java.lang.String(cArr));
                                        java.lang.Object[] objArr = (java.lang.Object[]) com.tamer.qq.hooks.BubbleLineFix.mGetSpans.invoke(obj, java.lang.Integer.valueOf(i), java.lang.Integer.valueOf(i2), java.lang.Object.class);
                                        if (objArr != null) {
                                            for (java.lang.Object obj2 : objArr) {
                                                int iIntValue4 = ((java.lang.Integer) com.tamer.qq.hooks.BubbleLineFix.mSpanStart.invoke(obj, obj2)).intValue() - i;
                                                int iIntValue5 = ((java.lang.Integer) com.tamer.qq.hooks.BubbleLineFix.mSpanEnd.invoke(obj, obj2)).intValue() - i;
                                                if (iIntValue4 < 0) {
                                                    iIntValue4 = 0;
                                                }
                                                if (iIntValue5 > cArr.length) {
                                                    iIntValue5 = cArr.length;
                                                }
                                                if (iIntValue4 < iIntValue5) {
                                                    com.tamer.qq.hooks.BubbleLineFix.mSetSpan.invoke(objNewInstance, obj2, java.lang.Integer.valueOf(iIntValue4), java.lang.Integer.valueOf(iIntValue5), com.tamer.qq.hooks.BubbleLineFix.mSpanFlags.invoke(obj, obj2));
                                                }
                                            }
                                        }
                                        methodHookParam.setResult(objNewInstance);
                                    }
                                }
                            } catch (java.lang.Throwable th) {
                            }
                        }
                    });
                    com.tamer.qq.hooks.HookUtil.log("BubbleLineFix hook ok");
                }
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("BubbleLineFix failed: " + th);
            }
        }
    }

    private BubbleLineFix() {
    }
}
