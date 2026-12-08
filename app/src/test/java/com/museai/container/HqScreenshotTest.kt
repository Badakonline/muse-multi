package com.museai.container

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.museai.container.ui.AccountFilter
import com.museai.container.ui.AccountStatus
import com.museai.container.ui.AccountSwitcherScreen
import com.museai.container.ui.DailyActivityPoint
import com.museai.container.ui.HomeTab
import com.museai.container.ui.HomeTelemetry
import com.museai.container.ui.HqColors
import com.museai.container.ui.MonitorPage
import com.museai.container.ui.MuseAccount
import com.museai.container.ui.MuseUsageQuota
import com.museai.container.ui.MuseVaultTheme
import com.museai.container.ui.SessionsPage
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tangkapan layar JVM (Robolectric native graphics) untuk membandingkan hasil restyle
 * dengan spesifikasi desain HQ.
 * Jalankan: ./gradlew :app:testDebugUnitTest --tests "*HqScreenshotTest*"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w390dp-h844dp-xhdpi")
class HqScreenshotTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val accounts = listOf(
        MuseAccount(
            id = "a1", label = "Akun Utama", accentId = "mint", openCount = 12,
            lastOpenedText = "2 jam lalu", status = AccountStatus.ACTIVE,
            detectedName = "kevin@muse.ai", unreadCount = 3, pendingApprovalsCount = 1,
            vmState = "RUNNING", vmName = "muse-vm-01",
            scheduledTasks = listOf("Rangkum harian", "Cek feed"),
            usageQuota = MuseUsageQuota(
                planName = "Pro Weekly",
                weeklyUsedPercent = 62,
                weeklyResetText = "Sen, 12 Jan",
                additionalUsedPercent = 18,
                additionalLeftText = "82 rb token",
                syncedAtText = "5 menit lalu"
            )
        ),
        MuseAccount(
            id = "a2", label = "Riset Pasar", accentId = "amber", openCount = 4,
            lastOpenedText = "kemarin", detectedName = "riset@muse.ai", unreadCount = 0
        ),
        MuseAccount(
            id = "a3", label = "Konten Video", accentId = "coral", openCount = 1,
            lastOpenedText = "3 hari lalu", sessionExpired = true
        )
    )

    private val telemetry = HomeTelemetry(
        appHeapUsedMb = 186, appHeapMaxMb = 512,
        deviceRamUsedGb = 7.4f, deviceRamTotalGb = 16f, deviceRamPercent = 46,
        profileStorageBytes = 184_000_000L, deviceFreeGb = 128f,
        webViewVersion = "131.0.6778.135", multiProfileSupported = true,
        warmWebViewCount = 2, cookieProfileCount = 3,
        museOnline = true, museLatencyMs = 84, museHttpStatus = 200,
        isProbing = false, lastUpdatedText = "22:18"
    )

    private val activity = listOf(
        DailyActivityPoint("Sen", 3), DailyActivityPoint("Sel", 6),
        DailyActivityPoint("Rab", 2), DailyActivityPoint("Kam", 8),
        DailyActivityPoint("Jum", 5), DailyActivityPoint("Sab", 1),
        DailyActivityPoint("Min", 4)
    )

    private fun frame(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent {
            MuseVaultTheme {
                Box(Modifier.fillMaxSize().background(HqColors.Bg)) { content() }
            }
        }
        compose.waitForIdle()
    }

    private fun shot(name: String) {
        compose.mainClock.advanceTimeBy(1_500L)
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val dir = File("build/screenshots").apply { mkdirs() }
        FileOutputStream(File(dir, name)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("SHOT $name ${view.width}x${view.height}")
    }

    @Test
    fun akun() {
        frame {
            AccountSwitcherScreen(
                accounts = accounts,
                selectedHomeTab = HomeTab.ACCOUNTS,
                selectedFilter = AccountFilter.ALL,
                telemetry = telemetry,
                dailyActivity = activity,
                warmAccountIds = setOf("a1", "a2"),
                cookieAccountIds = setOf("a1", "a2", "a3"),
                onHomeTabSelected = {},
                onFilterSelected = {},
                onRefreshTelemetry = {},
                onOpenAccount = {},
                onAddAccountClick = {},
                onRenameAccount = { _, _ -> },
                onResetSession = {},
                onDeleteAccount = {},
                onCloseWarmTab = {},
                onCloseAllWarmTabs = {}
            )
        }
        shot("01-akun.png")
    }

    @Test
    fun akunDuaProfil() {
        frame {
            AccountSwitcherScreen(
                accounts = accounts.take(2),
                selectedHomeTab = HomeTab.ACCOUNTS,
                selectedFilter = AccountFilter.ALL,
                telemetry = telemetry,
                dailyActivity = activity,
                warmAccountIds = setOf("a1"),
                cookieAccountIds = setOf("a1", "a2"),
                onHomeTabSelected = {},
                onFilterSelected = {},
                onRefreshTelemetry = {},
                onOpenAccount = {},
                onAddAccountClick = {},
                onRenameAccount = { _, _ -> },
                onResetSession = {},
                onDeleteAccount = {},
                onCloseWarmTab = {},
                onCloseAllWarmTabs = {}
            )
        }
        compose.onRoot().performTouchInput { swipeUp() }
        compose.waitForIdle()
        shot("01b-akun-footer.png")
    }

    @Test
    fun monitor() {
        frame {
            MonitorPage(
                accounts = accounts,
                telemetry = telemetry,
                dailyActivity = activity,
                onRefreshTelemetry = {}
            )
        }
        shot("02-monitor.png")
    }

    @Test
    fun monitorBawah() {
        frame {
            MonitorPage(
                accounts = accounts,
                telemetry = telemetry,
                dailyActivity = activity,
                onRefreshTelemetry = {}
            )
        }
        repeat(2) {
            compose.onRoot().performTouchInput { swipeUp() }
            compose.waitForIdle()
        }
        shot("02b-monitor-bawah.png")
    }

    @Test
    @Config(qualifiers = "w360dp-h804dp-xxhdpi")
    fun hubHpBoss() {
        frame {
            AccountSwitcherScreen(
                accounts = accounts,
                selectedHomeTab = HomeTab.HUB,
                selectedFilter = AccountFilter.ALL,
                telemetry = telemetry,
                dailyActivity = activity,
                warmAccountIds = setOf("a1"),
                cookieAccountIds = setOf("a1", "a2"),
                onHomeTabSelected = {},
                onFilterSelected = {},
                onRefreshTelemetry = {},
                onOpenAccount = {},
                onAddAccountClick = {},
                onRenameAccount = { _, _ -> },
                onResetSession = {},
                onDeleteAccount = {},
                onCloseWarmTab = {},
                onCloseAllWarmTabs = {}
            )
        }
        shot("hp-00-hub.png")
    }

    @Test
    @Config(qualifiers = "w360dp-h804dp-xxhdpi")
    fun akunHpBoss() {
        frame {
            AccountSwitcherScreen(
                accounts = accounts,
                selectedHomeTab = HomeTab.ACCOUNTS,
                selectedFilter = AccountFilter.ALL,
                telemetry = telemetry,
                dailyActivity = activity,
                warmAccountIds = setOf("a1", "a2"),
                cookieAccountIds = setOf("a1", "a2", "a3"),
                onHomeTabSelected = {},
                onFilterSelected = {},
                onRefreshTelemetry = {},
                onOpenAccount = {},
                onAddAccountClick = {},
                onRenameAccount = { _, _ -> },
                onResetSession = {},
                onDeleteAccount = {},
                onCloseWarmTab = {},
                onCloseAllWarmTabs = {}
            )
        }
        shot("hp-01-akun.png")
    }

    @Test
    @Config(qualifiers = "w360dp-h804dp-xxhdpi")
    fun monitorHpBoss() {
        frame {
            MonitorPage(
                accounts = accounts,
                telemetry = telemetry,
                dailyActivity = activity,
                onRefreshTelemetry = {}
            )
        }
        shot("hp-02-monitor.png")
        repeat(2) {
            compose.onRoot().performTouchInput { swipeUp() }
            compose.waitForIdle()
        }
        shot("hp-02b-monitor-bawah.png")
    }

    @Test
    @Config(qualifiers = "w360dp-h804dp-xxhdpi")
    fun sesiHpBoss() {
        frame {
            SessionsPage(
                accounts = accounts,
                telemetry = telemetry,
                warmAccountIds = setOf("a1", "a2"),
                cookieAccountIds = setOf("a1", "a2", "a3"),
                onRefreshTelemetry = {},
                onOpenAccount = {},
                onCloseWarmTab = {},
                onCloseAllWarmTabs = {},
                onResetSession = {}
            )
        }
        shot("hp-03-sesi.png")
    }

    @Test
    fun sesi() {
        frame {
            SessionsPage(
                accounts = accounts,
                telemetry = telemetry,
                warmAccountIds = setOf("a1", "a2"),
                cookieAccountIds = setOf("a1", "a2", "a3"),
                onRefreshTelemetry = {},
                onOpenAccount = {},
                onCloseWarmTab = {},
                onCloseAllWarmTabs = {},
                onResetSession = {}
            )
        }
        shot("03-sesi.png")
    }
}
