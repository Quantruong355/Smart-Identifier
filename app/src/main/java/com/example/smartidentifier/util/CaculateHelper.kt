package com.example.smartidentifier.util

import android.graphics.Rect
import android.graphics.RectF

fun calculateScaleRect(
        boundingBox: Rect,
        imageWidth: Int,
        imagetHeight: Int,
        screenWidth: Float,
        screenHeight: Float
): RectF {
    val scaleX = screenWidth / imageWidth
    val scaleY = screenHeight / imagetHeight

    return RectF(
        boundingBox.left * scaleX,
        boundingBox.right * scaleX,
        boundingBox.top * scaleY,
        boundingBox.bottom * scaleY
    )
}