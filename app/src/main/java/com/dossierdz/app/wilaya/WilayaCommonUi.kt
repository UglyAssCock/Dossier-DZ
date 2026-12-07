package com.dossierdz.app.wilaya

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.components.openExternalUrl
import com.dossierdz.app.ui.theme.DzCrimsonRed
import com.dossierdz.app.ui.theme.DzForestGreen
import kotlin.math.hypot

fun dialPhoneNumber(context: Context, phoneNumber: String) {
    val cleaned = phoneNumber.filter { it.isDigit() || it == '+' }
    if (cleaned.isBlank()) return
    runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "تعذّر فتح تطبيق الهاتف على هذا الجهاز", Toast.LENGTH_SHORT).show()
    }
}

fun openInGoogleMaps(context: Context, lat: Double?, lon: Double?, labelQueryAr: String) {
    val encodedQuery = Uri.encode(labelQueryAr)
    val uriString = if (lat != null && lon != null && labelQueryAr.isNotBlank()) {
        "https://www.google.com/maps/search/?api=1&query=$encodedQuery"
    } else if (lat != null && lon != null) {
        "https://www.google.com/maps/search/?api=1&query=$lat,$lon"
    } else {
        "https://www.google.com/maps/search/?api=1&query=$encodedQuery"
    }
    openExternalUrl(context, uriString, "تعذّر فتح خرائط Google")
}

fun openGoogleMapsDirections(context: Context, destLat: Double?, destLon: Double?, destQueryAr: String) {
    val destination = if (destLat != null && destLon != null) {
        "$destLat,$destLon"
    } else {
        Uri.encode(destQueryAr)
    }
    val url = "https://www.google.com/maps/dir/?api=1&destination=$destination"
    openExternalUrl(context, url, "تعذّر فتح الاتجاهات في خرائط Google")
}

/**
 * Interactive coordinate map of all 58 Algerian Wilayas allowing tap-to-select any Wilaya pin
 * and highlighting user reference coordinates and selected Wilaya.
 */
