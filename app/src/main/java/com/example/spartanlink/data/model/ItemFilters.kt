
package com.example.spartanlink.data.model

import com.example.spartanlink.util.DateUtils

enum class DateRange(val label: String, val days: Int?) {
    ANY("Any time", null),
    LAST_7_DAYS("Last 7 days", 7),
    LAST_30_DAYS("Last 30 days", 30)
}

data class ItemFilters(
    val query: String = "",
    val type: String = TYPE_ALL,
    val category: String = CATEGORY_ALL,
    val dateRange: DateRange = DateRange.ANY
) {
    val hasAdvancedFilters: Boolean
        get() = category != CATEGORY_ALL || dateRange != DateRange.ANY

    val isActive: Boolean
        get() = query.isNotBlank() || type != TYPE_ALL || hasAdvancedFilters

    companion object {
        const val TYPE_ALL = "All"
        const val TYPE_MINE = "My Posts"
        const val CATEGORY_ALL = "All"
    }
}

fun List<Item>.applyFilters(
    filters: ItemFilters,
    currentUserId: String,
    todayUtc: Long = DateUtils.todayUtcMillis()
): List<Item> {
    val query = filters.query.trim()
    val cutoff = filters.dateRange.days?.let {
        todayUtc - it * DateUtils.DAY_MILLIS
    }

    return filter { item ->
        val notReturned = item.status != Item.RETURNED

        val typeMatches = when (filters.type) {
            Item.LOST -> item.itemType == Item.LOST
            Item.FOUND -> item.itemType == Item.FOUND
            ItemFilters.TYPE_MINE -> item.userId == currentUserId
            else -> true
        }

        val categoryMatches = filters.category == ItemFilters.CATEGORY_ALL ||
                item.category.equals(filters.category, ignoreCase = true)

        val dateMatches = cutoff == null || item.dateReported >= cutoff

        val queryMatches = query.isEmpty() ||
                listOf(
                    item.itemName,
                    item.description,
                    item.category,
                    item.location
                ).any {
                    it.contains(query, ignoreCase = true)
                }

        notReturned && typeMatches && categoryMatches &&
                dateMatches && queryMatches
    }
}
