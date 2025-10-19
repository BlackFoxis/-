package com.blackfoxis.rikmorty

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY id ASC")
    suspend fun getAll(): List<CharacterEntity>

    @Query("SELECT * FROM characters WHERE name LIKE :query ORDER BY id ASC")
    suspend fun searchByName(query: String): List<CharacterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(characters: List<CharacterEntity>)

    @Query("SELECT * FROM characters WHERE id = :id")
    suspend fun getById(id: Int): CharacterEntity?
    @Query("""
    SELECT * FROM characters
    WHERE (:name IS NULL OR name LIKE :name)
      AND (:status IS NULL OR status = :status)
      AND (:species IS NULL OR species = :species)
      AND (:gender IS NULL OR gender = :gender)
    ORDER BY id ASC
""")
    suspend fun filterCharacters(
        name: String?,
        status: String?,
        species: String?,
        gender: String?
    ): List<CharacterEntity>
}