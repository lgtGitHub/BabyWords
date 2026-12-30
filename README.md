<div align="center">
  <img src="icon-512.png" alt="BabyWords 启蒙记录图标" width="104">

  # BabyWords · 启蒙记录

  **记录宝宝每一个新词，看见每一步成长。**

  一款轻量、离线的宝宝中英文词汇记录 Android App。<br>
  无需注册，不申请任何 Android 权限，支持日历统计、导出预览与六种 PDF 版式。

  [English](#english) · [功能亮点](#功能亮点) · [安装使用](#安装到手机) · [源码构建](#从源码构建)

  [![下载 APK](https://img.shields.io/badge/下载_APK-v1.5-4C7DF0?style=for-the-badge&logo=android&logoColor=white)](https://github.com/lgtGitHub/BabyWords/raw/main/dist/BabyWords-v1.5.apk)

  [![Build APK](https://github.com/lgtGitHub/BabyWords/actions/workflows/build.yml/badge.svg)](https://github.com/lgtGitHub/BabyWords/actions/workflows/build.yml)
  [![Android 5.0+](https://img.shields.io/badge/Android-5.0%2B-3DDC84?logo=android&logoColor=white)](#安装到手机)
  [![Java](https://img.shields.io/badge/原生_Java-零第三方依赖-4C7DF0)](#技术实现)
  [![License: MIT](https://img.shields.io/badge/License-MIT-F5A623)](LICENSE)

</div>

## 为什么选择启蒙记录？

- **为中英双语启蒙设计**：英文单词与中文词汇分开记录，学习统计统一汇总。
- **不只记数量，也记掌握程度**：每个词可标记「会听 / 会说 / 会认」，支持多选。
- **看得见的成长轨迹**：月历、按真实日期跨度绘制的词汇增长曲线、每日新增柱与掌握程度分布一目了然。
- **所见即所得的成长报告**：六种 PDF 版式支持导出前逐页预览，确认后再分享或保存。
- **隐私优先**：应用本身不联网，没有账号体系，不申请任何 Android 权限。
- **足够轻量**：纯原生 Java，零第三方依赖，最低支持 Android 5.0。

## 界面预览

| 日历与每日词汇 | 学习统计与增长曲线 |
| --- | --- |
| <img src="docs/images/records.png" alt="启蒙记录日历与每日词汇页面" width="320"> | <img src="docs/images/stats.png" alt="启蒙记录学习统计与增长曲线页面" width="320"> |

> 截图中的应用数据仅用于功能演示，不包含真实儿童信息。

## 功能亮点

### 日历记录

- 月历标记学习日期，今天、选中日期和有记录的日期采用不同视觉状态。
- 点击日期即可查看当天词汇，支持前后翻月与一键回到今天。
- 添加词汇时可修改日期，默认勾选「会听 + 会说」。
- 点击记录可编辑，长按或在编辑窗口中可删除。
- 同一语言下重复添加同一个词时更新掌握程度，不重复计数。

### 学习统计

- 总词汇量、近30天新增两张统计卡片，中英文词汇统一汇总。
- 词汇量增长图：横轴按真实日期跨度展示（学习间隔不再被压平），带整数刻度、每日新增细柱，轻触曲线可查看当天新增与累计词数；PDF 成长报告使用同一套图表。
- 掌握程度分布和每日新增列表。
- 点击每日新增中的日期，可直接跳回对应日期的记录。

### 六种 PDF 导出样式与预览

1. **成长报告**：统计卡片、增长曲线、掌握程度分布与按日明细，A4 自动分页。
2. **精美词卡**：双列彩色词卡，包含序号、掌握徽章与学会日期。
3. **学习清单**：按月分组的表格清单，适合快速浏览与打印。
4. **月度打卡日历**：每月一页日历格，浅蓝底标记有记录的日期，格内显示当天词汇与掌握圆点。
5. **裁剪抽认卡**：每页 8 张带虚线裁切框的词卡，打印后沿虚线裁剪即可做成实体抽认卡。
6. **成长时间轴**：按时间顺序串联每日词汇，适合打印留念。

点选样式后会先生成 PDF 并在应用内逐页预览，可翻页、切换样式，确认后点击「分享 PDF」调起系统分享，可发送到微信 / QQ、保存到网盘，或使用 WPS 等应用打开。PDF 同时保存在：

```text
Android/data/com.babywords.record/files/Documents/pdf/
```

## 安装到手机

**系统要求：Android 5.0 或更高版本。**

1. [直接下载 BabyWords v1.5 APK](https://github.com/lgtGitHub/BabyWords/raw/main/dist/BabyWords-v1.5.apk)，或将仓库中的 `dist/BabyWords-v1.5.apk` 传到手机。
2. 点击 APK 文件，按系统提示允许安装来自当前来源的应用。
3. 安装完成后，打开桌面上的「启蒙记录」即可使用，无需注册或登录。

<details>
<summary>APK 校验信息</summary>

```text
文件：BabyWords-v1.5.apk
大小：94,061 字节
SHA-256：5dae4a5ba4bc988b4546cc81eea95d5299a65031f4bb9f627171da9ba8960973
```

</details>

## 快速上手

1. **添加第一个词**：在首页点击右下角「＋」，输入内容并选择掌握程度。
2. **回顾学习记录**：点击日历日期查看历史词汇，再次添加同一个词可更新掌握状态。
3. **查看成长趋势**：进入底部「统计」，查看总词汇量、近30天新增、增长曲线与掌握程度分布。
4. **导出成长报告**：点击统计页右上角「导出 PDF」，选择样式后先预览各页，确认再分享或保存。

## 数据与隐私

- 词汇数据保存在本机 SQLite 数据库，应用不联网、不申请任何 Android 权限。
- 卸载应用可能清除全部本地记录，请勿在需要保留数据时随意卸载。
- PDF 适合分享与打印，**目前不支持重新导入，不能等同于可恢复备份**。
- 覆盖升级时必须沿用原签名，否则系统会要求先卸载旧版本。

## 从源码构建

当前构建脚本面向 **Windows + Git Bash**，需要：

- JDK 17
- Android SDK Platform 34
- Android Build Tools 34.0.0

> 请将仓库放在纯英文路径中。部分 Android 构建工具无法正确读取含中文的项目路径，可能在资源编译阶段提示目录不存在。

```bash
git clone https://github.com/lgtGitHub/BabyWords.git
cd BabyWords

# 可选：指定 JDK 与 Android SDK；默认读取 /d/1219/tools 下的目录
export JDK_HOME="/path/to/jdk-17"
export ANDROID_HOME="/path/to/android-sdk"

# 签名密码只从环境变量读取，不要写入仓库
export BABYWORDS_KEYSTORE_PASS="你的 keystore 密码"
bash build.sh
```

如果项目根目录没有 `release.keystore`，脚本会首次生成一份，别名为 `babywords`。构建产物位于 `dist/BabyWords-v1.5.apk`。

> 请离线备份签名文件。升级安装必须使用同一签名；CI 中生成的临时签名 APK 仅用于构建验证，不应用于正式版本升级。

GitHub Actions 会优先使用仓库 Secrets 中的正式签名密钥（`BABYWORDS_KEYSTORE_BASE64` 与 `BABYWORDS_KEYSTORE_PASS`），并在签名后校验证书 SHA-256 指纹 `be83ba34…30d3c6f`；未配置密钥时（例如外部 PR）自动退回临时密钥，仅验证能否构建成功。

## 技术实现

| 项目 | 实现 |
| --- | --- |
| 语言与界面 | 原生 Android Java，Material 亮色风格，自定义卡片与徽章 |
| 最低系统 | Android 5.0（API 21），目标 API 34 |
| 本地数据 | SQLite，`(lang, content)` 唯一索引防止重复 |
| 掌握程度 | 位掩码：会听 = 1、会说 = 2、会认 = 4，可组合 |
| 日历与图表 | 自绘 View（Canvas） |
| PDF | `android.graphics.pdf` 原生生成 |
| 第三方依赖 | 无 |

```text
.
├── AndroidManifest.xml          # 应用与组件声明
├── src/com/babywords/record/    # Java 源码
├── res/                         # 布局、样式、图标与文案
├── scripts/                     # 构建与图片生成辅助工具
├── docs/images/                 # 真实应用截图与项目展示图
├── dist/BabyWords-v1.5.apk      # 已签名的 v1.5 安装包
└── build.sh                     # 一键构建脚本
```

## 版本历史

- **v1.5（2026-12-27）**：优化词汇量增长图表，横轴按真实日期跨度展示，新增 Y 轴整数刻度、每日新增细柱与轻触查看详情；PDF 成长报告同步升级。
- **v1.4（2026-12-27）**：新增导出预览（逐页浏览、翻页、换样式、确认后分享）；新增月度打卡日历、裁剪抽认卡、成长时间轴三种导出样式，共六种版式。
- **v1.3（2026-12-27）**：重做导出样式选择弹窗为卡片式选项，补充图标与说明；修复词卡中单词与掌握徽章重叠的问题，统一报告与清单的间距。
- **v1.2（2026-12-19）**：修复 PDF 导出最后一页未结束导致失败的问题；增强中文字体兼容性与错误提示。
- **v1.1**：加入日历视图、掌握程度多选、三种 PDF 导出样式和统计折线图。
- **v1.0**：首个版本，提供基础词汇列表。

## 参与贡献

欢迎通过 [Issues](https://github.com/lgtGitHub/BabyWords/issues) 提交 Bug、设备兼容性问题或功能建议，也欢迎直接发起 Pull Request。提交前请确保 `bash build.sh` 能完成构建，并避免提交签名文件、密码、构建中间产物或真实儿童数据。

## License

本项目采用 [MIT License](LICENSE)。

---

## English

**BabyWords** is a lightweight, offline Android app for tracking a child's English and Chinese vocabulary. It combines a calendar, mastery levels, growth charts, and six PDF export styles with in-app page preview.

- Android 5.0+; native Java; no third-party dependencies.
- No account, no Internet permission, and no Android runtime permissions requested.
- Track listening, speaking, and reading mastery for each word.
- Preview and export a growth report, word cards, checklist, monthly calendar, cut-out flashcards, or a growth timeline.

**Download:** [BabyWords v1.5 APK](https://github.com/lgtGitHub/BabyWords/raw/main/dist/BabyWords-v1.5.apk)

**Build:** Use Windows Git Bash with JDK 17, Android Platform 34, and Build Tools 34.0.0. Set `JDK_HOME`, `ANDROID_HOME`, and `BABYWORDS_KEYSTORE_PASS`, then run `bash build.sh`.

Contributions, bug reports, and feature ideas are welcome. Licensed under the [MIT License](LICENSE).
