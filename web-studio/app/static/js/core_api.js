/* 豆绘工坊 · 核心状态、本地持久化与防断连 API 客户端 */
(() => {
  "use strict";

  const PREFS_KEY = "pindou_studio_prefs_v1";
  const OVERSEAS_BRANDS = new Set(["PERLER", "HAMA", "ARTKAL_C", "ARTKAL_S"]);
  const BRAND_LABELS = {
    MARD: { zh: "MARD", en: "MARD" },
    COCO: { zh: "COCO", en: "COCO" },
    "漫漫": { zh: "漫漫", en: "Manman" },
    "盼盼": { zh: "盼盼", en: "Panpan" },
    "咪小窝": { zh: "咪小窝", en: "Mixiaowo" },
    PERLER: { zh: "Perler", en: "Perler" },
    HAMA: { zh: "Hama", en: "Hama" },
    ARTKAL_C: { zh: "Artkal-C", en: "Artkal-C" },
    ARTKAL_S: { zh: "Artkal-S", en: "Artkal-S" },
  };

  function loadSavedPrefs() {
    try {
      const raw = window.localStorage.getItem(PREFS_KEY);
      if (raw) return JSON.parse(raw);
    } catch (_) {}
    return {};
  }

  function createInitialState(saved) {
    const queryLang = new URLSearchParams(window.location.search).get("lang");
    const initLang = queryLang === "en" || queryLang === "zh"
      ? queryLang
      : (saved.lang || (window.PindouI18n ? window.PindouI18n.getLang() : "zh"));

    return {
      onboarded: Boolean(saved.onboarded),
      lang: initLang,
      brand: saved.brand || "MARD",
      beadMm: Number(saved.beadMm) || 2.6,
      paperFormat: saved.paperFormat || "A4",
      workflow: saved.workflow === "ai" ? "ai" : "offline",
      showAllBrandsTooltip: Boolean(saved.showAllBrandsTooltip),
      faceBox: null,    // [x0,y0,x1,y1] 归一化人脸框，null=未框选
      editBox: null,    // [x0,y0,x1,y1] 保留整图时的局部 AI 锁定框
      focusFace: false, // 是否启用聚焦脸部裁切

      palette: [],
      paletteByCode: new Map(),
      gallery: [],

      projectName: "豆绘工坊",
      projectId: "",
      grid: [],
      width: 0,
      height: 0,

      viewMode: "grid",
      bakedCacheKey: "",
      bakedImg: null,
      bakedFetchingKey: "",
      tool: "brush",
      brushCode: "H1",
      highlightCode: null,
      showCodes: true,
      showGrid: true,

      undoStack: [],
      redoStack: [],

      zoom: 1.0,
      panX: 0,
      panY: 0,
      cellBasePx: 22,

      isPainting: false,
      strokeChanged: false,
      isPanning: false,
      spaceHeld: false,
      panStartX: 0,
      panStartY: 0,
      panOriginX: 0,
      panOriginY: 0,
      hoverCell: null,

      selectedFile: null,
      sourceImageSize: null,
      selectedSizeTier: 52,
      hasConvertedCurrentPhoto: false,
      userAdjustedGrid: false,
      convertMode: "pixel_art_cel",
      detectedPixelGrid: null,
      paletteSeriesFilter: "ALL",

      onbPreset: "cn_mard",
      onbBrand: "MARD",
    };
  }

  function savePrefs(state, els) {
    try {
      window.localStorage.setItem("pindou_lang", state.lang);
      window.localStorage.setItem(
        PREFS_KEY,
        JSON.stringify({
          onboarded: state.onboarded,
          lang: state.lang,
          brand: state.brand,
          beadMm: state.beadMm,
          paperFormat: state.paperFormat,
          workflow: state.workflow,
          showAllBrandsTooltip: state.showAllBrandsTooltip,
          maxColors: Number(els.inputMaxColors?.value || 32),
        })
      );
    } catch (_) {}
  }

  function translateCode(state, mardCode, brand = state.brand) {
    const entry = state.paletteByCode.get(mardCode);
    if (!entry) return mardCode || "";
    return (entry.brands && entry.brands[brand]) || mardCode;
  }

  function colorLabel(state, entry) {
    if (!entry) return "";
    return state.lang === "en" ? (entry.name_en || entry.name_zh || entry.code) : (entry.name_zh || entry.name_en || entry.code);
  }

  function brandDisplay(state, brand = state.brand) {
    const pack = BRAND_LABELS[brand];
    if (!pack) return brand;
    return state.lang === "en" ? pack.en : pack.zh;
  }

  function cloneGrid(grid) {
    return grid.map((row) => row.slice());
  }

  function createToastFn(els) {
    let timer = null;
    return function showToast(msg) {
      if (!els.toastEl) return;
      els.toastEl.textContent = msg;
      els.toastEl.classList.remove("hidden");
      clearTimeout(timer);
      timer = setTimeout(() => els.toastEl.classList.add("hidden"), 2400);
    };
  }

  async function fetchWithRetry(state, url, makeInit, retries = 1) {
    for (let attempt = 0; attempt <= retries; attempt++) {
      try {
        const opts = typeof makeInit === "function" ? makeInit() : makeInit;
        return await fetch(url, opts);
      } catch (err) {
        const isNetErr = err instanceof TypeError || /failed to fetch|network/i.test(String(err?.message || ""));
        if (isNetErr && attempt < retries) {
          await new Promise((r) => setTimeout(r, 150));
          continue;
        }
        if (isNetErr) {
          throw new Error(
            state.lang === "en"
              ? "Local Studio connection dropped — please retry or refresh the page"
              : "与本地工坊服务连接中断，请重试或刷新页面"
          );
        }
        throw err;
      }
    }
  }

  async function toImmutableMemoryFile(file, fallbackType = "image/png") {
    try {
      const buf = await file.arrayBuffer();
      return new File([buf], file.name || "image.png", { type: file.type || fallbackType });
    } catch (_) {
      return file;
    }
  }

  function computeAspectGrid(srcW, srcH, longestEdge, minSide = 12, maxSide = 128) {
    const edge = Math.max(minSide, Math.min(maxSide, Math.round(Number(longestEdge) || 52)));
    const w = Number(srcW) || 0;
    const h = Number(srcH) || 0;
    if (w <= 0 || h <= 0) return { w: edge, h: edge };
    if (w >= h) {
      return {
        w: edge,
        h: Math.max(minSide, Math.min(maxSide, Math.round((edge * h) / w))),
      };
    }
    return {
      w: Math.max(minSide, Math.min(maxSide, Math.round((edge * w) / h))),
      h: edge,
    };
  }

  async function fetchStagedImageBlob(urlOrId) {
    const raw = String(urlOrId || "").trim();
    if (!raw) throw new Error("Missing staged image url or id");
    const url = raw.startsWith("/") ? raw : `/api/staged-uploads/${encodeURIComponent(raw)}`;
    if (!url.startsWith("/") || url.startsWith("//")) throw new Error("Only same-origin URLs supported");
    const resp = await fetch(url, { cache: "no-store" });
    if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
    return resp.blob();
  }

  window.PindouCore = {
    OVERSEAS_BRANDS,
    BRAND_LABELS,
    loadSavedPrefs,
    createInitialState,
    savePrefs,
    translateCode,
    colorLabel,
    brandDisplay,
    cloneGrid,
    computeAspectGrid,
    createToastFn,
    fetchWithRetry,
    fetchStagedImageBlob,
    toImmutableMemoryFile,
  };
})();
