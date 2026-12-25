package com.chitbook.app.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ChitCalculator {
    /**
     * Calculates what a specific member owes in [monthNumber].
     * - If member has not won yet -> baseAmount (e.g. ₹5,000)
     * - If member won BEFORE app tracking (wonMonth == 0) -> postWinAmount (e.g. ₹6,000)
     * - If member won in an earlier month (wonMonth < monthNumber) -> postWinAmount (e.g. ₹6,000)
     * - In the month they win (wonMonth == monthNumber), they still pay baseAmount;
     *   extra interest starts from the next month (wonMonth + 1).
     */
    fun memberDueForMonth(chit: ChitEntity, member: MemberEntity, monthNumber: Int): Int {
        val won = member.wonMonth ?: return chit.baseAmount
        return if (won == 0 || won < monthNumber) {
            chit.postWinAmount
        } else {
            chit.baseAmount
        }
    }

    /**
     * Total pool for [monthNumber] = sum of every member's due amount for that month.
     * Note: Agent Chit does NOT increase any member's interest, so it automatically
     * keeps the exact right pool total.
     */
    fun totalPoolForMonth(chit: ChitEntity, members: List<MemberEntity>, monthNumber: Int): Int {
        return members.sumOf { memberDueForMonth(chit, it, monthNumber) }
    }

    fun formatRupees(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${formatter.format(amount)}"
    }

    fun formatShortDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatFullDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun paymentModeDisplay(mode: String, customText: String, isTelugu: Boolean): String {
        return when (mode) {
            "PHONEPE" -> "PhonePe"
            "GPAY" -> "Google Pay"
            "CASH" -> if (isTelugu) "నగదు" else "Cash"
            "OTHER" -> customText.ifBlank { if (isTelugu) "ఇతర" else "Other" }
            else -> mode
        }
    }
}
