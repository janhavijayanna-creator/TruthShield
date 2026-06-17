package com.example.truthshield.repository

import com.google.firebase.firestore.FirebaseFirestore

class DetectionRepository {

    private val db = FirebaseFirestore.getInstance()

    fun getDetections(
        onResult: (List<String>) -> Unit
    ) {

        db.collection("detections")
            .get()
            .addOnSuccessListener { result ->

                val list = mutableListOf<String>()

                for (document in result) {

                    val verdict =
                        document.getString("verdict") ?: ""

                    val confidence =
                        document.getLong("confidence") ?: 0

                    list.add(
                        "$verdict - $confidence%"
                    )
                }

                onResult(list)
            }
    }

    fun saveDetection(
        verdict: String,
        confidence: Int
    ) {

        val detection = hashMapOf(
            "verdict" to verdict,
            "confidence" to confidence
        )

        db.collection("detections")
            .add(detection)
    }
}

