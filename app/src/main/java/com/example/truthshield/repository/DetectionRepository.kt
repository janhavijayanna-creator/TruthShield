package com.example.truthshield.repository

import com.example.truthshield.data.Detection
import com.google.firebase.firestore.FirebaseFirestore
import com.example.truthshield.ui.model.DashboardStats

class DetectionRepository {

    private val db = FirebaseFirestore.getInstance()

    fun saveDetection(
        verdict: String,
        confidence: Int,
        reason: String,
        screenshotPath: String,
        appName: String,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {

        val document = db.collection("detections").document()

        val detection = Detection(
            id = document.id,
            verdict = verdict,
            confidence = confidence,
            reason = reason,
            screenshotPath = screenshotPath,
            appName = appName,
            timestamp = System.currentTimeMillis()
        )

        document
            .set(detection)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }

    fun getDetections(
        onResult: (List<Detection>) -> Unit
    ) {

        db.collection("detections")
            .orderBy(
                "timestamp",
                com.google.firebase.firestore.Query.Direction.DESCENDING
            )
            .get()
            .addOnSuccessListener { result ->

                val list = mutableListOf<Detection>()

                for (document in result) {

                    val detection =
                        document.toObject(Detection::class.java)
                            .copy(id = document.id)

                    list.add(detection)
                }

                onResult(list)
            }
            .addOnFailureListener { e ->

                android.util.Log.e(
                    "TruthShield",
                    "Failed to load detections",
                    e
                )

                onResult(emptyList())
            }
    }
    fun getDashboardStats(
        onResult: (DashboardStats) -> Unit
    ) {

        db.collection("detections")
            .get()
            .addOnSuccessListener { result ->

                val detections =
                    result.toObjects(Detection::class.java)

                val total = detections.size

                val ai = detections.count {
                    it.verdict.contains("AI", ignoreCase = true)
                }

                val human = detections.count {
                    it.verdict.contains("Human", ignoreCase = true)
                }

                val averageConfidence =
                    if (detections.isNotEmpty()) {
                        detections.sumOf { it.confidence } / detections.size
                    } else {
                        0
                    }

                onResult(
                    DashboardStats(
                        total = total,
                        ai = ai,
                        human = human,
                        averageConfidence = averageConfidence
                    )
                )
            }
            .addOnFailureListener {

                onResult(
                    DashboardStats()
                )

            }
    }
    fun clearHistory(
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        db.collection("detections")
            .get()
            .addOnSuccessListener { result ->

                val batch = db.batch()

                result.documents.forEach {
                    batch.delete(it.reference)
                }

                batch.commit()
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { onFailure(it) }
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }
}