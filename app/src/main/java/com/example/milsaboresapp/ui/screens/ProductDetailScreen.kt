package com.example.milsaboresapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import coil.compose.AsyncImage
import com.example.milsaboresapp.R
import com.example.milsaboresapp.data.ProductRepository
import com.example.milsaboresapp.domain.model.Product
import com.example.milsaboresapp.viewmodel.CartViewModel
import kotlinx.coroutines.launch

private val BrownRed = Color(0xFF8D3A2E)
private val SoftCream = Color(0xFFFFF8E7)
private val SoftBorder = Color(0xFFFFE0CC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    cartVM: CartViewModel,
    onBack: () -> Unit,
    onGoProducts: () -> Unit
) {
    val repo = remember { ProductRepository() }
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var quantity by remember { mutableStateOf(1) }
    val scope = rememberCoroutineScope()

    // Cargar producto desde el backend
    LaunchedEffect(productId) {
        isLoading = true
        error = null
        try {
            val list = repo.getAllProducts()
            product = list.firstOrNull { it.id == productId }
            if (product == null) {
                error = "Producto no encontrado"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            error = "Error al cargar el producto"
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del producto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Fondo con imagen + degradado para que no distraiga tanto
            Image(
                painter = painterResource(R.drawable.fondo),
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.7f),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xAAFFFFFF),
                                Color(0xAAFFF3E0)
                            )
                        )
                    )
            )

            when {
                isLoading -> {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftCream,
                            tonalElevation = 4.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Ups...",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BrownRed
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(text = error ?: "Error desconocido")
                            }
                        }
                    }
                }

                product != null -> {
                    val p = product!!

                    // Contenedor principal tipo "tarjeta grande"
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = SoftCream,
                            tonalElevation = 6.dp,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            ) {
                                // Imagen del producto
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    tonalElevation = 3.dp,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                ) {
                                    AsyncImage(
                                        model = p.imageUrl,
                                        contentDescription = p.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(Modifier.height(16.dp))

                                // Nombre + categoría
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = p.name,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = BrownRed
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${p.price} CLP",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = BrownRed
                                        )

                                        Spacer(Modifier.width(12.dp))

                                        if (p.category.isNotBlank()) {
                                            AssistChip(
                                                onClick = {},
                                                label = { Text(p.category) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    containerColor = Color(0xFFFFE0CC),
                                                    labelColor = BrownRed
                                                )
                                            )

                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                // Descripción con scroll si es muy larga
                                if (p.description.isNotBlank()) {
                                    Text(
                                        text = "Descripción",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = BrownRed
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f, fill = false)
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        Text(
                                            text = p.description,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Zona inferior: cantidad + botón agregar
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.9f),
                            tonalElevation = 4.dp,
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                // Selector de cantidad más limpio
                                Column {
                                    Text(
                                        text = "Cantidad",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                if (quantity > 1) quantity--
                                            },
                                            modifier = Modifier.size(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("-", fontWeight = FontWeight.Bold)
                                        }

                                        Text(
                                            text = quantity.toString(),
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        OutlinedButton(
                                            onClick = { quantity++ },
                                            modifier = Modifier.size(32.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("+", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            // usar directamente la función que ya tenías (product, qty)
                                            cartVM.add(p, quantity)
                                            onGoProducts()
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .height(48.dp)
                                ) {
                                    Text("Agregar al carrito")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
