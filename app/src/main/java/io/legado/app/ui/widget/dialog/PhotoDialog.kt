package io.legado.app.ui.widget.dialog

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import coil3.asImage
import coil3.load
import coil3.request.CachePolicy
import coil3.request.error
import coil3.size.Size
import io.legado.app.R
import io.legado.app.base.BaseBottomSheetDialogFragment
import io.legado.app.databinding.DialogPhotoViewBinding
import io.legado.app.help.book.BookHelp
import io.legado.app.help.coil.CoverExtras
import io.legado.app.model.BookCover
import io.legado.app.model.ImageProvider
import io.legado.app.model.ReadBook
import io.legado.app.utils.ImageSaveUtils.saveImageToGallery
import io.legado.app.utils.toastOnUi
import io.legado.app.utils.viewbindingdelegate.viewBinding
import java.io.ByteArrayOutputStream

/**
 * 显示图片
 */
class PhotoDialog() : BaseBottomSheetDialogFragment(R.layout.dialog_photo_view) {

    constructor(src: String, sourceOrigin: String? = null, isBook: Boolean = false) : this() {
        arguments = Bundle().apply {
            putString("src", src)
            putString("sourceOrigin", sourceOrigin)
            putBoolean("isBook", isBook)
        }
    }

    override fun onStart() {
        super.onStart()
        val sheet = dialog
            ?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        sheet?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
    }

    private val binding by viewBinding(DialogPhotoViewBinding::bind)

    override fun onFragmentCreated(view: View, savedInstanceState: Bundle?) {
        val arguments = arguments ?: return
        val src = arguments.getString("src") ?: return
        ImageProvider.get(src)?.let {
            binding.photoView.setImageBitmap(it)
            return
        }
        val file = ReadBook.book?.let { book ->
            BookHelp.getImage(book, src)
        }
        if (file?.exists() == true) {
            binding.photoView.load(file) {
                error(R.drawable.image_loading_error)
                size(Size.ORIGINAL)
                diskCachePolicy(CachePolicy.DISABLED)
            }
        } else {
            val sourceOrigin = arguments.getString("sourceOrigin")
            binding.photoView.load(src) {
                sourceOrigin?.let { extras[CoverExtras.SourceOrigin] = it }
                error(BookCover.defaultDrawable.asImage())
                size(Size.ORIGINAL)
            }
        }
        binding.photoView.setOnLongClickListener {
            saveCurrentImage()
            true
        }
    }

    private fun saveCurrentImage() {
        val drawable = binding.photoView.drawable ?: return
        val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return
        val context = requireContext().applicationContext
        // JPEG 压缩与 MediaStore 写入都不能留在主线程（Bitmap.compress 是 @WorkerThread，
        // lint ThreadConstraint 也会拦）；toastOnUi 内部会切回主线程提示。
        execute {
            val byteArray = ByteArrayOutputStream().use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                stream.toByteArray()
            }
            val success = saveImageToGallery(context, byteArray)
            context.toastOnUi(
                if (success) "已保存到相册" else "保存失败"
            )
        }
    }

}
