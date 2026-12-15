package com.example.taskmanger.features.auth.data.datasource

import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRemoteDataSourceImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRemoteDataSource {

    override suspend fun register(
        email: String,
        password: String
    ): Resources<String> {

        return try {
            val result = firebaseAuth
                .createUserWithEmailAndPassword(email, password)
                .await()

            val uid = result.user?.uid
                ?: throw Exception("User ID not found")

            Resources.Success(uid)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }

    override suspend fun login(
        email: String,
        password: String
    ): Resources<String> {

        return try {
            val result = firebaseAuth
                .signInWithEmailAndPassword(email, password)
                .await()

            val uid = result.user?.uid
                ?: throw Exception("User ID not found")

            Resources.Success(uid)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }

    override suspend fun logout(): Resources<Unit> {

        return try {
            firebaseAuth.signOut()
            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }

    override fun observeAuthState(): Flow<Resources<String?>> =
        callbackFlow {

            val listener = FirebaseAuth.AuthStateListener { auth ->
                trySend(
                    Resources.Success(auth.currentUser?.uid)
                )
            }

            firebaseAuth.addAuthStateListener(listener)

            awaitClose {
                firebaseAuth.removeAuthStateListener(listener)
            }
        }

    override suspend fun isDirector(): Resources<Boolean> {

        return try {
            val user = firebaseAuth.currentUser
                ?: throw Exception("No authenticated user")

            val tokenResult = user.getIdToken(true).await()

            val isDirector = tokenResult.claims["director"] as? Boolean
                ?: false

            Resources.Success(isDirector)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }
}
