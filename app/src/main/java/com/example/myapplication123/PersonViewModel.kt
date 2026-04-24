package com.example.myapplication123

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

enum class SortType {
    NAME_ASC,
    AGE_ASC,
    AGE_DESC
}

data class PeopleStats(
    val count: Int,
    val averageAge: Int
)

class PersonViewModel : ViewModel() {
    private val _people = MutableStateFlow(
        listOf(
            Person(
                id = 1,
                name = "Иван Иванов",
                age = 28,
                profession = "Разработчик",
                bio = "Опыт работы 5 лет",
                photoRes = R.drawable.avatar1,
                isFavorite = true
            ),
            Person(
                id = 2,
                name = "Александр Лабода",
                age = 32,
                profession = "Дизайнер",
                bio = "Специалист по UI/UX",
                photoRes = R.drawable.avatar2
            )
        )
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    private val _sortType = MutableStateFlow(SortType.NAME_ASC)
    val sortType: StateFlow<SortType> = _sortType.asStateFlow()

    val people: StateFlow<List<Person>> = combine(
        _people,
        _searchQuery,
        _sortType
    ) { people, query, sortType ->
        val filteredPeople = if (query.isBlank()) {
            people
        } else {
            people.filter { person ->
                person.name.contains(query.trim(), ignoreCase = true)
            }
        }

        when (sortType) {
            SortType.NAME_ASC -> filteredPeople.sortedBy { it.name.lowercase() }
            SortType.AGE_ASC -> filteredPeople.sortedBy { it.age }
            SortType.AGE_DESC -> filteredPeople.sortedByDescending { it.age }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = _people.value
    )

    val peopleStats: StateFlow<PeopleStats> = people
        .combine(_searchQuery) { currentPeople, _ ->
            val count = currentPeople.size
            val averageAge = if (count == 0) 0 else {
                currentPeople.map { it.age }.average().roundToInt()
            }
            PeopleStats(count = count, averageAge = averageAge)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PeopleStats(
                count = _people.value.size,
                averageAge = if (_people.value.isEmpty()) 0 else _people.value.map { it.age }.average().roundToInt()
            )
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun sortByName() {
        _sortType.value = SortType.NAME_ASC
    }

    fun sortByAgeAscending() {
        _sortType.value = SortType.AGE_ASC
    }

    fun sortByAgeDescending() {
        _sortType.value = SortType.AGE_DESC
    }

    fun addPerson() {
        val newId = (_people.value.maxOfOrNull { it.id } ?: 0) + 1
        val person = Person(
            id = newId,
            name = "Новый человек $newId",
            age = 25,
            profession = "Профессия",
            bio = "Описание",
            photoRes = R.drawable.avatar_default,
            isFavorite = false
        )
        _people.update { it + person }
    }

    fun toggleFavorite(personId: Int) {
        _people.update { people ->
            people.map { person ->
                if (person.id == personId) {
                    person.copy(isFavorite = !person.isFavorite)
                } else {
                    person
                }
            }
        }
    }

    fun removePerson(personId: Int) {
        _people.update { people ->
            people.filterNot { it.id == personId }
        }
    }
}
