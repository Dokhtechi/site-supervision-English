package com.example.data.offline

import android.content.Context
import android.util.Log
import com.example.model.CourseSentenceItem
import com.example.model.CourseVocabItem
import com.example.model.WeeklyMom
import com.example.model.WeeklyMomItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val COURSE_LOADER_TAG = "CourseAssetLoader"

object CourseAssetLoader {

    private val vocabFiles = listOf(
        "vocab_q1.json",
        "vocab_q2.json",
        "vocab_q3.json",
        "vocab_q4.json"
    )

    private val sentenceFiles = listOf(
        "sentences_q1.json",
        "sentences_q2.json",
        "sentences_q3.json",
        "sentences_q4.json"
    )

    private val momFiles = listOf(
        "moms_w1_27.json",
        "moms_w28_54.json"
    )

    @Volatile
    private var cachedVocab: List<CourseVocabItem>? = null

    @Volatile
    private var cachedSentences: List<CourseSentenceItem>? = null

    @Volatile
    private var cachedMoms: List<WeeklyMom>? = null

    @Volatile
    private var cachedDictionary: Map<String, String>? = null

    val monthTitles: Map<Int, String> = mapOf(
        1 to "Mobilization & Site Setup",
        2 to "Surveying & Earthworks",
        3 to "Foundations & Substructure",
        4 to "Concrete & Rebar Works",
        5 to "Formwork, Curing & Structural QA",
        6 to "Steel, Bridges & Pavements",
        7 to "Utilities, Drainage & MEP",
        8 to "QA/QC Testing & NCRs",
        9 to "HSE, Permits & Site Safety",
        10 to "Progress Reports & Meetings",
        11 to "IPCs, BOQ & Variations",
        12 to "Claims, Letters & Handover"
    )

    val monthTitlesPersian: Map<Int, String> = mapOf(
        1 to "تجهیز کارگاه و شروع پروژه",
        2 to "نقشه‌برداری و عملیات خاکی",
        3 to "فونداسیون و زیرسازی",
        4 to "بتن‌ریزی و آرماتوربندی",
        5 to "قالب‌بندی، عمل‌آوری و کنترل سازه",
        6 to "اسکلت فلزی، پل و روسازی",
        7 to "تأسیسات زیرزمینی و زهکشی",
        8 to "کنترل کیفیت و عدم انطباق (NCR)",
        9 to "ایمنی کارگاه (HSE) و مجوزها",
        10 to "گزارش پیشرفت و جلسات کارگاهی",
        11 to "صورت‌وضعیت (IPC) و متره",
        12 to "ادعاها، مکاتبات و تحویل موقت"
    )

    val momPhases: List<String> = listOf(
        "Phase 1: Mobilization & Earthworks",
        "Phase 2: Shoring, Piling & Foundations",
        "Phase 3: Superstructure, PT & Steel",
        "Phase 4: Bridges, Roads & Utilities",
        "Phase 5: Architectural, MEP & Commercial",
        "Phase 6: Commissioning, Handover & Close-Out"
    )

