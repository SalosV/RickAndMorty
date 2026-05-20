package com.santiagolozada.rickandmorty.ui.characters

import com.santiagolozada.rickandmorty.data.model.Character

sealed interface CharactersUiState {
    data object Loading : CharactersUiState
    data class Success(val characters: List<Character>) : CharactersUiState
    data class Error(val type: ErrorType, val code: Int? = null) : CharactersUiState
}

enum class ErrorType {
    NETWORK, SERVER, UNKNOWN
}