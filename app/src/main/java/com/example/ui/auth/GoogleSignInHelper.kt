package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.trStatic
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val AUTH_TAG = "Auth"

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoGoogleSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onTokenReceived: (String) -> Unit,
    onUnavailable: () -> Unit
): Job? {
    val activity = context.findActivity()
    if (activity == null) {
        onUnavailable()
        return null
    }

    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Exception) {
        onUnavailable()
        return null
    }
    if (clientId.isEmpty()) {
        onUnavailable()
        return null
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return scope.launch {
        try {
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                onTokenReceived(idToken)
            } else {
                onUnavailable()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnavailable()
        }
    }
}

fun launchInteractiveGoogleSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onTokenReceived: (String) -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
): Job? {
    val activity = context.findActivity()
    if (activity == null) {
        onError(trStatic("অ্যাপ অ্যাক্টিভিটি পাওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।", "App activity unavailable. Please try again."))
        return null
    }

    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Exception) {
        onError(trStatic("গুগল সাইন-ইন কনফিগারেশন পাওয়া যায়নি।", "Google Sign-In configuration not found."))
        return null
    }
    if (clientId.isEmpty()) {
        onError(trStatic("গুগল ওয়েব ক্লায়েন্ট আইডি কনফিগার করা নেই।", "Google web client ID is not configured."))
        return null
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    return scope.launch {
        try {
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                onTokenReceived(idToken)
            } else {
                onError(trStatic("অপ্রত্যাশিত ক্রেডেনশিয়াল পাওয়া গেছে। আবার চেষ্টা করুন।", "Unexpected credential received. Please try again."))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google account available on device: ${e.message}", e)
            onError(
                trStatic(
                    "এই ডিভাইস বা এমুলেটরে কোনো গুগল (Gmail) অ্যাকাউন্ট লগইন করা নেই। ডিভাইসের Settings → Google থেকে একটি Gmail অ্যাকাউন্ট যোগ করুন (অথবা এমুলেটরে 'Sign in with ease' আসলে বামের 'SKIP' চেপে Gmail ও পাসওয়ার্ড দিয়ে লগইন করুন)।",
                    "No Google (Gmail) account is signed in on this device/emulator. Add a Gmail account in Device Settings → Google (or on an emulator, tap 'SKIP' on 'Sign in with ease' and sign in with Gmail)."
                )
            )
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e(AUTH_TAG, "Credential provider configuration missing (${e.type}): ${e.message}", e)
            onError(
                trStatic(
                    "এই ডিভাইস বা এমুলেটরে Google Play Services ক্রেডেনশিয়াল প্রোভাইডার সক্রিয় নেই। Play Services আপডেট ও সক্রিয় আছে কিনা পরীক্ষা করুন।",
                    "Google Play Services credential provider is unavailable on this device/emulator. Please ensure Google Play Services is enabled and updated."
                )
            )
        } catch (e: GetCredentialUnsupportedException) {
            Log.e(AUTH_TAG, "Credential Manager unsupported (${e.type}): ${e.message}", e)
            onError(
                trStatic(
                    "এই ডিভাইসে গুগল ক্রেডেনশিয়াল সাইন-ইন সমর্থিত নয়। Google Play Services সক্রিয় আছে কিনা যাচাই করুন।",
                    "Google Credential Sign-In is unsupported on this device. Please verify Google Play Services is active."
                )
            )
        } catch (e: GetCredentialException) {
            Log.e(AUTH_TAG, "Google Credential Manager failed (${e.type}): ${e.message}", e)
            onError(
                trStatic(
                    "গুগল অ্যাকাউন্ট পিকার চালু করা যায়নি। ইন্টারনেট সংযোগ, Google Play Services ও ডিভাইসে একটি Gmail অ্যাকাউন্ট লগইন আছে কিনা পরীক্ষা করে আবার চেষ্টা করুন।",
                    "Could not open Google account picker. Please check internet connection, Google Play Services, and that a Gmail account is signed in on the device."
                )
            )
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onError(trStatic("গুগল দিয়ে প্রবেশ করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।", "Could not sign in with Google. Please try again."))
        }
    }
}
