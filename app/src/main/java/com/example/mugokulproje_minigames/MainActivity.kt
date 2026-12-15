package com.example.mugokulproje_minigames

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mugokulproje_minigames.ui.oyunlar.*
import kotlinx.coroutines.delay

enum class Ekranlar {
    Acilis, Menu, Xox, Tkm, Kostebek, Wordle
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AnaUygulama()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnaUygulama() {
    var gecerliEkran by remember { mutableStateOf(Ekranlar.Acilis) }

    Scaffold(
        topBar = {
            if (gecerliEkran != Ekranlar.Menu && gecerliEkran != Ekranlar.Acilis) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (gecerliEkran) {
                                Ekranlar.Xox -> stringResource(R.string.oyun_xox)
                                Ekranlar.Tkm -> stringResource(R.string.oyun_tkm)
                                Ekranlar.Kostebek -> stringResource(R.string.oyun_kostebek)
                                Ekranlar.Wordle -> stringResource(R.string.oyun_wordle)
                                else -> ""
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                    },
                    navigationIcon = {
                        TextButton(onClick = { gecerliEkran = Ekranlar.Menu }) {
                            Text(text = stringResource(R.string.menuye_don), fontWeight = FontWeight.Bold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (gecerliEkran) {
                Ekranlar.Acilis -> AcilisEkran(onBitti = { gecerliEkran = Ekranlar.Menu })
                Ekranlar.Menu -> AnaMenu(onSecim = { gecerliEkran = it })
                Ekranlar.Xox -> XoxEkran()
                Ekranlar.Tkm -> TasKagitMakasEkran()
                Ekranlar.Kostebek -> KostebekVurmaEkran()
                Ekranlar.Wordle -> MiniWordleEkran()
            }
        }
    }
}

@Composable
fun AcilisEkran(onBitti: () -> Unit) {
    var basla by remember { mutableStateOf(false) }
    
    val olcek by animateFloatAsState(
        targetValue = if (basla) 1.5f else 0.5f,
        animationSpec = tween(durationMillis = 1000), label = ""
    )
    val seffaflik by animateFloatAsState(
        targetValue = if (basla) 1f else 0f,
        animationSpec = tween(durationMillis = 1000), label = ""
    )

    LaunchedEffect(Unit) {
        basla = true
        delay(1500) // 1.5 saniye ekranda kalacak
        onBitti()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🎮", 
                fontSize = 80.sp, 
                modifier = Modifier.scale(olcek).alpha(seffaflik)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.ana_baslik),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.alpha(seffaflik),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AnaMenu(onSecim: (Ekranlar) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 24.dp, top = 32.dp)
            ) {
                Text(
                    text = stringResource(R.string.ana_baslik),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.oyun_sec_metin),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        item { MenuKarti(stringResource(R.string.oyun_xox), stringResource(R.string.aciklama_xox), "❌⭕") { onSecim(Ekranlar.Xox) } }
        item { MenuKarti(stringResource(R.string.oyun_tkm), stringResource(R.string.aciklama_tkm), "🪨📄✂️") { onSecim(Ekranlar.Tkm) } }
        item { MenuKarti(stringResource(R.string.oyun_kostebek), stringResource(R.string.aciklama_kostebek), "🐹🔨") { onSecim(Ekranlar.Kostebek) } }
        item { MenuKarti(stringResource(R.string.oyun_wordle), stringResource(R.string.aciklama_wordle), "🔤") { onSecim(Ekranlar.Wordle) } }
    }
}

@Composable
private fun MenuKarti(baslik: String, altBaslik: String, ikon: String, onTikla: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.9f)
            .clickable(onClick = onTikla),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = ikon, fontSize = 48.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = baslik,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = altBaslik,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}
