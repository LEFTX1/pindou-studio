/* 豆绘工坊 · 极简向导 + 设置锁定工作台 */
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

  const saved = loadSavedPrefs();
  const queryLang = new URLSearchParams(window.location.search).get("lang");
  const initLang = queryLang === "en" || queryLang === "zh" ? queryLang : (saved.lang || (window.PindouI18n ? window.PindouI18n.getLang() : "zh"));

  const state = {
    onboarded: Boolean(saved.onboarded),
    lang: initLang,
    brand: saved.brand || "MARD",
    beadMm: Number(saved.beadMm) || 2.6,
    paperFormat: saved.paperFormat || "A4",
    workflow: saved.workflow === "ai" ? "ai" : "offline",
    showAllBrandsTooltip: Boolean(saved.showAllBrandsTooltip),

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
    convertMode: "pixel_art_cel",
    detectedPixelGrid: null,
    paletteSeriesFilter: "ALL",

    // onboarding draft
    onbPreset: "cn_mard",
    onbBrand: "MARD",
  };

  const $ = (id) => document.getElementById(id);
  const els = {
    projectNameDisplay: $("projectNameDisplay"),
    gallerySelect: $("gallerySelect"),
    btnQuickSpec: $("btnQuickSpec"),
    btnExportMenu: $("btnExportMenu"),
    exportDropdown: $("exportDropdown"),
    btnExportSheet: $("btnExportSheet"),
    btnExportBaked: $("btnExportBaked"),
    btnExportPdf: $("btnExportPdf"),
    btnExportCsv: $("btnExportCsv"),
    btnExportPindou: $("btnExportPindou"),
    btnOpenSettings: $("btnOpenSettings"),
    btnToggleLang: $("btnToggleLang"),

    btnChangePhoto: $("btnChangePhoto"),
    uploadDropzone: $("uploadDropzone"),
    imageFileInput: $("imageFileInput"),
    uploadPreviewImg: $("uploadPreviewImg"),
    uploadPlaceholder: $("uploadPlaceholder"),
    pixelDetectBanner: $("pixelDetectBanner"),
    pixelDetectText: $("pixelDetectText"),
    btnApplyPixelDetect: $("btnApplyPixelDetect"),

    btnToggleCustomDim: $("btnToggleCustomDim"),
    simpleSizeGroup: $("simpleSizeGroup"),
    customDimDrawer: $("customDimDrawer"),
    boardPresetChips: $("boardPresetChips"),
    inputWidth: $("inputWidth"),
    inputHeight: $("inputHeight"),

    offlineStep3: $("offlineStep3"),
    convertModeGroup: $("convertModeGroup"),
    btnConvert: $("btnConvert"),
    aiStep3: $("aiStep3"),
    btnImportPindou: $("btnImportPindou"),
    pindouImportInput: $("pindouImportInput"),
    btnNewBlank: $("btnNewBlank"),

    viewModeTabs: $("viewModeTabs"),
    drawToolGroup: $("drawToolGroup"),
    btnUndo: $("btnUndo"),
    btnRedo: $("btnRedo"),
    chkShowCodes: $("chkShowCodes"),
    chkShowGrid: $("chkShowGrid"),
    btnZoomOut: $("btnZoomOut"),
    zoomPercent: $("zoomPercent"),
    btnZoomIn: $("btnZoomIn"),
    btnFitView: $("btnFitView"),
    canvasTray: $("canvasTray"),
    canvas: $("beadCanvas"),
    hoverTooltip: $("hoverTooltip"),
    statusCoords: $("statusCoords"),
    statusBrush: $("statusBrush"),

    bomBrandBadge: $("bomBrandBadge"),
    bomSummarySize: $("bomSummarySize"),
    bomSummaryBeads: $("bomSummaryBeads"),
    activeBrushSwatch: $("activeBrushSwatch"),
    activeBrushCode: $("activeBrushCode"),
    activeBrushMard: $("activeBrushMard"),
    activeBrushName: $("activeBrushName"),
    btnOpenPalette: $("btnOpenPalette"),
    bomCountTitle: $("bomCountTitle"),
    btnClearHighlight: $("btnClearHighlight"),
    bomList: $("bomList"),
    btnCopyBom: $("btnCopyBom"),

    onboardingModal: $("onboardingModal"),
    onbRegionCards: $("onbRegionCards"),
    onbBrandSubchips: $("onbBrandSubchips"),
    btnOnbSkip: $("btnOnbSkip"),
    btnOnbFinish: $("btnOnbFinish"),

    settingsModal: $("settingsModal"),
    btnCloseSettings: $("btnCloseSettings"),
    btnDoneSettings: $("btnDoneSettings"),
    settingsTabs: $("settingsTabs"),
    settingsLangSwitcher: $("settingsLangSwitcher"),
    brandSwitcher: $("brandSwitcher"),
    beadSpecSwitcher: $("beadSpecSwitcher"),
    paperFormatSwitcher: $("paperFormatSwitcher"),
    chkShowAllBrandsTooltip: $("chkShowAllBrandsTooltip"),
    btnRerunOnboarding: $("btnRerunOnboarding"),
    settingsWorkflowSwitcher: $("settingsWorkflowSwitcher"),
    inputMaxColors: $("inputMaxColors"),
    maxColorsLabel: $("maxColorsLabel"),
    chkSuppressGreen: $("chkSuppressGreen"),
    chkSmoothEyes: $("chkSmoothEyes"),
    chkRemoveBg: $("chkRemoveBg"),
    chkOutline: $("chkOutline"),

    paletteModal: $("paletteModal"),
    btnClosePalette: $("btnClosePalette"),
    paletteSearchInput: $("paletteSearchInput"),
    paletteSeriesTabs: $("paletteSeriesTabs"),
    paletteGrid: $("paletteGrid"),
    toastEl: $("toastEl"),
  };

  const ctx = els.canvas.getContext("2d");
  let toastTimer = null;

  function savePrefs() {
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
          maxColors: Number(els.inputMaxColors?.value || 20),
          suppressGreen: Boolean(els.chkSuppressGreen?.checked ?? true),
          smoothEyes: Boolean(els.chkSmoothEyes?.checked ?? true),
        })
      );
    } catch (_) {}
  }

  function showToast(msg) {
    els.toastEl.textContent = msg;
    els.toastEl.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => els.toastEl.classList.add("hidden"), 2400);
  }

  function translateCode(mardCode, brand = state.brand) {
    const entry = state.paletteByCode.get(mardCode);
    if (!entry) return mardCode || "";
    return (entry.brands && entry.brands[brand]) || mardCode;
  }

  function colorLabel(entry) {
    if (!entry) return "";
    return state.lang === "en" ? (entry.name_en || entry.name_zh || entry.code) : (entry.name_zh || entry.name_en || entry.code);
  }

  function brandDisplay(brand = state.brand) {
    const pack = BRAND_LABELS[brand];
    if (!pack) return brand;
    return state.lang === "en" ? pack.en : pack.zh;
  }

  function cloneGrid(grid) {
    return grid.map((row) => row.slice());
  }

  function pushUndoSnapshot() {
    state.undoStack.push(cloneGrid(state.grid));
    if (state.undoStack.length > 60) state.undoStack.shift();
    state.redoStack = [];
    syncUndoButtons();
  }

  function syncUndoButtons() {
    els.btnUndo.disabled = state.undoStack.length === 0;
    els.btnRedo.disabled = state.redoStack.length === 0;
  }

  function doUndo() {
    if (!state.undoStack.length) return;
    state.redoStack.push(cloneGrid(state.grid));
    state.grid = state.undoStack.pop();
    syncUndoButtons();
    refreshUI();
  }

  function doRedo() {
    if (!state.redoStack.length) return;
    state.undoStack.push(cloneGrid(state.grid));
    state.grid = state.redoStack.pop();
    syncUndoButtons();
    refreshUI();
  }

  function syncWorkflowVisibility() {
    const isAi = state.workflow === "ai";
    if (els.offlineStep3) els.offlineStep3.classList.toggle("hidden", isAi);
    if (els.aiStep3) els.aiStep3.classList.toggle("hidden", !isAi);
    if (els.settingsWorkflowSwitcher) {
      for (const b of els.settingsWorkflowSwitcher.querySelectorAll(".seg-btn[data-swf]")) {
        b.classList.toggle("active", b.dataset.swf === state.workflow);
      }
    }
  }

  function syncSettingsWidgets() {
    if (els.btnQuickSpec) {
      els.btnQuickSpec.textContent = `${brandDisplay(state.brand)} · ${state.beadMm}mm · ${state.paperFormat}`;
    }
    if (els.settingsLangSwitcher) {
      for (const b of els.settingsLangSwitcher.querySelectorAll(".seg-btn[data-slang]")) {
        b.classList.toggle("active", b.dataset.slang === state.lang);
      }
    }
    if (els.brandSwitcher) {
      for (const b of els.brandSwitcher.querySelectorAll(".seg-btn[data-brand]")) {
        b.textContent = brandDisplay(b.dataset.brand);
        b.classList.toggle("active", b.dataset.brand === state.brand);
      }
    }
    if (els.beadSpecSwitcher) {
      for (const b of els.beadSpecSwitcher.querySelectorAll(".seg-btn[data-mm]")) {
        b.classList.toggle("active", Math.abs(parseFloat(b.dataset.mm) - state.beadMm) < 0.2);
      }
    }
    if (els.paperFormatSwitcher) {
      for (const b of els.paperFormatSwitcher.querySelectorAll(".seg-btn[data-paper]")) {
        b.classList.toggle("active", b.dataset.paper === state.paperFormat);
      }
    }
    if (els.chkShowAllBrandsTooltip) {
      els.chkShowAllBrandsTooltip.checked = state.showAllBrandsTooltip;
    }
    syncWorkflowVisibility();
  }

  function computeLocalBom() {
    const counts = new Map();
    for (let r = 0; r < state.height; r++) {
      const row = state.grid[r];
      for (let c = 0; c < state.width; c++) {
        const code = row[c];
        if (code) counts.set(code, (counts.get(code) || 0) + 1);
      }
    }
    const isOverseas = OVERSEAS_BRANDS.has(state.brand);
    const grouped = new Map();
    for (const [mardCode, count] of counts.entries()) {
      const entry = state.paletteByCode.get(mardCode);
      if (!entry) continue;
      const disp = translateCode(mardCode, state.brand);
      const key = isOverseas ? disp : mardCode;
      const existing = grouped.get(key);
      if (!existing) {
        grouped.set(key, {
          mardCode,
          mardCodes: [mardCode],
          displayCode: disp,
          hex: entry.hex,
          rgb: entry.rgb,
          nameZh: entry.name_zh,
          nameEn: entry.name_en || entry.name_zh,
          series: entry.series,
          count,
          brands: entry.brands,
        });
      } else {
        existing.count += count;
        if (!existing.mardCodes.includes(mardCode)) existing.mardCodes.push(mardCode);
      }
    }

    const items = [];
    let totalBeads = 0;
    let totalSpare = 0;
    for (const bucket of grouped.values()) {
      const spare = bucket.count + Math.max(2, Math.ceil(bucket.count * 0.1));
      totalBeads += bucket.count;
      totalSpare += spare;
      items.push({ ...bucket, spareCount: spare });
    }
    items.sort((a, b) => b.count - a.count);

    const wCm = ((state.width * state.beadMm) / 10).toFixed(1);
    const hCm = ((state.height * state.beadMm) / 10).toFixed(1);
    const wIn = ((state.width * state.beadMm) / 25.4).toFixed(2);
    const hIn = ((state.height * state.beadMm) / 25.4).toFixed(2);
    const board = state.beadMm > 4.0 ? 29 : 52;
    const bx = Math.ceil(state.width / board);
    const by = Math.ceil(state.height / board);

    return { items, totalBeads, totalSpare, colorCount: items.length, wCm, hCm, wIn, hIn, board, bx, by };
  }

  function refreshBrushCard() {
    const entry = state.paletteByCode.get(state.brushCode);
    if (!entry) return;
    const disp = translateCode(entry.code, state.brand);
    const name = colorLabel(entry);
    const bLbl = brandDisplay(state.brand);
    els.activeBrushSwatch.style.backgroundColor = entry.hex;
    els.activeBrushCode.textContent = disp;
    els.activeBrushMard.textContent = state.brand !== "MARD" ? `(MARD ${entry.code})` : "";
    els.activeBrushName.textContent = name;
    els.statusBrush.textContent = `${bLbl} ${disp} · ${name}`;
  }

  function refreshBomPanel() {
    const bom = computeLocalBom();
    const isEn = state.lang === "en";
    els.bomBrandBadge.textContent = brandDisplay(state.brand);
    const boardTxt = isEn
      ? `${bom.bx * bom.by} ${bom.bx * bom.by === 1 ? "board" : "boards"}`
      : `${bom.bx * bom.by} 块板`;
    els.bomSummarySize.textContent = (isEn || OVERSEAS_BRANDS.has(state.brand))
      ? `${state.width}×${state.height} · ${bom.wIn}×${bom.hIn} in (${bom.wCm}×${bom.hCm}cm)`
      : `${state.width}×${state.height} 格 · ${bom.wCm}×${bom.hCm} cm · ${boardTxt}`;
    els.bomSummaryBeads.textContent = isEn
      ? `${bom.totalBeads} beads (+10%: ${bom.totalSpare}) · ${bom.colorCount} colors`
      : `共 ${bom.totalBeads} 颗 (含备豆 ${bom.totalSpare}) · ${bom.colorCount} 色`;
    els.bomCountTitle.textContent = isEn ? `${bom.colorCount} Colors` : `共 ${bom.colorCount} 色`;
    els.btnClearHighlight.classList.toggle("hidden", !state.highlightCode);

    els.bomList.innerHTML = "";
    const frag = document.createDocumentFragment();
    for (const item of bom.items) {
      const row = document.createElement("div");
      const hlDisp = state.highlightCode ? translateCode(state.highlightCode, state.brand) : null;
      const isIsolated = state.highlightCode && (
        state.highlightCode === item.mardCode || (OVERSEAS_BRANDS.has(state.brand) && item.displayCode === hlDisp)
      );
      row.className = "bom-row" + (isIsolated ? " isolated" : "");
      const itemName = isEn ? item.nameEn : item.nameZh;
      const cntTxt = isEn ? `${item.count} pcs` : `${item.count} 颗`;
      const spareTxt = isEn ? `+spare ${item.spareCount}` : `备 ${item.spareCount}`;
      const mardRef = (item.mardCodes && item.mardCodes.length > 1) ? item.mardCodes.join("+") : item.mardCode;
      row.innerHTML = `
        <span class="bom-swatch" style="background:${item.hex}"></span>
        <div class="bom-meta">
          <div class="bom-code-line">
            <strong>${item.displayCode}</strong>
            ${state.brand !== "MARD" ? `<span class="bom-mard-ref">MARD ${mardRef}</span>` : ""}
          </div>
          <div class="bom-zh">${itemName}</div>
        </div>
        <div class="bom-counts">
          <strong>${cntTxt}</strong>
          <span>${spareTxt}</span>
        </div>
      `;
      row.addEventListener("click", () => {
        state.brushCode = item.mardCode;
        state.highlightCode = state.highlightCode === item.mardCode ? null : item.mardCode;
        refreshUI();
      });
      frag.appendChild(row);
    }
    els.bomList.appendChild(frag);
  }

  function fitCanvasToTray() {
    if (!state.width || !state.height) return;
    const rect = els.canvasTray.getBoundingClientRect();
    const pad = 56;
    const availW = Math.max(180, rect.width - pad);
    const availH = Math.max(180, rect.height - pad);
    const fitPx = Math.min(availW / state.width, availH / state.height);
    state.zoom = Math.max(0.25, Math.min(4.0, fitPx / state.cellBasePx));
    const gridW = state.width * state.cellBasePx * state.zoom;
    const gridH = state.height * state.cellBasePx * state.zoom;
    state.panX = Math.round((rect.width - gridW) / 2);
    state.panY = Math.round((rect.height - gridH) / 2);
    els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`;
    renderCanvas();
  }

  function renderCanvas() {
    const rect = els.canvasTray.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    const cw = Math.max(1, Math.floor(rect.width));
    const ch = Math.max(1, Math.floor(rect.height));
    if (els.canvas.width !== Math.floor(cw * dpr) || els.canvas.height !== Math.floor(ch * dpr)) {
      els.canvas.width = Math.floor(cw * dpr);
      els.canvas.height = Math.floor(ch * dpr);
    }
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    ctx.clearRect(0, 0, cw, ch);

    if (!state.width || !state.height) return;
    const cellPx = state.cellBasePx * state.zoom;
    const gridW = state.width * cellPx;
    const gridH = state.height * cellPx;
    const x0 = state.panX;
    const y0 = state.panY;

    const isBaked = state.viewMode === "baked";
    const showCodes = state.showCodes && !isBaked && cellPx >= 15;

    if (isBaked) {
      const key = `${state.projectName}:${state.width}x${state.height}:${state.undoStack.length}`;
      if (state.bakedCacheKey === key && state.bakedImg && state.bakedImg.complete) {
        const aspect = state.bakedImg.width / Math.max(1, state.bakedImg.height);
        const targetW = gridW * 1.24;
        const targetH = targetW / aspect;
        ctx.drawImage(state.bakedImg, x0 + (gridW - targetW) / 2, y0 + (gridH - targetH) / 2, targetW, targetH);
      } else {
        if (state.bakedFetchingKey !== key) {
          state.bakedFetchingKey = key;
          fetch("/api/export/baked", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ grid: state.grid, title: state.projectName }),
          })
            .then((r) => (r.ok ? r.blob() : null))
            .then((blob) => {
              if (!blob) return;
              const url = URL.createObjectURL(blob);
              const img = new Image();
              img.onload = () => {
                state.bakedCacheKey = key;
                state.bakedImg = img;
                if (state.viewMode === "baked") renderCanvas();
                setTimeout(() => URL.revokeObjectURL(url), 5000);
              };
              img.src = url;
            })
            .catch(() => {});
        }
        ctx.save();
        ctx.fillStyle = "#E5DDD0";
        ctx.beginPath();
        ctx.roundRect(x0, y0, gridW, gridH, 14);
        ctx.fill();
        ctx.fillStyle = "#6B625B";
        ctx.font = '600 13px "Microsoft YaHei", sans-serif';
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillText(state.lang === "en" ? "Rendering melted preview…" : "正在生成熨烫效果图…", x0 + gridW / 2, y0 + gridH / 2);
        ctx.restore();
      }
      return;
    }

    ctx.save();
    ctx.fillStyle = "#FFFDF9";
    ctx.shadowColor = "rgba(35, 31, 29, 0.14)";
    ctx.shadowBlur = 18;
    ctx.shadowOffsetY = 5;
    ctx.fillRect(x0, y0, gridW, gridH);
    ctx.restore();

    for (let r = 0; r < state.height; r++) {
      const cy = y0 + r * cellPx;
      if (cy + cellPx < 0 || cy > ch) continue;

      for (let c = 0; c < state.width; c++) {
        const cx = x0 + c * cellPx;
        if (cx + cellPx < 0 || cx > cw) continue;

        const code = state.grid[r][c];
        if (!code) {
          ctx.fillStyle = (r + c) % 2 === 0 ? "#FAF7F1" : "#F1EBE0";
          ctx.fillRect(cx, cy, cellPx + 0.3, cellPx + 0.3);
          continue;
        }

        const entry = state.paletteByCode.get(code);
        if (!entry) continue;

        const disp = translateCode(code, state.brand);
        const hlDisp = state.highlightCode ? translateCode(state.highlightCode, state.brand) : null;
        const isMatchedHl = state.highlightCode && (
          state.highlightCode === code || (OVERSEAS_BRANDS.has(state.brand) && disp === hlDisp)
        );
        const alpha = state.highlightCode && !isMatchedHl ? 0.14 : 1.0;

        ctx.globalAlpha = alpha;
        ctx.fillStyle = entry.hex;
        ctx.fillRect(cx, cy, cellPx + 0.35, cellPx + 0.35);

        if (showCodes) {
          const lum = 0.299 * entry.r + 0.587 * entry.g + 0.114 * entry.b;
          ctx.fillStyle = lum > 145 ? "#1F1C1A" : "#FFFFFF";
          const ratio = disp.length >= 5 ? 0.20 : (disp.length === 4 ? 0.25 : 0.35);
          const fSize = Math.max(6, Math.floor(cellPx * ratio));
          ctx.font = `700 ${fSize}px "JetBrains Mono", Consolas, monospace`;
          ctx.textAlign = "center";
          ctx.textBaseline = "middle";
          ctx.fillText(disp, cx + cellPx / 2, cy + cellPx / 2);
        }

        if (isMatchedHl) {
          ctx.strokeStyle = "#C95B3C";
          ctx.lineWidth = Math.max(1.2, cellPx * 0.09);
          ctx.strokeRect(cx + 0.5, cy + 0.5, cellPx - 1, cellPx - 1);
        }
        ctx.globalAlpha = 1.0;
      }
    }

    if (state.showGrid) {
      for (let c = 0; c <= state.width; c++) {
        const x = Math.round(x0 + c * cellPx) + 0.5;
        ctx.beginPath();
        ctx.moveTo(x, y0);
        ctx.lineTo(x, y0 + gridH);
        ctx.strokeStyle = c % 10 === 0 ? "rgba(35, 31, 29, 0.55)" : (c % 5 === 0 ? "rgba(35, 31, 29, 0.28)" : "rgba(35, 31, 29, 0.12)");
        ctx.lineWidth = c % 10 === 0 ? 1.4 : (c % 5 === 0 ? 1.0 : 0.7);
        ctx.stroke();
      }
      for (let r = 0; r <= state.height; r++) {
        const y = Math.round(y0 + r * cellPx) + 0.5;
        ctx.beginPath();
        ctx.moveTo(x0, y);
        ctx.lineTo(x0 + gridW, y);
        ctx.strokeStyle = r % 10 === 0 ? "rgba(35, 31, 29, 0.55)" : (r % 5 === 0 ? "rgba(35, 31, 29, 0.28)" : "rgba(35, 31, 29, 0.12)");
        ctx.lineWidth = r % 10 === 0 ? 1.4 : (r % 5 === 0 ? 1.0 : 0.7);
        ctx.stroke();
      }
    }

    if (!isBaked && cellPx >= 9) {
      ctx.save();
      ctx.font = '600 10px "JetBrains Mono", Consolas, monospace';
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      const step = cellPx >= 15 ? 1 : 5;
      ctx.fillStyle = "#6B625B";
      for (let c = 0; c < state.width; c++) {
        if (step > 1 && (c + 1) % 5 !== 0 && c !== 0) continue;
        ctx.fillText(String(c + 1), x0 + (c + 0.5) * cellPx, y0 - 10);
      }
      ctx.textAlign = "right";
      for (let r = 0; r < state.height; r++) {
        if (step > 1 && (r + 1) % 5 !== 0 && r !== 0) continue;
        ctx.fillText(String(r + 1), x0 - 6, y0 + (r + 0.5) * cellPx);
      }
      ctx.restore();
    }

    if (state.hoverCell && !isBaked) {
      const { r, c } = state.hoverCell;
      ctx.save();
      ctx.strokeStyle = "#C95B3C";
      ctx.lineWidth = 2;
      ctx.strokeRect(x0 + c * cellPx, y0 + r * cellPx, cellPx, cellPx);
      ctx.restore();
    }
  }

  function applyWebLanguage(lang) {
    state.lang = lang === "en" ? "en" : "zh";
    if (window.PindouI18n) window.PindouI18n.applyStaticDom(state.lang);
    const isEn = state.lang === "en";
    if (els.maxColorsLabel && els.inputMaxColors) {
      els.maxColorsLabel.textContent = `${els.inputMaxColors.value} ${isEn ? "colors" : "色"}`;
    }
    if (els.gallerySelect && state.gallery.length) {
      const selVal = els.gallerySelect.value;
      for (const opt of els.gallerySelect.options) {
        const item = state.gallery.find((x) => x.id === opt.value);
        if (item) {
          opt.textContent = isEn
            ? `${item.name} (${item.width}×${item.height} · ${item.bead_count} beads)`
            : `${item.name} (${item.width}×${item.height} · ${item.bead_count}颗)`;
        }
      }
      if (selVal) els.gallerySelect.value = selVal;
    }
    if (window.PindouAiStudio && typeof window.PindouAiStudio.refreshLang === "function") {
      window.PindouAiStudio.refreshLang(state.lang);
    }
    syncSettingsWidgets();
    savePrefs();
    refreshUI();
  }

  function refreshUI() {
    const unit = state.lang === "en" ? "pegs" : "格";
    els.projectNameDisplay.textContent = `${state.projectName} · ${state.width}×${state.height} ${unit}`;
    syncSettingsWidgets();
    refreshBrushCard();
    refreshBomPanel();
    renderCanvas();
  }

  function applyLoadedPattern(data) {
    state.projectName = data.name || "拼豆作品";
    state.width = data.width;
    state.height = data.height;
    state.grid = cloneGrid(data.grid);
    state.undoStack = [];
    state.redoStack = [];
    state.highlightCode = null;
    syncUndoButtons();
    refreshUI();
    fitCanvasToTray();
  }

  function cellAtClientPos(clientX, clientY) {
    const rect = els.canvasTray.getBoundingClientRect();
    const x = clientX - rect.left;
    const y = clientY - rect.top;
    const cellPx = state.cellBasePx * state.zoom;
    const c = Math.floor((x - state.panX) / cellPx);
    const r = Math.floor((y - state.panY) / cellPx);
    if (r < 0 || r >= state.height || c < 0 || c >= state.width) return null;
    return { r, c, x, y, trayW: rect.width, trayH: rect.height };
  }

  function applyToolAtCell(r, c, isFirstClick) {
    if (state.tool === "eyedropper") {
      const code = state.grid[r][c];
      if (code) {
        state.brushCode = code;
        state.tool = "brush";
        syncToolButtons();
        refreshBrushCard();
        showToast(`${brandDisplay(state.brand)} ${translateCode(code)}`);
      }
      return;
    }

    if (state.tool === "fill") {
      if (!isFirstClick) return;
      const target = state.grid[r][c];
      const replacement = state.brushCode;
      if (target === replacement) return;
      pushUndoSnapshot();
      const q = [[r, c]];
      const visited = new Set([`${r},${c}`]);
      while (q.length) {
        const [cr, cc] = q.shift();
        state.grid[cr][cc] = replacement;
        for (const [dr, dc] of [[-1, 0], [1, 0], [0, -1], [0, 1]]) {
          const nr = cr + dr;
          const nc = cc + dc;
          const key = `${nr},${nc}`;
          if (nr >= 0 && nr < state.height && nc >= 0 && nc < state.width && !visited.has(key) && state.grid[nr][nc] === target) {
            visited.add(key);
            q.push([nr, nc]);
          }
        }
      }
      refreshUI();
      return;
    }

    const nextVal = state.tool === "eraser" ? null : state.brushCode;
    if (state.grid[r][c] === nextVal) return;
    if (!state.strokeChanged) {
      pushUndoSnapshot();
      state.strokeChanged = true;
    }
    state.grid[r][c] = nextVal;
    refreshUI();
  }

  function syncToolButtons() {
    for (const btn of els.drawToolGroup.querySelectorAll(".tool-btn[data-tool]")) {
      btn.classList.toggle("active", btn.dataset.tool === state.tool);
    }
  }

  function renderPaletteModal() {
    const query = els.paletteSearchInput.value.trim().toUpperCase();
    const series = state.paletteSeriesFilter;
    els.paletteGrid.innerHTML = "";
    const frag = document.createDocumentFragment();
    for (const entry of state.palette) {
      if (series !== "ALL" && entry.series !== series) continue;
      if (query) {
        const matchFields = [entry.code, entry.name_zh, entry.name_en || "", ...Object.values(entry.brands || {})].join(" ").toUpperCase();
        if (!matchFields.includes(query)) continue;
      }
      const disp = translateCode(entry.code, state.brand);
      const tile = document.createElement("button");
      tile.type = "button";
      tile.className = "pal-tile";
      tile.innerHTML = `
        <span class="pal-tile-swatch" style="background:${entry.hex}"></span>
        <strong>${disp}${state.brand !== "MARD" ? ` · ${entry.code}` : ""}</strong>
        <span>${colorLabel(entry)}</span>
      `;
      tile.addEventListener("click", () => {
        state.brushCode = entry.code;
        state.tool = "brush";
        syncToolButtons();
        refreshBrushCard();
        els.paletteModal.classList.add("hidden");
      });
      frag.appendChild(tile);
    }
    els.paletteGrid.appendChild(frag);
  }

  async function loadGalleryProject(projectId) {
    try {
      const resp = await fetch(`/api/gallery/${encodeURIComponent(projectId)}`);
      if (!resp.ok) throw new Error("作品加载失败");
      const data = await resp.json();
      state.projectId = projectId;
      applyLoadedPattern(data);
    } catch (err) {
      showToast(err.message || "加载失败");
    }
  }

  async function triggerExport(endpoint, filename) {
    if (!state.grid.length) return;
    if (els.exportDropdown) els.exportDropdown.classList.add("hidden");
    try {
      const resp = await fetch(endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          grid: state.grid,
          title: state.projectName,
          name: state.projectName,
          brand: state.brand,
          bead_mm: state.beadMm,
          board_size: state.beadMm > 4.0 ? 29 : 52,
          lang: state.lang,
          paper_format: state.paperFormat,
        }),
      });
      if (!resp.ok) throw new Error(state.lang === "en" ? "Export failed" : "导出失败");
      const blob = await resp.blob();
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
      showToast(state.lang === "en" ? `Exported ${filename}` : `已导出 ${filename}`);
    } catch (err) {
      showToast(err.message || (state.lang === "en" ? "Export failed" : "导出失败"));
    }
  }

  function openSettingsTab(tabName = "habit") {
    if (!els.settingsModal) return;
    els.settingsModal.classList.remove("hidden");
    for (const t of els.settingsTabs.querySelectorAll(".set-tab")) {
      t.classList.toggle("active", t.dataset.stab === tabName);
    }
    for (const p of els.settingsModal.querySelectorAll(".set-pane")) {
      p.classList.toggle("active", p.dataset.pane === tabName);
    }
  }

  function renderOnboardingSubchips() {
    if (!els.onbBrandSubchips) return;
    let list = [];
    if (state.onbPreset === "overseas") {
      list = ["PERLER", "HAMA", "ARTKAL_C", "ARTKAL_S"];
    } else if (state.onbPreset === "cn_other") {
      list = ["COCO", "漫漫", "盼盼", "咪小窝"];
    }
    if (!list.length) {
      els.onbBrandSubchips.classList.add("hidden");
      els.onbBrandSubchips.innerHTML = "";
      return;
    }
    els.onbBrandSubchips.classList.remove("hidden");
    els.onbBrandSubchips.innerHTML = list
      .map((b) => `<button type="button" class="preset-chip ${state.onbBrand === b ? "active" : ""}" data-obrand="${b}">${BRAND_LABELS[b][state.lang] || b}</button>`)
      .join("");
  }

  function applyOnboardingAndClose(useDefaults = false) {
    if (!useDefaults) {
      if (state.onbPreset === "cn_mard") {
        state.brand = "MARD";
        state.beadMm = 2.6;
        state.paperFormat = "A4";
        state.lang = "zh";
      } else if (state.onbPreset === "overseas") {
        state.brand = state.onbBrand || "PERLER";
        state.beadMm = state.brand === "ARTKAL_C" ? 2.6 : 5.0;
        state.paperFormat = state.brand === "PERLER" ? "LETTER" : "A4";
        state.lang = "en";
      } else {
        state.brand = state.onbBrand || "COCO";
        state.beadMm = 2.6;
        state.paperFormat = "A4";
        state.lang = "zh";
      }
      state.workflow = "offline";
    }
    state.onboarded = true;
    els.onboardingModal.classList.add("hidden");
    applyWebLanguage(state.lang);
    savePrefs();
  }

  async function inspectSelectedPixelGrid(file) {
    if (!file) return;
    state.detectedPixelGrid = null;
    els.pixelDetectBanner.classList.add("hidden");
    try {
      const fd = new FormData();
      fd.append("file", file);
      fd.append("target_w", els.inputWidth.value || "52");
      fd.append("target_h", els.inputHeight.value || "52");
      fd.append("max_colors", els.inputMaxColors.value || "20");
      fd.append("remove_bg", els.chkRemoveBg.checked ? "true" : "false");
      const resp = await fetch("/api/detect-pixel-grid", { method: "POST", body: fd });
      if (!resp.ok) return;
      const det = await resp.json();
      if (det.is_pixel_art) {
        state.detectedPixelGrid = det;
        els.pixelDetectText.textContent = state.lang === "en"
          ? `Pixel art detected (${det.gw}×${det.gh})`
          : `识别到像素图 ${det.gw}×${det.gh}`;
        els.pixelDetectBanner.classList.remove("hidden");
      }
    } catch (_) {}
  }

  function handleSelectedImageFile(file) {
    if (!file) return;
    state.selectedFile = file;
    const reader = new FileReader();
    reader.onload = () => {
      els.uploadPreviewImg.src = reader.result;
      els.uploadPreviewImg.classList.remove("hidden");
      els.uploadPlaceholder.classList.add("hidden");
      if (els.btnChangePhoto) els.btnChangePhoto.classList.remove("hidden");
    };
    reader.readAsDataURL(file);
    inspectSelectedPixelGrid(file);
  }

  function bindEvents() {
    // 导出下拉菜单
    if (els.btnExportMenu && els.exportDropdown) {
      els.btnExportMenu.addEventListener("click", (e) => {
        e.stopPropagation();
        els.exportDropdown.classList.toggle("hidden");
      });
      document.addEventListener("click", (e) => {
        if (!e.target.closest(".dropdown-wrap")) {
          els.exportDropdown.classList.add("hidden");
        }
      });
    }

    if (els.btnOpenSettings) els.btnOpenSettings.addEventListener("click", () => openSettingsTab("habit"));
    if (els.btnQuickSpec) els.btnQuickSpec.addEventListener("click", () => openSettingsTab("habit"));
    if (els.btnCloseSettings) els.btnCloseSettings.addEventListener("click", () => els.settingsModal.classList.add("hidden"));
    if (els.btnDoneSettings) els.btnDoneSettings.addEventListener("click", () => els.settingsModal.classList.add("hidden"));
    if (els.settingsModal) {
      els.settingsModal.addEventListener("click", (e) => {
        if (e.target === els.settingsModal) els.settingsModal.classList.add("hidden");
      });
    }
    if (els.settingsTabs) {
      els.settingsTabs.addEventListener("click", (e) => {
        const tab = e.target.closest(".set-tab[data-stab]");
        if (tab) openSettingsTab(tab.dataset.stab);
      });
    }

    // 新手向导交互
    if (els.onbRegionCards) {
      els.onbRegionCards.addEventListener("click", (e) => {
        const card = e.target.closest(".onb-card[data-preset]");
        if (!card) return;
        state.onbPreset = card.dataset.preset;
        state.onbBrand = state.onbPreset === "overseas" ? "PERLER" : (state.onbPreset === "cn_other" ? "COCO" : "MARD");
        for (const c of els.onbRegionCards.querySelectorAll(".onb-card")) c.classList.toggle("active", c === card);
        renderOnboardingSubchips();
      });
    }
    if (els.onbBrandSubchips) {
      els.onbBrandSubchips.addEventListener("click", (e) => {
        const chip = e.target.closest(".preset-chip[data-obrand]");
        if (!chip) return;
        state.onbBrand = chip.dataset.obrand;
        for (const c of els.onbBrandSubchips.querySelectorAll(".preset-chip")) c.classList.toggle("active", c === chip);
      });
    }
    if (els.btnOnbSkip) els.btnOnbSkip.addEventListener("click", () => applyOnboardingAndClose(true));
    if (els.btnOnbFinish) els.btnOnbFinish.addEventListener("click", () => applyOnboardingAndClose(false));
    if (els.btnRerunOnboarding) {
      els.btnRerunOnboarding.addEventListener("click", () => {
        els.settingsModal.classList.add("hidden");
        renderOnboardingSubchips();
        els.onboardingModal.classList.remove("hidden");
      });
    }

    // 设置弹窗内部偏好绑定
    if (els.settingsLangSwitcher) {
      els.settingsLangSwitcher.addEventListener("click", (e) => {
        const b = e.target.closest(".seg-btn[data-slang]");
        if (b) applyWebLanguage(b.dataset.slang);
      });
    }
    if (els.btnToggleLang) {
      els.btnToggleLang.addEventListener("click", () => {
        const next = state.lang === "en" ? "zh" : "en";
        applyWebLanguage(next);
        showToast(next === "en" ? "Switched to English" : "已切换为简体中文");
      });
    }
    if (els.brandSwitcher) {
      els.brandSwitcher.addEventListener("click", (e) => {
        const btn = e.target.closest(".seg-btn[data-brand]");
        if (!btn) return;
        state.brand = btn.dataset.brand;
        savePrefs();
        refreshUI();
        showToast(state.lang === "en" ? `Brand: ${brandDisplay(state.brand)}` : `已切换品牌：${brandDisplay(state.brand)}`);
      });
    }
    if (els.beadSpecSwitcher) {
      els.beadSpecSwitcher.addEventListener("click", (e) => {
        const btn = e.target.closest(".seg-btn[data-mm]");
        if (!btn) return;
        state.beadMm = parseFloat(btn.dataset.mm);
        savePrefs();
        refreshUI();
      });
    }
    if (els.paperFormatSwitcher) {
      els.paperFormatSwitcher.addEventListener("click", (e) => {
        const btn = e.target.closest(".seg-btn[data-paper]");
        if (!btn) return;
        state.paperFormat = btn.dataset.paper;
        savePrefs();
        syncSettingsWidgets();
        showToast(state.lang === "en" ? `Print paper: ${state.paperFormat}` : `打印纸张：${state.paperFormat}`);
      });
    }
    if (els.chkShowAllBrandsTooltip) {
      els.chkShowAllBrandsTooltip.addEventListener("change", () => {
        state.showAllBrandsTooltip = els.chkShowAllBrandsTooltip.checked;
        savePrefs();
      });
    }
    if (els.settingsWorkflowSwitcher) {
      els.settingsWorkflowSwitcher.addEventListener("click", (e) => {
        const b = e.target.closest(".seg-btn[data-swf]");
        if (!b) return;
        state.workflow = b.dataset.swf;
        savePrefs();
        syncWorkflowVisibility();
      });
    }

    // 导出选项
    els.btnExportSheet.addEventListener("click", () =>
      triggerExport("/api/export/sheet", state.lang === "en" ? `${state.projectName}_${state.brand}_sheet.png` : `${state.projectName}_${state.brand}_施工图.png`)
    );
    els.btnExportBaked.addEventListener("click", () =>
      triggerExport("/api/export/baked", `${state.projectName}_${state.beadMm}mm_baked.jpg`)
    );
    els.btnExportCsv.addEventListener("click", () =>
      triggerExport("/api/export/csv", state.lang === "en" ? `${state.projectName}_${state.brand}_BOM.csv` : `${state.projectName}_${state.brand}_清单.csv`)
    );
    els.btnExportPdf.addEventListener("click", () =>
      triggerExport("/api/export/pdf", `${state.projectName}_1to1_${state.paperFormat}_${state.beadMm}mm.pdf`)
    );
    els.btnExportPindou.addEventListener("click", () =>
      triggerExport("/api/export/pindou", `${state.projectName}.pindou.json`)
    );

    els.gallerySelect.addEventListener("change", () => {
      if (els.gallerySelect.value) loadGalleryProject(els.gallerySelect.value);
    });

    // 上传区
    els.uploadDropzone.addEventListener("click", () => els.imageFileInput.click());
    if (els.btnChangePhoto) els.btnChangePhoto.addEventListener("click", () => els.imageFileInput.click());
    els.imageFileInput.addEventListener("change", (e) => handleSelectedImageFile(e.target.files[0]));
    els.uploadDropzone.addEventListener("dragover", (e) => { e.preventDefault(); els.uploadDropzone.classList.add("drag-over"); });
    els.uploadDropzone.addEventListener("dragleave", () => els.uploadDropzone.classList.remove("drag-over"));
    els.uploadDropzone.addEventListener("drop", (e) => {
      e.preventDefault();
      els.uploadDropzone.classList.remove("drag-over");
      if (e.dataTransfer.files[0]) handleSelectedImageFile(e.dataTransfer.files[0]);
    });

    // 极简尺寸卡片 + 自定义折叠抽屉
    if (els.simpleSizeGroup) {
      els.simpleSizeGroup.addEventListener("click", (e) => {
        const card = e.target.closest(".choice-card[data-w]");
        if (!card) return;
        els.inputWidth.value = card.dataset.w;
        els.inputHeight.value = card.dataset.h;
        for (const c of els.simpleSizeGroup.querySelectorAll(".choice-card")) {
          c.classList.toggle("active", c === card);
        }
      });
    }
    if (els.btnToggleCustomDim && els.customDimDrawer) {
      els.btnToggleCustomDim.addEventListener("click", () => {
        els.customDimDrawer.classList.toggle("hidden");
      });
    }

    // 极简出图效果选择
    if (els.convertModeGroup) {
      els.convertModeGroup.addEventListener("click", (e) => {
        const card = e.target.closest(".choice-card[data-mode]");
        if (!card) return;
        state.convertMode = card.dataset.mode;
        for (const c of els.convertModeGroup.querySelectorAll(".choice-card")) {
          c.classList.toggle("active", c === card);
        }
      });
    }

    if (els.btnApplyPixelDetect) {
      els.btnApplyPixelDetect.addEventListener("click", () => {
        if (!state.detectedPixelGrid) return;
        els.inputWidth.value = String(state.detectedPixelGrid.gw);
        els.inputHeight.value = String(state.detectedPixelGrid.gh);
        state.convertMode = "pixel_art_align";
        els.btnConvert.click();
      });
    }

    if (window.PindouAiStudio) {
      window.PindouAiStudio.init({ state, getEls: () => els, applyLoadedPattern, showToast, openSettingsTab });
    }

    els.inputMaxColors.addEventListener("input", () => {
      els.maxColorsLabel.textContent = `${els.inputMaxColors.value} ${state.lang === "en" ? "colors" : "色"}`;
      savePrefs();
    });

    // 生成图纸
    els.btnConvert.addEventListener("click", async () => {
      const isEn = state.lang === "en";
      if (!state.selectedFile) {
        showToast(isEn ? "Please choose an image first" : "请先选一张照片");
        return;
      }
      els.btnConvert.disabled = true;
      els.btnConvert.textContent = isEn ? "Generating…" : "生成中…";
      try {
        const isCutout = state.convertMode === "cutout_outline";
        const fd = new FormData();
        fd.append("file", state.selectedFile);
        fd.append("mode", state.convertMode);
        fd.append("width", els.inputWidth.value);
        fd.append("height", els.inputHeight.value);
        fd.append("max_colors", els.inputMaxColors.value);
        fd.append("suppress_green_cast", els.chkSuppressGreen.checked ? "true" : "false");
        fd.append("smooth_eyes", els.chkSmoothEyes.checked ? "true" : "false");
        fd.append("remove_bg", (isCutout || els.chkRemoveBg.checked) ? "true" : "false");
        fd.append("add_outline", (isCutout || els.chkOutline.checked) ? "true" : "false");
        fd.append("auto_detect_grid", state.convertMode === "pixel_art_align" ? "true" : "false");
        fd.append("brand", state.brand);
        fd.append("bead_mm", String(state.beadMm));
        fd.append("board_size", String(state.beadMm > 4 ? 29 : 52));

        const resp = await fetch("/api/convert", { method: "POST", body: fd });
        if (!resp.ok) {
          const err = await resp.json().catch(() => ({}));
          throw new Error(err.detail || (isEn ? "Conversion failed" : "转换失败"));
        }
        const data = await resp.json();
        if (state.convertMode === "pixel_art_align") {
          els.inputWidth.value = String(data.width);
          els.inputHeight.value = String(data.height);
        }
        applyLoadedPattern(data);
        showToast(isEn ? `Ready: ${data.width}×${data.height} (${data.bom.color_count} colors)` : `已生成 ${data.width}×${data.height} · ${data.bom.color_count} 色`);
      } catch (err) {
        showToast(err.message || (isEn ? "Error converting image" : "生成出错"));
      } finally {
        els.btnConvert.disabled = false;
        els.btnConvert.textContent = isEn ? "Generate Bead Pattern" : "生成拼豆图纸";
      }
    });

    // 导入 / 空白板
    els.btnImportPindou.addEventListener("click", () => els.pindouImportInput.click());
    els.pindouImportInput.addEventListener("change", async (e) => {
      const f = e.target.files[0];
      if (!f) return;
      const fd = new FormData();
      fd.append("file", f);
      try {
        const resp = await fetch("/api/import-pindou", { method: "POST", body: fd });
        if (!resp.ok) throw new Error("工程文件格式无效");
        const data = await resp.json();
        applyLoadedPattern(data);
        showToast(`${data.name}`);
      } catch (err) {
        showToast(err.message);
      }
      e.target.value = "";
    });

    els.btnNewBlank.addEventListener("click", () => {
      const w = Math.max(12, Math.min(128, parseInt(els.inputWidth.value, 10) || 52));
      const h = Math.max(12, Math.min(128, parseInt(els.inputHeight.value, 10) || 52));
      const blank = Array.from({ length: h }, () => Array(w).fill(null));
      applyLoadedPattern({ name: `空白拼板_${w}x${h}`, width: w, height: h, grid: blank });
    });

    // 画布工具栏
    els.viewModeTabs.addEventListener("click", (e) => {
      const tab = e.target.closest(".view-tab[data-view]");
      if (!tab) return;
      state.viewMode = tab.dataset.view;
      for (const t of els.viewModeTabs.querySelectorAll(".view-tab")) t.classList.toggle("active", t === tab);
      renderCanvas();
    });
    els.drawToolGroup.addEventListener("click", (e) => {
      const btn = e.target.closest(".tool-btn[data-tool]");
      if (!btn) return;
      state.tool = btn.dataset.tool;
      syncToolButtons();
    });
    els.btnUndo.addEventListener("click", doUndo);
    els.btnRedo.addEventListener("click", doRedo);
    els.chkShowCodes.addEventListener("change", () => { state.showCodes = els.chkShowCodes.checked; renderCanvas(); });
    els.chkShowGrid.addEventListener("change", () => { state.showGrid = els.chkShowGrid.checked; renderCanvas(); });
    els.btnZoomIn.addEventListener("click", () => { state.zoom = Math.min(4.0, state.zoom * 1.2); els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`; renderCanvas(); });
    els.btnZoomOut.addEventListener("click", () => { state.zoom = Math.max(0.25, state.zoom / 1.2); els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`; renderCanvas(); });
    els.btnFitView.addEventListener("click", fitCanvasToTray);
    els.btnClearHighlight.addEventListener("click", () => { state.highlightCode = null; refreshUI(); });

    els.btnCopyBom.addEventListener("click", async () => {
      const bom = computeLocalBom();
      const isEn = state.lang === "en";
      const header = isEn
        ? `[${state.projectName}] ${state.width}x${state.height} · ${bom.wIn}x${bom.hIn} in · ${bom.totalBeads} beads | ${brandDisplay(state.brand)}`
        : `【${state.projectName}】${state.width}×${state.height}格 · ${bom.wCm}×${bom.hCm}cm · ${bom.totalBeads}颗 | ${brandDisplay(state.brand)}`;
      const lines = [
        header,
        ...bom.items.map((i) => `${i.displayCode} ${isEn ? i.nameEn : i.nameZh} ×${i.count} (+${i.spareCount})`),
      ];
      try {
        await navigator.clipboard.writeText(lines.join("\n"));
        showToast(isEn ? "Bead list copied" : "已复制采购清单");
      } catch {
        showToast(isEn ? "Use Export → CSV instead" : "请使用右上角「导出 → 清单 CSV」");
      }
    });

    // 全色卡弹窗
    els.btnOpenPalette.addEventListener("click", () => {
      els.paletteModal.classList.remove("hidden");
      renderPaletteModal();
      els.paletteSearchInput.focus();
    });
    els.btnClosePalette.addEventListener("click", () => els.paletteModal.classList.add("hidden"));
    els.paletteModal.addEventListener("click", (e) => { if (e.target === els.paletteModal) els.paletteModal.classList.add("hidden"); });
    els.paletteSearchInput.addEventListener("input", renderPaletteModal);
    els.paletteSeriesTabs.addEventListener("click", (e) => {
      const btn = e.target.closest(".series-btn[data-series]");
      if (!btn) return;
      state.paletteSeriesFilter = btn.dataset.series;
      for (const b of els.paletteSeriesTabs.querySelectorAll(".series-btn")) b.classList.toggle("active", b === btn);
      renderPaletteModal();
    });

    // 画布鼠标交互
    els.canvas.addEventListener("mousedown", (e) => {
      if (e.button === 1 || state.spaceHeld) {
        state.isPanning = true;
        state.panStartX = e.clientX;
        state.panStartY = e.clientY;
        state.panOriginX = state.panX;
        state.panOriginY = state.panY;
        return;
      }
      if (e.button !== 0) return;
      const cell = cellAtClientPos(e.clientX, e.clientY);
      if (!cell) return;
      state.isPainting = true;
      state.strokeChanged = false;
      applyToolAtCell(cell.r, cell.c, true);
    });

    window.addEventListener("mousemove", (e) => {
      if (state.isPanning) {
        state.panX = state.panOriginX + (e.clientX - state.panStartX);
        state.panY = state.panOriginY + (e.clientY - state.panStartY);
        renderCanvas();
        return;
      }
      const cell = cellAtClientPos(e.clientX, e.clientY);
      if (state.isPainting && cell) applyToolAtCell(cell.r, cell.c, false);
      state.hoverCell = cell ? { r: cell.r, c: cell.c } : null;
      if (!cell) {
        els.hoverTooltip.classList.add("hidden");
        els.statusCoords.textContent = window.PindouI18n ? window.PindouI18n.t(state.lang, "statusCoordsDefault") : "移入格子查看色号";
        renderCanvas();
        return;
      }
      const code = state.grid[cell.r][cell.c];
      const entry = code ? state.paletteByCode.get(code) : null;
      const isEn = state.lang === "en";
      if (entry) {
        const b = entry.brands || {};
        const cname = colorLabel(entry);
        const disp = translateCode(code);
        els.statusCoords.textContent = `R${cell.r + 1} C${cell.c + 1} · ${brandDisplay(state.brand)} ${disp} (${cname})`;
        if (state.showAllBrandsTooltip) {
          els.hoverTooltip.innerHTML = `
            <div style="display:flex;align-items:center;gap:6px;margin-bottom:3px;">
              <span style="width:11px;height:11px;border-radius:3px;background:${entry.hex};border:1px solid rgba(255,255,255,0.4);"></span>
              <strong>R${cell.r + 1} C${cell.c + 1} · ${cname}</strong>
            </div>
            <div style="font-family:var(--font-mono);font-size:11px;line-height:1.4;opacity:0.94;">
              MARD:${b.MARD} · Perler:${b.PERLER || "-"} · Hama:${b.HAMA || "-"} · C:${b.ARTKAL_C || "-"} · S:${b.ARTKAL_S || "-"}<br/>
              COCO:${b.COCO || "-"} · ${isEn ? "Manman" : "漫漫"}:${b["漫漫"] || "-"} · ${isEn ? "Panpan" : "盼盼"}:${b["盼盼"] || "-"} · ${isEn ? "Mixiaowo" : "咪小窝"}:${b["咪小窝"] || "-"}
            </div>`;
        } else {
          const refNote = state.brand !== "MARD" ? ` (MARD ${b.MARD})` : "";
          els.hoverTooltip.innerHTML = `
            <div style="display:flex;align-items:center;gap:6px;">
              <span style="width:11px;height:11px;border-radius:3px;background:${entry.hex};border:1px solid rgba(255,255,255,0.4);"></span>
              <strong>${disp}${refNote}</strong>
              <span style="opacity:0.85;">${cname} · R${cell.r + 1} C${cell.c + 1}</span>
            </div>`;
        }
      } else {
        els.statusCoords.textContent = isEn ? `R${cell.r + 1} C${cell.c + 1} · Empty` : `R${cell.r + 1} C${cell.c + 1} · 空孔`;
        els.hoverTooltip.innerHTML = `<strong>R${cell.r + 1} C${cell.c + 1}</strong> · ${isEn ? "Empty" : "空孔"}`;
      }
      const tx = Math.min(cell.trayW - (state.showAllBrandsTooltip ? 290 : 210), Math.max(8, cell.x + 14));
      const ty = Math.min(cell.trayH - 64, Math.max(8, cell.y + 14));
      els.hoverTooltip.style.left = `${tx}px`;
      els.hoverTooltip.style.top = `${ty}px`;
      els.hoverTooltip.classList.remove("hidden");
      renderCanvas();
    });

    window.addEventListener("mouseup", () => { state.isPainting = false; state.strokeChanged = false; state.isPanning = false; });
    els.canvas.addEventListener("mouseleave", () => { state.hoverCell = null; els.hoverTooltip.classList.add("hidden"); renderCanvas(); });
    els.canvas.addEventListener("wheel", (e) => {
      e.preventDefault();
      const rect = els.canvasTray.getBoundingClientRect();
      const mx = e.clientX - rect.left;
      const my = e.clientY - rect.top;
      const oldZoom = state.zoom;
      const newZoom = Math.max(0.25, Math.min(4.5, oldZoom * (e.deltaY < 0 ? 1.12 : 0.89)));
      state.panX = mx - ((mx - state.panX) * newZoom) / oldZoom;
      state.panY = my - ((my - state.panY) * newZoom) / oldZoom;
      state.zoom = newZoom;
      els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`;
      renderCanvas();
    }, { passive: false });

    window.addEventListener("keydown", (e) => {
      if (e.target.tagName === "INPUT" || e.target.tagName === "SELECT" || e.target.tagName === "TEXTAREA") return;
      if (e.code === "Space") { state.spaceHeld = true; els.canvasTray.style.cursor = "grab"; }
      else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z") { e.preventDefault(); doUndo(); }
      else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "y") { e.preventDefault(); doRedo(); }
    });
    window.addEventListener("keyup", (e) => { if (e.code === "Space") { state.spaceHeld = false; els.canvasTray.style.cursor = "crosshair"; } });
    window.addEventListener("resize", renderCanvas);
  }

  async function init() {
    if (saved.maxColors && els.inputMaxColors) els.inputMaxColors.value = String(saved.maxColors);
    if (typeof saved.suppressGreen === "boolean" && els.chkSuppressGreen) els.chkSuppressGreen.checked = saved.suppressGreen;
    if (typeof saved.smoothEyes === "boolean" && els.chkSmoothEyes) els.chkSmoothEyes.checked = saved.smoothEyes;

    bindEvents();
    try {
      const [stdResp, galResp] = await Promise.all([fetch("/api/standards"), fetch("/api/gallery")]);
      const stdData = await stdResp.json();
      const galData = await galResp.json();

      state.palette = stdData.palette || [];
      state.paletteByCode = new Map(state.palette.map((e) => [e.code, e]));
      state.gallery = galData.items || [];

      els.boardPresetChips.innerHTML = "";
      for (const p of stdData.board_presets || []) {
        const chip = document.createElement("button");
        chip.type = "button";
        chip.className = "preset-chip" + (p.id === "std_52" ? " active" : "");
        chip.textContent = `${p.w}×${p.h}`;
        chip.addEventListener("click", () => {
          els.inputWidth.value = p.w;
          els.inputHeight.value = p.h;
          for (const c of els.boardPresetChips.querySelectorAll(".preset-chip")) c.classList.toggle("active", c === chip);
        });
        els.boardPresetChips.appendChild(chip);
      }

      els.gallerySelect.innerHTML = "";
      for (const item of state.gallery) {
        const opt = document.createElement("option");
        opt.value = item.id;
        opt.textContent = `${item.name} (${item.width}×${item.height})`;
        els.gallerySelect.appendChild(opt);
      }

      if (state.gallery.length > 0) {
        const preferred = state.gallery.find((x) => x.name.includes("图二_异形描边像素款")) || state.gallery[state.gallery.length - 1];
        els.gallerySelect.value = preferred.id;
        await loadGalleryProject(preferred.id);
      }
      applyWebLanguage(state.lang);

      // 首次访问或 URL 指定 ?reset_setup=1 时展示极简 10 秒新手选择
      const forceReset = new URLSearchParams(window.location.search).get("reset_setup") === "1";
      if (!state.onboarded || forceReset) {
        renderOnboardingSubchips();
        els.onboardingModal.classList.remove("hidden");
      }
    } catch (err) {
      showToast((state.lang === "en" ? "Init failed: " : "初始化失败：") + (err.message || err));
    }
  }

  init();
})();
