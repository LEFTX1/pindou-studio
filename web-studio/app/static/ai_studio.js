(function () {
  const PROTO_DEFAULTS = {
    gemini_native: {
      baseUrl: "https://generativelanguage.googleapis.com/v1beta",
      model: "gemini-2.5-flash-image",
    },
    openai_images_edit: {
      baseUrl: "https://api.openai.com/v1",
      model: "gpt-image-1",
    },
    openai_chat_image: {
      baseUrl: "https://api.openai.com/v1",
      model: "gemini-2.5-flash-image",
    },
    managed_cloud: {
      baseUrl: "https://api.pindoustudio.example/v1",
      model: "pindou-pixel-pro",
    },
  };

  let lastAiDataUrl = "";
  let customPromptDirty = false;

  function init(ctx) {
    const { state, getEls, applyLoadedPattern, showToast } = ctx;
    const els = getEls();
    const selProto = document.getElementById("selAiProtocol");
    const selStyle = document.getElementById("selAiStyle");
    const rngChibi = document.getElementById("inputChibiLevel");
    const lblChibi = document.getElementById("chibiLevelLabel");
    const selEye = document.getElementById("selAiEye");
    const selContour = document.getElementById("selAiContour");
    const selBg = document.getElementById("selAiBg");
    const txtNotes = document.getElementById("inputAiNotes");
    const txtKey = document.getElementById("inputAiKey");
    const txtBase = document.getElementById("inputAiBaseUrl");
    const txtModel = document.getElementById("inputAiModel");
    const txtPrompt = document.getElementById("aiPromptPreview");
    const lblSummary = document.getElementById("aiPromptSummary");
    const btnCopy = document.getElementById("btnCopyAiPrompt");
    const btnRun = document.getElementById("btnRunAiRedraw");
    const btnImportAi = document.getElementById("btnImportAiImage");
    const fileImportAi = document.getElementById("aiImageFileInput");
    const stage2Box = document.getElementById("aiStage2Box");
    const imgThumb = document.getElementById("aiResultThumb");
    const chkNative = document.getElementById("chkStage2Native");
    const selDenoise = document.getElementById("selStage2Denoise");
    const btnRealign = document.getElementById("btnRealignStage2");

    const STYLE_EN = {
      chibi_cute: "Chibi Cute",
      faithful_pixel: "Faithful Pixel",
      retro_8bit: "Retro 8-bit",
      cel_soft: "Soft Cel",
      sticker_badge: "Charm Sticker",
    };
    const BG_EN = {
      keep_simplified: "Simplified BG",
      pure_white: "Pure White BG",
      pastel_backdrop: "Cream BG",
    };
    let lastZhSummary = "";

    function updateChibiText() {
      const val = Number(rngChibi?.value || 45);
      const isEn = state.lang === "en";
      if (lblChibi) {
        lblChibi.textContent = isEn
          ? (val >= 65 ? "Strong Chibi" : val >= 35 ? "Balanced" : "100% Faithful")
          : (val >= 65 ? "强 Q 版萌化" : val >= 35 ? "适度圆润" : "100% 忠实");
      }
    }

    function updateSummaryText() {
      if (!lblSummary) return;
      if (state.lang === "en") {
        const s = STYLE_EN[selStyle?.value || "chibi_cute"] || "Pixel Redraw";
        const b = BG_EN[selBg?.value || "keep_simplified"] || "Simplified BG";
        const w = els.inputWidth.value || "80";
        const h = els.inputHeight.value || "60";
        const c = els.inputMaxColors.value || "20";
        lblSummary.textContent = `${s} · ${w}×${h} · ${c} colors · ${b}`;
      } else if (lastZhSummary) {
        lblSummary.textContent = lastZhSummary;
      }
    }

    async function refreshAutoPrompt() {
      updateChibiText();
      updateSummaryText();
      if (customPromptDirty) return;
      try {
        const fd = new FormData();
        fd.append("target_w", els.inputWidth.value || "80");
        fd.append("target_h", els.inputHeight.value || "60");
        fd.append("max_colors", els.inputMaxColors.value || "20");
        fd.append("style_preset", selStyle?.value || "chibi_cute");
        fd.append("chibi_level", String((Number(rngChibi?.value || 45)) / 100));
        fd.append("eye_preset", selEye?.value || "sparkling_anime");
        fd.append("contour_mode", selContour?.value || "soft_tinted");
        fd.append("bg_strategy", selBg?.value || "keep_simplified");
        fd.append("preserve_notes", txtNotes?.value || "");
        const resp = await fetch("/api/ai-prompt", { method: "POST", body: fd });
        if (!resp.ok) return;
        const data = await resp.json();
        if (txtPrompt && data.prompt) {
          txtPrompt.value = data.prompt;
          txtPrompt.classList.remove("hidden");
        }
        if (data.summary) {
          lastZhSummary = data.summary;
          updateSummaryText();
        }
      } catch (_) {}
    }

    window.PindouAiStudio.refreshLang = () => {
      updateChibiText();
      updateSummaryText();
    };

    if (selProto) {
      selProto.addEventListener("change", () => {
        const d = PROTO_DEFAULTS[selProto.value];
        if (d) {
          if (txtBase) txtBase.value = d.baseUrl;
          if (txtModel) txtModel.value = d.model;
        }
      });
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
          showToast(isEn ? "Copied AI pixel redraw prompt" : "已复制定制 AI 像素重绘提示词");
        } catch (_) {
          showToast(isEn ? "Prompt updated below — select all to copy" : "提示词已更新到下方文本框，可全选复制");
        }
      });
    }

    function showStage2Result(data, previewDataUrl) {
      lastAiDataUrl = previewDataUrl || lastAiDataUrl;
      if (stage2Box && lastAiDataUrl) {
        stage2Box.classList.remove("hidden");
        if (imgThumb) imgThumb.src = lastAiDataUrl;
      }
      els.inputWidth.value = String(data.width);
      els.inputHeight.value = String(data.height);
      applyLoadedPattern(data);
    }

    if (btnRun) {
      btnRun.addEventListener("click", async () => {
        if (!state.selectedFile) {
          showToast("请先上传原图");
          return;
        }
        btnRun.disabled = true;
        const isEnRun = state.lang === "en";
        btnRun.textContent = isEnRun ? "Generating AI pixel art…" : "AI 重绘像素图中…";
        try {
          const fd = new FormData();
          fd.append("file", state.selectedFile);
          fd.append("target_w", els.inputWidth.value || "80");
          fd.append("target_h", els.inputHeight.value || "60");
          fd.append("max_colors", els.inputMaxColors.value || "20");
          fd.append("remove_bg", (els.chkRemoveBg.checked || selBg?.value === "pure_white") ? "true" : "false");
          fd.append("add_outline", els.chkOutline.checked ? "true" : "false");
          fd.append("denoise_level", selDenoise?.value || "1");
          fd.append("style_preset", selStyle?.value || "chibi_cute");
          fd.append("chibi_level", String((Number(rngChibi?.value || 45)) / 100));
          fd.append("eye_preset", selEye?.value || "sparkling_anime");
          fd.append("contour_mode", selContour?.value || "soft_tinted");
          fd.append("bg_strategy", selBg?.value || "keep_simplified");
          fd.append("preserve_notes", txtNotes?.value || "");
          fd.append("custom_prompt", customPromptDirty ? (txtPrompt?.value || "") : "");
          fd.append("protocol", selProto?.value || "gemini_native");
          fd.append("api_key", txtKey?.value || "");
          fd.append("base_url", txtBase?.value || "");
          fd.append("model", txtModel?.value || "");
          fd.append("brand", state.brand);
          fd.append("bead_mm", String(state.beadMm));
          fd.append("board_size", String(state.beadMm > 4 ? 29 : 52));

          const resp = await fetch("/api/ai-redraw", { method: "POST", body: fd });
          const data = await resp.json().catch(() => ({}));
          if (!resp.ok) throw new Error(data.detail || (isEnRun ? "AI redraw failed" : "AI 重绘请求失败"));
          if (data.prompt && txtPrompt) {
            txtPrompt.value = data.prompt;
            txtPrompt.classList.remove("hidden");
          }
          if (data.status === "prompt_only") {
            showToast(isEnRun
              ? "No API Key: prompt ready below — copy or import AI pixel art for 1:1 align"
              : "未填写 API Key：已生成标定提示词，复制出图后点击「导入 AI 图」即可 1:1 对齐");
            return;
          }
          showStage2Result(data, data.ai_preview_data_url);
          showToast(isEnRun
            ? `AI redraw & grid aligned: ${data.width}×${data.height} (${data.bom.color_count} colors)`
            : `AI 重绘并对齐 ${data.width}×${data.height}（${data.bom.color_count} 色）`);
        } catch (err) {
          showToast(err.message || (isEnRun ? "AI redraw error" : "AI 重绘出错"));
        } finally {
          btnRun.disabled = false;
          btnRun.textContent = state.lang === "en" ? "One-Click AI Pixel Art" : "一键 AI 生成像素图";
        }
      });
    }

    if (btnImportAi && fileImportAi) {
      btnImportAi.addEventListener("click", () => fileImportAi.click());
      fileImportAi.addEventListener("change", (e) => {
        const f = e.target.files[0];
        if (!f) return;
        const reader = new FileReader();
        reader.onload = async () => {
          lastAiDataUrl = reader.result;
          await runStage2Realign();
        };
        reader.readAsDataURL(f);
        e.target.value = "";
      });
    }

    async function runStage2Realign() {
      if (!lastAiDataUrl) {
        showToast("请先生成或导入一张 AI 像素图");
        return;
      }
      if (btnRealign) btnRealign.disabled = true;
      try {
        const fd = new FormData();
        fd.append("ai_image_data_url", lastAiDataUrl);
        fd.append("use_native_grid", chkNative?.checked ? "true" : "false");
        fd.append("target_w", els.inputWidth.value || "80");
        fd.append("target_h", els.inputHeight.value || "60");
        fd.append("max_colors", els.inputMaxColors.value || "20");
        fd.append("denoise_level", selDenoise?.value || "1");
        fd.append("suppress_green_cast", els.chkSuppressGreen.checked ? "true" : "false");
        fd.append("remove_bg", (els.chkRemoveBg.checked || selBg?.value === "pure_white") ? "true" : "false");
        fd.append("add_outline", els.chkOutline.checked ? "true" : "false");
        fd.append("brand", state.brand);
        fd.append("bead_mm", String(state.beadMm));
        fd.append("board_size", String(state.beadMm > 4 ? 29 : 52));
        const resp = await fetch("/api/realign-pixel-art", { method: "POST", body: fd });
        const data = await resp.json().catch(() => ({}));
        if (!resp.ok) throw new Error(data.detail || "重新入格失败");
        showStage2Result(data, lastAiDataUrl);
        showToast(`本地重算完成：${data.width}×${data.height} · ${data.bom.color_count} 色`);
      } catch (err) {
        showToast(err.message || "Stage 2 精调失败");
      } finally {
        if (btnRealign) btnRealign.disabled = false;
      }
    }

    if (btnRealign) btnRealign.addEventListener("click", runStage2Realign);
    refreshAutoPrompt();
  }

  window.PindouAiStudio = { init };
})();
