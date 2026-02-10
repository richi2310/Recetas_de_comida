package com.example.recetas_de_comida

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var searchBar: EditText
    private lateinit var btnAgregar: Button
    private lateinit var adapter: ArrayAdapter<String>

    private val recetas = mutableListOf(
        "Spaghetti Boloñesa",
        "Tacos al Pastor",
        "Ensalada César",
        "Hotcakes",
        "Arroz con Leche"
    )

    private val detalles = mutableMapOf(
        "Spaghetti Boloñesa" to """
 Ingredientes:
   • 200g de spaghetti
   • 250g de carne molida
   • 1 taza de salsa de tomate
   • Ajo, cebolla y sal al gusto

 Pasos:
   1. Cocina el spaghetti en agua con sal.
   2. Sofríe la carne con ajo y cebolla.
   3. Agrega la salsa y mezcla con la pasta
""".trim(),

        "Tacos al Pastor" to """
 Ingredientes:
   • 300g de carne de cerdo
   • Piña, cebolla, cilantro
   • Tortillas y salsa al gusto

 Pasos:
   1. Marina la carne y cocínala.
   2. Sirve con piña, cebolla y cilantro
""".trim(),

        "Ensalada César" to """
 Ingredientes:
   • Lechuga romana
   • Crutones, queso parmesano
   • Aderezo César

 Pasos:
   1. Lava la lechuga.
   2. Agrega crutones, queso y aderezo
""".trim(),

        "Hotcakes" to """
 Ingredientes:
   • 1 taza de harina
   • 1 huevo
   • 1 taza de leche
   • 1 cda de mantequilla derretida

 Pasos:
   1. Mezcla los ingredientes.
   2. Cocina en sartén caliente
""".trim(),

        "Arroz con Leche" to """
 Ingredientes:
   • 1 taza de arroz
   • 1 litro de leche
   • Canela y azúcar al gusto

 Pasos:
   1. Cocina el arroz con agua.
   2. Agrega leche y azúcar hasta espesar
""".trim()
    )

    private val recetasFiltradas = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listView = findViewById(R.id.listViewRecetas)
        searchBar = findViewById(R.id.searchBar)
        btnAgregar = findViewById(R.id.btnAgregar)

        recetasFiltradas.addAll(recetas)

        adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, recetasFiltradas) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val rowLayout = LinearLayout(context)
                rowLayout.orientation = LinearLayout.HORIZONTAL
                rowLayout.layoutParams = AbsListView.LayoutParams(
                    AbsListView.LayoutParams.MATCH_PARENT,
                    AbsListView.LayoutParams.WRAP_CONTENT
                )
                rowLayout.setPadding(20, 20, 20, 20)

                val textView = TextView(context)
                textView.text = recetasFiltradas[position]
                textView.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                textView.textSize = 18f

                // Click en el texto para mostrar detalles
                textView.setOnClickListener {
                    val nombre = recetasFiltradas[position]
                    val detalle = detalles[nombre] ?: "Sin detalles disponibles"
                    AlertDialog.Builder(context)
                        .setTitle(nombre)
                        .setMessage(detalle)
                        .setPositiveButton("Cerrar", null)
                        .show()
                }

                val btnEliminar = Button(context)
                btnEliminar.text = "Eliminar"
                btnEliminar.textSize = 14f
                btnEliminar.layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                btnEliminar.setOnClickListener {
                    val nombre = recetasFiltradas[position]
                    AlertDialog.Builder(context)
                        .setTitle("Eliminar receta")
                        .setMessage("¿Deseas eliminar \"$nombre\"?")
                        .setPositiveButton("Sí") { _, _ ->
                            recetas.remove(nombre)
                            detalles.remove(nombre)
                            filtrarRecetas(searchBar.text.toString())
                            Toast.makeText(context, "Receta eliminada", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("No", null)
                        .show()
                }

                rowLayout.addView(textView)
                rowLayout.addView(btnEliminar)
                return rowLayout
            }
        }

        listView.adapter = adapter

        searchBar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) {
                filtrarRecetas(text.toString())
            }
        })

        btnAgregar.setOnClickListener {
            mostrarFormularioAgregar()
        }
    }

    private fun filtrarRecetas(filtro: String) {
        recetasFiltradas.clear()
        if (filtro.isEmpty()) {
            recetasFiltradas.addAll(recetas)
        } else {
            recetasFiltradas.addAll(recetas.filter {
                it.lowercase().contains(filtro.lowercase())
            })
        }
        adapter.notifyDataSetChanged()
    }

    private fun mostrarFormularioAgregar() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 20, 50, 10)

        val inputNombre = EditText(this)
        inputNombre.hint = "Nombre de la receta"

        val inputIngredientes = EditText(this)
        inputIngredientes.hint = "Ingredientes (uno por línea)"
        inputIngredientes.minLines = 3
        inputIngredientes.maxLines = 6
        inputIngredientes.isSingleLine = false
        inputIngredientes.setLines(3)
        inputIngredientes.inputType =
            android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        inputIngredientes.setHorizontallyScrolling(false)

        val inputPasos = EditText(this)
        inputPasos.hint = "Pasos a realizar (uno por línea)"
        inputPasos.minLines = 3
        inputPasos.maxLines = 8
        inputPasos.isSingleLine = false
        inputPasos.setLines(3)
        inputPasos.inputType =
            android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        inputPasos.setHorizontallyScrolling(false)

        layout.addView(inputNombre)
        layout.addView(inputIngredientes)
        layout.addView(inputPasos)

        AlertDialog.Builder(this)
            .setTitle("Agregar nueva receta")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                val nombre = inputNombre.text.toString().trim()
                val ingredientesTexto = inputIngredientes.text.toString().trim()
                val pasosTexto = inputPasos.text.toString().trim()

                if (nombre.isNotEmpty() && ingredientesTexto.isNotEmpty() && pasosTexto.isNotEmpty()) {
                    val ingredientesFormateados = ingredientesTexto
                        .split("\n")
                        .filter { it.isNotBlank() }
                        .joinToString("\n") { "   • ${it.trim()}" }

                    val pasosFormateados = pasosTexto
                        .split("\n")
                        .filter { it.isNotBlank() }
                        .mapIndexed { index, paso -> "   ${index + 1}. ${paso.trim()}" }
                        .joinToString("\n")

                    recetas.add(nombre)
                    detalles[nombre] = buildString {
                        append(" Ingredientes:\n")
                        append(ingredientesFormateados)
                        append("\n\n Pasos:\n")
                        append(pasosFormateados)
                    }

                    filtrarRecetas(searchBar.text.toString())
                    Toast.makeText(this, "Receta agregada correctamente", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}