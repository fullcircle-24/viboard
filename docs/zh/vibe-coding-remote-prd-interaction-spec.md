# Viboard PRD / 交互规格

> **早期设计稿** · 本文保留了当时的方案和设想。公开测试版支持修改固定键位的动作，尚未开放工具配置切换和自由布局。电脑端负责语音识别，手机发送快捷键。当前功能、安装步骤和手势请看[中文使用说明](../../README.zh-CN.md)。

更新时间：2026-06-13

## 1. 产品概述

Viboard 是一个 Android 手机端应用，通过 Bluetooth HID 将手机伪装为电脑侧的键盘和鼠标，不要求电脑安装客户端。产品专门服务 vibe coding 场景：用户可以单手在手机上移动鼠标、点击、拖动、发送文本草稿、触发常用快捷键，并一键唤起 Claude Code、Codex、Cursor、Antigravity 等 coding agent 工具的常用 slash command。

产品第一版的关键体验不是“手机键盘”，而是一个单手可盲操的 coding 控制器：

- 中部为固定轨迹球，负责鼠标移动、点击、拖动、滚动。
- 上方为大文本草稿区，点击后唤起 Android 系统输入法和语音输入。
- 下方为 Send 和键盘式快捷键区。
- Settings 只保留一个入口，低频配置进入分 tab 设置页。

## 2. 目标与非目标

### 2.1 目标

- 电脑端零客户端：只通过 Bluetooth HID 被识别为键盘 + 鼠标。
- 单手操作：主要操作集中在手机中下部拇指可达范围。
- 适配 vibe coding：支持按工具组切换 Claude / Codex / Cursor / Antigravity 的命令映射。
- 快速输入：手机侧文本框支持系统键盘和语音输入。ASCII 文本可通过 HID Type 发送到电脑当前焦点；中文、日文、韩文等非 ASCII 文本必须走主机输入法或粘贴策略，纯 HID 不承诺直接 Unicode 注入。
- 可配置：支持工具组、命令键、底部键盘、轨迹球手感、主题、语言配置。
- 可诊断：设备页能显示 HID 状态、键盘/鼠标通道和测试发送。

### 2.2 非目标

- 第一版不做电脑端客户端。
- 第一版不做云同步、账号系统、配置市场。
- 第一版不做复杂宏编辑器；只支持键盘快捷键、文本命令、鼠标动作、系统动作等基础动作类型。
- 第一版不强行控制 Android 输入法语音识别语言；语言设置只控制应用 UI 文案。

## 3. 目标用户与使用场景

### 3.1 目标用户

- 经常使用 Claude Code / Codex / Cursor / Antigravity 的开发者。
- 使用 Mac mini、MacBook、Windows PC 或 Linux 桌面进行 coding agent 工作流的人。
- 喜欢站立、躺靠、单手持手机操作电脑的人。
- 希望少摸键盘，但又要频繁控制 agent、复制粘贴、移动光标、发送 prompt 的用户。

### 3.2 核心场景

- 在 coding agent 输入框里通过手机语音输入一段 prompt，然后 Send 到电脑；英文/ASCII 可直接 Type，中文 prompt 需要主机中文输入法模式或剪贴板桥。
- 单手移动鼠标、左键点击、右键、拖动选择代码。
- 一键触发 `/plan`、`/review`、`/compact`、`/status` 等命令。
- 快速 Copy / Paste / Enter / Esc / Delete / Space / Tab / 方向键。
- 按住 FN 使用第二层低频键位。
- 在设置里调节轨迹球速度、滚动、震动和拖动锁定方式。

## 4. 信息架构

```text
Main Control
└── Settings
    ├── Device
    ├── Keys
    │   ├── Tool Profiles
    │   ├── Command Pads
    │   ├── Keyboard Deck
    │   └── Action Picker（底部弹层）
    ├── Trackball
    └── App
```

## 5. 主控屏规格

### 5.1 总体布局

主控屏从上到下：

```text
连接状态 / Tool 切换 / Settings
4 个命令键
大文本草稿区
轨迹球 + Hold + Mode
Send
底部键盘区
```

建议视觉比例：

- 顶部工具区：约 64-76px。
- 命令区：约 60-72px。
- 文本草稿区：约 170-190px。
- 轨迹球区：约 240-260px。
- Send + 键盘区：剩余下方区域。

### 5.2 顶部工具区

内容：

- 左侧：连接状态，例如 `● My Mac`。
- 中间或右侧：`Tool: Codex` 循环按钮。
- 右侧：Settings 图标。

