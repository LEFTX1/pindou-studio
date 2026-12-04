let allDeliveries = window.PINDOU_DELIVERIES || [];
let currentId = allDeliveries[0]?.id || "";
let galleryImages = [];
let lbIndex = 0;
let toastTimer = null;
let matrixState = {};

function showToast(text) {
  const el = document.getElementById("copyToast");
  if (!el) return;
  el.textContent = String(text || "");
  el.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove("show"), 2000);
}

function copyCaseCode(text) {
  const done = () => showToast(`已复制编号：${text}`);
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(text).then(done).catch(() => fallbackCopy(text, done));
  } else {
    fallbackCopy(text, done);
  }
}

function fallbackCopy(text, done) {
  try {
    const ta = document.createElement("textarea");
    ta.value = text;
    ta.style.position = "fixed";
    ta.style.opacity = "0";
    document.body.appendChild(ta);
    ta.select();
    document.execCommand("copy");
    document.body.removeChild(ta);
  } catch (_) {}
  done();
}

function scrollToCase(domId) {
  const card = document.getElementById(domId);
  if (!card) return;
  card.scrollIntoView({ behavior: "smooth", block: "start" });
  card.classList.remove("flash-focus");
  void card.offsetWidth;
  card.classList.add("flash-focus");
  setTimeout(() => card.classList.remove("flash-focus"), 1400);
}

