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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateListOf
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
    MARKETPLACE("Marketplace", Icons.Default.ShoppingCart),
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
    val bottomNavItems = listOf(
        NavigationItem.HOME,
        NavigationItem.SEARCH,
        NavigationItem.MARKETPLACE,
        NavigationItem.MESSAGES,
        NavigationItem.PROFILE
    )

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
                NavigationItem.MARKETPLACE -> MarketplaceScreen()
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

private data class ChatConversation(
    val id: String,
    val name: String,
    val avatarInitials: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false,
    val messages: List<ChatMessage> = emptyList()
)

private data class ChatMessage(
    val sender: String,
    val text: String,
    val time: String,
    val isFromMe: Boolean
)

private data class FeedPost(
    val author: String,
    val role: String,
    val time: String,
    val content: String,
    val likes: Int
)

private data class FeaturedMusician(
    val name: String,
    val instrument: String,
    val location: String
)

@Composable
fun HomeScreen() {
    val featuredMusicians = remember {
        listOf(
            FeaturedMusician("Sarah Miller", "Drummer • Pop/Rock", "Milan, IT"),
            FeaturedMusician("Alex Rivera", "Bass Guitar • Jazz/Funk", "Monza, IT"),
            FeaturedMusician("Marco Rossi", "Keyboardist • Indie", "Bergamo, IT")
        )
    }

    val feedPosts = remember {
        listOf(
            FeedPost(
                author = "The Midnight Echoes",
                role = "Indie Rock Band",
                time = "2 hours ago",
                content = "We're releasing our new single this Friday! 🎸 Looking for an opening acoustic act for our album release show at Alcatraz Milan.",
                likes = 24
            ),
            FeedPost(
                author = "Rock Academy Milan",
                role = "Music School",
                time = "5 hours ago",
                content = "Summer Masterclass enrollment is officially OPEN! Learn advanced guitar techniques and stage presence with industry professionals.",
                likes = 18
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF23232D),
            border = BorderStroke(1.dp, Color(0xFFFF2A4B).copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color(0xFFFF2A4B), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("JS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Welcome back, John Smith! 👋",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F4F6)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Discover musicians, gigs, and schools nearby",
                        fontSize = 13.sp,
                        color = Color(0xFFB8B8C2)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Featured Opportunities",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E28)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFFF2A4B).copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFFFF2A4B).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "GIG OFFER",
                                color = Color(0xFFFF2A4B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text("2 days left", fontSize = 12.sp, color = Color(0xFFB8B8C2))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Lead Vocalist & Guitarist needed for Weekend Festival",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Blue Note Venue • Milan, Italy",
                        fontSize = 13.sp,
                        color = Color(0xFFB8B8C2)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Musicians Looking for Bands",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                featuredMusicians.forEach { musician ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF23232D),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFF333342), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = musician.name.take(1),
                                    color = Color(0xFFFF2A4B),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = musician.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = musician.instrument,
                                fontSize = 11.sp,
                                color = Color(0xFFB8B8C2),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Community Feed",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            feedPosts.forEach { post ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF23232D),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFFF2A4B).copy(alpha = 0.2f), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = post.author.take(1),
                                    color = Color(0xFFFF2A4B),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = post.author,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${post.role} • ${post.time}",
                                    fontSize = 12.sp,
                                    color = Color(0xFFB8B8C2)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = post.content,
                            fontSize = 14.sp,
                            color = Color(0xFFE0E0E6),
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = "Like",
                                tint = Color(0xFFFF2A4B),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${post.likes} likes", fontSize = 12.sp, color = Color(0xFFB8B8C2))
                        }
                    }
                }
            }
        }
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
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(Color(0xFFFF2A4B), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "JS",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "John Smith",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Lead Guitarist & Vocalist",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFFF2A4B)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📍 Milan, Italy",
                fontSize = 13.sp,
                color = Color(0xFFB8B8C2)
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF23232D),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ProfileStatItem("Connections", "142")
                ProfileStatItem("Gigs Played", "18")
                ProfileStatItem("Rating", "4.9 ★")
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF23232D),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About Me",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Passionate guitarist and vocalist with 8+ years of stage experience. Looking to connect with local indie rock bands, gig venues, and music schools for collaborations.",
                    fontSize = 14.sp,
                    color = Color(0xFFB8B8C2),
                    lineHeight = 20.sp
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Skills & Genres",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Electric Guitar", "Vocalist", "Rock & Blues", "Songwriting").forEach { skill ->
                    Surface(
                        color = Color(0xFFFF2A4B).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = skill,
                            color = Color(0xFFFF2A4B),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (accountType == "Musician" || accountType == null) {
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
private fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 12.sp, color = Color(0xFFB8B8C2))
    }
}

private data class InstrumentListing(
    val id: String,
    val title: String,
    val category: String,
    val price: String,
    val condition: String,
    val seller: String,
    val location: String,
    val description: String,
    val isFeatured: Boolean = false
)

