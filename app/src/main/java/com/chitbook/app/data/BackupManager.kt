package com.chitbook.app.data

import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    suspend fun exportToJson(database: ChitDatabase): String = database.withTransaction {
        val dao = database.chitDao()
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val chitsArr = JSONArray()
        for (c in dao.getAllChitsSync()) {
            chitsArr.put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("totalMembers", c.totalMembers)
                put("totalMonths", c.totalMonths)
                put("baseAmount", c.baseAmount)
                put("postWinAmount", c.postWinAmount)
                put("startingTrackMonth", c.startingTrackMonth)
                put("currentMonth", c.currentMonth)
                put("agentChitMonth", c.agentChitMonth ?: JSONObject.NULL)
                put("createdAt", c.createdAt)
            })
        }
        root.put("chits", chitsArr)

        val membersArr = JSONArray()
        for (m in dao.getAllMembersSync()) {
            membersArr.put(JSONObject().apply {
                put("id", m.id)
                put("chitId", m.chitId)
                put("serialNo", m.serialNo)
                put("name", m.name)
                put("phone", m.phone)
                put("wonMonth", m.wonMonth ?: JSONObject.NULL)
            })
        }
        root.put("members", membersArr)

        val paymentsArr = JSONArray()
        for (p in dao.getAllPaymentsSync()) {
            paymentsArr.put(JSONObject().apply {
                put("id", p.id)
                put("chitId", p.chitId)
                put("memberId", p.memberId)
                put("monthNumber", p.monthNumber)
                put("amount", p.amount)
                put("isPaid", p.isPaid)
                put("paymentDateMillis", p.paymentDateMillis)
                put("paymentMode", p.paymentMode)
                put("customModeText", p.customModeText)
            })
        }
        root.put("payments", paymentsArr)

        val payoutsArr = JSONArray()
        for (po in dao.getAllPayoutsSync()) {
            payoutsArr.put(JSONObject().apply {
                put("id", po.id)
                put("chitId", po.chitId)
                put("monthNumber", po.monthNumber)
                put("isAgentChit", po.isAgentChit)
                put("winnerMemberId", po.winnerMemberId ?: JSONObject.NULL)
                put("poolAmount", po.poolAmount)
                put("payoutDateMillis", po.payoutDateMillis)
            })
        }
        root.put("payouts", payoutsArr)

        root.toString(2)
    }

    suspend fun importFromJson(database: ChitDatabase, jsonString: String) {
        val root = JSONObject(jsonString)
        require(root.optInt("version", -1) == 1) { "Unsupported backup version" }

        val chitsArr = root.getJSONArray("chits")
        val chits = (0 until chitsArr.length()).map { i ->
            val o = chitsArr.getJSONObject(i)
            ChitEntity(
                id = o.getLong("id"),
                name = o.getString("name"),
                totalMembers = o.getInt("totalMembers"),
                totalMonths = o.getInt("totalMonths"),
                baseAmount = o.getInt("baseAmount"),
                postWinAmount = o.getInt("postWinAmount"),
                startingTrackMonth = o.getInt("startingTrackMonth"),
                currentMonth = o.getInt("currentMonth"),
                agentChitMonth = if (o.isNull("agentChitMonth")) null else o.getInt("agentChitMonth"),
                createdAt = o.getLong("createdAt")
            )
        }

        val membersArr = root.getJSONArray("members")
        val members = (0 until membersArr.length()).map { i ->
            val o = membersArr.getJSONObject(i)
            MemberEntity(
                id = o.getLong("id"),
                chitId = o.getLong("chitId"),
                serialNo = o.getInt("serialNo"),
                name = o.getString("name"),
                phone = o.optString("phone", ""),
                wonMonth = if (o.isNull("wonMonth")) null else o.getInt("wonMonth")
            )
        }

        val paymentsArr = root.getJSONArray("payments")
        val payments = (0 until paymentsArr.length()).map { i ->
            val o = paymentsArr.getJSONObject(i)
            PaymentEntity(
                id = o.getLong("id"),
                chitId = o.getLong("chitId"),
                memberId = o.getLong("memberId"),
                monthNumber = o.getInt("monthNumber"),
                amount = o.getInt("amount"),
                isPaid = o.optBoolean("isPaid", true),
                paymentDateMillis = o.getLong("paymentDateMillis"),
                paymentMode = o.optString("paymentMode", "CASH"),
                customModeText = o.optString("customModeText", "")
            )
        }

        val payoutsArr = root.getJSONArray("payouts")
        val payouts = (0 until payoutsArr.length()).map { i ->
            val o = payoutsArr.getJSONObject(i)
            PayoutEntity(
                id = o.getLong("id"),
                chitId = o.getLong("chitId"),
                monthNumber = o.getInt("monthNumber"),
                isAgentChit = o.optBoolean("isAgentChit", false),
                winnerMemberId = if (o.isNull("winnerMemberId")) null else o.getLong("winnerMemberId"),
                poolAmount = o.optInt("poolAmount", 0),
                payoutDateMillis = o.optLong("payoutDateMillis", System.currentTimeMillis())
            )
        }

        require(chits.map { it.id }.toSet().size == chits.size) { "Duplicate chit IDs" }
        require(members.map { it.id }.toSet().size == members.size) { "Duplicate member IDs" }
        require(payments.map { it.id }.toSet().size == payments.size) { "Duplicate payment IDs" }
        require(payouts.map { it.id }.toSet().size == payouts.size) { "Duplicate payout IDs" }
        require(chits.all {
            it.id > 0 && it.name.isNotBlank() && it.totalMembers > 0 &&
                it.totalMonths > 0 && it.baseAmount >= 0 && it.postWinAmount >= 0 &&
                it.startingTrackMonth in 1..it.totalMonths &&
                it.currentMonth in 1..it.totalMonths &&
                (it.agentChitMonth == null || it.agentChitMonth in 0..it.totalMonths)
        }) { "Invalid chit data" }

        val chitsById = chits.associateBy { it.id }
        val membersById = members.associateBy { it.id }
        require(chits.all { chit -> members.count { it.chitId == chit.id } == chit.totalMembers }) {
            "Member count does not match chit data"
        }
        require(members.all { member ->
            val chit = chitsById[member.chitId]
            member.id > 0 && member.serialNo > 0 && member.name.isNotBlank() &&
                chit != null && (member.wonMonth == null || member.wonMonth in 0..chit.totalMonths)
        }) { "Invalid member data" }
        require(members.map { it.chitId to it.serialNo }.toSet().size == members.size) {
            "Duplicate member serial numbers"
        }
        require(payments.all { payment ->
            val chit = chitsById[payment.chitId]
            val member = membersById[payment.memberId]
            payment.id > 0 && payment.amount >= 0 && chit != null &&
                payment.monthNumber in 1..chit.totalMonths &&
                member?.chitId == payment.chitId
        }) { "Invalid payment data" }
        require(payments.map { Triple(it.chitId, it.memberId, it.monthNumber) }.toSet().size == payments.size) {
            "Duplicate payment months"
        }
        require(payouts.all { payout ->
            val chit = chitsById[payout.chitId]
            val winner = payout.winnerMemberId?.let(membersById::get)
            payout.id > 0 && payout.poolAmount >= 0 && chit != null &&
                payout.monthNumber in 1..chit.totalMonths &&
                (payout.winnerMemberId == null || winner?.chitId == payout.chitId) &&
                (payout.isAgentChit == (payout.winnerMemberId == null))
        }) { "Invalid payout data" }
        require(payouts.map { it.chitId to it.monthNumber }.toSet().size == payouts.size) {
            "Duplicate payout months"
        }

        database.withTransaction {
            val dao = database.chitDao()
            dao.clearAllChits()
            chits.forEach { dao.insertChit(it) }
            dao.insertMembers(members)
            dao.insertPayments(payments)
            dao.insertPayouts(payouts)
        }
    }
}
