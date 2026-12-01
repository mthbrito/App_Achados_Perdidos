package br.edu.ifpb.app_achados_perdidos.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardCapitalization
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
fun CadastroScreen(
    onVoltar: () -> Unit,
    onCadastrado: () -> Unit,
    viewModel: CadastroViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(color = Color.White) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(64.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onVoltar) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_voltar)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.auth_cadastro_titulo),
                            color = TextoPrincipal,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = BordaSuave)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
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
                        rotulo = stringResource(R.string.cadastro_nome),
                        valor = estado.nome,
                        onValorChange = viewModel::onNomeChange,
                        erro = estado.erroNome?.let { stringResource(it) },
                        capitalizacao = KeyboardCapitalization.Words
                    )
                    CampoAuth(
                        rotulo = stringResource(R.string.cadastro_usuario),
                        valor = estado.nomeUsuario,
                        onValorChange = viewModel::onUsuarioChange,
                        erro = estado.erroUsuario?.let { stringResource(it) }
                    )
                    CampoAuth(
                        rotulo = stringResource(R.string.cadastro_email),
                        valor = estado.email,
                        onValorChange = viewModel::onEmailChange,
                        erro = estado.erroEmail?.let { stringResource(it) },
                        teclado = KeyboardType.Email
                    )
                    CampoAuth(
                        rotulo = stringResource(R.string.auth_senha),
                        valor = estado.senha,
                        onValorChange = viewModel::onSenhaChange,
                        erro = estado.erroSenha?.let { stringResource(it) },
                        ehSenha = true
                    )
                    CampoAuth(
                        rotulo = stringResource(R.string.cadastro_confirmar),
                        valor = estado.confirmarSenha,
                        onValorChange = viewModel::onConfirmarChange,
                        erro = estado.erroConfirmar?.let { stringResource(it) },
                        ehSenha = true,
                        acaoIme = ImeAction.Done,
                        aoConcluir = { viewModel.cadastrar(onCadastrado) }
                    )

                    estado.erroGeral?.let { mensagem ->
                        Text(text = stringResource(mensagem), color = Perigo, fontSize = 15.sp)
                    }

                    BotaoPrimario(
                        texto = stringResource(
                            if (estado.carregando) R.string.auth_criando else R.string.auth_criar_conta
                        ),
                        onClick = { viewModel.cadastrar(onCadastrado) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.auth_ja_tem_conta),
                    color = TextoSecundario,
                    fontSize = 16.sp
                )
                TextButton(onClick = onVoltar) {
                    Text(
                        text = stringResource(R.string.auth_entrar),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}