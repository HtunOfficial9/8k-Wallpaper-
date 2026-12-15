package com.example.data

import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class WallpaperRepository {
    private val initialWallpapers = listOf(
        Wallpaper(
            id = "w1",
            title = "Alpine Northern Lights 8K",
            category = "Nature",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1519681393784-d120267933ba?auto=format&fit=crop&w=2400&q=80",
            drawableResId = R.drawable.img_wall_nature_1797346025345,
            downloads = 12450,
            isFavorite = true,
            isWallpaperOfTheDay = true
        ),
        Wallpaper(
            id = "w2",
            title = "Cyberpunk Neo Tokyo",
            category = "Sci-Fi",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1514565131-fce0801e5785?auto=format&fit=crop&w=2400&q=80",
            drawableResId = R.drawable.img_wall_cyber_1797346026550,
            downloads = 8920,
            isFavorite = false
        ),
        Wallpaper(
            id = "w3",
            title = "Deep Space Cosmic Nebula",
            category = "Sci-Fi",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?auto=format&fit=crop&w=2400&q=80",
            drawableResId = R.drawable.img_wall_space_1797346025282,
            downloads = 15340,
            isFavorite = true
        ),
        Wallpaper(
            id = "w4",
            title = "Cyberpunk Mech Mecha Warrior",
            category = "Anime",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1634017839464-5c339ebe3cb4?auto=format&fit=crop&w=2400&q=80",
            downloads = 9420,
            isFavorite = false
        ),
        Wallpaper(
            id = "w5",
            title = "Minimalist Zen Mountain Fog",
            category = "Minimalist",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=2400&q=80",
            downloads = 7980,
            isFavorite = false
        ),
        Wallpaper(
            id = "w6",
            title = "Anime Fantasy Floating Castle",
            category = "Anime",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?auto=format&fit=crop&w=2400&q=80",
            downloads = 11200,
            isFavorite = false
        ),
        Wallpaper(
            id = "w7",
            title = "Vibrant Autumn Forest Sunset",
            category = "Nature",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1473448912268-2022ce9509d8?auto=format&fit=crop&w=2400&q=80",
            downloads = 8120,
            isFavorite = false
        ),
        Wallpaper(
            id = "w8",
            title = "Minimalist Geometric Pastel Gradient",
            category = "Minimalist",
            resolution = "7680x4320 8K UHD",
            imageUrl = "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?auto=format&fit=crop&w=2400&q=80",
            downloads = 6830,
            isFavorite = false
        )
    )

    private val _wallpapers = MutableStateFlow(initialWallpapers)
    val wallpapers: StateFlow<List<Wallpaper>> = _wallpapers.asStateFlow()

    fun toggleFavorite(id: String) {
        _wallpapers.update { list ->
            list.map { w ->
                if (w.id == id) w.copy(isFavorite = !w.isFavorite) else w
            }
        }
    }

    fun addWallpaper(wallpaper: Wallpaper) {
        _wallpapers.update { listOf(wallpaper) + it }
    }
}
