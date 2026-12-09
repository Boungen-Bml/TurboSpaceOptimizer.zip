@file:Suppress("DEPRECATION")

package com.turbospace.optimizer

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.Canvas as AndCanvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import kotlin.math.abs

// =====================================================================
//  1) ข้อมูลที่บันทึกไว้ (SharedPreferences)
// =====================================================================

object Prefs {
    private lateinit var sp: SharedPreferences
    fun init(c: Context) { if (!::sp.isInitialized) sp = c.applicationContext.getSharedPreferences("cfg", 0) }
    fun s(k: String, d: String) = sp.getString(k, d) ?: d
    fun i(k: String, d: Int) = sp.getInt(k, d)
    fun b(k: String, d: Boolean) = sp.getBoolean(k, d)
    fun f(k: String, d: Float) = sp.getFloat(k, d)
    fun put(k: String, v: Any) {
        sp.edit().apply {
            when (v) {
                is String -> putString(k, v)
                is Int -> putInt(k, v)
                is Boolean -> putBoolean(k, v)
                is Float -> putFloat(k, v)
            }
        }.apply()
    }
    fun apps(): List<String> = s("apps", "").split(",").filter { it.isNotBlank() }
    fun setApps(l: List<String>) = put("apps", l.joinToString(","))
}

/** speed: -1 ปิด, 0 ตามโปรไฟล์, 1 สปีดเต็ม, 2 เต็มสุด, 3 รีเซ็ต */
data class AppCfg(
    val auto: Boolean = false,
    val speed: Int = -1, val cache: Boolean = false, val overlay: Boolean = true
)

fun loadCfg(p: String) = AppCfg(
    Prefs.b("a.$p.auto", false),
    Prefs.i("a.$p.speed", -1), Prefs.b("a.$p.cache", false), Prefs.b("a.$p.overlay", true)
)

fun saveCfg(p: String, c: AppCfg) {
    Prefs.put("a.$p.auto", c.auto)
    Prefs.put("a.$p.speed", c.speed); Prefs.put("a.$p.cache", c.cache); Prefs.put("a.$p.overlay", c.overlay)
}

// =====================================================================
//  2) สั่งงานผ่าน Shizuku
// =====================================================================

object Sh {
    data class R(val ok: Boolean, val out: String)

    fun ready(): Boolean = try {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (e: Throwable) { false }

    /** Shizuku 13+ ซ่อน newProcess ไว้เป็น private จึงเรียกผ่าน reflection */
    fun run(cmd: String): R {
        if (!ready()) return R(false, "Shizuku ไม่พร้อม")
        return try {
            val m = Shizuku::class.java.getDeclaredMethod(
                "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
            )
            m.isAccessible = true
            val p = m.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
            val out = p.inputStream.bufferedReader().readText()
            val err = p.errorStream.bufferedReader().readText()
            val code = p.waitFor()
            val all = (out + err).trim()
            val bad = all.contains("Exception", true) || all.contains("Error", true) ||
                all.contains("Failure", true) || all.contains("Unknown", true)
            R(code == 0 && !bad, all)
        } catch (e: Throwable) { R(false, e.message ?: "error") }
    }
}

object Act {
    fun autoBright(on: Boolean) = Sh.run("settings put system screen_brightness_mode ${if (on) 1 else 0}")
    private fun freeBytes() = try { StatFs(Environment.getDataDirectory().path).availableBytes } catch (e: Throwable) { 0L }
    fun fmtSize(b: Long) = if (b >= (1L shl 30)) "%.2f GB".format(b / 1073741824.0) else "%.0f MB".format(b / 1048576.0)

    /** ล้างแคชทุกแอป แล้วใส่ข้อความว่าคืนพื้นที่เท่าไรไว้ใน out */
    fun cache(): Sh.R {
        val before = freeBytes()
        val r = Sh.run("pm trim-caches 999G")
        Thread.sleep(500)
        val freed = (freeBytes() - before).coerceAtLeast(0L)
        return Sh.R(r.ok, if (freed < 1_048_576L) "ไม่มีแคชเหลือให้ล้าง" else "คืนพื้นที่ ${fmtSize(freed)}")
    }
    fun stable(on: Boolean) = Sh.run("cmd power set-adaptive-power-saver-enabled ${if (on) "false" else "true"}")
    fun compile(mode: Int, pkg: String) = Sh.run(
        when (mode) {
            0 -> "cmd package compile -m speed-profile -f $pkg"
            1 -> "cmd package compile -m speed -f $pkg"
            2 -> "cmd package compile -m everything -f $pkg"
            else -> "cmd package compile --reset $pkg"
        }
    )

    /** จำกัดแอปพื้นหลัง: ถ้ายังรันอยู่ -> ใส่ bucket (สำรอง set-inactive) -> force-stop */
    fun restrict(pkg: String) {
        val running = Sh.run("pidof $pkg").out.trim().matches(Regex("[0-9 ]+"))
        if (!running) return
        val old = Regex("\\d+").findAll(Sh.run("cmd activity get-standby-bucket $pkg").out).lastOrNull()?.value?.toIntOrNull()
        if (old != null) Prefs.put("bk.$pkg", old)
        val r = Sh.run("cmd activity set-standby-bucket $pkg restricted")
        if (!r.ok) Sh.run("cmd activity set-inactive $pkg true")
        Sh.run("am force-stop $pkg")
    }

    fun restore(pkg: String) {
        val old = Prefs.i("bk.$pkg", -1)
        if (old > 0) Sh.run("cmd activity set-standby-bucket $pkg $old")
        Sh.run("cmd activity set-inactive $pkg false")
    }

    // ---------- ส่วนที่ 1: bucket ของแต่ละแอป (-1 = active, 0 = ค่าเดิม, 1 = restricted) ----------
    fun bucket(pkg: String, prev: Int, now: Int) {
        if (prev == 0 && now != 0) {
            val old = Regex("\\d+").findAll(Sh.run("cmd activity get-standby-bucket $pkg").out).lastOrNull()?.value?.toIntOrNull()
            if (old != null) Prefs.put("bk0.$pkg", old)
        }
        when (now) {
            -1 -> Sh.run("cmd activity set-standby-bucket $pkg active")
            1 -> Sh.run("cmd activity set-standby-bucket $pkg restricted")
            else -> {
                val old = Prefs.i("bk0.$pkg", -1)
                Sh.run("cmd activity set-standby-bucket $pkg ${if (old > 0) old.toString() else "working_set"}")
            }
        }
    }

    // ---------- ส่วนที่ 2: ประสิทธิภาพสูงสุด ----------
    fun perf(on: Boolean): Sh.R {
        if (on) {
            val r = Sh.run("cmd thermalservice override-status 0")
            if (r.ok) return r
            return Sh.run("cmd power set-fixed-performance-mode-enabled true")
        }
        val a = Sh.run("cmd thermalservice reset")
        val b = Sh.run("cmd power set-fixed-performance-mode-enabled false")
        return Sh.R(a.ok || b.ok, (a.out + " " + b.out).trim())
    }

    // ---------- ส่วนที่ 3: Clean RAM (บอกว่าคืน RAM เท่าไร) ----------
    fun ram(c: Context): Sh.R {
        val am = c.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        fun avail(): Long { val mi = ActivityManager.MemoryInfo(); am.getMemoryInfo(mi); return mi.availMem }
        val before = avail()
        val r = Sh.run("am kill-all")
        Thread.sleep(1000)
        val freedMb = ((avail() - before).coerceAtLeast(0L)) / 1048576L
        return Sh.R(r.ok, "คืน RAM $freedMb MB")
    }

    // ---------- ส่วนที่ 4: รายการยกเว้น (Doze whitelist) ----------
    fun exempt(pkg: String, on: Boolean) = Sh.run("cmd deviceidle whitelist ${if (on) "+" else "-"}$pkg")

    // ---------- ส่วนที่ 5: โหมด AFK ----------
    fun afk(on: Boolean): Sh.R {
        if (on) {
            Prefs.put("afk.mode", Sh.run("settings get system screen_brightness_mode").out.trim().toIntOrNull() ?: 1)
            Prefs.put("afk.bright", Sh.run("settings get system screen_brightness").out.trim().toIntOrNull() ?: 128)
            Sh.run("settings put system screen_brightness_mode 0")
            val b = Sh.run("settings put system screen_brightness 0")
            if (!Sh.run("cmd power set-mode 1").ok) Sh.run("settings put global low_power 1")
            return b
        }
        val old = Prefs.i("afk.bright", 128).let { if (it <= 0) 128 else it }
        val mode = Prefs.i("afk.mode", 1)
        Sh.run("settings put system screen_brightness $old")
        val r = Sh.run("settings put system screen_brightness_mode $mode")
        if (!Sh.run("cmd power set-mode 0").ok) Sh.run("settings put global low_power 0")
        return r
    }
}

// =====================================================================
//  3) ธีมสี (กราไฟต์ด้าน + แดงอิฐ)
// =====================================================================

class Pal(
    val bg: Color, val card: Color, val card2: Color, val text: Color,
    val sub: Color, val red: Color, val green: Color
)

val DarkPal = Pal(
    Color(0xFF121315), Color(0xFF1C1E21), Color(0xFF26292D), Color(0xFFE6E6E3),
    Color(0xFF8B8F94), Color(0xFFD2452F), Color(0xFF5E9E6E)
)
val LightPal = Pal(
    Color(0xFFF4F3F0), Color(0xFFFFFFFF), Color(0xFFECEAE5), Color(0xFF1C1E21),
    Color(0xFF6B6F74), Color(0xFFD2452F), Color(0xFF3F8A52)
)
val LocalPal = staticCompositionLocalOf { DarkPal }

@Composable
fun pal() = LocalPal.current

@Composable
fun T(
    s: String, size: Int = 14, color: Color = pal().text, w: FontWeight = FontWeight.Normal,
    mod: Modifier = Modifier, align: TextAlign? = null, maxLines: Int = Int.MAX_VALUE
) = Text(
    s, modifier = mod, color = color, fontSize = size.sp, fontWeight = w,
    textAlign = align, maxLines = maxLines, overflow = TextOverflow.Ellipsis
)

/** กล่องที่กดแล้วยุบนุ่มๆ ด้วยสปริง */
@Composable
fun Press(mod: Modifier = Modifier, onClick: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.95f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "press")
    Box(
        mod.graphicsLayer { scaleX = sc; scaleY = sc }
            .clickable(interactionSource = src, indication = null, onClick = onClick),
        content = content
    )
}

@Composable
fun RSwitch(on: Boolean, onChange: (Boolean) -> Unit) {
    val P = pal()
    val x by animateDpAsState(if (on) 20.dp else 3.dp, spring(stiffness = Spring.StiffnessMediumLow), label = "knob")
    val bg by animateColorAsState(if (on) P.red else P.sub.copy(alpha = 0.35f), tween(200), label = "track")
    Box(
        Modifier.size(42.dp, 24.dp).clip(CircleShape).background(bg)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onChange(!on) }
    ) {
        Box(Modifier.offset(x, 3.dp).size(18.dp).clip(CircleShape).background(if (on) Color.White else P.sub))
    }
}

@Composable
fun Logo(sz: Dp) {
    Canvas(Modifier.size(sz)) {
        val s = this.size.minDimension / 96f
        drawRoundRect(Color(0xFF121315), cornerRadius = CornerRadius(26f * s))
        drawRoundRect(Color(0xFF26292D), Offset(s, s), Size(94 * s, 94 * s), CornerRadius(25 * s), Stroke(2 * s))
        drawArc(Color(0xFFB8BBBF), 126f, 265f, false, Offset(21 * s, 23 * s), Size(54 * s, 54 * s), style = Stroke(10 * s, cap = StrokeCap.Round))
        drawLine(Color(0xFFD2452F), Offset(48 * s, 50 * s), Offset(63 * s, 34 * s), 11 * s, StrokeCap.Round)
        drawCircle(Color(0xFFD2452F), 6.5f * s, Offset(48 * s, 50 * s))
    }
}

