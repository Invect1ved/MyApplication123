package com.example.myapplication123

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import com.example.myapplication123.ui.theme.MyApplication123Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val viewModel: PersonViewModel by viewModels()
    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkThemeEnabled by themeViewModel.isDarkThemeEnabled.collectAsState()
            MyApplication123Theme(darkThemeOverride = isDarkThemeEnabled) {
                PersonListScreen(
                    viewModel = viewModel,
                    isDarkThemeEnabled = isDarkThemeEnabled,
                    onThemeChange = themeViewModel::setDarkThemeEnabled,
                    onPersonClick = { person ->
                        val intent = Intent(this, DetailActivity::class.java).apply {
                            putExtra("PERSON", person)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun PersonListScreen(
    viewModel: PersonViewModel,
    isDarkThemeEnabled: Boolean?,
    onThemeChange: (Boolean) -> Unit,
    onPersonClick: (Person) -> Unit
) {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val people by viewModel.people.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortType by viewModel.sortType.collectAsState()
    val itemVisibility = remember { mutableStateMapOf<Int, Boolean>() }
    val scope = rememberCoroutineScope()
    var personPendingDelete by remember { mutableStateOf<Person?>(null) }
    val visiblePeople by remember(people, itemVisibility) {
        derivedStateOf {
            people.filter { person ->
                itemVisibility[person.id] != false
            }
        }
    }
    val visibleCount = visiblePeople.size
    val visibleAverageAge = if (visibleCount == 0) 0 else {
        visiblePeople.map { it.age }.average().roundToInt()
    }
    val systemDarkTheme = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val effectiveDarkTheme = isDarkThemeEnabled ?: systemDarkTheme

    LaunchedEffect(people) {
        val currentIds = people.map { it.id }.toSet()
        itemVisibility.keys.filter { it !in currentIds }.forEach { removedId ->
            itemVisibility.remove(removedId)
        }

        people.forEach { person ->
            if (itemVisibility[person.id] == null) {
                itemVisibility[person.id] = false
                delay(60)
                itemVisibility[person.id] = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Пользователей: $visibleCount",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Средний возраст: $visibleAverageAge",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (effectiveDarkTheme) "Тема: темная" else "Тема: светлая",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = effectiveDarkTheme,
                        onCheckedChange = onThemeChange
                    )
                }
            }
        }

        TextField(
            value = searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            label = { Text("Поиск по имени") },
            singleLine = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Button(
                onClick = viewModel::sortByName,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp, bottom = 8.dp)
            ) {
                val suffix = if (sortType == SortType.NAME_ASC) " ✓" else ""
                Text("Имя A-Я$suffix")
            }

            Button(
                onClick = viewModel::sortByAgeAscending,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
            ) {
                val suffix = if (sortType == SortType.AGE_ASC) " ✓" else ""
                Text("Возраст ↑$suffix")
            }

            Button(
                onClick = viewModel::sortByAgeDescending,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp, bottom = 8.dp)
            ) {
                val suffix = if (sortType == SortType.AGE_DESC) " ✓" else ""
                Text("Возраст ↓$suffix")
            }
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(
                items = people,
                key = { it.id }
            ) { person ->
                AnimatedVisibility(
                    visible = itemVisibility[person.id] ?: false,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        PersonItem(
                            person = person,
                            onClick = { onPersonClick(person) },
                            onFavoriteClick = { viewModel.toggleFavorite(person.id) },
                            onDeleteClick = {
                                personPendingDelete = person
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.addPerson() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Добавить человека")
        }

        personPendingDelete?.let { person ->
            AlertDialog(
                onDismissRequest = { personPendingDelete = null },
                title = { Text("Подтверждение удаления") },
                text = { Text("Удалить пользователя ${person.name}?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            personPendingDelete = null
                            itemVisibility[person.id] = false
                            scope.launch {
                                delay(220)
                                viewModel.removePerson(person.id)
                            }
                        }
                    ) {
                        Text("Удалить")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { personPendingDelete = null }) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}

@Composable
fun PersonItem(
    person: Person,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = person.photoRes),
                contentDescription = "Фото ${person.name}",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = if (person.isFavorite) Color(0xFFFFC107) else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    )
                    .padding(2.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    )
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = person.name, style = MaterialTheme.typography.titleLarge)
                Text(text = person.profession, style = MaterialTheme.typography.bodyMedium)
                Text(text = "Возраст: ${person.age}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (person.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Избранное",
                    tint = if (person.isFavorite) Color(0xFFFFC107) else Color.Gray
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Удалить",
                    tint = Color(0xFFD32F2F)
                )
            }
        }
    }
}