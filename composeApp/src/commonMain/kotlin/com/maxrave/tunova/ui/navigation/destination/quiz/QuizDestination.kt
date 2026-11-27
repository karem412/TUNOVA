package com.maxrave.tunova.ui.navigation.destination.quiz

import kotlinx.serialization.Serializable

/** Hub screen: "Music Quiz" artist search (the YouTube Music EQUALS game). */
@Serializable
data object QuizDestination

/** The game screen for one artist: intro -> get ready -> rounds -> result. */
@Serializable
data class QuizArtistDestination(
    val artistId: String,
    val artistName: String,
    val thumbnail: String,
)
