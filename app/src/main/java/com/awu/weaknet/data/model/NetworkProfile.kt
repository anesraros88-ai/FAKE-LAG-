/**
 * @author awu
 * @date 2026-05-26
 * @desc نموذج بيانات ملف تعريف الشبكة: يحتوي على 12 سيناريو مسبقاً (2G/3G/4G ضعيف/مترو/مصعد...) وإعدادات المستخدم المخصصة
 */
package com.awu.weaknet.data.model

import java.util.UUID

data class NetworkProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val icon: String = "network",
    val isPreset: Boolean = false,
    val condition: NetworkCondition,
    val description: String = "",
) {
    companion object {
        val presets = listOf(
            NetworkProfile(
                id = "preset_none",
                name = "غير محدود",
                icon = "check",
                isPreset = true,
                condition = NetworkCondition(),
                description = "بدون أي قيود على الشبكة"
            ),
            NetworkProfile(
                id = "preset_2g",
                name = "2G (EDGE)",
                icon = "2g",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 300, jitterMs = 100, packetLossPercent = 5,
                    uploadSpeedKbps = 30, downloadSpeedKbps = 50
                ),
                description = "شبكة 2G كلاسيكية، بطيئة جداً"
            ),
            NetworkProfile(
                id = "preset_3g",
                name = "3G (HSPA)",
                icon = "3g",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 100, jitterMs = 40, packetLossPercent = 2,
                    uploadSpeedKbps = 250, downloadSpeedKbps = 750
                ),
                description = "شبكة 3G، بطيئة لكن تعمل"
            ),
            NetworkProfile(
                id = "preset_4g_poor",
                name = "4G (إشارة ضعيفة)",
                icon = "4g",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 50, jitterMs = 20, packetLossPercent = 1,
                    uploadSpeedKbps = 1000, downloadSpeedKbps = 3000
                ),
                description = "منطقة إشارة 4G ضعيفة"
            ),
            NetworkProfile(
                id = "preset_wifi_poor",
                name = "WiFi (ضعيف)",
                icon = "wifi",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 30, jitterMs = 15, packetLossPercent = 0,
                    uploadSpeedKbps = 2000, downloadSpeedKbps = 5000
                ),
                description = "WiFi بعيد عن الراوتر"
            ),
            NetworkProfile(
                id = "preset_subway",
                name = "مترو الأنفاق",
                icon = "subway",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 200, jitterMs = 150, packetLossPercent = 8,
                    uploadSpeedKbps = 500, downloadSpeedKbps = 1000,
                    disconnectEnabled = true, disconnectIntervalMs = 30000, disconnectDurationMs = 2000,
                ),
                description = "الشبكة غير مستقرة في المترو، تنقطع دورياً عند دخول الأنفاق"
            ),
            NetworkProfile(
                id = "preset_elevator",
                name = "مصعد",
                icon = "elevator",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 500, jitterMs = 200, packetLossPercent = 15,
                    uploadSpeedKbps = 50, downloadSpeedKbps = 100,
                    disconnectEnabled = true, disconnectIntervalMs = 20000, disconnectDurationMs = 3000,
                ),
                description = "إشارة سيئة جداً في المصعد، انقطاعات قصيرة متكررة"
            ),
            NetworkProfile(
                id = "preset_high_latency",
                name = "تأخير عالي",
                icon = "latency",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 2000, jitterMs = 500, packetLossPercent = 0
                ),
                description = "محاكاة تأخير مستوى شبكة الأقمار الصناعية"
            ),
            NetworkProfile(
                id = "preset_packet_hell",
                name = "جحيم فقدان الحزم",
                icon = "hell",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 100, jitterMs = 50, packetLossPercent = 30,
                    duplicatePercent = 5, reorderBufferSize = 4
                ),
                description = "بيئة فقدان حزم قصوى، لاختبار منطق إعادة الاتصال"
            ),
            NetworkProfile(
                id = "preset_high_speed_rail",
                name = "قطار سريع",
                icon = "rail",
                isPreset = true,
                condition = NetworkCondition(
                    delayMs = 150, jitterMs = 100, packetLossPercent = 5,
                    uploadSpeedKbps = 300, downloadSpeedKbps = 800,
                    disconnectEnabled = true, disconnectIntervalMs = 60000, disconnectDurationMs = 4000,
                ),
                description = "انقطاع دوري للشبكة عند مرور القطار بمناطق نائية"
            ),
            NetworkProfile(
                id = "preset_dns_timeout",
                name = "مهلة DNS",
                icon = "dns",
                isPreset = true,
                condition = NetworkCondition(
                    dnsFaultType = DnsFaultType.TIMEOUT,
                ),
                description = "انتهاء مهلة تحليل DNS، محاكاة عدم الوصول لخادم DNS"
            ),
            NetworkProfile(
                id = "preset_data_corrupt",
                name = "اختبار التحقق من البيانات",
                icon = "corrupt",
                isPreset = true,
                condition = NetworkCondition(
                    tamperPercent = 10,
                ),
                description = "تعديل البيانات بنسبة 10%، لاختبار الأمان والتحمل"
            ),
        )
    }
}
