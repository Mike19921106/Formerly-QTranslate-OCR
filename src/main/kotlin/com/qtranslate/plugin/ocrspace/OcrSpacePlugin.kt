package com.qtranslate.plugin.ocrspace

import com.github.ahatem.qtranslate.api.plugin.Plugin
import com.github.ahatem.qtranslate.api.plugin.Service
import com.github.ahatem.qtranslate.api.plugin.ServiceError
import com.github.ahatem.qtranslate.api.plugin.PluginContext
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.Ok
import com.google.gson.JsonParser

import com.github.ahatem.qtranslate.api.plugin.PluginSettings
import com.github.ahatem.qtranslate.api.settings.Setting
import com.github.ahatem.qtranslate.api.settings.SettingType
import com.github.ahatem.qtranslate.api.settings.SettingGroup
import com.github.ahatem.qtranslate.api.settings.SettingGroups

val pluginVersion: String by lazy {
    try {
        val jsonText = OcrSpacePlugin::class.java.getResourceAsStream("/plugin.json")?.bufferedReader()?.readText()
        if (jsonText != null) {
            JsonParser.parseString(jsonText).asJsonObject.get("version").asString
        } else {
            "1.0.0"
        }
    } catch (e: Exception) {
        "1.0.0"
    }
}

@SettingGroups(
    SettingGroup(key = "auth", title = "Authentication", order = 10)
)
class OcrSpaceSettings : PluginSettings.Configurable() {

    @field:Setting(
        label       = "OCR.Space API Key",
        description = "請輸入您在 OCR.Space 註冊的 API Key",
        type        = SettingType.TEXT,
        isRequired  = true,
        group       = "auth",
        order       = 10
    )
    var apiKey: String = ""

    @field:Setting(
        label        = "OCR 引擎 (Engine)",
        description  = "Engine 1 適合一般文字，Engine 2 適合亞洲語言",
        type         = SettingType.DROPDOWN,
        options      = "1,2,3,5",
        defaultValue = "2",
        group        = "auth",
        order        = 20
    )
    var ocrEngine: String = "2"
}

class OcrSpacePlugin : Plugin<OcrSpaceSettings> {
    private val settings = OcrSpaceSettings()

    val key = "com.qtranslate.plugin.ocrspace"
    val name = "OCR.Space"

    override fun getSettings(): OcrSpaceSettings = settings

    override suspend fun initialize(context: PluginContext): Result<Unit, ServiceError> {
        return Ok(Unit)
    }

    override fun getServices(): List<Service> {
        return listOf(OcrSpaceService(settings))
    }
}