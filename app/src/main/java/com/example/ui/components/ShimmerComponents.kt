package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun rememberShimmerProgress(): State<Float> {
    val transition = rememberInfiniteTransition(label = "goprime_shimmer_transition")
    return transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "goprime_shimmer_progress"
    )
}

fun Modifier.shimmerPlaceholder(
    progress: Float,
    shape: Shape = RoundedCornerShape(10.dp)
): Modifier = composed {
    val baseColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
    val highlightColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    val brandAccent = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val shimmerColors = remember(baseColor, highlightColor, brandAccent) {
        listOf(
            baseColor,
            baseColor.compositeOver(brandAccent),
            highlightColor,
            baseColor.compositeOver(brandAccent),
            baseColor
        )
    }
    this
        .clip(shape)
        .drawBehind {
            val startX = progress * size.width
            val bandWidth = (size.width * 0.65f).coerceAtLeast(110f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = shimmerColors,
                    start = Offset(startX - bandWidth, 0f),
                    end = Offset(startX + bandWidth, size.height * 0.7f)
                )
            )
        }
}

fun Modifier.shimmerEffect(shape: Shape = RoundedCornerShape(10.dp)): Modifier = composed {
    val progress by rememberShimmerProgress()
    this.shimmerPlaceholder(progress = progress, shape = shape)
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    progress: Float,
    shape: Shape = RoundedCornerShape(10.dp)
) {
    Box(modifier = modifier.shimmerPlaceholder(progress = progress, shape = shape))
}

@Composable
fun CatalogFilterChipsShimmer(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Chargement des filtres de catalogues" }
            .testTag("catalog_filters_shimmer"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(118.dp, 134.dp, 112.dp).forEach { chipWidth ->
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .width(chipWidth)
                        .height(34.dp)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(92.dp, 96.dp, 102.dp).forEach { pillWidth ->
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .width(pillWidth)
                        .height(32.dp)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShimmerBox(
                progress = progress,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .width(126.dp)
                    .height(32.dp)
            )
            ShimmerBox(
                progress = progress,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .width(104.dp)
                    .height(32.dp)
            )
        }
    }
}

@Composable
fun CategoryShowcaseShimmerGrid(
    columns: Int,
    itemCount: Int = columns * 2,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Chargement des sept catégories GoPrime" }
            .testTag("categories_shimmer_grid"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShimmerSectionHeader(progress = progress)
        val rows = (0 until itemCount).toList().chunked(columns)
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { _ ->
                    Box(modifier = Modifier.weight(1f)) {
                        CategoryShowcaseShimmerCard(progress = progress)
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryShowcaseShimmerCard(progress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.12f)
        ) {
            ShimmerBox(
                progress = progress,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .width(34.dp)
                        .height(20.dp)
                )
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .width(52.dp)
                        .height(20.dp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(16.dp)
                )
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(12.dp)
                )
            }
        }
    }
}

@Composable
fun ProductCatalogShimmerGrid(
    columns: Int,
    itemCount: Int = columns * 2,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Chargement des produits en cours" }
            .testTag("products_shimmer_grid"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShimmerSectionHeader(progress = progress)
        val rows = (0 until itemCount).toList().chunked(columns)
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { _ ->
                    Box(modifier = Modifier.weight(1f)) {
                        ProductCardShimmerItem(progress = progress)
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ShimmerSectionHeader(progress: Float) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ShimmerBox(
            progress = progress,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth(0.54f)
                .height(22.dp)
        )
        ShimmerBox(
            progress = progress,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(13.dp)
        )
    }
}

@Composable
private fun ProductCardShimmerItem(progress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
            ) {
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxSize()
                )
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .width(68.dp)
                        .height(20.dp)
                )
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .width(88.dp)
                        .height(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(16.dp)
                )
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.56f)
                        .height(16.dp)
                )
                Spacer(Modifier.height(2.dp))
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(5.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(11.dp)
                )
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(5.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(11.dp)
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBox(
                        progress = progress,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .width(84.dp)
                            .height(18.dp)
                    )
                    ShimmerBox(
                        progress = progress,
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier
                            .width(42.dp)
                            .height(12.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBox(
                        progress = progress,
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier
                            .width(74.dp)
                            .height(12.dp)
                    )
                    ShimmerBox(
                        progress = progress,
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier
                            .width(34.dp)
                            .height(12.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                ShimmerBox(
                    progress = progress,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            }
        }
    }
}

@Composable
fun AdminCatalogListShimmer(
    count: Int,
    isCategory: Boolean,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = if (isCategory) {
                    "Chargement des catégories"
                } else {
                    "Chargement des produits"
                }
            }
            .testTag(if (isCategory) "admin_categories_shimmer" else "admin_products_shimmer"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(count) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isCategory) {
                        ShimmerBox(
                            progress = progress,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShimmerBox(
                            progress = progress,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height(16.dp)
                        )
                        ShimmerBox(
                            progress = progress,
                            shape = RoundedCornerShape(5.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.54f)
                                .height(12.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    ShimmerBox(
                        progress = progress,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .width(50.dp)
                            .height(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    ShimmerBox(
                        progress = progress,
                        shape = CircleShape,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    ShimmerBox(
                        progress = progress,
                        shape = CircleShape,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
