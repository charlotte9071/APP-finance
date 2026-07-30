package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryMeta(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

object CategoryUtils {
    val categories = listOf(
        CategoryMeta("Alimentação", Icons.Default.Restaurant, Color(0xFFF97316)),
        CategoryMeta("Transporte", Icons.Default.DirectionsCar, Color(0xFF3B82F6)),
        CategoryMeta("Moradia", Icons.Default.Home, Color(0xFF8B5CF6)),
        CategoryMeta("Lazer", Icons.Default.SportsEsports, Color(0xFFEC4899)),
        CategoryMeta("Saúde", Icons.Default.MedicalServices, Color(0xFFEF4444)),
        CategoryMeta("Educação", Icons.Default.School, Color(0xFF6366F1)),
        CategoryMeta("Salário", Icons.Default.Payments, Color(0xFF10B981)),
        CategoryMeta("Freelance", Icons.Default.Work, Color(0xFF14B8A6)),
        CategoryMeta("Investimentos", Icons.Default.TrendingUp, Color(0xFF0284C7)),
        CategoryMeta("Outros", Icons.Default.Category, Color(0xFF64748B))
    )

    fun getCategoryMeta(name: String): CategoryMeta {
        return categories.find { it.name.equals(name, ignoreCase = true) }
            ?: CategoryMeta(name, Icons.Default.Category, Color(0xFF64748B))
    }
}
