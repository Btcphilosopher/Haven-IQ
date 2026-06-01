package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AgentProfile
import com.example.data.model.Property
import com.example.ui.theme.*
import com.example.ui.viewmodel.HavenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailScreen(
    property: Property,
    viewModel: HavenViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val savedIds by viewModel.savedPropertyIds.collectAsState()
    val isSaved = savedIds.contains(property.id)

    val geminiLoading by viewModel.geminiValuationLoading.collectAsState()
    val geminiResult by viewModel.geminiValuationResult.collectAsState()

    val context = LocalContext.current
    var selectedDate by remember { mutableStateOf("15 Jun, 10:00 AM") }
    var isVirtualTour by remember { mutableStateOf(false) }
    var inquiryMessage by remember { mutableStateOf("Hi, I would like to review the floorplans, energy compliance certificates, and discuss mortgage feasibility pipelines for this property.") }
    var showBookingConfirmation by remember { mutableStateOf(false) }
    var showMessageConfirmation by remember { mutableStateOf(false) }

    // Get assigned agent details
    val agents by viewModel.allAgents.collectAsState()
    val assignedAgent = agents.find { it.id == property.agentId } ?: AgentProfile.SAMPLE_AGENTS.first()

    // Trigger Gemini valuation once when details open
    LaunchedEffect(property.id) {
        viewModel.runGeminiValuationAnalysis(property)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Asset Portfolio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Navigate back",
                            tint = CyanAccent
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleSave(property.id) },
                        modifier = Modifier.testTag("favorite_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Toggle saved status",
                            tint = if (isSaved) CoralAlert else TextWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateDark,
                    titleContentColor = TextWhite
                )
            )
        },
        containerColor = SlateDark,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
        ) {
            // High-resolution image banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                AsyncImage(
                    model = property.imageUrl,
                    contentDescription = property.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Linear gradient fade over picture for text clarity
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, SlateDark.copy(alpha = 0.95f)),
                                startY = 300f
                            )
                        )
                )

                // Status Pill & Verification Badges
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when (property.status) {
                                    "For Sale" -> CyanAccent.copy(alpha = 0.85f)
                                    "For Rent" -> EmeraldAccent.copy(alpha = 0.85f)
                                    "Under Offer" -> AmberAccent.copy(alpha = 0.85f)
                                    else -> TextMuted.copy(alpha = 0.85f)
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = property.status.uppercase(),
                            color = SlateDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (property.isVerified) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldAccent.copy(alpha = 0.9f))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Listing",
                                    tint = SlateDark,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "VERIFIED",
                                    color = SlateDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Property type overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateSurface.copy(alpha = 0.80f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = property.propertyType,
                        color = CyanAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Core Details Section
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                // Pricing Info
                Text(
                    text = "${property.currencySymbol}${String.format("%,.0f", property.price)}${if (property.status == "For Rent") "/month" else ""}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite
                )

                // Title
                Text(
                    text = property.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(8.dp))
                // Location row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = CyanAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = property.locationName,
                        fontSize = 14.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                // Layout specs grids (beds, baths, area)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateSurface)
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Bed, contentDescription = "Bedrooms", tint = CyanAccent, modifier = Modifier.size(20.dp))
                            Text(text = "${property.bedrooms}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Text(text = "Bedrooms", fontSize = 12.sp, color = TextMuted)
                    }

                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(SlateSurfaceVariant))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Bathtub, contentDescription = "Bathrooms", tint = CyanAccent, modifier = Modifier.size(20.dp))
                            Text(text = "${property.bathrooms}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Text(text = "Bathrooms", fontSize = 12.sp, color = TextMuted)
                    }

                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(SlateSurfaceVariant))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.SquareFoot, contentDescription = "Area", tint = CyanAccent, modifier = Modifier.size(20.dp))
                            Text(text = "${property.floorAreaSqm.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Text(text = "Sqm Area", fontSize = 12.sp, color = TextMuted)
                    }

                    Box(modifier = Modifier.width(1.dp).height(30.dp).background(SlateSurfaceVariant))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = "Energy", tint = AmberAccent, modifier = Modifier.size(20.dp))
                            Text(text = property.energyRating, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Text(text = "EPC Rating", fontSize = 12.sp, color = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                // Description Card
                Text(text = "Asset Specifications", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = property.description,
                    fontSize = 14.sp,
                    color = TextMuted,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Justify
                )

                Spacer(modifier = Modifier.height(24.dp))
                // MODULE 5: VALUATION & MARKET INTELLIGENCE ENGINE (HISTORICAL TRENDS GRAPH)
                Text(text = "Institutional Index Trendlines (2023 - Current)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Text(text = "Average valuation curve calibrated across local land registries.", fontSize = 11.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(12.dp))

                // Beautiful custom canvas charts
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Asset Value Change", fontSize = 12.sp, color = TextMuted)
                                Text("+13.1% Total Capital Appreciation", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = EmeraldAccent)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Est. Price/Sqm", fontSize = 12.sp, color = TextMuted)
                                val pricePerSqm = property.priceCurrent / (if (property.floorAreaSqm > 0) property.floorAreaSqm else 1.0)
                                Text("${property.currencySymbol}${String.format("%,.0f", pricePerSqm)}/㎡", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Draw visual chart canvas
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        ) {
                            val linePath = Path()
                            val width = size.width
                            val height = size.height
                            
                            // 4 data points: 2023, 2024, 2025, Active
                            val p1 = property.price2023
                            val p2 = property.price2024
                            val p3 = property.price2025
                            val p4 = property.priceCurrent
                            
                            val minVal = listOf(p1, p2, p3, p4).minOrNull() ?: 0.0
                            val maxVal = listOf(p1, p2, p3, p4).maxOrNull() ?: 1.0
                            val delta = if (maxVal - minVal > 0) (maxVal - minVal) else 1.0

                            fun getX(idx: Int): Float = (width / 3f) * idx
                            fun getY(valPrice: Double): Float {
                                val normalized = (valPrice - minVal) / delta
                                return (height - 30f) - (normalized * (height - 60f)).toFloat()
                            }

                            // Draw baseline grid lines
                            drawLine(
                                color = SlateSurfaceVariant.copy(alpha = 0.5f),
                                start = Offset(0f, height - 30f),
                                end = Offset(width, height - 30f),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = SlateSurfaceVariant.copy(alpha = 0.5f),
                                start = Offset(0f, 10f),
                                end = Offset(width, 10f),
                                strokeWidth = 1.dp.toPx()
                            )

                            // Generate smooth curve coordinates
                            linePath.moveTo(getX(0), getY(p1))
                            linePath.cubicTo(
                                (getX(0) + getX(1)) / 2f, getY(p1),
                                (getX(0) + getX(1)) / 2f, getY(p2),
                                getX(1), getY(p2)
                            )
                            linePath.cubicTo(
                                (getX(1) + getX(2)) / 2f, getY(p2),
                                (getX(1) + getX(2)) / 2f, getY(p3),
                                getX(2), getY(p3)
                            )
                            linePath.cubicTo(
                                (getX(2) + getX(3)) / 2f, getY(p3),
                                (getX(2) + getX(3)) / 2f, getY(p4),
                                getX(3), getY(p4)
                            )

                            // Stroke line path
                            drawPath(
                                path = linePath,
                                color = CyanAccent,
                                style = Stroke(width = 3.dp.toPx())
                            )

                            // Draw circles overlaying nodes
                            drawCircle(color = CyanAccent, radius = 6.dp.toPx(), center = Offset(getX(0), getY(p1)))
                            drawCircle(color = CyanAccent, radius = 6.dp.toPx(), center = Offset(getX(1), getY(p2)))
                            drawCircle(color = CyanAccent, radius = 6.dp.toPx(), center = Offset(getX(2), getY(p3)))
                            drawCircle(color = EmeraldAccent, radius = 8.dp.toPx(), center = Offset(getX(3), getY(p4)))
                        }

                        // Labels row under graph
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("2023", fontSize = 10.sp, color = TextMuted)
                            Text("2024", fontSize = 10.sp, color = TextMuted)
                            Text("2025", fontSize = 10.sp, color = TextMuted)
                            Text("ACTIVE", fontSize = 10.sp, color = EmeraldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                // AI VALUATION INTELLIGENCE BOX (GEMINI POWERED)
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "AI Intel",
                                tint = CyanAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Gemini Valuation Intelligence", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(CyanAccent.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("LIVE AI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                                    }
                                }
                                Text("Real-time economists appraisals & yield forecasts.", fontSize = 11.sp, color = TextMuted)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (geminiLoading) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Structuring appraisal matrix...", fontSize = 13.sp, color = TextMuted)
                            }
                        } else if (geminiResult != null) {
                            Text(
                                text = geminiResult!!,
                                fontSize = 13.sp,
                                color = TextWhite,
                                lineHeight = 20.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SlateDark)
                                    .padding(12.dp)
                            )
                        } else {
                            Button(
                                onClick = { viewModel.runGeminiValuationAnalysis(property) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = SlateDark),
                                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
                            ) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Appraise", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Automated AI Estimate", color = CyanAccent, fontSize = 13.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                // MODULE 10: NEIGHBOURHOOD INTELLIGENCE SYSTEM
                Text(text = "Neighbourhood Intelligence Overlays", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Text(text = "Environmental and walkability scores mapped with GIS coordinates.", fontSize = 11.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = SlateSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DirectionsWalk, contentDescription = "Walk Score", tint = CyanAccent)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Walk Score", fontSize = 11.sp, color = TextMuted)
                            Text("${property.walkScore}/100", fontSize = 16.sp, fontWeight = FontWeight.Black, color = TextWhite)
                            Text(if (property.walkScore > 90) "Walker's Paradise" else "Very Walkable", fontSize = 9.sp, color = EmeraldAccent)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = SlateSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldAccent.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DirectionsSubway, contentDescription = "Transit Score", tint = EmeraldAccent)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Transit Vector", fontSize = 11.sp, color = TextMuted)
                            Text("${property.transitScore}/100", fontSize = 16.sp, fontWeight = FontWeight.Black, color = TextWhite)
                            Text(if (property.transitScore > 90) "World Class" else "Good Transit", fontSize = 9.sp, color = EmeraldAccent)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = SlateSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .background(AmberAccent.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.School, contentDescription = "Schools Score", tint = AmberAccent)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Catchment Rank", fontSize = 11.sp, color = TextMuted)
                            Text("${property.schoolScore}/100", fontSize = 16.sp, fontWeight = FontWeight.Black, color = TextWhite)
                            Text(if (property.schoolScore > 90) "Outstanding" else "Above Average", fontSize = 9.sp, color = AmberAccent)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                // FINANCIAL OVERVIEW GRID
                Text(text = "Institutional Cost Matrix & Carry Fees", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Tax & Stamp Duty (Annual)", fontSize = 13.sp, color = TextMuted)
                            Text("${property.currencySymbol}${String.format("%,.0f", property.annualTax)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Divider(color = SlateSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Est. HOA & Maintenance (Monthly)", fontSize = 13.sp, color = TextMuted)
                            Text("${property.currencySymbol}${String.format("%,.0f", property.hoaFeesMonthly)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Divider(color = SlateSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Projected Investment Net Yield (Rent)", fontSize = 13.sp, color = TextMuted)
                            Text("${property.rentalYieldPercent}% Net Yield", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
                // MODULE 6: AGENT PROFILE & INTEGRATION CARD
                Text(text = "Appointed Real Estate Advisor", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = assignedAgent.imageUrl,
                            contentDescription = assignedAgent.name,
                            modifier = Modifier
                                .size(55.dp)
                                .clip(CircleShape)
                                .border(1.dp, CyanAccent, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = assignedAgent.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                if (assignedAgent.isVerified) {
                                    Icon(imageVector = Icons.Default.Verified, contentDescription = "Verified Broker", tint = CyanAccent, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(text = assignedAgent.agencyName, fontSize = 12.sp, color = TextMuted)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(imageVector = Icons.Default.Star, contentDescription = "Rating", tint = AmberAccent, modifier = Modifier.size(12.dp))
                                Text(text = "${assignedAgent.rating} Star Broker", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                // MODULE 7: APPOINTMENT VIEWINGS & BOOKING SYSTEM ENGINE
                Text(text = "Schedule Physical or Virtual Tour", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Text(text = "Instantly register your calendar appointment slots inside local databases.", fontSize = 11.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Select Appointment Date", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Grid of interactive preset dates
                        val dates = listOf("15 Jun, 10:00 AM", "15 Jun, 02:00 PM", "16 Jun, 11:30 AM", "17 Jun, 04:00 PM")
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            dates.forEach { date ->
                                val isSelected = date == selectedDate
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyanAccent else SlateSurfaceVariant)
                                        .border(1.dp, if (isSelected) CyanAccent else SlateSurfaceVariant, RoundedCornerShape(8.dp))
                                        .clickable { selectedDate = date }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = date,
                                        color = if (isSelected) SlateDark else TextWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        // In person vs virtual switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Virtual Audio/Video Walkthrough", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                                Text(text = "Attend the broker walkthrough live via mobile screen.", fontSize = 11.sp, color = TextMuted)
                            }
                            Switch(
                                checked = isVirtualTour,
                                onCheckedChange = { isVirtualTour = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SlateDark,
                                    checkedTrackColor = CyanAccent,
                                    uncheckedThumbColor = TextMuted,
                                    uncheckedTrackColor = SlateSurfaceVariant
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                viewModel.bookPropertyViewing(
                                    propertyId = property.id,
                                    propertyTitle = property.title,
                                    agentId = assignedAgent.id,
                                    agentName = assignedAgent.name,
                                    dateTime = selectedDate,
                                    isVirtual = isVirtualTour
                                )
                                showBookingConfirmation = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("book_viewing_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                        ) {
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = "Booking", tint = SlateDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Register Viewing Appointment",
                                color = SlateDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        AnimatedVisibility(visible = showBookingConfirmation) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldAccent.copy(alpha = 0.15f))
                                    .border(1.dp, EmeraldAccent, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = EmeraldAccent)
                                    Column {
                                        Text(text = "Viewing Scheduled Successfully!", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                        Text(text = "Confined to databases. Visit of ${property.title} registered on $selectedDate.", fontSize = 11.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                // DIRECT SECURE ENCRYPTED INTERACTION PANEL
                Text(text = "Inquire Direct Broker Line", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Text(text = "All communications are secured on SSL encryption pipelines.", fontSize = 11.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.EnhancedEncryption, contentDescription = "Secure", tint = CyanAccent, modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text("Secure Messaging Protocol", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                Text("Recipient: ${assignedAgent.name} (${assignedAgent.agencyName})", fontSize = 11.sp, color = TextMuted)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = inquiryMessage,
                            onValueChange = { inquiryMessage = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .testTag("message_input_box"),
                            textStyle = TextStyle(color = TextWhite, fontSize = 13.sp),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = SlateSurfaceVariant,
                                containerColor = SlateDark
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.sendMessage(
                                    propertyId = property.id,
                                    agentId = assignedAgent.id,
                                    text = inquiryMessage
                                )
                                showMessageConfirmation = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("send_inquiry_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, CyanAccent)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = CyanAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dispatch encrypted signal request", color = CyanAccent, fontWeight = FontWeight.SemiBold)
                        }

                        AnimatedVisibility(visible = showMessageConfirmation) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldAccent.copy(alpha = 0.15f))
                                    .border(1.dp, EmeraldAccent, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Chat, contentDescription = "Success", tint = EmeraldAccent)
                                    Column {
                                        Text(text = "Signal Dispatched!", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                        Text(text = "Sent to ${assignedAgent.name}. View communications inside the Inbox tab.", fontSize = 11.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
