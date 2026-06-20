package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.entity.Deposit
import com.example.data.entity.OtpOrder
import com.example.ui.theme.*
import com.example.ui.viewmodel.OtpService
import com.example.ui.viewmodel.OtpViewModel
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab(val title: String, val icon: ImageVector) {
    LAYANAN("Layanan", Icons.Default.PhoneAndroid),
    NOMOR_SAYA("Nomor Saya", Icons.Default.History),
    ISI_SALDO("Isi Saldo", Icons.Default.Payments),
    BANTUAN("Bantuan", Icons.Default.HelpOutline)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    modifier: Modifier = Modifier,
    otpViewModel: OtpViewModel = viewModel()
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(AppTab.LAYANAN) }
    
    val balance by otpViewModel.balance.collectAsStateWithLifecycle()
    val allOrders by otpViewModel.allOrders.collectAsStateWithLifecycle()
    val activeOrders by otpViewModel.activeOrders.collectAsStateWithLifecycle()
    val allDeposits by otpViewModel.allDeposits.collectAsStateWithLifecycle()

    // Handle incoming notifications / events with toast
    LaunchedEffect(Unit) {
        otpViewModel.notificationFlow.collectLatest { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        Brush.linearGradient(listOf(BrandBlue, BrandTeal)),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sms,
                                    contentDescription = "Ruang OTP Logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Ruang OTP",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Portal Virtual Number",
                                    fontSize = 11.sp,
                                    color = TextGray
                                )
                            }
                        }

                        // Sandbox Indicator Chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandTeal.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(BrandTeal, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "VIP Sandbox",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandTeal
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                AppTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    val badgeCount = if (tab == AppTab.NOMOR_SAYA) activeOrders.size else 0

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (badgeCount > 0) {
                                        Badge(
                                            containerColor = BrandAmber,
                                            contentColor = Color.White
                                        ) {
                                            Text(badgeCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) Color.White else TextGray
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else TextGray
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = BrandBlue
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(BackgroundDark)
        ) {
            // Balance Card Widget
            BalanceCardHeader(
                balance = balance,
                onQuickDepositClick = { currentTab = AppTab.ISI_SALDO }
            )

            // Horizontal Divider Divider
            Spacer(modifier = Modifier.height(4.dp))

            // Main Tab Body
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (currentTab) {
                    AppTab.LAYANAN -> LayananTab(otpViewModel)
                    AppTab.NOMOR_SAYA -> NomorSayaTab(otpViewModel, allOrders)
                    AppTab.ISI_SALDO -> IsiSaldoTab(otpViewModel, allDeposits)
                    AppTab.BANTUAN -> BantuanTab()
                }
            }
        }
    }
}

