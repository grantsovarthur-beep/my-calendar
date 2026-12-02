package com.chronos.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class CalendarEventItem(
    val id: String,
    val title: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val category: String,
    val location: String,
    val completed: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF0284C7),
                    background = Color(0xFF0F172A),
                    surface = Color(0xFF1E293B)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChronosCalendarScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronosCalendarScreen() {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showAddDialog by remember { mutableStateOf(false) }

    val events = remember {
        mutableStateListOf(
            CalendarEventItem("ev-1", "Планирование спринта и ревью архитектуры", "2026-12-02", "10:00", "11:30", "work", "Переговорная А · Google Meet", false),
            CalendarEventItem("ev-2", "Тренировка в бассейне и кардио", "2026-12-02", "13:30", "14:45", "health", "Спорткомплекс «Олимп»", true),
            CalendarEventItem("ev-3", "Созвон с дизайнером по мобильной сетке", "2026-12-02", "16:00", "17:00", "work", "Figma · Голосовой канал", false),
            CalendarEventItem("ev-4", "Оплата счетов и сверка бюджета за месяц", "2026-12-03", "11:00", "12:00", "finance", "Банковское приложение", false),
            CalendarEventItem("ev-5", "Лекция по Kotlin Coroutines & Jetpack Compose", "2026-12-03", "18:30", "20:00", "study", "Онлайн-платформа", false),
            CalendarEventItem("ev-6", "Ужин с семьёй", "2026-12-04", "19:00", "21:00", "personal", "Траттория на Патриарших", false),
            CalendarEventItem("ev-7", "Подготовка квартального отчёта", "2026-12-01", "14:00", "16:30", "work", "Офис", true),
            CalendarEventItem("ev-8", "Стоматолог — плановый осмотр", "2026-12-06", "12:00", "13:00", "health", "Клиника «МедЛаб», каб. 204", false)
        )
    }

    val dayEvents = events.filter { it.date == selectedDate.toString() }
        .sortedBy { it.startTime }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val monthName = currentMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale("ru"))
                        .replaceFirstChar { it.uppercase() }
                    Text("$monthName ${currentMonth.year}", fontWeight = FontWeight.Bold)
                },
                actions = {
                    TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) { Text("Назад") }
                    TextButton(onClick = {
                        currentMonth = YearMonth.now()
                        selectedDate = LocalDate.now()
                    }) { Text("Сегодня") }
                    TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) { Text("Вперёд") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить событие", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Дни недели строго по центру каждого из 7 столбцов
            val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekDays.forEachIndexed { index, day ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            color = if (index >= 5) Color(0xFFF43F5E) else Color(0xFF94A3B8)
                        )
                    }
                }
            }

            val firstDayOfMonth = currentMonth.atDay(1)
            val emptyLeadingDays = (firstDayOfMonth.dayOfWeek.value - 1)
            val totalDays = currentMonth.lengthOfMonth()

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.height(276.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(emptyLeadingDays) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    )
                }
                items(totalDays) { index ->
                    val date = currentMonth.atDay(index + 1)
                    val isSelected = date == selectedDate
                    val hasEvents = events.any { it.date == date.toString() }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { selectedDate = date },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            textAlign = TextAlign.Center,
                            fontSize = 15.sp,
                            color = if (isSelected) Color.White else Color(0xFFF8FAFC),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (hasEvents) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 4.dp)
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else Color(0xFF38BDF8))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Расписание на $selectedDate (${dayEvents.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(dayEvents, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.startTime} – ${item.endTime} · ${item.category}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF38BDF8)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                if (item.location.isNotBlank()) {
                                    Text(
                                        text = item.location,
                                        fontSize = 12.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }
                            IconButton(onClick = { events.remove(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFF94A3B8))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newTime by remember { mutableStateOf("10:00") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Новое событие") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Название") }
                    )
                    OutlinedTextField(
                        value = newTime,
                        onValueChange = { newTime = it },
                        label = { Text("Время начала (ЧЧ:ММ)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newTitle.isNotBlank()) {
                        events.add(
                            CalendarEventItem(
                                id = System.currentTimeMillis().toString(),
                                title = newTitle,
                                date = selectedDate.toString(),
                                startTime = newTime,
                                endTime = "11:00",
                                category = "Работа",
                                location = ""
                            )
                        )
                        showAddDialog = false
                    }
                }) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
