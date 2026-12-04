/* 豆绘工坊 · 模块化主协调入口（DOM 注册、工作流切换、导入导出及与 Canvas/BOM/AI 子控制器协调） */
(() => {
  "use strict";

  const Core = window.PindouCore;
  const saved = Core.loadSavedPrefs();
  const state = Core.createInitialState(saved);
  const $ = (id) => document.getElementById(id);
  let triggerActiveConversion = null;
  let openCropModalRef = null;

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
    focusFaceRow: $("focusFaceRow"),
    btnFocusFace: $("btnFocusFace"),
    roiLockBadge: $("roiLockBadge"),
    btnClearFaceBox: $("btnClearFaceBox"),
    btnHandoffMcp: $("btnHandoffMcp"),
    focusFaceHint: $("focusFaceHint"),
    cropModal: $("cropModal"),
    cropCanvasWrap: $("cropCanvasWrap"),
    cropCanvasImg: $("cropCanvasImg"),
    cropBox: $("cropBox"),
    cropGuide: $("cropGuide"),
    btnCropApply: $("btnCropApply"),
    btnCropFocus: $("btnCropFocus"),
    btnCropCancel: $("btnCropCancel"),
    btnCropClose: $("btnCropClose"),

    btnToggleCustomDim: $("btnToggleCustomDim"),
    simpleSizeGroup: $("simpleSizeGroup"),
    gridStepperBox: $("gridStepperBox"),
    gridStepReadout: $("gridStepReadout"),
    inputGridLongestEdge: $("inputGridLongestEdge"),
    chkAutoRerollOnResize: $("chkAutoRerollOnResize"),
    btnRerollGridNow: $("btnRerollGridNow"),
    sourceAspectBadge: $("sourceAspectBadge"),
    chkLockAspect: $("chkLockAspect"),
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
    chkOutline: $("chkOutline"),

    paletteModal: $("paletteModal"),
    btnClosePalette: $("btnClosePalette"),
    paletteSearchInput: $("paletteSearchInput"),
    paletteSeriesTabs: $("paletteSeriesTabs"),
    paletteGrid: $("paletteGrid"),
    toastEl: $("toastEl"),
  };

  const showToast = Core.createToastFn(els);
  const fetchRetry = (url, makeInit) => Core.fetchWithRetry(state, url, makeInit);

  function syncUndoButtons() {
    els.btnUndo.disabled = state.undoStack.length === 0;
    els.btnRedo.disabled = state.redoStack.length === 0;
  }

  function syncToolButtons() {
    for (const btn of els.drawToolGroup.querySelectorAll(".tool-btn[data-tool]")) {
      btn.classList.toggle("active", btn.dataset.tool === state.tool);
    }
  }

  let canvasCtrl;
  const bomCtrl = window.PindouBomUI.createBomUiController({
    state,
    els,
    Core,
    onHighlightChanged: () => refreshUI(),
    onBrushChanged: () => canvasCtrl.renderCanvas(),
    onSyncToolButtons: syncToolButtons,
    onLanguageUpdated: (lang) => applyWebLanguage(lang),
  });

  canvasCtrl = window.PindouCanvas.createCanvasController({
    state,
    els,
    Core,
    showToast,
    onPatternEdited: ({ bomChanged }) => {
      if (bomChanged) refreshUI();
      else canvasCtrl.renderCanvas();
    },
    onSyncToolButtons: syncToolButtons,
  });

  function refreshUI() {
    const unit = state.lang === "en" ? "pegs" : "格";
    els.projectNameDisplay.textContent = `${state.projectName} · ${state.width}×${state.height} ${unit}`;
    bomCtrl.syncSettingsWidgets();
    bomCtrl.refreshBrushCard();
    bomCtrl.refreshBomPanel();
    canvasCtrl.renderCanvas();
  }

  function applyLoadedPattern(data) {
    state.projectName = data.name || "拼豆作品";
    state.width = data.width;
    state.height = data.height;
    state.grid = Core.cloneGrid(data.grid);
    state.undoStack = [];
    state.redoStack = [];
    state.highlightCode = null;
    syncUndoButtons();
    refreshUI();
    canvasCtrl.fitCanvasToTray();
  }

  function formatSourceAspectLabel(w, h) {
    let a = Math.max(1, Math.round(w));
    let b = Math.max(1, Math.round(h));
    while (b !== 0) {
      const t = a % b;
      a = b;
      b = t;
    }
    const rw = Math.round(w / a);
    const rh = Math.round(h / a);
    if (rw <= 24 && rh <= 24) return `${rw}:${rh}`;
    return `${w}×${h}`;
  }

  function syncSizeCardHighlightFromInputs() {
    if (!els.simpleSizeGroup) return;
    const curW = Number(els.inputWidth?.value || 0);
    const curH = Number(els.inputHeight?.value || 0);
    for (const c of els.simpleSizeGroup.querySelectorAll(".choice-card[data-edge]")) {
      const match = Number(c.dataset.w) === curW && Number(c.dataset.h) === curH;
      c.classList.toggle("active", match);
    }
  }

  function getAspectBaseSize() {
    if (state.sourceImageSize && state.sourceImageSize.w > 0 && state.sourceImageSize.h > 0) {
      return state.sourceImageSize;
    }
    if (state.width >= 12 && state.height >= 12) {
      return { w: state.width, h: state.height };
    }
    return { w: 52, h: 52 };
  }

  function updateStepperDisplay() {
    const curW = Math.max(12, Number(els.inputWidth?.value || 52));
    const curH = Math.max(12, Number(els.inputHeight?.value || 52));
    const longest = Math.max(curW, curH);
    if (els.inputGridLongestEdge) {
      els.inputGridLongestEdge.value = String(Math.max(16, Math.min(128, longest)));
    }
    if (els.gridStepReadout) {
      const cmW = ((curW * state.beadMm) / 10).toFixed(1);
      const cmH = ((curH * state.beadMm) / 10).toFixed(1);
      els.gridStepReadout.textContent = `${curW}×${curH}${state.lang === "en" ? "" : " 格"} · ${cmW}×${cmH}cm`;
    }
    syncSizeCardHighlightFromInputs();
  }

  function syncSizeUIForSource(applyToInputs = false) {
    const isEn = state.lang === "en";
    const src = state.sourceImageSize;
    const locked = Boolean(els.chkLockAspect?.checked ?? true);
    if (els.simpleSizeGroup) {
      for (const card of els.simpleSizeGroup.querySelectorAll(".choice-card[data-edge]")) {
        const edge = Number(card.dataset.edge || 52);
        const dims = (src && locked) ? Core.computeAspectGrid(src.w, src.h, edge, 12, 128) : { w: edge, h: edge };
        card.dataset.w = String(dims.w);
        card.dataset.h = String(dims.h);
        const sub = card.querySelector("span");
        if (sub) {
          sub.textContent = edge === 52
            ? `${dims.w}×${dims.h} · ${isEn ? "Best" : "推荐"}`
            : `${dims.w}×${dims.h} ${isEn ? "pegs" : "格"}`;
        }
      }
    }
    if (els.sourceAspectBadge) {
      if (src && locked) {
        const ratio = formatSourceAspectLabel(src.w, src.h);
        els.sourceAspectBadge.textContent = isEn ? `Auto ${ratio}` : `按原图 ${ratio}`;
        els.sourceAspectBadge.classList.remove("hidden");
      } else if (src) {
        els.sourceAspectBadge.textContent = isEn ? "Free W×H" : "自由比例";
        els.sourceAspectBadge.classList.remove("hidden");
      } else {
        els.sourceAspectBadge.classList.add("hidden");
      }
    }
    if (applyToInputs && els.simpleSizeGroup) {
      const tier = state.selectedSizeTier || 52;
      const targetCard = els.simpleSizeGroup.querySelector(`.choice-card[data-edge="${tier}"]`)
        || els.simpleSizeGroup.querySelector(".choice-card.active")
        || els.simpleSizeGroup.querySelector(".choice-card[data-edge]");
      if (targetCard) {
        els.inputWidth.value = targetCard.dataset.w;
        els.inputHeight.value = targetCard.dataset.h;
        for (const c of els.simpleSizeGroup.querySelectorAll(".choice-card[data-edge]")) {
          c.classList.toggle("active", c === targetCard);
        }
      }
      if (window.PindouAiStudio && typeof window.PindouAiStudio.refreshPrompt === "function") {
        window.PindouAiStudio.refreshPrompt();
      }
    }
    updateStepperDisplay();
  }

  function applyWebLanguage(lang) {
    state.lang = lang === "en" ? "en" : "zh";
    if (window.PindouI18n) window.PindouI18n.applyStaticDom(state.lang);
    syncSizeUIForSource(false);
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
    bomCtrl.syncSettingsWidgets();
    Core.savePrefs(state, els);
    refreshUI();
  }

  function doUndo() {
    if (!state.undoStack.length) return;
    state.redoStack.push(Core.cloneGrid(state.grid));
    state.grid = state.undoStack.pop();
    syncUndoButtons();
    refreshUI();
  }

  function doRedo() {
    if (!state.redoStack.length) return;
    state.undoStack.push(Core.cloneGrid(state.grid));
    state.grid = state.redoStack.pop();
    syncUndoButtons();
    refreshUI();
  }

  async function loadGalleryProject(projectId) {
    try {
      const resp = await fetchRetry(`/api/gallery/${encodeURIComponent(projectId)}`, () => undefined);
      if (!resp.ok) throw new Error("作品加载失败");
      const data = await resp.json();
      state.projectId = projectId;
      applyLoadedPattern(data);
    } catch (err) {
      showToast(err.message || "加载失败");
    }
  }

  function normBoxToGridRoi(box, gw, gh) {
    if (!Array.isArray(box) || box.length !== 4 || gw <= 0 || gh <= 0) return null;
    const c0 = Math.max(0, Math.min(gw - 1, Math.round(Number(box[0]) * gw)));
    const r0 = Math.max(0, Math.min(gh - 1, Math.round(Number(box[1]) * gh)));
    const c1 = Math.max(c0 + 1, Math.min(gw, Math.round(Number(box[2]) * gw)));
    const r1 = Math.max(r0 + 1, Math.min(gh, Math.round(Number(box[3]) * gh)));
    return [r0, c0, r1, c1];
  }

  function updateEditRoiUI() {
    const isEn = state.lang === "en";
    const box = state.editBox;
    const hasGrid = Array.isArray(state.grid) && state.grid.length > 0 && state.width > 0 && state.height > 0;
    const roi = box && hasGrid ? normBoxToGridRoi(box, state.width, state.height) : null;
    if (els.roiLockBadge) {
      if (box) {
        const label = roi
          ? (isEn ? `🔒 Locked ROI R${roi[0]}..${roi[2]} C${roi[1]}..${roi[3]}` : `🔒 AI 锁定修区 R${roi[0]}~${roi[2]} C${roi[1]}~${roi[3]}`)
          : (isEn
            ? `🔒 Locked Box ${Math.round((box[2] - box[0]) * 100)}%×${Math.round((box[3] - box[1]) * 100)}%`
            : `🔒 已锁定框选区 ${Math.round((box[2] - box[0]) * 100)}%×${Math.round((box[3] - box[1]) * 100)}%`);
        els.roiLockBadge.textContent = label;
        els.roiLockBadge.classList.remove("hidden");
      } else {
        els.roiLockBadge.classList.add("hidden");
      }
    }
    if (els.btnClearFaceBox) {
      els.btnClearFaceBox.classList.toggle("hidden", !(state.editBox || state.faceBox));
    }
    if (els.btnHandoffMcp) {
      els.btnHandoffMcp.classList.toggle("hidden", !(hasGrid && state.editBox));
    }
  }

  function fileToDataUrl(file) {
    return new Promise((resolve) => {
      if (!file) { resolve(null); return; }
      const r = new FileReader();
      r.onload = () => resolve(typeof r.result === "string" ? r.result : null);
      r.onerror = () => resolve(null);
      r.readAsDataURL(file);
    });
  }

  async function handoffToMcp() {
    const isEn = state.lang === "en";
    if (!state.grid.length) {
      showToast(isEn ? "Generate a bead pattern first" : "请先生成拼豆图纸");
      return;
    }
    if (!state.editBox) {
      showToast(isEn ? "Please box the face region first" : "请先框选需要 AI 精修的区域");
      if (openCropModalRef) openCropModalRef();
      return;
    }
    const roi = normBoxToGridRoi(state.editBox, state.width, state.height);
    if (els.btnHandoffMcp) els.btnHandoffMcp.disabled = true;
    try {
      const srcDataUrl = await fileToDataUrl(state.selectedFile);
      const resp = await fetchRetry("/api/mcp/handoff", () => ({
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          grid: state.grid,
          name: state.projectName || "豆绘工坊作品",
          edit_roi: roi,
          edit_norm_box: state.editBox,
          source_image_data_url: srcDataUrl,
          lock_edits: true,
          mode: state.convertMode || "photo_fusion",
        }),
      }));
      if (!resp.ok) {
        const err = await resp.json().catch(() => ({}));
        throw new Error(err.detail || (isEn ? "Handoff failed" : "交接失败"));
      }
      const data = await resp.json();
      if (els.statusCoords) {
        els.statusCoords.textContent = isEn
          ? `MCP Session ${data.session_id} · Locked ROI [${(data.edit_roi || roi).join(", ")}]`
          : `已交接 MCP 会话 ${data.session_id} · AI 仅可修改 [${(data.edit_roi || roi).join(", ")}]`;
      }
      showToast(isEn
        ? `Handed off ${data.session_id} (AI locked to [${(data.edit_roi || roi).join(", ")}])`
        : `已交接 MCP 会话 ${data.session_id}（AI 仅修框内 [${(data.edit_roi || roi).join(", ")}]）`);
    } catch (err) {
      showToast(err.message || (isEn ? "Handoff failed" : "交接失败"));
    } finally {
      if (els.btnHandoffMcp) els.btnHandoffMcp.disabled = false;
    }
  }

  async function triggerExport(endpoint, filename) {
    if (!state.grid.length) return;
    if (els.exportDropdown) els.exportDropdown.classList.add("hidden");
    try {
      const editRoi = state.editBox ? normBoxToGridRoi(state.editBox, state.width, state.height) : null;
      const bodyJson = JSON.stringify({
        grid: state.grid,
        title: state.projectName,
        name: state.projectName,
        brand: state.brand,
        bead_mm: state.beadMm,
        board_size: state.beadMm > 4.0 ? 29 : 52,
        lang: state.lang,
        paper_format: state.paperFormat,
        edit_roi: editRoi,
        edit_norm_box: state.editBox,
      });
      const resp = await fetchRetry(endpoint, () => ({
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: bodyJson,
      }));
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

  async function inspectSelectedPixelGrid(file) {
    if (!file) return;
    state.detectedPixelGrid = null;
    els.pixelDetectBanner.classList.add("hidden");
    try {
      const resp = await fetchRetry("/api/detect-pixel-grid", () => {
        const fd = new FormData();
        fd.append("file", file);
        fd.append("target_w", els.inputWidth.value || "52");
        fd.append("target_h", els.inputHeight.value || "52");
        fd.append("max_colors", els.inputMaxColors.value || "32");
        fd.append("remove_bg", state.convertMode === "cutout_outline" ? "true" : "false");
        return { method: "POST", body: fd };
      });
      if (!resp.ok) return;
      const det = await resp.json();
      if (det.is_pixel_art) {
        state.detectedPixelGrid = det;
        els.pixelDetectText.textContent = state.lang === "en"
          ? `AI / Pixel grid ${det.gw}×${det.gh} · auto-purify enabled`
          : `识别到 AI/像素画 ${det.gw}×${det.gh} · 生成时自动净化入格`;
        els.pixelDetectBanner.classList.remove("hidden");
      }
    } catch (_) {}
  }

  async function handleSelectedImageFile(file) {
    if (!file) return null;
    state.selectedFile = file;
    state.hasConvertedCurrentPhoto = false;
    state.userAdjustedGrid = false;
    const safeFile = await Core.toImmutableMemoryFile(file);
    state.selectedFile = safeFile;
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.onload = () => {
        const dataUrl = reader.result;
        els.uploadPreviewImg.onload = async () => {
          const nw = els.uploadPreviewImg.naturalWidth || 0;
          const nh = els.uploadPreviewImg.naturalHeight || 0;
          if (nw > 0 && nh > 0) {
            state.sourceImageSize = { w: nw, h: nh };
            syncSizeUIForSource(true);
          }
          state.faceBox = null;
          state.editBox = null;
          state.focusFace = false;
          updateEditRoiUI();
          await inspectSelectedPixelGrid(safeFile);
          const skipFaceBox = new URLSearchParams(window.location.search).get("skip_face_box") === "1";
          if (!skipFaceBox && openCropModalRef) {
            openCropModalRef();
          }
          resolve({ width: nw, height: nh, detectedPixelGrid: state.detectedPixelGrid });
        };
        els.uploadPreviewImg.onerror = () => resolve(null);
        els.uploadPreviewImg.src = dataUrl;
        els.uploadPreviewImg.classList.remove("hidden");
        els.uploadPlaceholder.classList.add("hidden");
        if (els.btnChangePhoto) els.btnChangePhoto.classList.remove("hidden");
        if (els.focusFaceRow) els.focusFaceRow.classList.remove("hidden");
      };
      reader.onerror = () => resolve(null);
      reader.readAsDataURL(safeFile);
    });
  }

  async function loadPhotoFromUrl(urlOrId, filenameHint = "staged_photo.png") {
    const blob = await Core.fetchStagedImageBlob(urlOrId);
    const f = new File([blob], filenameHint, { type: blob.type || "image/png" });
    return handleSelectedImageFile(f);
  }

  window.PindouStudio = {
    loadPhotoFromUrl,
    loadAiFromUrl: (urlOrId) => window.PindouAiStudio?.loadAiFromUrl?.(urlOrId),
  };

  function bindEvents() {
    if (els.btnExportMenu && els.exportDropdown) {
      els.btnExportMenu.addEventListener("click", (e) => { e.stopPropagation(); els.exportDropdown.classList.toggle("hidden"); });
      document.addEventListener("click", (e) => { if (!e.target.closest(".dropdown-wrap")) els.exportDropdown.classList.add("hidden"); });
    }
    if (els.btnOpenSettings) els.btnOpenSettings.addEventListener("click", () => bomCtrl.openSettingsTab("habit"));
    if (els.btnQuickSpec) els.btnQuickSpec.addEventListener("click", () => bomCtrl.openSettingsTab("habit"));
    if (els.btnCloseSettings) els.btnCloseSettings.addEventListener("click", () => els.settingsModal.classList.add("hidden"));
    if (els.btnDoneSettings) els.btnDoneSettings.addEventListener("click", () => els.settingsModal.classList.add("hidden"));
    if (els.settingsModal) {
      els.settingsModal.addEventListener("click", (e) => { if (e.target === els.settingsModal) els.settingsModal.classList.add("hidden"); });
    }
    if (els.settingsTabs) {
      els.settingsTabs.addEventListener("click", (e) => {
        const tab = e.target.closest(".set-tab[data-stab]");
        if (tab) bomCtrl.openSettingsTab(tab.dataset.stab);
      });
    }

    if (els.onbRegionCards) {
      els.onbRegionCards.addEventListener("click", (e) => {
        const card = e.target.closest(".onb-card[data-preset]");
        if (!card) return;
        state.onbPreset = card.dataset.preset;
        state.onbBrand = state.onbPreset === "overseas" ? "PERLER" : (state.onbPreset === "cn_other" ? "COCO" : "MARD");
        for (const c of els.onbRegionCards.querySelectorAll(".onb-card")) c.classList.toggle("active", c === card);
        bomCtrl.renderOnboardingSubchips();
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
    if (els.btnOnbSkip) els.btnOnbSkip.addEventListener("click", () => bomCtrl.applyOnboardingAndClose(true));
    if (els.btnOnbFinish) els.btnOnbFinish.addEventListener("click", () => bomCtrl.applyOnboardingAndClose(false));
    if (els.btnRerunOnboarding) {
      els.btnRerunOnboarding.addEventListener("click", () => {
        els.settingsModal.classList.add("hidden");
        bomCtrl.renderOnboardingSubchips();
        els.onboardingModal.classList.remove("hidden");
      });
    }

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
        Core.savePrefs(state, els);
        refreshUI();
        showToast(state.lang === "en" ? `Brand: ${Core.brandDisplay(state, state.brand)}` : `已切换品牌：${Core.brandDisplay(state, state.brand)}`);
      });
    }
    if (els.beadSpecSwitcher) {
      els.beadSpecSwitcher.addEventListener("click", (e) => {
        const btn = e.target.closest(".seg-btn[data-mm]");
        if (!btn) return;
        state.beadMm = parseFloat(btn.dataset.mm);
        Core.savePrefs(state, els);
        refreshUI();
      });
    }
    if (els.paperFormatSwitcher) {
      els.paperFormatSwitcher.addEventListener("click", (e) => {
        const btn = e.target.closest(".seg-btn[data-paper]");
        if (!btn) return;
        state.paperFormat = btn.dataset.paper;
        Core.savePrefs(state, els);
        bomCtrl.syncSettingsWidgets();
        showToast(state.lang === "en" ? `Print paper: ${state.paperFormat}` : `打印纸张：${state.paperFormat}`);
      });
    }
    if (els.chkShowAllBrandsTooltip) {
      els.chkShowAllBrandsTooltip.addEventListener("change", () => {
        state.showAllBrandsTooltip = els.chkShowAllBrandsTooltip.checked;
        Core.savePrefs(state, els);
      });
    }
    if (els.settingsWorkflowSwitcher) {
      els.settingsWorkflowSwitcher.addEventListener("click", (e) => {
        const b = e.target.closest(".seg-btn[data-swf]");
        if (!b) return;
        state.workflow = b.dataset.swf;
        Core.savePrefs(state, els);
        bomCtrl.syncWorkflowVisibility();
      });
    }

    els.btnExportSheet.addEventListener("click", () =>
      triggerExport("/api/export/sheet", state.lang === "en" ? `${state.projectName}_${state.brand}_sheet.png` : `${state.projectName}_${state.brand}_施工图.png`)
    );
    els.btnExportBaked.addEventListener("click", () => triggerExport("/api/export/baked", `${state.projectName}_${state.beadMm}mm_baked.jpg`));
    els.btnExportCsv.addEventListener("click", () =>
      triggerExport("/api/export/csv", state.lang === "en" ? `${state.projectName}_${state.brand}_BOM.csv` : `${state.projectName}_${state.brand}_清单.csv`)
    );
    els.btnExportPdf.addEventListener("click", () => triggerExport("/api/export/pdf", `${state.projectName}_1to1_${state.paperFormat}_${state.beadMm}mm.pdf`));
    els.btnExportPindou.addEventListener("click", () => triggerExport("/api/export/pindou", `${state.projectName}.pindou.json`));

    els.gallerySelect.addEventListener("change", () => { if (els.gallerySelect.value) loadGalleryProject(els.gallerySelect.value); });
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
    document.addEventListener("paste", (e) => {
      const tag = (e.target && e.target.tagName) || "";
      if (tag === "INPUT" || tag === "TEXTAREA") return;
      const items = e.clipboardData && e.clipboardData.items;
      if (!items) return;
      for (const item of items) {
        if (item.type && item.type.startsWith("image/")) {
          const blob = item.getAsFile();
          if (blob) {
            handleSelectedImageFile(new File([blob], "clipboard_ai_pixel.png", { type: blob.type || "image/png" }));
            showToast(state.lang === "en" ? "Pasted image from clipboard" : "已从剪贴板导入图片并检测像素格");
            e.preventDefault();
            break;
          }
        }
      }
    });

    let convertSeq = 0;
    let activeConvertCtrl = null;
    let rerollTimer = null;

    async function runActiveConversion({ isSweetSpot = false, force = false } = {}) {
      const isEn = state.lang === "en";
      const hasAi = Boolean(window.PindouAiStudio?.hasAiImage?.());
      if (hasAi && (state.workflow === "ai" || !state.selectedFile || isSweetSpot)) {
        try {
          await window.PindouAiStudio.realignWithCustomTarget();
        } catch (_) {}
        return;
      }
      if (!state.selectedFile) {
        if (force) showToast(isEn ? "Please choose an image first" : "请先选一张照片");
        return;
      }
      if (activeConvertCtrl) {
        try { activeConvertCtrl.abort(); } catch (_) {}
      }
      const ctrl = new AbortController();
      activeConvertCtrl = ctrl;
      const mySeq = ++convertSeq;
      els.btnConvert.disabled = true;
      els.btnConvert.textContent = isEn ? "Generating…" : "生成中…";
      try {
        const isCutout = state.convertMode === "cutout_outline";
        const usePixelPurifier = Boolean(state.detectedPixelGrid) && state.convertMode !== "photo_fusion";
        const effMode = usePixelPurifier ? "pixel_art_align" : state.convertMode;
        const det = state.detectedPixelGrid;
        const curW = Math.max(1, Number(els.inputWidth.value || 52));
        const curH = Math.max(1, Number(els.inputHeight.value || 52));
        const snapNativeGrid = Boolean(
          !isSweetSpot && !state.userAdjustedGrid &&
          det && effMode === "pixel_art_align" && det.gw >= 12 && det.gh >= 12 &&
          Math.max(det.gw, det.gh) <= 128 &&
          Math.abs(Math.max(det.gw, det.gh) - Math.max(curW, curH)) / Math.max(1, curW, curH) <= 0.16
        );
        const resp = await fetchRetry("/api/convert", () => {
          const fd = new FormData();
          fd.append("file", state.selectedFile);
          fd.append("mode", effMode);
          fd.append("width", els.inputWidth.value);
          fd.append("height", els.inputHeight.value);
          fd.append("max_colors", els.inputMaxColors.value);
          fd.append("suppress_green_cast", "true");
          fd.append("smooth_eyes", "true");
          fd.append("remove_bg", isCutout ? "true" : "false");
          fd.append("add_outline", (isCutout || els.chkOutline?.checked) ? "true" : "false");
          fd.append("auto_detect_grid", (effMode === "pixel_art_align" && (!usePixelPurifier || snapNativeGrid)) ? "true" : "false");
          fd.append("brand", state.brand);
          fd.append("bead_mm", String(state.beadMm));
          fd.append("board_size", String(state.beadMm > 4 ? 29 : 52));
          fd.append("focus_face", state.focusFace ? "true" : "false");
          if (state.faceBox && Array.isArray(state.faceBox) && state.faceBox.length === 4) {
            fd.append("face_box", state.faceBox.map((v) => Number(v).toFixed(4)).join(","));
          }
          return { method: "POST", body: fd, signal: ctrl.signal };
        });
        if (mySeq !== convertSeq) return;
        if (!resp.ok) {
          const err = await resp.json().catch(() => ({}));
          throw new Error(err.detail || (isEn ? "Conversion failed" : "转换失败"));
        }
        const data = await resp.json();
        if (mySeq !== convertSeq) return;
        state.hasConvertedCurrentPhoto = true;
        if (state.convertMode === "pixel_art_align" || snapNativeGrid) {
          els.inputWidth.value = String(data.width);
          els.inputHeight.value = String(data.height);
          updateStepperDisplay();
        }
        applyLoadedPattern(data);
        updateEditRoiUI();
        showToast(isEn ? `Ready: ${data.width}×${data.height} (${data.bom.color_count} colors)` : `已生成 ${data.width}×${data.height} · ${data.bom.color_count} 色`);
      } catch (err) {
        if (err && err.name === "AbortError") return;
        if (mySeq === convertSeq) showToast(err.message || (isEn ? "Error converting image" : "生成出错"));
      } finally {
        if (mySeq === convertSeq) {
          els.btnConvert.disabled = false;
          els.btnConvert.textContent = state.lang === "en" ? "Generate Bead Pattern" : "生成拼豆图纸";
        }
      }
    }
    triggerActiveConversion = runActiveConversion;

    function canAutoReroll() {
      if (!els.chkAutoRerollOnResize?.checked) return false;
      if (window.PindouAiStudio?.hasAiImage?.()) return true;
      if (state.hasConvertedCurrentPhoto) return true;
      return state.workflow === "offline" && Boolean(state.selectedFile);
    }

    function scheduleSweetSpotReroll() {
      if (!canAutoReroll()) return;
      clearTimeout(rerollTimer);
      rerollTimer = setTimeout(() => runActiveConversion({ isSweetSpot: true }), 220);
    }

    function applyProportionalLongestEdge(rawEdge, { triggerReroll = true } = {}) {
      const edge = Math.max(16, Math.min(128, Math.round(Number(rawEdge) || 52)));
      state.userAdjustedGrid = true;
      state.selectedSizeTier = edge;
      const locked = Boolean(els.chkLockAspect?.checked ?? true);
      const ref = getAspectBaseSize();
      const dims = locked ? Core.computeAspectGrid(ref.w, ref.h, edge, 12, 128) : { w: edge, h: edge };
      els.inputWidth.value = String(dims.w);
      els.inputHeight.value = String(dims.h);
      updateStepperDisplay();
      if (window.PindouAiStudio && typeof window.PindouAiStudio.refreshPrompt === "function") {
        window.PindouAiStudio.refreshPrompt();
      }
      if (triggerReroll) scheduleSweetSpotReroll();
    }

    if (els.simpleSizeGroup) {
      els.simpleSizeGroup.addEventListener("click", (e) => {
        const card = e.target.closest(".choice-card[data-w]");
        if (!card) return;
        state.userAdjustedGrid = true;
        state.selectedSizeTier = Number(card.dataset.edge || card.dataset.w || 52);
        els.inputWidth.value = card.dataset.w;
        els.inputHeight.value = card.dataset.h;
        updateStepperDisplay();
        if (window.PindouAiStudio && typeof window.PindouAiStudio.refreshPrompt === "function") {
          window.PindouAiStudio.refreshPrompt();
        }
        scheduleSweetSpotReroll();
      });
    }
    if (els.gridStepperBox) {
      els.gridStepperBox.addEventListener("click", (e) => {
        const btn = e.target.closest(".step-pill-btn[data-step]");
        if (!btn) return;
        const delta = Number(btn.dataset.step || 0);
        const curEdge = Math.max(
          16,
          Math.min(128, Math.max(Number(els.inputWidth?.value || 52), Number(els.inputHeight?.value || 52)))
        );
        applyProportionalLongestEdge(curEdge + delta, { triggerReroll: true });
      });
    }
    if (els.inputGridLongestEdge) {
      els.inputGridLongestEdge.addEventListener("input", () => {
        applyProportionalLongestEdge(els.inputGridLongestEdge.value, { triggerReroll: true });
      });
    }
    if (els.btnRerollGridNow) {
      els.btnRerollGridNow.addEventListener("click", () => {
        state.userAdjustedGrid = true;
        runActiveConversion({ isSweetSpot: true, force: true });
      });
    }
    if (els.chkLockAspect) {
      els.chkLockAspect.addEventListener("change", () => {
        syncSizeUIForSource(Boolean(els.chkLockAspect.checked));
      });
    }
    if (els.inputWidth && els.inputHeight) {
      els.inputWidth.addEventListener("input", () => {
        state.userAdjustedGrid = true;
        const w = Number(els.inputWidth.value || 0);
        const src = getAspectBaseSize();
        if (w >= 12 && els.chkLockAspect?.checked) {
          els.inputHeight.value = String(Math.max(12, Math.min(240, Math.round((w * src.h) / src.w))));
        }
        updateStepperDisplay();
      });
      els.inputHeight.addEventListener("input", () => {
        state.userAdjustedGrid = true;
        const h = Number(els.inputHeight.value || 0);
        const src = getAspectBaseSize();
        if (h >= 12 && els.chkLockAspect?.checked) {
          els.inputWidth.value = String(Math.max(12, Math.min(240, Math.round((h * src.w) / src.h))));
        }
        updateStepperDisplay();
      });
    }
    if (els.btnToggleCustomDim && els.customDimDrawer) {
      els.btnToggleCustomDim.addEventListener("click", () => els.customDimDrawer.classList.toggle("hidden"));
    }
    if (els.convertModeGroup) {
      els.convertModeGroup.addEventListener("click", (e) => {
        const card = e.target.closest(".choice-card[data-mode]");
        if (!card) return;
        state.convertMode = card.dataset.mode;
        for (const c of els.convertModeGroup.querySelectorAll(".choice-card")) c.classList.toggle("active", c === card);
      });
    }
    if (els.btnApplyPixelDetect) {
      els.btnApplyPixelDetect.addEventListener("click", () => {
        if (!state.detectedPixelGrid) return;
        els.inputWidth.value = String(state.detectedPixelGrid.gw);
        els.inputHeight.value = String(state.detectedPixelGrid.gh);
        updateStepperDisplay();
        if (state.convertMode === "photo_fusion") {
          state.convertMode = "pixel_art_cel";
          if (els.convertModeGroup) {
            for (const c of els.convertModeGroup.querySelectorAll(".choice-card")) {
              c.classList.toggle("active", c.dataset.mode === "pixel_art_cel");
            }
          }
        }
        runActiveConversion({ isSweetSpot: false, force: true });
      });
    }

    if (window.PindouAiStudio) {
      window.PindouAiStudio.init({
        state,
        getEls: () => els,
        applyLoadedPattern,
        showToast,
        openSettingsTab: bomCtrl.openSettingsTab,
        fetchWithRetry: fetchRetry,
        onAiSourceLoaded: ({ w, h }) => {
          state.sourceImageSize = { w, h };
          syncSizeUIForSource(false);
        },
        onGridDimensionsChanged: () => updateStepperDisplay(),
      });
    }

    els.inputMaxColors.addEventListener("input", () => {
      els.maxColorsLabel.textContent = `${els.inputMaxColors.value} ${state.lang === "en" ? "colors" : "色"}`;
      Core.savePrefs(state, els);
    });

    els.btnConvert.addEventListener("click", () => runActiveConversion({ isSweetSpot: false, force: true }));

    els.btnImportPindou.addEventListener("click", () => els.pindouImportInput.click());
    els.pindouImportInput.addEventListener("change", async (e) => {
      const f = e.target.files[0];
      if (!f) return;
      try {
        const memFile = await Core.toImmutableMemoryFile(f, "application/json");
        const resp = await fetchRetry("/api/import-pindou", () => {
          const fd = new FormData();
          fd.append("file", memFile);
          return { method: "POST", body: fd };
        });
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
      const w = Math.max(12, Math.min(240, parseInt(els.inputWidth.value, 10) || 52));
      const h = Math.max(12, Math.min(240, parseInt(els.inputHeight.value, 10) || 52));
      const blank = Array.from({ length: h }, () => Array(w).fill(null));
      applyLoadedPattern({ name: `空白拼板_${w}x${h}`, width: w, height: h, grid: blank });
    });

    els.viewModeTabs.addEventListener("click", (e) => {
      const tab = e.target.closest(".view-tab[data-view]");
      if (!tab) return;
      state.viewMode = tab.dataset.view;
      for (const t of els.viewModeTabs.querySelectorAll(".view-tab")) t.classList.toggle("active", t === tab);
      canvasCtrl.renderCanvas();
    });
    els.drawToolGroup.addEventListener("click", (e) => {
      const btn = e.target.closest(".tool-btn[data-tool]");
      if (!btn) return;
      state.tool = btn.dataset.tool;
      syncToolButtons();
    });
    els.btnUndo.addEventListener("click", doUndo);
    els.btnRedo.addEventListener("click", doRedo);
    els.chkShowCodes.addEventListener("change", () => { state.showCodes = els.chkShowCodes.checked; canvasCtrl.renderCanvas(); });
    els.chkShowGrid.addEventListener("change", () => { state.showGrid = els.chkShowGrid.checked; canvasCtrl.renderCanvas(); });
    els.btnZoomIn.addEventListener("click", () => { state.zoom = Math.min(4.0, state.zoom * 1.2); els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`; canvasCtrl.renderCanvas(); });
    els.btnZoomOut.addEventListener("click", () => { state.zoom = Math.max(0.25, state.zoom / 1.2); els.zoomPercent.textContent = `${Math.round(state.zoom * 100)}%`; canvasCtrl.renderCanvas(); });
    els.btnFitView.addEventListener("click", canvasCtrl.fitCanvasToTray);
    els.btnClearHighlight.addEventListener("click", () => { state.highlightCode = null; refreshUI(); });

    els.btnCopyBom.addEventListener("click", async () => {
      const bom = bomCtrl.computeLocalBom();
      const isEn = state.lang === "en";
      const header = isEn
        ? `[${state.projectName}] ${state.width}x${state.height} · ${bom.wIn}x${bom.hIn} in · ${bom.totalBeads} beads | ${Core.brandDisplay(state, state.brand)}`
        : `【${state.projectName}】${state.width}×${state.height}格 · ${bom.wCm}×${bom.hCm}cm · ${bom.totalBeads}颗 | ${Core.brandDisplay(state, state.brand)}`;
      const lines = [header, ...bom.items.map((i) => `${i.displayCode} ${isEn ? i.nameEn : i.nameZh} ×${i.count} (+${i.spareCount})`)];
      try {
        await navigator.clipboard.writeText(lines.join("\n"));
        showToast(isEn ? "Bead list copied" : "已复制采购清单");
      } catch {
        showToast(isEn ? "Use Export → CSV instead" : "请使用右上角「导出 → 清单 CSV」");
      }
    });

    els.btnOpenPalette.addEventListener("click", () => {
      els.paletteModal.classList.remove("hidden");
      bomCtrl.renderPaletteModal();
      els.paletteSearchInput.focus();
    });
    els.btnClosePalette.addEventListener("click", () => els.paletteModal.classList.add("hidden"));
    els.paletteModal.addEventListener("click", (e) => { if (e.target === els.paletteModal) els.paletteModal.classList.add("hidden"); });
    els.paletteSearchInput.addEventListener("input", bomCtrl.renderPaletteModal);
    els.paletteSeriesTabs.addEventListener("click", (e) => {
      const btn = e.target.closest(".series-btn[data-series]");
      if (!btn) return;
      state.paletteSeriesFilter = btn.dataset.series;
      for (const b of els.paletteSeriesTabs.querySelectorAll(".series-btn")) b.classList.toggle("active", b === btn);
      bomCtrl.renderPaletteModal();
    });

    canvasCtrl.bindCanvasEvents();
    setupFocusFace();

    window.addEventListener("keydown", (e) => {
      if (e.target.tagName === "INPUT" || e.target.tagName === "SELECT" || e.target.tagName === "TEXTAREA") return;
      if (e.code === "Space") { state.spaceHeld = true; els.canvasTray.style.cursor = "grab"; }
      else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z") { e.preventDefault(); doUndo(); }
      else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "y") { e.preventDefault(); doRedo(); }
    });
    window.addEventListener("keyup", (e) => { if (e.code === "Space") { state.spaceHeld = false; els.canvasTray.style.cursor = "crosshair"; } });
  }

  // ---- 框选脸部（手动裁切 / 锁定 AI 修图框） ----
  function setupFocusFace() {
    if (!els.btnFocusFace || !els.cropModal) return;

    let activeNormBox = null;
    let suggestNormBox = null;
    let dragStart = null;

    function showCropBox(b) {
      const wrapR = els.cropCanvasWrap.getBoundingClientRect();
      const imgR = els.cropCanvasImg.getBoundingClientRect();
      const offX = imgR.left - wrapR.left;
      const offY = imgR.top - wrapR.top;
      els.cropBox.style.left = (offX + b.left) + "px";
      els.cropBox.style.top = (offY + b.top) + "px";
      els.cropBox.style.width = (b.right - b.left) + "px";
      els.cropBox.style.height = (b.bottom - b.top) + "px";
      els.cropBox.classList.remove("hidden");
      els.cropBox.classList.add("visible");
    }

    function hideCropBox() {
      els.cropBox.classList.remove("visible");
      els.cropBox.classList.add("hidden");
    }

    function renderNormBox(normBox) {
      const r = els.cropCanvasImg.getBoundingClientRect();
      if (!r.width || !r.height || !Array.isArray(normBox) || normBox.length !== 4) return;
      const [nx0, ny0, nx1, ny1] = normBox;
      showCropBox({
        left: nx0 * r.width,
        top: ny0 * r.height,
        right: nx1 * r.width,
        bottom: ny1 * r.height,
      });
    }

    function fillNormalizedBox(normBox) {
      if (!Array.isArray(normBox) || normBox.length !== 4) return;
      suggestNormBox = normBox.slice();
      activeNormBox = normBox.slice();
      renderNormBox(activeNormBox);
    }

    function openCropModal() {
      if (!state.selectedFile) {
        showToast(state.lang === "en" ? "Pick an image first" : "请先选一张图");
        return;
      }
      const url = URL.createObjectURL(state.selectedFile);
      els.cropCanvasImg.onload = async () => {
        hideCropBox();
        els.cropBox.style.cssText = "";
        activeNormBox = null;
        suggestNormBox = null;
        dragStart = null;
        const existingBox = state.editBox || state.faceBox;
        if (existingBox && Array.isArray(existingBox) && existingBox.length === 4) {
          await new Promise((resolve) => requestAnimationFrame(resolve));
          fillNormalizedBox(existingBox);
          return;
        }
        // 模型预填建议框：检测脸框 → 高亮给用户，用户可微调或直接确认
        try {
          const fd = new FormData();
          fd.append("file", state.selectedFile);
          const resp = await fetch("/api/detect-face", { method: "POST", body: fd });
          const data = await resp.json();
          if (data && data.face_box && Array.isArray(data.face_box) && data.face_box.length === 4) {
            await new Promise((resolve) => requestAnimationFrame(resolve));
            fillNormalizedBox(data.face_box);
          }
        } catch (e) {
          // 检测失败回退「从零画框」
        }
      };
      els.cropModal.classList.remove("hidden");
      els.cropCanvasImg.src = url;
    }
    openCropModalRef = openCropModal;

    function closeCropModal() {
      els.cropModal.classList.add("hidden");
      dragStart = null;
    }

    function toImageLocal(clientX, clientY) {
      const r = els.cropCanvasImg.getBoundingClientRect();
      return {
        x: Math.max(0, Math.min(r.width, clientX - r.left)),
        y: Math.max(0, Math.min(r.height, clientY - r.top)),
        w: r.width,
        h: r.height,
      };
    }

    function readNormalizedBox() {
      if (!Array.isArray(activeNormBox) || activeNormBox.length !== 4) return null;
      const x0 = Math.max(0, Math.min(1, Number(activeNormBox[0])));
      const y0 = Math.max(0, Math.min(1, Number(activeNormBox[1])));
      const x1 = Math.max(0, Math.min(1, Number(activeNormBox[2])));
      const y1 = Math.max(0, Math.min(1, Number(activeNormBox[3])));
      if (x1 - x0 < 0.05 || y1 - y0 < 0.05) {
        showToast(state.lang === "en" ? "Box too small" : "框太小，请重新框选");
        return null;
      }
      return [x0, y0, x1, y1];
    }

    function applyEditBoxOnly() {
      const box = readNormalizedBox();
      if (!box) return;
      state.editBox = box;
      state.faceBox = null;
      state.focusFace = false;
      state.userAdjustedGrid = false;
      updateEditRoiUI();
      closeCropModal();
      if (state.selectedFile && triggerActiveConversion) {
        triggerActiveConversion({ isSweetSpot: false, force: true });
      }
    }

    function applyCrop() {
      const box = readNormalizedBox();
      if (!box) return;
      state.faceBox = box;
      state.editBox = null;
      state.focusFace = true;
      state.userAdjustedGrid = false;
      updateEditRoiUI();
      closeCropModal();
      if (state.selectedFile && triggerActiveConversion) {
        triggerActiveConversion({ isSweetSpot: false, force: true });
      }
    }

    const wrap = els.cropCanvasWrap;
    wrap.addEventListener("mousedown", (e) => {
      if (e.target !== els.cropCanvasImg && e.target !== wrap) return;
      e.preventDefault();
      const p = toImageLocal(e.clientX, e.clientY);
      dragStart = { x: p.x, y: p.y };
      activeNormBox = null;
      hideCropBox();
    });
    window.addEventListener("mousemove", (e) => {
      if (!dragStart) return;
      const p = toImageLocal(e.clientX, e.clientY);
      const left = Math.max(0, Math.min(dragStart.x, p.x));
      const top = Math.max(0, Math.min(dragStart.y, p.y));
      const right = Math.min(p.w, Math.max(dragStart.x, p.x));
      const bottom = Math.min(p.h, Math.max(dragStart.y, p.y));
      if (right - left < 3 || bottom - top < 3 || !p.w || !p.h) return;
      activeNormBox = [
        Math.max(0, Math.min(1, left / p.w)),
        Math.max(0, Math.min(1, top / p.h)),
        Math.max(0, Math.min(1, right / p.w)),
        Math.max(0, Math.min(1, bottom / p.h)),
      ];
      showCropBox({ left, top, right, bottom });
    });
    window.addEventListener("mouseup", () => {
      if (!dragStart) return;
      if (!activeNormBox && suggestNormBox) {
        activeNormBox = suggestNormBox.slice();
        renderNormBox(activeNormBox);
      }
      dragStart = null;
    });
    // 触屏
    wrap.addEventListener("touchstart", (e) => {
      if (e.touches.length !== 1) return;
      const t = e.touches[0];
      const p = toImageLocal(t.clientX, t.clientY);
      dragStart = { x: p.x, y: p.y };
      activeNormBox = null;
      hideCropBox();
      e.preventDefault();
    }, { passive: false });
    wrap.addEventListener("touchmove", (e) => {
      if (!dragStart || e.touches.length !== 1) return;
      const t = e.touches[0];
      const p = toImageLocal(t.clientX, t.clientY);
      const left = Math.max(0, Math.min(dragStart.x, p.x));
      const top = Math.max(0, Math.min(dragStart.y, p.y));
      const right = Math.min(p.w, Math.max(dragStart.x, p.x));
      const bottom = Math.min(p.h, Math.max(dragStart.y, p.y));
      if (right - left < 3 || bottom - top < 3 || !p.w || !p.h) return;
      activeNormBox = [
        Math.max(0, Math.min(1, left / p.w)),
        Math.max(0, Math.min(1, top / p.h)),
        Math.max(0, Math.min(1, right / p.w)),
        Math.max(0, Math.min(1, bottom / p.h)),
      ];
      showCropBox({ left, top, right, bottom });
      e.preventDefault();
    }, { passive: false });
    window.addEventListener("touchend", () => {
      if (!dragStart) return;
      if (!activeNormBox && suggestNormBox) {
        activeNormBox = suggestNormBox.slice();
        renderNormBox(activeNormBox);
      }
      dragStart = null;
    });
    window.addEventListener("resize", () => {
      if (!els.cropModal.classList.contains("hidden") && activeNormBox) {
        renderNormBox(activeNormBox);
      }
    });

    els.btnFocusFace.addEventListener("click", openCropModal);
    els.btnCropApply.addEventListener("click", applyEditBoxOnly);
    if (els.btnCropFocus) els.btnCropFocus.addEventListener("click", applyCrop);
    if (els.btnClearFaceBox) {
      els.btnClearFaceBox.addEventListener("click", () => {
        const wasCropped = state.focusFace;
        state.editBox = null;
        state.faceBox = null;
        state.focusFace = false;
        updateEditRoiUI();
        if (wasCropped && state.selectedFile && triggerActiveConversion) {
          triggerActiveConversion({ isSweetSpot: false, force: true });
        }
      });
    }
    if (els.btnHandoffMcp) els.btnHandoffMcp.addEventListener("click", handoffToMcp);
    els.btnCropCancel.addEventListener("click", closeCropModal);
    els.btnCropClose.addEventListener("click", closeCropModal);
    els.cropModal.addEventListener("click", (e) => { if (e.target === els.cropModal) closeCropModal(); });
  }

  async function init() {
    if (saved.maxColors && els.inputMaxColors) els.inputMaxColors.value = String(saved.maxColors);

    bindEvents();
    try {
      const [stdResp, galResp] = await Promise.all([fetch("/api/standards"), fetch("/api/gallery")]);
      const stdData = await stdResp.json();
      const galData = await galResp.json();

      state.palette = (stdData.palette || []).map((e) => ({
        ...e,
        _isLight: (0.299 * e.r + 0.587 * e.g + 0.114 * e.b) > 145,
      }));
      state.paletteByCode = new Map(state.palette.map((e) => [e.code, e]));
      state.gallery = galData.items || [];

      els.boardPresetChips.innerHTML = "";
      for (const p of stdData.board_presets || []) {
        const chip = document.createElement("button");
        chip.type = "button";
        chip.className = "preset-chip" + (p.id === "std_52" ? " active" : "");
        chip.textContent = `${p.w}×${p.h}`;
        chip.addEventListener("click", () => {
          const src = state.sourceImageSize;
          if (src && els.chkLockAspect?.checked) {
            const dims = Core.computeAspectGrid(src.w, src.h, Math.max(p.w, p.h), 12, 240);
            els.inputWidth.value = String(dims.w);
            els.inputHeight.value = String(dims.h);
          } else {
            els.inputWidth.value = String(p.w);
            els.inputHeight.value = String(p.h);
          }
          state.userAdjustedGrid = true;
          syncSizeCardHighlightFromInputs();
          updateStepperDisplay();
          for (const c of els.boardPresetChips.querySelectorAll(".preset-chip")) c.classList.toggle("active", c === chip);
          if (window.PindouAiStudio && typeof window.PindouAiStudio.refreshPrompt === "function") {
            window.PindouAiStudio.refreshPrompt();
          }
          scheduleSweetSpotReroll();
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

      const params = new URLSearchParams(window.location.search);
      const forceReset = params.get("reset_setup") === "1";
      if (!state.onboarded || forceReset) {
        bomCtrl.renderOnboardingSubchips();
        els.onboardingModal.classList.remove("hidden");
      }
      const stagedPhoto = params.get("staged_photo");
      if (stagedPhoto) await loadPhotoFromUrl(stagedPhoto);
      const stagedAi = params.get("staged_ai");
      if (stagedAi && window.PindouAiStudio?.loadAiFromUrl) await window.PindouAiStudio.loadAiFromUrl(stagedAi);
    } catch (err) {
      showToast((state.lang === "en" ? "Init failed: " : "初始化失败：") + (err.message || err));
    }
  }

  init();
})();
