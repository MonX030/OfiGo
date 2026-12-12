package com.ofigo.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.ofigo.app.R
import java.io.File
import java.io.FileOutputStream

/**
 * Manejo de las fotos del problema (paso 2 de "Publicar trabajo").
 * La foto elegida se copia, reducida, a la carpeta privada de la app (files/photos),
 * así no depende del permiso temporal de la galería y nadie más puede leerla.
 */
object PhotoStore {

    const val MAX_PHOTOS = 3
    const val MAX_BYTES = 10L * 1024 * 1024
    private val ALLOWED = setOf("image/jpeg", "image/jpg", "image/png")

    sealed class Result {
        data class Ok(val token: String) : Result()
        data class Error(val message: String) : Result()
    }

    fun import(context: Context, uri: Uri): Result {
        val cr = context.contentResolver
        val type = cr.getType(uri)?.lowercase()
        if (type == null || type !in ALLOWED) return Result.Error("Solo se permiten fotos JPG o PNG.")
        var size = -1L
        cr.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst() && !c.isNull(0)) size = c.getLong(0)
        }
        if (size > MAX_BYTES) return Result.Error("La foto pesa más de 10 MB. Elige una más ligera.")

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0) return Result.Error("No se pudo leer la foto.")
        var sample = 1
        while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
        val bmp = cr.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return Result.Error("No se pudo leer la foto.")

        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "foto_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        bmp.recycle()
        return Result.Ok(file.absolutePath)
    }

    fun delete(token: String) {
        if (token != AppState.SAMPLE_PHOTO) File(token).delete()
    }

    /** Carga una miniatura de la foto (de ejemplo o guardada). */
    fun thumbnail(context: Context, token: String, maxPx: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        if (token == AppState.SAMPLE_PHOTO) BitmapFactory.decodeResource(context.resources, R.drawable.photo_outlet, opts)
        else BitmapFactory.decodeFile(token, opts)
        var sample = 1
        while (opts.outWidth / sample > maxPx * 2 || opts.outHeight / sample > maxPx * 2) sample *= 2
        val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
        return if (token == AppState.SAMPLE_PHOTO) BitmapFactory.decodeResource(context.resources, R.drawable.photo_outlet, o2)
        else BitmapFactory.decodeFile(token, o2)
    }
}
