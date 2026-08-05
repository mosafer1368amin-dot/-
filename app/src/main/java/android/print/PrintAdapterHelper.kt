package android.print

import android.os.CancellationSignal
import android.os.ParcelFileDescriptor

object PrintAdapterHelper {
    fun layout(
        adapter: PrintDocumentAdapter,
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        onFinished: (PrintDocumentInfo?, Boolean) -> Unit,
        onFailed: (CharSequence?) -> Unit,
        onCancelled: () -> Unit
    ) {
        val callback = object : PrintDocumentAdapter.LayoutResultCallback() {
            override fun onLayoutFinished(info: PrintDocumentInfo?, changed: Boolean) {
                onFinished(info, changed)
            }

            override fun onLayoutFailed(error: CharSequence?) {
                onFailed(error)
            }

            override fun onLayoutCancelled() {
                onCancelled()
            }
        }
        adapter.onLayout(oldAttributes, newAttributes, cancellationSignal, callback, null)
    }

    fun write(
        adapter: PrintDocumentAdapter,
        pages: Array<PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        onFinished: (Array<out PageRange>?) -> Unit,
        onFailed: (CharSequence?) -> Unit,
        onCancelled: () -> Unit
    ) {
        val callback = object : PrintDocumentAdapter.WriteResultCallback() {
            override fun onWriteFinished(pages: Array<out PageRange>?) {
                onFinished(pages)
            }

            override fun onWriteFailed(error: CharSequence?) {
                onFailed(error)
            }

            override fun onWriteCancelled() {
                onCancelled()
            }
        }
        adapter.onWrite(pages, destination, cancellationSignal, callback)
    }
}