@Composable
fun MarketplaceScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedListing by remember { mutableStateOf<InstrumentListing?>(null) }
    var showSellDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Guitars", "Drums", "Amplifiers", "Keyboards")

    val listings = remember {
        mutableStateListOf(
            InstrumentListing(
                id = "1",
                title = "Fender Player Stratocaster",
                category = "Guitars",
                price = "550 €",
                condition = "Used - Excellent",
                seller = "Marco R.",
                location = "Milan, IT",
                description = "3-Color Sunburst finish, maple fretboard. Barely used in home studio, immaculate condition. Includes padded Fender gig bag.",
                isFeatured = true
            ),
            InstrumentListing(
                id = "2",
                title = "Roland TD-17KVX V-Drums Kit",
                category = "Drums",
                price = "1.200 €",
                condition = "Used - Very Good",
                seller = "Sarah M.",
                location = "Monza, IT",
                description = "Electronic drum set with mesh heads, VH-10 stand-mounted hi-hat, and Bluetooth module. Double bass pedal included.",
                isFeatured = true
            ),
            InstrumentListing(
                id = "3",
                title = "Marshall DSL40CR Tube Combo Amp",
                category = "Amplifiers",
                price = "620 €",
                condition = "Refurbished",
                seller = "Blue Note Studio",
                location = "Milan, IT",
                description = "40-Watt 1x12 EL34 valve combo guitar amplifier with 2 channels, digital reverb, and soft-touch footswitch.",
                isFeatured = false
            ),
            InstrumentListing(
                id = "4",
                title = "Nord Stage 3 88-Key Synthesizer",
                category = "Keyboards",
                price = "2.800 €",
                condition = "Used - Mint",
                seller = "Alex R.",
                location = "Bergamo, IT",
                description = "Flagship 88-key weighted hammer action stage piano synth. Comes with original box, power cable, and sustain pedal.",
                isFeatured = false
            ),
            InstrumentListing(
                id = "5",
                title = "Gibson Les Paul Studio 2021",
                category = "Guitars",
                price = "980 €",
                condition = "Used - Good",
                seller = "Dave K.",
                location = "Milan, IT",
                description = "Wine Red finish, 490R/498T humbucking pickups. Includes original Gibson hardshell case.",
                isFeatured = false
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Marketplace",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Buy & sell instruments with musicians near you",
                    fontSize = 13.sp,
                    color = Color(0xFFB8B8C2)
                )
            }
            Button(
                onClick = { showSellDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF2A4B),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Sell",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sell", fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search guitars, drums, amps...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFFB8B8C2)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF23232D),
                unfocusedContainerColor = Color(0xFF23232D),
                focusedIndicatorColor = Color(0xFFFF2A4B),
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Color(0xFFFF2A4B) else Color(0xFF23232D),
                    border = if (isSelected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else Color(0xFFB8B8C2),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        val filteredListings = listings.filter { item ->
            (selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)) &&
                    (searchQuery.isEmpty() || item.title.contains(searchQuery, ignoreCase = true) || item.category.contains(searchQuery, ignoreCase = true))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            filteredListings.forEach { item ->
                Surface(
                    onClick = { selectedListing = item },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF23232D),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFFFF2A4B).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = item.category.uppercase(),
                                    color = Color(0xFFFF2A4B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = item.price,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF2A4B)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = item.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.description,
                            fontSize = 13.sp,
                            color = Color(0xFFB8B8C2),
                            maxLines = 2
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Seller: ${item.seller} • 📍 ${item.location}",
                                fontSize = 12.sp,
                                color = Color(0xFF888898)
                            )
                            Text(
                                text = item.condition,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF4CAF50)
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedListing != null) {
        val detail = selectedListing!!
        AlertDialog(
            onDismissRequest = { selectedListing = null },
            confirmButton = {
                Button(
                    onClick = { selectedListing = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2A4B))
                ) {
                    Text("Contact Seller (${detail.seller})")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { selectedListing = null }) {
                    Text("Close")
                }
            },
            title = { Text(detail.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Price: ${detail.price}", fontWeight = FontWeight.Bold, color = Color(0xFFFF2A4B), fontSize = 18.sp)
                    Text("Condition: ${detail.condition}", fontSize = 14.sp)
                    Text("Seller: ${detail.seller} (${detail.location})", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(detail.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = Color(0xFF23232D)
        )
    }

    if (showSellDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newPrice by remember { mutableStateOf("") }
        var newDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showSellDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank() && newPrice.isNotBlank()) {
                            listings.add(
                                InstrumentListing(
                                    id = (listings.size + 1).toString(),
                                    title = newTitle,
                                    category = "Guitars",
                                    price = "$newPrice €",
                                    condition = "Used - Good",
                                    seller = "John Smith",
                                    location = "Milan, IT",
                                    description = newDesc.ifBlank { "No description provided." }
                                )
                            )
                            showSellDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2A4B))
                ) {
                    Text("Post Listing")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showSellDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Sell an Instrument", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Title (e.g. Fender Stratocaster)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPrice,
                        onValueChange = { newPrice = it },
                        label = { Text("Price (€)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Description") }
                    )
                }
            },
            containerColor = Color(0xFF23232D)
        )
    }
}

