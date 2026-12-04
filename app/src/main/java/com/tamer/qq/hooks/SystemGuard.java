package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class SystemGuard {
    private static final long ALARM_WINDOW_MS = 600000;
    private static final long FG_CACHE_TTL_MS = 5000;
    private static final java.lang.String MIPUSH_ACTION = "com.xiaomi.mipush.";
    private static final java.lang.String MIPUSH_FAKE_RECEIVER = "com.xiaomi.mipush.sdk.PushServiceReceiver";
    private static final java.lang.String MIPUSH_PERM_SUFFIX = ".permission.MIPUSH_RECEIVE";
    private static final java.lang.String[] CALL_EXEMPT_KEYWORDS = {"msf", "push", "call", "voip", "rtc"};
    private static volatile boolean sAlarmOn = false;
    private static volatile boolean sWlOn = false;
    private static volatile boolean sSvcOn = false;
    private static volatile boolean sBgOnly = false;
    private static volatile boolean sKeepCall = true;
    private static volatile boolean sPushPermOn = false;
    private static volatile java.lang.String[] sPkgs = new java.lang.String[0];
    private static final java.util.Set<java.lang.String> PUSH_PERMS = new java.util.HashSet<java.lang.String>() { // from class: com.tamer.qq.hooks.SystemGuard.1
        {
            add("com.hihonor.push.permission.READ_PUSH_NOTIFICATION_INFO");
            add("com.hihonor.push.permission.WRITE_PUSH_NOTIFICATION_INFO");
        }
    };
    private static volatile int[] sNight = null;
    private static final java.util.concurrent.atomic.AtomicInteger sHit = new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.atomic.AtomicInteger sErr = new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.atomic.AtomicInteger sPushPermHit = new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.Map<java.lang.Integer, long[]> sUidFgCache = new java.util.concurrent.ConcurrentHashMap();
    private static final java.util.Map<java.lang.Integer, java.lang.String[]> sUidPkgCache = new java.util.concurrent.ConcurrentHashMap();
    private static volatile java.lang.reflect.Method sCallingUid = null;
    private static volatile java.lang.ClassLoader sHostCl = null;
    private static volatile java.lang.String sLoaderDesc = null;
    private static final java.util.concurrent.atomic.AtomicInteger sFakeRecvHit = new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.atomic.AtomicInteger sQuerySeen = new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.atomic.AtomicInteger sRewriteHit = new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.atomic.AtomicInteger sSelfResolveSkip = new java.util.concurrent.atomic.AtomicInteger(0);
    private static volatile java.lang.Thread sBcThread = null;
    private static final de.robv.android.xposed.XC_MethodHook sRewriteDelivery = new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.SystemGuard.7
        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            android.content.Intent intent;
            java.lang.String strMipushTargetPkg;
            try {
                java.lang.Object[] objArr = methodHookParam.args;
                if (objArr != null) {
                    int i = 0;
                    while (true) {
                        if (i >= objArr.length) {
                            intent = null;
                            break;
                        } else {
                            if (objArr[i] instanceof android.content.Intent) {
                                intent = (android.content.Intent) objArr[i];
                                break;
                            }
                            i++;
                        }
                    }
                    if (intent != null && (strMipushTargetPkg = com.tamer.qq.hooks.SystemGuard.mipushTargetPkg(intent)) != null) {
                        java.lang.Thread unused = com.tamer.qq.hooks.SystemGuard.sBcThread = java.lang.Thread.currentThread();
                        try {
                            intent.setComponent(null);
                        } catch (java.lang.Throwable th) {
                        }
                        try {
                            intent.getClass().getMethod("setPackage", java.lang.String.class).invoke(intent, strMipushTargetPkg);
                        } catch (java.lang.Throwable th2) {
                        }
                        boolean z = false;
                        for (int i2 = 0; i2 < objArr.length; i2++) {
                            if (objArr[i2] instanceof java.lang.String[]) {
                                objArr[i2] = null;
                                z = true;
                            }
                        }
                        if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sRewriteHit, 5, 50)) {
                            com.tamer.qq.hooks.HookUtil.log("sys: rewrote mipush broadcast action=" + intent.getAction() + " pkg=" + strMipushTargetPkg + " permCleared=" + z + " #" + com.tamer.qq.hooks.SystemGuard.sRewriteHit.get());
                        }
                    }
                }
            } catch (java.lang.Throwable th3) {
                com.tamer.qq.hooks.SystemGuard.err(th3, "mipush-bc");
            }
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            if (com.tamer.qq.hooks.SystemGuard.sBcThread != null && java.lang.Thread.currentThread() == com.tamer.qq.hooks.SystemGuard.sBcThread) {
                java.lang.Thread unused = com.tamer.qq.hooks.SystemGuard.sBcThread = null;
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isPushPerm(java.lang.String str) {
        if (PUSH_PERMS.contains(str)) {
            return true;
        }
        if (!str.endsWith(MIPUSH_PERM_SUFFIX)) {
            return false;
        }
        java.lang.String strSubstring = str.substring(0, str.length() - MIPUSH_PERM_SUFFIX.length());
        java.lang.String[] strArr = sPkgs;
        if (strArr == null) {
            return false;
        }
        for (java.lang.String str2 : strArr) {
            if (str2.equals(strSubstring)) {
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:12:0x0013 A[ORIG_RETURN] */
    /* JADX WARN: Code duplicated, block: B:13:0x0014  */
    private static java.lang.Class<?> forNameBoth(java.lang.String str) throws java.lang.Throwable {
        try {
            return java.lang.Class.forName(str);
        } catch (java.lang.Throwable th) {
            th = th;
            java.lang.ClassLoader classLoader = sHostCl;
            if (classLoader != null) {
                try {
                    return java.lang.Class.forName(str, false, classLoader);
                } catch (java.lang.Throwable th2) {
                    th = th2;
                    if (th != null) {
                        throw th;
                    }
                    throw new java.lang.ClassNotFoundException(str);
                }
            }
            if (th != null) {
                throw th;
            }
            throw new java.lang.ClassNotFoundException(str);
        }
    }

    public static void install(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        boolean z = qQConfig.get(com.tamer.qq.QQConfig.KEY_SYS_GUARD, false);
        sPushPermOn = qQConfig.get(com.tamer.qq.QQConfig.KEY_SYS_PUSH_PERM, false);
        if (!z && !sPushPermOn) {
            com.tamer.qq.hooks.HookUtil.log("SystemGuard disabled (sys_guard_enabled=false)");
            return;
        }
        sAlarmOn = qQConfig.get(com.tamer.qq.QQConfig.KEY_SYS_ALARM, false);
        sWlOn = qQConfig.get(com.tamer.qq.QQConfig.KEY_SYS_WL, false);
        sSvcOn = qQConfig.get(com.tamer.qq.QQConfig.KEY_SYS_SVC, false);
        sBgOnly = qQConfig.get(com.tamer.qq.QQConfig.KEY_SYS_BG_ONLY, false);
        sKeepCall = qQConfig.get(com.tamer.qq.QQConfig.KEY_SYS_KEEP_CALL, true);
        sPkgs = splitPackages(qQConfig.getStr(com.tamer.qq.QQConfig.KEY_SYS_PACKAGES, com.tamer.qq.QQConfig.TARGET_PKG));
        sHostCl = classLoader;
        sNight = parseNight(qQConfig.getStr(com.tamer.qq.QQConfig.KEY_SYS_NIGHT_START, "23:30"), qQConfig.getStr(com.tamer.qq.QQConfig.KEY_SYS_NIGHT_END, "07:30"));
        com.tamer.qq.hooks.HookUtil.log("SystemGuard armed: alarm=" + sAlarmOn + " wakelock=" + sWlOn + " bgService=" + sSvcOn + " bgOnly=" + sBgOnly + " keepCall=" + sKeepCall + " pushPerm=" + sPushPermOn + " night=" + fmtNight(sNight) + " pkgs=" + join(sPkgs) + " confSrc=" + com.tamer.qq.QQConfig.sConfSource);
        if (sAlarmOn) {
            hookAlarms(classLoader);
        }
        if (sWlOn) {
            hookWakeLocks(classLoader);
        }
        if (sSvcOn) {
            hookServices(classLoader);
        }
        if (sPushPermOn) {
            hookPushPerm(classLoader);
            hookMiPushDelivery(classLoader);
        }
    }

    private static java.lang.String[] splitPackages(java.lang.String str) {
        if (str == null) {
            return new java.lang.String[0];
        }
        java.util.ArrayList arrayList = new java.util.ArrayList();
        for (java.lang.String str2 : str.split(",")) {
            java.lang.String strTrim = str2.trim();
            if (strTrim.length() > 0) {
                arrayList.add(strTrim);
            }
        }
        return (java.lang.String[]) arrayList.toArray(new java.lang.String[arrayList.size()]);
    }

    private static java.lang.String join(java.lang.String[] strArr) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder("[");
        for (int i = 0; i < strArr.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(strArr[i]);
        }
        return sb.append(']').toString();
    }

    private static int[] parseNight(java.lang.String str, java.lang.String str2) {
        int hm = parseHm(str);
        int hm2 = parseHm(str2);
        if (hm < 0 || hm2 < 0 || hm == hm2) {
            return null;
        }
        return new int[]{hm, hm2};
    }

    private static int parseHm(java.lang.String str) {
        if (str == null) {
            return -1;
        }
        try {
            java.lang.String strTrim = str.trim();
            int iIndexOf = strTrim.indexOf(58);
            if (iIndexOf <= 0) {
                return -1;
            }
            int i = java.lang.Integer.parseInt(strTrim.substring(0, iIndexOf).trim());
            int i2 = java.lang.Integer.parseInt(strTrim.substring(iIndexOf + 1).trim());
            if (i < 0 || i > 23 || i2 < 0 || i2 > 59) {
                return -1;
            }
            return (i * 60) + i2;
        } catch (java.lang.Throwable th) {
            return -1;
        }
    }

    private static java.lang.String fmtNight(int[] iArr) {
        return iArr == null ? "off" : (iArr[0] / 60) + java.lang.String.format(":%02d", java.lang.Integer.valueOf(iArr[0] % 60)) + "-" + (iArr[1] / 60) + java.lang.String.format(":%02d", java.lang.Integer.valueOf(iArr[1] % 60));
    }

    private static boolean inNight() {
        int[] iArr = sNight;
        if (iArr == null) {
            return false;
        }
        try {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            int i = calendar.get(12) + (calendar.get(11) * 60);
            if (iArr[0] < iArr[1]) {
                return i >= iArr[0] && i < iArr[1];
            }
            return i >= iArr[0] || i < iArr[1];
        } catch (java.lang.Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean callExempt(java.lang.String str) {
        if (!sKeepCall || str == null) {
            return false;
        }
        java.lang.String lowerCase = str.toLowerCase();
        for (java.lang.String str2 : CALL_EXEMPT_KEYWORDS) {
            if (lowerCase.contains(str2)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isPolicyPkg(java.lang.String str) {
        if (str == null) {
            return false;
        }
        for (java.lang.String str2 : sPkgs) {
            if (str2.equals(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean shouldRestrain(java.lang.String str, int i) {
        if (!isPolicyPkg(str) || isUidForeground(i)) {
            return false;
        }
        if (inNight()) {
            return true;
        }
        return sBgOnly;
    }

    private static boolean isUidForeground(int i) {
        java.lang.Class<?> clsForNameBoth;
        java.lang.reflect.Method method;
        long jUptimeMillis = android.os.SystemClock.uptimeMillis();
        long[] jArr = sUidFgCache.get(java.lang.Integer.valueOf(i));
        if (jArr != null && jUptimeMillis < jArr[0]) {
            return jArr[1] != 0;
        }
        boolean zBooleanValue = true;
        try {
            try {
                clsForNameBoth = forNameBoth("android.util.LocalServices");
            } catch (java.lang.Throwable th) {
                clsForNameBoth = forNameBoth("com.android.server.LocalServices");
            }
            java.lang.Object objInvoke = clsForNameBoth.getDeclaredMethod("getService", java.lang.Class.class).invoke(null, forNameBoth("android.app.ActivityManagerInternal"));
            java.lang.reflect.Method method2 = null;
            for (java.lang.String str : new java.lang.String[]{"isUidForeground", "isUidActive"}) {
                try {
                    method2 = objInvoke.getClass().getMethod(str, java.lang.Integer.TYPE);
                    break;
                } catch (java.lang.NoSuchMethodException e) {
                }
            }
            if (method2 != null) {
                method = method2;
            } else {
                java.lang.reflect.Method[] methods = objInvoke.getClass().getMethods();
                int length = methods.length;
                int i2 = 0;
                while (true) {
                    if (i2 >= length) {
                        method = null;
                        break;
                    }
                    method = methods[i2];
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (method.getName().startsWith("isUid") && parameterTypes.length == 1 && parameterTypes[0] == java.lang.Integer.TYPE) {
                        break;
                    }
                    i2++;
                }
            }
            if (method == null) {
                throw new java.lang.NoSuchMethodException("no isUid*(int) on " + objInvoke.getClass().getName());
            }
            java.lang.Object objInvoke2 = method.invoke(objInvoke, java.lang.Integer.valueOf(i));
            zBooleanValue = objInvoke2 instanceof java.lang.Boolean ? ((java.lang.Boolean) objInvoke2).booleanValue() : true;
            if (sUidFgCache.size() > 256) {
                sUidFgCache.clear();
            }
            java.util.Map<java.lang.Integer, long[]> map = sUidFgCache;
            java.lang.Integer numValueOf = java.lang.Integer.valueOf(i);
            long[] jArr2 = new long[2];
            jArr2[0] = jUptimeMillis + FG_CACHE_TTL_MS;
            jArr2[1] = zBooleanValue ? 1L : 0L;
            map.put(numValueOf, jArr2);
            return zBooleanValue;
        } catch (java.lang.Throwable th2) {
            err(th2, "uidfg");
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int callingUid() {
        try {
            java.lang.reflect.Method declaredMethod = sCallingUid;
            if (declaredMethod == null) {
                declaredMethod = java.lang.Class.forName("android.os.Binder").getDeclaredMethod("getCallingUid", new java.lang.Class[0]);
                sCallingUid = declaredMethod;
            }
            java.lang.Object objInvoke = declaredMethod.invoke(null, new java.lang.Object[0]);
            if (objInvoke instanceof java.lang.Integer) {
                return ((java.lang.Integer) objInvoke).intValue();
            }
        } catch (java.lang.Throwable th) {
            err(th, "callingUid");
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String[] pkgForUid(int i) {
        java.lang.String[] strArr;
        if (i <= 0) {
            return new java.lang.String[0];
        }
        java.lang.String[] strArr2 = sUidPkgCache.get(java.lang.Integer.valueOf(i));
        if (strArr2 == null) {
            java.lang.String[] strArr3 = new java.lang.String[0];
            strArr = strArr3;
            try {
                java.lang.Object objInvoke = forNameBoth("android.app.AppGlobals").getDeclaredMethod("getPackageManager", new java.lang.Class[0]).invoke(null, new java.lang.Object[0]);
                java.lang.Object objInvoke2 = objInvoke.getClass().getMethod("getPackagesForUid", java.lang.Integer.TYPE).invoke(objInvoke, java.lang.Integer.valueOf(i));
                strArr = objInvoke2 instanceof java.lang.String[] ? (java.lang.String[]) objInvoke2 : strArr3;
            } catch (java.lang.Throwable th) {
                err(th, "pkgForUid");
            }
            if (sUidPkgCache.size() > 512) {
                sUidPkgCache.clear();
            }
            sUidPkgCache.put(java.lang.Integer.valueOf(i), strArr);
            return strArr;
        }
        return strArr2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String firstPolicyPkg(java.lang.String[] strArr) {
        if (strArr == null) {
            return null;
        }
        for (java.lang.String str : strArr) {
            if (isPolicyPkg(str)) {
                return str;
            }
        }
        return null;
    }

    private static java.lang.Class<?> hostClass(java.lang.ClassLoader classLoader, java.lang.String str) throws java.lang.Throwable {
        java.lang.Throwable th;
        if (classLoader != null) {
            try {
                java.lang.Class<?> cls = java.lang.Class.forName(str, false, classLoader);
                noteLoader("lpp.classLoader");
                return cls;
            } catch (java.lang.Throwable th2) {
            }
        }
        try {
            java.lang.Class<?> cls2 = java.lang.Class.forName(str, false, java.lang.ClassLoader.getSystemClassLoader());
            noteLoader("systemClassLoader");
            return cls2;
        } catch (java.lang.Throwable th3) {
            try {
                java.lang.Class<?> cls3 = java.lang.Class.forName(str);
                noteLoader("module-delegate");
                return cls3;
            } catch (java.lang.Throwable th4) {
                try {
                    java.lang.ClassLoader contextClassLoader = java.lang.Thread.currentThread().getContextClassLoader();
                    if (contextClassLoader != null) {
                        java.lang.Class<?> cls4 = java.lang.Class.forName(str, false, contextClassLoader);
                        noteLoader("contextClassLoader");
                        return cls4;
                    }
                    th = th4;
                } catch (java.lang.Throwable th5) {
                    th = th5;
                }
                java.lang.Class<?> cls5 = java.lang.Class.forName("android.app.ActivityThread");
                java.lang.Object objInvoke = cls5.getDeclaredMethod("currentActivityThread", new java.lang.Class[0]).invoke(null, new java.lang.Object[0]);
                if (objInvoke != null) {
                    java.lang.Object objInvoke2 = cls5.getDeclaredMethod("getSystemContext", new java.lang.Class[0]).invoke(objInvoke, new java.lang.Object[0]);
                    java.lang.ClassLoader classLoader2 = (java.lang.ClassLoader) objInvoke2.getClass().getMethod("getClassLoader", new java.lang.Class[0]).invoke(objInvoke2, new java.lang.Object[0]);
                    if (classLoader2 != null) {
                        java.lang.Class<?> cls6 = java.lang.Class.forName(str, false, classLoader2);
                        noteLoader("systemContext.getClassLoader");
                        return cls6;
                    }
                }
                th = th;
                try {
                    com.tamer.qq.hooks.HookUtil.log("hostClass ALL loaders failed for " + str + " lpp=" + safeDesc(classLoader) + " sys=" + safeDesc(java.lang.ClassLoader.getSystemClassLoader()));
                } catch (java.lang.Throwable th6) {
                }
                if (th != null) {
                    throw th;
                }
                throw new java.lang.ClassNotFoundException(str);
            }
        }
    }

    private static java.lang.String safeDesc(java.lang.ClassLoader classLoader) {
        if (classLoader == null) {
            return "null";
        }
        try {
            return classLoader.toString();
        } catch (java.lang.Throwable th) {
            return "?";
        }
    }

    private static void noteLoader(java.lang.String str) {
        if (sLoaderDesc == null) {
            sLoaderDesc = str;
            com.tamer.qq.hooks.HookUtil.log("SystemGuard host classes resolved via " + str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object field(java.lang.Object obj, java.lang.String str) throws java.lang.Throwable {
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
            try {
                java.lang.reflect.Field declaredField = superclass.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField.get(obj);
            } catch (java.lang.NoSuchFieldException e) {
            }
        }
        throw new java.lang.NoSuchFieldException(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void err(java.lang.Throwable th, java.lang.String str) {
        int iIncrementAndGet = sErr.incrementAndGet();
        if (iIncrementAndGet <= 5 || iIncrementAndGet % 200 == 0) {
            com.tamer.qq.hooks.HookUtil.log("SystemGuard " + str + " callback error #" + iIncrementAndGet + ": " + th);
        }
    }

    private static void hookAlarms(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(hostClass(classLoader, "com.android.server.alarm.AlarmManagerService"), "setImpl", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.SystemGuard.2
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    int iCallingUid;
                    java.lang.String strFirstPolicyPkg;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 4 && (objArr[0] instanceof java.lang.Integer) && (objArr[2] instanceof java.lang.Long) && ((java.lang.Long) objArr[2]).longValue() == 0) {
                            int iIntValue = ((java.lang.Integer) objArr[0]).intValue();
                            if ((iIntValue == 0 || iIntValue == 2) && (iCallingUid = com.tamer.qq.hooks.SystemGuard.callingUid()) > 0 && (strFirstPolicyPkg = com.tamer.qq.hooks.SystemGuard.firstPolicyPkg(com.tamer.qq.hooks.SystemGuard.pkgForUid(iCallingUid))) != null && com.tamer.qq.hooks.SystemGuard.shouldRestrain(strFirstPolicyPkg, iCallingUid)) {
                                objArr[2] = java.lang.Long.valueOf(com.tamer.qq.hooks.SystemGuard.ALARM_WINDOW_MS);
                                if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sHit, 5, 100)) {
                                    com.tamer.qq.hooks.HookUtil.log("sys: alarm exact->10m uid=" + iCallingUid + " pkg=" + strFirstPolicyPkg + " type=" + iIntValue + " #" + com.tamer.qq.hooks.SystemGuard.sHit.get());
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.SystemGuard.err(th, "alarm");
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("hookedAll AlarmManagerService#setImpl");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("SystemGuard alarm hook FAILED: " + th);
        }
    }

    private static void hookWakeLocks(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(hostClass(classLoader, "com.android.server.power.PowerManagerService"), "acquireWakeLockInternal", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.SystemGuard.3
                /* JADX WARN: Code duplicated, block: B:26:0x007b  */
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.String str;
                    java.lang.String str2 = null;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null) {
                            int length = objArr.length;
                            int i = 0;
                            while (i < length) {
                                java.lang.Object obj = objArr[i];
                                if (!(obj instanceof java.lang.String)) {
                                    str = str2;
                                } else if (!com.tamer.qq.hooks.SystemGuard.callExempt((java.lang.String) obj)) {
                                    if (str2 == null && com.tamer.qq.hooks.SystemGuard.isPolicyPkg((java.lang.String) obj)) {
                                        str = (java.lang.String) obj;
                                    } else {
                                        str = str2;
                                    }
                                } else {
                                    return;
                                }
                                i++;
                                str2 = str;
                            }
                            if (str2 != null && com.tamer.qq.hooks.SystemGuard.shouldRestrain(str2, com.tamer.qq.hooks.SystemGuard.callingUid())) {
                                methodHookParam.setResult((java.lang.Object) null);
                                if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sHit, 5, 100)) {
                                    com.tamer.qq.hooks.HookUtil.log("sys: denied wakelock pkg=" + str2 + " #" + com.tamer.qq.hooks.SystemGuard.sHit.get());
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.SystemGuard.err(th, "wakelock");
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("hookedAll PowerManagerService#acquireWakeLockInternal");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("SystemGuard wakelock hook FAILED: " + th);
        }
    }

    private static void hookServices(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(hostClass(classLoader, "com.android.server.am.ActiveServices"), "bringUpServiceLocked", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.SystemGuard.4
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    java.lang.Object obj;
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length != 0 && (obj = objArr[0]) != null && "ServiceRecord".equals(obj.getClass().getSimpleName())) {
                            java.lang.Object objField = com.tamer.qq.hooks.SystemGuard.field(obj, "packageName");
                            if (objField instanceof java.lang.String) {
                                java.lang.String str = (java.lang.String) objField;
                                if (com.tamer.qq.hooks.SystemGuard.isPolicyPkg(str)) {
                                    try {
                                        java.lang.Object objField2 = com.tamer.qq.hooks.SystemGuard.field(obj, "name");
                                        if (objField2 != null && com.tamer.qq.hooks.SystemGuard.callExempt(objField2.toString())) {
                                            return;
                                        }
                                    } catch (java.lang.Throwable th) {
                                    }
                                    if (com.tamer.qq.hooks.SystemGuard.shouldRestrain(str, com.tamer.qq.hooks.SystemGuard.callingUid())) {
                                        methodHookParam.setResult((java.lang.Object) null);
                                        if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sHit, 5, 100)) {
                                            com.tamer.qq.hooks.HookUtil.log("sys: blocked service bringup pkg=" + str + " #" + com.tamer.qq.hooks.SystemGuard.sHit.get());
                                        }
                                    }
                                }
                            }
                        }
                    } catch (java.lang.Throwable th2) {
                        com.tamer.qq.hooks.SystemGuard.err(th2, "service");
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("hookedAll ActiveServices#bringUpServiceLocked");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("SystemGuard service hook FAILED: " + th);
        }
    }

    private static void hookPushPerm(java.lang.ClassLoader classLoader) {
        try {
            de.robv.android.xposed.XposedBridge.hookAllMethods(hostClass(classLoader, "com.android.server.am.ActivityManagerService"), "checkComponentPermission", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.SystemGuard.5
                protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length >= 3 && (objArr[0] instanceof java.lang.String)) {
                            java.lang.String str = (java.lang.String) objArr[0];
                            if (com.tamer.qq.hooks.SystemGuard.isPushPerm(str) && (objArr[2] instanceof java.lang.Integer)) {
                                int iIntValue = ((java.lang.Integer) objArr[2]).intValue();
                                if (com.tamer.qq.hooks.SystemGuard.firstPolicyPkg(com.tamer.qq.hooks.SystemGuard.pkgForUid(iIntValue)) != null) {
                                    methodHookParam.setResult(0);
                                    if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sPushPermHit, 5, 50)) {
                                        com.tamer.qq.hooks.HookUtil.log("sys: granted push perm " + str + " uid=" + iIntValue + " #" + com.tamer.qq.hooks.SystemGuard.sPushPermHit.get());
                                    }
                                }
                            }
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.SystemGuard.err(th, "pushperm");
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.log("SystemGuard armed AMS#checkComponentPermission (push perm grant)");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("SystemGuard pushPerm hook FAILED: " + th);
        }
    }

    private static void hookMiPushDelivery(java.lang.ClassLoader classLoader) {
        java.lang.Object[][] objArr = {new java.lang.Object[]{"com.android.server.pm.IPackageManagerBase", new java.lang.String[]{"queryIntentReceivers", "queryBroadcastReceivers", "queryBroadcastReceiversAsUser"}}};
        for (int i = 0; i < objArr.length; i++) {
            java.lang.String str = (java.lang.String) objArr[i][0];
            java.lang.String[] strArr = (java.lang.String[]) objArr[i][1];
            java.lang.Class<?> clsHostClass = null;
            for (int i2 = 0; i2 < strArr.length; i2++) {
                if (clsHostClass == null) {
                    try {
                        clsHostClass = hostClass(classLoader, str);
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("SystemGuard mipush pm arm " + str + "#" + strArr[i2] + " failed: " + th);
                    }
                }
                java.util.Set setHookAllMethods = de.robv.android.xposed.XposedBridge.hookAllMethods(clsHostClass, strArr[i2], fakeReceiverHook(clsHostClass, strArr[i2]));
                com.tamer.qq.hooks.HookUtil.log("SystemGuard mipush pm arm " + str + "#" + strArr[i2] + " hooks=" + (setHookAllMethods == null ? "?" : java.lang.String.valueOf(setHookAllMethods.size())));
            }
        }
        try {
            java.lang.Class<?> clsHostClass2 = hostClass(classLoader, "com.android.server.am.ActivityManagerService");
            java.util.Set setHookAllMethods2 = de.robv.android.xposed.XposedBridge.hookAllMethods(clsHostClass2, "broadcastIntentWithFeature", sRewriteDelivery);
            com.tamer.qq.hooks.HookUtil.log("SystemGuard mipush bc arm hooks=" + (setHookAllMethods2 == null ? "?" : java.lang.String.valueOf(setHookAllMethods2.size())));
            if (setHookAllMethods2 == null || setHookAllMethods2.isEmpty()) {
                java.util.Set setHookAllMethods3 = de.robv.android.xposed.XposedBridge.hookAllMethods(clsHostClass2, "broadcastIntent", sRewriteDelivery);
                com.tamer.qq.hooks.HookUtil.log("SystemGuard mipush bc arm(broadcastIntent) hooks=" + (setHookAllMethods3 == null ? "?" : java.lang.String.valueOf(setHookAllMethods3.size())));
            }
        } catch (java.lang.Throwable th2) {
            com.tamer.qq.hooks.HookUtil.log("SystemGuard mipush broadcast arm FAILED: " + th2);
        }
    }

    private static de.robv.android.xposed.XC_MethodHook fakeReceiverHook(final java.lang.Class<?> cls, final java.lang.String str) {
        final java.lang.String name = cls == null ? "?" : cls.getName();
        return new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.SystemGuard.6
            protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                java.lang.String action;
                java.lang.Object objBuildResolveInfo;
                android.content.Intent intent = null;
                try {
                    java.lang.Object[] objArr = methodHookParam.args;
                    if (objArr != null) {
                        for (int i = 0; i < objArr.length; i++) {
                            if (objArr[i] instanceof android.content.Intent) {
                                intent = (android.content.Intent) objArr[i];
                                break;
                            }
                        }
                    }
                    if (intent != null && (action = intent.getAction()) != null && action.startsWith(com.tamer.qq.hooks.SystemGuard.MIPUSH_ACTION)) {
                        if (com.tamer.qq.hooks.SystemGuard.sBcThread == null || java.lang.Thread.currentThread() != com.tamer.qq.hooks.SystemGuard.sBcThread) {
                            java.lang.String strMipushTargetPkg = com.tamer.qq.hooks.SystemGuard.mipushTargetPkg(intent);
                            if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sQuerySeen, 20, 200)) {
                                android.content.ComponentName component = intent.getComponent();
                                com.tamer.qq.hooks.HookUtil.log("sys: mipush query owner=" + name + " action=" + action + " pkg=" + com.tamer.qq.hooks.SystemGuard.intentStr(intent, "getPackage") + " comp=" + (component == null ? "null" : com.tamer.qq.hooks.SystemGuard.intentStr(component, "getPackageName") + "/" + com.tamer.qq.hooks.SystemGuard.intentStr(component, "getClassName")) + " hit=" + (strMipushTargetPkg != null) + " #" + com.tamer.qq.hooks.SystemGuard.sQuerySeen.get());
                            }
                            if (strMipushTargetPkg != null) {
                                java.lang.Object result = methodHookParam.getResult();
                                if (com.tamer.qq.hooks.SystemGuard.nothingFound(result) && (objBuildResolveInfo = com.tamer.qq.hooks.SystemGuard.buildResolveInfo(strMipushTargetPkg)) != null) {
                                    java.util.ArrayList arrayList = new java.util.ArrayList();
                                    arrayList.add(objBuildResolveInfo);
                                    java.lang.Object objWrapList = com.tamer.qq.hooks.SystemGuard.wrapList(cls, str, result, arrayList);
                                    if (objWrapList == null) {
                                        com.tamer.qq.hooks.HookUtil.log("sys: mipush fake skipped, result shape unknown " + str + " orig=" + (result == null ? "null" : result.getClass()));
                                        return;
                                    }
                                    methodHookParam.setResult(objWrapList);
                                    if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sFakeRecvHit, 5, 50)) {
                                        com.tamer.qq.hooks.HookUtil.log("sys: faked mipush receiver for " + strMipushTargetPkg + " via " + name + "#" + str + " as " + objWrapList.getClass().getSimpleName() + " #" + com.tamer.qq.hooks.SystemGuard.sFakeRecvHit.get());
                                        return;
                                    }
                                    return;
                                }
                                return;
                            }
                            return;
                        }
                        if (com.tamer.qq.hooks.HookUtil.sample(com.tamer.qq.hooks.SystemGuard.sSelfResolveSkip, 20, 200)) {
                            com.tamer.qq.hooks.HookUtil.log("sys: mipush query is AMS self-resolve, left real #" + com.tamer.qq.hooks.SystemGuard.sSelfResolveSkip.get());
                        }
                    }
                } catch (java.lang.Throwable th) {
                    com.tamer.qq.hooks.SystemGuard.err(th, "mipush-pm");
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String mipushTargetPkg(java.lang.Object obj) {
        android.content.Intent intent;
        java.lang.String action;
        java.lang.String[] strArr;
        android.content.ComponentName component;
        try {
            if (!(obj instanceof android.content.Intent) || (action = (intent = (android.content.Intent) obj).getAction()) == null || !action.startsWith(MIPUSH_ACTION)) {
                return null;
            }
            java.lang.String strIntentStr = intentStr(intent, "getPackage");
            if (strIntentStr == null && (component = intent.getComponent()) != null) {
                strIntentStr = intentStr(component, "getPackageName");
            }
            if (strIntentStr == null || (strArr = sPkgs) == null) {
                return null;
            }
            for (java.lang.String str : strArr) {
                if (strIntentStr.equals(str)) {
                    return strIntentStr;
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            err(th, "mipush-pkg");
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String intentStr(java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.Object objInvoke = obj.getClass().getMethod(str, new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
            if (objInvoke instanceof java.lang.String) {
                return (java.lang.String) objInvoke;
            }
            return null;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean nothingFound(java.lang.Object obj) {
        boolean zIsEmpty;
        if (obj == null) {
            return true;
        }
        if (!(obj instanceof java.util.List)) {
            try {
                java.lang.Object objInvoke = obj.getClass().getMethod("getList", new java.lang.Class[0]).invoke(obj, new java.lang.Object[0]);
                if (objInvoke instanceof java.util.List) {
                    return ((java.util.List) objInvoke).isEmpty();
                }
            } catch (java.lang.Throwable th) {
            }
            return false;
        }
        zIsEmpty = ((java.util.List) obj).isEmpty();
        return zIsEmpty;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object buildResolveInfo(java.lang.String str) {
        try {
            java.lang.Class<?> cls = java.lang.Class.forName("android.content.pm.ActivityInfo");
            java.lang.Object objNewInstance = cls.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
            cls.getField("packageName").set(objNewInstance, str);
            cls.getField("name").set(objNewInstance, MIPUSH_FAKE_RECEIVER);
            cls.getField("processName").set(objNewInstance, str);
            try {
                java.lang.Class<?> cls2 = java.lang.Class.forName("android.content.pm.ApplicationInfo");
                java.lang.Object objNewInstance2 = cls2.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
                cls2.getField("packageName").set(objNewInstance2, str);
                cls.getField("applicationInfo").set(objNewInstance, objNewInstance2);
                cls.getField("exported").setBoolean(objNewInstance, true);
            } catch (java.lang.Throwable th) {
            }
            java.lang.Class<?> cls3 = java.lang.Class.forName("android.content.pm.ResolveInfo");
            java.lang.Object objNewInstance3 = cls3.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
            cls3.getField("activityInfo").set(objNewInstance3, objNewInstance);
            return objNewInstance3;
        } catch (java.lang.Throwable th2) {
            err(th2, "mipush-ri");
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object wrapList(java.lang.Class<?> cls, java.lang.String str, java.lang.Object obj, java.util.List<java.lang.Object> list) {
        try {
            java.lang.Class<?> cls2 = obj != null ? obj.getClass() : returnTypeOf(cls, str);
            if (cls2 == null) {
                return null;
            }
            return !cls2.isInstance(list) ? java.lang.Class.forName("android.content.pm.ParceledListSlice").getConstructor(java.util.List.class).newInstance(list) : list;
        } catch (java.lang.Throwable th) {
            err(th, "mipush-wrap");
            return null;
        }
    }

    private static java.lang.Class<?> returnTypeOf(java.lang.Class<?> cls, java.lang.String str) {
        if (cls == null) {
            return null;
        }
        try {
            java.lang.reflect.Method[] declaredMethods = cls.getDeclaredMethods();
            for (int i = 0; i < declaredMethods.length; i++) {
                if (str.equals(declaredMethods[i].getName())) {
                    return declaredMethods[i].getReturnType();
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            err(th, "mipush-rt");
            return null;
        }
    }

    private SystemGuard() {
    }
}
