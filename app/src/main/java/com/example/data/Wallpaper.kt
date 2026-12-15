package com.example.data

data class Wallpaper(
    val id: String,
    val title: String,
    val category: String,
    val resolution: String = "7680x4320 8K UHD",
    val imageUrl: String,
    val drawableResId: Int? = null,
    val downloads: Int = 1240,
    val isFavorite: Boolean = false,
    val isAiGenerated: Boolean = false,
    val isWallpaperOfTheDay: Boolean = false
)
