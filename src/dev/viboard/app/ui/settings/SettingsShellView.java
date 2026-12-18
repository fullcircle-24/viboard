package dev.viboard.app.ui.settings;

import android.content.Context;
import android.view.Gravity;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.viboard.app.R;
import dev.viboard.app.bluetooth.ConnectionState;
import dev.viboard.app.i18n.AppLanguage;
import dev.viboard.app.i18n.UiText;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.ToolProfileSet;
import dev.viboard.app.settings.AppSettings;
import dev.viboard.app.theme.ThemeTokens;
import dev.viboard.app.ui.main.DeckFinish;
import dev.viboard.app.ui.main.TrackballFace;

import static dev.viboard.app.ui.settings.SettingsShellModel.Tab;
import static dev.viboard.app.ui.settings.SettingsUi.FILL;
import static dev.viboard.app.ui.settings.SettingsUi.WRAP;

public final class SettingsShellView extends LinearLayout {
    public interface Listener {
        void onBackFromSettings();
        void onSettingsDeviceAction(SettingsDeviceAction action);
        void onSettingsPairingHostsAction(PairingHostsAction action);
        void onSettingsAppAction(SettingsAppAction action);
        void onSettingsToolProfilesChanged(ToolProfileSet profileSet);
        void onSettingsCommandPadsChanged(CommandPadProfileSet profileSet);
        void onPreviewMotion(int dx, int dy);
    }

    private final Listener listener;
    private final SettingsKeysPage keys;
    private Runnable unregisterBack;
    private Tab selectedTab = Tab.DEVICE;
    private int page;
    private SettingsDeviceState device = SettingsDeviceState.initial();
    private PairingHostsState pairing = PairingHostsState.initial();
    private AppSettings preferences = AppSettings.defaults();
    private SettingsUi u;
    private TrackballPage trial;
    private ScrollView scroll;
    private LinearLayout content;
    private TextView status;
    private long lastPairing;
    private String lastHost = "";
    private final Runnable refresh = () -> {
        if (selectedTab == Tab.DEVICE && isAttachedToWindow()) {
            int previous = scroll.getScrollY();
            content.removeAllViews();
            devicePage();
            scroll.post(() -> { if (selectedTab == Tab.DEVICE) scroll.scrollTo(0, previous); });
        }
    };

