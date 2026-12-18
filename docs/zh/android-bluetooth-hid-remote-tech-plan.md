# Android Bluetooth HID Remote 技术方案

> **早期设计稿** · 本文保留了当时的方案和设想。公开测试版支持修改固定键位的动作，尚未开放工具配置切换和自由布局。电脑端负责语音识别，手机发送快捷键。当前功能、安装步骤和手势请看[中文使用说明](../../README.zh-CN.md)。

> 公开版的键盘、鼠标报告描述符沿用了 WearMouse 的对应部分，去掉了电池报告。详见[第三方署名与许可](../../THIRD_PARTY_NOTICES.md)。

日期: 2026-06-12

## 1. 目标判断

目标是做一个只安装在 Android 手机上的应用。手机通过蓝牙连接电脑后，电脑无需安装客户端，直接把手机识别为标准蓝牙键盘和鼠标。手机上半屏作为触摸板，下半屏放 8 个可自定义快捷键。

这个方向成立，推荐主线走 Android 原生 `BluetoothHidDevice`。它从 Android 9/API 28 开始提供 HID Device 能力，可通过 `BluetoothProfile.HID_DEVICE` 获取 profile proxy，通过 `registerApp(...)` 注册 HID SDP record，再通过 `sendReport(...)` 向已连接 host 发送键盘/鼠标报告。

官方参考:

- Android `BluetoothHidDevice`: https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice
- API 关键点: `connect` 要求应用先完成注册；Android 12+ 需要 `BLUETOOTH_CONNECT` 权限。

## 2. 功能拆解

### MVP 功能

1. 蓝牙 HID 注册
   - 注册 Keyboard + Mouse 复合设备。
   - 设备名建议: `Vibe Pad` 或 `Pocket HID`.
   - 使用 `BluetoothHidDevice.SUBCLASS1_COMBO`。

2. 配对与连接
   - 展示已配对设备列表。
   - 支持选择设备后调用 `connect(device)`。
   - 提供连接状态: 未注册、可连接、连接中、已连接、失败。
   - 支持断开、重新注册、重新连接。

3. 触摸板
   - 上半屏响应单指移动，转成鼠标相对位移 `dx/dy`。
   - 单指点击 = 左键。
   - 双指点击 = 右键。
   - 双指滑动 = 滚轮。
   - 后续可加长按拖拽、三指手势。

4. 8 个快捷键
   - 默认布局:
     - Back: `Alt + Left`
     - Forward: `Alt + Right`
     - Previous: `PageUp` 或 `ArrowLeft`
     - Next: `PageDown` 或 `ArrowRight`
     - Copy: `Ctrl + C`
     - Paste: `Ctrl + V`
     - Voice: Windows 用 `Win + H`
     - Escape 或 Enter
   - 支持 Windows/macOS/Linux 三套 profile。
   - macOS 下 Copy/Paste 应切换为 `GUI + C`、`GUI + V`。

5. 按键自定义
   - 每个按钮保存:
     - 名称
     - 图标
     - 类型: 单键 / 组合键 / 文本输入 / 鼠标动作
     - modifier: Ctrl/Shift/Alt/GUI
     - key usage id 列表，最多 6 个普通键
   - 本地持久化可先用 DataStore，后续再加导入导出 JSON。

6. 语音输入
   - 不依赖电脑端 API。
   - 第一阶段做两种策略:
     - 发系统快捷键: Windows `Win + H`，macOS 可配置为 Dictation 快捷键。
     - 手机端语音转 ASCII 文本后，通过 HID 键盘逐字符发送到电脑。
     - 中文、日文、韩文等 Unicode 文本不通过 HID 逐字符直发；必须依赖电脑端输入法、主机剪贴板，或后续电脑端 helper。

### 非 MVP 功能

- 多设备记忆与一键切换。
- 应用内布局编辑器。
- 宏序列: 多个键盘/鼠标动作按时间顺序发送。
- 剪贴板文本发送。
- Air mouse。
- 横屏模式、单手模式。
- Wear OS 版本。

## 3. Donor 调研结论

### A. 主 donor: ginkage/wearmouse

仓库: https://github.com/ginkage/wearmouse

定位: Wear OS Air Mouse，使用 Android P 引入的 Bluetooth HID Device API。

可借鉴:

- `/bluetooth` 模块结构清楚。
- `Constants.java` 给出了 Keyboard + Mouse + Battery 的 HID report descriptor。
- `HidDeviceApp.java` 封装了 `registerApp`、`sendReport`、`replyReport`、连接回调。
- `HidDataSender.java` 封装注册、连接、断连、发送入口。
- `KeyboardReport.java` 使用标准 8 字节键盘 report，最多支持 6 个普通键 + modifier。
- `MouseReport.java` 使用 4 字节鼠标 report: buttons、x、y、wheel。
- `KeyboardHelper.java` 有 modifier 常量和字符到 HID usage id 的映射。

