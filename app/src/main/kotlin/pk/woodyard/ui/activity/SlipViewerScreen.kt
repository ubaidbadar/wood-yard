package pk.woodyard.ui.activity

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.error.ErrorMessages
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes

class SlipViewerViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    private val slipId: String = checkNotNull(handle.get<String>(Routes.ARG_ID))
    private val mutableSlip = MutableStateFlow<QueryState<ByteArray?>>(QueryState.Loading)
    val slip: StateFlow<QueryState<ByteArray?>> = mutableSlip

    init {
        load()
    }

    fun load() {
        mutableSlip.value = QueryState.Loading
        viewModelScope.launch {
            mutableSlip.value = try {
                QueryState.Success(session.slips.load(slipId))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                QueryState.Failure(ErrorMessages.from(failure))
            }
        }
    }
}

@Composable
fun SlipViewerScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> SlipViewerViewModel(app, handle) }
    val state by viewModel.slip.collectAsStateWithLifecycle()
    YardScreen(title = stringResource(R.string.slip_section_title), onBack = nav::back) {
        QueryContent(state = state, onRetry = viewModel::load) { bytes ->
            if (bytes == null) {
                YardEmptyState(
                    title = stringResource(R.string.slip_not_found_title),
                    description = stringResource(R.string.slip_not_found_description),
                    icon = YardIcon.FILE,
                )
            } else {
                val bitmap by produceState<Bitmap?>(initialValue = null, bytes) {
                    value = withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
                }
                bitmap?.let { image ->
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = stringResource(R.string.slip_photo_description),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp),
                        contentScale = ContentScale.FillWidth,
                    )
                }
            }
        }
    }
}