    public SettingsShellView(Context context, ThemeTokens theme, String hostProfile, Listener listener) {
        super(context);
        this.listener = listener;
        setOrientation(VERTICAL);
        keys = new SettingsKeysPage(context, hostProfile, listener, this::showPage);
        preferences = preferences.withTheme(theme.id());
        setOnApplyWindowInsetsListener((view, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            if (insets.getDisplayCutout() != null) {
                top = Math.max(top, insets.getDisplayCutout().getSafeInsetTop());
            }
            setPadding(insets.getSystemWindowInsetLeft(), top,
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            unregisterBack = BackApi33.register(this, this::navigateBack);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (unregisterBack != null) unregisterBack.run();
        unregisterBack = null;
        removeCallbacks(refresh);
        super.onDetachedFromWindow();
    }

    private static final class BackApi33 {
        static Runnable register(View view, Runnable action) {
            android.window.OnBackInvokedDispatcher dispatcher = view.findOnBackInvokedDispatcher();
            if (dispatcher == null) return null;
            android.window.OnBackInvokedCallback callback = action::run;
            dispatcher.registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            return () -> dispatcher.unregisterOnBackInvokedCallback(callback);
        }
    }

    private void navigateBack() {
        if (!back()) listener.onBackFromSettings();
    }

    public void setDeviceState(SettingsDeviceState state) {
        device = state;
        if (status != null) updateStatus();
        if (trial != null) trial.setConnected(device.connectedVisual());
        refreshDevice();
    }

    public void setPairingHostsState(PairingHostsState state) {
        pairing = state;
        refreshDevice();
    }

    private void refreshDevice() {
        if (selectedTab != Tab.DEVICE) return;
        removeCallbacks(refresh);
        postOnAnimation(refresh);
    }

    public void setAppSettings(AppSettings settings) {
        int y = scroll == null ? 0 : scroll.getScrollY();
        preferences = settings;
        u = new SettingsUi(getContext(), settings.theme(), new UiText(getContext(), settings.language()));
        render();
        if (y > 0) scroll.post(() -> scroll.scrollTo(0, y));
    }

    public void setToolProfiles(ToolProfileSet profiles) { keys.tools = profiles; }
    public void setCommandPadProfiles(CommandPadProfileSet profiles) { keys.commands = profiles; }
    public void setKeyboardDeckProfile(KeyboardDeckProfile profile) { keys.deck = profile; }

    public void openDictationShortcut() {
        selectedTab = Tab.KEYS;
        keys.editMic();
    }

    public void setSelectedTab(Tab tab) {
        selectedTab = SettingsShellModel.isTabVisible(tab) ? tab : Tab.DEVICE;
        showPage(0);
    }

    public Tab selectedTab() { return selectedTab; }

    public boolean back() {
        if (page == 0) return false;
        showPage(page == R.string.hold_shortcut ? R.string.edit_deck : 0);
        return true;
    }

    private void showPage(int title) {
        page = title;
        render();
    }

    private void render() {
        removeCallbacks(refresh);
        removeAllViews();
        trial = null;
        setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{u.colors.bodyTop, u.colors.bodyBottom}));
        LinearLayout header = u.group(false);
        TextView arrow = u.text("‹", 38, u.colors.ink, false);
        arrow.setGravity(Gravity.CENTER);
        arrow.setContentDescription(u.t(R.string.back));
        u.interactive(arrow, 0, 20, 0, this::navigateBack);
        header.addView(arrow, u.dp(50), u.dp(52));
        u.share(header, u.text(u.t(page == 0 ? R.string.settings : page), 21, u.colors.ink, true), 0);
        status = u.text("", 12, u.colors.secondary, true);
        status.setMaxWidth(getResources().getDisplayMetrics().widthPixels / 3);
        status.setMaxLines(2);
        status.setEllipsize(android.text.TextUtils.TruncateAt.END);
        updateStatus();
        header.addView(status);
        header.setPadding(0, u.dp(3), u.dp(17), u.dp(3));
        u.add(this, header, 0);
        if (page == 0) tabs();
        scroll = new ScrollView(getContext());
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        content = u.group(true);
        content.setGravity(Gravity.TOP);
        content.setPadding(u.dp(16), u.dp(6), u.dp(16), u.dp(30));
        scroll.addView(content, new ScrollView.LayoutParams(FILL, WRAP));
        addView(scroll, new LayoutParams(FILL, 0, 1));
        switch (selectedTab) {
            case TRACKBALL:
                content.setPadding(u.dp(16), 0, u.dp(16), u.dp(30));
                LinearLayout preview = content;
                android.content.res.Configuration config = getResources().getConfiguration();
                // Keep the trial within reach while scrolling. Preserve a usable scroll area
                // in very small windows or when large accessibility text needs extra space.
                if (config.screenHeightDp >= 500 && config.fontScale <= 1.4f) {
                    preview = u.group(true);
                    preview.setPadding(u.dp(16), 0, u.dp(16), 0);
                    addView(preview, indexOfChild(scroll), new LayoutParams(FILL, WRAP));
                }
                trial = new TrackballPage(u, preview, content, device.connectedVisual(), listener::onPreviewMotion);
                break;
            case APP: appearance(); break;
            case KEYS: keys.draw(u, content, page); break;
            default: devicePage();
        }
    }

    private void updateStatus() {
        status.setText("●  " + u.strings.label(device.connectionTitle()));
        status.setTextColor(device.connectedVisual() ? u.colors.accent : u.colors.secondary);
    }

    private void tabs() {
        LinearLayout nav = u.group(false);
        u.inset(nav, 10, 2);
        for (Tab tab : SettingsShellModel.visibleTabs()) {
            int id = tab == Tab.DEVICE ? R.string.device : tab == Tab.KEYS ? R.string.keys
                    : tab == Tab.TRACKBALL ? R.string.trackball : R.string.appearance;
            boolean active = tab == selectedTab;
            TextView item = u.text(u.t(id), 14, active ? u.colors.accent : u.colors.secondary, true);
            item.setGravity(Gravity.CENTER);
            item.setSelected(active);
            u.interactive(item, active ? u.colors.faceTop : 0, 13, active ? u.line : 0,
                    () -> { if (selectedTab != tab) setSelectedTab(tab); });
            u.share(nav, item, 0);
        }
        u.add(this, nav, 0);
    }

    private void appearance() {
        u.section(content, R.string.language);
        AppLanguage[] choices = AppLanguage.options();
        int selected = 0;
        for (int i = 0; i < choices.length; i++) {
            if (preferences.language() == choices[i]) selected = i;
        }
        u.add(content, u.segments(new String[]{u.t(R.string.automatic), "中文", "English"},
                selected, index -> listener.onSettingsAppAction(
                        SettingsAppAction.selectLanguage(choices[index].id()))), 10);
        u.section(content, R.string.theme);
        for (ThemeTokens option : ThemeTokens.defaults()) {
            DeckFinish colors = DeckFinish.forTheme(option);
            boolean selectedTheme = preferences.themeId().equals(option.id());
            LinearLayout card = u.group(false);
            card.setSelected(selectedTheme);
            u.interactive(card, colors.bodyBottom, 17, selectedTheme ? colors.accent : colors.edge,
                    () -> listener.onSettingsAppAction(SettingsAppAction.selectTheme(option.id())));
            u.inset(card, 15, 15);
            ImageView image = new ImageView(getContext());
            image.setImageBitmap(TrackballFace.load(getResources(), option, 2));
            card.addView(image, u.dp(76), u.dp(76));
            LinearLayout sample = u.group(true);
            int name = option == ThemeTokens.hardwareDark() ? R.string.dark :
                    option == ThemeTokens.freshLight() ? R.string.fresh : R.string.warm;
            sample.addView(u.text(u.t(name), 17, colors.ink, true));
            LinearLayout swatches = u.group(false);
            for (int color : new int[]{colors.accent, colors.faceTop, colors.edge, colors.ink}) {
                View swatch = new View(getContext());
                swatch.setBackground(u.surface(color, 10, u.line));
                LayoutParams lp = new LayoutParams(u.dp(18), u.dp(18));
                lp.setMarginEnd(u.dp(7));
                swatches.addView(swatch, lp);
            }
            u.add(sample, swatches, 12);
            u.share(card, sample, 15);
            TextView check = u.text(selectedTheme ? "✓" : "", 17, colors.dark() ? 0xff112421 : 0xffffffff, true);
            check.setGravity(Gravity.CENTER);
            check.setBackground(u.surface(selectedTheme ? colors.accent : 0, 15,
                    selectedTheme ? 0 : colors.secondary));
            card.addView(check, u.dp(25), u.dp(25));
            u.add(content, card, 12);
        }
    }

    private void devicePage() {
        if (page == R.string.pairing) {
            pairingPage();
            return;
        }
        LinearLayout hero = u.card(content);
        u.inset(hero, 16, 16);
        hero.addView(u.text(u.t(R.string.connection), 13, u.colors.accent, true));
        String name = device.hostLabel();
        if (name.equals(device.connectionTitle()) || !device.connectedVisual()) name = u.strings.label(name);
        u.add(hero, u.text(name, 21, u.colors.ink, true), 7);
        u.add(hero, u.text(u.strings.label(device.keyboardPresetText()), 14, u.colors.secondary, false), 4);
        if (ConnectionState.PROFILE_TIMEOUT_TITLE.equals(device.connectionTitle())) {
            u.note(hero, R.string.profile_timeout_hint);
        }
        LinearLayout buttons = u.group(false);
        u.share(buttons, deviceButton(R.string.reconnect, SettingsDeviceAction.RECONNECT, device.reconnectEnabled()), 0);
        u.share(buttons, deviceButton(R.string.disconnect, SettingsDeviceAction.DISCONNECT, device.disconnectEnabled()), 9);
        u.add(hero, buttons, 17);

        LinearLayout links = u.card(content);
        u.row(links, u.t(R.string.host), null, () -> showPage(R.string.pairing));
        u.divider(links);
        u.row(links, u.t(R.string.discoverable), u.t(R.string.duration),
                () -> listener.onSettingsDeviceAction(SettingsDeviceAction.MAKE_DISCOVERABLE));
        u.divider(links);
        u.row(links, u.t(R.string.pair_new), null,
                () -> listener.onSettingsDeviceAction(SettingsDeviceAction.PAIR_NEW_HOST));
        u.divider(links);
        u.row(links, u.t(R.string.quick_start), null,
                () -> listener.onSettingsDeviceAction(SettingsDeviceAction.QUICK_START));

        if (!device.connectedVisual()) u.note(content, R.string.input_device_hint);

        u.section(content, R.string.diagnostics);
        LinearLayout info = u.card(content);
        u.info(info, u.t(R.string.service), u.strings.label(device.registeredText()));
        u.info(info, u.t(R.string.keyboard), u.strings.label(device.keyboardText()));
        u.info(info, u.t(R.string.mouse), u.strings.label(device.mouseText()));
        u.info(info, u.t(R.string.last_report), u.strings.label(device.lastReportText()));
        u.section(content, R.string.test_controls);
        LinearLayout tests = u.group(false);
        u.share(tests, deviceButton(R.string.test_key, SettingsDeviceAction.TEST_KEY, device.testKeyEnabled()), 0);
        u.share(tests, deviceButton(R.string.test_click, SettingsDeviceAction.TEST_CLICK, device.testClickEnabled()), 8);
        u.share(tests, deviceButton(R.string.test_move, SettingsDeviceAction.TEST_MOVE, device.testMoveEnabled()), 8);
        u.add(content, tests, 9);
        u.note(content, R.string.test_hint);
    }

    private TextView deviceButton(int name, SettingsDeviceAction action, boolean enabled) {
        TextView button = u.button(u.t(name), enabled && action == SettingsDeviceAction.RECONNECT,
                () -> listener.onSettingsDeviceAction(action));
        u.enable(button, enabled);
        return button;
    }

    private void pairingPage() {
        LinearLayout pair = u.card(content);
        u.inset(pair, 14, 14);
        pair.addView(u.text(u.strings.label(pairing.serviceTitle()), 18, u.colors.ink, true));
        u.note(pair, ConnectionState.PROFILE_TIMEOUT_TITLE.equals(pairing.serviceTitle())
                ? R.string.profile_timeout_hint : R.string.pair_hint);
        u.add(pair, u.button(u.t(R.string.discoverable), true,
                () -> send(PairingHostsAction.makeDiscoverable())), 13);
        u.add(pair, u.button(u.t(R.string.bluetooth_settings), false,
                () -> send(PairingHostsAction.openBluetoothSettings())), 8);
        if (!device.connectedVisual()) u.note(content, R.string.input_device_hint);
        u.section(content, R.string.host);
        if (pairing.hosts().length == 0) u.note(content, R.string.no_computers);
        for (PairingHostItem host : pairing.hosts()) {
            LinearLayout group = u.card(content);
            LinearLayout row = u.row(group, u.strings.label(host.name()),
                    u.strings.label(host.statusLabel()) + "  ·  " + host.addressTail(), null);
            boolean active = host.hidConnected();
            TextView button = u.button(active ? u.t(R.string.disconnect) : u.strings.label(host.connectLabel()),
                    !active, () -> send(active ? PairingHostsAction.disconnectHost(host.address())
                            : PairingHostsAction.connectHost(host.address())));
            button.setMaxWidth(u.dp(126));
            u.enable(button, active ? host.disconnectEnabled() : host.connectEnabled());
            row.addView(button);
        }
    }

    private void send(PairingHostsAction action) {
        long now = SystemClock.uptimeMillis();
        String key = action.kind() + ":" + action.address();
        if (key.equals(lastHost) && now - lastPairing < 700) return;
        lastHost = key;
        lastPairing = now;
        listener.onSettingsPairingHostsAction(action);
    }
}
