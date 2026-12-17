package com.example.taskmanger.features.departments.data.datasource

import com.example.taskmanger.features.departments.data.models.DepartmentModel
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class DepartmentRemoteDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : DepartmentRemoteDataSource {

    private val departmentsCollection =
        firestore.collection("departments")

    override suspend fun createDepartment(
        name: String,
        description: String
    ): Resources<String> {
        return try {
            val document = departmentsCollection.document()

            val data = hashMapOf(
                "id" to document.id,
                "name" to name.trim(),
                "description" to description.trim(),
                "managerId" to null,
                "createdAt" to Timestamp.now()
            )

            document.set(data).await()

            Resources.Success(document.id)

        } catch (e: Exception) {
            Resources.Error(e, e.message ?: "Failed to create department")
        }
    }

    override suspend fun getDepartments(): Resources<List<DepartmentModel>> {
        return try {
            val snapshot = departmentsCollection
                .orderBy("name")
                .get()
                .await()

            val departments = snapshot.documents.mapNotNull { document ->
                document.data?.let { data ->
                    DepartmentModel.fromMap(document.id, data)
                }
            }

            Resources.Success(departments)

        } catch (e: Exception) {
            Resources.Error(e, e.message ?: "Failed to load departments")
        }
    }

    override fun observeDepartments(): Flow<Resources<List<DepartmentModel>>> =
        callbackFlow {
            val registration = departmentsCollection
                .orderBy("name")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        trySend(
                            Resources.Error(
                                error,
                                error.message ?: "Failed to observe departments"
                            )
                        )
                        return@addSnapshotListener
                    }

                    val departments = snapshot?.documents?.mapNotNull { document ->
                        document.data?.let { data ->
                            DepartmentModel.fromMap(document.id, data)
                        }
                    } ?: emptyList()

                    trySend(Resources.Success(departments))
                }

            awaitClose {
                registration.remove()
            }
        }


    override suspend fun getManagerDepartment(
        managerId: String
    ): Resources<DepartmentModel> {

        return try {

            if (managerId.isBlank()) {
                throw IllegalArgumentException("Manager ID cannot be empty")
            }

            val snapshot = departmentsCollection
                .whereEqualTo("managerId", managerId)
                .limit(1)
                .get()
                .await()

            val document = snapshot.documents.firstOrNull()
                ?: throw Exception("No department assigned to this manager")

            val data = document.data
                ?: throw Exception("Department data not found")

            val department = DepartmentModel.fromMap(
                document.id,
                data
            )

            Resources.Success(department)

        } catch (e: Exception) {
            Resources.Error(
                e,
                e.message ?: "Failed to load manager department"
            )
        }
    }

    override suspend fun getDepartmentById(
        departmentId: String
    ): Resources<DepartmentModel> {

        return try {
            if (departmentId.isBlank()) {
                throw IllegalArgumentException("Department ID cannot be empty")
            }

            val document = departmentsCollection
                .document(departmentId)
                .get()
                .await()

            if (!document.exists()) {
                throw Exception("Department not found")
            }

            val data = document.data
                ?: throw Exception("Department data not found")

            val department = DepartmentModel.fromMap(
                document.id,
                data
            )

            Resources.Success(department)

        } catch (e: Exception) {
            Resources.Error(
                e,
                e.message ?: "Failed to load department"
            )
        }
    }

}