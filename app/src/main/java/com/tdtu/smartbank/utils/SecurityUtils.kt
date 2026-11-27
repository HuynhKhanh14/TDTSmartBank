package com.tdtu.smartbank.utils

import java.security.MessageDigest
import kotlin.random.Random

object SecurityUtils {
    // Transactions >= 10,000,000 VND require facial eKYC verification in addition to 2FA OTP
    const val HIGH_VALUE_EKYC_THRESHOLD_VND = 10_000_000.0

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun generateOtp(): String = Random.nextInt(100_000, 999_999).toString()

    fun generateReferenceCode(): String = "TDT-${Random.nextInt(100_000, 999_999)}"

    fun requiresEkyc(amountVnd: Double): Boolean = amountVnd >= HIGH_VALUE_EKYC_THRESHOLD_VND
}
