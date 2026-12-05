# 豆绘工坊（Pindou Studio）任务进度与版本演进记录

本文档长期追踪 `v2.2.0` 之后从核心算法优化、产品流程重构、测试样本实战对照到交付归档的任务进度，配合可视化效果对比档案 [deliveries/index.html](../deliveries/index.html) 同步留档，供开发排查与结果回溯参考。

---

## 一、已完成的核心阶段清单

| 阶段 / 版本 | 完成时间 | 核心进展与产出 | 状态 |
|---|---|---|---|
| **v2.3.0-exp** | 2026-12-02 19:18 | 像素画与照片核精度升级，验证颜色真实还原与本地测试对比 | 已归档 |
| **v2.3.1-ai** | 2026-12-02 19:46 | 结合精修 Prompt 与边缘对齐，提升原图一致性与像素画特征清晰度 | 已归档 |
| **v2.3.2-pixel** | 2026-12-02 20:23 | 建立「AI 像素画 → 拼豆图纸」两阶段去伪像素对齐管线 & Web Ctrl+V 粘贴导入 | 已归档 |
| **v2.3.3-live** | 2026-12-02 20:35 | 真图端到端闭环实战：实拍睡姿三花猫生成 221 标准色 MARD 图纸与实物预览 | 已归档 |
| **v2.3.4-round-fix** | 2026-12-02 22:45 | 根治圆脸/弧线变 90° 硬角，加入 DP 平滑割线追踪与孤立碎屑像素净化 | 已归档 |
| **v2.3.5-truecolor-1to1** | 2026-12-02 23:32 | 修正黑变灰、棕变黄、白变米等色调偏移，落地高密像素 1:1 原格无损对齐 | 已归档 |
| **v2.3.6-exact-color** | 2026-12-02 23:45 | 纠正暖橘棕向暗砖红偏色，精确还原暖金橘/纯黑/雪白毛色与虎斑纹理 | 已归档 |
| **v2.3.7-lit-192** | 2026-12-03 00:10 | 调整暗场景提亮与暗砖棕色调，保留 `192×107` 实景层次感与浅灰床单纹理 | 已归档 |
| **v2.3.8-multi-case** | 2026-12-03 01:09 | 跨品类压力测试，修复 X 漂移假棋盘定格（`65→64`）与渐变影棚背景全周去底漏洞 | 已归档 |
| **v2.3.9-famous-4branches** | 2026-12-03 | 动漫人物 / 动漫物品 / 现实人物 / 现实物品四大分支实战对照 & 阿尼亚 1:1 锁定验证 | 已归档 |
| **v2.4.0-realshot-and-ux** | 2026-12-03 18:46 | 1. 放弃内置付费 AI API 调用，全面精简为纯净 Prompt 复制 + 本地入格重构架构<br>2. 新增本地 Staged Upload API，实现命令行/自动化静默传图闭环<br>3. 修复 `_sample_tiles_exact` 非正方照片走均值导致眉眼糊掉的缺陷<br>4. 修复 `pixel_cel` 灰世界白平衡导致橄榄绿/象牙白荧光绿漂移，统一重构为「动漫/卡通」「真人/宠物实拍」「去底做挂件」三类图片入口 + 按比例增减格数甜品点调格<br>5. 同步完成用户上传赫本 `3:4` / ChatGPT `1:1` / ChatGPT 一句直出 / Gemini Pro / 纸箱白猫全部对比归档 | 已归档并实测通过 |
| **v2.4.1-face-landmarks** | 2026-12-03 23:10 | 1. 新增 `face_landmarks.py`（OpenCV YuNet 5点 + 人体测量学估计眉弓/下颌）<br>2. 新增 `pipeline.py::_refine_face_features_grid` 关键点引导五官精修 + 量化优先级保护<br>3. 建立可复现量化基准 `benchmarks/face_benchmark/`（42 张受控合成人脸 + 7 张真实公开领域肖像，四档格数新旧对照）<br>4. 诚实评估「100×」不可达，量化真实脸眼保持率 71.4%→85.7%、高光 0%→40% | 已归档并实测通过 |
| **v2.4.2-face-alignment** | 2026-12-04 01:53 | 1. Android 对齐 ML Kit 人脸关键点 + 动漫/动物 INT8 YOLOv8 + `focusFace` 裁脸<br>2. Web 新增 `/api/detect-face` 建议框预填弹窗<br>3. `FaceFeatureRefiner` 被动保与分辨率门限收敛（`bbox_reliable` 护栏） | 已归档并实测通过 |
| **v2.4.3-face-eye-fidelity** | 2026-12-04 07:10 | 1. 修复 OpenCV 5.0 缺失 `CascadeClassifier` 导致的动物/动漫级联崩溃<br>2. 删除怪异竖瞳/白条硬画模板，改为「瞳孔 > 虹膜/睫毛 > 真眼白 > 真实高光」忠实原图多尺度重构 + 闭眼零误绘守卫<br>3. 升级 `_locate_eyes_by_bbox`（14% 水平内缩避发边 + 尺度自适应核 + 对称对齐评分）<br>4. 打通 `pixel_art_cel` 人脸保护与 `keep_exact_color_count_reduce` 调色盘优先级预算 + Android 眉弓 Y 坐标/色卡保色对齐<br>5. 45×60 赫本动漫模式五官救回；7 张真实人类 52×52 眼保持 71.4%→78.6% 且高格零劣化 | 已归档并实测通过 |
| **v2.4.4-pindou-mcp** | 2026-12-05 03:08 | 1. 新增无损拼豆图纸 MCP Server（`web-studio/pindou_mcp/`，15 个 FastMCP 工具）与 Antigravity 原生插件（`pindou-studio_pattern` + `pindou-mcp` Skill）<br>2. 实现 `.pindou.json` + 内嵌元数据 1:1 无损 PNG 零色差往返，并升级为 **4 联 AI 视觉校对工作台**（原图网格 \| 未限色 221 色原图基准 \| 当前网格 \| 融豆预览 + `cell_luminance`）<br>3. AI 严格按原图眼神朝向与五官构造重修赫本 45×60（19 格）、斜角女孩 52×78（11 格）、Taylor 52×74（11 格），消除白眼白方块与压眉失真 | 已归档并实测通过 |
| **v2.4.5-roi-locked-mcp** | 2026-12-05 04:10 | 1. Web Studio 默认上传即弹窗框选脸部（`/api/detect-face` 预填），支持「确认框选（保留整图·AI只修框内）」生成 `#roiLockBadge` 与一键回环交接 `POST /api/mcp/handoff`<br>2. `pindou_mcp` 新增 `roi_guard.py` 硬门禁与第 16 工具 `set_edit_roi`，在 `edit_roi_locked=True` 时对 `paint_cells` / `draw_shape`（含 `flood_fill`） / `replace_color` / `copy_region` 越界坐标直接报错拦截<br>3. `.pindou.json`（`projects[0].settings`）持久化 `editRoi` / `editNormBox`；45×60 赫本（+17 格）与 52×74 Taylor（+11 格）框外严格 0 格改动 | 已归档并实测通过 |
| **v2.4.6-human-eye-dataset-b1** | 2026-12-05 04:35 | 1. 落地首期 12 例真人眼部精修数据集 `datasets/human_face_refine/`（5 张仓库真人实拍 + 7 张覆盖闭眼/Wink/单眼皮小眼/眼镜/绿眸左看/蓝眸垂眸/3/4侧脸的拟真特写），含桶 S（4 例）与桶 M（8 例），全部通过 `outside_diff=0` 硬锁校验与两轮特写视觉复核<br>2. 升级 `18320` 对比档案馆支持逐样本「🏆 入训练集 (Gold) / 🔧 退回重修 / 🗑️ 剔除样本」终审流，新增 `scripts/sync_dataset_reviews.py` 回流更新各 `meta.json` 与 `manifest.json` | 已归档并完成首轮终审 |
| **v2.4.7-human-eye-dataset-b1-r2** | 2026-12-05 18:15 | 1. 同步首轮人工评审结论：`02_taylor_real` 与 `06_closed_eyes` 正式锁定 `gold`（零改动冻结）；对其余 10 例待重修样本按每条人工批注完成 R2 返工（赫本改横向红唇、仰视女孩点亮双黑瞳去污、奥巴马清法令纹补完整微笑白牙+横眯眼、爱因斯坦回正视、Wink 眉眼对齐+去法令纹+笑齿、单眼皮严格镜像对称、黑框眼镜与眼睛层级彻底分离、绿眸对齐眉唇对称、蓝眸压薄回 1 格垂眸细缝、深肤色 3/4 侧脸锐化鼻骨与五层唇须分界）<br>2. 加固 `scripts/sync_dataset_reviews.py` 多轮排序权重（新轮次 `updatedAt` 优先）并新增单测；归档 `v2.4.7-human-eye-dataset-b1-r2` 呈现 算法直出→R2 与 R1→R2 双对照，全部 `outside_diff=0` | 已归档并完成 R2 评审 |
| **v2.4.8-human-eye-dataset-b1-r3** | 2026-12-05 18:34 | 1. 严格按 R2 批注完成 8 例 R3 返工（赫本浓眉隔眼皮与鼻梁鼻尖、仰视女孩去除过大纯白眼白块、奥巴马 `r10` 整行亮眼皮隔离眉眼、Wink 阶梯挑眉+居中甜眼+8列镜像微笑、黑框眼镜全对称闭合矩形框+正视双瞳、绿眸收细对称拱眉、蓝眸还原近大远小歪头高低眼位 `r23` vs `r24`、深肤色侧脸校正近/远暖白眼白朝向），100% 框外 0 格改动<br>2. 保持 R1 Gold（`02`、`06`）与 R2 认可基线（`05`、`08`）像素零改动，归档 `v2.4.8-human-eye-dataset-b1-r3`（含 `05`/`08` 顺手点 🏆 Gold 入口） | 已归档并完成 R3 评审 |
| **v2.4.9-human-eye-dataset-b1-r4** | 2026-12-05 19:02 | 1. 同步 R3 终审：`05_einstein_real` 与 `08_small_monolid` 正式锁定 `gold`（累计 4 例 Gold：`02/05/06/08`）；`10_green_look_left`（「还不错」）保留 R3 结果零改动<br>2. 围绕神韵与原图 3×3 子像素实测完成余下 7 例深度重塑（赫本扬角微笑红唇、仰视女孩孤立双瞳+小翘鼻+樱桃嘴、奥巴马重筑 r8~r18 笑脸结构+3D 鼻子+宽 U 形大笑露齿、Wink 只拉长挑眉至 6 格、黑框眼镜改柔润弧角框+自然暖褐微笑杏眼、蓝眸垂眸冻眼位只修直鼻梁/粉唇/净面、深肤色侧脸去掉强加侧白还真视深瞳），全部 `outside_diff=0` | 已归档并完成 R4 评审 |
| **v2.4.10-human-eye-dataset-b1-r5** | 2026-12-05 23:30 | 1. 按 `deliveries/data/user_reviews.json` 中 `v2.4.9` 新标定的 5 例退回重修完成定点 R5 精修：赫本收薄微笑红唇并加大黑瞳占比压暗眼白、仰视女孩 100% 保留原生黑刘海发丝只洁脸内五官、奥巴马压薄单行笑牙并拉足对称 4 格眉眼、Wink 保持 6 格弯眉与微笑将右睁眼扩足至 4~5 格宽、黑框眼镜收紧回 5 行 `r24~28` 紧凑圆角框与 3 格温暖饱满杏眼，全部 `outside_diff=0`<br>2. 冻结 `02/05/06/08`（Gold）且完整沿用未标记的 `11/12/10` 附于 `#M01` 末 3 行并归档至 `v2.4.10-human-eye-dataset-b1-r5` | 已归档待 R5 终审 |

