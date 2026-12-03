/* 豆绘工坊 · 用豆清单统计、全色卡弹窗与向导/设置同步视图 */
(() => {
  "use strict";

  function createBomUiController(deps) {
    const { state, els, Core, onHighlightChanged, onBrushChanged, onSyncToolButtons, onLanguageUpdated } = deps;

    function computeLocalBom() {
      const counts = new Map();
      for (let r = 0; r < state.height; r++) {
        const row = state.grid[r];
        for (let c = 0; c < state.width; c++) {
          const code = row[c];
          if (code) counts.set(code, (counts.get(code) || 0) + 1);
        }
      }
      const isOverseas = Core.OVERSEAS_BRANDS.has(state.brand);
      const grouped = new Map();
      for (const [mardCode, count] of counts.entries()) {
        const entry = state.paletteByCode.get(mardCode);
        if (!entry) continue;
        const disp = Core.translateCode(state, mardCode, state.brand);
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
      const disp = Core.translateCode(state, entry.code, state.brand);
      const name = Core.colorLabel(state, entry);
      const bLbl = Core.brandDisplay(state, state.brand);
      els.activeBrushSwatch.style.backgroundColor = entry.hex;
      els.activeBrushCode.textContent = disp;
      els.activeBrushMard.textContent = state.brand !== "MARD" ? `(MARD ${entry.code})` : "";
      els.activeBrushName.textContent = name;
      els.statusBrush.textContent = `${bLbl} ${disp} · ${name}`;
    }

    function refreshBomPanel() {
      const bom = computeLocalBom();
      const isEn = state.lang === "en";
      els.bomBrandBadge.textContent = Core.brandDisplay(state, state.brand);
      const boardTxt = isEn
        ? `${bom.bx * bom.by} ${bom.bx * bom.by === 1 ? "board" : "boards"}`
        : `${bom.bx * bom.by} 块板`;
      els.bomSummarySize.textContent = (isEn || Core.OVERSEAS_BRANDS.has(state.brand))
        ? `${state.width}×${state.height} · ${bom.wIn}×${bom.hIn} in (${bom.wCm}×${bom.hCm}cm)`
        : `${state.width}×${state.height} 格 · ${bom.wCm}×${bom.hCm} cm · ${boardTxt}`;
      els.bomSummaryBeads.textContent = isEn
        ? `${bom.totalBeads} beads (+10%: ${bom.totalSpare}) · ${bom.colorCount} colors`
        : `共 ${bom.totalBeads} 颗 (含备豆 ${bom.totalSpare}) · ${bom.colorCount} 色`;
      els.bomCountTitle.textContent = isEn ? `${bom.colorCount} Colors` : `共 ${bom.colorCount} 色`;
      els.btnClearHighlight.classList.toggle("hidden", !state.highlightCode);

      els.bomList.innerHTML = "";
      const frag = document.createDocumentFragment();
      const hlDisp = state.highlightCode ? Core.translateCode(state, state.highlightCode, state.brand) : null;
      const isOverseas = Core.OVERSEAS_BRANDS.has(state.brand);
      for (const item of bom.items) {
        const row = document.createElement("div");
        const isIsolated = state.highlightCode && (
          state.highlightCode === item.mardCode || (isOverseas && item.displayCode === hlDisp)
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
        frag.appendChild(row);
      }
      els.bomList.appendChild(frag);
    }

    // Event delegation avoids allocating hundreds of row listeners per BOM refresh
    if (els.bomList) {
      els.bomList.addEventListener("click", (e) => {
        const row = e.target.closest(".bom-row[data-mard]");
        if (!row) return;
        const mardCode = row.dataset.mard;
        state.brushCode = mardCode;
        state.highlightCode = state.highlightCode === mardCode ? null : mardCode;
        onHighlightChanged();
      });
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
        const disp = Core.translateCode(state, entry.code, state.brand);
        const tile = document.createElement("button");
        tile.type = "button";
        tile.className = "pal-tile";
        tile.dataset.code = entry.code;
        tile.innerHTML = `
          <span class="pal-tile-swatch" style="background:${entry.hex}"></span>
          <strong>${disp}${state.brand !== "MARD" ? ` · ${entry.code}` : ""}</strong>
          <span>${Core.colorLabel(state, entry)}</span>
        `;
        frag.appendChild(tile);
      }
      els.paletteGrid.appendChild(frag);
    }

    if (els.paletteGrid) {
      els.paletteGrid.addEventListener("click", (e) => {
        const tile = e.target.closest(".pal-tile[data-code]");
        if (!tile) return;
        state.brushCode = tile.dataset.code;
        state.tool = "brush";
        onSyncToolButtons();
        refreshBrushCard();
        onBrushChanged();
        els.paletteModal.classList.add("hidden");
      });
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
        els.btnQuickSpec.textContent = `${Core.brandDisplay(state, state.brand)} · ${state.beadMm}mm · ${state.paperFormat}`;
      }
      if (els.settingsLangSwitcher) {
        for (const b of els.settingsLangSwitcher.querySelectorAll(".seg-btn[data-slang]")) {
          b.classList.toggle("active", b.dataset.slang === state.lang);
        }
      }
      if (els.brandSwitcher) {
        for (const b of els.brandSwitcher.querySelectorAll(".seg-btn[data-brand]")) {
          b.textContent = Core.brandDisplay(state, b.dataset.brand);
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
        .map((b) => `<button type="button" class="preset-chip ${state.onbBrand === b ? "active" : ""}" data-obrand="${b}">${Core.BRAND_LABELS[b][state.lang] || b}</button>`)
        .join("");
    }

    function applyOnboardingAndClose(useDefaults = false) {
      if (!useDefaults) {
        if (state.onbPreset === "cn_mard") {
          state.brand = "MARD"; state.beadMm = 2.6; state.paperFormat = "A4"; state.lang = "zh";
        } else if (state.onbPreset === "overseas") {
          state.brand = state.onbBrand || "PERLER";
          state.beadMm = state.brand === "ARTKAL_C" ? 2.6 : 5.0;
          state.paperFormat = state.brand === "PERLER" ? "LETTER" : "A4";
          state.lang = "en";
        } else {
          state.brand = state.onbBrand || "COCO";
          state.beadMm = 2.6; state.paperFormat = "A4"; state.lang = "zh";
        }
        state.workflow = "offline";
      }
      state.onboarded = true;
      els.onboardingModal.classList.add("hidden");
      onLanguageUpdated(state.lang);
      Core.savePrefs(state, els);
    }

    return {
      computeLocalBom,
      refreshBrushCard,
      refreshBomPanel,
      renderPaletteModal,
      syncWorkflowVisibility,
      syncSettingsWidgets,
      openSettingsTab,
      renderOnboardingSubchips,
      applyOnboardingAndClose,
    };
  }

  window.PindouBomUI = { createBomUiController };
})();
