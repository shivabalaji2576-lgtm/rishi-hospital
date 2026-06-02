package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.Appointment
import com.example.data.ClinicReview
import com.example.data.User
import com.example.ui.ClinicViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ClinicApp()
            }
        }
    }
}

@Composable
fun ClinicApp() {
    val navController = rememberNavController()
    val viewModel: ClinicViewModel = viewModel(factory = ClinicViewModel.Factory)
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    // Setup full-bleed safe layouts with standard window insets
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "explore",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("explore") {
                ExploreScreen(
                    onNavigateToLogin = { navController.navigate("login") },
                    onNavigateToSignUp = { navController.navigate("signup") },
                    viewModel = viewModel
                )
            }
            composable("login") {
                LoginScreen(
                    onBack = { navController.popBackStack() },
                    onLoginSuccess = { role ->
                        when (role) {
                            "Patient" -> navController.navigate("patient_dashboard") {
                                popUpTo("explore") { inclusive = false }
                            }
                            "Doctor" -> navController.navigate("doctor_dashboard") {
                                popUpTo("explore") { inclusive = false }
                            }
                            "Normal" -> navController.navigate("normal_dashboard") {
                                popUpTo("explore") { inclusive = false }
                            }
                        }
                    },
                    onNavigateToSignUp = { navController.navigate("signup") },
                    viewModel = viewModel
                )
            }
            composable("signup") {
                SignUpScreen(
                    onBack = { navController.popBackStack() },
                    onSignUpSuccess = { role ->
                        when (role) {
                            "Patient" -> navController.navigate("patient_dashboard") {
                                popUpTo("explore") { inclusive = false }
                            }
                            "Doctor" -> navController.navigate("doctor_dashboard") {
                                popUpTo("explore") { inclusive = false }
                            }
                            "Normal" -> navController.navigate("normal_dashboard") {
                                popUpTo("explore") { inclusive = false }
                            }
                        }
                    },
                    viewModel = viewModel
                )
            }
            composable("patient_dashboard") {
                PatientDashboardScreen(
                    onLogout = {
                        viewModel.logout {
                            navController.navigate("explore") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    viewModel = viewModel
                )
            }
            composable("doctor_dashboard") {
                DoctorDashboardScreen(
                    onLogout = {
                        viewModel.logout {
                            navController.navigate("explore") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    viewModel = viewModel
                )
            }
            composable("normal_dashboard") {
                NormalDashboardScreen(
                    onLogout = {
                        viewModel.logout {
                            navController.navigate("explore") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    viewModel = viewModel
                )
            }
        }
    }
}

// ==========================================
// SCREEN 1: EXPLORE / LANDING PAGE
// ==========================================
@Composable
fun ExploreScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    viewModel: ClinicViewModel
) {
    val doctors by viewModel.doctors.collectAsStateWithLifecycle()
    val stats by viewModel.clinicStats.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Hero Clinical Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                com.example.ui.theme.ClinicMintSecondary,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(com.example.ui.theme.ClinicTealPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HealthAndSafety,
                                contentDescription = "Hospital Icon",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "Rishi Hospital",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.ClinicTextPrimary,
                            modifier = Modifier.testTag("clinic_name_explore"),
                            lineHeight = 34.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "EXPERIENCE CARE",
                        fontSize = 11.sp,
                        color = com.example.ui.theme.ClinicTextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Providing personalized medical journeys under 45+ expert clinicians with seamless scheduling.",
                        fontSize = 14.sp,
                        color = com.example.ui.theme.ClinicTextSecondary,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onNavigateToLogin,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = com.example.ui.theme.ClinicTealPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("login_btn_explore"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Login,
                                contentDescription = "Login",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        OutlinedButton(
                            onClick = onNavigateToSignUp,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = com.example.ui.theme.ClinicTealPrimary
                            ),
                            border = BorderStroke(1.dp, com.example.ui.theme.ClinicTealPrimary),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("signup_btn_explore")
                        ) {
                            Text("Join Us", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Quick Clinical Stats Badge Block
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-10).dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, com.example.ui.theme.ClinicBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${doctors.size.coerceAtLeast(3)}+",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = com.example.ui.theme.ClinicTealPrimary
                        )
                        Text(
                            text = "Specialists",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = com.example.ui.theme.ClinicTextSecondary
                        )
                    }
                    Spacer(
                        modifier = Modifier
                            .height(30.dp)
                            .width(1.dp)
                            .background(com.example.ui.theme.ClinicBorder)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "8 AM - 8 PM",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = com.example.ui.theme.ClinicTealPrimary
                        )
                        Text(
                            text = "Operating Hours",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = com.example.ui.theme.ClinicTextSecondary
                        )
                    }
                    Spacer(
                        modifier = Modifier
                            .height(30.dp)
                            .width(1.dp)
                            .background(com.example.ui.theme.ClinicBorder)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%.1f ★", stats.avgRating),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFD97706) // Elegant Ochre/Amber Star Yellow
                        )
                        Text(
                            text = "(${stats.totalReviews} Reviews)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = com.example.ui.theme.ClinicTextSecondary
                        )
                    }
                }
            }
        }

        // About the Clinic introduction
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, com.example.ui.theme.ClinicBorder),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "About Our Clinic",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.ClinicTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rishi Hospital provides world-class diagnostic and specialized care. Our clinical procedures run offline-first with zero waiting lines. Schedule physical doctor consultations responsively, review patient backlogs, and submit patient reports efficiently.",
                        fontSize = 14.sp,
                        color = com.example.ui.theme.ClinicTextSecondary,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified Icon",
                                tint = com.example.ui.theme.ClinicTealPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ISO Certified",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.ClinicTextSecondary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "24/7 Support Icon",
                                tint = com.example.ui.theme.ClinicTealPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "24/7 Live Care",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.ClinicTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Departments Section
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Medical Departments",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val departments = listOf(
                        DepartmentInfo("Cardiology", Icons.Default.Favorite, "Heart & Vascular Care"),
                        DepartmentInfo("Pediatrics", Icons.Default.ChildCare, "Newborns & Youth Health"),
                        DepartmentInfo("Dermatology", Icons.Default.Spa, "Skin, Hair & Cosmetic Diagnosis"),
                        DepartmentInfo("General Medicine", Icons.Default.Healing, "Primary Care & Prevention")
                    )
                    items(departments) { dept ->
                        Card(
                            modifier = Modifier
                                .width(155.dp)
                                .height(130.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = dept.icon,
                                    contentDescription = dept.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = dept.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dept.sub,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Doctors Slider Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Text(
                    text = "Meet Our Senior Specialists",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (doctors.isEmpty()) {
                    // Placeholder if db not created yet or empty
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Default Specialists listed: Dr. Sarah Jenkins, Dr. James Carter", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(doctors) { doctor ->
                            Card(
                                modifier = Modifier.width(220.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = doctor.fullName.take(2).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = doctor.fullName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = doctor.additionalInfo,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Contact & Location Card representation
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Clinical Facilities",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = "Map",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Central Boulevard Medical Complex, Suite 402A",
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Emergency Contact",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Emergency Desk: +1 (555) 0192-3847",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

data class DepartmentInfo(val title: String, val icon: ImageVector, val sub: String)

// ==========================================
// SCREEN 2: LOGIN GATEWAY
// ==========================================
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: (String) -> Unit,
    onNavigateToSignUp: () -> Unit,
    viewModel: ClinicViewModel
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Doctor Patient Normal role segregation tab
    val roles = listOf("Patient", "Doctor", "Normal")
    var selectedRoleIndex by remember { mutableIntStateOf(0) }
    val currentRole = roles[selectedRoleIndex]

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Clinical Portal",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "Select Portal Type",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Custom design Role Toggle Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roles.forEachIndexed { index, role ->
                    val isSelected = index == selectedRoleIndex
                    val bg = if (isSelected) com.example.ui.theme.ClinicMintSecondary else com.example.ui.theme.ClinicAltTab
                    val tc = com.example.ui.theme.ClinicTextPrimary
                    val borderStroke = if (isSelected) BorderStroke(2.dp, com.example.ui.theme.ClinicTealPrimary) else BorderStroke(1.dp, Color.Transparent)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .border(borderStroke, RoundedCornerShape(16.dp))
                            .clickable { selectedRoleIndex = index }
                            .testTag(
                                when (role) {
                                    "Patient" -> "role_patient_tab"
                                    "Doctor" -> "role_doctor_tab"
                                    else -> "role_normal_tab"
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = when (role) {
                                    "Patient" -> Icons.Default.Person
                                    "Doctor" -> Icons.Default.MedicalServices
                                    else -> Icons.Default.Groups
                                },
                                contentDescription = "$role Icon",
                                tint = tc,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = role,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = tc
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Banner for current role
            val descriptionByRole = when (currentRole) {
                "Patient" -> "Book appointments, manage medical receipts and follow-up clinical visits."
                "Doctor" -> "Consult schedules, diagnose active symptoms and review patient logs."
                else -> "Read reviews, manage medical branches and write clinic feedback."
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (currentRole) {
                            "Patient" -> Icons.Default.AccessibilityNew
                            "Doctor" -> Icons.Default.MedicalServices
                            else -> Icons.Default.BusinessCenter
                        },
                        contentDescription = "Role Symbol",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = descriptionByRole,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input credentials fields
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = "User") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input_login"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                trailingIcon = {
                    val icon = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(icon, contentDescription = "Toggle password")
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input_login"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Demo Accounts Quick fill helper - EXTREMELY HELPFUL
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "👇 Quick-Fill Demo Account:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Suggest role-matching account
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (currentRole) {
                        "Patient" -> {
                            SuggestionChip(
                                onClick = {
                                    username = "patient"
                                    password = "password"
                                },
                                label = { Text("John Doe (Patient)") }
                            )
                        }
                        "Doctor" -> {
                            SuggestionChip(
                                onClick = {
                                    username = "doctor1"
                                    password = "password"
                                },
                                label = { Text("Dr. Sarah (Cardiology)") }
                            )
                            SuggestionChip(
                                onClick = {
                                    username = "doctor2"
                                    password = "password"
                                },
                                label = { Text("Dr. James (Pediatrics)") }
                            )
                        }
                        "Normal" -> {
                            SuggestionChip(
                                onClick = {
                                    username = "normal"
                                    password = "password"
                                },
                                label = { Text("Nurse Alex (Staff)") }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.login(
                        usernameInput = username,
                        passwordInput = password,
                        expectedRole = currentRole,
                        onSuccess = {
                            Toast.makeText(context, "Welcome, physical authorization successful", Toast.LENGTH_SHORT).show()
                            onLoginSuccess(currentRole)
                        },
                        onError = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                        }
                    )
                },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.example.ui.theme.ClinicTealPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("login_button"),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "Sign In to $currentRole Portal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account? ",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Sign Up",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onNavigateToSignUp() }
                )
            }
        }
    }
}

// ==========================================
// SCREEN 3: SIGN UP PORTAL
// ==========================================
@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onSignUpSuccess: (String) -> Unit,
    viewModel: ClinicViewModel
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val roles = listOf("Patient", "Doctor", "Normal")
    var selectedRoleIndex by remember { mutableIntStateOf(0) }
    val currentRole = roles[selectedRoleIndex]

    var additionalInfo by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Register Portal Membership",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "Join pre-screened portal",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "I am registering as a:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Horizontal Select role row
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roles.forEachIndexed { index, r ->
                    val isSelected = index == selectedRoleIndex
                    val bg = if (isSelected) com.example.ui.theme.ClinicMintSecondary else com.example.ui.theme.ClinicAltTab
                    val tc = com.example.ui.theme.ClinicTextPrimary
                    val borderStroke = if (isSelected) BorderStroke(2.dp, com.example.ui.theme.ClinicTealPrimary) else BorderStroke(1.dp, Color.Transparent)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .border(borderStroke, RoundedCornerShape(16.dp))
                            .clickable { selectedRoleIndex = index }
                            .testTag(
                                when (r) {
                                    "Patient" -> "role_signup_patient"
                                    "Doctor" -> "role_signup_doctor"
                                    else -> "role_signup_normal"
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = when (r) {
                                    "Patient" -> Icons.Default.Person
                                    "Doctor" -> Icons.Default.MedicalServices
                                    else -> Icons.Default.Groups
                                },
                                contentDescription = "$r Icon",
                                tint = tc,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = r,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = tc
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Form inputs
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name (e.g. Dr. Arthur / Robert Smith)") },
                leadingIcon = { Icon(Icons.Default.AccountBox, contentDescription = "Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fullname_input_signup")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Desired Username") },
                leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = "User") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input_signup")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Choose Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                trailingIcon = {
                    val icon = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(icon, contentDescription = "Toggle password")
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input_signup")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Additional field dependent on Role! Very high-fidelity!
            val dynamicLabel = when (currentRole) {
                "Patient" -> "Medical notes / Emergency contact (Optional)"
                "Doctor" -> "Medical Department / Specialization (Cardiac, Neurologist etc.)"
                else -> "Staff Position / Department Group name"
            }
            val dynamicPlaceholder = when (currentRole) {
                "Patient" -> "Age 34, Type 2 Diabetics, Allergy: Penicillin"
                "Doctor" -> "Pediatrician | 10 Yrs Exp"
                else -> "Reception Coordinator"
            }

            OutlinedTextField(
                value = additionalInfo,
                onValueChange = { additionalInfo = it },
                label = { Text(dynamicLabel) },
                placeholder = { Text(dynamicPlaceholder) },
                leadingIcon = {
                    Icon(
                        imageVector = if (currentRole == "Doctor") Icons.Default.MedicalServices else Icons.Default.Assignment,
                        contentDescription = "Dynamic Icon"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    viewModel.signUp(
                        usernameInput = username,
                        passwordInput = password,
                        fullNameInput = fullName,
                        roleSelection = currentRole,
                        additionalInfoInput = additionalInfo,
                        onSuccess = {
                            Toast.makeText(context, "Registration succeeded! logged in.", Toast.LENGTH_SHORT).show()
                            onSignUpSuccess(currentRole)
                        },
                        onError = { err ->
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    )
                },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.example.ui.theme.ClinicTealPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("signup_button"),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text("Complete Sign Up", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have portal access? ",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Sign In",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onBack() }
                )
            }
        }
    }
}

// ==========================================
// SCREEN 4: DETAILED DASHBOARD - PATIENT
// ==========================================
@Composable
fun PatientDashboardScreen(
    onLogout: () -> Unit,
    viewModel: ClinicViewModel
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val doctors by viewModel.doctors.collectAsStateWithLifecycle()
    val appointments by viewModel.patientAppointments.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Booking form parameters in state
    var selectedDoctor by remember { mutableStateOf<User?>(null) }
    var symptomsText by remember { mutableStateOf("") }
    var selectedDateText by remember { mutableStateOf("") }

    val timeslots = listOf("09:00 AM", "11:30 AM", "02:00 PM", "04:30 PM", "06:00 PM")
    var selectedTimeSlot by remember { mutableStateOf(timeslots[0]) }

    // Dynamically auto-select first doctor if list loaded
    LaunchedEffect(doctors) {
        if (selectedDoctor == null && doctors.isNotEmpty()) {
            selectedDoctor = doctors.first()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Welcome patient header banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                com.example.ui.theme.ClinicMintSecondary,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Patient Gateway",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.ClinicTextSecondary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hello, ${currentUser?.fullName ?: "Patient"}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.ClinicTextPrimary
                        )
                        if (!currentUser?.additionalInfo.isNullOrBlank()) {
                            Text(
                                text = "Profile Info: ${currentUser?.additionalInfo}",
                                fontSize = 12.sp,
                                color = com.example.ui.theme.ClinicTextSecondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = com.example.ui.theme.ClinicTealPrimary
                        ),
                        border = BorderStroke(1.dp, com.example.ui.theme.ClinicTealPrimary),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Text("Log Out", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section: "Book appointment slot"
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Reserve Physical Consultation",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select doctor, consult calendar, choose timings.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Doctor Selector Horizontal Slider
                    Text(
                        text = "1. Choose Medical Specialist",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (doctors.isEmpty()) {
                        Text("No specialist doctors registered in our database.", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 12.sp)
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(doctors) { doc ->
                                val isSelected = doc.username == selectedDoctor?.username
                                val cardColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                }
                                val borderColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Transparent
                                }

                                Card(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                                        .clickable { selectedDoctor = doc }
                                        .testTag("doctor_card_${doc.username}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardColor)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = doc.fullName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = doc.additionalInfo,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                            lineHeight = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Date Selection Form
                    Text(
                        text = "2. Enter Consult Date",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = selectedDateText,
                        onValueChange = { selectedDateText = it },
                        placeholder = { Text("YYYY-MM-DD or custom text") },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = "Calendar") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("date_input_field")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    // Helper Chips for date
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val todayString = "June 3rd, 2026"
                        val tomorrowString = "June 4th, 2026"
                        val nextWeekString = "June 8th, 2026"

                        SuggestionChip(
                            onClick = { selectedDateText = todayString },
                            label = { Text("Today") }
                        )
                        SuggestionChip(
                            onClick = { selectedDateText = tomorrowString },
                            label = { Text("Tomorrow") }
                        )
                        SuggestionChip(
                            onClick = { selectedDateText = nextWeekString },
                            label = { Text("Next Monday") }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Time Slot Select Grid
                    Text(
                        text = "3. Select Available Slot",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        timeslots.forEach { t ->
                            val active = selectedTimeSlot == t
                            FilterChip(
                                selected = active,
                                onClick = { selectedTimeSlot = t },
                                label = { Text(t) },
                                modifier = Modifier.testTag("timeslot_chip_$t")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Symptoms / Visit Reason Inputs
                    Text(
                        text = "4. Symptoms / Primary Complaint",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = symptomsText,
                        onValueChange = { symptomsText = it },
                        placeholder = { Text("Fever, periodic migraine, general diagnosis etc.") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .testTag("reason_input_field")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Button
                    Button(
                        onClick = {
                            val doctor = selectedDoctor
                            if (doctor == null) {
                                Toast.makeText(context, "Please choose a doctor first.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.bookAppointment(
                                doctor = doctor,
                                date = selectedDateText,
                                timeSlot = selectedTimeSlot,
                                reason = symptomsText,
                                onSuccess = {
                                    Toast.makeText(context, "Appointment Booked Successfully!", Toast.LENGTH_SHORT).show()
                                    // Refresh slot form
                                    symptomsText = ""
                                    selectedDateText = ""
                                },
                                onError = { error ->
                                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("book_btn_submit")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Submit")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reserve Active Slot", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section: "My Reserved Bookings"
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "My Scheduled Medical Visits",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (appointments.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventNote,
                                contentDescription = "Empty Logo",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No scheduled visits yet. Fill and submit the consultation form above to register.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    appointments.forEach { appt ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = appt.doctorName,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Consultation Slot",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }

                                    // Custom Status Tag
                                    val (color, text) = when (appt.status) {
                                        "Pending" -> Color(0xFFCA8A04) to "Pending Approval"
                                        "Accepted" -> Color(0xFF0F766E) to "Approved & Active"
                                        "Completed" -> Color(0xFF2563EB) to "Completed Consult"
                                        else -> Color(0xFFDC2626) to "Cancelled"
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(color.copy(alpha = 0.12f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = text,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = color
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text("Date", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        Text(appt.date, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Column {
                                        Text("Timings", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        Text(appt.timeSlot, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Patient Symptoms: ${appt.reason}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )

                                if (appt.status == "Pending") {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.deleteAppointment(appt.id)
                                            Toast.makeText(context, "Appointment reservation deleted.", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                                        border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                    ) {
                                        Text("Revoke / Cancel Reservation", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

// ==========================================
// SCREEN 5: DETAILED DASHBOARD - DOCTOR
// ==========================================
@Composable
fun DoctorDashboardScreen(
    onLogout: () -> Unit,
    viewModel: ClinicViewModel
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val appointments by viewModel.doctorAppointments.collectAsStateWithLifecycle()

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Welcome doctor header banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                com.example.ui.theme.ClinicMintSecondary,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Specialist Portal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.ClinicTextSecondary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentUser?.fullName ?: "Specialist Doctor",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.ClinicTextPrimary
                        )
                        Text(
                            text = "Specialty: ${currentUser?.additionalInfo ?: "Medical Advisor"}",
                            fontSize = 12.sp,
                            color = com.example.ui.theme.ClinicTextSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = com.example.ui.theme.ClinicTealPrimary
                        ),
                        border = BorderStroke(1.dp, com.example.ui.theme.ClinicTealPrimary),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Text("Log Out", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Clinical Queue Status stats row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val pendingCount = appointments.count { it.status == "Pending" }
                val approvedCount = appointments.count { it.status == "Accepted" }
                val completedCount = appointments.count { it.status == "Completed" }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "$pendingCount", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFCA8A04))
                        Text(text = "Pending", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "$approvedCount", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Approved", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "$completedCount", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2563EB))
                        Text(text = "Completed", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Patients Intake & Consultation requests list
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Consolidated Patient Queue",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Live patient intakes from web forms in real-time.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (appointments.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MedicalInformation,
                                contentDescription = "Doctor Icon",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Your physical queue is empty. Currently, there are no appointments booked for your profile.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    appointments.forEach { appt ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = "Patient avatar",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = appt.patientName,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp
                                            )
                                            Text(
                                                text = "ID: @${appt.patientUsername}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            )
                                        }
                                    }

                                    // Dynamic badge
                                    val (color, text) = when (appt.status) {
                                        "Pending" -> Color(0xFFCA8A04) to "Need Review"
                                        "Accepted" -> Color(0xFF0F766E) to "Approved"
                                        "Completed" -> Color(0xFF2563EB) to "Completed"
                                        else -> Color(0xFFDC2626) to "Cancelled"
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(color.copy(alpha = 0.12f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = text,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = color
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Column {
                                        Text("Scheduled Date", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        Text(appt.date, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Column {
                                        Text("Preferred Hours", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        Text(appt.timeSlot, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Primary Complaint: \"${appt.reason}\"",
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(10.dp),
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }

                                // Interactive Doctors Controls depending on status! VERY POWERFUL role execution
                                Spacer(modifier = Modifier.height(14.dp))
                                when (appt.status) {
                                    "Pending" -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    viewModel.updateAppointmentStatus(appt.id, "Accepted")
                                                    Toast.makeText(context, "Consultation Approved!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .testTag("accept_btn_${appt.id}")
                                            ) {
                                                Text("Approve / Accept", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.updateAppointmentStatus(appt.id, "Cancelled")
                                                    Toast.makeText(context, "Consultation Declined", Toast.LENGTH_SHORT).show()
                                                },
                                                border = BorderStroke(1.dp, Color(0xFFDC2626)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .testTag("cancel_btn_${appt.id}")
                                            ) {
                                                Text("Decline Request", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    "Accepted" -> {
                                        Button(
                                            onClick = {
                                                viewModel.updateAppointmentStatus(appt.id, "Completed")
                                                Toast.makeText(context, "Consultation Marked Completed!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp)
                                                .testTag("complete_btn_${appt.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = "Complete", tint = Color.White)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Mark Visit Completed", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                    else -> {
                                        // Completed or Cancelled state: Simple reset button for easy sandbox play
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.updateAppointmentStatus(appt.id, "Pending")
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(34.dp)
                                        ) {
                                            Text("Reset to Pending (Sandbox Only)", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

// ==========================================
// SCREEN 6: DETAILED DASHBOARD - NORMAL
// ==========================================
@Composable
fun NormalDashboardScreen(
    onLogout: () -> Unit,
    viewModel: ClinicViewModel
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val reviews by viewModel.allReviews.collectAsStateWithLifecycle()
    val stats by viewModel.clinicStats.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Feed / Review Input state
    var reviewComment by remember { mutableStateOf("") }
    var reviewerNameInput by remember { mutableStateOf("") }
    var ratingInput by remember { mutableIntStateOf(5) }

    // Contact form inputs (sandboxed)
    var contactSubject by remember { mutableStateOf("") }
    var contactMsg by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Welcome Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                com.example.ui.theme.ClinicMintSecondary,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "General Portal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.ClinicTextSecondary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Welcome, ${currentUser?.fullName ?: "Guest / Admin"}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.ClinicTextPrimary
                        )
                        Text(
                            text = "Authority: ${currentUser?.additionalInfo ?: "Access Board Coordinator"}",
                            fontSize = 12.sp,
                            color = com.example.ui.theme.ClinicTextSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = com.example.ui.theme.ClinicTealPrimary
                        ),
                        border = BorderStroke(1.dp, com.example.ui.theme.ClinicTealPrimary),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Text("Log Out", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // CLINIC INFO ACCORDION SECTION (Mandatory after login)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "About our Medical Mission",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mercy Well Clinic is built on standard, compassionate care modules. Since 2011, we have operated with 10+ clinical coordinators, standard care networks, and customized dynamic schedules. We have complete onconflict resolution for dual calendar scheduling.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Clinical Specializations Offered",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val practices = listOf(
                        "1. Interventional Cardiology & Angiography",
                        "2. Pediatric Development & Vaccinations",
                        "3. Clinical & Cosmetic Dermatology",
                        "4. Dynamic Preventive Family Medicine"
                    )
                    practices.forEach { practice ->
                        Text(
                            text = practice,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 2.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Live clinic testimonials feed inputs
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Publish Clinical Testimonial",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your review instantly updates the global score.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = reviewerNameInput,
                        onValueChange = { reviewerNameInput = it },
                        label = { Text("Your Display Name") },
                        placeholder = { Text("e.g. Rachel Adams") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reviewer_name_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = { Text("Comment / Testimonial") },
                        placeholder = { Text("Wonderful services and swift booking experience...") },
                        singleLine = false,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .testTag("review_text_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Star Selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Rating Stars:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            (1..5).forEach { star ->
                                val active = star <= ratingInput
                                val tint = if (active) Color(0xFFEAB308) else Color.LightGray
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Star $star",
                                    tint = tint,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable { ratingInput = star }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (reviewComment.isBlank()) {
                                Toast.makeText(context, "Review comment cannot be empty.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.addReview(
                                reviewerName = reviewerNameInput.trim(),
                                comment = reviewComment.trim(),
                                rating = ratingInput
                            )
                            Toast.makeText(context, "Testimonial published live!", Toast.LENGTH_SHORT).show()
                            // Clear fields
                            reviewComment = ""
                            reviewerNameInput = ""
                            ratingInput = 5
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("submit_review_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Publish, contentDescription = "Publish Review")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Feedback", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live reviews feed
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Live Testimonials Feed",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Stats summary
                Text(
                    text = String.format("Current Global rating of our clinic: %.1f ★ based on %d patient stories.", stats.avgRating, stats.totalReviews),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(10.dp))

                reviews.forEach { r ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = r.reviewerName.ifBlank { "Anonymous Donor" },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                // Star visual chip
                                Row {
                                    (1..5).forEach { s ->
                                        val active = s <= r.rating
                                        val color = if (active) Color(0xFFEAB308) else Color.LightGray.copy(alpha = 0.3f)
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = color,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "\"${r.comment}\"",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }
        }

        // CONTACT INQUIRIES BOX (Sandboxed feature)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Contact General Affairs Desk",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = contactSubject,
                        onValueChange = { contactSubject = it },
                        label = { Text("Subject (eg. Medical Invoices, Career)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = contactMsg,
                        onValueChange = { contactMsg = it },
                        label = { Text("Your Inquiry Message") },
                        singleLine = false,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (contactMsg.isBlank() || contactSubject.isBlank()) {
                                Toast.makeText(context, "Please fill subject & message fields.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            Toast.makeText(context, "Inquiry dispatched to general coordinators. Reference ticket #${System.currentTimeMillis().toString().takeLast(6)}", Toast.LENGTH_LONG).show()
                            contactMsg = ""
                            contactSubject = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Inquiry", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}