@Composable
fun BalanceCardHeader(
    balance: Int,
    onQuickDepositClick: () -> Unit
) {
    val formattedBalance = String.format("Rp %,d", balance).replace(',', '.')

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            SurfaceDark,
                            BrandBlue.copy(alpha = 0.2f),
                            BrandTeal.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Wallet Icon",
                            tint = BrandBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Saldo Akun Anda",
                            fontSize = 12.sp,
                            color = TextGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formattedBalance,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onQuickDepositClick,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("quick_deposit_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Topup Logo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Top Up",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LayananTab(otpViewModel: OtpViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var serviceToBook by remember { mutableStateOf<OtpService?>(null) }

    val categories = listOf("Semua", "Media Sosial", "Keuangan", "E-Commerce", "Transportasi", "Utilitas", "Hiburan")

    val filteredServices = otpViewModel.servicesList.filter {
        (selectedCategory == "Semua" || it.category == selectedCategory) &&
                it.name.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari WhatsApp, Telegram, Gojek...", color = TextGray) },
            leadingIcon = { Icon(Icons.Default.Search, labelString("Cari"), tint = TextGray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, "Hapus pencarian", tint = TextGray)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = BrandBlue,
                unfocusedBorderColor = SlateLight,
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("service_search_bar")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Categories List
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            if (isSelected) BrandBlue else SlateMedium
                        )
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Heading with list quantity
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pilih Layanan SMS OTP",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            Text(
                text = "${filteredServices.size} Tersedia",
                fontSize = 11.sp,
                color = TextGray
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Grid of services
        if (filteredServices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = "Tidak ditemukan",
                        tint = TextGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Layanan tidak ditemukan",
                        color = TextGray,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .testTag("services_grid")
            ) {
                items(filteredServices) { service ->
                    ServiceItemCard(service = service, onClick = { serviceToBook = service })
                }
            }
        }
    }

    // Booking Confirmation Dialog
    serviceToBook?.let { service ->
        BookingDialog(
            service = service,
            onDismiss = { serviceToBook = null },
            otpViewModel = otpViewModel
        )
    }
}

@Composable
fun ServiceItemCard(service: OtpService, onClick: () -> Unit) {
    val formattedPrice = String.format("Rp %,d", service.price).replace(',', '.')

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("service_card_${service.name.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular icon representation helper
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(BrandBlue.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (service.name.lowercase()) {
                        "whatsapp" -> Icons.Default.Sms
                        "telegram" -> Icons.Default.Send
                        "google / gmail" -> Icons.Default.Mail
                        "tiktok" -> Icons.Default.VideoLibrary
                        "gojek", "grab", "maxim" -> Icons.Default.DirectionsCar
                        "shopee", "lazada", "tokopedia", "blibli", "mitra bukalapak" -> Icons.Default.ShoppingBag
                        "dana", "ovo", "kredivo", "linkaja", "akulaku", "astrapay", "indodax", "pintu" -> Icons.Default.AccountBalanceWallet
                        else -> Icons.Default.Sms
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = service.name,
                        tint = BrandBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Tiny category label
                Text(
                    text = service.category,
                    fontSize = 9.sp,
                    color = TextGray,
                    modifier = Modifier.padding(4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = service.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${service.availableCount} Nomor Ready",
                fontSize = 10.sp,
                color = BrandTeal,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedPrice,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color.White
                )

                // Book / Order action prompt
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(BrandBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Pesan",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BookingDialog(
    service: OtpService,
    onDismiss: () -> Unit,
    otpViewModel: OtpViewModel
) {
    val operators = listOf("Otomatis (Rekomendasi)", "Telkomsel", "Indosat", "XL Axiata", "AXIS", "Three", "Smartfren")
    var selectedOperator by remember { mutableStateOf("Otomatis (Rekomendasi)") }
    var isBookingInProgress by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Booking Virtual Number",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Konfirmasi pemesanan nomor virtual untuk mendapatkan kiriman SMS OTP.",
                    fontSize = 12.sp,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Detail Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundDark, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Layanan", fontSize = 11.sp, color = TextGray)
                        Text(service.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Biaya Layanan", fontSize = 11.sp, color = TextGray)
                        Text(
                            "Rp ${String.format("%,d", service.price).replace(',', '.')}",
                            fontWeight = FontWeight.Black,
                            color = BrandTeal,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Pilih Operator Seluler",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Operator Dropdown substitute list
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(operators) { op ->
                        val isOpSelected = selectedOperator == op
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isOpSelected) BrandBlue.copy(alpha = 0.2f) else BackgroundDark)
                                .clickable { selectedOperator = op }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .then(
                                    if (isOpSelected) Modifier.background(
                                        Color.Transparent
                                    ) else Modifier
                                )
                        ) {
                            Text(
                                text = op,
                                fontSize = 11.sp,
                                fontWeight = if (isOpSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isOpSelected) BrandBlue else TextGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "*Catatan: Saldo hanya akan terpotong jika kiriman SMS OTP berhasil masuk. Jika gagal, booking bisa dibatalkan gratis.",
                    fontSize = 9.sp,
                    color = BrandAmber,
                    lineHeight = 13.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("Batal")
                    }

                    Button(
                        onClick = {
                            isBookingInProgress = true
                            otpViewModel.orderNumber(service, selectedOperator) { success, msg ->
                                isBookingInProgress = false
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("confirm_booking_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) {
                        if (isBookingInProgress) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                        } else {
                            Text("Beli Sekarang")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NomorSayaTab(otpViewModel: OtpViewModel, allOrders: List<OtpOrder>) {
    val activeList = allOrders.filter { it.status == "PENDING" }
    val historyList = allOrders.filter { it.status != "PENDING" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Nomor Virtual Aktif (${activeList.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextLight,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (activeList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceDark, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Feedback,
                            contentDescription = "Belum Ada",
                            tint = TextGray,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada nomor virtual yang aktif saat ini.",
                            fontSize = 12.sp,
                            color = TextGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(activeList, key = { it.id }) { order ->
                ActiveOrderCard(order = order, otpViewModel = otpViewModel)
            }
        }

        item {
            Text(
                text = "Riwayat Pembelian & OTP",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextLight,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (historyList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada riwayat pesanan.",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        } else {
            items(historyList, key = { it.id }) { order ->
                HistoryOrderCard(order = order)
            }
        }
    }
}

@Composable
fun ActiveOrderCard(order: OtpOrder, otpViewModel: OtpViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    // Bouncing simulation variable for countdown
    val timeElapsed = (System.currentTimeMillis() - order.timestamp) / 1000
    val timeLeftRaw = order.durationSeconds - timeElapsed.toInt()
    val timeLeft = if (timeLeftRaw < 0) 0 else timeLeftRaw

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val countdownText = String.format("%02d:%02d", minutes, seconds)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_order_${order.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(BrandAmber, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MENUNGGU SMS OTP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandAmber
                    )
                }

                // Live dynamic countdown timer
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BackgroundDark)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = BrandAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = countdownText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = BrandAmber
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Service details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Layanan Aplikasi", fontSize = 10.sp, color = TextGray)
                    Text(order.serviceName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Provider", fontSize = 10.sp, color = TextGray)
                    Text(order.operatorName, fontWeight = FontWeight.Medium, color = TextLight, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Phone Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Nomor Virtual Anda", fontSize = 10.sp, color = TextGray)
                    Text(
                        text = order.phoneNumber,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(order.phoneNumber))
                        Toast.makeText(context, "Nomor berhasil disalin!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, "Salin", modifier = Modifier.size(12.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Salin", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Received SMS / OTP display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandBlue.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "KODE OTP SMS ANDA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = BrandBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "--- ---",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextGray.copy(alpha = 0.5f),
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SMS belum masuk. Masukkan nomor virtual ini di aplikasi tujuan Anda untuk mengirim SMS OTP.",
                        fontSize = 10.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Actions (Batal / Simulate trigger)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { otpViewModel.cancelOrder(order) },
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Icon(Icons.Default.Delete, "Cancel", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Batalkan", fontSize = 12.sp)
                }

                // Testing shortcut simulation button helper
                Button(
                    onClick = { otpViewModel.triggerManualOtpSimulation(order) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(Icons.Default.Refresh, "Trig", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Percepat (Simulasi)", fontSize = 12.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun HistoryOrderCard(order: OtpOrder) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val formattedDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(order.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Status Badge
                    val statusColor = if (order.status == "RECEIVED") BrandTeal else Color.Red
                    val statusText = if (order.status == "RECEIVED") "SUKSES" else "BATAL"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = statusText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = formattedDate, fontSize = 10.sp, color = TextGray)
                }

                Text(
                    text = "Rp ${String.format("%,d", order.price).replace(',', '.')}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = TextLight
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.serviceName} (${order.operatorName})",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text(
                        text = order.phoneNumber,
                        fontFamily = FontFamily.Monospace,
                        color = TextGray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // If success received, show the OTP Box
                if (order.status == "RECEIVED" && order.otpCode != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandTeal.copy(alpha = 0.2f))
                            .clickable {
                                clipboardManager.setText(AnnotatedString(order.otpCode))
                                Toast.makeText(context, "OTP disalin!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "OTP: ${order.otpCode}",
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = BrandTeal,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ContentCopy, "Salin OTP", tint = BrandTeal, modifier = Modifier.size(10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IsiSaldoTab(otpViewModel: OtpViewModel, allDeposits: List<Deposit>) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    
    val quickAmounts = listOf(10000, 20000, 50000, 100000)
    var inputAmount by remember { mutableStateOf("") }
    var senderName by remember { mutableStateOf("") }
    var referenceId by remember { mutableStateOf("") }

    val adminDanaNumber = "08133173026"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Metode Deposit: DANA E-Wallet",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = TextLight,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Silakan transfer uang terlebih dahulu ke nomor DANA admin di bawah ini, kemudian isi formulir konfirmasi deposit agar saldo masuk.",
                fontSize = 11.sp,
                color = TextGray
            )
        }

        // Admin DANA Box Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandBlue)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = "DANA Wallet",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DANA INDONESIA",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }

                        // Mini badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Fast Approval", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Nomor Rekening DANA Admin:", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = adminDanaNumber,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )

                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(adminDanaNumber))
                                Toast.makeText(context, "Nomor DANA Admin disalin!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Salin", color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("*Atas Nama: Admin Ruang OTP", fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        // Form inputs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Konfirmasi Deposit Baru",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )

                    // Amount selector
                    Text("Nominal Deposit (Rp)", fontSize = 11.sp, color = TextGray)
                    OutlinedTextField(
                        value = inputAmount,
                        onValueChange = { inputAmount = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("IDR (Contoh: 10000, 20000...)", color = TextGray) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_amount_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = SlateLight
                        )
                    )

                    // Quick Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickAmounts.forEach { amt ->
                            val amtStr = String.format("%,d", amt).replace(',', '.')
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BackgroundDark)
                                    .clickable { inputAmount = amt.toString() }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Rp $amtStr",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Nama Lengkap Pengirim DANA / Atas Nama", fontSize = 11.sp, color = TextGray)
                    OutlinedTextField(
                        value = senderName,
                        onValueChange = { senderName = it },
                        placeholder = { Text("Contoh: Budi Santoso", color = TextGray) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_name_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = SlateLight
                        )
                    )

                    Text("Reference ID / Nomor Bukti / Serial Number", fontSize = 11.sp, color = TextGray)
                    OutlinedTextField(
                        value = referenceId,
                        onValueChange = { referenceId = it },
                        placeholder = { Text("Contoh: SN-829381 atau Ref ID", color = TextGray) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_ref_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = SlateLight
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val amt = inputAmount.toIntOrNull()
                            if (amt == null || amt < 5000) {
                                Toast.makeText(context, "Minimal deposit adalah Rp 5.000", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (senderName.isBlank() || referenceId.isBlank()) {
                                Toast.makeText(context, "Harap lengkapi semua data formulir", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            otpViewModel.submitDeposit(amt, senderName, referenceId) {
                                inputAmount = ""
                                senderName = ""
                                referenceId = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_deposit_button")
                    ) {
                        Text("Konfirmasi Transfer", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }

        item {
            Text(
                text = "Riwayat Deposit Anda",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextLight,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (allDeposits.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada riwayat transaksi deposit.",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        } else {
            items(allDeposits) { deposit ->
                DepositItemCard(deposit = deposit)
            }
        }
    }
}

@Composable
fun DepositItemCard(deposit: Deposit) {
    val formattedAmount = String.format("Rp %,d", deposit.amount).replace(',', '.')
    val formattedDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(deposit.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Deposit $formattedAmount",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Ref: ${deposit.referenceId} | ${deposit.senderName}",
                    fontSize = 10.sp,
                    color = TextGray
                )
                Text(
                    text = formattedDate,
                    fontSize = 10.sp,
                    color = TextGray
                )
            }

            // Badge status
            val statusColor = when (deposit.status) {
                "APPROVED" -> BrandTeal
                "PENDING" -> BrandAmber
                else -> Color.Red
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = deposit.status,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }
    }
}

@Composable
fun BantuanTab() {
    val context = LocalContext.current
    val waMessage = "Halo Admin RuangOTP, saya ingin bertanya tentang layanan virtual number."
    val waLink = "https://wa.me/628133173026?text=${Uri.encode(waMessage)}"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Panduan Penggunaan Lengkap",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = TextLight,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Instruction Stepper
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FAQStepItem(
                        number = "1",
                        title = "Pilih Layanan & Pesan",
                        desc = "Di tab Layanan, cari dan pilih aplikasi yang ingin Anda aktifkan OTP. Pilih operator, lalu klik 'Beli Sekarang'."
                    )
                    FAQStepItem(
                        number = "2",
                        title = "Gunakan Nomor Virtual",
                        desc = "Salin nomor virtual yang didapatkan, lalu tempelkan di kotak registrasi aplikasi target (misal WhatsApp)."
                    )
                    FAQStepItem(
                        number = "3",
                        title = "Tunggu SMS Masuk",
                        desc = "Kembali ke tab 'Nomor Saya'. Tunggu beberapa saat sampai SMS OTP masuk. OTP Anda akan tampil otomatis!"
                    )
                    FAQStepItem(
                        number = "4",
                        title = "Garansi Batalkan Gratis",
                        desc = "Jika SMS tidak kunjung terkirim dalam 15 menit, silakan klik 'Batalkan'. Saldo Anda aman dan tidak akan terpotong (100% Gratis!)."
                    )
                }
            }
        }

        item {
            Text(
                text = "Butuh Bantuan? Silakan Hubungi Kami",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = TextLight
            )
        }

        // WhatsApp Customer Service card link
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFF25D366).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headset,
                            contentDescription = "WhatsApp CS Support",
                            tint = Color(0xFF25D366),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "WhatsApp Customer Service",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Ada masalah terkait pembayaran deposit DANA atau kegagalan system? Hubungi admin fast response di 08133173026.",
                        fontSize = 11.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waLink))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("whatsapp_cs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WA Admin",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hubungi Admin via WhatsApp",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FAQStepItem(number: String, title: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(BrandBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = TextGray,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

// Utility string labeling for semantic accessibility content descriptions
private fun labelString(text: String): String = text
