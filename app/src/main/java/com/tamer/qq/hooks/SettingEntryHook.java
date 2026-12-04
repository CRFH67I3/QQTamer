package com.tamer.qq.hooks;

import android.content.Context;
import android.content.Intent;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * 在 QQ 自己的「设置」页注入一个总入口，点击打开模块的 QQ 风格设置页。
 *
 * QQ 9.3.85 的真实结构（DexSQL 核对）：
 *   - com.tencent.mobileqq.setting.main.b#f(Context)List 返回全部设置分组；
 *   - 分组类型 com.tencent.mobileqq.setting.processor.b，内部 List 在字段 a（getter b()），
 *     标题 CharSequence 在字段 b（getter c()）；
 *   - 普通条目 com.tencent.mobileqq.setting.processor.i，
 *     构造 (Context, int icon, CharSequence 标题, int 类型, String 副标题)，
 *     点击回调用 B(kotlin.jvm.functions.Function0)。
 *
 * 入口图标复用设置页里已有条目（优先「通用」）的图标 id，保证和 QQ 自己的条目一致；
 * 点击后直接 startActivity 到 com.tamer.qq/.ui.SettingsActivity（该页本身就是按 QQ 设置风格写的）。
 */
public final class SettingEntryHook {

    private static final String PROVIDER = "com.tencent.mobileqq.setting.main.b";
    private static final String GROUP_CLASS = "com.tencent.mobileqq.setting.processor.b";
    private static final String ITEM_CLASS = "com.tencent.mobileqq.setting.processor.i";
    private static final String TARGET_GROUP_TITLE = "功能";
    private static final String ENTRY_TITLE = "QQTamer";
    private static final String ENTRY_SUBTITLE = "省电 · 去开屏 · 环境清洗 · 热更守卫";
    private static final String MODULE_ACTIVITY = "com.tamer.qq.ui.SettingsActivity";

