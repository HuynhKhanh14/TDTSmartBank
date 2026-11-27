package com.tdtu.smartbank.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object OtpNotificationHelper {
    private const val CHANNEL_ID = "tdt_otp_sms_channel"
    private const val NOTIFICATION_ID = 1001

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun sendOtpSmsNotification(
        context: Context,
        otp: String,
        actionTitle: String,
        isVi: Boolean
    ): Boolean {
        if (!hasNotificationPermission(context)) {
            return false
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                if (isVi) "Tin nhắn SMS OTP - TDT SmartBank" else "TDT SmartBank OTP SMS",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = if (isVi) {
                    "Thông báo mã OTP 2FA cho giao dịch ngân hàng"
                } else {
                    "High-priority 2FA OTP SMS notifications for banking transactions"
                }
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val title = if (isVi) "Tin nhắn SMS · TDT SmartBank" else "SMS Message · TDT SmartBank"
        val body = if (isVi) {
            "Mã OTP của bạn là $otp cho giao dịch: $actionTitle. Tuyệt đối không chia sẻ mã này."
        } else {
            "Your OTP code is $otp for: $actionTitle. Never share this code with anyone."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
