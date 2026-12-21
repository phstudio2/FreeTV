package com.phstudio.freetv.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Xml
import com.caverock.androidsvg.SVG
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/** Worker-only conversion. No resolver is registered; only local fragment references are allowed. */
internal object SvgLogoRenderer {
    fun convert(file: File) {
        // Preflight tokens before AndroidSVG sees the document, including UTF-16 XML.
        file.inputStream().use { input ->
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            parser.setInput(input, null)
            var root = false
            while (true) {
                when (parser.nextToken()) {
                    XmlPullParser.DOCDECL -> throw IOException("XML entities are disabled")
                    XmlPullParser.ENTITY_REF -> {
                        if (parser.name !in setOf("amp", "lt", "gt", "quot", "apos") && !parser.name.startsWith("#"))
                            throw IOException("XML entities are disabled")
                    }
                    XmlPullParser.PROCESSING_INSTRUCTION -> throw IOException("XML processing instructions are disabled")
                    XmlPullParser.START_TAG -> {
                        if (!root) {
                            if (parser.name != "svg") throw IOException("Not SVG")
                            root = true
                        }
                        for (i in 0 until parser.attributeCount) {
                            val value = parser.getAttributeValue(i).trim()
                            if (parser.getAttributeName(i) == "href" && !value.startsWith("#"))
                                throw IOException("External SVG resource")
                            checkCss(value)
                        }
                    }
                    XmlPullParser.TEXT, XmlPullParser.CDSECT -> checkCss(parser.text)
                    XmlPullParser.END_DOCUMENT -> break
                }
            }
            if (!root) throw IOException("Empty SVG")
        }
        SVG.setInternalEntitiesEnabled(false)
        val svg = file.inputStream().use { SVG.getFromInputStream(it) }
        val box = svg.documentViewBox
        fun usable(w: Float, h: Float) = w.isFinite() && h.isFinite() && w > 0 && h > 0
        val ratio = when {
            box != null && usable(box.width(), box.height()) -> box.width().toDouble() / box.height()
            usable(svg.documentWidth, svg.documentHeight) -> svg.documentWidth.toDouble() / svg.documentHeight
            else -> 1.0
        }
        val width = if (ratio >= 1) 512 else (512 * ratio).roundToInt().coerceIn(1, 512)
        val height = if (ratio <= 1) 512 else (512 / ratio).roundToInt().coerceIn(1, 512)
        if (box == null && usable(svg.documentWidth, svg.documentHeight))
            svg.setDocumentViewBox(0f, 0f, svg.documentWidth, svg.documentHeight)
        svg.setDocumentWidth(width.toFloat())
        svg.setDocumentHeight(height.toFloat())
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            svg.renderToCanvas(Canvas(bitmap))
            file.outputStream().use {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG encoding failed")
                it.fd.sync()
            }
        } finally { bitmap.recycle() }
    }

    private fun checkCss(value: String) {
        // CSS escapes could disguise an import or URL. Reject them conservatively.
        if ('\\' in value || value.contains("@import", true))
            throw IOException("External SVG CSS resource")
        Regex("url\\s*\\(([^)]*)\\)", RegexOption.IGNORE_CASE).findAll(value).forEach {
            if (!it.groupValues[1].trim().trim('\"', '\'').startsWith("#"))
                throw IOException("External SVG CSS resource")
        }
    }
}
