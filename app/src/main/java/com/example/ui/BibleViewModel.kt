package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.api.GeminiHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BibleDatabase.getDatabase(application, viewModelScope)
    private val repository = BibleRepository(db.bibleDao())
    private val prefs = application.getSharedPreferences("youversion_clone_prefs", Context.MODE_PRIVATE)

    // --- YouVersion Custom State Observables ---
    private val _highlights = MutableStateFlow<Map<Int, String>>(emptyMap())
    val highlights: StateFlow<Map<Int, String>> = _highlights.asStateFlow()

    private val _notes = MutableStateFlow<Map<Int, String>>(emptyMap())
    val notes: StateFlow<Map<Int, String>> = _notes.asStateFlow()

    private val _userStreak = MutableStateFlow(0)
    val userStreak: StateFlow<Int> = _userStreak.asStateFlow()

    private val _completedDays = MutableStateFlow<Set<String>>(emptySet())
    val completedDays: StateFlow<Set<String>> = _completedDays.asStateFlow()

    // --- State Observables ---

    // Nav State
    private val _currentScreen = MutableStateFlow(Screen.Inicio)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Main Interactive Word of Jesus UI State
    private val _mainRedLetterVerse = MutableStateFlow<Verse?>(null)
    val mainRedLetterVerse: StateFlow<Verse?> = _mainRedLetterVerse.asStateFlow()

    // Selected thematic category for specialized interactive study
    private val _selectedThematicCategory = MutableStateFlow<String?>("Trabajo")
    val selectedThematicCategory: StateFlow<String?> = _selectedThematicCategory.asStateFlow()

    // UI Input Message
    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    // AI Comfort State
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Local Search Query/Filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Local Search Result
    private val _searchResults = MutableStateFlow<List<Verse>>(emptyList())
    val searchResults: StateFlow<List<Verse>> = _searchResults.asStateFlow()

    // Theme Config (light, dark, auto)
    private val _themeConfig = MutableStateFlow("dark") // Default Obsidian theme
    val themeConfig: StateFlow<String> = _themeConfig.asStateFlow()

    // Notificaciones Config
    private val _pushNotificationsEnabled = MutableStateFlow(true)
    val pushNotificationsEnabled: StateFlow<Boolean> = _pushNotificationsEnabled.asStateFlow()

    private val _dailyReminderEnabled = MutableStateFlow(false)
    val dailyReminderEnabled: StateFlow<Boolean> = _dailyReminderEnabled.asStateFlow()

    private val _reminderTime = MutableStateFlow("07:00 AM")
    val reminderTime: StateFlow<String> = _reminderTime.asStateFlow()

    // Selected verse detail (for reading/JFB exegesis pop-up or bottom view)
    private val _selectedVerse = MutableStateFlow<Verse?>(null)
    val selectedVerse: StateFlow<Verse?> = _selectedVerse.asStateFlow()

    // Elevate Book selection, Tab and Highlights from local screen states to view model
    private val _selectedBook = MutableStateFlow<String?>(null)
    val selectedBook: StateFlow<String?> = _selectedBook.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Todo, 1: Antiguo Testamento, 2: Nuevo Testamento
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _highlightedVerseId = MutableStateFlow<Int?>(null)
    val highlightedVerseId: StateFlow<Int?> = _highlightedVerseId.asStateFlow()

    private val _scrollToVerseNum = MutableStateFlow<Int?>(null)
    val scrollToVerseNum: StateFlow<Int?> = _scrollToVerseNum.asStateFlow()

    fun selectBook(book: String?) {
        _selectedBook.value = book
    }

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setHighlightedVerseId(id: Int?) {
        _highlightedVerseId.value = id
    }

    fun setScrollToVerseNum(verseNum: Int?) {
        _scrollToVerseNum.value = verseNum
    }

    // Loaded flows
    val allVerses: StateFlow<List<Verse>> = repository.allVerses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteVerses: StateFlow<List<Verse>> = repository.favoriteVerses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingHistory: StateFlow<List<HistoryVerse>> = repository.readingHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadRandomVerse()
        loadYouVersionStates()
        trackStreakOnLaunch()
    }

    private fun loadYouVersionStates() {
        val allPrefs = prefs.all
        val highlightsMap = mutableMapOf<Int, String>()
        val notesMap = mutableMapOf<Int, String>()
        val completedDaysSet = mutableSetOf<String>()

        allPrefs.forEach { (key, value) ->
            if (key.startsWith("highlight_")) {
                val idStr = key.substringAfter("highlight_")
                idStr.toIntOrNull()?.let { id ->
                    highlightsMap[id] = value as? String ?: ""
                }
            } else if (key.startsWith("note_")) {
                val idStr = key.substringAfter("note_")
                idStr.toIntOrNull()?.let { id ->
                    notesMap[id] = value as? String ?: ""
                }
            } else if (key.startsWith("plan_completed_") && value == true) {
                completedDaysSet.add(key)
            }
        }

        _highlights.value = highlightsMap
        _notes.value = notesMap
        _completedDays.value = completedDaysSet
        _userStreak.value = prefs.getInt("user_streak", 0)
    }

    private fun trackStreakOnLaunch() {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastReadDate = prefs.getString("last_read_date", "") ?: ""
        var streak = prefs.getInt("user_streak", 0)

        if (lastReadDate != todayStr) {
            if (lastReadDate.isNotEmpty()) {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                try {
                    val lastDate = parser.parse(lastReadDate)
                    val todayDate = parser.parse(todayStr)
                    if (lastDate != null && todayDate != null) {
                        val diffMs = todayDate.time - lastDate.time
                        val diffDays = diffMs / (1000 * 60 * 60 * 24)
                        if (diffDays == 1L) {
                            streak += 1
                        } else if (diffDays > 1L) {
                            streak = 1 // Reset streak if missed more than a day
                        }
                    }
                } catch (e: java.lang.Exception) {
                    streak = 1
                }
            } else {
                streak = 1 // First time user
            }
            prefs.edit().putString("last_read_date", todayStr).putInt("user_streak", streak).apply()
            _userStreak.value = streak
        }
    }

    fun incrementStreakManually() {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastReadDate = prefs.getString("last_read_date", "")
        var streak = prefs.getInt("user_streak", 0)

        if (lastReadDate != todayStr) {
            streak += 1
            prefs.edit().putString("last_read_date", todayStr).putInt("user_streak", streak).apply()
            _userStreak.value = streak
        }
    }

    fun setHighlight(verseId: Int, colorHex: String?) {
        val map = _highlights.value.toMutableMap()
        if (colorHex == null) {
            map.remove(verseId)
            prefs.edit().remove("highlight_$verseId").apply()
        } else {
            map[verseId] = colorHex
            prefs.edit().putString("highlight_$verseId", colorHex).apply()
        }
        _highlights.value = map
        incrementStreakManually()
    }

    fun setNote(verseId: Int, noteText: String?) {
        val map = _notes.value.toMutableMap()
        if (noteText.isNullOrBlank()) {
            map.remove(verseId)
            prefs.edit().remove("note_$verseId").apply()
        } else {
            map[verseId] = noteText
            prefs.edit().putString("note_$verseId", noteText).apply()
        }
        _notes.value = map
        incrementStreakManually()
    }

    fun toggleDayCompleted(planId: String, dayNum: Int) {
        val key = "plan_completed_${planId}_$dayNum"
        val set = _completedDays.value.toMutableSet()
        val currentlyCompleted = set.contains(key)
        
        if (currentlyCompleted) {
            set.remove(key)
            prefs.edit().putBoolean(key, false).apply()
        } else {
            set.add(key)
            prefs.edit().putBoolean(key, true).apply()
            incrementStreakManually()
        }
        _completedDays.value = set
    }

    // --- Actions & Methods ---

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun setChatInput(input: String) {
        _chatInput.value = input
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.trim().isEmpty()) {
                _searchResults.value = emptyList()
            } else {
                _searchResults.value = repository.searchVerses(query.trim())
            }
        }
    }

    fun selectVerse(verse: Verse?) {
        _selectedVerse.value = verse
        if (verse != null) {
            viewModelScope.launch {
                repository.addToHistory(verse.id)
            }
        }
    }

    fun loadRandomVerse() {
        viewModelScope.launch {
            _mainRedLetterVerse.value = repository.getRandomRedLetterVerse()
        }
    }

    fun loadRandomVerseByCategory(category: String) {
        viewModelScope.launch {
            val v = repository.getRandomRedLetterVerseByCategory(category)
            if (v != null) {
                _mainRedLetterVerse.value = v
            }
        }
    }

    fun selectThematicCategory(category: String?) {
        _selectedThematicCategory.value = category
        if (category != null) {
            loadRandomVerseByCategory(category)
        }
    }

    fun toggleFavorite(verseId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(verseId)
        }
    }

    suspend fun isFavorite(verseId: Int): Boolean {
        return repository.isFavorite(verseId)
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun updateTheme(theme: String) {
        _themeConfig.value = theme
    }

    fun togglePushNotifications(enabled: Boolean) {
        _pushNotificationsEnabled.value = enabled
    }

    fun toggleDailyReminder(enabled: Boolean) {
        _dailyReminderEnabled.value = enabled
    }

    fun updateReminderTime(time: String) {
        _reminderTime.value = time
    }

    fun askGeminiComfort(message: String) {
        if (message.trim().isEmpty()) return
        
        _isAiLoading.value = true
        _aiResponse.value = null
        
        viewModelScope.launch {
            // Append to our search results manually so user receives local semantic fallbacks if offline.
            val localResults = repository.searchVerses(message.trim())
            _searchResults.value = localResults

            // Append first matching verse to history automatically as part of "Active Study"
            if (localResults.isNotEmpty()) {
                repository.addToHistory(localResults.first().id)
            }

            val comfortMessage = withContext(Dispatchers.IO) {
                GeminiHelper.getSpiritualComfort(message, localResults)
            }
            _aiResponse.value = comfortMessage
            _isAiLoading.value = false
        }
    }

    fun clearAiResponse() {
        _aiResponse.value = null
        _chatInput.value = ""
    }

    // --- Dynamic Extraction and Offline Loading ---
    private val _isExtracting = MutableStateFlow(false)
    val isExtracting: StateFlow<Boolean> = _isExtracting.asStateFlow()

    private val _extractionError = MutableStateFlow<String?>(null)
    val extractionError: StateFlow<String?> = _extractionError.asStateFlow()

    fun downloadAndExtractRvr1960(book: String, chapter: Int, onSuccess: () -> Unit) {
        _isExtracting.value = true
        _extractionError.value = null
        viewModelScope.launch {
            try {
                val jsonResult = GeminiHelper.extractRvr1960Chapter(book, chapter)
                if (jsonResult.startsWith("ERROR:")) {
                    _extractionError.value = jsonResult
                    _isExtracting.value = false
                    return@launch
                }
                
                // Parse the JSON array of verses using Moshi
                val moshi = com.squareup.moshi.Moshi.Builder()
                    .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                    .build()
                
                val type = com.squareup.moshi.Types.newParameterizedType(
                    List::class.java,
                    Map::class.java
                )
                
                val adapter = moshi.adapter<List<Map<String, Any>>>(type)
                val rawList = withContext(Dispatchers.IO) {
                    adapter.fromJson(jsonResult)
                }
                
                if (rawList.isNullOrEmpty()) {
                    _extractionError.value = "La respuesta de la IA no pudo ser interpretada como JSON."
                    _isExtracting.value = false
                    return@launch
                }
                
                val newVerses = rawList.map { item ->
                    val vNum = (item["v"] as? Double)?.toInt() ?: (item["v"] as? String)?.toIntOrNull() ?: 1
                    val text = item["t"] as? String ?: ""
                    val commentary = item["c"] as? String ?: ""
                    val category = item["cat"] as? String ?: "General"
                    
                    // Normalize search text
                    val searchTextNormalized = text.lowercase()
                        .replace("á", "a")
                        .replace("é", "e")
                        .replace("í", "i")
                        .replace("ó", "o")
                        .replace("ú", "u")
                    
                    Verse(
                        book = book,
                        chapter = chapter,
                        verseNum = vNum,
                        text = text,
                        searchText = searchTextNormalized,
                        isRedLetter = text.contains("Jesús") || text.contains("dijo") || text.contains("Señor", ignoreCase = true),
                        context = "Libro de $book Capítulo $chapter.",
                        commentary = commentary,
                        category = category
                    )
                }
                
                withContext(Dispatchers.IO) {
                    repository.insertVerses(newVerses)
                }
                
                _isExtracting.value = false
                onSuccess()
            } catch (e: Exception) {
                _extractionError.value = "Fallo en la extracción: ${e.localizedMessage}"
                _isExtracting.value = false
            }
        }
    }

    fun exportChapterToFile(context: Context, book: String, chapter: Int, verses: List<Verse>): String? {
        if (verses.isEmpty()) return null
        val sb = StringBuilder()
        sb.append("✝️ SAGRADA BIBLIA REINA-VALERA 1960\n")
        sb.append("📖 Libro: $book | Capítulo: $chapter\n")
        sb.append("🌐 Exportado desde la App de Jesús Primero RVR1960\n")
        sb.append("==================================================\n\n")
        
        verses.forEach { v ->
            sb.append("[${v.verseNum}] ${v.text}\n")
            if (v.commentary.trim().isNotEmpty()) {
                sb.append("💡 Comentario: ${v.commentary}\n")
            }
            sb.append("\n")
        }
        
        val fileContent = sb.toString()
        return try {
            val fileName = "${book.replace(" ", "_")}_Capitulo_$chapter.txt"
            // Save to app's public files folder so they can locate it
            val downloadsDir = context.getExternalFilesDir(null)
            val file = java.io.File(downloadsDir, fileName)
            file.writeText(fileContent)
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    // --- Spanish Bible Reference Voice Parser ---
    data class BibleRef(val bookName: String, val chapter: Int, val verse: Int?)
    private data class BookMapping(val bookName: String, val variants: List<String>)

    private val ntSet = setOf(
        "Mateo", "Marcos", "Lucas", "Juan", "Hechos", "Romanos", 
        "1 Corintios", "2 Corintios", "Gálatas", "Efesios", "Filipenses", "Colosenses", 
        "1 Tesalonicenses", "2 Tesalonicenses", "1 Timoteo", "2 Timoteo", "Tito", "Filemón", 
        "Hebreos", "Santiago", "1 Pedro", "2 Pedro", "1 Juan", "2 Juan", "3 Juan", "Judas", "Apocalipsis"
    )

    private val bookMappings = listOf(
        BookMapping("3 Juan", listOf("3 juan", "tercera de juan", "3ra de juan", "3er juan")),
        BookMapping("2 Samuel", listOf("2 samuel", "segunda de samuel", "segundo de samuel", "2da de samuel", "2do samuel")),
        BookMapping("2 Reyes", listOf("2 reyes", "segunda de reyes", "segundo de reyes", "2da de reyes", "2do reyes")),
        BookMapping("2 Crónicas", listOf("2 cronicas", "segunda de cronicas", "segundo de cronicas", "2da de cronicas", "2do cronicas")),
        BookMapping("2 Corintios", listOf("2 corintios", "segunda de corintios", "segundo de corintios", "2da de corintios", "2do corintios")),
        BookMapping("2 Tesalonicenses", listOf("2 tesalonicenses", "segunda de tesalonicenses", "2da de tesalonicenses", "2do tesalonicenses")),
        BookMapping("2 Timoteo", listOf("2 timoteo", "segunda de timoteo", "2da de timoteo", "2do timoteo")),
        BookMapping("2 Pedro", listOf("2 pedro", "segunda de pedro", "segundo de pedro", "2da de pedro", "2do pedro")),
        BookMapping("2 Juan", listOf("2 juan", "segunda de juan", "2da de juan", "2do juan")),

        BookMapping("1 Samuel", listOf("1 samuel", "primera de samuel", "primero de samuel", "1ra de samuel", "1er samuel")),
        BookMapping("1 Reyes", listOf("1 reyes", "primera de reyes", "primero de reyes", "1ra de reyes", "1er reyes")),
        BookMapping("1 Crónicas", listOf("1 cronicas", "primera de cronicas", "primero de cronicas", "1ra de cronicas", "1er cronicas")),
        BookMapping("1 Corintios", listOf("1 corintios", "primera de corintios", "primero de corintios", "1ra de corintios", "1er corintios")),
        BookMapping("1 Tesalonicenses", listOf("1 tesalonicenses", "primera de tesalonicenses", "1ra de tesalonicenses", "1er tesalonicenses")),
        BookMapping("1 Timoteo", listOf("1 timoteo", "primera de timoteo", "1ra de timoteo", "1er timoteo")),
        BookMapping("1 Pedro", listOf("1 pedro", "primera de pedro", "primero de pedro", "1ra de pedro", "1er pedro")),
        BookMapping("1 Juan", listOf("1 juan", "primera de juan", "primero de juan", "1ra de juan", "1er juan")),

        BookMapping("Génesis", listOf("genesis")),
        BookMapping("Éxodo", listOf("exodo")),
        BookMapping("Levítico", listOf("levitico")),
        BookMapping("Números", listOf("numeros")),
        BookMapping("Deuteronomio", listOf("deuteronomio")),
        BookMapping("Josué", listOf("josue")),
        BookMapping("Jueces", listOf("jueces")),
        BookMapping("Rut", listOf("rut")),
        BookMapping("Esdras", listOf("esdras")),
        BookMapping("Nehemías", listOf("nehemias")),
        BookMapping("Ester", listOf("ester")),
        BookMapping("Job", listOf("job")),
        BookMapping("Salmos", listOf("salmos", "salmo")),
        BookMapping("Proverbios", listOf("proverbios")),
        BookMapping("Eclesiastés", listOf("eclesiastes")),
        BookMapping("Cantares", listOf("cantares", "cantar")),
        BookMapping("Isaías", listOf("isaias")),
        BookMapping("Jeremías", listOf("jeremias")),
        BookMapping("Lamentaciones", listOf("lamentaciones")),
        BookMapping("Ezequiel", listOf("ezequiel")),
        BookMapping("Daniel", listOf("daniel")),
        BookMapping("Oseas", listOf("oseas")),
        BookMapping("Joel", listOf("joel")),
        BookMapping("Amós", listOf("amos")),
        BookMapping("Abdías", listOf("abdias")),
        BookMapping("Jonás", listOf("jonas")),
        BookMapping("Miqueas", listOf("miqueas")),
        BookMapping("Nahúm", listOf("nahum")),
        BookMapping("Habacuc", listOf("habacuc")),
        BookMapping("Sofonías", listOf("sofonias")),
        BookMapping("Hageo", listOf("hageo")),
        BookMapping("Zacarías", listOf("zacarias")),
        BookMapping("Malaquías", listOf("malaquias")),
        BookMapping("Mateo", listOf("mateo", "san mateo")),
        BookMapping("Marcos", listOf("marcos", "san marcos")),
        BookMapping("Lucas", listOf("lucas", "san lucas")),
        BookMapping("Juan", listOf("juan", "san juan")),
        BookMapping("Hechos", listOf("hechos")),
        BookMapping("Romanos", listOf("romanos")),
        BookMapping("Gálatas", listOf("galatas")),
        BookMapping("Efesios", listOf("efesios")),
        BookMapping("Filipenses", listOf("filipenses")),
        BookMapping("Colosenses", listOf("colosenses")),
        BookMapping("Tito", listOf("tito")),
        BookMapping("Filemón", listOf("filemon")),
        BookMapping("Hebreos", listOf("hebreos")),
        BookMapping("Santiago", listOf("santiago")),
        BookMapping("Judas", listOf("judas")),
        BookMapping("Apocalipsis", listOf("apocalipsis"))
    )

    fun matchBookAndReference(text: String): BibleRef? {
        val norm = text.lowercase()
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")
            .replace("  ", " ")
            .replace(",", " ")
            .trim()

        val wordNumbers = mapOf(
            "uno" to "1", "dos" to "2", "tres" to "3", "cuatro" to "4", "cinco" to "5",
            "seis" to "6", "siete" to "7", "ocho" to "8", "nueve" to "9", "diez" to "10",
            "once" to "11", "doce" to "12", "trece" to "13", "catorce" to "14", "quince" to "15",
            "dieciseis" to "16", "diecisiete" to "17", "dieciocho" to "18", "diecinueve" to "19",
            "veinte" to "20", "veintiuno" to "21", "veintidos" to "22", "veintitres" to "23",
            "veinticuatro" to "24", "veinticinco" to "25", "veintiseis" to "26", "veintisiete" to "27",
            "veintiocho" to "28", "veintinueve" to "29", "treinta" to "30"
        )

        for (mapping in bookMappings) {
            for (variant in mapping.variants) {
                val index = when {
                    norm.startsWith(variant) -> 0
                    norm.contains(" $variant") -> norm.indexOf(" $variant") + 1
                    else -> -1
                }

                if (index != -1) {
                    val remaining = norm.substring(index + variant.length).trim()

                    val cleanedRemaining = remaining
                        .replace("capitulo", " ")
                        .replace("versic", " ")
                        .replace("vers", " ")
                        .replace("v", " ")
                        .replace(":", " ")

                    val words = cleanedRemaining.split(" ").map { word ->
                        wordNumbers[word] ?: word
                    }
                    val jointRemaining = words.joinToString(" ")
                    val numbers = "\\d+".toRegex().findAll(jointRemaining).map { it.value.toInt() }.toList()

                    if (numbers.isNotEmpty()) {
                        val chapter = numbers[0]
                        val verse = if (numbers.size > 1) numbers[1] else null
                        return BibleRef(mapping.bookName, chapter, verse)
                    } else {
                        return BibleRef(mapping.bookName, 1, null)
                    }
                }
            }
        }
        return null
    }

    fun parseAndNavigateToVerse(spokenText: String, onNavigate: () -> Unit, onExtractionMessage: (String) -> Unit) {
        val ref = matchBookAndReference(spokenText)
        if (ref != null) {
            viewModelScope.launch {
                val verses = repository.getChapterVerses(ref.bookName, ref.chapter)
                if (verses.isNotEmpty()) {
                    _selectedBook.value = ref.bookName
                    _selectedTab.value = if (ntSet.contains(ref.bookName)) 2 else 1
                    setSearchQuery("") 
                    val targetVerse = if (ref.verse != null) {
                        verses.find { it.verseNum == ref.verse }
                    } else {
                        verses.firstOrNull()
                    }
                    if (targetVerse != null) {
                        _highlightedVerseId.value = targetVerse.id
                        _scrollToVerseNum.value = targetVerse.verseNum
                    } else {
                        _scrollToVerseNum.value = 1
                    }
                    onNavigate()
                } else {
                    onExtractionMessage("Extrayendo e importando ${ref.bookName} ${ref.chapter} desde la nube con IA...")
                    downloadAndExtractRvr1960(ref.bookName, ref.chapter) {
                        viewModelScope.launch {
                            val newVerses = repository.getChapterVerses(ref.bookName, ref.chapter)
                            if (newVerses.isNotEmpty()) {
                                _selectedBook.value = ref.bookName
                                _selectedTab.value = if (ntSet.contains(ref.bookName)) 2 else 1
                                setSearchQuery("")
                                val targetVerse = if (ref.verse != null) {
                                    newVerses.find { it.verseNum == ref.verse }
                                } else {
                                    newVerses.firstOrNull()
                                }
                                if (targetVerse != null) {
                                    _highlightedVerseId.value = targetVerse.id
                                    _scrollToVerseNum.value = targetVerse.verseNum
                                } else {
                                    _scrollToVerseNum.value = 1
                                }
                                onNavigate()
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class Screen {
    Inicio,
    Biblia,
    Estudio,
    Perfil,
    Favoritos
}
