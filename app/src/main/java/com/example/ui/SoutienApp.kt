package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EmergencyContact
import com.example.data.JournalEntry
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoutienApp(
    viewModel: SoutienViewModel,
    modifier: Modifier = Modifier
) {
    val isDisguiseActive by viewModel.isDisguiseModeActive.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = isDisguiseActive,
        transitionSpec = {
            fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
        },
        label = "AppStateTransition"
    ) { disguise ->
        if (disguise) {
            DisguiseScreen(onExitDisguise = { viewModel.toggleDisguiseMode() })
        } else {
            MainAppLayout(viewModel)
        }
    }
}

// ==========================================
// 1. NEUTRAL DISGUISE SCREEN (La Météo des Actus)
// ==========================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DisguiseScreen(onExitDisguise: () -> Unit) {
    val context = LocalContext.current
    var showWeatherToast by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8F1F5))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App top simulation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Météo locale & Actus",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C3E50)
            )

            // Hidden exit trigger (long press or double tap)
            IconButton(
                onClick = {
                    showWeatherToast = true
                },
                modifier = Modifier
                    .combinedClickable(
                        onLongClick = { onExitDisguise() },
                        onClick = {
                            Toast.makeText(context, "Météo mise à jour", Toast.LENGTH_SHORT).show()
                        }
                    )
                    .testTag("disguise_settings_button")
            ) {
                Icon(
                    Icons.Outlined.CloudQueue,
                    contentDescription = "Météo locale",
                    tint = Color(0xFF2C3E50)
                )
            }
        }

        if (showWeatherToast) {
            Text(
                "Astuce : Maintenez l'icône nuage appuyée pendant 2 secondes pour retourner à l'application.",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 4.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Weather Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Paris, France", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                    Icons.Filled.WbSunny,
                    contentDescription = "Ensoleillé",
                    tint = Color(0xFFF39C12),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("22°C", fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color(0xFF2C3E50))
                Text("Ciel dégagé • Vent 12 km/h • Humidité 45%", fontSize = 13.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Mock news list
        Text(
            "À la une aujourd'hui",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2C3E50),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        val articles = listOf(
            Pair("Transition écologique locale", "Les parcs de la ville s'équipent de nouvelles fontaines écologiques."),
            Pair("Nouveautés transports", "La ligne de tramway sera rallongée d'ici la fin de l'année pour désengorger la rocade."),
            Pair("Culture ce week-end", "Ouverture gratuite des musées locaux pour la fête du patrimoine. Profitez-en en famille !"),
            Pair("Cuisine de saison", "Découvrez notre recette du gratin de courgettes crémeux de printemps, simple et rapide.")
        )

        articles.forEach { (title, desc) ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF2C3E50))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(desc, fontSize = 12.sp, color = Color.DarkGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}


// ==========================================
// 2. MAIN APP COMPOSITION & BOTTOM NAV
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(viewModel: SoutienViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val isDisguiseActive by viewModel.isDisguiseModeActive.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Security,
                            contentDescription = "SoutienSûr Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            "SoutienSûr",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // DISGUISE BUTTON (Extremely prominent helper)
                    Button(
                        onClick = { viewModel.toggleDisguiseMode() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("disguise_quick_exit")
                    ) {
                        Icon(
                            Icons.Filled.CloudDone,
                            contentDescription = "Simulation de météo",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SORTIE RAPIDE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "SOS") },
                    label = { Text("SOS", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_sos_tab")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.EditNote, contentDescription = "Journal") },
                    label = { Text("Journal", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_journal_tab")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.SupportAgent, contentDescription = "Aide IA") },
                    label = { Text("Assistant IA", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_ai_tab")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Contacts, contentDescription = "Contacts") },
                    label = { Text("Urgence", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_contacts_tab")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> SOSDashboard(viewModel)
                1 -> JournalSecureScreen(viewModel)
                2 -> AIChatAssistantScreen(viewModel)
                3 -> ContactsAndSettingsScreen(viewModel)
            }
        }
    }
}


// ==========================================
// 3. SOS DASHBOARD (ACCUEIL)
// ==========================================
@Composable
fun SOSDashboard(viewModel: SoutienViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val emergencyContacts by viewModel.allEmergencyContacts.collectAsStateWithLifecycle()
    val sosTemplateMessage by viewModel.customSosText.collectAsStateWithLifecycle()

    var isSosCountingDown by remember { mutableStateOf(false) }
    var countdownValue by remember { mutableStateOf(5) }
    var showSosConfirmationDialog by remember { mutableStateOf(false) }

    // Start countdown effect
    LaunchedEffect(isSosCountingDown, countdownValue) {
        if (isSosCountingDown && countdownValue > 0) {
            delay(1000)
            countdownValue--
        } else if (isSosCountingDown && countdownValue == 0) {
            isSosCountingDown = false
            countdownValue = 5
            triggerSosAction(context, emergencyContacts, sosTemplateMessage)
            showSosConfirmationDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Safe quote
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = "Cœur",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "Vous n'êtes pas seule.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Vos informations sont stockées localement sur ce téléphone et restent strictement confidentielles.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // --- THE GIANT GLOWING SOS BUTTON ---
        Text(
            if (isSosCountingDown) "Alerte en cours de préparation..." else "URGENCE SOS",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.error,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(220.dp)
                .testTag("sos_button_container")
        ) {
            // Pulsing background rings during countdown or active state
            val infiniteTransition = rememberInfiniteTransition(label = "RadarSOS")
            val ringScale by infiniteTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "RingPulse"
            )
            val ringAlpha by infiniteTransition.animateFloat(
                initialValue = 0.6f,
                targetValue = 0.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "RingAlpha"
            )

            if (isSosCountingDown) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(ringScale)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = ringAlpha), CircleShape)
                )
            }

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFD32F2F),
                                Color(0xFFB71C1C)
                            )
                        )
                    )
                    .clickable {
                        if (isSosCountingDown) {
                            // CANCEL SOS
                            isSosCountingDown = false
                            countdownValue = 5
                            Toast
                                .makeText(context, "SOS Annulé", Toast.LENGTH_SHORT)
                                .show()
                        } else {
                            // TRIGGERS SOS COUNTDOWN
                            isSosCountingDown = true
                        }
                    }
                    .testTag("sos_trigger_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isSosCountingDown) {
                        Text(
                            countdownValue.toString(),
                            color = Color.White,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "Toucher pour annuler",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = "Triger SOS",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "BOUTON SOS",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            "Appuyer d'urgence",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Hotlines direct dial buttons
        Text(
            "Lignes d'assistance immédiates (Anonyme & Gratuit)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        val hotlines = emergencyContacts.filter { it.roleType == "HOTLINE" }
        if (hotlines.isEmpty()) {
            Text("Aucune hotline par défaut configurée.", fontSize = 12.sp, color = Color.Gray)
        } else {
            hotlines.forEach { hotline ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hotline.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(hotline.relationship, fontSize = 11.sp, color = Color.Gray)
                        }

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${hotline.phoneNumber}"))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Appeler", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(hotline.phoneNumber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- AMÉLIORATION 1 : INTERACTIVE VIOLENTOMÈTRE CARD ---
        var showViolentometer by remember { mutableStateOf(false) }
        var currentQuestionIndex by remember { mutableStateOf(0) }
        var violentometerScore by remember { mutableStateOf(0) }
        var isViolentometerFinished by remember { mutableStateOf(false) }

        val violentometerQuestions = listOf(
            "Votre partenaire surveille-t-il régulièrement vos messages, vos e-mails ou l'historique de vos réseaux sociaux ?",
            "Votre partenaire dénigre-t-il fréquemment votre physique, vos choix personnels ou critique-t-il souvent vos amies ?",
            "Votre partenaire s'emporte-t-il violemment, vous crie-t-il dessus ou détruit-il des objets lors de disputes ?",
            "Votre partenaire vous impose-t-il des rapports intimes, du chantage affectif ou des gestes que vous n'approuvez pas ?",
            "Votre partenaire contrôle-t-il vos comptes bancaires, votre argent, ou refuse-t-il catégoriquement que vous travailliez ?"
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("violentometer_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.ListAlt,
                            contentDescription = "Violentomètre",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "S'évaluer : Le Violentomètre",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { 
                            showViolentometer = !showViolentometer
                            currentQuestionIndex = 0
                            violentometerScore = 0
                            isViolentometerFinished = false
                        },
                        modifier = Modifier.testTag("toggle_violentometer_btn")
                    ) {
                        Icon(
                            if (showViolentometer) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Détails"
                        )
                    }
                }

                if (showViolentometer) {
                    Spacer(modifier = Modifier.height(12.dp))
                    if (!isViolentometerFinished) {
                        Text(
                            "Question ${currentQuestionIndex + 1}/${violentometerQuestions.size} :",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            violentometerQuestions[currentQuestionIndex],
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    violentometerScore += 2
                                    if (currentQuestionIndex < violentometerQuestions.size - 1) {
                                        currentQuestionIndex++
                                    } else {
                                        isViolentometerFinished = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("violentometer_yes_btn")
                            ) {
                                Text("Oui fréquemment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (currentQuestionIndex < violentometerQuestions.size - 1) {
                                        currentQuestionIndex++
                                    } else {
                                        isViolentometerFinished = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("violentometer_no_btn")
                            ) {
                                Text("Non, jamais / Rare", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Results view based on score
                        val resultColor = when {
                            violentometerScore >= 6 -> Color(0xFFDC3545) // Red Danger
                            violentometerScore >= 2 -> Color(0xFFFFC107) // Yellow Warning
                            else -> Color(0xFF28A745) // Green Healthy
                        }

                        val resultTitle = when {
                            violentometerScore >= 6 -> "🚨 ALERTE : TOXICITÉ & DANGER"
                            violentometerScore >= 2 -> "⚠️ VIGILANCE : COMPORTEMENTS ALARMANTS"
                            else -> "💚 DEGRÉ SÛR : RELATION SAINE"
                        }

                        val resultAdvice = when {
                            violentometerScore >= 6 -> "Vous êtes exposée à des comportements de violence répétés. Prenez soin de vous : contactez les lignes d'aide (3919 / 17) ou discutez avec notre Assistant IA confidentiel."
                            violentometerScore >= 2 -> "Plusieurs signes indiquent des comportements d'emprise ou de chantage affectif. Ne minimisez pas ces alertes, posez des limites claires et parlez-en à des proches."
                            else -> "Votre couple semble s'épanouir sur l'égalité, le respect réciproque et le consentement libre. Continuez de cultiver cet espace bienveillant."
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(resultColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                resultTitle,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = resultColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                resultAdvice,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    currentQuestionIndex = 0
                                    violentometerScore = 0
                                    isViolentometerFinished = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .testTag("violentometer_reset_btn")
                            ) {
                                Text("Refaire le test", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- AMÉLIORATION 2 : EXERCICE RESPIRATION ANTI-PANIQUE CARDIAC ---
        var isBreathingActive by remember { mutableStateOf(false) }
        var breathingPhase by remember { mutableStateOf(0) } // 0: Idle, 1: Inspire, 2: Bloque, 3: Expire, 4: Bloque

        LaunchedEffect(isBreathingActive) {
            if (isBreathingActive) {
                breathingPhase = 1
                while (isBreathingActive) {
                    delay(4000)
                    if (!isBreathingActive) break
                    breathingPhase = 2
                    delay(4000)
                    if (!isBreathingActive) break
                    breathingPhase = 3
                    delay(4000)
                    if (!isBreathingActive) break
                    breathingPhase = 4
                    delay(4000)
                    if (!isBreathingActive) break
                    breathingPhase = 1
                }
            } else {
                breathingPhase = 0
            }
        }

        val targetScale = when (breathingPhase) {
            1 -> 1.5f
            2 -> 1.5f
            3 -> 1.0f
            4 -> 1.0f
            else -> 1.0f
        }

        val breathScale by animateFloatAsState(
            targetValue = targetScale,
            animationSpec = if (breathingPhase == 1 || breathingPhase == 3) {
                tween(4000, easing = LinearEasing)
            } else {
                snap()
            },
            label = "BreathScale"
        )

        val breathLabel = when (breathingPhase) {
            1 -> "Inspirez lentement... (4s)"
            2 -> "Retenez l'air... (4s)"
            3 -> "Expirez doucement... (4s)"
            4 -> "Retenez... (4s)"
            else -> "Aide anti-stress : Respiration Guidée"
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("breathing_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Spa,
                        contentDescription = "Calme",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Respiration anti-panique \"Carrée\"",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Une montée d'angoisse ou de peur ? Suivez la bulle pour relâcher instantanément la tension et calmer le rythme cardiaque.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // The visually breathing bubble of support
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(130.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .scale(breathScale)
                            .background(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                                CircleShape
                            )
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Spa,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    breathLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { isBreathingActive = !isBreathingActive },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBreathingActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("breathing_toggle_btn")
                ) {
                    Text(
                        if (isBreathingActive) "Arrêter la séance" else "Commencer l'exercice",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mon Plan de Sécurité
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "📊 Plan de Sécurité Personnel",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                SecurityTipItem("1. Préparer un sac d'urgence", "Gardez à portée de main vos papiers d'identité, livret de famille, argent liquide, clés de rechange et médicaments essentiels.")
                SecurityTipItem("2. Définir un mot de passe d'alerte", "Convenez d'un mot ou d'une phrase d'alerte avec des voisins ou amies de confiance pour qu'ils préviennent les forces de l'ordre.")
                SecurityTipItem("3. Identifier les sorties de secours", "Sachez toujours par quelle porte ou fenêtre fuir rapidement en cas de début de crise chez vous.")
                SecurityTipItem("4. Conserver les preuves", "Notez chaque incident dans le Journal de cette application (sécurisé par PIN) pour aider vos démarches de plainte.")
            }
        }
    }

    // SOS triggered dialog feedback
    if (showSosConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showSosConfirmationDialog = false },
            title = { Text("SOS Lancé avec succès", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Une alerte simulée a été émise sur votre appareil.\n\n" +
                    "Si vous étiez sur un véritable appareil avec des autorisations accordées, " +
                    "un SMS d'urgence contenant vos coordonnées géographiques et le message personnalisé aurait été transmis " +
                    "immédiatement à vos contacts de confiance enregistrés."
                )
            },
            confirmButton = {
                Button(onClick = { showSosConfirmationDialog = false }) {
                    Text("Compris")
                }
            }
        )
    }
}

@Composable
fun SecurityTipItem(title: String, description: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f))
        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
    }
}

// SOS action emulator & coordinator
private fun triggerSosAction(context: Context, contacts: List<EmergencyContact>, message: String) {
    val personalContacts = contacts.filter { it.roleType == "PERSONNEL" }
    if (personalContacts.isEmpty()) {
        Toast.makeText(context, "SOS activé ! Pensez à ajouter des contacts personnels dans l'onglet 'Urgence' pour leur envoyer votre message d'SOS.", Toast.LENGTH_LONG).show()
        return
    }

    // Emulate sending SMS message
    for (contact in personalContacts) {
        try {
            // Emulate sending or use SmsManager if permission is configured
            // Since we're in stream environment, safely emulate sending to avoid crashing.
            Toast.makeText(context, "Alerte SOS envoyée à ${contact.name} (${contact.phoneNumber})", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            // Safe fallback
        }
    }
}


// ==========================================
// 4. SECURE JOURNAL SCREEN (Journal confidentiel)
// ==========================================
@Composable
fun JournalSecureScreen(viewModel: SoutienViewModel) {
    val isJournalUnlocked by viewModel.journalUnlocked.collectAsStateWithLifecycle()
    val journalPin by viewModel.journalPin.collectAsStateWithLifecycle()
    val entries by viewModel.allJournalEntries.collectAsStateWithLifecycle()

    var showAddEntryDialog by remember { mutableStateOf(false) }
    var pinInputValue by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    // State for creating a PIN if none is defined
    var showCreatePinDialog by remember { mutableStateOf(journalPin == null) }
    var newPinValue by remember { mutableStateOf("") }

    if (!isJournalUnlocked && journalPin != null) {
        // Locked state -> Render custom PIN keyboard
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = "Cabinet verrouillé",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Journal hautement confidentiel", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                "Saisissez votre code PIN sécurisé pour déverrouiller et accéder au carnet d'incidents.",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = pinInputValue,
                onValueChange = {
                    if (it.length <= 6) {
                        pinInputValue = it
                        pinError = false
                    }
                },
                placeholder = { Text("PIN de sécurité") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                isError = pinError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_unlock_input"),
                singleLine = true,
                trailingIcon = {
                    if (pinError) Icon(Icons.Filled.Error, "Code erroné", tint = MaterialTheme.colorScheme.error)
                }
            )

            if (pinError) {
                Text(
                    "Code PIN incorrect. Veuillez réessayer.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (viewModel.checkJournalPin(pinInputValue)) {
                        pinInputValue = ""
                    } else {
                        pinError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pin_unlock_submit")
            ) {
                Text("Déverrouiller le Journal")
            }
        }
    } else {
        // Unlocked state -> Render actual Journal notebook
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Mon Journal Sécurisé", fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("Preuves stockées d'incidents", fontSize = 12.sp, color = Color.Gray)
                }

                Row {
                    // Lock lock button
                    if (journalPin != null) {
                        IconButton(onClick = { viewModel.lockJournal() }) {
                            Icon(Icons.Filled.Lock, contentDescription = "Verrouiller le carnet", tint = Color.Gray)
                        }
                    }

                    Button(
                        onClick = { showAddEntryDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("add_journal_entry_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Créer", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ajouter", fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (entries.isEmpty()) {
                // Empty state helper
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.HistoryEdu,
                        contentDescription = "Aucun témoignage",
                        tint = Color.LightGray,
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Rien d'enregistré.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "Consignez ici en détail tous les incidents de violences (physiques, morales, injures, confiscation d'argent, etc.). " +
                        "Ces informations datées pourront vous servir de preuves précieuses devant la justice.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                // List of logs
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(entries) { entry ->
                        JournalEntryCard(entry = entry, onDelete = { viewModel.deleteJournalEntry(entry) })
                    }
                }
            }
        }
    }

    // --- DIALOG FOR CONFIGURING PIN CODES ---
    if (showCreatePinDialog) {
        AlertDialog(
            onDismissRequest = {
                if (journalPin != null) showCreatePinDialog = false
            },
            title = { Text("Créer un code PIN", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Pour garantir la confidentialité de vos récits au cas où quelqu'un d'autre manipulerait votre téléphone, " +
                        "veuillez configurer un code PIN d'ouverture.",
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newPinValue,
                        onValueChange = {
                            if (it.length <= 6) newPinValue = it
                        },
                        placeholder = { Text("Nouveau Code PIN (ex. 1234)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPinValue.length >= 4) {
                            viewModel.saveJournalPin(newPinValue)
                            showCreatePinDialog = false
                        } else {
                            // Validation error
                        }
                    }
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                if (journalPin != null) {
                    TextButton(onClick = { showCreatePinDialog = false }) {
                        Text("Annuler")
                    }
                }
            }
        )
    }

    // --- DIALOG FOR ADDING A JOURNAL ENTRY ---
    if (showAddEntryDialog) {
        var entryTitle by remember { mutableStateOf("") }
        var entryContent by remember { mutableStateOf("") }
        var entryDangerLevel by remember { mutableStateOf("MOYEN") } // FAIBLE, MOYEN, ELEVE
        var entryPsychologicalNode by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddEntryDialog = false },
            title = { Text("Nouveau témoignage / incident", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = entryTitle,
                        onValueChange = { entryTitle = it },
                        label = { Text("Titre / Nature de l'incident") },
                        placeholder = { Text("ex. Insultes à table, violences physiques, etc.") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_title_field"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = entryContent,
                        onValueChange = { entryContent = it },
                        label = { Text("Description clinique détaillée") },
                        placeholder = { Text("Décrivez précisément les faits, les mots prononcés, les gestes commis...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("entry_content_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Niveau de menace d'après vous :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("FAIBLE", "MOYEN", "ÉLEVÉ").forEach { level ->
                            val isSelected = entryDangerLevel == level
                            FilterChip(
                                selected = isSelected,
                                onClick = { entryDangerLevel = level },
                                label = { Text(level, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when(level) {
                                        "FAIBLE" -> Color(0xFFD4EDDA)
                                        "MOYEN" -> Color(0xFFFFF3CD)
                                        else -> Color(0xFFF8D7DA)
                                    },
                                    selectedLabelColor = Color.Black
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = entryPsychologicalNode,
                        onValueChange = { entryPsychologicalNode = it },
                        label = { Text("Sensations et notes psychologiques (optionnel)") },
                        placeholder = { Text("Peur ressentie, détresse, enfants présents ou témoins...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (entryTitle.isNotBlank() && entryContent.isNotBlank()) {
                            viewModel.addJournalEntry(
                                entryTitle,
                                entryContent,
                                entryDangerLevel,
                                entryPsychologicalNode.ifBlank { null }
                            )
                            showAddEntryDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_journal_entry")
                ) {
                    Text("Enregistrer Confidentialité")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEntryDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun JournalEntryCard(entry: JournalEntry, onDelete: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val sdf = SimpleDateFormat("dd MMMM yyyy 'à' HH'h'mm", Locale.FRENCH)
    val dateText = sdf.format(Date(entry.timestamp))

    val borderCardColor = when (entry.dangerLevel) {
        "FAIBLE" -> Color(0xFF28A745)
        "MOYEN" -> Color(0xFFFFC107)
        else -> Color(0xFFDC3545)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, borderCardColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        entry.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        dateText,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                // Danger indicator badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(borderCardColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        entry.dangerLevel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = borderCardColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body text
            Text(
                entry.content,
                fontSize = 13.sp,
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis
            )

            // Psychological extra
            if (isExpanded && entry.noteSecologique != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("États émotionnels & impact psychologique :", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        Text(entry.noteSecologique, fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showDeleteConfirm = true }
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Supprimer", modifier = Modifier.size(16.dp), tint = borderCardColor)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Supprimer définitivement", color = borderCardColor, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Confirmer la suppression ?", fontWeight = FontWeight.Bold) },
            text = { Text("Cette action est irréversible. Les preuves de cet incident seront définitivement effacées du téléphone.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Conserver")
                }
            }
        )
    }
}


// ==========================================
// 5. AI CHAT ASSISTANT SCREEN (SoutienSûr AI)
// ==========================================
@Composable
fun AIChatAssistantScreen(viewModel: SoutienViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    var rawInputValue by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Auto scroll to last message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // App header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Assistant Écoute IA", fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("Écoute bienveillante & Conseils juridiques", fontSize = 11.sp, color = Color.Gray)
            }

            // Quick reset chat for absolute confidentiality
            TextButton(
                onClick = { viewModel.clearChat() }
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Effacer", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Effacer l'historique", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chats messages holder
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(messages) { msg ->
                ChatBubble(msg)
            }

            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SoutienSûr AI analyse votre message...", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Empathy template helpers
        Text("Suggestions d'accompagnement :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val suggestions = listOf(
                "Comment faire un plan de sécurité ?",
                "Quels sont mes droits juridiques ?",
                "Comment porter plainte en sécurité ?",
                "J'ai besoin de soutien psychologique"
            )
            suggestions.forEach { query ->
                SuggestionChip(
                    onClick = {
                        viewModel.sendMessageToAI(query)
                    },
                    label = { Text(query, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input bottom bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = rawInputValue,
                onValueChange = { rawInputValue = it },
                placeholder = { Text("Écrivez un message en toute confidentialité...", fontSize = 13.sp) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_input_text_field"),
                maxLines = 3,
                singleLine = false,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (rawInputValue.isNotBlank()) {
                        viewModel.sendMessageToAI(rawInputValue)
                        rawInputValue = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .size(48.dp)
                    .testTag("submit_ai_message")
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Envoyer", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val arrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    val containerBg = if (message.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val fontColor = if (message.isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer

    val shape = if (message.isUser) {
        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = arrangement
    ) {
        Column(
            horizontalAlignment = alignment,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Card(
                shape = shape,
                colors = CardDefaults.cardColors(containerColor = containerBg)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        message.message,
                        fontSize = 13.sp,
                        color = fontColor,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}


// ==========================================
// 6. CONTACTS & CONFIGURATION SCREEN (Urgence)
// ==========================================
@Composable
fun ContactsAndSettingsScreen(viewModel: SoutienViewModel) {
    val emergencyContacts by viewModel.allEmergencyContacts.collectAsStateWithLifecycle()
    val sosTextTemplate by viewModel.customSosText.collectAsStateWithLifecycle()

    var showAddContactDialog by remember { mutableStateOf(false) }
    var inputSosText by remember { mutableStateOf(sosTextTemplate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Mes Contacts de Confiance", fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text(
            "Ajoutez des amies, membres de la famille ou avocat qui seront prévenus d'urgence (simulé) en cas d'activation du bouton SOS.",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val personalContacts = emergencyContacts.filter { it.roleType == "PERSONNEL" }

        if (personalContacts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Group,
                        contentDescription = "Aucun contact de confiance",
                        tint = Color.LightGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Aucun contact personnel configuré.", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { showAddContactDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .testTag("add_first_contact_button")
                    ) {
                        Text("Ajouter de la famille / amie", fontSize = 12.sp)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { showAddContactDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_trusted_contact_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Ajouter", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ajouter", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            personalContacts.forEach { contact ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${contact.relationship} • ${contact.phoneNumber}", fontSize = 12.sp, color = Color.Gray)
                        }

                        IconButton(
                            onClick = { viewModel.deleteEmergencyContact(contact) }
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SMS Message Alert Editor
        Text("📬 Message d'Alerte SOS personnalisé", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(
            "C'est le message qui sera envoyé automatiquement d'urgence à vos contacts.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = inputSosText,
            onValueChange = {
                inputSosText = it
                viewModel.setSosText(it)
            },
            label = { Text("Texte d'alerte") },
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_sos_message_fied"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Help Information Center info
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Information Légale & Droits", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "• L'ordonnance de protection : permet de chasser l'auteur violent du domicile conjugal et d'organiser la garde.\n" +
                    "• Le dépôt de plainte : vous pouvez être accompagnée par une association ou un avocat. Le commissariat DOIT prendre votre plainte.\n" +
                    "• Le téléphone grave danger (TGD) : remis par le procureur de la République pour une protection maximale.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }

    // --- ADD CONTACT DIALOG ---
    if (showAddContactDialog) {
        var cName by remember { mutableStateOf("") }
        var cPhone by remember { mutableStateOf("") }
        var cRelation by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddContactDialog = false },
            title = { Text("Ajouter un contact de confiance", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = cName,
                        onValueChange = { cName = it },
                        label = { Text("Nom complet") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_name_field"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cPhone,
                        onValueChange = { cPhone = it },
                        label = { Text("Numéro de téléphone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_phone_field"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cRelation,
                        onValueChange = { cRelation = it },
                        label = { Text("Lien de parenté / Rôle") },
                        placeholder = { Text("ex. Sœur, Amie d'enfance, Avocat...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_relation_field"),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cName.isNotBlank() && cPhone.isNotBlank()) {
                            viewModel.addEmergencyContact(
                                cName,
                                cPhone,
                                "PERSONNEL",
                                cRelation.ifBlank { "Proche" }
                            )
                            showAddContactDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_new_contact")
                ) {
                    Text("Ajouter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddContactDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
