package com.maxrave.tunova.ui.screen.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.tunova.ui.navigation.destination.quiz.QuizArtistDestination
import com.maxrave.tunova.ui.theme.typo
import com.maxrave.tunova.ui.icon.ArrowBackIosNew
import com.maxrave.tunova.ui.icon.Search
import com.maxrave.tunova.ui.icon.SimpIcons
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.tunova.viewModel.QuizViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Vivid magenta of the EQUALS hub. */
private val QuizMagenta = Color(0xFFB41BF2)

/** "Music Quiz" hub — full-bleed collage of artist circles + white search pill. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizHubScreen(
    navController: NavController,
    viewModel: QuizViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        // Fire the default collage query on first entry.
        if (state.collage.isEmpty()) viewModel.setQuery(viewModel.state.value.query)
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(QuizMagenta)
                .statusBarsPadding(),
    ) {
        // Slim header: just a white back arrow over the magenta.
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(imageVector = SimpIcons.ArrowBackIosNew, contentDescription = "Back", tint = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Collage: big overlapping artist circles, some bleeding off the edges,
            // with the headline near its bottom — like the EQUALS page.
            item {
                BoxWithConstraints(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(560.dp),
                ) {
                    val w = maxWidth
                    val thumbs = state.collage.ifEmpty { null }
                    // (x fraction of width, y dp, circle size dp)
                    listOf(
                        Triple(-0.16f, 40.dp, 250.dp),
                        Triple(0.30f, 0.dp, 240.dp),
                        Triple(0.68f, 60.dp, 230.dp),
                        Triple(-0.08f, 270.dp, 180.dp),
                        Triple(0.44f, 250.dp, 170.dp),
                        Triple(0.80f, 300.dp, 170.dp),
                    ).forEachIndexed { i, (fx, fy, fs) ->
                        val thumb = thumbs?.getOrNull(i)?.thumbnails?.lastOrNull()?.url
                        if (thumb != null) {
                            AsyncImage(
                                model = thumb,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier =
                                    Modifier
                                        .align(Alignment.TopStart)
                                        .offset(x = w * fx, y = fy)
                                        .size(fs)
                                        .clip(CircleShape),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Are you a true\nMusic fan?",
                            style = typo().titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Guess the song and compete with your friends",
                            style = typo().labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            // White search pill
            item {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = SimpIcons.Search,
                        contentDescription = null,
                        tint = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier.padding(start = 14.dp).size(20.dp),
                    )
                    Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 13.dp).fillMaxWidth()) {
                        if (state.query.isEmpty()) {
                            Text(
                                "Search your favourite artist",
                                style = typo().bodyMedium,
                                color = Color.Black.copy(alpha = 0.45f),
                            )
                        }
                        BasicTextField(
                            value = state.query,
                            onValueChange = { viewModel.setQuery(it) },
                            singleLine = true,
                            cursorBrush = SolidColor(Color.Black),
                            textStyle = typo().bodyMedium.copy(color = Color(0xFF1A1A1A)),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }
            }

            // Artist results on the magenta background
            if (state.searching) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }
            items(state.results, key = { it.browseId }) { artist ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(
                                    QuizArtistDestination(
                                        artistId = artist.browseId,
                                        artistName = artist.artist,
                                        thumbnail = artist.thumbnails.lastOrNull()?.url.orEmpty(),
                                    ),
                                )
                            }.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = artist.thumbnails.lastOrNull()?.url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp).clip(CircleShape),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = artist.artist,
                            style = typo().bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                        Text(
                            text = "Artist",
                            style = typo().labelSmall,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                    }
                }
            }
            if (!state.searching && state.results.isEmpty() && state.query.isNotBlank()) {
                item {
                    Text(
                        text = "No artists found",
                        style = typo().bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(160.dp))
            }
        }
    }
}
