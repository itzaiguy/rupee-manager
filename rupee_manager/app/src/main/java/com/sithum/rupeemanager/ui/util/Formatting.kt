package com.sithum.rupeemanager.ui.util

import android.content.Context
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.sithum.rupeemanager.data.FinanceTransaction
import com.sithum.rupeemanager.ui.theme.CategoryPalette
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal fun money(cents: Long): String {
    val formatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
    return "LKR " + formatter.format(BigDecimal.valueOf(cents, 2))
}

internal fun date(millis: Long): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))

internal fun startOfMonth(): Long = Calendar.getInstance().apply {
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

internal fun startOfWeek(): Long = Calendar.getInstance().apply {
    firstDayOfWeek = Calendar.MONDAY
    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

internal fun lastSevenDayTotals(transactions: List<FinanceTransaction>): List<Pair<String, Long>> {
    val calendar = Calendar.getInstance()
    val output = ArrayList<Pair<String, Long>>(7)
    calendar.add(Calendar.DAY_OF_YEAR, -6)
    repeat(7) {
        val dayStart = calendar.clone() as Calendar
        dayStart.set(Calendar.HOUR_OF_DAY, 0)
        dayStart.set(Calendar.MINUTE, 0)
        dayStart.set(Calendar.SECOND, 0)
        dayStart.set(Calendar.MILLISECOND, 0)
        val start = dayStart.timeInMillis
        val dayEnd = start + 24L * 60L * 60L * 1000L
        val total = transactions.filter { it.type == "EXPENSE" && it.dateMillis >= start && it.dateMillis < dayEnd }.sumOf { it.amountCents }
        output += SimpleDateFormat("EE", Locale.getDefault()).format(Date(start)) to total
        calendar.add(Calendar.DAY_OF_YEAR, 1)
    }
    return output
}

/** A light, time-of-day aware greeting for the dashboard header. */
internal fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 5 -> "Still up?"
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        hour < 21 -> "Good evening"
        else -> "Good night"
    }
}

/** A stable color per category name, used for the Insights donut chart and small category dots. */
internal fun categoryColor(category: String): Color {
    val index = (category.trim().lowercase(Locale.ROOT).hashCode().let { if (it < 0) -it else it }) % CategoryPalette.size
    return CategoryPalette[index]
}

/** Best-effort icon for a category name so transaction rows are glanceable rather than text-only. */
internal fun categoryIcon(category: String): ImageVector = when (category.trim().lowercase(Locale.ROOT)) {
    "food" -> Icons.Filled.Restaurant
    "snacks" -> Icons.Filled.Fastfood
    "drinks" -> Icons.Filled.LocalCafe
    "transport" -> Icons.Filled.DirectionsCar
    "shopping" -> Icons.Filled.ShoppingBag
    "bills" -> Icons.Filled.Receipt
    "entertainment" -> Icons.Filled.Movie
    "health" -> Icons.Filled.LocalHospital
    "education" -> Icons.Filled.School
    "subscriptions" -> Icons.Filled.Subscriptions
    "personal" -> Icons.Filled.Person
    "salary" -> Icons.Filled.Payments
    "freelance" -> Icons.Filled.Work
    "business" -> Icons.Filled.Business
    "gift" -> Icons.Filled.CardGiftcard
    "refund" -> Icons.Filled.Replay
    else -> Icons.Filled.Category
}

internal fun exportTransactions(context: Context, transactions: List<FinanceTransaction>) {
    val csv = buildString {
        append("Date,Type,Category,Description,Amount LKR\n")
        transactions.forEach { item ->
            val safeCategory = item.category.replace("\"", "\"\"")
            val safeDescription = item.description.replace("\"", "\"\"")
            append("${date(item.dateMillis)},${item.type},\"$safeCategory\",\"$safeDescription\",${BigDecimal.valueOf(item.amountCents, 2).toPlainString()}\n")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Rupee transactions.csv")
        putExtra(Intent.EXTRA_TEXT, csv)
    }
    context.startActivity(Intent.createChooser(intent, "Export transactions"))
}
