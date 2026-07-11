package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.MatchEntity
import com.example.data.database.MatchEventEntity
import com.example.ui.MatchViewModel
import com.example.ui.theme.LiveRed
import com.example.ui.theme.LiveRedContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Set the default layout direction to Right-to-Left (RTL) for perfect Arabic UI rendering
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        KoraPlusApp(
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KoraPlusApp(
    modifier: Modifier = Modifier,
    viewModel: MatchViewModel = viewModel()
) {
    val goalAlert by viewModel.goalAlert.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Trigger an in-app beautiful sliding banner when a goal alert is received
    LaunchedEffect(goalAlert) {
        goalAlert?.let { alert ->
            snackbarHostState.showSnackbar(
                message = alert,
                duration = SnackbarDuration.Short
            )
            viewModel.clearGoalAlert()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            AppHeader(viewModel = viewModel)

            // Dynamic Content Area based on Selected Screen or Match Details Screen
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (viewModel.selectedMatchId != null) {
                    MatchDetailsScreen(viewModel = viewModel)
                } else {
                    when (viewModel.currentScreen) {
                        "HOME" -> HomeScreen(viewModel = viewModel)
                        "ANALYTICS" -> TechGuideScreen()
                        "FAVORITES" -> FavoritesScreen(viewModel = viewModel)
                        "SETTINGS" -> AddCustomMatchScreen(viewModel = viewModel)
                    }
                }
            }

            // Bottom Navigation Bar
            AppBottomNavigation(viewModel = viewModel)
        }

        // Animated Snack bar Host for goal alerts
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .testTag("goal_alert_toast"),
            snackbar = { data ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = LiveRedContainer,
                        contentColor = LiveRed
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    border = BorderStroke(1.dp, LiveRed.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(LiveRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsSoccer,
                                contentDescription = "Goal",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = data.visuals.message,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun AppHeader(viewModel: MatchViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SleekPrimary, CircleShape)
                    .testTag("app_logo"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = "كرة بلس",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = "كرة بلس",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { /* Search is dynamically linked in HomeScreen */ },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .border(1.dp, SleekBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "بحث",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(
                onClick = { /* Action Alert */ },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .border(1.dp, SleekBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "تنبيهات",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
fun AppBottomNavigation(viewModel: MatchViewModel) {
    val items = listOf(
        NavigationItem("HOME", "الرئيسية", Icons.Default.Stadium),
        NavigationItem("ANALYTICS", "التقنيات", Icons.Default.Book),
        NavigationItem("FAVORITES", "المفضلة", Icons.Default.Favorite),
        NavigationItem("SETTINGS", "إضافة مباراة", Icons.Default.Add)
    )

    NavigationBar(
        modifier = Modifier
            .height(80.dp)
            .border(1.dp, SleekBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { item ->
            val selected = viewModel.currentScreen == item.id && viewModel.selectedMatchId == null
            NavigationBarItem(
                selected = selected,
                onClick = {
                    viewModel.selectedMatchId = null
                    viewModel.currentScreen = item.id
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("nav_tab_${item.id.lowercase()}")
            )
        }
    }
}

data class NavigationItem(val id: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

// --- HOME SCREEN ---
@Composable
fun HomeScreen(viewModel: MatchViewModel) {
    val matches by viewModel.filteredMatches.collectAsStateWithLifecycle()
    val leagues by viewModel.leagues.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Bar
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.searchQuery = it },
            placeholder = { Text("ابحث عن فريق، دوري أو مباراة...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("search_input"),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SleekPrimary,
                unfocusedBorderColor = SleekBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            singleLine = true
        )

        // Filters / Horizontal Tabs (LIVE, YESTERDAY, TOMORROW)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                FilterTab("LIVE", "المباريات المباشرة"),
                FilterTab("YESTERDAY", "المنتهية (أمس)"),
                FilterTab("TOMORROW", "المقبلة (غداً)")
            )

            tabs.forEach { tab ->
                val active = viewModel.activeTab == tab.id
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (active) SleekPrimary.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { viewModel.activeTab = tab.id }
                        .padding(vertical = 10.dp, horizontal = 4.dp)
                        .testTag("filter_tab_${tab.id.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Leagues horizontal chips
        Text(
            text = "تصفية حسب الدوري:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            // Horizontal row inside lazy column for performance
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // "All" chip
                    val allActive = viewModel.selectedLeagueId == null
                    AssistChip(
                        onClick = { viewModel.selectedLeagueId = null },
                        label = { Text("الكل", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (allActive) SleekPrimary else MaterialTheme.colorScheme.surface,
                            labelColor = if (allActive) Color.White else MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, if (allActive) Color.Transparent else SleekBorder)
                    )

                    leagues.forEach { league ->
                        val active = viewModel.selectedLeagueId == league.id
                        AssistChip(
                            onClick = { viewModel.selectedLeagueId = league.id },
                            label = { Text(league.name, fontSize = 11.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (league.iconName == "verified") Icons.Default.Verified else if (league.iconName == "stars") Icons.Default.Stars else Icons.Default.EmojiEvents,
                                    contentDescription = league.name,
                                    modifier = Modifier.size(14.dp),
                                    tint = if (active) Color.White else SleekPrimary
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (active) SleekPrimary else MaterialTheme.colorScheme.surface,
                                labelColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, if (active) Color.Transparent else SleekBorder)
                        )
                    }
                }
            }

            // Grouped Match List by League
            if (matches.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "لا يوجد مباريات تطابق هذا التصنيف حالياً",
                        description = "حاول البحث عن مباريات أخرى أو تصفح الأقسام المجدولة والمنتهية لرؤية المزيد من الحماس الرياضي!"
                    )
                }
            } else {
                val matchesByLeague = matches.groupBy { it.leagueId }
                matchesByLeague.forEach { (leagueId, leagueMatches) ->
                    val league = leagues.find { it.id == leagueId }
                    item {
                        LeagueSectionHeader(
                            name = league?.name ?: "البطولة الكروية",
                            iconName = league?.iconName ?: "verified"
                        )
                    }
                    items(leagueMatches, key = { it.id }) { match ->
                        MatchCard(
                            match = match,
                            onCardClick = { viewModel.selectedMatchId = match.id },
                            onFavToggle = { viewModel.toggleFavorite(match.id, !match.isFavorite) }
                        )
                    }
                }
            }
        }
    }
}

data class FilterTab(val id: String, val label: String)

@Composable
fun LeagueSectionHeader(name: String, iconName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (iconName == "verified") Icons.Default.Verified else if (iconName == "stars") Icons.Default.Stars else Icons.Default.EmojiEvents,
            contentDescription = name,
            tint = SleekPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = name,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SleekPrimary
        )
    }
}

@Composable
fun MatchCard(
    match: MatchEntity,
    onCardClick: () -> Unit,
    onFavToggle: () -> Unit
) {
    // Dynamic glow border for live matches
    val borderModifier = if (match.status == "LIVE") {
        Modifier.border(1.dp, SleekPrimary.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
    } else {
        Modifier.border(1.dp, SleekBorder, RoundedCornerShape(24.dp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .then(borderModifier)
            .clickable { onCardClick() }
            .testTag("match_card_${match.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (match.status == "LIVE") {
                    // Pulsating Live indicator
                    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.2f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "alpha"
                    )

                    Row(
                        modifier = Modifier
                            .background(LiveRedContainer, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(LiveRed.copy(alpha = pulseAlpha), CircleShape)
                        )
                        Text(
                            text = "مباشر ${match.minute}'",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LiveRed
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = match.time,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = match.stadium,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = onFavToggle,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (match.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "تفضيل",
                            tint = if (match.isFavorite) LiveRed else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scoreboard Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Team
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                color = try { Color(android.graphics.Color.parseColor("#" + match.homeTeamColor)) } catch(e: Exception) { SleekPrimary.copy(alpha = 0.1f) },
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = match.homeTeamName,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = match.homeTeamName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Score Display
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (match.status != "SCHEDULED") {
                        Text(
                            text = "${match.homeScore} - ${match.awayScore}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = "VS",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Light,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                    
                    Text(
                        text = when (match.status) {
                            "LIVE" -> "الشوط الثاني"
                            "FINISHED" -> "انتهت"
                            else -> "لم تبدأ"
                        },
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Away Team
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                color = try { Color(android.graphics.Color.parseColor("#" + match.awayTeamColor)) } catch(e: Exception) { SleekPrimary.copy(alpha = 0.1f) },
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = match.awayTeamName,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = match.awayTeamName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Display user predictive notes if present
            if (match.userNotes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "تعليقك",
                            tint = SleekPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "تعليقك: ${match.userNotes}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}


// --- MATCH DETAILS SCREEN ---
@Composable
fun MatchDetailsScreen(viewModel: MatchViewModel) {
    val match by viewModel.selectedMatchDetail.collectAsStateWithLifecycle()
    val events by viewModel.selectedMatchEvents.collectAsStateWithLifecycle()
    var selectedSubTab by remember { mutableStateOf(0) } // 0: الإحصائيات (Stats), 1: الأحداث (Events), 2: التوقعات (Predictions)

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            // Close details header
            IconButton(
                onClick = { viewModel.selectedMatchId = null },
                modifier = Modifier
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .border(1.dp, SleekBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "رجوع"
                )
            }
        }

        match?.let { currentMatch ->
            item {
                // Big scoreboard card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekPrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentMatch.leagueName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Home
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = currentMatch.homeTeamName,
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Text(
                                    text = currentMatch.homeTeamName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }

                            // Score
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (currentMatch.status != "SCHEDULED") {
                                    Text(
                                        text = "${currentMatch.homeScore} - ${currentMatch.awayScore}",
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                } else {
                                    Text(
                                        text = "VS",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = currentMatch.time,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            // Away
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = currentMatch.awayTeamName,
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Text(
                                    text = currentMatch.awayTeamName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "🏟️ الملعب: ${currentMatch.stadium}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            item {
                // Interactive sub-tab selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val subTabs = listOf("الإحصائيات المباشرة", "أحداث المباراة", "توقعاتك / ملاحظاتك")
                    subTabs.forEachIndexed { index, label ->
                        val active = selectedSubTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (active) SleekPrimary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color.Transparent else SleekBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedSubTab = index }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            when (selectedSubTab) {
                0 -> {
                    // TAB: STATS
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            if (currentMatch.status == "SCHEDULED") {
                                EmptyStateCard(
                                    title = "المباراة لم تبدأ بعد",
                                    description = "التحليلات والإحصائيات الحيوية مثل الاستحواذ والتسديدات ستبدأ في التحديث التلقائي فور إطلاق صافرة البداية للمباراة!"
                                )
                            } else {
                                StatProgressBar(label = "الاستحواذ الكروي (%)", valHome = currentMatch.possessionHome, valAway = currentMatch.possessionAway)
                                StatProgressBar(label = "إجمالي التسديدات", valHome = currentMatch.shotsHome, valAway = currentMatch.shotsAway)
                                StatProgressBar(label = "الضربات الركنية", valHome = currentMatch.cornersHome, valAway = currentMatch.cornersAway)
                                StatProgressBar(label = "الأخطاء المحتسبة", valHome = currentMatch.foulsHome, valAway = currentMatch.foulsAway)
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                // Pitch Tactical Display
                                TacticalPitchMockup(currentMatch)
                            }
                        }
                    }
                }
                1 -> {
                    // TAB: EVENTS (TIMELINE)
                    if (events.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "لا يوجد أحداث مسجلة بعد",
                                description = "المباراة قيد الانطلاق، الأحداث المهمة كالأهداف والبطاقات والتغييرات ستظهر هنا مباشرة فور حدوثها!"
                            )
                        }
                    } else {
                        items(events) { event ->
                            MatchEventTimelineItem(event = event, match = currentMatch)
                        }
                    }
                }
                2 -> {
                    // TAB: PREDICTIONS / USER NOTES
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            var notesInput by remember(currentMatch.id) { mutableStateOf(currentMatch.userNotes) }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, SleekBorder)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "توقع النتيجة أو سجل ملاحظاتك الفنية:",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = notesInput,
                                        onValueChange = { notesInput = it },
                                        placeholder = { Text("مثال: أتوقع فوز ليفربول بنتيجة 3-1 وأداء هجومي رائع من صلاح..", fontSize = 12.sp) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(100.dp)
                                            .testTag("match_notes_field"),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            viewModel.saveMatchNotes(currentMatch.id, notesInput)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("save_notes_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = "حفظ")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("حفظ الملاحظة في قاعدة البيانات (Room)")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun StatProgressBar(label: String, valHome: Int, valAway: Int) {
    val total = if (valHome + valAway == 0) 1 else valHome + valAway
    val pctHome = valHome.toFloat() / total.toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "$valHome", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(text = "$valAway", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(pctHome.coerceAtLeast(0.01f))
                    .background(SleekPrimary)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight((1f - pctHome).coerceAtLeast(0.01f))
                    .background(Color(0xFFE2B93C)) // Gold accent color for Away
            )
        }
    }
}

@Composable
fun TacticalPitchMockup(match: MatchEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)) // Field green
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Draw field lines using standard Compose Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                // Draw outer border
                drawRect(
                    color = Color.White.copy(alpha = 0.4f),
                    size = size,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Halfway line
                drawLine(
                    color = Color.White.copy(alpha = 0.4f),
                    start = Offset(width / 2, 0f),
                    end = Offset(width / 2, height),
                    strokeWidth = 2.dp.toPx()
                )

                // Center Circle
                drawCircle(
                    color = Color.White.copy(alpha = 0.4f),
                    radius = 35.dp.toPx(),
                    center = Offset(width / 2, height / 2),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Center spot
                drawCircle(
                    color = Color.White.copy(alpha = 0.6f),
                    radius = 4.dp.toPx(),
                    center = Offset(width / 2, height / 2)
                )

                // Left Goal Box
                drawRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(0f, height * 0.25f),
                    size = androidx.compose.ui.geometry.Size(width * 0.15f, height * 0.5f),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Right Goal Box
                drawRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(width * 0.85f, height * 0.25f),
                    size = androidx.compose.ui.geometry.Size(width * 0.15f, height * 0.5f),
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // Overlay player circles
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Home tacticians
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(28.dp).background(Color(0xFFC8102E), CircleShape), contentAlignment = Alignment.Center) {
                        Text("صلاح", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.size(28.dp).background(Color(0xFFC8102E), CircleShape), contentAlignment = Alignment.Center) {
                        Text("دياز", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Ball in the center
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Color.White, CircleShape)
                        .border(1.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SportsSoccer, contentDescription = "كرة", modifier = Modifier.size(12.dp))
                }

                // Away tacticians
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(28.dp).background(Color(0xFF034694), CircleShape), contentAlignment = Alignment.Center) {
                        Text("بالمر", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.size(28.dp).background(Color(0xFF034694), CircleShape), contentAlignment = Alignment.Center) {
                        Text("جاكسون", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                text = "التوزيع التكتيكي للمباراة",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun MatchEventTimelineItem(event: MatchEventEntity, match: MatchEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Event minute
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${event.minute}'",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = SleekPrimary
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(40.dp)
                    .background(SleekBorder)
            )
        }

        // Event icon based on type
        val iconColor = when (event.type) {
            "GOAL" -> LiveRed
            "YELLOW_CARD" -> Color(0xFFE2B93C)
            "RED_CARD" -> LiveRed
            else -> SleekPrimary
        }

        val icon = when (event.type) {
            "GOAL" -> Icons.Default.SportsSoccer
            "YELLOW_CARD" -> Icons.Default.CreditCard
            "RED_CARD" -> Icons.Default.CreditCard
            else -> Icons.Default.SwapHoriz
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconColor.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = event.type,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }

        // Details Card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SleekBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = event.playerName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = event.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}


// --- FAVORITES SCREEN ---
@Composable
fun FavoritesScreen(viewModel: MatchViewModel) {
    val favoriteMatches by viewModel.favoriteMatches.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "المباريات المفضلة لديك",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )

        if (favoriteMatches.isEmpty()) {
            EmptyStateCard(
                title = "لا يوجد مباريات مفضلة حالياً",
                description = "يمكنك النقر على أيقونة القلب ❤️ في أي من مباريات الصفحة الرئيسية لحفظها هنا ومتابعتها بدقة!"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(favoriteMatches, key = { it.id }) { match ->
                    MatchCard(
                        match = match,
                        onCardClick = { viewModel.selectedMatchId = match.id },
                        onFavToggle = { viewModel.toggleFavorite(match.id, !match.isFavorite) }
                    )
                }
            }
        }
    }
}


// --- ADD CUSTOM MATCH SCREEN (SETTINGS) ---
@Composable
fun AddCustomMatchScreen(viewModel: MatchViewModel) {
    var homeName by remember { mutableStateOf("") }
    var awayName by remember { mutableStateOf("") }
    var stadiumName by remember { mutableStateOf("") }
    var kickoffTime by remember { mutableStateOf("20:00") }
    var leagueName by remember { mutableStateOf("الدوري الإنجليزي الممتاز") }
    var selectedStatus by remember { mutableStateOf("SCHEDULED") } // "SCHEDULED", "LIVE"

    val leaguesList = listOf("الدوري الإنجليزي الممتاز", "الدوري الإسباني", "دوري أبطال أوروبا")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "إضافة مباراة مخصصة لقاعدة بيانات Room",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "أدخل تفاصيل اللقاء وسيتم حفظ المباراة فوراً وبشكل دائم ومحاكاتها بشكل حي في التطبيق!",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SleekBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Home Team Name
                    OutlinedTextField(
                        value = homeName,
                        onValueChange = { homeName = it },
                        label = { Text("اسم الفريق المستضيف") },
                        modifier = Modifier.fillMaxWidth().testTag("add_match_home"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Away Team Name
                    OutlinedTextField(
                        value = awayName,
                        onValueChange = { awayName = it },
                        label = { Text("اسم الفريق الضيف") },
                        modifier = Modifier.fillMaxWidth().testTag("add_match_away"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Stadium
                    OutlinedTextField(
                        value = stadiumName,
                        onValueChange = { stadiumName = it },
                        label = { Text("الملعب الشهير") },
                        modifier = Modifier.fillMaxWidth().testTag("add_match_stadium"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Kickoff Time
                    OutlinedTextField(
                        value = kickoffTime,
                        onValueChange = { kickoffTime = it },
                        label = { Text("ساعة الانطلاق (مثال: 20:00)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // League Name Selector
                    Text(
                        text = "اختر البطولة الرياضية:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        leaguesList.forEach { league ->
                            val active = leagueName == league
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (active) SleekPrimary else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { leagueName = league }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = league.replace("الدوري ", ""),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Status Selector (Scheduled or Live)
                    Text(
                        text = "حالة اللقاء المبدئية:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val statuses = listOf(
                            Pair("SCHEDULED", "مجدولة لم تبدأ"),
                            Pair("LIVE", "مباشرة الآن")
                        )
                        statuses.forEach { (statusKey, statusLabel) ->
                            val active = selectedStatus == statusKey
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (active) SleekPrimary else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedStatus = statusKey }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = statusLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Submit Button
                    Button(
                        onClick = {
                            if (homeName.isNotEmpty() && awayName.isNotEmpty() && stadiumName.isNotEmpty()) {
                                viewModel.createCustomMatch(
                                    homeName = homeName,
                                    awayName = awayName,
                                    leagueName = leagueName,
                                    stadium = stadiumName,
                                    time = kickoffTime,
                                    status = selectedStatus
                                )
                                homeName = ""
                                awayName = ""
                                stadiumName = ""
                                viewModel.currentScreen = "HOME" // Redirect to home
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_match_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = "حفظ")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إضافة المباراة الآن وحفظها")
                    }
                }
            }
        }

        item {
            // Option to reset database
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("منطقة التطوير والاختبار:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    Text("اضغط على الزر أدناه لمسح كافة الإضافات وتصفير قاعدة بيانات Room وإعادتها لقيم التأسيس الأولية.", fontSize = 11.sp)
                    Button(
                        onClick = { viewModel.resetDatabase() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("إعادة تصفير قاعدة البيانات بالكامل")
                    }
                }
            }
        }
    }
}


// --- TECH DOSSIER / TECHNICAL GUIDE SCREEN ---
@Composable
fun TechGuideScreen() {
    var selectedSection by remember { mutableStateOf(0) } // 0: التقنيات, 1: قاعدة البيانات, 2: واجهات, 3: APIs & خطة

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "الملف التقني الهندسي للمشروع",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "دراسة شاملة تجيب على كافة الاستفسارات وتوضح أعمق الخيارات المعمارية في التطبيق.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Subtabs for technical guide
        ScrollableTabRow(
            selectedTabIndex = selectedSection,
            edgePadding = 0.dp,
            divider = {},
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            val technicalTabs = listOf("1. إطار العمل", "2. قاعدة البيانات", "3. شاشات UI", "4. مصادر APIs والخطة")
            technicalTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSection == index,
                    onClick = { selectedSection = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedSection) {
                0 -> {
                    // SECTION 1: FRAMEWORK COMPARISON
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SleekBorder),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "تحديد التقنيات: لماذا Kotlin + Jetpack Compose؟",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SleekPrimary
                                )
                                Text(
                                    text = "بناءً على طبيعة التطبيقات التي تتطلب تحديثات لحظية مكثفة (Real-time Live Scores)، نوصي ونطبق إطار العمل Native Android (Kotlin + Jetpack Compose) كخيار ممتاز بدلاً من الأطر الهجينة مثل Flutter أو React Native للأسباب الهندسية التالية:",
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )

                                Divider()

                                TechHighlightItem(
                                    title = "1. الأداء العالي والوصول للعتاد (Peak Performance)",
                                    desc = "التحديثات اللحظية وسرعة تحديث الشاشات (60 FPS) تتم بدون طبقة وسيطة (Bridge) مقارنة بـ React Native، مما يلغي التقطيع عند تدفق البيانات الحية."
                                )
                                TechHighlightItem(
                                    title = "2. الاستهلاك الأمثل للبطارية والذاكرة",
                                    desc = "يعتمد Jetpack Compose على نظام إعادة رسم ذكي (Smart Recomposition) يعيد فقط رسم الأجزاء التي طرأ عليها تعديل (مثل نتيجة المباراة الحالية) دون إعادة استهلاك موارد الهاتف."
                                )
                                TechHighlightItem(
                                    title = "3. الاستقرار والتكامل الرسمي",
                                    desc = "أدوات التطوير مدعومة مباشرة ومستقبلاً من Google مع توافق كامل بنسبة 100% مع واجهات النظام والخدمات الخلفية دون القلق من توافق الحزم الخارجية."
                                )

                                Divider()

                                Text(
                                    text = "مقارنة سريعة للأطر البرمجية:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                TableRow("الميزة", "Native Compose (تطبيقنا)", "Flutter", "React Native")
                                TableRow("سرعة الرسم", "قصوى (مباشرة)", "عالية جداً (Skia)", "متوسطة (Bridge)")
                                TableRow("إدارة الذاكرة", "ممتازة (مدمجة)", "جيدة", "متوسطة")
                                TableRow("تأثير كود الجافا", "معدوم (بناء نيتيف)", "معدوم", "موجود (مفسر)")
                            }
                        }
                    }
                }
                1 -> {
                    // SECTION 2: DATABASE SCHEMA
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SleekBorder),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "هيكلية قاعدة البيانات (Room Data Schema Diagram)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SleekPrimary
                                )
                                Text(
                                    text = "تم بناء قاعدة بيانات SQLite محلية قوية ومحكمة باستخدام مكتبة Room وقنوات التدفق التفاعلي (Flow) لتخزين البيانات وعرضها محلياً بكفاءة تامة. إليك تصميم الجداول الأربعة المطبقة في كود التطبيق:",
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )

                                Divider()

                                TableSchemaWidget(
                                    tableName = "1. جدول البطولات (leagues)",
                                    columns = listOf(
                                        "id (PRIMARY KEY - INT) -> معرف البطولة",
                                        "name (TEXT) -> اسم البطولة (الدوري الإنجليزي الممتاز)",
                                        "country (TEXT) -> بلد البطولة",
                                        "iconName (TEXT) -> رمز الأيقونة في الواجهة"
                                    )
                                )

                                TableSchemaWidget(
                                    tableName = "2. جدول الفرق (teams)",
                                    columns = listOf(
                                        "id (PRIMARY KEY - INT) -> معرف الفريق الفريد",
                                        "name (TEXT) -> اسم الفريق الرسمي",
                                        "logoColor (TEXT) -> اللون التعريفي بالهيدر",
                                        "logoSymbol (TEXT) -> الأيقونة المميزة للشعار"
                                    )
                                )

                                TableSchemaWidget(
                                    tableName = "3. جدول المباريات (matches)",
                                    columns = listOf(
                                        "id (PRIMARY KEY - INT) -> رقم المباراة",
                                        "leagueId (INT) -> معرف الدوري المرتبط",
                                        "homeTeamName / awayTeamName (TEXT) -> أسماء الفرق",
                                        "homeScore / awayScore (INT) -> الأهداف المسجلة",
                                        "status (TEXT) -> حالة اللقاء (LIVE, SCHEDULED, FINISHED)",
                                        "minute (INT) -> الدقيقة الحالية من المباراة",
                                        "isFavorite (BOOLEAN) -> هل أضيفت للمفضلة من المستخدم؟",
                                        "userNotes (TEXT) -> الملاحظات والتوقعات الفنية المحفوظة"
                                    )
                                )

                                TableSchemaWidget(
                                    tableName = "4. جدول الأحداث (match_events)",
                                    columns = listOf(
                                        "id (PRIMARY KEY AUTO - INT) -> رقم الحدث التلقائي",
                                        "matchId (INT) -> معرف المباراة المرتبطة بها",
                                        "minute (INT) -> دقيقة حدوث اللعبة",
                                        "type (TEXT) -> نوع الحدث (GOAL, YELLOW_CARD, SUB)",
                                        "playerName (TEXT) -> اسم اللاعب صانع الحدث",
                                        "description (TEXT) -> التفاصيل النصية للحدث الكروي"
                                    )
                                )
                            }
                        }
                    }
                }
                2 -> {
                    // SECTION 3: UI/UX SCREENS
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SleekBorder),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "تصميم واجهات المستخدم الثلاث الرئيسية (UI/UX)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SleekPrimary
                                )
                                Text(
                                    text = "تتبنى الواجهات مفهوم Material Design 3 بتنسيقات مريحة وممتعة للمستخدم وعناصر بصرية حية ترسم تجربة مستخدم لا تضاهى:",
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )

                                Divider()

                                TechHighlightItem(
                                    title = "⚽ 1. شاشة النتائج الحية (Live Scores Screen)",
                                    desc = "العناصر الأساسية: تصفية أفقية للمباريات (مباشر، أمس، غداً)، أيقونات البطولات الرسمية، وبطاقة المباراة الذكية التي تحتوي على نبض أحمر متحرك للمباريات المباشرة يرمز للبث الحي، وشريط البحث السريع والقلب المفضلة التفاعلي."
                                )
                                TechHighlightItem(
                                    title = "📊 2. شاشة تفاصيل المباراة (Match Details)",
                                    desc = "العناصر الأساسية: هيدر لوحة النتائج الضخم، تبويبات الأحداث والإحصائيات، مؤشرات تفاعلية ملونة لعرض نسب الاستحواذ والتسديدات بدقة متناهية، ومجسم الملعب التكتيكي المبتكر مع تمثيل لمواقع اللاعبين، بالإضافة لصندوق التعليقات وحفظ التوقعات بقاعدة البيانات."
                                )
                                TechHighlightItem(
                                    title = "⚙️ 3. شاشة الإضافة والإعدادات (Match Configurator)",
                                    desc = "العناصر الأساسية: استمارة إضافة مباريات فورية، تخصيص الملاعب وساعات البداية، مع توفير خيار المطور لتهيئة ومسح قاعدة البيانات Room واختبار تدفق البيانات من الصفر لمتابعة سهولة الاختبار والتطوير."
                                )
                            }
                        }
                    }
                }
                3 -> {
                    // SECTION 4: APIs & ROADMAP
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SleekBorder),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "مصادر البيانات (APIs) وخريطة الطريق للمشروع",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SleekPrimary
                                )
                                Divider()

                                Text(
                                    text = "مصادر البيانات العالمية الموثوقة:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                TechHighlightItem(
                                    title = "API-Football (الأفضل عالمياً)",
                                    desc = "يغطي أكثر من 900 دوري حول العالم مع تحديثات لحظية فائقة السرعة للمباريات والأحداث والتشكيلات، مع حزمة تسعير ممتازة وسهولة فائقة في التكامل التقني."
                                )
                                TechHighlightItem(
                                    title = "Sportmonks",
                                    desc = "مزود عالي الاحترافية يوفر تغطية جغرافية ممتازة وإحصائيات متقدمة للغاية للاعبين والفرق (الاستحواذ، التوقعات التاريخية) مع دعم لغات متعددة."
                                )

                                Divider()

                                Text(
                                    text = "خريطة طريق مختصرة للتنفيذ (Roadmap):",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                TimelineStep(step = "المرحلة الأولى: التصميم والـ UI/UX Mockups", period = "الأسبوع 1 - 2", desc = "بناء واجهات التطبيق في Figma، وتحديد المخطط اللوني الأرجواني ومظهر الرسوم التفاعلية وحالة النبض للمباريات المباشرة.")
                                TimelineStep(step = "المرحلة الثانية: بناء قاعدة البيانات ومعمارية التطبيق", period = "الأسبوع 3 - 5", desc = "إعداد قاعدة البيانات Room، وبناء المخزن (Repository Pattern)، وتجهيز الـ ViewModels وتأمين تدفق البيانات Flow.")
                                TimelineStep(step = "المرحلة الثالثة: التكامل مع الـ Live Score API", period = "الأسبوع 6 - 8", desc = "ربط التطبيق مع سيرفرات API-Football عبر Retrofit وضمان التحديثات اللحظية الآمنة مع حماية مفاتيح API في بيئة Android.")
                                TimelineStep(step = "المرحلة الرابعة: اختبار النظام وإطلاق النسخة التجريبية", period = "الأسبوع 9 - 10", desc = "إجراء اختبارات الأداء واستقرار الذاكرة، ثم النشر على متجر Google Play للاختبار المفتوح والوصول للإطلاق الشامل!")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TechHighlightItem(title: String, desc: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekPrimary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), lineHeight = 16.sp)
    }
}

@Composable
fun TableRow(col1: String, col2: String, col3: String, col4: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SleekBorder)
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = col1, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(text = col2, fontSize = 9.sp, color = SleekPrimary, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Text(text = col3, fontSize = 9.sp, modifier = Modifier.weight(1.5f), textAlign = TextAlign.Center)
        Text(text = col4, fontSize = 9.sp, modifier = Modifier.weight(1.5f), textAlign = TextAlign.Center)
    }
}

@Composable
fun TableSchemaWidget(tableName: String, columns: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(text = tableName, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SleekPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        columns.forEach { col ->
            Text(text = "🔹 $col", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(vertical = 1.dp))
        }
    }
}

@Composable
fun TimelineStep(step: String, period: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(12.dp).background(SleekPrimary, CircleShape))
            Box(modifier = Modifier.width(2.dp).height(45.dp).background(SleekBorder))
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = step, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = period, fontSize = 10.sp, color = SleekPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = desc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f), lineHeight = 14.sp)
        }
    }
}


// --- GENERIC EMPTY STATE COMPONENT ---
@Composable
fun EmptyStateCard(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SleekBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(SleekPrimary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "تنبيه",
                    tint = SleekPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}