@Composable
fun DirectMessagesScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var selectedChat by remember { mutableStateOf<ChatConversation?>(null) }

    val conversations = remember {
        mutableStateListOf(
            ChatConversation(
                id = "1",
                name = "The Midnight Echoes",
                avatarInitials = "ME",
                lastMessage = "Hey John! Are you available to join our rehearsal this Thursday at 8 PM?",
                time = "10:42 AM",
                unreadCount = 2,
                isOnline = true,
                messages = listOf(
                    ChatMessage("The Midnight Echoes", "Hey John! We saw your profile on InBand.", "10:30 AM", false),
                    ChatMessage("John Smith", "Hey guys! Thanks for reaching out. What kind of project is it?", "10:35 AM", true),
                    ChatMessage("The Midnight Echoes", "Hey John! Are you available to join our rehearsal this Thursday at 8 PM?", "10:42 AM", false)
                )
            ),
            ChatConversation(
                id = "2",
                name = "Rock Academy Milan",
                avatarInitials = "RA",
                lastMessage = "Thanks for your inquiry! The Masterclass starts next Monday.",
                time = "Yesterday",
                messages = listOf(
                    ChatMessage("John Smith", "Hello, do you have available slots for the masterclass?", "Yesterday 4:00 PM", true),
                    ChatMessage("Rock Academy Milan", "Thanks for your inquiry! The Masterclass starts next Monday.", "Yesterday 4:15 PM", false)
                )
            ),
            ChatConversation(
                id = "3",
                name = "Blue Note Venue",
                avatarInitials = "BN",
                lastMessage = "We reviewed your promo video. We'd love to host your gig on June 15th!",
                time = "May 18",
                messages = listOf(
                    ChatMessage("Blue Note Venue", "We reviewed your promo video. We'd love to host your gig on June 15th!", "May 18", false)
                )
            ),
            ChatConversation(
                id = "4",
                name = "Sarah Miller",
                avatarInitials = "SM",
                lastMessage = "Sounds great! Send over the chord progression when you can.",
                time = "May 15",
                messages = listOf(
                    ChatMessage("John Smith", "Hey Sarah, want to collaborate on a new track?", "May 15", true),
                    ChatMessage("Sarah Miller", "Sounds great! Send over the chord progression when you can.", "May 15", false)
                )
            )
        )
    }

    if (selectedChat != null) {
        val currentChat = selectedChat!!
        var replyText by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .background(Color(0xFF17171D))
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF23232D),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedChat = null }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFFF2A4B), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentChat.avatarInitials,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = currentChat.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (currentChat.isOnline) "Online" else "Offline",
                            fontSize = 12.sp,
                            color = if (currentChat.isOnline) Color(0xFF4CAF50) else Color(0xFFB8B8C2)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                currentChat.messages.forEach { msg ->
                    val isMe = msg.isFromMe
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMe) 16.dp else 4.dp,
                                bottomEnd = if (isMe) 4.dp else 16.dp
                            ),
                            color = if (isMe) Color(0xFFFF2A4B) else Color(0xFF2D2D3A)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.time,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF23232D)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Write a message...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF17171D),
                            unfocusedContainerColor = Color(0xFF17171D),
                            focusedIndicatorColor = Color(0xFFFF2A4B),
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (replyText.isNotBlank()) {
                                val newMsg = ChatMessage("John Smith", replyText, "Just now", true)
                                val updatedMessages = currentChat.messages + newMsg
                                val updatedChat = currentChat.copy(messages = updatedMessages, lastMessage = replyText, time = "Just now")
                                val idx = conversations.indexOfFirst { it.id == currentChat.id }
                                if (idx != -1) {
                                    conversations[idx] = updatedChat
                                    selectedChat = updatedChat
                                }
                                replyText = ""
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFFFF2A4B), shape = CircleShape)
                            .size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Direct Messages",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search messages...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFFB8B8C2)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF23232D),
                    unfocusedContainerColor = Color(0xFF23232D),
                    focusedIndicatorColor = Color(0xFFFF2A4B),
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filteredList = conversations.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                            it.lastMessage.contains(searchQuery, ignoreCase = true)
                }

                filteredList.forEach { chat ->
                    Surface(
                        onClick = { selectedChat = chat },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF23232D),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFFFF2A4B), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chat.avatarInitials,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = chat.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = chat.time,
                                        fontSize = 12.sp,
                                        color = Color(0xFFB8B8C2)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = chat.lastMessage,
                                    fontSize = 13.sp,
                                    color = Color(0xFFB8B8C2),
                                    maxLines = 1
                                )
                            }
                            if (chat.unreadCount > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(Color(0xFFFF2A4B), shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chat.unreadCount.toString(),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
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

