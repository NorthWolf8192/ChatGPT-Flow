package app.chatgpt.flow;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Settings navigation and preference bindings. */
public final class SettingsActivity extends Activity {
    private static final String CHATGPT = "com.openai.chatgpt";
    private static final String PROJECT = "https://github.com/NorthWolf8192/ChatGPT-Flow";
    private static final String LAUNCHER_ALIAS = "app.chatgpt.flow.MainActivity";

    private enum Page {
        HOME("流光背景"), THEMES("背景主题"), GLASS("磨砂材质"), EDGES("边缘与键盘"), ABOUT("关于");
        final String title;
        Page(String title) { this.title = title; }
    }

    private SharedPreferences prefs;
    private SettingsSync settingsSync;
    private SettingsViews ui;
    private Page page = Page.HOME;
    private final int[] offsets = new int[Page.values().length];
    private ScrollView scroll;
    private SettingsPageTransition pages;
    private ThemePreview preview;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int theme = getResources().getIdentifier(dark ? "Theme.Material.NoActionBar"
                : "Theme.Material.Light.NoActionBar", "style", "android");
        if (theme != 0) setTheme(theme);
        ui = new SettingsViews(this, dark);
        prefs = getSharedPreferences(SettingsProvider.PREFS, 0);
        PreferenceMigration.importOnce(this, prefs);
        settingsSync = SettingsSync.connect(prefs);
        setSystemBars(dark);
        if (saved != null) {
            int index = Palette.clamp(saved.getInt("page", 0), 0, Page.values().length - 1);
            page = Page.values()[index];
            int[] restored = saved.getIntArray("scroll");
            if (restored != null && restored.length == offsets.length) {
                System.arraycopy(restored, 0, offsets, 0, offsets.length);
            }
        }
        pages = new SettingsPageTransition(this);
        pages.setBackgroundColor(ui.background);
        setContentView(pages);
        render(0);
    }

    private void setSystemBars(boolean dark) {
        try {
            getWindow().getClass().getMethod("setStatusBarColor", int.class).invoke(getWindow(), ui.background);
            getWindow().getClass().getMethod("setNavigationBarColor", int.class).invoke(getWindow(), ui.background);
            getWindow().getDecorView().setSystemUiVisibility(dark ? 0 : 0x2000 | 0x10);
        } catch (ReflectiveOperationException ignored) {}
    }

    private void navigate(Page next) {
        if (page == next) return;
        rememberPosition();
        page = next;
        render(next == Page.HOME ? -1 : 1);
    }

    private void render(int direction) {
        preview = null;
        LinearLayout shell = ui.column();
        shell.setBackgroundColor(ui.background);
        if (page != Page.HOME) shell.addView(toolbar());
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        FrameLayout centered = new FrameLayout(this);
        LinearLayout content = ui.column();
        content.setPadding(ui.dp(20), ui.dp(16), ui.dp(20), ui.dp(26));
        int maxWidth = Math.min(getResources().getDisplayMetrics().widthPixels, ui.dp(660));
        centered.addView(content, new FrameLayout.LayoutParams(maxWidth, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        scroll.addView(centered, new ScrollView.LayoutParams(-1, -2));

        ui.heading(content, page.title);
        switch (page) {
            case HOME: home(content); break;
            case THEMES: themes(content); break;
            case GLASS: glass(content); break;
            case EDGES: edges(content); break;
            case ABOUT: about(content); break;
        }
        pages.show(shell, direction);
        ScrollView current = scroll;
        int position = offsets[page.ordinal()];
        current.post(() -> current.scrollTo(0, position));
    }

    private LinearLayout toolbar() {
        LinearLayout bar = ui.row();
        bar.setPadding(ui.dp(12), 0, ui.dp(16), 0);
        android.view.View back = ui.backButton(() -> navigate(Page.HOME));
        bar.addView(back, new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)));
        return bar;
    }

    private void home(LinearLayout parent) {
        ui.gap(parent, 12);
        showPreview(parent, 181);
        ui.gap(parent, 14);
        LinearLayout master = ui.group(parent);
        toggle(master, "启用背景", "在 ChatGPT 中显示选定主题", "enabled", true);
        ui.section(parent, "外观设置");
        LinearLayout styles = ui.group(parent);
        ui.link(styles, "背景主题", currentTheme().title, () -> navigate(Page.THEMES));
        ui.divider(styles);
        ui.link(styles, "磨砂材质", "控件、输入框与侧栏", () -> navigate(Page.GLASS));
        ui.divider(styles);
        ui.link(styles, "边缘与键盘", "滚动渐隐和键盘背板", () -> navigate(Page.EDGES));
        ui.section(parent, "模块");
        LinearLayout module = ui.group(parent);
        launcherIconToggle(module);
        ui.divider(module);
        ui.link(module, "关于", BuildInfo.VERSION, () -> navigate(Page.ABOUT));
        ui.gap(parent, 16);
        ui.action(parent, "打开 ChatGPT", this::launchChatGPT);
    }

    private void themes(LinearLayout parent) {
        ui.gap(parent, 12);
        showPreview(parent, 210);
        ui.section(parent, "选择背景");
        LinearLayout options = ui.group(parent);
        BackgroundTheme current = currentTheme();
        ui.choice(options, BackgroundTheme.CLASSIC.title, "深蓝紫和粉白淡紫，速度与强度可调",
                current == BackgroundTheme.CLASSIC, true, () -> select(BackgroundTheme.CLASSIC));
        ui.divider(options);
        boolean supported = Build.VERSION.SDK_INT >= 33;
        ui.choice(options, BackgroundTheme.MIUIX.title,
                supported ? "Miuix「关于」页的原始 OS3 着色器与参数" : "需要 Android 13 或更新版本",
                current == BackgroundTheme.MIUIX, supported, () -> select(BackgroundTheme.MIUIX));

        ui.section(parent, "动画参数");
        LinearLayout controls = ui.group(parent);
        slider(controls, "流动速度", current.speedKey, BackgroundTheme.DEFAULT_SPEED, 1, 100, "");
        ui.divider(controls);
        slider(controls, "色彩强度", current.strengthKey, current.defaultStrength, 0, 100, "%");
        if (current == BackgroundTheme.MIUIX) {
            ui.divider(controls);
            ui.link(controls, "恢复 Miuix 原版参数", "速度 55 · 强度 100%", this::resetMiuix);
        }
    }

    private void glass(LinearLayout parent) {
        ui.gap(parent, 12);
        showPreview(parent, 163);
        ui.section(parent, "磨砂设置");
        LinearLayout controls = ui.group(parent);
        toggle(controls, "控件磨砂", "按钮、输入框、侧栏和菜单", "glass_enabled", true);
        ui.divider(controls);
        slider(controls, "模糊半径", "glass_blur", 22, 0, 60, " dp");
        ui.divider(controls);
        slider(controls, "材质底色浓度", "glass_tint", 38, 0, 100, "%");
    }

    private void edges(LinearLayout parent) {
        ui.section(parent, "边缘材质");
        LinearLayout edge = ui.group(parent);
        toggle(edge, "原阴影区域磨砂", "聊天、侧栏和设置页面的滚动边缘", "footer_frosted", true);
        ui.footnote(parent, "滚动边缘沿用磨砂设置中的半径与底色浓度。");
        ui.section(parent, "键盘");
        LinearLayout keyboard = ui.group(parent);
        toggle(keyboard, "移除键盘黑色遮罩", "将背景延伸到支持透明效果的键盘后方", "ime_compat", false);
        ui.footnote(parent, "开启后收起并重新打开键盘。");
    }

    private void about(LinearLayout parent) {
        ui.section(parent, "ChatGPT Flow");
        LinearLayout module = ui.group(parent);
        projectLink(module, "作者", "NorthWolf8192", "https://github.com/NorthWolf8192");
        ui.divider(module);
        ui.info(module, "模块版本", BuildInfo.VERSION);
        ui.divider(module);
        ui.info(module, "支持的 ChatGPT 版本", "1.2026.307 / 1.2026.314 / 1.2026.321 / 1.2026.328");
        ui.divider(module);
        projectLink(module, "GitHub 项目", null, PROJECT);
        ui.section(parent, "特别鸣谢");
        LinearLayout credits = ui.group(parent);
        projectLink(credits, "Miuix", "OS3 背景着色器和配色预设 · Apache 2.0",
                "https://github.com/compose-miuix-ui/miuix");
        ui.divider(credits);
        projectLink(credits, "libxposed API", "现代 Xposed 模块接口",
                "https://github.com/libxposed/api");
        ui.divider(credits);
        projectLink(credits, "libxposed Service", "外观设置同步和框架通信",
                "https://github.com/libxposed/service");
        ui.divider(credits);
        projectLink(credits, "LSPosed", "模块运行框架", "https://github.com/LSPosed/LSPosed");
    }

    private void projectLink(LinearLayout group, String name, String detail, String url) {
        ui.link(group, name, detail, () -> launch(new Intent(Intent.ACTION_VIEW, Uri.parse(url))));
    }

    private void showPreview(LinearLayout parent, int height) {
        FrameLayout box = new FrameLayout(this);
        preview = new ThemePreview(ui, prefs);
        box.addView(preview, new FrameLayout.LayoutParams(-1, -1));
        TextView tag = ui.label("实时预览", 12, ui.text, true);
        tag.setPadding(ui.dp(11), ui.dp(6), ui.dp(11), ui.dp(6));
        tag.setBackground(ui.round(ui.surface, 13));
        FrameLayout.LayoutParams label = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT);
        label.topMargin = ui.dp(14);
        label.leftMargin = ui.dp(14);
        box.addView(tag, label);
        parent.addView(box, new LinearLayout.LayoutParams(-1, ui.dp(height)));
    }

    private BackgroundTheme currentTheme() {
        return SettingsProvider.theme(prefs);
    }

    private void select(BackgroundTheme theme) {
        if (theme == currentTheme()) return;
        rememberPosition();
        prefs.edit().putInt(BackgroundTheme.KEY, theme.id).apply();
        changed();
        render(0);
    }

    private void resetMiuix() {
        rememberPosition();
        BackgroundTheme original = BackgroundTheme.MIUIX;
        prefs.edit().remove(original.speedKey).remove(original.strengthKey).apply();
        changed();
        render(0);
    }

    private void toggle(LinearLayout group, String title, String detail, String key, boolean fallback) {
        ui.toggle(group, title, detail, prefs.getBoolean(key, fallback), value -> {
            prefs.edit().putBoolean(key, value).apply();
            changed();
        });
    }

    private void launcherIconToggle(LinearLayout group) {
        PackageManager packages = getPackageManager();
        ComponentName launcher = new ComponentName(this, LAUNCHER_ALIAS);
        int state = packages.getComponentEnabledSetting(launcher);
        boolean hidden = state != PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                && state != PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        ui.toggle(group, "隐藏桌面图标", "隐藏后可从 LSPosed 的模块列表打开设置", hidden, hide -> {
            try {
                packages.setComponentEnabledSetting(launcher,
                        hide ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                                : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                        PackageManager.DONT_KILL_APP);
            } catch (IllegalArgumentException | SecurityException error) {
                Toast.makeText(this, "无法更改桌面图标状态", Toast.LENGTH_SHORT).show();
                rememberPosition();
                render(0);
            }
        });
    }

    private void slider(LinearLayout group, String title, String key, int fallback, int low, int high, String unit) {
        ui.slider(group, title, Palette.clamp(prefs.getInt(key, fallback), low, high), low, high, unit, value -> {
            prefs.edit().putInt(key, value).apply();
            changed();
        });
    }

    private void changed() {
        settingsSync.publish();
        getContentResolver().notifyChange(SettingsProvider.URI, null);
        if (preview != null) preview.invalidate();
    }

    private void launchChatGPT() {
        Intent intent = getPackageManager().getLaunchIntentForPackage(CHATGPT);
        if (intent == null) Toast.makeText(this, "未找到 ChatGPT", Toast.LENGTH_SHORT).show();
        else launch(intent);
    }

    private void launch(Intent intent) {
        try { startActivity(intent); }
        catch (ActivityNotFoundException ignored) {
            Toast.makeText(this, "找不到可打开此页面的应用", Toast.LENGTH_SHORT).show();
        }
    }

    private void rememberPosition() {
        if (scroll != null) offsets[page.ordinal()] = scroll.getScrollY();
    }

    @Override protected void onPause() {
        if (pages != null) pages.finish();
        super.onPause();
    }

    @Override public void onBackPressed() {
        if (page == Page.HOME) super.onBackPressed();
        else navigate(Page.HOME);
    }

    @Override protected void onSaveInstanceState(Bundle saved) {
        rememberPosition();
        saved.putInt("page", page.ordinal());
        saved.putIntArray("scroll", offsets);
        super.onSaveInstanceState(saved);
    }
}
