package com.example.mugokulproje_minigames.ui.oyunlar

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mugokulproje_minigames.R
import kotlinx.coroutines.delay
import kotlin.random.Random

val CimRengi = Color(0xFF2E7D32)
val DelikRengi = Color(0xFF1E1E1E)

@Composable
fun KostebekVurmaEkran() {
    val baglam = LocalContext.current
    val titresim = LocalHapticFeedback.current
    val hafiza = baglam.getSharedPreferences("OyunSkorlari", Context.MODE_PRIVATE)

    var skor by remember { mutableIntStateOf(0) }
    var enIyiSkor by remember { mutableIntStateOf(hafiza.getInt("kostebek_en_iyi", 0)) }
    var kalanSure by remember { mutableIntStateOf(30) }
    var aktifKostebekIndeksi by remember { mutableIntStateOf(-1) }
    var oyunOynaniyor by remember { mutableStateOf(false) }

    LaunchedEffect(oyunOynaniyor) {
        if (oyunOynaniyor) {
            while (kalanSure > 0) {
                delay(1000)
                kalanSure--
            }
            oyunOynaniyor = false
            aktifKostebekIndeksi = -1
            
            if (skor > enIyiSkor) {
                enIyiSkor = skor
                hafiza.edit().putInt("kostebek_en_iyi", enIyiSkor).apply()
            }
        }
    }

    LaunchedEffect(oyunOynaniyor, kalanSure) {
        if (oyunOynaniyor && kalanSure > 0) {
            aktifKostebekIndeksi = Random.nextInt(9)
            delay(400L + Random.nextLong(400L))
            aktifKostebekIndeksi = -1
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Bilgi Paneli
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⏳", fontSize = 24.sp)
                Text(stringResource(R.string.kostebek_kalan_sure, kalanSure), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏆", fontSize = 24.sp)
                Text(stringResource(R.string.kostebek_skor, skor), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⭐", fontSize = 24.sp)
                Text(stringResource(R.string.kostebek_en_iyi, enIyiSkor), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        if (!oyunOynaniyor && kalanSure == 0) {
            Text(stringResource(R.string.kostebek_oyun_bitti), fontSize = 32.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.error)
        } else {
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Oyun Alanı
        Box(
            modifier = Modifier
                .size(340.dp)
                .background(CimRengi, RoundedCornerShape(32.dp))
                .padding(16.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(9) { indeks ->
                    val kostebekMi = indeks == aktifKostebekIndeksi
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(DelikRengi)
                            .clickable(
                                enabled = oyunOynaniyor && kostebekMi,
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                if (kostebekMi) {
                                    titresim.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    skor++
                                    aktifKostebekIndeksi = -1 // Vuruldu, gizle
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (kostebekMi) {
                            Text("🐹", fontSize = 56.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                titresim.performHapticFeedback(HapticFeedbackType.LongPress)
                skor = 0
                kalanSure = 30
                oyunOynaniyor = true
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (kalanSure == 30 && !oyunOynaniyor) stringResource(R.string.kostebek_basla) else stringResource(R.string.kostebek_yeniden_baslat),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
