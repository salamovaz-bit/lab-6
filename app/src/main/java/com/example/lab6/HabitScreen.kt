package com.example.lab6

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GreenColorScheme = lightColorScheme(
    primary = Color(0xFFFFEB3B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF009688),
    secondary = Color(0xFF00796B),
    secondaryContainer = Color(0xFFB2DFDB),
    onSecondaryContainer = Color(0xFFF43636),
    background = Color(0xFFF6FAF6),
    surface = Color(0xFFF6FAF6),
    surfaceVariant = Color(0xFFE8F0E8)
)

@Composable
fun HabitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GreenColorScheme,
        content = content
    )
}

@Composable
fun HabitScreen(
    state: MainState,
    onAction: (HabitAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Мои привычки",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            if (state.list.isNotEmpty()) {
                IconButton(onClick = { onAction(HabitAction.ResetAll) }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Сбросить день"
                    )
                }
            }
        }

        ProgressBox(
            done = state.doneCount,
            total = state.totalCount,
            isAllDone = state.isAllDone
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.text,
                    onValueChange = { onAction(HabitAction.TextChanged(it)) },
                    placeholder = { Text("Добавить привычку") },
                    isError = state.error != null,
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onAction(HabitAction.Add) },
                    modifier = Modifier.height(54.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить")
                }
            }
            if (state.error != null) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }
        }

        // Фильтры
        FilterRow(
            selected = state.filter,
            onSelect = { onAction(HabitAction.ChangeFilter(it)) }
        )

        val visibleHabits = state.filteredList

        if (visibleHabits.isEmpty()) {
            val emptyText = if (state.list.isEmpty()) {
                "Привычек пока нет. Добавьте первую!"
            } else {
                "В этой категории ничего нет"
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visibleHabits, key = { it.id }) { habit ->
                    HabitCard(
                        habit = habit,
                        onToggle = { onAction(HabitAction.Toggle(habit.id)) },
                        onDelete = { onAction(HabitAction.Delete(habit.id)) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterRow(
    selected: HabitFilter,
    onSelect: (HabitFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HabitFilter.entries.forEach { filter ->
            FilterChip(
                selected = selected == filter,
                onClick = { onSelect(filter) },
                label = { Text(filter.label, fontSize = 14.sp) }
            )
        }
    }
}

@Composable
fun ProgressBox(done: Int, total: Int, isAllDone: Boolean) {
    val progress = if (total == 0) 0f else done.toFloat() / total

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isAllDone) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        val textColor = if (isAllDone) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isAllDone) "Отлично! Всё на сегодня выполнено" else "Выполнено $done из $total",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            if (isAllDone) {
                Text(
                    text = "Выполнено $done из $total",
                    fontSize = 13.sp,
                    color = textColor.copy(alpha = 0.85f)
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = if (isAllDone) Color.White else MaterialTheme.colorScheme.primary,
                trackColor = textColor.copy(alpha = 0.25f)
            )
        }
    }
}

@Composable
fun HabitCard(
    habit: Habit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (habit.done) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = habit.done,
                onCheckedChange = { onToggle() }
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = habit.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (habit.done) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "Серия: ${habit.streak} дн.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HabitScreenPreview() {
    HabitTheme {
        HabitScreen(
            state = MainState(
                list = listOf(
                    Habit(1, "Выпить воды", true, streak = 5),
                    Habit(2, "Пробежка", false, streak = 2)
                )
            ),
            onAction = {}
        )
    }
}