package com.example.carecallapp.domain.use_cases

import android.content.Context
import androidx.appcompat.app.AppCompatActivity.MODE_PRIVATE
import com.example.carecallapp.ui.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class UserSessionManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val prefs = context.getSharedPreferences(Constants.SHARED_TOKEN_NAME, MODE_PRIVATE)

    fun getUserId(): String {
        val userId = prefs.getString(Constants.USER_ID_KEY, null) ?: ""
        return userId.ifEmpty {
            throw IllegalStateException("User ID not found in shared preferences")
        }
    }

    fun getUserRole(): String {
        val role = prefs.getString(Constants.USER_ROLE_KEY, null) ?: ""
        return role.ifEmpty {
            ""
        }
    }

}
