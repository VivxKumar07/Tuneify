package echo.music.iad1tya.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import echo.music.iad1tya.musicflow.MusicFlowFeedSource
import echo.music.iad1tya.musicflow.MusicFlowRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MusicFlowModule {
  @Binds
  @Singleton
  abstract fun bindMusicFlowFeedSource(impl: MusicFlowRepository): MusicFlowFeedSource
}
