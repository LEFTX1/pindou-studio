/* 豆绘工坊 / Bead Craft Studio · Concise Human-Friendly ZH / EN Dictionary */
(() => {
  "use strict";

  const DICT = {
    zh: {
      pageTitle: "豆绘工坊 · 简单好用的拼豆图纸工坊",
      appTitle: "豆绘工坊",
      loadingGallery: "正在加载示例作品…",
      btnExport: "导出 ▾",
      btnSettings: "设置",
      langToggleText: "EN",
      langToggleTitle: "Switch to English",

      expSheetTitle: "施工图 PNG",
      expSheetDesc: "带清晰色号网格，适合手机/平板照着拼",
      expBakedTitle: "熨烫效果图 JPG",
      expBakedDesc: "仿真热熨融合后的成品效果预览",
      expPdfTitle: "1:1 打印垫板 PDF",
      expPdfDesc: "按真实豆径原寸分页，直接打印垫着拼",
      expCsvTitle: "用豆采购清单 CSV",
      expCsvDesc: "各色颗粒数 +10% 备豆与品牌对照表",
      expJsonTitle: "保存工程文件 (.pindou.json)",
      expJsonDesc: "保留底层色号，下次可继续修改",

      leftTitle: "制作我的图纸",
      step1Label: "1. 选一张图",
      uploadPrompt: "点击、拖入或 Ctrl+V 粘贴图片",
      uploadSub: "专精 AI 像素画（豆包/即梦/Gemini/GPT）、像素图与照片",
      btnChangePhoto: "换一张图",
      btnAlignPixel: "1:1 原格入图",
      btnFocusFace: "框选脸部",
      focusFaceHint: "拖动框出人脸（占画面 30%~80%、整头+下巴都框进去效果最好）",
      cropApply: "使用此框",
      cropCancel: "取消",
      cropGuide: "框选建议：让脸占画面约 1/2~3/4，竖版，含完整头部与下巴",

      step2Label: "2. 选成品大小",
      sizeSmallTitle: "小挂件",
      sizeSmallSub: "29×29 格",
      sizeMidTitle: "标准板",
      sizeMidSub: "52×52 · 推荐",
      sizeLargeTitle: "大摆件",
      sizeLargeSub: "72×72 格",
      btnCustomSize: "自定义 ▾",
      chkLockAspect: "按原图长宽比自动计算格数",
      lblWidthCols: "宽",
      lblHeightRows: "高",
      lblGridStepper: "按比例调格",
      chkAutoReroll: "调格自动重算",
      btnRerollNow: "重算一版",

      step3Label: "3. 选图片类型",
      styleCelTitle: "动漫 / 卡通",
      styleCelSub: "色块干净 · 线条利落",
      stylePhotoTitle: "真人 / 宠物实拍",
      stylePhotoSub: "还原肤色 · 眉眼精细",
      styleCutoutTitle: "去底做挂件",
      styleCutoutSub: "自动去背景 · 加描边",

      aiStep3Label: "3. AI 提示词与入格",
      aiStyleChibi: "Q版萌化",
      aiStyleFaithful: "高保真拼豆",
      aiStyleSticker: "白底贴纸",
      aiNotesPlaceholder: "想保留的关键细节（可选，如：眼镜、文字字样、配饰颜色）",
      setLblPromptLang: "提示词语言",
      optPromptAuto: "跟随界面",
      optPromptZh: "中文",
      optPromptEn: "EN",
      aiExternalWorkflowHint: "先复制提示词发给 Gemini / ChatGPT / 豆包生图，再 Ctrl+V 粘贴或点下方导回入格",
      btnCopyPrompt: "复制提示词",
      btnImportAi: "导入 AI 图并入格",
      btnOpenAiPromptConfig: "高阶选项",
      chkStage2Native: "锁定原图格数",
      btnRealignStage2: "重新对齐",

      btnConvert: "生成拼豆图纸",
      btnImportPindou: "打开工程文件",
      btnNewBlank: "空白画板",
      leftFooterTip: "豆子品牌、用色上限与微调参数可在右上角「设置」随时修改",

      tabGrid: "图纸网格",
      tabBaked: "熨烫预览",
      toolBrush: "画笔",
      toolEraser: "橡皮",
      toolPicker: "吸管",
      toolFill: "填充",
      btnUndo: "撤销",
      btnRedo: "重做",
      chkShowCodes: "色号",
      chkShowGrid: "网格",
      btnFitView: "居中",
      statusCoordsDefault: "移入格子查看色号，支持滚轮缩放 / 空格拖拽",

      rightTitle: "用豆清单",
      btnOpenPalette: "换色",
      btnClearHighlight: "显示全部",
      btnCopyBom: "复制采购清单",

      palModalTitle: "选择豆子颜色（221 标准色）",
      palModalSub: "支持搜色号（如 H1 / 19001）或中英文色名",
      palSearchPlaceholder: "搜索色号或颜色名（如 White / 纯白 / 19001）…",

      onbTitle: "10 秒定好你的常用规格",
      onbSub: "以后打开直接按你的习惯显示，随时可在右上角「设置」修改。",
      onbQ1: "选择你常用的地区与拼豆品牌",
      onbCnTitle: "国内常规 2.6mm（推荐）",
      onbCnDesc: "MARD 基准 · A4 打印 · 厘米尺寸",
      onbOverseasTitle: "海外主流 5mm（Perler / Hama）",
      onbOverseasDesc: "English UI · Perler / Hama / Artkal · 英寸",
      onbOtherCnTitle: "其他国内品牌",
      onbOtherCnDesc: "COCO / 漫漫 / 盼盼 / 咪小窝",
      onbSkip: "用默认推荐直接开始",
      onbStart: "进入我的工作台 →",

      setTitle: "工作台设置",
      setSub: "修改后自动记住，下次打开直接生效",
      setTabHabit: "品牌与打印",
      setTabTuning: "出图效果",
      setTabAi: "Prompt 定制",
      setLblLang: "界面语言",
      setLblBrand: "常用拼豆品牌",
      setLblBeadMm: "豆子直径规格",
      optMm26: "2.6mm (52板)",
      optMm50: "5.0mm (29板)",
      setLblPaper: "1:1 打印纸张",
      setLblTooltip9: "画布悬停浮窗显示全部 9 个品牌对照",
      setBtnRerunOnb: "重新运行新手选择向导",
      setLblWorkflow: "默认出图方式",
      optWfOffline: "照片直接转图",
      optWfAi: "AI 提示词 + 入格",
      setLblMaxColors: "最大用色数量",
      setChkOutline: "外圈加 1 格深色描边（适合做挂件）",
      setLblStyleOpt: "画风",
      optStyleChibi: "Q版萌化",
      optStyleFaithful: "高保真拼豆画（通用推荐）",
      optStyleRetro: "复古 8-bit",
      optStyleCel: "赛璐珞",
      optStyleSticker: "白底贴纸",
      setLblChibi: "Q版萌化程度",
      setLblEye: "眼部神态",
      optEyeSparkling: "水灵高光眼",
      optEyeNatural: "原图自然神态（无脸跳过）",
      optEyeBeadDot: "豆豆黑圆瞳",
      setLblContour: "轮廓风格",
      optContourSoft: "深色柔边",
      optContourBlack: "1 格黑轮廓",
      optContourNone: "无轮廓",
      setLblBg: "背景策略",
      optBgKeep: "保留简化背景",
      optBgWhite: "纯白底抠图",
      optBgPastel: "奶油色背景",
      setChkStage2Noise: "过滤 AI 边缘杂点（颜色更纯净）",
      setLblPrompt: "完整提示词预览（高级玩家可改）",
      btnDoneSettings: "完成",
    },
    en: {
      pageTitle: "Bead Craft Studio · Simple Fuse-Bead Pattern Maker",
      appTitle: "Bead Craft Studio",
      loadingGallery: "Loading sample patterns…",
      btnExport: "Export ▾",
      btnSettings: "Settings",
      langToggleText: "中文",
      langToggleTitle: "切换为简体中文",

      expSheetTitle: "Pattern Sheet PNG",
      expSheetDesc: "Crisp coded grid ready for tablet or phone",
      expBakedTitle: "Melted Preview JPG",
      expBakedDesc: "Realistic ironed fuse-bead preview",
      expPdfTitle: "1:1 Print Mat PDF",
      expPdfDesc: "True physical size pages for A4 or US Letter",
      expCsvTitle: "Shopping List CSV",
      expCsvDesc: "Bead counts +10% spares across 9 brands",
      expJsonTitle: "Project File (.pindou.json)",
      expJsonDesc: "Editable project with original color IDs",

      leftTitle: "Create Pattern",
      step1Label: "1. Pick an image",
      uploadPrompt: "Click, drop, or Ctrl+V paste",
      uploadSub: "Built for AI pixel art, pixel sprites, or photos",
      btnChangePhoto: "Change",
      btnAlignPixel: "Snap 1:1",
      btnFocusFace: "Crop to face",
      focusFaceHint: "Drag to frame the face (30%~80% of the frame, full head + chin = best results)",
      cropApply: "Use this box",
      cropCancel: "Cancel",
      cropGuide: "Tip: keep the face ~1/2~3/4 of the frame, portrait, with the full head and chin",

      step2Label: "2. Finished size",
      sizeSmallTitle: "Charm",
      sizeSmallSub: "29×29 pegs",
      sizeMidTitle: "Standard",
      sizeMidSub: "52×52 · Best",
      sizeLargeTitle: "Large",
      sizeLargeSub: "72×72 pegs",
      btnCustomSize: "Custom ▾",
      chkLockAspect: "Auto-match source aspect ratio",
      lblWidthCols: "W",
      lblHeightRows: "H",
      lblGridStepper: "Proportional Grid",
      chkAutoReroll: "Auto re-roll",
      btnRerollNow: "Re-roll",

      step3Label: "3. Picture Type",
      styleCelTitle: "Anime / Cartoon",
      styleCelSub: "Clean colors & lines",
      stylePhotoTitle: "Photo / Pet",
      stylePhotoSub: "True skin, fur & whites",
      styleCutoutTitle: "Keychain Cutout",
      styleCutoutSub: "Remove bg + border",

      aiStep3Label: "3. AI Prompt & Snap",
      aiStyleChibi: "Chibi Cute",
      aiStyleFaithful: "Faithful Bead",
      aiStyleSticker: "Sticker",
      aiNotesPlaceholder: "Details to keep (e.g. glasses, text, emblem)",
      setLblPromptLang: "Prompt Lang",
      optPromptAuto: "Auto",
      optPromptZh: "中文",
      optPromptEn: "EN",
      aiExternalWorkflowHint: "Copy prompt to Gemini / ChatGPT / Doubao, then Ctrl+V paste or import below to snap the grid",
      btnCopyPrompt: "Copy Prompt",
      btnImportAi: "Import AI Art & Snap Grid",
      btnOpenAiPromptConfig: "Tuning",
      chkStage2Native: "Lock AI native grid",
      btnRealignStage2: "Re-align",

      btnConvert: "Generate Bead Pattern",
      btnImportPindou: "Open Project",
      btnNewBlank: "Blank Board",
      leftFooterTip: "Change brand, color limit & tuning anytime in Settings",

      tabGrid: "Pattern",
      tabBaked: "Melted",
      toolBrush: "Brush",
      toolEraser: "Eraser",
      toolPicker: "Picker",
      toolFill: "Fill",
      btnUndo: "Undo",
      btnRedo: "Redo",
      chkShowCodes: "Codes",
      chkShowGrid: "Grid",
      btnFitView: "Fit",
      statusCoordsDefault: "Hover grid for SKU · Scroll zoom · Space+Drag pan",

      rightTitle: "Bead List",
      btnOpenPalette: "Colors",
      btnClearHighlight: "Show All",
      btnCopyBom: "Copy Bead List",

      palModalTitle: "Pick Bead Shade (221 Shades)",
      palModalSub: "Search Perler, Hama, Artkal, MARD, or color names",
      palSearchPlaceholder: "Search code or name (e.g. 19001, White, H01)…",

      onbTitle: "Set your usual setup in 10s",
      onbSub: "Saved locally so every future visit stays clean. Change anytime in Settings.",
      onbQ1: "Which region & bead brand do you use?",
      onbCnTitle: "Domestic 2.6mm (MARD)",
      onbCnDesc: "Chinese UI · MARD · A4 · cm",
      onbOverseasTitle: "Perler / Hama / Artkal",
      onbOverseasDesc: "English UI · 5mm/2.6mm · Letter/A4 · inches",
      onbOtherCnTitle: "Other CN Brands",
      onbOtherCnDesc: "COCO / Manman / Panpan / Mixiaowo",
      onbSkip: "Start with defaults",
      onbStart: "Open Studio →",

      setTitle: "Studio Settings",
      setSub: "Saved automatically to this browser",
      setTabHabit: "Brand & Print",
      setTabTuning: "Pattern Tuning",
      setTabAi: "Prompt Tuning",
      setLblLang: "Language",
      setLblBrand: "Primary Bead Brand",
      setLblBeadMm: "Bead Diameter",
      optMm26: "2.6mm (52×52)",
      optMm50: "5.0mm (29×29)",
      setLblPaper: "1:1 Print Paper",
      setLblTooltip9: "Show all 9 brands in canvas hover tooltip",
      setBtnRerunOnb: "Re-run Welcome Setup Wizard",
      setLblWorkflow: "Default Creation Mode",
      optWfOffline: "Direct Photo",
      optWfAi: "AI Prompt + Snap",
      setLblMaxColors: "Max Palette Colors",
      setChkOutline: "Add 1-bead dark edge (great for keychains)",
      setLblStyleOpt: "Art Style",
      optStyleChibi: "Chibi Cute",
      optStyleFaithful: "Faithful Bead (Default)",
      optStyleRetro: "Retro 8-bit",
      optStyleCel: "Soft Cel",
      optStyleSticker: "Sticker Badge",
      setLblChibi: "Chibi Cuteness",
      setLblEye: "Eye Style",
      optEyeSparkling: "Sparkling Eyes",
      optEyeNatural: "Natural / Skip Objects",
      optEyeBeadDot: "Bead Dot Pupils",
      setLblContour: "Contour Style",
      optContourSoft: "Tinted Edge",
      optContourBlack: "1-Bead Black",
      optContourNone: "Lineless",
      setLblBg: "Backdrop",
      optBgKeep: "Simplified Scene",
      optBgWhite: "Pure White Cutout",
      optBgPastel: "Cream Backdrop",
      setChkStage2Noise: "Filter AI edge speckles (cleaner fills)",
      setLblPrompt: "Full Prompt Preview (Advanced)",
      btnDoneSettings: "Done",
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