优点:

- Apache-2.0，可合法借鉴代码和结构。
- 与本项目目标高度一致: 无电脑端软件、标准蓝牙 HID。
- 连接状态机比其他 donor 成熟。

注意:

- 原项目面向 Wear OS，需要移除手表相关 UI、传感器、Google VR sensor fusion。
- 权限和前台服务需要按普通 Android 手机重新整理。

结论: 作为核心协议与连接层参考。

### B. 协议样例 donor: meromelo/Kontroller

仓库: https://github.com/meromelo/Kontroller

定位: Kotlin 写的 Android Bluetooth HID mouse/keyboard 样例。

可借鉴:

- `BluetoothController.kt` 展示了 `getProfileProxy`、`registerApp`、`setScanMode`、连接回调。
- `ViewListener.kt` 展示了触摸移动到鼠标 report 的基本转换。
- `KeyboardSender.kt` 展示了键盘事件到 report 的发送。
- `DescriptorCollection.kt` 有更复杂的组合 descriptor，可用于对比。

优点:

- 更接近“手机屏幕触摸板”的 UI 形态。
- Kotlin 项目，对新项目风格友好。
- Apache-2.0。

注意:

- 代码较旧，Android 12+ 权限体系需要补齐。
- 键盘 report 实现不是最理想的 8 字节标准形态。
- 触摸板算法较粗，需要重新设计平滑、加速度、滚动和点击识别。

结论: 适合作为触摸板输入转换和 Kotlin API 使用参考。

### C. 最小验证 donor: LiangLuDev/HidPeripheral

仓库: https://github.com/LiangLuDev/HidPeripheral

定位: Android 模拟 Bluetooth HID Mouse/Keyboard 的小样例。

可借鉴:

- `HidUtils.java` 是最小版注册流程。
- `HidConsts.kt` 有鼠标移动、左右键、键盘 modifier/key 的最小发送流程。
- 用队列节流 report，适合快速验证连通。

优点:

- 代码少，适合快速看懂最小闭环。

注意:

- 仓库未看到明确 license，不建议直接复制代码。
- 键盘 report 偏简化，长期兼容性不如 WearMouse。

结论: 只借思路，不直接复制。

### D. BLE/HOGP 参考 donor: kshoji/BLE-HID-Peripheral-for-Android

仓库: https://github.com/kshoji/BLE-HID-Peripheral-for-Android

定位: Android 设备作为 BLE HID Peripheral，手写 GATT/HOGP。

可借鉴:

- HID over GATT service 组织方式。
- 鼠标/键盘/Joystick 的 report 组织。

注意:

- 走的是 BLE GATT server 思路，不是 Android 9+ 原生 `BluetoothHidDevice` 主线。
- manifest 里用了 `BLUETOOTH_PRIVILEGED`，普通第三方应用不可依赖这个权限。
- 项目较旧。

结论: 只作为 HID/HOGP 学习材料，不作为产品主线。

### E. 产品功能 donor: AppGround/Blek support repo

仓库: https://github.com/AppGround-io/bluetooth-keyboard-and-mouse-support

定位: 商业应用的 support/README 仓库，不是完整开源实现。

可借鉴:

- 功能组合: 触摸板、滚动、系统键盘输入、32 种键盘布局、Air mouse、语音输入、复制文本发送。
- 产品方向证明: 市场上已有用户接受“无电脑端软件”的蓝牙键鼠 App。

注意:

- 无核心源码。

结论: 借产品功能，不借代码。

### F. 不建议主线: 需要电脑端 server 的远控项目

例如 Mousedroid: https://github.com/darusc/Mousedroid

它的 UI 和手势可参考，但需要 PC server 支持，违背“电脑不安装客户端”的核心约束。

## 4. 推荐技术架构

### Android 技术栈

- Kotlin
- Jetpack Compose
- minSdk: 28
- targetSdk: 当前稳定版本
- 蓝牙层: Android `BluetoothHidDevice`
- 状态管理: ViewModel + StateFlow
- 持久化: Jetpack DataStore
- 权限:
  - Android 12+: `BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN`, `BLUETOOTH_ADVERTISE`
  - Android 11-: `BLUETOOTH`, `BLUETOOTH_ADMIN`, 可能需要位置权限用于扫描
  - 前台服务: 连接期间可用 `FOREGROUND_SERVICE_CONNECTED_DEVICE`

