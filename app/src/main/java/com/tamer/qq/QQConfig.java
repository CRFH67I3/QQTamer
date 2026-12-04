package com.tamer.qq;

/* JADX INFO: loaded from: classes.dex */
public final class QQConfig {
    public static final java.lang.String ADB_CONF_DIR = "/data/adb/qq_tamer";
    public static final java.lang.String CONF_NAME = "qq_tamer.conf";
    public static final java.lang.String HOST_CONF_NAME = "qq_tamer_host.conf";
    public static final java.lang.String HOST_SPLASH_ACTIVITY = "com.tencent.mobileqq.activity.SplashActivity";
    public static final java.lang.String KEY_CONF_GEN = "conf_gen";
    public static final java.lang.String MODULE_PKG = "com.tamer.qq";
    public static final java.lang.String PREFS_NAME = "qq_tamer_config";
    public static final java.lang.String PROVIDER_URI = "content://com.tamer.qq.config/prefs";
    public static final java.lang.String SYSTEM_PKG = "android";
    public static final java.lang.String TARGET_PKG = "com.tencent.mobileqq";
    private static volatile boolean sProviderDone;
    private static volatile long sProviderLastTry;
    private volatile java.util.Map<java.lang.String, java.lang.String> override;
    private volatile long overrideGen;
    private final android.content.SharedPreferences sp;
    public static final java.lang.String KEY_MASTER = "master_enabled";
    public static final java.lang.String KEY_KEEPALIVE = "power_block_core_keepalive";
    public static final java.lang.String KEY_BG_SERVICES = "power_block_bg_services";
    public static final java.lang.String KEY_WAKELOCK_CAP = "power_cap_wakelocks";
    public static final java.lang.String KEY_ALARM_RELAX = "power_relax_alarms";
    public static final java.lang.String KEY_TOMBSTONE = "power_tombstone_mode";
    public static final java.lang.String KEY_TOMBSTONE_KEEP_PUSH = "power_tombstone_keep_push";
    public static final java.lang.String KEY_DEBUG_ALIVE = "debug_alive_marker";
    public static final java.lang.String KEY_SHAREFIX_LOG = "sharefix_log";
    public static final java.lang.String KEY_SPLASH_AD = "ad_block_splash";
    public static final java.lang.String KEY_SYS_GUARD = "sys_guard_enabled";
    public static final java.lang.String KEY_SYS_ALARM = "sys_alarm_relax";
    public static final java.lang.String KEY_SYS_WL = "sys_wakelock_night";
    public static final java.lang.String KEY_SYS_SVC = "sys_bg_service_block";
    public static final java.lang.String KEY_SYS_BG_ONLY = "sys_bg_only";
    public static final java.lang.String KEY_SYS_KEEP_CALL = "sys_keep_call";
    public static final java.lang.String KEY_SYS_PUSH_PERM = "sys_push_perm";
    public static final java.lang.String KEY_THEME_FIX = "theme_download_fix";
    public static final java.lang.String KEY_NIGHT_PUSH = "night_theme_push";
    public static final java.lang.String KEY_PUSH_INJECT = "push_inject";
    public static final java.lang.String KEY_MIPUSH_INJECT = "mipush_inject";
    public static final java.lang.String KEY_OPPO_PUSH_INJECT = "oppo_push_inject";
    public static final java.lang.String KEY_VIVO_PUSH_INJECT = "vivo_push_inject";
    public static final java.lang.String KEY_UPGRADE_GUARD = "upgrade_guard";
    public static final java.lang.String KEY_PIC_RAW_ORIGINAL = "pic_raw_original";
    public static final java.lang.String KEY_MSG_PAGE_FIX = "msg_page_fix";
    public static final java.lang.String KEY_BUBBLE_LINE_FIX = "bubble_line_fix";
    /* 以下四项恢复自 v1.1.3 源码：v1.4.95 发布件里被移除，但 9.3.85 上仍然有效 */
    public static final java.lang.String KEY_ENV_CLEAN = "report_clean_env";
    public static final java.lang.String KEY_BEACON_QUIET = "report_quiet_beacon_bg";
    public static final java.lang.String KEY_QFIX_REDIRECT = "hotfix_disable_redirect";
    public static final java.lang.String KEY_DEX_PATCH = "hotfix_block_dexpatch";
    public static final java.lang.String[] BOOLEAN_KEYS = {KEY_MASTER, KEY_KEEPALIVE, KEY_BG_SERVICES, KEY_WAKELOCK_CAP, KEY_ALARM_RELAX, KEY_TOMBSTONE, KEY_TOMBSTONE_KEEP_PUSH, KEY_DEBUG_ALIVE, KEY_SHAREFIX_LOG, KEY_SPLASH_AD, KEY_SYS_GUARD, KEY_SYS_ALARM, KEY_SYS_WL, KEY_SYS_SVC, KEY_SYS_BG_ONLY, KEY_SYS_KEEP_CALL, KEY_SYS_PUSH_PERM, KEY_THEME_FIX, KEY_NIGHT_PUSH, KEY_PUSH_INJECT, KEY_MIPUSH_INJECT, KEY_OPPO_PUSH_INJECT, KEY_VIVO_PUSH_INJECT, KEY_UPGRADE_GUARD, KEY_PIC_RAW_ORIGINAL, KEY_MSG_PAGE_FIX, KEY_BUBBLE_LINE_FIX, KEY_ENV_CLEAN, KEY_BEACON_QUIET, KEY_QFIX_REDIRECT, KEY_DEX_PATCH};
    public static final java.lang.String KEY_SYS_NIGHT_START = "sys_night_start";
    public static final java.lang.String KEY_SYS_NIGHT_END = "sys_night_end";
    public static final java.lang.String KEY_SYS_PACKAGES = "sys_packages";
    public static final java.lang.String KEY_PIC_THUMB_SCALE = "pic_thumb_scale";
    public static final java.lang.String KEY_OPPO_APP_SECRET = "oppo_app_secret";
    public static final java.lang.String KEY_VIVO_API_KEY = "vivo_api_key";
    public static final java.lang.String[] STRING_KEYS = {KEY_SYS_NIGHT_START, KEY_SYS_NIGHT_END, KEY_SYS_PACKAGES, KEY_PIC_THUMB_SCALE, KEY_OPPO_APP_SECRET, KEY_VIVO_API_KEY};
    public static final java.lang.String[] ALL_KEYS = buildAllKeys();
    public static volatile java.lang.String sConfSource = "defaults";