交互：

- 点击 `Tool: Codex`：按已启用工具组顺序循环，例如 `Codex -> Claude -> Cursor`。
- 长按 `Tool: Codex`：打开工具选择器或进入 Tool Profiles，第一版可选。
- 点击 Settings：进入 Settings 页面。

不保留：

- 不保留四个常驻 tab：Claude / Codex / Cursor / AG。
- 不保留单独 Layer 图标。层切换由 FN 承担。

### 5.3 命令区

主屏只显示 4 个命令按钮，按钮小一些，为文本框让空间。

默认 Normal 层：

```text
Plan    Review
Compact Status
```

默认 FN 层：

```text
Model   Perms
Diff    Config
```

交互：

- 点击命令键：向电脑当前焦点发送对应文本命令，可按设置自动追加 Enter。
- 按住 FN 时：上方 4 个命令键切换为 FN 层。
- FN 锁定时：上方 4 个命令键保持 FN 层，直到退出 FN 锁定。

显示：

- 主标签显示 Normal 层动作。
- 可以用小号副标签显示 FN 层动作，例如 `Model`、`Perms`。
- 不在主屏显示使用说明。

### 5.4 文本草稿区

用途：

- 输入用户想发送给电脑当前焦点的文本。
- 支持 Android 系统输入法和输入法自带语音输入。

交互：

- 点击文本框：聚焦并唤起 Android 输入面板。
- 输入框内显示光标。
- 输入框内右上或右下角有小 `x`，用于清空草稿。
- 不在文本框上方或旁边放 `Voice`、`Append`、`Clear` 大按钮。

发送：

- 下方只保留一个 `Send` 主按钮。
- 点击 Send：按 Device 页的 Send Method 将文本发送到电脑。
- Send 后是否清空由 Settings 控制。

文本能力边界：

- `Type`：只承诺 US printable ASCII、Tab、Enter 等可映射键位。适合英文命令、slash command、短英文 prompt。
- `Host IME`：中文输入可以通过电脑端中文输入法完成。Viboard 发送拼音、空格、数字候选、Enter 等键位，由 Mac/Windows/Linux 当前输入法负责组字。候选词结果不由 Viboard 保证。
- `Paste shortcut only`：Viboard 只发送主机粘贴快捷键，例如 macOS `Cmd+V`。纯蓝牙 HID 模式无法把手机里的中文文本写入电脑剪贴板；若没有电脑端 helper 或其它剪贴板同步，粘贴只会粘贴主机剪贴板已有内容。
- `Unsupported`：当用户选择强制 Type 且草稿含中文、日文、韩文等非 ASCII 字符时，Send 必须阻止或降级，并显示明确诊断。
- 主屏显示规则：当草稿检测为非 ASCII 时，隐藏文本输入框和 `Send` 按钮，只显示能力边界诊断，避免用户误以为手机端中文原文可以直接发送到电脑。

中文输入结论：

- 可以支持“通过主机输入法输入中文”。
- 可以支持“粘贴主机剪贴板中的中文”。
- 第一版无电脑客户端时，不支持“手机语音识别出的中文原文直接注入到电脑”。

### 5.5 轨迹球区

控件：

- 中央大固定轨迹球。
- 左下角 `Hold` 按钮。
- 右下角 `Mode` 按钮。

轨迹球视觉：

- 硬件遥控器质感。
- 可根据主题切换材质：深色橡胶、磨砂玻璃、暖色纸感等。
- 滑动时有纹理位移和轻微 haptic tick。

#### 5.5.1 鼠标移动

- 默认模式为 `Move`。
- 手指在轨迹球上滑动，发送相对鼠标移动报告。
- 轨迹球本身固定不跟手位移，表现为接力式滑动。

#### 5.5.2 左键

- 单击轨迹球：发送鼠标左键 click。

#### 5.5.3 右键

- 长按轨迹球 350-450ms 且未明显移动：触发右键。
- 默认建议值：400ms。
- 触发时给一次短震动。

#### 5.5.4 拖动与选中

默认方案：

- 按住 `Hold` 不放，同时滑动轨迹球。
- 按下 Hold 时发送 mouse down。
- 滑动轨迹球期间保持 mouse down。
- 松开 Hold 时发送 mouse up。

Drag Lock：

- 长按或双击 Hold：进入鼠标左键锁定。
- 锁定时 Hold 显示 amber 锁定态。
- 再点 Hold 或轨迹球 click 结束锁定。

