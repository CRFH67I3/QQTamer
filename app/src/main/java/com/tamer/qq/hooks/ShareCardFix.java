package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class ShareCardFix {
    private static final boolean ARK_FIX = true;
    private static final boolean ARK_IMG = true;
    private static final int FAIL_ICON_ID = 2131375053;
    private static final int FAIL_TEXT_ID = 2131375061;
    private static boolean LOG_DETAIL;
    private static final boolean MUTATE = false;
    private static java.lang.reflect.Method sAddRow;
    private static java.lang.reflect.Method sArkLaunch;
    private static java.lang.reflect.Method sArkWeb;
    private static java.lang.Class<?> sAxrg;
    private static java.lang.reflect.Field sExcField;
    private static java.lang.reflect.Method sFactoryByLayout;
    private static java.lang.reflect.Method sFactoryByTag;
    private static java.lang.reflect.Method sKidCount;
    private static java.lang.reflect.Method sMaxLinesGet;
    private static java.lang.reflect.Method sMaxLinesSet;
    private static java.lang.reflect.Method sParseBin;
    private static java.lang.reflect.Method sParseXml;
    private static java.lang.reflect.Field sRowListField;
    private static java.lang.reflect.Method sSetVisible;
    private static final java.util.concurrent.atomic.AtomicInteger HIT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger DUMP = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger VIEW = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger EXC = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger RESCUE = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger BIND = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger BINDALIVE = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger ARK = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger ARKDUMP = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger ARKTAP = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger ARKLINK = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger WOULD = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger ARKIMG = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger ARKLOG = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger ARKSHOW = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.lang.ThreadLocal<java.lang.String> PENDING = new java.lang.ThreadLocal<>();
    private static final java.util.LinkedHashMap<java.lang.String, java.lang.Object> sCovers = new java.util.LinkedHashMap<java.lang.String, java.lang.Object>(4, 0.75f, true) { // from class: com.tamer.qq.hooks.ShareCardFix.1
        @Override // java.util.LinkedHashMap
        protected boolean removeEldestEntry(java.util.Map.Entry<java.lang.String, java.lang.Object> entry) {
            return size() > 4;
        }
    };
    private static final java.util.WeakHashMap<android.view.View, java.lang.String> sSlotUrl = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<java.lang.Object, java.lang.Boolean> sArkTagged = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<java.lang.Object, java.lang.Boolean> sArkSeen = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<java.lang.Object, java.lang.Boolean> sTried = new java.util.WeakHashMap<>();

    /* JADX INFO: Access modifiers changed from: private */
    public static void dbg(java.lang.String str) {
        if (LOG_DETAIL) {
            com.tamer.qq.hooks.HookUtil.log(str);
        }
    }

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        boolean z = false;
        if (qQConfig != null && qQConfig.get(com.tamer.qq.QQConfig.KEY_SHAREFIX_LOG, false)) {
            z = true;
        }
        LOG_DETAIL = z;
        hookBind(classLoader);
        hookView(classLoader);
        hookArk(classLoader);
        hookArkClick(classLoader);
    }

    private static void hookArk(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] methods = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.activity.aio.item.ArkAppView", classLoader).getMethods();
            int length = methods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = methods[i];
                if ("onLoadFailed".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 3 && parameterTypes[0] == java.lang.String.class && parameterTypes[1] == java.lang.Integer.TYPE && parameterTypes[2] == java.lang.Boolean.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method == null) {
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix: ArkAppView.onLoadFailed not found");
                return;
            }
            method.setAccessible(true);
            sMaxLinesGet = android.widget.TextView.class.getMethod("getMaxLines", new java.lang.Class[0]);
            sMaxLinesSet = android.widget.TextView.class.getMethod("setMaxLines", java.lang.Integer.TYPE);
            sSetVisible = android.view.View.class.getMethod("setVisibility", java.lang.Integer.TYPE);
            de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareCardFix.2
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.String strArkCardText;
                    boolean z = false;
                    try {
                        com.tamer.qq.hooks.ShareCardFix.PENDING.remove();
                        int iIncrementAndGet = com.tamer.qq.hooks.ShareCardFix.ARK.incrementAndGet();
                        java.lang.Object objArkViewModel = com.tamer.qq.hooks.ShareCardFix.arkViewModel(methodHookParam.thisObject);
                        java.lang.Object objArkMessageOf = objArkViewModel == null ? null : com.tamer.qq.hooks.ShareCardFix.arkMessageOf(objArkViewModel);
                        if (com.tamer.qq.hooks.ShareCardFix.LOG_DETAIL && objArkMessageOf != null && com.tamer.qq.hooks.ShareCardFix.markArkSeen(objArkMessageOf)) {
                            z = true;
                        }
                        if (z) {
                            com.tamer.qq.hooks.ShareCardFix.dbg("sharefix ark fail#" + iIncrementAndGet + " code=" + methodHookParam.args[1] + " clickable=" + methodHookParam.args[2] + " txt=\"" + com.tamer.qq.hooks.ShareCardFix.clip((java.lang.String) methodHookParam.args[0]) + "\" msg=" + com.tamer.qq.hooks.ShareCardFix.arkMsgDump(objArkMessageOf));
                        }
                        if (objArkViewModel != null && objArkMessageOf != null && (strArkCardText = com.tamer.qq.hooks.ShareCardFix.arkCardText(objArkMessageOf)) != null) {
                            methodHookParam.args[0] = strArkCardText;
                            methodHookParam.args[2] = java.lang.Boolean.TRUE;
                            java.lang.String strArkPreviewUrl = com.tamer.qq.hooks.ShareCardFix.arkPreviewUrl(objArkMessageOf);
                            java.lang.ThreadLocal threadLocal = com.tamer.qq.hooks.ShareCardFix.PENDING;
                            if (strArkPreviewUrl == null) {
                                strArkPreviewUrl = "";
                            }
                            threadLocal.set(strArkPreviewUrl);
                            synchronized (com.tamer.qq.hooks.ShareCardFix.sArkTagged) {
                                com.tamer.qq.hooks.ShareCardFix.sArkTagged.put(objArkViewModel, java.lang.Boolean.TRUE);
                            }
                            if (z) {
                                com.tamer.qq.hooks.ShareCardFix.dbg("sharefix ark card#" + iIncrementAndGet + " text=" + com.tamer.qq.hooks.ShareCardFix.line(strArkCardText));
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        if (com.tamer.qq.hooks.ShareCardFix.ARK.get() <= 2) {
                            com.tamer.qq.hooks.HookUtil.log("sharefix ark ex: " + th);
                        }
                    }
                }

                protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.String str = (java.lang.String) com.tamer.qq.hooks.ShareCardFix.PENDING.get();
                    com.tamer.qq.hooks.ShareCardFix.PENDING.remove();
                    if (str != null && com.tamer.qq.hooks.ShareCardFix.sMaxLinesGet != null) {
                        java.lang.String str2 = str.isEmpty() ? null : str;
                        try {
                            java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(methodHookParam.thisObject, null, "ArkAppLoadLayout");
                            if (objFieldOfTyped != null) {
                                java.lang.reflect.Method method2 = android.view.View.class.getMethod("findViewById", java.lang.Integer.TYPE);
                                java.lang.Object objInvoke = method2.invoke(objFieldOfTyped, java.lang.Integer.valueOf(com.tamer.qq.hooks.ShareCardFix.FAIL_ICON_ID));
                                if (!(objInvoke instanceof android.view.View)) {
                                    if (com.tamer.qq.hooks.ShareCardFix.ARKLOG.get() < 3) {
                                        com.tamer.qq.hooks.HookUtil.log("sharefix cover no-slot: icon=" + (objInvoke == null ? "null" : objInvoke.getClass().getSimpleName()) + " hasUrl=" + (str2 != null));
                                    }
                                } else if (str2 != null) {
                                    com.tamer.qq.hooks.ShareCardFix.arkCover((android.view.View) objInvoke, str2);
                                } else {
                                    com.tamer.qq.hooks.ShareCardFix.sSetVisible.invoke(objInvoke, 8);
                                }
                                java.lang.Object objInvoke2 = method2.invoke(objFieldOfTyped, java.lang.Integer.valueOf(com.tamer.qq.hooks.ShareCardFix.FAIL_TEXT_ID));
                                if (objInvoke2 instanceof android.widget.TextView) {
                                    java.lang.Integer num = 1;
                                    if (num.equals(com.tamer.qq.hooks.ShareCardFix.sMaxLinesGet.invoke(objInvoke2, new java.lang.Object[0]))) {
                                        com.tamer.qq.hooks.ShareCardFix.sMaxLinesSet.invoke(objInvoke2, 3);
                                    }
                                    de.robv.android.xposed.XposedHelpers.callMethod(objInvoke2, "setGravity", new java.lang.Object[]{8388624});
                                }
                            }
                        } catch (java.lang.Throwable th) {
                        }
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix hook ok (ark)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix init failed (ark): " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object arkViewModel(java.lang.Object obj) {
        try {
            java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, "mViewImpl");
            if (objectField == null) {
                return null;
            }
            return de.robv.android.xposed.XposedHelpers.callMethod(objectField, "getViewModel", new java.lang.Object[0]);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object arkMessageOf(java.lang.Object obj) {
        java.lang.Object obj2;
        try {
            for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && superclass != java.lang.Object.class; superclass = superclass.getSuperclass()) {
                for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                    if (java.lang.ref.WeakReference.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        java.lang.Object obj3 = field.get(obj);
                        if (obj3 != null && (obj2 = ((java.lang.ref.WeakReference) obj3).get()) != null && obj2.getClass().getName().endsWith("MessageForArkApp")) {
                            return obj2;
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th) {
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String arkCardText(java.lang.Object obj) {
        java.lang.Object objField = field(obj, "ark_app_message");
        if (objField == null) {
            return null;
        }
        java.lang.String strFirstNonEmpty = firstNonEmpty(callStr(obj, "getTitle"), callStr(obj, "getMusicTitle"), strField(objField, "mSourceName"), strField(objField, "appDesc"), strField(objField, "compatibleText"));
        java.lang.String strFirstNonEmpty2 = firstNonEmpty(strField(objField, "appDesc"), strField(objField, "compatibleText"));
        java.lang.String strArkJumpUrl = arkJumpUrl(objField, obj);
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        java.lang.String[] strArr = {strFirstNonEmpty, strFirstNonEmpty2, strArkJumpUrl};
        int length = strArr.length;
        int i = 0;
        java.lang.String str = null;
        while (i < length) {
            java.lang.String str2 = strArr[i];
            if (str2 != null && !str2.isEmpty() && !str2.equals(str) && (str == null || !str.contains(str2))) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(str2.length() > 90 ? str2.substring(0, 90) + "…" : str2);
                str = str2;
            }
            i++;
            str = str;
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String arkJumpUrl(java.lang.Object obj, java.lang.Object obj2) {
        java.lang.String strFirstNonEmpty = firstNonEmpty(strField(obj, "mSourceUrl"), callStr(obj2, "getJumpUrl"));
        if (strFirstNonEmpty == null || strFirstNonEmpty.length() < 10) {
            return null;
        }
        return strFirstNonEmpty;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String arkPreviewUrl(java.lang.Object obj) {
        java.lang.String strCallStr = callStr(obj, "getPreview");
        if (strCallStr == null || !strCallStr.startsWith("http")) {
            return null;
        }
        return strCallStr;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void arkCover(final android.view.View view, final java.lang.String str) {
        java.lang.Object obj;
        if (ARKLOG.getAndIncrement() < 12) {
            com.tamer.qq.hooks.HookUtil.log("sharefix cover slot=" + view.getClass().getSimpleName() + "#" + java.lang.Integer.toHexString(java.lang.System.identityHashCode(view)) + " " + view.getWidth() + "x" + view.getHeight());
        }
        arkSetBg(view, null);
        synchronized (sSlotUrl) {
            sSlotUrl.put(view, str);
        }
        synchronized (sCovers) {
            obj = sCovers.get(str);
        }
        if (obj != null) {
            arkShow(view, str, obj);
        } else if (ARKIMG.incrementAndGet() > 24) {
            arkHide(view, str);
        } else {
            new java.lang.Thread(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.ShareCardFix.3
                @Override // java.lang.Runnable
                public void run() {
                    final java.lang.Object objArkFetch = com.tamer.qq.hooks.ShareCardFix.arkFetch(str);
                    if (com.tamer.qq.hooks.ShareCardFix.ARKLOG.get() < 24) {
                        com.tamer.qq.hooks.HookUtil.log("sharefix cover fetch " + (objArkFetch == null ? "fail" : "ok"));
                    }
                    if (objArkFetch != null) {
                        synchronized (com.tamer.qq.hooks.ShareCardFix.sCovers) {
                            com.tamer.qq.hooks.ShareCardFix.sCovers.put(str, objArkFetch);
                        }
                    }
                    view.post(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.ShareCardFix.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (str.equals(com.tamer.qq.hooks.ShareCardFix.slotUrl(view))) {
                                if (objArkFetch == null) {
                                    com.tamer.qq.hooks.ShareCardFix.arkHide(view, str);
                                } else {
                                    com.tamer.qq.hooks.ShareCardFix.arkShow(view, str, objArkFetch);
                                }
                            }
                        }
                    });
                }
            }, "qqtamer-arkimg").start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void arkShow(android.view.View view, java.lang.String str, java.lang.Object obj) {
        java.lang.Object objArkCropTo = arkCropTo(view, obj);
        java.lang.Object objArkDrawable = arkDrawable(view, objArkCropTo);
        if (objArkDrawable == null) {
            if (ARKSHOW.get() < 12) {
                com.tamer.qq.hooks.HookUtil.log("sharefix cover show#" + java.lang.Integer.toHexString(view.hashCode()) + " no-drawable bmp=" + (objArkCropTo == null ? "null" : objArkCropTo.getClass().getSimpleName()));
            }
            arkHide(view, str);
            return;
        }
        arkSetBg(view, objArkDrawable);
        view.setVisibility(0);
        if (ARKSHOW.getAndIncrement() < 12) {
            int[] iArr = new int[2];
            view.getLocationOnScreen(iArr);
            com.tamer.qq.hooks.HookUtil.log("sharefix cover show#" + java.lang.Integer.toHexString(view.hashCode()) + " at=" + iArr[0] + "," + iArr[1] + " " + view.getWidth() + "x" + view.getHeight() + " d=" + objArkDrawable.getClass().getSimpleName());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void arkHide(android.view.View view, java.lang.String str) {
        if (str.equals(slotUrl(view))) {
            view.setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String slotUrl(android.view.View view) {
        java.lang.String str;
        synchronized (sSlotUrl) {
            str = sSlotUrl.get(view);
        }
        return str;
    }

    private static void arkSetBg(android.view.View view, java.lang.Object obj) {
        try {
            for (java.lang.reflect.Method method : android.view.View.class.getMethods()) {
                java.lang.String name = method.getName();
                if (method.getParameterTypes().length == 1 && (name.equals("setBackgroundDrawable") || name.equals("setBackground"))) {
                    method.invoke(view, obj);
                    return;
                }
            }
        } catch (java.lang.Throwable th) {
        }
    }

    private static java.lang.Object arkDrawable(android.view.View view, java.lang.Object obj) {
        try {
            return java.lang.Class.forName("android.graphics.drawable.BitmapDrawable").getConstructor(android.content.res.Resources.class, obj.getClass()).newInstance(view.getResources(), obj);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object arkFetch(java.lang.String str) {
        java.io.InputStream inputStream = null;
        try {
            java.net.HttpURLConnection httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            httpURLConnection.setConnectTimeout(6000);
            httpURLConnection.setReadTimeout(6000);
            httpURLConnection.setRequestProperty("User-Agent", "MQQBrowser/26.0");
            if (httpURLConnection.getResponseCode() != 200) {
                return null;
            }
            inputStream = httpURLConnection.getInputStream();
            java.io.ByteArrayOutputStream byteArrayOutputStream = new java.io.ByteArrayOutputStream();
            byte[] bArr = new byte[8192];
            int i = 0;
            int i2;
            while ((i2 = inputStream.read(bArr)) > 0) {
                byteArrayOutputStream.write(bArr, 0, i2);
                i += i2;
                if (i > 1048576) {
                    return null;
                }
            }
            return arkShrink(java.lang.Class.forName("android.graphics.BitmapFactory")
                    .getMethod("decodeStream", java.io.InputStream.class)
                    .invoke(null, new java.io.ByteArrayInputStream(byteArrayOutputStream.toByteArray())));
        } catch (java.lang.Throwable th) {
            return null;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (java.lang.Throwable th2) {
                }
            }
        }
    }

    private static java.lang.Object arkShrink(java.lang.Object obj) {
        try {
            java.lang.Class<?> cls = obj.getClass();
            int iIntValue = ((java.lang.Integer) cls.getMethod("getWidth", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0])).intValue();
            int iIntValue2 = ((java.lang.Integer) cls.getMethod("getHeight", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0])).intValue();
            int iMax = java.lang.Math.max(iIntValue, iIntValue2);
            if (iIntValue > 0 && iIntValue2 > 0 && iMax > 384) {
                int iCeil = (int) java.lang.Math.ceil(((double) iMax) / 384.0d);
                return arkScale(cls, obj, iIntValue / iCeil, iIntValue2 / iCeil);
            }
            return obj;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.Object arkCropTo(android.view.View view, java.lang.Object obj) {
        int iRound;
        try {
            int width = view.getWidth();
            int height = view.getHeight();
            if (width > 0 && height > 0) {
                java.lang.Class<?> cls = obj.getClass();
                int iIntValue = ((java.lang.Integer) cls.getMethod("getWidth", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0])).intValue();
                int iIntValue2 = ((java.lang.Integer) cls.getMethod("getHeight", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0])).intValue();
                if (iIntValue > 0 && iIntValue2 > 0) {
                    int iRound2 = java.lang.Math.round(iIntValue * (height / width));
                    if (iRound2 > iIntValue2) {
                        iRound = java.lang.Math.round(iIntValue2 * (width / height));
                        iRound2 = iIntValue2;
                    } else {
                        iRound = iIntValue;
                    }
                    return arkScale(cls, cls.getMethod("createBitmap", cls, java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Integer.TYPE).invoke(null, obj, java.lang.Integer.valueOf((iIntValue - iRound) / 2), java.lang.Integer.valueOf((iIntValue2 - iRound2) / 2), java.lang.Integer.valueOf(iRound), java.lang.Integer.valueOf(iRound2)), width, height);
                }
                return obj;
            }
            return obj;
        } catch (java.lang.Throwable th) {
            return obj;
        }
    }

    private static java.lang.Object arkScale(java.lang.Class<?> cls, java.lang.Object obj, int i, int i2) throws java.lang.Exception {
        return cls.getMethod("createScaledBitmap", cls, java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.Boolean.TYPE).invoke(null, obj, java.lang.Integer.valueOf(i), java.lang.Integer.valueOf(i2), true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String arkMsgDump(java.lang.Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            java.lang.Object objField = field(obj, "ark_app_message");
            if (objField == null) {
                return "ark_app_message=null";
            }
            java.lang.String strStrField = strField(objField, "metaList");
            return "appId=" + strField(objField, "appId") + " app=" + strField(objField, "appName") + "/" + strField(objField, "appView") + " title=\"" + clip(callStr(obj, "getTitle")) + "\" preview=\"" + clip(callStr(obj, "getPreview")) + "\" desc=\"" + clip(strField(objField, "appDesc")) + "\" src=\"" + clip(strField(objField, "mSourceName")) + "\" url=\"" + clip(strField(objField, "mSourceUrl")) + "\" jump=\"" + clip(callStr(obj, "getJumpUrl")) + "\" act=\"" + clip(strField(objField, "mSourceActionData")) + "\" compat=\"" + clip(strField(objField, "compatibleText")) + "\" metaLen=" + (strStrField == null ? 0 : strStrField.length());
        } catch (java.lang.Throwable th) {
            return "ex:" + th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean markArkSeen(java.lang.Object obj) {
        synchronized (sArkSeen) {
            if (sArkSeen.containsKey(obj)) {
                return false;
            }
            if (ARKDUMP.incrementAndGet() > 12) {
                return false;
            }
            sArkSeen.put(obj, java.lang.Boolean.TRUE);
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String line(java.lang.String str) {
        return str == null ? "null" : str.replace('\n', (char) 166);
    }

    private static java.lang.String firstNonEmpty(java.lang.String... strArr) {
        for (java.lang.String str : strArr) {
            if (str != null && !str.isEmpty()) {
                return str;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object field(java.lang.Object obj, java.lang.String str) {
        try {
            return de.robv.android.xposed.XposedHelpers.getObjectField(obj, str);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.String callStr(java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.Object objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(obj, str, new java.lang.Object[0]);
            if (objCallMethod instanceof java.lang.String) {
                return (java.lang.String) objCallMethod;
            }
            return null;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static void hookArkClick(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            for (java.lang.reflect.Method method2 : de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.data.MessageForArkApp", classLoader).getDeclaredMethods()) {
                java.lang.Class<?>[] parameterTypes = method2.getParameterTypes();
                if (method2.getReturnType() == java.lang.Boolean.TYPE) {
                    if ("clickAppMsg".equals(method2.getName()) && parameterTypes.length == 5 && parameterTypes[0] == android.content.Context.class && parameterTypes[1] == java.lang.String.class && parameterTypes[2] == java.lang.String.class && parameterTypes[3] == java.lang.String.class) {
                        method2.setAccessible(true);
                        sArkLaunch = method2;
                    } else if ("clickWebMsg".equals(method2.getName()) && parameterTypes.length == 3 && parameterTypes[0] == android.content.Context.class && parameterTypes[1] == java.lang.String.class && parameterTypes[2] == java.lang.String.class) {
                        method2.setAccessible(true);
                        sArkWeb = method2;
                    }
                }
            }
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.ark.ArkViewModelBase", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if ("reinitArkContainer".equals(method.getName()) && method.getParameterTypes().length == 0) {
                    break;
                } else {
                    i++;
                }
            }
            if (method == null || (sArkLaunch == null && sArkWeb == null)) {
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix: ark click anchor missing reinit=" + (method != null) + " launch=" + (sArkLaunch != null) + " web=" + (sArkWeb != null));
            } else {
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareCardFix.4
                    protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        boolean zContainsKey;
                        java.lang.Object obj = methodHookParam.thisObject;
                        synchronized (com.tamer.qq.hooks.ShareCardFix.sArkTagged) {
                            zContainsKey = com.tamer.qq.hooks.ShareCardFix.sArkTagged.containsKey(obj);
                        }
                        if (zContainsKey) {
                            try {
                                java.lang.Object objArkMessageOf = com.tamer.qq.hooks.ShareCardFix.arkMessageOf(obj);
                                java.lang.Object objField = objArkMessageOf == null ? null : com.tamer.qq.hooks.ShareCardFix.field(objArkMessageOf, "ark_app_message");
                                java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, "mViewImpl");
                                java.lang.Object objCallMethod = objectField != null ? de.robv.android.xposed.XposedHelpers.callMethod(objectField, "getView", new java.lang.Object[0]) : null;
                                if (objField != null && (objCallMethod instanceof android.view.View)) {
                                    android.content.Context context = ((android.view.View) objCallMethod).getContext();
                                    java.lang.String strArkJumpUrl = com.tamer.qq.hooks.ShareCardFix.arkJumpUrl(objField, objArkMessageOf);
                                    int iIncrementAndGet = com.tamer.qq.hooks.ShareCardFix.ARKTAP.incrementAndGet();
                                    int iArkLaunch = com.tamer.qq.hooks.ShareCardFix.arkLaunch(objArkMessageOf, objField, context, strArkJumpUrl);
                                    com.tamer.qq.hooks.HookUtil.log("sharefix ark tap#" + iIncrementAndGet + " via=" + iArkLaunch + " hasUrl=" + (strArkJumpUrl != null));
                                    if (com.tamer.qq.hooks.ShareCardFix.LOG_DETAIL) {
                                        com.tamer.qq.hooks.HookUtil.log("sharefix ark tap#" + iIncrementAndGet + " app=" + com.tamer.qq.hooks.ShareCardFix.strField(objField, "appName") + " url=\"" + com.tamer.qq.hooks.ShareCardFix.clip(strArkJumpUrl) + "\" act=\"" + com.tamer.qq.hooks.ShareCardFix.clip(com.tamer.qq.hooks.ShareCardFix.strField(objField, "mSourceActionData")) + "\"");
                                    }
                                    if (iArkLaunch != 0) {
                                        methodHookParam.setResult((java.lang.Object) null);
                                    }
                                }
                            } catch (java.lang.Throwable th) {
                                if (com.tamer.qq.hooks.ShareCardFix.ARKTAP.get() <= 2) {
                                    com.tamer.qq.hooks.HookUtil.log("sharefix ark tap ex: " + th);
                                }
                            }
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix hook ok (ark tap)");
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix init failed (ark tap): " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int arkLaunch(java.lang.Object obj, java.lang.Object obj2, android.content.Context context, java.lang.String str) {
        if (str != null && arkOpenAppLink(context, str)) {
            return 1;
        }
        java.lang.String strStrField = strField(obj2, "mSourceActionData");
        if (str != null && strStrField != null && !strStrField.isEmpty()) {
            try {
                if (java.lang.Boolean.TRUE.equals(sArkLaunch.invoke(obj, context, str, strStrField, strField(obj2, "mSource_A_ActionData"), runtime(obj.getClass().getClassLoader())))) {
                    return 2;
                }
            } catch (java.lang.Throwable th) {
            }
        }
        try {
            if (sArkWeb == null || str == null) {
                return 0;
            }
            return java.lang.Boolean.TRUE.equals(sArkWeb.invoke(obj, context, str, strField(obj2, "mSourceName"))) ? 3 : 0;
        } catch (java.lang.Throwable th2) {
            return 0;
        }
    }

    private static boolean arkOpenAppLink(android.content.Context context, java.lang.String str) {
        try {
            android.content.pm.PackageManager packageManager = context.getPackageManager();
            android.content.Intent intentWebIntent = webIntent(str);
            java.lang.reflect.Method method = android.content.pm.PackageManager.class.getMethod("queryIntentActivities", android.content.Intent.class, java.lang.Integer.TYPE);
            java.lang.Object objInvoke = method.invoke(packageManager, intentWebIntent, 0);
            java.util.HashSet hashSet = new java.util.HashSet();
            arkCollect(hashSet, method.invoke(packageManager, webIntent("https://example.com/"), 0));
            if (ARKLINK.get() <= 6) {
                dbg("sharefix arklink n=" + (objInvoke instanceof java.util.List ? ((java.util.List) objInvoke).size() : -1) + " web=" + hashSet + " url=\"" + clip(str) + "\"");
                ARKLINK.incrementAndGet();
            }
            if (!(objInvoke instanceof java.util.List)) {
                return false;
            }
            java.util.Iterator it = ((java.util.List) objInvoke).iterator();
            while (it.hasNext()) {
                java.lang.String[] strArrArkActivity = arkActivity(it.next());
                if (strArrArkActivity != null && !hashSet.contains(strArrArkActivity[0]) && !strArrArkActivity[0].equals(context.getPackageName())) {
                    intentWebIntent.setClassName(strArrArkActivity[0], strArrArkActivity[1]);
                    context.startActivity(intentWebIntent);
                    dbg("sharefix arklink pick " + strArrArkActivity[0] + "/" + strArrArkActivity[1]);
                    return true;
                }
            }
            return false;
        } catch (java.lang.Throwable th) {
            return false;
        }
    }

    private static java.lang.String[] arkActivity(java.lang.Object obj) {
        java.lang.Object obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            try {
                obj2 = obj.getClass().getField("activityInfo").get(obj);
            } catch (java.lang.Throwable th) {
                return null;
            }
        }
        if (obj2 == null) {
            return null;
        }
        try {
            java.lang.String str = (java.lang.String) obj2.getClass().getField("packageName").get(obj2);
            java.lang.String str2 = (java.lang.String) obj2.getClass().getField("name").get(obj2);
            return (str == null || str2 == null) ? null : new java.lang.String[]{str, str2};
        } catch (java.lang.Throwable th2) {
            return null;
        }
    }

    private static void arkCollect(java.util.Set<java.lang.String> set, java.lang.Object obj) {
        if (obj instanceof java.util.List) {
            java.util.Iterator it = ((java.util.List) obj).iterator();
            while (it.hasNext()) {
                java.lang.String[] strArrArkActivity = arkActivity(it.next());
                if (strArrArkActivity != null) {
                    set.add(strArrArkActivity[0]);
                }
            }
        }
    }

    private static android.content.Intent webIntent(java.lang.String str) {
        android.content.Intent intent = new android.content.Intent("android.intent.action.VIEW", android.net.Uri.parse(str));
        try {
            android.content.Intent.class.getMethod("addCategory", java.lang.String.class).invoke(intent, "android.intent.category.BROWSABLE");
        } catch (java.lang.Throwable th) {
        }
        intent.addFlags(268435456);
        return intent;
    }

    private static java.lang.Object runtime(java.lang.ClassLoader classLoader) {
        try {
            java.lang.Object obj = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.common.app.BaseApplicationImpl", classLoader).getField("sApplication").get(null);
            if (obj == null) {
                return null;
            }
            return de.robv.android.xposed.XposedHelpers.callMethod(obj, "getRuntime", new java.lang.Object[0]);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static void hookBind(java.lang.ClassLoader classLoader) {
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.activity.aio.item.StructingMsgItemBuilder", classLoader);
            for (java.lang.reflect.Method method : de.robv.android.xposed.XposedHelpers.findClass("axrr", classLoader).getDeclaredMethods()) {
                if (!method.isBridge() && !method.isSynthetic() && "a".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (java.lang.reflect.Modifier.isStatic(method.getModifiers())) {
                        if (parameterTypes.length == 1 && parameterTypes[0] == byte[].class) {
                            sParseBin = method;
                        } else if (parameterTypes.length == 2 && parameterTypes[0] == byte[].class && parameterTypes[1] == java.lang.Integer.TYPE) {
                            sParseXml = method;
                        }
                    }
                }
            }
            if (sParseBin != null) {
                sParseBin.setAccessible(true);
            }
            if (sParseXml != null) {
                sParseXml.setAccessible(true);
            }
            java.lang.reflect.Method[] declaredMethods = clsFindClass.getDeclaredMethods();
            java.lang.reflect.Method method2 = null;
            java.lang.reflect.Method method3 = null;
            for (java.lang.reflect.Method method4 : declaredMethods) {
                if (!method4.isBridge() && !method4.isSynthetic()) {
                    java.lang.Class<?>[] parameterTypes2 = method4.getParameterTypes();
                    if (method4.getReturnType() == android.view.View.class) {
                        if (parameterTypes2.length == 5 && parameterTypes2[2] == android.view.View.class && parameterTypes2[3].getName().contains("BaseChatItemLayout") && "com.tencent.mobileqq.data.ChatMessage".equals(parameterTypes2[0].getName())) {
                            method3 = method4;
                        } else if (parameterTypes2.length == 6 && parameterTypes2[0] == java.lang.Integer.TYPE && parameterTypes2[1] == java.lang.Integer.TYPE && parameterTypes2[3] == android.view.View.class && parameterTypes2[4] == android.view.ViewGroup.class && "com.tencent.mobileqq.data.ChatMessage".equals(parameterTypes2[2].getName())) {
                            method2 = method4;
                        }
                    }
                }
            }
            if (method3 == null && method2 == null) {
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix: bind method not found");
            } else {
                int iHookBindMethod = method3 != null ? hookBindMethod(method3, 0) + 0 : 0;
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix hook ok (bind x" + (method2 != null ? hookBindMethod(method2, 2) + iHookBindMethod : iHookBindMethod) + ", parse=" + (sParseBin != null) + "/" + (sParseXml != null) + ")");
            }
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix init failed (bind): " + th);
        }
    }

    private static int hookBindMethod(java.lang.reflect.Method method, final int i) {
        try {
            method.setAccessible(true);
            de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareCardFix.5
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        com.tamer.qq.hooks.ShareCardFix.rescueForBind(methodHookParam.args[i]);
                    } catch (java.lang.Throwable th) {
                        if (com.tamer.qq.hooks.ShareCardFix.BIND.get() <= 3) {
                            com.tamer.qq.hooks.HookUtil.log("sharefix bind ex: " + th);
                        }
                    }
                }
            });
            return 1;
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix bind hook failed " + method.getName() + ": " + th);
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void rescueForBind(java.lang.Object obj) {
        if (obj != null) {
            java.lang.Object field = getField(obj, "structingMsg");
            java.lang.Object field2 = getField(obj, "msgData");
            byte[] bArr = field2 instanceof byte[] ? (byte[]) field2 : null;
            if (field != null) {
                if (BINDALIVE.incrementAndGet() <= 3) {
                    com.tamer.qq.hooks.HookUtil.log("sharefix bind alive " + simple(obj) + " -> " + simple(field) + " svc=" + numField(field, "mMsgServiceID") + " items=" + rowCount(field) + " exc=" + excFlag(field));
                    if (LOG_DETAIL) {
                        com.tamer.qq.hooks.HookUtil.log("sharefix bind alive brief=\"" + clip(strField(field, "mMsgBrief")) + "\"");
                    }
                }
                rescueForView(field);
                return;
            }
            int length = bArr == null ? -1 : bArr.length;
            if (BIND.incrementAndGet() <= 12) {
                com.tamer.qq.hooks.HookUtil.log("sharefix bind#" + BIND.get() + " " + simple(obj) + " struct=null blob=" + length + " msgtype=" + numField(obj, "msgtype") + " origtype=" + numField(obj, "origMsgType") + " subtype=" + numField(obj, "subMsgType") + " extraflag=" + numField(obj, "extraflag") + " issend=" + numField(obj, "issend") + " rooptype=" + numField(obj, "rooptype"));
                if (LOG_DETAIL) {
                    com.tamer.qq.hooks.HookUtil.log("sharefix bind#" + BIND.get() + " summ=\"" + clip(strField(obj, "msg")) + "\" head=" + blobHead(bArr));
                }
            }
            if (bArr != null && bArr.length >= 2) {
                synchronized (sTried) {
                    if (!sTried.containsKey(obj)) {
                        sTried.put(obj, java.lang.Boolean.TRUE);
                        java.lang.Object objCallParse = callParse(sParseBin, bArr, null);
                        java.lang.String str = "bin";
                        if (objCallParse == null) {
                            objCallParse = callParse(sParseXml, bArr, 0);
                            str = "xml";
                        }
                        if (objCallParse == null) {
                            if (RESCUE.get() <= 8) {
                                com.tamer.qq.hooks.HookUtil.log("sharefix: reparse gave null (bin+xml both failed)");
                            }
                        } else {
                            try {
                                de.robv.android.xposed.XposedHelpers.setObjectField(obj, "structingMsg", objCallParse);
                                rescueForView(objCallParse);
                                com.tamer.qq.hooks.HookUtil.log("sharefix: bind reparsed via " + str + " -> " + simple(objCallParse) + " svc=" + numField(objCallParse, "mMsgServiceID") + " items=" + rowCount(objCallParse) + " exc=" + excFlag(objCallParse));
                                if (LOG_DETAIL) {
                                    com.tamer.qq.hooks.HookUtil.log("sharefix: bind reparsed brief=\"" + clip(strField(objCallParse, "mMsgBrief")) + "\"");
                                }
                            } catch (java.lang.Throwable th) {
                                com.tamer.qq.hooks.HookUtil.log("sharefix: set structingMsg failed " + th);
                            }
                        }
                    }
                }
            }
        }
    }

    private static java.lang.Object callParse(java.lang.reflect.Method method, byte[] bArr, java.lang.Integer num) {
        java.lang.Object objInvoke = null;
        if (method != null) {
            try {
                objInvoke = num == null ? method.invoke(null, bArr) : method.invoke(null, bArr, num);
            } catch (java.lang.Throwable th) {
            }
        }
        return objInvoke;
    }

    private static java.lang.String blobHead(byte[] bArr) {
        if (bArr == null) {
            return "-";
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        int iMin = java.lang.Math.min(bArr.length, 8);
        for (int i = 0; i < iMin; i++) {
            sb.append(java.lang.String.format("%02x", java.lang.Integer.valueOf(bArr[i] & 255)));
        }
        return ((java.lang.Object) sb) + (new java.lang.String(bArr, 0, java.lang.Math.min(bArr.length, 16)).trim().startsWith("<") ? " <xml>" : "");
    }

    private static java.lang.String excFlag(java.lang.Object obj) {
        java.lang.reflect.Field fieldExcField = excField(obj);
        if (fieldExcField == null) {
            return "?";
        }
        try {
            return java.lang.String.valueOf(fieldExcField.getBoolean(obj));
        } catch (java.lang.Throwable th) {
            return "?";
        }
    }

    private static java.lang.Object getField(java.lang.Object obj, java.lang.String str) {
        try {
            return de.robv.android.xposed.XposedHelpers.getObjectField(obj, str);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static void hookView(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.structmsg.StructMsgForGeneralShare", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if (!method.isBridge() && !method.isSynthetic() && "getView".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 4 && parameterTypes[0] == android.content.Context.class && parameterTypes[1] == android.view.View.class && parameterTypes[3] == android.os.Bundle.class && method.getReturnType() == android.view.View.class) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareCardFix.6
                    protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            com.tamer.qq.hooks.ShareCardFix.rescueForView(methodHookParam.thisObject);
                        } catch (java.lang.Throwable th) {
                            if (com.tamer.qq.hooks.ShareCardFix.VIEW.get() <= 3) {
                                com.tamer.qq.hooks.HookUtil.log("sharefix view ex: " + th);
                            }
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix hook ok (getView)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix: getView(Context,View,acvq,Bundle) not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix init failed (view): " + th);
        }
    }

    private static void hookItem(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("axrh", classLoader);
            java.lang.Class<?> clsFindClass2 = de.robv.android.xposed.XposedHelpers.findClass("axsx", classLoader);
            sAxrg = de.robv.android.xposed.XposedHelpers.findClass("axrg", classLoader);
            java.lang.Class clsFindClass3 = de.robv.android.xposed.XposedHelpers.findClass("axrq", classLoader);
            sFactoryByTag = staticMethod(clsFindClass3, "a", java.lang.String.class);
            sFactoryByLayout = staticMethod(clsFindClass3, "a", java.lang.Integer.TYPE);
            sAddRow = addRowMethod(clsFindClass);
            sRowListField = rowListField(clsFindClass);
            for (java.lang.reflect.Method method2 : clsFindClass2.getDeclaredMethods()) {
                if (!method2.isBridge() && !method2.isSynthetic() && "a".equals(method2.getName()) && method2.getParameterTypes().length == 0 && method2.getReturnType() == java.lang.Integer.TYPE) {
                    sKidCount = method2;
                    break;
                }
            }
            if (sFactoryByTag == null || sFactoryByLayout == null || sAddRow == null || sRowListField == null) {
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix: axrq/axrh members missing (tag=" + (sFactoryByTag != null) + " layout=" + (sFactoryByLayout != null) + " add=" + (sAddRow != null) + " rows=" + (sRowListField != null) + ")");
            }
            java.lang.reflect.Method[] declaredMethods = clsFindClass.getDeclaredMethods();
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
                    if (parameterTypes.length == 1 && parameterTypes[0] == clsFindClass2 && method.getReturnType() == java.lang.Boolean.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareCardFix.7
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            if (java.lang.Boolean.FALSE.equals(methodHookParam.getResult())) {
                                java.lang.Object obj = methodHookParam.args[0];
                                java.lang.Object obj2 = methodHookParam.thisObject;
                                if (obj != null && obj2 != null) {
                                    com.tamer.qq.hooks.ShareCardFix.dumpTree(obj);
                                    if (com.tamer.qq.hooks.ShareCardFix.WOULD.incrementAndGet() <= 5) {
                                        com.tamer.qq.hooks.HookUtil.log("sharefix would-reparse-item <" + com.tamer.qq.hooks.ShareCardFix.tagOf(obj) + "> of " + com.tamer.qq.hooks.ShareCardFix.simple(obj2));
                                    }
                                }
                            }
                        } catch (java.lang.Throwable th) {
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix hook ok (axrh.a + retry)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix: axrh.a(axsx) not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix init failed (item): " + th);
        }
    }

    /* JADX INFO: renamed from: com.tamer.qq.hooks.ShareCardFix$9, reason: invalid class name */
    class AnonymousClass9 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass9() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (java.lang.Boolean.FALSE.equals(methodHookParam.getResult())) {
                    java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(methodHookParam.thisObject, "mStructMsgItemLists", "java.util");
                    if (!(objFieldOfTyped instanceof java.util.List) || ((java.util.List) objFieldOfTyped).isEmpty()) {
                        com.tamer.qq.hooks.ShareCardFix.rescueForView(methodHookParam.args[0]);
                    } else if (com.tamer.qq.hooks.ShareCardFix.VIEW.incrementAndGet() <= 5) {
                        com.tamer.qq.hooks.ShareCardFix.dumpTree(methodHookParam.args[0]);
                        com.tamer.qq.hooks.HookUtil.log("sharefix would-keep-card with " + ((java.util.List) objFieldOfTyped).size() + " item(s)");
                    }
                }
            } catch (java.lang.Throwable th) {
            }
        }
    }

    private static void hookContent(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.structmsg.StructMsgForGeneralShare", classLoader);
            java.lang.Class<?> clsFindClass2 = de.robv.android.xposed.XposedHelpers.findClass("axsx", classLoader);
            java.lang.reflect.Method[] declaredMethods = clsFindClass.getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if (!method.isBridge() && !method.isSynthetic()) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if ("parseContentNode".equals(method.getName()) && parameterTypes.length == 1 && parameterTypes[0] == clsFindClass2 && method.getReturnType() == java.lang.Boolean.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareCardFix.8
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            if (java.lang.Boolean.FALSE.equals(methodHookParam.getResult())) {
                                java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(methodHookParam.thisObject, "mStructMsgItemLists", "java.util");
                                if (!(objFieldOfTyped instanceof java.util.List) || ((java.util.List) objFieldOfTyped).isEmpty()) {
                                    com.tamer.qq.hooks.ShareCardFix.dumpTree(methodHookParam.args[0]);
                                } else if (com.tamer.qq.hooks.ShareCardFix.WOULD.incrementAndGet() <= 5) {
                                    com.tamer.qq.hooks.HookUtil.log("sharefix would-keep-card <" + com.tamer.qq.hooks.ShareCardFix.tagOf(methodHookParam.args[0]) + "> with " + ((java.util.List) objFieldOfTyped).size() + " item(s)");
                                }
                            }
                        } catch (java.lang.Throwable th) {
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareCardFix hook ok (parseContentNode)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix: parseContentNode not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareCardFix init failed (content): " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void rescueForView(java.lang.Object obj) {
        java.lang.reflect.Field fieldExcField = excField(obj);
        if (fieldExcField != null) {
            try {
                boolean z = fieldExcField.getBoolean(obj);
                java.lang.String strStrField = strField(obj, "mMsgBrief");
                boolean zEquals = "[聊天记录]".equals(strStrField);
                int iRowCount = rowCount(obj);
                if (!z) {
                    int iIncrementAndGet = VIEW.incrementAndGet();
                    if (!zEquals && iIncrementAndGet <= 3) {
                        com.tamer.qq.hooks.HookUtil.log("sharefix view#" + iIncrementAndGet + " alive " + simple(obj) + " svc=" + numField(obj, "mMsgServiceID") + " items=" + iRowCount);
                        return;
                    }
                    return;
                }
                if (!zEquals && EXC.incrementAndGet() <= 8) {
                    com.tamer.qq.hooks.HookUtil.log("sharefix view@" + java.lang.Integer.toHexString(java.lang.System.identityHashCode(obj)) + " " + simple(obj) + " svc=" + numField(obj, "mMsgServiceID") + " mVersion=" + numField(obj, "mVersion") + " msgVer=" + numField(obj, "messageVersion") + " tpl=" + numField(obj, "mMsgTemplateID") + " items=" + iRowCount);
                    if (LOG_DETAIL) {
                        com.tamer.qq.hooks.HookUtil.log("sharefix view@ rows=" + rowShape(obj) + " brief=\"" + clip(strStrField) + "\" url=\"" + clip(strField(obj, "mMsgUrl")) + "\" cover=\"" + clip(strField(obj, "mContentCover")) + "\" title=\"" + clip(strField(obj, "mContentTitle")) + "\" src=\"" + clip(strField(obj, "mSourceName")) + "\" act=\"" + clip(strField(obj, "mMsgAction")) + "\" aD=\"" + clip(strField(obj, "mMsgActionData")) + "\"");
                    }
                }
                if (iRowCount == 0) {
                    if (strStrField != null && strStrField.length() != 0 && WOULD.incrementAndGet() <= 5) {
                        dbg("sharefix would-fill-default svc=" + numField(obj, "mMsgServiceID") + " brief=\"" + clip(strStrField) + "\"");
                        return;
                    }
                    return;
                }
                if (iRowCount != 0) {
                    try {
                        fieldExcField.setBoolean(obj, false);
                        if (RESCUE.incrementAndGet() <= 5) {
                            com.tamer.qq.hooks.HookUtil.log("sharefix: version-exception view replaced by " + iRowCount + " item(s)");
                        }
                    } catch (java.lang.Throwable th) {
                    }
                }
            } catch (java.lang.Throwable th2) {
            }
        }
    }

    private static java.lang.reflect.Field excField(java.lang.Object obj) {
        java.lang.reflect.Field field = sExcField;
        if (field == null) {
            try {
                for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                    try {
                        java.lang.reflect.Field declaredField = superclass.getDeclaredField("mMsgException");
                        declaredField.setAccessible(true);
                        sExcField = declaredField;
                        return declaredField;
                    } catch (java.lang.NoSuchFieldException e) {
                    }
                }
            } catch (java.lang.Throwable th) {
            }
            return null;
        }
        return field;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int reparseChildren(java.lang.Object obj, java.lang.Object obj2) {
        int i;
        try {
            java.util.List list = (java.util.List) sRowListField.get(obj);
            if (list == null) {
                return 0;
            }
            list.clear();
            int iKidCount = kidCount(obj2);
            int i2 = 0;
            int i3 = 0;
            while (i2 < iKidCount) {
                java.lang.Object objKidAt = kidAt(obj2, i2);
                if (objKidAt == null) {
                    i = i3;
                } else {
                    java.lang.Object objNewRowFor = newRowFor(objKidAt);
                    if (objNewRowFor == null) {
                        i = i3;
                    } else if (java.lang.Boolean.TRUE.equals((java.lang.Boolean) de.robv.android.xposed.XposedHelpers.callMethod(objNewRowFor, "a", new java.lang.Object[]{objKidAt}))) {
                        sAddRow.invoke(obj, objNewRowFor);
                        i = i3 + 1;
                    } else {
                        i = i3;
                    }
                }
                i2++;
                i3 = i;
            }
            return i3;
        } catch (java.lang.Throwable th) {
            if (DUMP.get() <= 3) {
                com.tamer.qq.hooks.HookUtil.log("sharefix: retry ex " + th);
            }
            return 0;
        }
    }

    private static java.lang.Object newRowFor(java.lang.Object obj) {
        int i = 0;
        try {
            java.lang.String strTagOf = tagOf(obj);
            if (!"item".equals(strTagOf)) {
                return sFactoryByTag.invoke(null, strTagOf);
            }
            java.lang.String strAttrOf = attrOf(obj, "layout");
            if (strAttrOf != null && strAttrOf.length() > 0) {
                try {
                    i = java.lang.Integer.parseInt(strAttrOf);
                } catch (java.lang.NumberFormatException e) {
                    return null;
                }
            }
            return sFactoryByLayout.invoke(null, java.lang.Integer.valueOf(i));
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void dumpTree(java.lang.Object obj) {
        if (LOG_DETAIL && DUMP.incrementAndGet() <= 3) {
            java.lang.StringBuilder sbAppend = new java.lang.StringBuilder("sharefix dump#").append(DUMP.get()).append(": ");
            appendNode(sbAppend, obj, 0);
            com.tamer.qq.hooks.HookUtil.log(sbAppend.toString());
        }
    }

    private static void appendNode(java.lang.StringBuilder sb, java.lang.Object obj, int i) {
        if (obj != null && i <= 3 && sb.length() <= 1300) {
            java.lang.String strTagOf = tagOf(obj);
            java.lang.StringBuilder sbAppend = sb.append('<');
            if (strTagOf == null) {
                strTagOf = "#text";
            }
            sbAppend.append(strTagOf);
            java.lang.Object objAttrsOf = attrsOf(obj);
            if (objAttrsOf instanceof java.util.Map) {
                int i2 = 0;
                for (java.lang.Object attrEntry : ((java.util.Map) objAttrsOf).entrySet()) {
                    java.util.Map.Entry entry = (java.util.Map.Entry) attrEntry;
                    i2++;
                    if (i2 > 12 || sb.length() > 1300) {
                        break;
                    }
                    java.lang.String strValueOf = java.lang.String.valueOf(entry.getValue());
                    if (strValueOf.length() > 48) {
                        strValueOf = strValueOf.substring(0, 48) + "…";
                    }
                    sb.append(' ').append(entry.getKey()).append("=\"").append(strValueOf).append('\"');
                }
            }
            sb.append('>');
            int iKidCount = kidCount(obj);
            for (int i3 = 0; i3 < iKidCount && i3 < 15 && sb.length() <= 1300; i3++) {
                appendNode(sb, kidAt(obj, i3), i + 1);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String tagOf(java.lang.Object obj) {
        java.lang.Object objectField;
        if (obj == null) {
            objectField = null;
        } else {
            try {
                objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, "b");
            } catch (java.lang.Throwable th) {
                return null;
            }
        }
        return objectField instanceof java.lang.String ? (java.lang.String) objectField : null;
    }

    private static java.lang.String attrOf(java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.Object objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(obj, "a", new java.lang.Object[]{str});
            if (objCallMethod instanceof java.lang.String) {
                return (java.lang.String) objCallMethod;
            }
            return null;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static int kidCount(java.lang.Object obj) {
        try {
            java.lang.Object objInvoke = sKidCount.invoke(obj, new java.lang.Object[0]);
            if (objInvoke instanceof java.lang.Integer) {
                return ((java.lang.Integer) objInvoke).intValue();
            }
            return 0;
        } catch (java.lang.Throwable th) {
            return 0;
        }
    }

    private static java.lang.Object kidAt(java.lang.Object obj, int i) {
        try {
            return de.robv.android.xposed.XposedHelpers.callMethod(obj, "a", new java.lang.Object[]{java.lang.Integer.valueOf(i)});
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.Object attrsOf(java.lang.Object obj) {
        try {
            for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                    if ("a".equals(field.getName()) && java.util.Map.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        return field.get(obj);
                    }
                }
            }
        } catch (java.lang.Throwable th) {
        }
        return null;
    }

    private static java.lang.reflect.Method staticMethod(java.lang.Class<?> cls, java.lang.String str, java.lang.Class<?> cls2) {
        for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
            if (!method.isBridge() && !method.isSynthetic() && str.equals(method.getName())) {
                java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 1 && parameterTypes[0] == cls2) {
                    return method;
                }
            }
        }
        return null;
    }

    private static java.lang.reflect.Method addRowMethod(java.lang.Class<?> cls) {
        for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
            if (!method.isBridge() && !method.isSynthetic() && "a".equals(method.getName())) {
                java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 1 && parameterTypes[0] == sAxrg && method.getReturnType() == java.lang.Void.TYPE) {
                    return method;
                }
            }
        }
        return null;
    }

    private static java.lang.reflect.Field rowListField(java.lang.Class<?> cls) {
        for (java.lang.reflect.Field field : cls.getDeclaredFields()) {
            if ("a".equals(field.getName()) && java.util.List.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String simple(java.lang.Object obj) {
        return obj == null ? "null" : obj.getClass().getSimpleName();
    }

    private static int rowCount(java.lang.Object obj) {
        java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj, "mStructMsgItemLists", "java.util");
        if (objFieldOfTyped instanceof java.util.List) {
            return ((java.util.List) objFieldOfTyped).size();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String strField(java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.Object objectField = de.robv.android.xposed.XposedHelpers.getObjectField(obj, str);
            if (objectField instanceof java.lang.String) {
                return (java.lang.String) objectField;
            }
            return null;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.String numField(java.lang.Object obj, java.lang.String str) {
        try {
            return java.lang.String.valueOf(de.robv.android.xposed.XposedHelpers.getObjectField(obj, str));
        } catch (java.lang.Throwable th) {
            return "?";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String clip(java.lang.String str) {
        if (str == null) {
            return null;
        }
        return str.length() > 60 ? str.substring(0, 60) + "…" : str;
    }

    private static java.lang.String rowShape(java.lang.Object obj) {
        try {
            java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj, "mStructMsgItemLists", "java.util");
            if (!(objFieldOfTyped instanceof java.util.List)) {
                return "-";
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            for (java.lang.Object obj2 : (java.util.List) objFieldOfTyped) {
                if (sb.length() > 260) {
                    sb.append("…");
                    break;
                }
                sb.append(simple(obj2)).append('[').append(tagField(obj2)).append("]{");
                java.lang.Object objFieldOfTyped2 = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj2, "a", "java.util");
                if (objFieldOfTyped2 instanceof java.util.List) {
                    for (java.lang.Object obj3 : (java.util.List) objFieldOfTyped2) {
                        sb.append(simple(obj3)).append(':').append(textOf(obj3)).append(' ');
                    }
                }
                sb.append("} ");
            }
            return sb.length() == 0 ? "-" : sb.toString();
        } catch (java.lang.Throwable th) {
            return "ex";
        }
    }

    private static java.lang.String tagField(java.lang.Object obj) {
        java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj, "a", "java.lang.String");
        return objFieldOfTyped instanceof java.lang.String ? (java.lang.String) objFieldOfTyped : "?";
    }

    private static java.lang.String textOf(java.lang.Object obj) {
        java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(obj, "Y", "java.lang.String");
        return objFieldOfTyped instanceof java.lang.String ? clip((java.lang.String) objFieldOfTyped) : "";
    }

    private ShareCardFix() {
    }
}
