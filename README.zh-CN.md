<img align="right" width="82" alt="Viboard" src="docs/images/viboard.svg">

# Viboard

[English](README.md) · [安装](#安装) · [按住说话](#按住说话) · [Quick Write](#claude-quick-write) · [常用操作](#常用操作) · [隐私说明](PRIVACY.md)

**提示词都说完了，还得回桌前按回车？**

Viboard 让你用 Android 手机遥控电脑。拇指滑动轨迹球，点进 Claude Code、Codex 或 Cursor 的输入框，唤起电脑听写。确认文字后，在手机上按回车发送。

只要在蓝牙范围内、看得清屏幕，就能离开桌子继续工作。电脑或连到电脑的耳机负责收音，手机通过蓝牙发送快捷键和鼠标操作。电脑无需安装 Viboard 客户端。

**[下载 Android APK · v0.1.0-beta.1](https://github.com/fullcircle-24/viboard/releases/download/v0.1.0-beta.1/Viboard-0.1.0-beta.1.apk)** · [更新说明和 SHA-256 校验值](https://github.com/fullcircle-24/viboard/releases/tag/v0.1.0-beta.1)

<p align="center">
  <img src="docs/images/home-zh.webp" width="29%" alt="红魔连接 Windows 后的主页，轨迹球下方有电脑听写和回车键">
  <img src="docs/images/keys-zh.webp" width="29%" alt="Win 方案的按键设置，按住说话设为右 Ctrl">
  <img src="docs/images/hold-zh.webp" width="29%" alt="按住说话的快捷键选择页，右 Ctrl 已选中">
</p>

*左图是红魔 10 Air 连上 Windows 后的「电脑听写」键。中、右图在模拟器中演示如何把它改为「按住说话」，以右 Ctrl 为例。[查看 Mac 方案](README.md)。*

## 安装

在手机上[下载签名 APK](https://github.com/fullcircle-24/viboard/releases/download/v0.1.0-beta.1/Viboard-0.1.0-beta.1.apk)，打开文件并按系统提示安装。这个版本是公开测试版，安装时无需电脑或 USB 调试。

手机需运行 Android 9 或更高版本，且系统开放 **蓝牙 HID Device** 功能。电脑需能连接蓝牙键盘和鼠标。部分手机可以配对、连接耳机，但系统不允许手机充当键鼠。

**已装过调试版？** 如果签名不同，Android 会拒绝覆盖安装。先记下自定义快捷键和轨迹球设置，再卸载旧版。卸载会清除应用设置。

<details>
<summary>从源码构建调试版（可选）</summary>

在电脑上安装 Git、Bash、`zip`、JDK 17 或更高版本及 Android SDK 命令行工具。设置 `JAVA_HOME` 和 `ANDROID_HOME`，将 `sdkmanager` 和 `adb` 加入 PATH。手机开启 USB 调试，连接电脑并允许调试后，运行以下命令。

```bash
git clone https://github.com/fullcircle-24/viboard.git
cd viboard
sdkmanager "platforms;android-36" "build-tools;36.1.0" "platform-tools"
bash scripts/build-apk.sh --check
adb install -r build/viboard-debug.apk
```

安装后即可拔掉数据线。构建脚本、签名和升级细节见[构建说明](docs/BUILD.md)。

</details>

## 配对后检查「输入设备」

在部分红米、红魔手机上，**配对成功后还要连接「输入设备」**。打开手机的 **系统设置 → 蓝牙 → 已配对的电脑 → 设备详情**，找到「用于」下的 **输入设备**，打开开关并确认显示「已连接到输入设备」。只连上「通话」或「媒体音频」时，电脑收不到键鼠操作。其他系统的名称和位置可能不同，没有单独开关时，以 Viboard 主页的「HID 已连接」为准。

「输入设备」负责键鼠控制。Viboard 的「电脑听写」键只发送快捷键，手机不会录音或传送语音。使用蓝牙耳机时，请把耳机连接到电脑，并在电脑上选它作为麦克风。

## 第一次用语音发送提示词

1. **配对电脑。** 打开 Viboard 并允许蓝牙权限，点 **设置 → 设备 → 允许电脑发现手机**。在 120 秒内，从电脑的蓝牙设置添加手机。回到 Viboard，若未自动连接，进入 **已配对的电脑**，在目标电脑旁点 **连接 HID**。看到 **HID 已连接** 后再操作。
2. **选择方案。** 在主页点 **Mac** 或 **Win**。两套快捷键分别保存。要换一台电脑，请到 **设置 → 设备 → 已配对的电脑** 选择连接目标。
3. **选好听写方式。** 如果电脑上按一下快捷键就能启停听写，在 **设置 → 按键 → 麦克风 · 轻点** 选相同的键。Mac 默认是左 Option，Win 默认是左 Alt。如果电脑要求一直按住，请先[设置按住说话](#按住说话)。
4. **先在空白文档试一次。** 滑动轨迹球，轻点定位光标。轻点「电脑听写」。若已开启「按住说话」，说话时请一直按着话筒键。等电脑出现听写提示后再开口。看清文字后再按回车，聊天窗口可能会直接发送。

### 按住说话

**默认关闭。** 在 **设置 → 按键 → 按住说话** 选择电脑要求的单键或组合键。左右键可以分别选择。例如，搜狗在 Mac 上用右 Option，就在主页选 **Mac**，再到这里选 **右 Option**。

话筒键会显示「按住说话」。手指按下时，电脑收到按键，松手或滑出键面就释放。此时轻点和长按暂停，FN 仍可用。选择「关闭按住模式」即可恢复原来的配置。「长按后单发」只在松手时触发一次。

#### Claude Quick Write

先在 Claude Desktop 的 **Quick write** 下打开 **Dictate anywhere**，再进入 Viboard 的「按住说话」，根据用途选择一个[默认快捷键](https://support.claude.com/en/articles/18981055-use-quick-write-in-claude-desktop)。

| 电脑系统 | Viboard 方案 | 听写 | 语音代写或改稿 |
| --- | --- | --- | --- |
| macOS | Mac | 右 Command | 右 Command + 右 Option |
| Windows 或 Linux（X11） | Win | 右 Ctrl | 右 Ctrl + 右 Shift |

如果在 Claude 中改过快捷键，以实际设置为准。Quick Write 在 Linux 上目前仅支持 X11。Viboard 已提供这些按键预设，尚未用 Claude 实测完整听写流程。

首次连接成功后回到主页，会看到[「快速上手」](docs/images/quick-start-zh.webp)。以后可从 **设置 → 设备 → 快速上手** 重新打开，点「设置语音快捷键」修改当前的轻点或按住动作。

## 常用操作

| 想做什么 | 手机上怎么操作 |
| --- | --- |
| 移动、左键、右键 | 滑动球面移动指针，轻点是左键。按住球面约 0.4 秒，等光圈合拢后松手是右键。 |
| 滚动页面 | 沿轨迹球任一侧的刻度上下滑。 |
| 拖动或选中文字 | 从「按住」滑到球面，松手结束。双击「按住」或原地长按 0.45 秒可锁定拖动，再点一次释放。 |
| 切换输入法或点鼠标中键 | 轻点轨迹球右侧键。在 **设置 → 按键 → 轨迹球右侧键** 选择功能。 |
| 缩放、切换桌面 | 长按右侧键 0.45 秒锁定。沿刻度上滑放大、下滑缩小。从左刻度向内划切到上一个桌面，从右刻度向内划切到下一个。轻点锁定键退出。 |
| 切换应用 | **FN + 空格** 在 Windows 上发送 Alt+Tab，在 Mac 上发送 Cmd+Tab。 |
| 调手感 | 在 **设置 → 轨迹球** 调节灵敏度、加速度、阻尼和震动。默认只在手机预览，打开「同步移动电脑指针」后本次试滑可移动电脑指针，不会单击。 |
| 换肤或切换语言 | 进入 **设置 → 显示**，可选主题，语言支持中文、英文或跟随系统。 |

**输入 `/` 却打出 `、` 时**，可把右侧键设为「切换输入法」，再选电脑实际使用的切换快捷键。Viboard 读不到电脑当前的输入法和焦点，发斜杠命令前请看一眼电脑的输入法指示。

<details>
<summary>快捷键、命令面板与草稿</summary>

- **设置 → 按键 → 键盘快捷键** 可为固定键位的轻点、FN、长按分别分配快捷键、预设文本或禁用，重启后保留。在「按住」页可以为除 FN 以外的键盘按键选择单键或组合键。按住期间是否连发由电脑决定。旧版的鼠标和系统动作需重新绑定。当前版本尚未开放工具配置切换和自由布局。
- **设置 → 按键 → 命令面板** 可改草稿上方的四个命令，修改仅在本次会话有效。有的命令会自动回车，在终端使用前请确认。
- 草稿按美式键盘映射发送可打印的 ASCII。中文等 Unicode 文本请用电脑端听写。离线开始的草稿、目标电脑变更、包含换行或制表符时，发送前会请你确认。Windows 的 CRLF 换行只发送一次回车。
- 长命令可能需要几秒。点「停止发送」会取消待发按键，包括回车。打开设置、离开应用或切换电脑也会停止待发内容。电脑上已输入的字会保留。发送期间可移动指针，点击或拖选前需等发送结束或手动停止。

</details>

## 常见问题

- **切换电脑。** 到 **设置 → 设备 → 已配对的电脑** 选择目标。若从系统蓝牙设置返回时连接按钮变灰，请在 Viboard 里等几秒，让 HID 重新注册。从 Linux 切回 Mac 的流程还需真机复测。

- **一直无法连接。** 若出现「HID 暂不可用」，说明系统在 10 秒内没有返回 HID 服务。稍后服务就绪会自动继续。实测一加 LE2120 的 Android 11 系统版本 `LE2120_11_A.21` 禁用了该服务，普通蓝牙配对无法解决。此结论仅针对该系统版本。
- **显示已注册，电脑却没反应。** 注册成功后仍需连接电脑。如果配对早于 HID 注册，保持 Viboard 打开，在电脑端移除配对后重新添加。出现多个新电脑时请手动选择。
- **点麦克风没出字。** 先在电脑键盘上试同一个快捷键，确认听写能启动，并检查电脑选择的麦克风。使用蓝牙耳机时请把耳机连到电脑。
- **缩放、切桌面不生效。** 缩放使用 Ctrl 或 Cmd 加美式键盘的 `=`、`-`，一次最多六档。切桌面在 Windows 上用 Win+Ctrl+左右方向键，在 Mac 上用 Control+左右方向键。效果取决于电脑的键盘布局、系统快捷键和当前应用。
- **想打开 Windows 任务视图。** 把 FN 层空格键设为 Win+Tab。早期版本中与旧默认值相同的 Cmd+Tab 会一次性迁移为 Alt+Tab，请检查自定义设置。

## 项目信息

应用不申请联网或录音权限。详见[隐私说明](PRIVACY.md)、[视觉素材说明](ASSETS.md)、[皮肤设计](docs/home-skins.md)和[布局规划](docs/future-flexible-layout-backlog.md)。[交互规格](docs/zh/vibe-coding-remote-prd-interaction-spec.md)和[技术方案](docs/zh/android-bluetooth-hid-remote-tech-plan.md)是早期设计稿。

Viboard 自有代码采用 [MIT 许可](LICENSE)。键盘、鼠标 HID 报告描述符中的 WearMouse 部分遵循 [Apache 2.0 及第三方署名说明](THIRD_PARTY_NOTICES.md)。