@Composable
fun IconBox(icon: ImageVector, size: Dp = 44.dp, onClick: () -> Unit) {
    val P = pal()
    Press(Modifier.size(size).clip(RoundedCornerShape(15.dp)).background(P.card), onClick) {
        Icon(icon, null, tint = P.text, modifier = Modifier.align(Alignment.Center).size(size * 0.55f))
    }
}

@Composable
fun BigButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    val P = pal()
    val bg by animateColorAsState(if (enabled) P.red else P.card2, tween(250), label = "btn")
    Press(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(18.dp)).background(bg), { if (enabled) onClick() }) {
        T(text, 15, if (enabled) Color.White else P.sub, FontWeight.Medium, Modifier.align(Alignment.Center))
    }
}

// =====================================================================
//  4) หน้าจอหลักของแอป
// =====================================================================

sealed interface Scr {
    data object Perm : Scr
    data object Home : Scr
    data object Pick : Scr
    data object Settings : Scr
    data object Buckets : Scr
    data class Cfg(val pkg: String) : Scr
    data class Run(val pkg: String) : Scr
}

class AppRow(val pkg: String, val label: String, val icon: ImageBitmap?, val block: String? = null)

fun launchables(c: Context): List<AppRow> {
    val pm = c.packageManager
    val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(i, 0).map { it.activityInfo.packageName }.distinct()
        .filter { it != c.packageName }
        .mapNotNull { p ->
            try {
                val ai = pm.getApplicationInfo(p, 0)
                AppRow(p, pm.getApplicationLabel(ai).toString(), pm.getApplicationIcon(ai).toBitmap(96, 96).asImageBitmap())
            } catch (e: Exception) { null }
        }.sortedBy { it.label.lowercase() }
}

/** เหตุผลที่แอปนี้จัดการไม่ได้ (null = ปกติ) */
fun blockReason(ai: ApplicationInfo): String? = when {
    !ai.enabled -> "ถูกแช่แข็ง / ปิดใช้งาน"
    ai.flags and ApplicationInfo.FLAG_SUSPENDED != 0 -> "ถูกระงับ"
    ai.flags and 0x00200000 != 0 -> "ถูกบังคับหยุดอยู่"
    else -> null
}

/** แอปที่ผู้ใช้ติดตั้งเอง ไม่รวมแอปเรากับเกมที่กำลังเล่น */
fun userApps(c: Context, exclude: String): List<AppRow> {
    val pm = c.packageManager
    return pm.getInstalledApplications(0)
        .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 && it.packageName != c.packageName && it.packageName != exclude }
        .map {
            AppRow(it.packageName, pm.getApplicationLabel(it).toString(),
                try { pm.getApplicationIcon(it).toBitmap(64, 64).asImageBitmap() } catch (e: Exception) { null },
                blockReason(it))
        }.sortedBy { it.label.lowercase() }
}

fun labelOf(c: Context, pkg: String) = try {
    c.packageManager.getApplicationLabel(c.packageManager.getApplicationInfo(pkg, 0)).toString()
} catch (e: Exception) { pkg }

fun launchGame(c: Context, pkg: String, cfg: AppCfg, applied: Boolean) {
    if (cfg.overlay && Settings.canDrawOverlays(c)) {
        val i = Intent(c, FloatService::class.java).putExtra("pkg", pkg)
        c.startForegroundService(i)
    }
    c.packageManager.getLaunchIntentForPackage(pkg)?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        c.startActivity(it)
    }
}

class MainActivity : ComponentActivity() {
    var tick by mutableIntStateOf(0)

    private val shizukuResult = Shizuku.OnRequestPermissionResultListener { _, _ -> tick++ }
    private val shizukuBinder = Shizuku.OnBinderReceivedListener { tick++ }

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)
        Shizuku.addRequestPermissionResultListener(shizukuResult)
        Shizuku.addBinderReceivedListenerSticky(shizukuBinder)
        setContent { App(this) }
    }

    override fun onResume() { super.onResume(); tick++ }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(shizukuResult)
        Shizuku.removeBinderReceivedListener(shizukuBinder)
        super.onDestroy()
    }

    fun overlayOk() = Settings.canDrawOverlays(this)
    fun allOk() = overlayOk() && Sh.ready()

    fun reqOverlay() = startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
    fun reqShizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                Toast.makeText(this, "เปิดแอป Shizuku และสตาร์ทบริการก่อน", Toast.LENGTH_LONG).show()
                packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")?.let { startActivity(it) }
            } else if (Shizuku.shouldShowRequestPermissionRationale()) {
                Toast.makeText(this, "เคยปฏิเสธไว้ ไปอนุญาตแอปนี้ในแอป Shizuku", Toast.LENGTH_LONG).show()
            } else Shizuku.requestPermission(100)
        } catch (e: Throwable) {
            Toast.makeText(this, "เชื่อมต่อ Shizuku ไม่ได้", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun App(act: MainActivity) {
    var theme by remember { mutableIntStateOf(Prefs.i("theme", 2)) }
    val dark = when (theme) { 1 -> false; 2 -> true; else -> androidx.compose.foundation.isSystemInDarkTheme() }
    val p = if (dark) DarkPal else LightPal
    SideEffect {
        val st = if (dark) SystemBarStyle.dark(0) else SystemBarStyle.light(0, 0)
        act.enableEdgeToEdge(statusBarStyle = st, navigationBarStyle = st)
    }
    var scr by remember { mutableStateOf<Scr>(if (act.allOk()) Scr.Home else Scr.Perm) }
    BackHandler(scr !is Scr.Home && scr !is Scr.Perm && scr !is Scr.Run) { scr = Scr.Home }
    CompositionLocalProvider(LocalPal provides p) {
        Box(Modifier.fillMaxSize().background(p.bg).statusBarsPadding().navigationBarsPadding()) {
            AnimatedContent(
                scr,
                transitionSpec = {
                    (fadeIn(tween(280)) + slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 20 }) togetherWith fadeOut(tween(160))
                },
                label = "nav"
            ) { s ->
                when (s) {
                    is Scr.Perm -> PermScreen(act) { scr = Scr.Home }
                    is Scr.Home -> HomeScreen { scr = it }
                    is Scr.Pick -> PickScreen { scr = Scr.Home }
                    is Scr.Buckets -> BucketScreen { scr = Scr.Home }
                    is Scr.Settings -> SettingsScreen(act, theme, { theme = it; Prefs.put("theme", it) }) { scr = Scr.Home }
                    is Scr.Cfg -> CfgScreen(s.pkg, { scr = Scr.Home }) { scr = Scr.Run(s.pkg) }
                    is Scr.Run -> RunScreen(s.pkg) { scr = Scr.Home }
                }
            }
        }
    }
}

// ---------- หน้าขออนุญาต / ตรวจสอบสิทธิ์ ----------

@Composable
fun PermRow(name: String, ok: Boolean, onClick: () -> Unit) {
    val P = pal()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(P.card).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        T(name, 14, mod = Modifier.weight(1f))
        if (ok) {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(P.green.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, null, tint = P.green, modifier = Modifier.size(18.dp))
            }
        } else {
            Press(Modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, P.red, RoundedCornerShape(12.dp)).background(P.card2), onClick) {
                T("อนุญาต", 13, mod = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
            }
        }
    }
}

@Composable
fun PermList(act: MainActivity) {
    act.tick // อ่านเพื่อให้รีเฟรชเมื่อสถานะเปลี่ยน
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PermRow("แสดงทับแอปอื่น (หน้าต่างลอย)", act.overlayOk()) { act.reqOverlay() }
        PermRow("Shizuku", Sh.ready()) { act.reqShizuku() }
    }
}

@Composable
fun PermScreen(act: MainActivity, onContinue: () -> Unit) {
    val P = pal()
    act.tick
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Spacer(Modifier.height(12.dp))
        Logo(56.dp)
        Spacer(Modifier.height(16.dp))
        T("ขออนุญาตก่อนเริ่ม", 22, w = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        T("แอปต้องใช้สิทธิ์เหล่านี้เพื่อทำงาน", 13, P.sub)
        Spacer(Modifier.height(20.dp))
        PermList(act)
        Spacer(Modifier.weight(1f))
        BigButton("ดำเนินการต่อ", act.allOk(), onContinue)
    }
}

// ---------- หน้าตั้งค่า ----------

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBox(Icons.Rounded.ArrowBack, 44.dp, onBack)
        Spacer(Modifier.width(12.dp))
        T(title, 18, w = FontWeight.Medium, mod = Modifier.weight(1f), maxLines = 1)
    }
}

@Composable
fun SettingsScreen(act: MainActivity, theme: Int, onTheme: (Int) -> Unit, onBack: () -> Unit) {
    val P = pal()
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        TopBar("ตั้งค่า", onBack)
        T("โหมดแอป", 12, P.sub, mod = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(P.card).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("สว่าง" to 1, "มืด" to 2, "ตามระบบ" to 0).forEach { (n, v) ->
                val bg by animateColorAsState(if (theme == v) P.red else Color.Transparent, tween(220), label = "seg")
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(bg)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTheme(v) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) { T(n, 13, if (theme == v) Color.White else P.sub) }
            }
        }
        Spacer(Modifier.height(24.dp))
        T("สิทธิ์ที่ได้รับ", 12, P.sub, mod = Modifier.padding(start = 4.dp, bottom = 8.dp))
        PermList(act)
        Spacer(Modifier.height(8.dp))
        T("แตะ \"อนุญาต\" ที่รายการที่ยังไม่ได้รับเพื่อขอสิทธิ์", 12, P.sub, mod = Modifier.padding(start = 4.dp))
    }
}

// ---------- หน้าหลัก ----------

@Composable
fun AppIcon(pkg: String, sz: Dp, r: Dp = 16.dp, mod: Modifier = Modifier) {
    val c = LocalContext.current
    val bmp = remember(pkg) {
        try { c.packageManager.getApplicationIcon(pkg).toBitmap(120, 120).asImageBitmap() } catch (e: Exception) { null }
    }
    Box(mod.size(sz).clip(RoundedCornerShape(r)).background(pal().card2)) {
        if (bmp != null) Image(bmp, null, Modifier.fillMaxSize())
    }
}

@Composable
fun HomeScreen(go: (Scr) -> Unit) {
    val P = pal()
    val ctx = LocalContext.current
    val apps = remember { Prefs.apps() }
    var sel by rememberSaveable { mutableStateOf<String?>(null) }
    val cur = sel?.takeIf { it in apps }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconBox(Icons.Rounded.Settings, 52.dp) { go(Scr.Settings) }
            IconBox(Icons.Rounded.Memory, 52.dp) { go(Scr.Buckets) }
            IconBox(Icons.Rounded.Add, 52.dp) { go(Scr.Pick) }
        }
        Spacer(Modifier.height(16.dp))
        if (apps.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Logo(84.dp)
                Spacer(Modifier.height(16.dp))
                T("เพิ่มเกมของคุณ", 17, w = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                T("กดปุ่มบวกมุมขวาบนเพื่อเลือกแอป", 13, P.sub)
            }
        } else {
            LazyVerticalGrid(
                GridCells.Fixed(3), Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(apps) { pkg ->
                    val on = pkg == cur
                    val bw by animateDpAsState(if (on) 2.dp else 0.dp, tween(200), label = "bw")
                    Press(Modifier.fillMaxWidth(), { sel = if (on) null else pkg }) {
                        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            AppIcon(pkg, 64.dp, 20.dp, Modifier.border(bw, P.red, RoundedCornerShape(20.dp)))
                            Spacer(Modifier.height(6.dp))
                            T(labelOf(ctx, pkg), 12, if (on) P.text else P.sub, mod = Modifier.width(76.dp), align = TextAlign.Center, maxLines = 1)
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            cur != null,
            enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it / 2 } + expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(P.card).padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DrawerRow(Icons.Rounded.Tune, "ปรับแต่งแอป") { cur?.let { go(Scr.Cfg(it)) } }
                DrawerRow(Icons.Rounded.PlayArrow, "เปิดแอปเลย") { cur?.let { launchGame(ctx, it, loadCfg(it), false) } }
            }
        }
        Spacer(Modifier.height(12.dp))
        BigButton("สตาร์ท", cur != null) { cur?.let { go(Scr.Run(it)) } }
    }
}

