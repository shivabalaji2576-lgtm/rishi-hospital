package com.example.data

import kotlinx.coroutines.flow.Flow

class ClinicRepository(
    private val userDao: UserDao,
    private val appointmentDao: AppointmentDao,
    private val reviewDao: ReviewDao
) {
    suspend fun getUserByUsername(username: String): User? = userDao.getUserByUsername(username)
    fun getDoctors(): Flow<List<User>> = userDao.getDoctors()
    suspend fun insertUser(user: User) = userDao.insertUser(user)

    fun getAllAppointments(): Flow<List<Appointment>> = appointmentDao.getAllAppointments()
    fun getAppointmentsForPatient(username: String): Flow<List<Appointment>> = appointmentDao.getAppointmentsForPatient(username)
    fun getAppointmentsForDoctor(username: String): Flow<List<Appointment>> = appointmentDao.getAppointmentsForDoctor(username)
    suspend fun insertAppointment(appointment: Appointment) = appointmentDao.insertAppointment(appointment)
    suspend fun updateAppointmentStatus(id: Int, status: String) = appointmentDao.updateAppointmentStatus(id, status)
    suspend fun deleteAppointment(id: Int) = appointmentDao.deleteAppointment(id)

    fun getAllReviews(): Flow<List<ClinicReview>> = reviewDao.getAllReviews()
    suspend fun insertReview(review: ClinicReview) = reviewDao.insertReview(review)
}
