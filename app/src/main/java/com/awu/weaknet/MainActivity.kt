/**
 * @author awu
 * @date 2026-05-26
 * @desc النشاط الرئيسي للتطبيق: إدارة طلبات أذونات VPN والإشعارات والنوافذ العائمة وتنقل Compose
 */
package com.awu.weaknet

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import com.awu.weaknet.ui.navigation.AppNavigation
import com.awu.weaknet.ui.theme.WeakNetTheme
import com.awu.weaknet.vpn.WeakNetVpnService

class MainActivity : ComponentActivity() {

    // حالة الأذونات القابلة للملاحظة لـ Compose
    private val permissionState = mutableStateOf<PermissionUiState>(PermissionUiState.Idle)
    private val composePermissionState: State<PermissionUiState> get() = permissionState

    // إذن VPN
    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            startVpnService()
        } else {
            Toast.makeText(this, "مطلوب إذن VPN للعمل", Toast.LENGTH_SHORT).show()
        }
    }

    // أذونات وقت التشغيل (POST_NOTIFICATIONS على Android 13+)
    private val runtimePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val allGranted = grants.all { it.value }
        if (allGranted) {
            permissionState.value = PermissionUiState.Granted
        } else {
            val denied = grants.filter { !it.value }.keys.toList()
            permissionState.value = PermissionUiState.Denied(denied)
        }
    }

    // تتبع ما إذا كان بدء VPN معلقاً بعد منح الإذن
    private var vpnStartPending = false

    // إذن النافذة العائمة
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Settings.canDrawOverlays(this)) {
            checkAndStartVpn()
        } else {
            Toast.makeText(this, "مطلوب إذن النافذة العائمة لعرض لوحة التحكم", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        vpnStartPending = savedInstanceState?.getBoolean(KEY_VPN_PENDING) ?: false

        setContent {
            WeakNetTheme {
                AppNavigation(
                    onRequestVpn = { checkAndStartVpn() },
                    permissionState = composePermissionState,
                    onRequestOverlay = { requestOverlayPermission() },
                )
            }
        }

        // طلب أذونات وقت التشغيل عند البدء
        requestNeededPermissions()
    }

    override fun onSaveInstanceState(outState: android.os.Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_VPN_PENDING, vpnStartPending)
    }

    override fun onResume() {
        super.onResume()
        if (vpnStartPending && permissionState.value == PermissionUiState.Granted) {
            vpnStartPending = false
            checkOverlayAndStartVpn()
        }
    }

    private fun requestNeededPermissions() {
        val needed = mutableListOf<String>()

        // POST_NOTIFICATIONS مطلوب على Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                needed.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (needed.isNotEmpty()) {
            permissionState.value = PermissionUiState.Requesting(needed.toList())
            runtimePermissionLauncher.launch(needed.toTypedArray())
        } else {
            permissionState.value = PermissionUiState.Granted
        }
    }

    private fun checkAndStartVpn() {
        // الخطوة 1: التحقق من أذونات وقت التشغيل
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                vpnStartPending = true
                runtimePermissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                return
            }
        }

        // الخطوة 2: التحقق من إذن النافذة العائمة
        checkOverlayAndStartVpn()
    }

    private fun checkOverlayAndStartVpn() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission()
            return
        }

        // الخطوة 3: طلب إذن VPN
        requestVpnPermission()
    }

    private fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlayPermissionLauncher.launch(intent)
    }

    private fun requestVpnPermission() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            vpnPermissionLauncher.launch(intent)
        } else {
            // جاهز مسبقاً
            startVpnService()
        }
    }

    private fun startVpnService() {
        val intent = Intent(this, WeakNetVpnService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    companion object {
        private const val KEY_VPN_PENDING = "vpn_start_pending"
    }
}

/**
 * حالة واجهة الأذونات المعروضة لطبقة Compose.
 */
sealed class PermissionUiState {
    /** لا يوجد طلب إذن قيد التنفيذ */
    data object Idle : PermissionUiState()
    /** جارٍ طلب هذه الأذونات */
    data class Requesting(val permissions: List<String>) : PermissionUiState()
    /** تم منح جميع أذونات وقت التشغيل */
    data object Granted : PermissionUiState()
    /** تم رفض بعض الأذونات */
    data class Denied(val permissions: List<String>) : PermissionUiState()
}
