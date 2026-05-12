package com.kreeda.ankana.data.local

import androidx.room.*
import com.kreeda.ankana.data.model.Booking
import com.kreeda.ankana.data.model.MatchResult
import com.kreeda.ankana.data.model.TeamProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE date = :date ORDER BY startTime ASC")
    fun getBookingsForDate(date: String): Flow<List<Booking>>

    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun getAllBookings(): Flow<List<Booking>>

    @Query("SELECT COUNT(*) FROM bookings WHERE date = :date AND startTime = :startTime")
    suspend fun isSlotBooked(date: String, startTime: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking): Long

    @Delete
    suspend fun deleteBooking(booking: Booking)

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getBookingById(id: Int): Booking?
}

@Dao
interface TeamProfileDao {
    @Query("SELECT * FROM team_profiles LIMIT 1")
    fun getMyProfile(): Flow<TeamProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: TeamProfile): Long

    @Query("UPDATE team_profiles SET gamesWon = gamesWon + 1, gamesPlayed = gamesPlayed + 1 WHERE id = :id")
    suspend fun incrementWin(id: Int)

    @Query("UPDATE team_profiles SET gamesPlayed = gamesPlayed + 1 WHERE id = :id")
    suspend fun incrementPlayed(id: Int)

    @Query("UPDATE team_profiles SET hasHeritageBadge = 1, badgeEarnedAt = :timestamp WHERE id = :id")
    suspend fun awardHeritageBadge(id: Int, timestamp: Long)
}

@Dao
interface MatchResultDao {
    @Query("SELECT * FROM match_history ORDER BY createdAt DESC")
    fun getAllMatches(): Flow<List<MatchResult>>

    @Query("SELECT * FROM match_history ORDER BY createdAt DESC LIMIT 10")
    fun getRecentMatches(): Flow<List<MatchResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchResult): Long
}
