# 广告跳过助手 (ADjump)

<div align="center">

![ADjump Logo](https://img.shields.io/badge/ADjump-v1.0.0-blue.svg)
![Android](https://img.shields.io/badge/Android-7.0%2B-green.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

一款基于Android无障碍服务的开屏广告自动跳过应用。

[📥 下载APK](https://github.com/theOrangeShi/ADjump/releases/latest) | [📖 使用文档](#使用方法) | [🐛 问题反馈](https://github.com/theOrangeShi/ADjump/issues)

</div>

---

## 功能特性

- ✅ 智能识别开屏广告
- ✅ 自动点击跳过按钮
- ✅ 支持多种广告格式
- ✅ 轻量级，不影响性能
- ✅ 完全免费，无内购
- ✅ 不收集个人信息

## 工作原理

本应用使用Android的无障碍服务(Accessibility Service)技术：

1. 监听窗口状态变化事件
2. 检测屏幕上的UI元素
3. 识别包含"跳过"、"关闭"等关键词的按钮
4. 自动执行点击操作

## 📥 下载安装

### 下载APK

**方式1：从Releases下载（推荐）**

访问 [Releases页面](https://github.com/theOrangeShi/ADjump/releases/latest) 下载最新版本APK。

**方式2：自行构建**

参见下方[构建项目](#构建项目)章节。

### 安装步骤

1. 下载 `ADjump-v1.0.0.apk` 文件
2. 在手机上允许"安装未知来源应用"
3. 点击APK文件进行安装
4. 安装完成后打开应用

## 使用方法

1. 打开应用
2. 点击"启用服务"按钮
3. 在系统无障碍设置中找到"广告跳过助手"
4. 开启服务开关并确认授权
5. 返回应用，确认服务状态为"运行中"
6. 现在可以正常使用其他应用，广告会自动跳过！

## 📸 应用截图

<details>
<summary>点击查看截图</summary>

<!-- 在这里添加应用截图 -->
主界面展示服务状态和使用说明

</details>

## 技术栈

- **语言**: Kotlin
- **最低Android版本**: Android 7.0 (API 24)
- **目标Android版本**: Android 14 (API 34)
- **主要技术**:
  - Accessibility Service (无障碍服务)
  - Material Design 3
  - ViewBinding
  - Kotlin Coroutines

## 项目结构

```
app/
├── src/main/
│   ├── java/com/adskipper/app/
│   │   ├── MainActivity.kt              # 主界面
│   │   ├── service/
│   │   │   └── AdSkipperService.kt      # 无障碍服务核心逻辑
│   │   └── util/
│   │       └── AccessibilityUtil.kt     # 工具类
│   ├── res/
│   │   ├── layout/
│   │   │   └── activity_main.xml        # 主界面布局
│   │   ├── values/
│   │   │   ├── strings.xml              # 字符串资源
│   │   │   ├── colors.xml               # 颜色资源
│   │   │   └── themes.xml               # 主题样式
│   │   └── xml/
│   │       └── accessibility_service_config.xml  # 无障碍服务配置
│   └── AndroidManifest.xml              # 应用清单
└── build.gradle.kts                      # 模块构建配置
```

## 🔨 构建项目

### 环境要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 34
- Gradle 8.2+

### 构建Debug版本（开发测试）

1. **克隆项目**
   ```bash
   git clone https://github.com/你的用户名/ADjump.git
   cd ADjump
   ```

2. **使用Android Studio**
   - 打开Android Studio
   - 选择 `File` → `Open` → 选择项目目录
   - 等待Gradle同步完成
   - 点击 `Run` 按钮或按 `Shift+F10`

3. **使用命令行**（如果gradlew正常）
   ```bash
   ./gradlew assembleDebug
   # APK位置: app/build/outputs/apk/debug/app-debug.apk
   ```

### 构建Release版本（正式发布）

**方式1：使用Android Studio（推荐）**

1. 点击菜单：`Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`
2. 等待构建完成
3. 点击通知中的 `locate` 查看APK
4. APK位置：`app/build/outputs/apk/release/app-release.apk`

**方式2：创建签名APK（更专业）**

1. 点击菜单：`Build` → `Generate Signed Bundle / APK`
2. 选择 `APK`
3. 创建或选择密钥库
4. 填写密钥信息
5. 选择 `release` 构建类型
6. 完成构建

### 修改版本号

编辑 `app/build.gradle.kts`：

```kotlin
defaultConfig {
    applicationId = "com.adskipper.app"
    minSdk = 24
    targetSdk = 34
    versionCode = 1        // 修改这里（整数，每次递增）
    versionName = "1.0.0"  // 修改这里（语义化版本）
}
```

## 支持的广告类型

应用能够识别和跳过以下类型的广告：

- 开屏广告 (启动页广告)
- 包含"跳过"、"关闭"按钮的广告
- 常见广告SDK的广告 (如字节跳动、腾讯优量汇等)

## 隐私说明

本应用：
- ✅ 仅在本地运行，不联网
- ✅ 不收集任何用户数据
- ✅ 不上传任何信息
- ✅ 开源透明
- ✅ 无障碍服务仅用于识别跳过按钮

## 免责声明

本应用仅供学习和研究使用，请遵守相关法律法规和应用服务条款。使用本应用所产生的一切后果由使用者自行承担。

## 常见问题

### Q: 为什么需要无障碍服务权限？
A: 无障碍服务是Android提供的辅助功能API，允许应用读取屏幕内容并执行点击操作。这是实现自动跳过广告的核心技术。

### Q: 应用安全吗？
A: 应用完全开源，所有代码可见。不联网、不收集数据，仅在本地运行。

### Q: 为什么有些广告跳过不了？
A: 某些应用的广告可能使用了特殊的实现方式，或者广告跳过按钮没有明确的文本标识，导致无法识别。我们会持续优化识别算法。

### Q: 应用会影响手机性能吗？
A: 应用非常轻量级，仅在检测到窗口变化时进行工作，对性能影响极小。

## 开发计划

- [ ] 添加白名单功能（排除特定应用）
- [ ] 添加统计功能（记录跳过次数）
- [ ] 优化识别算法
- [ ] 支持更多广告类型
- [ ] 添加日志查看功能

## 贡献

欢迎提交Issue和Pull Request！

## 许可证

MIT License

Copyright (c) 2025 AdSkipper

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

# ADjump
