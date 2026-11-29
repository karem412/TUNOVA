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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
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
        // Fire the default queries on first entry.
        if (state.row1.isEmpty()) viewModel.setQuery(viewModel.state.value.query)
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
            // Two rows of 10 drifting singer circles (2000-2026), then the headline.
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    QuizMarqueeRow(
                        artists = state.row1,
                        onPick = { artist ->
                            navController.navigate(
                                QuizArtistDestination(
                                    artistId = artist.browseId,
                                    artistName = artist.artist,
                                    thumbnail = artist.thumbnails.lastOrNull()?.url.orEmpty(),
                                ),
                            )
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    QuizMarqueeRow(
                        artists = state.row2,
                        onPick = { artist ->
                            navController.navigate(
                                QuizArtistDestination(
                                    artistId = artist.browseId,
                                    artistName = artist.artist,
                                    thumbnail = artist.thumbnails.lastOrNull()?.url.orEmpty(),
                                ),
                            )
                        },
                    )
                }
            }
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp)) {
                    Text(
                        text = "Are you a true\nMusic fan?",
                        style = typo().titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp),
                        color = Color.White,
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

/** One horizontal row of circular artist photos that drifts sideways on its own,
 *  pauses while the user drags, and resumes automatically. Loops forever. */
@Composable
private fun QuizMarqueeRow(
    artists: List<com.maxrave.domain.data.model.searchResult.artists.ArtistsResult>,
    onPick: (com.maxrave.domain.data.model.searchResult.artists.ArtistsResult) -> Unit,
) {
    if (artists.isEmpty()) return
    val list = remember(artists) { artists + artists } // duplicated for the seamless loop
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val stepPx = with(density) { 0.6.dp.toPx() } // ~36dp/s at 60fps: slow and calm

    // Auto-drift, one frame at a time; skipped while the user's finger is on it.
    LaunchedEffect(list) {
        while (true) {
            if (!listState.isScrollInProgress) {
                listState.dispatchRawDelta(stepPx)
            }
            withFrameNanos { }
        }
    }
    // Seamless wrap: when we've drifted past the first copy, jump back one copy's width.
    LaunchedEffect(list) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            if (index >= artists.size) {
                listState.scrollToItem(index - artists.size)
            }
        }
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 10.dp),
        modifier = Modifier.fillMaxWidth(),
        userScrollEnabled = true,
    ) {
        items(list.size, key = { it }) { index ->
            val artist = list[index]
            AsyncImage(
                model = artist.thumbnails.lastOrNull()?.url,
                contentDescription = artist.artist,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .clickable { onPick(artist) },
            )
        }
    }
}
