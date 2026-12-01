package com.pindoustudio.app.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pindoustudio.app.data.CraftAchievement
import com.pindoustudio.app.data.PortfolioStats
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.localizedLabel
import com.pindoustudio.app.ui.PindouViewModel
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.ParchmentBg
import com.pindoustudio.app.ui.theme.SageCompletion
import com.pindoustudio.app.ui.theme.SageSoft
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.ui.theme.TerracottaSoft
import kotlin.math.max
import kotlin.math.roundToInt

private fun localizedRankTitle(zhTitle: String, isEn: Boolean): String = if (!isEn) zhTitle else when (zhTitle) {
    "殿堂级拼豆宗师" -> "Grandmaster"
    "全能拼豆师" -> "Master Crafter"
    "高产手作人" -> "Pro Builder"
    "熟练豆匠" -> "Skilled Crafter"
    "入坑豆友" -> "Hobbyist"
    else -> "Bead Novice"
}

private fun localizedAchievement(badge: CraftAchievement, isEn: Boolean): Pair<String, String> = if (!isEn) {
    badge.title to badge.desc
} else when (badge.id) {
    "first_work" -> "First Pattern" to "Archive 1st chart"
    "first_done" -> "First Finish" to "Finish 1st build"
    "kilo_beads" -> "1K Beads" to "Place 1,000 beads"
    "color_hunter" -> "Colorist" to "Use ≥18 shades"
    "photo_album" -> "Archivist" to "Save ≥6 photos"
    "master_5k" -> "5K Master" to "Place 5,000 beads"
    else -> badge.title to badge.desc
}

