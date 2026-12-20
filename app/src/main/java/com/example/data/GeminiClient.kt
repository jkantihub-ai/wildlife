package com.example.data

import android.util.Log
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

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Calls Gemini to analyze a submitted photo of a wildlife specimen.
     * We pass the species suggestion, caption, and camera details to receive a fully polished
     * field note with details, scientific classification, interesting facts, and camera gear hints.
     */
    suspend fun analyzeSighting(
        species: String,
        caption: String,
        gear: String,
        cameraSettings: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Defensive check for missing/mock key
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.startsWith("placeholder")) {
            Log.w(TAG, "Gemini API key is unconfigured. Falling back to offline template.")
            return@withContext getOfflineAnalysis(species)
        }

        try {
            val systemInstructions = "You are a world-class wildlife biologist, taxonomic expert, and wildlife photography instructor. " +
                    "Generate a concise, authoritative field analysis of a spotted animal. Include scientific classification (family, genus), " +
                    "interesting dynamic behavioral traits, photographic tips for capturing this species (e.g. ideal lenses or time to shoot), " +
                    "and conservation status. Keep it well-formed in brief paragraphs, maximum 200 words."

            val prompt = "Wildlife photographers just spotted: $species\n" +
                    "Photographer caption: \"$caption\"\n" +
                    "Gear used: $gear with settings: $cameraSettings\n\n" +
                    "Please generate our 'Field Naturalist Note' details."

            // Build JSON matching the Gemini single-turn API structure
            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val textPart = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(textPart)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                val systemInstructionObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val textPart = JSONObject().apply {
                            put("text", systemInstructions)
                        }
                        put(textPart)
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemInstructionObj)

                val generationConfig = JSONObject().apply {
                    put("temperature", 0.4)
                }
                put("generationConfig", generationConfig)
            }

            val requestBody = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errCode = response.code
                    Log.e(TAG, "HTTP error $errCode from Gemini API. Falling back.")
                    return@withContext getOfflineAnalysis(species)
                }

                val responseBodyStr = response.body?.string() ?: ""
                if (responseBodyStr.isEmpty()) {
                    return@withContext getOfflineAnalysis(species)
                }

                val parentJson = JSONObject(responseBodyStr)
                val candidates = parentJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "No text generated.")
                    }
                }
                return@withContext getOfflineAnalysis(species)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API exception: ${e.message}", e)
            return@withContext getOfflineAnalysis(species)
        }
    }

    /**
     * Beautiful offline fallback templates for wildlife species.
     */
    private fun getOfflineAnalysis(species: String): String {
        val lower = species.lowercase().trim()
        return when {
            lower.contains("alligator") || lower.contains("gator") -> {
                "**Taxon Note:** *Alligator mississippiensis* (Family Alligatoridae)\n\n" +
                        "**Behavior:** American Alligators are apex freshwater predators, keeping swamp ecosystems balanced. They are ectothermic and regulate body temperature by basking on marsh banks during early daylight.\n\n" +
                        "**Photographer's Tip:** Shoot from a low, safe vantage point (like a boardwalk fence) to capture reflection depth. A telephoto lens (600mm) is ideal. High speed shutter is recommended if they snap water."
            }
            lower.contains("turtle") || lower.contains("cooter") -> {
                "**Taxon Note:** *Pseudemys floridana* (Family Emydidae)\n\n" +
                        "**Behavior:** Peninsula Cooters are herbivorous freshwater turtles. They bask sequentially on half-submerged timber to increase core digestion. Highly timid, sliding under at the slightest heavy stride.\n\n" +
                        "**Photographer's Tip:** Creep extremely slowly. A polarizing filter is absolute magic here—it cuts the glare off the shell and water surface, revealing deep jade markings."
            }
            lower.contains("eagle") || lower.contains("haliaeetus") -> {
                "**Taxon Note:** *Haliaeetus leucocephalus* (Family Accipitridae)\n\n" +
                        "**Behavior:** Bald Eagles build the largest tree-nests of any animal. They soar on warm thermal currents, utilizing binocular vision with 4x human resolution to lock onto surface fish.\n\n" +
                        "**Photographer's Tip:** Use shutter priority mode (at least 1/2000s) to freeze high-velocity wing expansions. Frame against blue and white cloud gradients for majestic contrast."
            }
            lower.contains("egret") || lower.contains("heron") -> {
                "**Taxon Note:** *Ardea alba* (Family Ardeidae)\n\n" +
                        "**Behavior:** Great Egrets hunt with explosive, lightning-fast neck strikes, spearing minnows, frogs, and grasshoppers. They nest colonially in tall tree canopies.\n\n" +
                        "**Photographer's Tip:** Under-expose by -0.3 or -0.7 EV. White plumage is highly prone to blowing out in bright morning light. Focus on the eye and catch the yellow dual-iris."
            }
            lower.contains("deer") || lower.contains("buck") -> {
                "**Taxon Note:** *Odocoileus virginianus* (Family Cervidae)\n\n" +
                        "**Behavior:** White-tailed deer are highly alert forest ruminants. When startled, they erect their tails, exposing white warning signals to warn nearby herd members.\n\n" +
                        "**Photographer's Tip:** Shoot during twilight or golden hours using a wide aperture (f/2.8 - f/4) for soft, buttery woodland background bokeh that separates their tan coat."
            }
            lower.contains("kingfisher") -> {
                "**Taxon Note:** *Megaceryle alcyon* (Family Alcedinidae)\n\n" +
                        "**Behavior:** Belted Kingfishers maintain fierce territories along streambanks, diving headfirst to spear fingerlings. Their nesting tunnels can decline up to 8 feet into dirt banks.\n\n" +
                        "**Photographer's Tip:** Extremely fast birds. Pre-focus on a standard, recurring fishing perch branch and set continuous burst shooting to catch the entry splash."
            }
            else -> {
                "**Field Naturalist Observation Note**\n\n" +
                        "**Taxon Detail:** This specimen is logged under our Wildlife Walk Album. Inhabits local wet-meadow edge buffers and canopy structures.\n\n" +
                        "**Behaviors:** Active primarily during early diurnal peaks. Displays acute sensory awareness of human trails.\n\n" +
                        "**Photographic Insights:** Use continuous tracking autofocus (AF-C). Try shooting at an aperture of f/5.6 or wider to isolate high-fidelity fur/feather details while preserving native habitat context."
            }
        }
    }
}
