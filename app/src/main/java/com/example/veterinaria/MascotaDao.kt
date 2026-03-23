package com.example.veterinaria

import androidx.room.*

@Dao
interface MascotaDao {
    @Query("SELECT * FROM mascotas WHERE nombre = :nombre LIMIT 1")
    suspend fun getMascotaByNombre(nombre: String): Mascota?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMascota(mascota: Mascota)

    @Update
    suspend fun updateMascota(mascota: Mascota)

    @Delete
    suspend fun deleteMascota(mascota: Mascota)

    @Query("DELETE FROM mascotas WHERE nombre = :nombre")
    suspend fun deleteByNombre(nombre: String)
}