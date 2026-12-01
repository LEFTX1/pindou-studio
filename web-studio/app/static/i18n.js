/* 豆绘工坊 / Bead Craft Studio · Bilingual ZH / EN i18n dictionary */
(() => {
  "use strict";

  const DICT = {
    zh: {
      pageTitle: "豆绘工坊 · 全球拼豆图纸与AI像素重绘工坊",
      appTitle: "豆绘工坊",
      stdPill: "2.6mm/5mm · 9品牌互通",
      lblGallery: "内置作品库",
      lblBrand: "品牌色卡",
      lblBeadMm: "豆径规格",
      lblPaper: "打印纸张",
      btnSheetPng: "施工图 PNG",
      btnBakedJpg: "熨烫图 JPG",
      btnCsvBom: "清单 CSV",
      btnPdf1to1: "1:1 打印 PDF",
      btnJsonProj: ".pindou.json",
      leftTitle: "图片转拼豆图纸",
      leftHint: "9品牌 · AI精绘",
      uploadPrompt: "点击或拖拽图片到此处",
      uploadSub: "支持猫咪照片、AI 像素画、PNG 透明图",
      btnAlignPixel: "一键对齐",
      lblConvertRoute: "转换算法模式",
      aiStudioTitle: "AI 像素精绘工作室（3 步自由定制）",
      aiStudioTip: "推荐管道：按下列参数自动组装高保真 Prompt 生成像素图，再经本地 1:1 节距对齐与控色；留空 Key 可一键复制 Prompt 到豆包/即梦/Gemini 生图后导入。",
      lblAiStyle: "画风预设",
      optStyleChibi: "Q版萌化（最讨喜）",
      optStyleFaithful: "写实像素忠实",
      optStyleRetro: "复古 8-bit 硬朗",
      optStyleCel: "扁平赛璐珞无边",
      optStyleSticker: "白底挂件贴纸",
      lblAiEye: "眼部神态",
      optEyeSparkling: "水灵动漫高光眼",
      optEyeNatural: "自然贴实原眼神态",
      optEyeBeadDot: "极简豆豆黑圆瞳",
      lblAiContour: "轮廓风格",
      optContourSoft: "深色色相柔边",
      optContourBlack: "1 格深黑轮廓",
      optContourNone: "无轮廓纯色块",
      lblAiBg: "背景策略",
      optBgKeep: "保留并简化原背景",
      optBgWhite: "纯白底抠图",
      optBgPastel: "淡奶油纯色背景",
      lblChibiSlider: "Q版萌化度",
      aiNotesPlaceholder: "补充保留特征（如：左圆右杏仁眼、干嘛字样）",
      optProtoGemini: "协议：Gemini 原生多模态 (:generateContent)",
      optProtoOpenAiEdit: "协议：OpenAI /images/edits",
      optProtoOpenAiChat: "协议：OpenAI 兼容 Chat 中转",
      optProtoManaged: "协议：托管付费网关 (Token / 卡密)",
      aiKeyPlaceholder: "API Key / 授权码（留空可复制 Prompt 手动生图）",
      aiModelPlaceholder: "模型 ID",
      btnCopyPrompt: "复制定制 Prompt",
      btnImportAi: "导入 AI 像素图",
      btnRunAi: "一键 AI 生成像素图",
      chkStage2Native: "锁定 AI 原生节距",
      lblStage2Denoise: "杂点净化",
      optDenoise0: "0 · 保留原像素",
      optDenoise1: "1 · 轻度净噪",
      optDenoise2: "2 · 强力平坦",
      btnRealignStage2: "本地重算对齐 (0消耗)",
      lblBoardSize: "拼板尺寸规格预设",
      lblWidthCols: "宽 (列)",
      lblHeightRows: "高 (行)",
      lblMaxColors: "最大用色数上限",
      chkSuppressGreen: "抑制白毛偏绿（排除 G15/H18/H21/M1-7）",
      chkSmoothEyes: "圆眼柔和抗锯齿（告别棱角）",
      chkRemoveBg: "自动抠除四周纯色背景",
      chkOutline: "外圈加 1 格 H5 炭灰描边",
      btnConvert: "生成拼豆图纸",
      btnImportPindou: "导入 .pindou.json",
      btnNewBlank: "新建空白板",
      tabGrid: "网格色号图",
      tabBaked: "成品效果预览",
      toolBrush: "画笔",
      toolEraser: "橡皮",
      toolPicker: "吸管",
      toolFill: "填充",
      btnUndo: "撤销",
      btnRedo: "重做",
      chkShowCodes: "显色号",
      chkShowGrid: "辅助线",
      btnFitView: "适配",
      statusCoordsDefault: "坐标：移入网格查看行列与 9 品牌色号",
      statusZoomTip: "提示：滚轮缩放 · 空格+拖拽平移 · 点击右侧色号可单独高亮",
      rightTitle: "用豆清点与对照",
      kpiGridLabel: "网格规格",
      kpiBeadsLabel: "实拼 / 备豆",
      kpiSizeLabel: "成品尺寸",
      btnOpenPalette: "全色卡 (221)",
      btnClearHighlight: "取消单独高亮",
      btnCopyBom: "复制采购清单文本（含 9 品牌）",
      palModalTitle: "MARD 221 基准色卡 · 9 大国内外品牌实时对照",
      palModalSub: "支持搜 MARD / COCO / 漫漫 / 盼盼 / 咪小窝 / Perler / Hama / Artkal 或中英文色名",
      palSearchPlaceholder: "搜索色号或中英文色名（如 19001 / White / H1 / Peach）…",
      bakingRenderMsg: "正在渲染实物成品效果…",
      loadingGallery: "正在加载内置作品库…",
      langToggleText: "EN",
      langToggleTitle: "Switch interface to English",
    },
    en: {
      pageTitle: "Bead Craft Studio · Global Fuse-Bead Pattern & AI Pixel Studio",
      appTitle: "Bead Craft Studio",
      stdPill: "Perler / Hama / Artkal / MARD",
      lblGallery: "Sample Gallery",
      lblBrand: "Bead Brand",
      lblBeadMm: "Bead Size",
      lblPaper: "Print Paper",
      btnSheetPng: "Sheet PNG",
      btnBakedJpg: "Melted JPG",
      btnCsvBom: "BOM CSV",
      btnPdf1to1: "1:1 Print PDF",
      btnJsonProj: ".pindou.json",
      leftTitle: "Photo to Bead Pattern",
      leftHint: "9 Brands · AI Studio",
      uploadPrompt: "Click or drop photo / AI pixel art",
      uploadSub: "Supports camera photos, AI pixel art & transparent PNGs",
      btnAlignPixel: "Align 1:1",
      lblConvertRoute: "Conversion Mode",
      aiStudioTitle: "AI Pixel Studio (3-Step Customizer)",
      aiStudioTip: "Recommended: build a pixel-locked prompt below or generate via API, then run local 1:1 pitch alignment & palette control. Leave Key blank to copy the prompt for external generators.",
      lblAiStyle: "Art Style",
      optStyleChibi: "Chibi Cute (Recommended)",
      optStyleFaithful: "Faithful Pixel Portrait",
      optStyleRetro: "Retro 8-bit Crisp",
      optStyleCel: "Soft Cel Shading",
      optStyleSticker: "White-BG Charm Sticker",
      lblAiEye: "Eye Style",
      optEyeSparkling: "Sparkling Anime Eyes",
      optEyeNatural: "Natural Optical Gaze",
      optEyeBeadDot: "Minimal Black Bead Dots",
      lblAiContour: "Contour Style",
      optContourSoft: "Tinted Dark Outline",
      optContourBlack: "1-Bead Black Outline",
      optContourNone: "Lineless Solid Blocks",
      lblAiBg: "Backdrop",
      optBgKeep: "Keep & Simplify Backdrop",
      optBgWhite: "Pure White Cutout",
      optBgPastel: "Soft Cream Backdrop",
      lblChibiSlider: "Chibi Cuteness",
      aiNotesPlaceholder: "Keep details (e.g. heterochromia, text badge)",
      optProtoGemini: "Protocol: Gemini Native (:generateContent)",
      optProtoOpenAiEdit: "Protocol: OpenAI /images/edits",
      optProtoOpenAiChat: "Protocol: OpenAI Chat Image Relay",
      optProtoManaged: "Protocol: Managed Cloud Gateway",
      aiKeyPlaceholder: "API Key / Token (blank = prompt-only workflow)",
      aiModelPlaceholder: "Model ID",
      btnCopyPrompt: "Copy Custom Prompt",
      btnImportAi: "Import AI Pixel Art",
      btnRunAi: "One-Click AI Pixel Art",
      chkStage2Native: "Lock AI Native Pitch",
      lblStage2Denoise: "Denoise",
      optDenoise0: "0 · Raw Pixels",
      optDenoise1: "1 · Light Clean",
      optDenoise2: "2 · Strong Flat",
      btnRealignStage2: "Local Re-align (Free)",
      lblBoardSize: "Pegboard Size Presets",
      lblWidthCols: "W (cols)",
      lblHeightRows: "H (rows)",
      lblMaxColors: "Max Palette Colors",
      chkSuppressGreen: "Clean Whites (Block olive/green cast traps)",
      chkSmoothEyes: "Crisp Eyes (Smooth anti-aliased pupils)",
      chkRemoveBg: "Remove Outer Backdrop (Charm cutout)",
      chkOutline: "Add 1-Bead Charcoal Outline",
      btnConvert: "Generate Bead Pattern",
      btnImportPindou: "Open .pindou.json",
      btnNewBlank: "Blank Pegboard",
      tabGrid: "Code Grid",
      tabBaked: "Melted View",
      toolBrush: "Brush",
      toolEraser: "Eraser",
      toolPicker: "Picker",
      toolFill: "Fill",
      btnUndo: "Undo",
      btnRedo: "Redo",
      chkShowCodes: "Codes",
      chkShowGrid: "Gridlines",
      btnFitView: "Fit",
      statusCoordsDefault: "Coords: hover grid to inspect 9-brand SKUs",
      statusZoomTip: "Tip: Scroll zoom · Space+Drag pan · Click BOM row to isolate",
      rightTitle: "Bead BOM & Cross-Ref",
      kpiGridLabel: "Peg Grid",
      kpiBeadsLabel: "Beads / +10%",
      kpiSizeLabel: "Finished Size",
      btnOpenPalette: "Palette (221)",
      btnClearHighlight: "Clear Focus",
      btnCopyBom: "Copy Multi-Brand BOM",
      palModalTitle: "Universal 221-Shade Chart · 9 Global Brands",
      palModalSub: "Search Perler, Hama, Artkal-C/S, MARD, COCO or English/Chinese color names",
      palSearchPlaceholder: "Search SKU or color (e.g. 19001, H01, C01, White, Peach)…",
      bakingRenderMsg: "Rendering melted ironed preview…",
      loadingGallery: "Loading sample bead patterns…",
      langToggleText: "中文",
      langToggleTitle: "切换为简体中文界面",
    },
  };

  function getLang() {
    const q = new URLSearchParams(window.location.search).get("lang");
    if (q === "en" || q === "zh") return q;
    const saved = window.localStorage.getItem("pindou_lang");
    if (saved === "en" || saved === "zh") return saved;
    return "zh";
  }

  function t(lang, key) {
    const pack = DICT[lang] || DICT.zh;
    return pack[key] ?? DICT.zh[key] ?? key;
  }

  function applyStaticDom(lang) {
    const isEn = lang === "en";
    document.documentElement.lang = isEn ? "en" : "zh-CN";
    document.title = t(lang, "pageTitle");
    for (const el of document.querySelectorAll("[data-i18n]")) {
      const k = el.getAttribute("data-i18n");
      if (k) el.textContent = t(lang, k);
    }
    for (const el of document.querySelectorAll("[data-i18n-placeholder]")) {
      const k = el.getAttribute("data-i18n-placeholder");
      if (k) el.setAttribute("placeholder", t(lang, k));
    }
    for (const el of document.querySelectorAll("[data-i18n-title]")) {
      const k = el.getAttribute("data-i18n-title");
      if (k) el.setAttribute("title", t(lang, k));
    }
    const langBtn = document.getElementById("btnToggleLang");
    if (langBtn) {
      langBtn.textContent = t(lang, "langToggleText");
      langBtn.title = t(lang, "langToggleTitle");
    }
  }

  window.PindouI18n = { DICT, getLang, t, applyStaticDom };
})();
