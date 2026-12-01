package com.pindoustudio.app.engine.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Base64
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure Android-SDK HTTP/JSON multi-protocol AI image-editing client.
 * Supports Gemini Native (`:generateContent`), OpenAI (`/images/edits`), and
 * OpenAI-compatible Chat Multimodal relays without bloating APK dependencies.
 */
internal object AiPixelRedrawClient {

    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 110_000

    fun validateEndpointUrl(rawUrl: String): String {
        val clean = rawUrl.trim().trimEnd('/')
        if (clean.isEmpty()) throw IllegalArgumentException("请填写接口 Base URL")
        if (clean.startsWith("http://", ignoreCase = true)) {
            val host = runCatching { URL(clean).host.lowercase() }.getOrDefault("")
            if (host != "127.0.0.1" && host != "10.0.2.2" && host != "localhost") {
                throw IllegalArgumentException("出于网络安全限制，外部接口请使用 https:// 协议（本机调试可使用 10.0.2.2 / 127.0.0.1）")
            }
        } else if (!clean.startsWith("https://", ignoreCase = true)) {
            throw IllegalArgumentException("接口地址须以 https:// 开头")
        }
        return clean
    }

    fun closestApiSize(w: Int, h: Int): String {
        val ratio = w.toFloat() / max(1, h)
        return when {
            ratio >= 1.2f -> "1536x1024"
            ratio <= 0.83f -> "1024x1536"
            else -> "1024x1024"
        }
    }

    fun testConnection(config: AiEndpointConfig): String {
        val cleanKey = config.apiKey.trim()
        if (cleanKey.isEmpty()) return "未填写 API Key（仍可使用下方「复制定制 Prompt + 手动导入 AI 图」零门槛方案）"
        val base = validateEndpointUrl(config.baseUrl)
        val probeUrl = when (config.protocol) {
            AiApiProtocol.GEMINI_NATIVE -> "$base/models?key=$cleanKey"
            AiApiProtocol.OPENAI_IMAGES_EDIT, AiApiProtocol.OPENAI_CHAT_IMAGE -> "$base/models"
            AiApiProtocol.MANAGED_CLOUD -> "$base/health"
        }
        val conn = (URL(probeUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 15_000
            if (config.protocol != AiApiProtocol.GEMINI_NATIVE) {
                setRequestProperty("Authorization", "Bearer $cleanKey")
            }
        }
        return try {
            val code = conn.responseCode
            if (code in 200..299) {
                "连接成功 (HTTP $code) · ${config.protocol.label} 可用"
            } else {
                val errBody = (conn.errorStream ?: conn.inputStream)?.bufferedReader()?.readText().orEmpty().take(180)
                throw RuntimeException("接口返回 HTTP $code: $errBody")
            }
        } finally {
            conn.disconnect()
        }
    }

    fun redrawPixelArt(
        sourceBmp: Bitmap,
        prompt: String,
        config: AiEndpointConfig
    ): Bitmap {
        val cleanKey = config.apiKey.trim()
        if (cleanKey.isEmpty()) {
            throw IllegalStateException("尚未配置 API Key，请点击右上角「配置 AI 接口」，或复制提示词至外部生图后导入。")
        }
        val base = validateEndpointUrl(config.baseUrl)
        val pngBytes = encodeBoundedPng(sourceBmp, maxSide = 1024)
        val model = config.model.trim().ifBlank { config.protocol.defaultModel }

        val outBytes = when (config.protocol) {
            AiApiProtocol.GEMINI_NATIVE -> callGeminiNative(base, cleanKey, model, prompt, pngBytes)
            AiApiProtocol.OPENAI_IMAGES_EDIT -> callOpenAiImagesEdit(
                base, cleanKey, model, prompt, pngBytes, closestApiSize(sourceBmp.width, sourceBmp.height)
            )
            AiApiProtocol.OPENAI_CHAT_IMAGE -> callOpenAiChatImage(base, cleanKey, model, prompt, pngBytes)
            AiApiProtocol.MANAGED_CLOUD -> callManagedCloudGateway(base, cleanKey, model, prompt, pngBytes)
        }
        return BitmapFactory.decodeByteArray(outBytes, 0, outBytes.size)
            ?: throw RuntimeException("AI 返回的图片字节流无法解码，请重试或更换模型")
    }

    private fun callGeminiNative(
        base: String,
        apiKey: String,
        model: String,
        prompt: String,
        pngBytes: ByteArray
    ): ByteArray {
        val cleanModel = model.removePrefix("models/")
        val endpoint = "$base/models/$cleanModel:generateContent"
        val b64In = Base64.getEncoder().encodeToString(pngBytes)

        val parts = JSONArray()
            .put(JSONObject().put("text", prompt))
            .put(
                JSONObject().put(
                    "inlineData",
                    JSONObject().put("mimeType", "image/png").put("data", b64In)
                )
            )
        val payload = JSONObject()
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
            .put("generationConfig", JSONObject().put("responseModalities", JSONArray().put("TEXT").put("IMAGE")))

        val respText = postJson(
            urlStr = endpoint,
            jsonBody = payload.toString(),
            headers = mapOf("x-goog-api-key" to apiKey)
        )
        return extractImageBytesFromGeminiJson(respText)
    }

    private fun callOpenAiImagesEdit(
        base: String,
        apiKey: String,
        model: String,
        prompt: String,
        pngBytes: ByteArray,
        sizeStr: String
    ): ByteArray {
        val boundary = "----PindouStudioAi${System.currentTimeMillis()}"
        val out = ByteArrayOutputStream()
        fun writeField(name: String, value: String) {
            out.write("--$boundary\r\nContent-Disposition: form-data; name=\"$name\"\r\n\r\n$value\r\n".toByteArray(Charsets.UTF_8))
        }
        writeField("model", model)
        writeField("prompt", prompt)
        writeField("size", sizeStr)
        writeField("n", "1")
        out.write(
            ("--$boundary\r\nContent-Disposition: form-data; name=\"image\"; filename=\"source.png\"\r\n" +
                "Content-Type: image/png\r\n\r\n").toByteArray(Charsets.UTF_8)
        )
        out.write(pngBytes)
        out.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))

