# TaskManger --- AI Feature Development Guide

> Purpose: Give an AI assistant the project conventions and established
> architecture so new features can be implemented without repeatedly
> asking for existing files.
>
> **Important:** This guide documents the conventions and implementation
> details established so far. It is not a substitute for checking a
> specific file when an exact API, field, rule, or implementation detail
> is not documented here.

## 1. Project identity

-   Project: `TaskManger`
-   Android package / namespace: `com.example.taskmanger`
-   Main language: Kotlin
-   UI: Jetpack Compose with Material 3
-   Backend: Firebase Authentication and Cloud Firestore
-   Dependency injection: Dagger Hilt
-   Async work: Kotlin Coroutines and Flow
-   Navigation: sealed routes and `NavHost`
-   Architecture: feature-based Clean Architecture

The project folder used locally is:

``` text
G:\Projects_mobile\TaskManger
```

The root package spelling `taskmanger` is intentional. Do not silently
rename it to `taskmanager`.

## 2. Non-negotiable development rules

When adding or changing a feature:

1.  Follow the existing project structure and naming.

2.  Use the flow:

    `DataSource → Repository → UseCase → ViewModel → Compose UI`

3.  Keep data models in the data layer and entities in the domain layer.

4.  Use Events + States. Do not introduce Cubit-style architecture or
    direct public ViewModel action methods.

5.  Expose one public ViewModel entry point: `doAction(event)`. Keep
    event handlers private.

6.  Use `Resources<T>` for operation/loading states.

7.  Inject dependencies with Hilt.

8.  Put initial loading/initialization in the ViewModel `init` block,
    not in a screen `LaunchedEffect`.

9.  Use `StateFlow` for ViewModel state and collect it in Compose with
    `collectAsStateWithLifecycle()`.

10. Reuse existing repositories and use cases when they already provide
    the required operation. Do not create duplicate data access paths.

11. Keep Firestore document fields and security rules synchronized with
    model serialization.

12. Preserve existing navigation and feature boundaries. Add routes only
    when a genuinely new destination is required.

13. Provide complete, copyable files with their exact paths when asked
    to implement a feature.

14. Work incrementally: implement one step, let the developer build/test
    it, and wait for confirmation before proceeding unless the developer
    explicitly requests the complete implementation.

15. Do not invent existing class names, method signatures, fields, or
    package paths. Inspect the supplied interface or ask for the exact
    file when necessary.

## 3. Feature folder structure

Use the existing feature-first structure. A typical feature looks like:

``` text
features/
└── example/
    ├── data/
    │   ├── datasource/
    │   ├── models/
    │   └── repository/
    ├── domain/
    │   ├── entities/
    │   ├── repository/
    │   └── usecase/
    └── presentation/
        ├── events/
        ├── states/
        ├── viewmodel/
        └── screens/
```

Use the actual established package naming for each feature. Some
existing packages use singular `usecase`, `viewmodel`, or `screen`
names. Do not normalize names without checking the project.

### Layer responsibilities

  -----------------------------------------------------------------------
  Layer                               Responsibility
  ----------------------------------- -----------------------------------
  Data source                         Firebase/Firestore/network access
                                      and conversion to data models

  Model                               Data representation, serialization,
                                      Firestore map conversion,
                                      model-to-entity mapping

  Repository interface                Domain contract

  Repository implementation           Calls data sources and maps
                                      models/resources to
                                      entities/resources

  Entity                              Domain representation, independent
                                      of Firebase

  Use case                            One focused business operation;
                                      validates inputs when appropriate
                                      and delegates to repository

  Event                               Describes an action requested by
                                      the UI

  State                               Holds screen data, loading/results,
                                      and form state where appropriate

  ViewModel                           Handles events, calls use cases,
                                      updates StateFlow

  Compose screen                      Renders state and sends events;
                                      should not access Firebase or
                                      repositories
  -----------------------------------------------------------------------

## 4. Standard result wrapper: Resources

Use the project's existing `Resources` sealed class:

``` kotlin
package com.example.taskmanger.features.utilities

import kotlinx.serialization.Serializable

@Serializable
sealed class Resources<out T> {
    data object Idle : Resources<Nothing>()
    data object Loading : Resources<Nothing>()
    data class Success<out T>(val data: T? = null) : Resources<T>()
    data class Error(
        val exception: Throwable,
        val message: String? = exception.message
    ) : Resources<Nothing>()
}
```

Rules:

-   Keep the existing `Resources` definition; do not create a second
    result wrapper.
