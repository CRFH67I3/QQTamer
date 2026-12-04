package com.tamer.qq;

/* JADX INFO: loaded from: classes.dex */
public class ConfigProvider extends android.content.ContentProvider {
    public static final java.lang.String AUTHORITY = "com.tamer.qq.config";
    public static final java.lang.String URI = "content://com.tamer.qq.config/prefs";

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        ensureGrant();
        return true;
    }

    public static void ensureGrant(android.content.Context context) {
        try {
            context.grantUriPermission(com.tamer.qq.QQConfig.TARGET_PKG, android.net.Uri.parse("content://com.tamer.qq.config/prefs"), 65);
        } catch (java.lang.Throwable th) {
            android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "grant failed: " + th);
        }
    }

    private void ensureGrant() {
        try {
            ensureGrant(getContext());
        } catch (java.lang.Throwable th) {
        }
    }

    @Override // android.content.ContentProvider
    public android.os.ParcelFileDescriptor openFile(android.net.Uri uri, java.lang.String str) throws java.io.FileNotFoundException {
        if (str != null && str.indexOf(119) >= 0) {
            throw new java.io.FileNotFoundException("read-only provider");
        }
        java.io.File parentFile = getContext().getFilesDir().getParentFile();
        java.io.File[] fileArr = {new java.io.File(new java.io.File(parentFile, "shared_prefs"), "qq_tamer_config.xml"), new java.io.File(parentFile, "qq_tamer_config.xml")};
        for (int i = 0; i < fileArr.length; i++) {
            android.util.Log.i(com.tamer.qq.hooks.HookUtil.TAG, "provider candidate[" + i + "]=" + fileArr[i].getAbsolutePath() + " exists=" + fileArr[i].isFile());
            if (fileArr[i].isFile()) {
                return android.os.ParcelFileDescriptor.open(fileArr[i], 268435456);
            }
        }
        throw new java.io.FileNotFoundException("prefs xml not found under " + parentFile);
    }

    @Override // android.content.ContentProvider
    public android.database.Cursor query(android.net.Uri uri, java.lang.String[] strArr, java.lang.String str, java.lang.String[] strArr2, java.lang.String str2) {
        return null;
    }

    @Override // android.content.ContentProvider
    public java.lang.String getType(android.net.Uri uri) {
        return "text/xml";
    }

    @Override // android.content.ContentProvider
    public android.net.Uri insert(android.net.Uri uri, android.content.ContentValues contentValues) {
        return null;
    }

    @Override // android.content.ContentProvider
    public int delete(android.net.Uri uri, java.lang.String str, java.lang.String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public int update(android.net.Uri uri, android.content.ContentValues contentValues, java.lang.String str, java.lang.String[] strArr) {
        return 0;
    }
}
