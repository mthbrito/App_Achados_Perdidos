package br.edu.ifpb.app_achados_perdidos.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpb.app_achados_perdidos.R
import br.edu.ifpb.app_achados_perdidos.domain.model.Usuario
import br.edu.ifpb.app_achados_perdidos.ui.theme.AzulPrimario
import br.edu.ifpb.app_achados_perdidos.ui.theme.BordaSuave
import br.edu.ifpb.app_achados_perdidos.ui.theme.Perigo
import br.edu.ifpb.app_achados_perdidos.ui.theme.TextoPrincipal
import br.edu.ifpb.app_achados_perdidos.ui.theme.TextoSecundario

/** Título do app + "Olá, Nome" + avatar com menu (dados do usuário e botão Sair). */
@Composable
fun CabecalhoUsuario(
    usuario: Usuario?,
    onSair: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuAberto by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_titulo),
                color = TextoPrincipal,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            if (usuario != null) {
                Text(
                    text = stringResource(R.string.home_ola, usuario.nome.trim().substringBefore(' ')),
                    color = TextoSecundario,
                    fontSize = 16.sp
                )
            }
        }

        if (usuario != null) {
            Box {
                Surface(
                    onClick = { menuAberto = true },
                    shape = CircleShape,
                    color = AzulPrimario.copy(alpha = 0.12f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = usuario.nome.trim().firstOrNull()?.uppercase() ?: "?",
                            color = AzulPrimario,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = { menuAberto = false },
                    containerColor = Color.White
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(usuario.nome, color = TextoPrincipal, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("@${usuario.nomeUsuario}", color = TextoSecundario, fontSize = 14.sp)
                        Text(usuario.email, color = TextoSecundario, fontSize = 14.sp)
                    }
                    HorizontalDivider(color = BordaSuave)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.auth_sair),
                                color = Perigo,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        onClick = {
                            menuAberto = false
                            onSair()
                        }
                    )
                }
            }
        }
    }
}