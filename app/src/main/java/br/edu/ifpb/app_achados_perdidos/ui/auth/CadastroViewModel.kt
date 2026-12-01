package br.edu.ifpb.app_achados_perdidos.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpb.app_achados_perdidos.R
import br.edu.ifpb.app_achados_perdidos.data.repository.AuthException
import br.edu.ifpb.app_achados_perdidos.data.repository.AuthRepository
import br.edu.ifpb.app_achados_perdidos.data.repository.ErroAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val REGEX_USUARIO = Regex("^[A-Za-z0-9._]{3,20}$")
private const val TAMANHO_MIN_SENHA = 6

data class CadastroUiState(
    val nome: String = "",
    val nomeUsuario: String = "",
    val email: String = "",
    val senha: String = "",
    val confirmarSenha: String = "",
    val carregando: Boolean = false,
    // Erros: ids de string resource (null = sem erro)
    val erroNome: Int? = null,
    val erroUsuario: Int? = null,
    val erroEmail: Int? = null,
    val erroSenha: Int? = null,
    val erroConfirmar: Int? = null,
    val erroGeral: Int? = null
)

class CadastroViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CadastroUiState())
    val uiState: StateFlow<CadastroUiState> = _uiState.asStateFlow()

    fun onNomeChange(v: String) = _uiState.update { it.copy(nome = v, erroNome = null) }
    fun onUsuarioChange(v: String) = _uiState.update { it.copy(nomeUsuario = v, erroUsuario = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, erroEmail = null) }
    fun onSenhaChange(v: String) = _uiState.update { it.copy(senha = v, erroSenha = null, erroConfirmar = null) }
    fun onConfirmarChange(v: String) = _uiState.update { it.copy(confirmarSenha = v, erroConfirmar = null) }

    fun cadastrar(aoCadastrar: () -> Unit) {
        val s = _uiState.value
        if (s.carregando) return

        val erroNome = if (s.nome.isBlank()) R.string.auth_obrigatorio else null
        val erroUsuario = when {
            s.nomeUsuario.isBlank() -> R.string.auth_obrigatorio
            !REGEX_USUARIO.matches(s.nomeUsuario.trim()) -> R.string.auth_erro_usuario_invalido
            else -> null
        }
        val erroEmail = when {
            s.email.isBlank() -> R.string.auth_obrigatorio
            !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches() -> R.string.auth_erro_email_invalido
            else -> null
        }
        val erroSenha = when {
            s.senha.isEmpty() -> R.string.auth_obrigatorio
            s.senha.length < TAMANHO_MIN_SENHA -> R.string.auth_erro_senha_curta
            else -> null
        }
        val erroConfirmar = when {
            s.confirmarSenha.isEmpty() -> R.string.auth_obrigatorio
            s.confirmarSenha != s.senha -> R.string.auth_erro_senha_diferente
            else -> null
        }

        if (listOf(erroNome, erroUsuario, erroEmail, erroSenha, erroConfirmar).any { it != null }) {
            _uiState.update {
                it.copy(
                    erroNome = erroNome,
                    erroUsuario = erroUsuario,
                    erroEmail = erroEmail,
                    erroSenha = erroSenha,
                    erroConfirmar = erroConfirmar
                )
            }
            return
        }

        _uiState.update { it.copy(carregando = true, erroGeral = null) }
        viewModelScope.launch {
            try {
                AuthRepository.cadastrar(s.nome, s.nomeUsuario, s.email, s.senha)
                aoCadastrar()
            } catch (e: AuthException) {
                _uiState.update {
                    when (e.erro) {
                        ErroAuth.EMAIL_EM_USO -> it.copy(carregando = false, erroEmail = e.erro.mensagem())
                        ErroAuth.USUARIO_EM_USO -> it.copy(carregando = false, erroUsuario = e.erro.mensagem())
                        else -> it.copy(carregando = false, erroGeral = e.erro.mensagem())
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(carregando = false, erroGeral = R.string.auth_erro_desconhecido) }
            }
        }
    }
}