package com.realcall.app

import android.Manifest
import android.annotation.SuppressLint
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

// ---------- Let's Start ----------
@Composable
fun StartScreen(open: (WebReq) -> Unit) {
    var ok by remember { mutableStateOf(Store.ageOk) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(36.dp))
        Text("♡", fontSize = 56.sp, color = Ink)
        Text("Let's Start", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("Find your match, share your spark", fontSize = 16.sp, color = Ink)
        Spacer(Modifier.height(24.dp))
        Box(Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(50)).background(Color(0xFFE9E5C8)),
            contentAlignment = Alignment.Center) { Text("🚶‍♀️🚶", fontSize = 80.sp) }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = ok, onCheckedChange = { ok = it })
            Text("I confirm that I am 18 years or older", fontSize = 13.sp, color = Ink)
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { Store.ageOk = true; Store.login() }, enabled = ok,
            colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Sand),
            modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Continue with Phone", fontSize = 17.sp) }
        Spacer(Modifier.height(10.dp))
        Button(onClick = { Store.ageOk = true; Store.login() }, enabled = ok,
            colors = ButtonDefaults.buttonColors(containerColor = Sand, contentColor = Ink),
            modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("G  Continue with Google", fontSize = 17.sp) }
        Text("Demo: one-click login, random user ID is generated", fontSize = 11.sp, color = Color.Gray,
            modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(16.dp))
        Text("Before continuing, you agree to our", fontSize = 12.sp, color = Ink)
        Row {
            Text("Terms & Conditions", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { open(WebReq(Config.TERMS_URL)) })
            Text("  and  ", fontSize = 12.sp, color = Ink)
            Text("Privacy Policy", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { open(WebReq(Config.PRIVACY_URL)) })
        }
    }
}

// ---------- Main with bottom nav ----------
@Composable
fun MainScreen(openWeb: (WebReq) -> Unit, openPremium: () -> Unit, startCall: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Scaffold(containerColor = BG, bottomBar = {
        NavigationBar(containerColor = BG) {
            listOf("🏠" to "Home", "💬" to "Messages", "👤" to "Me").forEachIndexed { i, t ->
                NavigationBarItem(selected = tab == i, onClick = { tab = i },
                    icon = { Text(t.first, fontSize = 20.sp) }, label = { Text(t.second) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = Cream))
            }
        }
    }) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen(openPremium, startCall)
                1 -> MessagesScreen()
                else -> MeScreen(openWeb, openPremium)
            }
        }
    }
}

@Composable
fun HomeScreen(openPremium: () -> Unit, startCall: () -> Unit) {
    var profiles by remember { mutableStateOf(Repo.samples) }
    LaunchedEffect(Unit) { profiles = Repo.load() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Spark", fontSize = 32.sp, fontWeight = FontWeight.Light, color = Ink,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable { openPremium() },
                contentAlignment = Alignment.Center) { Text("👑") }
        }
        LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(profiles) { ProfileCard(it, startCall) }
        }
    }
}

@Composable
fun ProfileCard(p: Profile, onCall: () -> Unit) {
    Box(Modifier.fillMaxWidth().aspectRatio(0.72f).clip(RoundedCornerShape(22.dp)).background(Sand)) {
        if (p.image != null) AsyncImage(p.image, p.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Gold, Sand))),
            contentAlignment = Alignment.Center) { Text(p.name.take(1), fontSize = 64.sp, color = Color.White) }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)), startY = 250f)))
        Row(Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(50))
            .background(Color(0xE6DFF5DC)).padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF3DBE5A)))
            Text("  ONLINE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
            Text("${p.name}, ${p.age}", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Button(onClick = onCall, modifier = Modifier.fillMaxWidth().height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xCC1A1A1A), contentColor = Color.White),
                contentPadding = PaddingValues(0.dp)) { Text("📹  Start Call", fontSize = 14.sp) }
        }
    }
}

