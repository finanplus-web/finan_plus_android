// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.export

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import androidx.annotation.DrawableRes
import androidx.core.graphics.PathParser
import com.finanplus.R
import org.xmlpull.v1.XmlPullParser

private const val ANDROID = "http://schemas.android.com/apk/res/android"
private val cache = java.util.concurrent.ConcurrentHashMap<Int, List<Path>>()

/** Traçados de um ícone Phosphor (res/drawable/ph_*.xml), na caixa de 256 × 256 do desenho original. */
internal fun iconPaths(ctx: Context, @DrawableRes res: Int): List<Path> = cache.getOrPut(res) {
    val out = ArrayList<Path>()
    ctx.resources.getXml(res).use { x ->
        while (x.next() != XmlPullParser.END_DOCUMENT) {
            if (x.eventType == XmlPullParser.START_TAG && x.name == "path")
                x.getAttributeValue(ANDROID, "pathData")?.let { out += PathParser.createPathFromPathData(it) }
        }
    }
    out
}

/** Ícone do app (camadas de fundo e frente do ícone adaptável), com cantos arredondados. */
internal fun drawAppIcon(ctx: Context, c: Canvas, dst: RectF) {
    val opts = BitmapFactory.Options().apply { inScaled = false }
    val r = dst.width() * 0.26f
    c.save()
    c.clipPath(Path().apply { addRoundRect(dst, r, r, Path.Direction.CW) })
    val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    for (id in intArrayOf(R.mipmap.ic_launcher_background, R.mipmap.ic_launcher_foreground)) {
        val b = BitmapFactory.decodeResource(ctx.resources, id, opts) ?: continue
        // as camadas têm 108 dp, com a área visível nos 72 dp do meio (1/6 de margem em cada lado)
        val m = b.width / 6
        c.drawBitmap(b, Rect(m, m, b.width - m, b.height - m), dst, p)
        // sem recycle(): o PDF só lê a imagem quando a página é gravada
    }
    c.restore()
}
