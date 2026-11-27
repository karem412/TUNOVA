package com.maxrave.tunova.ui.screen.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.tunova.ui.navigation.destination.quiz.QuizArtistDestination
import com.maxrave.tunova.ui.navigation.destination.quiz.QuizDestination
import com.maxrave.tunova.ui.navigation.destination.search.SearchDestination
import com.maxrave.tunova.ui.theme.typo
import com.maxrave.tunova.ui.icon.ArrowBackIosNew
import com.maxrave.tunova.ui.icon.Search
import com.maxrave.tunova.ui.icon.SimpIcons
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.tunova.viewModel.QuizViewModel
import org.koin.compose.viewmodel.koinViewModel

private val QuizPurple = Color(0xFF9333EA)
private val QuizPurpleDeep = Color(0xFF6B21A8)

/** "Music Quiz" hub — artist search + collage header, like YouTube Music's EQUALS page. */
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
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding(),
    ) {
        // Top bar: back + title
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(imageVector = SimpIcons.ArrowBackIosNew, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                text = "Music Quiz",
                style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 4.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Purple collage card
            item {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.verticalGradient(listOf(QuizPurple, QuizPurpleDeep))),
                ) {
                    // Four artist circles arranged like YouTube's quiz page
                    Box(modifier = Modifier.fillMaxWidth().height(210.dp).padding(top = 20.dp)) {
                        val thumbs = state.collage.ifEmpty { null }
                        listOf(
                            Triple(-0.10f, 0.00f, 0.42f),
                            Triple(0.62f, 0.02f, 0.34f),
                            Triple(0.10f, 0.45f, 0.38f),
                            Triple(0.58f, 0.47f, 0.40f),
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
                                            .offset(x = (fx * 360).dp, y = (fy * 260).dp)
                                            .size(190.dp)
                                            .clip(CircleShape),
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(240.dp))
                        Text(
                            text = "Are you a true\nMusic fan?",
                            style = typo().titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Guess the song and compete with your friends",
                            style = typo().labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        // Search pill
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(Color(0xFF2E1065)),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = SimpIcons.Search,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.padding(start = 14.dp).size(20.dp),
                            )
                            BasicTextField(
                                value = state.query,
                                onValueChange = { viewModel.setQuery(it) },
                                singleLine = true,
                                cursorBrush = SolidColor(Color.White),
                                textStyle = typo().bodyMedium.copy(color = Color.White),
                                decorationBox = { inner ->
                                    Box(
                                        modifier =
                                            Modifier
                                                .padding(horizontal = 10.dp, vertical = 12.dp)
                                                .fillMaxWidth(),
                                    ) {
                                        if (state.query.isEmpty()) {
                                            Text(
                                                "Search your favourite artist",
                                                style = typo().bodyMedium,
                                                color = Color.White.copy(alpha = 0.55f),
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                    }
                }
            }

            // Artist results
            if (state.searching) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = QuizPurple)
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
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Artist",
                            style = typo().labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        )
                    }
                }
            }
            if (!state.searching && state.results.isEmpty() && state.query.isNotBlank()) {
                item {
                    Text(
                        text = "No artists found",
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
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