    private static java.lang.String[] buildAllKeys() {
        java.lang.String[] strArr = new java.lang.String[BOOLEAN_KEYS.length + STRING_KEYS.length];
        java.lang.System.arraycopy(BOOLEAN_KEYS, 0, strArr, 0, BOOLEAN_KEYS.length);
        java.lang.System.arraycopy(STRING_KEYS, 0, strArr, BOOLEAN_KEYS.length, STRING_KEYS.length);
        return strArr;
    }

    public QQConfig(android.content.SharedPreferences sharedPreferences) {
        this.sp = sharedPreferences;
    }

    public boolean get(java.lang.String str, boolean z) {
        java.lang.String str2;
        try {
            java.util.Map<java.lang.String, java.lang.String> map = this.override;
            z = (map == null || (str2 = map.get(str)) == null) ? this.sp.getBoolean(str, z) : "true".equals(str2.trim());
        } catch (java.lang.Throwable th) {
        }
        return z;
    }

    public java.lang.String getStr(java.lang.String str, java.lang.String str2) {
        java.lang.String str3;
        try {
            java.util.Map<java.lang.String, java.lang.String> map = this.override;
            if (map == null || (str3 = map.get(str)) == null) {
                return this.sp.getString(str, str2);
            }
            return str3;
        } catch (java.lang.Throwable th) {
            return str2;
        }
    }

    public void applyOverride(java.util.Map<java.lang.String, java.lang.String> map, long j) {
        if (j > this.overrideGen) {
            this.override = map;
            this.overrideGen = j;
        }
    }

    public long getOverrideGen() {
        return this.overrideGen;
    }