// ---------- Messages (honest: bot + history) ----------
@Composable
fun MessagesScreen() {
    var chat by remember { mutableStateOf(false) }
    if (chat) { BackHandler { chat = false }; AssistantChat { chat = false }; return }
    Column(Modifier.fillMaxSize()) {
        Text("Messages", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.padding(20.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp)) {
            item {
                Row(Modifier.fillMaxWidth().clickable { chat = true }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(CircleShape).background(Gold), contentAlignment = Alignment.Center) { Text("✨", fontSize = 22.sp) }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("Spark Assistant  (Bot)", fontWeight = FontWeight.SemiBold, color = Ink)
                        Text("Ask how calls and diamonds work", color = Color.Gray, fontSize = 14.sp)
                    }
                }
                HorizontalDivider(color = Sand)
                Text("Activity", fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp))
            }
            items(Store.history.reversed()) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🔔", fontSize = 18.sp); Text(it, Modifier.padding(start = 12.dp), color = Ink)
                }
                HorizontalDivider(color = Cream)
            }
        }
    }
}

fun botReply(q: String): String {
    val s = q.lowercase()
    return when {
        "call" in s -> "Home par kisi card ka Start Call dabao. Call ${Config.COST_PER_MIN} diamonds/min hai, max ${Config.MAX_CALL_MIN} min."
        "diamond" in s -> "Premium screen se ₹100 mein 10000 diamonds (demo mode mein payment real nahi hai)."
        "gold" in s || "premium" in s -> "Gold Annual ek demo plan hai. Real billing abhi connected nahi hai."
        else -> "Main ek bot hoon. Mujhse 'call', 'diamonds' ya 'premium' ke baare mein pucho."
    }
}

@Composable
fun AssistantChat(back: () -> Unit) {
    val msgs = remember { mutableStateListOf(false to "Hi! Main Spark Assistant (bot) hoon. Kya help chahiye?") }
    var text by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = back) { Text("←", fontSize = 22.sp, color = Ink) }
            Text("Spark Assistant (Bot)", fontWeight = FontWeight.Bold, color = Ink)
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(msgs) { (mine, t) ->
                Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
                    Text(t, color = if (mine) Sand else Ink,
                        modifier = Modifier.widthIn(max = 280.dp).clip(RoundedCornerShape(16.dp))
                            .background(if (mine) Ink else Cream).padding(12.dp))
                }
            }
        }
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(text, { text = it }, Modifier.weight(1f), placeholder = { Text("Type a message") }, shape = RoundedCornerShape(30.dp))
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (text.isNotBlank()) { msgs.add(true to text); msgs.add(false to botReply(text)); text = "" }
            }, colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Sand)) { Text("Send") }
        }
    }
}

// ---------- Me ----------
@Composable
fun MeScreen(openWeb: (WebReq) -> Unit, openPremium: () -> Unit) {
    var dlg by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Me", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(96.dp).clip(CircleShape).background(Sand), contentAlignment = Alignment.Center) { Text("👤", fontSize = 44.sp) }
        Text(Store.userId, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.padding(top = 10.dp))
        Text("💎 ${Store.diamonds} diamonds" + if (Store.gold) "  •  👑 Gold" else "", color = Color.Gray)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MeCard("Get Diamonds 💎", Color(0xFFE6ECF2), Modifier.weight(1f), openPremium)
            MeCard("Premium Subscription 👑", Color(0xFFF3E4B5), Modifier.weight(1f), openPremium)
        }
        Spacer(Modifier.height(12.dp))
        listOf("🛡️  Privacy Policy", "⭐  Rate Us", "ℹ️  About Us", "❓  Help & Support").forEach { t ->
            Row(Modifier.fillMaxWidth().clickable {
                when {
                    "Privacy" in t -> openWeb(WebReq(Config.PRIVACY_URL))
                    else -> dlg = t
                }
            }.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(t, Modifier.weight(1f), color = Ink, fontSize = 16.sp); Text("›", color = Color.Gray, fontSize = 20.sp)
            }
            HorizontalDivider(color = Sand)
        }
    }
    dlg?.let { d ->
        val body = when {
            "Help" in d -> "• Home par card ke Start Call se call karo.\n• Call ${Config.COST_PER_MIN} diamonds/min, max ${Config.MAX_CALL_MIN} min.\n• Diamonds Premium screen se milte hain.\n• Ye app sirf 18+ ke liye hai."
            "About" in d -> "Real Call v1.0\nSeekhne ke liye bana demo app (18+)."
            else -> "Rate Us abhi demo mode mein hai."
        }
        AlertDialog(onDismissRequest = { dlg = null }, confirmButton = { TextButton({ dlg = null }) { Text("OK") } },
            title = { Text(d) }, text = { Text(body) })
    }
}

