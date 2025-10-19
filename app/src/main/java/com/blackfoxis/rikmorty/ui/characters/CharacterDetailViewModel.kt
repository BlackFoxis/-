package com.blackfoxis.rikmorty.ui.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blackfoxis.rikmorty.CharacterEntity
import com.blackfoxis.rikmorty.data.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _character = MutableStateFlow<CharacterEntity?>(null)
    val character: StateFlow<CharacterEntity?> = _character

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadCharacter(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {

                var character = repository.getCharacterById(id)
                if (character == null) {

                    character = repository.getCharacterByIdRemote(id)
                }
                _character.value = character
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Ошибка загрузки персонажа"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
