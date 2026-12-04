# -*- coding: utf-8 -*-
"""QQTamer 自包含构建脚本（只依赖 Python 3 + Android SDK build-tools）。

上游的 tools/build_module.py 依赖共享构件 common/builder.py（未随仓库发布），
从本仓库直接构建会失败。这里给出一条等价、可复现的流水线：

    javac(UTF-8, --release 8) -> d8 -> aapt2 编译/链接资源 -> 打包 assets
    -> zipalign -> apksigner 签名

用法：
    python tools/build_apk.py [--debug]

环境变量：
    ANDROID_HOME / ANDROID_SDK_ROOT  指向 SDK（默认读 local.properties 或常见安装路径）
    QQTAMER_KEYSTORE                 签名库路径（默认 ~/.android/debug.keystore）

产物：dist/QQTamer-v<version_name>.apk
"""

import os
import re
import shutil
import subprocess
import sys
import zipfile

PROJ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BUILD = os.path.join(PROJ, "build")
DIST = os.path.join(PROJ, "dist")
SRC = os.path.join(PROJ, "app", "src", "main")
JAVA_SRC = os.path.join(SRC, "java")
ASSETS = os.path.join(SRC, "assets")
RES = os.path.join(SRC, "res")

BUILD_TOOLS_VERSION = "36.0.0"
COMPILE_SDK = 36
MIN_SDK = 26
TARGET_SDK = 34
XPOSED_API_JAR = os.path.expanduser(
    r"~\.gradle\caches\modules-2\files-2.1\de.robv.android.xposed\api\82"
    r"\35866b507b360d4789ff389ad7386b6e8bbf6cc4\api-82.jar"
)


def log(msg):
    print("[build] " + msg, flush=True)


def die(msg):
    print("[build][ERROR] " + msg, file=sys.stderr, flush=True)
    sys.exit(1)


def read_module_conf():
    """读取 module_conf.py 里的 MODULE 字典（不执行任意代码，简单正则取值）。"""
    path = os.path.join(PROJ, "module_conf.py")
    text = open(path, encoding="utf-8").read()
    conf = {}
    for key in ("package", "version_name", "version_code", "app_label",
                "xposed_description", "xposed_scope", "dist_name"):
        m = re.search(r'"%s"\s*:\s*([uU]?"([^"]*)"|\d+)' % key, text)
        if not m:
            die("module_conf.py 缺少字段: " + key)
        raw = m.group(1)
        if raw.startswith(("u\"", "U\"")):
            conf[key] = m.group(2)
        elif raw.startswith('"'):
            conf[key] = m.group(2)
        else:
            conf[key] = int(raw)
    return conf


def find_sdk():
    for env in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        path = os.environ.get(env)
        if path and os.path.isdir(path):
            return path
    local = os.path.join(PROJ, "local.properties")
    if os.path.isfile(local):
        for line in open(local, encoding="utf-8"):
            if line.strip().startswith("sdk.dir"):
                return line.split("=", 1)[1].strip().replace("\\:", ":").replace("\\\\", "\\")
    for cand in (
        os.path.expanduser(r"~\AppData\Local\Android\Sdk"),
        r"C:\Android\Sdk",
    ):
        if os.path.isdir(cand):
            return cand
    die("找不到 Android SDK：请设置 ANDROID_HOME 或在 local.properties 写 sdk.dir")


def run(cmd, **kwargs):
    log(" ".join(str(c) for c in cmd))
    proc = subprocess.run(cmd, **kwargs)
    if proc.returncode != 0:
        die("命令失败(%d): %s" % (proc.returncode, cmd[0]))


def write_manifest(conf):
    scope = conf["xposed_scope"]
    xml = """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="{package}"
    android:versionCode="{version_code}"
    android:versionName="{version_name}">
    <uses-sdk android:minSdkVersion="{min_sdk}" android:targetSdkVersion="{target_sdk}" />
    <application
        android:allowBackup="false"
        android:icon="@drawable/ic_launcher"
        android:label="@string/app_name">
        <activity
            android:name="com.tamer.qq.ui.SettingsActivity"
            android:exported="true"
            android:label="@string/app_name">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="de.robv.android.xposed.category.MODULE_SETTINGS" />
            </intent-filter>
        </activity>
        <provider
            android:name="com.tamer.qq.ConfigProvider"
            android:authorities="com.tamer.qq.config"
            android:exported="true" />
        <meta-data android:name="xposedmodule" android:value="true" />
        <meta-data android:name="xposeddescription" android:value="{description}" />
        <meta-data android:name="xposedminversion" android:value="93" />
        <meta-data android:name="xposedscope" android:value="{scope}" />
    </application>
</manifest>
""".format(package=conf["package"], version_code=conf["version_code"],
           version_name=conf["version_name"], min_sdk=MIN_SDK,
           target_sdk=TARGET_SDK, description=conf["xposed_description"],
           scope=scope)
    path = os.path.join(BUILD, "AndroidManifest.xml")
    with open(path, "w", encoding="utf-8") as fh:
        fh.write(xml)
    return path


def collect_java():
    files = []
    for root, _dirs, names in os.walk(JAVA_SRC):
        for name in names:
            if name.endswith(".java"):
                files.append(os.path.join(root, name))
    if not files:
        die("没有找到 Java 源码")
    return files


