/**
 * @author awu
 * @date 2026-05-26
 * @desc صفحة تعديل الإعدادات: إنشاء أو تعديل ملف تعريف شبكة مخصص، تدعم جميع معايير الشبكة عبر المنزلقات
 */
package com.awu.weaknet.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.awu.weaknet.data.model.DnsFaultType
import com.awu.weaknet.data.model.NetworkCondition
import com.awu.weaknet.data.model.NetworkProfile
import androidx.compose.ui.unit.sp

@Composable
fun ProfileEditScreen(
    profileId: String?,
    existingProfile: NetworkProfile?,
    onSave: suspend (NetworkProfile) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val c = existingProfile?.condition
    var name by rememberSaveable { mutableStateOf(existingProfile?.name ?: "") }
    var delayMs by rememberSaveable { mutableStateOf((c?.delayMs ?: 0).toFloat()) }
    var jitterMs by rememberSaveable { mutableStateOf((c?.jitterMs ?: 0).toFloat()) }
    var packetLossPercent by rememberSaveable { mutableStateOf((c?.packetLossPercent ?: 0).toFloat()) }
    var uploadSpeedKbps by rememberSaveable { mutableStateOf((c?.uploadSpeedKbps ?: 0).toFloat()) }
    var downloadSpeedKbps by rememberSaveable { mutableStateOf((c?.downloadSpeedKbps ?: 0).toFloat()) }
    var duplicatePercent by rememberSaveable { mutableStateOf((c?.duplicatePercent ?: 0).toFloat()) }
    var reorderBufferSize by rememberSaveable { mutableStateOf((c?.reorderBufferSize ?: 0).toFloat()) }
    var tamperPercent by rememberSaveable { mutableStateOf((c?.tamperPercent ?: 0).toFloat()) }
    var disconnectEnabled by rememberSaveable { mutableStateOf(c?.disconnectEnabled ?: false) }
    var disconnectInterval by rememberSaveable { mutableStateOf((c?.disconnectIntervalMs ?: 30000) / 1000f) }
    var disconnectDuration by rememberSaveable { mutableStateOf((c?.disconnectDurationMs ?: 2000) / 1000f) }
    var dnsFaultType by rememberSaveable(
        stateSaver = Saver<DnsFaultType, String>(
            save = { it.name },
            restore = { try { DnsFaultType.valueOf(it) } catch (_: Exception) { DnsFaultType.NONE } }
        )
    ) { mutableStateOf(c?.dnsFaultType ?: DnsFaultType.NONE) }
    var dnsHijackIp by rememberSaveable { mutableStateOf(c?.dnsHijackIp ?: "1.2.3.4") }

    val ipValid = dnsFaultType != DnsFaultType.HIJACK ||
        (dnsHijackIp.matches(Regex("^(\\d{1,3}\\.){3}\\d{1,3}$")) &&
         dnsHijackIp.split(".").all { it.toIntOrNull() in 0..255 })

    Column(modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onNavigateBack) {
                Text("← رجوع")
            }
            Text(
                if (profileId == null) "إعدادات جديدة" else "تعديل الإعدادات",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }

        HorizontalDivider()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم الإعدادات") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Text("إعدادات التأخير", style = MaterialTheme.typography.titleMedium)
            SliderControl(label = "التأخير", value = delayMs, valueRange = 0f..5000f, unit = "ms", onValueChange = { delayMs = it })
            SliderControl(label = "التذبذب", value = jitterMs, valueRange = 0f..1000f, unit = "ms", onValueChange = { jitterMs = it })

            Text("فقدان الحزم وإعادة الإرسال", style = MaterialTheme.typography.titleMedium)
            SliderControl(label = "نسبة فقدان الحزم", value = packetLossPercent, valueRange = 0f..100f, unit = "%", onValueChange = { packetLossPercent = it })
            SliderControl(label = "نسبة التكرار", value = duplicatePercent, valueRange = 0f..50f, unit = "%", onValueChange = { duplicatePercent = it })

            Text("تحديد السرعة", style = MaterialTheme.typography.titleMedium)
            SliderControl(label = "سرعة الرفع", value = uploadSpeedKbps, valueRange = 0f..10000f, unit = "kbps", onValueChange = { uploadSpeedKbps = it })
            SliderControl(label = "سرعة التنزيل", value = downloadSpeedKbps, valueRange = 0f..100000f, unit = "kbps", onValueChange = { downloadSpeedKbps = it })

            Text("متقدم", style = MaterialTheme.typography.titleMedium)
            SliderControl(label = "مخزن إعادة الترتيب", value = reorderBufferSize, valueRange = 0f..20f, unit = "حزمة", onValueChange = { reorderBufferSize = it })
            SliderControl(label = "نسبة التلاعب", value = tamperPercent, valueRange = 0f..50f, unit = "%", onValueChange = { tamperPercent = it })

            Text("انقطاع الشبكة", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("تفعيل الانقطاع", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = disconnectEnabled, onCheckedChange = { disconnectEnabled = it })
            }
            if (disconnectEnabled) {
                SliderControl(label = "فترة الانقطاع", value = disconnectInterval, valueRange = 5f..120f, unit = "ثانية", onValueChange = { disconnectInterval = it })
                SliderControl(label = "مدة الانقطاع", value = disconnectDuration, valueRange = 0.5f..10f, unit = "ثانية", onValueChange = { disconnectDuration = it })
            }

            Text("أعطال DNS", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("نوع العطل", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    DnsFaultType.entries.forEach { type ->
                        FilterChip(
                            selected = dnsFaultType == type,
                            onClick = { dnsFaultType = type },
                            label = { Text(type.label, fontSize = 11.sp) },
                        )
                    }
                }
            }
            if (dnsFaultType == DnsFaultType.HIJACK) {
                OutlinedTextField(
                    value = dnsHijackIp,
                    onValueChange = { dnsHijackIp = it },
                    label = { Text("IP المخترق") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = dnsHijackIp.isNotBlank() && !ipValid,
                    supportingText = if (dnsHijackIp.isNotBlank() && !ipValid)
                        {{ Text("أدخل عنوان IPv4 صحيح") }} else null,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val condition = NetworkCondition(
                        delayMs = delayMs.toInt(),
                        jitterMs = jitterMs.toInt(),
                        packetLossPercent = packetLossPercent.toInt(),
                        uploadSpeedKbps = uploadSpeedKbps.toInt(),
                        downloadSpeedKbps = downloadSpeedKbps.toInt(),
                        duplicatePercent = duplicatePercent.toInt(),
                        reorderBufferSize = reorderBufferSize.toInt(),
                        tamperPercent = tamperPercent.toInt(),
                        disconnectEnabled = disconnectEnabled,
                        disconnectIntervalMs = kotlin.math.round(disconnectInterval * 1000).toInt(),
                        disconnectDurationMs = kotlin.math.round(disconnectDuration * 1000).toInt(),
                        dnsFaultType = dnsFaultType,
                        dnsHijackIp = dnsHijackIp,
                    )
                    val profile = if (existingProfile != null) {
                        existingProfile.copy(name = name, condition = condition)
                    } else {
                        NetworkProfile(name = name, condition = condition)
                    }
                    scope.launch {
                        try {
                            onSave(profile)
                            onNavigateBack()
                        } catch (e: Exception) {
                            Toast.makeText(context, "فشل الحفظ: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = name.isNotBlank() && ipValid,
            ) {
                Text("حفظ الإعدادات")
            }
        }
    }
}

@Composable
private fun SliderControl(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${value.toInt()} $unit",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