@Composable
fun DrawerRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    val P = pal()
    Press(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(P.card2), onClick) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = P.text, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            T(text, 14)
        }
    }
}

// ---------- เลือกแอป ----------

@Composable
fun PickScreen(onDone: () -> Unit) {
    val P = pal()
    val ctx = LocalContext.current
    val list by produceState<List<AppRow>?>(null) { value = withContext(Dispatchers.IO) { launchables(ctx) } }
    val sel = remember { mutableStateListOf<String>().apply { addAll(Prefs.apps()) } }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        T("เลือกแอป", 20, w = FontWeight.Medium, mod = Modifier.padding(bottom = 12.dp))
        val l = list
        if (l == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = P.red, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(l, key = { it.pkg }) { a ->
                    val on = a.pkg in sel
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(P.card).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(P.card2)) {
                            a.icon?.let { Image(it, null, Modifier.fillMaxSize()) }
                        }
                        Spacer(Modifier.width(12.dp))
                        T(a.label, 14, mod = Modifier.weight(1f), maxLines = 1)
                        RSwitch(on) {
                            if (it) sel.add(a.pkg) else sel.remove(a.pkg)
                            Prefs.setApps(sel.toList())
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        BigButton("เสร็จสิ้น", true, onDone)
    }
}

// ---------- ส่วนที่ 1: จัดการ bucket ของทุกแอป ----------

private val BK_ORANGE = Color(0xFFFF9500)

/** สวิตช์ 3 ตำแหน่ง: ซ้าย = active, กลาง = ค่าเดิม, ขวา = restricted (แตะหรือลากก็ได้) */
@Composable
fun TriSwitch(s: Int, onChange: (Int) -> Unit) {
    val P = pal()
    val w = 72.dp
    val wPx = with(LocalDensity.current) { w.toPx() }
    val cur = rememberUpdatedState(s)
    val cb = rememberUpdatedState(onChange)
    fun zone(x: Float) = when { x < wPx / 3 -> -1; x > wPx * 2 / 3 -> 1; else -> 0 }
    fun set(n: Int) { if (n != cur.value) cb.value(n) }
    val kx by animateDpAsState(when (s) { -1 -> 3.dp; 1 -> 45.dp; else -> 24.dp }, spring(stiffness = Spring.StiffnessMediumLow), label = "tri")
    val bg by animateColorAsState(
        when (s) { -1 -> BK_ORANGE.copy(alpha = 0.35f); 1 -> P.red.copy(alpha = 0.35f); else -> P.sub.copy(alpha = 0.3f) }, tween(200), label = "trib"
    )
    val knob by animateColorAsState(when (s) { -1 -> BK_ORANGE; 1 -> P.red; else -> P.sub }, tween(200), label = "trik")
    Box(
        Modifier.size(w, 30.dp).clip(RoundedCornerShape(15.dp)).background(bg)
            .pointerInput(Unit) { detectTapGestures { o -> set(zone(o.x)) } }
            .pointerInput(Unit) {
                var dz = 0
                detectHorizontalDragGestures(
                    onDragStart = { dz = cur.value },
                    onDragEnd = { set(dz) },
                    onDragCancel = { dz = cur.value }
                ) { ch, _ -> dz = zone(ch.position.x.coerceIn(0f, wPx)) }
            }
    ) {
        Box(Modifier.offset(kx, 3.dp).size(24.dp).clip(CircleShape).background(knob))
    }
}

@Composable
fun BucketScreen(onBack: () -> Unit) {
    val P = pal()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val list by produceState<List<AppRow>?>(null) { value = withContext(Dispatchers.IO) { launchables(ctx) } }
    val st = remember { mutableStateMapOf<String, Int>() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TopBar("จัดการแอป", onBack)
        T("เลื่อนซ้าย = Active (สีส้ม)  ·  เลื่อนขวา = Restricted  ·  ตรงกลาง = ค่าเดิม", 12, P.sub, mod = Modifier.padding(start = 4.dp, bottom = 10.dp))
        val l = list
        if (l == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = P.red, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(l, key = { it.pkg }) { a ->
                    val s = st[a.pkg] ?: Prefs.i("bk3.${a.pkg}", 0)
                    val shape = RoundedCornerShape(16.dp)
                    val rowBg by animateColorAsState(if (s == -1) BK_ORANGE.copy(alpha = 0.22f) else P.card, tween(220), label = "bkrow")
                    Row(
                        Modifier.fillMaxWidth().clip(shape).background(rowBg)
                            .border(if (s == -1) 1.dp else 0.dp, BK_ORANGE, shape).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(P.card2)) {
                            a.icon?.let { Image(it, null, Modifier.fillMaxSize()) }
                        }
                        if (s == -1) { Spacer(Modifier.width(6.dp)); GeoIcon(10, BK_ORANGE, 20.dp) }
                        if (s == 1) { Spacer(Modifier.width(6.dp)); GeoIcon(11, P.red, 20.dp) }
                        Spacer(Modifier.width(10.dp))
                        T(a.label, 14, mod = Modifier.weight(1f), maxLines = 1)
                        TriSwitch(s) { n ->
                            st[a.pkg] = n
                            Prefs.put("bk3.${a.pkg}", n)
                            scope.launch(Dispatchers.IO) { Act.bucket(a.pkg, s, n) }
                        }
                    }
                }
            }
        }
    }
}

// ---------- ปรับแต่งแอป ----------

@Composable
fun SwRow(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    val P = pal()
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(P.card).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        T(label, 14, mod = Modifier.weight(1f))
        RSwitch(on, onChange)
    }
}

val speedNames = listOf("ปิด (ไม่คอมไพล์)", "เน้นตามโปรไฟล์", "สปีดเต็มรูปแบบ", "เต็มสุด", "รีเซ็ตการคอมไพล์")

@Composable
fun CfgScreen(pkg: String, onBack: () -> Unit, onStart: () -> Unit) {
    val P = pal()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var c by remember { mutableStateOf(loadCfg(pkg)) }
    var dlg by remember { mutableStateOf(false) }
    var busy by remember { mutableIntStateOf(-2) } // -2 ว่าง, 0..3 = กำลังคอมไพล์โหมดนั้น
    var res by remember { mutableIntStateOf(0) }   // 0 ยังไม่มี, 1 สำเร็จ, 2 ไม่สำเร็จ
    val working = busy != -2
    fun upd(n: AppCfg) { c = n; saveCfg(pkg, n) }
    fun pick(mode: Int) {
        if (mode < 0) { upd(c.copy(speed = -1)); dlg = false; return }
        busy = mode; res = 0
        scope.launch {
            val r = withContext(Dispatchers.IO) { Act.compile(mode, pkg) }
            busy = -2
            res = if (r.ok) 1 else 2
            if (r.ok) { upd(c.copy(speed = mode)); Prefs.put("a.$pkg.cdone", mode) }
            delay(1000)
            if (r.ok) dlg = false
        }
    }
    BackHandler(working) {}
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TopBar("ปรับแต่ง ${labelOf(ctx, pkg)}", { if (!working) onBack() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SwRow("ปรับแสงหน้าจออัตโนมัติ", c.auto) { upd(c.copy(auto = it)) }
            Press(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(P.card), { if (!working) { res = 0; dlg = true } }) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    T("หมวดสปีด", 14, mod = Modifier.weight(1f))
                    T(speedNames[c.speed + 1], 12, P.sub)
                    Icon(Icons.Rounded.KeyboardArrowRight, null, tint = P.sub)
                }
            }
            SwRow("ล้างแคช", c.cache) { upd(c.copy(cache = it)) }
            SwRow("หน้าต่างลอยในเกม", c.overlay) { upd(c.copy(overlay = it)) }
        }
        Spacer(Modifier.height(12.dp))
        BigButton("สตาร์ท", !working, onStart)
    }
    if (dlg) {
        Dialog(
            onDismissRequest = { if (!working) dlg = false },
            properties = DialogProperties(dismissOnBackPress = !working, dismissOnClickOutside = !working)
        ) {
            Column(Modifier.clip(RoundedCornerShape(22.dp)).background(P.bg).border(0.5.dp, P.card2, RoundedCornerShape(22.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                T("หมวดสปีด", 16, w = FontWeight.Medium, mod = Modifier.padding(4.dp))
                speedNames.forEachIndexed { i, n ->
                    val on = c.speed + 1 == i
                    Press(
                        Modifier.fillMaxWidth().alpha(if (working && busy != i - 1) 0.4f else 1f).clip(RoundedCornerShape(14.dp)).background(P.card),
                        { if (!working) pick(i - 1) }
                    ) {
                        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(18.dp).clip(CircleShape).border(1.5.dp, if (on) P.red else P.sub, CircleShape).padding(4.dp)) {
                                if (on) Box(Modifier.fillMaxSize().clip(CircleShape).background(P.red))
                            }
                            Spacer(Modifier.width(12.dp))
                            T(n, 14)
                        }
                    }
                }
                if (working || res != 0) {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(P.card2).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                            when {
                                working -> CircularProgressIndicator(color = P.red, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                res == 1 -> Icon(Icons.Rounded.Check, null, tint = P.green, modifier = Modifier.size(20.dp))
                                else -> Icon(Icons.Rounded.Close, null, tint = P.red, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        T(
                            when {
                                working -> "กำลังทำงาน โปรดรอสักครู่… (อาจใช้เวลาหลายนาที)"
                                res == 1 -> "เสร็จแล้ว"
                                else -> "ไม่สำเร็จ ลองใหม่อีกครั้ง"
                            }, 13
                        )
                    }
                }
                T("เต็มสุดใช้เวลานานและกินพื้นที่มากกว่า การรีเซ็ตคืนค่าการคอมไพล์ของระบบ", 11, P.sub, mod = Modifier.padding(4.dp))
            }
        }
    }
}

// ---------- หน้าสตาร์ท (วงแหวนเปอร์เซ็นต์) ----------

class Step(val work: String, val ok: String, val bad: String, val useOut: Boolean = false, val f: () -> Sh.R)
class Line(val text: String, val st: Int) // 0 กำลังทำ, 1 สำเร็จ, 2 ไม่สำเร็จ

@Composable
fun RunScreen(pkg: String, onDone: () -> Unit) {
    val P = pal()
    val ctx = LocalContext.current
    var pct by remember { mutableFloatStateOf(0f) }
    val a by animateFloatAsState(pct, tween(550, easing = FastOutSlowInEasing), label = "pct")
    val lines = remember { mutableStateListOf<Line>() }
    LaunchedEffect(Unit) {
        val c = loadCfg(pkg)
        val steps = buildList {
            if (c.auto) add(Step("กำลังตั้งแสงอัตโนมัติ", "ปรับแสงอัตโนมัติแล้ว", "ปรับแสงไม่สำเร็จ") { Act.autoBright(true) })
            if (c.cache) add(Step("กำลังล้างแคช", "ล้างแคชแล้ว", "ล้างแคชไม่สำเร็จ", useOut = true) { Act.cache() })
            if (c.speed >= 0) {
                if (Prefs.i("a.$pkg.cdone", -2) == c.speed)
                    add(Step("กำลังตรวจประสิทธิภาพ", "เพิ่มประสิทธิภาพแล้ว", "เพิ่มประสิทธิภาพไม่สำเร็จ") { Sh.R(true, "") })
                else
                    add(Step("กำลังเพิ่มประสิทธิภาพ", "เพิ่มประสิทธิภาพแล้ว", "เพิ่มประสิทธิภาพไม่สำเร็จ") {
                        Act.compile(c.speed, pkg).also { if (it.ok) Prefs.put("a.$pkg.cdone", c.speed) }
                    })
            }
        }
        val total = steps.size + 1
        val seg = 1f / total
        steps.forEachIndexed { i, s ->
            lines.add(Line(s.work, 0))
            val creep = launch {
                var q = 0f
                while (q < 0.9f) { delay(350); q += 0.03f; pct = i * seg + seg * q }
            }
            val r = withContext(Dispatchers.IO) { s.f() }
            creep.cancel()
            val okText = if (s.useOut && r.out.isNotBlank()) "${s.ok} · ${r.out}" else s.ok
            lines[lines.lastIndex] = Line(if (r.ok) okText else s.bad, if (r.ok) 1 else 2)
            pct = (i + 1) * seg
            delay(250)
        }
        lines.add(Line("กำลังเตรียมเข้าเกม", 0))
        delay(500)
        lines[lines.lastIndex] = Line("พร้อมเข้าเกม", 1)
        pct = 1f
        delay(900)
        launchGame(ctx, pkg, c, true)
        onDone()
    }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val w = 16.dp.toPx()
                val inset = w / 2
                val sz = Size(size.width - w, size.height - w)
                drawArc(P.card2, 0f, 360f, false, Offset(inset, inset), sz, style = Stroke(w))
                drawArc(P.red, -90f, 360f * a, false, Offset(inset, inset), sz, style = Stroke(w, cap = StrokeCap.Round))
            }
            T("${(a * 100).toInt()}%", 44, w = FontWeight.Medium)
        }
        Spacer(Modifier.height(32.dp))
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            lines.forEach { l ->
                var show by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { show = true }
                AnimatedVisibility(show, enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                            when (l.st) {
                                0 -> CircularProgressIndicator(color = P.red, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                1 -> Icon(Icons.Rounded.Check, null, tint = P.green, modifier = Modifier.size(20.dp))
                                else -> Icon(Icons.Rounded.Close, null, tint = P.red, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        T(l.text, 14, if (l.st == 0) P.sub else P.text)
                    }
                }
            }
        }
    }
}

