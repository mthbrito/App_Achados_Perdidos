package br.edu.ifpb.app_achados_perdidos.domain.model

data class Usuario(
    val id: Long,
    val nome: String,
    val nomeUsuario: String,
    val email: String
)