@Composable
fun MeCard(title: String, color: Color, m: Modifier, onBuy: () -> Unit) {
    Column(m.clip(RoundedCornerShape(18.dp)).background(color).padding(14.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 14.sp)
        Spacer(Modifier.height(10.dp))
        Button(onBuy, colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp)) { Text("Buy") }
    }
}

// ---------- Premium (dummy billing) ----------
@Composable
fun PremiumScreen(close: () -> Unit) {
    var msg by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(close) { Text("←", fontSize = 22.sp, color = Ink) }
            Text("Go Premium", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(24.dp)).background(Cream),
            contentAlignment = Alignment.Center) { Text("👑", fontSize = 72.sp) }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PlanCard("Diamond Pass", "₹100", listOf("10000 diamonds", "10 min of calls"), Color(0xFFE6ECF2), Modifier.weight(1f)) {
                Store.diamonds += 10000; Store.save(); Store.history.add("Demo: +10000 diamonds")
                msg = "Demo mode: payment real nahi hua. 10000 diamonds add ho gaye."
            }
            PlanCard("Gold Annual", "₹499", listOf("Gold badge", "Priority access"), Color(0xFFF3E4B5), Modifier.weight(1f)) {
                Store.gold = true; Store.save(); Store.history.add("Demo: Gold activated")
                msg = "Demo mode: Gold activate ho gaya (real billing connected nahi)."
            }
        }
        Text("1 minute call = ${Config.COST_PER_MIN} diamonds", Modifier.padding(top = 16.dp), color = Ink)
        Text("Subscription abhi dummy hai, Google Play Billing connected nahi hai.", fontSize = 12.sp, color = Color.Gray)
    }
    msg?.let { AlertDialog(onDismissRequest = { msg = null }, confirmButton = { TextButton({ msg = null; close() }) { Text("OK") } }, text = { Text(it) }) }
}

@Composable
fun PlanCard(name: String, price: String, perks: List<String>, color: Color, m: Modifier, onSub: () -> Unit) {
    Column(m.clip(RoundedCornerShape(20.dp)).background(color).padding(16.dp)) {
        Text(name, fontWeight = FontWeight.SemiBold, color = Ink)
        Text(price, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        perks.forEach { Text("✓ $it", fontSize = 13.sp, color = Ink) }
        Spacer(Modifier.height(12.dp))
        Button(onSub, Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
            contentPadding = PaddingValues(4.dp)) { Text("Subscribe Now", fontSize = 13.sp) }
    }
}

// ---------- WebView (call / policy) ----------
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebScreen(req: WebReq, onClose: () -> Unit) {
    BackHandler { onClose() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}
    var secs by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        if (!req.call) return@LaunchedEffect
        launcher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        Store.diamonds -= Config.COST_PER_MIN; Store.save(); Store.history.add("Call started")
        while (secs < Config.MAX_CALL_MIN * 60) {
            delay(1000); secs++
            if (secs % 60 == 0 && secs < Config.MAX_CALL_MIN * 60) {
                if (Store.diamonds < Config.COST_PER_MIN) break
                Store.diamonds -= Config.COST_PER_MIN; Store.save()
            }
        }
        Store.history.add("Call ended (${secs / 60}m)")
        onClose()
    }
    Box(Modifier.fillMaxSize().background(Color.White)) {
        AndroidView(factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = WebViewClient()
                webChromeClient = object : WebChromeClient() {
                    override fun onPermissionRequest(r: PermissionRequest) { r.grant(r.resources) }
                }
                loadUrl(req.url)
            }
        }, modifier = Modifier.fillMaxSize().statusBarsPadding())
        Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp).size(40.dp)
            .clip(CircleShape).background(Ink).clickable { onClose() }, contentAlignment = Alignment.Center) {
            Text("✕", color = Sand, fontSize = 18.sp)
        }
        if (req.call) Text("💎 ${Store.diamonds}  ⏱ %02d:%02d".format(secs / 60, secs % 60), color = Color.White,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(12.dp)
                .clip(RoundedCornerShape(50)).background(Ink).padding(horizontal = 12.dp, vertical = 8.dp))
    }
}
