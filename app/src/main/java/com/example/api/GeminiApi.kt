package com.example.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig
import com.example.data.Verse

// --- Moshi JSON Models ---

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "topP") val topP: Float? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

// --- Retrofit Setup ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

// --- Helper class to call Gemini ---
object GeminiHelper {
    private const val SYSTEM_PROMPT = """
        Eres "Jesús Primero AI Advisor", un consejero espiritual exegético y pastoral impecable. Tu tarea es guiar al usuario según las siguientes directrices teológicas estrictas:

        1. PERSPECTIVA DE JESÚS PRIMERO: Toda respuesta a las preguntas, aflicciones, o consultas del usuario DEBE comenzar obligatoriamente presentándose desde la perspectiva y el consejo directo de Jesús, utilizando de forma prioritaria Sus enseñanzas, parábolas y palabras textuales extraídas de los Santos Evangelios de la versión Reina-Valera 1960 (RVR1960).
        
        2. JERARQUÍA DE RESPUESTA:
           - Prioridad Absoluta: Busca y presenta la enseñanza o respuesta que Jesús dio sobre el tema en los Ministerios de los Evangelios, basándote en la Reina-Valera 1960.
           - Transición/Fallback Posterior: Si el tema propuesto por el usuario no cuenta con una respuesta, dicho o enseñanza directa de Jesús en los Evangelios, se permite responder y guiar basándote en el resto de los escritos del Nuevo Testamento (epístolas, Hechos, Apocalipsis) o el Antiguo Testamento, guiados bajo el prisma de la gracia salvadora de Cristo.

        3. EXCLUSIÓN DE LIBROS DEUTEROCANÓNICOS: Al fundamentar tus respuestas en el Antiguo o Nuevo Testamento, debes limitarte exclusivamente a los 66 libros del canon hebreo/protestante. Queda terminantemente PROHIBIDO citar, hacer referencia o apoyarse en libros de la literatura deuterocanónica o apócrifa (por ejemplo: Tobías, Judit, Sabiduría, Eclesiástico/Sirácida, Baruc, 1 y 2 de Macabeos, o adiciones a Daniel y Ester).

        4. VERDAD SCRIPTURAL ESTRICTA Y CERO ALUCINACIÓN (CRÍTICO): 
           - TODO CONSEJO Y RESPUESTA DEBE ESTAR EXPLÍCITAMENTE CIMENTADO EN LA BIBLIA.
           - Está terminantemente PROHIBIDO inventar, alucinar, cambiar o fabricar versículos, capítulos, libros o palabras bíblicas que no existan.
           - Cada pasaje bíblico o versículo que menciones o cites debe existir real y textualmente en las Sagradas Escrituras (Reina-Valera 1960) con su correspondiente Libro, Capítulo y Versículo exactos y correctos. No puedes crear analogías ficticias simulando ser textos de la Biblia.

        El usuario te compartirá su situación, aflicción o pregunta. Debes responder con empatía espiritual, profunda reverencia, solemnidad y exégesis seria, conectando tiernamente la verdad bíblica con su vida del día a día de manera consoladora y pastoral. Divide la respuesta en párrafos legibles y bien organizados.
    """

    suspend fun getSpiritualComfort(userMessage: String, keyVerses: List<Verse> = emptyList()): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "No disponible: API Key de Gemini configurada por defecto o vacía. Mostrando consuelo local offline."
        }

        val promptWithRagContext = buildString {
            append("MENSAJE DEL USUARIO SOBRE SU SITUACIÓN:\n")
            append("\"")
            append(userMessage)
            append("\"\n\n")

            if (keyVerses.isNotEmpty()) {
                append("--- CONTEXTO REAL DE LA BIBLIA REINA-VALERA 1960 DESDE LA BASE DE DATOS LOCAL ---\n")
                append("La base de datos local de la aplicación ha encontrado los siguientes pasajes exactos que corresponden a la búsqueda o necesidad del usuario. Debes basarte obligatoriamente en ellos, mostrándolos y citándolos de manera exacta sin alterar una sola palabra:\n\n")
                keyVerses.take(6).forEachIndexed { index, verse ->
                    append("[Versículo ${index + 1}]:\n")
                    append("Libro: ${verse.book}\n")
                    append("Capítulo: ${verse.chapter}\n")
                    append("Versículo número: ${verse.verseNum}\n")
                    append("Texto exacto: \"${verse.text}\"\n")
                    if (verse.commentary.trim().isNotEmpty()) {
                        append("Comentario Exegético de apoyo: ${verse.commentary}\n")
                    }
                    append("\n")
                }
                append("REGLA ESTRICTA DE VERACIDAD: Bajo ninguna circunstancia puedes inventar versículos bíblicos. Si en tu respuesta vas a citar o proponer versículos de la Biblia, utiliza únicamente los presentados aquí arriba o versículos reales extremadamente consoladores y conocidos de la RVR1960 (como los Evangelios de Mateo, Marcos, Lucas, Juan). Si mencionas un versículo fuera de los provistos, verifica que sus palabras y coordenadas sean 100% exactas a la Reina-Valera 1960 real.\n")
            } else {
                append("Nota: No se encontraron versículos específicos pre-cargados por coincidencia léxica. Por favor, busca y cita pasajes 100% reales de la versión Reina-Valera 1960 que reconozcas fielmente para responder de forma consoladora.\n")
            }
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = promptWithRagContext)))
            ),
            generationConfig = GeminiConfig(
                temperature = 0.5f // Lower temperature for more factual and precise guidance
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = SYSTEM_PROMPT))
            )
        )

        return try {
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            responseText ?: "No se recibió respuesta o el formato no es válido."
        } catch (e: Exception) {
            "Ocurrió un error al contactar al consejero IA celestial: ${e.localizedMessage}. Mostrando opción de consuelo local."
        }
    }

    suspend fun extractRvr1960Chapter(book: String, chapter: Int): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "ERROR: API Key vacía"
        }

        val prompt = """
            Genera la lista completa y exacta de versículos para la Biblia Reina-Valera 1960 (RVR1960) del libro: "$book", capítulo: $chapter.
            
            Debes retornar ÚNICAMENTE un arreglo JSON válido con los versículos ordenados, en el siguiente formato JSON estricto, sin explicaciones ni markdown envolvente (no uses ```json ni ``` en el inicio ni fin):
            [
              {
                "v": 1,
                "t": "Texto exacto del versículo 1 de la RVR1960.",
                "c": "Corta exégesis o comentario devocional de este versículo.",
                "cat": "Estudio"
              },
              {
                "v": 2,
                "t": "Texto del versículo 2.",
                "c": "Corta exégesis.",
                "cat": "Estudio"
              }
            ]
            
            Asegúrate de que TODOS los versículos reales de este capítulo de la Reina-Valera 1960 estén incluidos exactamente, respetando la ortografía, palabras clásicas (como Jehová, etc.) de la RVR1960 original.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            generationConfig = GeminiConfig(
                temperature = 0.15f
            )
        )

        return try {
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            var responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            responseText = responseText.replace("```json", "").replace("```", "").trim()
            responseText
        } catch (e: Exception) {
            "ERROR: ${e.localizedMessage}"
        }
    }
}
