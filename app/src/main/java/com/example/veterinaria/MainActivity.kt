package com.example.veterinaria

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etSearchName: EditText
    private lateinit var etName: EditText
    private lateinit var etBreed: EditText
    private lateinit var etAge: EditText
    private lateinit var btnSearch: Button
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button
    private lateinit var btnUpdate: Button

    private lateinit var db: AppDatabase
    private lateinit var mascotaDao: MascotaDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)
        mascotaDao = db.mascotaDao()

        etSearchName = findViewById(R.id.etSearchName)
        etName = findViewById(R.id.etName)
        etBreed = findViewById(R.id.etBreed)
        etAge = findViewById(R.id.etAge)
        btnSearch = findViewById(R.id.btnSearch)
        btnSave = findViewById(R.id.btnSave)
        btnDelete = findViewById(R.id.btnDelete)
        btnUpdate = findViewById(R.id.btnUpdate)

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val breed = etBreed.text.toString()
            val age = etAge.text.toString().toIntOrNull()

            if (name.isNotEmpty() && breed.isNotEmpty() && age != null) {
                val mascota = Mascota(nombre = name, raza = breed, edad = age)
                lifecycleScope.launch {
                    mascotaDao.insertMascota(mascota)
                    Toast.makeText(this@MainActivity, "Mascota guardada", Toast.LENGTH_SHORT).show()
                    clearFields()
                }
            } else {
                Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        btnSearch.setOnClickListener {
            val searchName = etSearchName.text.toString()
            if (searchName.isNotEmpty()) {
                lifecycleScope.launch {
                    val mascota = mascotaDao.getMascotaByNombre(searchName)
                    if (mascota != null) {
                        etName.setText(mascota.nombre)
                        etBreed.setText(mascota.raza)
                        etAge.setText(mascota.edad.toString())
                    } else {
                        Toast.makeText(this@MainActivity, "Mascota no encontrada", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnDelete.setOnClickListener {
            val name = etName.text.toString()
            if (name.isNotEmpty()) {
                lifecycleScope.launch {
                    mascotaDao.deleteByNombre(name)
                    Toast.makeText(this@MainActivity, "Mascota eliminada", Toast.LENGTH_SHORT).show()
                    clearFields()
                }
            }
        }

        btnUpdate.setOnClickListener {
            val name = etName.text.toString()
            val breed = etBreed.text.toString()
            val age = etAge.text.toString().toIntOrNull()

            if (name.isNotEmpty() && breed.isNotEmpty() && age != null) {
                lifecycleScope.launch {
                    val existing = mascotaDao.getMascotaByNombre(name)
                    if (existing != null) {
                        val updatedMascota = existing.copy(raza = breed, edad = age)
                        mascotaDao.updateMascota(updatedMascota)
                        Toast.makeText(this@MainActivity, "Mascota modificada", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "No se encontró la mascota para modificar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun clearFields() {
        etSearchName.text.clear()
        etName.text.clear()
        etBreed.text.clear()
        etAge.text.clear()
    }
}