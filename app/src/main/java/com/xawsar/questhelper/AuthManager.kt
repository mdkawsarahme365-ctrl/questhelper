package com.xawsar.questhelper

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

/**
 * Google Sign-In আসল কাজ করার জন্য Google Cloud Console-এ
 * OAuth client সেটআপ করতে হবে:
 * - Package name: com.xawsar.questhelper
 * - SHA-1 fingerprint (debug keystore থেকে)
 * এটা না করলে sign-in চেষ্টা করলে DEVELOPER_ERROR (code 10) আসবে।
 * বিস্তারিত README.md তে আছে।
 */
class AuthManager(context: Context) {

    private val client: GoogleSignInClient

    init {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()
        client = GoogleSignIn.getClient(context, options)
    }

    fun signInIntent(): Intent = client.signInIntent

    fun currentAccount(context: Context): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }

    fun handleSignInResult(data: Intent?): Result<GoogleSignInAccount> {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            if (account != null) {
                Result.success(account)
            } else {
                Result.failure(Exception("Sign-in account null"))
            }
        } catch (e: ApiException) {
            Result.failure(e)
        }
    }

    fun signOut(onDone: () -> Unit) {
        client.signOut().addOnCompleteListener { onDone() }
    }
}