// =====================================================================
//  5) หน้าต่างลอยในเกม (Service)
// =====================================================================

class Ui {
    var auto by mutableStateOf(false)
    var stable by mutableStateOf(false)
    var cross by mutableStateOf(false)
    var mini by mutableStateOf(false)
    var restrict by mutableIntStateOf(0) // 0 ปิด, 1 รอเวลา, 2 จำกัดแล้ว
    var perf by mutableStateOf(false)
    var afk by mutableStateOf(false)
    var ramFlash by mutableStateOf(false)
    var timerRun by mutableStateOf(false)
    var elapsed by mutableLongStateOf(0L)
    val exempt = mutableStateListOf<String>().apply { addAll(Prefs.s("ex.list", "").split(",").filter { it.isNotBlank() }) }
    var vertical by mutableStateOf(Prefs.b("p.vert", true))
    var left by mutableStateOf(Prefs.b("p.left", true))
    var alpha by mutableFloatStateOf(Prefs.f("p.alpha", 0.96f))
    var cColor by mutableIntStateOf(Prefs.i("c.color", Color(0xFFD2452F).toArgb()))
    var cType by mutableIntStateOf(Prefs.i("c.type", 0))
    var cSize by mutableFloatStateOf(Prefs.f("c.size", 0.4f))
    var cAlpha by mutableFloatStateOf(Prefs.f("c.alpha", 0.8f))
    var mins by mutableFloatStateOf(Prefs.f("r.min", 30f))
    var bat by mutableIntStateOf(0)
    var temp by mutableFloatStateOf(0f)
    var ram by mutableIntStateOf(0)
    val picks = mutableStateListOf<String>().apply { addAll(Prefs.s("r.picks", "").split(",").filter { it.isNotBlank() }) }
    val apps = mutableStateListOf<AppRow>()
}

class PanelActions(
    val auto: () -> Unit, val cache: () -> Unit,
    val cross: () -> Unit, val stable: () -> Unit, val mini: () -> Unit, val restrict: () -> Unit,
    val perf: () -> Unit, val ram: () -> Unit, val exempt: () -> Unit, val afk: () -> Unit,
    val timer: () -> Unit, val timerReset: () -> Unit,
    val close: () -> Unit, val orient: () -> Unit, val side: () -> Unit, val save: () -> Unit
)

private class OverlayOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val lr = LifecycleRegistry(this)
    private val ssc = SavedStateRegistryController.create(this)
    private val vms = ViewModelStore()
    override val lifecycle: Lifecycle get() = lr
    override val savedStateRegistry: SavedStateRegistry get() = ssc.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = vms
    fun create() { ssc.performAttach(); ssc.performRestore(null); lr.currentState = Lifecycle.State.RESUMED }
    fun destroy() { lr.currentState = Lifecycle.State.DESTROYED; vms.clear() }
}

fun tempColor(t: Float) = when {
    t < 38f -> Color(0xFF5E9E6E)
    t < 42f -> Color(0xFFC9A227)
    else -> Color(0xFFD2452F)
}

fun fmtHms(ms: Long): String {
    val t = ms / 1000
    return "%02d:%02d:%02d".format(t / 3600, (t / 60) % 60, t % 60)
}

fun fmtMin(m: Int) = if (m < 60) "$m นาที" else "${m / 60} ชม." + if (m % 60 > 0) " ${m % 60} นาที" else ""

// ---------- ชิ้นส่วน UI ของแผงลอย ----------

/** วงเรืองแสงกะพริบ บอกว่าฟีเจอร์นี้กำลังทำงานอยู่ (กดอีกครั้งเพื่อปิด) */
@Composable
fun BoxScope.GlowRing(radius: Dp) {
    val tr = rememberInfiniteTransition(label = "glow")
    val a by tr.animateFloat(0.2f, 1f, infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "ga")
    val sh = RoundedCornerShape(radius)
    Box(Modifier.matchParentSize().clip(sh).background(DarkPal.red.copy(alpha = a * 0.22f)).border(2.dp, DarkPal.red.copy(alpha = a), sh))
}

@Composable
fun Sq(icon: ImageVector, on: Boolean, mod: Modifier = Modifier, onClick: () -> Unit, glow: Boolean = false) {
    val P = DarkPal
    val bg by animateColorAsState(if (on) P.red else P.card2, tween(200), label = "sq")
    Press(mod.clip(RoundedCornerShape(12.dp)).background(bg), onClick) {
        if (glow) GlowRing(12.dp)
        Icon(icon, null, tint = if (on) Color.White else P.text, modifier = Modifier.align(Alignment.Center).size(20.dp))
    }
}

@Composable
fun MiniSw(on: Boolean) {
    val P = DarkPal
    val x by animateDpAsState(if (on) 12.dp else 2.dp, spring(stiffness = Spring.StiffnessMediumLow), label = "msw")
    Box(Modifier.size(26.dp, 14.dp).clip(CircleShape).background(if (on) P.red else Color(0xFF3A3D42))) {
        Box(Modifier.offset(x, 2.dp).size(10.dp).clip(CircleShape).background(if (on) Color.White else P.sub))
    }
}

@Composable
fun Feat(icon: ImageVector, label: String, on: Boolean?, tint: Color = DarkPal.text, onClick: () -> Unit, glow: Boolean = false) {
    Press(Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(DarkPal.card2), onClick) {
        if (glow) GlowRing(11.dp)
        Row(Modifier.padding(horizontal = 7.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            T(label, 11, DarkPal.text, mod = Modifier.weight(1f), maxLines = 1)
            if (on != null) MiniSw(on)
        }
    }
}

@Composable
fun Stat(icon: ImageVector, text: String, color: Color = DarkPal.text, big: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = DarkPal.sub, modifier = Modifier.size(if (big) 18.dp else 15.dp))
        Spacer(Modifier.width(4.dp))
        T(text, if (big) 14 else 12, color, FontWeight.Medium, maxLines = 1)
    }
}

/** ไอคอนรูปทรงเรขาคณิต 0 เล็งเป้า 1 เสถียร 2 แถบจิ๋ว 3 จำกัดแอป 4 ประสิทธิภาพ 5 RAM 6 ยกเว้น 7 AFK 8 จับเวลา 9 ปิด 10 จรวด 11 แบตเตอรี่ */
@Composable
fun GeoIcon(kind: Int, color: Color, sz: Dp = 20.dp) {
    Canvas(Modifier.size(sz)) {
        val u = this.size.minDimension / 16f
        val st = Stroke(1.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun poly(vararg v: Float) {
            val pa = Path()
            pa.moveTo(v[0] * u, v[1] * u)
            var i = 2
            while (i < v.size) { pa.lineTo(v[i] * u, v[i + 1] * u); i += 2 }
            pa.close()
            drawPath(pa, color, style = st)
        }
        fun ln(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), 1.5f * u, StrokeCap.Round)
        fun oct() = poly(5f, 1.5f, 11f, 1.5f, 14.5f, 5f, 14.5f, 11f, 11f, 14.5f, 5f, 14.5f, 1.5f, 11f, 1.5f, 5f)
        when (kind) {
            0 -> { poly(3f, 3f, 13f, 3f, 13f, 13f, 3f, 13f); ln(8f, 0.5f, 8f, 4f); ln(8f, 12f, 8f, 15.5f); ln(0.5f, 8f, 4f, 8f); ln(12f, 8f, 15.5f, 8f) }
            1 -> poly(8f, 1f, 14f, 4.5f, 14f, 11.5f, 8f, 15f, 2f, 11.5f, 2f, 4.5f)
            2 -> poly(1.5f, 5.5f, 14.5f, 5.5f, 14.5f, 10.5f, 1.5f, 10.5f)
            3 -> { oct(); ln(3.8f, 12.2f, 12.2f, 3.8f) }
            4 -> poly(8f, 1.5f, 14.5f, 14f, 1.5f, 14f)
            5 -> poly(8f, 1f, 15f, 8f, 8f, 15f, 1f, 8f)
            6 -> { poly(3f, 3f, 13f, 3f, 13f, 13f, 3f, 13f); ln(6f, 8f, 10f, 8f) }
            7 -> poly(2f, 12f, 14f, 12f, 11f, 5f, 5f, 5f)
            8 -> { oct(); ln(8f, 4.5f, 8f, 8f); ln(8f, 8f, 11f, 10f) }
            9 -> { poly(2f, 2f, 14f, 2f, 14f, 14f, 2f, 14f); ln(5.5f, 5.5f, 10.5f, 10.5f); ln(10.5f, 5.5f, 5.5f, 10.5f) }
            10 -> { poly(8f, 1.5f, 11.5f, 7f, 11.5f, 12f, 8f, 10.5f, 4.5f, 12f, 4.5f, 7f); poly(4.5f, 9f, 2f, 13f, 4.5f, 12f); poly(11.5f, 9f, 14f, 13f, 11.5f, 12f) }
            else -> { poly(1.5f, 4.5f, 12.5f, 4.5f, 12.5f, 11.5f, 1.5f, 11.5f); poly(12.5f, 7f, 14.5f, 7f, 14.5f, 9f, 12.5f, 9f); ln(4f, 8f, 8f, 8f) }
        }
    }
}