        val conn = (URL("$base/images/edits").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        val respText = executeRequest(conn, out.toByteArray())
        return extractImageBytesFromOpenAiImagesJson(respText)
    }

    private fun callOpenAiChatImage(
        base: String,
        apiKey: String,
        model: String,
        prompt: String,
        pngBytes: ByteArray
    ): ByteArray {
        val b64In = Base64.getEncoder().encodeToString(pngBytes)
        val contentArr = JSONArray()
            .put(JSONObject().put("type", "text").put("text", prompt))
            .put(
                JSONObject()
                    .put("type", "image_url")
                    .put("image_url", JSONObject().put("url", "data:image/png;base64,$b64In"))
            )
        val payload = JSONObject()
            .put("model", model)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", contentArr)))
            .put("max_tokens", 4096)

        val respText = postJson(
            urlStr = "$base/chat/completions",
            jsonBody = payload.toString(),
            headers = mapOf("Authorization" to "Bearer $apiKey")
        )
        return extractImageBytesFromOpenAiChatJson(respText)
    }

    private fun callManagedCloudGateway(
        base: String,
        token: String,
        model: String,
        prompt: String,
        pngBytes: ByteArray
    ): ByteArray {
        val b64In = Base64.getEncoder().encodeToString(pngBytes)
        val payload = JSONObject()
            .put("model", model)
            .put("prompt", prompt)
            .put("image_b64", b64In)
        val respText = postJson(
            urlStr = "$base/pindou/redraw",
            jsonBody = payload.toString(),
            headers = mapOf("Authorization" to "Bearer $token")
        )
        val root = JSONObject(respText)
        val outB64 = root.optString("image_b64")
        if (outB64.isNotBlank()) return decodeBase64Flexible(outB64)
        val dataUrl = root.optString("image_url")
        extractDataUrlOrRemoteUrl(dataUrl)?.let { return it }
        throw RuntimeException("托管网关返回缺少 image_b64 或 image_url")
    }

