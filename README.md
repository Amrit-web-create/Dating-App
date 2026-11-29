# Real Call (demo)
1. `Core.kt` mein Config: BASE (GitHub raw link), CALL_URL, PRIVACY_URL, TERMS_URL badlo.
2. GitHub repo mein `profiles.json` + `images/` upload karo. App khud load karegi.
3. Repo push karo -> Actions -> "Build APK" -> artifact download.
## Play Billing (baad mein)
Play Console -> app banao -> Monetize -> In-app products (diamond_10000) + Subscriptions (gold_annual).
Gradle: implementation("com.android.billingclient:billing-ktx:7.0.0"). BillingClient se queryProductDetails -> launchBillingFlow -> purchase ke baad server-side verify -> diamonds add.
