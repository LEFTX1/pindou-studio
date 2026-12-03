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
