package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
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

fun openAddGoogleAccountSettings(context: Context): Boolean {
    val addGoogleIntent = Intent(Settings.ACTION_ADD_ACCOUNT).apply {
        putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (runCatching { context.startActivity(addGoogleIntent) }.isSuccess) {
        return true
    }
    val syncIntent = Intent(Settings.ACTION_SYNC_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (runCatching { context.startActivity(syncIntent) }.isSuccess) {
        return true
    }
    val fallbackIntent = Intent(Settings.ACTION_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching { context.startActivity(fallbackIntent) }.isSuccess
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
    onError: (message: String, suggestAddGoogleAccount: Boolean) -> Unit
): Job? {
    val activity = context.findActivity()
    if (activity == null) {
        onError(
            trStatic(
                "অ্যাপ অ্যাক্টিভিটি পাওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                "App activity unavailable. Please try again."
            ),
            false
        )
        return null
    }

    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Exception) {
        onError(
            trStatic(
                "গুগল সাইন-ইন কনফিগারেশন পাওয়া যায়নি।",
                "Google Sign-In configuration not found."
            ),
            false
        )
        return null
    }
    if (clientId.isEmpty()) {
        onError(
            trStatic(
                "গুগল ওয়েব ক্লায়েন্ট আইডি কনফিগার করা নেই।",
                "Google web client ID is not configured."
            ),
            false
        )
        return null
    }

    return scope.launch {
        try {
            val idToken = requestGoogleTokenWithFallback(
                activity = activity,
                credentialManager = credentialManager,
                clientId = clientId
            )
            if (idToken != null) {
                onTokenReceived(idToken)
            } else {
                onError(
                    trStatic(
                        "অপ্রত্যাশিত ক্রেডেনশিয়াল পাওয়া গেছে। আবার চেষ্টা করুন।",
                        "Unexpected credential received. Please try again."
                    ),
                    false
                )
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In cancelled (${e.type})")
            onCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google credential available (${e.type})")
            onError(
                trStatic(
                    "এই ডিভাইসে কোনো Gmail অ্যাকাউন্ট পাওয়া যায়নি। নিচের বাটন থেকে Google অ্যাকাউন্ট যোগ করুন অথবা উপরের ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।",
                    "No Gmail account is signed in on this device. Tap the button below to add a Google account or sign in with Email & Password above."
                ),
                true
            )
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e(AUTH_TAG, "Credential provider configuration missing (${e.type})")
            onError(
                trStatic(
                    "এই ডিভাইসে Google Play Services ক্রেডেনশিয়াল প্রোভাইডার সক্রিয় নেই। Play Services আপডেট ও সক্রিয় আছে কিনা দেখুন অথবা ইমেইল-পাসওয়ার্ড ব্যবহার করুন।",
                    "Google Play Services credential provider is unavailable on this device. Ensure Google Play Services is enabled and updated, or use Email & Password."
                ),
                false
            )
        } catch (e: GetCredentialUnsupportedException) {
            Log.e(AUTH_TAG, "Credential Manager unsupported (${e.type})")
            onError(
                trStatic(
                    "এই ডিভাইসে গুগল ক্রেডেনশিয়াল সাইন-ইন সমর্থিত নয়। উপরের ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।",
                    "Google Credential Sign-In is unsupported on this device. Please sign in with Email & Password above."
                ),
                false
            )
        } catch (e: GetCredentialException) {
            val detail = (e.errorMessage?.toString() ?: e.message.orEmpty()).lowercase()
            Log.e(AUTH_TAG, "Google Credential Manager failed (${e.type}): $detail")
            val (msg, suggestAddAccount) = classifyGoogleCredentialFailure(detail)
            onError(msg, suggestAddAccount)
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed (${e::class.java.simpleName})")
            onError(
                trStatic(
                    "গুগল দিয়ে প্রবেশ করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                    "Could not sign in with Google. Please try again."
                ),
                false
            )
        }
    }
}

private suspend fun requestGoogleTokenWithFallback(
    activity: Activity,
    credentialManager: CredentialManager,
    clientId: String
): String? {
    val primaryOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(primaryOption)
        .build()

    return try {
        val result = credentialManager.getCredential(activity, primaryRequest)
        extractGoogleIdToken(result.credential)
    } catch (e: GetCredentialCancellationException) {
        throw e
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialUnsupportedException) {
        throw e
    } catch (primaryError: GetCredentialException) {
        Log.w(AUTH_TAG, "Primary SignInWithGoogle sheet failed (${primaryError.type}); falling back to GetGoogleIdOption")
        val fallbackOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .setServerClientId(clientId)
            .build()
        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(fallbackOption)
            .build()
        val fallbackResult = credentialManager.getCredential(activity, fallbackRequest)
        extractGoogleIdToken(fallbackResult.credential)
    }
}

private fun extractGoogleIdToken(credential: androidx.credentials.Credential): String? {
    return if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        GoogleIdTokenCredential.createFrom(credential.data).idToken
    } else {
        null
    }
}

private fun classifyGoogleCredentialFailure(detail: String): Pair<String, Boolean> {
    return when {
        detail.contains("developer_error") ||
            detail.contains("28444") ||
            detail.contains("[10]") ||
            detail.contains("status code: 10") ||
            detail.contains("sha") ||
            detail.contains("signature") -> {
            trStatic(
                "অ্যাপের SHA-1 ফিঙ্গারপ্রিন্ট Firebase Console-এর সাথে মিলছে না (Release APK হলে Release SHA-1 যোগ করতে হবে)। আপাতত ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করতে পারেন।",
                "App SHA-1 fingerprint does not match Firebase Console (Release builds require Release SHA-1). You can sign in with Email & Password meanwhile."
            ) to false
        }
        detail.contains("network") || detail.contains("timeout") || detail.contains("connection") -> {
            trStatic(
                "ইন্টারনেট সংযোগের কারণে গুগল সাইন-ইন সম্পন্ন হয়নি। Wi-Fi বা মোবাইল ডেটা পরীক্ষা করে আবার চেষ্টা করুন।",
                "Google Sign-In failed due to network connectivity. Check Wi-Fi or mobile data and try again."
            ) to false
        }
        detail.contains("account") || detail.contains("no credential") -> {
            trStatic(
                "ডিভাইসে সক্রিয় Gmail অ্যাকাউন্ট পাওয়া যায়নি। নিচের বাটন থেকে Google অ্যাকাউন্ট যোগ করে আবার চেষ্টা করুন।",
                "No active Gmail account found on this device. Add a Google account below and try again."
            ) to true
        }
        else -> {
            trStatic(
                "গুগল অ্যাকাউন্ট পিকার চালু করা যায়নি। ডিভাইসে Gmail অ্যাকাউন্ট যোগ ও Google Play Services আপডেট আছে কিনা দেখুন, অথবা ইমেইল-পাসওয়ার্ড দিয়ে লগইন করুন।",
                "Could not open Google account picker. Ensure a Gmail account is added and Google Play Services is updated, or sign in with Email & Password."
            ) to true
        }
    }
}
