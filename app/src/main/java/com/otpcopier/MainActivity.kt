package com.otpcopier

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DEFAULT_SAMAN_SAMPLE =
    "بانک سامان\nخريد\nاعتبارسنجی ایران\nمبلغ 330,000 ريال\nرمز 689014\nزمان اعتبار رمز 21:42:35"

private const val DEFAULT_ENGLISH_SAMPLE =
    "Your verification code is: 482910\nValid for 2 minutes."

private val EmeraldLightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF042F2E),
    secondary = Color(0xFF115E59),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F4F1),
    onSecondaryContainer = Color(0xFF0F3F3C),
    background = Color(0xFFF6F9F8),
    onBackground = Color(0xFF111817),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111817),
    surfaceVariant = Color(0xFFE8F0EE),
    onSurfaceVariant = Color(0xFF445452),
    outline = Color(0xFFB8C7C4),
    error = Color(0xFFB91C1C),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val EmeraldDarkColors = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0B1211),
    onBackground = Color(0xFFE5EEEC),
    surface = Color(0xFF131D1B),
    onSurface = Color(0xFFE5EEEC),
    surfaceVariant = Color(0xFF1E2C2A),
    onSurfaceVariant = Color(0xFF9FB2AF),
    outline = Color(0xFF344744),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        }
        enableEdgeToEdge()
        setContent {
            val darkTheme = isSystemInDarkTheme()
            MaterialTheme(colorScheme = if (darkTheme) EmeraldDarkColors else EmeraldLightColors) {
                KodgirScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KodgirScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasNotificationAccess by remember {
        mutableStateOf(ClipboardHelper.isNotificationListenerEnabled(context))
    }
    var isBatteryUnrestricted by remember {
        mutableStateOf(ClipboardHelper.isIgnoringBatteryOptimizations(context))
    }
    var areNotificationsEnabled by remember {
        mutableStateOf(ClipboardHelper.areNotificationsEnabled(context))
    }
    val isListenerConnected by OtpNotificationListenerService.isConnected.collectAsStateWithLifecycle()
    var showDisconnectedWarning by remember { mutableStateOf(false) }
    val needsOemAutostart = remember { ClipboardHelper.needsOemAutostartGuidance() }
    val appVersion = remember { ClipboardHelper.getAppVersionName(context) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        areNotificationsEnabled = granted || ClipboardHelper.areNotificationsEnabled(context)
        if (!areNotificationsEnabled) {
            ClipboardHelper.openAppNotificationSettings(context)
        }
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationAccess = ClipboardHelper.isNotificationListenerEnabled(context)
                isBatteryUnrestricted = ClipboardHelper.isIgnoringBatteryOptimizations(context)
                areNotificationsEnabled = ClipboardHelper.areNotificationsEnabled(context)
                if (hasNotificationAccess) {
                    ListenerKeepAlive.schedule(context)
                    ListenerKeepAlive.rebindIfNeeded(context, forceToggle = false)
                } else {
                    ListenerKeepAlive.cancel(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val autoCopyEnabled by OtpStore.autoCopyEnabledFlow(context)
        .collectAsStateWithLifecycle(initialValue = true)
    val autoClearEnabled by OtpStore.autoClearClipboardFlow(context)
        .collectAsStateWithLifecycle(initialValue = false)
    val autoMarkReadEnabled by OtpStore.autoMarkReadFlow(context)
        .collectAsStateWithLifecycle(initialValue = false)
    val keepAliveEnabled by OtpStore.keepAliveNotificationFlow(context)
        .collectAsStateWithLifecycle(initialValue = false)
    val recentCodes by OtpStore.recentCodesFlow(context)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val mutedPackages by OtpStore.mutedPackagesFlow(context)
        .collectAsStateWithLifecycle(initialValue = emptyMap())

    val initialSample = remember {
        if (Locale.getDefault().language == "fa") DEFAULT_SAMAN_SAMPLE else DEFAULT_ENGLISH_SAMPLE
    }
    var sandboxInput by rememberSaveable { mutableStateOf(initialSample) }
    var testedCode by rememberSaveable { mutableStateOf<String?>(OtpExtractor.extract(initialSample)) }
    var hasTested by rememberSaveable { mutableStateOf(true) }
    var copiedFeedbackKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(hasNotificationAccess, isListenerConnected) {
        if (!hasNotificationAccess || isListenerConnected) {
            showDisconnectedWarning = false
            return@LaunchedEffect
        }
        delay(800)
        if (!OtpNotificationListenerService.isConnected.value) {
            ListenerKeepAlive.rebindIfNeeded(context, forceToggle = true)
        }
        delay(1200)
        if (!OtpNotificationListenerService.isConnected.value) {
            showDisconnectedWarning = true
        }
    }

    LaunchedEffect(copiedFeedbackKey) {
        if (copiedFeedbackKey != null) {
            delay(1500)
            copiedFeedbackKey = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.top_bar_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    StatusPill(
                        active = hasNotificationAccess && autoCopyEnabled,
                        hasAccess = hasNotificationAccess,
                        isDisconnected = hasNotificationAccess && showDisconnectedWarning && !isListenerConnected
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "hero_status") {
                HeroStatusCard(
                    hasAccess = hasNotificationAccess,
                    autoCopyEnabled = autoCopyEnabled,
                    autoClearEnabled = autoClearEnabled,
                    autoMarkReadEnabled = autoMarkReadEnabled,
                    keepAliveEnabled = keepAliveEnabled,
                    onToggleAutoCopy = { checked ->
                        scope.launch { OtpStore.setAutoCopyEnabled(context, checked) }
                    },
                    onToggleAutoClear = { checked ->
                        scope.launch { OtpStore.setAutoClearClipboard(context, checked) }
                    },
                    onToggleAutoMarkRead = { checked ->
                        scope.launch { OtpStore.setAutoMarkRead(context, checked) }
                    },
                    onToggleKeepAlive = { checked ->
                        scope.launch { OtpStore.setKeepAliveNotification(context, checked) }
                        if (checked && !areNotificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onOpenNotificationSettings = {
                        ClipboardHelper.openNotificationListenerSettings(context)
                    },
                    onOpenAppInfo = {
                        ClipboardHelper.openAppInfoSettings(context)
                    }
                )
            }

            if (hasNotificationAccess && showDisconnectedWarning && !isListenerConnected) {
                item(key = "listener_disconnected_tip") {
                    TipCard(
                        title = stringResource(R.string.listener_disconnected_title),
                        description = stringResource(R.string.listener_disconnected_desc),
                        actionLabel = stringResource(R.string.btn_reconnect),
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        onAction = {
                            scope.launch {
                                ListenerKeepAlive.rebindIfNeeded(context, forceToggle = true)
                                delay(1200)
                                if (!OtpNotificationListenerService.isConnected.value) {
                                    ClipboardHelper.openNotificationListenerSettings(context)
                                }
                            }
                        }
                    )
                }
            }

            if (hasNotificationAccess && !areNotificationsEnabled) {
                item(key = "toast_tip") {
                    TipCard(
                        title = stringResource(R.string.toast_tip_title),
                        description = stringResource(R.string.toast_tip_desc),
                        actionLabel = stringResource(R.string.btn_enable),
                        onAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                ClipboardHelper.openAppNotificationSettings(context)
                            }
                        }
                    )
                }
            }

            if (hasNotificationAccess && !isBatteryUnrestricted) {
                item(key = "battery_tip") {
                    TipCard(
                        title = stringResource(R.string.battery_tip_title),
                        description = stringResource(R.string.battery_tip_desc),
                        actionLabel = stringResource(R.string.btn_configure),
                        onAction = {
                            ClipboardHelper.openBatteryOptimizationSettings(context)
                        }
                    )
                }
            }

            if (hasNotificationAccess && needsOemAutostart) {
                item(key = "oem_autostart_tip") {
                    TipCard(
                        title = stringResource(R.string.btn_xiaomi_autostart),
                        description = stringResource(R.string.xiaomi_autostart_tip),
                        actionLabel = stringResource(R.string.btn_configure),
                        onAction = {
                            ClipboardHelper.openOemAutostartSettings(context)
                        }
                    )
                }
            }

            if (hasNotificationAccess && Build.VERSION.SDK_INT >= 35) {
                item(key = "android15_tip") {
                    TipCard(
                        title = stringResource(R.string.android15_tip_title),
                        description = stringResource(R.string.android15_tip_desc),
                        actionLabel = stringResource(R.string.btn_configure),
                        onAction = {
                            ClipboardHelper.openAppNotificationSettings(context)
                        }
                    )
                }
            }

            item(key = "history_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.history_header, recentCodes.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (recentCodes.isNotEmpty()) {
                        TextButton(
                            onClick = { scope.launch { OtpStore.clearHistory(context) } },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Trash,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.btn_clear))
                        }
                    }
                }
            }

            if (mutedPackages.isNotEmpty()) {
                item(key = "muted_apps") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mutedPackages.entries.toList(), key = { it.key }) { (pkg, label) ->
                            FilterChip(
                                selected = true,
                                onClick = { scope.launch { OtpStore.unmutePackage(context, pkg) } },
                                label = { Text(stringResource(R.string.muted_prefix, label)) }
                            )
                        }
                    }
                }
            }

            if (recentCodes.isEmpty()) {
                item(key = "history_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = stringResource(R.string.history_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = recentCodes,
                    key = { index, record -> "${index}_${record.timestampMs}_${record.code}" }
                ) { index, record ->
                    val itemKey = "${index}_${record.timestampMs}_${record.code}"
                    RecentCodeRow(
                        record = record,
                        justCopied = copiedFeedbackKey == itemKey,
                        onCopy = {
                            ClipboardHelper.copyOtp(context, record.code, autoClear = autoClearEnabled)
                            copiedFeedbackKey = itemKey
                        },
                        onDelete = {
                            scope.launch { OtpStore.removeRecord(context, record) }
                        },
                        onMuteApp = if (record.packageName.isNotBlank()) {
                            {
                                scope.launch {
                                    OtpStore.mutePackage(context, record.packageName, record.source)
                                }
                            }
                        } else {
                            null
                        }
                    )
                }
            }

            item(key = "sandbox_tester") {
                SandboxTesterCard(
                    input = sandboxInput,
                    onInputChange = { sandboxInput = it },
                    hasTested = hasTested,
                    extractedCode = testedCode,
                    justCopied = copiedFeedbackKey == "sandbox",
                    onSelectSample = { sample ->
                        sandboxInput = sample
                        testedCode = OtpExtractor.extract(sample)
                        hasTested = true
                    },
                    onTest = {
                        testedCode = OtpExtractor.extract(sandboxInput)
                        hasTested = true
                    },
                    onClear = {
                        sandboxInput = ""
                        testedCode = null
                        hasTested = false
                    },
                    onCopyCode = { code ->
                        ClipboardHelper.copyOtp(context, code, autoClear = autoClearEnabled)
                        copiedFeedbackKey = "sandbox"
                    }
                )
            }

            item(key = "support_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (appVersion.isNotBlank()) {
                            Text(
                                text = stringResource(R.string.version_label, appVersion),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { ClipboardHelper.openUpdateCheckPage(context) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(stringResource(R.string.btn_check_updates))
                        }
                    }
                    Text(
                        text = stringResource(R.string.support_footer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(active: Boolean, hasAccess: Boolean, isDisconnected: Boolean = false) {
    val bgColor = when {
        !hasAccess || isDisconnected -> MaterialTheme.colorScheme.errorContainer
        active -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fgColor = when {
        !hasAccess || isDisconnected -> MaterialTheme.colorScheme.onErrorContainer
        active -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val label = when {
        !hasAccess -> stringResource(R.string.status_needs_permission)
        isDisconnected -> stringResource(R.string.status_disconnected)
        active -> stringResource(R.string.status_active)
        else -> stringResource(R.string.status_paused)
    }

    Surface(
        modifier = Modifier.padding(end = 12.dp),
        shape = CircleShape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(fgColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fgColor
            )
        }
    }
}

@Composable
private fun HeroStatusCard(
    hasAccess: Boolean,
    autoCopyEnabled: Boolean,
    autoClearEnabled: Boolean,
    autoMarkReadEnabled: Boolean,
    keepAliveEnabled: Boolean,
    onToggleAutoCopy: (Boolean) -> Unit,
    onToggleAutoClear: (Boolean) -> Unit,
    onToggleAutoMarkRead: (Boolean) -> Unit,
    onToggleKeepAlive: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    val containerColor = if (hasAccess) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = if (hasAccess) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = contentColor.copy(alpha = 0.12f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hasAccess) AppIcons.ShieldCheck else AppIcons.ShieldAlert,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = contentColor
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (hasAccess) R.string.access_enabled_title else R.string.access_disabled_title
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(
                            if (hasAccess) R.string.access_enabled_desc else R.string.access_disabled_desc
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.85f)
                    )
                }
            }

            if (hasAccess) {
                HorizontalDivider(color = contentColor.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.auto_copy_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(
                                if (autoCopyEnabled) R.string.auto_copy_enabled_desc else R.string.auto_copy_disabled_desc
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.8f)
                        )
                    }
                    Switch(
                        checked = autoCopyEnabled,
                        onCheckedChange = onToggleAutoCopy
                    )
                }
                HorizontalDivider(color = contentColor.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.auto_clear_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(
                                if (autoClearEnabled) R.string.auto_clear_enabled_desc else R.string.auto_clear_disabled_desc
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.8f)
                        )
                    }
                    Switch(
                        checked = autoClearEnabled,
                        onCheckedChange = onToggleAutoClear
                    )
                }
                HorizontalDivider(color = contentColor.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.auto_mark_read_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(
                                if (autoMarkReadEnabled) R.string.auto_mark_read_enabled_desc else R.string.auto_mark_read_disabled_desc
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.8f)
                        )
                    }
                    Switch(
                        checked = autoMarkReadEnabled,
                        onCheckedChange = onToggleAutoMarkRead
                    )
                }
                HorizontalDivider(color = contentColor.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.keep_alive_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(
                                if (keepAliveEnabled) R.string.keep_alive_enabled_desc else R.string.keep_alive_disabled_desc
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.8f)
                        )
                    }
                    Switch(
                        checked = keepAliveEnabled,
                        onCheckedChange = onToggleKeepAlive
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenNotificationSettings,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = contentColor,
                            contentColor = containerColor
                        )
                    ) {
                        Text(stringResource(R.string.btn_enable_access))
                    }
                    OutlinedButton(
                        onClick = onOpenAppInfo,
                        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
                    ) {
                        Text(stringResource(R.string.btn_app_info))
                    }
                }
                Text(
                    text = stringResource(R.string.restricted_settings_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun TipCard(
    title: String,
    description: String,
    actionLabel: String,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = AppIcons.Battery,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            FilledTonalButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun RecentCodeRow(
    record: OtpRecord,
    justCopied: Boolean,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onMuteApp: (() -> Unit)?
) {
    val formattedTime = remember(record.timestampMs) {
        if (record.timestampMs <= 0L) "" else {
            DateUtils.getRelativeTimeSpanString(
                record.timestampMs,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            ).toString()
        }
    }

    Card(
        onClick = onCopy,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = record.code,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            letterSpacing = 2.sp
                        ),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = listOf(record.source, formattedTime)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onMuteApp != null) {
                    IconButton(onClick = onMuteApp, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = AppIcons.Mute,
                            contentDescription = stringResource(R.string.cd_mute_app),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = AppIcons.Trash,
                        contentDescription = stringResource(R.string.cd_delete_code),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                FilledTonalButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (justCopied) AppIcons.Check else AppIcons.Copy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(if (justCopied) R.string.btn_copied else R.string.btn_copy),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun SandboxTesterCard(
    input: String,
    onInputChange: (String) -> Unit,
    hasTested: Boolean,
    extractedCode: String?,
    justCopied: Boolean,
    onSelectSample: (String) -> Unit,
    onTest: () -> Unit,
    onClear: () -> Unit,
    onCopyCode: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.sandbox_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = input == DEFAULT_SAMAN_SAMPLE,
                    onClick = { onSelectSample(DEFAULT_SAMAN_SAMPLE) },
                    label = { Text(stringResource(R.string.sample_saman_chip)) }
                )
                FilterChip(
                    selected = input == DEFAULT_ENGLISH_SAMPLE,
                    onClick = { onSelectSample(DEFAULT_ENGLISH_SAMPLE) },
                    label = { Text(stringResource(R.string.sample_english_chip)) }
                )
            }

            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                label = { Text(stringResource(R.string.sandbox_input_label)) },
                minLines = 4,
                maxLines = 8
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTest,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.btn_test_extraction))
                }
                OutlinedButton(
                    onClick = onClear,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.btn_clear))
                }
            }

            AnimatedVisibility(visible = hasTested) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (extractedCode != null) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                    }
                ) {
                    if (extractedCode != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.sandbox_code_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = extractedCode,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            letterSpacing = 1.5.sp
                                        ),
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = { onCopyCode(extractedCode) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = if (justCopied) AppIcons.Check else AppIcons.Copy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(if (justCopied) R.string.btn_copied else R.string.btn_copy),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.sandbox_no_code),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

private object AppIcons {
    val ShieldCheck: ImageVector by lazy {
        ImageVector.Builder(
            name = "ShieldCheck",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(19f, 6f)
                verticalLineTo(11.5f)
                curveTo(19f, 16.2f, 15.9f, 19.9f, 12f, 21f)
                curveTo(8.1f, 19.9f, 5f, 16.2f, 5f, 11.5f)
                verticalLineTo(6f)
                close()
                moveTo(9f, 12.5f)
                lineTo(11f, 14.5f)
                lineTo(15.5f, 10f)
            }
        }.build()
    }

    val ShieldAlert: ImageVector by lazy {
        ImageVector.Builder(
            name = "ShieldAlert",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(19f, 6f)
                verticalLineTo(11.5f)
                curveTo(19f, 16.2f, 15.9f, 19.9f, 12f, 21f)
                curveTo(8.1f, 19.9f, 5f, 16.2f, 5f, 11.5f)
                verticalLineTo(6f)
                close()
                moveTo(12f, 8.5f)
                verticalLineTo(12.5f)
                moveTo(12f, 16f)
                horizontalLineTo(12.01f)
            }
        }.build()
    }

    val Copy: ImageVector by lazy {
        ImageVector.Builder(
            name = "Copy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f)
                horizontalLineTo(19f)
                verticalLineTo(19f)
                horizontalLineTo(9f)
                close()
                moveTo(5f, 15f)
                horizontalLineTo(4f)
                verticalLineTo(5f)
                horizontalLineTo(14f)
                verticalLineTo(6f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder(
            name = "Check",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f)
                lineTo(9.5f, 17f)
                lineTo(19f, 7.5f)
            }
        }.build()
    }

    val Battery: ImageVector by lazy {
        ImageVector.Builder(
            name = "Battery",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 8f)
                horizontalLineTo(18f)
                verticalLineTo(16f)
                horizontalLineTo(3f)
                close()
                moveTo(21f, 10.5f)
                verticalLineTo(13.5f)
                moveTo(11f, 10f)
                lineTo(9f, 12f)
                horizontalLineTo(12f)
                lineTo(10f, 14f)
            }
        }.build()
    }

    val Trash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Trash",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f)
                horizontalLineTo(20f)
                moveTo(9f, 4f)
                horizontalLineTo(15f)
                moveTo(6f, 7f)
                lineTo(7f, 20f)
                horizontalLineTo(17f)
                lineTo(18f, 7f)
            }
        }.build()
    }

    val Mute: ImageVector by lazy {
        ImageVector.Builder(
            name = "Mute",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 8f)
                curveTo(18f, 4.7f, 15.3f, 2f, 12f, 2f)
                curveTo(8.7f, 2f, 6f, 4.7f, 6f, 8f)
                verticalLineTo(15f)
                lineTo(4f, 17f)
                horizontalLineTo(20f)
                lineTo(18f, 15f)
                moveTo(3f, 3f)
                lineTo(21f, 21f)
            }
        }.build()
    }
}
