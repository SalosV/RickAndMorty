package com.santiagolozada.rickandmorty.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CharactersResponse(
    val info: PageInfo,
    val results: List<Character>
)

@Serializable
data class PageInfo(
    val count: Int,
    val pages: Int,
    val next: String?,
    val prev: String?
)