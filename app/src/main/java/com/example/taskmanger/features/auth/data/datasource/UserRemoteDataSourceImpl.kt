package com.example.taskmanger.features.auth.data.datasource

import com.example.taskmanger.features.auth.data.models.UserModel
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRemoteDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRemoteDataSource {

    private val usersCollection = firestore.collection("users")

    override suspend fun createUser(
        user: UserModel
    ): Resources<UserModel> {

        return try {

            // All newly registered users start as EMPLOYEE.
            val newUser = user.copy(
                role = "EMPLOYEE",
                departmentId = null
            )

            val userData = mapOf(
                "uid" to newUser.uid,
                "name" to newUser.name,
                "email" to newUser.email,
                "role" to newUser.role,
                "departmentId" to newUser.departmentId,
                "createdAt" to FieldValue.serverTimestamp()
            )

            usersCollection
                .document(newUser.uid)
                .set(userData)
                .await()

            Resources.Success(newUser)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }

    override suspend fun getUser(
        uid: String
    ): Resources<UserModel> {

        return try {

            val document = usersCollection
                .document(uid)
                .get()
                .await()

            if (!document.exists()) {
                throw Exception("User profile not found")
            }

            val user = UserModel.fromMap(
                document.data ?: emptyMap()
            )

            Resources.Success(user)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }
}
