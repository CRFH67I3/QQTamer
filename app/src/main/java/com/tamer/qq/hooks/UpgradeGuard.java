package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class UpgradeGuard {
    public static void hook(java.lang.ClassLoader classLoader, com.tamer.qq.QQConfig qQConfig) {
        if (!qQConfig.get(com.tamer.qq.QQConfig.KEY_UPGRADE_GUARD, true)) {
            com.tamer.qq.hooks.HookUtil.log("UpgradeGuard disabled by conf");
        } else {
            com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, "aksy", "a", 2, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.UpgradeGuard.1
                @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
                public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    try {
                        java.lang.Object[] objArr = methodHookParam.args;
                        if (objArr != null && objArr.length == 2 && objArr[0] != null && objArr[0].getClass().getName().endsWith("UpgradeInfo")) {
                            methodHookParam.setResult(java.lang.Boolean.FALSE);
                            com.tamer.qq.hooks.HookUtil.log("upgrade guard: blocked UpgradeInfo consumption");
                        }
                    } catch (java.lang.Throwable th) {
                        com.tamer.qq.hooks.HookUtil.log("upgrade guard error: " + th);
                    }
                }
            });
            com.tamer.qq.hooks.HookUtil.tryHookFlex(classLoader, "aksy", "m2941a", 0, new com.tamer.qq.hooks.HookUtil.FlexCallback() { // from class: com.tamer.qq.hooks.UpgradeGuard.2
                @Override // com.tamer.qq.hooks.HookUtil.FlexCallback
                public void fire(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                    methodHookParam.setResult((java.lang.Object) null);
                    com.tamer.qq.hooks.HookUtil.log("upgrade guard: blocked wifi auto-download tick");
                }
            });
        }
    }

    private UpgradeGuard() {
    }
}