-   Repositories and use cases return `Resources<T>` according to the
    established project convention.
-   Data sources may return `Resources<T>` in the current codebase.
-   For stream operations, expose `Flow<Resources<T>>`.
-   Preserve cancellation:

``` kotlin
catch (e: CancellationException) {
    throw e
}
```

-   Do not convert coroutine cancellation into an ordinary error.
-   Handle `Idle`, `Loading`, `Success`, and `Error` exhaustively when
    switching over a `Resources` value.

## 5. Entity and model conventions

### Domain entity

-   Use a Kotlin `data class`.
-   Keep Firebase-specific types out of entities.
-   Use domain enums for domain statuses/roles where appropriate.
-   Provide sensible defaults only when consistent with existing domain
    behavior.
-   Add `copy()`-friendly immutable `val` properties.

Example:

``` kotlin
data class ExampleEntity(
    val id: String = "",
    val title: String = ""
)
```

### Data model

-   Keep the model in `data/models`.
-   Convert between model and entity with clearly named functions such
    as `toEntity()`.
-   Provide Firestore serialization/deserialization functions such as
    `toMap()` and `fromMap()` where the feature uses Firestore.
-   Store Firestore timestamps in the representation expected by the
    existing feature; current task models convert Firestore `Timestamp`
    values to epoch milliseconds in entities.
-   When writing server-generated timestamps, use
    `FieldValue.serverTimestamp()` where the security rules expect
    `request.time`.
-   Ensure optional fields and null values are allowed by the Firestore
    rules.
-   Never change a Firestore field name in only one layer.

## 6. Repository and use case conventions

### Repository interface

-   Place the interface in `domain/repository`.
-   Use domain entities, not data models, in the public contract.
-   Use `suspend` for one-shot operations.
-   Use `Flow<Resources<...>>` for real-time observations.

Example:

``` kotlin
interface ExampleRepository {
    suspend fun createExample(
        example: ExampleEntity
    ): Resources<ExampleEntity>

    fun observeExamples(
        ownerId: String
    ): Flow<Resources<List<ExampleEntity>>>
}
```

### Repository implementation

-   Place implementation in `data/repository`.
-   Inject the relevant data source.
-   Map entity → model before writes.
-   Map model → entity after reads.
-   Map `Resources` without losing the original error or message.
-   Do not put UI logic in repositories.

### Use cases

-   Place in `domain/usecase`.
-   Prefer one use case per business operation.
-   Inject the repository interface, not its implementation.
-   Keep use cases small and testable.
-   Validate required identifiers and inputs before calling the
    repository when appropriate.
-   Reuse an existing use case if it already performs the needed
    operation.

## 7. ViewModel pattern

### Required structure

-   Annotate with `@HiltViewModel`.
-   Use constructor injection with `@Inject`.
-   Extend `ViewModel`.
-   Keep a private `MutableStateFlow` and expose a read-only
    `StateFlow`.
-   Expose `fun doAction(event: FeatureEvent)` as the public UI action
    entry point.
-   Keep individual event handlers private.
-   Initialize initial data in `init`.
-   Launch coroutine work in `viewModelScope`.
-   Cancel long-running observation jobs when replacing listeners or
    when the ViewModel is cleared.

Example skeleton:

``` kotlin
@HiltViewModel
class ExampleViewModel @Inject constructor(
    private val observeExamplesUseCase: ObserveExamplesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ExampleState())
    val state: StateFlow<ExampleState> = _state.asStateFlow()

    init {
        doAction(ExampleEvent.Initialize)
    }

    fun doAction(event: ExampleEvent) {
        when (event) {
            ExampleEvent.Initialize -> initialize()
            ExampleEvent.ClearMessages -> clearMessages()
        }
    }

    private fun initialize() {
        // Load initial data through use cases.
    }

    private fun clearMessages() {
        _state.update {
            it.copy(
                successMessage = null,
                errorMessage = null
            )
        }
    }
}
```

### Authentication and current user

-   Use `AuthRepository.observeAuthState()` to obtain the authenticated
    profile when a ViewModel needs to initialize itself.
-   Its established signature is:

``` kotlin
fun observeAuthState(): Flow<Resources<UserEntity?>>
```

-   Wait for a non-`Idle`, non-`Loading` result before deciding whether
    a user is authenticated.
-   Handle `Resources.Success` with a null user and `Resources.Error`.
-   Do not assume Firebase Auth alone contains the app's role or
    department assignment; the app profile is stored in Firestore.
