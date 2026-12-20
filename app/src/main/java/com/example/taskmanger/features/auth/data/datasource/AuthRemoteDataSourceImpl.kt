package com.example.taskmanger.features.auth.data.datasource

import com.example.taskmanger.features.auth.data.models.GoogleAuthUserModel
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRemoteDataSourceImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRemoteDataSource {

    private suspend fun ensurePublicProfile(
        uid: String,
        fallbackName: String
    ) {
        val userDocument = firestore
            .collection("users")
            .document(uid)
            .get()
            .await()

        val name = userDocument.getString("name")
            ?.takeIf { it.isNotBlank() }
            ?: fallbackName

        firestore
            .collection("publicProfiles")
            .document(uid)
            .set(
                mapOf(
                    "uid" to uid,
                    "name" to name
                )
            )
            .await()
    }

    override suspend fun register(
        email: String,
        password: String
    ): Resources<String> {
        return try {
            val result = firebaseAuth
                .createUserWithEmailAndPassword(email, password)
                .await()

            val user = result.user
                ?: throw Exception("User is null")

            val uid = user.uid

            ensurePublicProfile(
                uid = uid,
                fallbackName = email.substringBefore("@")
            )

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

            val user = result.user
                ?: throw Exception("User is null")

            ensurePublicProfile(
                uid = user.uid,
                fallbackName = user.displayName
                    ?: user.email?.substringBefore("@").orEmpty()
            )

            Resources.Success(user.uid)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }

    override suspend fun googleLogin(
        idToken: String
    ): Resources<GoogleAuthUserModel> {
        return try {
            val credential = GoogleAuthProvider.getCredential(
                idToken,
                null
            )

            val result = firebaseAuth
                .signInWithCredential(credential)
                .await()

            val user = result.user
                ?: throw Exception("Google authentication failed")

            val googleUser = GoogleAuthUserModel(
                uid = user.uid,
                name = user.displayName.orEmpty(),
                email = user.email.orEmpty()
            )

            ensurePublicProfile(
                uid = user.uid,
                fallbackName = user.displayName
                    ?: user.email?.substringBefore("@").orEmpty()
            )

            Resources.Success(googleUser)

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
                ?: return Resources.Success(false)

            val tokenResult = user.getIdToken(true).await()

            val isDirector = tokenResult.claims["director"] == true

            Resources.Success(isDirector)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }
}
