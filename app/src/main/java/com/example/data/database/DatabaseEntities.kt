package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leagues")
data class LeagueEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val country: String,
    val iconName: String // "verified", "stars", etc.
)

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val logoColor: String, // Hex string
    val logoSymbol: String // "shield", "sports_soccer"
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: Int,
    val leagueId: Int,
    val leagueName: String,
    val leagueIcon: String,
    val homeTeamId: Int,
    val homeTeamName: String,
    val homeTeamColor: String, // Hex color for the team jersey/shield
    val awayTeamId: Int,
    val awayTeamName: String,
    val awayTeamColor: String, // Hex color for the team jersey/shield
    val homeScore: Int,
    val awayScore: Int,
    val status: String, // "LIVE", "SCHEDULED", "FINISHED"
    val minute: Int,
    val stadium: String,
    val time: String, // Scheduled kickoff time or elapsed minute
    val isFavorite: Boolean = false,
    val possessionHome: Int = 50,
    val possessionAway: Int = 50,
    val shotsHome: Int = 0,
    val shotsAway: Int = 0,
    val cornersHome: Int = 0,
    val cornersAway: Int = 0,
    val foulsHome: Int = 0,
    val foulsAway: Int = 0,
    val userNotes: String = ""
)

@Entity(tableName = "match_events")
data class MatchEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val matchId: Int,
    val minute: Int,
    val type: String, // "GOAL", "YELLOW_CARD", "RED_CARD", "SUB"
    val teamId: Int,
    val playerName: String,
    val description: String
)
