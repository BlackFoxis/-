package com.blackfoxis.rikmorty.data.repository

import com.blackfoxis.rikmorty.CharacterDao
import com.blackfoxis.rikmorty.CharacterEntity
import com.blackfoxis.rikmorty.data.api.RickAndMortyApi
import com.blackfoxis.rikmorty.data.model.CharacterResponse
import com.blackfoxis.rikmorty.toEntity
import javax.inject.Inject

class CharacterRepository @Inject constructor(
    private val api: RickAndMortyApi,
    private val dao: CharacterDao
) {

    suspend fun fetchAndCacheCharacters(
        page: Int = 1,
        name: String? = null,
        status: String? = null,
        species: String? = null,
        gender: String? = null
    ): List<CharacterEntity> {
        val response = api.getCharacters(page, name, status, species, gender)
        val entities = response.results.map { it.toEntity() }
        dao.insertAll(entities)
        return entities
    }

    suspend fun getAllCharacters(): List<CharacterEntity> = dao.getAll()

    suspend fun getCharacterById(id: Int): CharacterEntity? = dao.getById(id)

    suspend fun searchCharacters(query: String): List<CharacterEntity> =
        dao.searchByName("%$query%")

    suspend fun filterCharacters(
        name: String? = null,
        status: String? = null,
        species: String? = null,
        gender: String? = null
    ): List<CharacterEntity> {
        val queryName = name?.let { "%$it%" }
        return dao.filterCharacters(queryName, status, species, gender)
    }

    suspend fun getCharacterByIdRemote(id: Int): CharacterEntity {
        val dto = api.getCharacter(id)
        val entity = dto.toEntity()
        dao.insertAll(listOf(entity)) // кешируем в Room
        return entity
    }
}
