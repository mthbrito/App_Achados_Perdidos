package br.edu.ifpb.app_achados_perdidos.util

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

fun Context.uriParaPart(uri: Uri): MultipartBody.Part {
    val tipo = contentResolver.getType(uri) ?: "image/jpeg"
    val extensao = when {
        tipo.contains("png", ignoreCase = true) -> "png"
        tipo.contains("webp", ignoreCase = true) -> "webp"
        tipo.contains("gif", ignoreCase = true) -> "gif"
        else -> "jpg"
    }
    val nomeArquivo = "foto_${System.currentTimeMillis()}.$extensao"
    val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
    return MultipartBody.Part.createFormData("imagem", nomeArquivo, bytes.toRequestBody(tipo.toMediaType()))
}