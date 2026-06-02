package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [User::class, Appointment::class, ClinicReview::class], version = 1, exportSchema = false)
abstract class ClinicDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile
        private var INSTANCE: ClinicDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): ClinicDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClinicDatabase::class.java,
                    "clinic_database"
                )
                    .addCallback(ClinicDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class ClinicDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.userDao(), database.reviewDao())
                }
            }
        }

        suspend fun populateDatabase(userDao: UserDao, reviewDao: ReviewDao) {
            // Default Doctor Users
            userDao.insertUser(
                User(
                    username = "doctor1",
                    passwordHash = "password",
                    fullName = "Dr. Sarah Jenkins",
                    role = "Doctor",
                    additionalInfo = "Cardiologist - 12+ Yrs Exp"
                )
            )
            userDao.insertUser(
                User(
                    username = "doctor2",
                    passwordHash = "password",
                    fullName = "Dr. James Carter",
                    role = "Doctor",
                    additionalInfo = "Pediatrician - 8+ Yrs Exp"
                )
            )
            userDao.insertUser(
                User(
                    username = "doctor3",
                    passwordHash = "password",
                    fullName = "Dr. Elena Rostova",
                    role = "Doctor",
                    additionalInfo = "Dermatologist - 10+ Yrs Exp"
                )
            )

            // Default Patient Users
            userDao.insertUser(
                User(
                    username = "patient",
                    passwordHash = "password",
                    fullName = "John Doe",
                    role = "Patient",
                    additionalInfo = "Age: 32 | Blood: O+"
                )
            )

            // Default Normal (Staff/Guest)
            userDao.insertUser(
                User(
                    username = "normal",
                    passwordHash = "password",
                    fullName = "Staff Officer Alex",
                    role = "Normal",
                    additionalInfo = "Clinic Generalist"
                )
            )

            // Default Reviews
            reviewDao.insertReview(
                ClinicReview(
                    reviewerName = "Emily Watson",
                    comment = "Dr. Sarah Jenkins was amazing! She took her time explaining everything. Highly recommend this clinic.",
                    rating = 5
                )
            )
            reviewDao.insertReview(
                ClinicReview(
                    reviewerName = "Robert Langdon",
                    comment = "Super clean facility and extremely professional staff. Booking online is very convenient.",
                    rating = 5
                )
            )
            reviewDao.insertReview(
                ClinicReview(
                    reviewerName = "Sophia Loren",
                    comment = "Pediatrics department is wonderful. Dr. Carter is exceptionally friendly with kids.",
                    rating = 4
                )
            )
        }
    }
}
