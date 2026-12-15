package com.example.mugokulproje_minigames.ui.oyunlar

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

@Composable
fun TasKagitMakasEkran() {
    val baglam = LocalContext.current
    val titresim = LocalHapticFeedback.current
    val hafiza = baglam.getSharedPreferences("OyunSkorlari", Context.MODE_PRIVATE)

    val secenekler = stringArrayResource(R.array.tkm_secenekler).toList()
    val emojiHaritasi = mapOf("Taş" to "🪨", "Kağıt" to "📄", "Makas" to "✂️")
    
    var kullaniciSecim by remember { mutableStateOf("-") }
    var botSecim by remember { mutableStateOf("-") }
    var sonuc by remember { mutableStateOf(R.string.tkm_secim_yap) }
    
    var kazanmaSerisi by remember { mutableIntStateOf(0) }
    var enIyiSeri by remember { mutableIntStateOf(hafiza.getInt("tkm_en_iyi", 0)) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Skor Rozetleri
        Row(
            modifier = Modifier.fillMaxWidth(), 
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = stringResource(R.string.tkm_seri, kazanmaSerisi),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = stringResource(R.string.tkm_en_iyi_seri, enIyiSeri),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Arena
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OyuncuSecimKarti(isim = stringResource(R.string.tkm_sen), emoji = emojiHaritasi[kullaniciSecim] ?: "❓")
            Text("VS", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.Gray)
            OyuncuSecimKarti(isim = stringResource(R.string.tkm_bot), emoji = emojiHaritasi[botSecim] ?: "❓")
        }
        
        // Sonuç Yazısı
        AnimatedContent(
            targetState = sonuc,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            label = "SonucAnimasyonu"
        ) { hedefSonuc ->
            val sonucMetni = stringResource(hedefSonuc)
            val sonucRengi = when (hedefSonuc) {
                R.string.tkm_kazandin -> Color(0xFF81C784)
                R.string.tkm_kaybettin -> Color(0xFFE57373)
                R.string.tkm_berabere -> Color(0xFFFFD54F)
                else -> MaterialTheme.colorScheme.onBackground
            }
            Text(
                text = sonucMetni, 
                fontSize = 32.sp, 
                fontWeight = FontWeight.ExtraBold, 
                color = sonucRengi
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))

        // Aksiyon Butonları
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            secenekler.forEach { hamle ->
                ElevatedButton(
                    onClick = {
                        titresim.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val botunHamlesi = secenekler.random()
                        kullaniciSecim = hamle
                        botSecim = botunHamlesi
                        
                        val tas = secenekler.getOrNull(0) ?: "Taş"
                        val kagit = secenekler.getOrNull(1) ?: "Kağıt"
                        val makas = secenekler.getOrNull(2) ?: "Makas"
                        
                        when {
                            hamle == botunHamlesi -> sonuc = R.string.tkm_berabere
                            (hamle == tas && botunHamlesi == makas) ||
                            (hamle == kagit && botunHamlesi == tas) ||
                            (hamle == makas && botunHamlesi == kagit) -> {
                                sonuc = R.string.tkm_kazandin
                                kazanmaSerisi++
                                if (kazanmaSerisi > enIyiSeri) {
                                    enIyiSeri = kazanmaSerisi
                                    hafiza.edit().putInt("tkm_en_iyi", enIyiSeri).apply()
                                }
                            }
                            else -> {
                                sonuc = R.string.tkm_kaybettin
                                kazanmaSerisi = 0
                            }
                        }
                    },
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(emojiHaritasi[hamle] ?: "", fontSize = 40.sp)
                }
            }
        }
    }
}

@Composable
fun OyuncuSecimKarti(isim: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(isim, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 56.sp)
        }
    }
}
