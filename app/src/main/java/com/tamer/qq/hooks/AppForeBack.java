package com.tamer.qq.hooks;

/* JADX INFO: loaded from: classes.dex */
public final class AppForeBack {
    private static final java.util.concurrent.atomic.AtomicBoolean sInstalled = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sFgLogged = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sBgLogged = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicInteger sStarted = new java.util.concurrent.atomic.AtomicInteger(0);
    private static volatile boolean sForeground = true;
    private static final java.util.concurrent.CopyOnWriteArrayList<java.lang.Runnable> sBgEnter = new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final java.util.concurrent.CopyOnWriteArrayList<java.lang.Runnable> sFgEnter = new java.util.concurrent.CopyOnWriteArrayList<>();

    public static boolean isForeground() {
        return sForeground;
    }

    public static void addOnBackgroundEnter(java.lang.Runnable runnable) {
        if (runnable != null) {
            sBgEnter.add(runnable);
        }
    }

    public static void addOnForegroundEnter(java.lang.Runnable runnable) {
        if (runnable != null) {
            sFgEnter.add(runnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void enterBackground() {
        sForeground = false;
        if (sBgLogged.compareAndSet(false, true)) {
            com.tamer.qq.hooks.HookUtil.log("background entered (once per cold start)");
        }
        java.util.Iterator<java.lang.Runnable> it = sBgEnter.iterator();
        while (it.hasNext()) {
            try {
                it.next().run();
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("bg-enter task failed: " + th);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void enterForeground() {
        sForeground = true;
        if (sFgLogged.compareAndSet(false, true)) {
            com.tamer.qq.hooks.HookUtil.log("foreground entered (once per cold start)");
        }
        java.util.Iterator<java.lang.Runnable> it = sFgEnter.iterator();
        while (it.hasNext()) {
            try {
                it.next().run();
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("fg-enter task failed: " + th);
            }
        }
    }

    public static void install(java.lang.ClassLoader classLoader) {
        if (sInstalled.compareAndSet(false, true)) {
            try {
                de.robv.android.xposed.XposedBridge.hookAllMethods(de.robv.android.xposed.XposedHelpers.findClass("android.app.Application", classLoader), "onCreate", new de.robv.android.xposed.XC_MethodHook() { // from class: com.tamer.qq.hooks.AppForeBack.1
                    protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            java.lang.Object obj = methodHookParam.thisObject;
                            if (obj != null) {
                                try {
                                    com.tamer.qq.MainHook.onApplicationReady((android.content.Context) obj);
                                } catch (java.lang.Throwable th) {
                                }
                                de.robv.android.xposed.XposedHelpers.callMethod(obj, "registerActivityLifecycleCallbacks", new java.lang.Object[]{new android.app.Application.ActivityLifecycleCallbacks() { // from class: com.tamer.qq.hooks.AppForeBack.1.1
                                    @Override // android.app.Application.ActivityLifecycleCallbacks
                                    public void onActivityCreated(android.app.Activity activity, android.os.Bundle bundle) {
                                    }

                                    @Override // android.app.Application.ActivityLifecycleCallbacks
                                    public void onActivityStarted(android.app.Activity activity) {
                                        if (com.tamer.qq.hooks.AppForeBack.sStarted.incrementAndGet() == 1 && !com.tamer.qq.hooks.AppForeBack.sForeground) {
                                            com.tamer.qq.hooks.AppForeBack.enterForeground();
                                        }
                                    }

                                    @Override // android.app.Application.ActivityLifecycleCallbacks
                                    public void onActivityResumed(android.app.Activity activity) {
                                    }

                                    @Override // android.app.Application.ActivityLifecycleCallbacks
                                    public void onActivityPaused(android.app.Activity activity) {
                                    }

                                    @Override // android.app.Application.ActivityLifecycleCallbacks
                                    public void onActivityStopped(android.app.Activity activity) {
                                        if (com.tamer.qq.hooks.AppForeBack.sStarted.decrementAndGet() <= 0 && com.tamer.qq.hooks.AppForeBack.sForeground) {
                                            com.tamer.qq.hooks.AppForeBack.enterBackground();
                                        }
                                    }

                                    @Override // android.app.Application.ActivityLifecycleCallbacks
                                    public void onActivitySaveInstanceState(android.app.Activity activity, android.os.Bundle bundle) {
                                    }

                                    @Override // android.app.Application.ActivityLifecycleCallbacks
                                    public void onActivityDestroyed(android.app.Activity activity) {
                                    }
                                }});
                                com.tamer.qq.hooks.HookUtil.log("lifecycle callbacks registered on " + obj.getClass().getName());
                            }
                        } catch (java.lang.Throwable th2) {
                            com.tamer.qq.hooks.HookUtil.log("register lifecycle callbacks failed: " + th2);
                        }
                    }
                });
                com.tamer.qq.hooks.HookUtil.log("hookedAll Application#onCreate");
            } catch (java.lang.Throwable th) {
                com.tamer.qq.hooks.HookUtil.log("AppForeBack install failed: " + th);
            }
        }
    }

    private AppForeBack() {
    }
}
