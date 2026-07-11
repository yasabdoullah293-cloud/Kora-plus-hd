package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MatchRepository(private val matchDao: MatchDao) {
    val allLeagues: Flow<List<LeagueEntity>> = matchDao.getAllLeagues()
    val allTeams: Flow<List<TeamEntity>> = matchDao.getAllTeams()
    val allMatches: Flow<List<MatchEntity>> = matchDao.getAllMatches()
    val favoriteMatches: Flow<List<MatchEntity>> = matchDao.getFavoriteMatches()

    fun getMatchById(matchId: Int): Flow<MatchEntity?> = matchDao.getMatchById(matchId)
    fun getEventsForMatch(matchId: Int): Flow<List<MatchEventEntity>> = matchDao.getEventsForMatch(matchId)

    suspend fun insertMatch(match: MatchEntity) = matchDao.insertMatch(match)
    suspend fun updateMatch(match: MatchEntity) = matchDao.updateMatch(match)
    suspend fun toggleFavorite(matchId: Int, isFav: Boolean) = matchDao.toggleFavorite(matchId, isFav)
    suspend fun insertEvent(event: MatchEventEntity) = matchDao.insertEvent(event)

    suspend fun seedDatabaseIfEmpty() {
        val existingLeagues = allLeagues.first()
        if (existingLeagues.isNotEmpty()) return

        // Seed Leagues
        val leagues = listOf(
            LeagueEntity(1, "الدوري الإنجليزي الممتاز", "إنجلترا", "verified"),
            LeagueEntity(2, "الدوري الإسباني", "إسبانيا", "stars"),
            LeagueEntity(3, "دوري أبطال أوروبا", "أوروبا", "trophy")
        )
        matchDao.insertLeagues(leagues)

        // Seed Teams
        val teams = listOf(
            TeamEntity(101, "ليفربول", "C8102E", "shield"),
            TeamEntity(102, "تشيلسي", "034694", "shield"),
            TeamEntity(103, "ريال مدريد", "7A8B99", "shield"),
            TeamEntity(104, "برشلونة", "004D98", "shield"),
            TeamEntity(105, "مانشستر سيتي", "6CABDD", "shield"),
            TeamEntity(106, "أرسنال", "EF0107", "shield"),
            TeamEntity(107, "بايرن ميونخ", "DC052D", "shield"),
            TeamEntity(108, "باريس سان جيرمان", "002F6C", "shield")
        )
        matchDao.insertTeams(teams)

        // Seed Matches
        val matches = listOf(
            MatchEntity(
                id = 1,
                leagueId = 1,
                leagueName = "الدوري الإنجليزي الممتاز",
                leagueIcon = "verified",
                homeTeamId = 101,
                homeTeamName = "ليفربول",
                homeTeamColor = "C8102E",
                awayTeamId = 102,
                awayTeamName = "تشيلسي",
                awayTeamColor = "034694",
                homeScore = 2,
                awayScore = 1,
                status = "LIVE",
                minute = 74,
                stadium = "ملعب الأنفيلد",
                time = "مباشر 74'",
                isFavorite = false,
                possessionHome = 54,
                possessionAway = 46,
                shotsHome = 12,
                shotsAway = 8,
                cornersHome = 6,
                cornersAway = 4,
                foulsHome = 11,
                foulsAway = 14
            ),
            MatchEntity(
                id = 2,
                leagueId = 1,
                leagueName = "الدوري الإنجليزي الممتاز",
                leagueIcon = "verified",
                homeTeamId = 105,
                homeTeamName = "مانشستر سيتي",
                homeTeamColor = "6CABDD",
                awayTeamId = 106,
                awayTeamName = "أرسنال",
                awayTeamColor = "EF0107",
                homeScore = 0,
                awayScore = 1,
                status = "LIVE",
                minute = 34,
                stadium = "ملعب الاتحاد",
                time = "مباشر 34'",
                isFavorite = false,
                possessionHome = 61,
                possessionAway = 39,
                shotsHome = 5,
                shotsAway = 6,
                cornersHome = 3,
                cornersAway = 2,
                foulsHome = 5,
                foulsAway = 8
            ),
            MatchEntity(
                id = 3,
                leagueId = 2,
                leagueName = "الدوري الإسباني",
                leagueIcon = "stars",
                homeTeamId = 103,
                homeTeamName = "ريال مدريد",
                homeTeamColor = "9E9E9E",
                awayTeamId = 104,
                awayTeamName = "برشلونة",
                awayTeamColor = "004D98",
                homeScore = 0,
                awayScore = 0,
                status = "SCHEDULED",
                minute = 0,
                stadium = "سانتياغو برنابيو",
                time = "تبدأ 22:00",
                isFavorite = false
            ),
            MatchEntity(
                id = 4,
                leagueId = 3,
                leagueName = "دوري أبطال أوروبا",
                leagueIcon = "trophy",
                homeTeamId = 107,
                homeTeamName = "بايرن ميونخ",
                homeTeamColor = "DC052D",
                awayTeamId = 108,
                awayTeamName = "باريس سان جيرمان",
                awayTeamColor = "002F6C",
                homeScore = 0,
                awayScore = 0,
                status = "SCHEDULED",
                minute = 0,
                stadium = "أليانز أرينا",
                time = "تبدأ 21:45",
                isFavorite = false
            ),
            MatchEntity(
                id = 5,
                leagueId = 3,
                leagueName = "دوري أبطال أوروبا",
                leagueIcon = "trophy",
                homeTeamId = 102,
                homeTeamName = "تشيلسي",
                homeTeamColor = "034694",
                awayTeamId = 103,
                awayTeamName = "ريال مدريد",
                awayTeamColor = "9E9E9E",
                homeScore = 1,
                awayScore = 3,
                status = "FINISHED",
                minute = 90,
                stadium = "ستامفورد بريدج",
                time = "نهاية المباراة",
                isFavorite = false,
                possessionHome = 48,
                possessionAway = 52,
                shotsHome = 10,
                shotsAway = 15,
                cornersHome = 5,
                cornersAway = 7,
                foulsHome = 12,
                foulsAway = 10
            )
        )
        matchDao.insertMatches(matches)

        // Seed Match Events
        val events = listOf(
            // Match 1: Liverpool vs Chelsea
            MatchEventEntity(matchId = 1, minute = 12, type = "GOAL", teamId = 101, playerName = "محمد صلاح", description = "هدف رائع بتسديدة يسارية مميزة في الزاوية البعيدة"),
            MatchEventEntity(matchId = 1, minute = 28, type = "YELLOW_CARD", teamId = 102, playerName = "إنزو فيرنانديز", description = "بطاقة صفراء بسبب تدخل قوي في وسط الملعب"),
            MatchEventEntity(matchId = 1, minute = 42, type = "GOAL", teamId = 102, playerName = "نيكولاس جاكسون", description = "هدف التعادل بعد انفراد مميز وتسديدة أرضية زاحفة"),
            MatchEventEntity(matchId = 1, minute = 56, type = "GOAL", teamId = 101, playerName = "لويس دياز", description = "الهدف الثاني لليفربول من متابعة عرضية متقنة"),
            MatchEventEntity(matchId = 1, minute = 65, type = "SUB", teamId = 102, playerName = "مودريك بدلاً من نونييكو", description = "دخول ميخايلو مودريك لزيادة الفاعلية الهجومية للبلوز"),
            
            // Match 2: Man City vs Arsenal
            MatchEventEntity(matchId = 2, minute = 18, type = "GOAL", teamId = 106, playerName = "بوكايو ساكا", description = "هدف التقدم لأرسنال بضربة جزاء ناجحة أودعها الشباك بدقة"),
            MatchEventEntity(matchId = 2, minute = 25, type = "YELLOW_CARD", teamId = 105, playerName = "روبن دياز", description = "بطاقة صفراء إثر عرقلة صريحة لمنع هجمة مرتدة واعدة"),
            
            // Match 5: Chelsea vs Real Madrid (Finished)
            MatchEventEntity(matchId = 5, minute = 21, type = "GOAL", teamId = 103, playerName = "فينيسيوس جونيور", description = "هدف رائع بعد توغل في منطقة الجزاء وتسديدة قوية"),
            MatchEventEntity(matchId = 5, minute = 35, type = "GOAL", teamId = 103, playerName = "جود بيلينجهام", description = "برأسية مذهلة سكنت الشباك بعد تمريرة طولية حريرية"),
            MatchEventEntity(matchId = 5, minute = 49, type = "GOAL", teamId = 102, playerName = "كول بالمر", description = "هدف رائع لتشيلسي بتسديدة ذكية من حافة منطقة العمليات"),
            MatchEventEntity(matchId = 5, minute = 82, type = "GOAL", teamId = 103, playerName = "كيليان مبابي", description = "الهدف الثالث لريال مدريد بمراوغة الحارس ببراعة تامة")
        )
        matchDao.insertEvents(events)
    }
}