### 模块划分

```text
app/
  hid/
    HidDescriptor.kt
    HidDeviceManager.kt
    HidReports.kt
    HidUsage.kt
    HidKeySender.kt
    HidMouseSender.kt
  bluetooth/
    PairedDeviceRepository.kt
    BluetoothPermissionController.kt
    ConnectionState.kt
  input/
    TouchpadInterpreter.kt
    GestureMapping.kt
    ShortcutEngine.kt
    TextTyper.kt
  profile/
    ShortcutProfile.kt
    DefaultProfiles.kt
    ProfileStore.kt
  ui/
    MainScreen.kt
    TouchpadSurface.kt
    ShortcutGrid.kt
    ShortcutEditorSheet.kt
    DevicePickerScreen.kt
```

## 5. HID report 设计

### Report ID

- `1`: Keyboard
- `2`: Mouse
- `3`: Consumer Control，可第二阶段加入
- `32`: Battery，可选

### Keyboard report

采用标准 8 字节:

```text
byte[0] modifier bitmask
byte[1] reserved
byte[2] key1
byte[3] key2
byte[4] key3
byte[5] key4
byte[6] key5
byte[7] key6
```

modifier:

```text
0x01 Left Ctrl
0x02 Left Shift
0x04 Left Alt
0x08 Left GUI / Windows / Command
0x10 Right Ctrl
0x20 Right Shift
0x40 Right Alt
0x80 Right GUI
```

发送快捷键时必须发两次:

1. key down: modifier + key usage ids
2. key up: 全 0 report

否则 host 会认为按键一直被按住。

### Mouse report

采用 4 字节:

```text
byte[0] buttons: bit0 left, bit1 right, bit2 middle
byte[1] dx: -127..127
byte[2] dy: -127..127
byte[3] wheel: -127..127
```

触摸板的 `dx/dy` 需要做:

- 密度归一化: 按屏幕 dpi 和触摸区域尺寸换算。
- 灵敏度系数: 默认 1.0，可调。
- 限幅: 每个 report 限制到 -127..127。
- 节流: 60Hz 左右发送即可，避免 report 过密。
- 零 report: 鼠标移动不必持续发 0，但按键释放必须发。

## 6. 快捷键 profile

### Windows 默认

| 按钮 | HID 动作 |
|---|---|
| 后退 | `Alt + Left` |
| 前进 | `Alt + Right` |
| 上一个 | `PageUp` 或 `Left` |
| 下一个 | `PageDown` 或 `Right` |
| 复制 | `Ctrl + C` |
| 粘贴 | `Ctrl + V` |
| 语音 | `GUI + H` |
| Esc | `Esc` |

### macOS 默认

| 按钮 | HID 动作 |
|---|---|
| 后退 | `GUI + Left` 或 `GUI + [` |
| 前进 | `GUI + Right` 或 `GUI + ]` |
| 上一个 | `PageUp` |
| 下一个 | `PageDown` |
| 复制 | `GUI + C` |
| 粘贴 | `GUI + V` |
| 语音 | 用户自定义 Dictation 快捷键 |
| Esc | `Esc` |

### Linux 默认

多数沿用 Windows:

- 复制/粘贴: `Ctrl+C`、`Ctrl+V`
- 浏览器后退/前进: `Alt+Left`、`Alt+Right`
- 语音: 不做系统默认，提示用户自定义

## 7. 关键风险与验证

1. 机型支持风险
   - 不是所有 Android 9+ 设备都真正实现 HID Device profile。
   - 验证方式: app 启动后 `getProfileProxy(..., BluetoothProfile.HID_DEVICE)` 是否回调成功。
   - 失败兜底: 提示“当前 ROM 不支持蓝牙 HID 外设模式”。

2. Android 12+ 权限风险
   - 必须正确请求 `BLUETOOTH_CONNECT` 等运行时权限。
   - donor 里的旧 manifest 不能直接照抄。

3. 配对/重连风险
   - 有些系统需要先从电脑端发起配对，有些需要手机端 connect。
   - 需要提供“忘记设备后重新配对”的故障指引。

4. HID descriptor 兼容性
   - 先用最标准 Keyboard + Mouse descriptor。
   - Consumer Control 第二阶段再加，避免初期兼容性复杂化。

5. 中文输入风险
   - HID 键盘发送的是键位，不是 Unicode 文本。
   - 手机输入框里的中文原文不能在纯 HID 模式下直接注入到电脑。
   - 可行路径是“拼音键位 -> 主机中文输入法”或“主机剪贴板已有中文 -> Paste shortcut only”。
   - MVP 只承诺快捷键和英文/符号文本输入；Auto 遇到中文、日文、韩文等非 ASCII 草稿时应隐藏输入框和 Send，只显示边界诊断，而不是自动粘贴主机剪贴板。

