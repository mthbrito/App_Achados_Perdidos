package br.edu.ifpb.app_achados_perdidos.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.ifpb.app_achados_perdidos.data.repository.AuthRepository
import br.edu.ifpb.app_achados_perdidos.ui.auth.CadastroScreen
import br.edu.ifpb.app_achados_perdidos.ui.auth.LoginScreen
import br.edu.ifpb.app_achados_perdidos.ui.detalhes.DetalhesScreen
import br.edu.ifpb.app_achados_perdidos.ui.formulario.FormularioScreen
import br.edu.ifpb.app_achados_perdidos.ui.home.HomeScreen
import coil.imageLoader
import kotlin.concurrent.thread

object Rotas {
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val HOME = "home"
    const val DETALHES = "detalhes/{itemId}"
    const val FORMULARIO = "formulario?itemId={itemId}"

    fun detalhes(id: Long) = "detalhes/$id"

    // Sem id = novo item; com id = edição.
    fun formulario(id: Long? = null) = if (id == null) "formulario" else "formulario?itemId=$id"
}

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    // Abre direto na Home só se houver sessão salva; caso contrário, sempre começa no login.
    val destinoInicial = remember { if (AuthRepository.estaLogado()) Rotas.HOME else Rotas.LOGIN }
    val usuario by AuthRepository.usuarioAtual.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = destinoInicial) {

        composable(Rotas.LOGIN) {
            LoginScreen(
                onEntrou = {
                    navController.navigate(Rotas.HOME) {
                        popUpTo(Rotas.LOGIN) { inclusive = true }
                    }
                },
                onCriarConta = { navController.navigate(Rotas.CADASTRO) }
            )
        }

        composable(Rotas.CADASTRO) {
            CadastroScreen(
                onVoltar = { navController.popBackStack() },
                onCadastrado = {
                    navController.navigate(Rotas.HOME) {
                        popUpTo(Rotas.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Rotas.HOME) {
            val context = LocalContext.current

            HomeScreen(
                onItemClick = { id -> navController.navigate(Rotas.detalhes(id)) },
                onNovoItem = { navController.navigate(Rotas.formulario()) },
                usuario = usuario,
                onSair = {
                    // Fotos são protegidas por login: não ficam em cache depois de sair.
                    context.imageLoader.memoryCache?.clear()
                    thread { context.imageLoader.diskCache?.clear() }

                    // Volta ao login e limpa a pilha: o botão "voltar" não retorna à Home.
                    navController.navigate(Rotas.LOGIN) {
                        popUpTo(Rotas.HOME) { inclusive = true }
                    }
                    AuthRepository.sair()
                }
            )
        }

        composable(
            route = Rotas.DETALHES,
            arguments = listOf(navArgument("itemId") { type = NavType.LongType })
        ) {
            DetalhesScreen(
                onVoltar = { navController.popBackStack() },
                onEditar = { id -> navController.navigate(Rotas.formulario(id)) }
            )
        }

        composable(
            route = Rotas.FORMULARIO,
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            FormularioScreen(onVoltar = { navController.popBackStack() })
        }
    }
}