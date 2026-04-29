package com.example.bd_primero

data class Producto(
    val codigo: Int,
    val descripcion: String,
    val precio: Double,
    val unidades: String,
    val unidadesEnvase: Int,
    val linea: String,
    val existencia: Double
)