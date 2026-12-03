<p align="center">
  <img src="docs/logo.png" width="116" alt="豆绘工坊 Logo" />
</p>

<h1 align="center">豆绘工坊 · Pindou Studio</h1>

<p align="center">
  <strong>专为国内与全球拼豆玩家打造的免费开源纯离线工坊（App + Web 双端对等）</strong><br />
  AI 像素风精绘 · 拍照抠图转图纸 · 历史图纸 / 成品智能识别 · 全球 9 大品牌色号实时互转 · EN / 中文双语
</p>

<p align="center">
  <a href="https://github.com/LEFTX1/pindou-studio/releases/latest">
    <img src="https://img.shields.io/github/v/release/LEFTX1/pindou-studio?color=C95A3A&label=%E6%9C%80%E6%96%B0%E7%89%88%E6%9C%AC" alt="最新版本" />
  </a>
  <a href="https://github.com/LEFTX1/pindou-studio/releases">
    <img src="https://img.shields.io/github/downloads/LEFTX1/pindou-studio/total?color=4B7A5A&label=%E7%B4%AF%E8%AE%A1%E4%B8%8B%E8%BD%BD" alt="累计下载" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/License-MIT-4B7A5A" alt="MIT License" />
  <img src="https://img.shields.io/badge/100%25%20%E5%85%8D%E8%B4%B9%E7%A6%BB%E7%BA%BF-%E9%9B%B6%E5%B9%BF%E5%91%8A%20%C2%B7%20%E9%9B%B6%E4%BC%9A%E5%91%98-D97757" alt="免费无广告" />
  <img src="https://img.shields.io/badge/9%20Global%20Brands-MARD%20%C2%B7%20Perler%20%C2%B7%20Hama%20%C2%B7%20Artkal-6B5B53" alt="9大国内外品牌互通" />
</p>

<p align="center">
  <a href="#-界面一览--app--web-双端实拍">界面预览</a> ·
  <a href="#-免费下载与安装">AI 一句话启动 / 免费下载</a> ·
  <a href="#-核心亮点">核心亮点</a> ·
  <a href="#-项目目录与开发者构建">目录与构建</a> ·
  <a href="#-请作者喝杯咖啡--支持独立开发">☕ 请作者喝杯咖啡</a>
</p>

---

## 💡 为什么做「豆绘工坊」？

做拼豆本是一件很治愈的手作，但市面上的拼豆工具常常让人劝退——要么开屏广告满天飞、导出一张高清图纸要开会员；要么只支持海外 Perler / Hama 色号，没有国内玩家常用的 **MARD / COCO / 漫漫 / 盼盼 / 咪小窝** 对照；要么被限制成死板的正方形比例，连横版猫咪或竖版挂件都裁不舒服。

作为一个喜欢写点小工具的独立开发者，我干脆自己用 **Kotlin + Jetpack Compose**（Android App）和 **FastAPI + 纯原生 Canvas**（电脑端 Web 工坊）从零搓了这个 **不到 4.4 MB、纯离线、零广告、无需登录** 的双端小工坊——所有照片算法、图纸识别和作品存档全部在你自己设备本地完成，把原本的快乐还给拼豆本身。

---

## 📱 界面一览 · App + Web 双端实拍

### 🖥️ 电脑端 Web 工坊（Windows / macOS / Linux 纯离线）

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/web_01_studio_zh.png" width="100%" alt="电脑端 Web 工坊中文高清色号画布" /><br />
      <sub><strong>🎨 高清图纸画布 &amp; 实时悬停取色（MARD · 2.6mm · A4）</strong><br />三栏清爽工作台 · 滚轮缩放涂色 · 右侧 9 品牌实时清单</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/web_02_studio_en_baked.png" width="100%" alt="Bead Craft Studio English UI & Melted Ironed Preview" /><br />
      <sub><strong>🔥 EN/中文一键切换 &amp; 仿真熨烫融合预览（Perler · 5mm · US Letter）</strong><br />海外同 SKU 自动去重合并 · 英寸/厘米双单位 · 1:1 打印垫板导出</sub>
    </td>
  </tr>
  <tr>
    <td align="center" colspan="2">
      <img src="docs/screenshots/showcase_ai_realshot.jpg" width="100%" alt="真人实拍护眼保色与 AI 像素画 1:1 去线入格实测总览" /><br />
      <sub><strong>✨ 实拍人像护眼保色 + AI 像素画（豆包 / 即梦 / ChatGPT / Gemini）1:1 无网格/去线入格实测对比</strong></sub>
    </td>
  </tr>
