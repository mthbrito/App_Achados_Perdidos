package br.edu.ifpb.app_achados_perdidos.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class CadastroRequest(val nome: String, val nomeUsuario: String, val email: String, val senha: String)
data class LoginRequest(val login: String, val senha: String)
data class UsuarioDto(val id: Long, val nome: String, val nomeUsuario: String, val email: String)
data class AuthResponse(val token: String, val usuario: UsuarioDto)

interface AuthApi {
    @POST("auth/cadastro")
    suspend fun cadastro(@Body body: CadastroRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse
}