-   Avoid requiring the screen to call an initialization event with a
    user if the ViewModel can load the authenticated user itself.
-   If a screen receives a `UserEntity` from its parent for
    display/navigation decisions, do not duplicate initialization
    unnecessarily.

### Real-time observations

-   Use the relevant observe use case and collect its Flow in a
    ViewModel coroutine.
-   Keep a `Job` for each long-lived listener when it may need to be
    cancelled/replaced.
-   Handle Flow exceptions without swallowing `CancellationException`.
-   Do not start Firestore listeners directly from Compose.

## 8. Events and states

### Events

-   Use a sealed class or sealed interface, following the convention
    already used by the feature.
-   Include an initialization event only when it is needed by the
    established ViewModel lifecycle.
-   Use data classes for events carrying values.
-   Include explicit events for user interactions rather than exposing
    multiple public ViewModel methods.

Example:

``` kotlin
sealed interface ExampleEvent {
    data object Initialize : ExampleEvent
    data class Search(val query: String) : ExampleEvent
    data object ClearMessages : ExampleEvent
}
```

### States

-   Use an immutable `data class`.
-   Store async results using `Resources<T>`.
-   Store screen form values in the state when they need to be shared,
    validated, retained, or controlled by the ViewModel.
-   Use separate loading identifiers for per-item operations when only
    one row/card should show a spinner. Avoid a single global loading
    flag for independent list items.
-   Include success/error messages only when the UI needs to display
    them.
-   Clear stale messages when starting a new operation or after a UI
    acknowledgement.

## 9. Compose UI conventions

-   Use Jetpack Compose Material 3.
-   Obtain ViewModels with `hiltViewModel()`.
-   Collect state with:

``` kotlin
val state by viewModel.state.collectAsStateWithLifecycle()
```

-   Send UI actions through `viewModel.doAction(FeatureEvent...)`.
-   Render all `Resources` states: `Idle`, `Loading`, `Success`, and
    `Error`.
-   Keep Firebase, repository, and use case calls out of Composables.
-   Do not use `LaunchedEffect` for the initial data load when the
    ViewModel owns initialization.
-   Use `remember` for purely local transient UI state (for example,
    whether a dropdown is expanded). Prefer ViewModel state for
    meaningful form data and business state.
-   Use stable keys in `LazyColumn` when displaying entities with IDs.
-   Keep reusable UI components private in the screen file unless they
    are shared by multiple screens.
-   Ensure buttons are disabled during the relevant operation and show
    loading feedback.
-   For per-item operations, show loading only on the affected item.

## 10. Dependency injection

-   Use Hilt constructor injection.
-   Register Firebase/data-source/repository bindings in the existing DI
    modules.
-   Use `@Binds` for interface-to-implementation bindings when
    consistent with the existing module style.
-   Use `@Provides` for concrete dependencies that need construction.
-   Check existing modules before adding a new one; avoid duplicate
    bindings.
-   A new ViewModel should use `@HiltViewModel` and be retrieved through
    `hiltViewModel()`.

## 11. Navigation

-   Navigation uses the project's existing sealed route definitions and
    `NavHost`.
-   Main role-based navigation is handled by `AppMainScreen`.
-   Existing roles are `DIRECTOR`, `MANAGER`, and `EMPLOYEE`.
-   Existing Manager destinations include dashboard, tasks, team,
    notifications, and profile.
-   Existing Director destinations include dashboard, departments,
    managers, and organization tasks.
-   Employee navigation includes the employee home/tasks experience.
-   Reuse existing destinations when adding functionality to an existing
    feature.
-   Only add a route or bottom-navigation item when the feature truly
    needs a new destination.
-   Keep role checks consistent with `UserRole`.

## 12. Authentication, roles, and organization rules

### User roles

``` kotlin
enum class UserRole {
    DIRECTOR,
    MANAGER,
    EMPLOYEE
}
```

### User profile entity

The established profile shape is:

``` kotlin
data class UserEntity(
    val uid: String,
    val name: String,
    val email: String,
    val role: UserRole = UserRole.EMPLOYEE,
    val departmentId: String? = null
) {
    val isDirector: Boolean
        get() = role == UserRole.DIRECTOR
}
```

### Business rules

-   Every newly registered account is created as `EMPLOYEE`.
-   A new employee starts with `departmentId = null`.
-   Director is assigned manually in the current development setup by
    changing the Firestore user profile role to `DIRECTOR`.
