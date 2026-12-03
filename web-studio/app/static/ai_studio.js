(function () {
  let lastAiDataUrl = "";
  let customPromptDirty = false;
  let stage2Seq = 0;

  function init(ctx) {
    const {
      state,
      getEls,
      applyLoadedPattern,
      showToast,
      openSettingsTab,
      fetchWithRetry,
      onAiSourceLoaded,
      onGridDimensionsChanged,
    } = ctx;
    const doFetch = fetchWithRetry || ((url, makeInit) => fetch(url, typeof makeInit === "function" ? makeInit() : makeInit));
    const els = getEls();
    const selStyle = document.getElementById("selAiStyle");
    const rngChibi = document.getElementById("inputChibiLevel");
    const lblChibi = document.getElementById("chibiLevelLabel");
    const selEye = document.getElementById("selAiEye");
    const selContour = document.getElementById("selAiContour");
    const selBg = document.getElementById("selAiBg");
    const txtNotes = document.getElementById("inputAiNotes");
    const txtPrompt = document.getElementById("aiPromptPreview");
    const lblSummary = document.getElementById("aiPromptSummary");
    const btnCopy = document.getElementById("btnCopyAiPrompt");
    const btnImportAi = document.getElementById("btnImportAiImage");
    const fileImportAi = document.getElementById("aiImageFileInput");
    const stage2Box = document.getElementById("aiStage2Box");
    const imgThumb = document.getElementById("aiResultThumb");
    const chkNative = document.getElementById("chkStage2Native");
    const chkStage2Noise = document.getElementById("chkStage2FilterNoise");
    const btnRealign = document.getElementById("btnRealignStage2");
    const simpleStyleGroup = document.getElementById("simpleAiStyleGroup");
    const promptLangGroup = document.getElementById("aiPromptLangGroup");
    const btnQuickPromptSettings = document.getElementById("btnOpenAiPromptSettings");

    const STYLE_EN = {
      faithful_pixel: "Faithful Bead",
      chibi_cute: "Chibi Cute",
      retro_8bit: "Retro 8-bit",
      cel_soft: "Soft Cel",
      sticker_badge: "Charm Sticker",
    };
    const BG_EN = {
      keep_simplified: "Simplified BG",
      pure_white: "Pure White BG",
      pastel_backdrop: "Cream BG",
    };
    let lastApiSummary = "";
    let promptLangPref = "auto";

    function resolvePromptLang() {
      if (promptLangPref === "zh" || promptLangPref === "en") return promptLangPref;
      return state.lang === "en" ? "en" : "zh";
    }

    function getChibiPct() {
      if (!rngChibi || rngChibi.value === "") return 0;
      const n = Number(rngChibi.value);
      return Number.isFinite(n) ? n : 0;
    }

    function syncSimpleStyleCards() {
      if (!simpleStyleGroup || !selStyle) return;
      for (const c of simpleStyleGroup.querySelectorAll(".choice-card[data-aistyle]")) {
        c.classList.toggle("active", c.dataset.aistyle === selStyle.value);
      }
    }

    function updateChibiText() {
      const val = getChibiPct();
      const isEn = state.lang === "en";
      if (lblChibi) {
        lblChibi.textContent = isEn
          ? (val >= 65 ? "Strong Chibi" : val >= 35 ? "Balanced" : "100% Faithful")
          : (val >= 65 ? "强 Q 版萌化" : val >= 35 ? "适度圆润" : "100% 忠实");
      }
    }

    function updateSummaryText() {
      if (!lblSummary) return;
      if (lastApiSummary) {
        lblSummary.textContent = lastApiSummary;
        return;
      }
      const s = STYLE_EN[selStyle?.value || "faithful_pixel"] || "Bead Prompt";
      const b = BG_EN[selBg?.value || "keep_simplified"] || "Simplified BG";
      const w = els.inputWidth.value || "52";
      const h = els.inputHeight.value || "52";
      const c = els.inputMaxColors.value || "20";
      lblSummary.textContent = `${s} · ${w}×${h} · ${c} colors · ${b}`;
    }

    async function refreshAutoPrompt() {
      updateChibiText();
      updateSummaryText();
      syncSimpleStyleCards();
      if (customPromptDirty) return;
      try {
        const fd = new FormData();
        fd.append("target_w", els.inputWidth.value || "52");
        fd.append("target_h", els.inputHeight.value || "52");
        fd.append("max_colors", els.inputMaxColors.value || "36");
        fd.append("style_preset", selStyle?.value || "faithful_pixel");
        fd.append("chibi_level", String(getChibiPct() / 100));
        fd.append("eye_preset", selEye?.value || "natural_optical");
        fd.append("contour_mode", selContour?.value || "soft_tinted");
        fd.append("bg_strategy", selBg?.value || "keep_simplified");
        fd.append("preserve_notes", txtNotes?.value || "");
        fd.append("prompt_lang", resolvePromptLang());
        const resp = await fetch("/api/ai-prompt", { method: "POST", body: fd });
        if (!resp.ok) return;
        const data = await resp.json();
        if (txtPrompt && data.prompt) txtPrompt.value = data.prompt;
        if (data.summary) {
          lastApiSummary = data.summary;
          updateSummaryText();
        }
      } catch (_) {}
    }

    window.PindouAiStudio.refreshLang = () => {
      updateChibiText();
      refreshAutoPrompt();
    };
    window.PindouAiStudio.refreshPrompt = refreshAutoPrompt;

    if (simpleStyleGroup && selStyle) {
      simpleStyleGroup.addEventListener("click", (e) => {
        const card = e.target.closest(".choice-card[data-aistyle]");
        if (!card) return;
        const prevStyle = selStyle.value;
        const nextStyle = card.dataset.aistyle;
        selStyle.value = nextStyle;
        if (nextStyle === "chibi_cute") {
          if (rngChibi) rngChibi.value = "65";
          if (selEye) selEye.value = "sparkling_anime";
          if (prevStyle === "sticker_badge" && selBg) selBg.value = "keep_simplified";
        } else if (nextStyle === "sticker_badge") {
          if (rngChibi) rngChibi.value = "0";
          if (selEye) selEye.value = "natural_optical";
          if (selBg) selBg.value = "pure_white";
        } else {
          if (rngChibi) rngChibi.value = "0";
          if (selEye) selEye.value = "natural_optical";
          if (prevStyle === "sticker_badge" && selBg) selBg.value = "keep_simplified";
        }
        customPromptDirty = false;
        syncSimpleStyleCards();
        refreshAutoPrompt();
      });
    }

    if (promptLangGroup) {
      promptLangGroup.addEventListener("click", (e) => {
        const btn = e.target.closest(".seg-btn[data-plang]");
        if (!btn) return;
        promptLangPref = btn.dataset.plang || "auto";
        for (const b of promptLangGroup.querySelectorAll(".seg-btn[data-plang]")) {
          b.classList.toggle("active", b === btn);
        }
        customPromptDirty = false;
        refreshAutoPrompt();
      });
    }

    if (btnQuickPromptSettings && openSettingsTab) {
      btnQuickPromptSettings.addEventListener("click", () => openSettingsTab("ai"));
    }

    [selStyle, rngChibi, selEye, selContour, selBg, txtNotes, els.inputWidth, els.inputHeight, els.inputMaxColors]
      .filter(Boolean)
      .forEach((el) => el.addEventListener("input", refreshAutoPrompt));

    if (txtPrompt) {
      txtPrompt.addEventListener("input", () => {
        customPromptDirty = true;
      });
    }

    if (btnCopy) {
      btnCopy.addEventListener("click", async () => {
        await refreshAutoPrompt();
        const prompt = (txtPrompt?.value || "").trim();
        if (!prompt) return;
        const isEn = state.lang === "en";
        try {
          await navigator.clipboard.writeText(prompt);
          showToast(isEn
            ? "Prompt copied — paste into Gemini/ChatGPT/Doubao then Ctrl+V or Import back"
            : "提示词已复制：去 Gemini / ChatGPT / 豆包生图后，直接 Ctrl+V 粘贴或点「导入 AI 图并入格」");
        } catch (_) {
          showToast(isEn ? "Open Settings → Prompt Tuning to copy manually" : "可在「设置 → Prompt 定制」中复制完整提示词");
        }
      });
    }

    function notifyAiDimensions() {
      if (!lastAiDataUrl || typeof onAiSourceLoaded !== "function") return;
      const probe = new Image();
      probe.onload = () => {
        if (probe.naturalWidth > 0 && probe.naturalHeight > 0) {
          onAiSourceLoaded({ w: probe.naturalWidth, h: probe.naturalHeight });
        }
      };
      probe.src = lastAiDataUrl;
    }

    function showStage2Result(data, previewDataUrl) {
      lastAiDataUrl = previewDataUrl || lastAiDataUrl;
      if (stage2Box && lastAiDataUrl) {
        stage2Box.classList.remove("hidden");
        if (imgThumb) imgThumb.src = lastAiDataUrl;
      }
      els.inputWidth.value = String(data.width);
      els.inputHeight.value = String(data.height);
      if (typeof onGridDimensionsChanged === "function") onGridDimensionsChanged();
      applyLoadedPattern(data);
    }

    if (btnImportAi && fileImportAi) {
      btnImportAi.addEventListener("click", () => fileImportAi.click());
      fileImportAi.addEventListener("change", (e) => {
        const f = e.target.files[0];
        if (!f) return;
        const reader = new FileReader();
        reader.onload = async () => {
          lastAiDataUrl = reader.result;
          notifyAiDimensions();
          await runStage2Realign();
        };
        reader.readAsDataURL(f);
        e.target.value = "";
      });
    }

    async function runStage2Realign() {
      if (!lastAiDataUrl) return null;
      const mySeq = ++stage2Seq;
      if (btnRealign) btnRealign.disabled = true;
      try {
        const resp = await doFetch("/api/realign-pixel-art", () => {
          const fd = new FormData();
          fd.append("ai_image_data_url", lastAiDataUrl);
          fd.append("use_native_grid", chkNative?.checked ? "true" : "false");
          fd.append("target_w", els.inputWidth.value || "52");
          fd.append("target_h", els.inputHeight.value || "52");
          fd.append("max_colors", els.inputMaxColors.value || "36");
          fd.append("denoise_level", chkStage2Noise?.checked ? "1" : "0");
          fd.append("suppress_green_cast", "true");
          fd.append("remove_bg", selBg?.value === "pure_white" ? "true" : "false");
          fd.append("add_outline", els.chkOutline?.checked ? "true" : "false");
          fd.append("brand", state.brand);
          fd.append("bead_mm", String(state.beadMm));
          fd.append("board_size", String(state.beadMm > 4 ? 29 : 52));
          return { method: "POST", body: fd };
        });
        const data = await resp.json().catch(() => ({}));
        if (mySeq !== stage2Seq) return null;
        if (!resp.ok) throw new Error(data.detail || "对齐失败");
        showStage2Result(data, lastAiDataUrl);
        showToast(state.lang === "en"
          ? `Aligned ${data.width}×${data.height} · ${data.bom.color_count} colors`
          : `对齐完成：${data.width}×${data.height} · ${data.bom.color_count} 色`);
        return data;
      } catch (err) {
        if (mySeq === stage2Seq) showToast(err.message || "对齐失败");
        throw err;
      } finally {
        if (btnRealign && mySeq === stage2Seq) btnRealign.disabled = false;
      }
    }

    async function loadAiFromUrl(urlOrId) {
      const blob = await window.PindouCore.fetchStagedImageBlob(urlOrId);
      lastAiDataUrl = await new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result);
        reader.onerror = () => reject(new Error("Read blob failed"));
        reader.readAsDataURL(blob);
      });
      notifyAiDimensions();
      return runStage2Realign();
    }

    if (btnRealign) btnRealign.addEventListener("click", runStage2Realign);
    window.PindouAiStudio.loadAiFromUrl = loadAiFromUrl;
    window.PindouAiStudio.hasAiImage = () => Boolean(lastAiDataUrl);
    window.PindouAiStudio.realignWithCustomTarget = async () => {
      if (!lastAiDataUrl) return null;
      if (chkNative) chkNative.checked = false;
      return runStage2Realign();
    };
    refreshAutoPrompt();
  }

  window.PindouAiStudio = { init };
})();
