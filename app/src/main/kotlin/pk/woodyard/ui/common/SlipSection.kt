package pk.woodyard.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pk.woodyard.R
import pk.woodyard.core.image.SlipImages
import pk.woodyard.data.SlipDraft
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing

/**
 * Product rule 2: every move has a slip or a photo. Offers camera and gallery, shows what is attached and
 * warns when nothing is, but never blocks saving because a slip is sometimes truly not available.
 */
@Composable
fun SlipSection(
    slips: List<SlipDraft>,
    onAdd: (SlipDraft) -> Unit,
    onRemove: (String) -> Unit,
    onFailure: (Throwable) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    fun attach(uri: Uri) {
        scope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) { SlipImages.compress(context, uri) }
                onAdd(SlipDraft(UUID.randomUUID().toString(), bytes))
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                onFailure(failure)
            }
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        val uri = pendingCameraUri?.let(Uri::parse)
        pendingCameraUri = null
        if (taken && uri != null) attach(uri)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) attach(uri)
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
        YardSectionLabel(text = stringResource(R.string.slip_section_title))
        if (slips.isEmpty()) {
            YardWarningNotice(text = stringResource(R.string.slip_missing_warning))
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                items(slips, key = { it.id }) { slip ->
                    SlipThumbnail(bytes = slip.bytes, onRemove = { onRemove(slip.id) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSecondaryButton(
                text = stringResource(R.string.slip_take_photo),
                onClick = {
                    val target = newCameraUri(context)
                    pendingCameraUri = target.toString()
                    camera.launch(target)
                },
                modifier = Modifier.weight(1f),
                leadingIcon = YardIcon.PLUS,
            )
            YardSecondaryButton(
                text = stringResource(R.string.slip_choose_photo),
                onClick = {
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f),
                leadingIcon = YardIcon.FILE,
            )
        }
    }
}

private fun newCameraUri(context: Context): Uri {
    val directory = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File.createTempFile("slip_", ".jpg", directory)
    return FileProvider.getUriForFile(context, context.packageName + ".files", file)
}

/** Small square preview of stored or just-taken photo bytes. */
@Composable
fun SlipThumbnail(
    bytes: ByteArray,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, bytes) {
        value = withContext(Dispatchers.Default) { decodeThumbnail(bytes) }
    }
    Box(
        modifier = modifier
            .size(THUMBNAIL_SIZE)
            .clip(YardShapes.control)
            .border(1.dp, YardColors.CardBorder, YardShapes.control)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        contentAlignment = Alignment.Center,
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = stringResource(R.string.slip_photo_description),
                modifier = Modifier.size(THUMBNAIL_SIZE),
                contentScale = ContentScale.Crop,
            )
        }
        if (onRemove != null) {
            YardIconButton(
                icon = YardIcon.CLOSE,
                contentDescription = stringResource(R.string.slip_remove),
                onClick = onRemove,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

private fun decodeThumbnail(bytes: ByteArray): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= THUMBNAIL_PIXELS && bounds.outHeight / (sample * 2) >= THUMBNAIL_PIXELS) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
}

private val THUMBNAIL_SIZE = 88.dp
private const val THUMBNAIL_PIXELS = 256
