package com.example.data

import com.example.BuildConfig
import com.example.model.PublicAccountRole
import com.example.ui.theme.trStatic
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class ServerLoginRequest(
    val identifier: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class ServerLoginResponse(
    val firebaseCustomToken: String? = null,
    val accountStatus: String? = null,
    val role: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class ServerRegisterRequest(
    val fullName: String,
    val schoolCode: String,
    val mobileNumber: String,
    val password: String,
    val role: String
)

@JsonClass(generateAdapter = true)
data class ServerRegisterResponse(
    val requestId: String? = null,
    val status: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class ServerPasswordResetRequest(
    val identifier: String,
    val schoolCode: String,
    val mobileNumber: String
)

@JsonClass(generateAdapter = true)
data class ServerPasswordResetResponse(
    val status: String? = null,
    val message: String? = null
)

interface SchoolAuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: ServerLoginRequest): Response<ServerLoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: ServerRegisterRequest): Response<ServerRegisterResponse>

    @POST("auth/password-reset")
    suspend fun requestPasswordReset(
        @Body request: ServerPasswordResetRequest
    ): Response<ServerPasswordResetResponse>
}

sealed interface ServerAuthOutcome {
    data class AuthenticatedWithCustomToken(val customToken: String) : ServerAuthOutcome
    data class PendingApproval(val message: String) : ServerAuthOutcome
    data class EndpointNotConfigured(val isGoogleSignInRecommended: Boolean = true) : ServerAuthOutcome
    data class Failure(val userMessage: String) : ServerAuthOutcome
}

sealed interface ServerRegistrationOutcome {
    data class SubmittedPending(val message: String) : ServerRegistrationOutcome
    data object EndpointNotConfigured : ServerRegistrationOutcome
    data class DuplicateAccount(val userMessage: String) : ServerRegistrationOutcome
    data class Failure(val userMessage: String) : ServerRegistrationOutcome
}

sealed interface ServerPasswordResetOutcome {
    data class Submitted(val message: String) : ServerPasswordResetOutcome
    data object EndpointNotConfigured : ServerPasswordResetOutcome
    data class Failure(val userMessage: String) : ServerPasswordResetOutcome
}

interface SchoolServerAuthClient {
    fun isServerEndpointConfigured(): Boolean
    suspend fun loginWithCredentials(identifier: String, password: String): ServerAuthOutcome
    suspend fun submitRegistration(
        fullName: String,
        schoolCode: String,
        mobileNumber: String,
        password: String,
        role: PublicAccountRole
    ): ServerRegistrationOutcome

    suspend fun requestPasswordReset(
        identifier: String,
        schoolCode: String,
        mobileNumber: String
    ): ServerPasswordResetOutcome
}

