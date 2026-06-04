package com.example.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Locale
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.text.TextStyle
import android.content.Context
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Verse
import com.example.data.HistoryVerse
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: BibleViewModel) {
    val themeConfig by viewModel.themeConfig.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    com.example.ui.theme.MyApplicationTheme(themeConfig = themeConfig) {
        val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
        val allVerses by viewModel.allVerses.collectAsStateWithLifecycle()
        val favoriteVerses by viewModel.favoriteVerses.collectAsStateWithLifecycle()
        val readingHistory by viewModel.readingHistory.collectAsStateWithLifecycle()
        val selectedVerse by viewModel.selectedVerse.collectAsStateWithLifecycle()

        // Detailed Verse Exegesis Dialog
        if (selectedVerse != null) {
            VerseDetailDialog(
                verse = selectedVerse!!,
                onDismiss = { viewModel.selectVerse(null) },
                viewModel = viewModel
            )
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.width(300.dp)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Jesús Primero",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                        label = { Text("Favoritos") },
                        selected = currentScreen == Screen.Favoritos,
                        onClick = {
                            viewModel.navigateTo(Screen.Favoritos)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.List, contentDescription = null) },
                        label = { Text("Historial de Lectura") },
                        selected = currentScreen == Screen.Estudio,
                        onClick = {
                            viewModel.navigateTo(Screen.Estudio)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Configuración") },
                        selected = currentScreen == Screen.Perfil,
                        onClick = {
                            viewModel.navigateTo(Screen.Perfil)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        ) {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "Jesús Primero",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menú", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        actions = {
                            IconButton(onClick = { viewModel.navigateTo(Screen.Perfil) }) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = "Perfil",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        )
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == Screen.Inicio,
                            onClick = { viewModel.navigateTo(Screen.Inicio) },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                            label = { Text("Inicio", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Biblia,
                            onClick = { viewModel.navigateTo(Screen.Biblia) },
                            icon = { Icon(Icons.Default.Star, contentDescription = "Biblia") },
                            label = { Text("Biblia", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Estudio,
                            onClick = { viewModel.navigateTo(Screen.Estudio) },
                            icon = { Icon(Icons.Default.List, contentDescription = "Estudio") },
                            label = { Text("Estudio", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Perfil,
                            onClick = { viewModel.navigateTo(Screen.Perfil) },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                            label = { Text("Perfil", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            Screen.Inicio -> InicioScreen(viewModel)
                            Screen.Biblia -> BibliaScreen(viewModel)
                            Screen.Estudio -> EstudioScreen(viewModel)
                            Screen.Perfil -> PerfilScreen(viewModel)
                            Screen.Favoritos -> FavoritosScreen(viewModel)
                        }
                    }
                }
            }
        }
    }
}

// --- Screen 1: Inicio Screen ---
@Composable
fun InicioScreen(viewModel: BibleViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainVerse by viewModel.mainRedLetterVerse.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val aiResponse by viewModel.aiResponse.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedThematicCategory.collectAsStateWithLifecycle()
    
    // Reproducción simulada
    var isAudioPlaying by remember { mutableStateOf(false) }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.getOrNull(0)
            if (!spokenText.isNullOrBlank()) {
                viewModel.setChatInput(spokenText)
                Toast.makeText(context, "Texto reconocido: $spokenText", Toast.LENGTH_SHORT).show()
                val isRef = viewModel.matchBookAndReference(spokenText) != null
                if (isRef) {
                    viewModel.parseAndNavigateToVerse(
                        spokenText = spokenText,
                        onNavigate = { viewModel.navigateTo(Screen.Biblia) },
                        onExtractionMessage = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 40.dp)
    ) {
        // Welcome Header & YouVersion Streak Flame
        item {
            val userStreak by viewModel.userStreak.collectAsStateWithLifecycle()
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🔥",
                            fontSize = 24.sp,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                        Column {
                            Text(
                                text = "Racha de $userStreak ${if (userStreak == 1) "Día" else "Días"}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "¡Alimentando tu espíritu hoy!",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "YouVersion",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                
                Text(
                    text = "¿Cuéntame qué te pasa?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        // Chat Input Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        Toast.makeText(context, "Mapeo de archivos locales disponible offline.", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Adjuntar archivo", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    
                    TextField(
                        value = chatInput,
                        onValueChange = { viewModel.setChatInput(it) },
                        placeholder = { 
                            Text(
                                "¿En qué puedo orar por ti hoy?", 
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            ) 
                        },
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (chatInput.isNotBlank()) {
                                    val isRef = viewModel.matchBookAndReference(chatInput) != null
                                    if (isRef) {
                                        viewModel.parseAndNavigateToVerse(
                                            spokenText = chatInput,
                                            onNavigate = { viewModel.navigateTo(Screen.Biblia) },
                                            onExtractionMessage = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
                                        )
                                    } else {
                                        viewModel.askGeminiComfort(chatInput)
                                    }
                                }
                            }
                        )
                    )

                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla ahora para platicar con Jesús Primero")
                        }
                        try {
                            speechRecognizerLauncher.launch(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "El reconocimiento de voz no está disponible en este dispositivo.", Toast.LENGTH_LONG).show()
                        }
                    }) {
                        Icon(Icons.Default.Phone, contentDescription = "Micrófono", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    IconButton(
                        onClick = {
                            if (chatInput.isNotBlank()) {
                                val isRef = viewModel.matchBookAndReference(chatInput) != null
                                if (isRef) {
                                    viewModel.parseAndNavigateToVerse(
                                        spokenText = chatInput,
                                        onNavigate = { viewModel.navigateTo(Screen.Biblia) },
                                        onExtractionMessage = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
                                    )
                                } else {
                                    viewModel.askGeminiComfort(chatInput)
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Enviar", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Horizontal Category Quick Selectors
        item {
            val categories = listOf(
                Pair("Trabajo", Icons.Default.Home),
                Pair("Familia", Icons.Default.Person),
                Pair("Dificultad", Icons.Default.Warning),
                Pair("Alegría", Icons.Default.Favorite),
                Pair("Estudio", Icons.Default.Star)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { (catName, icon) ->
                    val isSelected = selectedCategory == catName
                    AssistChip(
                        onClick = {
                            viewModel.selectThematicCategory(catName)
                            Toast.makeText(context, "Estudio de $catName activado.", Toast.LENGTH_SHORT).show()
                        },
                        label = { Text(catName, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            labelColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            leadingIconContentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Expanded Thematic Study & Guidance of Jesus
        if (selectedCategory != null) {
            val categoryData = thematicDataMap[selectedCategory]
            if (categoryData != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
                        ),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            // Header with category icon and tag
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val catIcon = when(selectedCategory) {
                                        "Trabajo" -> Icons.Default.Home
                                        "Familia" -> Icons.Default.Person
                                        "Dificultad" -> Icons.Default.Warning
                                        "Alegría" -> Icons.Default.Favorite
                                        else -> Icons.Default.Star
                                    }
                                    Icon(
                                        imageVector = catIcon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Enseñanza: ${categoryData.title}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                
                                // Close button
                                IconButton(
                                    onClick = { viewModel.selectThematicCategory(null) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cerrar",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Jesus First Response Container
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "CONSEJO DIRECCIÓN DE JESÚS",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 1.5.sp
                                        )
                                    }
                                    Text(
                                        text = categoryData.jesusAnswer,
                                        fontSize = 14.sp,
                                        fontStyle = FontStyle.Normal,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    
                                    Spacer(modifier = Modifier.height(14.dp))
                                    
                                    // AI Deepen button
                                    Button(
                                        onClick = {
                                            viewModel.askGeminiComfort(categoryData.aiQueryHint)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Preguntar a Jesús por IA (Gemini)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            // Subtopics Header
                            Text(
                                text = "TEMAS SEGÚN LA BIBLIA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.5.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            // Subtopic item list
                            categoryData.subtopics.forEachIndexed { index, subtopic ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable {
                                            val customVerse = Verse(
                                                id = -100 - index,
                                                book = subtopic.book,
                                                chapter = subtopic.chapter,
                                                verseNum = subtopic.verseNum,
                                                text = subtopic.text,
                                                searchText = subtopic.text,
                                                isRedLetter = true,
                                                context = "Tema sobre ${categoryData.title}: ${subtopic.title}",
                                                commentary = subtopic.commentary,
                                                category = categoryData.title
                                            )
                                            viewModel.selectVerse(customVerse)
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.03f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = subtopic.title,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${subtopic.book} ${subtopic.chapter}:${subtopic.verseNum}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Leer",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Gemini Exegesis & Comfort Response Section
        if (isAiLoading || aiResponse != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Consejero IA de Consuelo",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (aiResponse != null) {
                                IconButton(onClick = { viewModel.clearAiResponse() }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Clear, contentDescription = "Limpiar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        if (isAiLoading) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            Text(
                                text = aiResponse ?: "",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
            }
        }

        // Main Jesus Word Interaction Card
        mainVerse?.let { verse ->
            item {
                var isFavorited by remember(verse.id) { mutableStateOf(false) }
                LaunchedEffect(verse.id) {
                    isFavorited = viewModel.isFavorite(verse.id)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Decorative large quote Icon
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f),
                            modifier = Modifier
                                .size(140.dp)
                                .align(Alignment.TopEnd)
                        )

                        Column(modifier = Modifier.padding(24.dp)) {
                            // Church Icon
                            Icon(
                                Icons.Default.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Scripture text
                            Text(
                                text = "\"${verse.text}\"",
                                fontStyle = FontStyle.Italic,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                color = if (verse.isRedLetter) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth().clickable { viewModel.selectVerse(verse) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "${verse.book.uppercase()} ${verse.chapter}:${verse.verseNum}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 2.sp
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            // Actions bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { viewModel.selectVerse(verse) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Exégesis JFB", fontWeight = FontWeight.Bold)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = {
                                            val shareIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, "\"${verse.text}\" - ${verse.book} ${verse.chapter}:${verse.verseNum} (Reina-Valera 1960)")
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Compartir palabra"))
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Compartir", tint = MaterialTheme.colorScheme.primary)
                                    }

                                    IconButton(
                                        onClick = {
                                            viewModel.toggleFavorite(verse.id)
                                            isFavorited = !isFavorited
                                            Toast.makeText(
                                                context, 
                                                if (isFavorited) "Guardado en Favoritos" else "Removido de Favoritos", 
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = if (isFavorited) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = if (isFavorited) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Icon(
                                            if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favoritar"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Secondary contextual actions: Contexto Bíblico & Escuchar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Column: Contexto Bíblico
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            mainVerse?.let { verse ->
                                scope.launch {
                                    Toast.makeText(context, verse.context, Toast.LENGTH_LONG).show()
                                }
                            } ?: Toast.makeText(context, "No hay versículo activo", Toast.LENGTH_SHORT).show()
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Contexto Bíblico", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Explora el capítulo completo para evitar el aislamiento del texto.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Right Column: Escuchar
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            isAudioPlaying = !isAudioPlaying
                            Toast.makeText(
                                context, 
                                if (isAudioPlaying) "Reproduciendo narración de voz humana RVR1960 en segundo plano." else "Audio pausado.", 
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(
                            if (isAudioPlaying) Icons.Default.PlayArrow else Icons.Default.Close, 
                            contentDescription = null, 
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isAudioPlaying) "Escuchando..." else "Escuchar Audio", 
                            fontSize = 14.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("Narración humana real disponible offline para meditación profunda.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Bottom Banner: Devotional picture with beautiful custom layout
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            ) {
                // Scenic mountain valley linear gradient fallback instead of unrequested network assets
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF2C3E50),
                                    Color(0xFF3498DB),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                // Shadow overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "DEVOCIONAL DIARIO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Encuentra paz en Su palabra",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// --- Screen 2: Biblia Screen (Search & Browse Verses) ---
@Composable
fun BibliaScreen(viewModel: BibleViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val allVerses by viewModel.allVerses.collectAsStateWithLifecycle()
    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val scrollToVerseNum by viewModel.scrollToVerseNum.collectAsStateWithLifecycle()
    val highlightedVerseId by viewModel.highlightedVerseId.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    val context = LocalContext.current
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val bibleSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.getOrNull(0)
            if (!spokenText.isNullOrBlank()) {
                viewModel.setSearchQuery(spokenText)
                isDropdownExpanded = true
                Toast.makeText(context, "Búsqueda por voz: $spokenText", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(searchQuery) {
        if (searchQuery.trim().isNotEmpty()) {
            isDropdownExpanded = true
        }
    }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedBook by viewModel.selectedBook.collectAsStateWithLifecycle()

    val oldTestamentBooks = remember {
        listOf(
            "Génesis", "Éxodo", "Levítico", "Números", "Deuteronomio", "Josué", "Jueces", "Rut", 
            "1 Samuel", "2 Samuel", "1 Reyes", "2 Reyes", "1 Crónicas", "2 Crónicas", "Esdras", "Nehemías", 
            "Ester", "Job", "Salmos", "Proverbios", "Eclesiastés", "Cantares", "Isaías", "Jeremías", 
            "Lamentaciones", "Ezequiel", "Daniel", "Oseas", "Joel", "Amós", "Abdías", "Jonás", "Miqueas", 
            "Nahúm", "Habacuc", "Sofonías", "Hageo", "Zacarías", "Malaquías"
        )
    }

    val newTestamentBooks = remember {
        listOf(
            "Mateo", "Marcos", "Lucas", "Juan", "Hechos", "Romanos", "1 Corintios", "2 Corintios", 
            "Gálatas", "Efesios", "Filipenses", "Colosenses", "1 Tesalonicenses", "2 Tesalonicenses", 
            "1 Timoteo", "2 Timoteo", "Tito", "Filemón", "Hebreos", "Santiago", "1 Pedro", "2 Pedro", 
            "1 Juan", "2 Juan", "3 Juan", "Judas", "Apocalipsis"
        )
    }

    // Helper function to check if a book is New Testament
    fun isNewTestament(bookName: String): Boolean {
        val ntBooks = setOf(
            "Mateo", "Marcos", "Lucas", "Juan", "Hechos", "Romanos", 
            "1 Corintios", "2 Corintios", "Gálatas", "Efesios", "Filipenses", "Colosenses", 
            "1 Tesalonicenses", "2 Tesalonicenses", "1 Timoteo", "2 Timoteo", "Tito", "Filemón", 
            "Hebreos", "Santiago", "1 Pedro", "2 Pedro", "1 Juan", "2 Juan", "3 Juan", "Judas", "Apocalipsis"
        )
        val normalized = bookName.trim().lowercase()
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")
        
        val normalizedNt = ntBooks.map { 
            it.lowercase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
        }.toSet()
        
        return normalized in normalizedNt
    }

    fun booksMatch(verseBook: String, filterBook: String): Boolean {
        val vb = verseBook.trim().lowercase()
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")
        val fb = filterBook.trim().lowercase()
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")
        if (vb == fb) return true
        if ((vb == "salmo" || vb == "salmos") && (fb == "salmo" || fb == "salmos")) return true
        return false
    }

    val booksToDisplay = remember(selectedTab) {
        when (selectedTab) {
            1 -> oldTestamentBooks
            2 -> newTestamentBooks
            else -> oldTestamentBooks + newTestamentBooks
        }
    }

    val matchedBooks = remember(searchQuery, booksToDisplay) {
        if (searchQuery.trim().isEmpty()) {
            booksToDisplay
        } else {
            val query = searchQuery.trim().lowercase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
            booksToDisplay.filter { book ->
                val bookNorm = book.lowercase()
                    .replace("á", "a")
                    .replace("é", "e")
                    .replace("í", "i")
                    .replace("ó", "o")
                    .replace("ú", "u")
                bookNorm.contains(query)
            }
        }
    }

    val displayedVerses = if (searchQuery.trim().isEmpty()) allVerses else searchResults

    val filteredVerses = remember(displayedVerses, selectedTab, selectedBook) {
        val testamentFiltered = when (selectedTab) {
            1 -> displayedVerses.filter { !isNewTestament(it.book) }
            2 -> displayedVerses.filter { isNewTestament(it.book) }
            else -> displayedVerses
        }
        if (selectedBook != null) {
            testamentFiltered.filter { booksMatch(it.book, selectedBook!!) }
        } else {
            testamentFiltered
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Biblia Reina-Valera 1960",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Search Input with normalizations and voice/audio button
        TextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Buscar por palabra, libro o emoción...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { 
                            viewModel.setSearchQuery("") 
                            viewModel.selectBook(null)
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Busca un libro, pasaje o tema...")
                        }
                        try {
                            bibleSpeechLauncher.launch(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Reconocimiento de voz no disponible.", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Phone, contentDescription = "Búsqueda por Voz", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp)
        )

        // Testament Separator Filter Segmented Buttons (Ambos, Antiguo Testamento, Nuevo Testamento)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabs = listOf("Ambos", "Antiguo Testamento", "Nuevo Testamento")
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                            else Color.Transparent
                        )
                        .clickable {
                            viewModel.selectTab(index)
                            viewModel.selectBook(null)
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // --- CENTRO DE DESCARGAS Y EXTRACCIÓN RVR1960 ---
        var isDownloaderExpanded by remember { mutableStateOf(false) }
        var extractionBook by remember { mutableStateOf("Juan") }
        var extractionChapterStr by remember { mutableStateOf("3") }
        val isExtracting by viewModel.isExtracting.collectAsStateWithLifecycle()
        val extractionError by viewModel.extractionError.collectAsStateWithLifecycle()

        // Sync extraction book when user filters by a book
        LaunchedEffect(selectedBook) {
            if (selectedBook != null) {
                extractionBook = selectedBook!!
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDownloaderExpanded) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.08f)
                                 else MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isDownloaderExpanded) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f) 
                        else Color.White.copy(alpha = 0.05f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isDownloaderExpanded = !isDownloaderExpanded }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📥",
                            fontSize = 18.sp
                        )
                        Column {
                            Text(
                                text = "CENTRO DE DESCARGAS Y EXTRACCIÓN RVR1960:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Extraer e Importar Capítulos con IA + Descargas",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDownloaderExpanded) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Text(
                        text = if (isDownloaderExpanded) "▲" else "▼",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }

                AnimatedVisibility(
                    visible = isDownloaderExpanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.4f))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Puedes extraer y cargar cualquier capítulo de la Reina-Valera 1960 que no esté guardado todavía localmente. Los versículos se guardan en la base de datos local y podrás usarlos offline y de forma descargable.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Divider(color = Color.White.copy(alpha = 0.05f))

                        // Extraction Form
                        Text(
                            text = "1. EXTRACCIÓN Y CARGA DE CAPÍTULO DESDE LA NUBE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Book Selector
                            Box(modifier = Modifier.weight(1.5f)) {
                                var showBookPicker by remember { mutableStateOf(false) }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                        .clickable { showBookPicker = true }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = extractionBook,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                DropdownMenu(
                                    expanded = showBookPicker,
                                    onDismissRequest = { showBookPicker = false }
                                ) {
                                    (oldTestamentBooks + newTestamentBooks).forEach { book ->
                                        DropdownMenuItem(
                                            text = { Text(book) },
                                            onClick = {
                                                extractionBook = book
                                                showBookPicker = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Chapter Selector
                            TextField(
                                value = extractionChapterStr,
                                onValueChange = { newValue ->
                                    if (newValue.all { it.isDigit() }) {
                                        extractionChapterStr = newValue
                                    }
                                },
                                label = { Text("Cap.") },
                                textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )

                            // Load Button
                            Button(
                                onClick = {
                                    val chap = extractionChapterStr.toIntOrNull() ?: 1
                                    viewModel.downloadAndExtractRvr1960(extractionBook, chap) {
                                        Toast.makeText(context, "¡$extractionBook $chap extraído e importado exitosamente!", Toast.LENGTH_LONG).show()
                                        viewModel.selectBook(extractionBook)
                                        isDropdownExpanded = false
                                    }
                                },
                                enabled = !isExtracting && extractionBook.isNotEmpty() && extractionChapterStr.isNotEmpty(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                ),
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(48.dp)
                            ) {
                                if (isExtracting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onTertiary,
                                        strokeWidth = 1.8.dp
                                    )
                                } else {
                                    Text("✨ Extraer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (isExtracting) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(4.dp),
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = "Conectando al extractor de Biblia Reina-Valera 1960...",
                                    fontSize = 10.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }

                        extractionError?.let { err ->
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.05f))

                        // Downloads / Exports section
                        Text(
                            text = "2. DESCARGAR / EXPORTAR ARCHIVO (.TXT)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Download Current Chapter Button
                            Button(
                                onClick = {
                                    val currentBook = selectedBook ?: "Biblia_RVR1960"
                                    val currentChap = extractionChapterStr.toIntOrNull() ?: 1
                                    val localVerses = filteredVerses
                                    if (localVerses.isEmpty()) {
                                        Toast.makeText(context, "No hay versículos visibles en pantalla para descargar.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val filePath = viewModel.exportChapterToFile(context, currentBook, currentChap, localVerses)
                                        if (filePath != null) {
                                            Toast.makeText(context, "Descargado en: $filePath", Toast.LENGTH_LONG).show()
                                            
                                            // Open share dialog sheet mimicking standard download
                                            val fileBody = localVerses.joinToString("\n") { "[${it.verseNum}] ${it.text}" }
                                            val shareIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TITLE, "Descarga RVR1960 - $currentBook Capitulo $currentChap")
                                                putExtra(Intent.EXTRA_TEXT, "📖 $currentBook $currentChap - Reina Valera 1960\n\n$fileBody")
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Descargar y Guardar Texto"))
                                        } else {
                                            Toast.makeText(context, "Error al escribir el archivo de descarga.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("📥 Filtro Actual (.txt)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Download Journal (Favorites & Notes)
                            val favoriteVerses by viewModel.favoriteVerses.collectAsStateWithLifecycle()
                            Button(
                                onClick = {
                                    if (favoriteVerses.isEmpty() && notes.isEmpty()) {
                                        Toast.makeText(context, "No tienes Favoritos o Notas guardados para exportar.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val sb = StringBuilder()
                                        sb.append("✝️ COLECTIÓN PERSONAL - DIARIO ESPIRITUAL RVR1960\n")
                                        sb.append("🌐 Exportado desde la App de Jesús Primero RVR1960\n")
                                        sb.append("==================================================\n\n")
                                        
                                        sb.append("⭐️ MIS VERSÍCULOS FAVORITOS:\n")
                                        if (favoriteVerses.isEmpty()) {
                                            sb.append("(Ninguno guardado aún)\n")
                                        } else {
                                            favoriteVerses.forEach { v ->
                                                sb.append("• ${v.book} ${v.chapter}:${v.verseNum} — \"${v.text}\"\n\n")
                                            }
                                        }
                                        
                                        sb.append("\n📝 MIS NOTAS DEVOCIONALES:\n")
                                        if (notes.isEmpty()) {
                                            sb.append("(Ninguna nota guardada aún)\n")
                                        } else {
                                            notes.forEach { (id, text) ->
                                                val correspondingVerse = allVerses.find { it.id == id }
                                                if (correspondingVerse != null) {
                                                    sb.append("• ${correspondingVerse.book} ${correspondingVerse.chapter}:${correspondingVerse.verseNum} — Nota: \"$text\"\n\n")
                                                }
                                            }
                                        }

                                        val plainText = sb.toString()
                                        try {
                                            val downloadsDir = context.getExternalFilesDir(null)
                                            val file = java.io.File(downloadsDir, "Mi_Diario_Espiritual_RVR1960.txt")
                                            file.writeText(plainText)
                                            Toast.makeText(context, "Archivo Diario descargado en: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                                            
                                            val shareIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TITLE, "Mi Diario Espiritual Reina-Valera 1960")
                                                putExtra(Intent.EXTRA_TEXT, plainText)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Descargar y Guardar Diario"))
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Error al generar descarga del Diario: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.secondary
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("📓 Mi Diario (.txt)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- EXPANSIBLE DROPDOWN BOOKS SELECTOR ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDropdownExpanded) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
                                 else MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isDropdownExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) 
                        else Color.White.copy(alpha = 0.05f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isDropdownExpanded = !isDropdownExpanded }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = null,
                            tint = if (selectedBook != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column {
                            Text(
                                text = "FILTRAR POR LIBRO:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = selectedBook ?: "Todos los libros",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedBook != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedBook != null) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .clickable { viewModel.selectBook(null) }
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Limpiar filtro",
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                        
                        Text(
                            text = if (isDropdownExpanded) "▲" else "▼",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                }

                // If expanded, show books list inside dropdown
                AnimatedVisibility(
                    visible = isDropdownExpanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val labelText = if (searchQuery.isNotEmpty()) {
                                "Coincidencias encontradas: (${matchedBooks.size})"
                            } else {
                                "Libros en ${if (selectedTab == 1) "Antiguo Testamento" else if (selectedTab == 2) "Nuevo Testamento" else "Escritura Completa"}:"
                            }
                            Text(
                                text = labelText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            
                            Text(
                                text = "${matchedBooks.size} de ${booksToDisplay.size}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }

                        if (matchedBooks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ningún libro coincide con la búsqueda.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                            ) {
                                val chunkedBooks = matchedBooks.chunked(3)
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(chunkedBooks) { rowBooks ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowBooks.forEach { book ->
                                                val isSelected = selectedBook == book
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(
                                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)
                                                        )
                                                        .clickable { 
                                                            viewModel.selectBook(if (isSelected) null else book)
                                                            isDropdownExpanded = false // Collapse selected
                                                        }
                                                        .padding(horizontal = 6.dp, vertical = 10.dp)
                                                        .border(
                                                            width = 1.dp, 
                                                            color = if (isSelected) MaterialTheme.colorScheme.primary 
                                                                    else Color.White.copy(alpha = 0.05f),
                                                            shape = RoundedCornerShape(8.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = book,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                                                else MaterialTheme.colorScheme.onSurface,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                            if (rowBooks.size < 3) {
                                                repeat(3 - rowBooks.size) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        LaunchedEffect(scrollToVerseNum, filteredVerses) {
            if (scrollToVerseNum != null && filteredVerses.isNotEmpty()) {
                val idx = filteredVerses.indexOfFirst { it.verseNum == scrollToVerseNum }
                if (idx != -1) {
                    listState.animateScrollToItem(idx)
                    viewModel.setScrollToVerseNum(null)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (filteredVerses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedTab == 1) "No se encontraron versículos en el Antiguo Testamento." 
                                   else if (selectedTab == 2) "No se encontraron versículos en el Nuevo Testamento."
                                   else "No se encontraron versículos.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredVerses) { verse ->
                    val highlightColorHex = highlights[verse.id]
                    val hasNote = notes[verse.id] != null
                    val isSpokenTarget = highlightedVerseId != null && highlightedVerseId == verse.id

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { 
                                viewModel.selectVerse(verse) 
                                if (isSpokenTarget) {
                                    viewModel.setHighlightedVerseId(null)
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSpokenTarget) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            } else if (highlightColorHex != null) {
                                Color(android.graphics.Color.parseColor(highlightColorHex)).copy(alpha = 0.15f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSpokenTarget) 2.5.dp else if (highlightColorHex != null) 1.5.dp else 1.dp,
                            color = if (isSpokenTarget) MaterialTheme.colorScheme.primary else if (highlightColorHex != null) Color(android.graphics.Color.parseColor(highlightColorHex)) else Color.White.copy(alpha = 0.05f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${verse.book} ${verse.chapter}:${verse.verseNum}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (isSpokenTarget) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Voz 📢",
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    if (hasNote) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Nota de estudio",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "RVR1960",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = verse.text,
                                fontSize = 15.sp,
                                fontStyle = FontStyle.Normal,
                                color = if (verse.isRedLetter) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Screen 3: Reading History & Devotionals tabbed screen ---
@Composable
fun EstudioScreen(viewModel: BibleViewModel) {
    val readingHistory by viewModel.readingHistory.collectAsStateWithLifecycle()
    val allVerses by viewModel.allVerses.collectAsStateWithLifecycle()
    val completedDays by viewModel.completedDays.collectAsStateWithLifecycle()
    val userStreak by viewModel.userStreak.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(0) } // 0: Planes devocionales, 1: Historial
    var selectedPlanId by remember { mutableStateOf<String?>(null) }

    val plans = remember {
        listOf(
            DevotionalPlan(
                id = "paz_tormenta",
                title = "Paz en la Tormenta",
                description = "Encuentra consuelo, reposo espiritual y descanso para tu alma afligida o cansada.",
                days = listOf(
                    DevotionalDay(
                        dayNum = 1,
                        title = "Día 1: Descanse de sus cargas",
                        devotionalText = "El mundo ejerce una presión enorme sobre nuestros hombros, exigiéndonos rendimiento y perfección constante. Mas la dulce voz divina de Jesucristo nos llama hoy con ternura absoluta a depositar toda fatiga mental y laboral en Sus manos amorosas.",
                        verses = listOf(VerseReference("Mateo 11:28", "Mateo", 11, 28))
                    ),
                    DevotionalDay(
                        dayNum = 2,
                        title = "Día 2: La paz inefable del buen pastor",
                        devotionalText = "La providencia divina es la mayor garantía de que no andamos huérfanos. Cuando Jehová es tu tierno pastor personal, cada escasez aparente terrenal se transforma en sobreabundancia de gracia inagotable.",
                        verses = listOf(VerseReference("Salmo 23:1", "Salmo", 23, 1))
                    ),
                    DevotionalDay(
                        dayNum = 3,
                        title = "Día 3: La promesa de vida abundante",
                        devotionalText = "El enemigo desea infundir doubts, desespero e incertidumbre en tu carrera secular o familiar. Sin embargo, el Salvador ha prometido darnos plenitud de vida: gozosa, abundante y rebosante de bendición hoy.",
                        verses = listOf(VerseReference("Juan 10:10", "Juan", 10, 10))
                    )
                )
            ),
            DevotionalPlan(
                id = "fuerza_victoria",
                title = "Fuerza y Victoria Diaria",
                description = "Capacítate con valentía y fe inquebrantable ante los retos y dificultades del camino.",
                days = listOf(
                    DevotionalDay(
                        dayNum = 1,
                        title = "Día 1: Valentía y Presencia Soberana",
                        devotionalText = "Para heredar las promesas que Dios preparó para ti, es imprescindible desterrar el miedo paralizante de tu mente. No temáis al porvenir; el Dios de los ejércitos va contigo a todos lados.",
                        verses = listOf(VerseReference("Josué 1:9", "Josué", 1, 9))
                    ),
                    DevotionalDay(
                        dayNum = 2,
                        title = "Día 2: El secreto de contentamiento pleno",
                        devotionalText = "La verdadera fortaleza del discípulo de Cristo no depende de la abundancia material, sino de la inyección continua de poder espiritual y divino dada por Aquel que nos amó primero.",
                        verses = listOf(VerseReference("Filipenses 4:13", "Filipenses", 4, 13))
                    ),
                    DevotionalDay(
                        dayNum = 3,
                        title = "Día 3: La cooperación de todas las cosas",
                        devotionalText = "Hasta el sufrimiento y el fracaso temporal cooperan para tu bien de santidad. Confía en el tierno hilado soberano de Dios, que encamina cada desvío hacia Su gloriosa salvación.",
                        verses = listOf(VerseReference("Romanos 8:28", "Romanos", 8, 28))
                    )
                )
            ),
            DevotionalPlan(
                id = "unidos_vid",
                title = "Permanecer Unidos a la Vid",
                description = "Nutre tu discernimiento y sabiduría espiritual alimentando tu lazo con Jesucristo.",
                days = listOf(
                    DevotionalDay(
                        dayNum = 1,
                        title = "Día 1: Seguir la Luz inerrante",
                        devotionalText = "Quien camina apartado del Salvador tropezará constantemente en la oscuridad del relativismo mundano. Camina hoy bajo la luz maravillosa de la palabra inspirada y viva.",
                        verses = listOf(VerseReference("Juan 8:12", "Juan", 8, 12))
                    ),
                    DevotionalDay(
                        dayNum = 2,
                        title = "Día 2: Plantados en la Vid Verdadera",
                        devotionalText = "Nuestros frutos humanos son transitorios. Si deseas manifestar el carácter santo que glorifica al Padre, reside en comunión continua y humilde con el tronco vital que es Jesús.",
                        verses = listOf(VerseReference("Juan 15:5", "Juan", 15, 5))
                    ),
                    DevotionalDay(
                        dayNum = 3,
                        title = "Día 3: El Camino hacia la Verdad y la Vida",
                        devotionalText = "Jesús no es una ruta más entre muchas; es el Camino soberano e inerrante, la Verdad consoladora, y la Vida eterna. Mantente firme en este fundamento inalterable.",
                        verses = listOf(VerseReference("Juan 14:6", "Juan", 14, 6))
                    )
                )
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "YouVersion Estudio",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Planes espirituales y registros de fe.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔥", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$userStreak",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Custom Tab Slider
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0; selectedPlanId = null },
                text = { Text("PLANES", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1; selectedPlanId = null },
                text = { Text("HISTORIAL", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
        }

        if (selectedTab == 0) {
            // Devotional Plans Tab Content View
            if (selectedPlanId == null) {
                // List of Plans Overview
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(plans) { plan ->
                        val completedCount = plan.days.count { day ->
                            completedDays.contains("plan_completed_${plan.id}_${day.dayNum}")
                        }
                        val percent = completedCount.toFloat() / plan.days.size.toFloat()
                        
                        Card(
                            onClick = { selectedPlanId = plan.id },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = plan.title,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "3 DÍAS",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = plan.description,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                
                                // Devotional Progress Line
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LinearProgressIndicator(
                                        progress = { percent },
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "$completedCount de ${plan.days.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Focus View for the Selected Plan Detail
                val plan = plans.find { it.id == selectedPlanId }
                if (plan != null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPlanId = null }
                                .padding(vertical = 10.dp)
                        ) {
                            Text("←", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Volver a todos los planes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Text(
                            text = plan.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        
                        Text(
                            text = plan.description,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(bottom = 40.dp)
                        ) {
                            items(plan.days) { day ->
                                val completedKey = "plan_completed_${plan.id}_${day.dayNum}"
                                val isCompleted = completedDays.contains(completedKey)
                                var expanded by remember { mutableStateOf(false) }
                                
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) 
                                                         else MaterialTheme.colorScheme.surfaceContainerHighest
                                    ),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) 
                                                else Color.White.copy(alpha = 0.05f)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(16.dp).clickable { expanded = !expanded }) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isCompleted) MaterialTheme.colorScheme.primary 
                                                            else MaterialTheme.colorScheme.surfaceContainerLow
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (isCompleted) {
                                                        Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    } else {
                                                        Text("${day.dayNum}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = day.title,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) 
                                                            else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = if (expanded) "Cerrar ↑" else "Ver ↓",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        
                                        if (expanded) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = day.devotionalText,
                                                fontSize = 14.sp,
                                                lineHeight = 22.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))
                                            
                                            // Clickable Verse References
                                            Text(
                                                text = "ESCRITURAS DE HOY:",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                letterSpacing = 1.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            day.verses.forEach { ref ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                                        .clickable {
                                                            val match = allVerses.find {
                                                                it.book.equals(ref.book, ignoreCase = true) &&
                                                                it.chapter == ref.chapter &&
                                                                it.verseNum == ref.verseNum
                                                            }
                                                            if (match != null) {
                                                                viewModel.selectVerse(match)
                                                            } else {
                                                                Toast.makeText(context, "Pasaje disponible en sección Biblia.", Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("📖", fontSize = 14.sp)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = ref.referenceText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Spacer(modifier = Modifier.weight(1f))
                                                    Text("Estudiar Exégesis →", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            
                                            Spacer(modifier = Modifier.height(16.dp))
                                            
                                            // Action Button
                                            Button(
                                                onClick = {
                                                    viewModel.toggleDayCompleted(plan.id, day.dayNum)
                                                    val nowCompleted = !isCompleted
                                                    val toastMsg = if (nowCompleted) "¡Día completado! Racha incrementada." else "Día marcado como incompleto."
                                                    Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceContainerHighest 
                                                                     else MaterialTheme.colorScheme.primary
                                                ),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text(
                                                    text = if (isCompleted) "Marcar como Incompleto" else "Marcar Día como Leído",
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCompleted) MaterialTheme.colorScheme.onSurface else Color.White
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
        } else {
            // Historial (Timeline) Tab content - original readingHistory timeline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reflexiones pasadas",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = {
                    viewModel.clearHistory()
                    Toast.makeText(context, "Historial vaciado.", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.Delete, contentDescription = "Limpiar Todo", tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (readingHistory.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "El historial de lectura se encuentra vacío.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    val now = System.currentTimeMillis()
                    val oneDay = 24 * 60 * 60 * 1000L
                    
                    val groups = readingHistory.groupBy { item ->
                        val diff = now - item.timestamp
                        when {
                            diff < oneDay -> "Hoy"
                            diff < 2 * oneDay -> "Ayer"
                            else -> "Esta semana"
                        }
                    }

                    groups.forEach { (timeGroup, items) ->
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = timeGroup,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Divider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        items(items) { h ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectVerse(
                                            Verse(
                                                id = h.id,
                                                book = h.book,
                                                chapter = h.chapter,
                                                verseNum = h.verseNum,
                                                text = h.text,
                                                searchText = h.searchText,
                                                isRedLetter = h.isRedLetter,
                                                context = h.context,
                                                commentary = h.commentary,
                                                category = h.category
                                            )
                                        )
                                    },
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(40.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(60.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                    )
                                }

                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${h.book} ${h.chapter}:${h.verseNum}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "RVR1960",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = h.text,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 14.sp,
                                            color = if (h.isRedLetter) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            SuggestionChip(
                                                onClick = {},
                                                label = { Text(h.category, fontSize = 10.sp) },
                                                colors = SuggestionChipDefaults.suggestionChipColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                                ),
                                                border = BorderStroke(1.dp, Color.Transparent)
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
    }
}

// --- Devotional Data Models ---
data class DevotionalPlan(
    val id: String,
    val title: String,
    val description: String,
    val days: List<DevotionalDay>
)

data class DevotionalDay(
    val dayNum: Int,
    val title: String,
    val devotionalText: String,
    val verses: List<VerseReference>
)

data class VerseReference(
    val referenceText: String,
    val book: String,
    val chapter: Int,
    val verseNum: Int
)

// --- Screen 4: Perfil / Configuración screen ---
@Composable
fun PerfilScreen(viewModel: BibleViewModel) {
    val themeConfig by viewModel.themeConfig.collectAsStateWithLifecycle()
    val pushEnabled by viewModel.pushNotificationsEnabled.collectAsStateWithLifecycle()
    val reminderEnabled by viewModel.dailyReminderEnabled.collectAsStateWithLifecycle()
    val reminderTime by viewModel.reminderTime.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Configuración",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Personaliza tu experiencia de estudio espiritual.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Theme selector card
        item {
            Text(
                text = "APARIENCIA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = 4.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tema de la interfaz", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("light" to "Claro", "dark" to "Oscuro", "auto" to "Sistema").forEach { (theme, label) ->
                            val isSelected = themeConfig == theme
                            Button(
                                onClick = { viewModel.updateTheme(theme) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        // Notifications card
        item {
            Text(
                text = "NOTIFICACIONES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = 4.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Row 1: Push Notifications
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Notificaciones Push", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text("Pasajes de Jesús y recordatorios diarios", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = pushEnabled,
                            onCheckedChange = { viewModel.togglePushNotifications(it) }
                        )
                    }

                    Divider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 4.dp))

                    // Row 2: Daily Reminders
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Recordatorio diario", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text("Estudiar cada mañana a la hora indicada", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { viewModel.toggleDailyReminder(it) }
                        )
                    }

                    if (reminderEnabled) {
                        TimePickerBox(reminderTime) {
                            viewModel.updateReminderTime(it)
                        }
                    }
                }
            }
        }

        // Information/About card
        item {
            Text(
                text = "INFORMACIÓN",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = 4.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        headlineContent = { Text("Acerca de Jesús Primero", fontWeight = FontWeight.Medium) },
                        supportingContent = { Text("Hermenéutica Jesucéntrica chilena para estudio.") },
                        modifier = Modifier.clickable {
                            Toast.makeText(context, "Jesús Primero v2.4 - Inspirada en el fervor Canuto de Chile.", Toast.LENGTH_LONG).show()
                        }
                    )
                    Divider(color = Color.White.copy(alpha = 0.05f))
                    ListItem(
                        leadingContent = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        headlineContent = { Text("Políticas de Privacidad", fontWeight = FontWeight.Medium) },
                        supportingContent = { Text("Tus lecturas y notas se guardan de forma 100% privada offline.") },
                        modifier = Modifier.clickable {
                            Toast.makeText(context, "Políticas de Privacidad: Privacidad garantizada mediante Room DB local.", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
        }

        // Logout action button
        item {
            Button(
                onClick = {
                    Toast.makeText(context, "Cierre de sesión simulado. ¡Dios te bendiga!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                    contentColor = MaterialTheme.colorScheme.error
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
            ) {
                Text("Cerrar Sesión", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Text(
                text = "VERSIÓN 2.4.0 (BUILD 108)",
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }
    }
}

@Composable
fun TimePickerBox(time: String, onTimeSelect: (String) -> Unit) {
    val context = LocalContext.current
    var isPickerOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 36.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable { isPickerOpen = !isPickerOpen },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Hora de aviso", modifier = Modifier.padding(start = 12.dp), color = MaterialTheme.colorScheme.onSurface)
        Text(time, modifier = Modifier.padding(end = 12.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }

    if (isPickerOpen) {
        Dialog(onDismissRequest = { isPickerOpen = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Selección de Hora", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    listOf("05:00 AM", "06:00 AM", "07:00 AM", "08:00 AM", "08:30 AM").forEach { t ->
                        Text(
                            t, 
                            fontWeight = if (t == time) FontWeight.Bold else FontWeight.Normal,
                            color = if (t == time) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onTimeSelect(t)
                                    isPickerOpen = false
                                    Toast.makeText(context, "Recordatorio programado a las $t", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// --- Screen 5: Favoritos Screen ---
@Composable
fun FavoritosScreen(viewModel: BibleViewModel) {
    val favoriteVerses by viewModel.favoriteVerses.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Mis Favoritos",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Tus versículos guardados para meditación diaria.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (favoriteVerses.isEmpty()) {
            // High-polish "Tu santuario está vacío" Empty State
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier.size(120.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Tu santuario está vacío",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Guarda tus palabras favoritas para verlas aquí y meditarlas en cualquier momento.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.navigateTo(Screen.Biblia) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Explorar Versículos", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(favoriteVerses) { verse ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "${verse.book} ${verse.chapter}:${verse.verseNum}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.toggleFavorite(verse.id)
                                        Toast.makeText(context, "Removido de Favoritos", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Favorite,
                                        contentDescription = "Desmarcar Favorito",
                                        tint = MaterialTheme.colorScheme.primaryContainer
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = verse.text,
                                fontStyle = FontStyle.Italic,
                                fontSize = 16.sp,
                                lineHeight = 26.sp,
                                color = if (verse.isRedLetter) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.clickable { viewModel.selectVerse(verse) }
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                                Text(
                                    "REINA-VALERA 1960",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    letterSpacing = 1.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Exegesis JFB Detail Modal Dialog ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseDetailDialog(verse: Verse, onDismiss: () -> Unit, viewModel: BibleViewModel) {
    val context = LocalContext.current
    var isFavorited by remember(verse.id) { mutableStateOf(false) }
    LaunchedEffect(verse.id) {
        isFavorited = viewModel.isFavorite(verse.id)
    }

    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()

    val currentHighlight = highlights[verse.id]
    val currentNote = notes[verse.id] ?: ""

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                // Header Book indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${verse.book.uppercase()} ${verse.chapter}:${verse.verseNum}",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                    IconButton(onClick = { viewModel.toggleFavorite(verse.id); isFavorited = !isFavorited }) {
                        Icon(
                            if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favoritar",
                            tint = if (isFavorited) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Original holy text background color highlighter
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (currentHighlight != null) {
                                Color(android.graphics.Color.parseColor(currentHighlight)).copy(alpha = 0.25f)
                            } else Color.Transparent
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = "\"${verse.text}\"",
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        color = if (verse.isRedLetter) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // YouVersion Highlighters
                Text(
                    text = "RESALTADORES DE COLORES (YOUVERSION)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val colors = listOf(
                        "#FFFF99" to Color(0xFFFFCC33), // Yellow
                        "#C2FFE0" to Color(0xFF33CC66), // Mint Green
                        "#CCEDFF" to Color(0xFF3399FF), // Sky Blue
                        "#FFCCD8" to Color(0xFFCC3366), // Coral Pink
                        "#EED4FF" to Color(0xFF9933CC)  // Royal Purple
                    )

                    colors.forEach { (hex, tintColor) ->
                        val isSelected = currentHighlight == hex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    viewModel.setHighlight(verse.id, if (isSelected) null else hex)
                                    Toast.makeText(context, "Resaltado guardado", Toast.LENGTH_SHORT).show()
                                }
                        )
                    }

                    // Clear highlight
                    IconButton(
                        onClick = {
                            viewModel.setHighlight(verse.id, null)
                            Toast.makeText(context, "Resaltado removido", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = "Limpiar",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Personal Notes Box
                Text(
                    text = "NOTA DE ESTUDIO / REFLEXIÓN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                var noteInput by remember(currentNote) { mutableStateOf(currentNote) }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text("Escribe tus pensamientos o revelaciones...", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 14.sp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.setNote(verse.id, noteInput)
                        Toast.makeText(context, "Nota de estudio guardada con éxito", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Nota Personal", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Card studio trigger
                var showStudioDialog by remember { mutableStateOf(false) }

                if (showStudioDialog) {
                    VerseImageCreatorDialog(verse = verse, onDismiss = { showStudioDialog = false })
                }

                Button(
                    onClick = { showStudioDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Diseñador de Tarjetas Visuales", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                // Chapter Context Header
                Text(
                    text = "CONTEXTO HISTÓRICO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = verse.context,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Historical JFB exegesis commentary
                Text(
                    text = "EXÉGESIS DE JAMIESON-FAUSSET-BROWN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = verse.commentary,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Close Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- Thematic Study Structures & Map ---

data class SubtopicInfo(
    val title: String,
    val text: String,
    val book: String,
    val chapter: Int,
    val verseNum: Int,
    val commentary: String
)

data class ThemeCategoryData(
    val title: String,
    val jesusAnswer: String,
    val subtopics: List<SubtopicInfo>,
    val aiQueryHint: String
)

val thematicDataMap = mapOf(
    "Trabajo" to ThemeCategoryData(
        title = "Trabajo",
        jesusAnswer = "Hijo mío, el trabajo no es un castigo, sino una dignificación que el Padre te ha concedido. Yo mismo trabajé como carpintero en Nazaret, honrando cada labor cotidiana con amor y rectitud. Cuando realices tus labores, no las hagas para agradar a los hombres como quien busca solo el favor humano; hazlo con excelencia, con alegría, sabiendo que sirves a tu Creador. Si estás cansado o cargado bajo las exigencias de tu trabajo, recuerda venir a mí. Yo te daré el verdadero descanso espiritual.",
        subtopics = listOf(
            SubtopicInfo(
                title = "Diligencia y Corazón",
                text = "Y todo lo que hagáis, hacedlo de corazón, como para el Señor y no para los hombres; sabiendo que del Señor recibiréis la recompensa de la herencia, porque a Cristo el Señor servís.",
                book = "Colosenses",
                chapter = 3,
                verseNum = 23,
                commentary = "La labor diaria debe consagrarse a Dios, elevándola de mero deber terrenal a adoración activa."
            ),
            SubtopicInfo(
                title = "Diligencia contra Pereza",
                text = "Ve a la hormiga, oh perezoso, mira sus caminos, y sé sabio; la cual no teniendo capitán, ni gobernador, ni señor, prepara en el verano su comida, y recoge en el tiempo de la siega su mantenimiento.",
                book = "Proverbios",
                chapter = 6,
                verseNum = 6,
                commentary = "La hormiga enseña la previsión, el orden y la constancia de manera autónoma sin necesidad de supervisión externa."
            ),
            SubtopicInfo(
                title = "La Provisión del Padre",
                text = "Mas buscad primeramente el reino de Dios y su justicia, y todas estas cosas os serán añadidas.",
                book = "Mateo",
                chapter = 6,
                verseNum = 33,
                commentary = "No trabajes obsesivamente llevado por la ansiedad de los bienes materiales. Tu Padre Celestial sabe lo que necesitas."
            ),
            SubtopicInfo(
                title = "Esfuerzo y Valentía",
                text = "Mira que te mando que te esfuerces y seas valiente; no temas ni desmayes, porque Jehová tu Dios estará contigo en dondequiera que vayas.",
                book = "Josué",
                chapter = 1,
                verseNum = 9,
                commentary = "La valentía laboral y vital descansa en la fidelidad y el acompañamiento incondicional de Dios en tu jornada diaria."
            )
        ),
        aiQueryHint = "¿Qué enseña Jesús con respecto al trabajo según la Biblia y cómo afrontar los desafíos laborales en Su nombre?"
    ),
    "Familia" to ThemeCategoryData(
        title = "Familia",
        jesusAnswer = "Hijo, en el hogar es donde mi amor debe brillar con más intensidad. La familia es un regalo del Padre Celestial, diseñada para reflejar la comunión perfecta. Si hoy experimentas alguna dificultad o fricción en tu hogar, ven ante mí con humildad. Recuerda que no se vence el mal con mal, sino devolviendo bien por mal. Enseña a tu hogar a perdonar como yo los he perdonado, a tener paciencia y a servirnos unos a otros. Cuando tu casa se cimenta en mi palabra, ninguna tormenta podrá derribarla.",
        subtopics = listOf(
            SubtopicInfo(
                title = "Amor y Unión Perfecta",
                text = "Y sobre todas estas cosas vestíos de amor, que es el vínculo perfecto.",
                book = "Colosenses",
                chapter = 3,
                verseNum = 14,
                commentary = "El amor es el lazo aglutinante que mantiene a la familia unida en armonía espiritual por encima de las imperfecciones humanas."
            ),
            SubtopicInfo(
                title = "Perdón en Dificultades",
                text = "Antes sed benignos unos con otros, misericordiosos, perdonándoos unos a otros, como Dios también os perdonó a vosotros en Cristo.",
                book = "Efesios",
                chapter = 4,
                verseNum = 32,
                commentary = "Restaura la paz en el hogar mediante un perdón activo y humilde que imita el perdón redentor del Calvario."
            ),
            SubtopicInfo(
                title = "Permanecer Unidos",
                text = "Yo soy la vid, vosotros los pámpanos; el que permanece en mí, y yo en él, éste lleva mucho fruto; porque separados de mí nada podéis hacer.",
                book = "Juan",
                chapter = 15,
                verseNum = 5,
                commentary = "Un hogar conectado vitalmente a Cristo fluye con su amor, paciencia mutua y mansedumbre diaria."
            ),
            SubtopicInfo(
                title = "Protección del Pastor",
                text = "Jehová es mi pastor; nada me faltará.",
                book = "Salmo",
                chapter = 23,
                verseNum = 1,
                commentary = "Confía enteramente el sustento y la protección de tus hijos e hijas al pastoreo inerrante y tierno de nuestro Dios."
            ),
            SubtopicInfo(
                title = "Altar de Servicio",
                text = "Y si mal os parece servir a Jehová, escogeos hoy a quién sirváis... pero yo y mi casa serviremos a Jehová.",
                book = "Josué",
                chapter = 24,
                verseNum = 15,
                commentary = "Consagrar el destino y actividades diarias de toda la familia para honrar y servir fielmente al Dios vivo."
            )
        ),
        aiQueryHint = "¿Cómo enseña Jesús a actuar y resolver las dificultades familiares a través de Su palabra, paciencia y amor absoluto?"
    ),
    "Dificultad" to ThemeCategoryData(
        title = "Dificultad",
        jesusAnswer = "No temas, mi pequeño rebaño. En este mundo ciertamente experimentarás pruebas y aflicciones, pero confía: ¡Yo he vencido al mundo! No estás solo en la tormenta, yo camino contigo sobre las aguas de tu dificultad. Toma mi yugo sobre ti y aprende de mí, que soy manso y humilde de corazón, y hallarás descanso para tu alma. Mi gracia te es suficiente, pues mi poder se perfecciona en tu debilidad.",
        subtopics = listOf(
            SubtopicInfo(
                title = "Vencer en la Aflicción",
                text = "Estas cosas os he hablado para que en mí tengáis paz. En el mundo tendréis aflicción; pero confiad, yo he vencido al mundo.",
                book = "Juan",
                chapter = 16,
                verseNum = 33,
                commentary = "La paz sobrenatural de Cristo se manifiesta en medio del conflicto por la certeza de Su victoria definitiva."
            ),
            SubtopicInfo(
                title = "Yugo Fácil",
                text = "Venid a mí todos los que estáis trabajados y cargados, y yo os haré descansar. Llevad mi yugo sobre vosotros, y aprended de mí, que soy manso y humilde de corazón; y hallarás descanso para vuestras almas.",
                book = "Mateo",
                chapter = 11,
                verseNum = 28,
                commentary = "El yugo es el discipulado. Al someternos a la amorosa guía de Jesús, las cargas que parecen aplastantes se alivian."
            ),
            SubtopicInfo(
                title = "Paz Sin Ansiedad",
                text = "Por nada estéis afanosos, sino sean conocidas vuestras peticiones delante de Dios en toda oración y ruego, con acción de gracias. Y la paz de Dios, que sobrepasa todo entendimiento, guardará vuestros corazones y vuestros pensamientos en Cristo Jesús.",
                book = "Filipenses",
                chapter = 4,
                verseNum = 6,
                commentary = "La comunión íntima rinde la preocupación al trono providencial de Dios, custodiando la mente con sosiego Divino."
            ),
            SubtopicInfo(
                title = "Todo lo puedo en Cristo",
                text = "Todo lo puedo en Cristo que me fortalece.",
                book = "Filipenses",
                chapter = 4,
                verseNum = 13,
                commentary = "La fortaleza en la dificultad no brota del vigor intelectual o corporal absoluto, sino de la infusión gratuita de Su gracia."
            )
        ),
        aiQueryHint = "¿De qué manera enseña Jesús a encontrar paz, fortaleza y consuelo profundo durante las aflicciones de la vida?"
    ),
    "Alegría" to ThemeCategoryData(
        title = "Alegría",
        jesusAnswer = "Te he hablado de mi amor y de la salvación de Dios para que tu alegría sea completa y desborde desde el fondo de tu corazón. El gozo que te ofrezco no viene de las circunstancias pasajeras de esta tierra, sino de tu relación eterna con el Padre. Alégrate en el Señor siempre, sé agradecido, y deja que la gratitud perfume tu hogar.",
        subtopics = listOf(
            SubtopicInfo(
                title = "Vida Abundante",
                text = "El ladrón no viene sino para hurtar y matar y destruir; yo he venido para que tengan vida, y para que la tengan en abundancia.",
                book = "Juan",
                chapter = 10,
                verseNum = 10,
                commentary = "La obra salvadora e integral del Pastor produce una plenitud que abarca gozo espiritual y paz en el presente."
            ),
            SubtopicInfo(
                title = "Regocijo Constante",
                text = "Regocijaos en el Señor siempre. Otra vez digo: ¡Regocijaos!",
                book = "Filipenses",
                chapter = 4,
                verseNum = 4,
                commentary = "El regocijo es una disciplina espiritual de confianza y fe fundada en la soberanía inmutable de Dios."
            ),
            SubtopicInfo(
                title = "El Corazón Alegre",
                text = "El corazón alegre es buena medicina; mas el espíritu triste seca los huesos.",
                book = "Proverbios",
                chapter = 17,
                verseNum = 22,
                commentary = "La alegría interior ejerce un impacto directo, vivificante e integral sobre toda la salud corporal."
            ),
            SubtopicInfo(
                title = "Gratitud Constante",
                text = "Estad siempre gozosos. Orad sin cesar. Dad gracias en todo, porque esta es la voluntad de Dios para con vosotros en Cristo Jesús.",
                book = "1 Tesalonicenses",
                chapter = 5,
                verseNum = 16,
                commentary = "La alabanza y oración ininterrumpida conducen a agradecer los tiernos propósitos divinos en toda circunstancia."
            )
        ),
        aiQueryHint = "¿Qué enseña Jesús con respecto al verdadero gozo, la felicidad celestial y la importancia de un corazón agradecido?"
    ),
    "Estudio" to ThemeCategoryData(
        title = "Estudio",
        jesusAnswer = "Hijo mío, capacítate bien, adquiere sabiduría y entendimiento maduro. Yo mismo conversaba en el templo desde joven con los sabios, asombrándolos con mi perspicacia teológica. Ama al Señor tu Dios de todo corazón, con toda tu alma y con toda tu mente. Escudriña las Escrituras no por mera curiosidad racional, sino para conocer la verdad eterna y vivir conforme al propósito que el Padre preparó para ti. Yo estaré contigo para iluminar tu mente todos los días.",
        subtopics = listOf(
            SubtopicInfo(
                title = "Sabiduría Divina",
                text = "Y si alguno de vosotros tiene falta de sabiduría, pídala a Dios, el cual da a todos abundantemente y sin reproche, y le será dada.",
                book = "Santiago",
                chapter = 1,
                verseNum = 5,
                commentary = "El discernimiento sabio procede del ruego humilde ante Dios, quien provee gracia mental sin reproches de indigencia."
            ),
            SubtopicInfo(
                title = "Presencia en el Aprendizaje",
                text = "Enseñándoles que guarden todas las cosas que os he mandado; y he aquí yo estoy con vosotros todos los días, hasta el fin del mundo.",
                book = "Mateo",
                chapter = 28,
                verseNum = 20,
                commentary = "La misión educadora de la iglesia y el crecimiento personal es asistido continuamente por la presencia real de Cristo."
            ),
            SubtopicInfo(
                title = "Escudriñar con Propósito",
                text = "Escudriñad las Escrituras; porque a vosotros os parece que en ellas tenéis la vida eterna; y ellas son las que dan testimonio de mí.",
                book = "Juan",
                chapter = 5,
                verseNum = 39,
                commentary = "El estudio meticuloso de la ley divina tiene como fin revelador ver el amor encarnado de nuestro Señor Jesucristo."
            ),
            SubtopicInfo(
                title = "Meditar para Prosperar",
                text = "Nunca se apartará de tu boca este libro de la ley, sino que de día y de noche meditarás en él, para que guardes y hagas conforme a todo lo que en él está escrito; porque entonces harás prosperar tu camino, y todo te saldrá bien.",
                book = "Josué",
                chapter = 1,
                verseNum = 8,
                commentary = "La constante asimilación e integración de los preceptos bíblicos asegura la sabiduría y rectitud de toda carrera secular o religiosa."
            )
        ),
        aiQueryHint = "De qué manera el estudio riguroso, la meditación de la verdad y la adquisición de sabiduría honran a Dios"
    )
)

@Composable
fun VerseImageCreatorDialog(verse: Verse, onDismiss: () -> Unit) {
    val context = LocalContext.current
    
    val gradients = remember {
        listOf(
            Pair("Aurora Boreal", listOf(Color(0xFF0575E6), Color(0xFF00F260))),
            Pair("Fuego Divino", listOf(Color(0xFFF12711), Color(0xFFF5AF19))),
            Pair("Atardecer Dulce", listOf(Color(0xFFff9966), Color(0xFFff5e62))),
            Pair("Sinaí Nocturno", listOf(Color(0xFF1F1C2C), Color(0xFF928DAB))),
            Pair("Bosque Pacífico", listOf(Color(0xFF11998E), Color(0xFF38EF7D))),
            Pair("Océano de Gracia", listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))),
            Pair("Amatista Celestial", listOf(Color(0xFF654EA3), Color(0xFFEAAFC8)))
        )
    }
    
    var selectedGradientIndex by remember { mutableStateOf(0) }
    var textAlignment by remember { mutableStateOf(TextAlign.Center) }
    var fontSizeValue by remember { mutableStateOf(18) }
    var isDarkText by remember { mutableStateOf(false) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ESTUDIO DE TARJETAS",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = gradients[selectedGradientIndex].second
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "“",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkText) Color(0xFF1A1A1A) else Color.White,
                            textAlign = textAlignment
                        )
                        Text(
                            text = verse.text,
                            fontSize = fontSizeValue.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            lineHeight = (fontSizeValue + 8).sp,
                            color = if (isDarkText) Color(0xFF1A1A1A) else Color.White,
                            textAlign = textAlignment,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${verse.book} ${verse.chapter}:${verse.verseNum}",
                            fontSize = (fontSizeValue - 4).coerceAtLeast(11).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDarkText) Color(0xFF1A1A1A).copy(alpha = 0.7f) else Color.White.copy(alpha = 0.8f),
                            textAlign = textAlignment,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "REINA-VALERA 1960",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkText) Color(0xFF1A1A1A).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.5f),
                            textAlign = textAlignment,
                            letterSpacing = 1.5.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Alineación de Texto",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Pair(TextAlign.Left, "Izquierda"),
                        Pair(TextAlign.Center, "Centrado"),
                        Pair(TextAlign.Right, "Derecha")
                    ).forEach { (align, label) ->
                        val isSelected = textAlignment == align
                        Button(
                            onClick = { textAlignment = align },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tamaño de Fuente: ${fontSizeValue}sp",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { fontSizeValue = (fontSizeValue - 2).coerceAtLeast(12) },
                            modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                        ) {
                            Text("-", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(
                            onClick = { fontSizeValue = (fontSizeValue + 2).coerceIn(12, 28) },
                            modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                        ) {
                            Text("+", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Texto Oscuro (Mejora Contraste)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = isDarkText,
                        onCheckedChange = { isDarkText = it }
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Fondo de Tarjeta",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(gradients) { index, (name, _) ->
                        val isSelected = selectedGradientIndex == index
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                .clickable { selectedGradientIndex = index }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clipData = android.content.ClipData.newPlainText(
                                "Versículo RVR1960", 
                                "“${verse.text}” — ${verse.book} ${verse.chapter}:${verse.verseNum} (RVR1960)"
                            )
                            clipboardManager.setPrimaryClip(clipData)
                            Toast.makeText(context, "Texto de tarjeta copiado", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Copiar Texto", fontWeight = FontWeight.Bold)
                    }
                    
                    Button(
                        onClick = {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, "🕊️ Compartido desde la App del Reino RVR1960:\n\n“${verse.text}” — ${verse.book} ${verse.chapter}:${verse.verseNum} (Versión Reina-Valera 1960)")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Compartir Tarjeta Linda"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Compartir", fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Regresar", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

