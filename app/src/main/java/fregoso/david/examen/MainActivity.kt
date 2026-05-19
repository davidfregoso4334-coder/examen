package fregoso.david.examen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import fregoso.david.examen.ui.theme.ExamenTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// --- 1. MODELO DE DATOS ---
data class Character(
    val id: Int,
    val name: String,
    val gender: String?,
    val image: String?,
    val firstEpisode: String?
)

// --- 2. INTERFAZ RETROFIT ---
interface BobsBurgersApi {
    @GET("characters")
    suspend fun getCharacters(): List<Character>
}

// --- 3. OBJETO SINGLETON PARA RETROFIT ---
object RetrofitInstance {
    val api: BobsBurgersApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://bobsburgers-api.herokuapp.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BobsBurgersApi::class.java)
    }
}

// --- 4. ACTIVIDAD PRINCIPAL ---
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExamenTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Bob's Burgers Characters") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.primary,
                            )
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    CharacterScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// --- 5. PANTALLA DE LISTADO ---
@Composable
fun CharacterScreen(modifier: Modifier = Modifier) {
    var characters by remember { mutableStateOf<List<Character>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    // Llamada a la API al iniciar la pantalla
    LaunchedEffect(Unit) {
        try {
            characters = RetrofitInstance.api.getCharacters()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            isError = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (isError) {
            Text(
                text = "Error al cargar datos. Revisa tu conexión.",
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.error
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(characters) { character ->
                    CharacterItem(character)
                }
            }
        }
    }
}

// --- 6. ITEM DE LA LISTA ---
@Composable
fun CharacterItem(character: Character) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen del personaje usando Coil
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .size(80.dp)
                    .padding(end = 16.dp),
                contentScale = ContentScale.Fit
            )

            Column {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Género: ${character.gender ?: "No mencionado"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "1er Episodio: ${character.firstEpisode ?: "N/A"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}