package com.santiagolozada.rickandmorty.data.repository

import com.santiagolozada.rickandmorty.data.model.Character
import com.santiagolozada.rickandmorty.data.remote.RickAndMortyApi
import javax.inject.Inject


class CharacterRepository @Inject constructor(
    private val api: RickAndMortyApi
) {
    suspend fun getCharacters(): List<Character> = api.getCharacters().results
}