package com.example.milsaboresapp.nav

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.milsaboresapp.ui.screens.*
import com.example.milsaboresapp.viewmodel.CartViewModel

object Routes {
    const val HOME = "home"
    const val PRODUCTS = "products"
    const val DETAIL = "detail"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val NOSOTROS = "nosotros"
    const val CONTACTO = "contacto"
    const val CART = "cart"
    const val QR = "qr"
    const val CHECKOUT = "checkout"
    const val RECEIPT = "receipt"
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val cartVM: CartViewModel = viewModel()

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onOpenLogin = { nav.navigate(Routes.LOGIN) },
                onOpenProducts = { nav.navigate(Routes.PRODUCTS) },
                onOpenContacto = { nav.navigate(Routes.CONTACTO) },
                onOpenNosotros = { nav.navigate(Routes.NOSOTROS) },
                onOpenCart = { nav.navigate(Routes.CART) },
                onLoggedOut = {
                    // 👇 AHORA, al cerrar sesión:
                    // 1) Limpias datos en UserDataStore (eso ya lo hace HomeScreen)
                    // 2) Vuelves al HOME como invitado
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onOpenProductDetail = { id -> nav.navigate("${Routes.DETAIL}/$id") },
                cartCount = cartVM.items.sumOf { it.qty }
            )
        }

        composable(Routes.PRODUCTS) {
            ProductsScreen(
                onBack = { nav.popBackStack() },
                onOpenCart = { nav.navigate(Routes.CART) },
                cartCount = cartVM.items.sumOf { it.qty },
                onProductClick = { p -> nav.navigate("${Routes.DETAIL}/${p.id}") }
            )
        }

        composable(
            route = "${Routes.DETAIL}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id") ?: return@composable

            ProductDetailScreen(
                productId = id,
                cartVM = cartVM,
                onBack = { nav.popBackStack() },
                onGoProducts = { nav.navigate(Routes.PRODUCTS) }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onBack = { nav.popBackStack() },
                onGoRegister = { nav.navigate(Routes.REGISTER) },
                onLoginOk = {
                    // Al loguearse, volvemos al HOME y limpiamos backstack
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onBack = { nav.popBackStack() },
                onRegistered = {
                    // Después de registrarse, volvemos a Login para que entre con su cuenta
                    nav.popBackStack() // vuelve a LOGIN
                }
            )
        }

        composable(Routes.NOSOTROS) {
            NosotrosScreen(onBack = { nav.popBackStack() })
        }

        composable(Routes.CONTACTO) {
            ContactoScreen(onBack = { nav.popBackStack() })
        }

        composable(Routes.CART) {
            CartScreen(
                cartVM = cartVM,
                onBack = { nav.popBackStack() },
                onScanQr = { nav.navigate(Routes.QR) },
                onCheckout = { nav.navigate(Routes.CHECKOUT) }
            )
        }

        composable(Routes.QR) {
            QRScannerScreen(
                onBack = { nav.popBackStack() },
                onCodeRead = { code ->
                    cartVM.applyDiscountFromQr(code)
                    nav.popBackStack()
                }
            )
        }

        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                cartVM = cartVM,
                onBack = { nav.popBackStack() },
                onOrderSuccess = { order ->
                    nav.navigate("${Routes.RECEIPT}/${order.id}/${order.total}")
                }
            )
        }

        composable(
            route = "${Routes.RECEIPT}/{orderId}/{total}",
            arguments = listOf(
                navArgument("orderId") { type = NavType.LongType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { entry ->
            val orderId = entry.arguments?.getLong("orderId") ?: 0L
            val total = entry.arguments?.getInt("total") ?: 0

            ReceiptScreen(
                orderId = orderId,
                total = total,
                onBackHome = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}