---

## 二、最新一轮重点交付详情（v2.4.0）

### 1. 代码库减负与工程模块化
- 删除过时的内置 AI 密钥/接口调用实现（包括 Android 端 `AiConfigStore.kt`、`AiPixelRedrawClient.kt`、`AiSettingsDialog.kt` 等），Web Studio 专注纯正 **Prompt 定制导出** 与 **本地极速转图 / 去线入格**。
- 将原本耦合在后端/前端单文件内的逻辑继续拆分为独立模块（如 [web-studio/app/routers/](../web-studio/app/routers/)、[web-studio/app/static/js/](../web-studio/app/static/js/)、[web-studio/pindou_core/pixel_grid_detector.py](../web-studio/pindou_core/pixel_grid_detector.py)、[web-studio/pindou_core/sprite_purifier.py](../web-studio/pindou_core/sprite_purifier.py) 及 Android 对应视图模型层）。

### 2. 算法核心问题定位与修复
- **非正方形实拍眉眼保真**：[web-studio/pindou_core/pipeline.py](../web-studio/pindou_core/pipeline.py) 中 `_sample_tiles_exact` 原先仅在正方形网格下走 `edge_aware` 采样子格；现已支持全比例 `force_size=(out_w, out_h)`，`3:4`（`45×60`）实拍赫本的眉眼、珍珠耳饰与 `F8` 正红唇色清晰保真（`2700` 颗，`32` 色）。
- **赛璐珞与调色盘惩罚护航**：抽离公用 `oklab_palette_penalties`（覆盖 `pixel_cel.py`、`pixel_align.py`、`quantize_helpers.py`），收紧灰世界中性域并降低饱和度锚点门槛，根治浅橄榄绿拱门变荧光薄荷绿、米白裙变青灰等问题。

