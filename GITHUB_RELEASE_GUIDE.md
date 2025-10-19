# 📤 GitHub发布完整指南

本指南将帮助你将ADjump项目上传到GitHub并发布Release版本。

## 🎯 准备工作

### 1. 确保有Release版本的APK

在Android Studio中构建Release APK：

1. 点击 `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`
2. 等待构建完成
3. 找到APK：`app/build/outputs/apk/release/app-release.apk`
4. 将APK重命名为：`ADjump-v1.0.0.apk`

### 2. 准备发布文件

将构建好的APK复制到项目根目录或单独的release文件夹：

```bash
mkdir -p release
cp app/build/outputs/apk/release/app-release.apk release/ADjump-v1.0.0.apk
```

## 📦 上传到GitHub

### 步骤1：初始化Git仓库（如果还没有）

```bash
cd "/Users/s/card generate/ADjump"
git init
git add .
git commit -m "🎉 初始提交: ADjump v1.0.0"
```

### 步骤2：在GitHub创建仓库

1. 访问 https://github.com/new
2. 填写信息：
   - **Repository name**: `ADjump`
   - **Description**: `一款基于Android无障碍服务的开屏广告自动跳过应用`
   - **Public** 或 **Private**（根据你的需求）
   - 不要勾选 "Initialize with README"（我们已经有了）
3. 点击 `Create repository`

### 步骤3：推送代码到GitHub

复制GitHub提供的命令，或使用：

```bash
git remote add origin https://github.com/你的用户名/ADjump.git
git branch -M main
git push -u origin main
```

## 🚀 创建Release版本

### 方式1：通过GitHub网页

1. **进入Releases页面**
   - 在仓库页面，点击右侧的 `Releases`
   - 或访问：`https://github.com/你的用户名/ADjump/releases`

2. **创建新Release**
   - 点击 `Create a new release` 或 `Draft a new release`

3. **填写Release信息**

   **Tag version**（标签）:
   ```
   v1.0.0
   ```

   **Release title**（标题）:
   ```
   ADjump v1.0.0 - 首次发布
   ```

   **描述**（复制下面的模板）:
   ```markdown
   ## 📱 ADjump v1.0.0

   广告跳过助手首次正式发布！🎉

   ### ✨ 功能特性

   - ✅ 智能识别开屏广告
   - ✅ 自动点击跳过按钮
   - ✅ 支持多种广告格式（文本、资源ID、位置识别）
   - ✅ 精准的位置过滤（右上角区域）
   - ✅ 过滤系统应用和Launcher
   - ✅ 轻量级，不影响性能
   - ✅ 完全免费，无内购
   - ✅ 不收集个人信息

   ### 📥 安装说明

   1. 下载下方的 `ADjump-v1.0.0.apk`
   2. 在手机上允许"安装未知来源应用"
   3. 点击APK文件进行安装
   4. 打开应用并按照提示启用无障碍服务
   5. 完成！现在开屏广告会被自动跳过

   ### ⚙️ 系统要求

   - **最低版本**: Android 7.0 (API 24)
   - **推荐版本**: Android 10 及以上
   - **权限**: 需要开启无障碍服务权限

   ### 🔍 支持的广告检测方式

   1. **文本关键词**: `跳过广告`、`skip ad`、`关闭广告` 等
   2. **资源ID**: `skip_button`、`close_ad`、`ad_skip` 等
   3. **位置识别**: 右上角区域的小型按钮
   4. **符号识别**: `×`、`✕` 等关闭符号

   ### 🛡️ 隐私保护

   - ✅ 完全本地运行，无网络请求
   - ✅ 不收集任何用户数据
   - ✅ 开源透明，代码可审计
   - ✅ 无障碍服务仅用于识别跳过按钮

   ### 📝 已知问题

   - 部分特殊实现的广告可能无法识别
   - 某些应用可能需要多次启动才能生效

   ### 🐛 问题反馈

   如遇到问题或有建议，请在 [Issues](https://github.com/你的用户名/ADjump/issues) 页面反馈。

   ### 📚 相关文档

   - [使用说明](https://github.com/你的用户名/ADjump#使用方法)
   - [构建指南](https://github.com/你的用户名/ADjump#构建项目)
   - [常见问题](https://github.com/你的用户名/ADjump#常见问题)

   ---

   **完整更新日志**: https://github.com/你的用户名/ADjump/commits/v1.0.0
   ```

4. **上传APK文件**
   - 在页面下方 "Attach binaries by dropping them here or selecting them" 区域
   - 将 `ADjump-v1.0.0.apk` 拖拽进去
   - 或点击选择文件上传

5. **发布**
   - 确认信息无误
   - 点击 `Publish release`

### 方式2：使用GitHub CLI（可选）

如果你安装了GitHub CLI：

```bash
# 创建release并上传APK
gh release create v1.0.0 \
  release/ADjump-v1.0.0.apk \
  --title "ADjump v1.0.0 - 首次发布" \
  --notes-file release-notes.md
```

## 📝 更新README中的链接

发布完成后，记得更新README.md中的链接：

1. 将 `你的用户名` 替换为你的实际GitHub用户名
2. 下载链接会自动指向最新版本

## 🔄 后续版本更新流程

### 1. 修改版本号

编辑 `app/build.gradle.kts`:

```kotlin
versionCode = 2        // 递增
versionName = "1.1.0"  // 更新版本号
```

### 2. 重新构建APK

```bash
# 在Android Studio中构建或使用命令
./gradlew assembleRelease
```

### 3. 提交代码

```bash
git add .
git commit -m "🚀 发布 v1.1.0 版本"
git tag v1.1.0
git push origin main
git push origin v1.1.0
```

### 4. 创建新的Release

重复上面的"创建Release版本"步骤，使用新的版本号和APK文件。

## 📊 添加徽章（可选）

在README.md顶部添加：

```markdown
![GitHub release](https://img.shields.io/github/v/release/你的用户名/ADjump)
![GitHub all releases](https://img.shields.io/github/downloads/你的用户名/ADjump/total)
![GitHub stars](https://img.shields.io/github/stars/你的用户名/ADjump)
```

## 🎯 验证发布

发布完成后，检查：

1. ✅ Release页面显示正确: `https://github.com/你的用户名/ADjump/releases`
2. ✅ APK可以下载
3. ✅ README中的链接正常工作
4. ✅ 下载链接格式：`https://github.com/你的用户名/ADjump/releases/download/v1.0.0/ADjump-v1.0.0.apk`

## 🌟 推广建议

发布后可以：

1. 在相关社区分享（酷安、GitHub、Reddit等）
2. 添加项目到 awesome-android 列表
3. 写一篇博客介绍项目
4. 在社交媒体宣传

## 📱 用户下载体验

用户访问你的仓库时：

1. 在README顶部看到下载链接
2. 点击进入Releases页面
3. 下载最新版本的APK
4. 按照说明安装使用

## 🔒 安全建议

如果使用签名APK：

1. **不要**将密钥库文件上传到GitHub
2. **不要**在代码中暴露密钥密码
3. 密钥库文件已在.gitignore中排除
4. 考虑使用GitHub Secrets存储敏感信息

---

🎉 完成！你的项目现在已经可以在GitHub上公开下载了！

