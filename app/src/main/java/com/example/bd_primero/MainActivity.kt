package com.example.bd_primero

import android.content.ContentValues
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ProductoAdapter
    private lateinit var etCodigo: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var etPrecio: EditText
    private lateinit var etUnidades: EditText
    private lateinit var etUnidadesEnvase: EditText
    private lateinit var etLinea: EditText
    private lateinit var etExistencia: EditText
    private lateinit var etBuscar: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etCodigo = findViewById(R.id.etCodigo)
        etDescripcion = findViewById(R.id.etDescripcion)
        etPrecio = findViewById(R.id.etPrecio)
        etUnidades = findViewById(R.id.etUnidades)
        etUnidadesEnvase = findViewById(R.id.etUnidadesEnvase)
        etLinea = findViewById(R.id.etLinea)
        etExistencia = findViewById(R.id.etExistencia)
        etBuscar = findViewById(R.id.etBuscar)

        val btnGuardar = findViewById<Button>(R.id.button)
        val btnActualizar = findViewById<Button>(R.id.btnActualizar)
        val btnEliminar = findViewById<Button>(R.id.btnEliminar)
        val rvProductos = findViewById<RecyclerView>(R.id.recyclerView)

        rvProductos.layoutManager = LinearLayoutManager(this)
        
        adapter = ProductoAdapter(
            listaProductos = emptyList(),
            onItemClick = { producto -> mostrarDetalleProducto(producto) },
            onEditClick = { producto -> mostrarDialogoEditar(producto) }
        )
        rvProductos.adapter = adapter

        btnGuardar.setOnClickListener { guardarProducto() }
        btnActualizar.setOnClickListener { actualizarProducto() }
        btnEliminar.setOnClickListener { mostrarConfirmacionEliminar() }

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                actualizarLista(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        verificarYCargarDatos()
        actualizarLista()
    }

    private fun verificarYCargarDatos() {
        val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5) // Incrementamos a v5 para reiniciar con las nuevas tablas y lógica
        val db = admin.readableDatabase
        
        val cursorProd = db.rawQuery("select count(*) from productos", null)
        cursorProd.moveToFirst()
        val countProd = cursorProd.getInt(0)
        cursorProd.close()

        val cursorPrec = db.rawQuery("select count(*) from precios", null)
        cursorPrec.moveToFirst()
        val countPrec = cursorPrec.getInt(0)
        cursorPrec.close()
        
        db.close()

        if (countProd == 0) cargarProductosDesdeCSV()
        if (countPrec == 0) cargarPreciosDesdeCSV()
    }

    private fun cargarProductosDesdeCSV() {
        try {
            val reader = BufferedReader(InputStreamReader(assets.open("productos.csv")))
            val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
            val db = admin.writableDatabase
            reader.readLine()
            var line = reader.readLine()
            db.beginTransaction()
            try {
                while (line != null) {
                    val t = line.split(";")
                    if (t.size >= 6) {
                        val reg = ContentValues().apply {
                            put("codigo", t[0].trim().toInt())
                            put("descripcion", t[1].trim())
                            put("precio", 0.0)
                            put("unidades", t[2].trim())
                            put("unidades_envase", t[3].trim().toIntOrNull() ?: 0)
                            put("linea", t[4].trim())
                            put("existencia", t[5].trim().toDoubleOrNull() ?: 0.0)
                        }
                        db.insert("productos", null, reg)
                    }
                    line = reader.readLine()
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
                db.close()
                reader.close()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun cargarPreciosDesdeCSV() {
        try {
            val reader = BufferedReader(InputStreamReader(assets.open("precios.csv")))
            val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
            val db = admin.writableDatabase
            reader.readLine() // Saltar COD;TIPO;DESDE;PRECIO
            var line = reader.readLine()
            db.beginTransaction()
            try {
                while (line != null) {
                    val t = line.split(";")
                    if (t.size >= 4) {
                        val reg = ContentValues().apply {
                            put("codigo", t[0].trim().toInt())
                            put("tipo", t[1].trim())
                            // Convertir DD/MM/YYYY a YYYY-MM-DD para SQLite
                            val fechaOriginal = t[2].trim()
                            val partes = fechaOriginal.split("/")
                            if (partes.size == 3) {
                                val fechaIso = "${partes[2]}-${partes[1]}-${partes[0]}"
                                put("fecha", fechaIso)
                            } else {
                                put("fecha", fechaOriginal)
                            }
                            put("precio", t[3].trim().toDoubleOrNull() ?: 0.0)
                        }
                        db.insert("precios", null, reg)
                    }
                    line = reader.readLine()
                }
                db.setTransactionSuccessful()
                runOnUiThread { Toast.makeText(this, "Precios importados", Toast.LENGTH_SHORT).show() }
            } finally {
                db.endTransaction()
                db.close()
                reader.close()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun mostrarDetalleProducto(p: Producto) {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_detalle_producto, null)
        
        dialogView.findViewById<TextView>(R.id.tvDetalleTitulo).text = p.descripcion
        dialogView.findViewById<TextView>(R.id.tvDetalleInfo).text = 
            "Código: ${p.codigo}\nLínea: ${p.linea}\nStock: ${p.existencia}\nEmpaque: ${p.unidades} (${p.unidadesEnvase} ud/env)"

        val lvHistorial = dialogView.findViewById<ListView>(R.id.lvHistorialPrecios)
        val historial = obtenerHistorialPrecios(p.codigo)
        
        val adapterHistorial = object : BaseAdapter() {
            override fun getCount() = historial.size
            override fun getItem(position: Int) = historial[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val view = convertView ?: layoutInflater.inflate(android.R.layout.simple_list_item_2, parent, false)
                val item = historial[position]
                view.findViewById<TextView>(android.R.id.text1).text = "Precio: Bs ${item.second}"
                view.findViewById<TextView>(android.R.id.text2).text = "Fecha: ${item.first} (Tipo: ${item.third})"
                return view
            }
        }
        lvHistorial.adapter = adapterHistorial

        builder.setView(dialogView)
        builder.setPositiveButton("Cerrar", null)
        builder.show()
    }

    private fun obtenerHistorialPrecios(codigo: Int): List<Triple<String, Double, String>> {
        val lista = mutableListOf<Triple<String, Double, String>>()
        val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
        val db = admin.readableDatabase
        val cursor = db.rawQuery("select fecha, precio, tipo from precios where codigo=$codigo order by fecha desc", null)
        if (cursor.moveToFirst()) {
            do {
                lista.add(Triple(cursor.getString(0), cursor.getDouble(1), cursor.getString(2)))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    private fun mostrarDialogoEditar(p: Producto) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_editar_producto, null)
        val editCodigo = dialogView.findViewById<EditText>(R.id.etEditCodigo)
        val editDesc = dialogView.findViewById<EditText>(R.id.etEditDescripcion)
        val editPrecio = dialogView.findViewById<EditText>(R.id.etEditPrecio)
        val editUnid = dialogView.findViewById<EditText>(R.id.etEditUnidades)
        val editEnvase = dialogView.findViewById<EditText>(R.id.etEditUnidadesEnvase)
        val editLinea = dialogView.findViewById<EditText>(R.id.etEditLinea)
        val editExis = dialogView.findViewById<EditText>(R.id.etEditExistencia)

        editCodigo.setText(p.codigo.toString())
        editDesc.setText(p.descripcion)
        editPrecio.setText(p.precio.toString())
        editUnid.setText(p.unidades)
        editEnvase.setText(p.unidadesEnvase.toString())
        editLinea.setText(p.linea)
        editExis.setText(p.existencia.toString())

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Actualizar") { _, _ ->
                val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
                val db = admin.writableDatabase
                val reg = ContentValues().apply {
                    put("descripcion", editDesc.text.toString())
                    put("precio", editPrecio.text.toString().toDoubleOrNull() ?: 0.0)
                    put("unidades", editUnid.text.toString())
                    put("unidades_envase", editEnvase.text.toString().toIntOrNull() ?: 0)
                    put("linea", editLinea.text.toString())
                    put("existencia", editExis.text.toString().toDoubleOrNull() ?: 0.0)
                }
                db.update("productos", reg, "codigo=${p.codigo}", null)
                db.close()
                actualizarLista(etBuscar.text.toString())
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun guardarProducto() {
        val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
        val db = admin.writableDatabase
        val cod = etCodigo.text.toString()
        if (cod.isEmpty()) return

        val reg = ContentValues().apply {
            put("codigo", cod.toInt())
            put("descripcion", etDescripcion.text.toString())
            put("precio", etPrecio.text.toString().toDoubleOrNull() ?: 0.0)
            put("unidades", etUnidades.text.toString())
            put("unidades_envase", etUnidadesEnvase.text.toString().toIntOrNull() ?: 0)
            put("linea", etLinea.text.toString())
            put("existencia", etExistencia.text.toString().toDoubleOrNull() ?: 0.0)
        }

        if (db.insert("productos", null, reg) != -1L) {
            limpiarCampos()
            actualizarLista()
        }
        db.close()
    }

    private fun actualizarProducto() {
        val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
        val db = admin.writableDatabase
        val cod = etCodigo.text.toString()
        if (cod.isEmpty()) return
        val reg = ContentValues().apply {
            put("descripcion", etDescripcion.text.toString())
            put("precio", etPrecio.text.toString().toDoubleOrNull() ?: 0.0)
            put("unidades", etUnidades.text.toString())
            put("unidades_envase", etUnidadesEnvase.text.toString().toIntOrNull() ?: 0)
            put("linea", etLinea.text.toString())
            put("existencia", etExistencia.text.toString().toDoubleOrNull() ?: 0.0)
        }
        db.update("productos", reg, "codigo=$cod", null)
        db.close()
        actualizarLista()
    }

    private fun mostrarConfirmacionEliminar() {
        val cod = etCodigo.text.toString()
        if (cod.isEmpty()) return
        AlertDialog.Builder(this)
            .setTitle("Confirmar")
            .setMessage("¿Eliminar producto?")
            .setPositiveButton("Sí") { _, _ -> eliminarProducto() }
            .setNegativeButton("No", null)
            .show()
    }

    private fun eliminarProducto() {
        val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
        val db = admin.writableDatabase
        val cod = etCodigo.text.toString()
        db.delete("productos", "codigo=$cod", null)
        db.close()
        limpiarCampos()
        actualizarLista()
    }

    private fun limpiarCampos() {
        etCodigo.setText(""); etDescripcion.setText(""); etPrecio.setText("")
        etUnidades.setText(""); etUnidadesEnvase.setText(""); etLinea.setText("")
        etExistencia.setText("")
    }

    private fun llenarCampos(p: Producto) {
        etCodigo.setText(p.codigo.toString())
        etDescripcion.setText(p.descripcion)
        etPrecio.setText(p.precio.toString())
        etUnidades.setText(p.unidades)
        etUnidadesEnvase.setText(p.unidadesEnvase.toString())
        etLinea.setText(p.linea)
        etExistencia.setText(p.existencia.toString())
    }

    private fun actualizarLista(filtro: String = "") {
        val admin = AdminSQLiteOpenHelper(this, "ventas", null, 5)
        val db = admin.readableDatabase
        val lista = mutableListOf<Producto>()
        
        // Consulta para obtener el producto y su precio más reciente de la tabla precios
        val sql = """
            SELECT p.codigo, p.descripcion, 
                   COALESCE((SELECT pr.precio FROM precios pr WHERE pr.codigo = p.codigo ORDER BY pr.fecha DESC LIMIT 1), p.precio) as precio_actual,
                   p.unidades, p.unidades_envase, p.linea, p.existencia 
            FROM productos p 
            WHERE p.codigo LIKE '%$filtro%' OR p.descripcion LIKE '%$filtro%'
            ORDER BY p.created_at DESC
        """.trimIndent()

        val fila = db.rawQuery(sql, null)
        if (fila.moveToFirst()) {
            do {
                lista.add(Producto(fila.getInt(0), fila.getString(1), fila.getDouble(2),
                    fila.getString(3), fila.getInt(4), fila.getString(5), fila.getDouble(6)))
            } while (fila.moveToNext())
        }
        fila.close()
        db.close()
        adapter.updateData(lista)
    }
}