### 3. 用户交互重构与回归验收
- **按图片类型分类呈现**：移除「防白毛偏绿」「圆眼柔和抗锯齿」「柔光阶梯抖动」「杂点净化 0/1/2」等晦涩选项并收归后台默认护航，Web 与 Android 前台统一以 **「动漫 / 卡通」「真人 / 宠物实拍」「去底做挂件」** 三类场景呈现。
- **比例调格甜品点**：Web 端与 Android 端增加 `-4 / -1 / slider / +1 / +4` 按原图比例步进调格控制条，方便快速对比不同规格的拼豆效果甜品点。
- **验证门禁结果**：
  - `python scripts/verify_repo.py`：PASSED
  - `python -m pytest -v tests/`：**4 passed**
  - `cd web-studio && python -m pytest -v`：**10 passed**
  - `cd android-app && .\gradlew.bat testDebugUnitTest lintDebug`：**BUILD SUCCESSFUL**
  - Web Studio（`8787`）与对比档案馆（`18320`）浏览器真实访问验收：`0` console 报错、`0` 断链图片。

---

## 三、脸部五官处理系统性优化（v2.4.1-face-landmarks）

### 1. 目标与根因
- 围绕「眼·眉·鼻·嘴·脸部轮廓」建立可复现量化基准，并诚实评估「相对现有方案 100× 提升」的可达性。
- **根因**：旧管线对眼睛/眉/唇的保护完全依赖「暗色斑块猜眼 + 强行圆化 + 注入高光」（`pipeline.py::_smooth_round_eyes_and_aa`），
  不知道眼睛到底在哪，导致真实照片上眼睛被吹圆、眼白抹成肤色、唇色融进皮肤、暖白肤色被 accent 过检染成橙红。

