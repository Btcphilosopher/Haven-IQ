package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.HavenViewModel

@Composable
fun MainScreen(
    viewModel: HavenViewModel,
    onNavigateToDetail: (Property) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(MainTab.MAP) }

    Scaffold(
        bottomBar = {
            CustomBottomNavigationBar(
                activeTab = activeTab,
                onTabSelected = { activeTab = it }
            )
        },
        containerColor = SlateDark,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (activeTab) {
                MainTab.MAP -> {
                    MapDiscoveryScreen(
                        viewModel = viewModel,
                        onPropertySelected = onNavigateToDetail
                    )
                }
                MainTab.ACTIVITY -> {
                    ActivityCalendarTab(viewModel = viewModel, onNavigateToDetail = onNavigateToDetail)
                }
                MainTab.SAVED -> {
                    SavedSearchesTab(viewModel = viewModel, onNavigateToDetail = onNavigateToDetail)
                }
                MainTab.INBOX -> {
                    InboxTab(viewModel = viewModel, onNavigateToDetail = onNavigateToDetail)
                }
                MainTab.WORKFLOW -> {
                    WorkflowDashboardTab(viewModel = viewModel)
                }
            }
        }
    }
}

enum class MainTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    MAP("Discovery", Icons.Default.Explore),
    ACTIVITY("Visits", Icons.Default.CalendarToday),
    SAVED("Saved", Icons.Default.Favorite),
    INBOX("Inbox", Icons.Default.ChatBubble),
    WORKFLOW("Workflow", Icons.Default.Payments)
}

@Composable
fun CustomBottomNavigationBar(
    activeTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = SlateSurface,
        tonalElevation = 8.dp,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .shadow(16.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        MainTab.values().forEach { tab ->
            val isSelected = activeTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = if (isSelected) SlateDark else TextMuted
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) CyanAccent else TextMuted
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = CyanAccent
                )
            )
        }
    }
}

// ==========================================
// TABS IMPLEMENTATION
// ==========================================

