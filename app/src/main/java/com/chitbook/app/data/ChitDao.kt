package com.chitbook.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChitDao {

    @Query("SELECT * FROM chits ORDER BY createdAt DESC")
    fun observeAllChits(): Flow<List<ChitEntity>>

    @Query("SELECT * FROM chits ORDER BY createdAt DESC")
    suspend fun getAllChitsSync(): List<ChitEntity>

    @Query("SELECT * FROM chits WHERE id = :chitId")
    fun observeChit(chitId: Long): Flow<ChitEntity?>

    @Query("SELECT * FROM chits WHERE id = :chitId")
    suspend fun getChitSync(chitId: Long): ChitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChit(chit: ChitEntity): Long

    @Update
    suspend fun updateChit(chit: ChitEntity)

    @Delete
    suspend fun deleteChit(chit: ChitEntity)

    // Members
    @Query("SELECT * FROM members WHERE chitId = :chitId ORDER BY serialNo ASC")
    fun observeMembers(chitId: Long): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members")
    suspend fun getAllMembersSync(): List<MemberEntity>

    @Query("SELECT * FROM members WHERE chitId = :chitId ORDER BY serialNo ASC")
    suspend fun getMembersSync(chitId: Long): List<MemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<MemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MemberEntity): Long

    @Update
    suspend fun updateMember(member: MemberEntity)

    // Payments
    @Query("SELECT * FROM payments WHERE chitId = :chitId")
    fun observePaymentsForChit(chitId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments")
    fun observeAllPayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments")
    suspend fun getAllPaymentsSync(): List<PaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<PaymentEntity>)

    @Query("DELETE FROM payments WHERE chitId = :chitId AND memberId = :memberId AND monthNumber = :monthNumber")
    suspend fun deletePayment(chitId: Long, memberId: Long, monthNumber: Int)

    // Payouts
    @Query("SELECT * FROM payouts WHERE chitId = :chitId ORDER BY monthNumber ASC")
    fun observePayouts(chitId: Long): Flow<List<PayoutEntity>>

    @Query("SELECT * FROM payouts")
    suspend fun getAllPayoutsSync(): List<PayoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayout(payout: PayoutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayouts(payouts: List<PayoutEntity>)

    @Query("DELETE FROM payouts WHERE chitId = :chitId AND monthNumber = :monthNumber")
    suspend fun deletePayout(chitId: Long, monthNumber: Int)

    @Query("SELECT * FROM members")
    fun observeAllMembers(): Flow<List<MemberEntity>>

    // Clear all for restore
    @Query("DELETE FROM chits")
    suspend fun clearAllChits()
}