@Composable
fun AlgeriaInteractiveMapCanvas(
    wilayas: List<WilayaFullProfile>,
    selectedWilayaCode: String?,
    userLat: Double?,
    userLon: Double?,
    onSelectWilaya: (WilayaFullProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val minLat = 18.8
    val maxLat = 37.3
    val minLon = -8.8
    val maxLon = 12.2

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEAF4EE)
        ),
        border = BorderStroke(1.dp, DzForestGreen.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "خريطة الولايات الجزائرية التفاعلية (اضغط على أي نقطة لاختيار الولاية)",
                style = MaterialTheme.typography.labelMedium,
                color = DzForestGreen,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .pointerInput(wilayas) {
                        detectTapGestures { tapOffset ->
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val nearest = wilayas.minByOrNull { wilaya ->
                                val x = ((wilaya.longitude - minLon) / (maxLon - minLon)).toFloat() * w
                                val y = (1f - ((wilaya.latitude - minLat) / (maxLat - minLat)).toFloat()) * h
                                hypot(tapOffset.x - x, tapOffset.y - y)
                            }
                            if (nearest != null) {
                                onSelectWilaya(nearest)
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                fun project(lat: Double, lon: Double): Offset {
                    val x = ((lon - minLon) / (maxLon - minLon)).toFloat() * w
                    val y = (1f - ((lat - minLat) / (maxLat - minLat)).toFloat()) * h
                    return Offset(x.coerceIn(10f, w - 10f), y.coerceIn(10f, h - 10f))
                }

                // Simplified Algeria geographic polygon outline
                val outlinePts = listOf(
                    35.1 to -2.2, 35.7 to -0.6, 36.8 to 3.0, 36.9 to 8.3,
                    34.5 to 8.3, 30.2 to 9.5, 23.5 to 11.9, 19.0 to 5.8,
                    21.2 to 1.0, 27.3 to -8.6, 28.9 to -8.6, 30.5 to -3.8,
                    32.1 to -1.2, 35.1 to -2.2
                )
                val borderPath = Path().apply {
                    outlinePts.forEachIndexed { index, (lat, lon) ->
                        val p = project(lat, lon)
                        if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                    }
                    close()
                }
                drawPath(path = borderPath, color = Color(0xFFD2EBD9))
                drawPath(path = borderPath, color = DzForestGreen, style = Stroke(width = 3f))

                // Plot all 58 Wilayas
                wilayas.forEach { wilaya ->
                    val pt = project(wilaya.latitude, wilaya.longitude)
                    val isSelected = wilaya.code == selectedWilayaCode
                    drawCircle(
                        color = if (isSelected) DzCrimsonRed else DzForestGreen,
                        radius = if (isSelected) 13f else 6.5f,
                        center = pt
                    )
                    if (isSelected) {
                        drawCircle(
                            color = Color.White,
                            radius = 5f,
                            center = pt
                        )
                    }
                }

                // Plot user/reference location ring
                if (userLat != null && userLon != null) {
                    val uPt = project(userLat, userLon)
                    drawCircle(
                        color = Color(0xFF2563EB),
                        radius = 16f,
                        center = uPt,
                        style = Stroke(width = 3.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun FacilityDirectoryCard(
    entry: DirectoryFacilityEntry,
    wilayaNameAr: String,
    distanceKm: Int? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (entry.verified) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (entry.verified) Icons.Outlined.Verified else Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = if (entry.verified) DzForestGreen else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (entry.verified) "معلومات موثّقة • ${entry.subcategory}" else "سجل غير موثّق رسمياً • ${entry.subcategory}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (entry.verified) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row {
                    if (onEdit != null) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "تعديل",
                                tint = DzForestGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف",
                                tint = DzCrimsonRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            if (entry.description.isNotBlank()) {
                Text(
                    text = entry.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (entry.photoUri.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = DzForestGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "صورة مرفقة محلياً",
                        style = MaterialTheme.typography.labelMedium,
                        color = DzForestGreen
                    )
                }
            }

            InfoLineAr(
                icon = Icons.Outlined.LocationOn,
                label = "العنوان",
                value = entry.address.ifBlank { "العنوان التفصيلي قيد التحديث — ولاية $wilayaNameAr" }
            )

            if (distanceKm != null) {
                Text(
                    text = "المسافة التقريبية من موقعك المحدد: $distanceKm كم",
                    style = MaterialTheme.typography.labelMedium,
                    color = DzForestGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            InfoLineAr(
                icon = Icons.Outlined.Call,
                label = "رقم الهاتف",
                value = entry.phone.ifBlank { "غير مدرج حالياً (لم يتم عرض رقم غير موثق)" }
            )

            if (entry.email.isNotBlank()) {
                InfoLineAr(
                    icon = Icons.Outlined.Email,
                    label = "البريد الإلكتروني",
                    value = entry.email
                )
            }

            InfoLineAr(
                icon = Icons.Outlined.Schedule,
                label = "ساعات العمل / الزيارة",
                value = entry.hours.ifBlank { "الأحد - الخميس: 08:00 - 16:30 (أو حسب التوقيت المحلي)" }
            )

            if (entry.routesInfo.isNotBlank()) {
                Text(
                    text = "الخطوط والمسارات: ${entry.routesInfo}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (entry.entryFee.isNotBlank()) {
                Text(
                    text = "أسعار الدخول: ${entry.entryFee}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "آخر تحديث: ${entry.updatedAt}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (entry.phone.isNotBlank()) {
                    Button(
                        onClick = { dialPhoneNumber(context, entry.phone) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                    ) {
                        Icon(imageVector = Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "اتصال")
                    }
                }

                FilledTonalButton(
                    onClick = {
                        openInGoogleMaps(
                            context = context,
                            lat = entry.lat,
                            lon = entry.lon,
                            labelQueryAr = "${entry.name} ولاية $wilayaNameAr الجزائر"
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(imageVector = Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "الخريطة")
                }

                OutlinedButton(
                    onClick = {
                        openGoogleMapsDirections(
                            context = context,
                            destLat = entry.lat,
                            destLon = entry.lon,
                            destQueryAr = "${entry.name} ولاية $wilayaNameAr الجزائر"
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(imageVector = Icons.Outlined.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "الاتجاهات")
                }
            }

            if (entry.website.isNotBlank()) {
                OutlinedButton(
                    onClick = { openExternalUrl(context, entry.website, "تعذّر فتح الموقع الرسمي") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(imageVector = Icons.Outlined.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "الموقع الرسمي")
                }
            }
        }
    }
}

@Composable
private fun InfoLineAr(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DzForestGreen,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Section 7: Emergency Services Screen (أرقام الطوارئ ومصالح المناوبة)
 */
@Composable
fun EmergencyDirectoryView(
    emergencyNumbers: List<EmergencyNumberEntry>,
    referenceWilayaNameAr: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val localDutyServices = listOf(
        "الاستعجالات الطبية" to "مصلحة الاستعجالات الطبية مستشفى $referenceWilayaNameAr",
        "المستشفيات المناوبة" to "مستشفى عمومي $referenceWilayaNameAr",
        "الصيدليات المناوبة" to "صيدلية مناوبة $referenceWilayaNameAr",
        "مراكز مكافحة الحرائق" to "وحدة الحماية المدنية $referenceWilayaNameAr",
        "مصالح التبليغ عن المخاطر" to "الأمن الوطني أو الحماية المدنية $referenceWilayaNameAr",
        "مصالح الحراسة الطبية" to "عيادة متعددة الخدمات حراسة طبية $referenceWilayaNameAr"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        DzGreenHeaderBar(
            title = "أرقام ومصالح الطوارئ",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "الأرقام الوطنية الموثّقة للطوارئ والنجدة (اتصال مباشر)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }

            items(items = emergencyNumbers, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, DzCrimsonRed.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DzCrimsonRed.copy(alpha = 0.12f),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = item.number,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DzCrimsonRed,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { dialPhoneNumber(context, item.number) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                        ) {
                            Icon(imageVector = Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "اتصال")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "مصالح المناوبة والاستعجالات المحلية ($referenceWilayaNameAr)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }

            items(items = localDutyServices, key = { it.first }) { (title, mapQuery) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "عرض أقرب موقع مناوب في خرائط Google",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { openInGoogleMaps(context, null, null, "$mapQuery الجزائر") },
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(imageVector = Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "الخريطة")
                        }
                    }
                }
            }
        }
    }
}