function esc(str) {
  return String(str || "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

function openLightbox(src, cap) {
  lbIndex = Math.max(0, galleryImages.findIndex(x => x.src === src));
  if (lbIndex === -1) {
    galleryImages.push({ src, cap });
    lbIndex = galleryImages.length - 1;
  }
  renderLightbox();
  document.getElementById("lightbox").classList.add("open");
}

function renderLightbox() {
  const item = galleryImages[lbIndex];
  if (!item) return;
  document.getElementById("lbImg").src = item.src;
  document.getElementById("lbCap").textContent = item.cap || "";
}

function stepLightbox(delta) {
  if (!galleryImages.length) return;
  lbIndex = (lbIndex + delta + galleryImages.length) % galleryImages.length;
  renderLightbox();
}

function closeLightbox() {
  document.getElementById("lightbox").classList.remove("open");
}

document.addEventListener("keydown", (e) => {
  const lb = document.getElementById("lightbox");
  if (!lb.classList.contains("open")) return;
  if (e.key === "Escape") closeLightbox();
  if (e.key === "ArrowLeft") stepLightbox(-1);
  if (e.key === "ArrowRight") stepLightbox(1);
});

function toggleCompareMode(idx, mode) {
  const grid = document.getElementById(`grid-${idx}`);
  const slider = document.getElementById(`slider-${idx}`);
  const btnGrid = document.getElementById(`btn-grid-${idx}`);
  const btnSlider = document.getElementById(`btn-slider-${idx}`);
  if (!grid || !slider) return;
  if (mode === "slider") {
    grid.style.display = "none";
    slider.classList.add("visible");
    btnSlider.classList.add("active");
    btnGrid.classList.remove("active");
  } else {
    grid.style.display = "grid";
    slider.classList.remove("visible");
    btnGrid.classList.add("active");
    btnSlider.classList.remove("active");
  }
}

function updateSplit(idx, val) {
  const pct = Math.max(0, Math.min(100, Number(val)));
  const afterLayer = document.getElementById(`ab-after-${idx}`);
  const divider = document.getElementById(`ab-div-${idx}`);
  const handle = document.getElementById(`ab-hnd-${idx}`);
  if (afterLayer) afterLayer.style.clipPath = `inset(0 0 0 ${pct}%)`;
  if (divider) divider.style.left = `${pct}%`;
  if (handle) handle.style.left = `${pct}%`;
}

function imgSlotHtml(kind, badge, src, emptyHint, reviewSlotKey) {
  const slotAttr = reviewSlotKey ? ` data-review-slot="${esc(reviewSlotKey)}"` : "";
  let pickCls = "";
  if (reviewSlotKey && window.PindouReviews) {
    const [rKey, sKind] = reviewSlotKey.split("::slot::");
    const rv = PindouReviews.get(rKey);
    if (rv && rv.verdict === sKind) {
      pickCls = ` picked-${sKind}`;
    }
  }
  const normalizedAttr = reviewSlotKey ? ` data-review-slot="${esc(reviewSlotKey.replace("::slot::", "::"))}"` : slotAttr;
  if (!src) {
    return `
      <div class="img-slot ${kind}${pickCls}"${normalizedAttr}>
        <div class="slot-badge ${kind}"><span>${esc(badge)}</span></div>
        <div class="empty-slot">${esc(emptyHint || "无对照图")}</div>
      </div>`;
  }
  galleryImages.push({ src, cap: badge });
  return `
    <div class="img-slot ${kind}${pickCls}"${normalizedAttr}>
      <div class="slot-badge ${kind}"><span>${esc(badge)}</span><span>🔍</span></div>
      <div class="thumb-wrap" onclick="openLightbox('${esc(src)}', '${esc(badge)}')">
        <img src="${esc(src)}" alt="${esc(badge)}" />
      </div>
    </div>`;
}

function renderSidebar() {
  const box = document.getElementById("versionList");
  box.innerHTML = allDeliveries.map(d => `
    <button class="version-btn ${d.id === currentId ? "active" : ""}" onclick="selectVersion('${esc(d.id)}')">
      <div class="v-top">
        <span class="v-tag">${esc(d.version)} (Build ${esc(d.build)})</span>
        <span class="v-date">${esc(d.date)}</span>
      </div>
      <div class="v-title">${esc(d.title)}</div>
    </button>
  `).join("");
}

function selectVersion(id) {
  currentId = id;
  renderSidebar();
  renderMain();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function getMatrixState(stateKey) {
  if (!matrixState[stateKey]) {
    matrixState[stateKey] = { view: "full", mode: "both" };
  }
  return matrixState[stateKey];
}

function setMatrixView(stateKey, view) {
  const st = getMatrixState(stateKey);
  st.view = view === "crop" ? "crop" : "full";
  const y = window.scrollY;
  renderMain();
  window.scrollTo(0, y);
}

function setMatrixMode(stateKey, mode) {
  const st = getMatrixState(stateKey);
  st.mode = (mode === "after" || mode === "before") ? mode : "both";
  const y = window.scrollY;
  renderMain();
  window.scrollTo(0, y);
}

function renderMatricesHtml(item) {
  const matrices = item.matrices || [];
  if (!matrices.length) return "";
  return matrices.map((m, mIdx) => {
    const mCode = m.code || `M${String(mIdx + 1).padStart(2, "0")}`;
    const fullCode = `${item.id}-#${mCode}`;
    const domId = `case-${item.id}-${mCode}`;
    const st = getMatrixState(fullCode);
    const cols = m.columns || [];
    const rows = m.rows || [];
    const hasCrop = rows.some(r => (r.cells || []).some(c => Boolean(c.afterCropImg || c.beforeCropImg)));
    const activeView = hasCrop ? st.view : "full";
    const phases = st.mode === "after" ? ["after"] : (st.mode === "before" ? ["before"] : ["before", "after"]);

    const headColsHtml = cols.map(c => `<th>${esc(c)}</th>`).join("");
    const bodyHtml = rows.map((row, rIdx) => {
      const refCap = `[#${mCode}] ${row.label || ""} · 参考原图`;
      if (row.refImg) {
        galleryImages.push({ src: row.refImg, cap: refCap });
      }
      return phases.map((phase, pIdx) => {
        const isFirst = pIdx === 0;
        const isLast = pIdx === phases.length - 1;
        const phaseLabel = phase === "before" ? "更新前" : "更新后";
        const refTd = isFirst ? `
          <td class="matrix-ref-td" rowspan="${phases.length}">
            ${row.refImg ? `
              <div class="matrix-cell-top">
                <span class="matrix-size-badge ref">参考原图</span>
                <span>🔍</span>
              </div>
              <div class="matrix-thumb" onclick="openLightbox('${esc(row.refImg)}', '${esc(refCap)}')">
                <img src="${esc(row.refImg)}" alt="${esc(refCap)}" />
              </div>
            ` : `<div class="empty-slot">无参考图</div>`}
          </td>
        ` : "";

        const cellsHtml = cols.map((colTitle, cIdx) => {
          const cell = (row.cells || [])[cIdx] || {};
          const src = activeView === "crop"
            ? (cell[`${phase}CropImg`] || cell[`${phase}Img`] || cell.img || "")
            : (cell[`${phase}Img`] || cell.img || cell[`${phase}CropImg`] || "");
          const sizeText = cell.size || colTitle || "";
          const viewText = activeView === "crop" ? "脸部特写" : "整图视角";
          const cap = `[#${mCode}] ${row.label || ""} · ${sizeText} · ${phaseLabel}（${viewText}）`;
          const rKey = `${item.id}::mat::${mCode}::r${rIdx}::c${cIdx}`;
          if (isFirst && window.PindouReviews) {
            PindouReviews.registerMeta(rKey, {
              versionId: item.id,
              kind: "matrix",
              code: `#${mCode}`,
              domId,
              label: `${row.label || ""} · ${sizeText}`,
              sampleId: row.sampleId || cell.sampleId || ""
            });
          }
          const rv = window.PindouReviews ? PindouReviews.get(rKey) : null;
          const v = rv ? (rv.verdict || "") : "";
          const cellPickCls = (v === phase) ? ` picked-${phase}` : ((v === "tie" || v === "both_bad") ? ` picked-${v}` : "");
          const miniText = phase === "before" ? "前更好" : "后更好";
          const miniBtn = `
            <button
              class="mini-pick ${phase} ${v === phase ? "active" : ""}"
              data-mini-pick="${phase}"
              title="标记为${miniText}"
              onclick="event.stopPropagation(); PindouReviews.setVerdict('${esc(rKey)}', '${phase}')"
            >${miniText}</button>`;
          const stripHtml = (isLast && window.PindouReviews) ? PindouReviews.renderMatrixCellControlsHtml(rKey) : "";

          if (!src) {
            return `<td class="matrix-cell ${phase}${cellPickCls}" data-review-cell="${esc(rKey)}" data-cell-phase="${phase}"><div class="empty-slot">无图</div>${stripHtml}</td>`;
          }
          galleryImages.push({ src, cap });
          return `
            <td class="matrix-cell ${phase}${cellPickCls}" data-review-cell="${esc(rKey)}" data-cell-phase="${phase}">
              <div class="matrix-cell-top">
                <span class="matrix-size-badge ${phase}">${esc(sizeText)}</span>
                <div class="matrix-top-actions">
                  ${miniBtn}
                  <span class="zoom-icon" title="点击下方图片放大" onclick="openLightbox('${esc(src)}', '${esc(cap)}')">🔍</span>
                </div>
              </div>
              <div class="matrix-thumb" onclick="openLightbox('${esc(src)}', '${esc(cap)}')">
                <img src="${esc(src)}" alt="${esc(cap)}" />
              </div>
              ${stripHtml}
            </td>
          `;
        }).join("");

        const eyeTagsHtml = (isFirst && ((Array.isArray(row.eyeTags) && row.eyeTags.length) || row.sourceBadge)) ? `
          <div class="eye-tag-strip">
            ${row.sourceBadge ? `<span class="source-badge ${row.sourceBadge === "real_photo" ? "real" : "synth"}">${row.sourceBadge === "real_photo" ? "📷 真人实拍" : "🤖 拟真生成"}</span>` : ""}
            ${(row.eyeTags || []).map(t => `<span class="eye-tag-pill">${esc(t)}</span>`).join("")}
          </div>
        ` : "";
        return `
          <tr class="${phase}${isLast ? " subject-end" : ""}">
            <th scope="row" class="matrix-row-hdr">
              <div class="matrix-subject-name">${esc(row.label || "")}</div>
              ${isFirst && row.sublabel ? `<div class="matrix-subject-sub">${esc(row.sublabel)}</div>` : ""}
              ${eyeTagsHtml}
              <span class="phase-pill ${phase}">${phaseLabel}</span>
            </th>
            ${refTd}
            ${cellsHtml}
          </tr>
        `;
      }).join("");
    }).join("");

    return `
      <article id="${esc(domId)}" class="compare-card matrix-card" data-case-id="${esc(fullCode)}">
        <div class="compare-hdr">
          <div class="compare-title-row">
            <button class="case-num-pill" title="点击复制短编号 #${esc(mCode)}" onclick="copyCaseCode('#${esc(mCode)}')">#${esc(mCode)}</button>
            <button class="case-full-code" title="点击复制跨版本编号 ${esc(fullCode)}" onclick="copyCaseCode('${esc(fullCode)}')">${esc(fullCode)}</button>
            <div class="compare-title">${esc(m.title)}</div>
          </div>
          <div class="compare-controls">
            ${m.tag ? `<span class="tag-chip">${esc(m.tag)}</span>` : ""}
            ${hasCrop ? `
              <button class="mode-toggle ${activeView === "full" ? "active" : ""}" onclick="setMatrixView('${esc(fullCode)}', 'full')">整图视角</button>
              <button class="mode-toggle ${activeView === "crop" ? "active" : ""}" onclick="setMatrixView('${esc(fullCode)}', 'crop')">脸部特写</button>
            ` : ""}
            <button class="mode-toggle ${st.mode === "both" ? "active" : ""}" onclick="setMatrixMode('${esc(fullCode)}', 'both')">前后双行</button>
            <button class="mode-toggle ${st.mode === "after" ? "active" : ""}" onclick="setMatrixMode('${esc(fullCode)}', 'after')">仅看更新后</button>
            <button class="mode-toggle ${st.mode === "before" ? "active" : ""}" onclick="setMatrixMode('${esc(fullCode)}', 'before')">仅看更新前</button>
          </div>
        </div>
        <div class="matrix-scroll">
          <table class="matrix-table">
            <thead>
              <tr>
                <th>样本 / 阶段</th>
                <th>参考原图</th>
                ${headColsHtml}
              </tr>
            </thead>
            <tbody>${bodyHtml}</tbody>
          </table>
        </div>
        ${m.note ? `<div class="compare-note">${esc(m.note)}</div>` : ""}
      </article>
    `;
  }).join("");
}

function renderMain() {
  const item = allDeliveries.find(d => d.id === currentId) || allDeliveries[0];
  if (!item) return;
  galleryImages = [];

  const matrices = item.matrices || [];
  const comps = item.comparisons || [];
  const matrixJumpPills = matrices.map((m, idx) => {
    const mCode = m.code || `M${String(idx + 1).padStart(2, "0")}`;
    const domId = `case-${item.id}-${mCode}`;
    const shortTitle = String(m.title || "").split(/[·（(]/)[0].trim();
    return `<button class="case-jump-pill" onclick="scrollToCase('${esc(domId)}')"><span class="jp-code">#${esc(mCode)}</span><span>${esc(shortTitle)}</span></button>`;
  }).join("");
  const compJumpPills = comps.map((c, idx) => {
    const caseCode = c.code || String(idx + 1).padStart(2, "0");
    const domId = `case-${item.id}-${caseCode}`;
    const shortTitle = String(c.title || "").split("·")[0].trim();
    return `<button class="case-jump-pill" onclick="scrollToCase('${esc(domId)}')"><span class="jp-code">#${esc(caseCode)}</span><span>${esc(shortTitle)}</span></button>`;
  }).join("");
  const jumpBarHtml = (matrices.length || comps.length) ? `
    <nav class="case-jump-bar" aria-label="案例编号目录">
      <span class="case-jump-label">案例编号直达：</span>
      ${matrixJumpPills}${compJumpPills}
    </nav>
  ` : "";

  const matricesHtml = renderMatricesHtml(item);

  const compHtml = comps.map((c, idx) => {
    const caseCode = c.code || String(idx + 1).padStart(2, "0");
    const fullCode = `${item.id}-#${caseCode}`;
    const domId = `case-${item.id}-${caseCode}`;
    const rKey = `${item.id}::comp::${caseCode}`;
    if (window.PindouReviews) {
      PindouReviews.registerMeta(rKey, {
        versionId: item.id,
        kind: "comparison",
        code: `#${caseCode}`,
        domId,
        label: String(c.title || "").replace(/^#\d+\s*[·:]\s*/, "").slice(0, 36),
        sampleId: c.sampleId || ""
      });
    }
    const cardEyeHtml = ((Array.isArray(c.eyeTags) && c.eyeTags.length) || c.sourceBadge) ? `
      <div class="eye-tag-strip card-level">
        ${c.sourceBadge ? `<span class="source-badge ${c.sourceBadge === "real_photo" ? "real" : "synth"}">${c.sourceBadge === "real_photo" ? "📷 真人实拍" : "🤖 拟真生成"}</span>` : ""}
        ${(c.eyeTags || []).map(t => `<span class="eye-tag-pill">${esc(t)}</span>`).join("")}
      </div>
    ` : "";
    const canSlide = Boolean(c.beforeImg && c.afterImg);
    const colCount = (c.refImg ? 1 : 0) + 1 + 1 + (c.altAfterImg ? 1 : 0);
    const gridClass = colCount >= 4 ? "cols-4" : (colCount === 2 ? "cols-2" : "cols-3");
    const reviewHtml = window.PindouReviews ? PindouReviews.renderCardReviewHtml(rKey) : "";
    return `
      <article id="${esc(domId)}" class="compare-card" data-case-id="${esc(fullCode)}">
        <div class="compare-hdr">
          <div class="compare-title-row">
            <button class="case-num-pill" title="点击复制短编号 #${esc(caseCode)}" onclick="copyCaseCode('#${esc(caseCode)}')">#${esc(caseCode)}</button>
            <button class="case-full-code" title="点击复制跨版本编号 ${esc(fullCode)}" onclick="copyCaseCode('${esc(fullCode)}')">${esc(fullCode)}</button>
            <div class="compare-title">${esc(c.title)}</div>
          </div>
          <div class="compare-controls">
            ${c.tag ? `<span class="tag-chip">${esc(c.tag)}</span>` : ""}
            ${canSlide ? `
              <button id="btn-grid-${idx}" class="mode-toggle active" onclick="toggleCompareMode(${idx}, 'grid')">并排对比</button>
              <button id="btn-slider-${idx}" class="mode-toggle" onclick="toggleCompareMode(${idx}, 'slider')">A/B 滑杆叠放</button>
            ` : ""}
          </div>
        </div>
        ${cardEyeHtml}

        <div id="grid-${idx}" class="compare-grid ${gridClass}">
          ${c.refImg ? imgSlotHtml("ref", `[#${caseCode}] 参考图片`, c.refImg) : ""}
          ${imgSlotHtml("before", `[#${caseCode}] ${c.beforeLabel || "更新前"}`, c.beforeImg, c.beforeLabel, `${rKey}::slot::before`)}
          ${imgSlotHtml("after", `[#${caseCode}] ${c.afterLabel || "更新后"}`, c.afterImg, "", `${rKey}::slot::after`)}
          ${c.altAfterImg ? imgSlotHtml("after", `[#${caseCode}] ${c.altAfterLabel || "更新后 · 备选模式"}`, c.altAfterImg) : ""}
        </div>

        ${canSlide ? `
          <div id="slider-${idx}" class="ab-slider-wrap">
            ${c.refImg ? imgSlotHtml("ref", `[#${caseCode}] 参考图片`, c.refImg) : `<div></div>`}
            <div>
              <div class="ab-stage">
                <img src="${esc(c.beforeImg)}" alt="Before" />
                <div id="ab-after-${idx}" class="ab-after-layer">
                  <img src="${esc(c.afterImg)}" alt="After" />
                </div>
                <div id="ab-div-${idx}" class="ab-divider"></div>
                <div id="ab-hnd-${idx}" class="ab-handle">⇄</div>
              </div>
              <input class="ab-range" type="range" min="0" max="100" value="50" oninput="updateSplit(${idx}, this.value)" />
              <div style="display:flex;justify-content:space-between;gap:16px;font-size:12px;color:var(--ink-muted);margin-top:6px;">
                <span style="flex:1;">← 更新前：${esc(c.beforeLabel)}</span>
                <span style="flex:1;text-align:right;">更新后：${esc(c.afterLabel)} →</span>
              </div>
            </div>
          </div>
        ` : ""}

        ${c.note ? `<div class="compare-note">${esc(c.note)}</div>` : ""}
        ${reviewHtml}
      </article>
    `;
  }).join("");

  const showcaseHtml = (item.showcase && item.showcase.length) ? `
    <div class="section-hdr">
      <h2>新特性真实手机截图留档</h2>
      <span class="section-hint">点击缩略图全屏查看，点击编号胶囊可复制如 #S01</span>
    </div>
    <section class="showcase-grid">
      ${item.showcase.map((s, idx) => {
        const sCode = s.code || `S${String(idx + 1).padStart(2, "0")}`;
        const fullSCode = `${item.id}-#${sCode}`;
        const cap = `[#${sCode}] ${s.title}`;
        galleryImages.push({ src: s.img, cap });
        return `
          <div class="showcase-item" data-case-id="${esc(fullSCode)}" onclick="openLightbox('${esc(s.img)}', '${esc(cap)}')">
            <img src="${esc(s.img)}" alt="${esc(cap)}" />
            <div class="showcase-cap">
              <span class="showcase-code" title="点击复制附图编号 ${esc(fullSCode)}" onclick="event.stopPropagation(); copyCaseCode('${esc(fullSCode)}')">#${esc(sCode)}</span>
              <span>${esc(s.title)}</span>
            </div>
          </div>
        `;
      }).join("")}
    </section>
  ` : "";

  document.getElementById("mainContent").innerHTML = `
    <header class="masthead">
      <div class="masthead-top">
        <div>
          <div class="ver-pill">${esc(item.version)} · Build ${esc(item.build)} · ${esc(item.date)}</div>
          <h1>${esc(item.title)}</h1>
          <div class="meta-row">
            <span>Commit: ${esc(item.commit)}</span>
            <span>•</span>
            <span>${esc(item.apkInfo)}</span>
          </div>
        </div>
        <div class="action-links">
          ${item.pdfUrl ? `<a class="pill-link" href="${esc(item.pdfUrl)}" target="_blank">📄 查看 1:1 A4 PDF 实测样张</a>` : ""}
          ${item.releaseUrl ? `<a class="pill-link primary" href="${esc(item.releaseUrl)}" target="_blank">GitHub Release ↗</a>` : ""}
        </div>
      </div>

      <div class="directions-box">
        <h2>本轮优化方向</h2>
        <ol>
          ${(item.directions || []).map(d => `<li>${esc(d)}</li>`).join("")}
        </ol>
      </div>
    </header>

    <div class="section-hdr">
      <h2>更新前后参考图 vs 拼豆效果对照</h2>
      <span class="section-hint">点击 #01 等编号可一键复制代号，点击任意图片放大细看</span>
    </div>
    ${jumpBarHtml}
    ${matricesHtml}
    ${compHtml}

    ${showcaseHtml}

    <div class="section-hdr">
      <h2>坦诚复盘：我认为的好与不足</h2>
      <span class="section-hint">每轮实测问题沉淀到此，供下一轮算法持续迭代</span>
    </div>
    <section class="critique-grid">
      <div class="critique-card pros">
        <h3>✅ 做得好的地方</h3>
        <ul>${(item.pros || []).map(p => `<li>${esc(p)}</li>`).join("")}</ul>
      </div>
      <div class="critique-card cons">
        <h3>⚠️ 还不够好 / 下一轮待突破</h3>
        <ul>${(item.cons || []).map(c => `<li>${esc(c)}</li>`).join("")}</ul>
      </div>
    </section>
  `;
  if (window.PindouReviews) {
    PindouReviews.renderDock(item.id);
  }
}

async function boot() {
  if (window.PindouReviews) {
    await PindouReviews.init();
  }
  try {
    const res = await fetch("data/deliveries.json", { cache: "no-store" });
    if (res.ok) {
      allDeliveries = await res.json();
      if (!currentId && allDeliveries[0]) currentId = allDeliveries[0].id;
    }
  } catch (_) {}
  renderSidebar();
  renderMain();
}

boot();