/** ช่องฟีเจอร์ในแผง (ลิ้นชัก): กดแล้วเปลี่ยนเป็นสีแดงเมื่อกำลังทำงาน */
@Composable
fun Tile(
    kind: Int, label: String, on: Boolean, mod: Modifier = Modifier, tint: Color? = null,
    onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null
) {
    val P = DarkPal
    val sh = RoundedCornerShape(10.dp)
    val bg by animateColorAsState(if (on) P.red else P.card2, tween(200), label = "tile")
    val bd by animateColorAsState(if (on) Color(0xFFF2A394) else Color(0xFF3A3D42), tween(200), label = "tileb")
    Press(mod.height(48.dp).clip(sh).background(bg).border(1.dp, bd, sh), onClick) {
        Row(Modifier.fillMaxSize().padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            GeoIcon(kind, if (on) Color.White else (tint ?: P.sub), 20.dp)
            Spacer(Modifier.width(8.dp))
            T(label, 12, if (on) Color.White else P.text, mod = Modifier.weight(1f), maxLines = 2)
            trailing?.invoke()
        }
    }
}

@Composable
fun RSlider(v: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit, onDone: () -> Unit = {}) {
    Slider(
        v, onChange, valueRange = range, onValueChangeFinished = onDone,
        colors = SliderDefaults.colors(thumbColor = DarkPal.red, activeTrackColor = DarkPal.red, inactiveTrackColor = Color(0xFF3A3D42))
    )
}

@Composable
fun PanelUi(ui: Ui, a: PanelActions, vertical: Boolean) {
    val P = DarkPal
    val shape = RoundedCornerShape(16.dp)
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val tc = tempColor(ui.temp)
    CompositionLocalProvider(LocalPal provides DarkPal) {
        AnimatedVisibility(
            shown,
            enter = fadeIn(tween(220)) + slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { if (ui.left) -it else it }
        ) {
            if (vertical) {
                Column(
                    Modifier.fillMaxSize().alpha(ui.alpha).clip(shape).background(P.card).border(0.5.dp, Color(0xFF3A3D42), shape)
                        .padding(10.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Sq(Icons.Rounded.ScreenRotation, false, Modifier.size(46.dp, 33.dp), a.orient)
                        Sq(Icons.Rounded.SwapHoriz, false, Modifier.weight(1f).height(46.dp), a.side)
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Stat(Icons.Rounded.BatteryFull, "${ui.bat}%", big = true)
                        Stat(Icons.Rounded.Thermostat, "%.0f°C".format(ui.temp), tc, big = true)
                        Stat(Icons.Rounded.Memory, "RAM ${ui.ram}%", big = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Sq(Icons.Rounded.BrightnessAuto, ui.auto, Modifier.weight(1f).height(46.dp), a.auto)
                        Sq(Icons.Rounded.DeleteSweep, false, Modifier.weight(1f).height(46.dp), a.cache)
                    }
                    T("ความโปร่งใสแผง", 11, P.sub, mod = Modifier.padding(start = 4.dp))
                    RSlider(ui.alpha, 0.4f..1f, { ui.alpha = it }, a.save)
                    val tiles = listOf<@Composable (Modifier) -> Unit>(
                        { m -> Tile(0, "เล็งเป้า", ui.cross, m, onClick = a.cross) },
                        { m -> Tile(1, "เสถียร", ui.stable, m, onClick = a.stable) },
                        { m -> Tile(2, "แถบจิ๋ว", ui.mini, m, onClick = a.mini) },
                        { m -> Tile(3, when (ui.restrict) { 1 -> "รอจำกัด…"; 2 -> "จำกัดแล้ว"; else -> "จำกัดแอป" }, ui.restrict != 0, m, onClick = a.restrict) },
                        { m -> Tile(4, "ประสิทธิภาพสูงสุด", ui.perf, m, onClick = a.perf) },
                        { m -> Tile(5, "Clean RAM", ui.ramFlash, m, onClick = a.ram) },
                        { m -> Tile(6, "รายการยกเว้น", ui.exempt.isNotEmpty(), m, onClick = a.exempt) },
                        { m -> Tile(7, "โหมด AFK", ui.afk, m, onClick = a.afk) },
                        { m ->
                            Tile(
                                8, if (ui.elapsed > 0L) fmtHms(ui.elapsed) else "จับเวลา", ui.timerRun, m, onClick = a.timer,
                                trailing = if (ui.elapsed > 0L && !ui.timerRun) ({
                                    Box(
                                        Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF3A3D42)).clickable { a.timerReset() },
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Icons.Rounded.Refresh, null, tint = P.text, modifier = Modifier.size(16.dp)) }
                                }) else null
                            )
                        },
                        { m -> Tile(9, "ปิดหน้าต่าง", false, m, tint = P.red, onClick = a.close) }
                    )
                    tiles.chunked(2).forEach { r ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            r.forEach { it(Modifier.weight(1f)) }
                            if (r.size < 2) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxSize().alpha(ui.alpha).clip(shape).background(P.card).border(0.5.dp, Color(0xFF3A3D42), shape)
                        .horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Stat(Icons.Rounded.BatteryFull, "${ui.bat}%")
                    Stat(Icons.Rounded.Thermostat, "%.0f°".format(ui.temp), tc)
                    Stat(Icons.Rounded.Memory, "${ui.ram}%")
                    val m = Modifier.size(40.dp)
                    Sq(Icons.Rounded.BrightnessAuto, ui.auto, m, a.auto)
                    Sq(Icons.Rounded.DeleteSweep, false, m, a.cache)
                    Sq(Icons.Rounded.GpsFixed, ui.cross, m, a.cross, glow = ui.cross)
                    Sq(Icons.Rounded.Shield, ui.stable, m, a.stable)
                    Sq(Icons.Rounded.ViewStream, ui.mini, m, a.mini)
                    Sq(Icons.Rounded.Block, ui.restrict != 0, m, a.restrict, glow = ui.restrict != 0)
                    Sq(Icons.Rounded.Speed, ui.perf, m, a.perf)
                    Sq(Icons.Rounded.CleaningServices, ui.ramFlash, m, a.ram)
                    Sq(Icons.Rounded.PlaylistAddCheck, ui.exempt.isNotEmpty(), m, a.exempt)
                    Sq(Icons.Rounded.NightsStay, ui.afk, m, a.afk)
                    Sq(Icons.Rounded.Timer, ui.timerRun, m, a.timer)
                    if (ui.elapsed > 0L) Stat(Icons.Rounded.Timer, fmtHms(ui.elapsed))
                    Sq(Icons.Rounded.ScreenRotation, false, m, a.orient)
                    Sq(Icons.Rounded.SwapHoriz, false, m, a.side)
                    Sq(Icons.Rounded.Close, false, m, a.close)
                }
            }
        }
    }
}

const val CROSS_TYPES = 12

@Composable
fun CrossShape(type: Int, color: Color, sz: Dp) {
    Canvas(Modifier.size(sz)) {
        val c = center
        val r = this.size.minDimension / 2
        val sw = this.size.minDimension * 0.06f
        val ln = sw * 1.2f
        when (type) {
            0 -> {
                drawCircle(color, r * 0.55f, c, style = Stroke(sw))
                drawLine(color, Offset(c.x, c.y - r), Offset(c.x, c.y - r * 0.3f), sw)
                drawLine(color, Offset(c.x, c.y + r), Offset(c.x, c.y + r * 0.3f), sw)
                drawLine(color, Offset(c.x - r, c.y), Offset(c.x - r * 0.3f, c.y), sw)
                drawLine(color, Offset(c.x + r, c.y), Offset(c.x + r * 0.3f, c.y), sw)
                drawCircle(color, sw * 0.9f, c)
            }
            1 -> drawCircle(color, r * 0.18f, c)
            2 -> {
                drawLine(color, Offset(c.x - r * 0.8f, c.y), Offset(c.x + r * 0.8f, c.y), ln)
                drawLine(color, Offset(c.x, c.y - r * 0.8f), Offset(c.x, c.y + r * 0.8f), ln)
            }
            3 -> { // บวกเว้นช่องกลาง
                drawLine(color, Offset(c.x, c.y - r * 0.85f), Offset(c.x, c.y - r * 0.25f), ln)
                drawLine(color, Offset(c.x, c.y + r * 0.85f), Offset(c.x, c.y + r * 0.25f), ln)
                drawLine(color, Offset(c.x - r * 0.85f, c.y), Offset(c.x - r * 0.25f, c.y), ln)
                drawLine(color, Offset(c.x + r * 0.85f, c.y), Offset(c.x + r * 0.25f, c.y), ln)
                drawCircle(color, sw * 0.8f, c)
            }
            4 -> { // วงแหวน + จุด
                drawCircle(color, r * 0.6f, c, style = Stroke(sw))
                drawCircle(color, sw * 1.2f, c)
            }
            5 -> { // กากบาท X
                drawLine(color, Offset(c.x - r * 0.6f, c.y - r * 0.6f), Offset(c.x + r * 0.6f, c.y + r * 0.6f), ln)
                drawLine(color, Offset(c.x + r * 0.6f, c.y - r * 0.6f), Offset(c.x - r * 0.6f, c.y + r * 0.6f), ln)
            }
            6 -> { // มุมกรอบ 4 มุม
                val k = r * 0.7f; val l = r * 0.35f
                listOf(-1f, 1f).forEach { sx ->
                    listOf(-1f, 1f).forEach { sy ->
                        drawLine(color, Offset(c.x + sx * k, c.y + sy * k), Offset(c.x + sx * (k - l), c.y + sy * k), ln)
                        drawLine(color, Offset(c.x + sx * k, c.y + sy * k), Offset(c.x + sx * k, c.y + sy * (k - l)), ln)
                    }
                }
                drawCircle(color, sw * 0.8f, c)
            }
            7 -> { // ตัว V
                drawLine(color, Offset(c.x - r * 0.6f, c.y - r * 0.5f), Offset(c.x, c.y + r * 0.1f), ln)
                drawLine(color, Offset(c.x + r * 0.6f, c.y - r * 0.5f), Offset(c.x, c.y + r * 0.1f), ln)
                drawCircle(color, sw * 0.8f, Offset(c.x, c.y + r * 0.1f))
            }
            8 -> { // ตัว T (ไม่มีเส้นบน)
                drawLine(color, Offset(c.x - r * 0.8f, c.y), Offset(c.x - r * 0.2f, c.y), ln)
                drawLine(color, Offset(c.x + r * 0.8f, c.y), Offset(c.x + r * 0.2f, c.y), ln)
                drawLine(color, Offset(c.x, c.y + r * 0.2f), Offset(c.x, c.y + r * 0.8f), ln)
                drawCircle(color, sw * 0.8f, c)
            }
            9 -> { // วงใหญ่บาง + จุดเล็ก
                drawCircle(color, r * 0.85f, c, style = Stroke(sw * 0.6f))
                drawCircle(color, sw * 0.7f, c)
            }
            10 -> { // สี่เหลี่ยม + จุด
                drawRect(color, Offset(c.x - r * 0.5f, c.y - r * 0.5f), Size(r, r), style = Stroke(sw))
                drawCircle(color, sw * 0.8f, c)
            }
            else -> { // ข้าวหลามตัด
                val d = r * 0.7f
                drawLine(color, Offset(c.x, c.y - d), Offset(c.x + d, c.y), sw)
                drawLine(color, Offset(c.x + d, c.y), Offset(c.x, c.y + d), sw)
                drawLine(color, Offset(c.x, c.y + d), Offset(c.x - d, c.y), sw)
                drawLine(color, Offset(c.x - d, c.y), Offset(c.x, c.y - d), sw)
                drawCircle(color, sw * 0.8f, c)
            }
        }
    }
}