</table>

### 📱 Android 手机端真机实拍（v2.2+）

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/android_v2_onboarding.png" width="225" alt="10秒地区与豆种无痛开屏" /><br />
      <sub><strong>🧭 10 秒地区 / 豆种无痛开屏</strong><br />国内 2.6mm MARD / 海外 5mm / 其他品牌一键定好</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/android_v2_studio.png" width="225" alt="高清色号画布与 Tarjan 体检工作台" /><br />
      <sub><strong>🎨 画布工作台 · 跟拼 &amp; 防断体检</strong><br />镜像 / 色块图 / 跟拼播报 / Tarjan 悬空稳固检测</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/android_v2_bom.png" width="225" alt="9 大品牌实时换算与 CIEDE2000 平替" /><br />
      <sub><strong>🧮 9 品牌互转 &amp; 一键平替清单</strong><br />MARD/COCO/漫漫/盼盼/咪小窝 + Perler/Hama/Artkal</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/03_rect_cropper.jpg" width="225" alt="长方形自由拉伸放大框选" /><br />
      <sub><strong>✂️ 长方形自由拉伸放大框选</strong><br />四边独立拖拽 · 双指缩放 · 比例自适应</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/04_smart_import.jpg" width="225" alt="历史图纸与成品照智能识别" /><br />
      <sub><strong>🔍 历史图纸 / 成品智能识别</strong><br />自动定格 · 剥离标尺 · 避让字码采色</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/06_portfolio_dashboard.jpg" width="225" alt="作品馆与拼豆成就战绩盘" /><br />
      <sub><strong>🏆 作品馆与成就战绩盘</strong><br />6 大勋章墙 · 配色指纹环 · 四图档案对比</sub>
    </td>
  </tr>
</table>

---

## 📥 免费下载与安装

### 🤖 电脑端 Web 工坊 · 一句话让 AI 自动安装启动（零门槛推荐）

> 打开 **Google Antigravity** / **Claude Code** / **Codex** / **Cursor** 对话框，**直接把下面这句话发给 AI**，它会自动帮你克隆仓库、装好 `web-studio` 的 Python 依赖并启动本地浏览器工作台（纯离线运行）：

```text
请帮我克隆并安装运行 https://github.com/LEFTX1/pindou-studio 里的 web-studio 本地拼豆工坊，安装好 Python 依赖后启动服务并在浏览器帮我打开。
```

**English Prompt:**

```text
Please clone https://github.com/LEFTX1/pindou-studio, install the Python dependencies for web-studio, start the local server, and open Pindou Studio in my browser.
```

### 📱 Android 手机直装 APK（纯离线免电脑）

> **安装包体积约 4.3 MB · 支持 Android 8.0 及以上 · 永久免费 · 无广告 · 无内购 · 无需联网与登录**  
> 安装后在 App 右上角点击「**更新**」或前往「**作品馆 → 检查更新**」，即可免梯通过国内加速镜像一键检测并校验 SHA-256 升级，保留全部历史作品数据。