6. 语音输入边界
   - 纯 HID 不能直接调用电脑 OS API。
   - 可发系统快捷键，也可手机端识别后模拟键盘输入。

## 8. MVP 开发计划

### P0: 连通性 Spike

目标: 证明当前安卓手机能被电脑识别为蓝牙键鼠。

任务:

- 新建 Kotlin/Compose Android 项目。
- 实现 `HidDeviceManager`。
- 注册 Keyboard + Mouse descriptor。
- 展示已配对设备。
- 点击连接。
- 做 4 个测试按钮: 左键、鼠标右移、Ctrl+C、Ctrl+V。

验收:

- Windows/macOS/Linux 至少一个电脑能成功配对。
- 鼠标能移动。
- 快捷键能触发。

### P1: 可用触摸板

目标: 手机上半屏能当触摸板。

任务:

- 实现 `TouchpadSurface`。
- 单指移动、单击、双指右键、双指滚动。
- 增加灵敏度设置。
- 增加连接状态提示。

验收:

- 连续移动不抖。
- 点击不误触。
- 滚动方向可配置。

### P2: 8 键自定义

目标: 下半屏 8 键可编辑。

任务:

- `ShortcutProfile` 数据结构。
- 默认 Windows/macOS/Linux profile。
- `ShortcutGrid`。
- `ShortcutEditorSheet`。
- DataStore 持久化。

验收:

- 修改按钮后重启 app 不丢。
- 支持 Ctrl/Cmd/Alt/Shift 组合键。
- 每个按钮按下后都会发送 key down + key up。

### P3: 语音和文本发送

目标: 手机侧语音转文字并发到电脑。

任务:

- 接 Android Speech Recognizer 或系统语音输入。
- 识别结果进入确认框。
- ASCII 结果逐字符 HID 输入。
- 非 ASCII 结果显示主机输入法/剪贴板边界，不自动触发 Paste。
- 增加打字速率设置，避免 host 丢字。

验收:

- 英文文本稳定输入。
- 中文暂不承诺，或要求电脑端当前输入法处于中文模式。

## 9. 立即开工建议

第一步不要先做漂亮 UI，先做 `P0` 连通性 Spike。原因是整个项目最大的未知数不是界面，而是你的手机 ROM 是否支持 `BluetoothProfile.HID_DEVICE`。

推荐 donor 使用顺序:

1. 先看 `ginkage/wearmouse` 的 `/bluetooth`，借架构和 descriptor。
2. 再看 `Kontroller` 的 `ViewListener`，借触摸板输入转换思路。
3. 用 `HidPeripheral` 对照最小注册流程，但不要复制代码。
4. 用 AppGround/Blek 的 README 做产品功能 checklist。

第一版交付物建议:

- Android APK
- 一个主界面:
  - 顶部连接状态和设备选择
  - 上半屏触摸板
  - 下半屏 2x4 快捷键
  - 设置入口
- 一个诊断页:
  - Android 版本
  - 是否拿到 `BLUETOOTH_CONNECT`
  - 是否拿到 HID profile proxy
  - 是否注册成功
  - 当前连接设备
  - 最近一次 `sendReport` 是否返回 true

## 10. 最小核心伪代码

```kotlin
bluetoothAdapter.getProfileProxy(
    context,
    object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            hid = proxy as BluetoothHidDevice
            hid.registerApp(
                sdpSettings,
                null,
                qosOut,
                mainExecutor,
                hidCallback
            )
        }

        override fun onServiceDisconnected(profile: Int) {
            hid = null
        }
    },
    BluetoothProfile.HID_DEVICE
)
```

```kotlin
fun sendShortcut(modifier: Int, vararg keys: Int) {
    val down = ByteArray(8)
    down[0] = modifier.toByte()
    keys.take(6).forEachIndexed { index, key ->
        down[2 + index] = key.toByte()
    }
    hid.sendReport(host, REPORT_ID_KEYBOARD, down)
    hid.sendReport(host, REPORT_ID_KEYBOARD, ByteArray(8))
}
```

```kotlin
fun sendMouse(dx: Int, dy: Int, wheel: Int, buttons: Int) {
    val report = byteArrayOf(
        buttons.toByte(),
        dx.coerceIn(-127, 127).toByte(),
        dy.coerceIn(-127, 127).toByte(),
        wheel.coerceIn(-127, 127).toByte()
    )
    hid.sendReport(host, REPORT_ID_MOUSE, report)
}
```
