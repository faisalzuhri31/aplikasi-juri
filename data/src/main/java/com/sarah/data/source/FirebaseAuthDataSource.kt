package com.sarah.data.source

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.firestore.FirebaseFirestore
import com.sarah.data.mapper.toDomain
import com.sarah.data.model.UserDto
import com.sarah.domain.result.AppResult
import com.sarah.domain.state.AuthState
import com.sarah.domain.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val COLLECTION_USERS = "users"
private const val COLLECTION_USERNAMES = "usernames"

@Singleton
class FirebaseAuthDataSource @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {
    fun observeAuthState(): Flow<AuthState> = callbackFlow {
        trySend(AuthState.Loading)

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val fbUser = firebaseAuth.currentUser
            if (fbUser == null) {
                trySend(AuthState.Unauthenticated)
            } else {
                firestore
                    .collection(COLLECTION_USERS)
                    .document(fbUser.uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        val dto = doc.toObject(UserDto::class.java)
                        // TODO: remove debug log
                        android.util.Log.d("FLOW_DEBUG", "User doc dibaca client (observeAuthState): role=${dto?.role}, isActive=${dto?.isActive}, uid=${fbUser.uid}")
                        if (dto != null && dto.isActive) {
                            trySend(AuthState.Authenticated(dto.toDomain()))
                        } else {
                            trySend(AuthState.Unauthenticated)
                        }
                    }
                    .addOnFailureListener {
                        trySend(AuthState.Unauthenticated)
                    }
            }
        }

        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(username: String, password: String): AppResult<User> {
        return try {
            val usernameDoc = firestore
                .collection(COLLECTION_USERNAMES)
                .document(username.trim().lowercase())
                .get()
                .await()

            if (!usernameDoc.exists()) {
                return AppResult.Error.Remote("Username tidak ditemukan")
            }

            val email = usernameDoc.getString("email")
                ?: return AppResult.Error.Remote("Data akun tidak valid")

            val result = auth.signInWithEmailAndPassword(email, password).await()
            val fbUser = result.user ?: return AppResult.Error.Remote("Login gagal, coba lagi")

            val userDoc = firestore
                .collection(COLLECTION_USERS)
                .document(fbUser.uid)
                .get()
                .await()

            val dto = userDoc.toObject(UserDto::class.java)
            // TODO: remove debug log
            android.util.Log.d("FLOW_DEBUG", "User doc dibaca client (signIn): role=${dto?.role}, isActive=${dto?.isActive}, uid=${fbUser.uid}")
            
            if (dto == null) return AppResult.Error.Remote("Data user tidak ditemukan")

            if (!dto.isActive) {
                auth.signOut()
                return AppResult.Error.Remote("Akun Anda dinonaktifkan. Hubungi admin.")
            }

            AppResult.Success(dto.toDomain())

        } catch (_: FirebaseAuthInvalidCredentialsException) {
            AppResult.Error.Remote("Username atau password salah")
        } catch (e: Exception) {
            AppResult.Error.Remote(e.localizedMessage ?: "Terjadi kesalahan, coba lagi")
        }
    }

    fun signOut() = auth.signOut()

    suspend fun getCurrentUser(): User? {
        val fbUser = auth.currentUser ?: return null
        return try {
            val doc = firestore
                .collection(COLLECTION_USERS)
                .document(fbUser.uid)
                .get()
                .await()
            val dto = doc.toObject(UserDto::class.java)
            // TODO: remove debug log
            android.util.Log.d("FLOW_DEBUG", "User doc dibaca client (getCurrentUser): role=${dto?.role}, isActive=${dto?.isActive}, uid=${fbUser.uid}")
            dto?.toDomain()
        } catch (_: Exception) {
            null
        }
    }
}