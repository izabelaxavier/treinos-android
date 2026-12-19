package com.izabelaxavier.treinos.data

data class Exercicio(
    val id: Long? = null,
    val nome: String,
    val grupoMuscular: String,
    val descricao: String? = null,
    val fotoUrl: String? = null,
    val videoUrl: String? = null
)