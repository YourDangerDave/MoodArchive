package com.example.moodarchive.data.model

enum class Emotion(val emoji: String, val label: String, val colorRed: Int, val colorGreen: Int, val colorBlue: Int) {
    HAPPY("😊", "Счастье", 76, 175, 80),
    SAD("😢", "Грусть", 33, 150, 243),
    ANGRY("😠", "Злость", 244, 67, 54),
    ANXIOUS("😰", "Тревога", 255, 152, 0),
    CALM("😌", "Спокойствие", 156, 39, 176),
    EXCITED("🤩", "Воодушевление", 255, 87, 34),
    GRATEFUL("🙏", "Благодарность", 0, 188, 212),
    NEUTRAL("😐", "Нейтралитет", 96, 125, 139);

    val color: androidx.compose.ui.graphics.Color
        get() = androidx.compose.ui.graphics.Color(colorRed, colorGreen, colorBlue)
}