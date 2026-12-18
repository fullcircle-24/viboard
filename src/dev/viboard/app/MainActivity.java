package dev.viboard.app;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import dev.viboard.app.bluetooth.BluetoothPermissionPolicy;
import dev.viboard.app.bluetooth.ConnectionDiagnostics;
import dev.viboard.app.bluetooth.ConnectionState;
import dev.viboard.app.bluetooth.HidConnectionManager;
import dev.viboard.app.diagnostics.HidTestResultLog;
import dev.viboard.app.hid.HidKeyboardSender;
import dev.viboard.app.hid.KeyboardSendQueue;
import dev.viboard.app.hid.HidMouseSender;
import dev.viboard.app.hid.HidUsage;
import dev.viboard.app.input.DraftSendState;
import dev.viboard.app.input.FnState;
import dev.viboard.app.input.HoldState;
import dev.viboard.app.input.ModeMoveState;
import dev.viboard.app.input.EdgeGesture;
import dev.viboard.app.hid.GestureShortcut;
import dev.viboard.app.profile.SideKey;
import dev.viboard.app.settings.SideKeyStore;
import dev.viboard.app.input.PointerController;
import dev.viboard.app.ui.main.DraftPanel;
import dev.viboard.app.input.TextSendMethod;
import dev.viboard.app.input.TextTyper;
import dev.viboard.app.input.TrackballInterpreter;
import dev.viboard.app.i18n.UiText;
import dev.viboard.app.input.TrackballModeState;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.HostProfileDefaults;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckDefaults;
import dev.viboard.app.profile.KeyboardDeckSlot;
import dev.viboard.app.profile.KeyboardDeckStore;
import dev.viboard.app.profile.ToolProfileSelectionState;
import dev.viboard.app.profile.ToolProfileSet;
import dev.viboard.app.profile.ToolProfileStore;
import dev.viboard.app.runtime.HidForegroundService;
import dev.viboard.app.settings.AppSettings;
import dev.viboard.app.settings.AppSettingsStore;
import dev.viboard.app.theme.ThemeTokens;
import dev.viboard.app.ui.main.CommandPadMainController;
import dev.viboard.app.ui.main.ConnectionStatusView;
import dev.viboard.app.ui.main.ControlButtonView;
import dev.viboard.app.ui.main.DraftChromeView;
import dev.viboard.app.ui.main.DraftHotspotView;
import dev.viboard.app.ui.main.DynamicTrackballOverlay;
import dev.viboard.app.ui.main.HoldLockIndicatorView;
import dev.viboard.app.ui.main.HostToggleOverlayView;
import dev.viboard.app.ui.main.KeyboardDeckLayout;
import dev.viboard.app.ui.main.KeyboardDeckMainController;
import dev.viboard.app.ui.main.KeyboardDeckMainControls;
import dev.viboard.app.ui.main.MainReferenceHome;
import dev.viboard.app.ui.main.MainShellGeometry;
import dev.viboard.app.ui.main.MainShellTouchLayout;
import dev.viboard.app.ui.settings.PairingHostsAction;
import dev.viboard.app.ui.settings.FirstUseGuide;
import dev.viboard.app.ui.settings.SettingsAppAction;
import dev.viboard.app.ui.settings.SettingsDeviceAction;
import dev.viboard.app.ui.settings.SettingsShellView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity implements UiText.Provider {
    private static final int REQUEST_BLUETOOTH_PERMISSIONS = 1001;
    private static final String MAIN_HOST_PREFS = "main_host_profile";
    private static final String KEY_ACTIVE_HOST_PROFILE_ID = "active_host_profile_id";
    private static final String LOG_TAG = "ViboardHid";
    private static final long HOST_PAIRING_FLOW_DEBOUNCE_MS = 3000L;
    private static final long HOST_PAIRING_AUTO_CONNECT_HOLD_MS = 130000L;
    private HostDirectory hosts;
    private HidKeyboardSender keyboardSender;
    private DraftPanel draft;
    private final HidMouseSender mouseSender = new HidMouseSender();
    private PointerController pointer;
    private final TextTyper textTyper = TextTyper.hidPaced();
    private TrackballInterpreter trackballInterpreter = MainShellGeometry.trackballInterpreter();
    private final HoldState holdState = new HoldState();
    private final FnState fnState = new FnState();
    private final ModeMoveState modeMoveState = new ModeMoveState();
    private final TrackballModeState trackballModeState = new TrackballModeState();
    private ToolProfileSelectionState toolProfileState = ToolProfileSelectionState.defaults();
    private final CommandPadMainController commandPadController = new CommandPadMainController();
    private final KeyboardDeckMainController keyboardDeckController = new KeyboardDeckMainController();
    private AppSettings appSettings = AppSettings.defaults();
    private AppSettingsStore appSettingsStore;
    private ToolProfileStore toolProfileStore;
    private ThemeTokens themeTokens = ThemeTokens.hardwareDark();
    private String activeHostProfileId = HostProfileDefaults.MACOS_ID;
    private DeviceStatusPresenter deviceStatus;
    private final HidTestResultLog testResultLog = new HidTestResultLog(8);
    private BluetoothAdapter bluetoothAdapter;
    private HidConnectionManager hidConnectionManager;
    private boolean canSendReportsNow;
    private UiText words;

    @Override
    public UiText uiText() {
        return words;
    }
    private String currentUnavailableControlSubtitle = "Offline";
    private MainShellTouchLayout designShell;
    private DynamicTrackballOverlay dynamicTrackballOverlay;
    private SettingsShellView settingsShellView;
    private FirstUseGuide firstUse;
    private boolean resumed;
    private ConnectionStatusView connectionStatusView;
    private HostToggleOverlayView hostToggleOverlayView;
    private ControlButtonView toolControlView;
    private ControlButtonView holdControlView;
    private HoldLockIndicatorView holdLockIndicatorView;
    private ControlButtonView modeControlView;
    private SideKey sideKey;
    private ControlButtonView sendControlView;
    private ControlButtonView fnControlView;
    private boolean autoConnectAttempted;
    private boolean pairNewHostFlowPending;
    private String pendingSwitchHostAddress;
    private long lastHostPairingFlowAtMs;
    private long hostPairingAutoConnectHoldUntilMs;
    private final MainShellTouchLayout.Delegate mainShellDelegate = new MainShellTouchLayout.Delegate() {
        @Override
        public boolean canSendReportsNow() {
            return MainActivity.this.canSendReportsNow;
        }
        @Override
        public void onHoldUnavailable() {
            log("Hold cannot start until HID is connected.");
            resetHoldStateSilently();
        }
        @Override
        public boolean onHoldAction(HoldState.Action action) {
            return handleHoldAction(action);
        }
        @Override
        public void onTrackballModeOutput(TrackballModeState.Output output) {
            if (!pointer.move(output.dx(), output.dy(), output.wheel(), output.buttons())) {
                trackballModeState.cancelGesture();
                renderHoldState();
            }
        }
        @Override
        public void onTrackballMotion(float rawDx, float rawDy) {
            if (dynamicTrackballOverlay != null) {
                dynamicTrackballOverlay.addMotion(rawDx, rawDy);
            }
        }
        @Override
        public void onLeftClick() {
            pointer.click(HidMouseSender.BUTTON_LEFT);
        }
        @Override
        public void onRightClick() {
            pointer.click(HidMouseSender.BUTTON_RIGHT);
        }
        @Override
        public void onToolTap() {
            if (ReleaseFeatureFlags.SHOW_TOOL_SWITCHER) {
                cycleTool();
            }
        }
        @Override
        public void onSettingsTap() {
            openSettingsShell();
        }
        @Override
        public void onHostToggle(boolean windows) {
            selectHostProfile(windows);
        }
        @Override
        public void onModeMoveChanged() {
            renderTrackballMode();
            performMainHaptic(modeMoveState.isLocked()
                    ? HapticFeedbackConstants.LONG_PRESS : HapticFeedbackConstants.CLOCK_TICK);
        }
        @Override
        public void onSideKeyTap() {
            if (!canSendReportsNow) {
                Toast.makeText(MainActivity.this, words.get(R.string.send_unavailable), Toast.LENGTH_SHORT).show();
                return;
            }
            performMainHaptic(HapticFeedbackConstants.KEYBOARD_TAP);
            if (sideKey.middle) {
                pointer.click(HidMouseSender.BUTTON_MIDDLE);
                return;
            }
            SideKey.Input input = sideKey.input;
            enqueueKeyboard(false, seq -> seq.shortcut(input.modifier, input.usage), false,
                    words.get(R.string.side_sent).replace("%1$s", SideKeyStore.label(words, input)));
        }
        @Override
        public void onEdgeStep(EdgeGesture.Kind kind, int steps) {
            if (!canSendReportsNow || holdState.isMouseDown()) return;
            if (kind == EdgeGesture.Kind.SCROLL) {
                pointer.move(0, 0, steps, 0);
            } else if (modeMoveState.isLocked() && !keyboardSender.queue().typing()) {
                boolean windows = HostProfileDefaults.WINDOWS_ID.equals(activeHostProfileId);
                enqueueKeyboard(false, new GestureShortcut(windows, kind, steps), false);
            }
        }
        @Override
        public void onSendTap() {
            sendDraft();
        }

        @Override
        public void onCommandPad(int index) {
            handleCommandPad(index);
        }

        @Override
        public void onKeyboardDeckKey(KeyboardDeckLayout.Entry entry, KeyboardDeckSlot slot) {
            handleKeyboardDeckKey(entry, slot);
        }
        @Override
        public void onFnStart(long nowMs) {
            startFnLayer(nowMs);
        }
        @Override
        public void onFnFinish(long nowMs) {
            finishFnLayer(nowMs);
        }
        @Override
        public void onFnCancel() {
            cancelFnLayer();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firstUse = new FirstUseGuide(this);
        keyboardSender = new HidKeyboardSender(getMainExecutor());
        draft = new DraftPanel(this, keyboardSender.queue());
        pointer = new PointerController(holdState, keyboardSender.queue()::typing,
                this::rejectPointerPress, this::sendMouseReport);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        enterImmersivePortrait();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        hosts = new HostDirectory(bluetoothAdapter, this::hasBluetoothConnectPermission);
        deviceStatus = new DeviceStatusPresenter(hosts, keyboardSender, mouseSender);
        appSettingsStore = new AppSettingsStore(this);
        toolProfileStore = new ToolProfileStore(this);
        appSettings = appSettingsStore.load();
        words = new UiText(this, appSettings.language());
        toolProfileState = toolProfileState.withProfileSet(toolProfileStore.load());
        activeHostProfileId = loadActiveHostProfileId();
        applyActiveHostKeyboardProfile();
        themeTokens = appSettings.theme();
        trackballInterpreter = MainReferenceHome.trackballInterpreter(themeTokens);
        hidConnectionManager = new HidConnectionManager(
                this,
                bluetoothAdapter,
                getMainExecutor(),
                new HidConnectionManager.ReportProvider() {
                    @Override
                    public byte[] keyboardReport() {
                        return keyboardSender.currentReport();
                    }
                    @Override
                    public byte[] mouseReport() {
                        return mouseSender.currentReport();
                    }
                },
                new HidConnectionManager.Listener() {
                    @Override
                    public void onLog(String message) {
                        log(message);
                    }
                    @Override
                    public void onAppStatusChanged(boolean registered, BluetoothDevice pluggedDevice) {
                        if (!registered && isHostPairingAutoConnectHoldActive()) {
                            log("HID app registration cleared during host pairing window; re-registering.");
                            refreshSettingsDeviceState();
                            scheduleHidProfileInit();
                            return;
                        }
                        if (registered && isHostPairingAutoConnectHoldActive()) {
                            log("HID app status changed during host pairing window; auto connect remains paused.");
                            refreshSettingsDeviceState();
                            return;
                        }
                        if (registered && (pluggedDevice != null || canSendReportsNow
                                || (hidConnectionManager != null && hidConnectionManager.hostDevice() != null))) {
                            log("HID app status changed with an active or plugged host; auto connect skipped.");
                            refreshSettingsDeviceState();
                            return;
                        }
                        refreshBondedDevices();
                    }
                    @Override
                    public void onStateChanged(ConnectionState state) {
                        renderConnectionState(state);
                        continuePendingHostSwitch(state);
                    }
                    @Override
                    public void onDiagnosticsChanged(ConnectionDiagnostics diagnostics) {
                        refreshSettingsDeviceState();
                    }
                });
        setContentView(buildUi());
        draft.applyDraftTextFromIntent(getIntent());
        renderConnectionState(hidConnectionManager.connectionState());
        requestBluetoothPermissionsIfNeeded();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        draft.applyDraftTextFromIntent(intent);
    }

    @Override
    protected void onPause() {
        resumed = false;
        firstUse.pause();
        draft.dismissConfirmation();
        releasePointerBeforeDisconnect();
        cancelKeyboardInput();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        updateFirstUse();
        enterImmersivePortrait();
        if (isHostPairingAutoConnectHoldActive()) {
            autoConnectAttempted = true;
            refreshBondedDevices();
            refreshSettingsDeviceState();
            ensureHidRegisteredForHostPairing("resume");
            log("Returned during host pairing window; auto connect remains paused.");
        } else if (pairNewHostFlowPending) {
            pairNewHostFlowPending = false;
            autoConnectAttempted = false;
            refreshBondedDevices();
            refreshSettingsDeviceState();
            log("Returned from Bluetooth pairing; refreshed bonded hosts.");
        } else if (!canSendReportsNow) {
            autoConnectAttempted = false;
            refreshBondedDevices();
        }
    }

    @Override
    public void onBackPressed() {
        if (settingsShellView != null) {
            if (!settingsShellView.back()) closeSettingsShell();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePointerBeforeDisconnect();
        keyboardSender.close(hidConnectionManager::close);
        HidForegroundService.stop(this);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS) {
            log("Bluetooth permission result received.");
            List<String> denied = BluetoothPermissionPolicy.deniedRequiredPermissions(permissions, grantResults);
            if (!denied.isEmpty()) {
                hidConnectionManager.reportPermissionDenied(BluetoothPermissionPolicy.summary(denied));
                return;
            }
            refreshBondedDevices();
            scheduleHidProfileInit();
        }
    }

    private View buildUi() {
        designShell = new MainShellTouchLayout(
                this,
                themeTokens,
                trackballInterpreter,
                holdState,
                modeMoveState,
                trackballModeState,
                mainShellDelegate);
        addExtractedMainControls();

        dynamicTrackballOverlay = new DynamicTrackballOverlay(this, themeTokens);
        draft.attach(designShell, themeTokens, sendControlView, dynamicTrackballOverlay);
        return designShell;
    }

    private void updateFirstUse() {
        if (firstUse == null) return;
        if (!canSendReportsNow) {
            firstUse.disconnected();
            return;
        }
        if (!resumed || settingsShellView != null || !hasWindowFocus()) return;
        if (firstUse.unseen()) showQuickStart(true);
        if (firstUse.takeBallHint()) dynamicTrackballOverlay.showClickHint();
    }

    private void showQuickStart(boolean automatic) {
        KeyboardDeckAction tap = new KeyboardDeckStore(this, activeHostProfileId).load().actionFor(
                KeyboardDeckDefaults.KEY_MIC, KeyboardDeckSlot.NORMAL);
        firstUse.show(themeTokens, activeHostProfileId, tap, automatic, () -> {
            if (settingsShellView == null) openSettingsShell();
            settingsShellView.openDictationShortcut();
        });
    }

    private void openSettingsShell() {
        releasePointerBeforeDisconnect();
        cancelKeyboardInput();
        draft.hideDraftKeyboard();
        settingsShellView = new SettingsShellView(this, themeTokens, activeHostProfileId, new SettingsShellView.Listener() {
            @Override
            public void onPreviewMotion(int dx, int dy) {
                if (settingsShellView != null && canSendReportsNow && !holdState.isMouseDown()) {
                    pointer.move(dx, dy, 0, 0);
                }
            }

            @Override
            public void onBackFromSettings() {
                closeSettingsShell();
            }

            @Override
            public void onSettingsDeviceAction(SettingsDeviceAction action) {
                handleSettingsDeviceAction(action);
            }

            @Override
            public void onSettingsPairingHostsAction(PairingHostsAction action) {
                handleSettingsPairingHostsAction(action);
            }

            @Override
            public void onSettingsAppAction(SettingsAppAction action) {
                handleSettingsAppAction(action);
            }
            @Override
            public void onSettingsToolProfilesChanged(ToolProfileSet profileSet) { handleSettingsToolProfilesChanged(profileSet); }
            @Override
            public void onSettingsCommandPadsChanged(CommandPadProfileSet profileSet) { handleSettingsCommandPadsChanged(profileSet); }
        });
        settingsShellView.setAppSettings(appSettings);
        settingsShellView.setToolProfiles(toolProfileState.profileSet());
        settingsShellView.setCommandPadProfiles(commandPadController.profiles());
        refreshSettingsDeviceState();
        setContentView(settingsShellView);
        enterImmersivePortrait();
    }

    private void closeSettingsShell() {
        settingsShellView = null;
        applyActiveHostKeyboardProfile();
        if (designShell == null) {
            rebuildMainSurfacePreservingDraft();
            return;
        } else {
            setContentView(designShell);
            renderFnState();
        }
        if (hidConnectionManager != null) {
            renderConnectionState(hidConnectionManager.connectionState());
        }
        enterImmersivePortrait();
    }

    private void handleSettingsDeviceAction(SettingsDeviceAction action) {
        switch (action) {
            case QUICK_START:
                showQuickStart(false);
                break;
            case RECONNECT:
                reconnectLastHost();
                break;
            case DISCONNECT:
                disconnectHost();
                break;
            case MAKE_DISCOVERABLE:
                prepareForHostPairingAndRequestDiscoverable("device settings");
                break;
            case PAIR_NEW_HOST:
                startPairNewHostFlow();
                break;
            case TEST_KEY:
                runTestKeyA();
                break;
            case TEST_CLICK:
                runTestClick();
                break;
            case TEST_MOVE:
                runTestMove();
                break;
            default:
                break;
        }
        refreshSettingsDeviceState();
    }

    private void handleSettingsPairingHostsAction(PairingHostsAction action) {
        if (action == null) {
            return;
        }
        switch (action.kind()) {
            case CONNECT_HOST:
                connectBondedHost(action.address());
                break;
            case DISCONNECT_HOST:
                disconnectBondedHost(action.address());
                break;
            case MAKE_DISCOVERABLE:
                prepareForHostPairingAndRequestDiscoverable("pairing screen");
                break;
            case OPEN_BLUETOOTH_SETTINGS:
                startPairNewHostFlow();
                break;
            default:
                break;
        }
        refreshSettingsDeviceState();
    }

    private void handleSettingsAppAction(SettingsAppAction action) {
        if (action == null) {
            return;
        }
        if (action.kind() == SettingsAppAction.Kind.SELECT_LANGUAGE
                && ReleaseFeatureFlags.SHOW_LANGUAGE_SETTINGS) {
            appSettings = appSettings.withLanguage(action.id());
            words = new UiText(this, appSettings.language());
            designShell = null;
            log("App language set to " + appSettings.language().displayName() + ".");
        } else if (action.kind() == SettingsAppAction.Kind.SELECT_THEME) {
            appSettings = appSettings.withTheme(action.id());
            themeTokens = appSettings.theme();
            enterImmersivePortrait();
            trackballInterpreter = MainReferenceHome.trackballInterpreter(themeTokens);
            designShell = null;
            log("Theme selected: " + appSettings.theme().displayName() + ".");
        }
        appSettingsStore.save(appSettings);
        if (settingsShellView != null) {
            settingsShellView.setAppSettings(appSettings);
        }
    }

    private void handleSettingsToolProfilesChanged(ToolProfileSet profileSet) {
        toolProfileState = toolProfileState.withProfileSet(profileSet);
        toolProfileStore.save(toolProfileState.profileSet());
        updateToolControlLabel();
        renderCommandPads();
        log("Tool profiles updated.");
    }

    private void handleSettingsCommandPadsChanged(CommandPadProfileSet profileSet) {
        commandPadController.setProfiles(profileSet);
        renderCommandPads();
        log("Command pads updated for Settings preview.");
    }

    private void addExtractedMainControls() {
        connectionStatusView = MainReferenceHome.addDynamicReferenceChrome(this, themeTokens, designShell);
        hostToggleOverlayView = MainReferenceHome.addHostToggleOverlay(this, themeTokens, designShell);
        updateHostToggleOverlayState();
        commandPadController.addControls(this, themeTokens, designShell,
                toolProfileState.selectedProfileId(), fnState.isActive());

        if (ReleaseFeatureFlags.SHOW_TOOL_SWITCHER) {
            toolControlView = new ControlButtonView(this, themeTokens,
                    MainReferenceHome.toolButtonBounds(themeTokens),
                    toolProfileState.buttonTitle(), "", ControlButtonView.ICON_REFRESH);
            designShell.addView(toolControlView);
        } else {
            toolControlView = null;
        }
        designShell.addView(new ControlButtonView(this, themeTokens, MainReferenceHome.settingsButtonBounds(themeTokens), "", "", ControlButtonView.ICON_GEAR));
        MainReferenceHome.addTimeBatteryChrome(this, themeTokens, designShell);

        designShell.addView(new DraftChromeView(this, themeTokens, MainReferenceHome.draftChromeBounds(themeTokens)));
        View draftFocusHotspot = new DraftHotspotView(this, MainReferenceHome.draftFocusBounds(themeTokens));
        draftFocusHotspot.setOnClickListener(v -> draft.focusDraftInput());
        designShell.addView(draftFocusHotspot);

        if (MainReferenceHome.usesBakedTrackballControls(themeTokens)) {
            holdControlView = null;
            holdLockIndicatorView = null;
            modeControlView = null;
        } else {
            holdControlView = new ControlButtonView(this, themeTokens, MainReferenceHome.holdButtonBounds(themeTokens), "Hold", "Drag", ControlButtonView.ICON_HOLD);
            designShell.addView(holdControlView);
            holdLockIndicatorView = new HoldLockIndicatorView(
                    this,
                    themeTokens,
                    MainReferenceHome.holdLockIndicatorBounds(themeTokens));
            designShell.addView(holdLockIndicatorView);
            modeControlView = new ControlButtonView(this, themeTokens, MainReferenceHome.modeButtonBounds(themeTokens), "Mode", "Move", ControlButtonView.ICON_MODE);
            designShell.addView(modeControlView);
        }

        sendControlView = new ControlButtonView(this, themeTokens,
                MainReferenceHome.sendButtonBounds(themeTokens), "Send", "", ControlButtonView.ICON_SEND, true);
        designShell.addView(sendControlView);

        fnControlView = KeyboardDeckMainControls.addControls(
                this,
                themeTokens,
                designShell,
                activeHostProfileId, keyboardDeckController.profile());
        renderHoldState();
        renderFnState();
    }

    private void cycleTool() {
        toolProfileState = toolProfileState.cycleNext();
        updateToolControlLabel();
        renderCommandPads();
        log("Tool switched.");
    }

    private void updateToolControlLabel() {
        if (toolControlView != null) {
            toolControlView.setTitleText(toolProfileState.buttonTitle());
        }
    }

    private String loadActiveHostProfileId() {
        String stored = getSharedPreferences(MAIN_HOST_PREFS, MODE_PRIVATE)
                .getString(KEY_ACTIVE_HOST_PROFILE_ID, HostProfileDefaults.MACOS_ID);
        String safeId = HostProfileDefaults.forId(stored).id();
        if (HostProfileDefaults.WINDOWS_ID.equals(safeId)) {
            return HostProfileDefaults.WINDOWS_ID;
        }
        return HostProfileDefaults.MACOS_ID;
    }

    private void saveActiveHostProfileId() {
        getSharedPreferences(MAIN_HOST_PREFS, MODE_PRIVATE)
                .edit()
                .putString(KEY_ACTIVE_HOST_PROFILE_ID, activeHostProfileId)
                .apply();
    }

    private void applyActiveHostKeyboardProfile() {
        keyboardDeckController.setProfile(new KeyboardDeckStore(this, activeHostProfileId).load());
        sideKey = new SideKeyStore(this, HostProfileDefaults.WINDOWS_ID.equals(activeHostProfileId))
                .load(keyboardDeckController.profile());
    }

    private void selectHostProfile(boolean windows) {
        String next = windows ? HostProfileDefaults.WINDOWS_ID : HostProfileDefaults.MACOS_ID;
        if (next.equals(activeHostProfileId)) {
            return;
        }
        releasePointerBeforeDisconnect();
        cancelKeyboardInput();
        activeHostProfileId = next;
        saveActiveHostProfileId();
        applyActiveHostKeyboardProfile();
        rebuildMainSurfacePreservingDraft();
        performMainHaptic(HapticFeedbackConstants.CLOCK_TICK);
        log("Host key preset switched to " + activeHostButtonLabel() + ".");
    }

    private void rebuildMainSurfacePreservingDraft() {
        setContentView(buildUi());
        if (hidConnectionManager != null) {
            renderConnectionState(hidConnectionManager.connectionState());
        }
        enterImmersivePortrait();
    }

    private void updateHostToggleOverlayState() {
        if (hostToggleOverlayView != null) {
            hostToggleOverlayView.setHostMode(
                    HostProfileDefaults.WINDOWS_ID.equals(activeHostProfileId));
        }
    }

    private String activeHostButtonLabel() {
        return HostProfileDefaults.WINDOWS_ID.equals(activeHostProfileId) ? "Win" : "Mac";
    }

    private void startFnLayer(long nowMs) {
        fnState.press(nowMs);
        renderFnState();
    }

    private void finishFnLayer(long nowMs) {
        fnState.release(nowMs);
        renderFnState();
    }

    private void cancelFnLayer() {
        fnState.cancel();
        renderFnState();
    }

    private void handleKeyboardDeckKey(KeyboardDeckLayout.Entry entry, KeyboardDeckSlot requestedSlot) {
        if (entry.key() == KeyboardDeckLayout.Key.FN) {
            return;
        }
        KeyboardDeckMainController.Action action = keyboardDeckController.actionFor(
                entry, requestedSlot, fnState.isActive(), canSendReportsNow);
        if (action.shouldSend()) {
            enqueueKeyboard(action.typesText(), sequence ->
                    action.send(textTyper, sequence, (label, mod, usage) ->
                            sequence.shortcut(mod, usage)).ok(), false);
        }
        if (fnState.isMomentary()) {
            cancelFnLayer();
        }
    }

    private void handleCommandPad(int index) {
        CommandPadMainController.Action action = commandPadController.actionFor(index,
                toolProfileState.selectedProfileId(), toolProfileState.currentDisplayName(),
                fnState.isActive(), canSendReportsNow);
        if (!action.shouldSend()) {
            return;
        }
        // Draft edits stay on the UI thread and are only cleared after success.
        enqueueKeyboard(true, sequence -> action.send(textTyper, sequence, null).ok(),
                action.clearDraftBefore());
        if (fnState.isMomentary()) {
            cancelFnLayer();
        }
    }

    private void renderFnState() {
        boolean active = fnState.isActive();
        KeyboardDeckMainControls.renderLayer(designShell, activeHostProfileId, keyboardDeckController.profile(), active);
        if (fnControlView != null) {
            fnControlView.setSelectedVisual(active);
            fnControlView.setSubtitleText(active ? fnState.mode().label() : "");
        }
        renderCommandPads();
    }

    private void renderCommandPads() {
        commandPadController.render(toolProfileState.selectedProfileId(), fnState.isActive());
    }

    private void initHidProfile() {
        if (!hasBluetoothConnectPermission()) {
            log("Missing BLUETOOTH_CONNECT permission.");
            hidConnectionManager.reportPermissionRequired("Bluetooth Connect permission is required to register HID.");
            requestBluetoothPermissionsIfNeeded();
            return;
        }
        HidForegroundService.start(this, ConnectionState.requestingProfile());
        hidConnectionManager.requestProfileProxy();
    }

    private void refreshBondedDevices() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            runOnUiThread(this::refreshBondedDevices);
            return;
        }
        if (!hasBluetoothConnectPermission()) {
            log("Missing BLUETOOTH_CONNECT permission.");
            hidConnectionManager.reportPermissionRequired("Bluetooth Connect permission is required to read bonded hosts.");
            return;
        }
        if (bluetoothAdapter == null) {
            log("No Bluetooth adapter.");
            return;
        }
        Set<BluetoothDevice> bondedDevices;
        try {
            bondedDevices = bluetoothAdapter.getBondedDevices();
        } catch (SecurityException denied) {
            hidConnectionManager.reportPermissionRequired("Bluetooth Connect permission is required to read bonded hosts.");
            return;
        }
        if (bondedDevices == null || bondedDevices.isEmpty()) {
            log("No bonded devices. Pair from system Bluetooth settings first.");
            return;
        }
        autoConnectPreferredHost(new ArrayList<>(bondedDevices));
    }

    private void autoConnectPreferredHost(List<BluetoothDevice> devices) {
        if (autoConnectAttempted || hidConnectionManager == null) {
            return;
        }
        if (isHostPairingAutoConnectHoldActive()) {
            autoConnectAttempted = true;
            log("Auto connect paused during host pairing window.");
            return;
        }
        ConnectionDiagnostics diagnostics = hidConnectionManager.diagnostics();
        if (!diagnostics.profileReady() || !diagnostics.appRegistered() || diagnostics.hasActiveHost()) {
            return;
        }
        if (pairNewHostFlowPending) return;
        BluetoothDevice preferredHost = hosts.preferredHost(devices, activeHostProfileId);
        if (preferredHost == null) {
            return;
        }
        autoConnectAttempted = true;
        hosts.endPairing();
        if (hosts.requiresHostInitiatedHid(preferredHost)) {
            log("Host must initiate the HID connection.");
            return;
        }
        log("Auto connecting preferred HID host.");
        hidConnectionManager.connectHost(preferredHost);
    }

    private void connectBondedHost(String address) {
        BluetoothDevice device = hosts.bondedHostWithAddress(address);
        if (device == null) {
            Toast.makeText(this, words.label("Paired host not found"), Toast.LENGTH_SHORT).show();
            log("Selected host is not paired.");
            return;
        }
        ConnectionState state = hidConnectionManager == null ? null : hidConnectionManager.connectionState();
        if (state != null && state.kind() == ConnectionState.Kind.CONNECTING) {
            Toast.makeText(this, words.label("HID connection is still starting"), Toast.LENGTH_SHORT).show();
            log("Connection already in progress.");
            refreshSettingsDeviceState();
            return;
        }
        if (hosts.requiresHostInitiatedHid(device)) {
            startHostInitiatedHidFlow();
            refreshSettingsDeviceState();
            return;
        }
        BluetoothDevice activeHost = hidConnectionManager == null ? null : hidConnectionManager.hostDevice();
        if (activeHost != null && !hosts.sameAddress(activeHost, address)) {
            pendingSwitchHostAddress = address;
            hosts.endPairing();
            autoConnectAttempted = true;
            Toast.makeText(this, words.label("Switching HID host"), Toast.LENGTH_SHORT).show();
            log("Switching HID host.");
            disconnectHost();
            refreshSettingsDeviceState();
            return;
        }
        hosts.endPairing();
        autoConnectAttempted = true;
        log("Connecting selected HID host.");
        hostPairingAutoConnectHoldUntilMs = 0L;
        hidConnectionManager.connectHost(device);
    }

    private void startHostInitiatedHidFlow() {
        Toast.makeText(this, words.label("Pair or connect from the host Bluetooth menu"), Toast.LENGTH_LONG).show();
        prepareForHostPairingAndRequestDiscoverable("host-initiated");
    }

    private void prepareForHostPairingAndRequestDiscoverable(String reason) {
        long now = System.currentTimeMillis();
        if (now - lastHostPairingFlowAtMs < HOST_PAIRING_FLOW_DEBOUNCE_MS) {
            log("Pairing flow ignored while discoverable request is still settling ("
                    + reason + ").");
            return;
        }
        lastHostPairingFlowAtMs = now;
        hostPairingAutoConnectHoldUntilMs = now + HOST_PAIRING_AUTO_CONNECT_HOLD_MS;
        hosts.endPairing();
        autoConnectAttempted = true;
        pendingSwitchHostAddress = null;
        BluetoothDevice activeHost = hidConnectionManager == null ? null : hidConnectionManager.hostDevice();
        if (activeHost != null) {
            log("Disconnecting active HID host before pairing.");
            disconnectHost();
        }
        requestPhoneDiscoverable();
    }

    private void continuePendingHostSwitch(ConnectionState state) {
        if (pendingSwitchHostAddress == null
                || state == null
                || state.kind() != ConnectionState.Kind.DISCONNECTED) {
            return;
        }
        String detail = state.detail() == null ? "" : state.detail();
        if (detail.startsWith("Disconnecting ")) {
            return;
        }
        String address = pendingSwitchHostAddress;
        pendingSwitchHostAddress = null;
        BluetoothDevice device = hosts.bondedHostWithAddress(address);
        if (device == null) {
            log("Pending HID host switch target disappeared.");
            refreshSettingsDeviceState();
            return;
        }
        autoConnectAttempted = true;
        hosts.endPairing();
        log("Continuing HID host switch.");
        hidConnectionManager.connectHost(device);
    }

    private void disconnectBondedHost(String address) {
        BluetoothDevice host = hidConnectionManager == null ? null : hidConnectionManager.hostDevice();
        if (host == null || !hosts.sameAddress(host, address)) {
            log("Selected host is not active.");
            return;
        }
        disconnectHost();
    }

    private void disconnectHost() {
        releasePointerBeforeDisconnect();
        BluetoothDevice previous = hidConnectionManager.hostDevice();
        keyboardSender.disconnect(() -> {
            if (previous != null && previous.equals(hidConnectionManager.hostDevice())) {
                hidConnectionManager.disconnectHost();
            } else {
                renderConnectionState(hidConnectionManager.connectionState());
            }
        });
    }

    private void reconnectLastHost() {
        BluetoothDevice lastHost = hidConnectionManager == null ? null : hidConnectionManager.lastHostDevice();
        if (lastHost != null && hosts.requiresHostInitiatedHid(lastHost)) {
            startHostInitiatedHidFlow();
            return;
        }
        hostPairingAutoConnectHoldUntilMs = 0L;
        hidConnectionManager.reconnectLastHost();
    }

    private boolean isHostPairingAutoConnectHoldActive() {
        return hostPairingAutoConnectHoldUntilMs > System.currentTimeMillis();
    }

    private void ensureHidRegisteredForHostPairing(String reason) {
        if (hidConnectionManager == null || !hasBluetoothConnectPermission()) {
            return;
        }
        ConnectionDiagnostics diagnostics = hidConnectionManager.diagnostics();
        if (diagnostics == null || diagnostics.appRegistered()) {
            return;
        }
        log("Re-registering HID app during host pairing window (" + reason + ").");
        scheduleHidProfileInit();
    }

    private void requestPhoneDiscoverable() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, words.label("Bluetooth unavailable"), Toast.LENGTH_SHORT).show();
            log("Cannot request discoverable mode: no Bluetooth adapter.");
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE)
                != PackageManager.PERMISSION_GRANTED) {
            log("Bluetooth advertise permission required for discoverable mode.");
            requestBluetoothPermissionsIfNeeded();
            return;
        }
        Intent intent = new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE);
        intent.putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120);
        try {
            startActivity(intent);
            log("Requested Bluetooth discoverable mode for pairing.");
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, words.label("Open Bluetooth settings to pair"), Toast.LENGTH_SHORT).show();
            openBluetoothPairingSettings();
        } catch (SecurityException e) {
            Toast.makeText(this, words.label("Bluetooth permission needed"), Toast.LENGTH_SHORT).show();
            log("Discoverable request denied.");
            requestBluetoothPermissionsIfNeeded();
        } catch (RuntimeException e) {
            Toast.makeText(this, words.label("Open Bluetooth settings to pair"), Toast.LENGTH_SHORT).show();
            log("Cannot launch discoverable request.");
            openBluetoothPairingSettings();
        }
    }

    private void startPairNewHostFlow() {
        pairNewHostFlowPending = true;
        hosts.beginPairing();
        autoConnectAttempted = false;
        Toast.makeText(this, words.label("Pair from system Bluetooth, then return to Viboard."), Toast.LENGTH_LONG).show();
        openBluetoothPairingSettings();
    }

    private void openBluetoothPairingSettings() {
        Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
        try {
            startActivity(intent);
            log("Opened Bluetooth settings for a new host.");
        } catch (ActivityNotFoundException e) {
            pairNewHostFlowPending = false;
            hosts.endPairing();
            Toast.makeText(this, words.label("Bluetooth settings unavailable"), Toast.LENGTH_SHORT).show();
            log("Bluetooth settings activity unavailable.");
        }
    }

    private void cancelKeyboardInput() {
        keyboardSender.queue().cancel();
        draft.render();
    }

    private void enqueueKeyboard(boolean text, KeyboardSendQueue.Operation operation, boolean clearAfter) {
        enqueueKeyboard(text, operation, clearAfter, null);
    }

    private void enqueueKeyboard(boolean text, KeyboardSendQueue.Operation operation, boolean clearAfter,
            String successHint) {
        long revision = draft.revision();
        boolean accepted = keyboardSender.queue().submit(text, operation, ok -> {
            recordKeyboardReport(text ? "text" : "shortcut", ok);
            if (ok && clearAfter) draft.clearIfUnchanged(revision);
            if (!ok) Toast.makeText(this, words.get(R.string.send_failed), Toast.LENGTH_SHORT).show();
            else if (successHint != null) Toast.makeText(this, successHint, Toast.LENGTH_SHORT).show();
            draft.render();
        });
        if (!accepted) {
            Toast.makeText(this, words.get(R.string.send_unavailable), Toast.LENGTH_SHORT).show();
        } else if (text) {
            draft.render();
        }
    }

    private void sendDraft() {
        if (keyboardSender.queue().typing()) {
            cancelKeyboardInput();
            return;
        }
        draft.requestSend(this::sendConfirmedDraft);
    }

    private void sendConfirmedDraft(DraftSendState state) {
        if (state.plan().method() == TextSendMethod.TYPE) {
            performMainHaptic(HapticFeedbackConstants.CLOCK_TICK);
            enqueueKeyboard(true, sequence -> textTyper.type(state.text(), sequence),
                    draft.clearAfterSend());
            return;
        }
        if (state.plan().method() == TextSendMethod.PASTE_SHORTCUT_ONLY) {
            KeyboardDeckAction paste = keyboardDeckController.profile().actionFor(
                    KeyboardDeckDefaults.KEY_PASTE,
                    KeyboardDeckSlot.NORMAL);
            enqueueKeyboard(false, sequence -> sequence.shortcut(paste.modifier(), paste.usage()), false);
        }
    }

    private void rejectPointerPress() {
        performMainHaptic(HapticFeedbackConstants.REJECT);
        Toast.makeText(this, words.get(R.string.typing_pointer_blocked), Toast.LENGTH_SHORT).show();
    }

    private void renderHoldState() {
        renderTrackballMode();
        if (holdControlView == null) {
            return;
        }
        if (holdLockIndicatorView != null) {
            holdLockIndicatorView.setLocked(canSendReportsNow && holdState.isLocked());
        }
        if (!canSendReportsNow) {
            holdControlView.setSelectedVisual(false);
            holdControlView.setEnabled(true);
            holdControlView.setDegradedVisual(false);
            holdControlView.setSubtitleText(currentUnavailableControlSubtitle);
            return;
        }
        holdControlView.setSelectedVisual(holdState.isMouseDown());
        if (holdState.isLocked()) {
            holdControlView.setSubtitleText("Locked");
        } else if (holdState.isMomentary()) {
            holdControlView.setSubtitleText("Down");
        } else {
            holdControlView.setSubtitleText("Drag");
        }
    }

    private void renderTrackballMode() {
        if (modeControlView == null || designShell == null) {
            return;
        }
        boolean locked = modeMoveState.isLocked();
        designShell.setEdgeMode(locked, holdState.isMouseDown());
        modeControlView.setIconKind(locked ? ControlButtonView.ICON_LOCK
                : sideKey.middle ? ControlButtonView.ICON_MIDDLE : ControlButtonView.ICON_MODE);
        modeControlView.setTitleText(words.get(locked ? R.string.side_locked
                : sideKey.middle ? R.string.side_middle : R.string.side_input));
        modeControlView.setSubtitleText(words.get(locked ? R.string.side_exit : R.string.side_hold));
        modeControlView.setSelectedVisual(locked);
    }

    private void resetHoldStateSilently() {
        holdState.reset();
        modeMoveState.reset();
        renderHoldState();
    }

    private void releasePointerBeforeDisconnect() {
        pointer.release();
        trackballModeState.cancelGesture();
        if (designShell != null) designShell.cancelHostTouches();
        renderHoldState();
    }

    private boolean handleHoldAction(HoldState.Action action) {
        boolean ok = pointer.hold(action);
        if (ok && action.kind() != HoldState.Action.Kind.NONE) {
            performMainHaptic(action.kind() == HoldState.Action.Kind.LOCK_LEFT
                    ? HapticFeedbackConstants.LONG_PRESS : HapticFeedbackConstants.CLOCK_TICK);
        }
        renderHoldState();
        return ok;
    }

    private void performMainHaptic(int feedbackConstant) {
        if (designShell != null) {
            designShell.performHapticFeedback(feedbackConstant);
        }
    }

    private void runTestKeyA() {
        if (!keyboardSender.queue().submit(false, sequence -> sequence.shortcut(0, HidUsage.KEY_A),
                ok -> {
                    recordKeyboardReport("test", ok);
                    draft.render();
                    recordTestResult("Test Key A", ok, "send=" + ok);
                })) {
            recordTestResult("Test Key A", false, "unavailable");
        }
    }

    private void runTestClick() {
        boolean ok = pointer.click(HidMouseSender.BUTTON_LEFT);
        recordTestResult("Test Click", ok, "send=" + ok);
    }

    private void runTestMove() {
        boolean ok = pointer.move(40, 0, 0, 0);
        recordTestResult("Test Move", ok, "send=" + ok);
    }

    private boolean sendMouseReport(int dx, int dy, int wheel, int buttons) {
        if (!hidConnectionManager.canSend(false)) return false;
        boolean ok;
        try {
            ok = mouseSender.send(hidConnectionManager.hidDevice(), hidConnectionManager.hostDevice(),
                    dx, dy, wheel, buttons);
        } catch (SecurityException revoked) {
            ok = false;
        }
        deviceStatus.mouse("dx=" + dx + " dy=" + dy + " wheel=" + wheel + " buttons=" + buttons, ok);
        refreshSettingsDeviceState();
        return ok;
    }

    private void renderConnectionState(ConnectionState state) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            runOnUiThread(() -> renderConnectionState(state));
            return;
        }
        if (isDestroyed()) return;
        boolean canSendReports = state.canSendReports();
        BluetoothDevice target = canSendReports ? hidConnectionManager.hostDevice() : null;
        boolean linkChanged = keyboardSender.update(canSendReports ? hidConnectionManager.hidDevice() : null,
                target);
        if (linkChanged || canSendReportsNow != canSendReports) {
            pointer.unavailable();
            trackballModeState.cancelGesture();
            if (designShell != null) designShell.cancelHostTouches();
            draft.connectionChanged(target, target == null ? "" : hosts.safeDeviceName(target));
        }
        canSendReportsNow = canSendReports;
        currentUnavailableControlSubtitle = unavailableControlSubtitle(state);
        if (canSendReports) pointer.flush();
        refreshSettingsDeviceState();
        updateHostToggleOverlayState();
        if (connectionStatusView != null) {
            connectionStatusView.setConnectionState(words.label(state.title()), canSendReports);
        }
        commandPadController.setSendReady(canSendReports);
        renderCommandPads();
        if (holdControlView != null) {
            holdControlView.setEnabled(true);
            holdControlView.setDegradedVisual(false);
            renderHoldState();
        }
        draft.render();
        syncForegroundService(state);
        boolean needsPairing = state.kind() == ConnectionState.Kind.REGISTERED
                || state.kind() == ConnectionState.Kind.DISCONNECTED;
        if (designShell != null) designShell.setPairingHint(needsPairing && firstUse.unseen());
        updateFirstUse();
    }

    private String unavailableControlSubtitle(ConnectionState state) {
        if (state == null || state.canSendReports()) {
            return "";
        }
        switch (state.kind()) {
            case REQUESTING_PROFILE:
            case PROFILE_READY:
            case REGISTERED:
            case CONNECTING:
                return "Connecting";
            default:
                return "Offline";
        }
    }

    private void syncForegroundService(ConnectionState state) {
        if (shouldRunForegroundService(state)) {
            HidForegroundService.start(this, state);
        } else {
            HidForegroundService.stop(this);
        }
    }

    private boolean shouldRunForegroundService(ConnectionState state) {
        if (state == null) {
            return false;
        }
        switch (state.kind()) {
            case REQUESTING_PROFILE:
            case PROFILE_READY:
            case REGISTERED:
            case CONNECTING:
            case CONNECTED:
                return true;
            default:
                return false;
        }
    }

    private void recordKeyboardReport(String label, boolean ok) {
        deviceStatus.keyboard(label, ok);
        refreshSettingsDeviceState();
    }

    private void recordTestResult(String action, boolean ok, String detail) {
        testResultLog.record(action, ok, System.currentTimeMillis(), detail);
    }

    private void refreshSettingsDeviceState() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            runOnUiThread(this::refreshSettingsDeviceState);
        } else if (settingsShellView != null && hidConnectionManager != null) {
            deviceStatus.render(settingsShellView, hidConnectionManager, activeHostProfileId);
        }
    }

    private void enterImmersivePortrait() {
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(params);
        }
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | (themeTokens == ThemeTokens.hardwareDark() ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR));
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enterImmersivePortrait();
            updateFirstUse();
            ConnectionDiagnostics diagnostics = hidConnectionManager == null
                    ? null
                    : hidConnectionManager.diagnostics();
            if (diagnostics != null
                    && diagnostics.profileReady()
                    && !diagnostics.appRegistered()
                    && hasBluetoothConnectPermission()) {
                scheduleHidProfileInit();
            }
        }
    }

    private void requestBluetoothPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            refreshBondedDevices();
            scheduleHidProfileInit();
            return;
        }
        List<String> missing = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            missing.add(Manifest.permission.BLUETOOTH_CONNECT);
        }
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            missing.add(Manifest.permission.BLUETOOTH_SCAN);
        }
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
            missing.add(Manifest.permission.BLUETOOTH_ADVERTISE);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            missing.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (!missing.isEmpty()) {
            List<String> requiredMissing = new ArrayList<>();
            for (String permission : missing) {
                if (BluetoothPermissionPolicy.isRequiredBluetoothPermission(permission)) {
                    requiredMissing.add(permission);
                }
            }
            if (!requiredMissing.isEmpty()) {
                hidConnectionManager.reportPermissionRequired(BluetoothPermissionPolicy.summary(requiredMissing));
            }
            requestPermissions(missing.toArray(new String[0]), REQUEST_BLUETOOTH_PERMISSIONS);
        } else {
            log("Bluetooth runtime permissions already granted.");
            refreshBondedDevices();
            scheduleHidProfileInit();
        }
    }

    private void scheduleHidProfileInit() {
        if (designShell == null) {
            initHidProfile();
            return;
        }
        designShell.postDelayed(this::initHidProfile, 300);
    }

    private boolean hasBluetoothConnectPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                || checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }

    private static void log(String message) {
        if (ReleaseFeatureFlags.DEBUG_LOGGING) {
            Log.d(LOG_TAG, message);
        }
    }
}
