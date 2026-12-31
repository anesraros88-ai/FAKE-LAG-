/**
 * @author awu
 * @date 2026-05-26
 * @desc صفحة قائمة الإعدادات: عرض إعدادات المستخدم المخصصة، تدعم الإضافة والتعديل والحذف
 */
package com.awu.weaknet.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awu.weaknet.data.model.NetworkProfile
import com.awu.weaknet.data.repository.ProfileRepository
import com.awu.weaknet.service.VpnStateHolder
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileListScreen(
    repository: ProfileRepository,
    onNavigateBack: () -> Unit,
    onNavigateEdit: (String?) -> Unit,
) {
    val activeProfile by VpnStateHolder.activeProfile.collectAsState()
    val customProfiles by repository.customProfiles.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        // الشريط العلوي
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
                "إعدادات الشبكة",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { onNavigateEdit(null) }) {
                Text("+ جديد")
            }
        }

        HorizontalDivider()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // قسم الإعدادات المسبقة
            item {
                Text(
                    "الإعدادات المسبقة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(NetworkProfile.presets, key = { it.id }) { profile ->
                ProfileCard(
                    profile = profile,
                    isActive = activeProfile?.id == profile.id,
                    onClick = { VpnStateHolder.setActiveProfile(profile) },
                )
            }

            // قسم الإعدادات المخصصة
            if (customProfiles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "الإعدادات المخصصة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(customProfiles, key = { it.id }) { profile ->
                    CustomProfileCard(
                        profile = profile,
                        isActive = activeProfile?.id == profile.id,
                        onClick = { VpnStateHolder.setActiveProfile(profile) },
                        onEdit = { onNavigateEdit(profile.id) },
                        onDelete = {
                            scope.launch {
                                if (activeProfile?.id == profile.id) {
                                    VpnStateHolder.setActiveProfile(null)
                                }
                                repository.deleteProfile(profile.id)
                            }
                        },
                    )
                }
            }

            // تلميح عند عدم وجود إعدادات مخصصة
            if (customProfiles.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "اضغط على \"+ جديد\" في الأعلى لإنشاء إعدادات شبكة ضعيفة مخصصة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(
    profile: NetworkProfile,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    profile.name,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    profile.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                ProfileConditionSummary(profile)
            }
            if (isActive) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        "نشط",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomProfileCard(
    profile: NetworkProfile,
    isActive: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    profile.name,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                ProfileConditionSummary(profile)
            }
            if (isActive) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        "نشط",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            TextButton(onClick = onEdit) { Text("تعديل", fontSize = 12.sp) }
            TextButton(onClick = onDelete) {
                Text("حذف", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ProfileConditionSummary(profile: NetworkProfile) {
    val c = profile.condition
    val parts = mutableListOf<String>()
    if (c.delayMs > 0) parts.add("تأخير ${c.delayMs}ms")
    if (c.jitterMs > 0) parts.add("تذبذب ${c.jitterMs}ms")
    if (c.packetLossPercent > 0) parts.add("فقدان ${c.packetLossPercent}%")
    if (c.uploadSpeedKbps > 0) parts.add("↑${c.uploadSpeedKbps}kbps")
    if (c.downloadSpeedKbps > 0) parts.add("↓${c.downloadSpeedKbps}kbps")
    if (c.duplicatePercent > 0) parts.add("تكرار ${c.duplicatePercent}%")
    if (c.reorderBufferSize > 0) parts.add("إعادة ترتيب ×${c.reorderBufferSize}")
    if (c.tamperPercent > 0) parts.add("تلاعب ${c.tamperPercent}%")
    if (c.disconnectEnabled) parts.add("انقطاع ${c.disconnectIntervalMs / 1000}s/${c.disconnectDurationMs / 1000}s")
    if (c.dnsFaultType != com.awu.weaknet.data.model.DnsFaultType.NONE)
        parts.add("DNS:${c.dnsFaultType.label}")

    if (parts.isEmpty()) {
        Text("غير محدود", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline)
    } else {
        Text(
            parts.joinToString(" | "),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
