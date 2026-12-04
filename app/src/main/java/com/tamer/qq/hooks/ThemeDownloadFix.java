package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class ThemeDownloadFix {
    private static volatile java.lang.String sDataDir;
    private static volatile java.lang.String sHostVersion;
    private static volatile boolean sProbeDone;

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig, final java.lang.String str, java.lang.String str2) {
        boolean z;
        com.tamer.qq.hooks.HookUtil.log("ThemeDownloadFix init: dataDir=" + str + " hostVer=" + str2);
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_THEME_FIX, false)) {
            com.tamer.qq.hooks.HookUtil.log("ThemeDownloadFix disabled by conf");
            return;
        }
        sDataDir = str;
        sHostVersion = str2;
        com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, "com.tencent.mobileqq.vas.VasQuickUpdateEngine", "onCompleted", 7, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.ThemeDownloadFix.1
            @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
            public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    java.lang.Object[] objArr = methodHookParam.args;
                    if (objArr != null && objArr.length == 7 && com.tamer.qq.hooks.ThemeDownloadFix.asInt(objArr[5]) != 0) {
                        java.lang.String string = objArr[1] == null ? null : objArr[1].toString();
                        if (string != null && string.startsWith("theme.")) {
                            if (!com.tamer.qq.hooks.ThemeDownloadFix.localFileExists(str, com.tamer.qq.hooks.ThemeDownloadFix.asLong(objArr[0]), string)) {
                                com.tamer.qq.hooks.HookUtil.log("theme fix skip (no local file): " + string);
                                return;
                            }
                            objArr[5] = 0;
                            objArr[6] = 200;
                            com.tamer.qq.hooks.HookUtil.log("theme fix forced success: " + string);
                        }
                    }
                } catch (java.lang.Throwable th) {
                    com.tamer.qq.hooks.HookUtil.log("theme fix error: " + th);
                }
            }
        });
        com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, "com.tencent.mobileqq.theme.ThemeSwitcher$DownloadListenser", "a", 3, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.ThemeDownloadFix.2
            @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
            public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                java.lang.String strThemeIdOf;
                try {
                    java.lang.Object[] objArr = methodHookParam.args;
                    if (objArr != null && objArr.length == 3) {
                        java.lang.String string = objArr[0] == null ? null : objArr[0].toString();
                        if (string != null && string.startsWith("theme.")) {
                            int iAsInt = com.tamer.qq.hooks.ThemeDownloadFix.asInt(objArr[2]);
                            if ((iAsInt != 0 || !string.startsWith("theme.android.")) && (strThemeIdOf = com.tamer.qq.hooks.ThemeDownloadFix.themeIdOf(string)) != null) {
                                java.lang.String strResolveResourceScid = com.tamer.qq.hooks.ThemeDownloadFix.resolveResourceScid(strThemeIdOf);
                                if (strResolveResourceScid != null) {
                                    java.lang.String strDetectMd5Dir = com.tamer.qq.hooks.ThemeDownloadFix.detectMd5Dir(str, strThemeIdOf, strResolveResourceScid);
                                    if (strDetectMd5Dir == null) {
                                        com.tamer.qq.hooks.HookUtil.log("theme switch fix skip (no local dir): " + strResolveResourceScid);
                                        return;
                                    }
                                    if (!strResolveResourceScid.equals(string) || iAsInt != 0) {
                                        objArr[0] = strResolveResourceScid;
                                        objArr[1] = strDetectMd5Dir;
                                        objArr[2] = 0;
                                        com.tamer.qq.hooks.HookUtil.log("theme switch fix: " + string + " err=" + iAsInt + " -> " + strResolveResourceScid + " / " + strDetectMd5Dir);
                                        return;
                                    }
                                    return;
                                }
                                com.tamer.qq.hooks.HookUtil.log("theme switch fix skip (no route): " + string);
                            }
                        }
                    }
                } catch (java.lang.Throwable th) {
                    com.tamer.qq.hooks.HookUtil.log("theme switch fix error: " + th);
                }
            }
        });
        try {
            int i = 0;
            for (final java.lang.reflect.Method method : de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.vas.VasQuickUpdateEngine", classLoader).getDeclaredMethods()) {
                java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                int length = parameterTypes.length;
                int i2 = 0;
                while (true) {
                    if (i2 >= length) {
                        z = false;
                        break;
                    } else {
                        if (parameterTypes[i2] == java.lang.String.class) {
                            z = true;
                            break;
                        }
                        i2++;
                    }
                }
                if (z) {
                    try {
                        de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ThemeDownloadFix.3
                            protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                                try {
                                    java.lang.Object[] objArr = methodHookParam.args;
                                    if (objArr != null) {
                                        for (java.lang.Object obj : objArr) {
                                            if (obj instanceof java.lang.String) {
                                                java.lang.String str3 = (java.lang.String) obj;
                                                if (str3.length() > 10 && str3.contains("http")) {
                                                    com.tamer.qq.hooks.HookUtil.log("VasURL[" + method.getName() + "]: " + str3);
                                                }
                                            }
                                        }
                                        if (method.getName().equals("onPbMsgRecv") && !com.tamer.qq.hooks.ThemeDownloadFix.sProbeDone) {
                                            boolean unused = com.tamer.qq.hooks.ThemeDownloadFix.sProbeDone = true;
                                            final java.lang.Object obj2 = methodHookParam.thisObject;
                                            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.ThemeDownloadFix.3.1
                                                @Override // java.lang.Runnable
                                                public void run() {
                                                    try {
                                                        com.tamer.qq.hooks.ThemeDownloadFix.probeResourceVersion(obj2);
                                                    } catch (java.lang.Throwable th) {
                                                        com.tamer.qq.hooks.HookUtil.log("probe ex: " + th);
                                                    }
                                                }
                                            }, 1500L);
                                        }
                                    }
                                } catch (java.lang.Throwable th) {
                                }
                            }
                        });
                        i++;
                    } catch (java.lang.Throwable th) {
                    }
                }
            }
            com.tamer.qq.hooks.HookUtil.log("URL recon hooked methods=" + i);
        } catch (java.lang.Throwable th2) {
            com.tamer.qq.hooks.HookUtil.log("URL recon init failed: " + th2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String themeIdOf(java.lang.String str) {
        java.lang.String strSubstring = null;
        try {
            if (str.startsWith("theme.android.")) {
                java.lang.String strSubstring2 = str.substring("theme.android.".length());
                int iIndexOf = strSubstring2.indexOf(46);
                if (iIndexOf > 0) {
                    strSubstring = strSubstring2.substring(0, iIndexOf);
                }
            } else if (str.endsWith(".cfg") && str.startsWith("theme.")) {
                java.lang.String strSubstring3 = str.substring("theme.".length());
                java.lang.String strSubstring4 = strSubstring3.substring(0, strSubstring3.length() - ".cfg".length());
                if (!strSubstring4.isEmpty()) {
                    strSubstring = strSubstring4;
                }
            }
        } catch (java.lang.Throwable th) {
        }
        return strSubstring;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String resolveResourceScid(java.lang.String str) {
        try {
            java.io.File file = new java.io.File(sDataDir + "/app_theme_810/" + str);
            java.io.File[] fileArrListFiles = file.isDirectory() ? file.listFiles() : null;
            if (fileArrListFiles == null) {
                return null;
            }
            java.lang.String str2 = "theme.android." + str + ".";
            for (int i = 0; i < fileArrListFiles.length; i++) {
                if (fileArrListFiles[i].isDirectory() && fileArrListFiles[i].getName().startsWith(str2)) {
                    return fileArrListFiles[i].getName();
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("resolveResourceScid error: " + th);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String detectMd5Dir(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        try {
            java.io.File file = new java.io.File(str + "/app_theme_810/" + str2, str3);
            java.io.File[] fileArrListFiles = file.isDirectory() ? file.listFiles() : null;
            if (fileArrListFiles == null) {
                return null;
            }
            for (int i = 0; i < fileArrListFiles.length; i++) {
                if (fileArrListFiles[i].isDirectory()) {
                    return fileArrListFiles[i].getName();
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean localFileExists(java.lang.String str, long j, java.lang.String str2) {
        java.io.File file = new java.io.File(str, "app_theme_810");
        if (new java.io.File(file, j + "_" + str2).isFile() || new java.io.File(file, str2).isFile()) {
            return true;
        }
        java.io.File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles != null) {
            for (java.io.File file2 : fileArrListFiles) {
                if (file2.isDirectory() && (new java.io.File(file2, j + "_" + str2).isFile() || new java.io.File(file2, str2).isFile())) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void probeResourceVersion(final java.lang.Object obj) throws java.lang.Throwable {
        int i;
        java.lang.Class<?> cls = java.lang.Class.forName("com.tencent.mobileqq.vas.VasQuickUpdateManager$QueryItemVersionCallback", true, obj.getClass().getClassLoader());
        final java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(obj.getClass().getClassLoader(), new java.lang.Class[]{cls}, new java.lang.reflect.InvocationHandler() { // from class: com.tamer.qq.hooks.ThemeDownloadFix.4
            @Override // java.lang.reflect.InvocationHandler
            public java.lang.Object invoke(java.lang.Object obj2, java.lang.reflect.Method method, java.lang.Object[] objArr) {
                java.lang.StringBuilder sb = new java.lang.StringBuilder("probe result:");
                if (objArr != null) {
                    for (java.lang.Object obj3 : objArr) {
                        sb.append(' ').append(obj3);
                    }
                }
                com.tamer.qq.hooks.HookUtil.log(sb.toString());
                return null;
            }
        });
        final long j = obj.getClass().getField("mUpdateManagerInstance").getLong(obj);
        final java.lang.reflect.Method method = obj.getClass().getMethod("nativequeryItemVer", java.lang.Long.TYPE, java.lang.Integer.TYPE, java.lang.String.class, java.lang.Boolean.TYPE, cls);
        com.tamer.qq.hooks.HookUtil.log("probe: handle=" + j);
        try {
            java.lang.reflect.Method method2 = obj.getClass().getMethod("nativeRegisterUpdateItem", java.lang.Long.TYPE, java.lang.Long.TYPE, java.lang.String.class);
            method2.invoke(obj, java.lang.Long.valueOf(j), 3L, "theme.android.2920.8_2_8.xh.zip");
            method2.invoke(obj, java.lang.Long.valueOf(j), 0L, "theme.android.2920.8_2_8.xh.zip");
            com.tamer.qq.hooks.HookUtil.log("probe: resource scid registered");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("probe register ex: " + th);
        }
        java.lang.String[] strArr = {"theme.android.2920.8_2_8.xh.zip", "theme.android.2920.8_2_8.xh"};
        boolean[] zArr = {false, true};
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        int i2 = 500;
        int length = strArr.length;
        int i3 = 0;
        while (i3 < length) {
            final java.lang.String str = strArr[i3];
            int length2 = zArr.length;
            int i4 = 0;
            while (true) {
                i = i2;
                if (i4 < length2) {
                    final boolean z = zArr[i4];
                    handler.postDelayed(new java.lang.Runnable() { // from class: com.tamer.qq.hooks.ThemeDownloadFix.5
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                com.tamer.qq.hooks.HookUtil.log("probe try scid=" + str + " isCfg=" + z);
                                method.invoke(obj, java.lang.Long.valueOf(j), 3, str, java.lang.Boolean.valueOf(z), objNewProxyInstance);
                            } catch (java.lang.Throwable th2) {
                                com.tamer.qq.hooks.HookUtil.log("probe try ex: " + th2);
                            }
                        }
                    }, i);
                    i2 = i + 2500;
                    i4++;
                } else {
                    break;
                }
            }
            i3++;
            i2 = i;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int asInt(java.lang.Object obj) {
        if (obj instanceof java.lang.Integer) {
            return ((java.lang.Integer) obj).intValue();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long asLong(java.lang.Object obj) {
        if (obj instanceof java.lang.Long) {
            return ((java.lang.Long) obj).longValue();
        }
        if (obj instanceof java.lang.Number) {
            return ((java.lang.Number) obj).longValue();
        }
        return 0L;
    }

    private ThemeDownloadFix() {
    }
}
