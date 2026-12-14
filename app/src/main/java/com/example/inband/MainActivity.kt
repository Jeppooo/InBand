package com.example.inband

import android.os.Bundle
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inband.ui.theme.InBandTheme

enum class NavigationItem(val title: String, val icon: ImageVector) {
    HOME("InBand", Icons.Default.Home),
    SEARCH("Search", Icons.Default.Search),
    MESSAGES("Messages", Icons.Default.Email),
    PROFILE("Profile", Icons.Default.Person),
    SETTINGS("Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InBandTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    MainScreen()
                }
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var selectedRole by remember { mutableStateOf<String?>(null) }
    var musicianLoginComplete by remember { mutableStateOf(false) }
    var musicianPasswordComplete by remember { mutableStateOf(false) }
    var venueLoginComplete by remember { mutableStateOf(false) }
    var venuePasswordComplete by remember { mutableStateOf(false) }
    var schoolLoginComplete by remember { mutableStateOf(false) }
    var schoolPasswordComplete by remember { mutableStateOf(false) }
    var selectedSubscription by remember { mutableStateOf<String?>(null) }
    var selectedItem by remember { mutableStateOf(NavigationItem.HOME) }
    val bottomNavItems = listOf(NavigationItem.HOME, NavigationItem.SEARCH, NavigationItem.MESSAGES, NavigationItem.PROFILE)

    val screen = when {
        selectedRole == null -> "roles"
        selectedRole == "Musician" && !musicianLoginComplete -> "musician-login"
        selectedRole == "Musician" && !musicianPasswordComplete -> "musician-password"
        selectedRole == "Musician" && selectedSubscription == null -> "subscription"

        selectedRole == "Gig venue" && !venueLoginComplete -> "venue-login"
        selectedRole == "Gig venue" && !venuePasswordComplete -> "venue-password"
        selectedRole == "Gig venue" && selectedSubscription == null -> "subscription"

        selectedRole == "Music school" && !schoolLoginComplete -> "school-login"
        selectedRole == "Music school" && !schoolPasswordComplete -> "school-password"
        selectedRole == "Music school" && selectedSubscription == null -> "subscription"

        else -> "main"
    }

    Crossfade(
        targetState = screen,
        animationSpec = tween(durationMillis = 350),
        label = "role-screen-transition"
    ) { currentScreen ->
        when (currentScreen) {
            "roles" -> RoleSelectionScreen(onRoleSelected = { selectedRole = it })
            "musician-login" -> MusicianLoginScreen(
                onContinue = { musicianLoginComplete = true },
                onBack = { selectedRole = null }
            )
            "musician-password" -> MusicianPasswordScreen(
                onContinue = { musicianPasswordComplete = true },
                onBack = { musicianLoginComplete = false }
            )
            "venue-login" -> GigVenueLoginScreen(
                onContinue = { venueLoginComplete = true },
                onBack = { selectedRole = null }
            )
            "venue-password" -> MusicianPasswordScreen(
                onContinue = { venuePasswordComplete = true },
                onBack = { venueLoginComplete = false }
            )
            "school-login" -> MusicSchoolLoginScreen(
                onContinue = { schoolLoginComplete = true },
                onBack = { selectedRole = null }
            )
            "school-password" -> MusicianPasswordScreen(
                onContinue = { schoolPasswordComplete = true },
                onBack = { schoolLoginComplete = false }
            )
            "subscription" -> SubscriptionScreen(onSubscriptionSelected = { selectedSubscription = it })
            else -> Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.safeContent.only(WindowInsetsSides.Top),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
                ),
                title = {
                    Text(selectedItem.title, fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = { selectedItem = NavigationItem.SETTINGS }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = if (selectedItem == NavigationItem.SETTINGS) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                windowInsets = NavigationBarDefaults.windowInsets
            ) {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = selectedItem == item,
                        onClick = { selectedItem = item },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (selectedItem) {
                NavigationItem.HOME -> HomeScreen()
                NavigationItem.SEARCH -> SearchScreen()
                NavigationItem.MESSAGES -> DirectMessagesScreen()
                NavigationItem.PROFILE -> ProfileScreen(accountType = selectedRole)
                NavigationItem.SETTINGS -> SettingsScreen()
            }
        }
    }
    }
    }
}

