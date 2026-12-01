package br.edu.ifpb.app_achados_perdidos.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import br.edu.ifpb.app_achados_perdidos.domain.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

enum class ErroAuth { CREDENCIAIS_INVALIDAS, EMAIL_EM_USO, USUARIO_EM_USO, DESCONHECIDO }

class AuthException(val erro: ErroAuth) : Exception(erro.name)

/**
 * VERSÃO DEMONSTRATIVA: contas e sessão ficam só neste aparelho (SharedPreferences).
 * Quando a API de autenticação existir, troque o corpo de entrar()/cadastrar()/sair()
 * por chamadas Retrofit e guarde o token. As telas e ViewModels não precisam mudar.
 */
object AuthRepository {

    private const val PREFS = "auth_demo"
    private const val CHAVE_CONTAS = "contas"
    private const val CHAVE_SESSAO = "sessao_id"

    private var preferencias: SharedPreferences? = null

    private val _usuarioAtual = MutableStateFlow<Usuario?>(null)
    val usuarioAtual: StateFlow<Usuario?> = _usuarioAtual.asStateFlow()

    private data class Conta(
        val id: Long,
        val nome: String,
        val nomeUsuario: String,
        val email: String,
        val salt: String,
        val hash: String
    )

    /** Chamar uma vez, na MainActivity, antes de montar a navegação. */
    fun iniciar(context: Context) {
        if (preferencias != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        preferencias = p
        val idSessao = p.getLong(CHAVE_SESSAO, -1L)
        _usuarioAtual.value =
            if (idSessao == -1L) null else lerContas().firstOrNull { it.id == idSessao }?.paraUsuario()
    }

    fun estaLogado(): Boolean = _usuarioAtual.value != null

    suspend fun cadastrar(
        nome: String,
        nomeUsuario: String,
        email: String,
        senha: String
    ): Usuario = withContext(Dispatchers.IO) {
        val contas = lerContas().toMutableList()
        val emailNorm = email.trim().lowercase()
        val usuarioNorm = nomeUsuario.trim().lowercase()

        if (contas.any { it.email == emailNorm }) throw AuthException(ErroAuth.EMAIL_EM_USO)
        if (contas.any { it.nomeUsuario.lowercase() == usuarioNorm }) throw AuthException(ErroAuth.USUARIO_EM_USO)

        val salt = gerarSalt()
        val conta = Conta(
            id = (contas.maxOfOrNull { it.id } ?: 0L) + 1,
            nome = nome.trim(),
            nomeUsuario = nomeUsuario.trim(),
            email = emailNorm,
            salt = salt,
            hash = gerarHash(senha, salt)
        )
        contas.add(conta)
        salvarContas(contas)
        iniciarSessao(conta)
    }

    /** [login] pode ser o e-mail ou o nome de usuário. */
    suspend fun entrar(login: String, senha: String): Usuario = withContext(Dispatchers.IO) {
        val alvo = login.trim().lowercase()
        val conta = lerContas().firstOrNull { it.email == alvo || it.nomeUsuario.lowercase() == alvo }
        if (conta == null || conta.hash != gerarHash(senha, conta.salt)) {
            throw AuthException(ErroAuth.CREDENCIAIS_INVALIDAS)
        }
        iniciarSessao(conta)
    }

    fun sair() {
        prefs().edit().remove(CHAVE_SESSAO).apply()
        _usuarioAtual.value = null
    }

    // ---------- internos ----------

    private fun prefs(): SharedPreferences =
        checkNotNull(preferencias) { "Chame AuthRepository.iniciar(context) na MainActivity" }

    private fun iniciarSessao(conta: Conta): Usuario {
        prefs().edit().putLong(CHAVE_SESSAO, conta.id).apply()
        val usuario = conta.paraUsuario()
        _usuarioAtual.value = usuario
        return usuario
    }

    private fun Conta.paraUsuario() = Usuario(id = id, nome = nome, nomeUsuario = nomeUsuario, email = email)

    private fun lerContas(): List<Conta> {
        val texto = prefs().getString(CHAVE_CONTAS, null) ?: return emptyList()
        val array = JSONArray(texto)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            Conta(
                id = o.getLong("id"),
                nome = o.getString("nome"),
                nomeUsuario = o.getString("nomeUsuario"),
                email = o.getString("email"),
                salt = o.getString("salt"),
                hash = o.getString("hash")
            )
        }
    }

    private fun salvarContas(contas: List<Conta>) {
        val array = JSONArray()
        contas.forEach { c ->
            array.put(
                JSONObject()
                    .put("id", c.id)
                    .put("nome", c.nome)
                    .put("nomeUsuario", c.nomeUsuario)
                    .put("email", c.email)
                    .put("salt", c.salt)
                    .put("hash", c.hash)
            )
        }
        prefs().edit().putString(CHAVE_CONTAS, array.toString()).apply()
    }

    private fun gerarSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun gerarHash(senha: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest((salt + senha).toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }
}