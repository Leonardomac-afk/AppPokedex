package com.example.apppokedex

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class PokemonStat(
    val name: String,
    val baseStat: Int,
)

data class Pokemon(
    val id: Int,
    val name: String,
    val height: Int,            // em decímetros (a API devolve assim)
    val weight: Int,            // em hectogramas
    val types: List<String>,
    val abilities: List<String>,
    val stats: List<PokemonStat>,
    val imageUrl: String?,
)

object PokeApi {

    /**
     * Equivalente a: fetch(`https://pokeapi.co/api/v2/pokemon/${term}`)
     * Lança exceção se a resposta não for 2xx (o mesmo que `!response.ok`) ou se houver erro de rede.
     */
    suspend fun fetchPokemon(term: String): Pokemon = withContext(Dispatchers.IO) {
        val url = URL("https://pokeapi.co/api/v2/pokemon/${Uri.encode(term)}")
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000

            if (connection.responseCode !in 200..299) {
                throw Exception("Não encontrado")
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(JSONObject(body))
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(json: JSONObject): Pokemon {
        val typesArray = json.getJSONArray("types")
        val types = List(typesArray.length()) { i ->
            typesArray.getJSONObject(i).getJSONObject("type").getString("name")
        }

        val abilitiesArray = json.getJSONArray("abilities")
        val abilities = List(abilitiesArray.length()) { i ->
            abilitiesArray.getJSONObject(i).getJSONObject("ability").getString("name")
        }

        val statsArray = json.getJSONArray("stats")
        val stats = List(statsArray.length()) { i ->
            val item = statsArray.getJSONObject(i)
            PokemonStat(
                name = item.getJSONObject("stat").getString("name"),
                baseStat = item.getInt("base_stat"),
            )
        }

        // pokemon.sprites.other['official-artwork'].front_default || pokemon.sprites.front_default
        val sprites = json.getJSONObject("sprites")
        val artwork = sprites
            .optJSONObject("other")
            ?.optJSONObject("official-artwork")
            ?.stringOrNull("front_default")
        val image = artwork ?: sprites.stringOrNull("front_default")

        return Pokemon(
            id = json.getInt("id"),
            name = json.getString("name"),
            height = json.getInt("height"),
            weight = json.getInt("weight"),
            types = types,
            abilities = abilities,
            stats = stats,
            imageUrl = image,
        )
    }

    // optString devolve "null" (texto) quando o JSON tem null, então checamos isNull antes.
    private fun JSONObject.stringOrNull(key: String): String? =
        if (isNull(key)) null else getString(key)
}