Select Mode：

- 点击 `Mode` 切换：`Move -> Scroll -> Select`。
- Select 模式下，下一段轨迹球滑动可以自动按住左键进行选区，手指离开后释放。
- 第一版默认不启用 Select 作为默认模式，避免误选。

#### 5.5.5 滚动

- `Mode` 切换到 Scroll 后，轨迹球滑动发送滚轮报告。
- Trackball 设置中可配置 Scroll speed、Scroll axis、Natural。

### 5.6 Send 按钮

位置：

- 位于底部键盘区上方。
- 大而明确，便于拇指点击。

交互：

- 点击：发送文本草稿。
- 长按：第一版可不做；后续可弹出 `Send / Paste only / Send with Enter`。

### 5.7 底部键盘区

布局原则：

- 不使用均匀 3x4 网格。
- 使用更接近键盘肌肉记忆的非对称布局。

默认 Normal 层布局：

```text
Esc      Copy     Paste     Delete
FN       Space             Enter
         Up       Tab       IME
Left     Down     Right
```

工程冻结表（设计坐标，基准画布 856x1800；运行时按屏幕宽度等比缩放）：

| Key | Grid | Span | Bounds L,T,R,B | Normal HID |
| --- | --- | --- | --- | --- |
| Esc | row 0, col 0 | 1x1 | 35,1349,194,1432 | Escape |
| Copy | row 0, col 1 | 1x1 | 205,1349,408,1432 | Ctrl+C |
| Paste | row 0, col 2 | 1x1 | 419,1349,623,1432 | Ctrl+V |
| Delete | row 0, col 3 | 1x1 | 638,1349,815,1432 | Backspace |
| FN | row 1, col 0 | 1x1 | 35,1444,194,1546 | Layer toggle |
| Space | row 1, col 1 | 2 cols x 1 row | 205,1444,623,1546 | Space |
| Enter | row 1, col 3 | 1 col x 2 rows | 638,1444,815,1666 | Enter |
| Up | row 2, col 1 | 1x1 | 166,1557,321,1666 | Arrow Up |
| Tab | row 2, col 2 | 1x1 | 354,1557,623,1666 | Tab |
| Left | row 3, col 0 | 1x1 | 35,1677,213,1788 | Arrow Left |
| Down | row 3, col 1 | 1x1 | 227,1677,411,1788 | Arrow Down |
| Right | row 3, col 2 | 1x1 | 424,1677,623,1788 | Arrow Right |
| IME | row 3, col 3 | 1x1 | 638,1677,815,1788 | macOS: Cmd+Space |

实现约束：

- `KeyboardDeckLayout` 是主屏底部键盘的唯一坐标与 Normal-layer HID 绑定来源。
- 显示、命中测试、probe 都必须读取同一组 entry，避免视觉坐标和点击区域漂移。

关键约束：

- `Esc` 在键盘区左上角。
- `Delete` 在右上角。实现上默认可发 Backspace，FN 层发 Forward Delete。
- `Enter` 在右侧，位于 Delete 下方，可做成较大键。
- `Space` 为中间偏左的宽键，不放最底边。
- 方向键在左下角，按真实键盘倒 T 排列：Up 在 Left / Down / Right 上方。
- `FN` 位于 Space 左侧或左下区域，作为层切换入口。

默认 FN 层映射：

```text
Copy   -> Cut
Paste  -> Paste Plain
Tab    -> Shift+Tab
Up     -> PgUp
Down   -> PgDn
Left   -> Home
Right  -> End
Delete -> Forward Delete
Space  -> Autocomplete / Ctrl+Space
IME    -> 输入法切换或 Screenshot（二选一，可配置）
Enter  -> Cmd/Ctrl+Enter
Esc    -> Stop / Cancel（可配置）
```

FN 交互：

- 按住 FN：临时进入 FN 层，松开恢复。
- 双击 FN：锁定 FN 层，再点一次退出。
- FN 激活时，上方命令区和底部键盘区都切到 FN 层。

## 6. Settings 二级页

Settings 使用 tab 结构，避免一页信息过密。

```text
Device | Keys | Trackball | App
```

通用结构：

- 顶部：返回、标题 `Settings`、连接状态 `My Mac`。
- 下方：4 个 tab。
- 内容区：当前 tab 的配置。

### 6.1 Device Tab

定位：连接与诊断中心。

内容：

