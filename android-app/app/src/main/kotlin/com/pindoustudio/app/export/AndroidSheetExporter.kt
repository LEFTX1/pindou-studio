package com.pindoustudio.app.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.data.PindouJsonCodec
import com.pindoustudio.app.engine.BakedPhysicsRenderer
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.PaperFormat
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.calcPhysicalSpec
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

object AndroidSheetExporter {

    private fun timestampSuffix(): String =
        SimpleDateFormat("HHmmss", Locale.US).format(Date())

    fun renderSheetBitmap(
        pattern: BeadPattern,
        paletteRepo: PaletteRepository,
        brand: BeadBrand,
        diameter: BeadDiameter,
        lang: AppLanguage = AppLanguage.ZH
    ): Bitmap {
        val isEn = lang == AppLanguage.EN
        val bom = paletteRepo.computeBom(pattern, brand, diameter)
        val phys = bom.physical
        val w = pattern.width
        val h = pattern.height
        val cellPx = if (maxOf(w, h) <= 44) 36 else 28
        val ruler = 34
        val headerH = 88
        val pad = 28
        val gridPxW = w * cellPx
        val gridPxH = h * cellPx

        val colsPerLeg = 2
        val legRows = ceil(bom.items.size.toDouble() / colsPerLeg).toInt().coerceAtLeast(1)
        val legH = 72 + legRows * 38 + 24
        val canvasW = maxOf(880, pad * 2 + ruler * 2 + gridPxW)
        val canvasH = headerH + ruler * 2 + gridPxH + legH + pad

        val bmp = Bitmap.createBitmap(canvasW, canvasH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(249, 246, 240))

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(35, 31, 29)
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(107, 98, 91)
            textSize = 18f
        }
        val sheetTitle = if (isEn) {
            "${pattern.name} · ${brand.localizedLabel(true)} Pattern Sheet"
        } else {
            "${pattern.name} · ${brand.label} 施工图纸"
        }
        val sheetSub = if (isEn) {
            "Grid ${w}×${h} | Beads ${bom.totalBeads} (${bom.colorCount} colors) | ${phys.beadMm}mm ≈ ${phys.widthIn}×${phys.heightIn}\" (${phys.widthCm}×${phys.heightCm}cm) | ${phys.boardSize}×${phys.boardSize} boards: ${phys.boardsX}×${phys.boardsY}"
        } else {
            "规格 ${w}×${h}格 | 实拼 ${bom.totalBeads}颗 (${bom.colorCount}色) | ${phys.beadMm}mm成品 ${phys.widthCm}×${phys.heightCm}cm (${phys.widthIn}×${phys.heightIn}\") | ${phys.boardSize}板 ${phys.boardsX}×${phys.boardsY}块"
        }
        canvas.drawText(sheetTitle, pad.toFloat(), 40f, titlePaint)
        canvas.drawText(sheetSub, pad.toFloat(), 70f, subPaint)

        val gx0 = ((canvasW - gridPxW) / 2f)
        val gy0 = (headerH + ruler).toFloat()

