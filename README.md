# ChatGPT 流光背景 · Flow

<img src="package/res/drawable-xxxhdpi/ic_flow_foreground.png" width="160" alt="ChatGPT Flow 彩色交织图标">

为 ChatGPT Android 添加循环流光彩色背景和可调磨砂材质的 LSPosed 模块。

[下载最新正式版](https://github.com/NorthWolf8192/ChatGPT-Flow/releases/latest) · [更新记录](CHANGELOG.md)

## 功能

- 在经典流光和 Miuix 原版之间切换。两种主题分别保存流动速度和色彩强度。
- 按钮、输入栏、侧栏、二级菜单及设置分组的磨砂材质。
- 聊天页、侧栏和设置页上下滚动阴影可替换为渐入磨砂。
- 可选键盘黑色遮罩兼容，默认关闭。
- 后台暂停动画，回到前台恢复。
- 模块 App 使用 COUI 的悬浮底栏，分为背景、磨砂、兼容和模块四页。界面跟随系统深浅色，背景与磨砂可实时预览。

## 兼容性

| 项目 | 要求 |
| --- | --- |
| Android | 12L / API 32 及以上。Miuix 原版需要 Android 13 / API 33 |
| 框架 | 支持现代 libxposed API 102 的 LSPosed |
| 目标应用 | ChatGPT 1.2026.349（2634919、2634920、2634921）、1.2026.342（2634214、2634222、2634224）、1.2026.335（2633517、2633521）、1.2026.328（2632815）、1.2026.321（2632100、2632116、2632128、2632129）、1.2026.314（2631421、2631424、2631428、2631431、2631432）、1.2026.307（2630709、2630717、2630718） |
| 作用域 | `com.openai.chatgpt` |
| 模块包名 | `io.github.northwolf8192.chatgptflow` |

适配器核对特定版本的 Compose 绘制入口；ChatGPT 更新后可能需要重新适配。

## 安装

1. 从 [GitHub Releases](https://github.com/NorthWolf8192/ChatGPT-Flow/releases/latest) 下载并安装 `ChatGPT-Flow-版本号.apk`。已安装正式版可直接覆盖升级。
2. 在 LSPosed 中启用「ChatGPT 流光背景」，作用域选择 ChatGPT。
3. 安装或升级后打开一次模块 App，调整外观参数并同步到 LSPosed。
4. 强行停止 ChatGPT，再重新打开。

可在模块 App 的「模块」页开启「隐藏桌面图标」。要恢复图标，在 LSPosed 的模块列表打开「ChatGPT 流光背景」的设置，再关闭该开关。

### 从主题测试版升级

`1.0.44-preview.*` 使用独立包名。安装正式版后，在 LSPosed 停用主题测试版并启用正式版，然后重新打开 ChatGPT。此前正式版的设置会保留，测试版里的主题参数需要在正式版重新设置。

### 从早期测试版迁移

1.0.14 使用新包名和独立发布签名，会作为新的 App 安装。
保留旧版 `app.chatgpt.flow`，首次打开新版时会尝试读取旧模块的外观设置；
完成导入后，在 LSPosed 禁用旧版并启用新版，避免两个模块同时绘制。
1.0.45 起，ChatGPT 启动时优先读取 LSPosed 保存的外观参数，模块 App 进程退出后仍可读取。旧配置会在更新后首次打开模块 App 时同步。

## 外观参数

打开模块，在「背景主题」中选择样式并调整参数，页面顶部会实时预览。选择「Miuix 原版」后，可用「恢复 Miuix 原版参数」重置这一主题的速度和强度。Android 12L 自动使用经典流光。

| 设置 | 默认值 | 范围 |
| --- | --- | --- |
| 流光背景 | 开启 | 开／关 |
| 背景主题 | 经典流光 | 经典流光／Miuix 原版 |
| 流动速度 | 55 | 1–100 |
| 色彩强度 | 经典流光 70%，Miuix 100% | 0–100% |
| 控件磨砂材质 | 开启 | 开／关 |
| 模糊半径 | 22 dp | 0–60 dp |
| 材质底色浓度 | 38% | 0–100% |
| 原阴影区域磨砂 | 开启 | 开／关 |
| 移除键盘黑色遮罩 | 关闭 | 开／关 |

“原阴影区域磨砂”关闭后保持去阴影效果。键盘兼容开启后收起并重新打开键盘。
磨砂采样模块自己的流光背景，不截取聊天消息的屏幕图像。

## 构建

准备 Java 17、Python 3 和 Android SDK。设置 `ANDROID_HOME`，安装 Android 17 SDK 平台与构建工具：

```bash
sdkmanager 'platforms;android-37.0' 'build-tools;36.0.0'
```

首次构建通过 Gradle Wrapper 下载 Gradle 与 COUI 依赖。

```sh
python3 build.py --unsigned
python3 build.py --debug
```

正式签名构建需要设置 `FLOW_KEYSTORE`、`FLOW_KEYSTORE_PASSWORD_FILE`，可选 `FLOW_KEY_ALIAS`（默认 `chatgptflow`）。
签名密钥与密码文件放在源码目录外；CI 应使用加密 Secrets。

```sh
python3 build.py
```

构建脚本运行颜色、材质策略、生命周期与几何测试，通过 Gradle 编译和打包，并核对 APK 内的 LSPosed 加载元数据。
APK 的 `assets/module-source.zip` 附带当前模块源码。源码包不含签名密钥、密码或原版 ChatGPT APK。

GitHub Actions 为 PR 和 `main` 构建调试 APK。`main` 上的新模块版本通过构建后，工作流使用仓库 Actions Secrets `FLOW_KEYSTORE_BASE64` 和 `FLOW_KEYSTORE_PASSWORD` 签名，校验发布证书，并发布 APK 和 `SHA256SUMS`。密钥别名可通过 Actions 变量 `FLOW_KEY_ALIAS` 指定，默认值为 `chatgptflow`。

## 隐私与反馈

模块不申请网络权限，配置仅涉及视觉外观。反馈时请提供 ChatGPT 版本、Android／LSPosed 版本、出现问题的页面和模块日志；截图请先遮挡个人信息。

## 致谢与许可

模块设置界面采用 [COUI](https://github.com/suqi8/coui) 的组件，遵循 [Apache License 2.0](docs/miuix-background-LICENSE.txt)。
感谢 compose-coui-ui、libxposed、LSPosed、R8 与 uber-apk-signer。

模块源码采用 [MIT License](LICENSE)。移植的 Miuix 背景代码与 libxposed Service 采用 Apache 2.0，见 [Miuix 来源与修改](docs/miuix-background.md) 和 [libxposed Service](https://github.com/libxposed/service/tree/102.0.0)。本项目由 NorthWolf8192 维护，与 OpenAI 无关联。