### 2. 实现（Web / Python 端）
- 新增 [web-studio/pindou_core/face_landmarks.py](../web-studio/pindou_core/face_landmarks.py)：OpenCV YuNet（约 232KB ONNX，随仓库）
  检出人脸框 + 5 关键点（双眼/鼻尖/双嘴角），按人体测量学比例估计眉弓与下颌；输出「眼睛>眉>唇>鼻>面部」优先级图；cv2 缺失时优雅降级。
- 新增 [web-studio/pindou_core/pipeline.py](../web-studio/pindou_core/pipeline.py) `_refine_face_features_grid`：采样后量化前锁深色瞳仁+白高光、
  眉弓深色、唇红润色，并把网格级 priority 注入量化保护图（`quantize_helpers.py::pindou_studio_photo_quantize(priority_map=...)`）。

### 3. 量化基准（新增 benchmarks/face_benchmark/）
- 合成人脸生成器（42 张：姿态/光照/遮挡/分辨率/肤色差异，精确 ground-truth 关键点）+ 真实公开领域肖像（7 张，YuNet 高分辨率自标注）。
- 指标：眼保持率 / 白高光率 / 眉保持率 / 唇保持率 / 脸ΔE / 耗时。
- 结果（详见 [benchmarks/face_benchmark/REPORT.md](../benchmarks/face_benchmark/REPORT.md)）：
  - 真实人脸 52×52：眼 **71.4%→85.7%**、高光 **0%→40%**、眉 **64.3%→71.4%**、唇持平 57.1%；
  - 合成人脸（干净/受控）：高光 52×52 **+13pp**、低格数眼/眉小幅提升，脸ΔE 略升 0.2（强行点高光/锁深色的局部代价）。

### 4. 「100×」诚实结论
- **不可达**，三条硬下限：网格分辨率（奈奎斯特，1 格眼无法容纳虹膜+瞳+高光+眼白）、人脸检测可靠性（极小脸/侧脸/遮挡漏检）、
  221 色（海外 92/103 色）色卡断层。
- **最大可实现改进幅度 ≈ 关键失败率维度 2~5×**（眼丢失率减半、高光从无到有），感知质量主观 3~5×。

### 5. 验证门禁（末次改动后实测）
- `python scripts/verify_repo.py`：**PASSED**
- `python -m pytest -v`（根目录 `tests/` 4 项 + `web-studio/tests/` 11 项，含新增人脸关键点单测）：**15 passed**
- 交付档案已写入 `deliveries/index.html`（`v2.4.1-face-landmarks`，25 个版本），浏览器对比档案馆 `http://127.0.0.1:18320/` 待复核。

---

## 四、聚焦脸部裁切 + 手动框选 + 多类别脸检测（v2.4.1 续）

### 1. 聚焦脸部（focus_face / face_box）
- `convert_image` 新增 `focus_face`（自动检测人脸并裁切放大）与 `face_box=(x0,y0,x1,y1)`（用户手动框选，归一化坐标，优先于自动检测）。
- `/api/convert` 新增 `focus_face` / `face_box` 表单项；Web 端新增「框选脸部」按钮 + 拖拽画框弹窗 + 框选引导提示。
- 量化结论：脸占画面 30%~80%（理想 50%~70%）时五官保真最好；<25% 检测不到、>90% 检测器失效。

### 2. 多类别「脸」检测（真人 / 真实动物 / 二次元人物 / 二次元动物）
- [face_landmarks.py](../web-studio/pindou_core/face_landmarks.py) 新增 `detect_animal_faces`（Haar 猫脸级联）、`detect_anime_faces`（lbpcascade_animeface）与 `detect_all_faces`（IoU 去重 + 置信度排序），`Face.category` 标注类别。
- `_refine_face_features_grid` 类别感知：动物锁深色鼻头、跳过红唇；人/动漫保留唇色。
- **依赖**：需 `opencv-python-headless>=4.x`（OpenCV 5.0 移除了 `CascadeClassifier`；已在本机 venv 固定 4.10，YuNet + 猫脸/动漫级联共存）。

### 3. 验证
- `verify_repo.py` PASSED；`pytest`（根 4 + web-studio 12，新增多类别检测单测）**16 passed**。
- 实测：真人(astronaut)=human 0.93；真猫(chelsea + 高清猫脸照)=animal 检出且 focus_face 后眼/鼻更清晰；动漫级联对任意图召回偏低（已知限制，YuNet 兜底）。

---

## 五、自训动漫动物脸检测器（二次元动物脸）