@Composable
fun CrossUi(ui: Ui) {
    Box(Modifier.alpha(ui.cAlpha)) { CrossShape(ui.cType, Color(ui.cColor), (24 + ui.cSize * 120).dp) }
}

@Composable
fun MiniUi(ui: Ui) {
    Row(
        Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFF1C1E21)).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Stat(Icons.Rounded.BatteryFull, "${ui.bat}%")
        Stat(Icons.Rounded.Thermostat, "%.0f°C".format(ui.temp), tempColor(ui.temp))
        Stat(Icons.Rounded.Memory, "${ui.ram}%")
    }
}

@Composable
fun SheetFrame(title: String, maxH: Dp, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val P = DarkPal
    CompositionLocalProvider(LocalPal provides DarkPal) {
        Column(
            Modifier.width(300.dp).heightIn(max = maxH).clip(RoundedCornerShape(18.dp)).background(P.bg)
                .border(0.5.dp, Color(0xFF3A3D42), RoundedCornerShape(18.dp)).padding(14.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                T(title, 15, P.text, FontWeight.Medium, Modifier.weight(1f))
                Press(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(P.card), onClose) {
                    Icon(Icons.Rounded.Close, null, tint = P.text, modifier = Modifier.align(Alignment.Center).size(18.dp))
                }
            }
            content()
        }
    }
}

val CROSS_COLORS = listOf(
    0xFFD2452F, 0xFFFFFFFF, 0xFF7BD64A, 0xFFE4C23A, 0xFF4AB8FF,
    0xFFFF4FD8, 0xFFFF9500, 0xFF00E5C8, 0xFFB388FF, 0xFF000000
)

@Composable
fun CrossSheet(ui: Ui, maxH: Dp, onClose: () -> Unit, save: () -> Unit) {
    val P = DarkPal
    SheetFrame("เป้าเล็ง", maxH, onClose) {
        T("สี", 11, P.sub)
        CROSS_COLORS.chunked(5).forEach { rowColors ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowColors.forEach { v ->
                    val col = Color(v)
                    val on = ui.cColor == col.toArgb()
                    Box(
                        Modifier.size(30.dp).clip(CircleShape).background(col)
                            .border(if (on) 2.dp else 0.5.dp, if (on) Color.White else Color(0xFF3A3D42), CircleShape)
                            .clickable { ui.cColor = col.toArgb(); save() }
                    )
                }
            }
        }
        T("ชนิดเป้า", 11, P.sub)
        (0 until CROSS_TYPES).chunked(5).forEach { rowTypes ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowTypes.forEach { t ->
                    val on = ui.cType == t
                    Box(
                        Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(P.card2)
                            .border(if (on) 1.5.dp else 0.dp, P.red, RoundedCornerShape(12.dp))
                            .clickable { ui.cType = t; save() },
                        contentAlignment = Alignment.Center
                    ) { CrossShape(t, Color(ui.cColor), 28.dp) }
                }
            }
        }
        T("ขนาด ${(24 + ui.cSize * 120).toInt()} dp (${(ui.cSize * 100).toInt()}%)", 11, P.text)
        RSlider(ui.cSize, 0f..1f, { ui.cSize = it }, save)
        T("ความโปร่งแสง ${(ui.cAlpha * 100).toInt()}%", 11, P.text)
        RSlider(ui.cAlpha, 0.1f..1f, { ui.cAlpha = it }, save)
        T("เป้าแสดงได้สูงสุดราว 80% เพื่อให้แตะทะลุไปถึงเกมได้", 10, P.sub)
        T("ปิดเป้า: กดไอคอนเล็งเป้าในแผง (ที่เรืองแสงอยู่) อีกครั้ง", 10, P.sub)
    }
}

@Composable
fun WarnSheet(title: String, lines: List<String>, confirm: String, maxH: Dp, onClose: () -> Unit, onConfirm: () -> Unit) {
    val P = DarkPal
    SheetFrame(title, maxH, onClose) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Warning, null, tint = Color(0xFFE4B23A), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                lines.forEach { T(it, 12, P.text) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Press(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(14.dp)).background(P.card2), onClose) {
                T("ยกเลิก", 13, P.text, FontWeight.Medium, Modifier.align(Alignment.Center))
            }
            Press(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(14.dp)).background(P.red), onConfirm) {
                T(confirm, 13, Color.White, FontWeight.Medium, Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun ExemptSheet(ui: Ui, maxH: Dp, onClose: () -> Unit, onToggle: (String, Boolean) -> Unit) {
    val P = DarkPal
    SheetFrame("รายการยกเว้น", maxH, onClose) {
        T("เฉพาะแอปที่ติดตั้งเอง (ซ่อนเกมและแอปนี้แล้ว)", 11, P.sub)
        if (ui.apps.isEmpty()) T("กำลังโหลดรายการ…", 12, P.sub)
        ui.apps.forEach { a ->
            val on = a.pkg in ui.exempt
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(P.card2)) {
                    a.icon?.let { Image(it, null, Modifier.fillMaxSize()) }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    T(a.label, 13, P.text, maxLines = 1)
                    T("ทำงานเบื้องหลังได้ตลอด อาจใช้แบตเพิ่ม", 9, P.sub, maxLines = 1)
                }
                Spacer(Modifier.width(8.dp))
                RSwitch(on) { onToggle(a.pkg, it) }
            }
        }
    }
}

@Composable
fun RestrictSheet(ui: Ui, maxH: Dp, onClose: () -> Unit, onStart: () -> Unit, onCancel: () -> Unit) {
    val P = DarkPal
    SheetFrame("จำกัดแอปพื้นหลัง", maxH, onClose) {
        T("เฉพาะแอปที่ติดตั้งเอง (ซ่อนเกมและแอปนี้แล้ว) แอปสีเทาคือเลือกไม่ได้", 11, P.sub)
        if (ui.apps.isEmpty()) T("กำลังโหลดรายการ…", 12, P.sub)
        ui.apps.forEach { a ->
            val on = a.pkg in ui.picks
            val blocked = a.block != null && !on // ถ้าเคยติ๊กไว้แล้วยังให้ยกเลิกได้
            Row(
                Modifier.fillMaxWidth().alpha(if (a.block != null) 0.45f else 1f).clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !blocked) {
                        if (on) ui.picks.remove(a.pkg) else ui.picks.add(a.pkg)
                        Prefs.put("r.picks", ui.picks.joinToString(","))
                    }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(P.card2)) {
                    a.icon?.let {
                        Image(
                            it, null, Modifier.fillMaxSize(),
                            colorFilter = if (a.block != null) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    T(a.label, 13, if (a.block != null) P.sub else P.text, maxLines = 1)
                    if (a.block != null) T(a.block, 10, P.sub, maxLines = 1)
                }
                Box(
                    Modifier.size(20.dp).clip(RoundedCornerShape(6.dp)).background(if (on) P.red else Color.Transparent)
                        .border(1.5.dp, if (on) P.red else P.sub, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) { if (on) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
            }
        }
        T("จัดการหลังผ่านไป ${fmtMin(ui.mins.toInt())}", 12, P.text)
        RSlider(ui.mins, 1f..240f, { ui.mins = Math.round(it).toFloat() }, { Prefs.put("r.min", ui.mins) })
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1 to "1 นาที", 30 to "30 นาที", 120 to "2 ชม.").forEach { (m, n) ->
                val on = ui.mins.toInt() == m
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(if (on) P.red else P.card2)
                        .clickable { ui.mins = m.toFloat(); Prefs.put("r.min", ui.mins) }.padding(horizontal = 10.dp, vertical = 6.dp)
                ) { T(n, 11, if (on) Color.White else P.text) }
            }
        }
        T("แอปที่ถูกหยุดจะไม่แจ้งเตือนจนกว่าจะเปิดใหม่ (เช่น แอปแชท)", 10, P.sub)
        Press(
            Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(14.dp)).background(if (ui.restrict == 0) P.red else P.card2),
            if (ui.restrict == 0) onStart else onCancel
        ) {
            T(if (ui.restrict == 0) "เริ่มจับเวลา" else "ยกเลิกและคืนค่า", 13, Color.White, FontWeight.Medium, Modifier.align(Alignment.Center))
        }
    }
}

// ---------- Service ----------

