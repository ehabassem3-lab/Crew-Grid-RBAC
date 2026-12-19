package com.example.taskmanger.features.auth.domain.usecase

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.domain.repositories.DepartmentRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

data class ManagerTeamData(
    val manager: UserEntity,
    val department: DepartmentEntity?,
    val employees: Resources<List<UserEntity>>
)

class GetManagerTeamUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val departmentRepository: DepartmentRepository
) {
    suspend operator fun invoke(): Resources<List<ManagerTeamData>> {
        return try {
            when (val managersResult = authRepository.getManagers()) {

                is Resources.Success -> {
                    val managers = managersResult.data.orEmpty()

                    val teams = managers.map { manager ->
                        val departmentResult =
                            departmentRepository.getManagerDepartment(manager.uid)

                        when (departmentResult) {
                            is Resources.Success -> {
                                val department = departmentResult.data

                                val employeesResult = if (department != null) {
                                    authRepository.getDepartmentEmployees(department.id)
                                } else {
                                    Resources.Success(emptyList())
                                }

                                ManagerTeamData(
                                    manager = manager,
                                    department = department,
                                    employees = employeesResult
                                )
                            }

                            is Resources.Error -> {
                                ManagerTeamData(
                                    manager = manager,
                                    department = null,
                                    employees = departmentResult
                                )
                            }

                            Resources.Loading,
                            Resources.Idle -> {
                                ManagerTeamData(
                                    manager = manager,
                                    department = null,
                                    employees = Resources.Idle
                                )
                            }
                        }
                    }

                    Resources.Success(teams)
                }

                is Resources.Error -> managersResult

                Resources.Loading -> Resources.Loading

                Resources.Idle -> Resources.Idle
            }
        } catch (exception: Exception) {
            Resources.Error(exception)
        }
    }
}
