package com.santiagolozada.rickandmorty.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val image: String
)

@Serializable
enum class CharacterStatus {
    @SerialName("Alive") ALIVE,
    @SerialName("Dead") DEAD,
    @SerialName("unknown") UNKNOWN
}
