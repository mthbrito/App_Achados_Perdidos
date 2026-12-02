package br.edu.ifpb.app_achados_perdidos.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpb.app_achados_perdidos.R
import br.edu.ifpb.app_achados_perdidos.data.repository.ErroAuth
import br.edu.ifpb.app_achados_perdidos.ui.theme.AzulPrimario
import br.edu.ifpb.app_achados_perdidos.ui.theme.Borda
import br.edu.ifpb.app_achados_perdidos.ui.theme.TextoPrincipal

/** Converte o erro do repositório no texto (string resource) exibido na tela. */
fun ErroAuth.mensagem(): Int = when (this) {
    ErroAuth.CREDENCIAIS_INVALIDAS -> R.string.auth_erro_credenciais
    ErroAuth.EMAIL_EM_USO -> R.string.auth_erro_email_em_uso
    ErroAuth.USUARIO_EM_USO -> R.string.auth_erro_usuario_em_uso
    ErroAuth.SEM_CONEXAO -> R.string.auth_erro_sem_conexao
    ErroAuth.DESCONHECIDO -> R.string.auth_erro_desconhecido
}

@Composable
fun LogoApp(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(AzulPrimario),
        contentAlignment = Alignment.Center
    ) {
        Text("A&P", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

/** Campo com o rótulo em cima (mesmo visual do formulário). Se [ehSenha], tem "Mostrar/Ocultar". */
@Composable
fun CampoAuth(
    rotulo: String,
    valor: String,
    onValorChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    erro: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    capitalizacao: KeyboardCapitalization = KeyboardCapitalization.None,
    ehSenha: Boolean = false,
    acaoIme: ImeAction = ImeAction.Next,
    aoConcluir: (() -> Unit)? = null
) {
    var visivel by remember { mutableStateOf(false) }

    Column(modifier) {
        Text(rotulo, color = TextoPrincipal, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onValorChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = erro != null,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorContainerColor = Color.White,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Borda
            ),
            visualTransformation = if (ehSenha && !visivel) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                capitalization = capitalizacao,
                keyboardType = if (ehSenha) KeyboardType.Password else teclado,
                imeAction = acaoIme
            ),
            keyboardActions = KeyboardActions(onDone = { aoConcluir?.invoke() }),
            trailingIcon = if (ehSenha) {
                {
                    Text(
                        text = stringResource(if (visivel) R.string.auth_ocultar else R.string.auth_mostrar),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { visivel = !visivel }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else null,
            supportingText = if (erro != null) {
                { Text(erro) }
            } else null
        )
    }
}