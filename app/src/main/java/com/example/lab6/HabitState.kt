package com.example.lab6

enum class HabitFilter(val label: String) {
    ALL("Все"),
    ACTIVE("Осталось"),
    DONE("Выполнено")
}

data class Habit(
    val id: Int,
    val name: String,
    val done: Boolean = false,
    val streak: Int = 0
)

data class MainState(
    val list: List<Habit> = emptyList(),
    val text: String = "",
    val error: String? = null,
    val filter: HabitFilter = HabitFilter.ALL
) {
    val doneCount: Int
        get() = list.count { it.done }

    val totalCount: Int
        get() = list.size

    val isAllDone: Boolean
        get() = totalCount > 0 && doneCount == totalCount

    val filteredList: List<Habit>
        get() = when (filter) {
            HabitFilter.ALL -> list
            HabitFilter.ACTIVE -> list.filter { !it.done }
            HabitFilter.DONE -> list.filter { it.done }
        }
}

sealed interface HabitAction {
    data class TextChanged(val value: String) : HabitAction
    data object Add : HabitAction
    data class Toggle(val id: Int) : HabitAction
    data class Delete(val id: Int) : HabitAction
    data class ChangeFilter(val filter: HabitFilter) : HabitAction
    data object ResetAll : HabitAction
}