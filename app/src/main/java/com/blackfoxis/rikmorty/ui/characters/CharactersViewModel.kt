package com.blackfoxis.rikmorty.ui.characters

import android.nfc.tech.MifareUltralight.PAGE_SIZE
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blackfoxis.rikmorty.CharacterEntity
import com.blackfoxis.rikmorty.data.model.Character
import com.blackfoxis.rikmorty.data.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val repository: CharacterRepository
) : ViewModel() {

    // --- Фильтры ---
    var nameFilter by mutableStateOf("")
    var statusFilter by mutableStateOf<String?>(null)
    var speciesFilter by mutableStateOf<String?>(null)
    var genderFilter by mutableStateOf<String?>(null)

    // --- Состояние ---
    private val _characters = MutableStateFlow<List<CharacterEntity>>(emptyList())
    val characters: StateFlow<List<CharacterEntity>> = _characters

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private var currentPage = 1
    private var isLastPage = false

    // --- Основной метод загрузки с фильтрами и пагинацией ---
    fun loadCharactersWithFilters(refresh: Boolean = false) {
        viewModelScope.launch {
            if (_isLoading.value || isLastPage) return@launch
            _isLoading.value = true
            _errorMessage.value = null

            if (refresh) {
                currentPage = 1
                isLastPage = false
                _characters.value = emptyList()
            }

            try {
                val newCharacters = repository.fetchAndCacheCharacters(
                    page = currentPage,
                    name = nameFilter.takeIf { it.isNotBlank() },
                    status = statusFilter,
                    species = speciesFilter,
                    gender = genderFilter
                )

                if (newCharacters.isEmpty()) {
                    isLastPage = true
                } else {
                    _characters.value = _characters.value + newCharacters
                    currentPage++
                    if (newCharacters.size < PAGE_SIZE) {
                        isLastPage = true
                    }
                }

            } catch (e: Exception) {
                val cached = repository.filterCharacters(
                    name = nameFilter.takeIf { it.isNotBlank() },
                    status = statusFilter,
                    species = speciesFilter,
                    gender = genderFilter
                )
                _characters.value = cached
                isLastPage = true
            } finally {
                _isLoading.value = false
            }
        }
    }


    // --- Применяем фильтры + поиск ---
    fun applyFilters() {
        currentPage = 1
        isLastPage = false
        loadCharactersWithFilters(refresh = true)
    }

    // --- Очистка фильтров ---
    fun clearFilters() {
        nameFilter = ""
        statusFilter = null
        speciesFilter = null
        genderFilter = null
        currentPage = 1
        isLastPage = false
        _characters.value = emptyList()
        loadCharactersWithFilters(refresh = true)
    }
}

