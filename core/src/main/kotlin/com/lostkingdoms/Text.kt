package com.lostkingdoms

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch

/**
 * Arabic-capable text. The Android launcher renders each string to PNG with Android's text engine,
 * which handles Arabic shaping; this object uploads the result as a texture.
 */
object Text {
    /** Set by the launcher: (text, pixelSize) -> PNG bytes. */
    var renderer: ((String, Int) -> ByteArray)? = null
    private val cache = HashMap<String, Texture>()

    fun draw(batch: SpriteBatch, text: String, x: Float, y: Float, size: Int = 28, color: Color = Color.WHITE) {
        if (text.isEmpty()) return
        val key = "$size|$text"
        var tex = cache[key]
        if (tex == null) {
            val bytes = renderer?.invoke(text, size) ?: return
            if (cache.size > 300) dispose()
            val pm = Pixmap(bytes, 0, bytes.size)
            tex = Texture(pm)
            pm.dispose()
            cache[key] = tex
        }
        batch.setColor(color)
        batch.draw(tex, x, y)
        batch.setColor(Color.WHITE)
    }

    fun dispose() {
        for (t in cache.values) t.dispose()
        cache.clear()
    }
}
