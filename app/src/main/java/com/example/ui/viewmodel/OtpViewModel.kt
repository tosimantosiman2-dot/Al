package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.entity.Deposit
import com.example.data.entity.OtpOrder
import com.example.data.repository.OtpRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

// Service data structure
data class OtpService(
    val name: String,
    val price: Int,
    val category: String, // Social, E-Commerce, Pay/Fintech, Ride/Ojek, Other
    val availableCount: Int = Random.nextInt(150, 800)
)

class OtpViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: OtpRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = OtpRepository(database.otpOrderDao(), database.depositDao())
        
        // Start background tasks
        startTimerAndOtploop()
    }

    // UI States
    val allOrders: StateFlow<List<OtpOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDeposits: StateFlow<List<Deposit>> = repository.allDeposits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeOrders: StateFlow<List<OtpOrder>> = repository.activeOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val balance: StateFlow<Int> = repository.getBalanceFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25000)

    // Lists of categorized services
    val servicesList = listOf(
        OtpService("WhatsApp", 4500, "Media Sosial"),
        OtpService("Telegram", 4000, "Media Sosial"),
        OtpService("Google / Gmail", 3000, "Utilitas"),
        OtpService("TikTok", 2500, "Media Sosial"),
        OtpService("Gojek", 1500, "Transportasi"),
        OtpService("Grab", 1500, "Transportasi"),
        OtpService("Dana", 3000, "Keuangan"),
        OtpService("Shopee", 2500, "E-Commerce"),
        OtpService("OVO", 2000, "Keuangan"),
        OtpService("Lazada", 1500, "E-Commerce"),
        OtpService("Instagram", 2000, "Media Sosial"),
        OtpService("Facebook", 2000, "Media Sosial"),
        OtpService("Twitter / X", 3000, "Media Sosial"),
        OtpService("Discord", 1500, "Media Sosial"),
        OtpService("Steam", 2000, "Hiburan"),
        OtpService("Kredivo", 3500, "Keuangan"),
        OtpService("LinkAja", 1500, "Keuangan"),
        OtpService("Akulaku", 2500, "Keuangan"),
        OtpService("Tokopedia", 1500, "E-Commerce"),
        OtpService("Microsoft", 2500, "Utilitas"),
        OtpService("Blibli", 1000, "E-Commerce"),
        OtpService("Mitra Bukalapak", 1500, "E-Commerce"),
        OtpService("AstraPay", 1500, "Keuangan"),
        OtpService("Maxim", 1000, "Transportasi"),
        OtpService("Indodax", 3000, "Keuangan"),
        OtpService("PINTU", 2500, "Keuangan")
    )

    // Current transactional state notifications
    private val _notificationFlow = MutableSharedFlow<String>()
    val notificationFlow = _notificationFlow.asSharedFlow()

    // Order active number
    fun orderNumber(service: OtpService, operator: String, onCompletion: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val curBalance = balance.value
            if (curBalance < service.price) {
                onCompletion(false, "Saldo Anda tidak mencukupi (Kurang Rp ${service.price - curBalance})")
                return@launch
            }

            val orderId = repository.createOrder(
                serviceName = service.name,
                operatorName = operator,
                price = service.price
            )
            onCompletion(true, "Nomor virtual ${service.name} berhasil dibooking!")
            _notificationFlow.emit("Nomor virtual ${service.name} siap digunakan!")
            
            // Auto schedule OTP arrival simulation for this individual order
            simulateOtpArrival(orderId.toInt())
        }
    }

    // Cancel dynamic order
    fun cancelOrder(order: OtpOrder) {
        viewModelScope.launch {
            repository.cancelOrder(order)
            _notificationFlow.emit("Pesanan ${order.serviceName} dibatalkan (Gratis)")
        }
    }

    // Request deposit DANA Simulation
    fun submitDeposit(amount: Int, senderName: String, referenceId: String, onCompletion: () -> Unit) {
        viewModelScope.launch {
            val depositId = repository.requestDeposit(amount, senderName, referenceId)
            onCompletion()
            _notificationFlow.emit("Permintaan deposit Rp $amount sedang diproses...")
            
            // Simulate Admin DANA payment validation after 12 seconds
            launch {
                delay(12000)
                val allDep = repository.allDeposits.first()
                val currentDep = allDep.find { it.id == depositId.toInt() }
                if (currentDep != null && currentDep.status == "PENDING") {
                    repository.updateDepositStatus(currentDep, "APPROVED")
                    _notificationFlow.emit("Deposit Rp $amount via DANA BERHASIL disetujui! Saldo Anda bertambah.")
                }
            }
        }
    }

    // Force refresh or trigger simulated OTP response on click
    fun triggerManualOtpSimulation(order: OtpOrder) {
        viewModelScope.launch {
            if (order.status == "PENDING") {
                val generatedOtp = List(6) { Random.nextInt(0, 10) }.joinToString("")
                repository.completeOrderWithOtp(order, generatedOtp)
                _notificationFlow.emit("OTP [${generatedOtp}] untuk ${order.serviceName} telah masuk!")
            }
        }
    }

    // Simulate OTP arrival automatically after random 8 to 20 seconds delay
    private fun simulateOtpArrival(orderId: Int) {
        viewModelScope.launch {
            delay(Random.nextLong(10000, 20000))
            val order = repository.getOrderById(orderId)
            if (order != null && order.status == "PENDING") {
                val generatedOtp = List(6) { Random.nextInt(0, 10) }.joinToString("")
                repository.completeOrderWithOtp(order, generatedOtp)
                _notificationFlow.emit("SMS Baru Masuk! OTP ${order.serviceName} Anda: $generatedOtp")
            }
        }
    }

    // Background countdown and simulation timer loop
    private fun startTimerAndOtploop() {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val activeList = activeOrders.value
                for (order in activeList) {
                    val timeElapsed = (System.currentTimeMillis() - order.timestamp) / 1000
                    val timeLeft = order.durationSeconds - timeElapsed.toInt()
                    if (timeLeft <= 0) {
                        // Mark order as expired/canceled automatically to prevent lock
                        repository.updateOrder(order.copy(status = "CANCELED"))
                        _notificationFlow.emit("Booking nomor ${order.phoneNumber} kedaluwarsa.")
                    }
                }
            }
        }
    }

    // Demo admin reset option
    fun resetAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _notificationFlow.emit("Data aplikasi berhasil direset ke awal.")
        }
    }
}