### 方案（解决「二次元动物脸无专用检测器」）
- **数据**：程序化合成 4 类动漫动物脸（猫/狗/兔/熊，大眼+平涂+精确 bbox，`synthetic_anime_animals.py`）500 张训练 + Safebooru 公开动漫动物图 300 张（伪标注）+ 负样本 212 张（动漫人物/真人/真猫，空标签）。
- **训练**：RTX 5070 上 `yolov8n` 两阶段——先合成数据集 60 epoch（mAP50-95 0.978），再用合成+公开+负样本微调 40 epoch（mAP50-95 0.935）。
- **效果**：四类脸检测全部干净——真人 human 0.93 / 真猫 animal 0.55 / 动漫女 anime 0.86 / 动漫猫 animal 0.89；微调后动漫人物、真人不再被误报为动物；Safebooru 动物图 7/8 检出。
- **集成**：`face_landmarks.py` 的 `_detect_yolo` 泛化为按模型路径缓存 session，`detect_animal_faces` 优先自训动漫动物 YOLO（输入 320）回退猫脸级联；`detect_all_faces` 按类别优先级去重（human > anime > animal）。
- 模型/数据集/下载图均已 gitignore，仅提交 `anime_animal_yolo.onnx`（12MB）与训练/生成脚本；验证：`pytest` 17 passed、`verify_repo.py` PASSED。

---

## 六、Android 端人脸关键点对齐（双端一致）

### 背景
Web/Python 端已完成人脸关键点 + 多类别 + focus_face，但 Android 端只有自研 `EyeDetector`（暗斑猜眼，仅检测眼睛），缺人脸框 / 眉 / 鼻 / 嘴 / 轮廓 + 自动聚焦脸部。

### 实现
- 新增 [FaceLandmarkDetector.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/engine/converter/FaceLandmarkDetector.kt)：封装 Google **ML Kit Face Detection**（bundled 离线模型，无需 Play Services），输出人脸框 + 双眼/鼻底/双嘴角 + 按人体测量学比例估计眉弓/下颌（对齐 Web 端 `_estimate_derived`），含 `cropToFace` 自动裁脸。
- 新增 [FaceFeatureRefiner.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/engine/converter/FaceFeatureRefiner.kt)：锁定眉弓深色 + 唇红润色（眼睛仍交给 Android 端更成熟的 `EyeDetector`/`EyeAnatomyRenderer`），并把对应 cell 标记进 `eyeBoost` 防止被 ICM 平滑抹掉；核心 `computeLockCells`/`toGrid` 抽成纯 Kotlin 可 JVM 单测。
- [NativeBeadConverter.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/engine/NativeBeadConverter.kt) 新增 `focusFace` 参数（自动裁脸），采样后接入 `FaceFeatureRefiner`。
- [PindouViewModel.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/ui/PindouViewModel.kt) + [PhotoConvertTab.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/ui/tabs/PhotoConvertTab.kt)：新增「聚焦脸部」开关。
- 依赖：`com.google.mlkit:face-detection:16.1.7`（bundled）。

### 关键修正
- ML Kit 的 `FaceLandmark` 是**类**（非接口），嘴部常量是 `MOUTH_LEFT/MOUTH_RIGHT`（非 `LEFT_MOUTH/RIGHT_MOUTH`）；`LEFT_EYE/RIGHT_EYE` 是被摄者视角（图像坐标下与 YuNet 相反），已统一映射为图像坐标语义。

### 验证
- `./gradlew :app:compileDebugKotlin` **BUILD SUCCESSFUL**。
- `./gradlew :app:testDebugUnitTest` **26 passed**（新增 `FaceFeatureRefinerTest` 3 项，验证坐标映射 + 眉弓/唇锁定）。
- 双端算法现已一致：真人脸关键点引导（眉/唇/眼）+ focus_face 自动裁脸 + 手动框选。

### 4. Android 端动漫/动物脸检测补齐（四类脸双端闭环）
- 接入 `com.microsoft.onnxruntime:onnxruntime-android`，复用 Web 端两个 YOLOv8 ONNX 并做**动态 int8 量化**（12.1MB→3.2MB each，共 6.4MB，精度无损：动漫女 0.8625→0.8591、动漫猫 0.8934→0.8962）。
- 新增 [AnimeFaceDetector.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/engine/converter/AnimeFaceDetector.kt)：letterbox 预处理 + YOLOv8 `[5, anchors]` 解析 + NMS 后处理 + bbox 按类别比例估五官（对齐 Web 端 `_detect_yolo`/`_face_from_bbox`）；纯函数 `decodeYolo`/`nms`/`estimateFaceFromBox` 可 JVM 单测。
- [FaceLandmarkDetector.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/engine/converter/FaceLandmarkDetector.kt) 新增 `detectAllFaces`（ML Kit 真人 + YOLO 动漫人物 + YOLO 动漫动物，按 human > anime > animal 优先级 IoU 去重），`cropToFace` 扩展到多类别。
- [FaceFeatureRefiner.kt](../android-app/app/src/main/kotlin/com/pindoustudio/app/engine/converter/FaceFeatureRefiner.kt) 类别感知：动物锁深色鼻头（跳过红唇），人/动漫锁眉弓+红润唇。
- 验证：`compileDebugKotlin` BUILD SUCCESSFUL；`testDebugUnitTest` **31 passed**（新增 AnimeFaceDetectorTest 5 项）。
- 至此 Android 端四类脸检测（真人/真实动物/二次元人物/二次元动物）+ focus_face + 五官精修与 Web 端完全对齐。

