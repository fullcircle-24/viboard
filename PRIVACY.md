# Viboard privacy notes

Viboard sends keyboard and mouse reports to the connected Bluetooth host. Check which host is active and which application has focus before sending text or a command. Some command presets also send Enter.

## Permissions and connections

Viboard requests Bluetooth permissions for pairing and HID connections. Android may request notification permission for the foreground service. Its status notification omits the host name and Bluetooth address.

The Dictate button sends a shortcut to the computer. Viboard does not request microphone access, record speech or transmit audio.

The app does not request Internet access or include analytics or telemetry. No desktop companion is required.

## Data on the phone

- The app saves whether you acknowledged Quick start so it can skip the guide on later connections.
- Language, theme, trackball preferences and per-host keyboard assignments, including the dictation shortcut, are saved locally. The trackball trial only moves the phone preview unless you explicitly enable computer pointer movement. Command Pad edits apply to the current session.
- Drafts stay in memory while the current app screen is alive, including across a disconnect or a visit to Settings. If the destination changes or the draft was started offline, Viboard asks before sending it. Tap the clear button to discard the draft.
- Pending keyboard commands belong to one Bluetooth connection. Stopping a send or losing the connection discards pending input. Characters already received by the host cannot be recalled. Viboard does not write a shortcut history or a last-key file. It does not log drafts, pressed keys, host names or Bluetooth addresses to logcat.
- The Device screen can display paired devices and the type and status of the last HID report from memory. Take care when sharing screenshots.
- Android manages Bluetooth pairings separately from Viboard's settings. To remove a pairing, use Android's Bluetooth settings.

Earlier development builds could store the last shortcut locally. Installing this build over one of those builds does not erase existing app data. Clearing app storage also deletes saved preferences and key assignments.