| 下载渠道 | 适用网络 | 直达链接 |
| :--- | :--- | :--- |
| 🚀 **国内加速镜像 1（推荐）** | 国内直连 | [立即下载 v2.2.0 正式签名 APK (ghfast)](https://ghfast.top/https://github.com/LEFTX1/pindou-studio/releases/download/v2.2.0/PindouStudio-v2.2.0-release.apk) |
| ⚡ **国内加速镜像 2（备用）** | 国内直连 | [立即下载 v2.2.0 正式签名 APK (gh-proxy)](https://gh-proxy.com/https://github.com/LEFTX1/pindou-studio/releases/download/v2.2.0/PindouStudio-v2.2.0-release.apk) |
| 🌐 **GitHub Releases 官方发布页** | 全部版本与更新日志 | [前往 Releases 页面](https://github.com/LEFTX1/pindou-studio/releases/latest) |

> 💡 也可以直接对 AI 说：`帮我从 https://github.com/LEFTX1/pindou-studio/releases 下载最新签名 APK 或从源码编译一份 Android 安装包`。

---

## ✨ 核心亮点

- **🧭 10 秒地区/豆种无痛开屏 + 极简工作台（v2.2.0 新增）**
  - 首次打开只需选一次常用地区与拼豆品牌（国内 2.6mm MARD / 海外 5mm Perler-Hama-Artkal / 其他国内品牌），后续页面自动按偏好简洁呈现，低频算法微调与可选 AI 接口配置统一收进「**设置**」，彻底告别满屏术语与复杂参数；
- **🎨 3 步「AI 像素风精绘 + 高度自由本地转图」工作流（可选进阶）**
  - 支持 **导入原图 ➔ AI 按精修 Prompt 重绘像素画（Q版萌化 / 写实像素 / 8-bit 硬朗 / 扁平赛璐珞 / 白底贴纸、眼神高光、轮廓风格、背景策略及全自定义 Prompt）➔ 本地 FFT 亚节距 1:1 无损入格 + 0 API 消耗实时精调（原生锁定/自定义 12~128 格、6~48 控色、3 档净噪、白底自动镂空、H5 描边）**；
  - 兼顾隐私与零门槛：内置 **Gemini 原生多模态 / OpenAI `/images/edits` / OpenAI 兼容 Chat 中转 / 托管网关（Token/卡密）** 四协议支持（密钥由系统 KeyStore AES 加密仅存本机）；不配置 Key 亦可一键复制定制 Prompt 到免费 AI 渠道出图后一键导回入格！
- **🪄 纯离线拍照转拼豆兜底（`PIXEL_ART_CEL` 像素画风 + `PHOTO_REFINED`）**
  - 无网络时可随时切回「极速纯离线转图」：默认「**像素画风精绘（PIXEL_ART_CEL）**」结合多轮 OKLab 双边平坦化与线性时间 Felzenszwalb 区域合并，将实拍照片直接抽象为干净利落的平铺色块画风；可选「原图精修」「异形抠图描边」「超像素贴边抽象」「动漫锐利众数」，并内置成对眼部定位与防偏绿护栏。
- **🧵 沉浸式跟拼、物理防断体检 & 熨烫火候预演**
  - **Tarjan 割点防断体检 & 一键 `H2` 加固**：纯离线图论实时扫描仅斜角搭接或单豆悬空桥接的风险位并红框高亮，点击即可用半透支撑豆物理补强；
  - **跟拼模式 + 胶带反面镜像**：逐行高亮点亮当前拼豆行并实时生成 RLE 游程色号播报（如 `M9×21 · G14×1`），支持背面胶带镜像翻转；
  - **单指连续滑涂 + 熨烫火候实时预览**：画布支持单指滑动连涂/连擦（双指缩放不受影响），成品预览支持 `0% ↔ 100%` 实时调节熨烫融豆火候。
- **✂️ 长方形自由拉伸框选 · 系统相册直达**
  - 全场景默认直接调起手机**原生系统相册**（告别繁琐文件管理器），自动矫正 EXIF 横竖拍方向；
  - 支持双指缩放（`1× ~ 6×`）、`90°` 旋转与四边自由拉伸长宽，并支持「**按裁剪比例自适应长方形格数**」（例如框选 `2:1` 区域自动匹配 `40×20` 格），同时提供独立宽高滑块（`12 ~ 128` 格）与 `29 / 40 / 48 / 52 / 72 / 96×96 双板超精` 预设。
- **🧩 历史外部图纸、AI 像素画 & 成品照一键对齐还原**
  - 在小红书、AI 生图或拼豆工具保存的无网格像素画 / 带字码网格图 / 拼好烫好实物照，均可一键识别导入：
  - 离线通过 **FFT 频谱分析 + 亚节距相位扫描** 自动锁定无网格 AI 像素画原生节距（如 `90×50` / `100×100`）并 1:1 无损入格；对于带字码图纸则自动剥离标尺并**避让色号文字内环中位采色**，导入画布即可精修导出。
- **🏷️ 全球 9 大品牌色卡互通、EN/ZH 双语界面 & 1:1 A4/Letter 真实尺寸 PDF 垫板**
  - 内置 221 基准中英双语色卡与全球 **9 大品牌**实时互转：**MARD / COCO / 漫漫 / 盼盼 / 咪小窝**（国内主流）+ **Perler (103 色) / Hama Midi (92 色) / Artkal-C (174 色) / Artkal-S (199 色)**（严格过滤实心常规豆），海外同 SKU 自动合并去重计数，支持基于 **CIEDE2000** 缺豆平替与一键全局换色；
  - App 与 Web Studio 均支持 **EN / 中文** 一键切换与英寸（`in`）/ 厘米（`cm`）双单位物理规格，支持 `2.6mm`（52 板）/ `5.0mm`（29 板）换算，一键导出 **1:1 真实尺寸 A4 / US Letter (`8.5×11"`) 分页打印 PDF（自带 2.0cm 校准尺）**、高清 PNG 施工图、JPG 热熨效果图、9 品牌 CSV 清单及 `.pindou.json` 可编辑工程。
- **🏆 作品馆四图档案与成就统计盘**
  - 每件作品支持选填关联【参考图 / 拼豆图纸 / 拼好的图 / 烫好的图】4 个过程槽位并支持点击大图对照；
  - 自动累计总拼豆数、完工面积与豆链长度，解锁 **6 大成就勋章**，生成专属配色指纹环形图与用豆量排行，支持随时重命名。

---

## ☕ 请作者喝杯咖啡 · 支持独立开发

**豆绘工坊完全免费、无广告、不做会员收费。**  
这个 App 都是我利用业余时间一点点打磨功能、真机跑图调算法做出来的，后续还会继续迭代更多玩家呼声高的实用能力（比如分区拼豆引导、分块大板拼接预览、更多色系扩展等）。

如果它正好帮你省下了找图纸、对齐色号的时间，或者让你愉快地完成了一件满意的拼豆作品：
- 欢迎点亮右上角一颗 **⭐ Star**，这就是对独立开发者最大的鼓励；
- 如果愿意请作者喝一杯咖啡 / 奶茶 ☕，扫码随喜支持，非常感谢你的每一份喜欢！

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/donate/wechat_pay.png" width="220" alt="微信支付赞赏码" /><br />
      <strong>💚 微信扫一扫 · 请喝杯咖啡</strong>
    </td>
    <td align="center" width="50%">
      <img src="docs/donate/alipay.jpg" width="220" alt="支付宝收款码" /><br />
      <strong>💙 支付宝扫一扫 · 请喝杯咖啡</strong>
    </td>
  </tr>
</table>

---

## 📂 项目目录与开发者构建

<details>
<summary>点击展开仓库目录结构与本地构建命令（适合开发者）</summary>

```text
pindou-studio/
├── AGENTS.md                 # 仓库架构与代码规范契约（后续改动强制遵守）
├── CONTRIBUTING.md           # 贡献指引与提交流程
├── LICENSE                   # MIT License
├── pyproject.toml            # Python Ruff & pytest 配置
├── .editorconfig             # 跨语言缩进与编码规范
├── .github/workflows/ci.yml  # GitHub Actions CI（Python/静态检查/Android 构建测试）
├── android-app/              # Android 客户端（Kotlin + Jetpack Compose）
│   └── app/src/main/kotlin/com/pindoustudio/app/
│       ├── engine/converter/ # 拍照转拼豆模块化引擎（调色/抠底/瞳孔/采样/ICM）
│       ├── engine/recognizer/# 外部图纸与成品识别引擎
│       └── ui/{tabs,components,portfolio}/ # 模块化 Compose UI
├── web-studio/               # 本地 Python Web 工坊、CLI、核心算法库与单测
│   ├── pindou_core/          # MARD 221 标准色卡、量化算法与导出模块
│   ├── app/                  # FastAPI 后端与静态页面
│   ├── tests/                # Core & API 自动化测试
│   └── requirements.txt      # 运行与测试依赖清单
├── scripts/                  # 质量门禁（verify_repo.py）、交付同步与 manifest 脚本
├── tests/                    # 仓库级脚本与资产一致性测试
├── deliveries/               # 更新前后对照交付档案馆（HTML + CSS + JS + JSON）
├── docs/                     # Logo、真机预览截图与赞赏码资源
└── update/                   # 在线热更新清单（version.json）
```

- **Android 客户端编译与单测**：
  ```bash
  cd android-app
  ./gradlew testDebugUnitTest lintDebug assembleRelease
  ```
- **Python 工坊与全仓静态校验**：
  ```bash
  python scripts/verify_repo.py
  pytest -v
  python web-studio/run_app.py
  ```

</details>

---

<p align="center">
  遇到 Bug 或有新功能建议？欢迎直接提交 <a href="https://github.com/LEFTX1/pindou-studio/issues">GitHub Issues</a> 💬<br />
  如果「豆绘工坊」对你的拼豆时光有帮助，别忘了点个 ⭐ <strong>Star</strong> 支持一下！
</p>

---

## ⭐ Star History

[![Star History Chart](https://api.star-history.com/svg?repos=LEFTX1/pindou-studio&type=Date)](https://www.star-history.com/#LEFTX1/pindou-studio&Date)
