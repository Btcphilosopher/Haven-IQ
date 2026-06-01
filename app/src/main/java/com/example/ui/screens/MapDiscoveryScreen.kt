package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Property
import com.example.ui.theme.*
import com.example.ui.viewmodel.HavenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapDiscoveryScreen(
    viewModel: HavenViewModel,
    onPropertySelected: (Property) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredProperties by viewModel.filteredProperties.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isDrawSearch by viewModel.drawAreaActive.collectAsState()

    // Map interactions
    var mapZoom by remember { mutableStateOf(14f) }
    var mapCenterOffsetX by remember { mutableStateOf(0f) }
    var mapCenterOffsetY by remember { mutableStateOf(0f) }

    // Overlays switches
    var showSchoolsOverlay by remember { mutableStateOf(false) }
    var showTransitOverlay by remember { mutableStateOf(false) }

    // Advanced filtering sheet state
    var showFilterSheet by remember { mutableStateOf(false) }

    // Draw lines recording state
    val drawnPathPoints = remember { mutableStateListOf<Offset>() }

    Box(modifier = modifier.fillMaxSize()) {
        
        // INTERACTIVE GIS GEO-MAP CANVAS ENGINE
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateDark)
                .pointerInput(isDrawSearch) {
                    if (isDrawSearch) {
                        detectDragGestures(
                            onDragStart = { drawnPathPoints.clear() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                drawnPathPoints.add(change.position)
                            },
                            onDragEnd = {
                                // Simulate filtering inside drawn bounds
                                // Already handled by setting _drawAreaActive state which restricts boundaries
                            }
                        )
                    } else {
                        // Standard map dragging
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            mapCenterOffsetX += dragAmount.x
                            mapCenterOffsetY += dragAmount.y
                        }
                    }
                }
        ) {
            val width = size.width
            val height = size.height

            // 1. Draw Simulated GIS topographic gridding elements
            val gridSpacing = 80f
            val startX = (mapCenterOffsetX % gridSpacing)
            val startY = (mapCenterOffsetY % gridSpacing)

            var cx = startX
            while (cx < width) {
                drawLine(
                    color = SlateSurfaceVariant.copy(alpha = 0.25f),
                    start = Offset(cx, 0f),
                    end = Offset(cx, height),
                    strokeWidth = 1f
                )
                cx += gridSpacing
            }

            var cy = startY
            while (cy < height) {
                drawLine(
                    color = SlateSurfaceVariant.copy(alpha = 0.25f),
                    start = Offset(0f, cy),
                    end = Offset(width, cy),
                    strokeWidth = 1f
                )
                cy += gridSpacing
            }

            // 2. Draw Simulated Geographic waterbodies and tube transit grids
            // Draw Thames River mockup
            val thamesPath = Path().apply {
                moveTo(-100f + mapCenterOffsetX, height * 0.55f + mapCenterOffsetY)
                cubicTo(
                    width * 0.3f + mapCenterOffsetX, height * 0.45f + mapCenterOffsetY,
                    width * 0.6f + mapCenterOffsetX, height * 0.65f + mapCenterOffsetY,
                    width + 100f + mapCenterOffsetX, height * 0.5f + mapCenterOffsetY
                )
            }
            drawPath(
                path = thamesPath,
                color = Color(0xFF1B2C42),
                style = Stroke(width = 44.dp.toPx())
            )

            // Draw Transit Line Mockups (Tube channels) if overlay enabled
            if (showTransitOverlay) {
                val circleTubePath = Path().apply {
                    moveTo(-100f + mapCenterOffsetX, height * 0.35f + mapCenterOffsetY)
                    lineTo(width + 100f + mapCenterOffsetX, height * 0.35f + mapCenterOffsetY)
                }
                drawPath(
                    path = circleTubePath,
                    color = EmeraldAccent.copy(alpha = 0.4f),
                    style = Stroke(width = 3.dp.toPx())
                )
                
                val centralLinePath = Path().apply {
                    moveTo(-100f + mapCenterOffsetX, height * 0.2f + mapCenterOffsetY)
                    cubicTo(
                        width * 0.5f + mapCenterOffsetX, height * 0.2f + mapCenterOffsetY,
                        width * 0.5f + mapCenterOffsetX, height * 0.8f + mapCenterOffsetY,
                        width + 100f + mapCenterOffsetX, height * 0.8f + mapCenterOffsetY
                    )
                }
                drawPath(
                    path = centralLinePath,
                    color = CoralAlert.copy(alpha = 0.4f),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Draw Schools / Outstanding catchments if overlay enabled
            if (showSchoolsOverlay) {
                // Draw radiating circles signifying high-score school catchment grids
                drawCircle(
                    color = AmberAccent.copy(alpha = 0.08f),
                    radius = 90.dp.toPx(),
                    center = Offset(width * 0.25f + mapCenterOffsetX, height * 0.3f + mapCenterOffsetY)
                )
                drawCircle(
                    color = AmberAccent.copy(alpha = 0.08f),
                    radius = 110.dp.toPx(),
                    center = Offset(width * 0.70f + mapCenterOffsetX, height * 0.65f + mapCenterOffsetY)
                )
            }

            // Draw current drawn touch search path points
            if (isDrawSearch && drawnPathPoints.size > 1) {
                val userStrokePath = Path().apply {
                    moveTo(drawnPathPoints[0].x, drawnPathPoints[0].y)
                    for (i in 1 until drawnPathPoints.size) {
                        lineTo(drawnPathPoints[i].x, drawnPathPoints[i].y)
                    }
                }
                drawPath(
                    path = userStrokePath,
                    color = CyanAccent,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        // 3. Render Property Coordinate Clusters overlaying GIS points
        filteredProperties.forEachIndexed { index, property ->
            // Distribute points deterministically on coordinates relative to map offsetX/offsetY
            val baseCoordX = (property.longitude + 0.2) * 2800f + mapCenterOffsetX
            val baseCoordY = (51.6 - property.latitude) * 3200f + mapCenterOffsetY

            // Scale based on zoom level
            val offsetCoords = Offset(baseCoordX.toFloat(), baseCoordY.toFloat())

            // Draw clusters onto matching coordinates
            Box(
                modifier = Modifier
                    .offset(x = (offsetCoords.x / 14f * mapZoom).dp, y = (offsetCoords.y / 14f * mapZoom).dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateCard.copy(alpha = 0.95f))
                    .border(2.dp, CyanAccent, RoundedCornerShape(12.dp))
                    .clickable { onPropertySelected(property) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (property.propertyType == "Luxury Estate") Icons.Default.Diamond else Icons.Default.Home,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${property.currencySymbol}${String.format("%,.0f", property.price / 1000)}k",
                        color = TextWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // TOP CONTROLS SECTION (Search bar, quick action icons)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 50.dp) // Offset above Android clock notch safely
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // High-end Search Field Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.95f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                border = BorderStroke(1.dp, SlateSurfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search icon",
                        tint = CyanAccent
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Search location, schools, postal indices...", fontSize = 13.sp, color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("map_search_input"),
                        textStyle = TextStyle(color = TextWhite, fontSize = 14.sp),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            containerColor = Color.Transparent
                        )
                    )
                    
                    // Instant Filter Sheet trigger button
                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier.testTag("filter_sheet_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Show filters",
                            tint = CyanAccent
                        )
                    }
                }
            }

            // Quick Layer Controls (Zoom, overlays, draw-to-search actions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // School overlay toggle
                    FilterChip(
                        selected = showSchoolsOverlay,
                        onClick = { showSchoolsOverlay = !showSchoolsOverlay },
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = "", modifier = Modifier.size(14.dp)) },
                        label = { Text("Schools Cap", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberAccent,
                            selectedLabelColor = SlateDark,
                            selectedLeadingIconColor = SlateDark,
                            containerColor = SlateSurface,
                            labelColor = TextWhite,
                            iconColor = CyanAccent
                        )
                    )

                    // Transit overlay toggle
                    FilterChip(
                        selected = showTransitOverlay,
                        onClick = { showTransitOverlay = !showTransitOverlay },
                        leadingIcon = { Icon(Icons.Default.DirectionsSubway, contentDescription = "", modifier = Modifier.size(14.dp)) },
                        label = { Text("Tube Routes", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldAccent,
                            selectedLabelColor = SlateDark,
                            selectedLeadingIconColor = SlateDark,
                            containerColor = SlateSurface,
                            labelColor = TextWhite,
                            iconColor = CyanAccent
                        )
                    )
                }

                // DRAW-TO-SEARCH Area selection toggle
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDrawSearch) CyanAccent else SlateSurface)
                        .border(1.dp, if (isDrawSearch) CyanAccent else SlateSurfaceVariant, RoundedCornerShape(12.dp))
                        .clickable { viewModel.toggleDrawArea() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gesture,
                            contentDescription = "Draw Search",
                            tint = if (isDrawSearch) SlateDark else CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isDrawSearch) "DRAW ACTIVE" else "DRAW MAP",
                            color = if (isDrawSearch) SlateDark else TextWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // FLOATING ZOOM AND MAP CONTROL PILLS (RIGHT-CENTER)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { if (mapZoom < 22f) mapZoom += 1f },
                containerColor = SlateSurface,
                contentColor = CyanAccent,
                modifier = Modifier.size(44.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Zoom In")
            }

            FloatingActionButton(
                onClick = { if (mapZoom > 8f) mapZoom -= 1f },
                containerColor = SlateSurface,
                contentColor = CyanAccent,
                modifier = Modifier.size(44.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Zoom Out")
            }

            FloatingActionButton(
                onClick = {
                    mapCenterOffsetX = 0f
                    mapCenterOffsetY = 0f
                    mapZoom = 14f
                    drawnPathPoints.clear()
                    viewModel.clearFilters()
                },
                containerColor = SlateSurface,
                contentColor = CyanAccent,
                modifier = Modifier.size(44.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Recenter Map")
            }
        }

        // CAROUSEL LIST OVERLAY AT BOTTOM
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding() // Safe margin above swipe bar device
                .padding(bottom = 80.dp) // Avoid tabbar overlaps
        ) {
            // Count information
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateSurface.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${filteredProperties.size} listings found inside view",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyanAccent
                    )
                }

                if (isDrawSearch) {
                    Text(
                        text = "Trace finger over screen to restrict",
                        color = TextWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (filteredProperties.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SlateSurface)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "", tint = TextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("No properties match active search vectors.", fontSize = 13.sp, color = TextWhite)
                        Text("Try widening the price, epc levels, or resetting draw paths.", fontSize = 11.sp, color = TextMuted)
                    }
                }
            } else {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredProperties) { prop ->
                        MapPropertyCarouselCard(
                            property = prop,
                            onClick = { onPropertySelected(prop) }
                        )
                    }
                }
            }
        }

        // MODULE 3: ADVANCED MULTI-VARIABLE SEARCH & FILTER SHEET M3
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                containerColor = SlateDark,
                dragHandleColor = CyanAccent
            ) {
                AdvancedFilterContent(
                    viewModel = viewModel,
                    onClose = { showFilterSheet = false }
                )
            }
        }
    }
}

