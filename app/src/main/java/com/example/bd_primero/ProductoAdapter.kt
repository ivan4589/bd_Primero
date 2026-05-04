package com.example.bd_primero

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductoAdapter(
    private var listaProductos: List<Producto>,
    private val onItemClick: (Producto) -> Unit,
    private val onEditClick: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCodigo: TextView = view.findViewById(R.id.tvItemCodigo)
        val tvDescripcion: TextView = view.findViewById(R.id.tvItemDescripcion)
        val tvPrecio: TextView = view.findViewById(R.id.tvItemPrecio)
        val tvLinea: TextView = view.findViewById(R.id.tvItemLinea)
        val tvExistencia: TextView = view.findViewById(R.id.tvItemExistencia)
        val tvUnidades: TextView = view.findViewById(R.id.tvItemUnidades)
        val ivEditar: ImageView = view.findViewById(R.id.ivEditar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_producto, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = listaProductos[position]
        holder.tvCodigo.text = "Cód: ${producto.codigo}"
        holder.tvDescripcion.text = producto.descripcion
        holder.tvPrecio.text = "Precio: Bs ${producto.precio}"
        holder.tvLinea.text = producto.linea
        holder.tvExistencia.text = "Stock: ${producto.existencia}"
        holder.tvUnidades.text = "Unid: ${producto.unidades} (Env: ${producto.unidadesEnvase})"

        holder.itemView.setOnClickListener {
            onItemClick(producto)
        }

        holder.ivEditar.setOnClickListener {
            onEditClick(producto)
        }
    }

    override fun getItemCount() = listaProductos.size

    fun updateData(nuevaLista: List<Producto>) {
        listaProductos = nuevaLista
        notifyDataSetChanged()
    }
}