class RetrofitSchoolServerAuthClient(
    private val baseUrl: String = BuildConfig.SCHOOL_AUTH_BASE_URL.trim()
) : SchoolServerAuthClient {

    private val apiService: SchoolAuthApiService? by lazy {
        val normalized = normalizeHttpsBaseUrl(baseUrl) ?: return@lazy null
        val logging = HttpLoggingInterceptor().apply {
            // Never log request/response bodies to protect passwords and tokens
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        Retrofit.Builder()
            .baseUrl(normalized)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SchoolAuthApiService::class.java)
    }

    override fun isServerEndpointConfigured(): Boolean = apiService != null

    override suspend fun loginWithCredentials(
        identifier: String,
        password: String
    ): ServerAuthOutcome {
        val service = apiService ?: return ServerAuthOutcome.EndpointNotConfigured()
        return try {
            val response = service.login(ServerLoginRequest(identifier.trim(), password))
            val body = response.body()
            val errorMsg = if (!response.isSuccessful) extractServerErrorMessage(response.errorBody()) else null
            val token = body?.firebaseCustomToken
            when {
                response.isSuccessful && !token.isNullOrBlank() ->
                    ServerAuthOutcome.AuthenticatedWithCustomToken(token)

                response.code() == 403 ->
                    ServerAuthOutcome.PendingApproval(
                        errorMsg ?: body?.message ?: trStatic(
                            "আপনার অ্যাকাউন্ট এখনো বিদ্যালয় প্রশাসনের অনুমোদনের অপেক্ষায় রয়েছে।",
                            "Your account is still awaiting school administration approval."
                        )
                    )

                response.code() == 401 ->
                    ServerAuthOutcome.Failure(
                        errorMsg ?: trStatic("আইডি অথবা পাসওয়ার্ড সঠিক নয়।", "Invalid ID or password.")
                    )

                response.code() == 429 ->
                    ServerAuthOutcome.Failure(
                        errorMsg ?: trStatic(
                            "অনেকবার চেষ্টা করা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন।",
                            "Too many attempts. Please try again later."
                        )
                    )

                else ->
                    ServerAuthOutcome.Failure(
                        errorMsg ?: trStatic(
                            "লগইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন অথবা গুগল দিয়ে প্রবেশ করুন।",
                            "Could not complete sign in. Please try again or sign in with Google."
                        )
                    )
            }
        } catch (_: SocketTimeoutException) {
            ServerAuthOutcome.Failure(
                trStatic(
                    "সার্ভার চালু হতে সময় নিচ্ছে। কয়েক সেকেন্ড পর আবার চেষ্টা করুন অথবা নিচের 'গুগল দিয়ে প্রবেশ করুন' বাটন ব্যবহার করুন।",
                    "Server is waking up and took too long to respond. Try again in a few seconds or use Google Sign-In."
                )
            )
        } catch (_: Exception) {
            ServerAuthOutcome.Failure(
                trStatic(
                    "সার্ভারের সাথে সংযোগ স্থাপন করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন অথবা গুগল দিয়ে প্রবেশ করুন।",
                    "Could not connect to server. Please check your internet connection or sign in with Google."
                )
            )
        }
    }

    override suspend fun submitRegistration(
        fullName: String,
        schoolCode: String,
        mobileNumber: String,
        password: String,
        role: PublicAccountRole
    ): ServerRegistrationOutcome {
        val service = apiService ?: return ServerRegistrationOutcome.EndpointNotConfigured
        return try {
            val response = service.register(
                ServerRegisterRequest(
                    fullName = fullName.trim(),
                    schoolCode = schoolCode.trim(),
                    mobileNumber = mobileNumber.trim(),
                    password = password,
                    role = role.name
                )
            )
            val errorMsg = if (!response.isSuccessful) extractServerErrorMessage(response.errorBody()) else null
            when {
                response.isSuccessful -> ServerRegistrationOutcome.SubmittedPending(
                    response.body()?.message ?: trStatic(
                        "নিবন্ধন অনুরোধ সফলভাবে জমা হয়েছে। প্রশাসনিক অনুমোদনের পর লগইন করতে পারবেন।",
                        "Registration request submitted successfully. You can sign in after admin approval."
                    )
                )
                response.code() == 409 -> ServerRegistrationOutcome.DuplicateAccount(
                    errorMsg ?: trStatic(
                        "এই মোবাইল নম্বর বা আইডি দিয়ে ইতিমধ্যে নিবন্ধন করা হয়েছে।",
                        "An account is already registered with this mobile number or ID."
                    )
                )
                else -> ServerRegistrationOutcome.Failure(
                    errorMsg ?: trStatic(
                        "নিবন্ধন অনুরোধ পাঠানো যায়নি। অনুগ্রহ করে তথ্য যাচাই করে আবার চেষ্টা করুন।",
                        "Could not submit registration request. Please verify details and try again."
                    )
                )
            }
        } catch (_: SocketTimeoutException) {
            ServerRegistrationOutcome.Failure(
                trStatic(
                    "সার্ভার চালু হতে সময় নিচ্ছে। কয়েক সেকেন্ড পর আবার চেষ্টা করুন।",
                    "Server is waking up and timed out. Please try again in a few seconds."
                )
            )
        } catch (_: Exception) {
            ServerRegistrationOutcome.Failure(
                trStatic(
                    "সার্ভারের সাথে সংযোগ স্থাপন করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                    "Could not connect to server. Please check your internet connection."
                )
            )
        }
    }

    override suspend fun requestPasswordReset(
        identifier: String,
        schoolCode: String,
        mobileNumber: String
    ): ServerPasswordResetOutcome {
        val service = apiService ?: return ServerPasswordResetOutcome.EndpointNotConfigured
        return try {
            val response = service.requestPasswordReset(
                ServerPasswordResetRequest(
                    identifier = identifier.trim(),
                    schoolCode = schoolCode.trim(),
                    mobileNumber = mobileNumber.trim()
                )
            )
            if (response.isSuccessful) {
                ServerPasswordResetOutcome.Submitted(
                    response.body()?.message ?: trStatic(
                        "পাসওয়ার্ড রিসেট অনুরোধ গৃহীত হয়েছে। যাচাইয়ের পর নির্দেশনা পাঠানো হবে।",
                        "Password reset request accepted. Instructions will be sent after verification."
                    )
                )
            } else {
                val errorMsg = extractServerErrorMessage(response.errorBody())
                ServerPasswordResetOutcome.Failure(
                    errorMsg ?: trStatic(
                        "অনুরোধ প্রক্রিয়াকরণ করা যায়নি। অনুগ্রহ করে সঠিক তথ্য দিয়ে আবার চেষ্টা করুন।",
                        "Could not process request. Please provide valid details and try again."
                    )
                )
            }
        } catch (_: SocketTimeoutException) {
            ServerPasswordResetOutcome.Failure(
                trStatic(
                    "সার্ভার চালু হতে সময় নিচ্ছে। কয়েক সেকেন্ড পর আবার চেষ্টা করুন।",
                    "Server is waking up and timed out. Please try again in a few seconds."
                )
            )
        } catch (_: Exception) {
            ServerPasswordResetOutcome.Failure(
                trStatic(
                    "সার্ভারের সাথে সংযোগ স্থাপন করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                    "Could not connect to server. Please check your internet connection."
                )
            )
        }
    }

    private fun extractServerErrorMessage(errorBody: ResponseBody?): String? {
        val raw = try {
            errorBody?.string()?.trim()
        } catch (_: Exception) {
            null
        } ?: return null
        if (raw.isEmpty()) return null
        return try {
            val parsed = JSONObject(raw).optString("message", "").trim()
            parsed.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    private fun normalizeHttpsBaseUrl(rawUrl: String): String? {
        if (rawUrl.isBlank() || !rawUrl.startsWith("https://")) return null
        return if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"
    }
}
