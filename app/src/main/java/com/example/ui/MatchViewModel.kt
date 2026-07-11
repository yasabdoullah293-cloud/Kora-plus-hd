package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.MatchEntity
import com.example.data.database.MatchEventEntity
import com.example.data.repository.MatchRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class MatchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MatchRepository

    // Search and Filter states
    var searchQuery by mutableStateOf("")
    var selectedLeagueId by mutableStateOf<Int?>(null)
    var activeTab by mutableStateOf("LIVE") // "LIVE", "YESTERDAY" (FINISHED), "TOMORROW" (SCHEDULED), "LEAGUES"

    // Custom navigation states
    var currentScreen by mutableStateOf("HOME") // "HOME", "ANALYTICS", "FAVORITES", "SETTINGS", "TECH_GUIDE"
    var selectedMatchId by mutableStateOf<Int?>(null)

    // Alert system for live goals!
    private val _goalAlert = MutableStateFlow<String?>(null)
    val goalAlert = _goalAlert.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MatchRepository(database.matchDao())

        viewModelScope.launch {
            // Seed database if empty
            repository.seedDatabaseIfEmpty()
            // Start real-time simulation
            startSimulationLoop()
        }
    }

    // Expose flows from Repository
    val leagues = repository.allLeagues.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allMatches = repository.allMatches.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Filtered matches for Home Screen based on Active Tab, Search, and League Filter
    val filteredMatches: StateFlow<List<MatchEntity>> = combine(
        repository.allMatches,
        snapshotFlow { searchQuery },
        snapshotFlow { selectedLeagueId },
        snapshotFlow { activeTab }
    ) { matches, query, leagueId, tab ->
        matches.filter { match ->
            // Filter by Search Query
            val matchesQuery = query.isEmpty() || 
                match.homeTeamName.contains(query, ignoreCase = true) || 
                match.awayTeamName.contains(query, ignoreCase = true) ||
                match.leagueName.contains(query, ignoreCase = true)

            // Filter by League
            val matchesLeague = leagueId == null || match.leagueId == leagueId

            // Filter by Tab/Status
            val matchesTab = when (tab) {
                "LIVE" -> match.status == "LIVE"
                "YESTERDAY" -> match.status == "FINISHED"
                "TOMORROW" -> match.status == "SCHEDULED"
                else -> true
            }

            matchesQuery && matchesLeague && matchesTab
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteMatches = repository.favoriteMatches.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Fetch details dynamically for selected match
    val selectedMatchDetail: StateFlow<MatchEntity?> = snapshotFlow { selectedMatchId }
        .flatMapLatest { id ->
            if (id != null) repository.getMatchById(id) else flowOf(null)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val selectedMatchEvents: StateFlow<List<MatchEventEntity>> = snapshotFlow { selectedMatchId }
        .flatMapLatest { id ->
            if (id != null) repository.getEventsForMatch(id) else flowOf(emptyList())
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // User Operations
    fun toggleFavorite(matchId: Int, isFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(matchId, isFav)
        }
    }

    fun saveMatchNotes(matchId: Int, notes: String) {
        viewModelScope.launch {
            val match = allMatches.value.find { it.id == matchId }
            if (match != null) {
                repository.updateMatch(match.copy(userNotes = notes))
            }
        }
    }

    fun clearGoalAlert() {
        _goalAlert.value = null
    }

    // Custom match creator - allows users to enter custom matches
    fun createCustomMatch(
        homeName: String,
        awayName: String,
        leagueName: String,
        stadium: String,
        time: String,
        status: String
    ) {
        viewModelScope.launch {
            val id = (allMatches.value.maxOfOrNull { it.id } ?: 0) + 1
            val leagueId = when (leagueName) {
                "الدوري الإنجليزي الممتاز" -> 1
                "الدوري الإسباني" -> 2
                else -> 3
            }
            
            val newMatch = MatchEntity(
                id = id,
                leagueId = leagueId,
                leagueName = leagueName,
                leagueIcon = if (leagueId == 1) "verified" else if (leagueId == 2) "stars" else "trophy",
                homeTeamId = id * 10,
                homeTeamName = homeName,
                homeTeamColor = getRandomHexColor(),
                awayTeamId = id * 10 + 1,
                awayTeamName = awayName,
                awayTeamColor = getRandomHexColor(),
                homeScore = 0,
                awayScore = 0,
                status = status,
                minute = if (status == "LIVE") 1 else 0,
                stadium = stadium,
                time = if (status == "LIVE") "مباشر 1'" else "تبدأ $time"
            )
            repository.insertMatch(newMatch)
            
            // If live, add kickoff event
            if (status == "LIVE") {
                repository.insertEvent(
                    MatchEventEntity(
                        matchId = id,
                        minute = 1,
                        type = "SUB",
                        teamId = 0,
                        playerName = "صافرة الحكم",
                        description = "انطلاق صافرة البداية للمباراة الحماسية في $stadium!"
                    )
                )
            }
        }
    }

    // Reset database to initial seed
    fun resetDatabase() {
        viewModelScope.launch {
            val database = AppDatabase.getDatabase(getApplication())
            database.clearAllTables()
            repository.seedDatabaseIfEmpty()
        }
    }

    // Helper functions
    private fun getRandomHexColor(): String {
        val colors = listOf("FF5722", "4CAF50", "3F51B5", "E91E63", "00BCD4", "9C27B0", "FFEB3B", "795548")
        return colors[Random.nextInt(colors.size)]
    }

    // Background live simulation loop
    private suspend fun startSimulationLoop() {
        while (true) {
            delay(5000) // Simulates 1 real minute of match-time every 5 seconds

            val currentMatches = allMatches.value
            val liveMatches = currentMatches.filter { it.status == "LIVE" }

            for (match in liveMatches) {
                val nextMinute = match.minute + 1
                
                if (nextMinute > 90) {
                    // Match Finished!
                    val updated = match.copy(
                        status = "FINISHED",
                        minute = 90,
                        time = "نهاية المباراة"
                    )
                    repository.updateMatch(updated)
                    
                    // Add Final Whistle Event
                    repository.insertEvent(
                        MatchEventEntity(
                            matchId = match.id,
                            minute = 90,
                            type = "SUB",
                            teamId = 0,
                            playerName = "صافرة النهاية",
                            description = "نهاية المباراة المثيرة في ${match.stadium}! النتيجة النهائية ${updated.homeScore} - ${updated.awayScore}"
                        )
                    )
                } else {
                    // Tweak statistics slightly
                    val possessionShift = Random.nextInt(-3, 4)
                    val newPossessionHome = (match.possessionHome + possessionShift).coerceIn(30, 70)
                    val newPossessionAway = 100 - newPossessionHome

                    var newShotsHome = match.shotsHome
                    var newShotsAway = match.shotsAway
                    var newCornersHome = match.cornersHome
                    var newCornersAway = match.cornersAway
                    var newFoulsHome = match.foulsHome
                    var newFoulsAway = match.foulsAway

                    // Random events generator
                    val eventRoll = Random.nextInt(100)
                    var goalScored = false
                    var homeGoal = false
                    var scorer = ""
                    var eventDesc = ""
                    var eventType = ""

                    if (eventRoll < 4) {
                        // Goal Scored! (4% chance per match tick)
                        goalScored = true
                        homeGoal = Random.nextBoolean()
                        eventType = "GOAL"
                        
                        val goalPlayersLiverpool = listOf("محمد صلاح", "لويس دياز", "داروين نونيز", "ماك أليستر")
                        val goalPlayersChelsea = listOf("كول بالمر", "نيكولاس جاكسون", "مودريك", "نونيكو")
                        val goalPlayersManCity = listOf("هالاند", "دي بروين", "فودين", "سافينيو")
                        val goalPlayersArsenal = listOf("ساكا", "هافيرتز", "أوديجارد", "مارتينلي")
                        val genericHomePlayers = listOf("المهاجم الهداف", "نجم الفريق", "قائد الفريق")
                        val genericAwayPlayers = listOf("المهاجم الصاعد", "صانع الألعاب", "لاعب الوسط")

                        if (homeGoal) {
                            scorer = when (match.homeTeamName) {
                                "ليفربول" -> goalPlayersLiverpool.random()
                                "مانشستر سيتي" -> goalPlayersManCity.random()
                                else -> genericHomePlayers.random()
                            }
                            newShotsHome++
                            val finalHomeScore = match.homeScore + 1
                            eventDesc = "جوووووول! هدف رائع لصالح ${match.homeTeamName} سجله اللاعب $scorer بتسديدة لا تصد ولا ترد!"
                            
                            // Trigger dynamic alert for live UI!
                            _goalAlert.value = "⚽ هدف! ${match.homeTeamName} $finalHomeScore - ${match.awayScore} ${match.awayTeamName} ($scorer)"
                        } else {
                            scorer = when (match.awayTeamName) {
                                "تشيلسي" -> goalPlayersChelsea.random()
                                "أرسنال" -> goalPlayersArsenal.random()
                                else -> genericAwayPlayers.random()
                            }
                            newShotsAway++
                            val finalAwayScore = match.awayScore + 1
                            eventDesc = "جوووووول! هدف مميز لصالح ${match.awayTeamName} أحرزه اللاعب $scorer بتسديدة بارعة في زاوية صعبة!"
                            
                            // Trigger dynamic alert for live UI!
                            _goalAlert.value = "⚽ هدف! ${match.homeTeamName} ${match.homeScore} - $finalAwayScore ${match.awayTeamName} ($scorer)"
                        }
                    } else if (eventRoll < 12) {
                        // Yellow Card (8% chance)
                        eventType = "YELLOW_CARD"
                        val isHome = Random.nextBoolean()
                        val cardPlayers = listOf("كوناتي", "سوبوسلاي", "جاكسون", "جايدو", "رودري", "ساليبا", "ديكلان رايس")
                        scorer = cardPlayers.random()
                        val teamName = if (isHome) match.homeTeamName else match.awayTeamName
                        eventDesc = "بطاقة صفراء للاعب $scorer من فريق $teamName بعد تدخل متهور لعرقلة الخصم."
                        if (isHome) newFoulsHome++ else newFoulsAway++
                    } else if (eventRoll < 18) {
                        // Corner (6% chance)
                        if (Random.nextBoolean()) newCornersHome++ else newCornersAway++
                    } else if (eventRoll < 25) {
                        // Shot without goal (7% chance)
                        if (Random.nextBoolean()) newShotsHome++ else newShotsAway++
                    } else if (eventRoll < 35) {
                        // Foul without card (10% chance)
                        if (Random.nextBoolean()) newFoulsHome++ else newFoulsAway++
                    }

                    // Save event in Database if generated
                    if (goalScored || eventType.isNotEmpty()) {
                        repository.insertEvent(
                            MatchEventEntity(
                                matchId = match.id,
                                minute = nextMinute,
                                type = eventType.ifEmpty { "SUB" },
                                teamId = if (homeGoal) match.homeTeamId else match.awayTeamId,
                                playerName = scorer.ifEmpty { "لاعب" },
                                description = eventDesc.ifEmpty { "إثارة متواصلة في ملعب اللقاء!" }
                            )
                        )
                    }

                    // Save match changes
                    val updated = match.copy(
                        minute = nextMinute,
                        time = "مباشر ${nextMinute}'",
                        homeScore = if (goalScored && homeGoal) match.homeScore + 1 else match.homeScore,
                        awayScore = if (goalScored && !homeGoal) match.awayScore + 1 else match.awayScore,
                        possessionHome = newPossessionHome,
                        possessionAway = newPossessionAway,
                        shotsHome = newShotsHome,
                        shotsAway = newShotsAway,
                        cornersHome = newCornersHome,
                        cornersAway = newCornersAway,
                        foulsHome = newFoulsHome,
                        foulsAway = newFoulsAway
                    )
                    repository.updateMatch(updated)
                }
            }
        }
    }
}

// Extension to bridge StateFlow combine with SnapshotFlow in Compose
private fun <T> snapshotFlow(block: () -> T) = kotlinx.coroutines.flow.flow {
    var previousValue = block()
    emit(previousValue)
    while (true) {
        val currentValue = block()
        if (currentValue != previousValue) {
            previousValue = currentValue
            emit(currentValue)
        }
        delay(16) // ~60fps checking
    }
}
