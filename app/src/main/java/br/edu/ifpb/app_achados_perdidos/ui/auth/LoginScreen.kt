package br.edu.ifpb.app_achados_perdidos.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifpb.app_achados_perdidos.R
import br.edu.ifpb.app_achados_perdidos.ui.components.BotaoPrimario
import br.edu.ifpb.app_achados_perdidos.ui.theme.BordaSuave
import br.edu.ifpb.app_achados_perdidos.ui.theme.Perigo
import br.edu.ifpb.app_achados_perdidos.ui.theme.TextoPrincipal
import br.edu.ifpb.app_achados_perdidos.ui.theme.TextoSecundario

@Composable
fun LoginScreen(
    onEntrou: () -> Unit,
    onCriarConta: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 56.dp, bottom = 24.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoApp()
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.home_titulo),
            color = TextoPrincipal,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.auth_subtitulo_login),
            color = TextoSecundario,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BordaSuave)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CampoAuth(
                    rotulo = stringResource(R.string.auth_login_rotulo),
                    valor = estado.login,
                    onValorChange = viewModel::onLoginChange,
                    erro = estado.erroLogin?.let { stringResource(it) },
                    teclado = KeyboardType.Email
                )
                CampoAuth(
                    rotulo = stringResource(R.string.auth_senha),
                    valor = estado.senha,
                    onValorChange = viewModel::onSenhaChange,
                    erro = estado.erroSenha?.let { stringResource(it) },
                    ehSenha = true,
                    acaoIme = ImeAction.Done,
                    aoConcluir = { viewModel.entrar(onEntrou) }
                )

                estado.erroGeral?.let { mensagem ->
                    Text(text = stringResource(mensagem), color = Perigo, fontSize = 15.sp)
                }

                BotaoPrimario(
                    texto = stringResource(if (estado.carregando) R.string.auth_entrando else R.string.auth_entrar),
                    onClick = { viewModel.entrar(onEntrou) }
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.auth_sem_conta),
                color = TextoSecundario,
                fontSize = 16.sp
            )
            TextButton(onClick = onCriarConta) {
                Text(
                    text = stringResource(R.string.auth_criar_conta),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}