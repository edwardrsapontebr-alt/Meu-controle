package com.meucontrole.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Ícones disponíveis para categorias personalizadas. */
val CategoryIconOptions: Map<String, ImageVector> = mapOf(
    "restaurant" to Icons.Default.Restaurant,
    "directions_car" to Icons.Default.DirectionsCar,
    "home" to Icons.Default.Home,
    "receipt" to Icons.Default.Receipt,
    "favorite" to Icons.Default.Favorite,
    "movie" to Icons.Default.Movie,
    "shopping_bag" to Icons.Default.ShoppingBag,
    "work" to Icons.Default.Work,
    "laptop" to Icons.Default.Laptop,
    "category" to Icons.Default.Category
)

fun iconFor(key: String): ImageVector = CategoryIconOptions[key] ?: Icons.Default.Category

val CategoryColorOptions: List<Long> = listOf(
    0xFFEF6C00, 0xFF1565C0, 0xFF6A1B9A, 0xFF00838F, 0xFFC62828,
    0xFF558B2F, 0xFFAD1457, 0xFF2E7D32, 0xFF0277BD, 0xFF616161,
    0xFFF9A825, 0xFF5D4037
)

fun colorFromArgb(argb: Long): Color = Color(argb)
