/* 豆绘工坊 · 高帧率视口裁剪 2D 画布引擎与交互控制器 */
(() => {
  "use strict";

  function createCanvasController(ctxDeps) {
    const { state, els, Core, showToast, onPatternEdited, onSyncToolButtons } = ctxDeps;
    const ctx = els.canvas.getContext("2d");
    let rafHandle = 0;

    function buildBatchedGridPaths(x0, y0, cellPx, cStart, cEnd, rStart, rEnd) {
      const xStartPx = x0 + cStart * cellPx;
      const xEndPx = x0 + cEnd * cellPx;
      const yStartPx = y0 + rStart * cellPx;
      const yEndPx = y0 + rEnd * cellPx;

      const styles = [
        { mod: 10, color: "rgba(35, 31, 29, 0.55)", width: 1.4, cols: [], rows: [] },
        { mod: 5, color: "rgba(35, 31, 29, 0.28)", width: 1.0, cols: [], rows: [] },
        { mod: 1, color: "rgba(35, 31, 29, 0.12)", width: 0.7, cols: [], rows: [] },
      ];

      for (let c = cStart; c <= cEnd; c++) {
        const bucket = c % 10 === 0 ? styles[0] : (c % 5 === 0 ? styles[1] : styles[2]);
        bucket.cols.push(Math.round(x0 + c * cellPx) + 0.5);
      }
      for (let r = rStart; r <= rEnd; r++) {
        const bucket = r % 10 === 0 ? styles[0] : (r % 5 === 0 ? styles[1] : styles[2]);
        bucket.rows.push(Math.round(y0 + r * cellPx) + 0.5);
      }

      for (const s of styles) {
        if (!s.cols.length && !s.rows.length) continue;
        ctx.beginPath();
        for (const x of s.cols) {
          ctx.moveTo(x, yStartPx);
          ctx.lineTo(x, yEndPx);
        }
        for (const y of s.rows) {
          ctx.moveTo(xStartPx, y);
          ctx.lineTo(xEndPx, y);
        }
        ctx.strokeStyle = s.color;
        ctx.lineWidth = s.width;
        ctx.stroke();
      }
    }

    function renderCanvasNow() {
      rafHandle = 0;
      const rect = els.canvasTray.getBoundingClientRect();
      const dpr = window.devicePixelRatio || 1;
      const cw = Math.max(1, Math.floor(rect.width));
      const ch = Math.max(1, Math.floor(rect.height));
      const targetW = Math.floor(cw * dpr);
      const targetH = Math.floor(ch * dpr);
      if (els.canvas.width !== targetW || els.canvas.height !== targetH) {
        els.canvas.width = targetW;
        els.canvas.height = targetH;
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
      if (isBaked) {
        const key = `${state.projectName}:${state.width}x${state.height}:${state.undoStack.length}`;
        if (state.bakedCacheKey === key && state.bakedImg && state.bakedImg.complete) {
          const aspect = state.bakedImg.width / Math.max(1, state.bakedImg.height);
          const drawW = gridW * 1.24;
          const drawH = drawW / aspect;
          ctx.drawImage(state.bakedImg, x0 + (gridW - drawW) / 2, y0 + (gridH - drawH) / 2, drawW, drawH);
        } else {
          if (state.bakedFetchingKey !== key) {
            state.bakedFetchingKey = key;
            const payload = JSON.stringify({ grid: state.grid, title: state.projectName });
            Core.fetchWithRetry(state, "/api/export/baked", () => ({
              method: "POST",
              headers: { "Content-Type": "application/json" },
              body: payload,
            }))
              .then((r) => (r.ok ? r.blob() : null))
              .then((blob) => {
                if (!blob) return;
                const url = URL.createObjectURL(blob);
                const img = new Image();
                img.onload = () => {
                  state.bakedCacheKey = key;
                  state.bakedImg = img;
                  if (state.viewMode === "baked") scheduleRender();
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

      // Drop shadow backing sheet
      ctx.save();
      ctx.fillStyle = "#FFFDF9";
      ctx.shadowColor = "rgba(35, 31, 29, 0.14)";
      ctx.shadowBlur = 18;
      ctx.shadowOffsetY = 5;
      ctx.fillRect(x0, y0, gridW, gridH);
      ctx.restore();

      // Strict viewport clipping bounds
      const rStart = Math.max(0, Math.floor(-y0 / cellPx));
      const rEnd = Math.min(state.height - 1, Math.floor((ch - y0) / cellPx));
      const cStart = Math.max(0, Math.floor(-x0 / cellPx));
      const cEnd = Math.min(state.width - 1, Math.floor((cw - x0) / cellPx));

      const showCodes = state.showCodes && cellPx >= 15;
      const hlDisp = state.highlightCode ? Core.translateCode(state, state.highlightCode, state.brand) : null;
      const isOverseas = Core.OVERSEAS_BRANDS.has(state.brand);
      const hasHighlight = Boolean(state.highlightCode);

      if (showCodes) {
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
      }
      let lastFontSpec = "";
      let lastAlpha = 1.0;

      for (let r = rStart; r <= rEnd; r++) {
        const cy = y0 + r * cellPx;
        const row = state.grid[r];
        for (let c = cStart; c <= cEnd; c++) {
          const cx = x0 + c * cellPx;
          const code = row[c];
          if (!code) {
            if (lastAlpha !== 1.0) { ctx.globalAlpha = 1.0; lastAlpha = 1.0; }
            ctx.fillStyle = (r + c) % 2 === 0 ? "#FAF7F1" : "#F1EBE0";
            ctx.fillRect(cx, cy, cellPx + 0.3, cellPx + 0.3);
            continue;
          }

          const entry = state.paletteByCode.get(code);
          if (!entry) continue;

          const disp = Core.translateCode(state, code, state.brand);
          const isMatchedHl = hasHighlight && (state.highlightCode === code || (isOverseas && disp === hlDisp));
          const alpha = hasHighlight && !isMatchedHl ? 0.14 : 1.0;
          if (alpha !== lastAlpha) {
            ctx.globalAlpha = alpha;
            lastAlpha = alpha;
          }

          ctx.fillStyle = entry.hex;
          ctx.fillRect(cx, cy, cellPx + 0.35, cellPx + 0.35);

          if (showCodes) {
            const ratio = disp.length >= 5 ? 0.20 : (disp.length === 4 ? 0.25 : 0.35);
            const fSize = Math.max(6, Math.floor(cellPx * ratio));
            const fontSpec = `700 ${fSize}px "JetBrains Mono", Consolas, monospace`;
            if (fontSpec !== lastFontSpec) {
              ctx.font = fontSpec;
              lastFontSpec = fontSpec;
            }
            ctx.fillStyle = entry._isLight ? "#1F1C1A" : "#FFFFFF";
            ctx.fillText(disp, cx + cellPx / 2, cy + cellPx / 2);
          }

          if (isMatchedHl) {
            ctx.strokeStyle = "#C95B3C";
            ctx.lineWidth = Math.max(1.2, cellPx * 0.09);
            ctx.strokeRect(cx + 0.5, cy + 0.5, cellPx - 1, cellPx - 1);
          }
        }
      }
      if (lastAlpha !== 1.0) ctx.globalAlpha = 1.0;

      if (state.showGrid && rStart <= rEnd && cStart <= cEnd) {
        buildBatchedGridPaths(x0, y0, cellPx, cStart, cEnd + 1, rStart, rEnd + 1);
      }

      if (cellPx >= 9 && rStart <= rEnd && cStart <= cEnd) {
        ctx.save();
        ctx.font = '600 10px "JetBrains Mono", Consolas, monospace';
        ctx.textBaseline = "middle";
        ctx.fillStyle = "#6B625B";
        const step = cellPx >= 15 ? 1 : 5;
        ctx.textAlign = "center";
        for (let c = cStart; c <= cEnd; c++) {
          if (step > 1 && (c + 1) % 5 !== 0 && c !== 0) continue;
          ctx.fillText(String(c + 1), x0 + (c + 0.5) * cellPx, y0 - 10);
        }
        ctx.textAlign = "right";
        for (let r = rStart; r <= rEnd; r++) {
          if (step > 1 && (r + 1) % 5 !== 0 && r !== 0) continue;
          ctx.fillText(String(r + 1), x0 - 6, y0 + (r + 0.5) * cellPx);
        }
        ctx.restore();
      }

      if (state.hoverCell) {
        const { r, c } = state.hoverCell;
        if (r >= rStart && r <= rEnd && c >= cStart && c <= cEnd) {
          ctx.save();
          ctx.strokeStyle = "#C95B3C";
          ctx.lineWidth = 2;
          ctx.strokeRect(x0 + c * cellPx, y0 + r * cellPx, cellPx, cellPx);
          ctx.restore();
        }
      }
    }

    function scheduleRender() {
      if (!rafHandle) {
        rafHandle = window.requestAnimationFrame(renderCanvasNow);
      }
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
      scheduleRender();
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

    function pushUndoSnapshot() {
      state.undoStack.push(Core.cloneGrid(state.grid));
      if (state.undoStack.length > 60) state.undoStack.shift();
      state.redoStack = [];
      els.btnUndo.disabled = state.undoStack.length === 0;
      els.btnRedo.disabled = state.redoStack.length === 0;
    }

    function applyToolAtCell(r, c, isFirstClick) {
      if (state.tool === "eyedropper") {
        const code = state.grid[r][c];
        if (code) {
          state.brushCode = code;
          state.tool = "brush";
          onSyncToolButtons();
          onPatternEdited({ bomChanged: false });
          showToast(`${Core.brandDisplay(state, state.brand)} ${Core.translateCode(state, code)}`);
        }
        return;
      }

      if (state.tool === "fill") {
        if (!isFirstClick) return;
        const target = state.grid[r][c];
        const replacement = state.brushCode;
        if (target === replacement) return;
        pushUndoSnapshot();
        // O(1) index-pointer BFS avoids O(N) Array.shift on large 240x240 fills
        const q = [[r, c]];
        const seen = new Uint8Array(state.width * state.height);
        seen[r * state.width + c] = 1;
        let head = 0;
        while (head < q.length) {
          const [cr, cc] = q[head++];
          state.grid[cr][cc] = replacement;
          if (cr > 0) {
            const k = (cr - 1) * state.width + cc;
            if (!seen[k] && state.grid[cr - 1][cc] === target) { seen[k] = 1; q.push([cr - 1, cc]); }
          }
          if (cr + 1 < state.height) {
            const k = (cr + 1) * state.width + cc;
            if (!seen[k] && state.grid[cr + 1][cc] === target) { seen[k] = 1; q.push([cr + 1, cc]); }
          }
          if (cc > 0) {
            const k = cr * state.width + (cc - 1);
            if (!seen[k] && state.grid[cr][cc - 1] === target) { seen[k] = 1; q.push([cr, cc - 1]); }
          }
          if (cc + 1 < state.width) {
            const k = cr * state.width + (cc + 1);
            if (!seen[k] && state.grid[cr][cc + 1] === target) { seen[k] = 1; q.push([cr, cc + 1]); }
          }
        }
        onPatternEdited({ bomChanged: true });
        return;
      }

      const nextVal = state.tool === "eraser" ? null : state.brushCode;
      if (state.grid[r][c] === nextVal) return;
      if (!state.strokeChanged) {
        pushUndoSnapshot();
        state.strokeChanged = true;
      }
      state.grid[r][c] = nextVal;
      onPatternEdited({ bomChanged: true });
    }

    function bindCanvasEvents() {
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
          scheduleRender();
          return;
        }
        const cell = cellAtClientPos(e.clientX, e.clientY);
        const prev = state.hoverCell;
        const cellChanged = (!cell && Boolean(prev)) || (Boolean(cell) && (!prev || prev.r !== cell.r || prev.c !== cell.c));

        if (state.isPainting && cell) {
          applyToolAtCell(cell.r, cell.c, false);
        }
        state.hoverCell = cell ? { r: cell.r, c: cell.c } : null;

        if (!cell) {
          if (cellChanged) {
            els.hoverTooltip.classList.add("hidden");
            els.statusCoords.textContent = window.PindouI18n ? window.PindouI18n.t(state.lang, "statusCoordsDefault") : "移入格子查看色号";
            scheduleRender();
          }
          return;
        }

        const tx = Math.min(cell.trayW - (state.showAllBrandsTooltip ? 290 : 210), Math.max(8, cell.x + 14));
        const ty = Math.min(cell.trayH - 64, Math.max(8, cell.y + 14));
        els.hoverTooltip.style.left = `${tx}px`;
        els.hoverTooltip.style.top = `${ty}px`;
        els.hoverTooltip.classList.remove("hidden");

        // Fast skip DOM/canvas rebuild while cursor stays inside same cell
        if (!cellChanged && !state.isPainting) return;

        const code = state.grid[cell.r][cell.c];
        const entry = code ? state.paletteByCode.get(code) : null;
        const isEn = state.lang === "en";
        if (entry) {
          const b = entry.brands || {};
          const cname = Core.colorLabel(state, entry);
          const disp = Core.translateCode(state, code);
          els.statusCoords.textContent = `R${cell.r + 1} C${cell.c + 1} · ${Core.brandDisplay(state, state.brand)} ${disp} (${cname})`;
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
        scheduleRender();
      });

      window.addEventListener("mouseup", () => { state.isPainting = false; state.strokeChanged = false; state.isPanning = false; });
      els.canvas.addEventListener("mouseleave", () => {
        if (state.hoverCell) {
          state.hoverCell = null;
          els.hoverTooltip.classList.add("hidden");
          scheduleRender();
        }
      });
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
        scheduleRender();
      }, { passive: false });
      window.addEventListener("resize", scheduleRender);
    }

    return {
      renderCanvas: scheduleRender,
      fitCanvasToTray,
      bindCanvasEvents,
      pushUndoSnapshot,
    };
  }

  window.PindouCanvas = { createCanvasController };
})();