### 5. 修复 focus_face 动物脸裁切失真（真实猫 bbox 偏位）
- **现象**：本地实测发现真实猫（chelsea 豹猫）focus_face 裁切后五官反而严重失真——Haar 猫脸级联检测的 bbox 完全偏位（只框到猫下巴 [270,208,64,64]，真实猫眼在画面 20%~70% 宽、30%~55% 高），裁切自然错误。
- **根因**：`haarcascade_frontalcatface.xml` 对微侧/豹猫/纹理复杂猫脸检测 bbox 不可靠，不足以支撑 focus_face 裁切。
- **修复**：`Face` 增加 `bbox_reliable` 标志（YuNet/YOLO=True，Haar/LBP 级联=False）；focus_face 对 `bbox_reliable=False` 的脸**跳过裁切**回退整张图，避免「裁错比不裁更糟」。
- **验证**：chelsea focus_face 现与整张转一致（不再失真）；动漫女（YOLO bbox 可靠）focus_face 仍生效（1576/2704 格变化）。Web 端 `pytest` 17 passed。
- **说明**：Android 端无此问题——其 `detectAllFaces` 仅 ML Kit + YOLO（bbox 均可靠），真实动物脸走 EyeDetector 暗斑猜眼、不参与 focus_face 裁切。

### 6. 模型预填建议框 + 用户微调确认（框选脸部引导）
- **交互**：点「框选脸部」→ 弹窗内模型检测的脸框**已预填为黄色建议框** → 用户直接「确认」或拖拽微调 → 用此框裁切。补齐了「纯自动（focus_face）」与「纯手动（从零画框）」之间的最佳形态。
- **Web 端**：新增 `/api/detect-face`（POST 图片 → 返回归一化建议框 `[x0,y0,x1,y1]` + category/score；bbox 不可靠的 Haar 脸返回 null）；前端 `openCropModal` 调接口预填 `suggestBox`，`mousedown/touchstart` 保留建议框作 fallback。
- **Android 端**：`ImageCropDialog` 新增 `initialCrop`（归一化 RectF）参数，`fitInitialCrop` 用建议框替代默认居中框；`PindouViewModel.openConvertCropDialog` 后台 `detectAllFaces` 检测并更新 `convertSuggestCrop`。
- **验证**：接口实测——动漫女返回 `[0.146,0.125,0.895,0.918]`(anime 0.863)、真人 astronaut 返回 `[0.286,0.034,0.586,0.432]`(human 0.93)、真实猫 chelsea 返回 null（bbox 不可靠跳过）。Web `pytest` 17 passed；Android `compileDebugKotlin` + `testDebugUnitTest` 31 passed。

### 7. 五官精修「被动保 + 分辨率自适应」收敛（修复高格数反而更糟）
- **问题**：用户实测发现旧「主动画锁色」在高分辨率(96×96)下反而破坏五官——眼睛横向变纵向、白高光硬编码在眼外、嘴强行涂红；量化指标「眼保持率100%」完全没捕捉到这个缺陷。
- **根因**：`_refine_face_features_grid` 是「主动画五官」的启发式补丁，而非「忠实原片」：无脑涂黑瞳、高光硬编码 `(r-1,c-1)` 落在眼外、无分辨率门限。
- **修复（v3 收敛）**：
  1. 分辨率门限：眼距 ≥6 格（高格数）时完全跳过锁色，原图采样已足够；
  2. 被动保：只在眼睛格**确实已是暗色瞳仁(<90)**时才锁黑瞳，浅色/中间色眼不强行涂黑；
  3. **彻底移除高光锁色**（用户洞察：缝眼/眯眼不需要高光，高光是"强行画"最诡异的来源）；
  4. 眉弓/唇同样被动保（原图已是暗色/红润才锁）。
- **验证**：96×96 下修正后与无算法差异趋近 0（2 格）；Obama 96 椭圆眼「更好」、动漫 52 大眼降采样成缝「≈无算法」、astronaut 52「脸部杂色减少」；四类测试图眼/高/眉/唇指标与无算法一致。`pytest` 17 passed。
- **诚实结论**：v3 从「高格数更糟」收敛到「不劣于无算法、忠实暗色时小幅更好」；绝对五官清晰度仍受 52×52 物理分辨率限制，「100×」聚合指标不可达，但「关键失败率(高格数帮倒忙)」已归零。

