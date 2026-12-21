package io.legado.app.ui.book.read.sheet

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil3.asImage
import coil3.load
import coil3.request.CachePolicy
import coil3.request.error
import coil3.size.Size
import io.legado.app.R
import io.legado.app.help.book.BookHelp
import io.legado.app.help.coil.CoverExtras
import io.legado.app.model.BookCover
import io.legado.app.model.ImageProvider
import io.legado.app.model.ReadBook
import io.legado.app.ui.widget.components.modalBottomSheet.AppModalBottomSheet
import io.legado.app.ui.widget.image.PhotoView
import io.legado.app.utils.ImageSaveUtils.saveImageToGallery
import io.legado.app.utils.toastOnUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

@Composable
fun PhotoSheet(
    show: Boolean,
    src: String,
    sourceOrigin: String? = null,
    onDismissRequest: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    // JPEG 压缩与 MediaStore 写入都不能留在主线程（Bitmap.compress 是 @WorkerThread）；
    // toastOnUi 内部会切回主线程提示。
    val saveImage: (Bitmap) -> Unit = { bitmap ->
        scope.launch(Dispatchers.IO) {
            val byteArray = ByteArrayOutputStream().use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                stream.toByteArray()
            }
            val success = saveImageToGallery(context, byteArray)
            context.toastOnUi(
                if (success) resources.getString(R.string.save_success)
                else resources.getString(R.string.save_failed)
            )
        }
    }

    AppModalBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.photo),
    ) {
        AndroidView(
            factory = { ctx ->
                PhotoView(ctx).apply {
                    // Try to load from ImageProvider first
                    val bitmap = ImageProvider.get(src)
                    if (bitmap != null) {
                        setImageBitmap(bitmap)
                    } else {
                        // Try to load from local file
                        val file = ReadBook.book?.let { book ->
                            BookHelp.getImage(book, src)
                        }
                        if (file?.exists() == true) {
                            load(file) {
                                error(R.drawable.image_loading_error)
                                size(Size.ORIGINAL)
                                diskCachePolicy(CachePolicy.DISABLED)
                            }
                        } else {
                            // Load from URL
                            load(src) {
                                sourceOrigin?.let { origin ->
                                    extras[CoverExtras.SourceOrigin] = origin
                                }
                                error(BookCover.defaultDrawable.asImage())
                                size(Size.ORIGINAL)
                            }
                        }
                    }

                    // Long press to save
                    setOnLongClickListener {
                        (drawable as? BitmapDrawable)?.bitmap?.let(saveImage)
                        true
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
        )
    }
}
