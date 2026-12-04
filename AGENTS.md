# Repository Architecture & Engineering Standards (`pindou-studio`)

本文档规定 **豆绘工坊（Pindou Studio）** 的目录组织、模块边界、代码风格、零冗余原则与验证门禁。  
**所有后续改动（人工或 AI Agent）均须严格遵守本规范，不得破坏已建立的模块化结构与代码纪律。**

---

## 1. 仓库目录组织（Directory Contract）

```text
pindou-studio/
├── AGENTS.md                 # 本架构与编码契约（长期约束）
├── CONTRIBUTING.md           # 本地构建、测试与发布流程
├── LICENSE                   # MIT 开源协议
├── README.md                 # 项目主页、截图与镜像下载入口
├── pyproject.toml            # Python 工具链（Ruff / pytest）统一配置
├── .editorconfig             # 跨语言缩进、编码与换行符规范
├── .github/workflows/ci.yml  # GitHub Actions 自动化质检流水线
│
├── android-app/              # Android 客户端（Kotlin + Jetpack Compose）
│   └── app/src/
│       ├── main/kotlin/com/pindoustudio/app/
│       │   ├── MainActivity.kt
│       │   ├── model/        # 纯领域数据模型（DomesticStandards.kt），零 Android UI 依赖
│       │   ├── data/         # 色卡/JSON/作品仓库与 CIEDE2000 色差数学
│       │   ├── engine/       # 纯离线算法层
│       │   │   ├── converter/# 拍照转拼豆管线（按阶段拆分的专注子模块，禁止堆成单文件）
│       │   │   ├── recognizer/# 外部图纸/成品智能识别（定格/去标尺/避字采色）
│       │   │   ├── BakedPhysicsRenderer.kt
│       │   │   └── BeadIntegrityAnalyzer.kt
│       │   ├── export/       # PNG / JPG / CSV / 1:1 A4 PDF 导出器
│       │   ├── update/       # 国内多镜像自更新清单解析与 SHA-256 校验
│       │   └── ui/           # Compose UI 与 ViewModel
│       │       ├── tabs/     # 工作台 / 用豆清单 / 转图 Tab 独立文件
│       │       ├── components/# 可复用 Sheet / 弹窗 / 控件
│       │       └── theme/    # 颜色、排版与主题定义
│       └── test/             # 快速 JVM 单元测试（每次引擎改动必测）
│
├── web-studio/               # Python Web 工坊、CLI 与参考管线
│   ├── requirements.txt      # 运行与测试依赖清单
│   ├── pindou_core/          # 纯算法核心库（与 FastAPI 解耦，__all__ 显式导出）
│   ├── app/                  # FastAPI 服务与静态资源（HTML/CSS/JS 分离）
│   └── tests/                # Core & API 端到端测试
│
├── scripts/                  # 仓库运维脚本（交付同步 / 更新清单 / 静态检验）
│   ├── verify_repo.py        # 静态质量与一致性门禁脚本（CI 必跑）
│   ├── archive_delivery.py   # 交付档案 JSON -> JS 同步与编号规范化
│   ├── publish_update_manifest.py
│   └── serve_deliveries.py
│
├── tests/                    # 仓库级自动化测试（脚本、交付校验、资产一致性）
├── deliveries/               # 可追溯前后对照展示馆（index.html + styles.css + app.js + data/）
├── docs/                     # README 资源与任务进度记录（TASK_PROGRESS.md，按需留档）
└── update/                   # App 云端自更新 manifest（version.json）
```

> **禁止在仓库根目录或代码子目录堆放临时脚本、散落测试产物、未归档实验代码或 `__pycache__/`。** 临时实验文件一律置于忽略目录 `scratch/` 下且不进入 Git 历史。

---

## 2. 模块边界与尺寸红线（Anti-Bloat Rules）