// --- TAB 2: ACTIVITY CALENDAR (VISITS & VIEWINGS) ---
@Composable
fun ActivityCalendarTab(
    viewModel: HavenViewModel,
    onNavigateToDetail: (Property) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookings by viewModel.allBookings.collectAsState()
    val properties by viewModel.allProperties.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text("Your Viewing Appointments", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        Text("Manage scheduled in-person and holographic portfolio inspections.", fontSize = 12.sp, color = TextMuted)
        
        Spacer(modifier = Modifier.height(20.dp))

        if (bookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SlateSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.EventBusy, contentDescription = "", tint = CyanAccent, modifier = Modifier.size(28.dp))
                    }
                    Text("No viewings scheduled yet.", fontSize = 15.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Select any listing asset on the Discovery map and lock a meeting time with their advisors.", fontSize = 12.sp, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(260.dp))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookings) { booking ->
                    val matchingProp = properties.find { it.id == booking.propertyId }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateSurfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (booking.isVirtual) CyanAccent.copy(alpha = 0.15f) else EmeraldAccent.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (booking.isVirtual) "VIRTUAL AUDIT" else "PHYSICAL TOUR",
                                        color = if (booking.isVirtual) CyanAccent else EmeraldAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = booking.status.uppercase(),
                                    color = EmeraldAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = booking.propertyTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = "Date", tint = CyanAccent, modifier = Modifier.size(14.dp))
                                Text(text = booking.dateTime, fontSize = 13.sp, color = TextWhite, fontWeight = FontWeight.SemiBold)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = "Agent", tint = TextMuted, modifier = Modifier.size(14.dp))
                                Text(text = "Appointed Advisor: ${booking.agentName}", fontSize = 12.sp, color = TextMuted)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (matchingProp != null) {
                                    Button(
                                        onClick = { onNavigateToDetail(matchingProp) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceVariant),
                                        modifier = Modifier.weight(1.0f)
                                    ) {
                                        Text("Review Asset", color = TextWhite, fontSize = 12.sp)
                                    }
                                }

                                Button(
                                    onClick = { viewModel.cancelPropertyViewing(booking.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.6f)),
                                    modifier = Modifier.weight(0.8f)
                                ) {
                                    Text("Unschedule", color = CoralAlert, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 3: SAVED PROPERTIES & LISTING ALERTS ---
@Composable
fun SavedSearchesTab(
    viewModel: HavenViewModel,
    onNavigateToDetail: (Property) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.savedProperties.collectAsState()
    val savedSearches by viewModel.allSavedSearches.collectAsState()

    var showSearchesSection by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Tab subheader toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (showSearchesSection) "Alert Subscriptions" else "Saved Investment Assets",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Text(
                    text = if (showSearchesSection) "Real-time query trackers linked with push channels." else "Fast access bookmarks for valuation comparisons.",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Dual tabs inside saved area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SlateSurface)
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (!showSearchesSection) CyanAccent else Color.Transparent)
                    .clickable { showSearchesSection = false }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Saved Listings (${favorites.size})", color = if (!showSearchesSection) SlateDark else TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (showSearchesSection) CyanAccent else Color.Transparent)
                    .clickable { showSearchesSection = true }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Search Alerts (${savedSearches.size})", color = if (showSearchesSection) SlateDark else TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!showSearchesSection) {
            // Bookmarks List
            if (favorites.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.FavoriteBorder, contentDescription = "", tint = TextMuted, modifier = Modifier.size(50.dp))
                        Text("No saved properties.", fontSize = 15.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("Add properties to your collection to track price histories.", fontSize = 12.sp, color = TextMuted)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites) { prop ->
                        PropertyWideCard(property = prop, onClick = { onNavigateToDetail(prop) })
                    }
                }
            }
        } else {
            // Searches List
            if (savedSearches.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.AddAlert, contentDescription = "", tint = TextMuted, modifier = Modifier.size(50.dp))
                        Text("No alert notifications created.", fontSize = 15.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("Set filters on map and save query alerts to track market fluctuations.", fontSize = 12.sp, color = TextMuted)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savedSearches) { s ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = s.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                        Text(
                                            text = "Filters: ${s.propertyType ?: "All Sectors"} | Range: ${s.minPrice?.toInt() ?: 0} - ${s.maxPrice?.toInt() ?: 10000000}",
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }

                                    IconButton(onClick = { viewModel.deleteSearchAlert(s.id) }) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Alert", tint = CoralAlert)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PropertyWideCard(
    property: Property,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(115.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface)
    ) {
        Row {
            AsyncImage(
                model = property.imageUrl,
                contentDescription = property.title,
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .padding(10.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = property.propertyType, fontSize = 10.sp, color = CyanAccent, fontWeight = FontWeight.Bold)
                        if (property.isVerified) {
                            Icon(imageVector = Icons.Default.Verified, contentDescription = "", tint = EmeraldAccent, modifier = Modifier.size(13.dp))
                        }
                    }
                    Text(text = property.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = property.locationName, fontSize = 11.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${property.currencySymbol}${String.format("%,.0f", property.price)}${if (property.status == "For Rent") "/mo" else ""}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhite
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "${property.bedrooms} Beds", fontSize = 11.sp, color = TextMuted)
                        Text(text = "|", fontSize = 11.sp, color = SlateSurfaceVariant)
                        Text(text = "${property.floorAreaSqm.toInt()}㎡", fontSize = 11.sp, color = TextMuted)
                    }
                }
            }
        }
    }
}