    public static boolean defaultValueOf(java.lang.String str) {
        if (KEY_ENV_CLEAN.equals(str) || KEY_QFIX_REDIRECT.equals(str) || KEY_DEX_PATCH.equals(str)) {
            return true;
        }
        if (KEY_BEACON_QUIET.equals(str)) {
            return false;
        }
        if (KEY_MASTER.equals(str) || KEY_KEEPALIVE.equals(str) || KEY_BG_SERVICES.equals(str) || KEY_WAKELOCK_CAP.equals(str)) {
            return true;
        }
        if (!KEY_ALARM_RELAX.equals(str) && !KEY_TOMBSTONE.equals(str)) {
            if (KEY_TOMBSTONE_KEEP_PUSH.equals(str)) {
                return true;
            }
            if (!KEY_DEBUG_ALIVE.equals(str) && !KEY_SHAREFIX_LOG.equals(str)) {
                if (KEY_SPLASH_AD.equals(str)) {
                    return true;
                }
                if (!KEY_SYS_GUARD.equals(str) && !KEY_SYS_ALARM.equals(str) && !KEY_SYS_WL.equals(str) && !KEY_SYS_SVC.equals(str) && !KEY_SYS_BG_ONLY.equals(str)) {
                    return KEY_SYS_KEEP_CALL.equals(str) || KEY_PIC_RAW_ORIGINAL.equals(str) || KEY_UPGRADE_GUARD.equals(str) || KEY_BUBBLE_LINE_FIX.equals(str);
                }
                return false;
            }
            return false;
        }
        return false;
    }

    public static java.lang.String defaultStringOf(java.lang.String str) {
        if (KEY_SYS_NIGHT_START.equals(str)) {
            return "23:30";
        }
        if (KEY_SYS_NIGHT_END.equals(str)) {
            return "07:30";
        }
        return KEY_SYS_PACKAGES.equals(str) ? TARGET_PKG : "";
    }

    public static boolean isStringKey(java.lang.String str) {
        for (java.lang.String str2 : STRING_KEYS) {
            if (str2.equals(str)) {
                return true;
            }
        }
        return false;
    }

    public static com.tamer.qq.QQConfig loadForHook(de.robv.android.xposed.XSharedPreferences xSharedPreferences) {
        com.tamer.qq.QQConfig.ConfSource confSource = null;
        java.util.List<java.lang.String> listCandidatePaths = candidatePaths(xSharedPreferences);
        int i = 0;
        while (i < listCandidatePaths.size()) {
            com.tamer.qq.QQConfig.ConfSource confCandidate = readConfCandidate(listCandidatePaths.get(i), confSrcName(i));
            if (confCandidate == null) {
                confCandidate = confSource;
            } else if (confSource != null && confCandidate.gen <= confSource.gen) {
                confCandidate = confSource;
            }
            i++;
            confSource = confCandidate;
        }
        if (confSource != null && confSource.gen > 0) {
            long jXspGen = xspGen(xSharedPreferences);
            if (jXspGen > confSource.gen) {
                sConfSource = "xsp gen=" + jXspGen;
                return new com.tamer.qq.QQConfig(new com.tamer.qq.QQConfig.XspBackedPrefs(xSharedPreferences));
            }
            sConfSource = confSource.name + " gen=" + confSource.gen;
            return new com.tamer.qq.QQConfig(new com.tamer.qq.QQConfig.MapBackedPrefs(confSource.map));
        }
        if (confSource != null) {
            sConfSource = confSource.name + " (no-gen)";
            return new com.tamer.qq.QQConfig(new com.tamer.qq.QQConfig.MapBackedPrefs(confSource.map));
        }
        sConfSource = "xsp gen=" + xspGen(xSharedPreferences);
        return new com.tamer.qq.QQConfig(new com.tamer.qq.QQConfig.XspBackedPrefs(xSharedPreferences));
    }

    private static java.lang.String confSrcName(int i) {
        if (i == 0) {
            return "host-conf";
        }
        if (i == 1) {
            return "files-conf";
        }
        if (i == 2) {
            return "prefs-conf";
        }
        if (i == 3) {
            return "media-conf";
        }
        if (i == 4) {
            return "adb-conf";
        }
        return i == 5 ? "system-conf" : "tmp-conf";
    }