@Composable
fun MusicianLoginScreen(onContinue: () -> Unit, onBack: () -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }

    val canContinue = listOf(firstName, lastName, email, phoneNumber, city, address, country, birthDate)
        .all { it.isNotBlank() }

    DarkMusicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFFF4F4F6)
                )
            }
            Text(
                text = "Musician login",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF4F4F6)
            )
        }
        Text(
            text = "Enter your details to continue",
            fontSize = 16.sp,
            color = Color(0xFFB8B8C2)
        )
        var emailCorrect by remember { mutableStateOf(true) }
        ProfileTextField("First Name", firstName, { firstName = it })
        ProfileTextField("Last Name", lastName, { lastName = it })
        ProfileTextField("Email", email, {
            email = it
            emailCorrect = checkAtEmail(it)

        }, KeyboardType.Email)
        if(!emailCorrect){
            Text("Invalid email", color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }
        ProfileTextField("Phone number", phoneNumber, { phoneNumber = it }, KeyboardType.Phone)
        ProfileTextField("City", city, { city = it })
        ProfileTextField("Address", address, { address = it })
        ProfileTextField("Country", country, { country = it })
        var birthDateCorrect by remember { mutableStateOf(true) }
        ProfileTextField(
            label = "Birth date (DD/MM/YYYY)",
            value = birthDate,
            onValueChange = { input ->
                val digits = input.filter { it.isDigit() }.take(8)
                birthDate = digits
                val formatted = formatBirthDate(digits)
                birthDateCorrect = digits.isEmpty() || digits.length < 8 || checkDateBirth(formatted)
            },
            keyboardType = KeyboardType.Number,
            visualTransformation = DateVisualTransformation()
        )
        if(!birthDateCorrect){
            Text("Invalid birth date", color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = onContinue,
            enabled = canContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF2A4B),
                contentColor = Color.White
            )
        ) {
            Text("Continue")
        }
    }
}
}

@Composable
fun GigVenueLoginScreen(onContinue: () -> Unit, onBack: () -> Unit) {
    var companyName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var vatNumber by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var cap by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var emailCorrect by remember { mutableStateOf(true) }

    val canContinue = listOf(companyName, email, vatNumber, city, cap, address)
        .all { it.isNotBlank() } && checkAtEmail(email)

    DarkMusicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFFF4F4F6)
                )
            }
            Text(
                text = "Gig venue login",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF4F4F6)
            )
        }
        Text(
            text = "Enter your venue details to continue",
            fontSize = 16.sp,
            color = Color(0xFFB8B8C2)
        )

        ProfileTextField("Company name", companyName, { companyName = it })
        ProfileTextField(
            label = "Email",
            value = email,
            onValueChange = {
                email = it
                emailCorrect = checkAtEmail(it)
            },
            keyboardType = KeyboardType.Email
        )
        if (!emailCorrect) {
            Text("Invalid email", color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }

        ProfileTextField("VAT number", vatNumber, { vatNumber = it }, KeyboardType.Number)
        ProfileTextField("City", city, { city = it })
        ProfileTextField("CAP", cap, { cap = it }, KeyboardType.Number)
        ProfileTextField("Address", address, { address = it })

        Button(
            onClick = onContinue,
            enabled = canContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF2A4B),
                contentColor = Color.White
            )
        ) {
            Text("Continue")
        }
    }
}
}

@Composable
fun MusicSchoolLoginScreen(onContinue: () -> Unit, onBack: () -> Unit) {
    var schoolName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var vatNumber by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var cap by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var emailCorrect by remember { mutableStateOf(true) }

    val canContinue = listOf(schoolName, email, vatNumber, city, cap, address)
        .all { it.isNotBlank() } && checkAtEmail(email)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF17171D))
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFFF4F4F6)
                )
            }
            Text(
                text = "Music school login",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF4F4F6)
            )
        }
        Text(
            text = "Enter your school details to continue",
            fontSize = 16.sp,
            color = Color(0xFFB8B8C2)
        )

        ProfileTextField("School name", schoolName, { schoolName = it })
        ProfileTextField(
            label = "Email",
            value = email,
            onValueChange = {
                email = it
                emailCorrect = checkAtEmail(it)
            },
            keyboardType = KeyboardType.Email
        )
        if (!emailCorrect) {
            Text("Invalid email", color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }

        ProfileTextField("VAT number", vatNumber, { vatNumber = it }, KeyboardType.Number)
        ProfileTextField("City", city, { city = it })
        ProfileTextField("CAP", cap, { cap = it }, KeyboardType.Number)
        ProfileTextField("Address", address, { address = it })

        Button(
            onClick = onContinue,
            enabled = canContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF2A4B),
                contentColor = Color.White
            )
        ) {
            Text("Continue")
        }
    }
}

