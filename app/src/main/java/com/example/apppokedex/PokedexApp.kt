package com.example.apppokedex

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Cores (iguais às do StyleSheet do App.js)
// ---------------------------------------------------------------------------
private val PokedexRed = Color(0xFFDC0A2D)
private val DarkRed = Color(0xFF8B0620)
private val DarkText = Color(0xFF1B2B21)
private val MutedText = Color(0xFF3A5A44)
private val ScreenGreen = Color(0xFFCFE8D5)
private val FrameGray = Color(0xFFE8E8E8)
private val ButtonDark = Color(0xFF2D2D2D)
private val ButtonBorder = Color(0xFF111111)
private val ErrorRed = Color(0xFFB00020)
private val PlaceholderGray = Color(0xFF888888)
private val TranslucentWhite = Color(0x99FFFFFF)   // rgba(255,255,255,0.6)
private val TranslucentBlack = Color(0x1F000000)   // rgba(0,0,0,0.12)

// Cores de cada tipo de pokémon
private val TypeColors = mapOf(
    "normal" to Color(0xFFA8A77A),
    "fire" to Color(0xFFEE8130),
    "water" to Color(0xFF6390F0),
    "electric" to Color(0xFFF7D02C),
    "grass" to Color(0xFF7AC74C),
    "ice" to Color(0xFF96D9D6),
    "fighting" to Color(0xFFC22E28),
    "poison" to Color(0xFFA33EA1),
    "ground" to Color(0xFFE2BF65),
    "flying" to Color(0xFFA98FF3),
    "psychic" to Color(0xFFF95587),
    "bug" to Color(0xFFA6B91A),
    "rock" to Color(0xFFB6A136),
    "ghost" to Color(0xFF735797),
    "dragon" to Color(0xFF6F35FC),
    "dark" to Color(0xFF705746),
    "steel" to Color(0xFFB7B7CE),
    "fairy" to Color(0xFFD685AD),
)

// Tradução dos nomes dos atributos
private val StatNames = mapOf(
    "hp" to "HP",
    "attack" to "Ataque",
    "defense" to "Defesa",
    "special-attack" to "Atq. Esp.",
    "special-defense" to "Def. Esp.",
    "speed" to "Velocidade",
)

// ---------------------------------------------------------------------------
// Tela principal
// ---------------------------------------------------------------------------
@Composable
fun PokedexApp() {
    var query by remember { mutableStateOf("") }
    var pokemon by remember { mutableStateOf<Pokemon?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    fun searchPokemon() {
        // Limpa o texto: tira espaços, deixa minúsculo, troca espaço por hífen
        val term = query.trim().lowercase().replace(Regex("\\s+"), "-")

        if (term.isEmpty()) {
            error = "Digite um nome ou número!"
            return
        }

        loading = true
        error = ""

        scope.launch {
            try {
                pokemon = PokeApi.fetchPokemon(term)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pokemon = null
                error = "Pokémon não encontrado. Tente outro nome ou número."
            } finally {
                loading = false
            }
        }
    }

    // paddingTop 45 / paddingHorizontal 14 do "container" do StyleSheet.
    // navigationBarsPadding + imePadding só evitam que a barra de navegação e o teclado cubram a tela.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PokedexRed)
            .navigationBarsPadding()
            .imePadding()
            .padding(top = 45.dp, start = 14.dp, end = 14.dp),
    ) {
        // ===== TOPO DA POKÉDEX (luzes) =====
        PokedexHeader()

        // ===== BARRA DE BUSCA =====
        SearchRow(
            query = query,
            onQueryChange = { query = it },
            onSearch = { searchPokemon() },
        )

        // ===== TELA DA POKÉDEX =====
        ScreenFrame(modifier = Modifier.weight(1f)) {
            val current = pokemon

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = PokedexRed,
                    strokeWidth = 3.dp,
                )
            }

            if (!loading && error.isNotEmpty()) {
                Text(
                    text = error,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = ErrorRed,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (!loading && current == null && error.isEmpty()) {
                Text(
                    text = "Digite o nome ou o número de um Pokémon e toque em BUSCAR.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MutedText,
                    fontSize = 15.sp,
                )
            }

            if (!loading && current != null) {
                PokemonCard(current)
            }
        }

        // ===== Detalhe decorativo embaixo =====
        PokedexFooter()
    }
}

// ---------------------------------------------------------------------------
// Topo (luzes)
// ---------------------------------------------------------------------------
@Composable
private fun PokedexHeader() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // luz grande azul com brilho
            Box(
                modifier = Modifier
                    .padding(end = 14.dp)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3B9DFF))
                    .border(4.dp, Color.White, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp, top = 10.dp)   // (borda 4 + margem 8) e (borda 4 + margem 6)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(TranslucentWhite),
                )
            }
            SmallLight(Color(0xFFFF5A5A))
            SmallLight(Color(0xFFFFD93B))
            SmallLight(Color(0xFF4ADE80))
        }

        // borderBottomWidth: 4 + marginBottom: 12
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(DarkRed),
        )
        Box(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SmallLight(color: Color) {
    Box(
        modifier = Modifier
            .padding(end = 8.dp)
            .size(16.dp)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, DarkRed, CircleShape),
    )
}

