package com.northfield.hydroloop.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BillingProductOffer(
    val productId: String,
    val formattedPrice: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
)

data class BillingUiState(
    val isConnected: Boolean = false,
    val hasActiveProPurchase: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val statusMessage: String? = null,
    val offers: List<BillingProductOffer> = defaultOffers(),
) {
    companion object {
        fun defaultOffers(): List<BillingProductOffer> = listOf(
            BillingProductOffer(
                productId = BillingManager.SKU_MONTHLY,
                formattedPrice = "$3.99 / mo",
                isSubscription = true,
            ),
            BillingProductOffer(
                productId = BillingManager.SKU_YEARLY,
                formattedPrice = "$27.99 / yr",
                isSubscription = true,
                isBestValue = true,
            ),
            BillingProductOffer(
                productId = BillingManager.SKU_LIFETIME,
                formattedPrice = "$54.99",
                isSubscription = false,
            ),
        )
    }
}

class BillingManager(
    context: Context,
    private val onProEntitlementChanged: suspend (Boolean) -> Unit,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryAllProductsAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.value = _state.value.copy(isConnected = true)
                            queryAllProductsAndPurchases()
                        } else {
                            _state.value = _state.value.copy(
                                isConnected = false,
                                statusMessage = result.debugMessage.takeIf { it.isNotBlank() },
                            )
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.value = _state.value.copy(isConnected = false)
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (!billingClient.isReady) {
            startConnection()
            return
        }
        queryActivePurchases()
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.value = _state.value.copy(
                statusMessage = "Play Store unavailable offline. Check connection or use Pro Preview.",
            )
            startConnection()
            return
        }
        queryActivePurchases()
    }

    fun launchPurchaseFlow(activity: Activity, productId: String) {
        val details = productDetailsCache[productId]
        if (!billingClient.isReady || details == null) {
            val msg = "Google Play Billing unavailable in this environment. Use Pro Preview."
            _state.value = _state.value.copy(statusMessage = msg)
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.value = _state.value.copy(statusMessage = "Subscription offer unavailable.")
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty())
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.value = _state.value.copy(statusMessage = "Purchase canceled.")
            }
            else -> {
                val fallbackMsg = "Billing error ${billingResult.responseCode}"
                _state.value = _state.value.copy(
                    statusMessage = billingResult.debugMessage.ifBlank { fallbackMsg },
                )
            }
        }
    }

    private fun queryAllProductsAndPurchases() {
        queryProducts(
            productIds = listOf(SKU_MONTHLY, SKU_YEARLY),
            productType = BillingClient.ProductType.SUBS,
        )
        queryProducts(
            productIds = listOf(SKU_LIFETIME),
            productType = BillingClient.ProductType.INAPP,
        )
        queryActivePurchases()
    }

    private fun queryProducts(productIds: List<String>, productType: String) {
        val products = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = detailsResult.productDetailsList
                list.forEach { productDetailsCache[it.productId] = it }
                updateOffersFromCache()
            }
        }
    }

    private fun updateOffersFromCache() {
        val updated = BillingUiState.defaultOffers().map { base ->
            val details = productDetailsCache[base.productId] ?: return@map base
            val price = if (base.isSubscription) {
                details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (price.isNullOrBlank()) base else base.copy(formattedPrice = price)
        }
        _state.value = _state.value.copy(offers = updated)
    }

    private fun queryActivePurchases() {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsRes, subsPurchases ->
            val validSubs = if (subsRes.responseCode == BillingClient.BillingResponseCode.OK) {
                subsPurchases
            } else {
                emptyList()
            }
            billingClient.queryPurchasesAsync(inappParams) { inappRes, inappPurchases ->
                val validInapp = if (inappRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    inappPurchases
                } else {
                    emptyList()
                }
                handlePurchases(validSubs + validInapp)
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var activePro = false
        var pending = false
        for (purchase in purchases) {
            val matchesPro = purchase.products.any { it in allSkus }
            if (!matchesPro) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    activePro = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }
        _state.value = _state.value.copy(
            hasActiveProPurchase = activePro,
            hasPendingPurchase = pending,
            statusMessage = when {
                pending -> "Purchase pending confirmation from Google Play."
                activePro -> "HydroLoop Pro entitlement verified."
                else -> _state.value.statusMessage
            },
        )
        scope.launch {
            onProEntitlementChanged(activePro)
        }
    }

    fun endConnection() {
        runCatching { billingClient.endConnection() }
    }

    companion object {
        const val SKU_MONTHLY = "hydroloop_pro_monthly"
        const val SKU_YEARLY = "hydroloop_pro_yearly"
        const val SKU_LIFETIME = "hydroloop_pro_lifetime"
        private val allSkus = setOf(SKU_MONTHLY, SKU_YEARLY, SKU_LIFETIME)
    }
}