// --- TAB 4: BROKER INBOX CHAT SYSTEM ---
@Composable
fun InboxTab(
    viewModel: HavenViewModel,
    onNavigateToDetail: (Property) -> Unit,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.allMessages.collectAsState()
    val agents by viewModel.allAgents.collectAsState()
    val properties by viewModel.allProperties.collectAsState()

    var activeAgentId by remember { mutableStateOf<String?>(null) }
    var userDraftText by remember { mutableStateOf("") }

    val activeAgent = agents.find { it.id == activeAgentId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(14.dp)
    ) {
        if (activeAgentId == null) {
            // List of active conversations
            Text("Encrypted Messaging Streams", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            Text("SSL cryptographically secured agent-broker communications.", fontSize = 12.sp, color = TextMuted)

            Spacer(modifier = Modifier.height(20.dp))

            if (agents.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CyanAccent)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(agents) { agent ->
                        // Get latest message for summary
                        val lastMsg = messages.filter { it.agentId == agent.id }.lastOrNull()

                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.clickable { activeAgentId = agent.id },
                            border = BorderStroke(1.dp, SlateSurfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = agent.imageUrl,
                                    contentDescription = "",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, CyanAccent, CircleShape),
                                    contentScale = ContentScale.Crop
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(text = agent.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                            if (agent.isVerified) {
                                                Icon(imageVector = Icons.Default.Verified, contentDescription = "", tint = CyanAccent, modifier = Modifier.size(13.dp))
                                            }
                                        }

                                        Text(text = "RATING: ${agent.rating}", fontSize = 10.sp, color = AmberAccent, fontWeight = FontWeight.Bold)
                                    }

                                    Text(text = agent.agencyName, fontSize = 11.sp, color = TextMuted)

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = lastMsg?.messageText ?: "Initialize conversation about asset briefs...",
                                        fontSize = 12.sp,
                                        color = if (lastMsg != null) TextWhite else TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeAgent != null) {
            // Live conversation stream view
            val filteredMsgs = messages.filter { it.agentId == activeAgentId }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { activeAgentId = null }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = CyanAccent)
                }

                AsyncImage(
                    model = activeAgent.imageUrl,
                    contentDescription = "",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = activeAgent.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Text(text = "Secured encrypted channel", fontSize = 10.sp, color = EmeraldAccent, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = SlateSurfaceVariant)

            // Chat lines list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredMsgs) { msg ->
                    val isMe = msg.isFromUser
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isMe) 12.dp else 2.dp,
                                        bottomEnd = if (isMe) 2.dp else 12.dp
                                    )
                                )
                                .background(if (isMe) CyanAccent else SlateSurface)
                                .padding(12.dp)
                                .widthIn(max = 240.dp)
                        ) {
                            Text(
                                text = msg.messageText,
                                fontSize = 13.sp,
                                color = if (isMe) SlateDark else TextWhite
                            )
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = userDraftText,
                    onValueChange = { userDraftText = it },
                    placeholder = { Text("Write encrypted message...", fontSize = 13.sp, color = TextMuted) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inbox_chat_input"),
                    textStyle = TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateSurfaceVariant,
                        containerColor = SlateSurface
                    )
                )

                IconButton(
                    onClick = {
                        if (userDraftText.isNotBlank()) {
                            viewModel.sendMessage(
                                propertyId = "prop_1",
                                agentId = activeAgent.id,
                                text = userDraftText
                            )
                            userDraftText = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CyanAccent)
                        .size(42.dp)
                        .testTag("send_chat_button")
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "", tint = SlateDark, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// --- TAB 5: TRANSACTION WORKFLOWS & PORTFOLIO ENGINE ---
@Composable
fun WorkflowDashboardTab(
    viewModel: HavenViewModel,
    modifier: Modifier = Modifier
) {
    // Valuation analysis model states
    var tempPurchasePrice by remember { mutableStateOf("4750000") }
    var tempMortgageInterestState by remember { mutableStateOf("4.5") }
    var tempMonthlyRentalExpected by remember { mutableStateOf("15000") }

    val calcPrice = tempPurchasePrice.doubleValue() ?: 1.0
    val calcInterest = (tempMortgageInterestState.doubleValue() ?: 4.0) / 100.0
    val calcRent = tempMonthlyRentalExpected.doubleValue() ?: 0.0

    // Net Yield formula: (Rent * 12) / Purchase price
    val calculatedCapYield = if (calcPrice > 0) (calcRent * 12) / calcPrice * 100f else 0f
    
    // Mortgage estimation formula (Simple interest amortization mockup)
    val principalLoanRatio = 0.8 // 80% Loan to Value
    val loanAmount = calcPrice * principalLoanRatio
    val calculatedMonthlyInterestCharge = if (loanAmount > 0) (loanAmount * calcInterest) / 12f else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Your Escrow & Pipeline Contracts", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        Text("Track ongoing purchases, rent agreements, compliance certificates.", fontSize = 11.sp, color = TextMuted)

        // buying workflow steps visualizer
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Kensington Penthouse Purchase Tracking", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                
                // Active timeline
                val steps = listOf(
                    "Offer Approved" to true,
                    "Escrow Downpaid" to true,
                    "Client Diligence Verified" to true,
                    "Deed Dispatch Signed" to false
                )

                steps.forEachIndexed { idx, pair ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (pair.second) EmeraldAccent else SlateSurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (pair.second) {
                                Icon(Icons.Default.Check, contentDescription = "", tint = SlateDark, modifier = Modifier.size(13.dp))
                            } else {
                                Text("${idx + 1}", fontSize = 10.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column {
                            Text(text = pair.first, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (pair.second) TextWhite else TextMuted)
                            Text(
                                text = if (pair.second) "Completed & Locked on postgis secure hashes." else "Pending digital broker signatures and certificate seals.",
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                    }

                    if (idx < steps.size - 1) {
                        Box(
                            modifier = Modifier
                                .padding(start = 11.dp)
                                .width(2.dp)
                                .height(20.dp)
                                .background(if (pair.second) EmeraldAccent else SlateSurfaceVariant)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // MODULE 5-6: YIELD COMPARABLES & LIVE PORTFOLIO INVESTMENT MODEL CALCULATOR
        Text("Real Estate Yield & Leverage Calculator", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        Text("Assess capital leverage, financial net yields, and mortgage monthly carry.", fontSize = 11.sp, color = TextMuted)

        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SlateSurfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Inputs Info
                OutlinedTextField(
                    value = tempPurchasePrice,
                    onValueChange = { tempPurchasePrice = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Purchase Price (£)", color = CyanAccent) },
                    modifier = Modifier.fillMaxWidth().testTag("calc_price_input"),
                    textStyle = TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateSurfaceVariant
                    )
                )

                OutlinedTextField(
                    value = tempMonthlyRentalExpected,
                    onValueChange = { tempMonthlyRentalExpected = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Monthly Rent (£)", color = CyanAccent) },
                    modifier = Modifier.fillMaxWidth().testTag("calc_rent_input"),
                    textStyle = TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateSurfaceVariant
                    )
                )

                OutlinedTextField(
                    value = tempMortgageInterestState,
                    onValueChange = { tempMortgageInterestState = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Mortgage Interest Rate (%)", color = CyanAccent) },
                    modifier = Modifier.fillMaxWidth().testTag("calc_interest_input"),
                    textStyle = TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = SlateSurfaceVariant
                    )
                )

                Divider(color = SlateSurfaceVariant)

                // Computed Output Visuals
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Calculated Interest Carry", fontSize = 11.sp, color = TextMuted)
                        Text(
                            text = "£${String.format("%,.2f", calculatedMonthlyInterestCharge)}/mo",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = CoralAlert
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Calculated Capital Yield", fontSize = 11.sp, color = TextMuted)
                        Text(
                            text = "${String.format("%.2f", calculatedCapYield)}% Net Yield",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = EmeraldAccent
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

// Help string parser
private fun String.doubleValue(): Double? {
    return this.toDoubleOrNull()
}
