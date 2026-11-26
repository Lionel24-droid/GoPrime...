package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.GoPrimeCatalogSeed
import com.example.data.model.OrderReview
import com.example.data.model.Product
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.CatalogFilterChipsShimmer
import com.example.ui.components.CategoryShowcaseShimmerGrid
import com.example.ui.components.EmptyCatalogCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.ProductCatalogShimmerGrid
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.UsdPriceText
import com.example.ui.components.formatCdf
import com.example.ui.components.formatUsd
import com.example.ui.components.rememberShimmerProgress
import com.example.ui.components.shimmerEffect
import com.example.ui.state.ActiveSpace
import com.example.ui.state.CatalogSortOption
import com.example.ui.state.GoPrimeViewModel
import com.example.ui.state.PriceRangeFilter
import com.example.ui.state.UiState
import com.example.ui.theme.PrimeNavy
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import java.util.Locale

@Composable
fun ClientCatalogScreen(
    categoriesState: UiState<List<Category>>,
    productsState: UiState<List<Product>>,
    cartState: UiState<List<CartItem>>,
    reviewsState: UiState<List<OrderReview>> = UiState.Success(emptyList()),
    userProfile: UserProfile?,
    viewModel: GoPrimeViewModel,
    onOpenCart: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var featuredOnly by rememberSaveable { mutableStateOf(false) }
    var inStockOnly by rememberSaveable { mutableStateOf(false) }
    var newArrivalsOnly by rememberSaveable { mutableStateOf(false) }
    var popularOnly by rememberSaveable { mutableStateOf(false) }
    var onSaleOnly by rememberSaveable { mutableStateOf(false) }
    var priceRange by rememberSaveable { mutableStateOf(PriceRangeFilter.ALL) }
    var sortOption by rememberSaveable { mutableStateOf(CatalogSortOption.FEATURED) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var priceMenuExpanded by remember { mutableStateOf(false) }
    var selectedProductId by rememberSaveable { mutableStateOf<String?>(null) }

    val allProducts = (productsState as? UiState.Success)?.data.orEmpty()
    val allReviews = (reviewsState as? UiState.Success)?.data.orEmpty()
    val dynamicCategories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val effectiveCategoryId = selectedCategoryId?.takeIf { id ->
        dynamicCategories.any { it.id == id }
    }
    val productCountsByCategory = remember(allProducts) {
        allProducts.groupingBy { it.categoryId }.eachCount()
    }

    val cartItems = (cartState as? UiState.Success)?.data.orEmpty()
    val cartQtyByProduct = remember(cartItems) { cartItems.associate { it.productId to it.quantity } }
    val cartTotalItems = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val cartTotalUsdCents = remember(cartItems) { cartItems.sumOf { it.lineTotalUsdCents } }
    val cartTotalCdf = remember(cartItems) { cartItems.sumOf { it.lineTotalCdf } }

    val selectedProduct = remember(selectedProductId, allProducts) {
        selectedProductId?.let { id -> allProducts.firstOrNull { it.id == id } }
    }

    if (selectedProduct != null) {
        val productReviews = remember(selectedProduct.id, allReviews) {
            allReviews.filter { selectedProduct.id in it.productIds }
        }
        val productCategory = remember(selectedProduct.categoryId, dynamicCategories) {
            dynamicCategories.firstOrNull { it.id == selectedProduct.categoryId }
        }
        ProductDetailScreen(
            product = selectedProduct,
            category = productCategory,
            currentCartQty = cartQtyByProduct[selectedProduct.id] ?: 0L,
            productReviews = productReviews,
            onBack = { selectedProductId = null },
            onUpdateCart = { qty ->
                viewModel.setCartQuantity(selectedProduct, qty)
            },
            onRemoveFromCart = {
                viewModel.removeFromCart(selectedProduct.id)
            },
            onDirectOrder = { qty ->
                viewModel.setCartQuantity(selectedProduct, qty)
                selectedProductId = null
                onOpenCart()
            }
        )
        return
    }

    if (effectiveCategoryId != null) {
        BackHandler {
            selectedCategoryId = null
        }
    }

    val hasAnyProductFilter = effectiveCategoryId != null ||
        featuredOnly ||
        inStockOnly ||
        newArrivalsOnly ||
        popularOnly ||
        onSaleOnly ||
        priceRange != PriceRangeFilter.ALL ||
        searchQuery.isNotBlank() ||
        sortOption != CatalogSortOption.FEATURED

    val showCategoryShowcaseGrid = effectiveCategoryId == null &&
        searchQuery.isBlank() &&
        !featuredOnly &&
        !inStockOnly &&
        !newArrivalsOnly &&
        !popularOnly &&
        !onSaleOnly &&
        priceRange == PriceRangeFilter.ALL &&
        dynamicCategories.isNotEmpty()

    val isCatalogLoading = categoriesState is UiState.Loading || productsState is UiState.Loading
    val shimmerProgress = if (isCatalogLoading) rememberShimmerProgress().value else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val productColumns = when {
                maxWidth >= 860.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }
            val categoryColumns = when {
                maxWidth >= 860.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("catalog_lazy_column"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = if (cartItems.isNotEmpty()) 104.dp else 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Banner GoPrime
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Catalogues Go Prime",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${dynamicCategories.size.coerceAtLeast(7)} univers produits • Prix en USD • Livraison rapide par quartier.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                                )
                                if (cartItems.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onOpenCart() }
                                            .testTag("banner_open_cart_button")
                                    ) {
                                        Text(
                                            text = "Panier ($cartTotalItems) • ${formatUsd(cartTotalUsdCents, includeCode = false)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            AsyncImage(
                                model = R.drawable.img_goprime_icon,
                                contentDescription = "Emblème GoPrime",
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(18.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Rechercher un produit dans les 7 catalogues...") },
                        placeholder = { Text("Smartphone, parfum, riz, sneakers...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Rechercher") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("catalog_search_clear")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Effacer la recherche")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_search_input")
                    )
                }

                // Category switcher chips & multi-filters
                when (categoriesState) {
                    is UiState.Success -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Fluid Category Switcher Bar
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.testTag("catalog_category_tabs")
                                ) {
                                    item {
                                        FilterChip(
                                            selected = effectiveCategoryId == null,
                                            onClick = { selectedCategoryId = null },
                                            label = {
                                                Text("7 Catégories (${allProducts.size})")
                                            },
                                            modifier = Modifier.testTag("filter_chip_all_categories")
                                        )
                                    }
                                    items(dynamicCategories, key = { it.id }) { cat ->
                                        val count = productCountsByCategory[cat.id] ?: 0
                                        FilterChip(
                                            selected = effectiveCategoryId == cat.id,
                                            onClick = {
                                                selectedCategoryId = if (effectiveCategoryId == cat.id) null else cat.id
                                            },
                                            label = {
                                                Text("${cat.name} ($count)")
                                            },
                                            modifier = Modifier.testTag("filter_chip_category_${cat.id}")
                                        )
                                    }
                                }

                                // Marketplace criteria filter pills
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.testTag("catalog_filter_bar")
                                ) {
                                    item {
                                        FilterChip(
                                            selected = inStockOnly,
                                            onClick = { inStockOnly = !inStockOnly },
                                            leadingIcon = {
                                                Icon(Icons.Filled.CheckCircle, null, Modifier.size(16.dp))
                                            },
                                            label = { Text("En stock") },
                                            modifier = Modifier.testTag("filter_chip_instock")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = popularOnly,
                                            onClick = { popularOnly = !popularOnly },
                                            leadingIcon = {
                                                Icon(Icons.AutoMirrored.Filled.TrendingUp, null, Modifier.size(16.dp))
                                            },
                                            label = { Text("Populaires") },
                                            modifier = Modifier.testTag("filter_chip_popular")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = newArrivalsOnly,
                                            onClick = { newArrivalsOnly = !newArrivalsOnly },
                                            leadingIcon = {
                                                Icon(Icons.Filled.NewReleases, null, Modifier.size(16.dp))
                                            },
                                            label = { Text("Nouveautés") },
                                            modifier = Modifier.testTag("filter_chip_new")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = onSaleOnly,
                                            onClick = { onSaleOnly = !onSaleOnly },
                                            leadingIcon = {
                                                Icon(Icons.Filled.LocalOffer, null, Modifier.size(16.dp))
                                            },
                                            label = { Text("Promotions") },
                                            modifier = Modifier.testTag("filter_chip_promo")
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = featuredOnly,
                                            onClick = { featuredOnly = !featuredOnly },
                                            leadingIcon = {
                                                Icon(Icons.Filled.Star, null, Modifier.size(16.dp))
                                            },
                                            label = { Text("Sélection Prime") },
                                            modifier = Modifier.testTag("filter_chip_featured")
                                        )
                                    }
                                }

                                // Sort & Price Range controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box {
                                            AssistChip(
                                                onClick = { sortMenuExpanded = true },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.Sort,
                                                        contentDescription = "Trier",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                label = { Text("Tri : ${sortOption.labelFr}") },
                                                modifier = Modifier.testTag("catalog_sort_chip")
                                            )
                                            DropdownMenu(
                                                expanded = sortMenuExpanded,
                                                onDismissRequest = { sortMenuExpanded = false }
                                            ) {
                                                CatalogSortOption.entries.forEach { option ->
                                                    DropdownMenuItem(
                                                        text = { Text(option.labelFr) },
                                                        trailingIcon = {
                                                            if (sortOption == option) {
                                                                Icon(Icons.Filled.Check, null, Modifier.size(16.dp))
                                                            }
                                                        },
                                                        onClick = {
                                                            sortOption = option
                                                            sortMenuExpanded = false
                                                        },
                                                        modifier = Modifier.testTag("sort_option_${option.name.lowercase()}")
                                                    )
                                                }
                                            }
                                        }

                                        Box {
                                            AssistChip(
                                                onClick = { priceMenuExpanded = true },
                                                label = { Text(priceRange.labelFr) },
                                                modifier = Modifier.testTag("catalog_price_filter_chip")
                                            )
                                            DropdownMenu(
                                                expanded = priceMenuExpanded,
                                                onDismissRequest = { priceMenuExpanded = false }
                                            ) {
                                                PriceRangeFilter.entries.forEach { range ->
                                                    DropdownMenuItem(
                                                        text = { Text(range.labelFr) },
                                                        trailingIcon = {
                                                            if (priceRange == range) {
                                                                Icon(Icons.Filled.Check, null, Modifier.size(16.dp))
                                                            }
                                                        },
                                                        onClick = {
                                                            priceRange = range
                                                            priceMenuExpanded = false
                                                        },
                                                        modifier = Modifier.testTag("price_option_${range.name.lowercase()}")
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (hasAnyProductFilter) {
                                        TextButton(
                                            onClick = {
                                                selectedCategoryId = null
                                                featuredOnly = false
                                                inStockOnly = false
                                                newArrivalsOnly = false
                                                popularOnly = false
                                                onSaleOnly = false
                                                priceRange = PriceRangeFilter.ALL
                                                searchQuery = ""
                                                sortOption = CatalogSortOption.FEATURED
                                            },
                                            modifier = Modifier.testTag("catalog_reset_filters")
                                        ) {
                                            Text("Réinitialiser")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is UiState.Error -> {
                        item { ErrorStateCard(categoriesState.message) }
                    }
                    UiState.Loading -> {
                        item {
                            CatalogFilterChipsShimmer(progress = shimmerProgress)
                        }
                        if (!hasAnyProductFilter) {
                            item {
                                CategoryShowcaseShimmerGrid(
                                    columns = categoryColumns,
                                    itemCount = categoryColumns * 2,
                                    progress = shimmerProgress
                                )
                            }
                        }
                    }
                }

                // 7 Visual Category Cards Showcase (Home mode)
                if (showCategoryShowcaseGrid) {
                    item {
                        SectionHeader(
                            title = "Nos ${dynamicCategories.size} Catalogues",
                            subtitle = "Sélectionnez un univers pour explorer ses produits"
                        )
                    }
                    val categoryRows = dynamicCategories.chunked(categoryColumns)
                    itemsIndexed(
                        items = categoryRows,
                        key = { _, row -> "cat_row_${row.joinToString("_") { it.id }}" }
                    ) { rowIdx, rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowCats.forEachIndexed { colIdx, cat ->
                                val ordinal = (rowIdx * categoryColumns) + colIdx + 1
                                val count = productCountsByCategory[cat.id] ?: 0
                                Box(modifier = Modifier.weight(1f)) {
                                    CategoryShowcaseCard(
                                        category = cat,
                                        ordinalNumber = ordinal,
                                        productCount = count,
                                        onClick = { selectedCategoryId = cat.id }
                                    )
                                }
                            }
                            repeat(categoryColumns - rowCats.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Selected Category Spotlight Header
                val activeCat = dynamicCategories.firstOrNull { it.id == effectiveCategoryId }
                if (activeCat != null) {
                    item {
                        SelectedCategoryBannerCard(
                            category = activeCat,
                            productCount = productCountsByCategory[activeCat.id] ?: 0,
                            onBackToAll = { selectedCategoryId = null }
                        )
                    }
                }

                // Product Grid Section
                when (productsState) {
                    UiState.Loading -> {
                        item {
                            ProductCatalogShimmerGrid(
                                columns = productColumns,
                                itemCount = productColumns * 2,
                                progress = shimmerProgress
                            )
                        }
                    }
                    is UiState.Error -> {
                        item { ErrorStateCard(productsState.message) }
                    }
                    is UiState.Success -> {
                        val filtered = GoPrimeViewModel.filterAndSortProducts(
                            products = productsState.data,
                            selectedCategoryId = effectiveCategoryId,
                            featuredOnly = featuredOnly,
                            searchQuery = searchQuery,
                            sortOption = sortOption,
                            inStockOnly = inStockOnly,
                            newArrivalsOnly = newArrivalsOnly,
                            popularOnly = popularOnly,
                            onSaleOnly = onSaleOnly,
                            priceRange = priceRange
                        )

                        if (filtered.isEmpty()) {
                            item {
                                val isAdmin = userProfile?.parsedRole == UserRole.ADMIN
                                val isCatalogEmpty = productsState.data.isEmpty()
                                EmptyCatalogCard(
                                    title = if (isCatalogEmpty) "Catalogues prêts à initialiser" else "Aucun produit trouvé",
                                    subtitle = if (isCatalogEmpty) {
                                        "Les 7 catalogues Go Prime peuvent être initialisés en un clic ou gérés depuis l'espace Administrateur."
                                    } else {
                                        "Aucun article ne correspond aux critères ou à la recherche actuelle."
                                    },
                                    actionLabel = when {
                                        isAdmin && isCatalogEmpty -> "Charger les 7 catalogues"
                                        !isCatalogEmpty -> "Réinitialiser les filtres"
                                        else -> null
                                    },
                                    onAction = when {
                                        isAdmin && isCatalogEmpty -> {
                                            { viewModel.seedDefaultSevenCatalogs() }
                                        }
                                        !isCatalogEmpty -> {
                                            {
                                                selectedCategoryId = null
                                                featuredOnly = false
                                                inStockOnly = false
                                                newArrivalsOnly = false
                                                popularOnly = false
                                                onSaleOnly = false
                                                priceRange = PriceRangeFilter.ALL
                                                searchQuery = ""
                                                sortOption = CatalogSortOption.FEATURED
                                            }
                                        }
                                        else -> null
                                    }
                                )
                            }
                        } else {
                            item {
                                SectionHeader(
                                    title = if (activeCat != null) {
                                        "Articles ${activeCat.name} (${filtered.size})"
                                    } else {
                                        "Tous les produits (${filtered.size})"
                                    },
                                    subtitle = "Prix en dollars américains (USD) • Touchez un article pour galerie & détails"
                                )
                            }

                            val productRows = filtered.chunked(productColumns)
                            items(
                                items = productRows,
                                key = { row -> row.joinToString("_") { it.id } }
                            ) { rowProducts ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowProducts.forEach { product ->
                                        val qtyInCart = cartQtyByProduct[product.id] ?: 0L
                                        val (avgRating, ratingCount) = remember(product.id, allReviews) {
                                            GoPrimeViewModel.summarizeProductReviews(product.id, allReviews)
                                        }
                                        val prodCategory = dynamicCategories.firstOrNull { it.id == product.categoryId }
                                        Box(modifier = Modifier.weight(1f)) {
                                            MarketplaceProductCard(
                                                product = product,
                                                category = prodCategory,
                                                qtyInCart = qtyInCart,
                                                averageRating = avgRating,
                                                reviewCount = ratingCount,
                                                onClick = { selectedProductId = product.id },
                                                onQuickAdd = {
                                                    viewModel.addToCart(product, delta = 1L, existingQty = qtyInCart)
                                                },
                                                onQuickDecrement = {
                                                    viewModel.setCartQuantity(product, qtyInCart - 1L)
                                                }
                                            )
                                        }
                                    }
                                    repeat(productColumns - rowProducts.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Floating Cart & Direct Order Bar
        AnimatedVisibility(
            visible = cartItems.isNotEmpty(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 8.dp,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_floating_cart_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondary
                        ) {
                            Box(
                                modifier = Modifier.padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "$cartTotalItems article(s) • ${formatUsd(cartTotalUsdCents, includeCode = true)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "≈ ${formatCdf(cartTotalCdf)} • Prêt à commander",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onOpenCart,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("floating_cart_order_button")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Commander", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryShowcaseCard(
    category: Category,
    ordinalNumber: Int,
    productCount: Int,
    onClick: () -> Unit
) {
    val drawableRes = remember(category.id, category.name, category.slug) {
        GoPrimeCatalogSeed.resolveCategoryDrawableRes(category)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("category_showcase_card_${category.id}"),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.12f)
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = category.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            if (category.imageUrl.isNotBlank()) {
                var isRemoteLoading by remember(category.imageUrl) { mutableStateOf(true) }
                AsyncImage(
                    model = category.imageUrl,
                    contentDescription = category.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onLoading = { isRemoteLoading = true },
                    onSuccess = { isRemoteLoading = false },
                    onError = { isRemoteLoading = false }
                )
                if (isRemoteLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shimmerEffect(RoundedCornerShape(0.dp))
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.12f),
                                PrimeNavy.copy(alpha = 0.55f),
                                PrimeNavy.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = String.format(Locale.US, "%02d", ordinalNumber),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = "$productCount art.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = category.tagline.ifBlank { category.description }
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedCategoryBannerCard(
    category: Category,
    productCount: Int,
    onBackToAll: () -> Unit
) {
    val drawableRes = remember(category.id, category.name, category.slug) {
        GoPrimeCatalogSeed.resolveCategoryDrawableRes(category)
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = category.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            if (category.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = category.imageUrl,
                    contentDescription = category.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PrimeNavy.copy(alpha = 0.92f),
                                PrimeNavy.copy(alpha = 0.68f),
                                PrimeNavy.copy(alpha = 0.32f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onBackToAll() }
                        .testTag("category_back_to_overview")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour aux 7 catégories",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "7 Catégories",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${category.name} ($productCount)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (category.description.isNotBlank()) {
                        Text(
                            text = category.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketplaceProductCard(
    product: Product,
    category: Category?,
    qtyInCart: Long,
    averageRating: Double = 0.0,
    reviewCount: Int = 0,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit,
    onQuickDecrement: () -> Unit
) {
    val fallbackDrawable = remember(product.categoryId, product.categoryName, category) {
        if (category != null) {
            GoPrimeCatalogSeed.resolveCategoryDrawableRes(category)
        } else {
            GoPrimeCatalogSeed.resolveCategoryDrawableRes(
                categoryId = product.categoryId,
                categoryName = product.categoryName
            )
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = fallbackDrawable),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.14f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.22f)
                                )
                            )
                        )
                )
                if (product.imageUrl.isNotBlank()) {
                    var isRemoteImageLoading by remember(product.imageUrl) { mutableStateOf(true) }
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onLoading = { isRemoteImageLoading = true },
                        onSuccess = { isRemoteImageLoading = false },
                        onError = { isRemoteImageLoading = false }
                    )
                    if (isRemoteImageLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .shimmerEffect(RoundedCornerShape(0.dp))
                        )
                    }
                }

                // Top-left status badges (Nouveau / Populaire)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (product.newArrival) {
                        StatusPill(
                            text = "Nouveau",
                            containerColor = StatusInfo,
                            contentColor = Color.White
                        )
                    } else if (product.popular) {
                        StatusPill(
                            text = "Populaire",
                            containerColor = StatusWarning,
                            contentColor = Color.White
                        )
                    }
                }

                // Top-right Promotion badge
                if (product.onSale) {
                    val discount = product.discountPercent
                    StatusPill(
                        text = if (discount > 0) "-$discount%" else "Promotion",
                        containerColor = StatusDanger,
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }

                // Bottom-left category chip
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = product.categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = product.effectiveShortDescription.ifBlank { "Article certifié Go Prime" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                UsdPriceText(
                    usdCents = product.effectivePriceUsdCents,
                    compareAtUsdCents = if (product.onSale) product.compareAtPriceUsdCents else 0L,
                    includeCode = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (product.stock > 0L) "En stock (${product.stock})" else "Rupture de stock",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.stock > 0L) StatusSuccess else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (reviewCount > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Note produit",
                                tint = StatusWarning,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", averageRating),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                if (qtyInCart > 0L) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onQuickDecrement,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (qtyInCart <= 1L) Icons.Filled.DeleteOutline else Icons.Filled.Remove,
                                    contentDescription = "Retirer 1",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = "$qtyInCart",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            IconButton(
                                onClick = onQuickAdd,
                                enabled = product.stock > qtyInCart,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("add_to_cart_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Ajouter 1",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onQuickAdd,
                        enabled = product.stock > 0L,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("add_to_cart_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (product.stock > 0L) "Ajouter au panier" else "Épuisé",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
