<img align="right" width="82" alt="Viboard" src="docs/images/viboard.svg">

# Viboard

[简体中文](README.zh-CN.md) · [Install](#install) · [Hold to talk](#hold-to-talk) · [Quick Write](#claude-quick-write) · [Controls](#controls) · [Privacy](PRIVACY.md)

**Dictate a prompt, move the pointer and press Enter without going back to your desk.**

Viboard turns your Android phone into a Bluetooth remote for your computer. Slide your thumb over the trackball to put the cursor in Claude Code, Codex or Cursor. Use the mic key to start dictation, check the text on your screen and tap Enter.

Speak into your computer’s mic or a headset paired with it. The phone sends shortcuts and mouse input over Bluetooth. No Viboard desktop client is required.

**[Download Android APK · v0.1.0-beta.1](https://github.com/fullcircle-24/viboard/releases/download/v0.1.0-beta.1/Viboard-0.1.0-beta.1.apk)** · [Release notes and SHA-256](https://github.com/fullcircle-24/viboard/releases/tag/v0.1.0-beta.1)

<p align="center">
  <img src="docs/images/home-en.webp" width="29%" alt="Viboard home with a trackball, Hold to talk and Enter">
  <img src="docs/images/keys-en.webp" width="29%" alt="Mac key settings with Hold to talk assigned to Right Command">
  <img src="docs/images/hold-en.webp" width="29%" alt="Hold to talk shortcuts with Right Command selected">
</p>

*Android emulator with the Mac preset. To get the Hold to talk key shown here, choose a shortcut in Settings → Keys → Hold to talk. [See the Windows example](README.zh-CN.md).*

## Install

[Download the signed beta APK](https://github.com/fullcircle-24/viboard/releases/download/v0.1.0-beta.1/Viboard-0.1.0-beta.1.apk) on your phone, open it and follow the Android installation prompts. You can install it without a computer or USB debugging.

You need Android 9 or later with the **Bluetooth HID Device** profile, plus a computer that accepts Bluetooth keyboards and mice. On the tested OnePlus LE2120 running Android 11 (LE2120_11_A.21), the HID Device service was disabled. Normal Bluetooth pairing can still work on such a phone.

**Already using a debug build?** Android blocks updates signed with a different key. Note your custom shortcuts and trackball settings before uninstalling the old build. Uninstalling clears your preferences.

<details>
<summary>Build a debug APK from source (optional)</summary>

Install Git, Bash, `zip`, JDK 17+ and Android SDK command-line tools. Set `JAVA_HOME` and `ANDROID_HOME` and add `sdkmanager` and `adb` to your PATH. Enable USB debugging on the phone, connect it and approve the computer when prompted.

```bash
git clone https://github.com/fullcircle-24/viboard.git
cd viboard
sdkmanager "platforms;android-36" "build-tools;36.1.0" "platform-tools"
bash scripts/build-apk.sh --check
adb install -r build/viboard-debug.apk
```

The USB cable is only needed for installation. See [build and signing notes](docs/BUILD.md) for SDK selection, checks and updates.

</details>

## Check the Bluetooth input connection

On some **Redmi and REDMAGIC** phones, open the phone’s **Bluetooth settings → paired computer → device details** after pairing. Under **Use for**, turn on **Input device** and check that it is connected. A connection for calls or media audio alone won’t carry keyboard and mouse input. Labels vary by Android build. If there is no separate switch, look for **HID connected** in Viboard.

The **Dictate** key sends a shortcut. Viboard does not record or stream your voice. If you use a Bluetooth headset, pair it with the computer and select it as the computer’s microphone.

## Try your first prompt

1. **Pair.** Open Viboard, allow Bluetooth access and tap **Settings → Device → Make discoverable**. Within 120 seconds, add the phone in the computer’s Bluetooth settings. Return to Viboard. If it hasn’t connected, choose **Paired computers → Connect HID** for the right computer. Wait for **HID connected**.
2. **Match your computer.** Choose **Mac** or **Win** on the home screen. This selects a saved shortcut layout. To change the connected computer, use **Settings → Device → Paired computers**.
3. **Choose how to dictate.** If one tap starts or stops dictation, set **Settings → Keys → Mic · Tap** to the same shortcut. The default is Left Option on Mac or Left Alt on Win. If you hold a key while speaking, [set up Hold to talk](#hold-to-talk).
4. **Try a blank document.** Move the pointer with the trackball and tap to place the cursor. Tap **Dictate**. If you enabled **Hold to talk**, keep the mic key pressed while you speak. Wait for the dictation indicator on the computer, then speak. Check the text before tapping **Enter**. In a chat, Enter may send immediately.

### Hold to talk

**Off by default.** Open **Settings → Keys → Hold to talk** and choose the exact key or combination your computer expects. Left and right modifiers are distinct. For example, if Sogou uses Right Option, select **Mac** on the home screen and **Right Option** here.

Press the mic key to hold the shortcut. Lift your finger or slide off the key to release it. This pauses tap and long press on that key. FN still works. Choose **Turn off hold** to restore your earlier bindings. A long press by itself sends one shortcut when you lift your finger.

#### Claude Quick Write

In Claude Desktop, turn on **Dictate anywhere** under **Quick write**. Then choose one of the [default shortcuts](https://support.claude.com/en/articles/18981055-use-quick-write-in-claude-desktop) in Viboard’s **Hold to talk** settings.

| Computer | Viboard preset | Dictate | Write for me by voice |
| --- | --- | --- | --- |
| macOS | Mac | Right Command | Right Command + Right Option |
| Windows or Linux (X11) | Win | Right Ctrl | Right Ctrl + Right Shift |

If you changed a shortcut in Claude, match that setting. Quick Write currently requires X11 on Linux. These are shortcut presets. End-to-end dictation with Claude has not been verified.

Quick start appears after the first HID connection. Reopen it under **Settings → Device → Quick start** and choose **Set dictation shortcut** to edit the active tap or hold shortcut.

## Controls

| Action | How to do it |
| --- | --- |
| Move, left-click, right-click | Slide on the ball, tap to click, or hold still for about 0.4 s and release when the ring fills. |
| Scroll | Swipe vertically on either scale beside the ball. |
| Drag or select | Slide from **Hold** onto the ball. Lift to release. Double-tap Hold or press it for 0.45 s to lock dragging. Tap again to release. |
| Middle-click or switch input language | Tap the key to the right of the ball. Choose its action under **Settings → Keys → Right of the ball**. |
| Zoom and switch desktops | Hold the right-side key for 0.45 s. Swipe up or down on a scale to zoom. Swipe inward from the left scale for the previous desktop or from the right for the next. Tap the locked key to exit. |
| Switch apps | **FN + Space** sends Alt+Tab on Windows or Cmd+Tab on Mac. |
| Tune movement | In [Settings → Trackball](docs/images/trackball-en.webp), try sensitivity, acceleration, damping and haptics. **Move computer pointer** enables live movement for this visit. The preview sends no clicks. |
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

- **Switching computers.** Select the target under **Settings → Device → Paired computers**. If the connection buttons are disabled after visiting Android Bluetooth settings, return to Viboard and allow a moment for HID to register again. Switching from Linux back to a Mac still needs a hardware retest.

- **HID timed out** means Android did not supply the HID Device service within 10 seconds. Viboard continues automatically if the service arrives later. If it persists, check whether the phone supports acting as a Bluetooth keyboard and mouse.
- If the phone was paired before HID was ready, remove the pairing on the computer and pair again with Viboard open. If more than one new host is found, select the intended one manually. **HID registered** alone does not mean the computer is connected.
- If speech doesn’t appear, first try the same shortcut on the computer’s keyboard. Confirm that the dictation app can hear the computer’s selected microphone. Connect a Bluetooth headset to the computer.
- Zoom uses Ctrl (Win) or Cmd (Mac) with US `=` and `-`, up to six steps per swipe. Desktop switching uses Win+Ctrl+Left/Right or Control+Left/Right on Mac. Results depend on the app, layout and host settings.
- For Windows Task View, assign Win+Tab to FN + Space. Early Windows presets matching the old Cmd+Tab mapping migrate to Alt+Tab once. Check any custom bindings that matched old defaults.

</details>

## Project

The app requests no Internet or microphone permission. See [privacy](PRIVACY.md), [artwork](ASSETS.md), [skin design](docs/home-skins.md) and the [layout roadmap](docs/future-flexible-layout-backlog.md). The [interaction spec](docs/zh/vibe-coding-remote-prd-interaction-spec.md) and [HID plan](docs/zh/android-bluetooth-hid-remote-tech-plan.md) are early design documents in Chinese.

Viboard’s own work is [MIT licensed](LICENSE). The keyboard and mouse report descriptor incorporates [WearMouse material under Apache 2.0](THIRD_PARTY_NOTICES.md).
