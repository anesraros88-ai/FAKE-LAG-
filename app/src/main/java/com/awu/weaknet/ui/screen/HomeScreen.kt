/**
 * @author awu
 * @date 2026-05-26
 * @desc الصفحة الرئيسية: اختيار الإعدادات المسبقة، إعدادات مخصصة (تأخير/فقدان حزم/تحديد سرعة/انقطاع/DNS) والتحكم في تشغيل VPN
 */
package com.awu.weaknet.ui.screen

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awu.weaknet.PermissionUiState
import com.awu.weaknet.data.model.DelayModel
import com.awu.weaknet.data.model.DnsFaultType
import com.awu.weaknet.data.model.LossModel
import com.awu.weaknet.data.model.NetworkCondition
import com.awu.weaknet.data.model.NetworkProfile
import com.awu.weaknet.service.VpnStateHolder
import com.awu.weaknet.vpn.WeakNetVpnService
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce

@OptIn(kotlinx.coroutines.FlowPreview::class)
@Composable
fun HomeScreen(
    onNavigateProfiles: () -> Unit,
    onNavigateAppSelector: () -> Unit,
    onNavigateProfileEdit: (String?) -> Unit,
    onRequestVpn: () -> Unit,
    permissionState: State<PermissionUiState>,
    onRequestOverlay: () -> Unit,
) {
    val context = LocalContext.current
    val isRunning by VpnStateHolder.isRunning.collectAsState()
    val isPaused by VpnStateHolder.isPaused.collectAsState()
    val activeProfile by VpnStateHolder.activeProfile.collectAsState()
    val stats by VpnStateHolder.stats.collectAsState()
    val selectedApps by VpnStateHolder.selectedApps.collectAsState()

    // الوضع: "preset" أو "custom"
    var mode by rememberSaveable { mutableStateOf("preset") }
    // إعدادات مخصصة
    var customDelay by rememberSaveable { mutableStateOf(0f) }
    var customJitter by rememberSaveable { mutableStateOf(0f) }
    var customLoss by rememberSaveable { mutableStateOf(0f) }
    var customUploadKbps by rememberSaveable { mutableStateOf(0f) }
    var customDownloadKbps by rememberSaveable { mutableStateOf(0f) }
    var customDuplicate by rememberSaveable { mutableStateOf(0f) }
    var customReorder by rememberSaveable { mutableStateOf(0f) }
    var customTamper by rememberSaveable { mutableStateOf(0f) }
    // معايير الانقطاع
    var customDisconnectEnabled by rememberSaveable { mutableStateOf(false) }
    var customDisconnectInterval by rememberSaveable { mutableStateOf(30f) }
    var customDisconnectDuration by rememberSaveable { mutableStateOf(2f) }
    // معايير عطل DNS
    var customDnsFaultType by rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.Saver(
            save = { it.name },
            restore = { try { DnsFaultType.valueOf(it) } catch (_: Exception) { DnsFaultType.NONE } }
        )
    ) { mutableStateOf(DnsFaultType.NONE) }
    var customDnsHijackIp by rememberSaveable { mutableStateOf("1.2.3.4") }
    val globalDelayModel by VpnStateHolder.delayModel.collectAsState()
    val globalLossModel by VpnStateHolder.lossModel.collectAsState()

    // عند التبديل إلى الوضع المخصص، اضبط الإعدادات فوراً
    LaunchedEffect(mode) {
        if (mode == "custom") {
            VpnStateHolder.setActiveProfile(
                NetworkProfile(
                    id = "custom",
                    name = "مخصص",
                    isPreset = false,
                    condition = NetworkCondition(
                        delayMs = customDelay.toInt(),
                        jitterMs = customJitter.toInt(),
                        packetLossPercent = customLoss.toInt(),
                        uploadSpeedKbps = customUploadKbps.toInt(),
                        downloadSpeedKbps = customDownloadKbps.toInt(),
                        duplicatePercent = customDuplicate.toInt(),
                        reorderBufferSize = customReorder.toInt(),
                        tamperPercent = customTamper.toInt(),
                        disconnectEnabled = customDisconnectEnabled,
                        disconnectIntervalMs = kotlin.math.round(customDisconnectInterval * 1000).toInt(),
                        disconnectDurationMs = kotlin.math.round(customDisconnectDuration * 1000).toInt(),
                        dnsFaultType = customDnsFaultType,
                        dnsHijackIp = customDnsHijackIp,
                    ),
                    description = "معايير الشبكة المخصصة",
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            if (mode == "custom") Pair(
                mode,
                NetworkCondition(
                    delayMs = customDelay.toInt(),
                    jitterMs = customJitter.toInt(),
                    packetLossPercent = customLoss.toInt(),
                    uploadSpeedKbps = customUploadKbps.toInt(),
                    downloadSpeedKbps = customDownloadKbps.toInt(),
                    duplicatePercent = customDuplicate.toInt(),
                    reorderBufferSize = customReorder.toInt(),
                    tamperPercent = customTamper.toInt(),
                    disconnectEnabled = customDisconnectEnabled,
                    disconnectIntervalMs = kotlin.math.round(customDisconnectInterval * 1000).toInt(),
                    disconnectDurationMs = kotlin.math.round(customDisconnectDuration * 1000).toInt(),
                    dnsFaultType = customDnsFaultType,
                    dnsHijackIp = customDnsHijackIp,
                )
            ) else null
        }.debounce(300).collect { pair ->
            if (pair != null && pair.first == "custom" && mode == "custom") {
                VpnStateHolder.setActiveProfile(
                    NetworkProfile(
                        id = "custom",
                        name = "مخصص",
                        isPreset = false,
                        condition = pair.second,
                        description = "معايير الشبكة المخصصة",
                    )
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .windowInsetsPadding(WindowInsets.systemBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // العنوان
        Text("FAKE-LAG", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("محاكي الشبكة الضعيفة", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(12.dp))

        // ---- شريط الصلاحيات ----
        val permState by permissionState
        when (val ps = permState) {
            is PermissionUiState.Denied -> {
                val ctx = LocalContext.current
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الصلاحيات غير ممنوحة", fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
                            Text(
                                if (ps.permissions.contains("android.permission.POST_NOTIFICATIONS"))
                                    "مطلوب إذن الإشعارات للعمل في الخلفية"
                                else
                                    "بعض الوظائف تحتاج صلاحيات إضافية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                        TextButton(onClick = {
                            val intent = android.content.Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:com.awu.weaknet")
                            )
                            ctx.startActivity(intent)
                        }) {
                            Text("الإعدادات", fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            is PermissionUiState.Requesting -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                Spacer(modifier = Modifier.height(8.dp))
            }
            else -> { /* ممنوح أو خامل */ }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ---- تبويبات الوضع ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = mode == "preset",
                onClick = { mode = "preset" },
                label = { Text("الإعدادات المسبقة", fontSize = 13.sp) },
                modifier = Modifier.weight(1f).height(40.dp),
            )
            FilterChip(
                selected = mode == "custom",
                onClick = { mode = "custom" },
                label = { Text("إعدادات مخصصة", fontSize = 13.sp) },
                modifier = Modifier.weight(1f).height(40.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ---- نموذج التأخير ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("نموذج التأخير", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = globalDelayModel == DelayModel.UNIFORM,
                    onClick = { VpnStateHolder.setDelayModel(DelayModel.UNIFORM) },
                    label = { Text("موحد", fontSize = 12.sp) },
                )
                FilterChip(
                    selected = globalDelayModel == DelayModel.GAUSSIAN,
                    onClick = { VpnStateHolder.setDelayModel(DelayModel.GAUSSIAN) },
                    label = { Text("غاوسي", fontSize = 12.sp) },
                )
                FilterChip(
                    selected = globalDelayModel == DelayModel.LONG_TAIL,
                    onClick = { VpnStateHolder.setDelayModel(DelayModel.LONG_TAIL) },
                    label = { Text("ذيل طويل", fontSize = 12.sp) },
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // ---- نموذج فقدان الحزم ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("نموذج فقدان الحزم", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = globalLossModel == LossModel.RANDOM,
                    onClick = { VpnStateHolder.setLossModel(LossModel.RANDOM) },
                    label = { Text("عشوائي", fontSize = 12.sp) },
                )
                FilterChip(
                    selected = globalLossModel == LossModel.BURST,
                    onClick = { VpnStateHolder.setLossModel(LossModel.BURST) },
                    label = { Text("مفاجئ", fontSize = 12.sp) },
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // ---- وضع الإعدادات المسبقة ----
        AnimatedVisibility(visible = mode == "preset") {
            Column {
                Text("اختر سيناريو الشبكة الضعيفة", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NetworkProfile.presets.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { profile ->
                                PresetCard(
                                    profile = profile,
                                    isSelected = activeProfile?.id == profile.id,
                                    onClick = {
                                        mode = "preset"
                                        VpnStateHolder.setActiveProfile(profile)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (row.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // ---- الوضع المخصص ----
        AnimatedVisibility(visible = mode == "custom") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("معايير الشبكة المخصصة", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                CustomSlider("التأخير", customDelay, 0f..5000f, "ms") { customDelay = it }
                CustomSlider("التذبذب", customJitter, 0f..1000f, "ms") { customJitter = it }
                CustomSlider("نسبة فقدان الحزم", customLoss, 0f..100f, "%") { customLoss = it }
                CustomSlider("سرعة الرفع", customUploadKbps, 0f..10000f, "kbps") { customUploadKbps = it }
                CustomSlider("سرعة التنزيل", customDownloadKbps, 0f..100000f, "kbps") { customDownloadKbps = it }
                CustomSlider("نسبة التكرار", customDuplicate, 0f..50f, "%") { customDuplicate = it }
                CustomSlider("مخزن إعادة الترتيب", customReorder, 0f..20f, "حزمة") { customReorder = it }
                CustomSlider("نسبة التلاعب", customTamper, 0f..50f, "%") { customTamper = it }

                // ---- انقطاع الشبكة ----
                Text("انقطاع الشبكة", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("تفعيل الانقطاع", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = customDisconnectEnabled,
                        onCheckedChange = { customDisconnectEnabled = it },
                    )
                }
                if (customDisconnectEnabled) {
                    CustomSlider("فترة الانقطاع", customDisconnectInterval, 5f..120f, "ثانية") { customDisconnectInterval = it }
                    CustomSlider("مدة الانقطاع", customDisconnectDuration, 0.5f..10f, "ثانية") { customDisconnectDuration = it }
                }

                // ---- أعطال DNS ----
                Text("أعطال DNS", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("نوع العطل", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DnsFaultType.entries.forEach { type ->
                            FilterChip(
                                selected = customDnsFaultType == type,
                                onClick = { customDnsFaultType = type },
                                label = { Text(type.label, fontSize = 11.sp) },
                            )
                        }
                    }
                }
                if (customDnsFaultType == DnsFaultType.HIJACK) {
                    val ipValid = customDnsHijackIp.matches(Regex("^(\\d{1,3}\\.){3}\\d{1,3}$")) &&
                            customDnsHijackIp.split(".").all { it.toIntOrNull() in 0..255 }
                    OutlinedTextField(
                        value = customDnsHijackIp,
                        onValueChange = { customDnsHijackIp = it },
                        label = { Text("IP المخترق") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = customDnsHijackIp.isNotBlank() && !ipValid,
                        supportingText = if (customDnsHijackIp.isNotBlank() && !ipValid)
                            {{ Text("أدخل عنوان IPv4 صحيح") }} else null,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---- ملخص الإعدادات النشط ----
        val currentProfile = activeProfile
        if (currentProfile != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isRunning)
                        MaterialTheme.colorScheme.errorContainer
                    else
                        MaterialTheme.colorScheme.primaryContainer
                ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentProfile.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        val c = currentProfile.condition
                        val tags = buildList {
                            if (c.delayMs > 0) add("تأخير ${c.delayMs}ms")
                            if (c.packetLossPercent > 0) add("فقدان ${c.packetLossPercent}%")
                            if (c.uploadSpeedKbps > 0) add("↑${c.uploadSpeedKbps}k")
                            if (c.downloadSpeedKbps > 0) add("↓${c.downloadSpeedKbps}k")
                            if (c.disconnectEnabled) add("انقطاع ${c.disconnectIntervalMs/1000}s/${c.disconnectDurationMs/1000}s")
                            if (c.dnsFaultType != DnsFaultType.NONE) add("DNS:${c.dnsFaultType.name}")
                        }
                        if (tags.isEmpty()) {
                            Text("غير محدود", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline)
                        } else {
                            Text(tags.joinToString(" "), style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (isRunning) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.error,
                        ) {
                            Text("يعمل", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = MaterialTheme.colorScheme.onError,
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---- زر التشغيل الرئيسي ----
        Button(
            onClick = {
                if (isRunning) {
                    val stopIntent = Intent(context, WeakNetVpnService::class.java).apply {
                        action = WeakNetVpnService.ACTION_STOP
                    }
                    context.startService(stopIntent)
                } else {
                    if (activeProfile != null) onRequestVpn()
                }
            },
            modifier = Modifier.size(130.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    isRunning && isPaused -> MaterialTheme.colorScheme.tertiary
                    isRunning -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
                }
            ),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    when {
                        isRunning && isPaused -> "▶"
                        isRunning -> "⏸"
                        else -> "▶"
                    }, fontSize = 26.sp,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    when {
                        isRunning && isPaused -> "متوقف مؤقتاً"
                        isRunning -> "يعمل"
                        else -> "تشغيل"
                    }, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                )
            }
        }

        // ---- حالة التشغيل ----
        if (isRunning) {
            Spacer(modifier = Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    SpeedColumn("رفع ↑", stats.uploadSpeedBps, MaterialTheme.colorScheme.primary)
                    Box(modifier = Modifier.width(1.dp).height(36.dp)
                        .align(Alignment.CenterVertically))
                    SpeedColumn("تنزيل ↓", stats.downloadSpeedBps, MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { VpnStateHolder.setPaused(!isPaused) },
                    modifier = Modifier.weight(1f),
                ) { Text(if (isPaused) "▶ استئناف" else "⏸ إيقاف مؤقت", fontSize = 14.sp) }
                Button(
                    onClick = {
                        val stopIntent = Intent(context, WeakNetVpnService::class.java).apply {
                            action = WeakNetVpnService.ACTION_STOP
                        }
                        context.startService(stopIntent)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("■ إيقاف", fontSize = 14.sp) }
            }

            Text(
                "TCP: ${stats.activeTcpSessions} | UDP: ${stats.activeUdpSessions} | حزم: ${stats.totalPacketsSent + stats.totalPacketsReceived}",
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---- الأزرار السفلية ----
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = onNavigateProfiles, modifier = Modifier.weight(1f)) {
                Text("قائمة الإعدادات", fontSize = 13.sp)
            }
            OutlinedButton(onClick = onNavigateAppSelector, modifier = Modifier.weight(1f)) {
                Text(
                    if (selectedApps.isNotEmpty()) "تطبيقات (${selectedApps.size})" else "اختيار التطبيقات",
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun PresetCard(
    profile: NetworkProfile,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .wrapContentHeight()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Text(
                profile.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                profile.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CustomSlider(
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
                if (value <= 0) "إيقاف" else "${value.toInt()} $unit",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (value <= 0) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth().height(32.dp),
        )
    }
}

@Composable
private fun SpeedColumn(label: String, bps: Long, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(formatSpeed(bps), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

private fun formatSpeed(bps: Long): String {
    return when {
        bps >= 1_000_000 -> "%.1f MB/s".format(bps / 1_000_000.0)
        bps >= 1_000 -> "%.0f KB/s".format(bps / 1_000.0)
        else -> "$bps B/s"
    }
}
