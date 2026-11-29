package com.xinyu.companion.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.xinyu.companion.domain.settings.BubbleStyle

fun chatBubbleShape(
    style: BubbleStyle,
    isUser: Boolean,
): Shape = when (style) {
    BubbleStyle.COMPANION -> if (isUser) {
        RoundedCornerShape(20.dp, 20.dp, 5.dp, 20.dp)
    } else {
        RoundedCornerShape(5.dp, 20.dp, 20.dp, 20.dp)
    }
    BubbleStyle.CLEAN -> RoundedCornerShape(18.dp)
    BubbleStyle.COMPACT -> if (isUser) {
        RoundedCornerShape(14.dp, 14.dp, 4.dp, 14.dp)
    } else {
        RoundedCornerShape(4.dp, 14.dp, 14.dp, 14.dp)
    }
}

fun chatBubbleWidthFraction(
    style: BubbleStyle,
    isUser: Boolean,
): Float = when (style) {
    BubbleStyle.COMPANION -> if (isUser) 0.82f else 0.88f
    BubbleStyle.CLEAN -> if (isUser) 0.84f else 0.9f
    BubbleStyle.COMPACT -> if (isUser) 0.78f else 0.86f
}
