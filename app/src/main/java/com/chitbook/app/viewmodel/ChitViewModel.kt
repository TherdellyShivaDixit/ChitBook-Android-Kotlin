package com.chitbook.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.chitbook.app.data.BackupManager
import com.chitbook.app.data.ChitCalculator
import com.chitbook.app.data.ChitDatabase
import com.chitbook.app.data.ChitEntity
import com.chitbook.app.data.MemberEntity
import com.chitbook.app.data.PaymentEntity
import com.chitbook.app.data.PayoutEntity
import com.chitbook.app.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChitSummaryUi(
    val chit: ChitEntity,
    val memberCount: Int,
    val paidCount: Int,
    val pendingCount: Int,
    val currentPool: Int
)

data class MemberDraft(
    val name: String,
    val phone: String = "",
    val alreadyWonBeforeApp: Boolean = false
)

class ChitViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ChitDatabase.getInstance(application)
    private val dao = database.chitDao()
    private val prefs = application.getSharedPreferences("chitbook_prefs", Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(
        if (prefs.getString("lang", "EN") == "TE") AppLanguage.TE else AppLanguage.EN
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.TE else AppLanguage.EN
        _language.value = next
        prefs.edit().putString("lang", next.name).apply()
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        prefs.edit().putString("lang", lang.name).apply()
    }

    val homeSummaries: StateFlow<List<ChitSummaryUi>> = combine(
        dao.observeAllChits(),
        dao.observeAllMembers(),
        dao.observeAllPayments()
    ) { chits, allMembers, allPayments ->
        chits.map { chit ->
            val members = allMembers.filter { it.chitId == chit.id }
            val monthPayments = allPayments.filter {
                it.chitId == chit.id && it.monthNumber == chit.currentMonth && it.isPaid
            }
            val paidIds = monthPayments.map { it.memberId }.toSet()
            val paidCount = members.count { it.id in paidIds }
            val pendingCount = (members.size - paidCount).coerceAtLeast(0)
            val pool = ChitCalculator.totalPoolForMonth(chit, members, chit.currentMonth)
            ChitSummaryUi(
                chit = chit,
                memberCount = members.size,
                paidCount = paidCount,
                pendingCount = pendingCount,
                currentPool = pool
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeChit(chitId: Long) = dao.observeChit(chitId)
    fun observeMembers(chitId: Long) = dao.observeMembers(chitId)
    fun observePayments(chitId: Long) = dao.observePaymentsForChit(chitId)
    fun observePayouts(chitId: Long) = dao.observePayouts(chitId)

    fun createChit(
        name: String,
        totalMembers: Int,
        totalMonths: Int,
        baseAmount: Int,
        postWinAmount: Int,
        isOngoing: Boolean,
        startingMonth: Int,
        agentAlreadyTookBeforeApp: Boolean,
        memberDrafts: List<MemberDraft>,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val trackStart = if (isOngoing) startingMonth.coerceIn(1, totalMonths) else 1
            val agentMonth = if (isOngoing && agentAlreadyTookBeforeApp) 0 else null
            val chitId = database.withTransaction {
                val id = dao.insertChit(
                    ChitEntity(
                        name = name.trim(),
                        totalMembers = memberDrafts.size,
                        totalMonths = totalMonths,
                        baseAmount = baseAmount,
                        postWinAmount = postWinAmount,
                        startingTrackMonth = trackStart,
                        currentMonth = trackStart,
                        agentChitMonth = agentMonth
                    )
                )
                val memberEntities = memberDrafts.mapIndexed { index, draft ->
                    MemberEntity(
                        chitId = id,
                        serialNo = index + 1,
                        name = draft.name.trim(),
                        phone = draft.phone.trim(),
                        wonMonth = if (isOngoing && draft.alreadyWonBeforeApp) 0 else null
                    )
                }
                dao.insertMembers(memberEntities)
                id
            }
            onCreated(chitId)
        }
    }

    fun updateCurrentMonth(chit: ChitEntity, newMonth: Int) {
        val clamped = newMonth.coerceIn(1, chit.totalMonths)
        if (clamped == chit.currentMonth) return
        viewModelScope.launch {
            dao.updateChit(chit.copy(currentMonth = clamped))
        }
    }

    fun recordPayment(
        chitId: Long,
        memberId: Long,
        monthNumber: Int,
        amount: Int,
        dateMillis: Long,
        mode: String,
        customMode: String
    ) {
        viewModelScope.launch {
            dao.upsertPayment(
                PaymentEntity(
                    chitId = chitId,
                    memberId = memberId,
                    monthNumber = monthNumber,
                    amount = amount,
                    isPaid = true,
                    paymentDateMillis = dateMillis,
                    paymentMode = mode,
                    customModeText = if (mode == "OTHER") customMode.trim() else ""
                )
            )
        }
    }

    fun removePayment(chitId: Long, memberId: Long, monthNumber: Int) {
        viewModelScope.launch {
            dao.deletePayment(chitId, memberId, monthNumber)
        }
    }

    fun selectWinnerForMonth(
        chit: ChitEntity,
        monthNumber: Int,
        isAgentChit: Boolean,
        winnerMember: MemberEntity?,
        poolAmount: Int
    ) {
        viewModelScope.launch {
            database.withTransaction {
                val currentChit = dao.getChitSync(chit.id) ?: return@withTransaction
                val allMembers = dao.getMembersSync(chit.id)
                for (m in allMembers) {
                    if (m.wonMonth == monthNumber) {
                        dao.updateMember(m.copy(wonMonth = null))
                    }
                }
                var updatedChit = currentChit
                if (currentChit.agentChitMonth == monthNumber && !isAgentChit) {
                    updatedChit = updatedChit.copy(agentChitMonth = null)
                }

                if (isAgentChit) {
                    updatedChit = updatedChit.copy(agentChitMonth = monthNumber)
                    dao.updateChit(updatedChit)
                    dao.upsertPayout(
                        PayoutEntity(
                            chitId = currentChit.id,
                            monthNumber = monthNumber,
                            isAgentChit = true,
                            winnerMemberId = null,
                            poolAmount = poolAmount
                        )
                    )
                } else if (winnerMember != null && winnerMember.chitId == currentChit.id) {
                    dao.updateChit(updatedChit)
                    dao.updateMember(winnerMember.copy(wonMonth = monthNumber))
                    dao.upsertPayout(
                        PayoutEntity(
                            chitId = currentChit.id,
                            monthNumber = monthNumber,
                            isAgentChit = false,
                            winnerMemberId = winnerMember.id,
                            poolAmount = poolAmount
                        )
                    )
                }
            }
        }
    }

    fun deleteChit(chit: ChitEntity, onDeleted: () -> Unit) {
        viewModelScope.launch {
            dao.deleteChit(chit)
            onDeleted()
        }
    }

    suspend fun exportBackupJson(): String = BackupManager.exportToJson(database)

    suspend fun restoreBackupJson(json: String) {
        BackupManager.importFromJson(database, json)
    }
}