1. **禁止回退为巨型单文件（Monolith）**：
   - 新增引擎算法逻辑按阶段归入 `engine/converter/*`（如色彩增强、前景抠底、眼部解剖、网格采样、K-Medoids/ICM 精炼）或 `engine/recognizer/*`，**不得再向门面文件 `NativeBeadConverter.kt` 或 `ExternalBeadRecognizer.kt` 无节制堆砌数百行内部实现**。
   - 新增 Compose 页面区块或弹窗放入 `ui/tabs/*` 或 `ui/components/*`，保持主屏幕 `PindouStudioScreen.kt` 精简清晰。
   - 每个源码文件尽量控制在 **600 行以内**；单个函数体尽量控制在 **60–80 行内**，优先提炼短小、纯函数、职责单一的 helper，严禁复制粘贴相似代码块。
2. **数据单一真源（Single Source of Truth）**：
   - `android-app/app/src/main/assets/domestic_standard_palette.json` 与 `web-studio/pindou_core/data/domestic_standard_palette.json` **必须保持字节完全一致**（由 `scripts/verify_repo.py` 与自动化测试强制校验）。
   - `deliveries/data/deliveries.json` 是交付档案唯一源，`deliveries/data/deliveries.js` 必须始终通过 `scripts/archive_delivery.py` 自动生成并同步提交。
3. **Web 与静态页分离**：
   - 严禁将大量 CSS/JS 重新内联进 `deliveries/index.html` 或 `web-studio/app/static/index.html`，保持结构（`.html`）、样式（`.css`）、逻辑（`.js`）分离；拼接 HTML 文本统一经 `esc(...)` 转义，不保留未被 HTML/JS 使用的死 CSS 类。

---

## 3. 代码风格规范（Style Standards）

1. **Kotlin（JDK 17 / Compose）**：
   - 遵循 4 空格缩进、UTF-8、LF 换行；删除所有未使用的 `import`、未使用 `private` 函数/字段与废弃注释块；
   - 算法公共参数与常量显式命名并附加简明 KDoc（解释 **为什么这样设阈值**，而非复述代码本身）；
   - 重要纯算法（色差、网格规整、像素采样、眼部保护、JSON 编解码）应拆分可测纯函数并附带 JVM 单元测试。
2. **Python（>= 3.10）**：
   - 统一 `from __future__ import annotations`，公共函数与模块具完整类型注解与简洁中文/英文 docstring；
   - 遵守 Ruff 规则 `E, F, I, W`（行宽 <= 120），零未使用导入、零隐式工作路径假设；
   - `pindou_core/__init__.py` 对外符号通过 `__all__` 显式维护；所有工具脚本支持从仓库根目录直接执行且默认 UTF-8 读写（兼容 Windows 终端，不依赖系统 ANSI 编码）。

---

## 4. 变更与交付强制验证门禁（Verification Gate）

任何功能或算法修改完成后，**同步 GitHub 前必须全部通过**：

```bash
python scripts/verify_repo.py
pytest -v
cd android-app && ./gradlew testDebugUnitTest lintDebug assembleRelease --no-daemon
```

- **每次任务交付只要有跑通并产生测试对照，都必须将前后对比写进效果对比 HTML 档案**（即更新 [deliveries/data/deliveries.json](deliveries/data/deliveries.json) 并运行 `python scripts/archive_delivery.py --add-json ...` 同步 `deliveries/data/deliveries.js`，由 [deliveries/index.html](deliveries/index.html) 呈现完整前后图、图纸与优缺点复盘），并同步更新 [docs/TASK_PROGRESS.md](docs/TASK_PROGRESS.md) 任务进度记录（无需写入 `README.md`）——**这是本项目的强制交付 Rule**；所有多尺度/多样本对照图必须保持**单图独立归档**并通过前端 `matrices` 独立阵列图表组件排布（禁止把多张对照图拼接进同一张大图压缩导致五官模糊）；涉及界面或出图算法改动时，须跑通端到端实测并目视核查截图，**严禁提交 `.apk`、`.jks`、`.keystore` 或敏感配置**。