-   Director creates departments and assigns Managers.
-   A Manager manages one assigned department.
-   A Manager assigns Employees to that department.
-   A Manager creates tasks for Employees in that department.
-   Employees view their own assigned tasks and update their task
    status.
-   Do not let client-side UI checks replace Firestore security rules.

## 13. Current feature map

### Authentication

-   Firebase Authentication handles email/password sign-up and login.
-   Firestore `users/{uid}` stores the application profile.
-   `AuthRepository` is in `features/auth/domain/repository`.
-   `AuthRepositoryImpl` is in `features/auth/data/repository`.
-   `UserRemoteDataSource` is in `features/auth/data/datasource`.
-   `AuthRepository.observeAuthState()` emits
    `Flow<Resources<UserEntity?>>`.
-   Registration forces role `EMPLOYEE` and `departmentId = null`.

### Departments and Manager assignment

-   Director creates departments.
-   Director assigns a Manager to a department.
-   Manager profile is updated with the assigned `departmentId`.
-   A Manager should only manage their assigned department.

### Employee management

-   Employee management presentation is under
    `features/team/presentation`.
-   Existing presentation files:

``` text
features/team/presentation/
├── events/EmployeeManagementEvent.kt
├── states/EmployeeManagementState.kt
├── viewmodel/EmployeeManagementViewModel.kt
└── screens/EmployeeManagementScreen.kt
```

-   Existing employee use cases are in `features/team/domain/usecase` or
    the previously established auth domain use-case location as
    indicated by the actual source files. Verify the package declaration
    before importing.
-   `GetDepartmentEmployeesUseCase` injects `AuthRepository` and calls
    `getDepartmentEmployees(departmentId)`.
-   Reuse it to retrieve the Manager's assigned employees; do not create
    a second employee query implementation.

### Tasks

The task feature uses:

``` text
features/tasks/
├── data/
│   ├── datasource/
│   ├── models/
│   └── repository/
├── domain/
│   ├── entities/
│   ├── repository/
│   └── usecase/
└── presentation/
    ├── events/
    ├── states/
    ├── viewmodel/
    └── screens/
```

Established task entity:

``` kotlin
data class TaskEntity(
    val taskId: String = "",
    val title: String = "",
    val description: String = "",
    val assignedTo: String = "",
    val assignedBy: String = "",
    val departmentId: String = "",
    val status: TaskStatus = TaskStatus.PENDING,
    val createdAt: Long = 0L,
    val dueDate: Long? = null
)
```

Established task status:

``` kotlin
enum class TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED
}
```

Established task repository contract:

``` kotlin
interface TaskRepository {
    suspend fun createTask(task: TaskEntity): Resources<TaskEntity>

    fun observeMyTasks(
        userId: String
    ): Flow<Resources<List<TaskEntity>>>

    fun observeDepartmentTasks(
        departmentId: String
    ): Flow<Resources<List<TaskEntity>>>

    suspend fun updateTaskStatus(
        taskId: String,
        status: TaskStatus
    ): Resources<Unit>
}
```

Task behavior:

-   `assignedTo` is the employee UID.
-   `assignedBy` is the Manager UID.
-   `departmentId` is the Manager's department ID.
-   New tasks start as `PENDING`.
-   Employees observe tasks where `assignedTo == their UID`.
-   Managers observe tasks where `departmentId == their department ID`.
-   Managers create tasks for employees in their own department.
-   Statuses are `PENDING`, `IN_PROGRESS`, and `COMPLETED`.
-   Firestore snapshot listeners provide real-time task updates.
-   The current task screen is `TasksScreen(user: UserEntity)` and is
    used for Manager and Employee task views.
-   The TaskViewModel is intended to obtain the authenticated user
    through `AuthRepository.observeAuthState()` and initialize its
    listeners itself.

## 14. Firestore conventions and security

Known collections:

``` text
users/{uid}
departments/{departmentId}
tasks/{taskId}
```

General rules:

-   Firestore security rules are authoritative; UI role checks are only
    for user experience.
-   Firestore rules are not filters. A query must include constraints
    that guarantee every possible returned document is permitted.
-   Keep rules synchronized with every serialized field and every write.
-   Use server timestamps for fields whose rules compare against
    `request.time`.
-   Do not weaken rules merely to make a failing UI operation work.
    Identify the exact denied operation and correct the intended
    authorization condition.
-   Do not assume the Firebase Console is constrained by client security
    rules; manual console edits are administrative actions.
