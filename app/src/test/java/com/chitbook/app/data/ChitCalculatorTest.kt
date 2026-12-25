package com.chitbook.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ChitCalculatorTest {

    private val chit = ChitEntity(
        id = 1,
        name = "Test chit",
        totalMembers = 2,
        totalMonths = 3,
        baseAmount = 5_000,
        postWinAmount = 6_000
    )

    @Test
    fun winnerPaysBaseAmountInWinMonthAndPostWinAmountStartingNextMonth() {
        val member = MemberEntity(
            id = 1,
            chitId = chit.id,
            serialNo = 1,
            name = "Member",
            wonMonth = 2
        )

        assertEquals(5_000, ChitCalculator.memberDueForMonth(chit, member, 1))
        assertEquals(5_000, ChitCalculator.memberDueForMonth(chit, member, 2))
        assertEquals(6_000, ChitCalculator.memberDueForMonth(chit, member, 3))
    }

    @Test
    fun poolTotalsReflectEachMembersWinMonth() {
        val members = listOf(
            MemberEntity(id = 1, chitId = chit.id, serialNo = 1, name = "A", wonMonth = 1),
            MemberEntity(id = 2, chitId = chit.id, serialNo = 2, name = "B")
        )

        assertEquals(10_000, ChitCalculator.totalPoolForMonth(chit, members, 1))
        assertEquals(11_000, ChitCalculator.totalPoolForMonth(chit, members, 2))
    }
}
