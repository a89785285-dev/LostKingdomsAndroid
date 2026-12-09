package com.lostkingdoms

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import java.io.ByteArrayOutputStream

class AndroidLauncher : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = AndroidApplicationConfiguration().apply {
            useAccelerometer = false
            useCompass = false
        }
        val typeface = try {
            Typeface.createFromAsset(assets, "fonts/Cairo-Bold.ttf")
        } catch (e: Exception) {
            Typeface.create("sans-serif", Typeface.BOLD)
        }
        Text.renderer = { text, size -> renderText(text, size, typeface) }
        initialize(LostKingdomsGame(), config)
    }

    /** StaticLayout applies Arabic shaping and bidi (first strong character decides the direction). */
    private fun renderText(text: String, size: Int, typeface: Typeface): ByteArray {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = size.toFloat()
            color = android.graphics.Color.WHITE
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
        }
        val desired = StaticLayout.getDesiredWidth(text, tp).toInt() + 1
        val maxWidth = minOf(desired, 1000).coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
            .setIncludePad(false)
            .build()
        val bmp = Bitmap.createBitmap(layout.width + 12, layout.height + 12, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.translate(6f, 6f)
        layout.draw(canvas)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        bmp.recycle()
        return out.toByteArray()
    }
}
