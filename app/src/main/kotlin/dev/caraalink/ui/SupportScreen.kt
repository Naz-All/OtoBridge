package dev.caraalink.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.caraalink.R
import dev.caraalink.ui.theme.Oto

/**
 * The maintainer's QRIS for donations. It is a plain image in res/drawable-nodpi named qris_donation
 * (.png or .jpg); without one the donation row and page don't appear. It is looked up by name so the
 * app still builds before the image is added.
 */
object Donation {
    @android.annotation.SuppressLint("DiscouragedApi")
    fun qrisRes(context: Context): Int = context.resources.getIdentifier("qris_donation", "drawable", context.packageName)

    fun available(context: Context): Boolean = qrisRes(context) != 0
}

/** Opened from Settings only; the app never asks for money on its own. */
@Composable
fun SupportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val c = Oto.colors
    val qris = Donation.qrisRes(context)
    SubScreen(stringResource(R.string.support_title), onBack) {
        Column(Modifier.padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.support_body), style = MaterialTheme.typography.bodyLarge, color = c.muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            if (qris != 0) {
                // A QR code needs a white quiet zone around it, even in dark mode.
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White)
                        .border(1.dp, c.border, RoundedCornerShape(24.dp)).padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(qris),
                        contentDescription = stringResource(R.string.support_qris),
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.FillWidth,
                    )
                }
                Spacer(Modifier.height(20.dp))
                PrimaryButton(stringResource(R.string.support_save), { saveQris(context, qris) })
                Spacer(Modifier.height(12.dp))
                // A phone can't scan its own screen, so donors on this phone go through the gallery.
                Text(stringResource(R.string.support_how), style = MaterialTheme.typography.bodyMedium, color = c.muted, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Saves the QRIS to Pictures/OtoBridge, where banking apps' "scan from gallery" finds it. No permission needed on Android 10+. */
private fun saveQris(context: Context, res: Int) {
    val saved = runCatching {
        val bitmap = BitmapFactory.decodeResource(context.resources, res) ?: error("no image")
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "OtoBridge-QRIS.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/OtoBridge")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: error("no uri")
        context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } ?: error("no stream")
    }.getOrDefault(false)
    Toast.makeText(context, if (saved) R.string.support_saved else R.string.support_save_failed, Toast.LENGTH_LONG).show()
}
