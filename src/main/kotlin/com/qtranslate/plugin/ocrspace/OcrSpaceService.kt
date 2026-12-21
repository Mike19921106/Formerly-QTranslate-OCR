package com.qtranslate.plugin.ocrspace

import com.github.ahatem.qtranslate.api.plugin.ServiceError
import com.github.ahatem.qtranslate.api.plugin.SupportedLanguages
import com.github.ahatem.qtranslate.api.ocr.OCR
import com.github.ahatem.qtranslate.api.ocr.OCRRequest
import com.github.ahatem.qtranslate.api.ocr.OCRResponse
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Err

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import com.google.gson.JsonParser
import java.io.File
import java.nio.file.Path
import java.util.Base64
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

class OcrSpaceService(
    private val settings: OcrSpaceSettings
) : OCR {
    override val key = "ocrspace-service"
    override val name = "OCR.Space Engine"
    override val version = pluginVersion
    override val supportedLanguages: SupportedLanguages = SupportedLanguages.All

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    override suspend fun extractText(request: OCRRequest): Result<OCRResponse, ServiceError> {
        val (currentApiKey, keySource) = resolveApiKey()
        val currentEngine = settings.ocrEngine.ifBlank { "2" }

        if (currentApiKey.isBlank()) {
            val message = when (keySource) {
                "pb-locked-or-unparsed" ->
                    "設定檔可能仍在載入或被鎖定，請完全結束 QTranslate（含系統匣）後重啟，或至設定頁確認 API Key"
                else ->
                    "請至外掛設定頁面輸入 OCR.Space API Key"
            }
            return Err(ServiceError.ConfigurationError(message))
        }

        val imageBytes = request.image.bytes
        val reqLanguage = request.language.toString()

        val base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes)

        val ocrLang = when (reqLanguage.lowercase()) {
            "zh-tw", "zh-hk" -> "cht"
            "zh-cn", "zh" -> "chs"
            "ja" -> "jpn"
            "ko" -> "kor"
            "fr" -> "fre"
            "de" -> "ger"
            "es" -> "spa"
            "ru" -> "rus"
            else -> "eng"
        }

        val requestBody = FormBody.Builder()
            .add("apikey", currentApiKey)
            .add("base64image", base64Image)
            .add("language", ocrLang)
            .add("ocrengine", currentEngine)
            .add("scale", "true")
            .build()

        val apiReq = Request.Builder()
            .url("https://api.ocr.space/parse/image")
            .post(requestBody)
            .build()

        return try {
            withContext(Dispatchers.IO) {
                client.newCall(apiReq).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@use Err(ServiceError.NetworkError("HTTP 錯誤: ${response.code}"))
                    }

                    val responseText = response.body?.string() ?: ""
                    if (responseText.isBlank()) {
                        return@use Err(ServiceError.InvalidResponseError("API 回傳空值"))
                    }

                    val json = JsonParser.parseString(responseText).asJsonObject
                    val parsedResults = json.getAsJsonArray("ParsedResults")

                    if (parsedResults != null && parsedResults.size() > 0) {
                        val text = parsedResults[0].asJsonObject.get("ParsedText").asString.trim()
                        Ok(OCRResponse(text = text, confidence = null, detectedLanguage = null))
                    } else {
                        Err(ServiceError.InvalidResponseError("無法解析圖片文字"))
                    }
                }
            }
        } catch (e: Exception) {
            Err(ServiceError.UnknownError(e.message ?: "未知錯誤"))
        }
    }

    private suspend fun resolveApiKey(): Pair<String, String> {
        // 1. 優先讀記憶體中的 settings；開機瞬間若為空則短暫重試
        var key = settings.apiKey.trim()
        if (key.isNotEmpty()) return key to "settings"

        repeat(3) {
            delay(500)
            key = settings.apiKey.trim()
            if (key.isNotEmpty()) return key to "settings-retry"
        }

        // 2. 備援：以 JAR 位置反推 datastore，避免開機工作目錄跑掉
        val candidateFiles = buildCandidatePreferenceFiles()
        var anyFileExists = false

        for (file in candidateFiles) {
            if (!file.exists()) continue
            anyFileExists = true
            try {
                val rawContent = withContext(Dispatchers.IO) {
                    file.readText(Charsets.ISO_8859_1)
                }
                val matcher = Pattern.compile("apiKey.*?([A-Za-z0-9_-]{10,})").matcher(rawContent)
                if (matcher.find()) {
                    val parsed = (matcher.group(1) ?: "").trim()
                    if (parsed.isNotEmpty()) {
                        return parsed to "preferences_pb"
                    }
                }
            } catch (_: Exception) {
                // 檔案可能正被寫入或鎖定
            }
        }

        return "" to if (anyFileExists) "pb-locked-or-unparsed" else "missing"
    }

private fun buildCandidatePreferenceFiles(): List<File> {
        val fileName = "plugin_com.qtranslate.plugin.ocrspace.preferences_pb"
        val results = mutableListOf<File>()

        val jarPath: Path? = try {
            val uri = OcrSpaceService::class.java.protectionDomain?.codeSource?.location?.toURI()
            if (uri != null) Path.of(uri) else null
        } catch (_: Exception) {
            null
        }

        var current: Path? = jarPath?.parent
        repeat(3) {
            val dir = current ?: return@repeat
            results += dir.resolve("datastore").resolve(fileName).toFile()
            results += dir.resolve(fileName).toFile()
            current = dir.parent
        }

        val appData = System.getenv("APPDATA")
        if (!appData.isNullOrBlank()) {
            results += File(appData, "QTranslate/datastore/$fileName")
        }

        return results.distinctBy { it.absolutePath }
    }
}