    public static void hook(final ClassLoader cl, final com.tamer.qq.QQConfig cfg) {
        try {
            Class<?> provider = XposedHelpers.findClass(PROVIDER, cl);
            Method listMethod = findListMethod(provider);
            if (listMethod == null) {
                HookUtil.log("SettingEntry: 未找到 " + PROVIDER + "#f(Context)List");
                return;
            }
            XposedBridge.hookMethod(listMethod, new de.robv.android.xposed.XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        inject(param, cl);
                    } catch (Throwable t) {
                        HookUtil.log("SettingEntry inject failed: " + t);
                    }
                }
            });
            HookUtil.log("SettingEntry armed on " + PROVIDER + "#f");
        } catch (Throwable t) {
            HookUtil.log("SettingEntry hook failed: " + t);
        }
    }

    private static Method findListMethod(Class<?> clazz) {
        for (Method m : clazz.getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getName().equals("f") && p.length == 1 && p[0] == Context.class
                    && List.class.isAssignableFrom(m.getReturnType())) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static void inject(MethodHookParam param, ClassLoader cl) {
        Object result = param.getResult();
        Object ctx = param.args != null && param.args.length > 0 ? param.args[0] : null;
        if (!(result instanceof List) || !(ctx instanceof Context)) {
            return;
        }
        Class<?> groupClass = XposedHelpers.findClass(GROUP_CLASS, cl);
        Class<?> itemClass = XposedHelpers.findClass(ITEM_CLASS, cl);
        List<Object> groups = (List<Object>) result;

        for (Object group : groups) {
            if (group == null || !groupClass.isInstance(group)) {
                continue;
            }
            if (!TARGET_GROUP_TITLE.equals(titleOf(group))) {
                continue;
            }
            List<Object> items = itemsOf(group);
            if (items == null) {
                continue;
            }
            for (Object existing : items) {
                if (existing != null && itemClass.isInstance(existing)
                        && ENTRY_TITLE.equals(titleOfItem(existing))) {
                    return; // 已注入
                }
            }
            Object entry = createEntry((Context) ctx, itemClass, resolveIcon(groups, itemClass, groupClass));
            if (entry == null) {
                return;
            }
            items.add(entry);
            HookUtil.log("SettingEntry injected into 分组「" + TARGET_GROUP_TITLE + "」");
            return;
        }
        HookUtil.log("SettingEntry: 未找到分组「" + TARGET_GROUP_TITLE + "」");
    }

    private static String titleOf(Object group) {
        Object title = null;
        try {
            title = XposedHelpers.callMethod(group, "c");
        } catch (Throwable ignored) {
        }
        if (title == null) {
            try {
                title = XposedHelpers.getObjectField(group, "b");
            } catch (Throwable ignored) {
            }
        }
        return title == null ? null : String.valueOf(title);
    }

    private static String titleOfItem(Object item) {
        try {
            Object title = XposedHelpers.getObjectField(item, "g");
            return title == null ? null : String.valueOf(title);
        } catch (Throwable t) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object> itemsOf(Object group) {
        Object list = null;
        try {
            list = XposedHelpers.callMethod(group, "b");
        } catch (Throwable ignored) {
        }
        if (!(list instanceof List)) {
            try {
                list = XposedHelpers.getObjectField(group, "a");
            } catch (Throwable ignored) {
            }
        }
        return list instanceof List ? (List<Object>) list : null;
    }

    private static Object createEntry(Context context, Class<?> itemClass, int iconRes) {
        try {
            Constructor<?> ctor = findItemConstructor(itemClass);
            if (ctor == null) {
                HookUtil.log("SettingEntry: 未找到 processor.i 构造函数");
                return null;
            }
            Object item = ctor.newInstance(context, Integer.valueOf(iconRes),
                    ENTRY_TITLE, Integer.valueOf(0), ENTRY_SUBTITLE);
            attachClickListener(item, context);
            return item;
        } catch (Throwable t) {
            HookUtil.log("SettingEntry: 构造条目失败 " + t);
            return null;
        }
    }

    private static Constructor<?> findItemConstructor(Class<?> itemClass) {
        for (Constructor<?> ctor : itemClass.getDeclaredConstructors()) {
            Class<?>[] p = ctor.getParameterTypes();
            if (p.length == 5
                    && p[0].isAssignableFrom(Context.class)
                    && p[1] == int.class
                    && CharSequence.class.isAssignableFrom(p[2])
                    && p[3] == int.class
                    && CharSequence.class.isAssignableFrom(p[4])) {
                ctor.setAccessible(true);
                return ctor;
            }
        }
        return null;
    }

    /** 复用设置页已有条目的图标（优先「通用」），和 QQ 自己的条目风格一致。 */
    private static int resolveIcon(List<Object> groups, Class<?> itemClass, Class<?> groupClass) {
        int any = 0;
        for (Object group : groups) {
            if (group == null || !groupClass.isInstance(group)) {
                continue;
            }
            List<Object> items = itemsOf(group);
            if (items == null) {
                continue;
            }
            for (Object item : items) {
                if (item == null || !itemClass.isInstance(item)) {
                    continue;
                }
                int icon = iconOf(item);
                if (icon == 0) {
                    continue;
                }
                if ("通用".equals(titleOfItem(item))) {
                    return icon;
                }
                if (any == 0) {
                    any = icon;
                }
            }
        }
        return any;
    }

    private static int iconOf(Object item) {
        try {
            Object v = XposedHelpers.callMethod(item, "j");
            return v instanceof Integer ? ((Integer) v).intValue() : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    /** QQ 内部用 Kotlin Function0 作点击回调，这里用动态代理实现。 */
    private static void attachClickListener(final Object item, final Context fallbackCtx) {
        Method setter = null;
        for (Method m : item.getClass().getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getName().equals("B") && p.length == 1
                    && p[0].getName().equals("kotlin.jvm.functions.Function0")) {
                m.setAccessible(true);
                setter = m;
                break;
            }
        }
        if (setter == null) {
            HookUtil.log("SettingEntry: 条目没有 B(Function0)，入口不可点击");
            return;
        }
        try {
            final Class<?> functionType = setter.getParameterTypes()[0];
            Object callback = java.lang.reflect.Proxy.newProxyInstance(
                    functionType.getClassLoader(),
                    new Class<?>[]{functionType},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String name = method.getName();
                            if ("invoke".equals(name) && method.getParameterTypes().length == 0) {
                                openSettings(item, fallbackCtx);
                                return null;
                            }
                            if ("toString".equals(name)) {
                                return "QQTamerSettingsClick";
                            }
                            if ("hashCode".equals(name)) {
                                return Integer.valueOf(System.identityHashCode(proxy));
                            }
                            if ("equals".equals(name)) {
                                return Boolean.valueOf(proxy == (args == null || args.length == 0 ? null : args[0]));
                            }
                            return null;
                        }
                    });
            setter.invoke(item, callback);
        } catch (Throwable t) {
            HookUtil.log("SettingEntry: 绑定点击回调失败 " + t);
        }
    }

    private static void openSettings(Object item, Context fallbackCtx) {
        Context ctx = null;
        try {
            Object c = XposedHelpers.callMethod(item, "e");
            if (c instanceof Context) {
                ctx = (Context) c;
            }
        } catch (Throwable ignored) {
        }
        if (ctx == null) {
            ctx = fallbackCtx;
        }
        // 优先在 QQ 进程内开整页设置：不离开 QQ、不需要 QQ 的「即将离开」确认
        if (ctx instanceof android.app.Activity) {
            try {
                SettingPanel.show((android.app.Activity) ctx);
                HookUtil.log("SettingEntry: 已在 QQ 内打开设置页");
                return;
            } catch (Throwable t) {
                HookUtil.log("SettingEntry: 站内设置页失败，回退到模块 Activity: " + t);
            }
        }
        try {
            Intent intent = new Intent();
            intent.setClassName(com.tamer.qq.QQConfig.MODULE_PKG, MODULE_ACTIVITY);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            ctx.startActivity(intent);
            HookUtil.log("SettingEntry: 已打开模块设置页");
        } catch (Throwable t) {
            HookUtil.log("SettingEntry: 打开设置页失败 " + t);
        }
    }

    private SettingEntryHook() {
    }
}