def ensure_theme_asset():
    """主题包 asset 体积大、且已在仓库的发布 APK 里，构建时按需抽取，避免重复入库。"""
    target = os.path.join(ASSETS, "qq8211_theme810_pack.tar.gz")
    if os.path.isfile(target):
        return target
    for apk in (os.path.join(PROJ, "apk", "QQTamer-v1.4.95.apk"),
                os.path.join(PROJ, "apk", "QQTamer-v1.1.3.apk")):
        if os.path.isfile(apk):
            with zipfile.ZipFile(apk) as z:
                try:
                    data = z.read("assets/qq8211_theme810_pack.tar.gz")
                except KeyError:
                    continue
            with open(target, "wb") as fh:
                fh.write(data)
            log("theme pack extracted from " + os.path.basename(apk))
            return target
    log("WARN: 主题包 asset 缺失（夜间主题修复在 Play 版不可用）")
    return None


def main():
    conf = read_module_conf()
    sdk = find_sdk()
    bt = os.path.join(sdk, "build-tools", BUILD_TOOLS_VERSION)
    aapt2 = os.path.join(bt, "aapt2.exe" if os.name == "nt" else "aapt2")
    zipalign = os.path.join(bt, "zipalign.exe" if os.name == "nt" else "zipalign")
    apksigner = os.path.join(bt, "apksigner.bat" if os.name == "nt" else "apksigner")
    d8 = os.path.join(bt, "lib", "d8.jar")
    android_jar = os.path.join(sdk, "platforms", "android-%d" % COMPILE_SDK, "android.jar")
    for path in (aapt2, zipalign, apksigner, d8, android_jar):
        if not os.path.isfile(path):
            die("缺少构建工具: " + path)
    if not os.path.isfile(XPOSED_API_JAR):
        die("缺少 Xposed API 82 jar: " + XPOSED_API_JAR +
            "\n（可用 Gradle 拉一次 de.robv.android.xposed:api:82）")

    if os.path.isdir(BUILD):
        shutil.rmtree(BUILD)
    os.makedirs(BUILD)
    os.makedirs(DIST, exist_ok=True)

    manifest = write_manifest(conf)

    # 1) 资源
    res_zip = os.path.join(BUILD, "res.zip")
    run([aapt2, "compile", "--dir", RES, "-o", res_zip])

    base_apk = os.path.join(BUILD, "base.apk")
    gen_dir = os.path.join(BUILD, "gen")
    run([aapt2, "link", "-o", base_apk, "-I", android_jar,
         "--manifest", manifest, "--java", gen_dir,
         "--min-sdk-version", str(MIN_SDK),
         "--target-sdk-version", str(TARGET_SDK),
         "--auto-add-overlay", res_zip])

    # 2) 编译 Java
    classes = os.path.join(BUILD, "classes")
    os.makedirs(classes)
    java_files = collect_java()
    log("javac %d 个源文件" % len(java_files))
    run(["javac", "-nowarn", "-encoding", "UTF-8", "-source", "8", "-target", "8",
         "-bootclasspath", android_jar, "-cp", XPOSED_API_JAR,
         "-d", classes] + java_files, stdout=subprocess.DEVNULL)

    # 3) dex
    classes_jar = os.path.join(BUILD, "classes.jar")
    with zipfile.ZipFile(classes_jar, "w", zipfile.ZIP_DEFLATED) as jar:
        for root, _dirs, names in os.walk(classes):
            for name in names:
                if name.endswith(".class"):
                    full = os.path.join(root, name)
                    jar.write(full, os.path.relpath(full, classes).replace("\\", "/"))
    dex_dir = os.path.join(BUILD, "dex")
    os.makedirs(dex_dir)
    run(["java", "-cp", d8, "com.android.tools.r8.D8",
         "--release", "--min-api", str(MIN_SDK),
         "--lib", android_jar, "--lib", XPOSED_API_JAR,
         "--output", dex_dir, classes_jar], stdout=subprocess.DEVNULL)
    dex = os.path.join(dex_dir, "classes.dex")
    if not os.path.isfile(dex):
        die("d8 未产出 classes.dex")

    # 4) 组包
    ensure_theme_asset()
    unsigned = os.path.join(BUILD, "unsigned.apk")
    with zipfile.ZipFile(base_apk) as zin, zipfile.ZipFile(unsigned, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            zout.writestr(item, zin.read(item.filename))
        zout.write(dex, "classes.dex")
        for root, _dirs, names in os.walk(ASSETS):
            for name in names:
                full = os.path.join(root, name)
                rel = os.path.relpath(full, ASSETS).replace("\\", "/")
                zout.write(full, "assets/" + rel)

    aligned = os.path.join(BUILD, "aligned.apk")
    run([zipalign, "-p", "-f", "4", unsigned, aligned])

    out_name = conf["dist_name"] % conf["version_name"]
    out_apk = os.path.join(DIST, out_name)
    keystore = os.environ.get("QQTAMER_KEYSTORE") or os.path.expanduser(r"~\.android\debug.keystore")
    if not os.path.isfile(keystore):
        die("找不到签名库: " + keystore)
    run([apksigner, "sign", "--ks", keystore, "--ks-pass", "pass:android",
         "--key-pass", "pass:android", "--ks-key-alias", "androiddebugkey",
         "--out", out_apk, aligned], stdout=subprocess.DEVNULL)

    size = os.path.getsize(out_apk)
    log("APK -> %s (%.1f MB)" % (out_apk, size / 1048576.0))


if __name__ == "__main__":
    main()
