package com.example.ui.receipt

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextDirectionHeuristics
import androidx.core.content.FileProvider
import com.example.data.model.TopupReceipt
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Writes a one-page A4 receipt for a wallet top-up and shares it as a PDF.
 * The layout is drawn with [StaticLayout] so Arabic is shaped and bidi-ordered
 * by the platform text engine.
 */
object WalletReceiptPdf {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 48f

    fun write(context: Context, receipt: TopupReceipt): File {
        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
        val canvas = page.canvas
        val width = PAGE_WIDTH - MARGIN * 2
        var cursor = MARGIN + 24f

        fun draw(
            text: String,
            size: Float,
            color: Int = Color.BLACK,
            bold: Boolean = false,
            alignment: Layout.Alignment = Layout.Alignment.ALIGN_OPPOSITE
        ): Int {
            val paint = TextPaint().apply {
                textSize = size
                this.color = color
                isAntiAlias = true
                isFakeBoldText = bold
            }
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, width.toInt())
                .setAlignment(alignment)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, 1.25f)
                .build()
            canvas.save()
            canvas.translate(MARGIN, cursor)
            layout.draw(canvas)
            canvas.restore()
            cursor += layout.height
            return layout.height
        }

        val stamp = SimpleDateFormat("d MMMM yyyy — HH:mm", Locale.forLanguageTag("ar-MA"))
            .format(Date(receipt.transaction.createdAtMillis))

        draw("Hirafi", 22f, bold = true, alignment = Layout.Alignment.ALIGN_NORMAL)
        draw("محفظة عمولات الحرفي", 26f, bold = true)
        cursor += 8f
        draw("وصل شحن رصيد", 18f, color = Color.rgb(10, 143, 69), bold = true)
        cursor += 14f

        fun row(label: String, value: String) {
            draw("$label: $value", 14f)
            cursor += 4f
        }

        row("رقم المرجع", receipt.reference)
        row("التاريخ", stamp)
        row("طريقة الدفع", receipt.methodLabel)
        row("المبلغ المشحون", "${money(receipt.amount)} د.م")
        row("رسوم المعاملة", "0.00 د.م (مجاناً)")
        row("المبلغ الإجمالي", "${money(receipt.amount)} د.م")
        cursor += 10f
        row("رصيد المحفظة قبل العملية", "${money(receipt.balanceBefore)} د.م")
        row(
            if (receipt.isConfirmed) "الرصيد المتاح حالياً" else "الرصيد بعد تأكيد الدفع",
            "${money(receipt.balanceAfter)} د.م"
        )
        row(
            "الحالة",
            if (receipt.isConfirmed) "مؤكدة" else "قيد تأكيد الدفع"
        )
        cursor += 20f

        draw(
            "هذا الوصل صادر تلقائياً من تطبيق Hirafi. عمولة المنصة 15% تُقتطع من المحفظة عند قبول الخدمة والانطلاق، وأول خدمة مجانية.",
            12f,
            color = Color.rgb(114, 119, 133)
        )

        document.finishPage(page)
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "hirafi_receipt_${receipt.reference}.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    fun shareIntent(context: Context, file: File): Intent {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "وصل شحن محفظة العمولات — Hirafi")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun money(value: Int): String =
        String.format(Locale.US, "%,.2f", value.toDouble()).replace(',', '.')
}