    private fun postJson(urlStr: String, jsonBody: String, headers: Map<String, String>): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return executeRequest(conn, jsonBody.toByteArray(Charsets.UTF_8))
    }

    private fun executeRequest(conn: HttpURLConnection, body: ByteArray): String {
        return try {
            conn.outputStream.use { it.write(body) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
            if (code !in 200..299) {
                throw RuntimeException("AI 接口返回 HTTP $code: ${text.take(260)}")
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    internal fun extractImageBytesFromGeminiJson(jsonText: String): ByteArray {
        val root = JSONObject(jsonText)
        val candidates = root.optJSONArray("candidates") ?: throw RuntimeException("Gemini 返回缺少 candidates 字段")
        for (ci in 0 until candidates.length()) {
            val parts = candidates.optJSONObject(ci)?.optJSONObject("content")?.optJSONArray("parts") ?: continue
            for (pi in 0 until parts.length()) {
                val part = parts.optJSONObject(pi) ?: continue
                val inline = part.optJSONObject("inlineData") ?: part.optJSONObject("inline_data")
                val b64 = inline?.optString("data").orEmpty()
                if (b64.isNotBlank()) return decodeBase64Flexible(b64)
                val text = part.optString("text")
                extractDataUrlOrRemoteUrl(text)?.let { return it }
            }
        }
        throw RuntimeException("Gemini 返回成功但未包含生成的图像数据，请确认所选模型支持图像输出")
    }

    internal fun extractImageBytesFromOpenAiImagesJson(jsonText: String): ByteArray {
        val root = JSONObject(jsonText)
        val data = root.optJSONArray("data") ?: throw RuntimeException("AI 图像接口返回缺少 data 数组")
        if (data.length() == 0) throw RuntimeException("AI 接口未返回图像结果")
        val first = data.getJSONObject(0)
        val b64 = first.optString("b64_json")
        if (b64.isNotBlank()) return decodeBase64Flexible(b64)
        val urlStr = first.optString("url")
        if (urlStr.isNotBlank()) return downloadBytes(urlStr)
        throw RuntimeException("AI 返回结果缺少 b64_json 与 url")
    }

    internal fun extractImageBytesFromOpenAiChatJson(jsonText: String): ByteArray {
        val root = JSONObject(jsonText)
        val choices = root.optJSONArray("choices") ?: throw RuntimeException("Chat 接口返回缺少 choices")
        for (ci in 0 until choices.length()) {
            val msg = choices.optJSONObject(ci)?.optJSONObject("message") ?: continue
            val images = msg.optJSONArray("images")
            if (images != null) {
                for (ii in 0 until images.length()) {
                    val item = images.optJSONObject(ii)
                    val imgUrl = item?.optJSONObject("image_url")?.optString("url")
                        ?: item?.optString("url").orEmpty()
                    extractDataUrlOrRemoteUrl(imgUrl)?.let { return it }
                }
            }
            val contentObj = msg.opt("content")
            if (contentObj is JSONArray) {
                for (pi in 0 until contentObj.length()) {
                    val part = contentObj.optJSONObject(pi) ?: continue
                    val imgUrl = part.optJSONObject("image_url")?.optString("url").orEmpty()
                    extractDataUrlOrRemoteUrl(imgUrl)?.let { return it }
                    extractDataUrlOrRemoteUrl(part.optString("text"))?.let { return it }
                }
            } else if (contentObj is String) {
                extractDataUrlOrRemoteUrl(contentObj)?.let { return it }
            }
        }
        throw RuntimeException("Chat 返回内容中未找到生成的图像（Base64 或图片链接）")
    }

    private fun extractDataUrlOrRemoteUrl(text: String): ByteArray? {
        if (text.isBlank()) return null
        val dataRegex = Regex("""data:image/[a-zA-Z0-9.+-]+;base64,([A-Za-z0-9+/=\r\n]+)""")
        dataRegex.find(text)?.let { m ->
            return decodeBase64Flexible(m.groupValues[1])
        }
        val mdImg = Regex("""!\[[^]]*]\((https?://[^)\s]+)\)""").find(text)
            ?: Regex("""(https?://[^\s)"']+\.(?:png|jpe?g|webp)[^\s)"']*)""", RegexOption.IGNORE_CASE).find(text)
        mdImg?.let { m ->
            return downloadBytes(m.groupValues[1])
        }
        return null
    }

    private fun decodeBase64Flexible(raw: String): ByteArray {
        val cleaned = raw.replace("\n", "").replace("\r", "").trim()
        return Base64.getDecoder().decode(cleaned)
    }

    private fun downloadBytes(urlStr: String): ByteArray {
        val clean = validateEndpointUrl(urlStr)
        val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = 45_000
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) throw RuntimeException("下载生成图失败 HTTP $code")
            conn.inputStream.readBytes()
        } finally {
            conn.disconnect()
        }
    }

    private fun encodeBoundedPng(src: Bitmap, maxSide: Int): ByteArray {
        val longest = max(src.width, src.height)
        val bmp = if (longest > maxSide) {
            val sc = maxSide.toFloat() / longest
            Bitmap.createScaledBitmap(
                src,
                max(1, (src.width * sc).roundToInt()),
                max(1, (src.height * sc).roundToInt()),
                true
            )
        } else {
            src
        }
        val bos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, bos)
        return bos.toByteArray()
    }
}
