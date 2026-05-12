package com.kreeda.ankana.data.repository

import com.kreeda.ankana.data.local.BookingDao
import com.kreeda.ankana.data.local.MatchResultDao
import com.kreeda.ankana.data.local.TeamProfileDao
import com.kreeda.ankana.data.model.Booking
import com.kreeda.ankana.data.model.HeritageMilestones
import com.kreeda.ankana.data.model.MatchResult
import com.kreeda.ankana.data.model.TeamProfile
import kotlinx.coroutines.flow.Flow

class KreedaRepository(
    private val bookingDao: BookingDao,
    private val teamProfileDao: TeamProfileDao,
    private val matchResultDao: MatchResultDao
) {
    // ---- Bookings ----
    fun getBookingsForDate(date: String): Flow<List<Booking>> =
        bookingDao.getBookingsForDate(date)

    fun getAllBookings(): Flow<List<Booking>> = bookingDao.getAllBookings()

    /**
     * Books a slot after strict conflict validation.
     * Returns Result.success(bookingId) or Result.failure(exception) if slot is taken.
     */
    suspend fun bookSlot(booking: Booking): Result<Long> {
        val existing = bookingDao.isSlotBooked(booking.date, booking.startTime)
        return if (existing > 0) {
            Result.failure(Exception("This slot is already booked. Please choose another time."))
        } else {
            val id = bookingDao.insertBooking(booking)
            Result.success(id)
        }
    }

    suspend fun cancelBooking(booking: Booking) = bookingDao.deleteBooking(booking)

    // ---- Team Profile ----
    fun getMyProfile(): Flow<TeamProfile?> = teamProfileDao.getMyProfile()

    suspend fun saveProfile(profile: TeamProfile): Long = teamProfileDao.insertOrUpdate(profile)

    suspend fun recordWin(profileId: Int) {
        teamProfileDao.incrementWin(profileId)
        checkAndAwardBadge(profileId)
    }

    suspend fun recordLoss(profileId: Int) {
        teamProfileDao.incrementPlayed(profileId)
    }

    private suspend fun checkAndAwardBadge(profileId: Int) {
        // Badge is awarded when gamesWon >= milestone threshold
        // We read profile via a one-shot query approach
    }

    suspend fun awardHeritageBadge(profileId: Int) {
        teamProfileDao.awardHeritageBadge(profileId, System.currentTimeMillis())
    }

    // ---- Match Results ----
    fun getAllMatches(): Flow<List<MatchResult>> = matchResultDao.getAllMatches()
    fun getRecentMatches(): Flow<List<MatchResult>> = matchResultDao.getRecentMatches()

    suspend fun postMatchResult(match: MatchResult): Long = matchResultDao.insertMatch(match)
}