    suspend fun loadVocabulary(context: Context): List<CourseVocabItem> {
        cachedVocab?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedVocab?.let { return@withContext it }
            val result = ArrayList<CourseVocabItem>(360)
            for (fileName in vocabFiles) {
                runCatching {
                    val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val array = JSONArray(raw)
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        val term = obj.optString("term").trim()
                        if (id.isEmpty() || term.isEmpty()) continue

                        val collArray = obj.optJSONArray("collocations")
                        val collocations = buildList {
                            if (collArray != null) {
                                for (j in 0 until collArray.length()) {
                                    val item = collArray.optString(j)
                                    if (item.isNotBlank()) add(item)
                                }
                            }
                        }
                        val collFaArray = obj.optJSONArray("collocationPersian")
                        val collocationPersian = buildList {
                            if (collFaArray != null) {
                                for (j in 0 until collFaArray.length()) {
                                    add(collFaArray.optString(j))
                                }
                            }
                        }
                        result.add(
                            CourseVocabItem(
                                id = id,
                                month = obj.optInt("month", 1),
                                lesson = obj.optInt("lesson", 1),
                                session = obj.optInt("session", 1),
                                topic = obj.optString("topic", "Site Supervision"),
                                term = term,
                                pronunciation = obj.optString("pronunciation", ""),
                                persian = obj.optString("persian", ""),
                                collocations = collocations,
                                collocationPersian = collocationPersian,
                                example = obj.optString("example", "")
                            )
                        )
                    }
                }.onFailure { e ->
                    Log.w(COURSE_LOADER_TAG, "Skipped malformed vocab asset $fileName", e)
                }
            }
            val sorted = result.sortedWith(compareBy({ it.month }, { it.lesson }, { it.session }, { it.id }))
            if (sorted.isNotEmpty()) cachedVocab = sorted
            sorted
        }
    }

    suspend fun loadSentences(context: Context): List<CourseSentenceItem> {
        cachedSentences?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedSentences?.let { return@withContext it }
            val result = ArrayList<CourseSentenceItem>(260)
            for (fileName in sentenceFiles) {
                runCatching {
                    val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val array = JSONArray(raw)
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        val english = obj.optString("english").trim()
                        if (id.isEmpty() || english.isEmpty()) continue
                        result.add(
                            CourseSentenceItem(
                                id = id,
                                month = obj.optInt("month", 1),
                                lesson = obj.optInt("lesson", 1),
                                session = obj.optInt("session", 1),
                                topic = obj.optString("topic", "Site Communication"),
                                context = obj.optString("context", "On-Site"),
                                english = english,
                                pronunciation = obj.optString("pronunciation", ""),
                                persian = obj.optString("persian", "")
                            )
                        )
                    }
                }.onFailure { e ->
                    Log.w(COURSE_LOADER_TAG, "Skipped malformed sentence asset $fileName", e)
                }
            }
            val sorted = result.sortedWith(compareBy({ it.month }, { it.lesson }, { it.session }, { it.id }))
            if (sorted.isNotEmpty()) cachedSentences = sorted
            sorted
        }
    }

    suspend fun loadWeeklyMoms(context: Context): List<WeeklyMom> {
        cachedMoms?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedMoms?.let { return@withContext it }
            val result = ArrayList<WeeklyMom>(56)
            for (fileName in momFiles) {
                runCatching {
                    val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val array = JSONArray(raw)
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        val title = obj.optString("title").trim()
                        if (id.isEmpty() || title.isEmpty()) continue

                        val attendeesArr = obj.optJSONArray("attendees")
                        val attendees = buildList {
                            if (attendeesArr != null) {
                                for (j in 0 until attendeesArr.length()) {
                                    val entry = attendeesArr.optString(j)
                                    if (entry.isNotBlank()) add(entry)
                                }
                            }
                        }
                        val phrasesArr = obj.optJSONArray("usefulPhrases")
                        val usefulPhrases = buildList {
                            if (phrasesArr != null) {
                                for (j in 0 until phrasesArr.length()) {
                                    val entry = phrasesArr.optString(j)
                                    if (entry.isNotBlank()) add(entry)
                                }
                            }
                        }
                        val itemsArr = obj.optJSONArray("items")
                        val items = buildList {
                            if (itemsArr != null) {
                                for (j in 0 until itemsArr.length()) {
                                    val itObj = itemsArr.optJSONObject(j) ?: continue
                                    add(
                                        WeeklyMomItem(
                                            itemNo = itObj.optString("itemNo", "${j + 1}"),
                                            category = itObj.optString("category", "General"),
                                            discussion = itObj.optString("discussion", ""),
                                            actionBy = itObj.optString("actionBy", "Contractor"),
                                            dueDate = itObj.optString("dueDate", "Next Meeting"),
                                            status = itObj.optString("status", "Open")
                                        )
                                    )
                                }
                            }
                        }
                        result.add(
                            WeeklyMom(
                                id = id,
                                week = obj.optInt("week", result.size + 1),
                                code = obj.optString("code", "MOM"),
                                phase = obj.optString("phase", momPhases.first()),
                                title = title,
                                dateLabel = obj.optString("dateLabel", ""),
                                venue = obj.optString("venue", "Site Conference Room"),
                                chairperson = obj.optString("chairperson", "Resident Engineer"),
                                attendees = attendees,
                                summary = obj.optString("summary", ""),
                                items = items,
                                usefulPhrases = usefulPhrases
                            )
                        )
                    }
                }.onFailure { e ->
                    Log.w(COURSE_LOADER_TAG, "Skipped malformed weekly MoM asset $fileName", e)
                }
            }
            val sorted = result.sortedBy { it.week }
            if (sorted.isNotEmpty()) cachedMoms = sorted
            sorted
        }
    }

    suspend fun loadOfflineDictionary(context: Context): Map<String, String> {
        cachedDictionary?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedDictionary?.let { return@withContext it }
            val result = runCatching {
                val raw = context.assets.open("offline_dict_en_fa.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val json = JSONObject(raw)
                val map = HashMap<String, String>(json.length() + 16)
                val keys = json.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = json.optString(k)
                    if (k.isNotBlank() && v.isNotBlank()) {
                        map[k.lowercase()] = v
                    }
                }
                map
            }.onFailure { e ->
                Log.w(COURSE_LOADER_TAG, "Failed to load offline_dict_en_fa.json", e)
            }.getOrDefault(emptyMap())

            if (result.isNotEmpty()) cachedDictionary = result
            result
        }
    }
}
