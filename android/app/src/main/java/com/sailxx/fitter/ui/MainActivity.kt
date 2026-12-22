package com.sailxx.fitter.ui

import com.sailxx.fitter.data.tr
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.compose.material3.Icon
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.sailxx.fitter.data.AppState
import com.sailxx.fitter.data.FitterRepository
import com.sailxx.fitter.data.LiveSync
import com.sailxx.fitter.data.ThemePref
import com.sailxx.fitter.data.WidgetPrefs
import com.sailxx.fitter.notify.Reminders
import com.sailxx.fitter.widget.SyncWorker
import com.sailxx.fitter.widget.updateFitterWidgets
import com.sailxx.fitter.R
import kotlinx.coroutines.launch

const val BOT_URL = "https://t.me/FitterFoodBot"

/** Что попросили при запуске: виджет «Фото еды» передаёт add=camera. */
object Launch {
    const val EXTRA_ADD = "add"
    val add = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    fun read(intent: Intent?) {
        intent?.getStringExtra(EXTRA_ADD)?.let { add.value = it }
        intent?.removeExtra(EXTRA_ADD)
    }
}

fun openUrl(context: Context, url: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

class MainActivity : ComponentActivity() {
    private var started = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Сверху всегда светлое (экран входа или зелёная шапка) — значки строки состояния тёмные
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        FitterRepository.load(this)
        Launch.read(intent)
        ThemePref.load(this)
        WidgetPrefs.load(this)
        Reminders.schedule(this)
        setContent {
            val mode by ThemePref.mode.collectAsState()
            FitterTheme(mode) {
                val st by FitterRepository.state.collectAsState()
                // Вошли, пока экран открыт, — сразу включаем живую синхронизацию
                LaunchedEffect(st.loggedIn) { if (st.loggedIn && started) LiveSync.start(this@MainActivity) }
                Crossfade(st.loggedIn, animationSpec = tween(450), label = "screen") { logged ->
                    if (logged) Home(st) else LoginScreen()
                }
            }
        }
    }

    // Виджет «Фото еды» открывает уже запущенное приложение — сразу показываем камеру
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Launch.read(intent)
    }

    // Приложение на экране — держим живое соединение, свернули — закрываем
    override fun onStart() {
        super.onStart()
        started = true
        // Тема могла смениться вместе с системной — виджеты перекрашиваем под неё
        lifecycleScope.launch { updateFitterWidgets(this@MainActivity) }
        if (FitterRepository.token(this) != null) {
            LiveSync.start(this)
            SyncWorker.schedule(this) // виджеты обновляются в фоне раз в 15 минут
        }
    }

    override fun onStop() {
        started = false
        LiveSync.stop()
        super.onStop()
    }

    // Каждый раз при открытии подтягиваем свежие данные: пока приложение было свёрнуто, могли что-то записать
    override fun onResume() {
        super.onResume()
        if (FitterRepository.token(this) != null) lifecycleScope.launch { FitterRepository.refresh(this@MainActivity, reuseRecent = true) }
    }
}

private enum class Tab { Today, Tips, Workouts, Settings }

/** Главный экран: вкладки «Сегодня», «Советы», «Тренировки», «Настройки»; внизу панель с камерой посередине. */
@Composable
private fun Home(st: AppState) {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var adding by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) } // открыт редактор тренировки — панель прячем
    val request by Launch.add.collectAsState()
    LaunchedEffect(request) {
        if (request != null) { tab = Tab.Today; camera = request == "camera"; adding = true; Launch.add.value = null }
    }
    StatusBarIcons()
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            Crossfade(tab, animationSpec = tween(250), label = "tab") { t ->
                when (t) {
                    Tab.Today -> TodayScreen(st, onAdd = { adding = true }, onSettings = { tab = Tab.Settings })
                    Tab.Tips -> TipsScreen()
                    Tab.Workouts -> WorkoutsScreen(onEditing = { editing = it })
                    Tab.Settings -> SettingsScreen(st.summary, onBack = { tab = Tab.Today })
                }
            }
        }
        if (!(editing && tab == Tab.Workouts)) NavigationBar(tab, onTab = { tab = it }, onCamera = { camera = true; adding = true }, modifier = Modifier.align(Alignment.BottomCenter))
        if (adding) AddMealSheet(openCamera = camera, onClose = { adding = false; camera = false })
    }
}

/** Значки строки состояния: на тёмной теме светлые, на светлой тёмные. */
@Composable
private fun StatusBarIcons() {
    val dark = LocalTokens.current.dark
    val view = LocalView.current
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(dark) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
        onDispose { WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true }
    }
}

private val BarHeight = 68.dp
private val CamSize = 58.dp

/** Нижняя панель навигации с непрозрачной поверхностью. */
@Composable
private fun NavigationBar(tab: Tab, onTab: (Tab) -> Unit, onCamera: () -> Unit, modifier: Modifier) {
    val t = LocalTokens.current
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            .fillMaxWidth().height(BarHeight).clip(shape).background(t.card).border(1.dp, t.line, shape),
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavigationTab(R.drawable.ic_nav_home, tr("Сегодня", "Today"), tab == Tab.Today) { onTab(Tab.Today) }
            NavigationTab(R.drawable.ic_nav_tips, tr("Советы", "Tips"), tab == Tab.Tips) { onTab(Tab.Tips) }
            CameraButton(onCamera)
            NavigationTab(R.drawable.ic_nav_dumbbell, tr("Тренировки", "Workouts"), tab == Tab.Workouts) { onTab(Tab.Workouts) }
            NavigationTab(R.drawable.ic_nav_gear, tr("Настройки", "Settings"), tab == Tab.Settings) { onTab(Tab.Settings) }
        }
    }
}

/** Вкладка: активная выделена цветом и подложкой. */
@Composable
private fun NavigationTab(@DrawableRes icon: Int, label: String, active: Boolean, onClick: () -> Unit) {
    val t = LocalTokens.current
    val scale by animateFloatAsState(if (active) 1f else 0.92f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium), label = "s")
    val bubble by animateFloatAsState(if (active) 1f else 0f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow), label = "b")
    val press = remember { MutableInteractionSource() }
    Box(
        Modifier.size(50.dp).clip(CircleShape).semantics { selected = active; role = Role.Tab }.clickable(interactionSource = press, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.matchParentSize().graphicsLayer { alpha = bubble }
                .background(t.fill, CircleShape),
        )
        Icon(
            painterResource(icon), label, Modifier.size(24.dp).graphicsLayer { scaleX = scale; scaleY = scale },
            tint = if (active) (if (t.dark) Palette.G1 else Palette.G3) else t.hint,
        )
    }
}

/** Камера в центре панели с обратной связью при нажатии. */
@Composable
private fun CameraButton(onClick: () -> Unit) {
    val press = remember { MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium), label = "p")
    Box(
        Modifier.size(CamSize)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(Palette.G1)
            .clickable(interactionSource = press, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ic_nav_camera), tr("Сфотографировать еду", "Photograph food"), Modifier.size(26.dp), tint = Palette.HeroInk)
    }
}
