/**
 * @author awu
 * @date 2026-05-26
 * @desc نموذج بيانات شروط الشبكة: معايير التأخير، فقدان الحزم، تحديد السرعة، إعادة الترتيب، التلاعب، الانقطاع، أعطال DNS
 */
package com.awu.weaknet.data.model

enum class DelayModel { UNIFORM, GAUSSIAN, LONG_TAIL }
enum class LossModel { RANDOM, BURST }
enum class DnsFaultType(val label: String) {
    NONE("عادي"), TIMEOUT("مهلة"), FAILURE("فشل"), HIJACK("اختطاف")
}

data class NetworkCondition(
    val delayMs: Int = 0,
    val jitterMs: Int = 0,
    val packetLossPercent: Int = 0,
    val uploadSpeedKbps: Int = 0,
    val downloadSpeedKbps: Int = 0,
    val duplicatePercent: Int = 0,
    val reorderBufferSize: Int = 0,
    val tamperPercent: Int = 0,
    // انقطاع الشبكة
    val disconnectEnabled: Boolean = false,
    val disconnectIntervalMs: Int = 30000,
    val disconnectDurationMs: Int = 2000,
    // عطل DNS
    val dnsFaultType: DnsFaultType = DnsFaultType.NONE,
    val dnsHijackIp: String = "1.2.3.4",
) {
    // ضمان أن المدة < الفترة لتجنب خطأ DisconnectScheduler require
    val safeDisconnectDurationMs: Int
        get() = if (disconnectIntervalMs > 0) disconnectDurationMs.coerceAtMost(disconnectIntervalMs - 1000).coerceAtLeast(0) else 0
}
