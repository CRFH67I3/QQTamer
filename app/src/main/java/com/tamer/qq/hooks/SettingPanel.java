package com.tamer.qq.hooks;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 在 QQ 进程内显示的「整页」设置界面（不是跳转到模块 App）。
 *
 * 配置写入 QQ 自己的 files/qq_tamer_host.conf：
 *   - QQ 进程（本面板）有写权限；
 *   - hook 侧 QQConfig 的候选路径里已包含
 *     /data/user/0/com.tencent.mobileqq/files/qq_tamer_host.conf，
 *     所以不需要 root、不需要跨进程读写模块的 prefs；
 *   - 改完强制停止 QQ 重开生效（和模块其它设置一致）。
 *
 * 界面全部用代码画（QQ 进程里不能用模块 App 的 R 资源）：
 * 浅灰底 + 白色圆角卡片 + 蓝色 Switch，跟随 QQ 的浅色/深色由主题色决定的部分尽量少写死。
 */
public final class SettingPanel {

    static final String HOST_CONF = "qq_tamer_host.conf";

    private static final String BG = "#F5F6F7";
    private static final String CARD = "#FFFFFF";
    private static final String TITLE = "#111111";
    private static final String SUB = "#8A8A8E";
    private static final String ACCENT = "#1E88E5";
    private static final String DIVIDER = "#EDEDED";

    /** 面板里展示的开关（key -> 标题 / 副标题）。 */
    private static final String[][] ITEMS = {
            {"power_block_core_keepalive", "拦截后台保活服务", "后台拦截并停止 CoreService 前台保活；前台不受影响"},
            {"power_block_bg_services", "拦截后台杂项服务", "游戏中心(Wadl)/云游戏/小世界/彩签/ilink 等"},
            {"power_cap_wakelocks", "截断后台 WakeLock", "无限期锁改 60 秒、超长超时截断；音视频/推送白名单"},
            {"power_relax_alarms", "降级后台精确闹钟", "后台 setExact* 退化为非精确（默认关）"},
            {"power_tombstone_mode", "墓碑模式（激进）", "进后台立刻停保活与杂项服务组（默认关）"},
            {"power_tombstone_keep_push", "墓碑保留消息推送", "MSF/推送服务/推送唤醒锁豁免，收消息不受影响"},
            {"ad_block_splash", "拦截开屏广告", "掐断 vas-splash 缓存投喂与广告后跳转闸门"},
            {"report_clean_env", "环境探测清洗", "xposed/magisk/su 等包名探测一律回报未安装"},
            {"report_quiet_beacon_bg", "后台静默埋点", "后台丢弃 beacon 上报（默认关，服务端可统计）"},
            {"hotfix_disable_redirect", "屏蔽 QFix 热修", "所有热修补丁退化为基线代码"},
            {"hotfix_block_dexpatch", "拦截 DexPatch / Tinker", "DexPatchInstaller 与 Tinker 补丁服务不生效"},
            {"debug_alive_marker", "写存活标记", "在 QQ files/qq_tamer_alive.txt 记录加载时间（排查用）"},
    };

    private static final String[] SECTION_TITLES = {
            "省电", "广告与防护", "调试",
    };

    private SettingPanel() {
    }

