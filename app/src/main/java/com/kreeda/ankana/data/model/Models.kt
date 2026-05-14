package com.kreeda.ankana.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SlotStatus { AVAILABLE, BOOKED, IN_GAME, CLOSED, PRIVATE }
enum class SportType { CRICKET, KABADDI, FOOTBALL, VOLLEYBALL, OTHER }
enum class Language { ENGLISH, KANNADA }

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,           // "yyyy-MM-dd"
    val startTime: String,      // "HH:mm"
    val endTime: String,        // "HH:mm"
    val teamName: String,
    val sport: String = "Cricket",
    val status: String = SlotStatus.BOOKED.name,
    val groundName: String = "Village Arena 01",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "team_profiles")
data class TeamProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teamName: String,
    val captainName: String,
    val villageName: String,
    val sport: String,
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val arenaRank: Int = 0,
    val hasHeritageBadge: Boolean = false,
    val badgeEarnedAt: Long? = null,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "match_history")
data class MatchResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val team1Name: String,
    val team2Name: String,
    val team1Score: String,
    val team2Score: String,
    val sport: String,
    val matchType: String = "Friendly",
    val winnerTeam: String,
    val datePlayed: String,
    val groundName: String = "Village Arena 01",
    val createdAt: Long = System.currentTimeMillis()
)

// Firebase Firestore model (not Room entity)
data class Challenge(
    val id: String = "",
    val teamName: String = "",
    val villageName: String = "",
    val sport: String = SportType.CRICKET.name,
    val message: String = "",
    val scheduledDate: String = "",
    val scheduledTime: String = "",
    val groundName: String = "",
    val playerCount: String = "",
    val status: String = "OPEN",   // OPEN, ACCEPTED, CLOSED
    val isHighStakes: Boolean = false,
    val postedAt: Long = System.currentTimeMillis(),
    val replies: List<ChallengeReply> = emptyList()
)

data class ChallengeReply(
    val id: String = "",
    val teamName: String = "",
    val message: String = "",
    val postedAt: Long = System.currentTimeMillis()
)

// Heritage Badge milestones
data class HeritageBadge(
    val title: String,
    val description: String,
    val earnedAt: Long
)

object HeritageMilestones {
    const val WINS_FOR_BADGE = 5
    const val MATCHES_FOR_BADGE = 10
}

object Translator {
    private val translations = mapOf(
        // Sports
        "CRICKET" to "ಕ್ರಿಕೆಟ್",
        "KABADDI" to "ಕಬಡ್ಡಿ",
        "FOOTBALL" to "ಫುಟ್ಬಾಲ್",
        "VOLLEYBALL" to "ವಾಲಿಬಾಲ್",
        "OTHER" to "ಇತರೆ",
        "FRIENDLY" to "ಸ್ನೇಹಪರ",
        "PRO LEAGUE" to "ಪ್ರೊ ಲೀಗ್",
        "TOURNAMENT" to "ಟೂರ್ನಮೆಂಟ್",

        // Team Names
        "TEAM RAVENS" to "ಟೀಮ್ ರಾವೆನ್ಸ್",
        "TEAM WARRIORS" to "ಟೀಮ್ ವಾರಿಯರ್ಸ್",
        "NORTH VILLAGE" to "ಉತ್ತರ ಗ್ರಾಮ",
        "SOUTH CREEK" to "ದಕ್ಷಿಣ ಕ್ರೀಕ್",
        "STORM RIDERS" to "ಸ್ಟಾರ್ಮ್ ರೈಡರ್ಸ್",
        "VILLAGE KINGS" to "ಗ್ರಾಮ ರಾಜರು",
        "MY TEAM" to "ನನ್ನ ತಂಡ",

        // Messages
        "LOOKING FOR KABADDI OPPONENTS THIS FRIDAY AT 5 PM." to "ಈ ಶುಕ್ರವಾರ ಸಂಜೆ 5 ಗಂಟೆಗೆ ಕಬಡ್ಡಿ ಎದುರಾಳಿಗಳನ್ನು ಹುಡುಕುತ್ತಿದ್ದೇವೆ.",
        "READY FOR A FRIENDLY CRICKET MATCH TOMORROW MORNING." to "ನಾಳೆ ಬೆಳಿಗ್ಗೆ ಸ್ನೇಹಪರ ಕ್ರಿಕೆಟ್ ಪಂದ್ಯಕ್ಕೆ ಸಿದ್ಧರಿದ್ದೇವೆ.",
        "HIGH STAKES" to "ಹೆಚ್ಚಿನ ಪಣ",
        "LIVE" to "ಲೈವ್",
        "MATCHED" to "ಜೋಡಿ",
        "CLOSED" to "ಮುಚ್ಚಿದೆ",
        "RUNS" to "ರನ್‌ಗಳು",
        "OV" to "ಓವರ್",
        "BOOK" to "ಬುಕ್ ಮಾಡಿ",
        "VILLAGE ARENA MAIN" to "ಗ್ರಾಮದ ಪ್ರಧಾನ ಅರೇನಾ",
        "PREMIUM TURF • ICC STANDARD" to "ಪ್ರೀಮಿಯಂ ಟರ್ಫ್ • ಐಸಿಸಿ ಗುಣಮಟ್ಟ",
        "VIEW SPECS" to "ವಿವರಗಳನ್ನು ನೋಡಿ",
        "CENTRAL VILLAGE ARENA" to "ಕೇಂದ್ರ ಗ್ರಾಮ ಅರೇನಾ",
        "PREMIUM PITCH" to "ಪ್ರೀಮಿಯಂ ಪಿಚ್"
    )

    fun t(text: String, isKannada: Boolean): String {
        if (!isKannada) return text
        val upper = text.uppercase()
        return translations[upper] ?: translations.entries.find { upper.contains(it.key) }?.value ?: text
    }
}
