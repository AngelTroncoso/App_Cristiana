package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Verse::class, Favorite::class, ReadingHistory::class], version = 1, exportSchema = false)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao

    companion object {
        @Volatile
        private var INSTANCE: BibleDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): BibleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BibleDatabase::class.java,
                    "bible_database"
                )
                .addCallback(BibleDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class BibleDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.bibleDao())
                }
            }
        }

        suspend fun populateDatabase(dao: BibleDao) {
            val initialVerses = listOf(
                Verse(
                    book = "Juan",
                    chapter = 14,
                    verseNum = 6,
                    text = "Jesús le dijo: Yo soy el camino, y la verdad, y la vida; nadie viene al Padre, sino por mí.",
                    searchText = "Jesus le dijo: Yo soy el camino, y la verdad, y la vida; nadie viene al Padre, sino por mi.",
                    isRedLetter = true,
                    context = "Jesús consuela a sus discípulos prometiéndoles preparar morada en la casa de su Padre.",
                    commentary = "Cristo es el único Mediador entre Dios y el hombre. Él es el Camino a través del cual nos acercamos, la Verdad que nos revela la voluntad divina, y la Vida eterna que infunde gracia a nuestras almas.",
                    category = "Salvación"
                ),
                Verse(
                    book = "Mateo",
                    chapter = 11,
                    verseNum = 28,
                    text = "Venid a mí todos los que estáis trabajados y cargados, y yo os haré descansar.",
                    searchText = "Venid a mi todos los que estais trabajados y cargados, y yo os hare descansar.",
                    isRedLetter = true,
                    context = "Jesús reprocha a las ciudades impenitentes y ofrece un tierno llamado de consuelo y descanso a los afligidos de corazón.",
                    commentary = "El descanso que Jesús promete es de naturaleza espiritual y divina: paz con Dios, descanso de la culpa del pecado y de las aflicciones del mundo.",
                    category = "Trabajo"
                ),
                Verse(
                    book = "Juan",
                    chapter = 8,
                    verseNum = 12,
                    text = "Otra vez Jesús les habló, diciendo: Yo soy la luz del mundo; el que me sigue, no andará en tinieblas, sino que tendrá la luz de la vida.",
                    searchText = "Otra vez Jesus les hablo, diciendo: Yo soy la luz del mundo; el que me sigue, no andara en tinieblas, sino que tendra la luz de la vida.",
                    isRedLetter = true,
                    context = "Jesús enseña en el templo proclamando su origen celestial frente a la incredulidad farisaica.",
                    commentary = "Como el sol físico disipa las tinieblas de la tierra, Cristo, la Luz divina, disipa el error de la mente y la maldad del corazón.",
                    category = "Dificultad"
                ),
                Verse(
                    book = "Filipenses",
                    chapter = 4,
                    verseNum = 13,
                    text = "Todo lo puedo en Cristo que me fortalece.",
                    searchText = "Todo lo puedo en Cristo que me fortalece.",
                    isRedLetter = false,
                    context = "Pablo agradece la generosidad de los filipenses y declara su contentamiento en cualquier circunstancia.",
                    commentary = "La fuerza del apóstol no reside en el esfuerzo propio, sino en la infusión continua de la fuerza divina otorgada por el Señor.",
                    category = "Dificultad"
                ),
                Verse(
                    book = "Salmo",
                    chapter = 23,
                    verseNum = 1,
                    text = "Jehová es mi pastor; nada me faltará.",
                    searchText = "Jehova es mi pastor; nada me faltara.",
                    isRedLetter = false,
                    context = "Un canto de confianza absoluta de David en el cuidado paternal del Señor.",
                    commentary = "El pastor asume la responsabilidad de guiar, alimentar y proteger a su rebaño. Es una imagen de seguridad perfecta.",
                    category = "Familia"
                ),
                Verse(
                    book = "Mateo",
                    chapter = 28,
                    verseNum = 20,
                    text = "...yo estoy con vosotros todos los días, hasta el fin del mundo.",
                    searchText = "...yo estoy con vosotros todos los dias, hasta el fin del mundo.",
                    isRedLetter = true,
                    context = "La Gran Comisión y la solemne promesa de presencia perpetua dada por el Señor Resucitado.",
                    commentary = "No es solo una promesa de protección, sino un pacto de gracia activa; Cristo permanece perpetuamente con su iglesia.",
                    category = "Estudio"
                ),
                Verse(
                    book = "Romanos",
                    chapter = 8,
                    verseNum = 28,
                    text = "Y sabemos que a los que aman a Dios, todas las cosas les ayudan a bien, esto es, a los que conforme a su propósito son llamados.",
                    searchText = "Y sabemos que a los que aman a Dios, todas las cosas les ayudan a bien, esto es, a los que conforme a su proposito son llamados.",
                    isRedLetter = false,
                    context = "Pablo enseña sobre la sublime seguridad soberana del creyente en medio de los sufrimientos mundanales.",
                    commentary = "Aun las aflicciones cooperan para el bien de nuestra santificación, guiadas soberanamente por su tierno propósito.",
                    category = "Dificultad"
                ),
                Verse(
                    book = "Josué",
                    chapter = 1,
                    verseNum = 9,
                    text = "Mira que te mando que te esfuerces y seas valiente; no temas ni desmayes, porque Jehová tu Dios estará contigo en dondequiera que vayas.",
                    searchText = "Mira que te mando que te esfuerces y seas valiente; no temas ni desmayes, porque Jehova tu Dios estara contigo en dondequiera que vayas.",
                    isRedLetter = false,
                    context = "El encargo divino dado a Josué tras la muerte de Moisés al emprender la conquista y posesión de la tierra prometida.",
                    commentary = "El coraje del líder espiritual procede de la fe firme en la cercanía protectora e inerrante del Dios del Pacto.",
                    category = "Trabajo"
                ),
                Verse(
                    book = "Juan",
                    chapter = 15,
                    verseNum = 5,
                    text = "Yo soy la vid, vosotros los pámpanos; el que permanece en mí, y yo en él, éste lleva mucho fruto; porque separados de mí nada podéis hacer.",
                    searchText = "Yo soy la vid, vosotros los pampanos; el que permanece en mi, y yo en el, este lleva mucho fruto; porque separados de mi nada podeis hacer.",
                    isRedLetter = true,
                    context = "El discurso del aposento alto sobre la íntima unión vital de los creyentes en Cristo como fuente de toda fructificación.",
                    commentary = "La savia espiritual e infalible fluye únicamente mediante la dependencia íntima. Fuera de Cristo, no hay fruto duradero.",
                    category = "Familia"
                ),
                Verse(
                    book = "Juan",
                    chapter = 10,
                    verseNum = 10,
                    text = "El ladrón no viene sino para hurtar y matar y destruir; yo he venido para que tengan vida, y para que la tengan en abundancia.",
                    searchText = "El ladron no viene sino para hurtar y matar y destruir; yo he venido para que tengan vida, y para que la tengan en abundancia.",
                    isRedLetter = true,
                    context = "Jesús instruye a las multitudes contrastando su carácter de Pastor Amoroso con el de los asalariados y salteadores espirituales.",
                    commentary = "El Buen Pastor no viene a esquilmar el rebaño, sino a impartir plenitud desbordante, paz perdurable y salvación soberana.",
                    category = "Alegría"
                )
            )
            initialVerses.forEach { dao.insertVerse(it) }

            // Pre-seed some default reading history items for Hoy, Ayer, y Esta semana
            // which are displayed on the Reading History Timeline screen!
            val mainVerses = dao.searchVerses("")
            if (mainVerses.isNotEmpty()) {
                val now = System.currentTimeMillis()
                val oneDay = 24 * 60 * 60 * 1000L
                val threeDays = 3 * oneDay
                // Hoy
                mainVerses.find { it.book == "Juan" && it.chapter == 14 }?.let {
                    dao.insertHistory(ReadingHistory(verseId = it.id, timestamp = now - 5000))
                }
                mainVerses.find { it.book == "Filipenses" && it.chapter == 4 }?.let {
                    dao.insertHistory(ReadingHistory(verseId = it.id, timestamp = now - 1 * 60 * 60 * 1000L))
                }
                // Ayer
                mainVerses.find { it.book == "Salmo" && it.chapter == 23 }?.let {
                    dao.insertHistory(ReadingHistory(verseId = it.id, timestamp = now - oneDay - 10000))
                }
            }
        }
    }
}