    /** 在当前 QQ Activity 上以整页 Dialog 形式打开设置。 */
    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Light_NoActionBar);
            final Map<String, Boolean> values = readConf(activity);

            LinearLayout page = new LinearLayout(activity);
            page.setOrientation(LinearLayout.VERTICAL);
            page.setBackgroundColor(Color.parseColor(BG));

            page.addView(buildTitleBar(activity, dialog), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 52)));

            ScrollView scroll = new ScrollView(activity);
            scroll.setFillViewport(true);
            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 24));

            int section = -1;
            for (int i = 0; i < ITEMS.length; i++) {
                int wantSection = i < 6 ? 0 : (i < 11 ? 1 : 2);
                if (wantSection != section) {
                    section = wantSection;
                    body.addView(sectionHeader(activity, SECTION_TITLES[section]));
                }
                body.addView(switchRow(activity, ITEMS[i][0], ITEMS[i][1], ITEMS[i][2], values));
            }

            TextView hint = new TextView(activity);
            hint.setText("修改后强制停止 QQ 并重新打开生效。\n配置写入 QQ 自己的 files/" + HOST_CONF + "，不需要 root。");
            hint.setTextSize(12f);
            hint.setTextColor(Color.parseColor(SUB));
            hint.setPadding(dp(activity, 6), dp(activity, 12), dp(activity, 6), 0);
            body.addView(hint);

            scroll.addView(body, new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            page.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            dialog.setContentView(page);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.setBackgroundDrawableResource(android.R.color.transparent);
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            }
            dialog.setOnKeyListener(new Dialog.OnKeyListener() {
                @Override
                public boolean onKey(android.content.DialogInterface d, int keyCode, KeyEvent event) {
                    if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                        d.dismiss();
                        return true;
                    }
                    return false;
                }
            });
            dialog.show();
            window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        } catch (Throwable t) {
            HookUtil.log("SettingPanel show failed: " + t);
        }
    }

    private static View buildTitleBar(final Activity activity, final Dialog dialog) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Color.parseColor(CARD));
        bar.setPadding(dp(activity, 8), 0, dp(activity, 8), 0);

        TextView back = new TextView(activity);
        back.setText("‹");
        back.setTextSize(30f);
        back.setTextColor(Color.parseColor(TITLE));
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44)));

        TextView title = new TextView(activity);
        title.setText("QQTamer");
        title.setTextSize(17f);
        title.setTextColor(Color.parseColor(TITLE));
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(title, lp);

        // 右侧占位，保证标题居中
        View spacer = new View(activity);
        bar.addView(spacer, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 44)));

        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 52)));
        View line = new View(activity);
        line.setBackgroundColor(Color.parseColor(DIVIDER));
        wrap.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return wrap;
    }

    private static View sectionHeader(Activity activity, String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setTextColor(Color.parseColor(SUB));
        tv.setPadding(dp(activity, 8), dp(activity, 14), dp(activity, 8), dp(activity, 6));
        return tv;
    }

    private static View switchRow(final Activity activity, final String key,
                                  String title, String subtitle, final Map<String, Boolean> values) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundRect(CARD, dp(activity, 10)));
        card.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 10), dp(activity, 10));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = new TextView(activity);
        t1.setText(title);
        t1.setTextSize(15f);
        t1.setTextColor(Color.parseColor(TITLE));
        texts.addView(t1);
        TextView t2 = new TextView(activity);
        t2.setText(subtitle);
        t2.setTextSize(11.5f);
        t2.setTextColor(Color.parseColor(SUB));
        t2.setPadding(0, dp(activity, 2), 0, 0);
        texts.addView(t2);

        card.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final Toggle sw = new Toggle(activity);
        Boolean cur = values.get(key);
        boolean on = cur != null ? cur.booleanValue() : com.tamer.qq.QQConfig.defaultValueOf(key);
        sw.setChecked(on);
        sw.setOnChangeListener(new Toggle.OnChange() {
            @Override
            public void onChanged(boolean isChecked) {
                values.put(key, Boolean.valueOf(isChecked));
                writeConf(activity, values);
            }
        });
        card.addView(sw, new LinearLayout.LayoutParams(dp(activity, 46), dp(activity, 26)));

        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(0, 0, 0, dp(activity, 6));
        wrap.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrap;
    }

    private static GradientDrawable roundRect(String color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.parseColor(color));
        d.setCornerRadius(radius);
        return d;
    }

    private static int dp(Context ctx, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                ctx.getResources().getDisplayMetrics());
    }

    // ------------------------------------------------------------------
    // 读写 QQ 自己的 host conf
    // ------------------------------------------------------------------

    static File confFile(Context context) {
        return new File(context.getFilesDir(), HOST_CONF);
    }

    private static Map<String, Boolean> readConf(Context context) {
        Map<String, Boolean> map = new LinkedHashMap<String, Boolean>();
        File f = confFile(context);
        if (!f.isFile()) {
            return map;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                int i = line.indexOf('=');
                if (i <= 0) {
                    continue;
                }
                map.put(line.substring(0, i).trim(),
                        Boolean.valueOf("true".equals(line.substring(i + 1).trim())));
            }
        } catch (Throwable ignored) {
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return map;
    }

    /** 自绘开关：不依赖系统 Switch 的主题尺寸，避免被 MIUI 主题压成 0 宽。 */
    static final class Toggle extends View {
        interface OnChange {
            void onChanged(boolean checked);
        }

        private final android.graphics.Paint paint =
                new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private boolean checked;
        private OnChange listener;

        Toggle(Context context) {
            super(context);
            setClickable(true);
        }

        void setChecked(boolean value) {
            checked = value;
            invalidate();
        }

        void setOnChangeListener(OnChange l) {
            listener = l;
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float r = h / 2f;
            paint.setColor(checked ? 0xFF1E88E5 : 0xFFD0D3D8);
            canvas.drawRoundRect(0, 0, w, h, r, r, paint);
            float inset = Math.max(2f, h * 0.10f);
            paint.setColor(0xFFFFFFFF);
            float cx = checked ? w - r : r;
            canvas.drawCircle(cx, r, r - inset, paint);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                checked = !checked;
                invalidate();
                if (listener != null) {
                    listener.onChanged(checked);
                }
            }
            return true;
        }
    }

    private static void writeConf(Context context, Map<String, Boolean> values) {        try {
            StringBuilder sb = new StringBuilder();
            for (String key : com.tamer.qq.QQConfig.BOOLEAN_KEYS) {
                Boolean v = values.get(key);
                sb.append(key).append('=')
                        .append(v != null ? v.booleanValue()
                                : com.tamer.qq.QQConfig.defaultValueOf(key))
                        .append('\n');
            }
            long gen = Math.max(System.currentTimeMillis(), SystemClock.elapsedRealtime());
            sb.append("conf_gen").append('=').append(gen).append('\n');

            File dir = context.getFilesDir();
            File target = new File(dir, HOST_CONF);
            File tmp = new File(dir, HOST_CONF + ".tmp");
            FileOutputStream out = new FileOutputStream(tmp);
            out.write(sb.toString().getBytes("UTF-8"));
            out.flush();
            out.close();
            if (!tmp.renameTo(target)) {
                FileOutputStream direct = new FileOutputStream(target);
                direct.write(sb.toString().getBytes("UTF-8"));
                direct.flush();
                direct.close();
                tmp.delete();
            }
            if (Build.VERSION.SDK_INT >= 21) {
                android.system.Os.chmod(target.getAbsolutePath(), 420); // 0644
            }
            HookUtil.log("SettingPanel saved " + target);
        } catch (Throwable t) {
            HookUtil.log("SettingPanel save failed: " + t);
        }
    }
}
