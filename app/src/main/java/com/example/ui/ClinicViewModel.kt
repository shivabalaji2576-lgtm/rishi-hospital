package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ClinicApplication
import com.example.data.Appointment
import com.example.data.ClinicRepository
import com.example.data.ClinicReview
import com.example.data.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ClinicViewModel(private val repository: ClinicRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val doctors: StateFlow<List<User>> = repository.getDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReviews: StateFlow<List<ClinicReview>> = repository.getAllReviews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calculated stats
    val clinicStats: StateFlow<ClinicStats> = allReviews.map { reviews ->
        val total = reviews.size
        val avg = if (total > 0) reviews.sumOf { it.rating }.toFloat() / total else 5.0f
        ClinicStats(avgRating = avg, totalReviews = total)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ClinicStats(4.8f, 3))

    // Appointments are fed responsively depending on logged-in user
    val patientAppointments: StateFlow<List<Appointment>> = _currentUser.flatMapLatest { user ->
        if (user != null && user.role == "Patient") {
            repository.getAppointmentsForPatient(user.username)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doctorAppointments: StateFlow<List<Appointment>> = _currentUser.flatMapLatest { user ->
        if (user != null && user.role == "Doctor") {
            repository.getAppointmentsForDoctor(user.username)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAppointments: StateFlow<List<Appointment>> = repository.getAllAppointments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun login(usernameInput: String, passwordInput: String, expectedRole: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (usernameInput.isBlank() || passwordInput.isBlank()) {
            onError("Credentials cannot be empty")
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByUsername(usernameInput.trim().lowercase())
            if (user == null) {
                onError("User not found.")
            } else if (user.passwordHash != passwordInput) {
                onError("Incorrect password.")
            } else if (user.role != expectedRole) {
                onError("Access denied. Registered as an account type: ${user.role}, not ${expectedRole}.")
            } else {
                _currentUser.value = user
                onSuccess()
            }
        }
    }

    fun signUp(
        usernameInput: String,
        passwordInput: String,
        fullNameInput: String,
        roleSelection: String,
        additionalInfoInput: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (usernameInput.isBlank() || passwordInput.isBlank() || fullNameInput.isBlank()) {
            onError("Please fill out all required fields.")
            return
        }
        val trimmedUsername = usernameInput.trim().lowercase()
        viewModelScope.launch {
            val existing = repository.getUserByUsername(trimmedUsername)
            if (existing != null) {
                onError("Username is already taken.")
                return@launch
            }
            val user = User(
                username = trimmedUsername,
                passwordHash = passwordInput,
                fullName = fullNameInput.trim(),
                role = roleSelection,
                additionalInfo = additionalInfoInput.trim()
            )
            repository.insertUser(user)
            _currentUser.value = user
            onSuccess()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        _currentUser.value = null
        onSuccess()
    }

    fun addReview(reviewerName: String, comment: String, rating: Int) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            repository.insertReview(
                ClinicReview(
                    reviewerName = reviewerName.ifBlank { "Anonymous" },
                    comment = comment,
                    rating = rating
                )
            )
        }
    }

    fun bookAppointment(
        doctor: User,
        date: String,
        timeSlot: String,
        reason: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val user = _currentUser.value
        if (user == null || user.role != "Patient") {
            onError("Only logged-in patients can book appointments.")
            return
        }
        if (date.isBlank() || reason.isBlank()) {
            onError("Symptom details and appointment date are required.")
            return
        }
        viewModelScope.launch {
            val appt = Appointment(
                patientUsername = user.username,
                patientName = user.fullName,
                doctorUsername = doctor.username,
                doctorName = doctor.fullName,
                date = date,
                timeSlot = timeSlot,
                reason = reason,
                status = "Pending"
            )
            repository.insertAppointment(appt)
            onSuccess()
        }
    }

    fun updateAppointmentStatus(id: Int, flag: String) {
        viewModelScope.launch {
            repository.updateAppointmentStatus(id, flag)
        }
    }

    fun deleteAppointment(id: Int) {
        viewModelScope.launch {
            repository.deleteAppointment(id)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: androidx.lifecycle.viewmodel.CreationExtras): T {
                val application = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ClinicApplication
                return ClinicViewModel(application.repository) as T
            }
        }
    }
}

data class ClinicStats(
    val avgRating: Float,
    val totalReviews: Int
)