@Composable
fun MapPropertyCarouselCard(
    property: Property,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(280.dp)
            .height(120.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight()
            ) {
                AsyncImage(
                    model = property.imageUrl,
                    contentDescription = property.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // verified marker
                if (property.isVerified) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = EmeraldAccent,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .size(16.dp)
                            .shadow(2.dp, CircleShape)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .padding(10.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = property.propertyType,
                            color = CyanAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "EPC: ${property.energyRating}",
                            color = if (property.energyRating == "A" || property.energyRating == "B") EmeraldAccent else AmberAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = property.title,
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = property.locationName,
                        color = TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${property.currencySymbol}${String.format("%,.0f", property.price)}${if (property.status == "For Rent") "/mo" else ""}",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Bed, contentDescription = "Beds", tint = TextMuted, modifier = Modifier.size(12.dp))
                        Text(text = "${property.bedrooms}", fontSize = 10.sp, color = TextWhite)
                        Icon(imageVector = Icons.Default.SquareFoot, contentDescription = "Area", tint = TextMuted, modifier = Modifier.size(12.dp))
                        Text(text = "${property.floorAreaSqm.toInt()}㎡", fontSize = 10.sp, color = TextWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun AdvancedFilterContent(
    viewModel: HavenViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedType by viewModel.selectedType.collectAsState()
    val priceRange by viewModel.priceRange.collectAsState()
    val minTransitScore by viewModel.minTransitScore.collectAsState()
    val minSchoolScore by viewModel.minSchoolScore.collectAsState()
    val commuteTime by viewModel.commuteTimeMinutes.collectAsState()

    var tempAlertTitle by remember { mutableStateOf("") }
    var saveAlertRequested by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Advanced Filtering Engine", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close Sheet", tint = CyanAccent)
            }
        }

        Divider(color = SlateSurfaceVariant)

        // 1. Property type
        Text("Sector / Property Type", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
        val types = listOf("All", "House", "Apartment", "Commercial", "Luxury Estate")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            types.forEach { type ->
                val isSelected = type == selectedType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) CyanAccent else SlateSurfaceVariant)
                        .clickable { viewModel.setSelectedType(type) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = type,
                        color = if (isSelected) SlateDark else TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. Price Range Slider
        Text("Investment Pricing Threshold", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Min: £${String.format("%,.0f", priceRange.start)}", fontSize = 12.sp, color = TextMuted)
            Text("Max: £${String.format("%,.0f", priceRange.endInclusive)}", fontSize = 12.sp, color = TextMuted)
        }
        RangeSlider(
            value = priceRange.start..priceRange.endInclusive,
            onValueChange = { viewModel.setPriceRange(it) },
            valueRange = 0f..10000000f,
            steps = 20,
            colors = SliderDefaults.colors(
                thumbColor = CyanAccent,
                activeTrackColor = CyanAccent,
                inactiveTrackColor = SlateSurfaceVariant
            )
        )

        // 3. School overlays score slider
        Text("Minimum Outstanding Primary Catchment (Schools)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("No Threshold", fontSize = 11.sp, color = TextMuted)
            Text("Min Rating: $minSchoolScore/100", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberAccent)
        }
        Slider(
            value = minSchoolScore.toFloat(),
            onValueChange = { viewModel.setMinSchoolScore(it.toInt()) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = AmberAccent,
                activeTrackColor = AmberAccent,
                inactiveTrackColor = SlateSurfaceVariant
            )
        )

        // 4. Commute Transit score slider
        Text("Localized Transit linkage capacity (MTR Score)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("No Threshold", fontSize = 11.sp, color = TextMuted)
            Text("Min Score: $minTransitScore/100", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
        }
        Slider(
            value = minTransitScore.toFloat(),
            onValueChange = { viewModel.setMinTransitScore(it.toInt()) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = EmeraldAccent,
                activeTrackColor = EmeraldAccent,
                inactiveTrackColor = SlateSurfaceVariant
            )
        )

        // 5. Commute duration minutes slider mockup
        Text("Max Commute Time To London Financial Core", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("< 15 mins", fontSize = 11.sp, color = TextMuted)
            Text("Limit: $commuteTime minutes", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
        }
        Slider(
            value = commuteTime.toFloat(),
            onValueChange = { viewModel.setCommuteTimeMinutes(it.toInt()) },
            valueRange = 15f..90f,
            colors = SliderDefaults.colors(
                thumbColor = CyanAccent,
                activeTrackColor = CyanAccent,
                inactiveTrackColor = SlateSurfaceVariant
            )
        )

        Divider(color = SlateSurfaceVariant)

        // MODULE 8: SAVED SEARCH & ALARM ALERT COMPONENT (INLINE FORM)
        if (!saveAlertRequested) {
            Button(
                onClick = { saveAlertRequested = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceVariant)
            ) {
                Icon(imageVector = Icons.Default.AddAlert, contentDescription = "Alarm", tint = CyanAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lock Filters Into Saved Search Alert", color = CyanAccent)
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Trigger Alert Notifications", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    OutlinedTextField(
                        value = tempAlertTitle,
                        onValueChange = { tempAlertTitle = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alert_name_input"),
                        placeholder = { Text("E.g: Luxury Kensington For Sale under 5M", fontSize = 12.sp, color = TextMuted) },
                        textStyle = TextStyle(color = TextWhite, fontSize = 13.sp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (tempAlertTitle.isNotBlank()) {
                                    viewModel.saveCurrentSearchAlert(tempAlertTitle)
                                    tempAlertTitle = ""
                                    saveAlertRequested = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Alert", color = SlateDark)
                        }

                        Button(
                            onClick = { saveAlertRequested = false },
                            colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = TextWhite)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    viewModel.clearFilters()
                    onClose()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceVariant)
            ) {
                Text("Reset Filters", color = TextWhite)
            }

            Button(
                onClick = onClose,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
            ) {
                Text("Apply Vectors", color = SlateDark)
            }
        }
    }
}
