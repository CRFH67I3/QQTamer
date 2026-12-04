package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class ShareJumpFix {
    private static boolean LOG_DETAIL;
    private static final java.util.concurrent.atomic.AtomicInteger CALL = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger HIT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger MISS = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger MINI = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger META = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger SEE = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.LinkedHashMap<java.lang.String, java.lang.String> sLinks = new java.util.LinkedHashMap<java.lang.String, java.lang.String>(16, 0.75f, true) { // from class: com.tamer.qq.hooks.ShareJumpFix.1
        @Override // java.util.LinkedHashMap
        protected boolean removeEldestEntry(java.util.Map.Entry<java.lang.String, java.lang.String> entry) {
            return size() > 64;
        }
    };
    private static final com.tamer.qq.hooks.ShareJumpFix.Rule[] RULES = {new com.tamer.qq.hooks.ShareJumpFix.Rule("tv.danmaku.bili", new java.lang.String[]{"bilibili.com", "bilibili.tv", "b23.tv", "bili2233.cn", "bili22.cn", "acg.tv"}, new java.lang.String[][]{new java.lang.String[]{"bvid=([A-Za-z0-9]{6,})", "https://www.bilibili.com/video/$1"}, new java.lang.String[]{"room_?id=(\\d{3,})", "https://live.bilibili.com/$1"}, new java.lang.String[]{"cvid=(\\d{3,})", "https://www.bilibili.com/read/cv$1"}, new java.lang.String[]{"(?:^|[?&/])(?:mid|vmid)=(\\d{4,})", "https://space.bilibili.com/$1"}}, new java.lang.String[]{"1109937557"})};
    private static final java.util.regex.Pattern WEB_LINK = java.util.regex.Pattern.compile("https?://[^\\s\"'\\\\<>,}]+");
    private static final java.util.regex.Pattern LINK_HASH = java.util.regex.Pattern.compile("m\\.q\\.qq\\.com/a/s/([0-9a-zA-Z]{6,})");

    private static final class Rule {
        final java.lang.String[] appIds;
        final java.lang.String[] hosts;
        final java.lang.String[][] pageMap;
        final java.lang.String pkg;

        Rule(java.lang.String str, java.lang.String[] strArr, java.lang.String[][] strArr2, java.lang.String[] strArr3) {
            this.pkg = str;
            this.hosts = strArr;
            this.pageMap = strArr2;
            this.appIds = strArr3;
        }
    }

    private static void dbg(java.lang.String str) {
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
        hookStructClick(classLoader);
        hookArkMeta(classLoader);
        hookMiniLauncher(classLoader);
        hookMiniFunnel(classLoader);
    }

    private static void hookArkMeta(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.ark.ArkViewModelBase", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if ("init".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 6 && parameterTypes[0] == java.lang.String.class && parameterTypes[1] == java.lang.String.class && parameterTypes[2] == java.lang.String.class && parameterTypes[3] == java.lang.String.class && parameterTypes[4] == java.lang.String.class && parameterTypes[5] == java.lang.Float.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareJumpFix.2
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            com.tamer.qq.hooks.ShareJumpFix.cacheMeta(methodHookParam.args);
                        } catch (java.lang.Throwable th) {
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareJumpFix hook ok (ark meta)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix: ArkViewModelBase.init not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix init failed (ark meta): " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void cacheMeta(java.lang.Object[] objArr) {
        boolean z;
        java.lang.String str = objArr[3] instanceof java.lang.String ? (java.lang.String) objArr[3] : null;
        java.lang.String str2 = objArr[4] instanceof java.lang.String ? (java.lang.String) objArr[4] : null;
        java.lang.String strLinkKey = linkKey(str);
        java.lang.String strLinkKey2 = strLinkKey == null ? linkKey(str2) : strLinkKey;
        if (strLinkKey2 == null) {
            if (SEE.incrementAndGet() <= 3) {
                dbg("sharejump: ark init name=" + clip((java.lang.String) objArr[0], 24) + " meta=" + clip(str, 60) + " cfg=" + clip(str2, 60));
                return;
            }
            return;
        }
        for (com.tamer.qq.hooks.ShareJumpFix.Rule rule : RULES) {
            java.lang.String strNonEmpty = nonEmpty(findLink(rule, str), findLink(rule, str2));
            if (strNonEmpty != null) {
                synchronized (sLinks) {
                    z = sLinks.get(strLinkKey2) == null;
                    if (z) {
                        sLinks.put(strLinkKey2, strNonEmpty);
                    }
                }
                if (z && META.incrementAndGet() <= 5) {
                    dbg("sharejump: ark " + rule.pkg + " link for " + strLinkKey2 + " = " + clip(strNonEmpty, 130));
                    return;
                }
                return;
            }
        }
    }

    private static void hookMiniLauncher(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.Class clsFindClass = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.mini.sdk.MiniAppLauncher", classLoader);
            java.lang.Class<?> clsFindClass2 = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.mini.sdk.EntryModel", classLoader);
            java.lang.reflect.Method[] declaredMethods = clsFindClass.getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if ("startMiniApp".equals(method.getName()) && !method.isBridge() && !method.isSynthetic()) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 5 && android.content.Context.class == parameterTypes[0] && parameterTypes[1] == java.lang.String.class && parameterTypes[2] == java.lang.Integer.TYPE && parameterTypes[3] == clsFindClass2 && method.getReturnType() == java.lang.Boolean.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareJumpFix.3
                    protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            com.tamer.qq.hooks.ShareJumpFix.handleLink(methodHookParam);
                        } catch (java.lang.Throwable th) {
                            com.tamer.qq.hooks.HookUtil.log("sharejump: link ex " + th);
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareJumpFix hook ok (mini launcher)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix: MiniAppLauncher.startMiniApp not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix init failed (launcher): " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleLink(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
        java.lang.String str;
        java.lang.String str2;
        java.lang.String strLinkKey = linkKey((java.lang.String) methodHookParam.args[1]);
        if (strLinkKey != null) {
            synchronized (sLinks) {
                str = sLinks.get(strLinkKey);
            }
            if (str != null) {
                com.tamer.qq.hooks.ShareJumpFix.Rule rule = null;
                for (com.tamer.qq.hooks.ShareJumpFix.Rule rule2 : RULES) {
                    if (hostOf(rule2, str)) {
                        rule = rule2;
                        break;
                    }
                }
                android.content.Context context = (android.content.Context) methodHookParam.args[0];
                if (rule == null || context == null || !installed(context, rule.pkg)) {
                    java.lang.StringBuilder sbAppend = new java.lang.StringBuilder().append("sharejump: mini-link ").append(strLinkKey).append(" keep (");
                    if (rule == null) {
                        str2 = "no rule";
                    } else {
                        str2 = str == null ? "no link" : rule.pkg + " absent";
                    }
                    com.tamer.qq.hooks.HookUtil.log(sbAppend.append(str2).append(")").toString());
                    return;
                }
                android.content.Intent intent = new android.content.Intent("android.intent.action.VIEW", android.net.Uri.parse(str));
                intent.setPackage(rule.pkg);
                if (!(context instanceof android.app.Activity)) {
                    intent.addFlags(268435456);
                }
                try {
                    context.startActivity(intent);
                    methodHookParam.setResult(java.lang.Boolean.TRUE);
                    com.tamer.qq.hooks.HookUtil.log("sharejump: mini-link -> " + rule.pkg + " (hit " + HIT.incrementAndGet() + ")");
                    dbg("sharejump: mini-link " + strLinkKey + " " + clip(str, 140));
                } catch (java.lang.Throwable th) {
                    com.tamer.qq.hooks.HookUtil.log("sharejump: mini-link launch " + rule.pkg + " failed (" + th + ")");
                }
            }
        }
    }

    private static java.lang.String linkKey(java.lang.String str) {
        if (str == null) {
            return null;
        }
        java.util.regex.Matcher matcher = LINK_HASH.matcher(str.replaceAll("\\\\/", "/"));
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private static void hookStructClick(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("axrn", classLoader).getDeclaredMethods();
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
                    if (parameterTypes.length == 6 && parameterTypes[0] == java.lang.String.class && parameterTypes[1] == java.lang.String.class && parameterTypes[2] == java.lang.String.class && parameterTypes[3] == java.lang.String.class && parameterTypes[4] == java.lang.Long.TYPE && parameterTypes[5] == java.lang.Object[].class && method.getReturnType() == java.lang.Boolean.TYPE) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareJumpFix.4
                    protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            com.tamer.qq.hooks.ShareJumpFix.handle(methodHookParam);
                        } catch (java.lang.Throwable th) {
                            com.tamer.qq.hooks.HookUtil.log("sharejump: handler ex " + th);
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareJumpFix hook ok (axrn.doAction, " + RULES.length + " rule(s))");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix: axrn.doAction not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix init failed: " + th);
        }
    }

    private static void hookMiniFunnel(java.lang.ClassLoader classLoader) {
        java.lang.reflect.Method method;
        try {
            java.lang.reflect.Method[] declaredMethods = de.robv.android.xposed.XposedHelpers.findClass("com.tencent.mobileqq.mini.sdk.MiniAppController", classLoader).getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if ("startApp".equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 3 && android.app.Activity.class == parameterTypes[0] && "MiniAppConfig".equals(parameterTypes[1].getSimpleName()) && "ResultReceiver".equals(parameterTypes[2].getSimpleName())) {
                        break;
                    }
                }
                i++;
            }
            if (method != null) {
                method.setAccessible(true);
                de.robv.android.xposed.XposedBridge.hookMethod(method, new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.ShareJumpFix.5
                    protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            com.tamer.qq.hooks.ShareJumpFix.handleMini(methodHookParam);
                        } catch (java.lang.Throwable th) {
                            com.tamer.qq.hooks.HookUtil.log("sharejump: mini ex " + th);
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("ShareJumpFix hook ok (mini funnel startApp)");
                return;
            }
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix: MiniAppController.startApp not found");
        } catch (java.lang.Throwable th) {
            com.tamer.qq.hooks.HookUtil.log("ShareJumpFix init failed (mini): " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handleMini(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
        com.tamer.qq.hooks.ShareJumpFix.Rule ruleRuleByAppId;
        android.content.Intent launchIntentForPackage;
        java.lang.Object obj = methodHookParam.args[1];
        java.lang.String strPubStr = pubStr(pubObj(obj, "config"), "appId");
        if (strPubStr != null && (ruleRuleByAppId = ruleByAppId(strPubStr)) != null) {
            android.content.Context context = (android.content.Context) methodHookParam.args[0];
            java.lang.Object objPubObj = pubObj(obj, "launchParam");
            java.lang.String strNonEmpty = nonEmpty(pubStr(obj, "entryPath"), pubStr(objPubObj, "entryPath"));
            boolean z = MINI.incrementAndGet() <= 3;
            if (z) {
                com.tamer.qq.hooks.HookUtil.log("sharejump: mini appid=" + strPubStr + " takeover=" + ruleRuleByAppId.pkg);
                dbg("sharejump: mini entry=" + clip(strNonEmpty, 120) + " link=" + clip(pubStr(obj, "link"), 120));
            }
            if (context == null || !installed(context, ruleRuleByAppId.pkg)) {
                if (z) {
                    com.tamer.qq.hooks.HookUtil.log("sharejump: mini " + strPubStr + " keep (no ctx or " + ruleRuleByAppId.pkg + " absent)");
                    return;
                }
                return;
            }
            java.lang.String strTargetUrl = targetUrl(ruleRuleByAppId, strNonEmpty, pubStr(objPubObj, "fakeUrl"));
            if (strTargetUrl == null && z && MINI.get() <= 3) {
                dbg("sharejump: mini cfg=" + clip(java.lang.String.valueOf(obj), 420));
            }
            if (strTargetUrl != null) {
                launchIntentForPackage = new android.content.Intent("android.intent.action.VIEW", android.net.Uri.parse(strTargetUrl));
                launchIntentForPackage.setPackage(ruleRuleByAppId.pkg);
            } else {
                launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(ruleRuleByAppId.pkg);
            }
            if (launchIntentForPackage == null) {
                com.tamer.qq.hooks.HookUtil.log("sharejump: mini " + strPubStr + " -> " + ruleRuleByAppId.pkg + " has no launch intent");
                return;
            }
            if (!(context instanceof android.app.Activity)) {
                launchIntentForPackage.addFlags(268435456);
            }
            try {
                context.startActivity(launchIntentForPackage);
                methodHookParam.setResult((java.lang.Object) null);
                com.tamer.qq.hooks.HookUtil.log("sharejump: mini " + strPubStr + " -> " + ruleRuleByAppId.pkg + " " + clip(strTargetUrl == null ? "(app home)" : strTargetUrl, 160) + " (hit " + HIT.incrementAndGet() + ")");
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("sharejump: mini launch " + ruleRuleByAppId.pkg + " failed (" + th + "), keep host path");
            }
        }
    }

    private static com.tamer.qq.hooks.ShareJumpFix.Rule ruleByAppId(java.lang.String str) {
        for (com.tamer.qq.hooks.ShareJumpFix.Rule rule : RULES) {
            for (java.lang.String str2 : rule.appIds) {
                if (str2.equals(str)) {
                    return rule;
                }
            }
        }
        return null;
    }

    private static java.lang.Object pubObj(java.lang.Object obj, java.lang.String str) {
        if (obj == null) {
            return null;
        }
        try {
            java.lang.reflect.Field field = obj.getClass().getField(str);
            field.setAccessible(true);
            return field.get(obj);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.String pubStr(java.lang.Object obj, java.lang.String str) {
        java.lang.Object objPubObj = pubObj(obj, str);
        if (objPubObj instanceof java.lang.String) {
            return (java.lang.String) objPubObj;
        }
        return null;
    }

    private static java.lang.String nonEmpty(java.lang.String str, java.lang.String str2) {
        return (str == null || str.length() <= 0) ? str2 : str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void handle(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
        com.tamer.qq.hooks.ShareJumpFix.Rule ruleMatch;
        java.lang.String str = (java.lang.String) methodHookParam.args[0];
        java.lang.String str2 = (java.lang.String) methodHookParam.args[1];
        java.lang.String str3 = (java.lang.String) methodHookParam.args[2];
        java.lang.String str4 = (java.lang.String) methodHookParam.args[3];
        boolean z = CALL.incrementAndGet() <= 30;
        if (z) {
            com.tamer.qq.hooks.HookUtil.log("sharejump: #" + CALL.get() + " action=" + str + " url=" + clip(str2, 180) + " aD=" + clip(str3, 220) + " aA=" + clip(str4, 24));
        }
        if ("web".equals(str) && (ruleMatch = match(str2, str3, str4)) != null) {
            java.lang.String strTargetUrl = targetUrl(ruleMatch, str2, str3);
            if (strTargetUrl == null) {
                if (z) {
                    com.tamer.qq.hooks.HookUtil.log("sharejump: rule " + ruleMatch.pkg + " hit but no usable link (" + MISS.incrementAndGet() + ")");
                    return;
                }
                return;
            }
            java.lang.Object objFieldOfTyped = com.tamer.qq.hooks.HookUtil.fieldOfTyped(methodHookParam.thisObject, "a", "android.content.Context");
            if (!(objFieldOfTyped instanceof android.content.Context)) {
                com.tamer.qq.hooks.HookUtil.log("sharejump: no context on " + methodHookParam.thisObject.getClass().getName());
                return;
            }
            if (!installed((android.content.Context) objFieldOfTyped, ruleMatch.pkg)) {
                com.tamer.qq.hooks.HookUtil.log("sharejump: " + ruleMatch.pkg + " not installed, keep host path");
                return;
            }
            android.content.Intent intent = new android.content.Intent("android.intent.action.VIEW", android.net.Uri.parse(strTargetUrl));
            intent.setPackage(ruleMatch.pkg);
            if (!(objFieldOfTyped instanceof android.app.Activity)) {
                intent.addFlags(268435456);
            }
            try {
                ((android.content.Context) objFieldOfTyped).startActivity(intent);
                methodHookParam.setResult(java.lang.Boolean.TRUE);
                com.tamer.qq.hooks.HookUtil.log("sharejump: -> " + ruleMatch.pkg + " (hit " + HIT.incrementAndGet() + ")");
                dbg("sharejump: -> target=" + clip(strTargetUrl, 160));
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("sharejump: launch " + ruleMatch.pkg + " failed (" + th + "), keep host path");
            }
        }
    }

    private static com.tamer.qq.hooks.ShareJumpFix.Rule match(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        java.lang.String lowerCase = (decode(str) + " " + decode(str2) + " " + clip(str3, 64)).toLowerCase(java.util.Locale.US);
        for (com.tamer.qq.hooks.ShareJumpFix.Rule rule : RULES) {
            for (java.lang.String str4 : rule.hosts) {
                if (lowerCase.contains(str4)) {
                    return rule;
                }
            }
        }
        return null;
    }

    private static java.lang.String targetUrl(com.tamer.qq.hooks.ShareJumpFix.Rule rule, java.lang.String str, java.lang.String str2) {
        java.lang.String strFindLink = findLink(rule, str);
        if (strFindLink == null || !hostOf(rule, strFindLink)) {
            java.lang.String strFindLink2 = findLink(rule, decode(str) + " " + decode(str2));
            if (strFindLink2 == null) {
                java.lang.String str3 = decode(str) + " " + decode(str2);
                for (java.lang.String[] strArr : rule.pageMap) {
                    java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(strArr[0], 2).matcher(str3);
                    if (matcher.find()) {
                        return strArr[1].replace("$1", matcher.group(1));
                    }
                }
                return null;
            }
            return strFindLink2;
        }
        return strFindLink;
    }

    private static java.lang.String findLink(com.tamer.qq.hooks.ShareJumpFix.Rule rule, java.lang.String str) {
        if (str == null || str.length() == 0) {
            return null;
        }
        java.util.regex.Matcher matcher = WEB_LINK.matcher(str.replaceAll("\\\\/", "/"));
        while (matcher.find()) {
            java.lang.String strGroup = matcher.group();
            int length = strGroup.length();
            while (length > 0 && ")".equals(strGroup.substring(length - 1))) {
                length--;
            }
            java.lang.String strSubstring = strGroup.substring(0, length);
            java.lang.String lowerCase = strSubstring.toLowerCase(java.util.Locale.US);
            for (java.lang.String str2 : rule.hosts) {
                if (lowerCase.contains(str2)) {
                    return strSubstring;
                }
            }
        }
        return null;
    }

    private static boolean hostOf(com.tamer.qq.hooks.ShareJumpFix.Rule rule, java.lang.String str) {
        java.lang.String lowerCase = str.toLowerCase(java.util.Locale.US);
        int iIndexOf = lowerCase.indexOf("://");
        if (iIndexOf < 0) {
            return false;
        }
        int iIndexOf2 = lowerCase.indexOf(47, iIndexOf + 3);
        java.lang.String strSubstring = iIndexOf2 < 0 ? lowerCase.substring(iIndexOf + 3) : lowerCase.substring(iIndexOf + 3, iIndexOf2);
        int iIndexOf3 = strSubstring.indexOf(64);
        if (iIndexOf3 >= 0) {
            strSubstring = strSubstring.substring(iIndexOf3 + 1);
        }
        int iIndexOf4 = strSubstring.indexOf(58);
        if (iIndexOf4 >= 0) {
            strSubstring = strSubstring.substring(0, iIndexOf4);
        }
        for (java.lang.String str2 : rule.hosts) {
            if (strSubstring.equals(str2) || strSubstring.endsWith("." + str2)) {
                return true;
            }
        }
        return false;
    }

    private static boolean installed(android.content.Context context, java.lang.String str) {
        try {
            context.getPackageManager().getPackageInfo(str, 0);
            return true;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return false;
        } catch (java.lang.Throwable th) {
            return false;
        }
    }

    /**
     * 最多做两次 URL 解码（对应原始 smali 里 r3 的 String 流转）：
     * 每轮只有“解码结果与输入不同”才继续，异常或已无 % 时立刻返回当前值。
     */
    private static java.lang.String decode(java.lang.String str) {
        if (str == null) {
            return "";
        }
        java.lang.String cur = str;
        for (int i = 0; i < 2 && cur.indexOf(37) >= 0; i++) {
            try {
                java.lang.String decoded = java.net.URLDecoder.decode(cur, "UTF-8");
                if (decoded.equals(cur)) {
                    return cur;
                }
                cur = decoded;
            } catch (java.lang.Throwable th) {
                return cur;
            }
        }
        return cur;
    }

    private static java.lang.String clip(java.lang.String str, int i) {
        if (str == null) {
            return "-";
        }
        return str.length() > i ? str.substring(0, i) + "…" : str;
    }

    private ShareJumpFix() {
    }
}