@Composable
fun MusicianPasswordScreen(onContinue: () -> Unit, onBack: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val hasMinMaxLen = password.length in 6..24
    val hasDigit = password.any { it.isDigit() }
    val hasSpecialSymbol = password.any { !it.isLetterOrDigit() }
    val isValid = hasMinMaxLen && hasDigit && hasSpecialSymbol

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF17171D))
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFFF4F4F6)
                )
            }
            Text(
                text = "Create Password",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF4F4F6)
            )
        }
        Text(
            text = "Set up a password for your musician account",
            fontSize = 16.sp,
            color = Color(0xFFB8B8C2)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = MaterialTheme.shapes.medium
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            RequirementItem(
                text = "Between 6 and 24 characters",
                satisfied = hasMinMaxLen
            )
            RequirementItem(
                text = "At least one number (0-9)",
                satisfied = hasDigit
            )
            RequirementItem(
                text = "At least one special symbol (!@#$%^&*...)",
                satisfied = hasSpecialSymbol
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onContinue,
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF2A4B),
                contentColor = Color.White
            )
        ) {
            Text("Continue")
        }
    }
}

@Composable
private fun RequirementItem(text: String, satisfied: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (satisfied) "✓" else "•",
            color = if (satisfied) Color(0xFF4CAF50) else Color(0xFFB8B8C2),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = text,
            color = if (satisfied) Color(0xFF4CAF50) else Color(0xFFB8B8C2),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        shape = MaterialTheme.shapes.medium
    )
}

class DateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 8) text.text.substring(0, 8) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 1 || i == 3) {
                out += "/"
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 1) return offset
                if (offset <= 3) return offset + 1
                if (offset <= 8) return offset + 2
                return out.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 5) return offset - 1
                if (offset <= 10) return offset - 2
                return trimmed.length
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

@Composable
fun HomeScreen() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Home Screen",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun SearchScreen() {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search artists, music schools, venues...")},
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Icon",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (searchQuery.isEmpty()) {
            Text(
                text = "Type to search",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "Results for \"$searchQuery\"",
                fontSize = 16.sp,

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ProfileScreen(accountType: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Profile Screen",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (accountType != null) {
            Text(
                text = "Account Type: $accountType",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (accountType == "Musician") {
            Button(
                onClick = { /* Handle Create Band */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF2A4B),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Create Band",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DirectMessagesScreen() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Direct Messages Screen",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun SettingsScreen() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Settings Screen",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
@Composable
fun DarkMusicBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF181822),
                        Color(0xFF111117),
                        Color(0xFF0C0C10)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF2A4B).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.15f),
                    radius = size.width * 0.75f
                )
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7B2CBF).copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.85f),
                    radius = size.width * 0.65f
                )
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.04f)
        ) {
            val barWidth = 4.dp.toPx()
            val spacing = 12.dp.toPx()
            val startX = size.width * 0.08f
            val centerY = size.height * 0.5f
            val heights = listOf(35.dp, 75.dp, 125.dp, 55.dp, 105.dp, 155.dp, 85.dp, 135.dp, 65.dp, 115.dp, 45.dp, 95.dp, 145.dp, 75.dp)

            heights.forEachIndexed { index, h ->
                val x = startX + index * spacing
                val hPx = h.toPx()
                drawLine(
                    color = Color.White,
                    start = Offset(x, centerY - hPx / 2),
                    end = Offset(x, centerY + hPx / 2),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round
                )
            }

            val startRightX = size.width * 0.76f
            heights.reversed().forEachIndexed { index, h ->
                val x = startRightX + index * spacing
                val hPx = h.toPx()
                drawLine(
                    color = Color.White,
                    start = Offset(x, centerY - hPx / 2),
                    end = Offset(x, centerY + hPx / 2),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round
                )
            }
        }

        content()
    }
}