@Composable
internal fun CraftStatsDashboardCard(
    stats: PortfolioStats,
    brand: BeadBrand,
    viewModel: PindouViewModel,
    isEn: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CraftSurface),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isEn) "My Bead Craft Dashboard" else "我的拼豆战绩统计盘",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = InkCharcoal
                    )
                    Text(
                        if (stats.totalBeads < stats.rankNextGoal) {
                            if (isEn) "${stats.rankNextGoal - stats.totalBeads} beads to next rank" else "距下一称号还差 ${stats.rankNextGoal - stats.totalBeads} 颗豆"
                        } else {
                            if (isEn) "Top Craft Milestone Unlocked!" else "已登顶最高手作里程碑！"
                        },
                        fontSize = 11.5.sp,
                        color = InkMuted
                    )
                }
                Surface(color = TerracottaSoft, shape = RoundedCornerShape(99.dp)) {
                    Text(
                        "★ ${localizedRankTitle(stats.rankTitle, isEn)}",
                        color = TerracottaAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { stats.rankProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = TerracottaAccent,
                trackColor = ParchmentBg
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatKpiBox(
                    label = if (isEn) "Planned / Completed" else "总规划 / 已完工拼豆",
                    value = if (isEn) "${stats.totalBeads} / ${stats.completedBeads}" else "${stats.totalBeads} / ${stats.completedBeads} 颗",
                    modifier = Modifier.weight(1f)
                )
                StatKpiBox(
                    label = if (isEn) "Saved / Finished" else "收录作品 / 已完工",
                    value = if (isEn) "${stats.totalWorks} / ${stats.completedWorks}" else "${stats.totalWorks} / ${stats.completedWorks} 件",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatKpiBox(
                    label = if (isEn) "Area / Bead Chain" else "累计面积 / 豆链总长",
                    value = if (isEn) "${stats.totalAreaCm2}cm² · ${stats.chainMeters}m" else "${stats.totalAreaCm2}cm² · ${stats.chainMeters}米",
                    modifier = Modifier.weight(1f)
                )
                StatKpiBox(
                    label = if (isEn) "Colors / Photos" else "驾驭色号 / 过程图集",
                    value = if (isEn) "${stats.uniqueColorsUsed} shades · ${stats.documentedPhotos}" else "${stats.uniqueColorsUsed} 色 · ${stats.documentedPhotos} 张",
                    modifier = Modifier.weight(1f)
                )
            }

            if (stats.totalBeads > 0L) {
                Surface(
                    color = SageSoft,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, SageCompletion.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEn) "${stats.chainMeters}m bead chain · ≈${stats.equivalentBoards52} 52×52 pegboards"
                            else "排成一排长达 ${stats.chainMeters} 米 · 约占 ${stats.equivalentBoards52} 块 52×52 标准拼板",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SageCompletion
                        )
                    }
                }
            }

            HorizontalDivider(color = HairlineBorder)
            val unlockedCount = stats.achievements.count { it.unlocked }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isEn) "Achievement Badges" else "拼豆成就勋章墙", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = InkCharcoal)
                Text(
                    if (isEn) "Unlocked $unlockedCount / ${stats.achievements.size}" else "已点亮 $unlockedCount / ${stats.achievements.size}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TerracottaAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                stats.achievements.chunked(3).forEach { rowBadges ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowBadges.forEach { badge ->
                            AchievementBadgeTile(badge = badge, isEn = isEn, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (stats.seriesStats.isNotEmpty() && stats.totalBeads > 0L) {
                HorizontalDivider(color = HairlineBorder)
                Text(if (isEn) "Color Fingerprint Ring" else "个人配色指纹环形图", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = InkCharcoal)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 22.dp.toPx()
                            val pad = strokeW / 2f + 2f
                            val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                            var startAngle = -90f
                            val totalSeries = stats.seriesStats.sumOf { it.count }.coerceAtLeast(1L)
                            stats.seriesStats.forEach { s ->
                                val sweep = (s.count.toFloat() / totalSeries) * 360f
                                val rawColor = if (s.sampleArgb == android.graphics.Color.WHITE) Color(0xFFD6CDC0) else Color(s.sampleArgb)
                                drawArc(
                                    color = rawColor,
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - 2.2f).coerceAtLeast(2f),
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = arcSize,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (isEn) "${stats.uniqueColorsUsed}" else "${stats.uniqueColorsUsed}色", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkCharcoal)
                            Text(if (isEn) "Shades" else "配色指纹", fontSize = 9.5.sp, color = InkMuted)
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val totalSeries = stats.seriesStats.sumOf { it.count }.coerceAtLeast(1L)
                        stats.seriesStats.forEach { s ->
                            val pct = ((s.count * 100.0) / totalSeries).roundToInt()
                            val dotCol = if (s.sampleArgb == android.graphics.Color.WHITE) Color(0xFFD6CDC0) else Color(s.sampleArgb)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(dotCol)
                                    )
                                    Text(s.label, fontSize = 11.5.sp, color = InkCharcoal)
                                }
                                Text(
                                    "$pct% (${s.count})",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                }
            }

            if (stats.workBars.isNotEmpty()) {
                HorizontalDivider(color = HairlineBorder)
                Text(if (isEn) "Bead Usage Ranking (Green=Done)" else "作品用豆量排行对比（绿=已完工 · 橙=待拼豆）", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = InkCharcoal)
                val maxWorkBeads = max(1, stats.workBars.maxOf { it.beads })
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    stats.workBars.forEach { wb ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                wb.title,
                                fontSize = 11.sp,
                                color = InkCharcoal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(108.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(ParchmentBg)
                            ) {
                                val frac = (wb.beads.toFloat() / maxWorkBeads).coerceIn(0.08f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (wb.completed) SageCompletion else TerracottaAccent)
                                )
                            }
                            Text(
                                if (isEn) "${wb.beads}" else "${wb.beads}颗",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (wb.completed) SageCompletion else InkCharcoal
                            )
                        }
                    }
                }
            }

            if (stats.topColors.isNotEmpty()) {
                HorizontalDivider(color = HairlineBorder)
                Text(if (isEn) "Top Shades (${brand.localizedLabel(true)})" else "最爱神仙色号排行（${brand.label} 对照）", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = InkCharcoal)
                val maxCnt = max(1, stats.topColors.first().count)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    stats.topColors.take(6).forEach { c ->
                        val dispCode = viewModel.paletteRepo.translateCode(c.mardCode, brand)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(c.argb))
                                    .border(1.dp, HairlineBorder, RoundedCornerShape(4.dp))
                            )
                            Text(
                                dispCode,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.width(46.dp),
                                maxLines = 1
                            )
                            Text(
                                c.nameZh,
                                fontSize = 11.sp,
                                color = InkMuted,
                                modifier = Modifier.width(54.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(ParchmentBg)
                            ) {
                                val frac = (c.count.toFloat() / maxCnt).coerceIn(0.08f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(9.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (c.argb == android.graphics.Color.WHITE) Color(0xFFD2C8BC) else Color(c.argb))
                                )
                            }
                            Text(
                                "${c.count}",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = InkCharcoal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeTile(badge: CraftAchievement, isEn: Boolean = false, modifier: Modifier = Modifier) {
    val (title, desc) = localizedAchievement(badge, isEn)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (badge.unlocked) TerracottaSoft else ParchmentBg,
        border = BorderStroke(1.dp, if (badge.unlocked) TerracottaAccent.copy(alpha = 0.65f) else HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                if (badge.unlocked) "★ $title" else title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (badge.unlocked) TerracottaAccent else InkMuted,
                maxLines = 1
            )
            Text(desc, fontSize = 9.5.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (badge.unlocked) (if (isEn) "Unlocked" else "已解锁") else badge.progressText,
                fontSize = 9.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (badge.unlocked) SageCompletion else InkMuted
            )
        }
    }
}

@Composable
private fun StatKpiBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ParchmentBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, fontSize = 10.5.sp, color = InkMuted, maxLines = 1)
            Text(value, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = InkCharcoal, maxLines = 1)
        }
    }
}
