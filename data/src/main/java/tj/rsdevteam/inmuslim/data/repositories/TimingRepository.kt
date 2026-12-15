package tj.rsdevteam.inmuslim.data.repositories

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tj.rsdevteam.inmuslim.core.Resource
import tj.rsdevteam.inmuslim.data.api.Api
import tj.rsdevteam.inmuslim.data.models.Timing
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Created by Rustam Safarov on 8/13/23.
 * github.com/rustamsafarovrs
 */

@Singleton
class TimingRepository
@Inject constructor(
    private val api: Api,
    private val errorHandler: ErrorHandler,
) {

    fun getTiming(regionId: Long): Flow<Resource<Timing>> = flow {
        emit(Resource.InProgress())
        val result = api.getTiming(regionId = regionId)
        if (result.isSuccess && result.getOrNull()?.result == 0) {
            emit(Resource.Success(result.getOrThrow().timing.toTiming()))
        } else {
            emit(errorHandler.getError(result))
        }
    }
}