class FloatService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var ui: Ui
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val h = Handler(Looper.getMainLooper())
    private val owner = OverlayOwner()
    private var gamePkg = ""
    private var hidden = false
    private var handleV: HandleView? = null
    private var handleLp: WindowManager.LayoutParams? = null
    private var panelV: View? = null
    private var crossV: View? = null
    private var miniV: View? = null
    private var sheetV: View? = null
    private var sheetKind = 0
    private var restrictJob: Job? = null
    private var statJob: Job? = null
    private var timerJob: Job? = null
    private var afkV: View? = null
    // กล่องเตือน/รายการยกเว้น (kind 3-5) ต้องไม่ถูกยุบเองระหว่างที่ผู้ใช้กำลังอ่าน
    private val collapse = Runnable { if (sheetKind >= 3) resetCollapse() else closePanel() }

    private val dn get() = resources.displayMetrics.density
    private fun px(v: Int) = (v * dn).toInt()
    private fun bounds(): android.graphics.Rect =
        if (Build.VERSION.SDK_INT >= 30) wm.currentWindowMetrics.bounds
        else {
            val d = android.util.DisplayMetrics()
            wm.defaultDisplay.getRealMetrics(d)
            android.graphics.Rect(0, 0, d.widthPixels, d.heightPixels)
        }
    private val scrW get() = bounds().width()
    private val scrH get() = bounds().height()
    private val isLand get() = scrW > scrH
    /** เก็บตำแหน่งแนวตั้งเป็นสัดส่วนของจอ แยกแนวตั้ง/แนวนอน (กันไปติดขอบล่างตอนหมุนจอ) */
    private fun posKey() = if (isLand) "p.yf.l" else "p.yf.p"

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        ui = Ui()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        owner.create()
        startFg()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        startStats()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "stop" -> { stopSelf(); return START_NOT_STICKY }
            "show" -> { hidden = false; if (handleV == null && panelV == null) showHandle() }
            else -> {
                gamePkg = intent?.getStringExtra("pkg") ?: gamePkg
                hidden = false
                if (handleV == null && panelV == null) showHandle()
                syncState()
            }
        }
        return START_NOT_STICKY
    }

    override fun onConfigurationChanged(c: Configuration) {
        super.onConfigurationChanged(c)
        if (hidden) return
        val wasPanel = panelV != null
        removeView(handleV); handleV = null
        removeView(panelV); panelV = null
        removeView(sheetV); sheetV = null
        removeView(crossV); crossV = null
        removeView(miniV); miniV = null
        if (ui.cross) showCross()
        if (ui.mini) showMini()
        if (wasPanel) openPanel() else showHandle()
    }

    override fun onDestroy() {
        // ปิดบริการจริงๆ (เช่น กด "หยุด") ให้คืนค่าที่เสี่ยงก่อน จะได้ไม่ค้างจอมืด/ไม่มีระบบกันร้อน
        val wasPerf = ui.perf
        val wasAfk = ui.afk
        if (wasPerf || wasAfk) Thread {
            if (wasPerf) Act.perf(false)
            if (wasAfk) Act.afk(false)
        }.start()
        scope.cancel()
        h.removeCallbacksAndMessages(null)
        listOf(handleV, panelV, sheetV, crossV, miniV, afkV).forEach { removeView(it) }
        owner.destroy()
        super.onDestroy()
    }

    // ----- แจ้งเตือนของ foreground service -----
    private fun startFg() {
        val ch = "float"
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(ch, "แผงเกม", NotificationManager.IMPORTANCE_LOW))
        fun pi(a: String, code: Int) = PendingIntent.getService(
            this, code, Intent(this, FloatService::class.java).setAction(a),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = Notification.Builder(this, ch)
            .setContentTitle("แผงเกมกำลังทำงาน")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .addAction(Notification.Action.Builder(0, "เปิดแผง", pi("show", 1)).build())
            .addAction(Notification.Action.Builder(0, "หยุด", pi("stop", 2)).build())
            .setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
    }

    // ----- ตัวช่วยจัดการหน้าต่าง -----
    private fun lp(w: Int, hh: Int, flags: Int, grav: Int) = WindowManager.LayoutParams(
        w, hh, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, flags, PixelFormat.TRANSLUCENT
    ).apply { gravity = grav }

    private val F_BASE = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
    private val WRAP = WindowManager.LayoutParams.WRAP_CONTENT

    private fun removeView(v: View?) {
        if (v == null) return
        try { ((v as? ViewGroup)?.getChildAt(0) as? ComposeView)?.disposeComposition(); wm.removeView(v) } catch (_: Exception) {}
    }

    /** ComposeView เป็นคลาส final จึงห่อด้วย FrameLayout เพื่อดักการแตะ */
    private class OverlayRoot(c: Context, val touch: ((MotionEvent) -> Unit)?) : FrameLayout(c) {
        override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
            touch?.invoke(ev)
            return super.dispatchTouchEvent(ev)
        }
    }

    private fun compose(touch: ((MotionEvent) -> Unit)? = null, content: @Composable () -> Unit): View {
        val root = OverlayRoot(this, touch)
        val cv = ComposeView(this)
        for (v in listOf<View>(root, cv)) {
            v.setViewTreeLifecycleOwner(owner)
            v.setViewTreeSavedStateRegistryOwner(owner)
            v.setViewTreeViewModelStoreOwner(owner)
        }
        cv.setContent(content)
        root.addView(cv, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        return root
    }

    private fun onPanelTouch(ev: MotionEvent) {
        if (ev.actionMasked == MotionEvent.ACTION_OUTSIDE) {
            if (sheetV == null) closePanel()
        } else {
            resetCollapse()
        }
    }

    private fun onSheetTouch(ev: MotionEvent) {
        if (ev.actionMasked != MotionEvent.ACTION_OUTSIDE) resetCollapse()
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun bg(label: String, task: () -> Sh.R) {
        scope.launch {
            val r = withContext(Dispatchers.IO) { task() }
            toast("$label ${if (r.ok) "สำเร็จ" else "ไม่สำเร็จ"}")
        }
    }

    private fun tog(label: String, cur: Boolean, set: (Boolean) -> Unit, f: (Boolean) -> Sh.R) {
        val n = !cur
        scope.launch {
            val r = withContext(Dispatchers.IO) { f(n) }
            if (r.ok) set(n)
            toast("$label ${if (!r.ok) "ไม่สำเร็จ" else if (n) "เปิดแล้ว" else "ปิดแล้ว"}")
        }
    }

    /** ล้างแคชแล้วบอกว่าคืนพื้นที่เท่าไร */
    private fun clearCache() {
        scope.launch {
            toast("กำลังล้างแคช โปรดรอสักครู่…")
            val r = withContext(Dispatchers.IO) { Act.cache() }
            toast(if (r.ok) "ล้างแคชแล้ว · ${r.out}" else "ล้างแคชไม่สำเร็จ")
        }
    }

    private fun acts() = PanelActions(
        auto = { tog("แสงอัตโนมัติ", ui.auto, { ui.auto = it }) { Act.autoBright(it) } },
        cache = { clearCache() },
        cross = { toggleCross() },
        stable = { tog("ความเสถียร", ui.stable, { ui.stable = it }) { Act.stable(it) } },
        mini = { toggleMini() },
        restrict = { if (ui.restrict == 0) openSheet(2) else cancelRestrict() },
        perf = { if (ui.perf) setPerf(false) else openSheet(3) },
        ram = { cleanRam() },
        exempt = { openSheet(4) },
        afk = { if (ui.afk) setAfk(false) else openSheet(5) },
        timer = { toggleTimer() },
        timerReset = { resetTimer() },
        close = { hideAll() },
        orient = { ui.vertical = !ui.vertical; Prefs.put("p.vert", ui.vertical); openPanel() },
        side = { ui.left = !ui.left; Prefs.put("p.left", ui.left); openPanel() },
        save = { Prefs.put("p.alpha", ui.alpha) }
    )

    // ----- ไอคอนลอย: กดค้างแล้วลาก = ย้าย / ปัดซ้ายหรือขวา = เปิดแผง -----
    private inner class HandleView(c: Context) : View(c) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private var downX = 0f
        private var downY = 0f
        private var startX = 0
        private var startY = 0
        private var drag = false
        private var fired = false
        private var anim: android.animation.ValueAnimator? = null
        private val longRun = Runnable { drag = true; performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); alpha = 1f }

        init { alpha = 0.7f }

        override fun onMeasure(w: Int, hh: Int) = setMeasuredDimension(px(44), px(44))

        override fun onDraw(cv: AndCanvas) {
            val w = width.toFloat(); val d = dn; val cx = w / 2; val cy = height / 2f
            p.style = Paint.Style.FILL; p.color = 0xFF1C1E21.toInt()
            cv.drawCircle(cx, cy, w / 2, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 2 * d; p.color = tempColor(ui.temp).toArgb()
            cv.drawCircle(cx, cy, w / 2 - d, p)
            val rr = 9 * d
            p.strokeWidth = 3 * d; p.strokeCap = Paint.Cap.ROUND
            p.color = 0xFFB8BBBF.toInt()
            cv.drawArc(RectF(cx - rr, cy - rr, cx + rr, cy + rr), 126f, 265f, false, p)
            p.color = 0xFFD2452F.toInt()
            cv.drawLine(cx, cy, cx + 6 * d, cy - 6.5f * d, p)
        }

        override fun onTouchEvent(e: MotionEvent): Boolean {
            val lp = handleLp ?: return false
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    anim?.cancel()
                    downX = e.rawX; downY = e.rawY; startX = lp.x; startY = lp.y
                    drag = false; fired = false
                    postDelayed(longRun, 400)
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - downX; val dy = e.rawY - downY
                    if (drag) {
                        lp.x = (startX + dx).toInt().coerceIn(0, (scrW - px(44)).coerceAtLeast(0))
                        lp.y = (startY + dy).toInt().coerceIn(0, (scrH - px(44)).coerceAtLeast(0))
                        val l = lp.x + px(22) < scrW / 2
                        if (l != ui.left) { ui.left = l; invalidate() }
                        try { wm.updateViewLayout(this, lp) } catch (_: Exception) {}
                    } else if (!fired) {
                        if (abs(dx) > 28 * dn && abs(dx) > abs(dy)) { // ปัดซ้าย/ขวา
                            fired = true; removeCallbacks(longRun); openPanel()
                        } else if (abs(dx) > 12 * dn || abs(dy) > 12 * dn) removeCallbacks(longRun)
                    }
                }
                MotionEvent.ACTION_UP -> {
                    removeCallbacks(longRun)
                    if (drag) snap(lp) else if (!fired) openPanel() // แตะเฉยๆ ก็เปิดแผงได้
                    drag = false; alpha = 0.7f
                }
                MotionEvent.ACTION_CANCEL -> { removeCallbacks(longRun); if (drag) snap(lp); drag = false; alpha = 0.7f }
            }
            return true
        }

        /** ปล่อยนิ้วแล้วดูดติดขอบซ้ายหรือขวาที่ใกล้กว่า */
        private fun snap(lp: WindowManager.LayoutParams) {
            val target = if (ui.left) 0 else (scrW - px(44)).coerceAtLeast(0)
            Prefs.put("p.left", ui.left)
            Prefs.put(posKey(), lp.y.toFloat() / scrH.coerceAtLeast(1))
            anim = android.animation.ValueAnimator.ofInt(lp.x, target).apply {
                duration = 160
                addUpdateListener {
                    lp.x = it.animatedValue as Int
                    try { wm.updateViewLayout(this@HandleView, lp) } catch (_: Exception) {}
                }
                start()
            }
        }
    }

    private fun showHandle() {
        if (hidden || !Settings.canDrawOverlays(this)) return
        removeView(handleV)
        val hw = px(44)
        val p = lp(WRAP, WRAP, F_BASE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, Gravity.TOP or Gravity.START)
        if (Build.VERSION.SDK_INT >= 28) p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        p.x = if (ui.left) 0 else (scrW - hw).coerceAtLeast(0)
        p.y = (Prefs.f(posKey(), 0.35f) * scrH).toInt().coerceIn(0, (scrH - hw).coerceAtLeast(0))
        val v = HandleView(this)
        try { wm.addView(v, p); handleV = v; handleLp = p } catch (e: Exception) { toast("เปิดหน้าต่างลอยไม่ได้") }
    }

    private fun openPanel() {
        h.removeCallbacks(collapse)
        removeView(handleV); handleV = null
        removeView(panelV); panelV = null
        val vert = ui.vertical
        val p = if (vert)
            lp(minOf(px(310), (scrW * 0.85f).toInt()), scrH - px(16), F_BASE or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, Gravity.TOP or (if (ui.left) Gravity.START else Gravity.END))
        else
            lp(minOf((scrW * 0.7f).toInt(), px(640)), px(56), F_BASE or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        p.y = px(8)
        val v = compose(touch = { onPanelTouch(it) }) { PanelUi(ui, acts(), vert) }
        try { wm.addView(v, p); panelV = v } catch (e: Exception) { showHandle(); return }
        resetCollapse()
    }

    private fun resetCollapse() { h.removeCallbacks(collapse); h.postDelayed(collapse, 7000) }

    private fun closePanel() {
        h.removeCallbacks(collapse)
        closeSheet()
        removeView(panelV); panelV = null
        showHandle()
    }

    private fun hideAll() {
        hidden = true
        h.removeCallbacks(collapse)
        closeSheet()
        removeView(panelV); panelV = null
        removeView(handleV); handleV = null
        removeView(crossV); crossV = null; ui.cross = false
        removeView(miniV); miniV = null; ui.mini = false
        toast("ปิดหน้าต่างลอยแล้ว กดเปิดเกมจากแอปอีกครั้งเพื่อเรียกกลับ")
    }

    // ----- เป้าเล็ง / แถบจิ๋ว -----
    private fun showCross() {
        removeView(crossV)
        val p = lp(WRAP, WRAP, F_BASE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, Gravity.CENTER)
        p.alpha = 0.8f // Android 12+ ไม่ให้หน้าต่างที่ทึบกว่า 80% รับการแตะทะลุ
        val v = compose { CrossUi(ui) }
        try { wm.addView(v, p); crossV = v } catch (_: Exception) {}
    }

    private fun toggleCross() {
        if (ui.cross) {
            ui.cross = false
            removeView(crossV); crossV = null
            if (sheetKind == 1) closeSheet()
        } else {
            ui.cross = true
            showCross()
            openSheet(1)
        }
    }

    private fun showMini() {
        removeView(miniV)
        val p = lp(WRAP, WRAP, F_BASE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        p.alpha = 0.8f; p.y = px(6)
        val v = compose { MiniUi(ui) }
        try { wm.addView(v, p); miniV = v } catch (_: Exception) {}
    }

    private fun toggleMini() {
        if (ui.mini) { ui.mini = false; removeView(miniV); miniV = null } else { ui.mini = true; showMini() }
    }

    // ----- การ์ดตั้งค่า (1 = เป้าเล็ง, 2 = จำกัดแอป, 3 = เตือนประสิทธิภาพ, 4 = รายการยกเว้น, 5 = เตือน AFK) -----
    private fun openSheet(kind: Int) {
        removeView(sheetV); sheetV = null
        sheetKind = kind
        var grav = Gravity.CENTER
        var maxH = ((scrH / dn) - 24).dp
        var yOff = 0
        if (kind == 1) { // ย้ายการ์ดหนีจากกลางจอ จะได้เห็นเป้าจริงตอนปรับ
            if (isLand) grav = Gravity.CENTER_VERTICAL or (if (ui.left) Gravity.END else Gravity.START)
            else { grav = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; maxH = ((scrH / dn) / 2 - 90).coerceAtLeast(180f).dp; yOff = px(12) }
        }
        val p = lp(WRAP, WRAP, F_BASE, grav)
        p.y = yOff
        val v = compose(touch = { onSheetTouch(it) }) {
            when (kind) {
                1 -> CrossSheet(ui, maxH, { closeSheet() }) {
                    Prefs.put("c.color", ui.cColor); Prefs.put("c.type", ui.cType); Prefs.put("c.size", ui.cSize); Prefs.put("c.alpha", ui.cAlpha)
                }
                3 -> WarnSheet(
                    "คำเตือน: ประสิทธิภาพสูงสุด",
                    listOf(
                        "ฟีเจอร์นี้หลอกระบบให้ไม่ลดความเร็ว CPU เมื่อเครื่องร้อน ระบบป้องกันความร้อนจะไม่ทำงาน",
                        "เครื่องอาจร้อนจัด แบตเสื่อมเร็วขึ้น และอาจเสียหายถ้าใช้ต่อเนื่องนาน",
                        "ปิดทันทีเมื่อเครื่องร้อนหรือเลิกเล่น"
                    ),
                    "เปิดเลย", maxH, { closeSheet() }
                ) { closeSheet(); setPerf(true) }
                4 -> ExemptSheet(ui, maxH, { closeSheet() }) { pkg, on -> setExempt(pkg, on) }
                5 -> WarnSheet(
                    "คำเตือน: โหมด AFK",
                    listOf(
                        "โหมด AFK จะลดความสว่างเหลือ 0, เปิดโหมดประหยัดพลังงาน และไม่ให้หน้าจอดับ",
                        "จอจะมืดมองไม่เห็นปุ่ม ให้แตะไอคอนลอยเพื่อเรียกแผง แล้วกดโหมด AFK อีกครั้งเพื่อคืนค่าเดิม",
                        "เครื่องจะช้าลงระหว่างประหยัดพลังงาน และจอ OLED อาจเกิดภาพค้างถ้าทิ้งไว้นาน"
                    ),
                    "เปิดเลย", maxH, { closeSheet() }
                ) { closeSheet(); setAfk(true) }
                else -> RestrictSheet(ui, maxH, { closeSheet() }, { startRestrict() }, { cancelRestrict() })
            }
        }
        try { wm.addView(v, p); sheetV = v } catch (_: Exception) { return }
        if (kind == 2 || kind == 4) scope.launch {
            val l = withContext(Dispatchers.IO) { userApps(this@FloatService, gamePkg) }
            ui.apps.clear(); ui.apps.addAll(l)
        }
        resetCollapse()
    }

    private fun closeSheet() { removeView(sheetV); sheetV = null; sheetKind = 0 }

    // ----- จำกัดแอปพื้นหลังตามเวลา -----
    private fun startRestrict() {
        val l = ui.picks.toList()
        if (l.isEmpty()) { toast("ยังไม่ได้เลือกแอป"); return }
        Prefs.put("r.picks", l.joinToString(",")); Prefs.put("r.min", ui.mins)
        val m = ui.mins.toInt()
        ui.restrict = 1
        restrictJob = scope.launch {
            delay(m * 60_000L)
            withContext(Dispatchers.IO) { l.forEach { Act.restrict(it) } }
            ui.restrict = 2
            toast("จำกัดแอปพื้นหลังแล้ว")
        }
        toast("เริ่มจับเวลา ${fmtMin(m)}")
        closeSheet()
    }

    private fun cancelRestrict() {
        restrictJob?.cancel()
        val was = ui.restrict
        ui.restrict = 0
        val l = ui.picks.toList()
        if (was == 2) scope.launch(Dispatchers.IO) { l.forEach { Act.restore(it) } }
        toast("ยกเลิกการจำกัดแอปแล้ว")
        closeSheet()
    }

    // ----- ส่วนที่ 2: ประสิทธิภาพสูงสุด -----
    private fun setPerf(on: Boolean) {
        scope.launch {
            val r = withContext(Dispatchers.IO) { Act.perf(on) }
            if (r.ok) ui.perf = on
            toast("ประสิทธิภาพสูงสุด ${if (!r.ok) "ไม่สำเร็จ" else if (on) "เปิดแล้ว" else "ปิดแล้ว"}")
        }
    }

    // ----- ส่วนที่ 3: Clean RAM -----
    private fun cleanRam() {
        scope.launch {
            ui.ramFlash = true
            toast("กำลัง Clean RAM…")
            val r = withContext(Dispatchers.IO) { Act.ram(this@FloatService) }
            toast(if (r.ok) r.out else "Clean RAM ไม่สำเร็จ")
            delay(400)
            ui.ramFlash = false
        }
    }

    // ----- ส่วนที่ 4: รายการยกเว้น -----
    private fun setExempt(pkg: String, on: Boolean) {
        scope.launch {
            val r = withContext(Dispatchers.IO) { Act.exempt(pkg, on) }
            if (r.ok) {
                if (on) { if (pkg !in ui.exempt) ui.exempt.add(pkg) } else ui.exempt.remove(pkg)
                Prefs.put("ex.list", ui.exempt.joinToString(","))
            } else toast("ตั้งค่ายกเว้นไม่สำเร็จ")
        }
    }

    // ----- ส่วนที่ 5: โหมด AFK -----
    private fun showAfkKeeper() {
        removeView(afkV)
        // หน้าต่างจิ๋วที่ใส่ FLAG_KEEP_SCREEN_ON ไม่ให้จอดับ แม้แผงจะยุบอยู่
        val p = lp(1, 1, F_BASE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, Gravity.TOP or Gravity.START)
        val v = View(this)
        try { wm.addView(v, p); afkV = v } catch (_: Exception) {}
    }

    private fun setAfk(on: Boolean) {
        scope.launch {
            val r = withContext(Dispatchers.IO) { Act.afk(on) }
            if (r.ok) {
                ui.afk = on
                if (on) showAfkKeeper() else { removeView(afkV); afkV = null; syncState() }
            }
            toast("โหมด AFK ${if (!r.ok) "ไม่สำเร็จ" else if (on) "เปิดแล้ว" else "ปิดแล้ว"}")
        }
    }

    // ----- ส่วนที่ 6: จับเวลา (นับต่อเบื้องหลังแม้แผงยุบ) -----
    private fun toggleTimer() {
        if (ui.timerRun) {
            ui.timerRun = false
            timerJob?.cancel()
        } else {
            ui.timerRun = true
            val base = SystemClock.elapsedRealtime() - ui.elapsed
            timerJob?.cancel()
            timerJob = scope.launch {
                while (isActive) {
                    ui.elapsed = SystemClock.elapsedRealtime() - base
                    delay(250)
                }
            }
        }
    }

    private fun resetTimer() {
        timerJob?.cancel()
        ui.timerRun = false
        ui.elapsed = 0L
    }

    /** อ่านสถานะจริงจากระบบ ปุ่มในแผงจะได้ไม่ติดไฟทั้งที่ยังไม่ได้เปิดจริง */
    private fun syncState() {
        scope.launch {
            val a = withContext(Dispatchers.IO) {
                Sh.run("settings get system screen_brightness_mode").out.trim().toIntOrNull()?.let { it == 1 }
            }
            a?.let { ui.auto = it }
        }
    }

    // ----- ค่าสถานะสด -----
    private fun startStats() {
        statJob = scope.launch {
            val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
            while (isActive) {
                val b = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                if (b != null) {
                    val lv = b.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
                    val sc = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    ui.bat = lv * 100 / sc
                    ui.temp = b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
                }
                val mi = ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                if (mi.totalMem > 0) ui.ram = (100 - mi.availMem * 100 / mi.totalMem).toInt()
                handleV?.invalidate()
                delay(2000)
            }
        }
    }
}

/*
=====================================================================
  ไฟล์อื่นที่ต้องเพิ่มนอกเหนือจาก MainActivity.kt (คัดลอกไปวางได้เลย)
=====================================================================

--- app/build.gradle.kts ---
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")   // Kotlin 2.0 ขึ้นไป
}
android {
    namespace = "com.turbospace.optimizer"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.turbospace.optimizer"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.savedstate:savedstate-ktx:1.2.1")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}

--- AndroidManifest.xml ---
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />

    <application
        android:label="TurboSpace"
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher"
        android:theme="@android:style/Theme.Material.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:screenOrientation="portrait">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <service
            android:name=".FloatService"
            android:exported="false"
            android:foregroundServiceType="specialUse">
            <property
                android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
                android:value="game_overlay_panel" />
        </service>

        <provider
            android:name="rikka.shizuku.ShizukuProvider"
            android:authorities="${applicationId}.shizuku"
            android:multiprocess="false"
            android:enabled="true"
            android:exported="true"
            android:permission="android.permission.INTERACT_ACROSS_USERS_FULL" />
    </application>
</manifest>

--- ไอคอนแอป (แบบ A พื้นกราไฟต์) ---

res/mipmap-anydpi-v26/ic_launcher.xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_mono" />
</adaptive-icon>

res/values/ic_launcher_background.xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="ic_launcher_background">#15171A</color>
</resources>

res/drawable/ic_launcher_foreground.xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path
        android:pathData="M39.89,75.42 A24,24 0 1,1 74.57,68.36"
        android:strokeColor="#B8BBBF" android:strokeWidth="9" android:strokeLineCap="round" />
    <path
        android:pathData="M54,56 L67,42"
        android:strokeColor="#D2452F" android:strokeWidth="10" android:strokeLineCap="round" />
    <path
        android:pathData="M54,50 A6,6 0 1,1 54,62 A6,6 0 1,1 54,50 Z"
        android:fillColor="#D2452F" />
</vector>

res/drawable/ic_launcher_mono.xml  (ไอคอนสีเดียว Android 13+)
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path
        android:pathData="M39.89,75.42 A24,24 0 1,1 74.57,68.36"
        android:strokeColor="#000000" android:strokeWidth="9" android:strokeLineCap="round" />
    <path
        android:pathData="M54,56 L67,42"
        android:strokeColor="#000000" android:strokeWidth="10" android:strokeLineCap="round" />
    <path
        android:pathData="M54,50 A6,6 0 1,1 54,62 A6,6 0 1,1 54,50 Z"
        android:fillColor="#000000" />
</vector>

--- ขั้นตอนใช้งาน ---
1. ติดตั้งและเปิดแอป Shizuku แล้วสตาร์ทบริการ (Wireless debugging หรือ root)
2. เปิดแอปเรา อนุญาตสิทธิ์แสดงทับแอปอื่น และ Shizuku
3. กดปุ่มบวก เลือกเกม กดไอคอนเกมเพื่อเปิดลิ้นชัก เลือก "ปรับแต่งแอป"
4. กด "สตาร์ท"
=====================================================================
*/
