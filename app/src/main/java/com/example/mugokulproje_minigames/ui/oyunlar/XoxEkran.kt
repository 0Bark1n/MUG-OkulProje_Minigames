package com.example.mugokulproje_minigames.ui.oyunlar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mugokulproje_minigames.R
import kotlinx.coroutines.delay

val RenkX = Color(0xFFEF5350)
val RenkO = Color(0xFF42A5F5)
val TahtaArkaPlan = Color(0xFF37474F)
val KutuRengi = Color(0xFF263238)

@Composable
fun XoxEkran() {
    val titresim = LocalHapticFeedback.current
    var tahta by remember { mutableStateOf(List(9) { "" }) }
    var oyuncuSirasi by remember { mutableStateOf(true) }
    var skorSen by remember { mutableIntStateOf(0) }
    var skorBot by remember { mutableIntStateOf(0) }
    
    val kazanan = xoxKazananKontrol(tahta)
    val berabereMi = tahta.none { it.isEmpty() } && kazanan == null

    // Bot Mantığı
    LaunchedEffect(oyuncuSirasi, tahta) {
        if (!oyuncuSirasi && kazanan == null && !berabereMi) {
            delay(600)
            val bosKutular = tahta.indices.filter { tahta[it].isEmpty() }
            if (bosKutular.isNotEmpty()) {
                val botHamlesi = bosKutular.random()
                tahta = tahta.toMutableList().also { it[botHamlesi] = "O" }
                val yeniKazanan = xoxKazananKontrol(tahta)
                if (yeniKazanan == "O") skorBot++
                oyuncuSirasi = true
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SkorGostergesi(isim = stringResource(R.string.skor_sen), skor = skorSen, renk = RenkX)
            SkorGostergesi(isim = stringResource(R.string.skor_bot), skor = skorBot, renk = RenkO)
        }
        
        Spacer(modifier = Modifier.height(24.dp))

        val durumMetni = when {
            kazanan != null -> stringResource(R.string.xox_kazanan, kazanan)
            berabereMi -> stringResource(R.string.xox_berabere)
            oyuncuSirasi -> stringResource(R.string.xox_sira_sen)
            else -> stringResource(R.string.xox_sira_bot)
        }

        Text(
            text = durumMetni,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(320.dp)
                .background(TahtaArkaPlan, RoundedCornerShape(24.dp))
                .padding(12.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(tahta) { indeks, deger ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(KutuRengi)
                            .clickable(enabled = deger.isEmpty() && kazanan == null && oyuncuSirasi) {
                                titresim.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                tahta = tahta.toMutableList().also { it[indeks] = "X" }
                                val guncelKazanan = xoxKazananKontrol(tahta)
                                if (guncelKazanan == "X") skorSen++
                                oyuncuSirasi = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (deger.isNotEmpty()) {
                            Text(
                                text = deger,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                color = if (deger == "X") RenkX else RenkO
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { 
                titresim.performHapticFeedback(HapticFeedbackType.LongPress)
                tahta = List(9) { "" }
                oyuncuSirasi = true 
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (kazanan != null || berabereMi) stringResource(R.string.yeni_tur) else stringResource(R.string.sifirla),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SkorGostergesi(isim: String, skor: Int, renk: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = isim, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = renk)
        Text(text = skor.toString(), fontSize = 32.sp, fontWeight = FontWeight.Black, color = renk)
    }
}

private fun xoxKazananKontrol(t: List<String>): String? {
    val cizgiler = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )
    for ((a, c, d) in cizgiler) {
        if (t[a].isNotEmpty() && t[a] == t[c] && t[a] == t[d]) return t[a]
    }
    return null
}
