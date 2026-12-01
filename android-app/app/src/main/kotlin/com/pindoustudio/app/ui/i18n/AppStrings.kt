package com.pindoustudio.app.ui.i18n

import com.pindoustudio.app.engine.ai.AiApiProtocol
import com.pindoustudio.app.engine.ai.AiBgStrategy
import com.pindoustudio.app.engine.ai.AiContourMode
import com.pindoustudio.app.engine.ai.AiEyeStylePreset
import com.pindoustudio.app.engine.ai.AiPixelStylePreset
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.ConvertMode
import com.pindoustudio.app.model.ConvertStyle
import com.pindoustudio.app.model.PaperFormat
import com.pindoustudio.app.model.PhysicalSpec

/** Centralized bilingual ZH / EN UI copy helper shared across all Android screens and exports. */
internal object AppStrings {
    fun appTitle(isEn: Boolean) = if (isEn) "Bead Studio" else "豆绘工坊"
    fun pegUnit(isEn: Boolean) = if (isEn) "pegs" else "格"
    fun samplesAction(isEn: Boolean) = if (isEn) "Library" else "作品库"
    fun updateAction(isEn: Boolean) = if (isEn) "Update" else "更新"
    fun exportAction(isEn: Boolean) = if (isEn) "Export" else "导出"

    fun menuRename(isEn: Boolean) = if (isEn) "Rename current pattern" else "重命名当前作品"
    fun menuSaveArchive(isEn: Boolean) = if (isEn) "Save to Gallery Portfolio" else "收录到作品馆（存图纸/实物对照）"
    fun menuPaperPrefix(isEn: Boolean, fmt: PaperFormat) =
        if (isEn) "PDF Paper: ${fmt.labelEn} ⇄" else "1:1 打印纸张：${fmt.labelZh} ⇄"

    fun menuExportPng(isEn: Boolean, brand: BeadBrand) =
        if (isEn) "Save ${brand.localizedLabel(true)} Pattern Sheet (PNG)" else "保存 ${brand.label} 施工图到相册 (PNG)"

    fun menuExportBaked(isEn: Boolean, mm: Float) =
        if (isEn) "Save ${mm}mm Melted Preview (JPG)" else "保存 ${mm}mm 熨烫图到相册 (JPG)"

    fun menuExportCsv(isEn: Boolean) =
        if (isEn) "Save 9-Brand BOM Table (CSV)" else "保存 9 品牌对照清单到下载 (CSV)"

    fun menuExportJson(isEn: Boolean) =
        if (isEn) "Export Editable .pindou.json" else "保存 .pindou.json 工程到下载"

    fun menuExportPdf(isEn: Boolean, fmt: PaperFormat) =
        if (isEn) "Export 1:1 True-Scale Mat (${fmt.key} PDF)" else "导出 1:1 真实尺寸垫板 (${fmt.key} PDF)"

    fun menuSharePng(isEn: Boolean) =
        if (isEn) "Share Pattern Sheet PNG…" else "分享施工图给其他应用…"

    fun brandSectionHeader(isEn: Boolean, overseas: Boolean): String = when {
        overseas && isEn -> "International Standards"
        overseas -> "海外主流标准 (Perler / Hama / Artkal)"
        isEn -> "Domestic Standards (CN)"
        else -> "国内通用标准 (MARD 221 主基准)"
    }

    fun formatPhysicalHeadline(spec: PhysicalSpec, isEn: Boolean): String = if (isEn) {
        "${spec.widthIn}×${spec.heightIn} in\n(${spec.widthCm}×${spec.heightCm} cm)"
    } else {
        "${spec.widthCm}×${spec.heightCm} cm\n(${spec.widthIn}×${spec.heightIn}\")"
    }

    fun bomHeaderSummary(spec: PhysicalSpec, isEn: Boolean): String = if (isEn) {
        "9 Global Brands Instant Sync · ${spec.width}×${spec.height} pegs"
    } else {
        "国内外 9 品牌实时转换 · ${spec.width}×${spec.height}格"
    }

    fun routeLabel(r: ConvertPipelineRoute, isEn: Boolean) = if (isEn) r.labelEn else r.label
    fun routeBadge(r: ConvertPipelineRoute, isEn: Boolean) = if (isEn) r.badgeEn else r.badge
    fun protoLabel(p: AiApiProtocol, isEn: Boolean) = if (isEn) p.labelEn else p.label
    fun styleLabel(p: AiPixelStylePreset, isEn: Boolean) = if (isEn) p.labelEn else p.label
    fun styleDesc(p: AiPixelStylePreset, isEn: Boolean) = if (isEn) p.descEn else p.desc
    fun eyeLabel(p: AiEyeStylePreset, isEn: Boolean) = if (isEn) p.labelEn else p.label
    fun contourLabel(p: AiContourMode, isEn: Boolean) = if (isEn) p.labelEn else p.label
    fun bgLabel(p: AiBgStrategy, isEn: Boolean) = if (isEn) p.labelEn else p.label
    fun convModeLabel(m: ConvertMode, isEn: Boolean) = if (isEn) m.labelEn else m.label
    fun convModeDesc(m: ConvertMode, isEn: Boolean) = if (isEn) m.descEn else m.desc
    fun convStyleLabel(s: ConvertStyle, isEn: Boolean) = if (isEn) s.labelEn else s.label
    fun convStyleDesc(s: ConvertStyle, isEn: Boolean) = if (isEn) s.descEn else s.desc

    fun langSwitchedToast(next: AppLanguage): String =
        if (next == AppLanguage.EN) "Switched UI to English · Overseas Perler/Hama ready" else "已切换为简体中文界面"

    fun paperSwitchedToast(fmt: PaperFormat, isEn: Boolean): String =
        if (isEn) "1:1 PDF page size set to ${fmt.labelEn}" else "1:1 打印纸张已切换为 ${fmt.labelZh}"

    fun buildBomClipboardText(
        patternName: String,
        w: Int,
        h: Int,
        bom: com.pindoustudio.app.model.BomSummary,
        isEn: Boolean
    ): String {
        val phys = bom.physical
        return buildList {
            if (isEn) {
                add("[$patternName] ${w}x$h pegs · ${phys.beadMm}mm ≈ ${phys.widthIn}x${phys.heightIn} in (${phys.widthCm}x${phys.heightCm} cm) · ${bom.totalBeads} beads (${bom.colorCount} colors)")
                add("Active Brand: ${bom.brand.localizedLabel(true)}")
            } else {
                add("【$patternName】${w}×${h}格 · ${phys.beadMm}mm 成品约 ${phys.widthCm}×${phys.heightCm}cm (${phys.widthIn}×${phys.heightIn}\") · 共 ${bom.totalBeads} 颗（${bom.colorCount} 色）")
                add("主选品牌：${bom.brand.label}")
            }
            bom.items.forEach { item ->
                val b = item.color.brands
                add("${item.displayCode} (${item.color.localizedName(isEn)}) ×${item.count} [+${item.spareCount}] | MARD:${item.mardCode} Perler:${b["PERLER"].orEmpty()} Hama:${b["HAMA"].orEmpty()} Artkal-C:${b["ARTKAL_C"].orEmpty()} Artkal-S:${b["ARTKAL_S"].orEmpty()} COCO:${b["COCO"].orEmpty()}")
            }
        }.joinToString("\n")
    }
}
