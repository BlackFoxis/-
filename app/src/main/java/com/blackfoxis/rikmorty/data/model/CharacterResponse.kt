package com.blackfoxis.rikmorty.data.model

import com.blackfoxis.rikmorty.CharacterDto

data class CharacterResponse(
    val results: List<CharacterDto>
)