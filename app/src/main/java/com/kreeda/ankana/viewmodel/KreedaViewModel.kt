package com.kreeda.ankana.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kreeda.ankana.data.local.KreedaDatabase
import com.kreeda.ankana.data.model.Booking
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.data.model.MatchResult
import com.kreeda.ankana.data.model.TeamProfile
import com.kreeda.ankana.data.preferences.PreferencesManager
import com.kreeda.ankana.data.repository.FirebaseRepository
import com.kreeda.ankana.data.repository.KreedaRepository
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.kreeda.ankana.data.model.Challenge
import com.kreeda.ankana.data.model.ChallengeReply
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import android.app.Activity

data class HomeUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false
)

data class BookingUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val teamName: String = "",
    val sport: String = "Cricket",
    val selectedSlot: String? = null,
    val bookedSlots: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

data class ChallengeUiState(
    val challenges: List<Challenge> = emptyList(),
    val selectedFilter: String = "ALL",
    val isLoading: Boolean = true,
    val showPostDialog: Boolean = false,
    val postSuccess: Boolean = false,
    val errorMessage: String? = null
)

data class ScoreUiState(
    val matches: List<MatchResult> = emptyList(),
    val showPostDialog: Boolean = false,
    val isLoading: Boolean = true
)

data class ProfileUiState(
    val profile: TeamProfile? = null,
    val language: Language = Language.ENGLISH,
    val hasHeritageBadge: Boolean = false,
    val showBadgeAnimation: Boolean = false
)

class KreedaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = KreedaDatabase.getDatabase(application)
    private val repository = KreedaRepository(
        db.bookingDao(), db.teamProfileDao(), db.matchResultDao()
    )
    private val firebaseRepo = FirebaseRepository()
    private val prefsManager = PreferencesManager(application)

    // ---- Language ----
    private val _language = MutableStateFlow(Language.ENGLISH)
    val language: StateFlow<Language> = _language.asStateFlow()

    // ---- Dark Theme ----
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // ---- Auth State ----
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private var verificationId: String? = null

    // ---- Home ----
    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    // ---- Booking ----
    private val _bookingState = MutableStateFlow(BookingUiState())
    val bookingState: StateFlow<BookingUiState> = _bookingState.asStateFlow()

    // ---- Challenges ----
    private val _challengeState = MutableStateFlow(ChallengeUiState())
    val challengeState: StateFlow<ChallengeUiState> = _challengeState.asStateFlow()

    // ---- Scores ----
    private val _scoreState = MutableStateFlow(ScoreUiState())
    val scoreState: StateFlow<ScoreUiState> = _scoreState.asStateFlow()

    // ---- Profile ----
    private val _profileState = MutableStateFlow(ProfileUiState())
    val profileState: StateFlow<ProfileUiState> = _profileState.asStateFlow()

    // ---- My Bookings ----
    private val _myBookings = MutableStateFlow<List<Booking>>(emptyList())
    val myBookings: StateFlow<List<Booking>> = _myBookings.asStateFlow()

    // Time slots definition (6 AM to 9 PM, every 1.5 hours)
    val timeSlots = listOf(
        "06:00", "07:30", "09:00", "10:30",
        "12:00", "13:30", "15:00", "16:30",
        "18:00", "19:30", "21:00"
    )

    init {
        loadPreferences()
        loadHomeData()
        loadBookedSlotsForDate(LocalDate.now())
        loadChallenges()
        loadMatches()
        loadProfile()
        loadMyBookings()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            prefsManager.language.collect { lang ->
                _language.value = lang
                _profileState.update { it.copy(language = lang) }
            }
        }
        viewModelScope.launch {
            prefsManager.isDarkTheme.collect { isDark ->
                _isDarkTheme.value = isDark
            }
        }
        viewModelScope.launch {
            prefsManager.heritageBadgeEarned.collect { earned ->
                _profileState.update { it.copy(hasHeritageBadge = earned) }
            }
        }
        viewModelScope.launch {
            prefsManager.isLoggedIn.collect { loggedIn ->
                _isLoggedIn.value = loggedIn
            }
        }
        viewModelScope.launch {
            prefsManager.isAdmin.collect { admin ->
                _isAdmin.value = admin
            }
        }
        viewModelScope.launch {
            firebaseRepo.getAuthState().collect { user ->
                val loggedIn = user != null
                _isLoggedIn.value = loggedIn
                prefsManager.setLoggedIn(loggedIn)
            }
        }
    }

    private var homeDataJob: kotlinx.coroutines.Job? = null

    private fun loadHomeData() {
        homeDataJob?.cancel()
        homeDataJob = viewModelScope.launch {
            _homeState.update { it.copy(isLoading = true) }
            val dateStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.getBookingsForDate(dateStr).collect { bookings ->
                _homeState.update { it.copy(bookings = bookings, isLoading = false) }
            }
        }
    }

    private fun loadMyBookings() {
        viewModelScope.launch {
            repository.getAllBookings().collect { bookings ->
                _myBookings.value = bookings
            }
        }
    }

    fun selectHomeDate(date: LocalDate) {
        homeDataJob?.cancel()
        homeDataJob = viewModelScope.launch {
            val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            _homeState.update { it.copy(selectedDate = date) }
            repository.getBookingsForDate(dateStr).collect { bookings ->
                _homeState.update { it.copy(bookings = bookings) }
            }
        }
    }

    private var bookingDataJob: kotlinx.coroutines.Job? = null

    // ---- Booking Logic ----
    fun selectBookingDate(date: LocalDate) {
        _bookingState.update { it.copy(selectedDate = date, selectedSlot = null) }
        loadBookedSlotsForDate(date)
    }

    private fun loadBookedSlotsForDate(date: LocalDate) {
        bookingDataJob?.cancel()
        bookingDataJob = viewModelScope.launch {
            val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            repository.getBookingsForDate(dateStr).collect { bookings ->
                val bookedSlots = bookings.map { it.startTime }.toSet()
                _bookingState.update { it.copy(bookedSlots = bookedSlots) }
            }
        }
    }

    fun updateTeamName(name: String) {
        _bookingState.update { it.copy(teamName = name) }
    }

    fun selectSlot(slot: String) {
        _bookingState.update { it.copy(selectedSlot = slot) }
    }

    fun confirmBooking() {
        viewModelScope.launch {
            val state = _bookingState.value
            if (state.teamName.isBlank()) {
                _bookingState.update { it.copy(errorMessage = "Please enter your team name.") }
                return@launch
            }
            if (state.selectedSlot == null) {
                _bookingState.update { it.copy(errorMessage = "Please select a time slot.") }
                return@launch
            }
            _bookingState.update { it.copy(isLoading = true, errorMessage = null) }

            val slotIndex = timeSlots.indexOf(state.selectedSlot)
            val endTime = if (slotIndex + 1 < timeSlots.size) timeSlots[slotIndex + 1] else "22:30"

            val booking = Booking(
                date = state.selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                startTime = state.selectedSlot,
                endTime = endTime,
                teamName = state.teamName,
                sport = state.sport
            )
            val result = repository.bookSlot(booking)
            result.fold(
                onSuccess = {
                    _bookingState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Slot booked successfully! 🎉",
                            selectedSlot = null,
                            teamName = "",
                            bookedSlots = it.bookedSlots + booking.startTime
                        )
                    }
                },
                onFailure = { e ->
                    _bookingState.update {
                        it.copy(isLoading = false, errorMessage = e.message)
                    }
                }
            )
        }
    }

    fun clearBookingMessages() {
        _bookingState.update { it.copy(successMessage = null, errorMessage = null) }
    }

    // ---- Challenges ----
    private fun loadChallenges() {
        viewModelScope.launch {
            _challengeState.update { it.copy(isLoading = true) }
            try {
                firebaseRepo.getChallengesRealtime().collect { challenges ->
                    _challengeState.update { it.copy(challenges = challenges, isLoading = false) }
                }
            } catch (e: Exception) {
                // Firebase not configured yet - show mock data for preview
                _challengeState.update { it.copy(challenges = mockChallenges, isLoading = false) }
            }
        }
    }

    fun filterChallenges(sport: String) {
        _challengeState.update { it.copy(selectedFilter = sport) }
    }

    fun showPostChallengeDialog(show: Boolean) {
        _challengeState.update { it.copy(showPostDialog = show) }
    }

    fun postChallenge(challenge: Challenge) {
        viewModelScope.launch {
            val result = firebaseRepo.postChallenge(challenge)
            result.fold(
                onSuccess = {
                    _challengeState.update { it.copy(showPostDialog = false, postSuccess = true) }
                },
                onFailure = { e ->
                    _challengeState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }

    fun acceptChallenge(challengeId: String, teamName: String) {
        viewModelScope.launch {
            // Optimistic local update so UI reflects the change instantly
            _challengeState.update { state ->
                val updated = state.challenges.map {
                    if (it.id == challengeId) it.copy(status = "ACCEPTED") else it
                }
                state.copy(challenges = updated)
            }
            firebaseRepo.acceptChallenge(challengeId, teamName)
        }
    }

    fun postReply(challengeId: String, reply: ChallengeReply) {
        viewModelScope.launch {
            firebaseRepo.postReply(challengeId, reply)
        }
    }

    // ---- Scores ----
    private fun loadMatches() {
        viewModelScope.launch {
            repository.getRecentMatches().collect { matches ->
                _scoreState.update { it.copy(matches = matches, isLoading = false) }
            }
        }
    }

    fun showPostScoreDialog(show: Boolean) {
        _scoreState.update { it.copy(showPostDialog = show) }
    }

    fun postMatchResult(match: MatchResult) {
        viewModelScope.launch {
            repository.postMatchResult(match)
            _scoreState.update { it.copy(showPostDialog = false) }
        }
    }

    // ---- Profile ----
    private fun loadProfile() {
        viewModelScope.launch {
            repository.getMyProfile().collect { profile ->
                _profileState.update { it.copy(profile = profile) }
                // Check heritage badge milestone
                if (profile != null && profile.gamesWon >= 5 && !profile.hasHeritageBadge) {
                    awardHeritageBadge(profile.id)
                }
            }
        }
    }

    fun saveProfile(profile: TeamProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    private fun awardHeritageBadge(profileId: Int) {
        viewModelScope.launch {
            repository.awardHeritageBadge(profileId)
            prefsManager.setHeritageBadgeEarned(true)
            _profileState.update { it.copy(hasHeritageBadge = true, showBadgeAnimation = true) }
        }
    }

    fun dismissBadgeAnimation() {
        _profileState.update { it.copy(showBadgeAnimation = false) }
    }

    fun setLanguage(lang: Language) {
        viewModelScope.launch {
            prefsManager.setLanguage(lang)
            _language.value = lang
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch {
            prefsManager.setDarkTheme(isDark)
            _isDarkTheme.value = isDark
        }
    }

    fun sendOtp(
        phoneNumber: String,
        activity: Activity,
        onOtpSent: () -> Unit,
        onError: (String) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                viewModelScope.launch {
                    val result = firebaseRepo.signInWithCredential(credential)
                    result.fold(
                        onSuccess = { onOtpSent() },
                        onFailure = { onError(it.message ?: "Verification failed") }
                    )
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                onError(e.message ?: "Verification failed")
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                this@KreedaViewModel.verificationId = verificationId
                onOtpSent()
            }
        }
        firebaseRepo.verifyPhoneNumber("+91$phoneNumber", activity, callbacks)
    }

    fun loginWithPhone(otp: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val vId = verificationId ?: return onError("Session expired. Please request OTP again.")
        val credential = PhoneAuthProvider.getCredential(vId, otp)
        
        viewModelScope.launch {
            val result = firebaseRepo.signInWithCredential(credential)
            result.fold(
                onSuccess = { 
                    _isLoggedIn.value = true
                    prefsManager.setLoggedIn(true)
                    onSuccess() 
                },
                onFailure = { onError(it.message ?: "Invalid OTP") }
            )
        }
    }

    fun loginWithEmail(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = firebaseRepo.signInWithEmail(email, password)
            result.fold(
                onSuccess = { 
                    _isLoggedIn.value = true
                    prefsManager.setLoggedIn(true)
                    onSuccess() 
                },
                onFailure = { onError(it.message ?: "Invalid email or password") }
            )
        }
    }

    fun signUpWithEmail(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = firebaseRepo.signUpWithEmail(email, password)
            result.fold(
                onSuccess = { 
                    _isLoggedIn.value = true
                    prefsManager.setLoggedIn(true)
                    onSuccess() 
                },
                onFailure = { onError(it.message ?: "Sign up failed") }
            )
        }
    }

    fun loginWithGoogle(idToken: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = firebaseRepo.signInWithGoogle(idToken)
            result.fold(
                onSuccess = { 
                    _isLoggedIn.value = true
                    prefsManager.setLoggedIn(true)
                    onSuccess() 
                },
                onFailure = { onError(it.message ?: "Google Sign-In failed") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            firebaseRepo.logout()
            prefsManager.setLoggedIn(false)
            _isLoggedIn.value = false
            prefsManager.setAdmin(false)
            _isAdmin.value = false
        }
    }

    // Mock data for preview/offline
    private val mockChallenges = listOf(
        Challenge(
            id = "1",
            teamName = "Team Warriors",
            villageName = "Dharwad",
            sport = "KABADDI",
            message = "Looking for Kabaddi opponents this Friday at 5 PM. Village Green Sector 4. High stakes, local glory.",
            scheduledDate = "2024-10-25",
            scheduledTime = "17:00",
            groundName = "Village Green Sector 4",
            playerCount = "7 vs 7",
            status = "OPEN",
            postedAt = System.currentTimeMillis() - 3600000
        ),
        Challenge(
            id = "2",
            teamName = "The Boundary Riders",
            villageName = "Hubli",
            sport = "CRICKET",
            message = "Friendly T20 match invitation. We have the balls and kits ready. Sunday, 8:00 AM. Who is up for a challenge?",
            scheduledDate = "2024-10-27",
            scheduledTime = "08:00",
            groundName = "Dusty Arena Main",
            playerCount = "11 Players Required",
            status = "OPEN",
            postedAt = System.currentTimeMillis() - 7200000
        ),
        Challenge(
            id = "3",
            teamName = "Desert Raiders",
            villageName = "Gadag",
            sport = "KABADDI",
            message = "Who can beat us? Offering a Pride Trophy match this Saturday. Bring your A-game or don't come at all.",
            scheduledDate = "2024-10-26",
            scheduledTime = "15:00",
            groundName = "Old Village Fort Ground",
            playerCount = "7 vs 7",
            status = "OPEN",
            isHighStakes = true,
            postedAt = System.currentTimeMillis() - 10800000
        )
    )

    val mockMatches = listOf(
        MatchResult(
            id = 1,
            team1Name = "North Village",
            team2Name = "South Creek",
            team1Score = "42",
            team2Score = "38",
            sport = "KABADDI",
            matchType = "Pro League",
            winnerTeam = "North Village",
            datePlayed = "Oct 24, 2024"
        ),
        MatchResult(
            id = 2,
            team1Name = "Village A",
            team2Name = "Village B",
            team1Score = "22",
            team2Score = "18",
            sport = "VOLLEYBALL",
            matchType = "Group A",
            winnerTeam = "Village A",
            datePlayed = "2 hours ago"
        ),
        MatchResult(
            id = 3,
            team1Name = "Riverbend",
            team2Name = "Hilltop",
            team1Score = "112",
            team2Score = "115",
            sport = "CRICKET",
            matchType = "Friendly",
            winnerTeam = "Hilltop",
            datePlayed = "Yesterday"
        ),
        MatchResult(
            id = 4,
            team1Name = "East Side",
            team2Name = "West End",
            team1Score = "3",
            team2Score = "0",
            sport = "FOOTBALL",
            matchType = "Local Derby",
            winnerTeam = "East Side",
            datePlayed = "Oct 22"
        )
    )
}
