package com.sarah.data.source

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.di.module.SecondaryAuth
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.UserDto
import com.sarah.domain.model.User
import com.sarah.domain.result.AppResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_USERS = "users"
private const val COLLECTION_USERNAMES = "usernames"

@Singleton
class FirebaseUserDataSource @Inject constructor(
    private val auth: FirebaseAuth,
    @SecondaryAuth
    private val secondaryAuth : FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {
    fun observeJudges(): Flow<List<User>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_USERS)
            .whereEqualTo("role", "judge")
            .orderBy("judgeNumber")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val judges = snapshot?.documents
                    ?.mapNotNull { it.toObject(UserDto::class.java)?.toDomain() }
                    ?: emptyList()
                trySend(judges)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getJudges(): List<User> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .whereEqualTo("role", "judge")
                .orderBy("judgeNumber")
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(UserDto::class.java)?.toDomain() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun createJudge(
        username: String,
        password: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
    ): AppResult<User> {
        return try {
            val email = "$username@internal.juriapp.com"

            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid
                ?: return AppResult.Error.Remote(message = "Gagal membuat akun")

            val dto = UserDto(
                uid = uid,
                email = email,
                username = username,
                displayName = displayName,
                role = "judge",
                isActive = true,
                judgeNumber = judgeNumber,
                expertise = expertise,
            )
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .set(dto)
                .await()

            firestore.collection(COLLECTION_USERNAMES)
                .document(username)
                .set(mapOf("email" to email))
                .await()

            secondaryAuth.signOut()
            AppResult.Success(dto.toDomain())

        } catch (e: Exception) {
            secondaryAuth.signOut()
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal membuat akun juri")
        }
    }

    suspend fun updateJudge(
        uid: String,
        displayName: String,
        judgeNumber: Int,
        expertise: String,
        isActive: Boolean,
    ): AppResult<String> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(
                    mapOf(
                        "displayName" to displayName,
                        "judgeNumber" to judgeNumber,
                        "expertise" to expertise,
                        "isActive" to isActive,
                    )
                )
                .await()
            AppResult.Success("Berhasil update data juri")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal update data juri")
        }
    }

    suspend fun updateJudgePassword(newPassword: String): AppResult<String> {
        return try {
            auth.currentUser?.updatePassword(newPassword)?.await()
            AppResult.Success(data = "Berhasil update password")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Gagal update password")
        }
    }
}