### 8. 链路②（AI 重绘）实证优于链路①（直出）—— 认知转折
- **背景**：此前所有实验均在链路①（本地降采样直出）上打转，而链路①五官问题物理无解（低格数放不下、高格数不需要），导致「五官精修」补丁越调越尴尬。
- **转折**：确认本助手具备文生图/图生图能力，链路②的「AI 重绘」环节可本地完成，无需外部工具。
- **实证**：ImageGen 把宇航员图生图转绘为拼豆像素画 → 本地 `pixel_art_align` 1:1 对齐 → 拼豆图。对比显示链路②对齐后五官（眼睛位置、比例、嘴部）比链路①直出更自然协调，且无诡异黑点/高光错位。
- **结论**：链路① = 降采样（五官物理糊）；链路② = 语义重绘（五官自然）。「让五官清晰」的正解是链路②，链路①仅作快速预览。
- **优化空间**：本次 AI 生成的是 1024×1024 再缩到 52×52，若 AI 直接按 52×52 严格方块像素生成，对齐更无损、五官更清晰。

---

## 七、v2.4.3-face-eye-fidelity：忠实原图五官重构与跨比例甜品点保真

### 1. 修复上一棒交接遗留缺陷
- **OpenCV 5.0 级联兼容崩溃**：`face_landmarks.py::_detect_cascade` 增加 `hasattr(cv2, "CascadeClassifier")` 与 `cv2.data.haarcascades` 安全检查，消除 OpenCV 5.0 下的 `AttributeError`。
- **移除模板硬画与坐标错乱**：清理直接往真人/小眼硬涂 3×5 竖瞳与 `gr±2` 大白条的 `_render_anime_eyes`/`_render_cat_eyes`，同时恢复「框选脸部 (`focus_face=True + face_box`)」精准裁切语义与「整图内精修 (`focus_face=False + face_box`)」局部精修语义。
- **`_locate_eyes_by_bbox` 全面重构**：改用 `14%` 水平内缩 + `31%~56%` 眼区垂直带 + 尺度自适应核 `k = max(5, int(round(bw * 0.16)) | 1)` + 对称中心/大小评分，避免大脸漏检与黑刘海/发边误吸。

### 2. 核心突破（双模式 + 调色盘护航 + 双端对齐）
- **忠实原图子格重绘与闭眼守卫**：在 `1.6~9.5` 格眼距下从 `8×8` 原图子块按「有色虹膜 > 深色瞳孔/睫毛 > 真白色眼白（严防白皙肤色误充眼白）> 原图实有高光」分层保真，低对比闭合睡眼严格跳过。
- **调色盘限色预算注入 (`priority_map`)**：`quantize_helpers.py` 对核心五官格保留色卡位并在 `keep_exact_color_count_reduce` 归并阶段按 `counts + 6.0 * p_sum` 提高保真门槛；`pixel_art_cel` 同步接入人脸优先级保护，救回 45×60 赫本动漫模式眼鼻唇。
- **Android 同步对齐**：`BeadGridRefiner.kt` 高保护细胞 (`>=0.90`) 提高 8× 预算权重；`FaceFeatureRefiner.kt` 修正 `browLeft`/`browRight` 各自使用真实 Y 坐标。

### 3. 量化与实测门禁结果
- **真实人脸 52×52 基准（7 张）**：眼保持 **71.4% → 78.6%**，不凭空伪造闭眼/小眼高光（0%）。
- **合成人脸基准（42 张 × 4 档）**：人脸 ΔE `13.39 / 9.41 / 8.58 / 8.12`（全部不劣于无算法），高格数零劣化。
- **已归档对比卡片**：[deliveries/index.html](../deliveries/index.html) `v2.4.3-face-eye-fidelity`（共 27 个交付版本）：已升级为**全独立单图多尺度阵列对照图表**（`#M01` 人像/动漫 5 样本 × 4 比例、`#M02` 猫脸 3 样本 × 4 比例，支持「整图视角 / 脸部特写」与「前后双行 / 仅看更新后 / 仅看更新前」交互切换），并附 `#01`~`#09` 独立前后单图卡与 `S01` 45×60 赫本 MARD 221 施工图纸（彻底摒弃多图拼接缩略图）。
- **交付档案馆互动评审升级**：[deliveries/reviews.js](../deliveries/reviews.js) + [scripts/serve_deliveries.py](../scripts/serve_deliveries.py)（`/api/reviews`）：所有矩阵单元与对照卡均支持直接点选「更新前更好 / 更新后更好 / 差不多 / 都不理想」、勾选快捷标签或填写自定义理由，实时同步至本地 `deliveries/data/user_reviews.json`（已 gitignore）与底部悬浮总结栏，支持一键复制 Markdown 反馈给 AI 或定位回跳。

---

## 八、v2.4.4-pindou-mcp：AI 无损拼豆图纸 MCP + 算法直出 AI 接管精修

