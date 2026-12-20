package com.example.taskmanger.features.auth.data.datasource

import com.example.taskmanger.features.auth.data.models.UserModel
import com.example.taskmanger.features.auth.domain.entities.UserRole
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
    private val departmentsCollection = firestore.collection("departments")


    override suspend fun createUser(
        user: UserModel
    ): Resources<UserModel> {
        return try {
            val employee = user.copy(
                role = UserRole.EMPLOYEE.name,
                departmentId = null
            )

            val userData = mapOf(
                "uid" to employee.uid,
                "name" to employee.name,
                "email" to employee.email,
                "role" to employee.role,
                "departmentId" to employee.departmentId,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val publicProfileData = mapOf(
                "uid" to employee.uid,
                "name" to employee.name
            )

            val batch = firestore.batch()

            batch.set(
                usersCollection.document(employee.uid),
                userData
            )

            batch.set(
                firestore.collection("publicProfiles")
                    .document(employee.uid),
                publicProfileData
            )

            batch.commit().await()

            Resources.Success(employee)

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
            val document = usersCollection.document(uid).get().await()

            if (!document.exists()) {
                throw Exception("User profile not found")
            }

            val user = UserModel.fromMap(
                (document.data ?: emptyMap()) + ("uid" to document.id)
            )

            Resources.Success(user)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }

    // Google login: preserve existing profiles and create only missing ones.

    override suspend fun getOrCreateGoogleUser(
        user: UserModel
    ): Resources<UserModel> {
        return try {
            if (user.uid.isBlank()) {
                throw IllegalArgumentException("User ID cannot be empty")
            }

            val userRef = usersCollection.document(user.uid)

            val publicProfileRef = firestore
                .collection("publicProfiles")
                .document(user.uid)

            val savedUser = firestore.runTransaction { transaction ->

                val userSnapshot = transaction.get(userRef)
                val publicProfileSnapshot =
                    transaction.get(publicProfileRef)

                val savedUser = if (userSnapshot.exists()) {
                    // Preserve existing role and department.
                    UserModel.fromMap(
                        (userSnapshot.data ?: emptyMap()) +
                                ("uid" to userSnapshot.id)
                    )
                } else {
                    val newUser = user.copy(
                        role = UserRole.EMPLOYEE.name,
                        departmentId = null
                    )

                    val userData = mapOf(
                        "uid" to newUser.uid,
                        "name" to newUser.name,
                        "email" to newUser.email,
                        "role" to UserRole.EMPLOYEE.name,
                        "departmentId" to null,
                        "createdAt" to FieldValue.serverTimestamp()
                    )

                    transaction.set(userRef, userData)

                    newUser
                }

                // Ensure every Google user has a public profile.
                if (!publicProfileSnapshot.exists()) {
                    transaction.set(
                        publicProfileRef,
                        mapOf(
                            "uid" to savedUser.uid,
                            "name" to savedUser.name
                        )
                    )
                }

                savedUser
            }.await()

            Resources.Success(savedUser)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(e)
        }
    }

    // =====================================
    // MANAGER CANDIDATES
    // =====================================

    override suspend fun getAvailableManagerCandidates():
            Resources<List<UserModel>> {
        return try {
            val snapshot = usersCollection
                .whereEqualTo("role", UserRole.EMPLOYEE.name)
                .whereEqualTo("departmentId", null)
                .get()
                .await()

            val users = snapshot.documents
                .mapNotNull { document ->
                    document.data?.let { data ->
                        UserModel.fromMap(data + ("uid" to document.id))
                    }
                }
                .sortedBy { it.name.lowercase() }

            Resources.Success(users)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                e,
                e.message ?: "Failed to load available manager candidates"
            )
        }
    }

    override suspend fun assignManagerToDepartment(
        managerId: String,
        departmentId: String
    ): Resources<Unit> {
        return try {
            val userRef = usersCollection.document(managerId)
            val departmentRef = departmentsCollection.document(departmentId)

            firestore.runTransaction { transaction ->

                val userSnapshot = transaction.get(userRef)
                val departmentSnapshot = transaction.get(departmentRef)

                if (!userSnapshot.exists()) {
                    throw Exception("User does not exist")
                }

                if (!departmentSnapshot.exists()) {
                    throw Exception("Department does not exist")
                }

                val role = userSnapshot.getString("role")
                val currentDepartmentId =
                    userSnapshot.getString("departmentId")
                val currentManagerId =
                    departmentSnapshot.getString("managerId")

                if (
                    role != UserRole.EMPLOYEE.name ||
                    currentDepartmentId != null
                ) {
                    throw Exception(
                        "This user is not available for manager assignment"
                    )
                }

                if (currentManagerId != null) {
                    throw Exception("This department already has a manager")
                }

                transaction.update(
                    userRef,
                    mapOf(
                        "role" to UserRole.MANAGER.name,
                        "departmentId" to departmentId
                    )
                )

                transaction.update(
                    departmentRef,
                    "managerId",
                    managerId
                )

                Unit
            }.await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                e,
                e.message ?: "Failed to assign manager"
            )
        }
    }

    // =====================================
    // AVAILABLE EMPLOYEES
    // =====================================

    override suspend fun getAvailableEmployees():
            Resources<List<UserModel>> {
        return try {
            val snapshot = usersCollection
                .whereEqualTo("role", UserRole.EMPLOYEE.name)
                .whereEqualTo("departmentId", null)
                .get()
                .await()

            val employees = snapshot.documents
                .mapNotNull { document ->
                    document.data?.let { data ->
                        UserModel.fromMap(data + ("uid" to document.id))
                    }
                }
                .sortedBy { it.name.lowercase() }

            Resources.Success(employees)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                e,
                e.message ?: "Failed to load available employees"
            )
        }
    }

    // =====================================
    // DEPARTMENT EMPLOYEES
    // =====================================

    override suspend fun getDepartmentEmployees(
        departmentId: String
    ): Resources<List<UserModel>> {
        return try {
            if (departmentId.isBlank()) {
                throw IllegalArgumentException("Department ID cannot be empty")
            }

            val snapshot = usersCollection
                .whereEqualTo("role", UserRole.EMPLOYEE.name)
                .whereEqualTo("departmentId", departmentId)
                .get()
                .await()

            val employees = snapshot.documents
                .mapNotNull { document ->
                    document.data?.let { data ->
                        UserModel.fromMap(data + ("uid" to document.id))
                    }
                }
                .sortedBy { it.name.lowercase() }

            Resources.Success(employees)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                e,
                e.message ?: "Failed to load department employees"
            )
        }
    }

    // =====================================
    // ASSIGN EMPLOYEE TO DEPARTMENT
    // =====================================

    override suspend fun assignEmployeeToDepartment(
        employeeId: String,
        departmentId: String
    ): Resources<Unit> {
        return try {
            if (employeeId.isBlank() || departmentId.isBlank()) {
                throw IllegalArgumentException(
                    "Employee ID and department ID cannot be empty"
                )
            }

            val employeeRef = usersCollection.document(employeeId)
            val departmentRef = departmentsCollection.document(departmentId)

            firestore.runTransaction { transaction ->

                val employeeSnapshot = transaction.get(employeeRef)
                val departmentSnapshot = transaction.get(departmentRef)

                if (!employeeSnapshot.exists()) {
                    throw Exception("Employee does not exist")
                }

                if (!departmentSnapshot.exists()) {
                    throw Exception("Department does not exist")
                }

                val role = employeeSnapshot.getString("role")
                val currentDepartmentId =
                    employeeSnapshot.getString("departmentId")

                if (role != UserRole.EMPLOYEE.name) {
                    throw Exception("This user is not an employee")
                }

                if (currentDepartmentId != null) {
                    throw Exception(
                        "This employee already belongs to a department"
                    )
                }

                transaction.update(
                    employeeRef,
                    "departmentId",
                    departmentId
                )

                Unit
            }.await()

            Resources.Success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resources.Error(
                e,
                e.message ?: "Failed to assign employee"
            )
        }
    }

    override suspend fun getManagers(): Resources<List<UserModel>> {
        return try {
            val snapshot = usersCollection
                .whereEqualTo("role", UserRole.MANAGER.name)
                .get()
                .await()

            val managers = snapshot.documents.mapNotNull { document ->
                document.data?.let { data ->
                    UserModel.fromMap(
                        map = data + ("uid" to document.id)
                    )
                }
            }

            Resources.Success(managers)

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Resources.Error(exception)
        }
    }

}