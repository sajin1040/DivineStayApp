package com.simats.divinestay;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.pm.PackageInfoCompat;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.ProductDetails;

import java.util.Collections;
import java.util.List;

public class WelcomeScreenActivity extends AppCompatActivity implements PurchasesUpdatedListener {

    private Button btnSubscribe;
    private TextView textMaybeLater;
    private BillingClient billingClient;
    private ProductDetails productDetails;
    private static final String TAG = "WelcomeScreenActivity";
    private static final String SUBSCRIPTION_SKU = "divinestay_premium_subscription"; // Use your SKU
    private static final String TEST_SUBSCRIPTION_SKU = "android.test.purchased";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome_screen);

        addDebugInformation();
        initializeViews();
        setupBillingClient();
        setupClickListeners();
    }

    private void addDebugInformation() {
        Log.d(TAG, "=== DEBUG INFORMATION ===");
        Log.d(TAG, "Package name: " + getPackageName());
        try {
            PackageInfo pInfo;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pInfo = getPackageManager().getPackageInfo(getPackageName(), PackageManager.PackageInfoFlags.of(0));
            } else {
                pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            }
            long versionCode = PackageInfoCompat.getLongVersionCode(pInfo);
            String versionName = pInfo.versionName;
            Log.d(TAG, "Version code: " + versionCode);
            Log.d(TAG, "Version name: " + versionName);
        } catch (Exception e) {
            Log.w(TAG, "Unable to get package info: " + e.getMessage());
        }
        Log.d(TAG, "Product ID: " + SUBSCRIPTION_SKU);
        Log.d(TAG, "Test Product ID: " + TEST_SUBSCRIPTION_SKU);
        Log.d(TAG, "=========================");
    }

    private void initializeViews() {
        btnSubscribe = findViewById(R.id.btnSubscribe);
        textMaybeLater = findViewById(R.id.textMaybeLater);
        textMaybeLater.setPaintFlags(textMaybeLater.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
    }

    private void setupBillingClient() {
        billingClient = BillingClient.newBuilder(this)
                .setListener(this)
                .enablePendingPurchases()
                .build();
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Billing setup finished successfully");
                    querySubscriptionDetails();
                } else {
                    Log.e(TAG, "Billing setup failed: " + billingResult.getDebugMessage());
                }
            }
            @Override
            public void onBillingServiceDisconnected() {
                Log.d(TAG, "Billing service disconnected");
            }
        });
    }

    private void querySubscriptionDetails() {
        querySpecificProduct(SUBSCRIPTION_SKU, BillingClient.ProductType.SUBS, success -> {
            if (!success) {
                Log.w(TAG, "Real subscription product not found, trying test products...");
                querySpecificProduct(TEST_SUBSCRIPTION_SKU, BillingClient.ProductType.INAPP, testSuccess -> {
                    if (!testSuccess) {
                        Log.e(TAG, "Both real and test products failed");
                        showNoProductsAvailable();
                    }
                });
            }
        });
    }

    private void querySpecificProduct(String productId, String productType, QueryProductCallback callback) {
        QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(productType)
                .build();

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(Collections.singletonList(product))
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && !productDetailsList.isEmpty()) {
                productDetails = productDetailsList.get(0);
                Log.d(TAG, "Product details retrieved successfully for: " + productId);
                callback.onQueryResult(true);
            } else {
                Log.e(TAG, "Failed to query product details for " + productId + ": " + billingResult.getDebugMessage());
                callback.onQueryResult(false);
            }
        });
    }

    private void showNoProductsAvailable() {
        runOnUiThread(() -> Toast.makeText(this, "No subscription products available. Check your setup in Play Console.", Toast.LENGTH_LONG).show());
    }

    private void setupClickListeners() {
        textMaybeLater.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeScreenActivity.this, LoginSignupActivity.class);
            startActivity(intent);
            finish();
        });

        btnSubscribe.setOnClickListener(v -> launchSubscriptionFlow());
    }

    private void launchSubscriptionFlow() {
        if (!billingClient.isReady()) {
            Log.e(TAG, "Billing client is not ready");
            Toast.makeText(this, "Billing service not ready. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (productDetails != null && BillingClient.ProductType.SUBS.equals(productDetails.getProductType())) {
            List<ProductDetails.SubscriptionOfferDetails> offers = productDetails.getSubscriptionOfferDetails();
            if (offers == null || offers.isEmpty()) {
                Log.e(TAG, "No subscription offers available");
                Toast.makeText(this, "No subscription offers available", Toast.LENGTH_SHORT).show();
                return;
            }
            ProductDetails.SubscriptionOfferDetails selectedOffer = offers.get(0);
            Log.d(TAG, "Using subscription offer: basePlanId=" + selectedOffer.getBasePlanId() + ", offerToken=" + selectedOffer.getOfferToken());
            List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = Collections.singletonList(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
                            .setOfferToken(selectedOffer.getOfferToken())
                            .build()
            );
            BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build();
            BillingResult billingResult = billingClient.launchBillingFlow(this, billingFlowParams);
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                Log.d(TAG, "Billing flow launched successfully");
            } else {
                Log.e(TAG, "Failed to launch billing flow: " + billingResult.getDebugMessage());
                Toast.makeText(this, "Failed to start subscription process: " + billingResult.getDebugMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            Log.e(TAG, "No product details available or not a subscription.");
            Toast.makeText(this, "Subscription not available. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {
        Log.d(TAG, "onPurchasesUpdated called - Response Code: " + billingResult.getResponseCode());
        Log.d(TAG, "Debug Message: " + billingResult.getDebugMessage());

        switch (billingResult.getResponseCode()) {
            case BillingClient.BillingResponseCode.OK:
                Log.d(TAG, "Purchase successful");
                if (purchases != null) {
                    for (Purchase purchase : purchases) {
                        handlePurchase(purchase);
                    }
                }
                break;
            case BillingClient.BillingResponseCode.USER_CANCELED:
                Log.d(TAG, "User canceled the purchase");
                Toast.makeText(this, "Purchase canceled", Toast.LENGTH_SHORT).show();
                break;
            case BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED:
                Log.d(TAG, "Item already owned");
                Toast.makeText(this, "You already have an active subscription", Toast.LENGTH_SHORT).show();
                navigateToMain();
                break;
            case BillingClient.BillingResponseCode.ITEM_UNAVAILABLE:
                Log.e(TAG, "Item unavailable");
                Toast.makeText(this, "Subscription unavailable. Please download app from Play Store for testing.", Toast.LENGTH_LONG).show();
                break;
            case BillingClient.BillingResponseCode.DEVELOPER_ERROR:
                Log.e(TAG, "Developer error - Check Play Console setup. Package name, signature, test tracks.");
                Toast.makeText(this, "Configuration error. Check Play Console setup.", Toast.LENGTH_LONG).show();
                break;
            case BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE:
                Log.e(TAG, "Google Play services unavailable");
                Toast.makeText(this, "Google Play services unavailable. Try again later.", Toast.LENGTH_SHORT).show();
                break;
            default:
                Log.e(TAG, "Purchase failed with code: " + billingResult.getResponseCode());
                Log.e(TAG, "Debug message: " + billingResult.getDebugMessage());
                Toast.makeText(this, "Purchase failed: " + getResponseCodeMessage(billingResult.getResponseCode()), Toast.LENGTH_LONG).show();
                break;
        }
    }

    private String getResponseCodeMessage(int responseCode) {
        switch (responseCode) {
            case BillingClient.BillingResponseCode.SERVICE_TIMEOUT: return "Service timeout";
            case BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED: return "Feature not supported";
            case BillingClient.BillingResponseCode.SERVICE_DISCONNECTED: return "Service disconnected";
            case BillingClient.BillingResponseCode.BILLING_UNAVAILABLE: return "Billing unavailable";
            case BillingClient.BillingResponseCode.NETWORK_ERROR: return "Network error";
            default: return "Unknown error (Code: " + responseCode + ")";
        }
    }

    private void handlePurchase(Purchase purchase) {
        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged()) {
                AcknowledgePurchaseParams acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.getPurchaseToken())
                        .build();
                billingClient.acknowledgePurchase(acknowledgePurchaseParams, billingResult -> {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        Log.d(TAG, "Purchase acknowledged successfully");
                        onSubscriptionSuccess();
                    } else {
                        Log.e(TAG, "Failed to acknowledge purchase: " + billingResult.getDebugMessage());
                    }
                });
            } else {
                onSubscriptionSuccess();
            }
        }
    }

    private void onSubscriptionSuccess() {
        Toast.makeText(this, "Subscription successful! Welcome to Premium!", Toast.LENGTH_LONG).show();
        SharedPreferences sharedPref = getSharedPreferences("subscription_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putBoolean("is_premium_user", true);
        editor.putLong("subscription_time", System.currentTimeMillis());
        editor.apply();
        navigateToMain();
    }

    private void navigateToMain() {
        Intent intent = new Intent(WelcomeScreenActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (billingClient != null) {
            billingClient.endConnection();
        }
    }

    private interface QueryProductCallback {
        void onQueryResult(boolean success);
    }
}
