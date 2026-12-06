package com.example.carecallapp.ui.utils

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.location.Location
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.example.carecallapp.R
import com.example.carecallapp.databinding.CustomDialogBinding
import com.example.carecallapp.databinding.ErrorDialogBinding
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

fun submitToGoogleForm(userName: String, message: String) {
    val client = OkHttpClient()
    val formBody = FormBody.Builder()
        .add("entry.1694410979", userName)
        .add("entry.1501147422", message)
        .build()

    val request = Request.Builder()
        .url("https://docs.google.com/forms/d/e/1FAIpQLScR5kxsiotw-tGFwH_27El-_RSfujAeb_IfEFaACfK0bstgKg/formResponse")
        .post(formBody)
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            e.printStackTrace()
        }
        override fun onResponse(call: Call, response: Response) {
            if (response.isSuccessful) {
                Log.d("Form", "Sent successfully!")
            } else {
                Log.e("Form", "Failed: ${response.code}")
            }
        }
    })
}

fun String.toBitMap():Bitmap {
        val imageBytes = Base64.decode(this, Base64.DEFAULT)
        return  BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
}

class ShowState @Inject constructor(@ApplicationContext val context:Context){
    fun showError(message: String) {

        AlertDialog.Builder(context)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}

class SharedViews @Inject constructor(@ApplicationContext val context:Context){

}

 fun formatDateTimeToShow(input: String?): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
        val date = inputFormat.parse(input!!)
        outputFormat.format(date!!)
    } catch (e: Exception) {
        input!!
    }
}
fun formatDateToRequests(input: String?): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH)
        val messageDate = inputFormat.parse(input!!)
        val now = Calendar.getInstance()
        val msgCal = Calendar.getInstance().apply { time = messageDate!! }

        val sameDay = now.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR)
                && now.get(Calendar.DAY_OF_YEAR) == msgCal.get(Calendar.DAY_OF_YEAR)

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = yesterday.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR)
                && yesterday.get(Calendar.DAY_OF_YEAR) == msgCal.get(Calendar.DAY_OF_YEAR)

        val timeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
        val fullDateFormat = SimpleDateFormat("d MMM yyyy, hh:mm a", Locale.ENGLISH)

        when {
            sameDay -> "Today - ${messageDate?.let { timeFormat.format(it) }}"
            isYesterday -> "Yesterday - ${timeFormat.format(messageDate)}"
            else -> fullDateFormat.format(messageDate)
        }
    } catch (e: Exception) {
        input ?: ""
    }
}

 fun bitmapToBase64(bitmap: Bitmap): String {
    val outputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream) // ضغط بنسبة 50%
    val byteArray = outputStream.toByteArray()
    return Base64.encodeToString(byteArray, Base64.NO_WRAP)
}

fun getBitmapFromVector(
    context: Context,
    @DrawableRes drawableId: Int,
    width: Int,
    height: Int
): Bitmap {
    val vectorDrawable = ContextCompat.getDrawable(context, drawableId)!!
    vectorDrawable.setBounds(0, 0, width, height)

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    vectorDrawable.draw(canvas)

    return bitmap
}

 fun calculateDistance(start: LatLng, end: LatLng): Float {
    val results = FloatArray(1)
    Location.distanceBetween(
        start.latitude,
        start.longitude,
        end.latitude,
        end.longitude,
        results
    )
    return results[0] // المسافة بالمتر
}
