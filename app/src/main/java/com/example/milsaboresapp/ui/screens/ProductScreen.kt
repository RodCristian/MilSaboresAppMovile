// ui/screens/ProductsScreen.kt
package com.example.milsaboresapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.milsaboresapp.domain.model.Product
import com.example.milsaboresapp.ui.components.ProductCard
import com.example.milsaboresapp.viewmodel.ProductsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    cartCount: Int,
    onProductClick: (Product) -> Unit
) {
    val vm: ProductsViewModel = viewModel()
    val state = vm.uiState

    var search by remember { mutableStateOf("") }

    // Cargar productos al entrar a la pantalla
    LaunchedEffect(Unit) {
        vm.loadProducts()
    }

    // Filtrar según el texto de búsqueda
    val filtered = remember(state.products, search) {
        if (search.isBlank()) state.products
        else state.products.filter {
            it.name.contains(search, ignoreCase = true) ||
                    it.description.contains(search, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Productos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // Icono carrito con contador
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge { Text(cartCount.toString()) }
                            }
                        }
                    ) {
                        IconButton(onClick = onOpenCart) {
                            Icon(
                                Icons.Filled.ShoppingCart,
                                contentDescription = "Carrito"
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            // Estado de carga / error
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
            }

            // Barra de búsqueda
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Buscar productos") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true
            )

            // Grilla de productos
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(filtered) { product ->
                    ProductCard(
                        product = product,
                        onOpen = { onProductClick(product) }
                    )
                }
            }
        }
    }
}
