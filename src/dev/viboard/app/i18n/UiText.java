package dev.viboard.app.i18n;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

import dev.viboard.app.R;
import dev.viboard.app.bluetooth.ConnectionState;
import dev.viboard.app.settings.AppSettingsStore;

/** A per-screen resource context keeps the phone locale and user data intact. */
public final class UiText {
    private final Resources resources;
    private final boolean chinese;

    public interface Provider {
        UiText uiText();
    }

    public static UiText from(Context context) {
        return context instanceof Provider ? ((Provider) context).uiText() : new UiText(context);
    }

    public UiText(Context context) {
        this(context, new AppSettingsStore(context).load().language());
    }

    public UiText(Context context, AppLanguage selected) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        boolean system = selected != AppLanguage.CHINESE && selected != AppLanguage.ENGLISH;
        chinese = system ? "zh".equals(config.getLocales().get(0).getLanguage())
                : selected == AppLanguage.CHINESE;
        config.setLocale(chinese ? Locale.SIMPLIFIED_CHINESE : Locale.ENGLISH);
        resources = context.createConfigurationContext(config).getResources();
    }

    public boolean isChinese() { return chinese; }

    public String get(int id) {
        return resources.getString(id);
    }

    /** Only built-in captions go through this adapter. Never translate command payloads. */
    public String label(String caption) {
        if (caption == null) return "";
        if (!chinese) return caption;
        if (caption.startsWith("FN: ")) return "FN · " + label(caption.substring(4));
        if (caption.startsWith("N: ")) return get(R.string.tap) + " · " + label(caption.substring(3));
        switch (caption) {
            case "Plan": return get(R.string.label_plan);
            case "Review": return get(R.string.label_review);
            case "Compact": return get(R.string.label_compact);
            case "Status": return get(R.string.label_status);
            case "Model": return get(R.string.label_model);
            case "Perms": return get(R.string.label_perms);
            case "Diff": return get(R.string.label_diff);
            case "Config": return get(R.string.label_config);
            case "Send": return get(R.string.label_send);
            case "Hold": return get(R.string.label_hold);
            case "Mode": return get(R.string.label_mode);
            case "Drag": return get(R.string.label_drag);
            case "Move": return get(R.string.label_move);
            case "Down": return get(R.string.label_down);
            case "Locked": return get(R.string.label_locked);
            case "Connecting": return get(R.string.label_connecting);
            case "Offline": return get(R.string.label_offline);
            case "Copy": return get(R.string.label_copy);
            case "Paste": return get(R.string.label_paste);
            case "Cut": return get(R.string.label_cut);
            case "Plain": return get(R.string.label_plain);
            case "Delete": return get(R.string.label_delete);
            case "Space": return get(R.string.label_space);
            case "Dictate": return get(R.string.dictate);
            case "Hold to talk": return get(R.string.hold_to_talk);
            case "Mic": return get(R.string.label_mic);
            case "MIC": return get(R.string.label_mic_alt);
            case "Enter": return get(R.string.label_enter);
            case "Slash": return get(R.string.label_slash);
            case "Backslash": return get(R.string.label_backslash);
            case "Up": return get(R.string.label_up);
            case "Left": return get(R.string.label_left);
            case "Right": return get(R.string.label_right);
            case "Connected": return get(R.string.label_connected);
            case "Disconnected": return get(R.string.label_disconnected);
            case "No host": return get(R.string.label_no_host);
            case "HID idle": return get(R.string.label_hid_idle);
            case "Requesting HID profile": return get(R.string.label_requesting_hid_profile);
            case "HID profile ready": return get(R.string.label_hid_profile_ready);
            case "HID registered": return get(R.string.label_hid_registered);
            case "Disconnecting host": return get(R.string.disconnecting_host);
            case "Previous host still connected. Disconnect it and retry.": return get(R.string.switch_failed);
            case "Connection failed. Retry from Paired computers.": return get(R.string.join_failed);
            case "Connecting host": return get(R.string.label_connecting_host);
            case "HID connected": return get(R.string.label_hid_connected);
            case "HID disconnected": return get(R.string.label_hid_disconnected);
            case "Permission required": return get(R.string.label_permission_required);
            case "Permission denied": return get(R.string.label_permission_denied);
            case "Bluetooth off": return get(R.string.label_bluetooth_off);
            case "Bluetooth unavailable": return get(R.string.label_bluetooth_unavailable);
            case ConnectionState.PROFILE_TIMEOUT_TITLE: return get(R.string.label_profile_timeout);
            case "HID unsupported": return get(R.string.label_hid_unsupported);
            case "HID unavailable": return get(R.string.label_hid_unavailable);
            case "HID service ready": return get(R.string.label_hid_service_ready);
            case "Mac shortcuts": return get(R.string.label_mac_shortcuts);
            case "Windows shortcuts": return get(R.string.label_windows_shortcuts);
            case "Win shortcuts": return get(R.string.label_win_shortcuts);
            case "Online": return get(R.string.label_online);
            case "Waiting": return get(R.string.label_waiting);
            case "Ready": return get(R.string.label_ready);
            case "None": return get(R.string.label_none);
            case "Disabled": return get(R.string.label_disabled);
            case "Unassigned": return get(R.string.label_unassigned);
            case "Connect": return get(R.string.label_connect);
            case "Disconnect": return get(R.string.label_disconnect);
            case "Paired": return get(R.string.label_paired);
            case "Pair": return get(R.string.label_pair);
            case "Connect from host": return get(R.string.label_connect_from_host);
            case "Connect on host": return get(R.string.label_connect_on_host);
            case "Bluetooth permission needed": return get(R.string.label_bluetooth_permission_needed);
            case "Paired host not found": return get(R.string.label_paired_host_not_found);
            case "HID connection is still starting": return get(R.string.label_hid_connection_is_still_starting);
            case "Switching HID host": return get(R.string.label_switching_hid_host);
            case "Pair or connect from the host Bluetooth menu": return get(R.string.label_pair_or_connect_from_the_host_bluetooth_menu);
            case "Open Bluetooth settings to pair": return get(R.string.label_open_bluetooth_settings_to_pair);
            case "Pair from system Bluetooth, then return to Viboard.": return get(R.string.label_pair_from_system_bluetooth_then_return_to_viboard);
            case "Bluetooth settings unavailable": return get(R.string.label_bluetooth_settings_unavailable);
            case "Viboard HID active": return get(R.string.label_viboard_hid_active);
            case "Viboard HID connected": return get(R.string.label_viboard_hid_connected);
            case "Bluetooth HID is active.": return get(R.string.label_bluetooth_hid_is_active);
            case "Pair on host": return get(R.string.label_pair_on_host);
            case "Connect HID": return get(R.string.label_connect_hid);
            case "Win/Linux shortcuts": return get(R.string.label_win_linux_shortcuts);
            case "Not connected": return get(R.string.label_not_connected);
            case "Hold to drag": return get(R.string.label_hold_to_drag);
            case "No device": return get(R.string.label_no_device);
            case "Left Alt": return get(R.string.label_left_alt);
            case "Right Alt": return get(R.string.label_right_alt);
            case "Left Option": return get(R.string.label_left) + " Option";
            case "No host paired": return get(R.string.label_no_host_paired);
            case "Unknown host": return get(R.string.label_unknown_host);
            case "Keyboard · Sent": return get(R.string.label_keyboard_sent);
            case "Mouse · Sent": return get(R.string.label_mouse_sent);
            case "Keyboard · Failed": return get(R.string.label_keyboard_failed);
            case "Mouse · Failed": return get(R.string.label_mouse_failed);
            case "HID not connected": return get(R.string.label_hid_not_connected);
            case "Keyboard + mouse online": return get(R.string.label_keyboard_mouse_online);
            default:
                if (caption.startsWith("Right ") || caption.contains("+Right ")
                        || caption.startsWith("Left ") || caption.contains("+Left ")) {
                    return caption.replace("Right ", get(R.string.label_right) + " ")
                            .replace("Left ", get(R.string.label_left) + " ");
                }
                return caption;
        }
    }
}