```text
Connected
- 当前主机 My Mac
- Bluetooth HID keyboard + mouse
- Reconnect
- Disconnect

Host Device
- Paired host: My Mac
- Phone name: Android Phone
- Make discoverable
- Pair new host

HID Status
- Registered: Ready
- Keyboard: Online
- Mouse: Online
- Last report: 0.2s ago

Test Controls
- Test key
- Test click
- Test move

Send Method
- Auto / Type / Paste shortcut only / Unsupported
- Add Enter after Send
- Clear after Send

Forget this host
```

说明：

- `Auto`：纯 ASCII 走 Type；含非 ASCII 时阻止发送并提示“纯 HID 不能发送手机中文原文”。
- `Type`：强制 HID 键位输入；遇到非 ASCII 必须显示 Unsupported。
- `Paste shortcut only`：只发粘贴快捷键，不负责设置主机剪贴板，必须提示会粘贴主机剪贴板已有内容。

- `HID Status` 必须保留，用于定位“蓝牙连上但报告没出去”的问题。
- `Test Controls` 必须保留，用于快速验证键盘、鼠标通道。
- `Forget this host` 使用确认弹窗，不进入三级页。

### 6.2 Keys Tab

定位：键位与命令配置总览。

内容：

```text
Tool Profile
- Current tool: Codex
- Enabled tools: Codex / Claude / Cursor / AG
- Cycle order

Command Pads
- 4 个命令键预览
- FN 副标签预览
- Edit commands

Keyboard Deck
- 底部键盘缩略预览
- Normal layer
- FN layer

Behavior
- FN mode: Hold / Lockable
- Show secondary legends
```

进入三级页：

- Tool Profiles
- Command Pads
- Keyboard Deck

### 6.3 Trackball Tab

定位：鼠标手感、滚动、点击、拖动。

内容：

```text
Preview
- 小轨迹球预览
- Move / Scroll / Select
- Hold / Right-click 状态

Motion
- Pointer speed
- Acceleration
- Inertia

Scroll
- Scroll speed
- Scroll axis: Vertical / Natural

Haptics
- Haptic strength
- Tick feel: Soft / Clicky / Wheel

Clicks & Drag
- Right click: Long press 400ms
- Hold button: Momentary / Lockable
- Default Mode: Move / Scroll / Select

Reset trackball settings
```

不需要三级页。

### 6.4 App Tab

定位：应用级偏好，包括语言、主题、布局。

内容：

```text
Language
- App language 下拉

Theme
- Hardware Dark
- Fresh Light
- Warm Code

Customize
- Accent color
- Key size: Small / Medium / Large
- Haptic style: Soft / Clicky / Wheel

Layout
- Left hand / Right hand
```

语言选项：

```text
中文
English
日本語
Español
Português
한국어
```

说明：

- 不使用国旗，只显示语言本名。
- 第一版语言设置只影响应用 UI 文案。
- 不强制改变 Android 输入法或语音识别语言。

主题：

- Hardware Dark：默认深色硬件遥控器风格。
- Fresh Light：小清新浅色风格。
- Warm Code：温暖、纸感。

主题只改变：

- 颜色 token。
- 键帽材质。
- 阴影与边框。
- 轨迹球纹理。
- 强调色。

主题不改变：

- 布局。
- 键位位置。
- 交互逻辑。
- Tool / FN / Hold / Mode 行为。

## 7. Keys 三级页

### 7.1 Tool Profiles

路径：

```text
Settings > Keys > Tool Profiles
```

目的：

- 配置主屏 `Tool` 按钮循环哪些工具组，以及循环顺序。

内容：

```text
Header
- Back
- Tool Profiles
- Done

Current Tool Preview
- Tool: Codex

Enabled Profiles
- Codex        toggle on
- Claude       toggle on
- Cursor       toggle on
- Antigravity  toggle off/on
- 每行支持拖拽排序

Cycle Order
- Codex -> Claude -> Cursor
- Reset order

Profile Defaults
- Default on launch: Last used
- Long press Tool: Open picker
- Skip disabled profiles: on

Restore built-in profiles
```

交互：

- 拖拽行：调整 Tool 循环顺序。
- toggle off：从主屏 Tool 循环中移除该工具。
- Reset order：恢复默认顺序。
- Done：保存并返回 Keys tab。

### 7.2 Command Pads

路径：

```text
Settings > Keys > Command Pads
```

目的：

- 编辑主屏上方 4 个命令键。
- 每个 Tool Profile 都有独立 Normal 层和 FN 层。

