package com.chitbook.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "chits")
data class ChitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val totalMembers: Int = 20,
    val totalMonths: Int = 21,
    val baseAmount: Int = 5000,
    val postWinAmount: Int = 6000,
    val startingTrackMonth: Int = 1, // >1 for Ongoing Chits started mid-way
    val currentMonth: Int = 1,
    val agentChitMonth: Int? = null, // null if not taken yet, 0 if taken before app, or 1..totalMonths
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "members",
    foreignKeys = [
        ForeignKey(
            entity = ChitEntity::class,
            parentColumns = ["id"],
            childColumns = ["chitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chitId")]
)
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chitId: Long,
    val serialNo: Int,
    val name: String,
    val phone: String = "",
    // null = not taken yet; 0 = taken before app tracking started; 1..N = exact month taken
    val wonMonth: Int? = null
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = ChitEntity::class,
            parentColumns = ["id"],
            childColumns = ["chitId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("chitId"),
        Index("memberId"),
        Index(value = ["chitId", "memberId", "monthNumber"], unique = true)
    ]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chitId: Long,
    val memberId: Long,
    val monthNumber: Int,
    val amount: Int,
    val isPaid: Boolean = true,
    val paymentDateMillis: Long = System.currentTimeMillis(),
    // "PHONEPE", "GPAY", "CASH", "OTHER"
    val paymentMode: String = "CASH",
    val customModeText: String = ""
)

@Entity(
    tableName = "payouts",
    foreignKeys = [
        ForeignKey(
            entity = ChitEntity::class,
            parentColumns = ["id"],
            childColumns = ["chitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("chitId"),
        Index(value = ["chitId", "monthNumber"], unique = true)
    ]
)
data class PayoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chitId: Long,
    val monthNumber: Int,
    val isAgentChit: Boolean = false,
    val winnerMemberId: Long? = null,
    val poolAmount: Int = 0,
    val payoutDateMillis: Long = System.currentTimeMillis()
)
