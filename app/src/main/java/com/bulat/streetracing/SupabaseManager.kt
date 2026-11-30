package com.bulat.streetracing

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Supabase access for Street Racing.
 *
 * Only the publishable key is embedded in the Android app. Database access is
 * additionally protected by the project's Row Level Security policies.
 */
object SupabaseManager {
    private val client by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth)
            install(Postgrest)
        }
    }

    /** Creates an account. Email confirmation may be required by project settings. */
    suspend fun register(email: String, password: String, nickname: String) {
        require(email.isNotBlank()) { "Введите email." }
        require(password.length >= 6) { "Пароль должен содержать не менее 6 символов." }
        require(nickname.length in 3..20 && nickname == nickname.trim()) {
            "Никнейм должен содержать от 3 до 20 символов без пробелов по краям."
        }

        client.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
            data = buildJsonObject {
                put("nickname", nickname)
            }
        }
    }

    /** Signs in an existing player with email and password. */
    suspend fun login(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    suspend fun logout() {
        client.auth.signOut()
    }

    /** Changes the nickname of the currently signed-in player. */
    suspend fun updateNickname(nickname: String) {
        require(nickname.length in 3..20 && nickname == nickname.trim()) {
            "Никнейм должен содержать от 3 до 20 символов без пробелов по краям."
        }
        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Сначала войдите в аккаунт.")

        client.from("profiles").update({
            set("nickname", nickname)
        }) {
            filter {
                eq("id", userId)
            }
        }
    }

    /** Saves a race time in milliseconds for the signed-in player. */
    suspend fun submitRaceRecord(trackId: String, timeMs: Long) {
        require(trackId.isNotBlank() && trackId.length <= 64) { "Некорректный идентификатор трассы." }
        require(timeMs > 0L) { "Время заезда должно быть больше нуля." }

        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Чтобы сохранить рекорд, сначала войдите в аккаунт.")

        client.from("race_records").insert(
            NewRaceRecord(
                userId = userId,
                trackId = trackId,
                timeMs = timeMs
            )
        )
    }

    /** Returns the fastest personal bests for a track. */
    suspend fun getLeaderboard(trackId: String): List<LeaderboardEntry> {
        require(trackId.isNotBlank() && trackId.length <= 64) { "Некорректный идентификатор трассы." }

        return client.from("leaderboard")
            .select {
                filter {
                    eq("track_id", trackId)
                }
                order("time_ms", Order.ASCENDING)
                limit(50)
            }
            .decodeList<LeaderboardEntry>()
    }

    fun isSignedIn(): Boolean = client.auth.currentUserOrNull() != null
}

@Serializable
private data class NewRaceRecord(
    @SerialName("user_id") val userId: String,
    @SerialName("track_id") val trackId: String,
    @SerialName("time_ms") val timeMs: Long
)

@Serializable
private data class ProfileUpdate(
    val nickname: String
)

@Serializable
data class LeaderboardEntry(
    @SerialName("track_id") val trackId: String,
    @SerialName("user_id") val userId: String,
    val nickname: String,
    @SerialName("time_ms") val timeMs: Long,
    @SerialName("created_at") val createdAt: String
)