内容：

```text
Header
- Back
- Command Pads
- Done
- Codex profile

Tool Selector
- Codex / Claude / Cursor / AG

Layer Selector
- Normal / FN

Command Grid
- Plan       /plan       FN: Model
- Review     /review     FN: Perms
- Compact    /compact    FN: Diff
- Status     /status     FN: Config

Selected Key
- Plan
- Label: Plan
- Action type: Text command
- Sends: /plan
- Change action

Options
- Send Enter after command: on
- Clear draft before command: off
- Long press: Edit command

Restore Codex defaults
```

交互：

- 切换 Tool Selector：查看/编辑不同工具组命令。
- 切换 Layer Selector：编辑 Normal 或 FN 层。
- 点击某个 keycap：选中并显示详情。
- Change action：打开 Action Picker 底部弹层。
- Restore defaults：恢复当前 Tool Profile 默认命令。

默认命令建议：

```text
Normal:
- Plan
- Review
- Compact
- Status

FN:
- Model
- Permissions
- Diff
- Config
```

具体输出文本由各工具 profile 配置，不在 PRD 中硬编码为唯一真理，因为不同 CLI/版本可能变化。

### 7.3 Keyboard Deck

路径：

```text
Settings > Keys > Keyboard Deck
```

目的：

- 编辑底部键盘区的 Normal / FN / Long press 动作。

内容：

```text
Header
- Back
- Keyboard Deck
- Done
- Main key layout

Layer Selector
- Normal / FN / Long press

Key Deck Preview
- Esc / Copy / Paste / Delete
- FN / Space / Enter
- Up / Tab / IME
- Left / Down / Right

Selected Key Panel
- Space
- Normal action: Space
- FN action: Autocomplete
- Long press: None
- Change action

Behavior
- Repeat when held
- Press feedback: Clicky
- Key size: Medium

Actions
- Test key
- Restore deck defaults
```

交互：

- 点击缩略键盘中的 keycap：选中键位。
- 切换 Normal / FN / Long press：查看和编辑对应层。
- Change action：打开 Action Picker 底部弹层。
- Test key：立即发送该键当前层动作，用于验证。
- Restore deck defaults：恢复默认键盘映射。

## 8. Action Picker 底部弹层

Action Picker 用于 Command Pads 和 Keyboard Deck 的动作选择。第一版建议做成底部弹层，不做完整三级页。

入口：

- Command Pads > Change action。
- Keyboard Deck > Change action。

结构：

```text
Action Picker
- Search actions
- Keyboard shortcut
- Text command
- Mouse action
- System action
- Disabled
```

动作类型：

### 8.1 Keyboard shortcut

示例：

```text
Ctrl+C
Ctrl+V
Enter
Esc
Tab
Shift+Tab
Ctrl+Space
Cmd+Enter
Win+H
```

字段：

- Modifiers：Ctrl / Alt / Shift / Cmd / Win。
- Key：单键。

### 8.2 Text command

示例：

```text
/plan
/review
/compact
/status
```

字段：

- Text。
- Add Enter after send。

### 8.3 Mouse action

示例：

```text
Left click
Right click
Mouse down
Mouse up
Scroll
Drag lock
```

### 8.4 System action

示例：

```text
Switch IME
Open Android keyboard
Toggle FN lock
Switch Tool
Send draft
Clear draft
```

### 8.5 Disabled

- 当前键不执行动作。

## 9. 状态机与关键行为

### 9.1 Tool 状态

```text
currentTool: Codex | Claude | Cursor | Antigravity
enabledTools: ordered list
```

事件：

- Tap Tool：currentTool 切到 enabledTools 中下一个。
- Long press Tool：打开工具选择器或 Tool Profiles。

### 9.2 FN 状态

```text
fnState: off | momentary | locked
```

事件：

- Press FN：momentary。
- Release FN：off，除非 locked。
- Double tap FN：locked。
- Tap FN while locked：off。

影响范围：

- 上方 Command Pads。
- 底部 Keyboard Deck。

### 9.3 Trackball 状态

```text
trackballMode: move | scroll | select
mouseButtonState: up | down | locked
```

事件：

- Swipe trackball + move：发送 relative mouse movement。
- Tap trackball：left click。
- Long press trackball：right click。
- Hold press：mouse down。
- Hold release：mouse up。
- Hold long press/double tap：drag lock。
- Mode tap：move -> scroll -> select。

### 9.4 Draft 状态

