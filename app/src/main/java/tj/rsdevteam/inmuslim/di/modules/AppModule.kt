package tj.rsdevteam.inmuslim.di.modules

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import tj.rsdevteam.inmuslim.utils.WallClock

/**
 * Created by Rustam Safarov on 8/13/23.
 * github.com/rustamsafarovrs
 */

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Provides
    fun provideWallClock(): WallClock {
        return WallClock { System.currentTimeMillis() }
    }
}