- **核心工程模块**：
  - [web-studio/pindou_mcp/inspector.py](../web-studio/pindou_mcp/inspector.py)：1 像素 = 1 颗豆的无损 RGBA PNG（`PngInfo` 内嵌 `pindou_grid_json`，缺失元数据亦支持 CIEDE2000 解码）与三联 AI 视觉巡检图渲染。
  - [web-studio/pindou_mcp/session.py](../web-studio/pindou_mcp/session.py)：会话级无损网格状态管理、多步 Undo/Redo 历史栈、多类别脸定位与网格坐标系映射、MARD 221 语义/变体寻色、像素批改/图形填充/镜像复制与 6 格式导出。
  - [web-studio/pindou_mcp/server.py](../web-studio/pindou_mcp/server.py)：stdio FastMCP 服务端，暴露 15 个标准化 MCP 工具并完成 Antigravity 插件注册与热重载（`pindou-studio_pattern`）。
- **AI 接管精修实战对照**（[deliveries/index.html](../deliveries/index.html) `v2.4.4-pindou-mcp`，经 4 联原图基准二次忠实校对）：
  - **赫本 `45×60`**：保留 `r=11` 额头与 `r=12` 单排弯眉，将 `14,22` 恢复为原图真实左瞳并清除偏边黑点（改 **19 格**，无假白块）。
  - **斜角女孩 `52×78`**：保留斜角垂眼柔焦质感，以 `M13`/`H5` 温和分离刘海右眼与 `M14`/`F17` 哑光唇（改 **11 格**）。
  - **Taylor `52×74`**：保持双眼一致直视微眯猫眼与 `F20`/`H4`/`H6` 冷灰蓝虹膜（改 **11 格**）。

---

## 九、v2.4.5-roi-locked-mcp：默认框选脸部 + AI 仅修框选区硬锁护栏

- **Web 端默认框选与无损交接**（[app.js](../web-studio/app/static/app.js)、[index.html](../web-studio/app/static/index.html)、[studio_router.py](../web-studio/app/routers/studio_router.py)）：
  - 上传图像后默认弹出 `#cropModal`（除 `?skip_face_box=1`），使用归一化坐标存储框选区（消除窗口缩放造成的选区坐标漂移）；
  - 新增「确认框选（保留整图·AI只修框内）」保留完整网格并锁定 `edit_roi`（显示 `#roiLockBadge`），支持点击「交由 AI 仅修框选区」通过回环限定端点 `POST /api/mcp/handoff` 直接写入本地无损 MCP 会话；
  - `.pindou.json`（schemaVersion 4 `projects[0].settings`）持久化 `editRoi` 与 `editNormBox`。
- **MCP 内核级 ROI 硬拦截**（[roi_guard.py](../web-studio/pindou_mcp/roi_guard.py)、[session.py](../web-studio/pindou_mcp/session.py)、[server.py](../web-studio/pindou_mcp/server.py)）：
  - 注册第 16 个 FastMCP 工具 `set_edit_roi`，`inspect_region` 缺省自动聚焦用户锁定的 `edit_roi`；
  - 开启 `edit_roi_locked=True` 后，`paint_cells`、`draw_shape`（含 `flood_fill` BFS 范围校验）、`replace_color` 与 `copy_region` 任何越界坐标均抛出 `ValueError("Edit blocked...")` 拒绝写入；
  - 45×60 赫本（框内 +17 格）与 52×74 Taylor（框内 +11 格）经实测全图框外 0 格越界改动并归档至 [deliveries/index.html](../deliveries/index.html)。

---

## 十、v2.4.6-human-eye-dataset-b1：真人眼部多维度首期数据集 + 逐样本 Gold 终审台

- **首期 12 例四轴全覆盖数据集**（[datasets/human_face_refine/manifest.json](../datasets/human_face_refine/manifest.json)）：
  - **来源透明标注**：`01_hepburn_real`～`05_einstein_real` 为仓库真人实拍（`real_photo`），`06_closed_eyes`～`12_side3q_dark_skin` 为定向覆盖极端眼部轴的拟真单反人像（`photoreal_synth`），各样本均落盘 `source.jpg`、`before.pindou.json`、`after.pindou.json`、`meta.json`；
  - **尺度条件分桶与硬锁校验**：按 `d_eye_cells` 自动划分 **桶 S（4 例，3.00～6.12 格）** 与 **桶 M（8 例，6.98～9.92 格）**，全 12 例均经 `outside_diff=0` 断言及特写视觉双轮核验；
  - **关键难点覆盖**：闭眼负样本（`06`，禁画假瞳孔）、左闭右睁 Wink（`07`）、单眼皮 1 格窄小眼（`08`）、黑框眼镜（`09`）、绿眸极左看（`10`）、蓝眸半垂睑向下看（`11`）、黑白人像清彩噪（`05`）、深肤色 3/4 透视不对称（`12`）。
- **逐样本人工终审工作流**（[deliveries/reviews.js](../deliveries/reviews.js)、[scripts/sync_dataset_reviews.py](../scripts/sync_dataset_reviews.py)）：
  - `18320` 对比档案馆每行矩阵单元与对比卡新增 **「🏆 入训练集 (Gold) / 🔧 退回重修 / 🗑️ 剔除样本」** 终审按钮及眼部专项标签，人工过目后运行 `python scripts/sync_dataset_reviews.py` 即可回流更新 `meta.json` 与 `manifest.json` 进入下一阶段模型训练。
