package br.edu.ifpb.app_achados_perdidos.data.remote

import br.edu.ifpb.app_achados_perdidos.data.repository.AuthRepository
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val caminho = original.url.encodedPath
        val ehRotaAuth = caminho == "/auth/login" || caminho == "/auth/cadastro"
        val token = AuthRepository.token

        val requisicao = if (token != null && !ehRotaAuth) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            original
        }

        val resposta = chain.proceed(requisicao)

        if (resposta.code == 401 && token != null && !ehRotaAuth) {
            AuthRepository.sair()
        }
        return resposta
    }
}