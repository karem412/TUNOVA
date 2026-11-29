package com.maxrave.tunova.di

import com.maxrave.tunova.viewModel.AlbumViewModel
import com.maxrave.tunova.utils.VersionManager
import com.maxrave.tunova.viewModel.AnalyticsViewModel
import com.maxrave.tunova.viewModel.ListenTogetherSettingsViewModel
import com.maxrave.tunova.viewModel.ListenTogetherViewModel
import com.maxrave.tunova.viewModel.ArtistViewModel
import com.maxrave.tunova.viewModel.BrowseViewModel
import com.maxrave.tunova.viewModel.BrowserLoginViewModel
import com.maxrave.tunova.viewModel.CommentsViewModel
import com.maxrave.tunova.viewModel.RadioBuilderViewModel
import com.maxrave.tunova.viewModel.SoundCloudPlayerViewModel
import com.maxrave.tunova.viewModel.HomeViewModel
import com.maxrave.tunova.viewModel.ImportViewModel
import com.maxrave.tunova.viewModel.LibraryDynamicPlaylistViewModel
import com.maxrave.tunova.viewModel.LibrarySidebarViewModel
import com.maxrave.tunova.viewModel.LibraryViewModel
import com.maxrave.tunova.viewModel.LocalPlaylistViewModel
import com.maxrave.tunova.viewModel.LibrarySyncHostViewModel
import com.maxrave.tunova.viewModel.LibrarySyncPhoneViewModel
import com.maxrave.tunova.viewModel.LogInViewModel
import com.maxrave.tunova.viewModel.LoginSyncHostViewModel
import com.maxrave.tunova.viewModel.LoginSyncSenderViewModel
import com.maxrave.tunova.viewModel.MoodViewModel
import com.maxrave.tunova.viewModel.MoreAlbumsViewModel
import com.maxrave.tunova.viewModel.NotificationViewModel
import com.maxrave.tunova.viewModel.NowPlayingBottomSheetViewModel
import com.maxrave.tunova.viewModel.PlaylistViewModel
import com.maxrave.tunova.viewModel.PodcastViewModel
import com.maxrave.tunova.viewModel.QuizGameViewModel
import com.maxrave.tunova.viewModel.QuizViewModel
import com.maxrave.tunova.viewModel.SearchViewModel
import com.maxrave.tunova.viewModel.AutoEqViewModel
import com.maxrave.tunova.viewModel.SettingsViewModel
import com.maxrave.tunova.viewModel.SharedViewModel
import com.maxrave.tunova.viewModel.SongSelectionViewModel
import com.maxrave.tunova.viewModel.TasteViewModel
import com.maxrave.tunova.viewModel.WrappedViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule =
    module {
        single {
            SharedViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        single {
            SearchViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            SongSelectionViewModel(
                get(),
                get(),
            )
        }
        // Only one of these resolves on a given platform: Desktop binds the host repository, Android the
        // sender. Koin resolves dependencies when a ViewModel is created, not when it is declared.
        viewModel { LoginSyncHostViewModel(get()) }
        viewModel { LoginSyncSenderViewModel(get(), get()) }
        viewModel { LibrarySyncHostViewModel(get()) }
        viewModel { LibrarySyncPhoneViewModel(get()) }
        viewModel { BrowserLoginViewModel(get()) }
        viewModel { CommentsViewModel(get(), get()) }
        viewModel { SoundCloudPlayerViewModel(get()) }
        viewModel {
            NowPlayingBottomSheetViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryDynamicPlaylistViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ImportViewModel(
                get(),
            )
        }
        viewModel {
            AlbumViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            HomeViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            AutoEqViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            SettingsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ArtistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            PlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LogInViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            PodcastViewModel(
                get(),
            )
        }
        viewModel {
            MoreAlbumsViewModel(
                get(),
            )
        }
        viewModel {
            BrowseViewModel(
                get(),
            )
        }
        viewModel {
            RadioBuilderViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibrarySidebarViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LocalPlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            NotificationViewModel(
                get(),
            )
        }
        viewModel {
            MoodViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            AnalyticsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            WrappedViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            TasteViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ListenTogetherSettingsViewModel(get())
        }
        viewModel {
            QuizViewModel(
                get(),
            )
        }
        viewModel {
            QuizGameViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ListenTogetherViewModel(
                repository = get(),
                dataStore = get(),
                bridge = get(),
            )
        }

    }