        val fillPaint = Paint()
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = (cellPx * 0.34f).coerceAtLeast(9f)
        }

        for (r in 0 until h) {
            for (c in 0 until w) {
                val x = gx0 + c * cellPx
                val y = gy0 + r * cellPx
                val mard = pattern.get(r, c)
                val entry = paletteRepo.findByMardCode(mard)
                if (entry == null) {
                    fillPaint.color = if ((r + c) % 2 == 0) Color.rgb(248, 245, 239) else Color.rgb(240, 235, 226)
                    canvas.drawRect(x, y, x + cellPx, y + cellPx, fillPaint)
                } else {
                    fillPaint.color = entry.argb
                    canvas.drawRect(x, y, x + cellPx, y + cellPx, fillPaint)
                    val disp = entry.codeFor(brand)
                    cellTextPaint.textSize = (cellPx * when {
                        disp.length >= 5 -> 0.21f
                        disp.length == 4 -> 0.26f
                        else -> 0.34f
                    }).coerceAtLeast(7f)
                    cellTextPaint.color = if (entry.prefersDarkText) Color.rgb(25, 22, 20) else Color.WHITE
                    val fm = cellTextPaint.fontMetrics
                    val cy = y + cellPx / 2f - (fm.ascent + fm.descent) / 2f
                    canvas.drawText(disp, x + cellPx / 2f, cy, cellTextPaint)
                }
            }
        }

        val gridPaint = Paint()
        val boardSpan = phys.boardSize.coerceAtLeast(1)
        for (c in 0..w) {
            val x = gx0 + c * cellPx
            when {
                c > 0 && c < w && c % boardSpan == 0 -> { gridPaint.color = Color.rgb(168, 62, 38); gridPaint.strokeWidth = 3.2f }
                c % 10 == 0 -> { gridPaint.color = Color.rgb(55, 48, 43); gridPaint.strokeWidth = 2.2f }
                c % 5 == 0 -> { gridPaint.color = Color.rgb(125, 115, 106); gridPaint.strokeWidth = 1.4f }
                else -> { gridPaint.color = Color.rgb(205, 196, 186); gridPaint.strokeWidth = 0.8f }
            }
            canvas.drawLine(x, gy0, x, gy0 + gridPxH, gridPaint)
        }
        for (r in 0..h) {
            val y = gy0 + r * cellPx
            when {
                r > 0 && r < h && r % boardSpan == 0 -> { gridPaint.color = Color.rgb(168, 62, 38); gridPaint.strokeWidth = 3.2f }
                r % 10 == 0 -> { gridPaint.color = Color.rgb(55, 48, 43); gridPaint.strokeWidth = 2.2f }
                r % 5 == 0 -> { gridPaint.color = Color.rgb(125, 115, 106); gridPaint.strokeWidth = 1.4f }
                else -> { gridPaint.color = Color.rgb(205, 196, 186); gridPaint.strokeWidth = 0.8f }
            }
            canvas.drawLine(gx0, y, gx0 + gridPxW, y, gridPaint)
        }

        val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(95, 86, 78)
            textSize = 11f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
        for (c in 0 until w) {
            if (w <= 48 || (c + 1) % 2 == 1 || (c + 1) % 5 == 0) {
                canvas.drawText("${c + 1}", gx0 + (c + 0.5f) * cellPx, gy0 - 8f, axisPaint)
            }
        }
        axisPaint.textAlign = Paint.Align.RIGHT
        for (r in 0 until h) {
            if (h <= 48 || (r + 1) % 2 == 1 || (r + 1) % 5 == 0) {
                canvas.drawText("${r + 1}", gx0 - 8f, gy0 + (r + 0.65f) * cellPx, axisPaint)
            }
        }

        val ly0 = gy0 + gridPxH + ruler + 18f
        val legTitle = if (isEn) {
            "${brand.localizedLabel(true)} BOM (incl. +10% spare: ${bom.totalSpareBeads} beads)"
        } else {
            "${brand.label} 采购清单（含10%备豆建议共 ${bom.totalSpareBeads} 颗）"
        }
        canvas.drawText(
            legTitle,
            pad.toFloat(),
            ly0 + 18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(35, 31, 29); textSize = 22f; typeface = Typeface.DEFAULT_BOLD }
        )
        val colW = (canvasW - pad * 2) / colsPerLeg.toFloat()
        val legPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(35, 31, 29); textSize = 18f }
        bom.items.forEachIndexed { idx, item ->
            val col = idx % colsPerLeg
            val row = idx / colsPerLeg
            val ix = pad + col * colW
            val iy = ly0 + 48f + row * 38f
            fillPaint.color = item.color.argb
            canvas.drawRoundRect(RectF(ix, iy - 18f, ix + 24f, iy + 6f), 5f, 5f, fillPaint)
            val mardNote = if (brand != BeadBrand.MARD) " (${item.mardCode})" else ""
            val nameTxt = item.color.localizedName(isEn)
            val countUnit = if (isEn) "${item.count} (+${item.spareCount})" else "×${item.count}颗 (备${item.spareCount})"
            canvas.drawText(
                "${item.displayCode}$mardNote $nameTxt  $countUnit",
                ix + 34f,
                iy,
                legPaint
            )
        }
        return bmp
    }

    fun renderBakedBitmap(
        pattern: BeadPattern,
        paletteRepo: PaletteRepository,
        diameter: BeadDiameter = BeadDiameter.MM_26,
        lang: AppLanguage = AppLanguage.ZH
    ): Bitmap {
        val isEn = lang == AppLanguage.EN
        val rendered = BakedPhysicsRenderer.render(
            pattern = pattern,
            paletteRepo = paletteRepo,
            maxCanvasPx = 1080
        )
        val out = Bitmap.createBitmap(rendered.width, rendered.height + 42, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.rgb(229, 220, 208))
        canvas.drawBitmap(rendered, 0f, 0f, null)
        rendered.recycle()

        val phys = calcPhysicalSpec(pattern.width, pattern.height, diameter)
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(107, 98, 91)
            textSize = 20f
            textAlign = Paint.Align.CENTER
        }
        val tag = if (isEn) {
            "${pattern.name} · ${diameter.shortLabel} approx ${phys.widthIn}×${phys.heightIn} in (${phys.widthCm}×${phys.heightCm} cm)"
        } else {
            "${pattern.name} · ${diameter.shortLabel} 成品实寸约 ${phys.widthCm}×${phys.heightCm} cm"
        }
        canvas.drawText(tag, out.width / 2f, out.height - 16f, capPaint)
        return out
    }

    private fun saveBitmapToGallery(
        context: Context,
        bmp: Bitmap,
        filename: String,
        mimeType: String,
        format: Bitmap.CompressFormat,
        quality: Int
    ): String {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/豆绘工坊")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("无法写入系统相册")
            resolver.openOutputStream(uri)?.use { os ->
                if (!bmp.compress(format, quality, os)) error("图片编码失败")
            } ?: error("无法打开相册输出流")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return "Pictures/豆绘工坊/$filename"
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "豆绘工坊").apply { mkdirs() }
            val outFile = File(dir, filename)
            FileOutputStream(outFile).use { os -> bmp.compress(format, quality, os) }
            MediaScannerConnection.scanFile(context, arrayOf(outFile.absolutePath), arrayOf(mimeType), null)
            return "Pictures/豆绘工坊/$filename"
        }
    }

    private fun saveBytesToDownloads(
        context: Context,
        bytes: ByteArray,
        filename: String,
        mimeType: String
    ): String {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, filename)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/豆绘工坊")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("无法写入系统下载目录")
            resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("无法打开下载输出流")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return "Download/豆绘工坊/$filename"
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "豆绘工坊").apply { mkdirs() }
            val outFile = File(dir, filename)
            outFile.writeBytes(bytes)
            MediaScannerConnection.scanFile(context, arrayOf(outFile.absolutePath), arrayOf(mimeType), null)
            return "Download/豆绘工坊/$filename"
        }
    }

    fun exportPngToGallery(
        context: Context,
        pattern: BeadPattern,
        repo: PaletteRepository,
        brand: BeadBrand,
        diameter: BeadDiameter,
        lang: AppLanguage = AppLanguage.ZH
    ): String {
        val bmp = renderSheetBitmap(pattern, repo, brand, diameter, lang)
        val tag = if (lang == AppLanguage.EN) "Sheet" else "施工图"
        val filename = "${pattern.name}_${brand.key}_${tag}_${timestampSuffix()}.png"
        return try {
            saveBitmapToGallery(context, bmp, filename, "image/png", Bitmap.CompressFormat.PNG, 100)
        } finally {
            bmp.recycle()
        }
    }

    fun exportBakedJpgToGallery(
        context: Context,
        pattern: BeadPattern,
        repo: PaletteRepository,
        diameter: BeadDiameter = BeadDiameter.MM_26,
        lang: AppLanguage = AppLanguage.ZH
    ): String {
        val bmp = renderBakedBitmap(pattern, repo, diameter, lang)
        val tag = if (lang == AppLanguage.EN) "Baked" else "成品效果图"
        val filename = "${pattern.name}_${tag}_${timestampSuffix()}.jpg"
        return try {
            saveBitmapToGallery(context, bmp, filename, "image/jpeg", Bitmap.CompressFormat.JPEG, 95)
        } finally {
            bmp.recycle()
        }
    }

    fun sharePng(
        context: Context,
        pattern: BeadPattern,
        repo: PaletteRepository,
        brand: BeadBrand,
        diameter: BeadDiameter,
        lang: AppLanguage = AppLanguage.ZH
    ): String {
        val bmp = renderSheetBitmap(pattern, repo, brand, diameter, lang)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "${pattern.name}_${brand.key}_sheet.png")
        FileOutputStream(file).use { fos -> bmp.compress(Bitmap.CompressFormat.PNG, 100, fos) }
        bmp.recycle()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooserTitle = if (lang == AppLanguage.EN) "Share Bead Pattern Sheet" else "分享拼豆施工图"
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        return file.name
    }

    fun exportCsvToDownloads(
        context: Context,
        pattern: BeadPattern,
        repo: PaletteRepository,
        brand: BeadBrand,
        diameter: BeadDiameter,
        lang: AppLanguage = AppLanguage.ZH
    ): String {
        val isEn = lang == AppLanguage.EN
        val bom = repo.computeBom(pattern, brand, diameter)
        val sb = StringBuilder("\uFEFF")
        if (isEn) {
            sb.appendLine("Active(${brand.key}),MARD,Series,English Name,Chinese Name,HEX,Count,Spare +10%,MARD,COCO,Manman,Panpan,Mixiaowo,Perler,Hama,Artkal-C,Artkal-S")
        } else {
            sb.appendLine("当前品牌(${brand.key})色号,MARD基准色号,色系,中文色名,英文色名,HEX,实拼颗数,建议采购含10%备豆,MARD,COCO,漫漫,盼盼,咪小窝,Perler,Hama,Artkal-C,Artkal-S")
        }
        for (item in bom.items) {
            val b = item.color.brands
            sb.appendLine(
                listOf(
                    item.displayCode,
                    item.mardCode,
                    item.color.series,
                    if (isEn) item.color.localizedName(true) else item.color.nameZh,
                    if (isEn) item.color.nameZh else item.color.nameEn,
                    item.color.hex,
                    item.count,
                    item.spareCount,
                    b["MARD"].orEmpty(),
                    b["COCO"].orEmpty(),
                    b["漫漫"].orEmpty(),
                    b["盼盼"].orEmpty(),
                    b["咪小窝"].orEmpty(),
                    b["PERLER"].orEmpty(),
                    b["HAMA"].orEmpty(),
                    b["ARTKAL_C"].orEmpty(),
                    b["ARTKAL_S"].orEmpty()
                ).joinToString(",")
            )
        }
        val tag = if (isEn) "MultiBrand_BOM" else "多品牌采购清单"
        val filename = "${pattern.name}_${brand.key}_${tag}_${timestampSuffix()}.csv"
        return saveBytesToDownloads(context, sb.toString().toByteArray(Charsets.UTF_8), filename, "text/csv")
    }

    fun exportPindouJsonToDownloads(
        context: Context,
        pattern: BeadPattern,
        repo: PaletteRepository
    ): String {
        val json = PindouJsonCodec.encode(pattern, repo)
        val filename = "${pattern.name}_${timestampSuffix()}.pindou.json"
        return saveBytesToDownloads(context, json.toByteArray(Charsets.UTF_8), filename, "application/json")
    }

    /**
     * 导出 1:1 真实物理尺寸可打印 PDF 垫板图纸（支持 A4 与美规 US Letter；100% 原比例打印后可将透明拼豆板压在图纸上透视对齐）。
     */
    fun export1To1PdfToDownloads(
        context: Context,
        pattern: BeadPattern,
        repo: PaletteRepository,
        brand: BeadBrand,
        diameter: BeadDiameter,
        lang: AppLanguage = AppLanguage.ZH,
        paperFormat: PaperFormat = PaperFormat.A4
    ): String {
        val isEn = lang == AppLanguage.EN
        val bom = repo.computeBom(pattern, brand, diameter)
        val ptPerMm = 72f / 25.4f
        val pitchPt = diameter.mm * ptPerMm
        val pageW = paperFormat.widthPt
        val pageH = paperFormat.heightPt
        val marginPt = 28f
        val headerPt = 44f
        val availW = pageW - marginPt * 2f
        val availH = pageH - marginPt * 2f - headerPt

        val colsPerPage = (availW / pitchPt).toInt().coerceAtLeast(10)
        val rowsPerPage = (availH / pitchPt).toInt().coerceAtLeast(10)
        val pagesX = ceil(pattern.width.toDouble() / colsPerPage).toInt().coerceAtLeast(1)
        val pagesY = ceil(pattern.height.toDouble() / rowsPerPage).toInt().coerceAtLeast(1)

        val doc = PdfDocument()
        val fillPaint = Paint()
        val gridPaint = Paint()
        val boardLinePaint = Paint().apply {
            color = Color.rgb(201, 90, 58)
            strokeWidth = 1.4f
            style = Paint.Style.STROKE
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(5f, 3f), 0f)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(35, 31, 29)
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(107, 98, 91)
            textSize = 8.5f
        }
        val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
            textSize = (pitchPt * 0.34f).coerceIn(2.6f, 6.2f)
        }

        val boardSize = diameter.boardSize
        var pageNum = 0
        for (py in 0 until pagesY) {
            for (px in 0 until pagesX) {
                pageNum++
                val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                val c0 = px * colsPerPage
                val c1 = minOf(pattern.width, c0 + colsPerPage)
                val r0 = py * rowsPerPage
                val r1 = minOf(pattern.height, r0 + rowsPerPage)

                val titleStr = if (isEn) {
                    "${pattern.name} · 1:1 True-Scale Mat (${diameter.shortLabel} / ${brand.localizedLabel(true)} / ${paperFormat.key}) [Tile ${py + 1}-${px + 1}]"
                } else {
                    "${pattern.name} · 1:1 真尺寸打印垫板 (${diameter.shortLabel} / ${brand.label} / ${paperFormat.key}) [分块 ${py + 1}-${px + 1}]"
                }
                val subStr = if (isEn) {
                    "Print at 100% Actual Size (no fit-to-page) · Rows ${r0 + 1}-${r1}, Cols ${c0 + 1}-${c1} · Orange dashed = ${boardSize}x${boardSize} pegboard seam"
                } else {
                    "打印请选「100% 原比例/实际大小」· 当前覆盖 第${r0 + 1}~${r1}行 / 第${c0 + 1}~${c1}列 · 橙色虚线为 ${boardSize}×${boardSize} 拼板接缝"
                }
                canvas.drawText(titleStr, marginPt, marginPt + 10f, titlePaint)
                canvas.drawText(subStr, marginPt, marginPt + 24f, subPaint)

                val gx0 = marginPt
                val gy0 = marginPt + headerPt
                val spanW = (c1 - c0) * pitchPt
                val spanH = (r1 - r0) * pitchPt

                for (r in r0 until r1) {
                    val y = gy0 + (r - r0) * pitchPt
                    for (c in c0 until c1) {
                        val x = gx0 + (c - c0) * pitchPt
                        val mard = pattern.get(r, c) ?: continue
                        val entry = repo.findByMardCode(mard) ?: continue
                        fillPaint.color = entry.argb
                        canvas.drawRect(x, y, x + pitchPt, y + pitchPt, fillPaint)
                        val disp = entry.codeFor(brand)
                        codePaint.textSize = (pitchPt * when {
                            disp.length >= 5 -> 0.21f
                            disp.length == 4 -> 0.26f
                            else -> 0.34f
                        }).coerceIn(2.2f, 6.2f)
                        codePaint.color = if (entry.luminance > 142) Color.rgb(25, 22, 20) else Color.WHITE
                        val fm = codePaint.fontMetrics
                        val cy = y + pitchPt / 2f - (fm.ascent + fm.descent) / 2f
                        canvas.drawText(disp, x + pitchPt / 2f, cy, codePaint)
                    }
                }

                for (c in c0..c1) {
                    val x = gx0 + (c - c0) * pitchPt
                    when {
                        c > 0 && c < pattern.width && c % boardSize == 0 ->
                            canvas.drawLine(x, gy0, x, gy0 + spanH, boardLinePaint)
                        c % 10 == 0 -> {
                            gridPaint.color = Color.rgb(65, 58, 53)
                            gridPaint.strokeWidth = 0.8f
                            canvas.drawLine(x, gy0, x, gy0 + spanH, gridPaint)
                        }
                        else -> {
                            gridPaint.color = Color.rgb(210, 204, 198)
                            gridPaint.strokeWidth = 0.35f
                            canvas.drawLine(x, gy0, x, gy0 + spanH, gridPaint)
                        }
                    }
                }
                for (r in r0..r1) {
                    val y = gy0 + (r - r0) * pitchPt
                    when {
                        r > 0 && r < pattern.height && r % boardSize == 0 ->
                            canvas.drawLine(gx0, y, gx0 + spanW, y, boardLinePaint)
                        r % 10 == 0 -> {
                            gridPaint.color = Color.rgb(65, 58, 53)
                            gridPaint.strokeWidth = 0.8f
                            canvas.drawLine(gx0, y, gx0 + spanW, y, gridPaint)
                        }
                        else -> {
                            gridPaint.color = Color.rgb(210, 204, 198)
                            gridPaint.strokeWidth = 0.35f
                            canvas.drawLine(gx0, y, gx0 + spanW, y, gridPaint)
                        }
                    }
                }

                // 1cm / 2cm 物理验证校准尺，确保打印店没有误开“缩放适应页面”
                val calY = minOf(pageH - 12f, gy0 + spanH + 14f)
                val twoCmPt = 20f * ptPerMm
                gridPaint.color = Color.rgb(35, 31, 29)
                gridPaint.strokeWidth = 0.9f
                canvas.drawLine(gx0, calY, gx0 + twoCmPt, calY, gridPaint)
                canvas.drawLine(gx0, calY - 3f, gx0, calY + 3f, gridPaint)
                canvas.drawLine(gx0 + twoCmPt, calY - 3f, gx0 + twoCmPt, calY + 3f, gridPaint)
                canvas.drawText(
                    if (isEn) {
                        "2.0 cm Scale Ruler (verify 20mm with physical ruler = 1:1 true scale) · Total ${bom.totalBeads} beads"
                    } else {
                        "2.0 cm 打印校准尺（实量等于 2cm 即严丝合缝） · 共 ${bom.totalBeads} 颗"
                    },
                    gx0 + twoCmPt + 6f,
                    calY + 3f,
                    subPaint
                )

                doc.finishPage(page)
            }
        }

        val bos = java.io.ByteArrayOutputStream()
        doc.writeTo(bos)
        doc.close()
        val tag = if (isEn) "TrueScaleMat" else "1比1真尺寸打印垫板"
        val filename = "${pattern.name}_${tag}_${paperFormat.key}_${diameter.shortLabel}_${timestampSuffix()}.pdf"
        return saveBytesToDownloads(context, bos.toByteArray(), filename, "application/pdf")
    }
}
