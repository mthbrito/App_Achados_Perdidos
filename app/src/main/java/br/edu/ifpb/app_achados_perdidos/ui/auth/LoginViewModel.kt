package br.edu.ifpb.app_achados_perdidos.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpb.app_achados_perdidos.R
import br.edu.ifpb.app_achados_perdidos.data.repository.AuthException
import br.edu.ifpb.app_achados_perdidos.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val login: String = "",
    val senha: String = "",
    val carregando: Boolean = false,
    val erroLogin: Int? = null,   // string resource
    val erroSenha: Int? = null,
    val erroGeral: Int? = null
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onLoginChange(v: String) = _uiState.update { it.copy(login = v, erroLogin = null, erroGeral = null) }
    fun onSenhaChange(v: String) = _uiState.update { it.copy(senha = v, erroSenha = null, erroGeral = null) }

    fun entrar(aoEntrar: () -> Unit) {
        val s = _uiState.value
        if (s.carregando) return // evita toque duplo

        val loginVazio = s.login.isBlank()
        val senhaVazia = s.senha.isEmpty()
        if (loginVazio || senhaVazia) {
            _uiState.update {
                it.copy(
                    erroLogin = if (loginVazio) R.string.auth_obrigatorio else null,
                    erroSenha = if (senhaVazia) R.string.auth_obrigatorio else null
                )
            }
            return
        }

        _uiState.update { it.copy(carregando = true, erroGeral = null) }
        viewModelScope.launch {
            try {
                AuthRepository.entrar(s.login, s.senha)
                aoEntrar()
            } catch (e: AuthException) {
                _uiState.update { it.copy(carregando = false, erroGeral = e.erro.mensagem()) }
            } catch (e: Exception) {
                _uiState.update { it.copy(carregando = false, erroGeral = R.string.auth_erro_desconhecido) }
            }
        }
    }
}