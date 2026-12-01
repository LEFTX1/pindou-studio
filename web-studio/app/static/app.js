/* 豆绘工坊 · 国内 2.6mm + MARD 221 五大品牌交互工作台 */
(() => {
  "use strict";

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

  const state = {
    lang: window.PindouI18n ? window.PindouI18n.getLang() : "zh",
    brands: ["MARD", "COCO", "漫漫", "盼盼", "咪小窝", "PERLER", "HAMA", "ARTKAL_C", "ARTKAL_S"],
    brand: "MARD",
    beadMm: 2.6,
    boardSize: 52,
    paperFormat: "A4",
    palette: [],
    paletteByCode: new Map(),
    gallery: [],

    projectName: "豆绘工坊",
    projectId: "",
    grid: [],
    width: 0,
    height: 0,

    viewMode: "grid", // grid | baked
    bakedCacheKey: "",
    bakedImg: null,
    bakedFetchingKey: "",
    tool: "brush", // brush | eraser | eyedropper | fill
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
  };

  const els = {
    projectNameDisplay: document.getElementById("projectNameDisplay"),
    gallerySelect: document.getElementById("gallerySelect"),
    brandSwitcher: document.getElementById("brandSwitcher"),
    beadSpecSwitcher: document.getElementById("beadSpecSwitcher"),
    paperFormatSwitcher: document.getElementById("paperFormatSwitcher"),
    btnExportSheet: document.getElementById("btnExportSheet"),
    btnExportBaked: document.getElementById("btnExportBaked"),
    btnExportCsv: document.getElementById("btnExportCsv"),
    btnExportPdf: document.getElementById("btnExportPdf"),
    btnExportPindou: document.getElementById("btnExportPindou"),
    btnToggleLang: document.getElementById("btnToggleLang"),

    uploadDropzone: document.getElementById("uploadDropzone"),
    imageFileInput: document.getElementById("imageFileInput"),
    uploadPreviewImg: document.getElementById("uploadPreviewImg"),
    uploadPlaceholder: document.getElementById("uploadPlaceholder"),
    pixelDetectBanner: document.getElementById("pixelDetectBanner"),
    pixelDetectText: document.getElementById("pixelDetectText"),
    btnApplyPixelDetect: document.getElementById("btnApplyPixelDetect"),
    convertModeGroup: document.getElementById("convertModeGroup"),
    inputAiNotes: document.getElementById("inputAiNotes"),
    btnCopyAiPrompt: document.getElementById("btnCopyAiPrompt"),
    btnRunAiRedraw: document.getElementById("btnRunAiRedraw"),
    inputAiKey: document.getElementById("inputAiKey"),
    inputAiBaseUrl: document.getElementById("inputAiBaseUrl"),
    inputAiModel: document.getElementById("inputAiModel"),
    aiPromptPreview: document.getElementById("aiPromptPreview"),
    boardPresetChips: document.getElementById("boardPresetChips"),
    inputWidth: document.getElementById("inputWidth"),
    inputHeight: document.getElementById("inputHeight"),
    inputMaxColors: document.getElementById("inputMaxColors"),
    maxColorsLabel: document.getElementById("maxColorsLabel"),
    chkSuppressGreen: document.getElementById("chkSuppressGreen"),
    chkSmoothEyes: document.getElementById("chkSmoothEyes"),
    chkRemoveBg: document.getElementById("chkRemoveBg"),
    chkOutline: document.getElementById("chkOutline"),
    btnConvert: document.getElementById("btnConvert"),
    btnImportPindou: document.getElementById("btnImportPindou"),
    pindouImportInput: document.getElementById("pindouImportInput"),
    btnNewBlank: document.getElementById("btnNewBlank"),

    viewModeTabs: document.getElementById("viewModeTabs"),
    drawToolGroup: document.getElementById("drawToolGroup"),
    btnUndo: document.getElementById("btnUndo"),
    btnRedo: document.getElementById("btnRedo"),
    chkShowCodes: document.getElementById("chkShowCodes"),
    chkShowGrid: document.getElementById("chkShowGrid"),
    btnZoomOut: document.getElementById("btnZoomOut"),
    btnZoomIn: document.getElementById("btnZoomIn"),
    btnFitView: document.getElementById("btnFitView"),
    zoomPercent: document.getElementById("zoomPercent"),

    canvasTray: document.getElementById("canvasTray"),
    canvas: document.getElementById("beadCanvas"),
    hoverTooltip: document.getElementById("hoverTooltip"),
    statusCoords: document.getElementById("statusCoords"),
    statusBrush: document.getElementById("statusBrush"),

    bomBrandBadge: document.getElementById("bomBrandBadge"),
    kpiGridSize: document.getElementById("kpiGridSize"),
    kpiBeadCount: document.getElementById("kpiBeadCount"),
    kpiPhysicalCm: document.getElementById("kpiPhysicalCm"),
    kpiBoardLabel: document.getElementById("kpiBoardLabel"),
    kpiBoardCount: document.getElementById("kpiBoardCount"),
    activeBrushSwatch: document.getElementById("activeBrushSwatch"),
    activeBrushCode: document.getElementById("activeBrushCode"),
    activeBrushMard: document.getElementById("activeBrushMard"),
    activeBrushName: document.getElementById("activeBrushName"),
    btnOpenPalette: document.getElementById("btnOpenPalette"),
    bomCountTitle: document.getElementById("bomCountTitle"),
    btnClearHighlight: document.getElementById("btnClearHighlight"),
    bomList: document.getElementById("bomList"),
    btnCopyBom: document.getElementById("btnCopyBom"),

    paletteModal: document.getElementById("paletteModal"),
    btnClosePalette: document.getElementById("btnClosePalette"),
    paletteSearchInput: document.getElementById("paletteSearchInput"),
    paletteSeriesTabs: document.getElementById("paletteSeriesTabs"),
    paletteGrid: document.getElementById("paletteGrid"),
    toastEl: document.getElementById("toastEl"),
  };

  const ctx = els.canvas.getContext("2d");
  let toastTimer = null;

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

  function colorLabel(entry) {
    if (!entry) return "";
    return state.lang === "en" ? (entry.name_en || entry.name_zh || entry.code) : (entry.name_zh || entry.name_en || entry.code);
  }

  function brandDisplay(brand = state.brand) {
    const pack = BRAND_LABELS[brand];
    if (!pack) return brand;
    return state.lang === "en" ? pack.en : pack.zh;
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

    return {
      items,
      totalBeads,
      totalSpare,
      colorCount: items.length,
      wCm,
      hCm,
      wIn,
      hIn,
      board,
      bx,
      by,
    };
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
    els.activeBrushName.textContent = `${name} · ${entry.hex}`;
    const prefix = state.lang === "en" ? "Brush:" : "当前画笔：";
    els.statusBrush.textContent = `${prefix} ${bLbl} ${disp}${state.brand !== "MARD" ? ` / MARD ${entry.code}` : ""} (${name})`;
  }

  function refreshBomPanel() {
    const bom = computeLocalBom();
    const isEn = state.lang === "en";
    els.bomBrandBadge.textContent = brandDisplay(state.brand);
    els.kpiGridSize.textContent = isEn ? `${state.width}×${state.height} pegs` : `${state.width}×${state.height} 格`;
    els.kpiBeadCount.textContent = `${bom.totalBeads} / ${bom.totalSpare}`;
    els.kpiPhysicalCm.textContent = isEn
      ? `${bom.wIn}×${bom.hIn} in (${bom.wCm}×${bom.hCm}cm)`
      : `${bom.wCm}×${bom.hCm} cm (${bom.wIn}×${bom.hIn}")`;
    els.kpiBoardLabel.textContent = isEn ? `${bom.board}×${bom.board} Pegboard` : `${bom.board}×${bom.board} 拼板`;
    const totalBoards = bom.bx * bom.by;
    els.kpiBoardCount.textContent = isEn
      ? `${bom.bx}×${bom.by} (${totalBoards} ${totalBoards === 1 ? "board" : "boards"})`
      : `${bom.bx}×${bom.by} 块 (${totalBoards}块)`;
    els.bomCountTitle.textContent = isEn
      ? `Bead BOM (${bom.colorCount} colors)`
      : `当前用色清单 (${bom.colorCount} 色)`;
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
      row.dataset.mard = item.mardCode;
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
    const pad = 64;
    const availW = Math.max(200, rect.width - pad);
    const availH = Math.max(200, rect.height - pad);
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

    // 满焊平融实拍物理高度场渲染图
    if (isBaked) {
      const key = `${state.projectName}:${state.width}x${state.height}:${state.undoStack.length}`;
      if (state.bakedCacheKey === key && state.bakedImg && state.bakedImg.complete) {
        const aspect = state.bakedImg.width / Math.max(1, state.bakedImg.height);
        const targetW = gridW * 1.24;
        const targetH = targetW / aspect;
        const dx = x0 + (gridW - targetW) / 2;
        const dy = y0 + (gridH - targetH) / 2;
        ctx.drawImage(state.bakedImg, dx, dy, targetW, targetH);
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
        ctx.font = '600 13px "Noto Sans SC", sans-serif';
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillText(state.lang === "en" ? "Rendering melted preview…" : "正在渲染实物成品效果…", x0 + gridW / 2, y0 + gridH / 2);
        ctx.restore();
      }
      return;
    }

    // 纸张底座阴影（网格色号图模式）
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
          const ratio = disp.length >= 5 ? 0.21 : (disp.length === 4 ? 0.26 : 0.36);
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

    // 网格线与每5/10格加粗参考线
    if (state.showGrid) {
      for (let c = 0; c <= state.width; c++) {
        const x = Math.round(x0 + c * cellPx) + 0.5;
        ctx.beginPath();
        ctx.moveTo(x, y0);
        ctx.lineTo(x, y0 + gridH);
        if (c % 10 === 0) {
          ctx.strokeStyle = "rgba(35, 31, 29, 0.58)";
          ctx.lineWidth = 1.4;
        } else if (c % 5 === 0) {
          ctx.strokeStyle = "rgba(35, 31, 29, 0.32)";
          ctx.lineWidth = 1.0;
        } else {
          ctx.strokeStyle = "rgba(35, 31, 29, 0.14)";
          ctx.lineWidth = 0.7;
        }
        ctx.stroke();
      }
      for (let r = 0; r <= state.height; r++) {
        const y = Math.round(y0 + r * cellPx) + 0.5;
        ctx.beginPath();
        ctx.moveTo(x0, y);
        ctx.lineTo(x0 + gridW, y);
        if (r % 10 === 0) {
          ctx.strokeStyle = "rgba(35, 31, 29, 0.58)";
          ctx.lineWidth = 1.4;
        } else if (r % 5 === 0) {
          ctx.strokeStyle = "rgba(35, 31, 29, 0.32)";
          ctx.lineWidth = 1.0;
        } else {
          ctx.strokeStyle = "rgba(35, 31, 29, 0.14)";
          ctx.lineWidth = 0.7;
        }
        ctx.stroke();
      }
    }

    // 标尺坐标（顶/左）
    if (!isBaked && cellPx >= 9) {
      ctx.save();
      ctx.font = '600 10px "JetBrains Mono", Consolas, monospace';
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      const step = cellPx >= 15 ? 1 : 5;
      for (let c = 0; c < state.width; c++) {
        if (step > 1 && (c + 1) % 5 !== 0 && c !== 0) continue;
        ctx.fillStyle = "#6B625B";
        ctx.fillText(String(c + 1), x0 + (c + 0.5) * cellPx, y0 - 10);
      }
      ctx.textAlign = "right";
      ctx.fillStyle = "#6B625B";
      for (let r = 0; r < state.height; r++) {
        if (step > 1 && (r + 1) % 5 !== 0 && r !== 0) continue;
        ctx.fillText(String(r + 1), x0 - 6, y0 + (r + 0.5) * cellPx);
      }
      ctx.restore();
    }

    // 悬停高亮十字准星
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
    try { window.localStorage.setItem("pindou_lang", state.lang); } catch (_) {}
    if (window.PindouI18n) {
      window.PindouI18n.applyStaticDom(state.lang);
    }
    const isEn = state.lang === "en";
    const setText = (sel, text) => {
      const node = document.querySelector(sel);
      if (node) node.textContent = text;
    };
    setText('#viewModeTabs .view-tab[data-view="grid"]', isEn ? "Code Grid" : "网格色号图");
    setText('#viewModeTabs .view-tab[data-view="baked"]', isEn ? "Melted View" : "成品效果预览");
    setText('#drawToolGroup .tool-btn[data-tool="brush"]', isEn ? "Brush" : "画笔");
    setText('#drawToolGroup .tool-btn[data-tool="eraser"]', isEn ? "Eraser" : "橡皮");
    setText('#drawToolGroup .tool-btn[data-tool="eyedropper"]', isEn ? "Picker" : "吸管");
    setText('#drawToolGroup .tool-btn[data-tool="fill"]', isEn ? "Fill" : "填充");
    if (els.btnUndo) els.btnUndo.textContent = isEn ? "Undo" : "撤销";
    if (els.btnRedo) els.btnRedo.textContent = isEn ? "Redo" : "重做";
    if (els.btnFitView) els.btnFitView.textContent = isEn ? "Fit" : "居中";
    if (els.chkShowCodes && els.chkShowCodes.nextSibling) {
      els.chkShowCodes.parentElement.lastChild.textContent = isEn ? " Codes" : " 显色号";
    }
    if (els.chkShowGrid && els.chkShowGrid.nextSibling) {
      els.chkShowGrid.parentElement.lastChild.textContent = isEn ? " Gridlines" : " 辅助线";
    }
    setText('#btnConvert', isEn ? "Generate Bead Pattern" : "生成拼豆图纸");
    setText('#btnImportPindou', isEn ? "Open .pindou.json" : "导入 .pindou.json");
    setText('#btnNewBlank', isEn ? "Blank Pegboard" : "新建空白板");
    setText('#btnCopyAiPrompt', isEn ? "Copy Custom Prompt" : "复制定制 Prompt");
    setText('#btnImportAiImage', isEn ? "Import AI Pixel Art" : "导入 AI 像素图");
    setText('#btnRunAiRedraw', isEn ? "One-Click AI Pixel Art" : "一键 AI 生成像素图");

    // Translate right-panel KPI labels & left-panel mode cards cleanly
    const kpiLabels = document.querySelectorAll(".kpi-grid .kpi-card .kpi-label");
    if (kpiLabels.length >= 3) {
      kpiLabels[0].textContent = isEn ? "Peg Grid" : "网格规格";
      kpiLabels[1].textContent = isEn ? "Beads / +10%" : "实拼 / 备豆";
      kpiLabels[2].textContent = isEn ? "Finished Size" : "成品尺寸";
    }
    const modeCards = {
      pixel_art_cel: isEn ? ["Cel Pixel Art (Offline)", "OKLab flat shading · clean block edges"] : ["像素画风精绘（纯离线旗舰）", "OKLab平坦色彩 + 轮廓分层"],
      pixel_art_align: isEn ? ["Align AI / Pixel Art (1:1)", "FFT pitch lock · custom resize & colors"] : ["AI / 像素图节距对齐直转", "FFT节距对齐 · 还原格子"],
      photo_fusion: isEn ? ["Studio Photo Blend", "Keep full scene · balanced tones & eyes"] : ["写真双边精修（保留背景）", "演播室调色 + 灵动大眼"],
      cutout_outline: isEn ? ["Cutout + 1-Bead Outline", "Strip outer bg + crisp charm contour"] : ["异形抠图描边（自动去底）", "去除外围背景 + H5描边"],
      grid_extract: isEn ? ["Extract Grid Reference", "Read existing gridded pattern chart"] : ["参考网格图纸直提", "格内精准采样导入"],
    };
    for (const [m, pair] of Object.entries(modeCards)) {
      const c = document.querySelector(`#convertModeGroup .mode-card[data-mode="${m}"]`);
      if (c) {
        const strong = c.querySelector("strong");
        const span = c.querySelector("span");
        if (strong) strong.textContent = pair[0];
        if (span) span.textContent = pair[1];
      }
    }
    if (els.maxColorsLabel && els.inputMaxColors) {
      els.maxColorsLabel.textContent = `${els.inputMaxColors.value} ${isEn ? "colors" : "色"}`;
    }
    if (els.brandSwitcher) {
      for (const b of els.brandSwitcher.querySelectorAll(".seg-btn[data-brand]")) {
        b.textContent = brandDisplay(b.dataset.brand);
      }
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
    if (!state.hoverCell && els.statusCoords) {
      els.statusCoords.textContent = isEn
        ? "Coords: hover grid to inspect 9-brand SKUs"
        : "坐标：移入网格查看行列与 9 品牌色号";
    }
    if (window.PindouAiStudio && typeof window.PindouAiStudio.refreshLang === "function") {
      window.PindouAiStudio.refreshLang(state.lang);
    }
    refreshUI();
  }

  function refreshUI() {
    const unit = state.lang === "en" ? "pegs" : "格";
    els.projectNameDisplay.textContent = `${state.projectName} · ${state.width}×${state.height} ${unit}`;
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
        showToast(`已吸取 ${state.brand} ${translateCode(code)}`);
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
        const matchFields = [
          entry.code,
          entry.name_zh,
          entry.name_en || "",
          ...Object.values(entry.brands || {}),
        ].join(" ").toUpperCase();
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
        showToast(`${brandDisplay(state.brand)} ${disp} (${colorLabel(entry)})`);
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
      showToast(err.message || "加载作品失败");
    }
  }

  async function triggerExport(endpoint, filename) {
    if (!state.grid.length) return;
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
      if (!resp.ok) throw new Error(state.lang === "en" ? "Export failed" : "导出请求失败");
      const blob = await resp.blob();
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
      showToast(state.lang === "en" ? `Exported: ${filename}` : `已导出：${filename}`);
    } catch (err) {
      showToast(err.message || (state.lang === "en" ? "Export failed" : "导出失败"));
    }
  }

  function selectConvertModeCard(mode) {
    state.convertMode = mode;
    for (const c of els.convertModeGroup.querySelectorAll(".mode-card")) {
      c.classList.toggle("active", c.dataset.mode === mode);
    }
    if (mode === "cutout_outline") {
      els.chkRemoveBg.checked = true;
      els.chkOutline.checked = true;
    }
  }

  async function inspectSelectedPixelGrid(file) {
    if (!file) return;
    state.detectedPixelGrid = null;
    els.pixelDetectBanner.classList.add("hidden");
    try {
      const fd = new FormData();
      fd.append("file", file);
      fd.append("target_w", els.inputWidth.value || "80");
      fd.append("target_h", els.inputHeight.value || "60");
      fd.append("max_colors", els.inputMaxColors.value || "20");
      fd.append("remove_bg", els.chkRemoveBg.checked ? "true" : "false");
      const resp = await fetch("/api/detect-pixel-grid", { method: "POST", body: fd });
      if (!resp.ok) return;
      const det = await resp.json();
      if (det.suggested_prompt && els.aiPromptPreview) {
        els.aiPromptPreview.value = det.suggested_prompt;
        els.aiPromptPreview.classList.remove("hidden");
      }
      if (det.is_pixel_art) {
        state.detectedPixelGrid = det;
        els.pixelDetectText.textContent = `检测到像素图 ${det.gw}×${det.gh}（节距 ${det.pitch_x}px）`;
        els.pixelDetectBanner.classList.remove("hidden");
      }
    } catch (_) {
      // ignore optional pre-check failure
    }
  }

  function handleSelectedImageFile(file) {
    if (!file) return;
    state.selectedFile = file;
    const reader = new FileReader();
    reader.onload = () => {
      els.uploadPreviewImg.src = reader.result;
      els.uploadPreviewImg.classList.remove("hidden");
      els.uploadPlaceholder.classList.add("hidden");
    };
    reader.readAsDataURL(file);
    inspectSelectedPixelGrid(file);
  }

  function bindEvents() {
    // 品牌切换（0ms 实时刷新全图、清单与提示）
    els.brandSwitcher.addEventListener("click", (e) => {
      const btn = e.target.closest(".seg-btn[data-brand]");
      if (!btn) return;
      state.brand = btn.dataset.brand;
      for (const b of els.brandSwitcher.querySelectorAll(".seg-btn")) {
        b.classList.toggle("active", b === btn);
      }
      refreshUI();
      showToast(state.lang === "en" ? `Switched brand to ${brandDisplay(state.brand)}` : `已切换为 ${brandDisplay(state.brand)} 色号标准`);
    });

    if (els.paperFormatSwitcher) {
      els.paperFormatSwitcher.addEventListener("click", (e) => {
        const btn = e.target.closest(".seg-btn[data-paper]");
        if (!btn) return;
        state.paperFormat = btn.dataset.paper;
        for (const b of els.paperFormatSwitcher.querySelectorAll(".seg-btn")) {
          b.classList.toggle("active", b === btn);
        }
        showToast(state.lang === "en" ? `Print paper: ${state.paperFormat}` : `1:1 打印纸张已设为 ${state.paperFormat}`);
      });
    }

    if (els.btnToggleLang) {
      els.btnToggleLang.addEventListener("click", () => {
        const next = state.lang === "en" ? "zh" : "en";
        applyWebLanguage(next);
        showToast(next === "en" ? "Switched UI to English" : "已切换为简体中文界面");
      });
    }

    // 豆径切换
    els.beadSpecSwitcher.addEventListener("click", (e) => {
      const btn = e.target.closest(".seg-btn[data-mm]");
      if (!btn) return;
      state.beadMm = parseFloat(btn.dataset.mm);
      for (const b of els.beadSpecSwitcher.querySelectorAll(".seg-btn")) {
        b.classList.toggle("active", b === btn);
      }
      refreshBomPanel();
    });

    // 内置作品选择
    els.gallerySelect.addEventListener("change", () => {
      if (els.gallerySelect.value) loadGalleryProject(els.gallerySelect.value);
    });

    // 导出按钮组
    els.btnExportSheet.addEventListener("click", () =>
      triggerExport(
        "/api/export/sheet",
        state.lang === "en" ? `${state.projectName}_${state.brand}_sheet.png` : `${state.projectName}_${state.brand}版_施工图.png`
      )
    );
    els.btnExportBaked.addEventListener("click", () =>
      triggerExport("/api/export/baked", `${state.projectName}_${state.beadMm}mm_baked.jpg`)
    );
    els.btnExportCsv.addEventListener("click", () =>
      triggerExport(
        "/api/export/csv",
        state.lang === "en" ? `${state.projectName}_${state.brand}_BOM.csv` : `${state.projectName}_${state.brand}版_多品牌清单.csv`
      )
    );
    if (els.btnExportPdf) {
      els.btnExportPdf.addEventListener("click", () =>
        triggerExport("/api/export/pdf", `${state.projectName}_1to1_${state.paperFormat}_${state.beadMm}mm.pdf`)
      );
    }
    els.btnExportPindou.addEventListener("click", () =>
      triggerExport("/api/export/pindou", `${state.projectName}.pindou.json`)
    );

    // 上传区
    els.uploadDropzone.addEventListener("click", () => els.imageFileInput.click());
    els.imageFileInput.addEventListener("change", (e) => handleSelectedImageFile(e.target.files[0]));
    els.uploadDropzone.addEventListener("dragover", (e) => {
      e.preventDefault();
      els.uploadDropzone.classList.add("drag-over");
    });
    els.uploadDropzone.addEventListener("dragleave", () => els.uploadDropzone.classList.remove("drag-over"));
    els.uploadDropzone.addEventListener("drop", (e) => {
      e.preventDefault();
      els.uploadDropzone.classList.remove("drag-over");
      if (e.dataTransfer.files[0]) handleSelectedImageFile(e.dataTransfer.files[0]);
    });

    // 转换模式
    els.convertModeGroup.addEventListener("click", (e) => {
      const card = e.target.closest(".mode-card[data-mode]");
      if (!card) return;
      selectConvertModeCard(card.dataset.mode);
    });

    if (els.btnApplyPixelDetect) {
      els.btnApplyPixelDetect.addEventListener("click", () => {
        if (!state.detectedPixelGrid) return;
        els.inputWidth.value = String(state.detectedPixelGrid.gw);
        els.inputHeight.value = String(state.detectedPixelGrid.gh);
        selectConvertModeCard("pixel_art_align");
        els.btnConvert.click();
      });
    }

    if (window.PindouAiStudio) {
      window.PindouAiStudio.init({
        state,
        getEls: () => els,
        applyLoadedPattern,
        showToast,
      });
    }

    els.inputMaxColors.addEventListener("input", () => {
      els.maxColorsLabel.textContent = `${els.inputMaxColors.value} ${state.lang === "en" ? "colors" : "色"}`;
    });

    // 生成图纸
    els.btnConvert.addEventListener("click", async () => {
      if (!state.selectedFile) {
        showToast("请先上传或拖拽一张照片 / 参考图");
        return;
      }
      els.btnConvert.disabled = true;
      els.btnConvert.textContent = "正在按国内标准计算…";
      try {
        const fd = new FormData();
        fd.append("file", state.selectedFile);
        fd.append("mode", state.convertMode);
        fd.append("width", els.inputWidth.value);
        fd.append("height", els.inputHeight.value);
        fd.append("max_colors", els.inputMaxColors.value);
        fd.append("suppress_green_cast", els.chkSuppressGreen.checked ? "true" : "false");
        fd.append("smooth_eyes", els.chkSmoothEyes.checked ? "true" : "false");
        fd.append("remove_bg", els.chkRemoveBg.checked ? "true" : "false");
        fd.append("add_outline", els.chkOutline.checked ? "true" : "false");
        fd.append("auto_detect_grid", state.convertMode === "pixel_art_align" ? "true" : "false");
        fd.append("brand", state.brand);
        fd.append("bead_mm", String(state.beadMm));
        fd.append("board_size", String(state.beadMm > 4 ? 29 : 52));

        const resp = await fetch("/api/convert", { method: "POST", body: fd });
        if (!resp.ok) {
          const err = await resp.json().catch(() => ({}));
          throw new Error(err.detail || "转换失败");
        }
        const data = await resp.json();
        if (state.convertMode === "pixel_art_align") {
          els.inputWidth.value = String(data.width);
          els.inputHeight.value = String(data.height);
        }
        applyLoadedPattern(data);
        showToast(`转换完成：${data.width}×${data.height} · ${data.bom.color_count} 色`);
      } catch (err) {
        showToast(err.message || "转换出错");
      } finally {
        els.btnConvert.disabled = false;
        els.btnConvert.textContent = state.lang === "en" ? "Generate Bead Pattern" : "立即转为拼豆图纸";
      }
    });

    // 导入 .pindou.json / 新建空白板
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
        showToast(`已导入工程：${data.name}`);
      } catch (err) {
        showToast(err.message);
      }
      e.target.value = "";
    });

    els.btnNewBlank.addEventListener("click", () => {
      const w = Math.max(12, Math.min(128, parseInt(els.inputWidth.value, 10) || 52));
      const h = Math.max(12, Math.min(128, parseInt(els.inputHeight.value, 10) || 52));
      const blank = Array.from({ length: h }, () => Array(w).fill(null));
      applyLoadedPattern({ name: `新建空白拼板_${w}x${h}`, width: w, height: h, grid: blank });
      showToast(`已创建 ${w}×${h} 空白拼板`);
    });

    // 视图模式 & 画笔工具
    els.viewModeTabs.addEventListener("click", (e) => {
      const tab = e.target.closest(".view-tab[data-view]");
      if (!tab) return;
      state.viewMode = tab.dataset.view;
      for (const t of els.viewModeTabs.querySelectorAll(".view-tab")) {
        t.classList.toggle("active", t === tab);
      }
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
    els.chkShowCodes.addEventListener("change", () => {
      state.showCodes = els.chkShowCodes.checked;
      renderCanvas();
    });
    els.chkShowGrid.addEventListener("change", () => {
      state.showGrid = els.chkShowGrid.checked;
      renderCanvas();
    });

    els.btnZoomIn.addEventListener("click", () => {
      state.zoom = Math.min(4.0, state.zoom * 1.2);
      els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`;
      renderCanvas();
    });
    els.btnZoomOut.addEventListener("click", () => {
      state.zoom = Math.max(0.25, state.zoom / 1.2);
      els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`;
      renderCanvas();
    });
    els.btnFitView.addEventListener("click", fitCanvasToTray);

    // 高亮清除与复制采购文本
    els.btnClearHighlight.addEventListener("click", () => {
      state.highlightCode = null;
      refreshUI();
    });

    els.btnCopyBom.addEventListener("click", async () => {
      const bom = computeLocalBom();
      const isEn = state.lang === "en";
      const header = isEn
        ? `[${state.projectName}] ${state.width}x${state.height} · ${state.beadMm}mm approx ${bom.wIn}x${bom.hIn} in (${bom.wCm}x${bom.hCm} cm) · ${bom.totalBeads} beads (${bom.colorCount} colors) | Brand: ${brandDisplay(state.brand)}`
        : `【${state.projectName}】${state.width}×${state.height}格 · ${state.beadMm}mm成品约${bom.wCm}×${bom.hCm}cm (${bom.wIn}×${bom.hIn}") · ${bom.totalBeads}颗(${bom.colorCount}色) | 品牌: ${brandDisplay(state.brand)}`;
      const lines = [
        header,
        ...bom.items.map((i) => {
          const b = i.brands || {};
          const cname = isEn ? i.nameEn : i.nameZh;
          return `${i.displayCode} (MARD:${i.mardCode} | Perler:${b.PERLER || ""} | Hama:${b.HAMA || ""} | Artkal-C:${b.ARTKAL_C || ""} | Artkal-S:${b.ARTKAL_S || ""} | COCO:${b.COCO || ""}) ${cname} ×${i.count} (+${i.spareCount})`;
        }),
      ];
      try {
        await navigator.clipboard.writeText(lines.join("\n"));
        showToast(isEn ? "Copied 9-brand BOM to clipboard" : "已复制 9 品牌采购清单到剪贴板");
      } catch {
        showToast(isEn ? "Clipboard unavailable — use BOM CSV export" : "剪贴板不可用，请直接使用顶部『清单 CSV』导出");
      }
    });

    // 全色卡弹窗
    els.btnOpenPalette.addEventListener("click", () => {
      els.paletteModal.classList.remove("hidden");
      renderPaletteModal();
      els.paletteSearchInput.focus();
    });
    els.btnClosePalette.addEventListener("click", () => els.paletteModal.classList.add("hidden"));
    els.paletteModal.addEventListener("click", (e) => {
      if (e.target === els.paletteModal) els.paletteModal.classList.add("hidden");
    });
    els.paletteSearchInput.addEventListener("input", renderPaletteModal);
    els.paletteSeriesTabs.addEventListener("click", (e) => {
      const btn = e.target.closest(".series-btn[data-series]");
      if (!btn) return;
      state.paletteSeriesFilter = btn.dataset.series;
      for (const b of els.paletteSeriesTabs.querySelectorAll(".series-btn")) {
        b.classList.toggle("active", b === btn);
      }
      renderPaletteModal();
    });

    // 画布鼠标/滚轮交互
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
      if (state.isPainting && cell) {
        applyToolAtCell(cell.r, cell.c, false);
      }
      state.hoverCell = cell ? { r: cell.r, c: cell.c } : null;
      if (!cell) {
        els.hoverTooltip.classList.add("hidden");
        els.statusCoords.textContent = state.lang === "en" ? "Coords: hover grid to inspect 9-brand SKUs" : "坐标：移入网格查看行列与 9 品牌色号";
        renderCanvas();
        return;
      }
      const code = state.grid[cell.r][cell.c];
      const entry = code ? state.paletteByCode.get(code) : null;
      const isEn = state.lang === "en";
      if (entry) {
        const b = entry.brands || {};
        const cname = colorLabel(entry);
        els.statusCoords.textContent = isEn
          ? `R${cell.r + 1} C${cell.c + 1} | ${brandDisplay(state.brand)} ${translateCode(code)} (${cname})`
          : `坐标：第 ${cell.r + 1} 行, 第 ${cell.c + 1} 列 | ${brandDisplay(state.brand)} ${translateCode(code)} (${cname})`;
        els.hoverTooltip.innerHTML = `
          <div style="display:flex;align-items:center;gap:6px;margin-bottom:4px;">
            <span style="width:12px;height:12px;border-radius:3px;background:${entry.hex};border:1px solid rgba(255,255,255,0.4);"></span>
            <strong>R${cell.r + 1} C${cell.c + 1} · ${cname}</strong>
          </div>
          <div style="font-family:var(--font-mono);font-size:11px;line-height:1.45;opacity:0.94;">
            MARD:${b.MARD} · Perler:${b.PERLER || "-"} · Hama:${b.HAMA || "-"} · Artkal-C:${b.ARTKAL_C || "-"} · Artkal-S:${b.ARTKAL_S || "-"}<br/>
            COCO:${b.COCO || "-"} · ${isEn ? "Manman" : "漫漫"}:${b["漫漫"] || "-"} · ${isEn ? "Panpan" : "盼盼"}:${b["盼盼"] || "-"} · ${isEn ? "Mixiaowo" : "咪小窝"}:${b["咪小窝"] || "-"}
          </div>
        `;
      } else {
        els.statusCoords.textContent = isEn
          ? `R${cell.r + 1} C${cell.c + 1} | Empty peg`
          : `坐标：第 ${cell.r + 1} 行, 第 ${cell.c + 1} 列 | 空孔位`;
        els.hoverTooltip.innerHTML = isEn
          ? `<strong>R${cell.r + 1} C${cell.c + 1}</strong> · Empty peg`
          : `<strong>R${cell.r + 1} C${cell.c + 1}</strong> · 空孔位（未放豆）`;
      }
      const tx = Math.min(cell.trayW - 295, Math.max(8, cell.x + 16));
      const ty = Math.min(cell.trayH - 84, Math.max(8, cell.y + 16));
      els.hoverTooltip.style.left = `${tx}px`;
      els.hoverTooltip.style.top = `${ty}px`;
      els.hoverTooltip.classList.remove("hidden");
      renderCanvas();
    });

    window.addEventListener("mouseup", () => {
      state.isPainting = false;
      state.strokeChanged = false;
      state.isPanning = false;
    });

    els.canvas.addEventListener("mouseleave", () => {
      state.hoverCell = null;
      els.hoverTooltip.classList.add("hidden");
      renderCanvas();
    });

    els.canvas.addEventListener(
      "wheel",
      (e) => {
        e.preventDefault();
        const rect = els.canvasTray.getBoundingClientRect();
        const mx = e.clientX - rect.left;
        const my = e.clientY - rect.top;
        const oldZoom = state.zoom;
        const factor = e.deltaY < 0 ? 1.12 : 0.89;
        const newZoom = Math.max(0.25, Math.min(4.5, oldZoom * factor));
        state.panX = mx - ((mx - state.panX) * newZoom) / oldZoom;
        state.panY = my - ((my - state.panY) * newZoom) / oldZoom;
        state.zoom = newZoom;
        els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`;
        renderCanvas();
      },
      { passive: false }
    );

    // 快捷键
    window.addEventListener("keydown", (e) => {
      if (e.target.tagName === "INPUT" || e.target.tagName === "SELECT") return;
      if (e.code === "Space") {
        state.spaceHeld = true;
        els.canvasTray.style.cursor = "grab";
      } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z") {
        e.preventDefault();
        doUndo();
      } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "y") {
        e.preventDefault();
        doRedo();
      } else if (e.key.toLowerCase() === "b") {
        state.tool = "brush";
        syncToolButtons();
      } else if (e.key.toLowerCase() === "e") {
        state.tool = "eraser";
        syncToolButtons();
      } else if (e.key.toLowerCase() === "i") {
        state.tool = "eyedropper";
        syncToolButtons();
      } else if (e.key.toLowerCase() === "g") {
        state.tool = "fill";
        syncToolButtons();
      }
    });

    window.addEventListener("keyup", (e) => {
      if (e.code === "Space") {
        state.spaceHeld = false;
        els.canvasTray.style.cursor = "crosshair";
      }
    });

    window.addEventListener("resize", renderCanvas);
  }

  async function init() {
    bindEvents();
    try {
      const [stdResp, galResp] = await Promise.all([fetch("/api/standards"), fetch("/api/gallery")]);
      const stdData = await stdResp.json();
      const galData = await galResp.json();

      state.palette = stdData.palette || [];
      state.paletteByCode = new Map(state.palette.map((e) => [e.code, e]));
      state.gallery = galData.items || [];

      // 渲染尺寸预设按钮
      els.boardPresetChips.innerHTML = "";
      for (const p of stdData.board_presets || []) {
        const chip = document.createElement("button");
        chip.type = "button";
        chip.className = "preset-chip" + (p.id === "cutout_40" ? " active" : "");
        chip.textContent = `${p.w}×${p.h}`;
        chip.title = `${p.label} · ${p.desc}`;
        chip.addEventListener("click", () => {
          els.inputWidth.value = p.w;
          els.inputHeight.value = p.h;
          for (const c of els.boardPresetChips.querySelectorAll(".preset-chip")) {
            c.classList.toggle("active", c === chip);
          }
        });
        els.boardPresetChips.appendChild(chip);
      }

      // 填充内置作品库下拉
      els.gallerySelect.innerHTML = "";
      for (const item of state.gallery) {
        const opt = document.createElement("option");
        opt.value = item.id;
        opt.textContent = `${item.name} (${item.width}×${item.height} · ${item.bead_count}颗)`;
        els.gallerySelect.appendChild(opt);
      }

      if (state.gallery.length > 0) {
        // 默认优先打开 40×38 异形描边猫脸作品，没有则加载第一项
        const preferred =
          state.gallery.find((x) => x.name.includes("图二_异形描边像素款")) ||
          state.gallery[state.gallery.length - 1];
        els.gallerySelect.value = preferred.id;
        await loadGalleryProject(preferred.id);
      }
      applyWebLanguage(state.lang);
    } catch (err) {
      showToast((state.lang === "en" ? "Init failed: " : "初始化数据失败：") + (err.message || err));
    }
  }

  init();
})();
