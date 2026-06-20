package com.example.data.repository

import com.example.data.dao.DepositDao
import com.example.data.dao.OtpOrderDao
import com.example.data.entity.Deposit
import com.example.data.entity.OtpOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.random.Random

class OtpRepository(
    private val otpOrderDao: OtpOrderDao,
    private val depositDao: DepositDao
) {
    val allOrders: Flow<List<OtpOrder>> = otpOrderDao.getAllOrders()
    val allDeposits: Flow<List<Deposit>> = depositDao.getAllDeposits()
    val activeOrders: Flow<List<OtpOrder>> = otpOrderDao.getActiveOrders()

    // Base user balance that is gifted upon first install so they can test immediately
    private val GIFTED_BALANCE = 25000

    /**
     * Compute balance dynamically:
     * Starting Balance = Rp 25.000
     * + Approved Deposits
     * - Successful ("RECEIVED") orders (only charge if OTP is received, standard OTP rental rules!)
     */
    fun getBalanceFlow(): Flow<Int> {
        return combine(allOrders, allDeposits) { orders, deposits ->
            val spent = orders.filter { it.status == "RECEIVED" }.sumOf { it.price }
            val approvedDeposits = deposits.filter { it.status == "APPROVED" }.sumOf { it.amount }
            GIFTED_BALANCE + approvedDeposits - spent
        }
    }

    suspend fun createOrder(serviceName: String, operatorName: String, price: Int): Long {
        // Generate random Indonesian mobile phone number: +62 812/813/821/852-xxxx-xxxx
        val prefix = listOf("812", "813", "821", "852", "878", "896", "819").random()
        val suffix1 = Random.nextInt(1000, 9999)
        val suffix2 = Random.nextInt(1000, 9999)
        val generatedNumber = "+62 $prefix-$suffix1-$suffix2"

        val newOrder = OtpOrder(
            serviceName = serviceName,
            phoneNumber = generatedNumber,
            price = price,
            status = "PENDING",
            operatorName = operatorName,
            timestamp = System.currentTimeMillis()
        )
        return otpOrderDao.insertOrder(newOrder)
    }

    suspend fun getOrderById(id: Int): OtpOrder? {
        return otpOrderDao.getOrderById(id)
    }

    suspend fun cancelOrder(order: OtpOrder) {
        val updated = order.copy(status = "CANCELED")
        otpOrderDao.updateOrder(updated)
    }

    suspend fun completeOrderWithOtp(order: OtpOrder, otpCode: String) {
        val updated = order.copy(
            status = "RECEIVED",
            otpCode = otpCode
        )
        otpOrderDao.updateOrder(updated)
    }

    suspend fun updateOrder(order: OtpOrder) {
        otpOrderDao.updateOrder(order)
    }

    suspend fun requestDeposit(amount: Int, senderName: String, referenceId: String): Long {
        val newDeposit = Deposit(
            amount = amount,
            senderName = senderName,
            referenceId = referenceId,
            status = "PENDING",
            timestamp = System.currentTimeMillis()
        )
        return depositDao.insertDeposit(newDeposit)
    }

    suspend fun updateDepositStatus(deposit: Deposit, newStatus: String) {
        val updated = deposit.copy(status = newStatus)
        depositDao.updateDeposit(updated)
    }

    suspend fun clearAllData() {
        otpOrderDao.clearAll()
        depositDao.clearAll()
    }
}
