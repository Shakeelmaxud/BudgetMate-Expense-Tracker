package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CategoryIconHelper {
  val availableIcons: List<Pair<String, ImageVector>> = listOf(
    "shopping_cart" to Icons.Default.ShoppingCart,
    "restaurant" to Icons.Default.Restaurant,
    "fastfood" to Icons.Default.Fastfood,
    "local_cafe" to Icons.Default.LocalCafe,
    "directions_car" to Icons.Default.DirectionsCar,
    "local_gas_station" to Icons.Default.LocalGasStation,
    "shopping_bag" to Icons.Default.ShoppingBag,
    "movie" to Icons.Default.Movie,
    "subscriptions" to Icons.Default.Subscriptions,
    "home" to Icons.Default.Home,
    "receipt" to Icons.Default.Receipt,
    "favorite" to Icons.Default.Favorite,
    "fitness_center" to Icons.Default.FitnessCenter,
    "school" to Icons.Default.School,
    "flight" to Icons.Default.Flight,
    "pets" to Icons.Default.Pets,
    "card_giftcard" to Icons.Default.CardGiftcard,
    "computer" to Icons.Default.Computer,
    "payments" to Icons.Default.Payments,
    "work" to Icons.Default.Work,
    "trending_up" to Icons.Default.TrendingUp,
    "savings" to Icons.Default.Savings
  )

  val availableColors: List<Long> = listOf(
    0xFF10B981L, // Emerald Green
    0xFF059669L, // Dark Teal
    0xFF0D9488L, // Teal
    0xFF3B82F6L, // Sky Blue
    0xFF6366F1L, // Indigo
    0xFF8B5CF6L, // Purple
    0xFFEC4899L, // Pink
    0xFFEF4444L, // Rose Red
    0xFFF97316L, // Orange
    0xFFF59E0BL, // Amber / Gold
    0xFF64748BL, // Slate Grey
    0xFF00796BL  // Deep Teal
  )

  fun getIcon(iconName: String): ImageVector = getIconForName(iconName)

  fun getIconForName(iconName: String): ImageVector {
    return when (iconName.lowercase(Locale.ROOT)) {
      "shopping_cart", "groceries", "cart" -> Icons.Default.ShoppingCart
      "restaurant", "food", "dining" -> Icons.Default.Restaurant
      "cafe", "coffee", "local_cafe" -> Icons.Default.LocalCafe
      "fastfood" -> Icons.Default.Fastfood
      "directions_car", "car", "transport" -> Icons.Default.DirectionsCar
      "gas", "fuel", "local_gas_station" -> Icons.Default.LocalGasStation
      "shopping_bag", "shopping" -> Icons.Default.ShoppingBag
      "movie", "entertainment", "cinema" -> Icons.Default.Movie
      "subscriptions", "streaming", "subscription" -> Icons.Default.Subscriptions
      "home", "housing", "bills", "rent" -> Icons.Default.Home
      "receipt", "bill", "invoice" -> Icons.Default.Receipt
      "favorite", "health", "medical", "doctor" -> Icons.Default.Favorite
      "fitness_center", "gym", "fitness", "sports" -> Icons.Default.FitnessCenter
      "school", "education", "books", "course" -> Icons.Default.School
      "flight", "travel", "vacation" -> Icons.Default.Flight
      "pets", "pet", "vet" -> Icons.Default.Pets
      "card_giftcard", "gift", "donation" -> Icons.Default.CardGiftcard
      "computer", "tech", "electronics", "software" -> Icons.Default.Computer
      "payments", "salary", "wage" -> Icons.Default.Payments
      "work", "freelance", "job" -> Icons.Default.Work
      "trending_up", "investments", "stock", "crypto" -> Icons.Default.TrendingUp
      "swap_horiz", "transfer" -> Icons.Default.SwapHoriz
      "account_balance", "bank" -> Icons.Default.AccountBalance
      "wallet", "cash" -> Icons.Default.Wallet
      "savings" -> Icons.Default.Savings
      else -> Icons.Default.Category
    }
  }

  fun formatCurrency(amount: Double, currencySymbol: String = "$"): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
      minimumFractionDigits = 2
      maximumFractionDigits = 2
    }
    return "$currencySymbol${formatter.format(amount)}"
  }

  fun formatDateGroup(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val oneDay = 24 * 60 * 60 * 1000L

    val txCalendar = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(timestamp))
    val todayCalendar = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(now))
    val yesterdayCalendar = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(now - oneDay))

    return when (txCalendar) {
      todayCalendar -> "Today"
      yesterdayCalendar -> "Yesterday"
      else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
  }

  fun formatTime(timestamp: Long): String {
    return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))
  }
}
