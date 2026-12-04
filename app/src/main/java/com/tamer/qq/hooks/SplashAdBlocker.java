package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class SplashAdBlocker {
    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        if (qQConfig.get(com.tamer.qq.QQConfig.KEY_SPLASH_AD, true)) {
            com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, "com.tencent.mobileqq.vassplash.common.c", "a", 2, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.SplashAdBlocker.1
                @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
                public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    methodHookParam.setResult(new java.util.HashMap());
                }
            });
            com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, "com.tencent.mobileqq.splashad.w", "h", 2, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.SplashAdBlocker.2
                @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
                public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    methodHookParam.setResult(java.lang.Boolean.FALSE);
                }
            });
        }
    }

    private SplashAdBlocker() {
    }
}
