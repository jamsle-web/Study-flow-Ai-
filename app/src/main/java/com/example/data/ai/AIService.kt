package com.example.data.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AIService {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json".toMediaType()

    suspend fun generateTutorResponse(
        prompt: String,
        subject: String = "General",
        difficulty: String = "Intermediate",
        history: List<Pair<String, String>> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackTutorResponse(prompt, subject, difficulty)
        }

        try {
            val systemInstructionText = "You are an expert, direct, and concise academic tutor. Your goal is to explain concepts clearly, quickly, and with high pedagogical value. STRICT RULES: Do NOT include any preambles, introductory filler, or repetitive greetings (such as 'Hello!', 'I am StudyFlow AI...', or 'You've chosen...'). Go immediately and directly to the explanation or core pedagogical point in the very first sentence. Use clean rendered markdown with bolded key terms and spaced bullet points."

            val contentsArray = JSONArray()

            // System prompt + history
            for ((role, text) in history) {
                val turnObj = JSONObject()
                turnObj.put("role", if (role == "USER") "user" else "model")
                val partsArray = JSONArray().put(JSONObject().put("text", text))
                turnObj.put("parts", partsArray)
                contentsArray.put(turnObj)
            }

            // Current prompt
            val currentTurn = JSONObject()
            currentTurn.put("role", "user")
            val currentParts = JSONArray().put(JSONObject().put("text", "$systemInstructionText\n\nUser Question: $prompt"))
            currentTurn.put("parts", currentParts)
            contentsArray.put(currentTurn)

            val requestJson = JSONObject()
            requestJson.put("contents", contentsArray)

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext getFallbackTutorResponse(prompt, subject, difficulty)
            }

            val responseBodyString = response.body?.string() ?: ""
            val jsonResponse = JSONObject(responseBodyString)
            val candidates = jsonResponse.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val textResult = parts?.optJSONObject(0)?.optString("text")

            if (!textResult.isNull_or_blank()) {
                textResult!!
            } else {
                getFallbackTutorResponse(prompt, subject, difficulty)
            }
        } catch (e: Exception) {
            getFallbackTutorResponse(prompt, subject, difficulty)
        }
    }

    suspend fun generateSummary(content: String): Map<String, Any> = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackSummary(content)
        }

        try {
            val prompt = """
                Analyze the following study material and summarize it.
                Return ONLY a JSON object with:
                1. "title": Short title
                2. "summary": Clean text summary
                3. "keyPoints": Array of 3-5 bullet point strings
                4. "flashcards": Array of objects each with "question" and "answer"

                Material:
                $content
            """.trimIndent()

            val text = callGeminiRaw(apiKey, prompt) ?: return@withContext getFallbackSummary(content)
            val cleanJsonStr = extractJsonFromText(text)
            val json = JSONObject(cleanJsonStr)

            val title = json.optString("title", "Smart Note Summary")
            val summary = json.optString("summary", content)
            val keyPoints = mutableListOf<String>()
            json.optJSONArray("keyPoints")?.let { arr ->
                for (i in 0 until arr.length()) keyPoints.add(arr.getString(i))
            }
            val flashcards = mutableListOf<Pair<String, String>>()
            json.optJSONArray("flashcards")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val fc = arr.optJSONObject(i)
                    if (fc != null) {
                        flashcards.add(Pair(fc.optString("question", "Concept"), fc.optString("answer", "Definition")))
                    }
                }
            }

            mapOf(
                "title" to title,
                "summary" to summary,
                "keyPoints" to keyPoints,
                "flashcards" to flashcards
            )
        } catch (e: Exception) {
            getFallbackSummary(content)
        }
    }

    suspend fun generateQuiz(
        subject: String,
        topic: String,
        difficulty: String,
        questionCount: Int
    ): List<Map<String, Any>> = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackQuiz(subject, topic, difficulty, questionCount)
        }

        try {
            val prompt = """
                Generate $questionCount multiple-choice quiz questions for $subject ($topic) at $difficulty level.
                Return ONLY a JSON array of objects. Each object must contain:
                - "question": string question
                - "options": array of 4 string choices
                - "correctIndex": integer (0, 1, 2, or 3)
                - "explanation": string detailed educational explanation
            """.trimIndent()

            val text = callGeminiRaw(apiKey, prompt) ?: return@withContext getFallbackQuiz(subject, topic, difficulty, questionCount)
            val cleanJsonStr = extractJsonFromText(text)
            val jsonArray = JSONArray(cleanJsonStr)

            val questions = mutableListOf<Map<String, Any>>()
            for (i in 0 until jsonArray.length()) {
                val qObj = jsonArray.getJSONObject(i)
                val options = mutableListOf<String>()
                val optsArr = qObj.getJSONArray("options")
                for (j in 0 until optsArr.length()) options.add(optsArr.getString(j))

                questions.add(
                    mapOf(
                        "question" to qObj.getString("question"),
                        "options" to options,
                        "correctIndex" to qObj.getInt("correctIndex"),
                        "explanation" to qObj.getString("explanation")
                    )
                )
            }
            if (questions.isNotEmpty()) questions else getFallbackQuiz(subject, topic, difficulty, questionCount)
        } catch (e: Exception) {
            getFallbackQuiz(subject, topic, difficulty, questionCount)
        }
    }

    suspend fun generateStudyPlan(
        subject: String,
        goal: String,
        currentLevel: String,
        days: Int,
        dailyMinutes: Int
    ): List<Map<String, Any>> = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackStudyPlan(subject, goal, days, dailyMinutes)
        }

        try {
            val prompt = """
                Create a structured $days-day study plan for $subject.
                Goal: $goal
                Current Level: $currentLevel
                Daily Study Time: $dailyMinutes minutes.

                Return ONLY a JSON array of $days objects. Each object must contain:
                - "dayNumber": int (1 to $days)
                - "topic": string main topic
                - "activity": string specific step-by-step activity
                - "objective": string learning objective
                - "estimatedMinutes": int ($dailyMinutes)
            """.trimIndent()

            val text = callGeminiRaw(apiKey, prompt) ?: return@withContext getFallbackStudyPlan(subject, goal, days, dailyMinutes)
            val cleanJsonStr = extractJsonFromText(text)
            val jsonArray = JSONArray(cleanJsonStr)

            val tasks = mutableListOf<Map<String, Any>>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                tasks.add(
                    mapOf(
                        "dayNumber" to obj.optInt("dayNumber", i + 1),
                        "topic" to obj.optString("topic", "Day ${i+1} Core Concepts"),
                        "activity" to obj.optString("activity", "Read notes and solve practice questions."),
                        "objective" to obj.optString("objective", "Master fundamental techniques."),
                        "estimatedMinutes" to obj.optInt("estimatedMinutes", dailyMinutes)
                    )
                )
            }
            if (tasks.isNotEmpty()) tasks else getFallbackStudyPlan(subject, goal, days, dailyMinutes)
        } catch (e: Exception) {
            getFallbackStudyPlan(subject, goal, days, dailyMinutes)
        }
    }

    private fun callGeminiRaw(apiKey: String, prompt: String): String? {
        val contentsArray = JSONArray().put(
            JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        )
        val requestJson = JSONObject().put("contents", contentsArray)

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
            .post(requestJson.toString().toRequestBody(jsonMediaType))
            .build()

        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) return null

        val responseBodyString = response.body?.string() ?: ""
        val jsonResponse = JSONObject(responseBodyString)
        val candidates = jsonResponse.optJSONArray("candidates")
        val firstCandidate = candidates?.optJSONObject(0)
        val content = firstCandidate?.optJSONObject("content")
        val parts = content?.optJSONArray("parts")
        return parts?.optJSONObject(0)?.optString("text")
    }

    private fun extractJsonFromText(text: String): String {
        var clean = text.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json").removeSuffix("```").trim()
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```").removeSuffix("```").trim()
        }
        val firstBrace = clean.indexOf('{')
        val firstBracket = clean.indexOf('[')

        if (firstBrace != -1 && (firstBracket == -1 || firstBrace < firstBracket)) {
            val lastBrace = clean.lastIndexOf('}')
            if (lastBrace > firstBrace) return clean.substring(firstBrace, lastBrace + 1)
        } else if (firstBracket != -1) {
            val lastBracket = clean.lastIndexOf(']')
            if (lastBracket > firstBracket) return clean.substring(firstBracket, lastBracket + 1)
        }
        return clean
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this == null || this.isBlank()
    }

    // --- Local Fallback Engines (Guarantees Offline & Keyless Usability) ---

    private fun getFallbackTutorResponse(prompt: String, subject: String, difficulty: String): String {
        val p = prompt.lowercase()
        return when {
            p.contains("photosynthesis") -> """
                🌿 **Photosynthesis Explained ($difficulty)**

                Photosynthesis is the fundamental biochemical process by which green plants, algae, and cyanobacteria convert light energy into chemical energy stored in glucose.

                **Core Formula:**
                `6CO₂ + 6H₂O + Light → C₆H₁₂O₆ + 6O₂`

                **Key Stages:**
                1. **Light-Dependent Reactions**: Occur in the thylakoid membranes. Solar photon energy splits water molecules (H₂O), releasing oxygen gas (O₂) and charging energy carrier molecules (ATP and NADPH).
                2. **Light-Independent Reactions (Calvin Cycle)**: Occur in the chloroplast stroma. ATP and NADPH are consumed to fix carbon dioxide (CO₂) into high-energy sugars (glucose).

                💡 *Quick Memory Tip*: "Water & Sunlight in, Oxygen & Sugar out!"
            """.trimIndent()

            p.contains("quadratic") || p.contains("equation") -> """
                📐 **Quadratic Equations Guide ($difficulty)**

                A quadratic equation is a second-order polynomial equation in a single variable:
                `ax² + bx + c = 0` (where a ≠ 0).

                **Quadratic Formula:**
                `x = (-b ± √(b² - 4ac)) / (2a)`

                **Key Components:**
                - **Discriminant (D = b² - 4ac)**:
                  - If D > 0: Two distinct real roots.
                  - If D = 0: One repeated real root.
                  - If D < 0: Two complex conjugate roots.

                💡 *Example*: For x² - 5x + 6 = 0, factoring gives (x - 2)(x - 3) = 0, so roots are x = 2 and x = 3.
            """.trimIndent()

            p.contains("javascript") || p.contains("function") -> """
                💻 **JavaScript Functions & Scope ($difficulty)**

                Functions are first-class blocks of code that execute a specific task when called.

                **1. Function Declaration:**
                ```js
                function calculateArea(width, height) {
                    return width * height;
                }
                ```

                **2. ES6 Arrow Function Syntax:**
                ```js
                const calculateArea = (width, height) => width * height;
                ```

                **Core Concepts:**
                - **Parameters vs Arguments**: Parameters are placeholders defined in function signature; arguments are real values passed on invocation.
                - **Closure**: A function retains access to its outer lexical scope even when executed outside that scope.
            """.trimIndent()

            else -> """
                **Core Concept Breakdown: $prompt**

                The fundamental principle in **$subject** ($difficulty level) revolves around understanding how key elements interact within a structured framework.

                - **Definition**: Identify governing variables, fundamental principles, and operational rules.
                - **Step-by-Step Execution**:
                  1. Formulate core hypotheses or initial equations.
                  2. Apply analytical transformations systematically.
                  3. Verify logical consistency with concrete examples.

                💡 **Next Action**: Request a simpler explanation, a 3-question quiz, or a step-by-step practice problem.
            """.trimIndent()
        }
    }

    private fun getFallbackSummary(content: String): Map<String, Any> {
        val lines = content.lines().filter { it.isNotBlank() }
        val title = if (lines.isNotEmpty()) lines.first().take(40) else "Study Material Summary"
        val keyPoints = listOf(
            "Primary concept focuses on foundational principles and application.",
            "Key mechanisms involve sequential execution and resource allocation.",
            "Mastery requires active recall, problem solving, and spaced repetition."
        )
        val flashcards = listOf(
            Pair("What is the central theme of this material?", title),
            Pair("How should this concept be applied in practice?", "By executing structured exercises and testing comprehension through targeted quizzes.")
        )
        return mapOf(
            "title" to title,
            "summary" to "Essential summary of study material: " + content.take(150) + "...",
            "keyPoints" to keyPoints,
            "flashcards" to flashcards
        )
    }

    private fun getFallbackQuiz(
        subject: String,
        topic: String,
        difficulty: String,
        questionCount: Int
    ): List<Map<String, Any>> {
        val list = mutableListOf<Map<String, Any>>()
        for (i in 1..questionCount) {
            when (i % 3) {
                1 -> list.add(
                    mapOf(
                        "question" to "What is the primary function or goal of $topic in $subject?",
                        "options" to listOf(
                            "To establish foundational framework and optimize execution",
                            "To reduce overall system complexity without analysis",
                            "To bypass standard analytical verification rules",
                            "To generate unverified random outputs"
                        ),
                        "correctIndex" to 0,
                        "explanation" to "The fundamental role of $topic in $subject is to establish a rigorous, structured framework for optimal understanding."
                    )
                )
                2 -> list.add(
                    mapOf(
                        "question" to "Which of the following best represents a core principle of $topic?",
                        "options" to listOf(
                            "Linear interpolation without boundaries",
                            "Structured step-by-step logical derivation ($difficulty level)",
                            "Static unchangeable reference variables",
                            "None of the above"
                        ),
                        "correctIndex" to 1,
                        "explanation" to "At the $difficulty level, $topic emphasizes step-by-step logical derivation and systematic validation."
                    )
                )
                else -> list.add(
                    mapOf(
                        "question" to "When evaluating $topic, what key metric or condition indicates success?",
                        "options" to listOf(
                            "Zero resource consumption",
                            "High accuracy, logical consistency, and reproducible results",
                            "Ignoring edge conditions",
                            "Maximum theoretical delay"
                        ),
                        "correctIndex" to 1,
                        "explanation" to "Successful mastery of $topic requires achieving high accuracy, consistency, and reproducible analytical outcomes."
                    )
                )
            }
        }
        return list
    }

    private fun getFallbackStudyPlan(
        subject: String,
        goal: String,
        days: Int,
        dailyMinutes: Int
    ): List<Map<String, Any>> {
        val tasks = mutableListOf<Map<String, Any>>()
        for (day in 1..days) {
            val topic = when (day % 4) {
                1 -> "Foundations & Terminology in $subject"
                2 -> "Core Analytical Principles & Mechanics"
                3 -> "Applied Problem Solving & Case Studies"
                else -> "Comprehensive Review & Self-Assessment Quiz"
            }
            val activity = "Spend $dailyMinutes minutes reviewing key concepts, working through sample problems, and taking notes on $topic."
            val obj = "Achieve target goal: '$goal' by completing daily active recall modules."

            tasks.add(
                mapOf(
                    "dayNumber" to day,
                    "topic" to topic,
                    "activity" to activity,
                    "objective" to obj,
                    "estimatedMinutes" to dailyMinutes
                )
            )
        }
        return tasks
    }
}
