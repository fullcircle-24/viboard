<img align="right" width="82" alt="Viboard" src="docs/images/viboard.svg">

# Viboard

[简体中文](README.zh-CN.md) · [Install](#install) · [Controls](#controls) · [Privacy](PRIVACY.md)

**Dictate a prompt, move the pointer and press Enter without going back to your desk.**

Viboard turns an Android phone into a Bluetooth remote for desktop dictation. Tap **Dictate** to trigger the shortcut on your computer, speak through the computer’s mic or headset, then check the text and tap Enter. Use the trackball to select the next field in Claude Code, Codex, Cursor or any other app.

<p align="center">
  <img src="docs/images/home-en.webp" width="29%" alt="Viboard in the dark theme with the trackball, Dictate and Enter keys">
  <img src="docs/images/keys-en.webp" width="29%" alt="Windows dictation shortcut set to Right Alt">
  <img src="docs/images/trackball-en.webp" width="29%" alt="Trackball preview with sensitivity, acceleration, damping and haptics">
</p>

*Home, dictation shortcut and trackball preview on the Android emulator. [See the connected phone in the Chinese guide](README.zh-CN.md).*

Use your computer’s existing dictation app for English, Chinese or any language it supports. The phone sends Bluetooth HID input and needs no Viboard desktop client. Stay within Bluetooth range and keep the screen in sight.

## Install

**This public beta is distributed as source.** Build the debug APK locally. There is no official APK download for this version.

You need Android 9 or later with the **Bluetooth HID Device** profile, plus a computer that accepts Bluetooth keyboards and mice. On the tested OnePlus LE2120 running Android 11 (LE2120_11_A.21), the HID Device service was disabled. Normal Bluetooth pairing can still work on such a phone.

Install Git, Bash, `zip`, JDK 17+ and Android SDK command-line tools. Set `JAVA_HOME` and `ANDROID_HOME` and add `sdkmanager` and `adb` to your PATH. Enable USB debugging on the phone, connect it and approve the computer when prompted.

```bash
git clone https://github.com/fullcircle-24/viboard.git
cd viboard
sdkmanager "platforms;android-36" "build-tools;36.1.0" "platform-tools"
bash scripts/build-apk.sh --check
adb install -r build/viboard-debug.apk
```

The USB cable is only needed for installation. See [build and signing notes](docs/BUILD.md) for SDK selection, checks and updates.

## Check the Bluetooth input connection

On some **Redmi and REDMAGIC** phones, open the phone’s **Bluetooth settings → paired computer → device details** after pairing. Under **Use for**, turn on **Input device** and check that it is connected. A connection for calls or media audio alone won’t carry keyboard and mouse input. Labels vary by Android build. If there is no separate switch, look for **HID connected** in Viboard.

The **Dictate** key sends a shortcut. Viboard does not record or stream your voice. If you use a Bluetooth headset, pair it with the computer and select it as the computer’s microphone.

## Try your first prompt

1. **Pair.** Open Viboard, allow Bluetooth access and tap **Settings → Device → Make discoverable**. Within 120 seconds, add the phone in the computer’s Bluetooth settings. Return to Viboard. If it hasn’t connected, choose **Paired computers → Connect HID** for the right computer. Wait for **HID connected**.
2. **Match the shortcut.** Choose **Win** or **Mac** on the home screen. This selects key mappings. To change computers, use **Device**. Open **Settings → Keys → Dictation shortcut → Mic · Tap**. If your dictation app toggles on Right Alt, select **Right Alt** here too.
3. **Try a blank document.** Slide on the ball and tap to place the cursor. Tap **Dictate**, wait for the computer’s dictation indicator and say “Summarize the changes in this branch.” Stop dictation as usual. Check the text on the computer, then press **Enter**. In a chat app Enter may submit immediately.

**If your app uses push-to-talk**, choose the same shortcut in **Settings → Keys → Hold to talk**. The home key changes to **Hold to talk**. Touch it to press the keys on the computer, speak into the computer’s mic or headset, then lift or slide off the button to release.

For example, if Sogou is set to Right Option, choose **Mac → Right Option**. To match the [default Claude Quick Write dictation shortcuts](https://support.claude.com/en/articles/18981055-use-quick-write-in-claude-desktop), choose **Right Command** on Mac or **Right Ctrl** in the Win preset for Windows or Linux X11. Check your desktop settings and avoid assigning the same shortcut to two apps.

Hold is off by default. Enabling it pauses tap and long press on that key and keeps FN available. Choose **Turn off hold** to restore your previous actions. Long press alone sends a single action when you lift your finger. Win and Mac settings are saved separately. Choose Left Option or Right Option on Mac, and Left Alt or Right Alt on Win. The computer can distinguish the two sides, so match the side your dictation app expects.

Quick start appears on the home screen after your first HID connection. Choose **Set dictation shortcut** to edit the active tap or hold shortcut. Reopen the guide from **Settings → Device → Quick start**.

## Controls

| Action | How to do it |
| --- | --- |
| Move, left-click, right-click | Slide on the ball, tap to click, or hold still for about 0.4 s and release when the ring fills. |
| Scroll | Swipe vertically on either scale beside the ball. |
| Drag or select | Slide from **Hold** onto the ball. Lift to release. Double-tap Hold or press it for 0.45 s to lock dragging. Tap again to release. |
| Middle-click or switch input language | Tap the key to the right of the ball. Choose its action under **Settings → Keys → Right of the ball**. |
| Zoom and switch desktops | Hold the right-side key for 0.45 s. Swipe up or down on a scale to zoom. Swipe inward from the left scale for the previous desktop or from the right for the next. Tap the locked key to exit. |
| Switch apps | **FN + Space** sends Alt+Tab on Windows or Cmd+Tab on Mac. |
| Tune movement | In **Settings → Trackball**, try sensitivity, acceleration, damping and haptics. **Move computer pointer** enables live movement for this visit. The preview sends no clicks. |
| Change appearance | Choose a theme and English, Chinese or the system language under **Settings → Display**. |

Viboard can’t read your computer’s focus or active input language. If `/` produces `、`, switch input on the computer or configure the right-side key to send its input shortcut. Check the computer’s language indicator before entering a slash command.

<details>
<summary>Keyboard shortcuts, command pads and drafts</summary>

- **Settings → Keys → Keyboard shortcuts** assigns a shortcut, text preset or Off to each fixed key for tap, FN and long press. Bindings persist. Under **Hold**, choose a single key or chord for any keyboard button except FN. The computer controls key repeat. The picker omits mouse and system actions. Old assignments of these types remain inactive until replaced. Tool profile switching and free-form layouts are unavailable.
- **Settings → Keys → Command pads** edits the four commands above the draft for this session. Some commands include Enter. Check before trying them in a terminal.
- Draft typing uses a US keyboard layout and printable ASCII. Use desktop dictation for Chinese and other Unicode text. Viboard asks before sending a draft started offline, sending to a different computer or typing tabs and line breaks. A Windows CRLF sends one Enter.
- Long commands take time. **Stop sending** discards queued keys, including Enter. Opening Settings, leaving the app or changing hosts also stops pending input. Text already typed stays on the computer. During a send you can move the pointer. Wait or stop before clicking or dragging.

</details>

<details>
<summary>Troubleshooting and shortcut details</summary>

- **HID timed out** means Android did not supply the HID Device service within 10 seconds. Viboard continues automatically if the service arrives later. If it persists, check whether the phone supports acting as a Bluetooth keyboard and mouse.
- If the phone was paired before HID was ready, remove the pairing on the computer and pair again with Viboard open. If more than one new host is found, select the intended one manually. **HID registered** alone does not mean the computer is connected.
- If speech doesn’t appear, first try the same shortcut on the computer’s keyboard. Confirm that the dictation app can hear the computer’s selected microphone. Connect a Bluetooth headset to the computer.
- Zoom uses Ctrl (Win) or Cmd (Mac) with US `=` and `-`, up to six steps per swipe. Desktop switching uses Win+Ctrl+Left/Right or Control+Left/Right on Mac. Results depend on the app, layout and host settings.
- For Windows Task View, assign Win+Tab to FN + Space. Early Windows presets matching the old Cmd+Tab mapping migrate to Alt+Tab once. Check any custom bindings that matched old defaults.

</details>

## Project

The app requests no Internet or microphone permission. See [privacy](PRIVACY.md), [artwork](ASSETS.md), [skin design](docs/home-skins.md) and the [layout roadmap](docs/future-flexible-layout-backlog.md). The [interaction spec](docs/zh/vibe-coding-remote-prd-interaction-spec.md) and [HID plan](docs/zh/android-bluetooth-hid-remote-tech-plan.md) are early design documents in Chinese.

Viboard’s own work is [MIT licensed](LICENSE). The keyboard and mouse report descriptor incorporates [WearMouse material under Apache 2.0](THIRD_PARTY_NOTICES.md).
