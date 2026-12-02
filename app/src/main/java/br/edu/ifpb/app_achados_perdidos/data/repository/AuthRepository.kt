package br.edu.ifpb.app_achados_perdidos.data.repository

import android.content.Context
import android.content.SharedPreferences
import br.edu.ifpb.app_achados_perdidos.data.remote.RetrofitClient
import br.edu.ifpb.app_achados_perdidos.data.remote.AuthResponse
import br.edu.ifpb.app_achados_perdidos.data.remote.CadastroRequest
import br.edu.ifpb.app_achados_perdidos.data.remote.LoginRequest
import br.edu.ifpb.app_achados_perdidos.domain.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

enum class ErroAuth { CREDENCIAIS_INVALIDAS, EMAIL_EM_USO, USUARIO_EM_USO, SEM_CONEXAO, DESCONHECIDO }

class AuthException(val erro: ErroAuth) : Exception(erro.name)

/**
 * Sessão via API: guarda o token JWT e os dados do usuário neste aparelho.
 * A senha NUNCA é validada aqui: só o servidor decide se as credenciais estão certas.
 */
object AuthRepository {

    private const val PREFS = "auth_sessao"
    private const val K_TOKEN = "token"
    private const val K_ID = "id"
    private const val K_NOME = "nome"
    private const val K_USUARIO = "nome_usuario"
    private const val K_EMAIL = "email"

    private var preferencias: SharedPreferences? = null

    /** Lido pelo AuthInterceptor a cada requisição. */
    @Volatile
    var token: String? = null
        private set

    private val _usuarioAtual = MutableStateFlow<Usuario?>(null)
    val usuarioAtual: StateFlow<Usuario?> = _usuarioAtual.asStateFlow()

    /** Chamar uma vez, na MainActivity, antes de montar a navegação. */
    fun iniciar(context: Context) {
        if (preferencias != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        preferencias = p

        val tokenSalvo = p.getString(K_TOKEN, null)
        val id = p.getLong(K_ID, -1L)
        if (tokenSalvo != null && id != -1L) {
            token = tokenSalvo
            _usuarioAtual.value = Usuario(
                id = id,
                nome = p.getString(K_NOME, "") ?: "",
                nomeUsuario = p.getString(K_USUARIO, "") ?: "",
                email = p.getString(K_EMAIL, "") ?: ""
            )
        }
    }

    fun estaLogado(): Boolean = token != null && _usuarioAtual.value != null

    suspend fun cadastrar(nome: String, nomeUsuario: String, email: String, senha: String): Usuario =
        chamar { RetrofitClient.authApi.cadastro(CadastroRequest(nome.trim(), nomeUsuario.trim(), email.trim(), senha)) }

    suspend fun entrar(login: String, senha: String): Usuario =
        chamar { RetrofitClient.authApi.login(LoginRequest(login.trim(), senha)) }

    fun sair() {
        prefs().edit().clear().apply()
        token = null
        _usuarioAtual.value = null
    }

    // ---------- internos ----------

    private suspend fun chamar(bloco: suspend () -> AuthResponse): Usuario =
        withContext(Dispatchers.IO) {
            try {
                salvarSessao(bloco())
            } catch (e: HttpException) {
                throw AuthException(erroDaResposta(e))
            } catch (e: IOException) {
                throw AuthException(ErroAuth.SEM_CONEXAO)
            }
        }

    /** O servidor responde {"codigo": "EMAIL_EM_USO", ...}; os códigos têm os mesmos nomes do enum. */
    private fun erroDaResposta(e: HttpException): ErroAuth {
        val codigo = try {
            JSONObject(e.response()?.errorBody()?.string().orEmpty()).optString("codigo")
        } catch (_: Exception) {
            ""
        }
        return ErroAuth.values().firstOrNull { it.name == codigo } ?: ErroAuth.DESCONHECIDO
    }

    private fun salvarSessao(resposta: AuthResponse): Usuario {
        val u = resposta.usuario
        prefs().edit()
            .putString(K_TOKEN, resposta.token)
            .putLong(K_ID, u.id)
            .putString(K_NOME, u.nome)
            .putString(K_USUARIO, u.nomeUsuario)
            .putString(K_EMAIL, u.email)
            .apply()

        val usuario = Usuario(id = u.id, nome = u.nome, nomeUsuario = u.nomeUsuario, email = u.email)
        token = resposta.token
        _usuarioAtual.value = usuario
        return usuario
    }

    private fun prefs(): SharedPreferences =
        checkNotNull(preferencias) { "Chame AuthRepository.iniciar(context) na MainActivity" }
}