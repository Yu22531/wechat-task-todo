package com.example.grouptasktodo

/**
 * 端侧 AI 接入点。默认不启用，规则引擎已能覆盖大部分模板化通知。
 * 下载离线模型后，在 App.onCreate() 里注入 OnDeviceAiAnalyzer 实例即可接管未命中规则的消息。
 */
interface AiAnalyzer {
    suspend fun analyze(rawText: String): ParsedTask?
}

class OnDeviceAiAnalyzer : AiAnalyzer {

    /**
     * 集成位置：用 llama.cpp Android JNI 或 MediaPipe LiteRT 加载本地模型。
     * 建议模型：Qwen2.5-1.5B-Instruct Q4_K_M（约 1GB，6GB+ 内存机型）。
     * 提示词要求模型只返回 JSON：{"title":"","deadline":"ISO8601 或 null","confidence":0-1}
     * 推理只在规则未命中时调用；失败时返回 null，由调用方落到「待确认」。
     */
    override suspend fun analyze(rawText: String): ParsedTask? = null

    companion object {
        const val MODEL_FILE = "qwen2.5-1.5b-instruct-q4_k_m.gguf"
    }
}