// ---------------------------------------------------------------------------
// Barra de busca
// ---------------------------------------------------------------------------
@Composable
private fun SearchRow(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val inputShape = RoundedCornerShape(10.dp)

    // height(IntrinsicSize.Min) faz o botão esticar até a altura do campo (alignItems: stretch do RN)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .height(IntrinsicSize.Min),
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = TextStyle(fontSize = 15.sp, color = Color.Black),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Search,
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                    onSearch()
                },
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(inputShape)
                        .background(Color.White)
                        .border(3.dp, DarkRed, inputShape)
                        // paddingHorizontal 14 + borda 3, paddingVertical 10 + borda 3
                        .padding(horizontal = 17.dp, vertical = 13.dp),
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Nome ou número (ex: pikachu, 25)",
                            color = PlaceholderGray,
                            fontSize = 15.sp,
                        )
                    }
                    innerTextField()
                }
            },
        )

        // TouchableOpacity: fica com opacidade 0.2 enquanto pressionado
        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        val buttonShape = RoundedCornerShape(10.dp)

        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .fillMaxHeight()
                .alpha(if (pressed) 0.2f else 1f)
                .clip(buttonShape)
                .background(ButtonDark)
                .border(3.dp, ButtonBorder, buttonShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onSearch,
                )
                .padding(horizontal = 19.dp),   // paddingHorizontal 16 + borda 3
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "BUSCAR",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Moldura + tela verde (ScrollView com conteúdo centralizado)
// ---------------------------------------------------------------------------
@Composable
private fun ScreenFrame(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val frameShape = RoundedCornerShape(18.dp)
    val screenShape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(frameShape)
            .background(FrameGray)
            .border(4.dp, DarkRed, frameShape)
            .padding(14.dp),   // padding 10 + borda 4
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(screenShape)
                .background(ScreenGreen)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            // flexGrow: 1 + justifyContent: 'center' -> centraliza quando cabe, rola quando não cabe
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

// ---------------------------------------------------------------------------
// Cartão do pokémon
// ---------------------------------------------------------------------------
@Composable
private fun PokemonCard(pokemon: Pokemon) {
    // Cor do primeiro tipo (para o fundo da imagem e das barras)
    val mainColor = pokemon.types.firstOrNull()?.let { TypeColors[it] } ?: Color.Transparent

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Número e nome
        Text(
            text = "Nº ${pokemon.id.toString().padStart(4, '0')}",
            color = MutedText,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
        Text(
            text = capitalizeWords(pokemon.name),
            modifier = Modifier.padding(bottom = 8.dp),
            color = DarkText,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
        )

        // Foto
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(mainColor)
                .padding(10.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.name,
                modifier = Modifier.size(220.dp),
                contentScale = ContentScale.Fit,   // resizeMode="contain"
            )
        }

        // Tipos
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            pokemon.types.forEach { type ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(TypeColors[type] ?: Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = capitalizeWords(type),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }

        // Altura e peso
        Row(modifier = Modifier.padding(bottom = 8.dp)) {
            InfoBox(value = "${formatTenths(pokemon.height)} m", label = "Altura")
            InfoBox(value = "${formatTenths(pokemon.weight)} kg", label = "Peso")
        }

        // Habilidades
        Text(
            text = "Habilidades",
            modifier = Modifier
                .align(Alignment.Start)
                .padding(top = 10.dp, bottom = 6.dp),
            color = DarkText,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
        Text(
            text = pokemon.abilities.joinToString("  •  ") { capitalizeWords(it.replaceFirst("-", " ")) },
            modifier = Modifier.align(Alignment.Start),
            color = DarkText,
            fontSize = 14.sp,
        )

        // Atributos (barras)
        Text(
            text = "Atributos",
            modifier = Modifier
                .align(Alignment.Start)
                .padding(top = 10.dp, bottom = 6.dp),
            color = DarkText,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
        pokemon.stats.forEach { stat ->
            val fraction = (stat.baseStat / 150f).coerceIn(0f, 1f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = StatNames[stat.name] ?: stat.name,
                    modifier = Modifier.width(90.dp),
                    color = DarkText,
                    fontSize = 13.sp,
                )
                Text(
                    text = stat.baseStat.toString(),
                    modifier = Modifier.width(32.dp),
                    color = DarkText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(TranslucentBlack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(RoundedCornerShape(5.dp))
                            .background(mainColor),
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoBox(value: String, label: String) {
    Column(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(TranslucentWhite)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = DarkText,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
        )
        Text(
            text = label,
            color = MutedText,
            fontSize = 12.sp,
        )
    }
}

// ---------------------------------------------------------------------------
// Rodapé decorativo
// ---------------------------------------------------------------------------
@Composable
private fun PokedexFooter() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .padding(end = 16.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(ButtonDark),
        )
        repeat(2) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(width = 44.dp, height = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(DarkRed),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Helpers que reproduzem o comportamento do JavaScript / React Native
// ---------------------------------------------------------------------------

/**
 * textTransform: 'capitalize' do React Native: coloca em maiúscula a primeira letra de cada "palavra".
 * Hífen e espaço separam palavras (ex.: "mr-mime" -> "Mr-Mime", "lightning rod" -> "Lightning Rod").
 */
private fun capitalizeWords(text: String): String {
    val result = StringBuilder(text.length)
    var startOfWord = true
    for (ch in text) {
        result.append(if (startOfWord && ch.isLetter()) ch.uppercaseChar() else ch)
        startOfWord = !ch.isLetterOrDigit()
    }
    return result.toString()
}

/**
 * Equivale a `valor / 10` do JavaScript impresso como texto: 7 vira "0.7", 70 vira "7" (e não "7.0").
 */
private fun formatTenths(value: Int): String =
    if (value % 10 == 0) (value / 10).toString() else "${value / 10}.${value % 10}"
