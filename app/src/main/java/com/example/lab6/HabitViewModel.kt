package com.example.lab6

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HabitViewModel : ViewModel() {

    private val _state = MutableStateFlow(
        MainState(
            list = listOf(
                Habit(1, "Выпить стакан воды", done = true, streak = 5),
                Habit(2, "Сделать зарядку", done = false, streak = 2),
                Habit(3, "Почитать 20 минут", done = false, streak = 3)
            )
        )
    )
    val state: StateFlow<MainState> = _state.asStateFlow()

    private var counter = 4

    fun onAction(action: HabitAction) {
        when (action) {
            is HabitAction.TextChanged -> {
                _state.update { it.copy(text = action.value, error = null) }
            }

            HabitAction.Add -> {
                val trimmed = _state.value.text.trim()
                if (trimmed.isEmpty()) {
                    _state.update { it.copy(error = "Введите название") }
                } else {
                    val newItem = Habit(id = counter++, name = trimmed, streak = 0)
                    _state.update {
                        it.copy(
                            list = it.list + newItem,
                            text = "",
                            error = null
                        )
                    }
                }
            }

            is HabitAction.Toggle -> {
                _state.update { current ->
                    val updated = current.list.map { item ->
                        if (item.id == action.id) {
                            val nowDone = !item.done
                            val newStreak = if (nowDone) item.streak + 1 else maxOf(0, item.streak - 1)
                            item.copy(done = nowDone, streak = newStreak)
                        } else {
                            item
                        }
                    }
                    current.copy(list = updated)
                }
            }

            is HabitAction.Delete -> {
                _state.update { current ->
                    current.copy(list = current.list.filter { it.id != action.id })
                }
            }

            is HabitAction.ChangeFilter -> {
                _state.update { it.copy(filter = action.filter) }
            }

            HabitAction.ResetAll -> {
                _state.update { current ->
                    current.copy(list = current.list.map { it.copy(done = false) })
                }
            }
        }
    }
}