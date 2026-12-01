window.PINDOU_DELIVERIES = [
  {
    "id": "v2.2.0",
    "version": "v2.2.0",
    "build": "22",
    "title": "产品思维减负 100 倍 · 10秒地区/豆种向导 & 统一「设置」收拢",
    "commit": "tag v2.2.0",
    "apkInfo": "PindouStudio-v2.2.0-release.apk · 4.37 MB (4,583,052 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v2.2.0",
    "directions": [
      "10 秒地区与豆种单步开屏向导（无 AI 收费推销门槛）：App 与 Web 端首次打开仅让玩家选择常用地区与豆种（国内 2.6mm MARD / 海外 5mm Perler-Hama-Artkal / 其他国内品牌），自动记住语言、豆径、品牌与打印纸张偏好，默认直接进入免费零门槛「拍照直转」工作台。",
      "主工作台全面减负：Android 顶栏精简为「作品库 / 导出 / 设置」3 枚直观入口（当前规格胶囊可直达设置），Web Studio 顶栏与画布工具栏严格单行不折行（1280×800 实测高度 43px）。",
      "出图页与清单页重构为人类可读工作流：照片转图收拢为「选图 → 3 档常用尺寸(29/52/72) → 3 档直观画风(卡通色块/还原原图/抠图挂件) → 生成」，AI 重绘与高级滑块、用色上限、描边等低频调节全部收拢进 3 标签页「工作台设置」与可折叠抽屉；BOM 清单页 4 张 KPI 砖块合并为 1 张直观摘要卡 +「切换规格」入口。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 首次启动减负（v2.1.0 复杂参数全展示 vs v2.2.0 纯净地区/品牌单步向导）",
        "tag": "零门槛开屏",
        "beforeLabel": "v2.1.0 · 复杂技术参数与多按钮并列",
        "beforeImg": "assets/v2.1.0/v210_android_en_ai_studio.png",
        "afterLabel": "v2.2.0 · 仅选地区与豆种 · 默认免费直转",
        "afterImg": "assets/v2.2.0/v220_android_onboarding.png",
        "note": "开屏完全剔除付费/BYOK 相关 AI 选项与专业术语，用户只需选一次常用地区与豆种即可直接开拼。"
      },
      {
        "code": "02",
        "title": "#02 · 用豆清单对照（v2.1.0 9 品牌+4 KPI 墙 vs v2.2.0 单摘要卡+切换规格）",
        "tag": "BOM 清爽化",
        "beforeLabel": "v2.1.0 · 9 品牌网格 + 4 格 KPI 砖块占满首屏",
        "beforeImg": "assets/v2.1.0/v210_android_en_perler_bom.png",
        "afterLabel": "v2.2.0 · 1 张摘要卡 + 首屏直接展示 7 组色号",
        "afterImg": "assets/v2.2.0/v220_android_bom.png",
        "note": "把 9 品牌与豆径切换移入统一设置弹窗（保留「切换规格」快捷按钮），首屏色号清单展示空间翻倍。"
      },
      {
        "code": "03",
        "title": "#03 · 照片出图与 Web 双端对照（v2.1.0 平铺杂项 vs v2.2.0 三步直转 & Web 单行工坊）",
        "tag": "双端重构",
        "beforeLabel": "v2.2.0 Android · 3 档尺寸 + 3 档直观画风",
        "beforeImg": "assets/v2.2.0/v220_android_convert.png",
        "afterLabel": "v2.2.0 Web · 单行工具栏 + Perler 合并清单",
        "afterImg": "assets/v2.2.0/v220_web_studio.png",
        "note": "App 与 Web 保持同一心智模型：常用大小与画面效果一目了然，宽高自定义与用色/描边微调默认折叠收起。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "Web Studio 10 秒地区/豆种向导：清爽毛玻璃弹窗，无 AI 推销门槛",
        "img": "assets/v2.2.0/v220_web_onboarding.png"
      },
      {
        "code": "S02",
        "title": "Android 极简工作台：顶栏收拢为「作品库 / 导出 / 设置」，保留锐利纯色块画布",
        "img": "assets/v2.2.0/v220_android_studio.png"
      },
      {
        "code": "S03",
        "title": "Android 统一「工作台设置」弹窗：品牌与打印 / 出图效果 / AI与更新 3 标签页收拢",
        "img": "assets/v2.2.0/v220_android_settings.png"
      }
    ],
    "pros": [
      "App 与 Web 双端同步落实「一次选定习惯、后续页面极简、设置里随时修改」产品理念，剔除开屏 AI 付费入口与满屏专业参数。",
      "所有修改经 Playwright 真实浏览器与 Android emulator-5554 真机全流程验收，无 JS/HTTP 报错及 AndroidRuntime 崩溃，并通过 verify_repo 与 12 项 pytest / Android Lint 门禁。"
    ],
    "cons": [
      "旧版本已手动设置过自定义默认出图流的用户，若通过「重新运行新手选择向导」将重新按干净的免费拍照直转重置默认习惯；可在「设置 → 出图效果」中随时切回 AI 萌化重绘。"
    ],
    "date": "2026-12-02 05:32"
  },
  {
    "id": "v2.1.0",
    "version": "v2.1.0",
    "build": "21",
    "date": "2026-12-02 04:55",
    "title": "全球 9 大品牌色卡互通 · App+Web 双语国际化 & 1:1 A4/Letter 打印",
    "commit": "tag v2.1.0",
    "apkInfo": "PindouStudio-v2.1.0-release.apk · 4.34 MB (4,550,284 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v2.1.0",
    "directions": [
      "SSOT 扩展全球 9 大拼豆品牌色卡：在 MARD / COCO / 漫漫 / 盼盼 / 咪小窝基础上新增 Perler (103色) / Hama Midi (92色) / Artkal-C (174色) / Artkal-S (199色) 严格过滤实心常规豆色卡，并为 221 基准补充完整英文色名，Android assets 与 Web pindou_core/data 保持 SHA-256 字节级一致。",
      "App + Web 双端实时 BOM 去重合并与选色隔离：切换海外品牌（如 Perler 19001 合并 MARD H1+E16）时画布同 SKU 同步高亮、清单自动合并计数并标明 MARD 映射（如 MARD H1+E16），同时自动计算英寸 (in) 与厘米 (cm) 双单位成品尺寸。",
      "App + Web 一键 EN / 中文无缝切换：覆盖工作台、画布坐标提示、9 品牌悬浮/BOM 对照、AI 像素精绘工作室参数及作品馆成就统计盘，长色号（4-5 位如 19001）画布内字体自适应缩放且零溢出错位。",
      "打印与导出全面出海：新增 1:1 真实尺寸垫板 PDF 的 A4 (210×297mm) / US Letter (8.5×11\") 双规格切换与 150-DPI 分页导出，Web 端与 Android 端实测均输出标准 %PDF- 物理校准图纸。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · Android 工作台对照（中文 MARD 221 默认平铺色块 vs 英文 Perler 5 位 SKU）",
        "tag": "EN/ZH + 9 品牌画布",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeLabel": "中文默认 · MARD 221 基准色块图",
        "beforeImg": "assets/v2.1.0/v210_android_zh_canvas.png",
        "afterLabel": "英文出海 · Perler 5 位色号自适应缩放",
        "afterImg": "assets/v2.1.0/v210_android_en_perler_canvas.png",
        "note": "默认严格保留平面纯色块画风（cylindricalBeads=false），顶栏一键切换 EN / 中文后，Perler 19001/19018 等 5 位长色号在单元格内自适应缩放清晰排布，底部坐标提示同步英文刷新。"
      },
      {
        "code": "02",
        "title": "#02 · Web Studio 端到端实测（英文 9 品牌悬浮对照 vs 窄屏适配 + US Letter 1:1 PDF）",
        "tag": "Web 双端对等 + PDF",
        "beforeLabel": "Web 桌面 · Perler 合并 BOM + 9 品牌 Tooltip",
        "beforeImg": "assets/v2.1.0/v210_web_en_perler_tooltip.png",
        "afterLabel": "Web 窄屏 · 工具栏无裁剪 + US Letter PDF 导出",
        "afterImg": "assets/v2.1.0/v210_web_narrow_letter_pdf.png",
        "note": "Web 工坊实测 0 控制台报错：悬停单元格可同时预览全部 9 大品牌色号，Perler 模式将 13 项 MARD 色自动合并为 10 项 SKU，并支持 A4 / Letter 1:1 打印 PDF 即点下载。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "Android 英文 Perler BOM 清单：自动合并 MARD H1+E16 与双单位 in/cm 物理尺寸",
        "img": "assets/v2.1.0/v210_android_en_perler_bom.png"
      },
      {
        "code": "S02",
        "title": "Android 导出菜单：A4 ⇄ US Letter (8.5×11\") 实时切换与 1:1 真实尺寸 PDF",
        "img": "assets/v2.1.0/v210_android_en_letter_export.png"
      },
      {
        "code": "S03",
        "title": "Android 英文 AI 像素精绘工作室：英文参数拨盘与实时标定 Prompt 摘要",
        "img": "assets/v2.1.0/v210_android_en_ai_studio.png"
      },
      {
        "code": "S04",
        "title": "Android 英文作品馆战绩盘：6 大成就勋章与手作统计全英文对齐",
        "img": "assets/v2.1.0/v210_android_en_gallery.png"
      }
    ],
    "pros": [
      "实现 App + Web 双端 9 品牌色卡 SSOT 字节级统一、同 SKU BOM 自动合并与 4-5 位长色号清晰落格，彻底解决海外用户买豆、看图与打印单位（in / Letter）的痛点。",
      "经 Playwright 真实浏览器与 Android emulator-5554 真机全流程验收，修复了 Web 端局部汉化遗漏、窄屏工具栏溢出及 Android 端 KPI 截断、作品馆统计盘未汉英切换等细节问题。"
    ],
    "cons": [
      "内置示例作品名（如「胖圆脸猫」）与历史相册样本文件名仍沿用中文名称，后续版本可为内置样本库补齐英文别名映射。",
      "海外品牌目前聚焦实心常规豆（solid）以保障拼豆色相准确，夜光/珠光/半透特殊豆系列可在后续专项版本中按材质分组扩展。"
    ]
  },
  {
    "id": "v2.0.0",
    "version": "v2.0.0",
    "build": "20",
    "date": "2026-12-02 03:58",
    "title": "3 步「AI 像素风精绘 + 高度自由本地精调」新一代混合管线",
    "commit": "tag v2.0.0",
    "apkInfo": "豆绘工坊_v2.0.0_release.apk · 4.30 MB (4,509,665 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v2.0.0",
    "directions": [
      "确立并双端落地新一代 3 步混合架构「1.选图裁框 ➔ 2.AI 按精修 Prompt 重绘扁平像素图 ➔ 3.本地 FFT 亚节距无损入格与零 API 消耗高自由度精调」，突破纯离线计算机视觉在斜眼/萌化重绘上的审美上限，同时保留「极速纯离线转图」作为无网零成本兜底通道。",
      "打造高度自由化 Prompt 精修矩阵（5 种画风预设 Q版萌化/写实像素/8-bit/赛璐珞/白底贴纸 + 0~100% Q化变形度 + 3 种眼部高光/瞳孔模式 + 3 种轮廓模式 + 3 种背景策略 + 自定义特征词与完整可编辑 Prompt）。",
      "Android 端与 Web 工坊同步上线 4 协议接入引擎（Gemini 原生 `:generateContent` / OpenAI `/images/edits` / OpenAI 兼容 Chat 中转 / 托管付费网关 Token 接口位），Android 本地密钥经 KeyStore AES-GCM 加密存储，且零 Key 用户可一键复制 Prompt 到免费 AI 生图再导回入格。",
      "Stage-2 本地精调（Android `PixelArtGridAligner.alignWithFreedomOptions` & Web `/api/realign-pixel-art`）支持原生节距锁定或自定义 12~128 格重采样、6~48 色自由控色、3 档抗锯齿杂点净化（0/1/2）、白底边缘洪泛镂空与 1 格 H5 描边，全部实时毫秒刷新、零额外 API 消费。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 紧裁纸箱白猫（纯离线像素抽象 vs AI 重绘 + 90×50 无损入格）",
        "tag": "AI 重绘 + FFT 1:1 落格",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeLabel": "更新前 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "beforeImg": "assets/v1.6.0/v160_01_crop_box_closeup.png",
        "afterLabel": "更新后 · v2.0.0 AI 像素精绘 (90×50 · 20色)",
        "afterImg": "assets/v2.0.0/v200_01_ai_closeup.png",
        "note": "在全新第 2/3 步工作室中导入 AI 重绘像素图，端侧 FFT 自动锁定 90×50（节距 15.29px）并与原图色块 1:1 对齐，橘粉耳朵、萌系圆眼高光与 52 板分界一目了然。"
      },
      {
        "code": "04",
        "title": "#04 · 蓝床单白猫（纯离线平面 vs AI 像素精绘 + 80×60 清晰手绘感）",
        "tag": "眼神与立体轮廓质变",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeLabel": "更新前 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "beforeImg": "assets/v1.6.0/v160_04_blue_bed_closeup.png",
        "afterLabel": "更新后 · v2.0.0 AI 像素精绘 (80×60 · 20色)",
        "afterImg": "assets/v2.0.0/v200_04_ai_closeup.png",
        "note": "纯离线在远景小眼白猫上极难画出双眸灵气；v2.0.0 AI + 本地入格管线精准锁住 80×60 格（节距 15.00px · 平台纯度 0.72），绿灰虹膜、黑瞳眼神光与深藏青色阶轮廓宛如专业像素画师手绘。"
      },
      {
        "code": "03",
        "title": "#03 · 橘白大头猫（纯离线兜底模式 · OFFLINE_FALLBACK 验证）",
        "tag": "纯离线通道完整保留",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_03_orange_cat_closeup.png",
        "afterLabel": "更新后 · v2.0.0 纯离线通道 (52×51 · 23色)",
        "afterImg": "assets/v2.0.0/v200_03_offline_closeup.png",
        "note": "切至「极速纯离线转图」管线仍可零网络 1 秒生成洁净平铺色块图，满足无 API / 快速预览场景。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "第 2 步 · AI 像素风精绘工作室（画风/Q化/眼神/轮廓/背景全自由定制）",
        "img": "assets/v2.0.0/v200_ui_ai_studio.png"
      },
      {
        "code": "S02",
        "title": "多协议 BYOK + 托管付费网关配置弹窗（AES KeyStore 本地加密）",
        "img": "assets/v2.0.0/v200_ui_ai_settings.png"
      },
      {
        "code": "S03",
        "title": "第 3 步 Stage-2 精调面板：#01 紧裁猫锁定 90×50 原生节距",
        "img": "assets/v2.0.0/v200_stage2_01_panel.png"
      },
      {
        "code": "S04",
        "title": "第 3 步 Stage-2 精调面板：#04 蓝床单猫锁定 80×60（纯度 0.72）",
        "img": "assets/v2.0.0/v200_stage2_04_panel.png"
      },
      {
        "code": "S05",
        "title": "#01 AI 精绘 90×50 全屏平铺工作台（20 色 + 底板分隔缝）",
        "img": "assets/v2.0.0/v200_01_ai_grid.png"
      },
      {
        "code": "S06",
        "title": "#04 AI 精绘 80×60 全屏平铺工作台（20 色 · 1:1 清晰色块）",
        "img": "assets/v2.0.0/v200_04_ai_grid.png"
      },
      {
        "code": "S07",
        "title": "#03 纯离线兜底通道 52×51 全屏平铺工作台（零网络可用）",
        "img": "assets/v2.0.0/v200_03_offline_grid.png"
      }
    ],
    "pros": [
      "彻底打通「导入原图 ➔ AI 像素图精绘 ➔ 本地 FFT 对齐 + 高度自由调色 ➔ 工作台精修与 1:1 打印」核心闭环，在最难啃的萌宠神态与眼睛质感上实现代际跃升。",
      "零成本用户、BYOK 用户、以及未来官方托管付费网关均可在同一套客户端协议体系下无缝切换，Stage-2 自由控色/改格数/净噪/去底/描边全部离线即时响应。",
      "Web 工坊（/api/ai-prompt、/api/ai-redraw、/api/realign-pixel-art + ai_studio.js）与 Android 原生客户端保持 100% 功能与视觉对齐，全仓单测/Lint/构建门禁全绿。"
    ],
    "cons": [
      "目前色卡默认聚焦国内 MARD 221 五大品牌体系，若后续开启欧美/日韩出海（Web SaaS 或 Google Play/App Store），下一轮可直接在双端扩展 Perler / Hama / Artkal 标准色卡包与英文语言切换。",
      "Android 客户端直连大模型依赖用户自带 API Key（或先复制 Prompt 至外部平台生成后再一键导回）；若需彻底免配置开箱即用，可在后续接入已备案企业托管云端网关。"
    ]
  },
  {
    "id": "v1.6.0",
    "version": "v1.6.0",
    "build": "19",
    "date": "2026-12-02 03:18",
    "title": "纯离线像素画风引擎 (PIXEL_ART_CEL) + AI 像素图节距自动对齐工作流",
    "commit": "tag v1.6.0",
    "apkInfo": "豆绘工坊_v1.6.0_release.apk · 4.25 MB (4,460,513 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.6.0",
    "directions": [
      "双端（Android `RegionCelAbstractor + PixelArtCelSampler` / Web `pindou_core.pixel_cel`）重磅上线「像素画风精绘 PIXEL_ART_CEL」纯离线引擎：演播室白平衡、白猫柔影阈值放宽至 0.055、3 轮 OKLab 边缘感知双边平坦化、2.4× 色度加权 Felzenszwalb O(N) 区域合并、高梯度特征保护及护色微孤岛净化，默认替代 PHOTO_REFINED。",
      "双端新增无网格像素画节距自动对齐器（Android `PixelArtGridAligner` / Web `pixel_align.py`）：FFT 频谱估计 + 谐波扩展 + 亚节距相位网格扫描，可将 AI 生成或导出的无网格像素画（含 15.29px 等非整数节距）1:1 无损入格。",
      "拓展格数上限至 12~128 格并新增「96×96 双板超精」预设；Web 工坊同步新增 OpenAI 兼容图像重绘工作流（`ai_redraw.py` + `/api/ai-redraw` + `/api/detect-pixel-grid`），App 外部导入弹窗新增「AI/像素画对齐」独立入口。",
      "严格遵守默认平铺「色块图」与无机械轮廓红线：移除高格数下易碎断黑线，仅以真实区域大块面与光学瞳孔保真自然分离主体。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 紧裁纸箱白猫（默认像素画风精绘 vs AI 像素图 90×50 无损对齐）",
        "tag": "PIXEL_ART_CEL 默认",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_01_crop_box_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 · v1.6.0 AI 像素图 90×50 无损对齐",
        "altAfterImg": "assets/v1.6.0/v160_01_ai_aligned_closeup.png",
        "note": "纯离线 PIXEL_ART_CEL 将纸箱墙面与橙褐纸箱压成洁净的平板矢量块面，白猫纯白与银灰肚影清晰利落；备选对比展示同一原图经 AI 重绘后再经端侧 FFT 节距锁定（15.29px）1:1 还原的 90×50 图纸。"
      },
      {
        "code": "02",
        "title": "#02 · 完整纸箱白猫（白猫阈值统一 · 净除箱壁杂点与冷灰颈斑）",
        "tag": "白猫阈值 0.055",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_02_full_box_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_02_full_box_closeup.png",
        "note": "修复大背景下白猫面积占比低时未能触发银白高光提升的问题，并收紧低对比暗像素强保护条件，清除了纸箱暗影碎点。"
      },
      {
        "code": "03",
        "title": "#03 · 橘白大头猫（暖橘块面抽象 + 粉鼻与高光双眸保真）",
        "tag": "2.4× 色度保真",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_03_orange_cat_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_03_orange_cat_closeup.png",
        "note": "通过 2.4× OKLab 色度权重使浅奶油斑纹、暖橘虎斑与粉色鼻头分界清晰如手绘，同时保留真实虹膜圈与 H1 眼神光。"
      },
      {
        "code": "04",
        "title": "#04 · 蓝床单白猫（纯净深浅钴蓝皱褶 · 清除胸腹杂灰黄斑）",
        "tag": "洁净纯白绒毛",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_04_blue_bed_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_04_blue_bed_closeup.png",
        "note": "区域合并直接把杂乱反光的蓝床单简化为干净的纯蓝几何色面，彻底扫除猫胸腹边缘的土黄与灰绿脏污。"
      },
      {
        "code": "05",
        "title": "#05 · 三花黑面具猫（“干嘛”文字笔画保护 + 灰绿虹膜眼神光）",
        "tag": "亮暗特征保护",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_05_calico_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_05_calico_closeup.png",
        "note": "孤立噪点清道夫为 PIXEL_ART_CEL 保留了极细 1 格高对比白字“干”及点阵省略号，同时呈现干净的三花色块与透亮眼神。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫全屏工作台（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_01_crop_box_grid.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图描边模式（像素画风 + H5 描边）",
        "img": "assets/v1.6.0/v160_01b_cutout_grid.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫全屏画布（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_02_full_box_grid.png"
      },
      {
        "code": "S04",
        "title": "#03 橘白大头猫全屏画布（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_03_orange_cat_grid.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫全屏画布（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_04_blue_bed_grid.png"
      },
      {
        "code": "S06",
        "title": "#05 三花猫全屏画布（“干嘛”笔画与双眸全保真）",
        "img": "assets/v1.6.0/v160_05_calico_grid.png"
      },
      {
        "code": "S07",
        "title": "智能识别弹窗：AI/像素画自动锁定 90×50 原生节距",
        "img": "assets/v1.6.0/v160_ai_align_preview.png"
      },
      {
        "code": "S08",
        "title": "90×50 无损对齐结果载入工作台（14色 + 底板分隔缝）",
        "img": "assets/v1.6.0/v160_01_ai_aligned_grid.png"
      }
    ],
    "pros": [
      "全套 #01~#05 实拍基准图在纯离线 PIXEL_ART_CEL 下呈现高度统一的平板赛璐珞美学，尤其 #03 橘猫与 #04 蓝床单干净度较 v1.5.0 显著跃升，真正贴近手绘像素画观感。",
      "PixelArtGridAligner 与 Web pixel_align 在真实非整数节距 AI JPEG（如 15.29px）与裁剪图上均实现 100% 格数精准锁定与零模糊落格，并在原图（非像素图）上稳定拒识，误触发率为 0。",
      "端到端实测 7 场景全程零崩溃，工作台默认保持纯正清晰平铺色块视图与粘滞坐标标尺，与双端 MARD 221 色卡字节一致。"
    ],
    "cons": [
      "纯离线算法受限于原图透视与真实摄影构图，仍不会像生成式 AI 那样重构角色头身比（Q 化/二头身），需要重绘造型时可结合 Web 工坊「AI 像素风重绘」+「节距无损对齐」闭环使用。",
      "80~96 格大图在极窄线条背景处偶尔仍存在 1~2 格轻微阶梯断裂，后续可探索结合矢量轮廓矢量化重采样做更大格数超分平顺。"
    ]
  },
  {
    "id": "v1.5.0",
    "version": "v1.5.0",
    "build": 18,
    "date": "2026-12-02 02:06",
    "title": "v1.5.0 · 自然写实光学保真大改版（全面移除生硬眼模套盖 · 22 色顺滑渐变 · 纸箱零绿斑 · #04 治愈圆眸无胡须）",
    "commit": "tag v1.5.0",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.5.0",
    "apkInfo": "豆绘工坊 v1.5.0 (Build 18) · Release APK (4,460,513 bytes · SHA256 63287acec7d7af40c4191c1e14f144e603a9ab8f9869eb63b5b2ef8fc7297500)",
    "pdfUrl": "",
    "directions": [
      "彻底推翻过去过度机械的几何眼模套盖，改用「照片光学保真」眼部渲染（EyeAnatomyRenderer）：#01/#02 远眼收束为贴合轮廓的 2 格暗瞳不再顶出额头黑方块；#03 取消 6×6 死板大黑饼、依真实照片亮度雕出左圆右杏仁的灵动橘猫眼；#04 用深碳灰珠光微角彻底告别 L 形缺角怪眼，重现清澈圆润白猫大眼；#05 下调虹膜灰阶（152 -> 48~108）并扩大圆瞳，消灭「惨白八角框配小十字」的机械违和感。",
      "治愈面部色块怪异（ColorPhotoEnhancer & ConverterModels）：将白猫柔影提亮改为 88..212 连续平滑过渡，彻底消灭 #04 脸颊棕胡子印；将边界众数收严至 >=58% 占优且高反差>=62，防止纸箱折痕冒出孤立黑点。",
      "放宽默认用色至 22 色（不再强占未用 H5/H16 配额）并加装双阶段 OKLab+CIEDE2000 防橄榄绿漂移护栏（OklabQuantizer）：#01 墙面彻底消除橄榄绿杂斑，#03/#04 面颊与白毛自然通透不压暗成泥棕色。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（墙面零绿斑 + 远眼贴合轮廓不顶额头）",
        "tag": "#01 · 洁净暖卡其墙面 / 秀气 2 格远瞳",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.4.2/v142_01_crop_box_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 远眼顶出额头 3 格大黑块 + 墙面橄榄绿杂点 + 左下双黑点)",
        "afterImg": "assets/v1.5.0/v150_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 墙面洁净柔和、猫头比例自然)",
        "altAfterImg": "assets/v1.5.0/v150_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 远眼 2 格贴轮廓、近眼带 H1 高光、零绿斑)",
        "note": "直击 #01『奇怪感』根源：取消远眼 3 格黑块对额头白毛的入侵，改为紧贴头廓的 2 格顺滑黑瞳；收紧边界众数消除左下角箱体突兀黑点，并通过 OKLab 防绿偏置彻底清光背景卡其墙上的橄榄绿斑。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（自然比例双瞳 + 纸箱纹理干净通透）",
        "tag": "#02 · 远近主次协调 / 洁净白毛",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.4.2/v142_02_full_box_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 远眼突兀生硬、纸箱带黑条与暗绿斑)",
        "afterImg": "assets/v1.5.0/v150_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 猫身洁白、纸箱温暖统一)",
        "altAfterImg": "assets/v1.5.0/v150_02_full_box_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 双眼自然协调、黄色提手鲜明)",
        "note": "22 色感知量化释放足够棕灰中间阶，告别纸箱强硬黑条，远侧小眼贴合透视轮廓、近侧大眼保有清晰 H1 眼神光，白猫整体姿态舒展自然。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（告别 6×6 死板黑饼眼 · 还原真实杏仁灵动眼）",
        "tag": "#03 · 照片原生眼型 / 自然虎斑渐变",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.4.2/v142_03_slic_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 硬盖 6×6 大黑圆饼眼、下颌略沉暗)",
        "afterImg": "assets/v1.5.0/v150_03_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 还原左圆右杏仁真实橘猫神态)",
        "altAfterImg": "assets/v1.5.0/v150_03_orange_cat_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 瞳孔轮廓、暖棕眼皮与双高光天然逼真)",
        "note": "取消 stampCloseupRoundEye 把整个眼眶强刷 H7 的生硬覆盖，只在真实暗瞳内核与真实角膜反光位做光学保真，搭配 22 色自然渐变，橘白猫立刻褪去机械感，重回原本呆萌灵动的实拍眼神。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（消灭 L 形怪眼与脸颊棕胡子 · 重现清澈大眼白猫）",
        "tag": "#04 · 圆润 2×2 深灰珠光眼 / 零脸颊棕痕",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.4.2/v142_04_blue_bed_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 双眼缺角成 L 形怪块 + 脸颊突兀棕色胡子印 + 胸前粗黑砖)",
        "afterImg": "assets/v1.5.0/v150_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 白脸纯净无瑕、蓝色床单通透干净)",
        "altAfterImg": "assets/v1.5.0/v150_04_blue_bed_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 圆润对称黑眸带暗炭反光角、零脸部杂印)",
        "note": "这是改善幅度最震撼的一组：用连续银白柔和阴影曲线彻底擦除白猫脸颊的棕色胡子断层；并将缺角白角 L 形怪眼升级为『3 格 H7 + 1 格深炭灰珠光』对称圆眼，远看近看都像一双水灵干净的白猫圆眼！"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（告别惨白八角星怪眼 · 深邃烟灰绿玻璃球猫眼）",
        "tag": "#05 · 深邃烟灰绿虹膜 + 圆润黑瞳",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.4.2/v142_05_calico_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 惨白八角形虹膜外壳 + 微小十字黑瞳像外星机器人)",
        "afterImg": "assets/v1.5.0/v150_05_calico_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 还原三花猫深邃斜睨灵魂)",
        "altAfterImg": "assets/v1.5.0/v150_05_calico_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 低饱和暗调虹膜 + 圆润高光黑瞳超自然)",
        "note": "将三花虹膜亮度从过曝的 152 银白降回贴合原图的 48..108 深邃烟灰绿阶梯，并把十字小瞳放大为自然饱满的圆瞳带左上角 H1 眼神光，彻底消除了令人不适的机械八角框眼感。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 零绿斑洁净墙面特写",
        "img": "assets/v1.5.0/v150_01_crop_box_closeup.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图 H5 描边 · 纯色块特写",
        "img": "assets/v1.5.0/v150_01b_cutout_closeup.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫 · 1:1 纯色块特写",
        "img": "assets/v1.5.0/v150_02_full_box_closeup.png"
      },
      {
        "code": "S04",
        "title": "#03 大头橘白猫 · 写真原生眼型特写",
        "img": "assets/v1.5.0/v150_03_orange_cat_closeup.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫 · 圆眸净颜特写",
        "img": "assets/v1.5.0/v150_04_blue_bed_closeup.png"
      },
      {
        "code": "S06",
        "title": "#05 三花黑面具猫 · 深邃玻璃球猫眼特写",
        "img": "assets/v1.5.0/v150_05_calico_closeup.png"
      }
    ]
  },
  {
    "id": "v1.4.2",
    "version": "v1.4.2",
    "build": 17,
    "date": "2026-12-01 23:33",
    "title": "v1.4.2 · 纯正清晰「色块图」默认回归 + 双峰轮廓众数 + SLIC 橘猫 / 双轮 OKLab 实拍高清特写",
    "commit": "tag v1.4.2",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.4.2",
    "apkInfo": "豆绘工坊 v1.4.2 (Build 17) · Release APK (4,460,513 bytes · SHA256 29500bb3f8b71e026ab39857b343af90ec35a1f94beab68cee34072272b4d7ba)",
    "pdfUrl": "",
    "directions": [
      "【纯正「色块图」默认视图回归 (`cylindricalBeads = false`)】尊重拼豆玩家读图直觉，工作台默认恢复饱满干净、无缝贴合的传统矩形色块图，彻底消除密集圆孔带来的颗粒视觉干扰，色阶平滑度与五官细节一目了然（顶栏仍保留『色块图/立体豆』一键切回立体豆预览）。",
      "【算法实力同框直观对照（双峰轮廓众数 + 双轮 OKLab 双边 + Gerstner SLIC）】第 3 列展示真机全屏纯色块工作台，第 4 列直出真机 1:1 高清色块特写，可直接对比 v1.3.3 看出白猫轮廓零灰边、#03 橘白猫 SLIC 洁净虎斑块面、#04 皇室蓝床单去噪与 #05 三花猫眼锐度跃迁。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（纯色块默认回归 · 双峰轮廓众数零灰边）",
        "tag": "#01 · 纯色块全屏 / 1:1 高清特写",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 猫背与纸箱交界带混色灰边)",
        "afterImg": "assets/v1.4.2/v142_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.4.2 真机纯色块工作台 · 边缘利落洁净)",
        "altAfterImg": "assets/v1.4.2/v142_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 白猫轮廓锐利、双瞳清亮)",
        "note": "切回纯正平铺色块图并与 v1.3.3 同框直比：双峰轮廓众数大幅清除了白猫背部与棕色纸箱交界的泥糊灰边，10×10 双线拼板缝配合 3 格立体远眼与 2×2 H1 高光近眼干净清爽。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（异形抠图 H5 描边 + 纯色块特写）",
        "tag": "#02 · 清晰纸箱层次 / 干净异形贴纸",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 纸箱质感偏碎、边缘带灰晕)",
        "afterImg": "assets/v1.4.2/v142_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.4.2 真机纯色块工作台 · 纸箱/白猫边界清透)",
        "altAfterImg": "assets/v1.4.2/v142_02_full_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 纸箱提手与白毛轮廓分明)",
        "note": "得益于 OKLab+CIEDE2000 双阶感知量化、色相锚点保护与双轮双边滤波，纸箱纹理干净统一，白猫肩背轮廓与黄黑提手色块锐利无杂边。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（Gerstner SLIC 超像素纯色块效果震撼跃升）",
        "tag": "#03 · SLIC 超像素干净块面 / 手工级读图质感",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 额头眉心杂格偏多、块面偏碎)",
        "afterImg": "assets/v1.4.2/v142_03_slic_grid.png",
        "afterLabel": "更新后 (v1.4.2 SLIC 超像素色块工作台 · 额纹粉鼻极度整洁)",
        "altAfterImg": "assets/v1.4.2/v142_03_slic_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 块面如手工精修画般利落)",
        "note": "同是色块图对比一目了然：SLIC 超像素贴边抽象把 v1.3.3 中散碎的额头和面颊过渡自动归并为大块洁净虎斑，eyeBoost 4× 刚度牢牢锁住圆润双瞳与 H1 高光不变形。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（双轮双边去块噪 · 纯白猫身 × 皇室蓝条纹）",
        "tag": "#04 · 去块噪洁净蓝单 / 白猫轮廓无灰边",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 蓝床单花格碎点较多)",
        "afterImg": "assets/v1.4.2/v142_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.4.2 双轮 OKLab 双边色块工作台)",
        "altAfterImg": "assets/v1.4.2/v142_04_blue_bed_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 白毛清透、蓝条纹利落)",
        "note": "双轮 OKLab 边缘感知滤波搭配双峰轮廓众数采样，白猫背脊与蓝色床单对角条纹清晰干爽、极少零碎杂格，对称 2×2 圆瞳与粉耳尖神态逼真。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（OKLab 暗中性灰锁 × 三阶猫眼纯色块）",
        "tag": "#05 · 暗灰锁护航 / 三阶雾绿猫眼利落呈现",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 额头微杂、暗部偶见偏灰噪点)",
        "afterImg": "assets/v1.4.2/v142_05_calico_grid.png",
        "afterLabel": "更新后 (v1.4.2 OKLab 暗灰锁色块工作台)",
        "altAfterImg": "assets/v1.4.2/v142_05_calico_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 黑面具纯净、玻璃球猫眼传神)",
        "note": "暗中性灰锁守护深黑面具不泛杂色，8-邻域斜线与高反差保护保住『干嘛』白字笔画与左右杏仁三阶雾灰绿虹膜双瞳，纯色块特写下清晰无比。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁白猫 · 纯色块 1:1 特写",
        "img": "assets/v1.4.2/v142_01_crop_box_closeup.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图 H5 描边 · 纯色块特写",
        "img": "assets/v1.4.2/v142_01b_cutout_closeup.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫 · 纯色块特写",
        "img": "assets/v1.4.2/v142_02_full_box_closeup.png"
      },
      {
        "code": "S04",
        "title": "#03 橘白猫 SLIC 超像素 · 纯色块特写",
        "img": "assets/v1.4.2/v142_03_slic_closeup.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫 · 纯色块特写",
        "img": "assets/v1.4.2/v142_04_blue_bed_closeup.png"
      },
      {
        "code": "S06",
        "title": "#05 三花黑面具 · 纯色块特写",
        "img": "assets/v1.4.2/v142_05_calico_closeup.png"
      }
    ]
  },
  {
    "id": "v1.4.1",
    "version": "v1.4.1",
    "build": 16,
    "date": "2026-12-01 23:14",
    "title": "v1.4.1 · 双峰轮廓众数锐化 + 双轮 OKLab 滤波升级（全系 2.5D 立体豆实拍 + 高清放大特写展示）",
    "commit": "tag v1.4.1",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.4.1",
    "apkInfo": "豆绘工坊 v1.4.1 (Build 16) · Release APK (4,460,513 bytes · SHA256 a0932848d9cfdebbf2e58a453ce60be669a4942cf37f39b99fd85477b5ac10f7)",
    "pdfUrl": "",
    "directions": [
      "【边缘防混泥重构 (CellAccumulator 双峰众数采样)】在非眼部轮廓交界格检测高低亮度跨度 (>=46) 时，不再机械线性均值把白猫/背景混成灰糊泥边，而是拆分亮/暗簇取占比占优簇，猫身、猫耳、蓝床单斜纹边界瞬间干净利落。",
      "【双轮自适应步长 OKLab 双边滤波 + SLIC 色度收敛校准】对除眼眶锁定区外进行 2 轮自适应跨步 OKLab 边缘感知滤波，扫除 JPEG 块噪与皮毛花点；同时加强 SLIC 色彩聚类色度权重 (1.85×)，保持 #03 虎斑锐利同时避免 #04 白猫颈部串入粉橘。",
      "【网页对比全系改用 2.5D 立体豆视图 + 高清局部特写】全面下线网页展示中的所有平铺色块图，第 3 列展示真机 2.5D 立体豆全屏工作台，第 4 列直出真机 1:1 无损裁切高清特写（清晰可见 1:3 中心熔孔、左上高光、豆间阴影与双线板缝）。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（2.5D 立体豆全屏 + 高清 1:1 熔孔细节特写）",
        "tag": "#01 · 2.5D 立体豆特写 / 锐利白猫剪影",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.3 传统平铺色块 · 猫背与纸箱交界带混色灰边)",
        "afterImg": "assets/v1.4.1/v141_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.4.1 真机 2.5D 立体豆工作台 · 边缘众数零灰边)",
        "altAfterImg": "assets/v1.4.1/v141_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 1:3 熔孔/高光/远近双瞳纤毫毕现)",
        "note": "通过双峰轮廓众数采样砍掉白猫背脊与纸箱交界的模糊过渡带，并配合 2.5D 半透空心立体豆与 1:1 高清特写裁图，网页端无需手动放大即可直观对比立体豆工艺质感与锐利轮廓。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（双轮双边净噪 + 异形抠图 2.5D 立体豆）",
        "tag": "#02 · 纸箱立体质感 / 2.5D 高清特写",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块 · 纸箱质感偏碎)",
        "afterImg": "assets/v1.4.1/v141_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.4.1 2.5D 立体豆工作台 · 轮廓清晰)",
        "altAfterImg": "assets/v1.4.1/v141_02_full_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 颗粒分明质感拉满)",
        "note": "第 3 列保持真机全屏立体豆视角，第 4 列以真机高清局部特写直观呈现纸箱印纹、黄色提手、白猫毛发边界与双眼立体结构。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（Gerstner SLIC 超像素抽象 × 2.5D 立体豆）",
        "tag": "#03 · SLIC 超像素贴边 / 虎斑明晰",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块 · 块面细节略碎)",
        "afterImg": "assets/v1.4.1/v141_03_slic_grid.png",
        "afterLabel": "更新后 (v1.4.1 超像素贴边抽象 + 2.5D 立体豆)",
        "altAfterImg": "assets/v1.4.1/v141_03_slic_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 SLIC 超像素 2.5D 立体豆高清特写 · 虎斑鼻梁圆瞳绝美)",
        "note": "Gerstner SLIC 超像素抽象搭配 2.5D 立体豆高清特写，橘白猫额头虎斑、粉嫩鼻头与带 H1 角膜高光的深邃双瞳一目了然。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（双轮双边扫除床单噪点 × 2.5D 立体豆特写）",
        "tag": "#04 · 纯净白猫轮廓 / 皇室蓝床单",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块 · 床单略显散碎)",
        "afterImg": "assets/v1.4.1/v141_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.4.1 双轮 OKLab 双边 + 2.5D 立体豆)",
        "altAfterImg": "assets/v1.4.1/v141_04_blue_bed_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 纯白身躯与粉耳 2×2 圆瞳)",
        "note": "双轮自适应 OKLab 滤波结合双峰边缘采样，白猫背脊与皇室蓝床单对角条纹干干净净、白净无串色，搭配对称 2×2 珠光圆瞳在 2.5D 立体豆视角下效果出众。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（OKLab 暗灰锁 × 2.5D 玻璃球猫眼特写）",
        "tag": "#05 · 暗灰锁护航 / 三阶猫眼特写",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块)",
        "afterImg": "assets/v1.4.1/v141_05_calico_grid.png",
        "afterLabel": "更新后 (v1.4.1 2.5D 立体豆工作台)",
        "altAfterImg": "assets/v1.4.1/v141_05_calico_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 三阶雾灰绿虹膜猫眼清晰逼真)",
        "note": "高清特写清晰展示黑面具暗中性灰层次、额头白字笔画与左右杏仁三阶雾灰绿虹膜玻璃球猫眼在 2.5D 立体豆上的还原质感。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁白猫 · 2.5D 立体豆特写",
        "img": "assets/v1.4.1/v141_01_crop_box_closeup.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图 H5 描边 · 立体豆特写",
        "img": "assets/v1.4.1/v141_01b_cutout_closeup.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫 · 立体豆特写",
        "img": "assets/v1.4.1/v141_02_full_box_closeup.png"
      },
      {
        "code": "S04",
        "title": "#03 橘白猫 SLIC · 立体豆特写",
        "img": "assets/v1.4.1/v141_03_slic_closeup.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫 · 立体豆特写",
        "img": "assets/v1.4.1/v141_04_blue_bed_closeup.png"
      },
      {
        "code": "S06",
        "title": "#05 三花黑面具 · 立体豆特写",
        "img": "assets/v1.4.1/v141_05_calico_closeup.png"
      }
    ]
  },
  {
    "id": "v1.4.0",
    "version": "v1.4.0",
    "build": 15,
    "date": "2026-12-01 22:25",
    "title": "v1.4.0 · 开源顶尖算法融合与 2.5D 立体豆工艺级视效升级（OKLab + CIEDE2000 双阶量化 / Gerstner SLIC 超像素抽象 / 2.5D 半透空心柱豆 / 粘性标尺）",
    "commit": "tag v1.4.0",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.4.0",
    "apkInfo": "豆绘工坊 v1.4.0 (Build 15) · Release APK (4,460,513 bytes · SHA256 0d797e3d537382db968f21d81b334a102579b166e607dc71873183c2784ca998)",
    "pdfUrl": "",
    "directions": [
      "深度横向拆解 GitHub 14 个高星拼豆与像素化开源项目（sedthh/pyxelate、Zippland/perler-beads、harry75369/Resample、zwhy149/bead-grid-studio、a31521424/pixel-to-beads、umbra-w/Beadify、LunarXuan/Pindo、gametorch/image_to_pixel_art_wasm 等），将经源码验证有效的核心算法整合并修正开源原仓缺陷。",
      "【双阶感知量化与暗灰描边锁 (OklabQuantizer)】融合 Björn Ottosson 精确 OKLab（1.35× 亮度加权 + Top-24 快速筛）与全参数 CIEDE2000 精排；引入 zwhy149 暗中性灰锁（杜绝深黑/炭灰轮廓串色）及 a31521424 高光反黄偏置（保护白毛与高光不泛柠檬黄），并支持方差门控蛇形扫描 OKLab Atkinson 75% 柔光抖动（可选开关）。",
      "【三档专业像素抽象引擎 (ConvertStyle)】新增『写真双边精修（自适应步长 OKLab 双边滤波）』『超像素贴边抽象（Gerstner SIGGRAPH/NPAR 2012 耦合 SLIC，修正原仓 sigma=0 与眼眶坍缩缺陷）』『动漫锐利众数（4-bit 显著性暗度加权投票 + ≥0.78 斜线连续性保护）』。",
      "【色相锚点调色盘精简与形态去噪 (BeadGridRefiner + ColorPhotoEnhancer)】limitColors 保留最多 3 个色相差异显著的主色锚点（14× 权重）并施加 6× 有彩/中性跨栏惩罚；孤立噪点清理加入 umbra-w 8-邻域斜线笔画保护与 LunarXuan ΔL>=42 高对比高光保护。",
      "【2.5D 半透空心立体豆工艺级画布 + 粘性标尺】参考 bead-grid-studio 工艺级画布，默认升级为半透环形+1:3 中心熔孔+左上高光+豆间环境光遮蔽投影的『立体豆』视图（支持顶部『立体豆/色块图』一键秒切）；新增视口钳位粘性标尺、10×10 高对比双线拼板缝与 WCAG 2.1 精确反转色号文字。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（2.5D 立体豆工艺视图 + 烫豆质感跃迁）",
        "tag": "#01 · 2.5D 立体豆默认视图 / 零绿斑洁净墙面",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.3 传统平铺色块 · 右上偶见杂斑)",
        "afterImg": "assets/v1.4.0/v140_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.4.0 2.5D 立体豆视图 · 逼真熔孔手感与双立体猫眼)",
        "altAfterImg": "assets/v1.4.0/v140_01_crop_box_baked.png",
        "altAfterLabel": "更新后 (v1.4.0 72% 烫豆成品预览 · OKLab 双边平滑无杂点)",
        "note": "在严格延续 v1.3.3 双眼形态（远眼 3 格弯瞳、近眼 2×2 带 H1 高光）的前提下，网页对照全程采用 2.5D 半透空心立体豆视图与烫豆成品预览；右上纸箱背景经过自适应步长 OKLab 双边滤波与去绿保护后杂斑显著消退。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（异形抠图 2.5D 描边 + 成品实烫对比）",
        "tag": "#02 · 异形抠图立体豆 / 全景 OKLab 双边",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺网格 · 纸箱质感偏碎)",
        "afterImg": "assets/v1.4.0/v140_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.4.0 2.5D 立体豆 + OKLab+CIEDE2000 纸箱层次立体)",
        "altAfterImg": "assets/v1.4.0/v140_01b_cutout_grid.png",
        "altAfterLabel": "同步验证 (#01b 异形抠图 H5 描边 · 2.5D 立体豆挂件效果)",
        "note": "通过 OKLab Top-24 + CIEDE2000 双阶感知量化、6× 中性暗灰跨栏阻断及 14× 色相锚点保护，完整保留白猫纯白毛发、黄红提手色与纸箱暗棕印刷纹理；异形抠图模式在 2.5D 立体豆视角下直接呈现成品挂件质感。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（写真双边精修 vs Gerstner SLIC 超像素抽象）",
        "tag": "#03 · SLIC 超像素贴边抽象 / 暖橘鼻梁零白斑",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 网格采样 · 块面细节略碎)",
        "afterImg": "assets/v1.4.0/v140_03_slic_grid.png",
        "afterLabel": "更新后 (v1.4.0 超像素贴边抽象 + 2.5D 立体豆 · 虎斑眉纹与粉鼻干净锐利)",
        "altAfterImg": "assets/v1.4.0/v140_03_orange_cat_grid.png",
        "altAfterLabel": "更新后 (v1.4.0 写真双边精修模式 · 渐变柔滑顺畅)",
        "note": "新增 Gerstner NPAR 2012 耦合 SLIC 超像素抽象引擎（eyeBoost 4× 刚度锁定眼眶不形变），把橘猫额头虎斑、鼻梁白纹与粉鼻归拢为利落贴合轮廓的块面，同时『写真双边精修』继续保留细腻写实毛发光影，满足不同手作风格偏好。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（超像素贴边抽象大幅消除床单与白毛花噪点）",
        "tag": "#04 · SLIC 干净块面 / 床单条纹不糊不碎",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 网格平均 · 蓝床单与白猫腹影略显零碎)",
        "afterImg": "assets/v1.4.0/v140_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.4.0 超像素贴边抽象 + 2.5D 立体豆 · 轮廓利落清透)",
        "altAfterImg": "assets/v1.4.0/v140_04_blue_bed_baked.png",
        "altAfterLabel": "更新后 (v1.4.0 72% 烫豆预览 · 耳尖粉橘与蓝白对比极佳)",
        "note": "在低密度全景白猫图上启用『超像素贴边抽象』，白猫背部高光与腹部灰影归并得干净通透、蓝床单斜纹线条凝练不散碎，同时严格维持 2×2 对称珠光圆瞳与无厚眼框的清透风格。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（OKLab 暗灰锁 + 2.5D 玻璃球三阶猫眼）",
        "tag": "#05 · 暗中性灰锁 / 2.5D 立体猫眼灵魂拉满",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块)",
        "afterImg": "assets/v1.4.0/v140_05_calico_grid.png",
        "afterLabel": "更新后 (v1.4.0 2.5D 立体豆 · 暗灰锁守护黑面具与杏仁猫眼)",
        "altAfterImg": "assets/v1.4.0/v140_05_calico_baked.png",
        "altAfterLabel": "更新后 (v1.4.0 72% 烫豆预览 · 双眼呼应清晰传神)",
        "note": "融合 zwhy149 暗中性灰锁（okL<0.55 且 okC<0.030 不串入有彩泥色）与 umbra-w 8-邻域斜线孤点保护，黑面具深灰层次、『干嘛』白字笔画与左右杏仁三阶雾灰绿虹膜猫眼在 2.5D 立体豆视图下质感全面跃升。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 2.5D 立体豆默认工作台",
        "img": "assets/v1.4.0/v140_01_crop_box_grid.png"
      },
      {
        "code": "S02",
        "title": "#01 紧裁纸箱白猫 · 72% 烫豆成品预览",
        "img": "assets/v1.4.0/v140_01_crop_box_baked.png"
      },
      {
        "code": "S03",
        "title": "#01b 异形抠图 H5 描边 · 立体豆挂件",
        "img": "assets/v1.4.0/v140_01b_cutout_grid.png"
      },
      {
        "code": "S04",
        "title": "#02 完整纸箱白猫 · 2.5D 立体豆全景",
        "img": "assets/v1.4.0/v140_02_full_box_grid.png"
      },
      {
        "code": "S05",
        "title": "#03 大头橘白猫 · SLIC 超像素抽象",
        "img": "assets/v1.4.0/v140_03_slic_grid.png"
      },
      {
        "code": "S06",
        "title": "#03 大头橘白猫 · 写真双边精修 72% 烫豆",
        "img": "assets/v1.4.0/v140_03_orange_cat_baked.png"
      },
      {
        "code": "S07",
        "title": "#04 蓝床单白猫 · SLIC 超像素块面",
        "img": "assets/v1.4.0/v140_04_blue_bed_grid.png"
      },
      {
        "code": "S08",
        "title": "#05 三花黑面具猫 · 暗灰锁 + 2.5D 猫眼",
        "img": "assets/v1.4.0/v140_05_calico_grid.png"
      }
    ]
  },
  {
    "id": "v1.3.3",
    "version": "v1.3.3",
    "build": 14,
    "date": "2026-12-01 21:39",
    "title": "v1.3.3 · 写实像素级五官与眼部渲染引擎全面重构（远眼立体塑形 / 低密高光复活 / 腮部白斑根治 / 零厚眼框 / 三花雾灰绿三阶渐层猫眼）",
    "commit": "tag v1.3.3",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.3",
    "apkInfo": "豆绘工坊 v1.3.3 (Build 14) · Release APK (4,427,741 bytes · SHA256 c1255dd13ad23bcc06975567a86d61e6430b045513485c5ee5594b26d7f4ae50)",
    "pdfUrl": "",
    "directions": [
      "#01 远眼杜绝 1×1 孤点（stampProfileCompactEye）：废除 rx<0.78 强制压成单像素点的退化分支，改为依据子像素覆盖度与真实暗度选出 2~3 格连贯黑瞳 + 柔化内角过渡，近眼保持 H1 高光与柔和眼睑托底，远眼立体饱满且无误塞白点。",
      "#02 低密度近眼高光复活：解除 max(rx,ry)>=0.90 的生硬门槛，只要近侧主眼检测到真实角膜反光核即可在 2×2 瞳孔左上角稳定点亮 H1 高光并用柔和灰棕微影托起反光层次；远眼同步升级为连贯 2 格斜向微眼。",
      "#03 根治橘白猫腮部突兀白斑与鼻梁偏黄（ColorPhotoEnhancer + NativeBeadConverter）：升级保色相软肩曝光滚降（消除单通道 R 截断导致的暖桃变柠檬黄）、移除全局无保护 1.50× 暗部暴增、按边缘梯度门控低清反锐化（只锐化眼眶与强边界、不放大脸颊平缓渐变），并改为按实有占比保护色号以释放暖米色过渡槽位。",
      "#04 彻底去除「眼皮比眼睛大」的厚棕墨镜框（stampFrontalCompactEye）：移除 CellAccumulator.inLidRing 强行染棕与四面外扩 paintLid，改用 2×2 居中对称圆眼（3 格 H7 深瞳 + 1 格同向左上珠光高光），纯白脸颊直抵眼缘、眼睑比例完全忠于原图。",
      "#05 三花暗面具眼部从「纸片灰块」升级为「写实玻璃球三阶猫眼」（stampDarkMaskShadedEye + 控色度提亮）：基于真实照片提取虹膜真实色相并限制色度放大倍率（杜绝苔绿溢出），以杏仁弧度眼眶 + 上睑阴影 H5 / 中阶雾灰绿 M15 / 下外弧微光 M2-H23 三阶渐层虹膜 + 圆润黑瞳 + 双眼对称 H1 角膜高光重塑灵动猫眼，同时完整保留金棕眉毛与暖橘脸颊。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（远眼立体塑形告别单像素点）",
        "tag": "#01 · 远眼 3 格立体弯瞳 / 近眼高光",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.2/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 右上远眼缩成 1×1 孤黑点像黑痣)",
        "afterImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 远眼 3 格倾斜立体暗瞳 + 近眼 2×2 H1 高光)",
        "altAfterImg": "assets/v1.3.3/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (v1.3.3 异形抠图 · 洁净白猫贴纸同样具备双立体猫眼)",
        "note": "直击 #01『另外一只眼就一个像素点不太好』反馈：在 52×29 画幅下将远侧透视小眼重构为贴合真实倾斜走向的 3 格弯瞳与内角柔影，既保持与近眼主次有别（无多余白点），又彻底摆脱单像素孤点观感；异形抠图模式同步验证干净无粘连。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（低密度近眼高光复活）",
        "tag": "#02 · 近眼 H1 高光复活 / 远眼成对",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.2/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 2×2 纯黑死眼无高光、远眼单像素点)",
        "afterImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 近眼 2×2 恢复左上 H1 高光 + 远眼 2 格斜瞳)",
        "altAfterImg": "assets/v1.3.3/after_full_box_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 远景白猫眼神灵动有神)",
        "note": "直击 #02『眼睛没高光也不好看』痛点：解除过高的 0.90 半径高光门限后，近侧 2×2 主眼立即点亮纯净 H1 眼神光，并以柔和浅棕微影轻托左上高光边缘防止与白毛融化；同时远眼从 1 格黑点升级为利落 2 格斜向小眼。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（根治右腮白斑与鼻梁泛黄）",
        "tag": "#03 · 顺滑暖橘渐变 / 零腮部白斑",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.2/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 右腮突兀淡粉白斑 + 鼻梁过曝偏柠檬黄)",
        "afterImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 右腮暖橘顺滑过渡 + 圆润高光双瞳)",
        "altAfterImg": "assets/v1.3.3/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 面部光影自然柔和无断层)",
        "note": "根治 #03『脸上一块白斑很违和』：定位到三大叠加根因——正常曝光图被 1.14× 硬拉并截断 R 通道、低清全局 0.55 反锐化放大了腮部微弱明暗梯度、以及未出现的 H1/H5/H16 强占 16 色配额挤掉暖米过渡色。三管齐下修复后，右腮与鼻梁恢复柔和自然的暖橘奶油过渡，同时保留广受好评的圆润高光大眼。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（卸除厚重棕框还原清透白猫眼）",
        "tag": "#04 · 零厚眼框 / 对称 2×2 珠光瞳",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.2/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 上下左右 6 格厚棕框比眼睛还大像戴墨镜)",
        "afterImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 纯白脸颊直衔对称 2×2 珠光圆眼)",
        "altAfterImg": "assets/v1.3.3/after_blue_bed_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 清爽还原原图白猫灵气)",
        "note": "彻底治愈 #04『眼皮比眼睛大、完全不符合原图风格』：全面移除外扩 4 向厚棕描框与白毛眼眶强染色，直接在纯白脸部雕刻两只同行对称的 2×2 紧凑圆瞳（3 格深黑 H7 + 左上柔和银灰微光），鼻梁保留清晰 2 列白毛，完美还原原图清新素净的白猫神态。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（写实三阶雾灰绿渐层猫眼）",
        "tag": "#05 · 雾灰绿三阶虹膜 + 圆瞳 + 双高光",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.2/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 死板扁平 H23 灰方块 + 黑砖瞳无眼神)",
        "afterImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 杏仁弧度三阶雾灰绿虹膜 + 圆润黑瞳 + 双 H1 高光)",
        "altAfterImg": "assets/v1.3.3/after_calico_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 玻璃球立体猫眼灵魂拉满)",
        "note": "对 #05 进行了彻底的像素级写实重做：废除旧版僵硬平涂灰块与矩形黑柱，改为贴合原图真实大眼比例的杏仁弧度眼眶，用控色度提亮提取真实雾灰绿低饱和虹膜阶梯（上睑阴影 H5 -> 中阶雾绿 M15 -> 下外弧微光 M2/H23），包裹对称圆润黑瞳并点亮左上 H1 角膜高光与过渡柔光，上方金棕眉毛与两侧橘白花纹完整保留。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 远眼 3 格弯瞳 / 近眼高光 (52×29)",
        "img": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png"
      },
      {
        "code": "S02",
        "title": "#02 完整纸箱白猫 · 近眼 H1 高光复活 (52×51)",
        "img": "assets/v1.3.3/after_full_box_cat_grid.png"
      },
      {
        "code": "S03",
        "title": "#03 大头橘白猫 · 顺滑暖橘无白斑 + 圆瞳 (52×51)",
        "img": "assets/v1.3.3/after_orange_cat_grid.png"
      },
      {
        "code": "S04",
        "title": "#04 蓝床单白猫 · 零厚眼框对称珠光眼 (52×42)",
        "img": "assets/v1.3.3/after_blue_bed_cat_grid.png"
      },
      {
        "code": "S05",
        "title": "#05 三花黑面具猫 · 写实三阶雾灰绿玻璃猫眼 (52×44)",
        "img": "assets/v1.3.3/after_calico_cat_grid.png"
      }
    ],
    "pros": [
      "5 大真实案例全部经由纯 JVM 像素端到端测试（RealPhotoEyeRegressionTest）与 Android 模拟器 Release APK 实跑双重闭环验证（zero crashes），所有交付对比图均为真机渲染截图。",
      "全面消灭五大核心痛点：#01 远眼告别 1×1 孤点；#02 近眼高光复活；#03 腮部白斑与鼻梁泛黄彻底消失；#04 厚重棕框墨镜彻底卸除；#05 从纸片灰块跃升为极具灵魂的三阶渐层玻璃球猫眼。",
      "全程严格遵守 AGENTS.md 模块化规范，新增 5 图端到端回归单测防止未来改动回退任何眼部或肤色指标。"
    ],
    "cons": [
      "客观细节自检：#04 蓝床单白猫在右眼左下角（row 15, col 43）仍保留 1 格来自原图眼窝微影的自然浅暖灰豆，整体已远胜 v1.3.2 的 12 格厚棕框，但极近距离放大下左右眼下缘像素并非绝对镜像。",
      "#02 完整纸箱白猫因画幅拉远、头部仅占 ~8×7 格，远侧小眼在物理 52 格网格上只能以 2 格斜向呈现，若需更高精细度可切换至 64~72 格高密规格。"
    ]
  },
  {
    "id": "v1.3.2",
    "version": "v1.3.2",
    "build": 13,
    "date": "2026-11-29 17:38",
    "title": "v1.3.2 · 五大用例眼部解剖与低采样保真专项精修（单双高光区分 / 去眼形粘连 / 圆瞳复归 / 完整暖棕眶 / 三花双黑面具三层眼）",
    "commit": "tag v1.3.2",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.2",
    "apkInfo": "豆绘工坊 v1.3.2 (Build 13) · Release APK (4,427,745 bytes · SHA256 fa28097131f55e07274ec67c001790ef6263d6e261f3909151893fe0588b9a22)",
    "pdfUrl": "",
    "directions": [
      "#01 远近主次高光物理区分：仅对严格位于 dn<=0.68 椭圆内芯的反光核（has_inner_glint）保留主眼左上 H1 高光并用黑像素包裹，远眼保持干爽无误塞白点；同步保留异形抠图洁净白猫输出。",
      "#02 低像素分布眼形抗粘连（clearStrayPupilBlack）：清扫紧贴 2×2 / 2×1 瞳孔外缘被量化误吸的深黑孤格，根除 v1.3.1 低采样下左/右眼畸变成 L 形钩或弯条的问题。",
      "#03 回归圆润瞳孔 + 上下眼皮光影轮廓：弃用 v1.3.1 偏扁圆环，恢复 v1.3.0 饱满圆瞳（wRad=min(3.2,rx*0.90), hRad=min(3.1,ry*0.88), dn<=0.94）与左上 H1 高光，并叠加上眼皮暖棕折痕与下眼睑柔和阴影。",
      "#04 白猫完整暖棕眼周包边：在 finishStudioEnhance 保护 eyeSocket 不被白猫提亮算法漂白，并于 CellAccumulator 内保真采样暖棕眼睑色，围绕第 14 行对称双黑瞳补全上睑、眼角与下缘暖棕包边。",
      "#05 暗黑面具双目三层信息全保真（detectDarkMaskEyePair + Retinex 眼白提亮）：检测三花暗毛面具内的左右双眼，对 118..172 亮度眼白局部提亮、抑制深黑误吸，稳稳输出『黑色瞳孔（H7）+ 米白色类棕灰眼白（H23）+ 黑色眼皮描边（H7）』。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（远近眼高光精准区分）",
        "tag": "#01 · 主眼内芯高光 / 远眼无杂白点",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.1/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 一只眼高光表现失衡或远近眼区分不稳)",
        "afterImg": "assets/v1.3.2/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.2 原图融合色号图 · 主眼 2×2 含 H1 高光 / 远眼 2×1 干爽无白点)",
        "altAfterImg": "assets/v1.3.2/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (v1.3.2 异形抠图 · 洁净白猫 + 主眼高光位置准确)",
        "note": "解决 #01『一只眼睛有高光一只没有』反馈里的异常外溢：通过严格限制内芯反光核（dn<=0.68 椭圆内）触发条件，只在清晰受光的近侧主眼（2×2）右上/左上留出被黑瞳包围的 H1 聚光点，远侧小眼（2×1）遵循原图光影保持纯黑利落；同时验证异形抠底切换同样干净无纸箱粘连。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（低密度下眼形去粘连重构）",
        "tag": "#02 · 端正 2×2 / 2×1 猫眼形",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.1/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 邻格深色粘连造成眼形变形成弯钩/L形)",
        "afterImg": "assets/v1.3.2/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 近眼方整 2×2 + 远眼利落 2×1 零粘连)",
        "altAfterImg": "assets/v1.3.2/after_full_box_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 全景构图眼神聚焦不跑偏)",
        "note": "精准治愈 #02『眼睛脱离正常形状』问题：新增 clearStrayPupilBlack 清除紧邻瞳孔边缘、因下采样混色落入深黑的孤立噪声格，防止 2×2 与 2×1 瞳孔在 52×51 低密度画布上粘连拉伸成 L 形或蚯蚓条，远近两眼均回到正常的立体猫眼形态。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（恢复圆瞳高光 + 上下眼皮阴影）",
        "tag": "#03 · 圆润 H7/H1 大眼 + 眼睑柔影",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.1/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 扁平圆环致瞳孔灵动感退化)",
        "afterImg": "assets/v1.3.2/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 饱满圆润 H7 黑瞳 + 左上 H1 高光 + 上下眼皮阴影)",
        "altAfterImg": "assets/v1.3.2/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 粉鼻橘毛与眼窝层次自然立体)",
        "note": "响应 #03 对 v1.3.0 圆瞳设计的好评：回退 v1.3.1 过于生硬的椭圆环参数，重新采用圆润通透的大瞳孔结构（wRad=min(3.2,rx*0.90), hRad=min(3.1,ry*0.88), dn<=0.94）配左上角单格 H1 高光，并在上眼皮描出暖棕弧度折痕、下眼睑保留低明度软阴影。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（对称横瞳 + 完整暖棕眼周勾勒）",
        "tag": "#04 · 同行对称黑瞳 + 闭合暖棕眶",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.1/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 眼周棕色勾勒残缺/上下衔接断层)",
        "afterImg": "assets/v1.3.2/after_blue_bed_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 第 14 行对称 2×1 黑瞳 + 完整暖棕上下眼周勾勒)",
        "altAfterImg": "assets/v1.3.2/after_blue_bed_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 白毛提亮不再冲刷暖棕眼框)",
        "note": "面向 #04『棕色没有勾勒完整』完成全链路贯通：一方面让 finishStudioEnhance 在白猫提亮时绕开 eyeSocket 区域保护真皮暖棕色度，另一方面在 CellAccumulator 按眼眶优先级采样并从 subPal 中补全左右眼两侧眼角、上眼睑拱桥与下眼睑暖棕闭合轮廓。客观不足：纯白脸颊衬托下上下全圈暖棕偏稳重略显厚实（轻微“戴镜感”），后续可进一步淡化下睑饱和度。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（双眼三层解剖细节复活）",
        "tag": "#05 · 双眼黑瞳 + H23 米白眼白 + H7 眼皮描边",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.1/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 暗斑侧眼白/瞳孔/描边全部被黑毛吞噬)",
        "afterImg": "assets/v1.3.2/after_calico_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 左右双目均呈现 H7 黑瞳 + H23 米白眼白 + H7 眼皮描边)",
        "altAfterImg": "assets/v1.3.2/after_calico_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 左右眼神呼应完整辨识度大幅提升)",
        "note": "攻克 #05 最棘手的暗毛面具信息吞噬：在 NativeBeadConverter 引入 detectDarkMaskEyePair 识别左右黑色/深棕面具内的双目中心，针对 118..172 亮度区间执行 Retinex 眼白提亮并阻止低密度网格的深色吞并，最终用 riceScleraCode（H23 米白类棕灰眼白）包裹黑瞳（H7）并在外缘勾出一圈 1 格 H7 黑色眼皮描边。客观不足：左眼黑瞳实际输出宽度约 1 列，略窄于右眼的 2×2，对称宽度仍可在下版继续对齐。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 主眼高光 / 远眼纯净 (52×29)",
        "img": "assets/v1.3.2/after_crop_box_cat_fusion_grid.png"
      },
      {
        "code": "S02",
        "title": "#02 完整纸箱白猫 · 消除粘连恢复猫眼形 (52×51)",
        "img": "assets/v1.3.2/after_full_box_cat_grid.png"
      },
      {
        "code": "S03",
        "title": "#03 大头橘白猫 · 圆润瞳孔 + 眼皮暖棕阴影 (52×51)",
        "img": "assets/v1.3.2/after_orange_cat_grid.png"
      },
      {
        "code": "S04",
        "title": "#04 蓝床单白猫 · 对称黑瞳 + 完整暖棕眶 (52×42)",
        "img": "assets/v1.3.2/after_blue_bed_cat_grid.png"
      },
      {
        "code": "S05",
        "title": "#05 三花黑面具猫 · 双眼 H7 黑瞳 + H23 米白眼白 + H7 描边 (52×44)",
        "img": "assets/v1.3.2/after_calico_cat_grid.png"
      }
    ],
    "pros": [
      "五个编号痛点案例全部在真机/模拟器实跑端到端闭环验证（zero crashes），所有对比图均为 APK 实际屏幕截图，不存在离线脚本替身。",
      "#01 远近眼高光不再混为一谈，主眼 2×2 保留干净被包围的 H1 反光而远眼干爽自然；#02 彻底告别 L 形/蚯蚓条畸变；#03 回归广受认可的圆润黑瞳并兼具上睑折痕与下睑阴影。",
      "#04 解决了纯白猫提亮漂白暖棕眼周的冲突，实现上下眼角完整暖棕包边；#05 在黑花斑暗面具上成功还原了『黑色瞳孔 + H23 米白色类棕灰眼白 + H7 黑色眼皮描边』三层结构，双目均不再丢失成黑洞。"
    ],
    "cons": [
      "客观细节不足（已严格自检实图）：#05 三花猫左眼黑瞳实际输出宽度约 1 列，相比右眼的 2×2 偏瘦一些，左右瞳孔面积完全对称度还有微调空间。",
      "#04 蓝床单白猫为了保证棕色眼眶不破断，在纯白脸部衬托下的上下全包暖棕稍显厚实，近看有一丝类似『小眼镜框』的视觉分量；后续可通过适当减薄下睑权重进一步自然化。"
    ]
  },
  {
    "id": "v1.3.1",
    "version": "v1.3.1",
    "build": 12,
    "date": "2026-11-29 01:48",
    "title": "椭圆杏仁眼睑阴影 · 低像素成对对称瞳 · 低清反糊锐化",
    "commit": "tag v1.3.1",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.1",
    "apkInfo": "4,427,745 bytes · SHA-256 6e679b22...b83a2f · Release Verified",
    "pdfUrl": "",
    "directions": [
      "眼部解剖轮廓重构（#03 大头橘白猫痛点）：修正白色宠物判定以排除橘猫与深色斑猫，消除眼周漂白与平面褐块；基于局部前 26% 暗部保留上下眼皮阴影，并按横纵比例铺设椭圆杏仁瞳与顶部 H1 高光。",
      "低像素比例成对规整（#02 纸箱白猫 & #04 蓝床单白猫痛点）：缩小眼区面积下限、放开高分图短边 360px 以下两倍上采样检测并加强四象限亮环防误判；新增正脸双眸对齐算法统一同行格宽并抹除溢出褐糊点。",
      "极低清输入自适应锐化降糊（#05 三花梗图猫痛点）：当每格平均源像素不足 4.2px 时切换双边反锐化掩模并大幅减弱大核 Kuwahara 与 MRF 平滑，锁住五官、花斑与小眼虹膜轮廓。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（回归稳态校验）",
        "tag": "回归稳态校验",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.0/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 原图精修保背景 + H1 高光眼)",
        "afterImg": "assets/v1.3.1/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 完整纸箱背景 + 干净双眼)",
        "altAfterImg": "assets/v1.3.1/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (可选：异形抠图 + 深度去底纯猫贴纸)",
        "note": "纸箱与瓷砖背景保留及异形纯猫贴纸模式保持同样利落干净，两套输出均无褐色泥污与断裂。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（低像素分布小眼重塑）",
        "tag": "低分双瞳稳定",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.0/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 低像素比下远眼退化、近眼呈 L 形高光缺口)",
        "afterImg": "assets/v1.3.1/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 1×2 远侧弯瞳 + 2×2 完整近瞳)",
        "altAfterImg": "assets/v1.3.1/after_full_box_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "全景构图中猫头占格极小，v1.3.1 避免在 2×2 小瞳孔里强抠白角造成缺角「L形」，并以中性 H5 深灰替代粘连红棕斑，神态完整利落。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（椭圆杏仁眼 + 上下眼皮阴影）",
        "tag": "椭圆眼型 & 眼睑阴影",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.0/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 纯圆黑球瞳 + 眼周漂白平褐)",
        "afterImg": "assets/v1.3.1/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 椭圆瞳 + H5/H6 上下眼睑立体阴影)",
        "altAfterImg": "assets/v1.3.1/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "修正橘猫误走白猫漂白链路后，眼眶上方与下方真实还原 H5/H6 深棕与暖褐眼皮阴影，黑瞳呈椭圆杏仁形且自然衔接口角亮弧与眉额橘白条纹。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（左右双眸对称对齐）",
        "tag": "对称双瞳对齐",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.0/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 左眼 1×2 淡灰、右眼 2×2 纯黑严重不对称)",
        "afterImg": "assets/v1.3.1/after_blue_bed_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 同行等宽 2×1 黑瞳 + 白毛通透)",
        "altAfterImg": "assets/v1.3.1/after_blue_bed_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "正脸成对规整模块将原本一灰一黑、一大一小的双眼拉平到第 14 行并统一成对称 2×1 纯黑瞳，同时腹部反光灰影减淡使纯白质感更好。"
      },
      {
        "code": "05",
        "title": "三花梗图猫 · 52×44 格（130×110 低清防糊抗乱码）",
        "tag": "低清锐化防糊",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.0/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 大核平滑过度糊成马赛克泥块)",
        "afterImg": "assets/v1.3.1/after_calico_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 低清反糊锐化 · 右眼虹膜与鼻嘴分明)",
        "altAfterImg": "assets/v1.3.1/after_calico_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "针对 130×110 超低清源图启用双边反锐化后，鼻子三角、嘴角、胡须桥以及右眼黑色花斑内的棕褐眼睑弧与灰色虹膜轮廓清晰显现，不再糊成一团。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "紧裁纸箱白猫 · 融豆成品",
        "img": "assets/v1.3.1/after_crop_box_cat_fusion_baked.png"
      },
      {
        "code": "S02",
        "title": "完整纸箱白猫 · 融豆成品",
        "img": "assets/v1.3.1/after_full_box_cat_baked.png"
      },
      {
        "code": "S03",
        "title": "橘白猫椭圆眼眶 · 融豆成品",
        "img": "assets/v1.3.1/after_orange_cat_baked.png"
      },
      {
        "code": "S04",
        "title": "蓝床单白猫对称眼 · 融豆成品",
        "img": "assets/v1.3.1/after_blue_bed_cat_baked.png"
      },
      {
        "code": "S05",
        "title": "三花低清防糊 · 融豆成品",
        "img": "assets/v1.3.1/after_calico_cat_baked.png"
      }
    ],
    "pros": [
      "案例 #03（大头橘白猫）立体感脱胎换骨：上下眼皮阴影、褐棕眼眶弧线与椭圆瞳孔层次分明，彻底告别平面圆球黑瞳与发白橘毛。",
      "案例 #02（完整纸箱白猫）与案例 #04（蓝床单白猫）小像素比例眼部终于稳住：不再出现 1×2 淡灰对 2×2 纯黑的严重大小眼，也不会硬抠白点把 2×2 小眼劈成缺角 L 形。",
      "案例 #05（130×110 三花低清猫）防糊锐化效果极明显：花斑内的右眼眼眶、虹膜、粉棕鼻尖与口唇线全部立起来，且未触发任何花斑假眼误判。"
    ],
    "cons": [
      "极紧裁小图（案例 #01 434×246 原图精修）近侧 2×2 瞳孔为优先避免 L 形缺角而保留实心黑瞳，未强行点缀单格 H1 高光白（仅异形放大区或高格径有高光）。",
      "案例 #04（蓝床单白猫）右眼第 15 行贴近脸颊暗部影线，融豆视觉上右眼下方仍比左眼厚重约半格，中远景小脸格数物理极限仍存在。",
      "低清表情包（案例 #05 三花）头顶原始白色文字「干嘛……」会随低清防糊算法如实保留白色像素笔画，引擎不做无中生有的 AI 补全。"
    ]
  },
  {
    "id": "v1.3.0",
    "version": "v1.3.0",
    "build": 11,
    "date": "2026-11-29 01:03",
    "title": "演播室高光眸子 · 默认保留背景 · Tarjan 防断加固 · 1:1 A4 PDF",
    "commit": "8ab317d",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.0",
    "apkInfo": "4,411,357 bytes · SHA-256 d519e5fc...3c6264 · Release Verified",
    "pdfUrl": "assets/v1.3.0/sample_1to1_a4_board.pdf",
    "directions": [
      "将默认转图模式从「异形抠图」切回「原图精修（保留完整背景）」，彻底解决纸箱/环境背景无故被抠没的体验问题；同时在「异形抠图」下新增可选开关「深度去底（只留萌宠/纯主体）」。",
      "改为先在 512px 原图提亮并用「成对眼部几何 + 亮环防误判」精准定位双眸，再写回纯黑 H7 瞳孔与 H1 眼神光点缀，彻底告别低分下采样导致的红褐泥眼与十字纽扣眼。",
      "补齐核心拼豆实用工具链：Tarjan 图论防断裂体检与一键 H2 半透豆加固、沉浸式跟拼 RLE 行播报、胶带反面镜像、单指滑涂、0~100% 熨烫火候实时预览、CIEDE2000 Top-4 缺豆平替及 1:1 真实物理尺寸 A4 打印垫板 PDF。"
    ],
    "comparisons": [
      {
        "title": "紧裁纸箱白猫 · 52×29 格（核心回归痛点修复）",
        "tag": "背景保留 & 眼睛重构",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.2.7/before_crop_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.2.7 · 背景全丢 + 红褐泥眼)",
        "afterImg": "assets/v1.3.0/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.0 默认原图精修 · 保背景 + H7/H1 高光眼)",
        "altAfterImg": "assets/v1.3.0/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (可选：异形抠图 + 深度去底纯猫贴纸)",
        "note": "对比极其直观：v1.2.7 将纸箱与磁砖全部挖空成透明格子，右眼退化成暗红棕方块；v1.3.0 默认完整还原纸箱与地面，且双眼点出干净的 H7+H1 眼神光。若用户就是想要悬浮贴纸，开启「深度去底」也能稳定只留净白猫。",
        "code": "01"
      },
      {
        "title": "完整纸箱白猫 · 52×51 格（全景构图）",
        "tag": "眼睛高光增强",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.2.7/before_full_box_cat_fusion.png",
        "beforeLabel": "更新前 (v1.2.6 原图融合 · 眼睛仅有零星灰黑点)",
        "afterImg": "assets/v1.3.0/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.0 · 白毛提亮 + 高光黑眸)",
        "altAfterImg": "assets/v1.2.7/before_full_box_cat_cutout.png",
        "altAfterLabel": "参考：v1.2.7 保留纸箱全图抠底旧版",
        "note": "同框全景对比下，v1.3.0 猫咪头部的白毛更通透，双眼对比度与辨识度显著高于 v1.2.6 原图融合版本。",
        "code": "02"
      },
      {
        "title": "大头橘白猫实拍 · 52×51 格（新增实拍基准）",
        "tag": "圆润大眼高光",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "",
        "beforeLabel": "此前无同图真实手机截图留档（旧版 3×3 眼常成十字纽扣）",
        "afterImg": "assets/v1.3.0/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.0 色号图 · 圆瞳 + 左上 H1 高光)",
        "altAfterImg": "assets/v1.3.0/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.0 · 热熨融豆成品预览)",
        "note": "大头近景下高分辨眼部检测非常稳定：两只圆瞳均准确呈黑丸形并在左上角自动点缀单格纯白 H1 高光，粉鼻头与橘白花纹过渡自然。",
        "code": "03"
      },
      {
        "title": "蓝床单白猫 & 三花梗图猫（防偏绿 & 防误判压测）",
        "tag": "色阱抑制 & 零误判",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeLabel": "对照参考图 2：三花黑面具花斑+白字猫",
        "afterImg": "assets/v1.3.0/after_blue_bed_cat_grid.png",
        "afterLabel": "蓝床单白猫 (52×42 · 白毛阴影中性零偏绿)",
        "altAfterImg": "assets/v1.3.0/after_calico_cat_grid.png",
        "altAfterLabel": "三花小猫 (52×44 · 零花斑假眼误点)",
        "note": "蓝床单强烈反光下猫肚皮灰影落在 H1/H2/H3 纯中性灰白梯；三花脸颊深黑斑点与花纹没有触发任何误点黑瞳。",
        "code": "04"
      },
      {
        "title": "360dp 窄屏 + 1.2× 系统大字体适配对比",
        "tag": "UI 防挤压自检",
        "refImg": "",
        "beforeImg": "assets/v1.2.7/before_narrow_canvas.png",
        "beforeLabel": "更新前 (v1.2.7 · 360dp + 1.2×大字体)",
        "afterImg": "assets/v1.3.0/after_narrow_canvas.png",
        "afterLabel": "更新后 (v1.3.0 · 工具条新增镜像/跟拼/体检仍不折行)",
        "altAfterImg": "",
        "altAfterLabel": "",
        "note": "顶栏、工具条与底部色号按钮在新增多个操作胶囊后依然单行利落、无截断变形。",
        "code": "05"
      }
    ],
    "showcase": [
      {
        "title": "低火候 7% (未熨原豆孔洞)",
        "img": "assets/v1.3.0/after_heat_low.png",
        "code": "S01"
      },
      {
        "title": "高火候 88% (平融质感)",
        "img": "assets/v1.3.0/after_heat_high.png",
        "code": "S02"
      },
      {
        "title": "背面胶带镜像模式",
        "img": "assets/v1.3.0/after_mirrored.png",
        "code": "S03"
      },
      {
        "title": "沉浸式跟拼 RLE 行播报",
        "img": "assets/v1.3.0/after_guided_rle.png",
        "code": "S04"
      },
      {
        "title": "单指连续滑涂",
        "img": "assets/v1.3.0/after_continuous_draw.png",
        "code": "S05"
      },
      {
        "title": "Tarjan 易断8处高亮",
        "img": "assets/v1.3.0/after_integrity_highlighted.png",
        "code": "S06"
      },
      {
        "title": "一键 H2 加固后 (8→4处)",
        "img": "assets/v1.3.0/after_integrity_reinforced.png",
        "code": "S07"
      },
      {
        "title": "CIEDE2000 缺豆平替",
        "img": "assets/v1.3.0/after_substitute_dialog.png",
        "code": "S08"
      }
    ],
    "pros": [
      "默认模式回归「原图精修（保背景）」，符合绝大多数用户框什么出什么的直觉；需要纯贴纸也能通过「深度去底」稳定剥离纸箱。",
      "高分辨率成对眼部引擎在正脸与中景猫上表现优异，橘猫高光瞳孔神态传神，同时对三花花斑和纸箱洞保持 0 误触发。",
      "1:1 A4 PDF（含 2.0 cm 校准尺）、Tarjan 防断加固、跟拼 RLE、镜像、连涂、火候滑块与缺豆平替均在模拟器 E2E 完整验证且 0 崩溃。"
    ],
    "cons": [
      "极侧脸透视边缘眼（紧裁白猫右上贴边眼）受透视压缩仍仅落成 2×2，左眼外侧残留 1~2 颗眼周混合红棕豆，立体感弱于正脸。",
      "暗黑花斑脸中的眼睛（三花猫左眼完全融入黑毛，缺少亮毛外环）会被保守跳过，黑区细节对比略暗；梗图白字未做自动识别剥离。",
      "纸箱印刷葡萄图案在 52×29 小格数下偶发几颗零星深绿豆，可考虑后续加入背景低权重纹理杂点过滤。",
      "长条形 1 豆宽悬空（如连续 6 格单列棘突）点一次「加固(H2)」优先稳固根部与端侧，需点二次才能将全部孤立节点归零。"
    ]
  },
  {
    "id": "v1.2.7",
    "version": "v1.2.7",
    "build": 10,
    "date": "2026-11-28 22:30",
    "title": "窄屏大字体防挤修复 · 边界-中心双背景抠图",
    "commit": "19fa06a",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.2.7",
    "apkInfo": "4,394,977 bytes · SHA-256 5afe06de...df5b7",
    "pdfUrl": "",
    "directions": [
      "移除顶栏/工具条内强制占用 64dp 宽度的 Material3 TextButton，修复 360dp 真机下 `2.6mm·MARD` 折成两行圆球及 `H1` 竖排变形问题。",
      "引入边界-中心富集度双背景识别与 K-Medoids 调色板重精炼，修复紧裁白猫粘连大块棕色纸箱的抠图失败。"
    ],
    "comparisons": [
      {
        "title": "紧裁纸箱白猫 52×29 抠图与窄屏 UI（当时暴露的新问题）",
        "tag": "历史基线归档",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.2.7/before_narrow_canvas.png",
        "beforeLabel": "360dp + 1.2× 大字体工作台排版",
        "afterImg": "assets/v1.2.7/before_crop_box_cat_grid.png",
        "afterLabel": "v1.2.7 转图效果（促成了 v1.3.0 重构：背景被挖空、眼成泥块）",
        "altAfterImg": "assets/v1.2.7/before_crop_box_cat_baked.png",
        "altAfterLabel": "v1.2.7 热熨成品预览",
        "note": "该版本虽修好了真机排版挤压问题并能抠出白猫轮廓，但因默认走抠底且下采样后再识别眼部，用户实测反馈「背景都没了 而且眼睛也很丑」，直接驱动了 v1.3.0 全面重写。",
        "code": "01"
      }
    ],
    "showcase": [],
    "pros": [
      "彻底消除了 360dp 窄屏与系统大字号下的 UI 按钮错位与文字换行挤压。",
      "紧裁状态下能够稳健分离浅白猫咪本体，不再把后面棕色纸箱拖泥带水粘进前景。"
    ],
    "cons": [
      "默认使用「异形抠图」导致保留背景意图的用户大失所望（背景直接变透明棋盘）。",
      "在低分网格上用暗色连通域强修眼部，斜视小眼被揉成暗红棕色浑浊方块，缺乏高光。"
    ]
  }
];
