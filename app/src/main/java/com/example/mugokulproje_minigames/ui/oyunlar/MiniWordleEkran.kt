package com.example.mugokulproje_minigames.ui.oyunlar

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mugokulproje_minigames.R

val KLAVYE_SATIRLARI = listOf(
    listOf("E", "R", "T", "Y", "U", "I", "O", "P", "Ğ", "Ü"),
    listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "Ş", "İ"),
    listOf("Enter", "Z", "C", "V", "B", "N", "M", "Ö", "Ç", "Sil")
)

val RenkDogru = Color(0xFF538D4E)
val RenkVar = Color(0xFFB59F3B)
val RenkYok = Color(0xFF3A3A3C)
val RenkBos = Color(0xFF818384)

@Composable
fun MiniWordleEkran() {
    val baglam = LocalContext.current
    val titresim = LocalHapticFeedback.current
    val kelimeHavuzu = stringArrayResource(R.array.wordle_gecerli_kelimeler).toList()
    val gecersizKelimeMetni = stringResource(R.string.wordle_gecersiz_kelime)
    
    var hedefKelime by remember { mutableStateOf(kelimeHavuzu.random()) }
    var tahminler by remember { mutableStateOf(List(6) { "" }) }
    var gecerliDeneme by remember { mutableIntStateOf(0) }
    var oyunBitti by remember { mutableStateOf(false) }
    var oyunKazanildi by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Izgara (Grid)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 0 until 6) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tahmin = tahminler[i].padEnd(5, ' ')
                    for (j in 0 until 5) {
                        val harf = tahmin[j].toString()
                        
                        val (arkaPlanRengi, cerceveRengi, yaziRengi) = when {
                            i >= gecerliDeneme -> Triple(Color.Transparent, RenkBos, MaterialTheme.colorScheme.onSurface)
                            hedefKelime[j].toString() == harf -> Triple(RenkDogru, RenkDogru, Color.White)
                            hedefKelime.contains(harf) -> Triple(RenkVar, RenkVar, Color.White)
                            else -> Triple(RenkYok, RenkYok, Color.White)
                        }

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(arkaPlanRengi, RoundedCornerShape(8.dp))
                                .border(2.dp, cerceveRengi, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(harf, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = yaziRengi)
                        }
                    }
                }
            }
        }

        if (oyunBitti) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val bitisMetni = if (oyunKazanildi) stringResource(R.string.wordle_tebrikler) else stringResource(R.string.wordle_kaybettiniz, hedefKelime)
                Text(
                    text = bitisMetni, 
                    fontSize = 24.sp, 
                    fontWeight = FontWeight.Black, 
                    color = if (oyunKazanildi) RenkDogru else MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        hedefKelime = kelimeHavuzu.random()
                        tahminler = List(6) { "" }
                        gecerliDeneme = 0
                        oyunBitti = false
                        oyunKazanildi = false
                    },
                    modifier = Modifier.height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.wordle_tekrar_oyna), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Klavye
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (satir in KLAVYE_SATIRLARI) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (tus in satir) {
                            val islemTusuMu = tus == "Enter" || tus == "Sil"
                            val tusAgirligi = if (islemTusuMu) 1.5f else 1f
                            
                            ElevatedButton(
                                onClick = {
                                    titresim.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (tus == "Enter") {
                                        val girilenKelime = tahminler[gecerliDeneme]
                                        if (girilenKelime.length == 5) {
                                            // Kelime doğrulama kontrolü
                                            if (kelimeHavuzu.contains(girilenKelime)) {
                                                if (girilenKelime == hedefKelime) {
                                                    oyunKazanildi = true
                                                    oyunBitti = true
                                                } else if (gecerliDeneme == 5) {
                                                    oyunBitti = true
                                                } else {
                                                    gecerliDeneme++
                                                }
                                            } else {
                                                Toast.makeText(baglam, gecersizKelimeMetni, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    } else if (tus == "Sil") {
                                        if (tahminler[gecerliDeneme].isNotEmpty()) {
                                            tahminler = tahminler.toMutableList().apply {
                                                this[gecerliDeneme] = this[gecerliDeneme].dropLast(1)
                                            }
                                        }
                                    } else {
                                        if (tahminler[gecerliDeneme].length < 5) {
                                            tahminler = tahminler.toMutableList().apply {
                                                this[gecerliDeneme] += tus
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 32.dp * tusAgirligi, minHeight = 48.dp)
                                    .height(52.dp),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.elevatedButtonColors(
                                    containerColor = if (islemTusuMu) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Text(
                                    text = tus, 
                                    fontSize = if (islemTusuMu) 12.sp else 16.sp, 
                                    fontWeight = FontWeight.Bold,
                                    color = if (islemTusuMu) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
