package com.osamuelelvis.gamerelax

import android.annotation.SuppressLint
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.osamuelelvis.gamerelax.ui.theme.GameRelaxTheme

class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameRelaxTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    GameRelaxContent()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameRelaxPreview() {
    GameRelaxContent()
}

data class SoundItem(
    val coverResId: Int,
    val title: String,
    val type: String,
    @param:RawRes val audioResId: Int
)

@Composable
fun SoundRow(
    item: SoundItem,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = item.coverResId),
                contentDescription = "Capa de ${item.title}",
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                Text(text = item.type, style = MaterialTheme.typography.bodySmall)
            }
        }

        IconButton(onClick = onTogglePlayPause) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pausar" else "Tocar"
            )
        }
    }
}

@Composable
fun GameRelaxContent() {
    val context = LocalContext.current
    var currentPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingResId by remember { mutableStateOf<Int?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            currentPlayer?.release()
            currentPlayer = null
        }
    }

    val sounds: List<SoundItem> = listOf(
            SoundItem(R.drawable.dkc2,"Donkey Kong Country 2", "Stickerbush Symphony", R.raw.stickerbush_symphony_dkc2),
            SoundItem(R.drawable.ocarina_of_time,"The Legend of Zelda: Ocarina of Time", "Title", R.raw.title_ocarina_of_time),
            SoundItem(R.drawable.super_mario_64,"Super Mario 64", "Dire Dire Docks", R.raw.dire_dire_docks_mario64),
            SoundItem(R.drawable.mario_kart_world,"Mario Kart World", "Dire Dire Docks (Super Mario 64)", R.raw.dire_dire_docks_mariokartworld),
            SoundItem(R.drawable.banjo_kazooie,"Banjo Kazooie", "Spiral Mountain (Aquatic)", R.raw.spiral_mountain_aquatic_banjo),
            SoundItem(R.drawable.wii_party  ,"Wii Party", "Title", R.raw.title_wiiparty),
            SoundItem(R.drawable.wii_sports, "Wii Sports", "Title", R.raw.title_wiisports),
            SoundItem(R.drawable.parappa_the_rapper_2, "PaRappa The Rapper 2", "Stage Select", R.raw.stage_select_parappa2),
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Bem vindo ao GameRelax! Escolha uma de nossas músicas para relaxar ou estudar: ",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(top = 40.dp, bottom = 20.dp),
            textAlign = TextAlign.Center

        )

        sounds.forEach { sound ->
            SoundRow(
                item = sound,
                isPlaying = (playingResId == sound.audioResId),
                onTogglePlayPause = {
                    val isThisOnePlaying = (playingResId == sound.audioResId)

                    if (isThisOnePlaying) {
                        currentPlayer?.pause()
                        playingResId = null
                    } else {
                        currentPlayer?.stop()
                        currentPlayer?.release()

                        val newPlayer = MediaPlayer.create(context, sound.audioResId)
                        currentPlayer = newPlayer
                        playingResId = sound.audioResId

                        newPlayer.setOnCompletionListener {
                            playingResId = null
                            it.release()
                            if (currentPlayer == it) currentPlayer = null
                        }

                        newPlayer.start()
                    }
                }
            )
        }
    }
}