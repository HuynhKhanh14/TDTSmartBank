package com.tdtu.smartbank.ai

import com.tdtu.smartbank.BuildConfig
import com.tdtu.smartbank.utils.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

enum class ChatActionRoute(val labelEn: String, val labelVi: String, val route: String) {
    PHONE_TOPUP("Go to Phone Top-Up", "Đến Nạp tiền điện thoại", "utilities/phone"),
    MONTHLY_BILLS("Pay Electricity & Water Bills", "Thanh toán hóa đơn Điện & Nước", "utilities/bills"),
    MONTHLY_TRANSACTIONS("View Monthly Transactions", "Xem giao dịch trong tháng", "accounts/history"),
    TRANSFER("Transfer Money", "Chuyển tiền ngay", "accounts/transfer"),
    NEAREST_BRANCH("Find Nearest Bank Branch", "Tìm chi nhánh gần nhất", "map"),
    LIFESTYLE("Book Flights, Hotels & Tickets", "Đặt vé máy bay, phim, khách sạn", "utilities/lifestyle");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.VI) labelVi else labelEn
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val actionLinks: List<ChatActionRoute> = emptyList()
)

class GeminiChatService {
    private val client = OkHttpClient()

    suspend fun sendMessage(
        prompt: String,
        checkingBalanceVnd: Double,
        savingBalanceVnd: Double,
        language: AppLanguage = AppLanguage.EN
    ): AiChatMessage = withContext(Dispatchers.IO) {
        val suggestedLinks = detectActionLinks(prompt)
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isBlank()) {
            return@withContext AiChatMessage(
                id = System.nanoTime().toString(),
                isUser = false,
                text = buildOfflineGuidance(prompt, checkingBalanceVnd, savingBalanceVnd, language),
                actionLinks = suggestedLinks
            )
        }

        try {
            val langInstruction = if (language == AppLanguage.VI) "Respond in Vietnamese." else "Respond in English."
            val systemContext = """
                You are TDT SmartBank's mobile banking AI assistant.
                $langInstruction
                Customer Checking Balance: ${"%,.0f".format(checkingBalanceVnd)} VND.
                Customer Saving Balance: ${"%,.0f".format(savingBalanceVnd)} VND.
                Keep responses concise, helpful, and mention the quick action buttons below when relevant.
            """.trimIndent()

            val bodyJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", "$systemContext\n\nUser: $prompt"))
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext AiChatMessage(
                        id = System.nanoTime().toString(),
                        isUser = false,
                        text = buildOfflineGuidance(prompt, checkingBalanceVnd, savingBalanceVnd, language),
                        actionLinks = suggestedLinks
                    )
                }
                val json = JSONObject(raw)
                val text = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                    ?: buildOfflineGuidance(prompt, checkingBalanceVnd, savingBalanceVnd, language)

                AiChatMessage(
                    id = System.nanoTime().toString(),
                    isUser = false,
                    text = text.trim(),
                    actionLinks = suggestedLinks
                )
            }
        } catch (_: Exception) {
            AiChatMessage(
                id = System.nanoTime().toString(),
                isUser = false,
                text = buildOfflineGuidance(prompt, checkingBalanceVnd, savingBalanceVnd, language),
                actionLinks = suggestedLinks
            )
        }
    }

    private fun detectActionLinks(prompt: String): List<ChatActionRoute> {
        val q = prompt.lowercase()
        val links = mutableListOf<ChatActionRoute>()
        if (q.contains("phone") || q.contains("top") || q.contains("điện thoại") || q.contains("nạp")) {
            links.add(ChatActionRoute.PHONE_TOPUP)
        }
        if (q.contains("bill") || q.contains("electric") || q.contains("water") || q.contains("hóa đơn") || q.contains("điện") || q.contains("nước")) {
            links.add(ChatActionRoute.MONTHLY_BILLS)
        }
        if (q.contains("transaction") || q.contains("history") || q.contains("month") || q.contains("giao dịch")) {
            links.add(ChatActionRoute.MONTHLY_TRANSACTIONS)
        }
        if (q.contains("transfer") || q.contains("send") || q.contains("chuyển tiền")) {
            links.add(ChatActionRoute.TRANSFER)
        }
        if (q.contains("branch") || q.contains("map") || q.contains("near") || q.contains("chi nhánh")) {
            links.add(ChatActionRoute.NEAREST_BRANCH)
        }
        if (q.contains("flight") || q.contains("movie") || q.contains("hotel") || q.contains("vé")) {
            links.add(ChatActionRoute.LIFESTYLE)
        }
        if (links.isEmpty()) {
            links.add(ChatActionRoute.MONTHLY_TRANSACTIONS)
            links.add(ChatActionRoute.MONTHLY_BILLS)
        }
        return links.distinct()
    }

    private fun buildOfflineGuidance(
        prompt: String,
        checkingBalanceVnd: Double,
        savingBalanceVnd: Double,
        language: AppLanguage
    ): String {
        val q = prompt.lowercase()
        if (language == AppLanguage.VI) {
            return when {
                q.contains("phone") || q.contains("nạp") || q.contains("điện thoại") ->
                    "Bạn có thể nạp tiền Viettel, Mobifone hoặc Vinaphone từ tài khoản thanh toán (${"%,.0f".format(checkingBalanceVnd)} VND). Nhấn nút bên dưới để mở mục Nạp điện thoại."
                q.contains("bill") || q.contains("hóa đơn") || q.contains("điện") || q.contains("nước") ->
                    "Hóa đơn điện EVN và nước SAWACO trong tháng của bạn đã sẵn sàng thanh toán 1 chạm với bảo mật 2FA."
                q.contains("transaction") || q.contains("giao dịch") ->
                    "Bạn có thể xem toàn bộ giao dịch trong tháng của tài khoản thanh toán và tiết kiệm tại Lịch sử giao dịch."
                q.contains("branch") || q.contains("chi nhánh") ->
                    "Chi nhánh gần nhất là TDT SmartBank - Cơ sở Tân Phong (19 Nguyễn Hữu Thọ). Mở Bản đồ để xem đường đi bộ ngắn nhất."
                else ->
                    "Số dư tài khoản thanh toán là ${"%,.0f".format(checkingBalanceVnd)} VND và tiết kiệm là ${"%,.0f".format(savingBalanceVnd)} VND. Hãy chọn các phím tắt bên dưới."
            }
        }
        return when {
            q.contains("phone") || q.contains("nạp") ->
                "You can top up Viettel, Mobifone, or Vinaphone directly from your Checking account (${"%,.0f".format(checkingBalanceVnd)} VND). Tap the button below to open Phone Top-Up."
            q.contains("bill") || q.contains("electric") || q.contains("water") ->
                "Your monthly EVN electricity and SAWACO water bills are ready for 1-tap 2FA settlement. Open Monthly Bills below."
            q.contains("transaction") || q.contains("history") ->
                "You can inspect all Checking, Saving, and Utility transactions for this month in Transaction History."
            q.contains("branch") || q.contains("map") ->
                "Our nearest branch is TDT SmartBank - Tan Phong Campus (19 Nguyen Huu Tho). Open the Branch Map for the shortest walking route."
            else ->
                "Your Checking balance is ${"%,.0f".format(checkingBalanceVnd)} VND and Saving balance is ${"%,.0f".format(savingBalanceVnd)} VND. Use the quick links below to jump directly to any banking activity."
        }
    }
}