private data class RoleOption(
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun RoleSelectionScreen(onRoleSelected: (String) -> Unit) {
    val roleOptions = listOf(
        RoleOption(
            title = "Musician",
            description = "Connect with bands, venues, and perform live",
            icon = Icons.Default.Person
        ),
        RoleOption(
            title = "Music school",
            description = "Promote courses and find talented students",
            icon = Icons.Default.Home
        ),
        RoleOption(
            title = "Gig venue",
            description = "Book artists and manage live event listings",
            icon = Icons.Default.Search
        )
    )

    DarkMusicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFFFF2A4B).copy(alpha = 0.15f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color(0xFFFF2A4B),
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome to InBand",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF4F4F6)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Select your account type to get started",
            fontSize = 15.sp,
            color = Color(0xFFB8B8C2),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            roleOptions.forEach { option ->
                Surface(
                    onClick = { onRoleSelected(option.title) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF23232D),
                    border = BorderStroke(1.5.dp, Color(0xFFFF2A4B).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFFF2A4B).copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.title,
                                tint = Color(0xFFFF2A4B),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4F4F6)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.description,
                                fontSize = 13.sp,
                                color = Color(0xFFB8B8C2),
                                lineHeight = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Select",
                            tint = Color(0xFFFF2A4B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
}

data class SubscriptionPlan(
    val name: String,
    val price: String,
    val description: String = ""
)

@Composable
fun SubscriptionScreen(onSubscriptionSelected: (String) -> Unit){
    val subscriptions = listOf(
        SubscriptionPlan(
            name = "Basic Plan",
            price = "3,99€/mo",
            description = "Direct messages, search venues and music schools"
        ),
        SubscriptionPlan(
            name = "Plus Plan",
            price = "8,99€/mo",
            description = "All the feature from Basic, "
        ),
        SubscriptionPlan(
            name = "Premium Plan",
            price = "10,99€/mo",
            description = "All the features from Plus, sell and buy used instruments"
        )
    )
    Column(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF17171D))
        .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Choose your subscription plan",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = Color(0xFFF4F4F6)
                )
            Spacer(modifier = Modifier.height(28.dp))
                subscriptions.chunked(2).forEach { subRow ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        subRow.forEach { plan ->
                            OutlinedButton(
                                onClick = { onSubscriptionSelected(plan.name) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(150.dp)
                                    .padding(6.dp),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(2.dp, Color(0xFFFF2A4B)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = Color(0xFFFF2A4B)
                                )
                            )
                            {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = plan.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = plan.price,
                                        fontSize = 14.sp,
                                        color = Color(0xFFB8B8C2),
                                        textAlign = TextAlign.Center
                                    )
                                    if (plan.description.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = plan.description,
                                            fontSize = 11.sp,
                                            color = Color(0xFFB8B8C2),
                                            textAlign = TextAlign.Center,
                                            lineHeight = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

    }
}
fun checkAtEmail(email : String): Boolean{
    return email.contains(regex = "^((?!\\.)[\\w\\-_.]*[^.])(@\\w+)(\\.\\w+(\\.\\w+)?[^.\\W])$".toRegex())
}
fun checkDateBirth(birthDate : String): Boolean{
    return birthDate.contains(regex = "^(?:0[1-9]|[12]\\d|3[01])([/.-])(?:0[1-9]|1[012])\\1(?:19|20)\\d\\d$".toRegex())
}
fun formatBirthDate(input: String): String {
    val digits = input.filter { it.isDigit() }.take(8)
    return when {
        digits.length >= 5 -> "${digits.substring(0, 2)}/${digits.substring(2, 4)}/${digits.substring(4)}"
        digits.length >= 3 -> "${digits.substring(0, 2)}/${digits.substring(2)}"
        else -> digits
    }
}
fun checkPassword(password: String): Boolean {
    return password.length in 6..24 &&
            password.any { it.isDigit() } &&
            password.any { !it.isLetterOrDigit() }
}

