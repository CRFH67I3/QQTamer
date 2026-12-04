package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class ThumbScale {
    private static final java.lang.String CLASS_ADTW = "adtw";
    private static final java.lang.String CLASS_APP = "com.tencent.common.app.BaseApplicationImpl";
    private static final java.lang.String CLASS_AYTD = "aytd";
    private static final java.lang.String CLASS_CHAT_THUMB = "com.tencent.mobileqq.activity.aio.item.ChatThumbView";
    private static final java.lang.String CLASS_MSG_PIC = "com.tencent.mobileqq.data.MessageForPic";
    private static final java.lang.String CLASS_THUMB_DP = "com.tencent.mobileqq.data.ThumbWidthHeightDP";
    private static final java.lang.String FIELD_BIG_URL = "bigMsgUrl";
    private static final java.lang.String FIELD_IMAGE_TYPE = "imageType";
    private static final java.lang.String FIELD_RAW_URL = "rawMsgUrl";
    private static final java.lang.String FIELD_THUMB_DP = "thumbWidthHeightDP";
    private static final int ID_MAIN_PIC = 2131371608;
    private static final int ID_QUOTE_PIC = 2131377251;
    private static final int QUOTE_TAG_KEY = 2131364124;
    private static final float SOURCE_CAP_PX = 720.0f;
    private static final float sScale = 1.5f;
    private static final java.lang.ThreadLocal<java.lang.Boolean> sUseRaw = new java.lang.ThreadLocal<>();
    private static final java.lang.ThreadLocal<java.lang.Boolean> sPrefetchRaw = new java.lang.ThreadLocal<>();
    private static final java.util.concurrent.atomic.AtomicBoolean sBoxLogged = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sClampLogged = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sQuoteLogged = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sQuoteEntry = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.lang.ThreadLocal<java.lang.Object[]> sSavedDp = new java.lang.ThreadLocal<>();

    private static float scaleOf(com.tamer.qq.QQConfig qQConfig) {
        try {
            return java.lang.Float.parseFloat(qQConfig.getStr(com.tamer.qq.QQConfig.KEY_PIC_THUMB_SCALE, "1.5").trim());
        } catch (java.lang.Throwable th) {
            return 1.5f;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static float maxDp(float f, float f2) {        return java.lang.Math.min(198.0f * f, SOURCE_CAP_PX / f2);
    }

    public static void hook(final java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        final float f = scaleOf(qQConfig);
        if (f <= 1.001f) {
            com.tamer.qq.hooks.HookUtil.log("ThumbScale disabled (pic_thumb_scale=" + f + ")");
            return;
        }
        final boolean z = qQConfig.get(com.tamer.qq.QQConfig.KEY_PIC_RAW_ORIGINAL, true);
        com.tamer.qq.hooks.HookUtil.log("ThumbScale init: tier[raw=rawMsgUrl?" + z + " else chatimg] box[min=" + (45.0f * f) + "dp max=min(198x" + f + ", min(720,orig)/rho)] scale=" + f);
        com.tamer.qq.hooks.HookUtil.tryHookAll(classLoader, CLASS_AYTD, "a", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ThumbScale.1
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    java.lang.Object[] objArr = methodHookParam.args;
                    if (objArr != null && objArr.length >= 2) {
                        java.lang.Object obj = objArr[1];
                        if (obj instanceof java.lang.Integer) {
                            boolean z2 = z && (java.lang.Boolean.TRUE.equals(com.tamer.qq.hooks.ThumbScale.sUseRaw.get()) || java.lang.Boolean.TRUE.equals(com.tamer.qq.hooks.ThumbScale.sPrefetchRaw.get()));
                            int iIntValue = ((java.lang.Integer) obj).intValue();
                            if (iIntValue == 65537) {
                                objArr[1] = java.lang.Integer.valueOf(z2 ? 131075 : 1);
                            } else if (iIntValue == 1 && z2) {
                                objArr[1] = 131075;
                            }
                        }
                    }
                } catch (java.lang.Throwable th2) {
                }
            }
        });
        com.tamer.qq.hooks.HookUtil.tryHook(classLoader, CLASS_AYTD, "a", new java.lang.Object[]{java.lang.Boolean.TYPE}, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ThumbScale.2
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    if (methodHookParam.args[0] instanceof java.lang.Boolean) {
                        float fDensity = com.tamer.qq.hooks.ThumbScale.density(classLoader);
                        if (fDensity > 0.0f) {
                            int iRound = java.lang.Math.round(198.0f * f * fDensity);
                            methodHookParam.setResult(java.lang.Integer.valueOf(iRound));
                            if (com.tamer.qq.hooks.ThumbScale.sClampLogged.compareAndSet(false, true)) {
                                com.tamer.qq.hooks.HookUtil.log("ThumbScale clamp: max=" + iRound + "px (density=" + fDensity + ")");
                            }
                        }
                    }
                } catch (java.lang.Throwable th2) {
                }
            }
        });
        com.tamer.qq.hooks.HookUtil.tryHook(classLoader, CLASS_AYTD, "b", new java.lang.Object[]{java.lang.Boolean.TYPE}, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ThumbScale.3
            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    if (methodHookParam.args[0] instanceof java.lang.Boolean) {
                        float fDensity = com.tamer.qq.hooks.ThumbScale.density(classLoader);
                        if (fDensity > 0.0f) {
                            methodHookParam.setResult(java.lang.Integer.valueOf(java.lang.Math.round(fDensity * 45.0f * f)));
                        }
                    }
                } catch (java.lang.Throwable th2) {
                }
            }
        });
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass(CLASS_ADTW, classLoader);
            java.lang.Class clsFindClass2 = de.robv.android.xposed.XposedHelpers.findClass(CLASS_MSG_PIC, classLoader);
            java.lang.Class clsFindClass3 = de.robv.android.xposed.XposedHelpers.findClass(CLASS_CHAT_THUMB, classLoader);
            final java.lang.Class clsFindClass4 = de.robv.android.xposed.XposedHelpers.findClass(CLASS_THUMB_DP, classLoader);
            de.robv.android.xposed.XposedHelpers.findAndHookMethod(clsFindClass, "a", new java.lang.Object[]{android.content.Context.class, clsFindClass2, clsFindClass3, int[].class, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ThumbScale.4
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    boolean z2;
                    boolean z3;
                    try {
                        com.tamer.qq.hooks.ThumbScale.sUseRaw.set(java.lang.Boolean.FALSE);
                        java.lang.Object obj = methodHookParam.args[2];
                        if ((obj instanceof android.view.View) && ((android.view.View) obj).getId() == com.tamer.qq.hooks.ThumbScale.ID_MAIN_PIC) {
                            java.lang.Object obj2 = methodHookParam.args[1];
                            float fDensity = com.tamer.qq.hooks.ThumbScale.density(classLoader);
                            if (fDensity > 0.0f) {
                                try {
                                    int intField = de.robv.android.xposed.XposedHelpers.getIntField(obj2, com.tamer.qq.hooks.ThumbScale.FIELD_IMAGE_TYPE);
                                    z2 = intField == 3 || intField == 2000;
                                } catch (java.lang.Throwable th2) {
                                    z2 = false;
                                }
                                if (z2) {
                                    z3 = true;
                                } else if (z) {
                                    java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj2, com.tamer.qq.hooks.ThumbScale.FIELD_RAW_URL);
                                    z3 = (objectField instanceof java.lang.String) && ((java.lang.String) objectField).length() > 0;
                                } else {
                                    z3 = false;
                                }
                                com.tamer.qq.hooks.ThumbScale.sUseRaw.set(java.lang.Boolean.valueOf(z3));
                                if (!z3) {
                                    java.lang.Object objectField2 = de.robv.android.xposed.XposedHelpers.getObjectField(obj2, com.tamer.qq.hooks.ThumbScale.FIELD_BIG_URL);
                                    if (!(objectField2 instanceof java.lang.String) || ((java.lang.String) objectField2).length() == 0) {
                                        return;
                                    }
                                }
                                float f2 = f * 45.0f;
                                float f3 = com.tamer.qq.hooks.ThumbScale.SOURCE_CAP_PX;
                                try {
                                    int iMax = java.lang.Math.max(de.robv.android.xposed.XposedHelpers.getIntField(obj2, "width"), de.robv.android.xposed.XposedHelpers.getIntField(obj2, "height"));
                                    if (iMax > 0 && iMax < com.tamer.qq.hooks.ThumbScale.SOURCE_CAP_PX) {
                                        f3 = iMax;
                                    }
                                } catch (java.lang.Throwable th3) {
                                }
                                float fMax = java.lang.Math.max(f2, java.lang.Math.min(198.0f * f, f3 / fDensity));
                                java.lang.Object objectField3 = de.robv.android.xposed.XposedHelpers.getObjectField(obj2, com.tamer.qq.hooks.ThumbScale.FIELD_THUMB_DP);
                                de.robv.android.xposed.XposedHelpers.setObjectField(obj2, com.tamer.qq.hooks.ThumbScale.FIELD_THUMB_DP, clsFindClass4.getConstructor(java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Integer.TYPE).newInstance(java.lang.Integer.valueOf((int) f2), java.lang.Integer.valueOf((int) f2), java.lang.Integer.valueOf((int) fMax), java.lang.Integer.valueOf((int) fMax)));
                                com.tamer.qq.hooks.ThumbScale.sSavedDp.set(new java.lang.Object[]{obj2, objectField3});
                                if (com.tamer.qq.hooks.ThumbScale.sBoxLogged.compareAndSet(false, true)) {
                                    com.tamer.qq.hooks.HookUtil.log("ThumbScale box: main pic [" + ((int) f2) + ".." + ((int) fMax) + "]dp (max " + java.lang.Math.round(fMax * fDensity) + "px gif=" + z2 + ") armed");
                                }
                            }
                        }
                    } catch (java.lang.Throwable th4) {
                        com.tamer.qq.hooks.ThumbScale.sSavedDp.set(null);
                        if (com.tamer.qq.hooks.ThumbScale.sBoxLogged.compareAndSet(false, true)) {
                            com.tamer.qq.hooks.HookUtil.log("ThumbScale box skip: " + th4);
                        }
                    }
                }

                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    com.tamer.qq.hooks.ThumbScale.sUseRaw.set(null);
                    java.lang.Object[] objArr = (java.lang.Object[]) com.tamer.qq.hooks.ThumbScale.sSavedDp.get();
                    if (objArr != null) {
                        com.tamer.qq.hooks.ThumbScale.sSavedDp.set(null);
                        try {
                            de.robv.android.xposed.XposedHelpers.setObjectField(objArr[0], com.tamer.qq.hooks.ThumbScale.FIELD_THUMB_DP, objArr[1]);
                        } catch (java.lang.Throwable th2) {
                        }
                    }
                }
            }});
            com.tamer.qq.hooks.HookUtil.log("hooked adtw#a(Context,MessageForPic,ChatThumbView,int[])");
        } catch (java.lang.Throwable th2) {
            com.tamer.qq.hooks.HookUtil.log("ThumbScale box hook FAILED: " + th2);
        }
        try {
            final java.lang.Class clsFindClass5 = de.robv.android.xposed.XposedHelpers.findClass(CLASS_CHAT_THUMB, classLoader);
            de.robv.android.xposed.XposedHelpers.findClass(CLASS_MSG_PIC, classLoader);
            com.tamer.qq.hooks.HookUtil.tryHook(classLoader, "android.view.View", "setLayoutParams", new java.lang.Object[]{android.view.ViewGroup.LayoutParams.class}, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ThumbScale.5
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        if (methodHookParam.thisObject instanceof android.view.View) {
                            android.view.View view = (android.view.View) methodHookParam.thisObject;
                            if (clsFindClass5.isInstance(view)) {
                                if (com.tamer.qq.hooks.ThumbScale.sQuoteEntry.compareAndSet(false, true)) {
                                    com.tamer.qq.hooks.HookUtil.log("ThumbScale quote clamp: ChatThumbView write seen, id=" + view.getId());
                                }
                                if (view.getId() != com.tamer.qq.hooks.ThumbScale.ID_MAIN_PIC && (methodHookParam.args[0] instanceof android.view.ViewGroup.LayoutParams)) {
                                    java.lang.Object objCallMethod = null;
                                    try {
                                        objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(view, "getTag", new java.lang.Object[]{java.lang.Integer.valueOf(com.tamer.qq.hooks.ThumbScale.QUOTE_TAG_KEY)});
                                    } catch (java.lang.Throwable th3) {
                                    }
                                    com.tamer.qq.hooks.ThumbScale.clampQuote(view, objCallMethod, java.lang.Math.round(com.tamer.qq.hooks.ThumbScale.maxDp(f, com.tamer.qq.hooks.ThumbScale.density(classLoader)) * com.tamer.qq.hooks.ThumbScale.density(classLoader)));
                                }
                            }
                        }
                    } catch (java.lang.Throwable th4) {
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("hooked View#setLayoutParams (ChatThumbView quote clamp)");
            com.tamer.qq.hooks.HookUtil.tryHook(classLoader, "android.view.View", "setTag", new java.lang.Object[]{java.lang.Integer.TYPE, java.lang.Object.class}, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ThumbScale.6
                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        if ((methodHookParam.args[0] instanceof java.lang.Integer) && ((java.lang.Integer) methodHookParam.args[0]).intValue() == com.tamer.qq.hooks.ThumbScale.QUOTE_TAG_KEY && (methodHookParam.thisObject instanceof android.view.View)) {
                            android.view.View view = (android.view.View) methodHookParam.thisObject;
                            if (clsFindClass5.isInstance(view) && view.getId() != com.tamer.qq.hooks.ThumbScale.ID_MAIN_PIC) {
                                com.tamer.qq.hooks.ThumbScale.clampQuote(view, methodHookParam.args[1], java.lang.Math.round(com.tamer.qq.hooks.ThumbScale.maxDp(f, com.tamer.qq.hooks.ThumbScale.density(classLoader)) * com.tamer.qq.hooks.ThumbScale.density(classLoader)));
                            }
                        }
                    } catch (java.lang.Throwable th3) {
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("hooked View#setTag (ChatThumbView quote refit)");
        } catch (java.lang.Throwable th3) {
            com.tamer.qq.hooks.HookUtil.log("ThumbScale quote hook FAILED: " + th3);
        }
    }

    static boolean decideUseRaw(java.lang.Object obj, boolean z) {
        try {
            int intField = de.robv.android.xposed.XposedHelpers.getIntField(obj, FIELD_IMAGE_TYPE);
            if (intField == 3 || intField == 2000) {
                return true;
            }
        } catch (java.lang.Throwable th) {
        }
        if (z) {
            try {
                java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, FIELD_RAW_URL);
                return (objectField instanceof java.lang.String) && ((java.lang.String) objectField).length() > 0;
            } catch (java.lang.Throwable th2) {
            }
        }
        return false;
    }

    static void setUseRawForPrefetch(boolean z) {
        sPrefetchRaw.set(java.lang.Boolean.valueOf(z));
    }

    static void clearUseRawForPrefetch() {
        sPrefetchRaw.set(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void clampQuote(android.view.View view, java.lang.Object obj, int i) {
        int intField;
        int intField2;
        int i2;
        int iRound;
        int iRound2;
        if (i > 0) {
            try {
                android.view.ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                if (layoutParams != null && layoutParams.width > 0 && layoutParams.height > 0) {
                    if (layoutParams.width > i || layoutParams.height > i) {
                        if (obj != null) {
                            try {
                                intField = de.robv.android.xposed.XposedHelpers.getIntField(obj, "width");
                            } catch (java.lang.Throwable th) {
                                intField = 0;
                            }
                            try {
                                intField2 = de.robv.android.xposed.XposedHelpers.getIntField(obj, "height");
                                i2 = intField;
                            } catch (java.lang.Throwable th2) {
                                intField2 = 0;
                                i2 = intField;
                            }
                        } else {
                            intField2 = 0;
                            i2 = 0;
                        }
                        if (i2 > 0 && intField2 > 0) {
                            double dMin = java.lang.Math.min(java.lang.Math.min(((double) i) / ((double) i2), ((double) i) / ((double) intField2)), 1.0d);
                            iRound = (int) java.lang.Math.round(((double) i2) * dMin);
                            iRound2 = (int) java.lang.Math.round(dMin * ((double) intField2));
                        } else if (layoutParams.width >= layoutParams.height) {
                            iRound2 = (int) ((((long) i) * ((long) layoutParams.height)) / ((long) layoutParams.width));
                            iRound = i;
                        } else {
                            iRound = (int) ((((long) i) * ((long) layoutParams.width)) / ((long) layoutParams.height));
                            iRound2 = i;
                        }
                        if (iRound < 100) {
                            iRound = 100;
                        }
                        int i3 = iRound2 >= 100 ? iRound2 : 100;
                        if (java.lang.Math.abs(iRound - layoutParams.width) >= 4 || java.lang.Math.abs(i3 - layoutParams.height) >= 4) {
                            layoutParams.width = iRound;
                            layoutParams.height = i3;
                            view.setLayoutParams(layoutParams);
                            if (sQuoteLogged.compareAndSet(false, true)) {
                                com.tamer.qq.hooks.HookUtil.log("ThumbScale quote: " + iRound + "x" + i3 + "px (img " + i2 + "x" + intField2 + ")");
                            }
                        }
                    }
                }
            } catch (java.lang.Throwable th3) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static float density(java.lang.ClassLoader classLoader) {
        try {
            java.lang.Object objCallStaticMethod = de.robv.android.xposed.XposedHelpers.callStaticMethod(de.robv.android.xposed.XposedHelpers.findClass(CLASS_APP, classLoader), "getContext", new java.lang.Object[0]);
            if (objCallStaticMethod == null) {
                return -1.0f;
            }
            return de.robv.android.xposed.XposedHelpers.getFloatField(de.robv.android.xposed.XposedHelpers.callMethod(de.robv.android.xposed.XposedHelpers.callMethod(objCallStaticMethod, "getResources", new java.lang.Object[0]), "getDisplayMetrics", new java.lang.Object[0]), "density");
        } catch (java.lang.Throwable th) {
            return -1.0f;
        }
    }

    private ThumbScale() {
    }
}