    private static long xspGen(de.robv.android.xposed.XSharedPreferences xSharedPreferences) {
        try {
            xSharedPreferences.reload();
            return xSharedPreferences.getLong(KEY_CONF_GEN, 0L);
        } catch (java.lang.Throwable th) {
            return 0L;
        }
    }

    private static java.util.List<java.lang.String> candidatePaths(de.robv.android.xposed.XSharedPreferences xSharedPreferences) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        arrayList.add("/data/user/0/com.tencent.mobileqq/files/qq_tamer_host.conf");
        arrayList.add("/data/user/0/com.tamer.qq/files/qq_tamer.conf");
        try {
            java.io.File file = xSharedPreferences.getFile();
            if (file != null && file.getParentFile() != null) {
                arrayList.add(new java.io.File(file.getParentFile(), CONF_NAME).getAbsolutePath());
            }
        } catch (java.lang.Throwable th) {
        }
        arrayList.add("/storage/emulated/0/Android/media/com.tamer.qq/qq_tamer.conf");
        arrayList.add("/data/adb/qq_tamer/qq_tamer.conf");
        arrayList.add("/data/system/qq_tamer.conf");
        arrayList.add("/data/local/tmp/qq_tamer.conf");
        return arrayList;
    }

    private static com.tamer.qq.QQConfig.ConfSource readConfCandidate(java.lang.String str, java.lang.String str2) {
        boolean z = true;
        try {
            java.io.File file = new java.io.File(str);
            if (!file.isFile() || !file.canRead()) {
                return null;
            }
            java.util.HashMap map = new java.util.HashMap();
            long j = 0;
            java.io.BufferedReader bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(new java.io.FileInputStream(file), "UTF-8"));
            while (true) {
                java.lang.String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                if (z) {
                    if (line.startsWith("\ufeff")) {
                        line = line.substring(1);
                        z = false;
                    } else {
                        z = false;
                    }
                }
                int iIndexOf = line.indexOf(61);
                if (iIndexOf > 0) {
                    java.lang.String strTrim = line.substring(0, iIndexOf).trim();
                    java.lang.String strTrim2 = line.substring(iIndexOf + 1).trim();
                    if (KEY_CONF_GEN.equals(strTrim)) {
                        j = java.lang.Long.parseLong(strTrim2);
                    } else if (isStringKey(strTrim)) {
                        map.put(strTrim, strTrim2);
                    } else if ("true".equals(strTrim2)) {
                        map.put(strTrim, "true");
                    } else if ("false".equals(strTrim2)) {
                        map.put(strTrim, "false");
                    }
                }
            }
            bufferedReader.close();
            if (!map.isEmpty()) {
                return new com.tamer.qq.QQConfig.ConfSource(map, j, str2);
            }
        } catch (java.lang.Throwable th) {
        }
        return null;
    }

    private static final class ConfSource {
        final long gen;
        final java.util.Map<java.lang.String, java.lang.String> map;
        final java.lang.String name;

        ConfSource(java.util.Map<java.lang.String, java.lang.String> map, long j, java.lang.String str) {
            this.map = map;
            this.gen = j;
            this.name = str;
        }
    }

    public static com.tamer.qq.QQConfig.ConfSource parseSpXml(java.lang.String str, java.lang.String str2) {
        long j;
        try {
            java.util.HashMap map = new java.util.HashMap();
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("<boolean name=\"([^\"]+)\" value=\"(true|false)\"").matcher(str);
            while (matcher.find()) {
                map.put(matcher.group(1), matcher.group(2));
            }
            java.util.regex.Matcher matcher2 = java.util.regex.Pattern.compile("<string name=\"([^\"]+)\">([^<]*)</string>").matcher(str);
            while (matcher2.find()) {
                map.put(matcher2.group(1), matcher2.group(2));
            }
            java.util.regex.Matcher matcher3 = java.util.regex.Pattern.compile("<long name=\"conf_gen\" value=\"(\\d+)\"").matcher(str);
            if (!matcher3.find()) {
                j = 0;
            } else {
                try {
                    j = java.lang.Long.parseLong(matcher3.group(1));
                } catch (java.lang.Throwable th) {
                    j = 0;
                }
            }
            if (!map.isEmpty()) {
                return new com.tamer.qq.QQConfig.ConfSource(map, j, str2);
            }
        } catch (java.lang.Throwable th2) {
        }
        return null;
    }

    public static void refreshFromProvider(android.content.Context context, com.tamer.qq.QQConfig qQConfig) {
        if (qQConfig != null && context != null) {
            try {
                if (!sProviderDone) {
                    long jUptimeMillis = android.os.SystemClock.uptimeMillis();
                    if (jUptimeMillis - sProviderLastTry >= 10000) {
                        sProviderLastTry = jUptimeMillis;
                        java.io.InputStream inputStreamOpenInputStream = context.getContentResolver().openInputStream(android.net.Uri.parse("content://com.tamer.qq.config/prefs"));
                        if (inputStreamOpenInputStream != null) {
                            try {
                                java.io.ByteArrayOutputStream byteArrayOutputStream = new java.io.ByteArrayOutputStream();
                                byte[] bArr = new byte[4096];
                                while (true) {
                                    int i = inputStreamOpenInputStream.read(bArr);
                                    if (i <= 0) {
                                        break;
                                    } else {
                                        byteArrayOutputStream.write(bArr, 0, i);
                                    }
                                }
                                com.tamer.qq.QQConfig.ConfSource spXml = parseSpXml(byteArrayOutputStream.toString("UTF-8"), "provider");
                                if (spXml != null && spXml.gen > 0 && spXml.gen > qQConfig.getOverrideGen()) {
                                    sProviderDone = true;
                                    qQConfig.applyOverride(spXml.map, spXml.gen);
                                    sConfSource = spXml.name + " gen=" + spXml.gen + " (provider)";
                                }
                            } finally {
                                try {
                                    inputStreamOpenInputStream.close();
                                } catch (java.lang.Throwable th) {
                                }
                            }
                        }
                    }
                }
            } catch (java.lang.Throwable th2) {
                android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "provider fetch failed: " + th2);
            }
        }
    }

    public void applyFromConfText(java.lang.String str, long j, android.content.Context context) {
        if (str == null || j <= 0) {
            return;
        }
        try {
            if (j > this.overrideGen) {
                java.util.HashMap<java.lang.String, java.lang.String> map = new java.util.HashMap<java.lang.String, java.lang.String>();
                java.lang.String[] strArrSplit = str.split("[\\n;]");
                for (int i = 0; i < strArrSplit.length; i++) {
                    java.lang.String strSubstring = strArrSplit[i];
                    if (i == 0 && strSubstring.startsWith("\ufeff")) {
                        strSubstring = strSubstring.substring(1);
                    }
                    int iIndexOf = strSubstring.indexOf(61);
                    if (iIndexOf > 0) {
                        java.lang.String strTrim = strSubstring.substring(0, iIndexOf).trim();
                        java.lang.String strTrim2 = strSubstring.substring(iIndexOf + 1).trim();
                        if (!KEY_CONF_GEN.equals(strTrim)) {
                            if (isStringKey(strTrim)) {
                                map.put(strTrim, strTrim2);
                            } else if ("true".equals(strTrim2) || "false".equals(strTrim2)) {
                                map.put(strTrim, strTrim2);
                            }
                        }
                    }
                }
                if (!map.isEmpty()) {
                    applyOverride(map, j);
                    sConfSource = "intent gen=" + j;
                    if (context != null) {
                        try {
                            java.lang.StringBuilder sb = new java.lang.StringBuilder();
                            for (java.util.Map.Entry<java.lang.String, java.lang.String> entry : map.entrySet()) {
                                sb.append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
                            }
                            sb.append(KEY_CONF_GEN).append('=').append(j).append('\n');
                            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(new java.io.File(context.getFilesDir(), HOST_CONF_NAME));
                            fileOutputStream.write(sb.toString().getBytes("UTF-8"));
                            fileOutputStream.close();
                        } catch (java.lang.Throwable th) {
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th2) {
        }
    }

    private static final class MapBackedPrefs implements android.content.SharedPreferences {
        private final java.util.Map<java.lang.String, java.lang.String> map;

        MapBackedPrefs(java.util.Map<java.lang.String, java.lang.String> map) {
            this.map = map;
        }

        @Override // android.content.SharedPreferences
        public boolean getBoolean(java.lang.String str, boolean z) {
            java.lang.String str2 = this.map.get(str);
            return str2 == null ? z : "true".equals(str2.trim());
        }

        @Override // android.content.SharedPreferences
        public java.lang.String getString(java.lang.String str, java.lang.String str2) {
            java.lang.String str3 = this.map.get(str);
            return str3 == null ? str2 : str3;
        }

        @Override // android.content.SharedPreferences
        public int getInt(java.lang.String str, int i) {
            return i;
        }

        @Override // android.content.SharedPreferences
        public android.content.SharedPreferences.Editor edit() {
            throw new java.lang.UnsupportedOperationException();
        }

        @Override // android.content.SharedPreferences
        public java.util.Map<java.lang.String, ?> getAll() {
            throw new java.lang.UnsupportedOperationException();
        }

        @Override // android.content.SharedPreferences
        public long getLong(java.lang.String str, long j) {
            return j;
        }

        @Override // android.content.SharedPreferences
        public float getFloat(java.lang.String str, float f) {
            return f;
        }

        @Override // android.content.SharedPreferences
        public java.util.Set<java.lang.String> getStringSet(java.lang.String str, java.util.Set<java.lang.String> set) {
            return set;
        }

        @Override // android.content.SharedPreferences
        public boolean contains(java.lang.String str) {
            return this.map.containsKey(str);
        }

        public java.io.File getFilePath() {
            return null;
        }

        @Override // android.content.SharedPreferences
        public void registerOnSharedPreferenceChangeListener(android.content.SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        }

        @Override // android.content.SharedPreferences
        public void unregisterOnSharedPreferenceChangeListener(android.content.SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        }
    }

    private static final class XspBackedPrefs implements android.content.SharedPreferences {
        private final de.robv.android.xposed.XSharedPreferences xsp;

        XspBackedPrefs(de.robv.android.xposed.XSharedPreferences xSharedPreferences) {
            this.xsp = xSharedPreferences;
        }

        private void ensure() {
            try {
                this.xsp.reload();
            } catch (java.lang.Throwable th) {
            }
        }

        @Override // android.content.SharedPreferences
        public boolean getBoolean(java.lang.String str, boolean z) {
            ensure();
            return this.xsp.getBoolean(str, z);
        }

        @Override // android.content.SharedPreferences
        public java.lang.String getString(java.lang.String str, java.lang.String str2) {
            ensure();
            return this.xsp.getString(str, str2);
        }

        @Override // android.content.SharedPreferences
        public int getInt(java.lang.String str, int i) {
            ensure();
            return this.xsp.getInt(str, i);
        }

        @Override // android.content.SharedPreferences
        public android.content.SharedPreferences.Editor edit() {
            throw new java.lang.UnsupportedOperationException();
        }

        @Override // android.content.SharedPreferences
        public java.util.Map<java.lang.String, ?> getAll() {
            throw new java.lang.UnsupportedOperationException();
        }

        @Override // android.content.SharedPreferences
        public long getLong(java.lang.String str, long j) {
            ensure();
            return this.xsp.getLong(str, j);
        }

        @Override // android.content.SharedPreferences
        public float getFloat(java.lang.String str, float f) {
            return f;
        }

        @Override // android.content.SharedPreferences
        public java.util.Set<java.lang.String> getStringSet(java.lang.String str, java.util.Set<java.lang.String> set) {
            return set;
        }

        @Override // android.content.SharedPreferences
        public boolean contains(java.lang.String str) {
            ensure();
            return this.xsp.contains(str);
        }

        public java.io.File getFilePath() {
            try {
                return this.xsp.getFile();
            } catch (java.lang.Throwable th) {
                return null;
            }
        }

        @Override // android.content.SharedPreferences
        public void registerOnSharedPreferenceChangeListener(android.content.SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        }

        @Override // android.content.SharedPreferences
        public void unregisterOnSharedPreferenceChangeListener(android.content.SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        }
    }
}
