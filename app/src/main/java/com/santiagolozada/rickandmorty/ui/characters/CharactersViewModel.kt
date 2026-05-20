package com.santiagolozada.rickandmorty.ui.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiagolozada.rickandmorty.data.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CharactersUiState>(CharactersUiState.Loading)
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = CharactersUiState.Loading
            runCatching {
                repository.getCharacters()
            }.onSuccess { characters ->
                _uiState.value = CharactersUiState.Success(characters)
            }.onFailure { throwable ->
                _uiState.value = throwable.toErrorState()
            }
        }
    }

    private fun Throwable.toErrorState(): CharactersUiState.Error = when (this) {
        is IOException -> CharactersUiState.Error(ErrorType.NETWORK)
        is HttpException -> CharactersUiState.Error(ErrorType.SERVER, code())
        else -> CharactersUiState.Error(ErrorType.UNKNOWN)
    }

}