package com.gioro.pokeapicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gioro.pokeapicacion.BuildConfig
import com.gioro.pokeapicacion.data.PokemonRepository
import com.gioro.pokeapicacion.data.local.model.ChatMessage
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class AssistantViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val myApiKey = BuildConfig.API_Key

    private var allPokemonNames: List<String> = emptyList()

    private val geminiModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = myApiKey
        )
    }

    init {
        viewModelScope.launch {
            repository.getAllPokemon().collect { list ->
                allPokemonNames = list.map { it.pokemon.name.lowercase() }
            }
        }
        addBotMessage(
            "¡Hola! Soy tu Pokédex IA Híbrida.\n\n" +
                    "1. Pregúntame datos técnicos (peso, altura) y te responderé offline.\n" +
                    "2. Pregúntame ubicaciones o estrategias y consultaré a la nube."
        )
    }

    fun sendMessage(text: String) {
        val userMsg = ChatMessage(text, true)
        _messages.value = _messages.value + userMsg

        processHybridQuery(text)
    }

    private fun processHybridQuery(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val lowerQuery = query.lowercase()

            val detectedName = allPokemonNames.sortedByDescending { it.length }.find { lowerQuery.contains(it) }
            val isBasicStat = lowerQuery.contains("peso") || lowerQuery.contains("weight") ||
                    lowerQuery.contains("altura") || lowerQuery.contains("height") ||
                    lowerQuery.contains("tipo") || lowerQuery.contains("type") ||
                    lowerQuery.contains("habilidad") || lowerQuery.contains("ability")

            if (detectedName != null && isBasicStat) {
                val pokemonDetail = repository.getPokemonDetailByName(detectedName)
                if (pokemonDetail != null && pokemonDetail.pokemon.height != 0) {
                    respondWithLocalData(lowerQuery, pokemonDetail)
                    _isLoading.value = false
                    return@launch
                }
            }

            callGeminiCloud(query)
        }
    }

    private suspend fun callGeminiCloud(query: String) {
        if (myApiKey.isBlank() || myApiKey == "SIN_CLAVE") {
            addBotMessage(
                "La búsqueda con IA no está disponible porque no se ha configurado una API Key. " +
                        "Puedes seguir consultando datos locales (peso, altura, tipo o habilidades)."
            )
            _isLoading.value = false
            return
        }

        try {
            val prompt = """
                Actúa como un experto profesor Pokémon. Responde a la siguiente pregunta del usuario: "$query".
                
                Reglas:
                1. Sé preciso y útil.
                2. Si preguntan por ubicaciones de captura, especifica el juego/generación.
                3. AL FINAL de tu respuesta, añade obligatoriamente una sección llamada "Fuentes Recomendadas:" con enlaces web reales (como wikidex.net, serebii.net o bulbapedia) donde se pueda verificar esta información.
            """.trimIndent()

            val response = geminiModel.generateContent(prompt)

            response.text?.let { output ->
                addBotMessage(output)
            } ?: addBotMessage("La IA no devolvió respuesta.")

        } catch (e: Exception) {
            addBotMessage("Error de conexión con la IA: ${e.localizedMessage} \n Intenta preguntar algo básico sobre un Pokémon de tu equipo.")
        } finally {
            _isLoading.value = false
        }
    }

    private fun respondWithLocalData(query: String, data: PopulatedPokemon) {
        val name = data.pokemon.name.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
        }

        val responseText = when {
            query.contains("pesa") || query.contains("peso") || query.contains("weight") -> {
                "$name pesa ${data.pokemon.weight / 10.0} kg. (Dato Local)"
            }
            query.contains("mide") || query.contains("altura") || query.contains("alto") || query.contains("height") -> {
                "$name mide ${data.pokemon.height / 10.0} m. (Dato Local)"
            }
            query.contains("tipo") || query.contains("element") -> {
                val types = data.types.joinToString(", ") { it.name.replaceFirstChar { char -> char.uppercase() } }
                "$name es de tipo: $types. (Dato Local)"
            }
            query.contains("habilidad") || query.contains("ability") -> {
                val abilities = data.abilities.joinToString(", ") { it.name.replaceFirstChar { char -> char.uppercase() } }
                "Sus habilidades son: $abilities. (Dato Local)"
            }
            else -> "Datos locales insuficientes."
        }
        addBotMessage(responseText)
    }

    private fun addBotMessage(text: String) {
        val botMsg = ChatMessage(text, false)
        _messages.value = _messages.value + botMsg
    }
}

class AssistantViewModelFactory(private val repository: PokemonRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AssistantViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AssistantViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}