-   Test each role separately: Director, Manager, and Employee.

Task-specific considerations:

-   Manager task queries should filter by `departmentId`, not by
    `assignedTo == managerUid`.
-   Employee task queries should filter by `assignedTo == employeeUid`.
-   A task creation rule should verify the assignee is an Employee in
    the same department as the Manager.
-   If `TaskModel.toMap()` includes `dueDate`, including when null, the
    rules' allowed-key list and validation must account for that field.
-   A server timestamp written with `FieldValue.serverTimestamp()` is
    appropriate when the rule expects `createdAt == request.time`.

**Do not treat this summary as the full current Firestore rules file.**
If a change depends on exact rule expressions or allowed field lists,
request/read the current rules before editing them.

## 15. Standard workflow for adding a new feature

Follow this order and do not skip layers:

1.  **Understand the requirement**
    -   Identify roles allowed to use the feature.
    -   Identify the business rules and data ownership.
    -   Identify whether the operation is one-shot or real-time.
    -   Identify existing features/use cases that can be reused.
2.  **Inspect existing contracts**
    -   Check related entity/model.
    -   Check data source interface and implementation.
    -   Check repository interface and implementation.
    -   Check existing use cases.
    -   Check Firestore rules if the feature reads/writes Firestore.
    -   Do not ask for every project file; request only the files needed
        to confirm missing signatures or behavior.
3.  **Define the domain**
    -   Add/update entity fields and enums.
    -   Add repository methods only for operations not already
        supported.
    -   Add focused use cases.
4.  **Implement data**
    -   Add data model serialization and mapping.
    -   Add data source contract and Firebase implementation.
    -   Add repository implementation and mappings.
    -   Keep Firestore fields consistent.
5.  **Implement presentation**
    -   Add events.
    -   Add state.
    -   Add ViewModel with Hilt and `doAction(event)`.
    -   Put initial loading in `init`.
    -   Use use cases only; no Firebase calls from ViewModel or UI.
    -   Handle errors and cancellation.
6.  **Implement Compose UI**
    -   Collect StateFlow lifecycle-aware.
    -   Render all Resources states.
    -   Send events through `doAction`.
    -   Keep transient UI-only state local.
    -   Reuse existing navigation when appropriate.
7.  **Wire dependency injection and navigation**
    -   Add only missing DI bindings.
    -   Confirm Hilt can construct the ViewModel.
    -   Add route wiring only if necessary.
8.  **Update Firestore rules**
    -   Match fields, ownership, roles, department boundaries, and query
        constraints.
    -   Preserve existing permissions.
    -   Never replace the entire rules file without reviewing the
        current complete file.
9.  **Build and test incrementally**
    -   Build after each logical step.
    -   Test success, empty, loading, and error states.
    -   Test permissions using each relevant role.
    -   Test real-time updates if applicable.
    -   Fix the actual compiler/runtime/rules error before moving on.
10. **Update this guide**
    -   Record new feature locations, contracts, business rules, and
        important implementation decisions.
    -   Correct outdated information rather than appending contradictory
        instructions.

## 16. How an AI assistant should work with this project

At the beginning of a new feature request:

1.  Read this guide first.
2.  Use the guide to understand the architecture and conventions.
3.  Use any files already present in the current conversation.
4.  Ask for only the smallest number of additional files needed to
    confirm undocumented signatures or behavior.
5.  Do not ask the developer to resend files whose relevant contracts
    are already included in this guide or current context.
6.  Do not assume this guide contains exact code for every
    implementation. If a requested change depends on exact current
    source or Firestore rules, ask for that specific file.
7.  Give the developer the exact file path and a complete replacement
    file or a clearly scoped change.
8.  Work one step at a time and wait for the developer's build/test
    confirmation.

## 17. Known limitations / items to verify

This guide is based on the project structure and code shared during
development. The following should be checked in the actual source before
making dependent changes:

-   Exact current DI module names and bindings.
-   Exact current `TaskEvent`, `TaskState`, and `TaskViewModel` versions
    after the latest UI integration.
-   Exact current Firestore security rules, including allowed task
    fields.
-   Exact route names and current navigation implementation if routes
    are changed.
-   Whether the optional task `dueDate` field is enabled end-to-end.
-   Exact package declaration of any use case before importing it.

------------------------------------------------------------------------

**End of guide.** Keep this file in the project root as
`PROJECT_FEATURES_GUIDE.md` and update it whenever a new feature or
architectural convention is completed.
