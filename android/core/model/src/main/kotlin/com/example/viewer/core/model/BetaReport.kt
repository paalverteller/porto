package com.example.viewer.core.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class ReportApp(val version: String, val build: String)

@Serializable
data class ReportDevice(val sdk: Int, val manufacturer: String, val locale: String)

@Serializable
data class ReportSurvey(
    val sources: List<String> = emptyList(),
    val always: String? = null,
    val missingFormat: String? = null,
)

@Serializable
data class BetaReport(
    val schema: Int = 1,
    val reportId: String,
    val generatedDay: String,
    val installDay: String,
    val daysSinceInstall: Int,
    val app: ReportApp,
    val device: ReportDevice,
    val counters: Map<String, Map<String, Long>>,
    val survey: ReportSurvey,
)

object ReportJson {
    private val json = Json { prettyPrint = true; encodeDefaults = true }

    fun encode(report: BetaReport): String = json.encodeToString(report)

    fun containsSensitivePath(payload: String): Boolean {
        val lowered = payload.lowercase()
        return lowered.contains("content://") ||
            lowered.contains("file://") ||
            lowered.contains("/storage/") ||
            lowered.contains("spool/")
    }
}

class MetricsBucket {
    private val values = LinkedHashMap<String, LinkedHashMap<String, Long>>()

    fun add(name: String, dimension: String, dayBucket: String, amount: Long = 1L) {
        val row = values.getOrPut(name) { LinkedHashMap() }
        val key = "$dimension@$dayBucket"
        row[key] = (row[key] ?: 0L) + amount
    }

    fun snapshot(): Map<String, Map<String, Long>> = values.mapValues { it.value.toMap() }
}
