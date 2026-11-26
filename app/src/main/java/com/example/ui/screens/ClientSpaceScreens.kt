package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.CartItem
import com.example.data.model.DEFAULT_ADMIN_WHATSAPP_PHONE
import com.example.data.model.DeliveryStatusCategory
import com.example.data.model.DeliveryZone
import com.example.data.model.FulfillmentMode
import com.example.data.model.Order
import com.example.data.model.OrderReview
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.UserProfile
import com.example.data.preferences.AppThemeMode
import com.example.ui.components.AvatarBadge
import com.example.ui.components.CdfPriceText
import com.example.ui.components.DeliveryStatusBadge
import com.example.ui.components.EmptyCatalogCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateView
import com.example.ui.components.OrderProgressTimeline
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StarRatingBar
import com.example.ui.components.ThemeToggleCard
import com.example.ui.components.WhatsappStatusBadge
import com.example.ui.components.formatCdf
import com.example.ui.components.formatTimestamp
import com.example.ui.components.formatUsd
import com.example.ui.state.GoPrimeViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.StatusWarning
import com.example.util.WhatsAppIntentService


@Composable
fun ClientCartAndCheckoutScreen(
    cartState: UiState<List<CartItem>>,
    productsState: UiState<List<Product>>,
    zonesState: UiState<List<DeliveryZone>>,
    userProfile: UserProfile?,
    isBusy: Boolean,
    viewModel: GoPrimeViewModel,
    onOrderPlacedNavigate: () -> Unit
) {
    val context = LocalContext.current
    val cartItems = (cartState as? UiState.Success)?.data.orEmpty()
    val productsById = ((productsState as? UiState.Success)?.data.orEmpty()).associateBy { it.id }
    val zones = (zonesState as? UiState.Success)?.data.orEmpty()
    val liveQuote by viewModel.deliveryQuote.collectAsStateWithLifecycle()
    val isCalculatingQuote by viewModel.isCalculatingQuote.collectAsStateWithLifecycle()

    var fulfillmentMode by remember { mutableStateOf(FulfillmentMode.DELIVERY) }
    var selectedZoneId by remember(userProfile?.defaultDistrictId, zones) {
        mutableStateOf(
            userProfile?.defaultDistrictId?.takeIf { id -> zones.any { it.id == id } }
                ?: zones.firstOrNull()?.id.orEmpty()
        )
    }
    var customerName by remember(userProfile?.displayName) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var customerPhone by remember(userProfile?.phone) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var deliveryAddress by remember(userProfile?.defaultAddress) { mutableStateOf(userProfile?.defaultAddress.orEmpty()) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var paymentProvider by remember { mutableStateOf("M-Pesa") }
    var paymentPhone by remember(userProfile?.phone) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var paymentReference by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val selectedZone = zones.firstOrNull { it.id == selectedZoneId }

    LaunchedEffect(fulfillmentMode, selectedZone?.id, cartItems) {
        viewModel.refreshDeliveryQuote(
            fulfillmentMode = fulfillmentMode,
            selectedZone = selectedZone,
            cartItems = cartItems
        )
    }

    val subtotalUsdCents = cartItems.sumOf { it.lineTotalUsdCents }
    val subtotalCdf = liveQuote?.subtotalCdf ?: cartItems.sumOf { it.lineTotalCdf }
    val deliveryFeeCdf = liveQuote?.deliveryFeeCdf
        ?: if (fulfillmentMode == FulfillmentMode.DELIVERY) selectedZone?.feeCdf ?: 0L else 0L
    val totalCdf = liveQuote?.totalCdf ?: (subtotalCdf + deliveryFeeCdf)

    if (cartState is UiState.Loading) {
        LoadingStateView("Chargement du panier...")
        return
    }

    if (cartItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyCatalogCard(
                title = "Votre panier est vide",
                subtitle = "Parcourez le catalogue GoPrime pour ajouter des articles et calculer vos frais de livraison par quartier."
            )
        }
        return
    }

    val nameError = attemptedSubmit && customerName.trim().length < 2
    val phoneError = attemptedSubmit && customerPhone.trim().length < 6
    val zoneError = attemptedSubmit && fulfillmentMode == FulfillmentMode.DELIVERY && selectedZone == null
    val addressError = attemptedSubmit && fulfillmentMode == FulfillmentMode.DELIVERY && deliveryAddress.trim().length < 5
    val paymentPhoneError = attemptedSubmit && paymentMethod == PaymentMethod.MOBILE_MONEY && paymentPhone.trim().length < 6

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("checkout_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Validation de commande (${cartItems.sumOf { it.quantity }})",
                subtitle = "Sous-total ${formatUsd(subtotalUsdCents)} • Livraison & règlement en CDF"
            )
        }

        items(cartItems, key = { it.productId }) { item ->
            val product = productsById[item.productId]
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.productName,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.productName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${formatUsd(item.effectiveUnitPriceUsdCents)} × ${item.quantity} (${formatCdf(item.unitPriceCdf)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${formatUsd(item.lineTotalUsdCents)} • ≈ ${formatCdf(item.lineTotalCdf)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (product != null) viewModel.setCartQuantity(product, item.quantity - 1)
                                else if (item.quantity <= 1) viewModel.removeFromCart(item.productId)
                            }
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Diminuer")
                        }
                        Text("${item.quantity}", style = MaterialTheme.typography.titleMedium)
                        IconButton(
                            onClick = {
                                if (product != null && item.quantity < product.stock) {
                                    viewModel.setCartQuantity(product, item.quantity + 1)
                                }
                            },
                            enabled = product != null && item.quantity < product.stock
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Augmenter")
                        }
                        IconButton(onClick = { viewModel.removeFromCart(item.productId) }) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Supprimer",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("1. Mode de réception", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = fulfillmentMode == FulfillmentMode.DELIVERY,
                            onClick = { fulfillmentMode = FulfillmentMode.DELIVERY },
                            leadingIcon = { Icon(Icons.Filled.LocalShipping, null, Modifier.size(16.dp)) },
                            label = { Text("Livraison à domicile") },
                            modifier = Modifier.testTag("checkout_mode_delivery")
                        )
                        FilterChip(
                            selected = fulfillmentMode == FulfillmentMode.PICKUP,
                            onClick = { fulfillmentMode = FulfillmentMode.PICKUP },
                            leadingIcon = { Icon(Icons.Filled.Storefront, null, Modifier.size(16.dp)) },
                            label = { Text("Retrait (0 CDF)") },
                            modifier = Modifier.testTag("checkout_mode_pickup")
                        )
                    }

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Nom complet *") },
                        isError = nameError,
                        supportingText = if (nameError) {
                            { Text("Saisissez votre nom complet (min. 2 caractères).") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_name_input")
                    )
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("Téléphone de contact *") },
                        placeholder = { Text("+243...") },
                        isError = phoneError,
                        supportingText = if (phoneError) {
                            { Text("Numéro de téléphone valide requis (min. 6 chiffres).") }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_phone_input")
                    )

                    if (fulfillmentMode == FulfillmentMode.PICKUP) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Point de retrait GoPrime",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Aucun frais de livraison (0 CDF). Vous serez notifié dès que la commande est prête au retrait.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Text("2. Quartier & adresse précise *", style = MaterialTheme.typography.titleMedium)
                        if (zones.isEmpty()) {
                            ErrorStateCard("Aucune zone de livraison active. L'administrateur doit configurer les quartiers et frais dans l'espace Admin, ou choisissez le retrait.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                zones.forEach { zone ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (zone.id == selectedZoneId) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedZoneId = zone.id }
                                            .testTag("checkout_zone_${zone.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = zone.id == selectedZoneId,
                                                onClick = { selectedZoneId = zone.id }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${zone.name} (${zone.commune})", style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    "Délai estimé : ~${zone.estimatedMinutes} min",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            CdfPriceText(amount = zone.feeCdf)
                                        }
                                    }
                                }
                            }
                        }
                        if (zoneError) {
                            Text(
                                text = "Veuillez sélectionner un quartier de livraison.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("Adresse précise (avenue, n°, référence/repère) *") },
                            placeholder = { Text("Ex. Av. du Commerce n°14, près du rond-point...") },
                            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                            isError = addressError,
                            supportingText = if (addressError) {
                                { Text("Saisissez une adresse précise (min. 5 caractères) pour le livreur.") }
                            } else null,
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_address_input")
                        )
                    }

                    HorizontalDivider()

                    Text("3. Mode de paiement", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = paymentMethod == PaymentMethod.CASH,
                            onClick = { paymentMethod = PaymentMethod.CASH },
                            leadingIcon = { Icon(Icons.Filled.Payments, null, Modifier.size(16.dp)) },
                            label = { Text("Espèces") },
                            modifier = Modifier.testTag("checkout_payment_cash")
                        )
                        FilterChip(
                            selected = paymentMethod == PaymentMethod.MOBILE_MONEY,
                            onClick = { paymentMethod = PaymentMethod.MOBILE_MONEY },
                            leadingIcon = { Icon(Icons.Filled.ShoppingCart, null, Modifier.size(16.dp)) },
                            label = { Text("Mobile Money") },
                            modifier = Modifier.testTag("checkout_payment_mobile_money")
                        )
                    }

                    if (paymentMethod == PaymentMethod.MOBILE_MONEY) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("M-Pesa", "Orange Money", "Airtel Money").forEach { provider ->
                                FilterChip(
                                    selected = paymentProvider == provider,
                                    onClick = { paymentProvider = provider },
                                    label = { Text(provider) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = paymentPhone,
                            onValueChange = { paymentPhone = it },
                            label = { Text("Numéro Mobile Money *") },
                            placeholder = { Text("+243...") },
                            isError = paymentPhoneError,
                            supportingText = if (paymentPhoneError) {
                                { Text("Numéro Mobile Money valide requis.") }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_payment_phone_input")
                        )
                        OutlinedTextField(
                            value = paymentReference,
                            onValueChange = { paymentReference = it },
                            label = { Text("Référence transaction (optionnel)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "Le paiement Mobile Money reste en attente de vérification fournisseur/serveur avant d'être marqué Payé.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Instructions pour la livraison / commande (optionnel)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider()

                    if (isCalculatingQuote) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = if (liveQuote?.isFromCloudFunction == true) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when {
                                    isCalculatingQuote -> "Calcul des frais en cours via Cloud Functions..."
                                    liveQuote?.isFromCloudFunction == true -> "Frais et total vérifiés en direct par Cloud Function (calculateOrderQuote)."
                                    else -> "Frais estimés depuis le tarif du quartier Firestore (déployez Cloud Functions pour le calcul serveur en direct)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sous-total produits")
                        Text(
                            text = "${formatUsd(subtotalUsdCents)} (≈ ${formatCdf(subtotalCdf)})",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            if (fulfillmentMode == FulfillmentMode.DELIVERY && selectedZone != null) {
                                "Frais de livraison (${selectedZone.name})"
                            } else {
                                "Frais de livraison"
                            }
                        )
                        Text(formatCdf(deliveryFeeCdf), fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total à payer", style = MaterialTheme.typography.titleMedium)
                        CdfPriceText(amount = totalCdf)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Validation instantanée : une notification WhatsApp automatique avec les détails de la transaction est déclenchée pour le client et l'administrateur.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    val formIsValid = customerName.trim().length >= 2 &&
                        customerPhone.trim().length >= 6 &&
                        (fulfillmentMode == FulfillmentMode.PICKUP ||
                            (selectedZone != null && deliveryAddress.trim().length >= 5)) &&
                        (paymentMethod == PaymentMethod.CASH || paymentPhone.trim().length >= 6)

                    Button(
                        onClick = {
                            attemptedSubmit = true
                            if (formIsValid) {
                                viewModel.placeOrder(
                                    customerName = customerName,
                                    customerPhone = customerPhone,
                                    fulfillmentMode = fulfillmentMode,
                                    selectedZone = selectedZone,
                                    deliveryAddress = deliveryAddress,
                                    paymentMethod = paymentMethod,
                                    paymentProvider = paymentProvider,
                                    paymentPhone = paymentPhone,
                                    paymentReference = paymentReference,
                                    notes = notes,
                                    cartItems = cartItems,
                                    onOrderPlaced = { onOrderPlacedNavigate() }
                                )
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("checkout_submit_button")
                    ) {
                        Text(
                            if (isBusy) "Validation en cours..."
                            else "Confirmer la commande • ${formatCdf(totalCdf)}"
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val distName = if (fulfillmentMode == FulfillmentMode.PICKUP) {
                                "Point de retrait GoPrime"
                            } else {
                                selectedZone?.name.orEmpty()
                            }
                            WhatsAppIntentService.sendCheckoutSummaryToAppWhatsApp(
                                context = context,
                                customerName = customerName,
                                customerPhone = customerPhone,
                                fulfillmentMode = fulfillmentMode,
                                districtName = distName,
                                deliveryAddress = deliveryAddress,
                                paymentMethod = paymentMethod,
                                paymentProvider = paymentProvider,
                                paymentPhone = paymentPhone,
                                paymentReference = paymentReference,
                                notes = notes,
                                cartItems = cartItems,
                                subtotalCdf = subtotalCdf,
                                deliveryFeeCdf = deliveryFeeCdf,
                                totalCdf = totalCdf
                            ).onFailure { err ->
                                Toast.makeText(
                                    context,
                                    err.localizedMessage ?: "Impossible d'ouvrir WhatsApp.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        enabled = cartItems.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("checkout_whatsapp_intent_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Envoyer les détails sur WhatsApp ($DEFAULT_ADMIN_WHATSAPP_PHONE)")
                    }
                }
            }
        }
    }
}

@Composable
fun ClientOrdersScreen(
    ordersState: UiState<List<Order>>,
    reviewsState: UiState<List<OrderReview>> = UiState.Success(emptyList()),
    isBusy: Boolean = false,
    viewModel: GoPrimeViewModel,
    onBrowseCatalog: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf<DeliveryStatusCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var orderPendingCancel by remember { mutableStateOf<Order?>(null) }
    var reviewingOrder by remember { mutableStateOf<Order?>(null) }

    val reviewsByOrderId = remember(reviewsState) {
        ((reviewsState as? UiState.Success)?.data.orEmpty()).associateBy { it.orderId }
    }

    if (reviewingOrder != null) {
        val targetOrder = reviewingOrder!!
        OrderReviewDialog(
            order = targetOrder,
            existingReview = reviewsByOrderId[targetOrder.id],
            isBusy = isBusy,
            onDismiss = { reviewingOrder = null },
            onSubmit = { prodRating, delRating, comment ->
                viewModel.submitOrderReview(targetOrder, prodRating, delRating, comment)
                reviewingOrder = null
            }
        )
    }

    if (orderPendingCancel != null) {
        val target = orderPendingCancel!!
        BackHandler { orderPendingCancel = null }
        AlertDialog(
            onDismissRequest = { orderPendingCancel = null },
            title = { Text("Annuler la commande ?") },
            text = {
                Text(
                    "Voulez-vous vraiment annuler la commande ${target.orderNumber} (${formatCdf(target.totalCdf)}) ? Cette action est irréversible."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelOrder(target.id)
                        orderPendingCancel = null
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_cancel_order_button")
                ) {
                    Text("Confirmer l'annulation")
                }
            },
            dismissButton = {
                TextButton(onClick = { orderPendingCancel = null }) {
                    Text("Garder")
                }
            }
        )
    }

    when (ordersState) {
        UiState.Loading -> LoadingStateView("Chargement de vos commandes...")
        is UiState.Error -> ErrorStateCard(ordersState.message, Modifier.padding(16.dp))
        is UiState.Success -> {
            val allOrders = ordersState.data
            if (allOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyCatalogCard(
                        title = "Aucune commande passée",
                        subtitle = "Vos commandes GoPrime et leur statut de livraison (En cours, Livré, Annulé) apparaîtront ici en temps réel.",
                        actionLabel = "Parcourir le catalogue",
                        onAction = onBrowseCatalog
                    )
                }
            } else {
                val inProgressCount = allOrders.count { it.deliveryStatusCategory == DeliveryStatusCategory.IN_PROGRESS }
                val deliveredCount = allOrders.count { it.deliveryStatusCategory == DeliveryStatusCategory.DELIVERED }
                val cancelledCount = allOrders.count { it.deliveryStatusCategory == DeliveryStatusCategory.CANCELLED }

                val filteredOrders = remember(allOrders, selectedCategory, searchQuery) {
                    GoPrimeViewModel.filterOrders(
                        orders = allOrders,
                        categoryFilter = selectedCategory,
                        searchQuery = searchQuery
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("client_orders_lazy_column"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Mes commandes",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text(
                                            text = "${allOrders.size} commande(s) sur votre compte",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OrderSummaryKpiTile(
                                        label = DeliveryStatusCategory.IN_PROGRESS.labelFr,
                                        count = inProgressCount,
                                        selected = selectedCategory == DeliveryStatusCategory.IN_PROGRESS,
                                        onClick = {
                                            selectedCategory = if (selectedCategory == DeliveryStatusCategory.IN_PROGRESS) null
                                            else DeliveryStatusCategory.IN_PROGRESS
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("orders_kpi_in_progress")
                                    )
                                    OrderSummaryKpiTile(
                                        label = DeliveryStatusCategory.DELIVERED.labelFr,
                                        count = deliveredCount,
                                        selected = selectedCategory == DeliveryStatusCategory.DELIVERED,
                                        onClick = {
                                            selectedCategory = if (selectedCategory == DeliveryStatusCategory.DELIVERED) null
                                            else DeliveryStatusCategory.DELIVERED
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("orders_kpi_delivered")
                                    )
                                    OrderSummaryKpiTile(
                                        label = DeliveryStatusCategory.CANCELLED.labelFr,
                                        count = cancelledCount,
                                        selected = selectedCategory == DeliveryStatusCategory.CANCELLED,
                                        onClick = {
                                            selectedCategory = if (selectedCategory == DeliveryStatusCategory.CANCELLED) null
                                            else DeliveryStatusCategory.CANCELLED
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("orders_kpi_cancelled")
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Rechercher (n° commande, produit, quartier...)") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Rechercher") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.testTag("orders_search_clear")
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Effacer la recherche")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("orders_search_input")
                        )
                    }

                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("orders_filter_bar")
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null },
                                    label = { Text("Toutes (${allOrders.size})") },
                                    modifier = Modifier.testTag("orders_filter_all")
                                )
                            }
                            items(DeliveryStatusCategory.entries) { category ->
                                val count = when (category) {
                                    DeliveryStatusCategory.IN_PROGRESS -> inProgressCount
                                    DeliveryStatusCategory.DELIVERED -> deliveredCount
                                    DeliveryStatusCategory.CANCELLED -> cancelledCount
                                }
                                val icon = when (category) {
                                    DeliveryStatusCategory.IN_PROGRESS -> Icons.Filled.LocalShipping
                                    DeliveryStatusCategory.DELIVERED -> Icons.Filled.CheckCircle
                                    DeliveryStatusCategory.CANCELLED -> Icons.Filled.Cancel
                                }
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == category) null else category
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text("${category.labelFr} ($count)") },
                                    modifier = Modifier.testTag("orders_filter_${category.name.lowercase()}")
                                )
                            }
                        }
                    }

                    if (filteredOrders.isEmpty()) {
                        item {
                            EmptyCatalogCard(
                                title = "Aucune commande trouvée",
                                subtitle = if (selectedCategory != null) {
                                    "Aucune commande avec le statut « ${selectedCategory!!.labelFr} » ne correspond à votre recherche."
                                } else {
                                    "Aucune commande ne correspond à votre recherche."
                                },
                                actionLabel = "Afficher toutes les commandes",
                                onAction = {
                                    selectedCategory = null
                                    searchQuery = ""
                                }
                            )
                        }
                    } else {
                        items(filteredOrders, key = { it.id }) { order ->
                            CustomerOrderCard(
                                order = order,
                                review = reviewsByOrderId[order.id],
                                isBusy = isBusy,
                                onRequestCancel = { orderPendingCancel = order },
                                onRequestReview = { reviewingOrder = order }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryKpiTile(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
        },
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.onPrimary) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: Order,
    review: OrderReview?,
    isBusy: Boolean,
    onRequestCancel: () -> Unit,
    onRequestReview: () -> Unit
) {
    val context = LocalContext.current
    val category = order.deliveryStatusCategory
    var expanded by remember(order.id) {
        mutableStateOf(category == DeliveryStatusCategory.IN_PROGRESS)
    }
    val parsedItems = remember(order.items) { order.parsedItems() }
    val itemCount = remember(parsedItems) { parsedItems.sumOf { it.quantity } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = if (category == DeliveryStatusCategory.IN_PROGRESS) 1.5.dp else 1.dp,
            color = if (category == DeliveryStatusCategory.IN_PROGRESS) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.orderNumber.ifBlank { "Commande #${order.id.take(6)}" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatTimestamp(order.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DeliveryStatusBadge(
                        category = category,
                        modifier = Modifier.testTag("order_delivery_badge_${order.id}")
                    )
                    if (category == DeliveryStatusCategory.IN_PROGRESS || order.parsedStatus == OrderStatus.REJECTED) {
                        OrderStatusBadge(status = order.parsedStatus)
                    }
                }
            }

            OrderProgressTimeline(
                status = order.parsedStatus,
                isPickup = order.parsedFulfillment == FulfillmentMode.PICKUP
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (order.parsedFulfillment == FulfillmentMode.PICKUP) {
                            Icons.Filled.Storefront
                        } else {
                            Icons.Filled.LocationOn
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${order.parsedFulfillment.labelFr} • ${order.districtName}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        if (order.deliveryAddress.isNotBlank()) {
                            Text(
                                text = order.deliveryAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    PaymentStatusBadge(status = order.parsedPaymentStatus)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = order.parsedPaymentMethod.labelFr,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                CdfPriceText(amount = order.totalCdf)
            }

            if (order.assignedDriverName.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocalShipping,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Livreur assigné : ${order.assignedDriverName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = !expanded }
                    .minimumInteractiveComponentSize()
                    .testTag("order_details_toggle_${order.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expanded) "Masquer les articles ($itemCount)" else "Voir les articles ($itemCount)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Réduire" else "Déplier",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider()
                    parsedItems.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${line.quantity}× ${line.productName}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatCdf(line.unitPriceCdf * line.quantity),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Sous-total", style = MaterialTheme.typography.bodySmall)
                        Text(formatCdf(order.subtotalCdf), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Frais livraison", style = MaterialTheme.typography.bodySmall)
                        Text(formatCdf(order.deliveryFeeCdf), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total", style = MaterialTheme.typography.titleSmall)
                        CdfPriceText(amount = order.totalCdf)
                    }

                    if (order.parsedPaymentMethod == PaymentMethod.MOBILE_MONEY && order.paymentProvider.isNotBlank()) {
                        Text(
                            text = "Mobile Money : ${order.paymentProvider} • ${order.paymentPhone}${if (order.paymentReference.isNotBlank()) " (Réf : ${order.paymentReference})" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (order.notes.isNotBlank()) {
                        Text(
                            text = "Note : ${order.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WhatsappStatusBadge(
                            status = order.parsedCustomerWhatsappStatus,
                            labelPrefix = "WhatsApp Client"
                        )
                    }
                }
            }

            if (order.parsedStatus == OrderStatus.COMPLETED) {
                if (review != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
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
                                    text = "Votre avis",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(
                                    onClick = onRequestReview,
                                    modifier = Modifier.testTag("rate_order_${order.id}")
                                ) {
                                    Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Modifier")
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Produits", style = MaterialTheme.typography.bodySmall)
                                StarRatingBar(rating = review.productRating, starSize = 16.dp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Qualité livraison", style = MaterialTheme.typography.bodySmall)
                                StarRatingBar(rating = review.deliveryRating, starSize = 16.dp)
                            }
                            if (review.comment.isNotBlank()) {
                                Text(
                                    text = "« ${review.comment} »",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onRequestReview,
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("rate_order_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = StatusWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Évaluer produits & livraison")
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    WhatsAppIntentService.sendOrderDetailsToAppWhatsApp(
                        context = context,
                        order = order
                    ).onFailure { err ->
                        Toast.makeText(
                            context,
                            err.localizedMessage ?: "Impossible d'ouvrir WhatsApp.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("order_whatsapp_intent_${order.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text("Envoyer sur WhatsApp ($DEFAULT_ADMIN_WHATSAPP_PHONE)")
            }

            if (order.parsedStatus == OrderStatus.PENDING) {
                OutlinedButton(
                    onClick = onRequestCancel,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cancel_order_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Annuler la commande", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun OrderReviewDialog(
    order: Order,
    existingReview: OrderReview?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, String) -> Unit
) {
    var productRating by remember(order.id) { mutableIntStateOf(existingReview?.productRating ?: 5) }
    var deliveryRating by remember(order.id) { mutableIntStateOf(existingReview?.deliveryRating ?: 5) }
    var comment by remember(order.id) { mutableStateOf(existingReview?.comment.orEmpty()) }
    BackHandler { onDismiss() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingReview != null) "Modifier votre avis" else "Évaluer la commande ${order.orderNumber}"
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Notez la qualité des produits reçus ainsi que votre expérience de livraison.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Qualité des produits ($productRating / 5)", style = MaterialTheme.typography.labelLarge)
                    StarRatingBar(
                        rating = productRating,
                        onRatingChanged = { productRating = it },
                        starSize = 28.dp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Qualité de la livraison ($deliveryRating / 5)", style = MaterialTheme.typography.labelLarge)
                    StarRatingBar(
                        rating = deliveryRating,
                        onRatingChanged = { deliveryRating = it },
                        starSize = 28.dp
                    )
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { if (it.length <= 500) comment = it },
                    label = { Text("Commentaire (optionnel)") },
                    placeholder = { Text("Produits conformes, livreur ponctuel...") },
                    minLines = 3,
                    maxLines = 5,
                    supportingText = { Text("${comment.length}/500") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(productRating, deliveryRating, comment) },
                enabled = !isBusy,
                modifier = Modifier.testTag("submit_review_button")
            ) {
                Text(if (existingReview != null) "Mettre à jour" else "Publier l'avis")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun ClientProfileScreen(
    userProfile: UserProfile?,
    zonesState: UiState<List<DeliveryZone>>,
    isBusy: Boolean,
    viewModel: GoPrimeViewModel,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    isDarkTheme: Boolean = false,
    onChangeThemeMode: (AppThemeMode) -> Unit = {},
    onSignOut: () -> Unit
) {
    val zones = (zonesState as? UiState.Success)?.data.orEmpty()
    var displayName by remember(userProfile?.displayName) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var phone by remember(userProfile?.phone) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var defaultDistrictId by remember(userProfile?.defaultDistrictId) { mutableStateOf(userProfile?.defaultDistrictId.orEmpty()) }
    var defaultAddress by remember(userProfile?.defaultAddress) { mutableStateOf(userProfile?.defaultAddress.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarBadge(name = userProfile?.displayName ?: "G")
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile?.displayName ?: "Client GoPrime",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = userProfile?.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = userProfile?.parsedRole?.labelFr ?: "Client",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        ThemeToggleCard(
            themeMode = themeMode,
            isDarkTheme = isDarkTheme,
            onChangeThemeMode = onChangeThemeMode
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Coordonnées & livraison", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Nom complet") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Téléphone (+243...)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (zones.isNotEmpty()) {
                    Text("Quartier favori", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(zones, key = { it.id }) { zone ->
                            FilterChip(
                                selected = defaultDistrictId == zone.id,
                                onClick = { defaultDistrictId = zone.id },
                                label = { Text("${zone.name} (${formatCdf(zone.feeCdf)})") }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = defaultAddress,
                    onValueChange = { defaultAddress = it },
                    label = { Text("Adresse par défaut") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.updateProfile(displayName, phone, defaultDistrictId, defaultAddress)
                    },
                    enabled = !isBusy && displayName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Enregistrer le profil")
                }
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sign_out_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Se déconnecter")
        }
    }
}
