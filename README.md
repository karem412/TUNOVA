<div align="center">
<h1>Tunova</h1>
A FOSS YouTube Music client for Android with background playback, synced lyrics, equalizer and many more features — built with Compose Multiplatform (Kotlin).
<br>
<br>
<a href="https://github.com/karem412/TUNOVA/releases"><b>⬇ Download the latest APK</b></a>
&nbsp;·&nbsp;
<a href="https://github.com/karem412/TUNOVA/actions/workflows/android.yml">CI builds</a>
</div>

## Download

- **Recommended:** open [Releases](https://github.com/karem412/TUNOVA/releases) on your phone's browser, download `Tunova.apk`, tap it and install (allow "install unknown apps" when asked).
- On vivo phones: use the `app-vivo` artifact — it installs as a separate app for Origin Island and the music widget and can't sit next to Spotify.
- Every change pushed to this repo is built automatically by GitHub Actions; grab the newest APK from the [Actions page](https://github.com/karem412/TUNOVA/actions/workflows/android.yml) (open a green run → Artifacts → `app`).

## Features ✨

- Play music from YouTube Music or YouTube for free, without ads and in the background
- Recognize the song playing near you, then find it in Tunova (Android)
- Add your own synced lyrics, line by line or word by word, to songs that have none
- Read YouTube comments in Now Playing, and post, reply or like them when signed in
- Three Now Playing styles: Classic, Material 3 Expressive and an Apple Music-style player with word-by-word lyrics
- Ten-band equalizer with presets and AutoEq headphone profiles, plus Delay and Reverb effects, or your phone's system equalizer on Android
- Pick the speaker, headphones or Cast device Tunova plays on
- Tunova Wrapped: your year in music, plus monthly recap playlists
- On-device listening analytics: charts, period history, listening clock and a shareable listening receipt
- Lyrics romanization for 12 languages, share lyrics as an image, landscape fullscreen lyrics and a timing offset
- Home screen widgets: turntable, playlists and listening insights
- High quality up-to 256kbps stream (Opus or AAC) for YouTube Music Premium users
- Browsing Home, Charts, Podcast, Moods & Genre with YouTube Music data at high speed
- Search everything on YouTube
- Spotify Canvas and Animated Album Art supported
- Play 1080p video option with subtitle
- Play YouTube Music live stations
- AI song suggestions and an AI reading of your music taste
- Import playlists converted from Spotify and other apps
- Customize your playlist, synced with YouTube Music
- Notifications from followed artists
- Caching and offline playback support, plus Smart downloads of the songs you play most (Android)
- Crossfade with DJ-style like Apple Music
- Customizing THEME (Light, Dark, Color, etc)
- Synced lyrics from Tunova Lyrics, LRCLIB, BetterLyrics, Spotify (require login) and YouTube Transcript — AI lyrics translation (BETA) (\*)
- Personalize data (\*\*) and multi-YouTube-account support
- Dislike songs on YouTube Music so it recommends them less
- Last.fm scrobbling
- Supports SponsorBlock and Return YouTube Dislike
- Sleep Timer
- Android Auto with online content, feature rich UI/UX
- Discord Rich Presence support
- Listen Together: shared rooms that play in sync with friends
- And many more!

> (\*) Use your OpenAI or Gemini API key
> (\*\*) For users who chose "Send back to Google" feature

## Data & credits

- This app uses the YouTube Music internal API to get data, and the Spotify Web API for Canvas and some lyrics.
- Thanks to [InnerTune](https://github.com/z-huang/InnerTune/) for the idea of getting data from YouTube Music, and to [SmartTube](https://github.com/yuliskov/SmartTube) for the streaming URL extraction approach.
- Tunova is a fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic) by maxrave-dev, rebranded and continued as Tunova.
- Uses [SponsorBlock](https://sponsor.ajay.app/) to skip sponsors in YouTube videos, and Return YouTube Dislike for vote information.
- Main lyrics data from Tunova Lyrics, alternative lyrics from [LRCLIB](https://lrclib.net/).
- Song recognition by Shazam, with the recognizer ported from [Metrolist](https://github.com/MetrolistGroup/Metrolist).

## Privacy

Tunova doesn't have any tracker or third-party server collecting user data. If a YouTube logged-in user enables "Send back to Google", Tunova only uses the YouTube Music Tracking API to send listening history to Google for better recommendations and to support artists/YouTube creators.

> **Warning**
> This app is in beta stage, so it may have bugs and crash. Because it depends on YouTube Music, player errors can happen — that's normal.
