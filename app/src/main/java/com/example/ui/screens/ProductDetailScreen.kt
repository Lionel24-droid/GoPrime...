package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Category
import com.example.data.model.GoPrimeCatalogSeed
import com.example.data.model.OrderReview
import com.example.data.model.Product
import com.example.ui.components.StarRatingBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCdf
import com.example.ui.components.formatUsd
import com.example.ui.components.shimmerEffect
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimeNavy
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import kotlinx.coroutines.launch
import java.util.Locale

private sealed interface GallerySlide {
    data class RemoteUrl(val url: String) : GallerySlide
    data class StudioPreview(val drawableRes: Int, val caption: String) : GallerySlide
}

@Composable
fun ProductDetailScreen(
    product: Product,
    category: Category?,
    currentCartQty: Long,
    productReviews: List<OrderReview>,
    onBack: () -> Unit,
    onUpdateCart: (Long) -> Unit,
    onRemoveFromCart: () -> Unit,
    onDirectOrder: (Long) -> Unit
) {
    BackHandler { onBack() }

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

    val slides = remember(product.id, product.imageUrl, product.galleryImageUrls, fallbackDrawable) {
        val urls = buildList {
            if (product.imageUrl.isNotBlank()) add(product.imageUrl.trim())
            product.galleryImageUrls.forEach { url ->
                val clean = url.trim()
                if (clean.isNotBlank() && clean !in this) add(clean)
            }
        }
        if (urls.isNotEmpty()) {
            urls.map { GallerySlide.RemoteUrl(it) }
        } else {
            listOf(
                GallerySlide.StudioPreview(fallbackDrawable, product.categoryName),
                GallerySlide.StudioPreview(fallbackDrawable, "Qualité certifiée Go Prime")
            )
        }
    }

    var quantity by remember(product.id, currentCartQty) {
        mutableLongStateOf(if (currentCartQty > 0L) currentCartQty else 1L)
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    val avgRating = remember(productReviews) {
        if (productReviews.isEmpty()) 0.0 else productReviews.map { it.productRating }.average()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top navigation bar
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("product_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour au catalogue"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (currentCartQty > 0L) {
                    StatusPill(
                        text = "$currentCartQty au panier",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProductGallerySection(
                            slides = slides,
                            fallbackDrawable = fallbackDrawable,
                            product = product,
                            pagerState = pagerState,
                            onSelectPage = { idx ->
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProductDetailsBody(
                            product = product,
                            quantity = quantity,
                            currentCartQty = currentCartQty,
                            avgRating = avgRating,
                            productReviews = productReviews,
                            onQuantityChange = { quantity = it },
                            onUpdateCart = { onUpdateCart(quantity) },
                            onRemoveFromCart = onRemoveFromCart,
                            onDirectOrder = { onDirectOrder(quantity) }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProductGallerySection(
                        slides = slides,
                        fallbackDrawable = fallbackDrawable,
                        product = product,
                        pagerState = pagerState,
                        onSelectPage = { idx ->
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                    )
                    ProductDetailsBody(
                        product = product,
                        quantity = quantity,
                        currentCartQty = currentCartQty,
                        avgRating = avgRating,
                        productReviews = productReviews,
                        onQuantityChange = { quantity = it },
                        onUpdateCart = { onUpdateCart(quantity) },
                        onRemoveFromCart = onRemoveFromCart,
                        onDirectOrder = { onDirectOrder(quantity) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductGallerySection(
    slides: List<GallerySlide>,
    fallbackDrawable: Int,
    product: Product,
    pagerState: androidx.compose.foundation.pager.PagerState,
    onSelectPage: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.2f)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (val slide = slides[page]) {
                    is GallerySlide.RemoteUrl -> {
                        var isSlideLoading by remember(slide.url) { mutableStateOf(true) }
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = fallbackDrawable),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            AsyncImage(
                                model = slide.url,
                                contentDescription = "${product.name} image ${page + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                onLoading = { isSlideLoading = true },
                                onSuccess = { isSlideLoading = false },
                                onError = { isSlideLoading = false }
                            )
                            if (isSlideLoading) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .shimmerEffect(RoundedCornerShape(0.dp))
                                )
                            }
                        }
                    }
                    is GallerySlide.StudioPreview -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = slide.drawableRes),
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                PrimeNavy.copy(alpha = if (page == 0) 0.52f else 0.72f)
                                            )
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = slide.caption,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Product badges on gallery
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (product.newArrival) {
                    StatusPill(
                        text = "Nouveau",
                        containerColor = StatusInfo,
                        contentColor = Color.White
                    )
                }
                if (product.popular) {
                    StatusPill(
                        text = "Populaire",
                        containerColor = StatusWarning,
                        contentColor = Color.White
                    )
                }
                if (product.onSale) {
                    val discount = product.discountPercent
                    StatusPill(
                        text = if (discount > 0) "Promo -$discount%" else "Promotion",
                        containerColor = StatusDanger,
                        contentColor = Color.White
                    )
                }
            }

            if (slides.size > 1) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1}/${slides.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    if (slides.size > 1) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            itemsIndexed(slides) { index, slide ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectPage(index) }
                ) {
                    when (slide) {
                        is GallerySlide.RemoteUrl -> {
                            Image(
                                painter = painterResource(id = fallbackDrawable),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            AsyncImage(
                                model = slide.url,
                                contentDescription = "Miniature ${index + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        is GallerySlide.StudioPreview -> {
                            Image(
                                painter = painterResource(id = slide.drawableRes),
                                contentDescription = "Aperçu ${index + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailsBody(
    product: Product,
    quantity: Long,
    currentCartQty: Long,
    avgRating: Double,
    productReviews: List<OrderReview>,
    onQuantityChange: (Long) -> Unit,
    onUpdateCart: () -> Unit,
    onRemoveFromCart: () -> Unit,
    onDirectOrder: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = product.categoryName.uppercase(Locale.FRENCH),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (productReviews.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StarRatingBar(rating = avgRating.toInt().coerceIn(1, 5), starSize = 16.dp)
                    Text(
                        text = String.format(Locale.US, "%.1f / 5 (%d avis clients)", avgRating, productReviews.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = formatUsd(product.effectivePriceUsdCents, includeCode = true),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                if (product.onSale && product.compareAtPriceUsdCents > product.effectivePriceUsdCents) {
                    Text(
                        text = formatUsd(product.compareAtPriceUsdCents, includeCode = false),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            textDecoration = TextDecoration.LineThrough
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Équivalent livraison locale : ${formatCdf(product.priceCdf)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (product.stock > 0L) StatusSuccessBg else StatusDangerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (product.stock > 0L) Icons.Filled.CheckCircle else Icons.Filled.Inventory2,
                        contentDescription = null,
                        tint = if (product.stock > 0L) StatusSuccess else StatusDanger,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (product.stock > 0L) {
                            "Disponible immédiatement • ${product.stock} unité(s) en stock"
                        } else {
                            "Rupture de stock momentanée"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (product.stock > 0L) StatusSuccess else StatusDanger,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider()

            Text("Description détaillée", style = MaterialTheme.typography.titleMedium)
            Text(
                text = product.description.ifBlank { product.effectiveShortDescription.ifBlank { "Produit sélectionné par Go Prime." } },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalShipping,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Expédition rapide Go Prime à domicile par quartier ou retrait gratuit en boutique.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }

    if (product.stock > 0L) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Quantité", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Sous-total : ${formatUsd(product.effectivePriceUsdCents * quantity)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1L) onQuantityChange(quantity - 1L) },
                                enabled = quantity > 1L,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_qty_minus")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Diminuer quantité")
                            }
                            Text(
                                text = quantity.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            IconButton(
                                onClick = { if (quantity < product.stock && quantity < 99L) onQuantityChange(quantity + 1L) },
                                enabled = quantity < product.stock && quantity < 99L,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_qty_plus")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Augmenter quantité")
                            }
                        }
                    }
                }

                Button(
                    onClick = onDirectOrder,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("detail_direct_order_button")
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Commander directement • ${formatUsd(product.effectivePriceUsdCents * quantity)}")
                }

                OutlinedButton(
                    onClick = onUpdateCart,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("detail_add_to_cart_button")
                ) {
                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (currentCartQty > 0L) "Mettre à jour le panier ($quantity)"
                        else "Ajouter au panier"
                    )
                }

                if (currentCartQty > 0L) {
                    OutlinedButton(
                        onClick = onRemoveFromCart,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("detail_remove_from_cart_button")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Retirer du panier")
                    }
                }
            }
        }
    }

    if (productReviews.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("Avis clients vérifiés (${productReviews.size})", style = MaterialTheme.typography.titleMedium)
                }
                productReviews.take(5).forEach { rev ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rev.customerName.ifBlank { "Client GoPrime" },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "${rev.productRating}/5",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (rev.comment.isNotBlank()) {
                                Text(
                                    text = rev.comment,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
