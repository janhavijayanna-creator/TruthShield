package com.example.truthshield.ai

import com.example.truthshield.model.AnalysisResult

object ResultParser {

    fun parse(text: String): AnalysisResult {

        var verdict = "Unknown"
        var confidence = "0"
        val reasonBuilder = StringBuilder()

        text.lines().forEach { line ->

            val cleaned = line.trim()

            when {

                cleaned.startsWith("Verdict", true) -> {

                    verdict = cleaned
                        .substringAfter(":")
                        .trim()
                }

                cleaned.startsWith("Confidence", true) -> {
                    confidence = cleaned
                        .substringAfter(":")
                        .replace("%", "")
                        .trim()


                }

                cleaned.startsWith("Reason", true) -> {

                    reasonBuilder.append(

                        cleaned
                            .substringAfter(":")
                            .trim()

                    )
                }

                reasonBuilder.isNotEmpty() -> {

                    reasonBuilder.append("\n")
                    reasonBuilder.append(cleaned)
                }
            }
        }

        return AnalysisResult(

            verdict = verdict,

            confidence = confidence,

            reason = reasonBuilder.toString()

        )
    }
}