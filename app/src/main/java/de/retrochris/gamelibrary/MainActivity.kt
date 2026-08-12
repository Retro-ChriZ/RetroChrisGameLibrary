package de.retrochris.gamelibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Game(
    val title: String,
    val platform: String,
    val year: Int,
    val cover: Int,
    val rating: Int
)

data class Category(
    val name: String,
    val subtitle: String,
    val logoText: String,
    val count: Int,
    val games: List<Game>
)

val demoGames = listOf(
    Game("Super Mario", "Nintendo", 2024, R.drawable.nintendo_demo, 5),
    Game("Zelda 64", "Nintendo 64", 1998, R.drawable.n64_demo, 5),
    Game("Gran Turismo", "PlayStation 2", 2004, R.drawable.ps2_demo, 5),
    Game("Retro Racing", "PlayStation 4", 2018, R.drawable.ps4_demo, 4),
    Game("Forza Demo", "Xbox", 2020, R.drawable.xbox_demo, 4),
    Game("Sonic Retro", "Sega", 1994, R.drawable.sega_demo, 5)
)

val categories = listOf(
    Category("Nintendo", "Meine Nintendo-Sammlung", "N", 2, demoGames.filter { it.platform == "Nintendo" || it.platform == "Nintendo 64" }),
    Category("PlayStation", "Meine PlayStation-Sammlung", "PS", 2, demoGames.filter { it.platform.startsWith("PlayStation") }),
    Category("Xbox", "Meine Xbox-Sammlung", "X", 1, demoGames.filter { it.platform == "Xbox" }),
    Category("Sega", "Meine Sega-Sammlung", "S", 1, demoGames.filter { it.platform == "Sega" })
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RetroChrisApp() }
    }
}

@Composable
fun RetroChrisApp() {
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedGame by remember { mutableStateOf<Game?>(null) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color(0xFF090A0F),
            surface = Color(0xFF12141B),
            primary = Color(0xFFE8E8FF),
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        when {
            selectedGame != null -> GameDetail(
                game = selectedGame!!,
                onBack = { selectedGame = null }
            )
            selectedCategory != null -> CategoryScreen(
                category = selectedCategory!!,
                onBack = { selectedCategory = null },
                onGame = { selectedGame = it }
            )
            else -> HomeScreen(
                onCategory = { selectedCategory = it },
                onGame = { selectedGame = it }
            )
        }
    }
}

@Composable
fun HomeScreen(onCategory: (Category) -> Unit, onGame: (Game) -> Unit) {
    val featured = categories.flatMap { it.games }.random()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
            Text("RETRO-CHRIS", fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text("GAME LIBRARY", fontSize = 14.sp, letterSpacing = 4.sp, color = Color.LightGray)
            Spacer(Modifier.height(18.dp))
            Text("Meine Games. Meine Erinnerungen.", color = Color(0xFFBFC3D0))
        }

        FeaturedGame(game = featured, onClick = { onGame(featured) })

        Text(
            "SAMMLUNGEN",
            modifier = Modifier.padding(start = 20.dp, top = 28.dp, bottom = 12.dp),
            fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = Color(0xFF9DA3B5)
        )

        categories.forEach { category ->
            CategoryCard(category = category, onClick = { onCategory(category) })
        }
    }
}

@Composable
fun FeaturedGame(game: Game, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CoverImage(game.cover, Modifier.size(width = 128.dp, height = 180.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text("ZUFÄLLIGES HIGHLIGHT", fontSize = 11.sp, color = Color(0xFF9DA3B5), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(game.title, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text(game.platform, color = Color(0xFFBFC3D0))
                Spacer(Modifier.height(10.dp))
                Text("★".repeat(game.rating), fontSize = 17.sp)
            }
        }
    }
}

@Composable
fun CategoryCard(category: Category, onClick: () -> Unit) {
    val featured = category.games.random()
    Card(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 7.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.height(170.dp)) {
            Box(
                modifier = Modifier
                    .width(105.dp)
                    .fillMaxHeight()
                    .background(Brush.linearGradient(listOf(Color(0xFF1F2430), Color(0xFF101218)))),
                contentAlignment = Alignment.Center
            ) {
                Text(category.logoText, fontSize = 32.sp, fontWeight = FontWeight.Black)
            }
            CoverImage(featured.cover, Modifier.width(118.dp).fillMaxHeight())
            Column(modifier = Modifier.padding(16.dp).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                Text(category.name, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(category.subtitle, color = Color(0xFFBFC3D0), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(10.dp))
                Text("${category.count} Spiele", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun CategoryScreen(category: Category, onBack: () -> Unit, onGame: (Game) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(category.name, onBack)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(category.games) { game ->
                Column(modifier = Modifier.clickable { onGame(game) }) {
                    CoverImage(game.cover, Modifier.fillMaxWidth().aspectRatio(0.72f))
                    Spacer(Modifier.height(8.dp))
                    Text(game.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(game.platform, color = Color(0xFF9DA3B5), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun GameDetail(game: Game, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        TopBar("Spieldetails", onBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CoverImage(game.cover, Modifier.width(210.dp).aspectRatio(0.71f))
            Spacer(Modifier.height(20.dp))
            Text(game.title, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text(game.platform, color = Color(0xFFBFC3D0))
            Spacer(Modifier.height(18.dp))
            Text("★".repeat(game.rating), fontSize = 23.sp)
            Spacer(Modifier.height(18.dp))
            InfoRow("Erscheinungsjahr", game.year.toString())
            InfoRow("Plattform", game.platform)
            InfoRow("Bewertung", "${game.rating} / 5")
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color(0xFF9DA3B5))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("‹", fontSize = 36.sp, modifier = Modifier.clickable { onBack() })
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CoverImage(resId: Int, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        painter = painterResource(resId),
        contentDescription = null,
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        contentScale = ContentScale.Crop
    )
}
