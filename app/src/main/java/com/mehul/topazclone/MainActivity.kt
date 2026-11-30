package com.mehul.topazclone

import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.billingclient.api.*

class MainActivity : AppCompatActivity() {

    companion object {
        init {
            System.loadLibrary("topazclone")
        }
    }

    external fun initVulkanGpu(): String

    private var selectedUri: Uri? = null
    private var isProSubscribed = false
    private lateinit var billingClient: BillingClient

    private val pickMedia = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedUri = uri
            findViewById<TextView>(R.id.tvSelectedFile).text = "Selected: ${uri.lastPathSegment}"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val gpuName = initVulkanGpu()
        findViewById<TextView>(R.id.tvGpuStatus).text = "Active GPU: $gpuName"

        setupBilling()

        findViewById<Button>(R.id.btnSelectMedia).setOnClickListener {
            pickMedia.launch("*/*")
        }

        findViewById<Button>(R.id.btn2kFree).setOnClickListener {
            if (selectedUri == null) {
                Toast.makeText(this, "Pehle Photo ya Video select karein!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Toast.makeText(this, "2K + 60FPS GPU Render shuru... Gallery mein save hoga!", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btn4kDemo).setOnClickListener {
            if (selectedUri == null) {
                Toast.makeText(this, "Pehle Photo ya Video select karein!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Screen recording block karein 4K Demo ke waqt
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
            Toast.makeText(this, "4K Demo Preview Loaded (Save karne ke liye Pro chahiye)", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btn4kSave).setOnClickListener {
            if (isProSubscribed) {
                Toast.makeText(this, "4K + 60FPS Full Render shuru!", Toast.LENGTH_LONG).show()
            } else {
                showSubscriptionDialog()
            }
        }
    }

    private fun setupBilling() {
        billingClient = BillingClient.newBuilder(this)
            .setListener { _, _ -> }
            .enablePendingPurchases()
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    val params = QueryPurchasesParams.newBuilder()
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                    billingClient.queryPurchasesAsync(params) { _, purchases ->
                        isProSubscribed = purchases.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                    }
                }
            }
            override fun onBillingServiceDisconnected() {}
        })
    }

    private fun showSubscriptionDialog() {
        AlertDialog.Builder(this)
            .setTitle("Unlock 4K + 60FPS Export")
            .setMessage("2K quality bilkul FREE hai. Full 4K Video/Photo Gallery mein save karne ke liye Pro Subscription lein (₹199/month).")
            .setPositiveButton("Subscribe Now") { _, _ ->
                Toast.makeText(this, "Google Play Subscription Billing Launch Hoga", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