```text
draftText: string
inputFocused: boolean
sendMethod: type | paste
clearAfterSend: boolean
addEnterAfterSend: boolean
```

事件：

- Tap draft field：focus + show Android IME。
- Tap inline clear：draftText = ""。
- Tap Send：按 sendMethod 发送到电脑。
- Send success + clearAfterSend：清空草稿。

## 10. 默认配置

### 10.1 默认工具组

```text
enabledTools:
1. Codex
2. Claude
3. Cursor
4. Antigravity

defaultOnLaunch: Last used
longPressTool: Open picker
skipDisabledProfiles: true
```

### 10.2 默认轨迹球

```text
Pointer speed: 62%
Acceleration: 35%
Inertia: on
Scroll speed: 48%
Scroll axis: Natural
Haptic strength: 70%
Tick feel: Wheel
Right click: long press 400ms
Hold button: Lockable
Default mode: Move
```

### 10.3 默认 App

```text
Language: 中文
Theme: Hardware Dark
Accent: Teal
Key size: Medium
Haptic style: Wheel
Layout: Right hand
```

### 10.4 默认发送行为

```text
Send method: Type
Send then clear: on
Add Enter after Send: off
Command pads add Enter: on
```

## 11. 视觉设计原则

### 11.1 主风格

默认主题为 Hardware Dark：

- 深暖灰 / 石墨黑底。
- 软黑键帽。
- 青绿色连接和主动作强调。
- Amber 表示 Hold / Drag / FN 副层。
- Coral 只用于 Delete / Clear / Forget 等危险动作。

### 11.2 主题扩展

内置三套：

- Hardware Dark：专业硬件遥控器。
- Fresh Light：浅色、小清新、薄荷/浅青强调。
- Warm Code：暖色、纸感、clay/auburn、文字工具气质。

换肤不改变交互和布局。

### 11.3 主屏原则

- 主屏不放教程说明文字。
- 主屏只保留高频操作。
- Settings 承担帮助、说明、配置。
- 键位位置稳定，避免因主题或 profile 改变肌肉记忆。

## 12. MVP 范围

### P0

- Bluetooth HID 连接与发送键盘/鼠标报告。
- 主控屏基础布局。
- 轨迹球移动、点击、右键、Hold 拖动。
- Send 文本到电脑。
- 底部基础快捷键。
- Device 页诊断。

### P1

- Tool Profile 切换。
- Command Pads Normal / FN。
- Keyboard Deck Normal / FN。
- Settings 四个 tab。
- App 语言选择和三套主题。
- Trackball 完整手感设置。

### P2

- Action Picker 完整配置器。
- Long press 动作。
- 左手布局深度优化。
- 配置导入/导出。
- 更多工具 profile 和自定义 profile。
- 主题自定义高级选项。

## 13. 验收标准

### 主控屏

- 用户可以在 3 秒内看懂当前连接设备、当前 Tool、Send、轨迹球、键盘区。
- 文本框点击后能唤起 Android 输入法。
- 主屏没有 `Voice`、`Append`、`Clear` 大按钮。
- `Esc` 在键盘区左上，`Delete` 在右上，方向键为倒 T，`Space` 为中间偏左宽键。

### 轨迹球

- 滑动轨迹球能稳定移动鼠标。
- 单击轨迹球能左键点击。
- 长按轨迹球能右键。
- Hold + 滑动能拖动/选中。
- Hold lock 有明确视觉状态。

### Settings

- Settings 只有 4 个 tab：Device / Keys / Trackball / App。
- 每个 tab 只显示本类设置，不混杂其它设置。
- Keys 下能进入三个三级页：Tool Profiles / Command Pads / Keyboard Deck。
- App 页语言下拉包含：中文、English、日本語、Español、Português、한국어。

### 诊断

- Device 页能显示 HID Registered、Keyboard、Mouse、Last report。
- Device 页有 Test key、Test click、Test move。

## 14. 开放问题

- `IME` 默认动作：macOS 上建议输入法切换，Windows 上建议 Win+Space 或 Win+H，需要按 host 类型配置。
- Delete 默认动作：主层发 Backspace 还是 Forward Delete，需要结合用户预期命名决定。
- Command Pads 的默认 slash command 需要按工具实际版本维护，建议做成可编辑预设，不写死。
- Send Method 使用 Type 还是 Paste 默认更可靠，需要继续 P0 测试。
- Android 不同输入法语音按钮位置不同，应用只负责聚焦文本框，不负责强制打开语音识别。
