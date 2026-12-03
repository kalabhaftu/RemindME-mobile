package com.remindme.app.ui.designsystem.tokens

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.core.os.ConfigurationCompat
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun localizedCategoryLabel(category: CategoryType): String = when (category) {
    CategoryType.PERSON -> stringResource(R.string.category_person)
    CategoryType.SUBSCRIPTION -> stringResource(R.string.category_subscription)
    CategoryType.TASK -> stringResource(R.string.category_task)
    CategoryType.CUSTOM_HOLIDAY -> stringResource(R.string.category_holiday)
}

@Composable
fun localizedCycleLabel(cycle: String?): String = when (cycle?.lowercase(Locale.ROOT)) {
    "weekly" -> stringResource(R.string.field_cycle_weekly)
    "monthly" -> stringResource(R.string.field_cycle_monthly)
    "quarterly" -> stringResource(R.string.field_cycle_quarterly)
    "yearly" -> stringResource(R.string.field_cycle_yearly)
    else -> stringResource(R.string.field_cycle_monthly)
}

@Composable
fun localizedRecurrenceLabel(frequency: String?): String = when (frequency?.lowercase(Locale.ROOT)) {
    "daily" -> stringResource(R.string.field_recurrence_daily)
    "weekly" -> stringResource(R.string.field_recurrence_weekly)
    "monthly" -> stringResource(R.string.field_recurrence_monthly)
    "yearly" -> stringResource(R.string.field_recurrence_yearly)
    else -> frequency.orEmpty()
}

@Composable
fun localizedChannelLabel(channel: String): String = when (channel.lowercase(Locale.ROOT)) {
    "email" -> stringResource(R.string.notif_channel_email)
    "push" -> stringResource(R.string.notif_channel_push)
    "telegram" -> stringResource(R.string.notif_channel_telegram)
    "in_app" -> stringResource(R.string.notif_channel_in_app)
    else -> channel.uppercase(Locale.ROOT)
}

@Composable
fun localizedLeadTimeLabel(leadTime: String): String = when (leadTime.lowercase(Locale.ROOT)) {
    "at_time" -> stringResource(R.string.notif_lead_at_time_short)
    "morning_of" -> stringResource(R.string.notif_lead_morning_short)
    "noon_of" -> stringResource(R.string.notif_lead_noon_short)
    "evening_of" -> stringResource(R.string.notif_lead_evening_short)
    "custom" -> stringResource(R.string.notif_lead_custom_short)
    else -> leadTime.replace('_', ' ')
}

@Composable
fun localizedOffsetLabel(offsetDays: Int): String = when (offsetDays) {
    0 -> stringResource(R.string.preview_offset_same_day)
    1 -> stringResource(R.string.notif_offset_1_day)
    3 -> stringResource(R.string.notif_offset_3_days)
    7 -> stringResource(R.string.notif_offset_7_days)
    14 -> stringResource(R.string.notif_offset_14_days)
    else -> stringResource(R.string.notif_offset_fallback_days, offsetDays)
}

@Composable
fun localizedDeliveryStatusLabel(status: String?): String = when (status?.lowercase(Locale.ROOT)) {
    "sent", "delivered", "success" -> stringResource(R.string.delivery_status_sent)
    "failed", "error" -> stringResource(R.string.delivery_status_failed)
    "pending", "queued" -> stringResource(R.string.delivery_status_pending)
    else -> status.orEmpty()
}

@Composable
fun localizedZodiacLabel(zodiacKey: String): String = when (zodiacKey.lowercase(Locale.ROOT)) {
    "aries" -> stringResource(R.string.zodiac_aries)
    "taurus" -> stringResource(R.string.zodiac_taurus)
    "gemini" -> stringResource(R.string.zodiac_gemini)
    "cancer" -> stringResource(R.string.zodiac_cancer)
    "leo" -> stringResource(R.string.zodiac_leo)
    "virgo" -> stringResource(R.string.zodiac_virgo)
    "libra" -> stringResource(R.string.zodiac_libra)
    "scorpio" -> stringResource(R.string.zodiac_scorpio)
    "sagittarius" -> stringResource(R.string.zodiac_sagittarius)
    "capricorn" -> stringResource(R.string.zodiac_capricorn)
    "aquarius" -> stringResource(R.string.zodiac_aquarius)
    "pisces" -> stringResource(R.string.zodiac_pisces)
    else -> stringResource(R.string.zodiac_unknown)
}

@Composable
fun formatLocalizedTimeString(timeStr: String): String {
    if (timeStr.isBlank()) return stringResource(R.string.notif_time_default_custom)
    val configuration = LocalConfiguration.current
    val locale = ConfigurationCompat.getLocales(configuration)[0] ?: Locale.ROOT
    val parts = timeStr.trim().split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull()
    val minute = parts.getOrNull(1)?.take(2)?.toIntOrNull() ?: 0
    if (hour == null || hour !in 0..23 || minute !in 0..59) return timeStr
    return runCatching {
        LocalTime.of(hour, minute)
            .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
    }.getOrDefault(timeStr)
}
