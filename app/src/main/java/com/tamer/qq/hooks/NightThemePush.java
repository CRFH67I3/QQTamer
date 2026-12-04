package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class NightThemePush {
    private static final java.util.concurrent.atomic.AtomicInteger CBSEEN = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger INITSEEN = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.lang.String NIGHT_FULL = "1103";
    private static final java.lang.String NIGHT_SIMPLE = "2920";
    private static final java.lang.String STATUS_COMPLETE = "5";
    private static final java.lang.String SWITCHER = "com.tencent.mobileqq.theme.ThemeSwitcher";
    private static final java.lang.String THEME_ID_KEY = "currentThemeId_6.3.5";
    private static final java.lang.String THEME_UTIL = "com.tencent.mobileqq.theme.ThemeUtil";
    private static final java.lang.String ZIP_VER = "20000000";
    private static final int ZIP_VER_INT = 20000000;
    private static volatile java.lang.String sDataDir;
    private static volatile boolean sPushedThisBoot;

    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig, java.lang.String str) {
        com.tamer.qq.hooks.HookUtil.log("NightThemePush init: dataDir=" + str);
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_NIGHT_PUSH, false)) {
            com.tamer.qq.hooks.HookUtil.log("NightThemePush disabled by conf (night_theme_push off)");
            return;
        }
        sDataDir = str;
        hookInitTheme(classLoader);
        hookQueryCallback(classLoader);
    }

    private static void hookInitTheme(final java.lang.ClassLoader classLoader) {
        try {
            final java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass(THEME_UTIL, classLoader);
            de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "initTheme", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.NightThemePush.1
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        com.tamer.qq.hooks.NightThemePush.pushMeta(classLoader, clsFindClass, methodHookParam);
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("NightThemePush initTheme ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("NightThemePush armed: initTheme (meta)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("NightThemePush hook initTheme failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pushMeta(java.lang.ClassLoader classLoader, java.lang.Class<?> cls, de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
        if (!sPushedThisBoot) {
            java.lang.Object objStaticAppOf = (methodHookParam == null || methodHookParam.args == null || methodHookParam.args.length <= 0) ? null : methodHookParam.args[0];
            if (objStaticAppOf == null) {
                objStaticAppOf = staticAppOf(cls);
            }
            if (objStaticAppOf == null) {
                if (INITSEEN.get() < 2) {
                    com.tamer.qq.hooks.HookUtil.log("night init: app=null (host will skip)");
                    return;
                }
                return;
            }
            java.lang.String strSpThemeId = spThemeId(objStaticAppOf);
            if (INITSEEN.getAndIncrement() < 2) {
                com.tamer.qq.hooks.HookUtil.log("night init: sp=" + strSpThemeId);
            }
            if (isNight(strSpThemeId)) {
                com.tamer.qq.hooks.NightThemePush.LocalRes localResLocateLocalRes = locateLocalRes(strSpThemeId);
                if (localResLocateLocalRes == null) {
                    com.tamer.qq.hooks.HookUtil.log("night push skip: local res not placed for " + strSpThemeId);
                } else {
                    sPushedThisBoot = true;
                    com.tamer.qq.hooks.HookUtil.log("night meta done: id=" + strSpThemeId + " md5=" + localResLocateLocalRes.md5 + " fileNum=" + localResLocateLocalRes.fileNum + " meta=" + setThemeInfo(classLoader, cls, objStaticAppOf, strSpThemeId, localResLocateLocalRes));
                }
            }
        }
    }

    private static void hookQueryCallback(final java.lang.ClassLoader classLoader) {
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass(SWITCHER, classLoader);
            final java.lang.Class clsFindClass2 = de.robv.android.xposed.XposedHelpers.findClass(THEME_UTIL, classLoader);
            de.robv.android.xposed.XposedBridge.hookAllMethods(clsFindClass, "a", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.NightThemePush.2
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.reflect.Method method = methodHookParam.method instanceof java.lang.reflect.Method ? (java.lang.reflect.Method) methodHookParam.method : null;
                        if (method != null && method.getParameterTypes().length == 3 && method.getParameterTypes()[0] == java.lang.Integer.TYPE && methodHookParam.args.length == 3 && (methodHookParam.args[0] instanceof java.lang.Integer)) {
                            com.tamer.qq.hooks.NightThemePush.rewriteFailedQuery(classLoader, clsFindClass2, methodHookParam);
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("NightThemePush cb ex: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("NightThemePush armed: ThemeSwitcher query callback (rewrite)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("NightThemePush hook query callback failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void rewriteFailedQuery(java.lang.ClassLoader classLoader, java.lang.Class<?> cls, de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
        int iIntValue = ((java.lang.Integer) methodHookParam.args[0]).intValue();
        if (iIntValue == 1 || iIntValue == 2) {
            java.lang.String str = methodHookParam.args[1] instanceof java.lang.String ? (java.lang.String) methodHookParam.args[1] : null;
            java.lang.String strIdFromScid = idFromScid(str);
            if (strIdFromScid == null) {
                strIdFromScid = idFromSwitcher(methodHookParam.thisObject);
            }
            if (CBSEEN.getAndIncrement() < 2) {
                com.tamer.qq.hooks.HookUtil.log("night cb in: i=" + iIntValue + " arg1=" + str + " id=" + strIdFromScid);
            }
            if (isNight(strIdFromScid)) {
                com.tamer.qq.hooks.NightThemePush.LocalRes localResLocateLocalRes = locateLocalRes(strIdFromScid);
                if (localResLocateLocalRes == null) {
                    com.tamer.qq.hooks.HookUtil.log("night cb skip: local res not placed for " + strIdFromScid);
                    return;
                }
                java.lang.Object objAppOfSwitcher = appOfSwitcher(methodHookParam.thisObject);
                if (objAppOfSwitcher != null) {
                    setThemeInfo(classLoader, cls, objAppOfSwitcher, strIdFromScid, localResLocateLocalRes);
                }
                methodHookParam.args[0] = 0;
                methodHookParam.args[1] = localResLocateLocalRes.scid;
                methodHookParam.args[2] = localResLocateLocalRes.md5;
                com.tamer.qq.hooks.HookUtil.log("night cb rewrite: id=" + strIdFromScid + " i:" + iIntValue + "->0 scid=" + localResLocateLocalRes.scid + " md5=" + localResLocateLocalRes.md5 + " → host local check + setSkinRootPath");
            }
        }
    }

    private static boolean isNight(java.lang.String str) {
        return NIGHT_FULL.equals(str) || NIGHT_SIMPLE.equals(str);
    }

    private static java.lang.String idFromScid(java.lang.String str) {
        if (str == null || !str.startsWith("theme.android.")) {
            return null;
        }
        java.lang.String[] strArrSplit = str.split("\\.");
        if (strArrSplit.length > 3) {
            return strArrSplit[2];
        }
        return null;
    }

    private static java.lang.String idFromSwitcher(java.lang.Object obj) {
        java.lang.Object objFindFieldBySimpleName;
        if (obj != null && (objFindFieldBySimpleName = findFieldBySimpleName(obj, "ayja")) != null) {
            for (java.lang.reflect.Method method : objFindFieldBySimpleName.getClass().getDeclaredMethods()) {
                if (method.getParameterTypes().length == 0 && method.getReturnType() == java.lang.String.class) {
                    try {
                        method.setAccessible(true);
                        java.lang.Object objInvoke = method.invoke(objFindFieldBySimpleName, new java.lang.Object[0]);
                        if (isDigits((java.lang.String) objInvoke)) {
                            return (java.lang.String) objInvoke;
                        }
                        continue;
                    } catch (java.lang.Throwable th) {
                    }
                }
            }
            return null;
        }
        return null;
    }

    private static boolean isDigits(java.lang.String str) {
        if (str == null || str.isEmpty() || str.length() > 8) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) < '0' || str.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    private static final class LocalRes {
        final int fileNum;
        final java.lang.String md5;
        final java.lang.String scid;

        LocalRes(java.lang.String str, java.lang.String str2, int i) {
            this.scid = str;
            this.md5 = str2;
            this.fileNum = i;
        }
    }

    private static com.tamer.qq.hooks.NightThemePush.LocalRes locateLocalRes(java.lang.String str) {
        java.io.File[] fileArrListFiles;
        int iFileNumInFile;
        try {
            java.io.File file = new java.io.File(sDataDir + "/app_theme_810/" + str);
            java.io.File[] fileArrListFiles2 = file.isDirectory() ? file.listFiles() : null;
            if (fileArrListFiles2 == null) {
                return null;
            }
            java.lang.String str2 = "theme.android." + str + ".";
            for (java.io.File file2 : fileArrListFiles2) {
                if (file2.isDirectory() && file2.getName().startsWith(str2) && (fileArrListFiles = file2.listFiles()) != null) {
                    for (java.io.File file3 : fileArrListFiles) {
                        if (file3.isDirectory() && (iFileNumInFile = fileNumInFile(file3)) > 0) {
                            return new com.tamer.qq.hooks.NightThemePush.LocalRes(file2.getName(), file3.getName(), iFileNumInFile);
                        }
                    }
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("locateLocalRes ex: " + th);
            return null;
        }
    }

    private static int fileNumInFile(java.io.File file) {
        int length;
        if (file == null || !file.exists()) {
            return 0;
        }
        if (!file.isDirectory()) {
            return 1;
        }
        java.io.File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null || fileArrListFiles.length <= 0) {
            return 0;
        }
        int length2 = fileArrListFiles.length - 1;
        int i = 0;
        while (length2 >= 0) {
            java.io.File file2 = fileArrListFiles[length2];
            if (file2 == null) {
                length = i;
            } else if (file2.isDirectory()) {
                java.lang.String[] list = file2.list();
                length = (list == null ? 0 : list.length) + i;
            } else {
                length = i + 1;
            }
            length2--;
            i = length;
        }
        return i;
    }

    private static java.lang.Object staticAppOf(java.lang.Class<?> cls) {
        try {
            java.lang.reflect.Field field = cls.getField("weakApp");
            field.setAccessible(true);
            java.lang.Object obj = field.get(null);
            if (obj instanceof java.lang.ref.WeakReference) {
                return ((java.lang.ref.WeakReference) obj).get();
            }
        } catch (java.lang.Throwable th) {
        }
        return null;
    }

    private static java.lang.String spThemeId(java.lang.Object obj) {
        java.lang.String str;
        try {
            java.lang.Object objAppContext = appContext(obj);
            if (objAppContext == null) {
                objAppContext = obj;
            }
            try {
                str = (java.lang.String) obj.getClass().getMethod("getAccount", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
            } catch (java.lang.Throwable th) {
                str = null;
            }
            return ((android.content.Context) objAppContext).getSharedPreferences((str == null ? "noLogin" : str) + "_theme", 4).getString(THEME_ID_KEY, null);
        } catch (java.lang.Throwable th2) {
            return null;
        }
    }

    private static java.lang.Object appOfSwitcher(java.lang.Object obj) {
        java.lang.Object objFindFieldByType = findFieldByType(obj, "WeakReference");
        if (objFindFieldByType instanceof java.lang.ref.WeakReference) {
            return ((java.lang.ref.WeakReference) objFindFieldByType).get();
        }
        return null;
    }

    private static java.lang.Object findFieldBySimpleName(java.lang.Object obj, java.lang.String str) {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                java.lang.String name = field.getType().getName();
                int iLastIndexOf = name.lastIndexOf(46);
                if (iLastIndexOf >= 0) {
                    name = name.substring(iLastIndexOf + 1);
                }
                if (name.equals(str) && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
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

    private static java.lang.Object findFieldByType(java.lang.Object obj, java.lang.String str) {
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

    private static boolean setThemeInfo(java.lang.ClassLoader classLoader, java.lang.Class<?> cls, java.lang.Object obj, java.lang.String str, com.tamer.qq.hooks.NightThemePush.LocalRes localRes) {
        try {
            java.lang.Object objAppContext = appContext(obj);
            if (objAppContext == null) {
                return false;
            }
            java.lang.Class<?> cls2 = java.lang.Class.forName("com.tencent.mobileqq.theme.ThemeUtil$ThemeInfo", true, classLoader);
            java.lang.reflect.Constructor<?> declaredConstructor = cls2.getDeclaredConstructor(new java.lang.Class[0]);
            declaredConstructor.setAccessible(true);
            java.lang.Object objNewInstance = declaredConstructor.newInstance(new java.lang.Object[0]);
            cls2.getField("themeId").set(objNewInstance, str);
            cls2.getField("fileNum").setInt(objNewInstance, localRes.fileNum);
            cls2.getField("status").set(objNewInstance, STATUS_COMPLETE);
            cls2.getField("version").set(objNewInstance, ZIP_VER);
            cls2.getField("zipVer").setInt(objNewInstance, ZIP_VER_INT);
            java.lang.Object objInvoke = cls.getMethod("setThemeInfo", android.content.Context.class, cls2).invoke(null, objAppContext, objNewInstance);
            return objInvoke == null || java.lang.Boolean.TRUE.equals(objInvoke);
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("setThemeInfo ex: " + th);
            return false;
        }
    }

    private static java.lang.Object appContext(java.lang.Object obj) {
        try {
            java.lang.Object objInvoke = obj.getClass().getMethod("getApp", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
            if (objInvoke instanceof android.content.Context) {
                return objInvoke;
            }
        } catch (java.lang.Throwable th) {
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (field.getName().equals("app")) {
                    field.setAccessible(true);
                    try {
                        java.lang.Object obj2 = field.get(obj);
                        if (obj2 instanceof android.content.Context) {
                            return obj2;
                        }
                    } catch (java.lang.Throwable th2) {
                    }
                }
            }
        }
        return null;
    }

    private NightThemePush() {
    }
}
