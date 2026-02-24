package com.example.smartidentifier

import android.graphics.Rect

data class DetectedObjectState(
    val boundingBox: Rect,
    val label: String
)
