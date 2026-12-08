package com.museai.container.ui

import androidx.compose.ui.graphics.RectangleShape

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun AccountSwitcherScreen(
    accounts: List<MuseAccount>,
    selectedHomeTab: HomeTab,
    selectedFilter: AccountFilter,
    telemetry: HomeTelemetry,
    dailyActivity: List<DailyActivityPoint>,
    warmAccountIds: Set<String>,
    cookieAccountIds: Set<String>,
    onHomeTabSelected: (HomeTab) -> Unit,
    onFilterSelected: (AccountFilter) -> Unit,
    onRefreshTelemetry: () -> Unit,
    onOpenAccount: (MuseAccount) -> Unit,
    onAddAccountClick: () -> Unit,
    onRenameAccount: (MuseAccount, String) -> Unit,
    onResetSession: (MuseAccount) -> Unit,
    onDeleteAccount: (MuseAccount) -> Unit,
    onCloseWarmTab: (MuseAccount) -> Unit,
    onCloseAllWarmTabs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var renamingAccount by remember { mutableStateOf<MuseAccount?>(null) }
    var resettingAccount by remember { mutableStateOf<MuseAccount?>(null) }
    var deletingAccount by remember { mutableStateOf<MuseAccount?>(null) }

    MonitorCanvasBackground(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = selectedHomeTab,
                animationSpec = tween(durationMillis = 150),
                label = "home_tab_crossfade"
            ) { tab ->
                when (tab) {
                    HomeTab.HUB -> HubPage(
                        accounts = accounts,
                        cookieAccountIds = cookieAccountIds,
                        warmAccountIds = warmAccountIds,
                        onOpenAccount = onOpenAccount,
                        onAddAccountClick = onAddAccountClick
                    )

                    HomeTab.ACCOUNTS -> AccountsPage(
                        accounts = accounts,
                        selectedFilter = selectedFilter,
                        telemetry = telemetry,
                        warmAccountIds = warmAccountIds,
                        cookieAccountIds = cookieAccountIds,
                        onFilterSelected = onFilterSelected,
                        onRefreshTelemetry = onRefreshTelemetry,
                        onOpenAccount = onOpenAccount,
                        onAddAccountClick = onAddAccountClick,
                        onRename = { renamingAccount = it },
                        onReset = { resettingAccount = it },
                        onDelete = { deletingAccount = it }
                    )

                    HomeTab.MONITOR -> MonitorPage(
                        accounts = accounts,
                        telemetry = telemetry,
                        dailyActivity = dailyActivity,
                        onRefreshTelemetry = onRefreshTelemetry
                    )

                    HomeTab.SESSIONS -> SessionsPage(
                        accounts = accounts,
                        telemetry = telemetry,
                        warmAccountIds = warmAccountIds,
                        cookieAccountIds = cookieAccountIds,
                        onRefreshTelemetry = onRefreshTelemetry,
                        onOpenAccount = onOpenAccount,
                        onCloseWarmTab = onCloseWarmTab,
                        onCloseAllWarmTabs = onCloseAllWarmTabs,
                        onResetSession = { resettingAccount = it }
                    )
                }
            }

            // Floating Mobile Bottom Nav Dock + Quick Add FAB (on Akun tab)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(HqColors.Bg)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MobileFloatingNavDock(
                        selectedTab = selectedHomeTab,
                        accountsCount = accounts.size,
                        warmCount = warmAccountIds.size,
                        museOnline = telemetry.museOnline,
                        onTabSelected = onHomeTabSelected,
                        modifier = Modifier.weight(1f)
                    )

                    if (selectedHomeTab == HomeTab.ACCOUNTS) {
                        Surface(
                            onClick = onAddAccountClick,
                            shape = RectangleShape,
                            color = MuseColors.Yellow,
                            border = BorderStroke(3.dp, HqColors.Border),
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .padding(
                                        horizontal = if (LocalConfiguration.current.screenWidthDp < 380) 12.dp else 16.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Tambah Akun",
                                    tint = HqColors.OnAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                if (LocalConfiguration.current.screenWidthDp >= 380) {
                                    Text(
                                        text = "TAMBAH",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = HqColors.OnAccent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renamingAccount?.let { target ->
        RenameAccountDialog(
            account = target,
            onDismiss = { renamingAccount = null },
            onConfirm = { newLabel ->
                onRenameAccount(target, newLabel)
                renamingAccount = null
            }
        )
    }

    resettingAccount?.let { target ->
        ConfirmActionDialog(
            title = "Reset Sesi Akun?",
            message = "Cookie dan penyimpanan lokal untuk \"${target.label}\" akan dibersihkan. Anda perlu login ulang ke muse.ai pada profil ini.",
            confirmLabel = "Reset Sesi",
            isDestructive = true,
            onDismiss = { resettingAccount = null },
            onConfirm = {
                onResetSession(target)
                resettingAccount = null
            }
        )
    }

    deletingAccount?.let { target ->
        ConfirmActionDialog(
            title = "Hapus Profil Akun?",
            message = "Profil \"${target.label}\" beserta seluruh data sesinya akan dihapus permanen dari perangkat ini.",
            confirmLabel = "Hapus",
            isDestructive = true,
            onDismiss = { deletingAccount = null },
            onConfirm = {
                onDeleteAccount(target)
                deletingAccount = null
            }
        )
    }
}

@Composable
private fun AccountsPage(
    accounts: List<MuseAccount>,
    selectedFilter: AccountFilter,
    telemetry: HomeTelemetry,
    warmAccountIds: Set<String>,
    cookieAccountIds: Set<String>,
    onFilterSelected: (AccountFilter) -> Unit,
    onRefreshTelemetry: () -> Unit,
    onOpenAccount: (MuseAccount) -> Unit,
    onAddAccountClick: () -> Unit,
    onRename: (MuseAccount) -> Unit,
    onReset: (MuseAccount) -> Unit,
    onDelete: (MuseAccount) -> Unit
) {
    val activeCount = remember(accounts) { accounts.count { it.status == AccountStatus.ACTIVE } }
    val newCount = remember(accounts) { accounts.count { it.status == AccountStatus.NEW } }
    val maxOpens = remember(accounts) { accounts.maxOfOrNull { it.openCount }?.coerceAtLeast(1) ?: 1 }

    val filteredAccounts = remember(accounts, selectedFilter) {
        when (selectedFilter) {
            AccountFilter.ALL -> accounts
            AccountFilter.ACTIVE -> accounts.filter { it.status == AccountStatus.ACTIVE }
            AccountFilter.NEW -> accounts.filter { it.status == AccountStatus.NEW }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "accounts_header", contentType = "header") {
            MonitorHeaderBlock(
                eyebrow = "MUSE MULTI • CONSOLE",
                title = "Muse Multi",
                subtitle = "Multi-Profile Container • muse.ai",
                telemetry = telemetry,
                onRefresh = onRefreshTelemetry
            )
        }

        item(key = "filter_section", contentType = "filter_section") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Node Profil Akun",
                        style = MaterialTheme.typography.titleMedium,
                        color = MuseColors.Ink
                    )
                    Surface(
                        shape = RectangleShape,
                        color = MuseColors.SurfaceWhite,
                        border = BorderStroke(1.dp, MuseColors.BorderSubtle)
                    ) {
                        Text(
                            text = "${filteredAccounts.size}/${accounts.size} profil",
                            style = MaterialTheme.typography.labelMedium,
                            color = MuseColors.TealInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                DarkPillFilterDock(
                    selectedFilter = selectedFilter,
                    allCount = accounts.size,
                    activeCount = activeCount,
                    newCount = newCount,
                    onFilterSelected = onFilterSelected
                )
            }
        }

        if (filteredAccounts.isEmpty()) {
            item(key = "empty_state", contentType = "empty_state") {
                EmptyAccountsCard(
                    isFiltered = selectedFilter != AccountFilter.ALL,
                    onAddClick = onAddAccountClick
                )
            }
        } else {
            itemsIndexed(
                items = filteredAccounts,
                key = { _, account -> account.id },
                contentType = { _, _ -> "account_card" }
            ) { index, account ->
                HqEnter(index = index) {
                    AccountProfileCard(
                        account = account,
                        isWarmInRam = account.id in warmAccountIds,
                        hasSavedCookie = account.id in cookieAccountIds,
                        maxOpens = maxOpens,
                        onOpen = { onOpenAccount(account) },
                        onRename = { onRename(account) },
                        onReset = { onReset(account) },
                        onDelete = { onDelete(account) }
                    )
                }
            }

            item(key = "accounts_footer", contentType = "footer") {
                AccountsFooterCard(
                    accountsCount = accounts.size,
                    warmCount = warmAccountIds.size,
                    cookieCount = cookieAccountIds.size,
                    onAddClick = onAddAccountClick
                )
            }
        }
    }
}

@Composable
private fun AccountsFooterCard(
    accountsCount: Int,
    warmCount: Int,
    cookieCount: Int,
    onAddClick: () -> Unit
) {
    HqFlatCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HqLabel(text = "Status cepat", color = HqColors.Tan, size = 7)
            HqBody(
                text = "$accountsCount profil • $cookieCount login tersimpan • $warmCount tab hangat di RAM",
                color = HqColors.Text,
                size = 16,
                maxLines = 2
            )
            HqBody(
                text = "Ketuk kartu untuk membuka akun. Tahan tombol titik tiga untuk ganti nama, reset sesi, atau hapus.",
                color = HqColors.TextDim,
                size = 15,
                maxLines = 3
            )
            HqButton(
                text = "Tambah akun",
                onClick = onAddClick,
                variant = HqButtonVariant.Secondary,
                fillWidth = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MobileFloatingNavDock(
    selectedTab: HomeTab,
    accountsCount: Int,
    warmCount: Int,
    museOnline: Boolean?,
    onTabSelected: (HomeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(0.dp),
        color = HqColors.Rail,
        border = BorderStroke(3.dp, HqColors.Border),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val (icon, badgeText) = when (tab) {
                    HomeTab.HUB -> Icons.Rounded.Hub to "$accountsCount"
                    HomeTab.ACCOUNTS -> Icons.Rounded.Group to "$accountsCount"
                    HomeTab.MONITOR -> Icons.Rounded.QueryStats to when (museOnline) {
                        true -> "OK"
                        false -> "!"
                        null -> null
                    }
                    HomeTab.SESSIONS -> Icons.Rounded.Memory to if (warmCount > 0) "$warmCount" else null
                }

                MobileNavDockItem(
                    label = tab.label,
                    icon = icon,
                    badge = badgeText,
                    selected = selected,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MobileNavDockItem(
    label: String,
    icon: ImageVector,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) HqColors.OnAccent else HqColors.TextDim
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(0.dp))
            .background(if (selected) HqColors.Claude else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .offset(x = 6.dp, y = 1.dp)
                            .clip(RectangleShape)
                            .background(HqColors.Tan)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 8.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = HqColors.OnAccent,
                            maxLines = 1
                        )
                    }
                }
            }
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = if (LocalConfiguration.current.screenWidthDp < 380) 6.sp else 7.sp
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun MonitorHeaderBlock(
    eyebrow: String,
    title: String,
    subtitle: String,
    telemetry: HomeTelemetry,
    onRefresh: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 0.7.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MuseColors.TextSecondary
            )
            Surface(
                shape = RectangleShape,
                color = MuseColors.YellowSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .clip(RectangleShape)
                            .background(MuseColors.TealDeep)
                    )
                    Text(
                        text = if (telemetry.isProbing) "SYNC..." else "LIVE • ${telemetry.lastUpdatedText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MuseColors.YellowInk,
                        maxLines = 1
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(0.dp),
            color = HqColors.Card,
            border = BorderStroke(3.dp, HqColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(0.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(0.dp),
                        color = HqColors.Rail,
                        border = BorderStroke(2.dp, HqColors.Border),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Hub,
                                contentDescription = null,
                                tint = MuseColors.Teal,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title.uppercase(),
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 11.sp),
                                color = HqColors.Text,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip
                            )
                            Spacer(Modifier.width(6.dp))
                            BlinkingCursor(width = 9.dp, height = 13.dp)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val (statusBg, statusTextColor, statusText) = when {
                                telemetry.isProbing -> Triple(HqColors.Card2, HqColors.Text, "UJI")
                                telemetry.museOnline == true -> Triple(HqColors.Rail, HqColors.Green, "Online")
                                telemetry.museOnline == false -> Triple(HqColors.Rail, HqColors.Red, "Offline")
                                else -> Triple(HqColors.Rail, HqColors.TextDim, "Siap")
                            }
                            Surface(
                                shape = RectangleShape,
                                color = statusBg,
                                border = BorderStroke(2.dp, HqColors.Border)
                            ) {
                                Text(
                                    text = statusText.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = statusTextColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = HqColors.TextDim,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Surface(
                        onClick = onRefresh,
                        shape = RectangleShape,
                        color = MuseColors.Yellow,
                        border = BorderStroke(3.dp, HqColors.Border)
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Segarkan telemetri",
                                tint = HqColors.OnAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DarkPillFilterDock(
    selectedFilter: AccountFilter,
    allCount: Int,
    activeCount: Int,
    newCount: Int,
    onFilterSelected: (AccountFilter) -> Unit
) {
    Surface(
        shape = RectangleShape,
        color = HqColors.Rail,
        border = BorderStroke(3.dp, HqColors.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AccountFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                val count = when (filter) {
                    AccountFilter.ALL -> allCount
                    AccountFilter.ACTIVE -> activeCount
                    AccountFilter.NEW -> newCount
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RectangleShape)
                        .background(if (selected) HqColors.Claude else Color.Transparent)
                        .clickable { onFilterSelected(filter) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = if (selected) HqColors.OnAccent else HqColors.TextDim,
                            maxLines = 1
                        )
                        Surface(
                            shape = RectangleShape,
                            color = if (selected) HqColors.OnAccent else HqColors.Card2
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = if (selected) HqColors.Claude else HqColors.TextDim,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountProfileCard(
    account: MuseAccount,
    isWarmInRam: Boolean,
    hasSavedCookie: Boolean,
    maxOpens: Int,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val usageRatio = (account.openCount.toFloat() / maxOpens.coerceAtLeast(1)).coerceIn(0.06f, 1f)

    BentoCard(
        onClick = onOpen,
        shape = RoundedCornerShape(0.dp),
        containerColor = MuseColors.SurfaceWhite,
        borderColor = HqColors.Border,
        borderWidth = 3.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 15.dp, end = 6.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(0.dp))
                            .background(account.accentColor.copy(alpha = 0.16f))
                            .border(
                                width = 1.5.dp,
                                color = account.accentColor.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(0.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = account.initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = account.accentColor
                        )
                    }
                    if (isWarmInRam) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(RectangleShape)
                                .background(MuseColors.SurfaceWhite)
                                .padding(2.dp)
                                .clip(RectangleShape)
                                .background(MuseColors.Teal)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = account.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MuseColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    account.detectedName?.takeIf { it.isNotBlank() }?.let { detected ->
                        Text(
                            text = "Terdeteksi: $detected",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MuseColors.TealInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        StatusBadge(status = account.status)

                        if (account.unreadCount > 0) {
                            CompactTagPill(
                                text = "${account.unreadCount} PESAN",
                                bg = MuseColors.PinkBg,
                                fg = MuseColors.PinkDeep
                            )
                        }

                        if (account.pendingApprovalsCount > 0) {
                            CompactTagPill(
                                text = "${account.pendingApprovalsCount} approval",
                                bg = MuseColors.YellowBg,
                                fg = MuseColors.YellowInk
                            )
                        }

                        VmStatePill(
                            vmState = account.vmState,
                            sessionExpired = account.sessionExpired
                        )

                        if (hasSavedCookie) {
                            CompactTagPill(
                                text = "Cookie Tersimpan",
                                bg = MuseColors.LavenderBg,
                                fg = MuseColors.LavenderDeep
                            )
                        }

                        if (isWarmInRam) {
                            CompactTagPill(
                                text = "RAM Aktif",
                                bg = MuseColors.TealSoft,
                                fg = MuseColors.TealInk
                            )
                        }
                    }
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Opsi akun ${account.label}",
                            tint = MuseColors.TextSecondary
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = MuseColors.SurfaceWhite
                    ) {
                        DropdownMenuItem(
                            text = { Text("Ubah Nama", color = MuseColors.Ink) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = MuseColors.TextSecondary
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onRename()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Reset Sesi", color = MuseColors.OrangeInk) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = MuseColors.OrangeInk
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onReset()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Hapus Akun", color = MuseColors.DangerRed) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = MuseColors.DangerRed
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            account.usageQuota?.let { quota ->
                AccountUsageQuotaSection(
                    quota = quota,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 8.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(0.dp),
                color = MuseColors.CanvasBg.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${account.openCount}x dibuka",
                                style = MaterialTheme.typography.labelMedium,
                                color = MuseColors.Ink,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MuseColors.TextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = formatCompactDuration(account.totalSessionSeconds),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MuseColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        Text(
                            text = if (account.usageQuota == null) {
                                "muse.ai • ${account.lastOpenedText} • buka akun untuk auto-sync"
                            } else {
                                "muse.ai • ${account.lastOpenedText}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = HqColors.TextDim,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        onClick = onOpen,
                        shape = RectangleShape,
                        color = if (isWarmInRam) MuseColors.Yellow else MuseColors.Teal,
                        border = BorderStroke(3.dp, HqColors.Border)
                    ) {
                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Buka",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isWarmInRam) HqColors.OnAccent else HqColors.Text,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Buka ${account.label}",
                                tint = if (isWarmInRam) HqColors.OnAccent else HqColors.Text,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(MuseColors.SurfaceSand)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (account.openCount > 0) usageRatio else 0f)
                        .fillMaxHeight()
                        .background(account.accentColor)
                )
            }
        }
    }
}

@Composable
private fun AccountUsageQuotaSection(
    quota: MuseUsageQuota,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(0.dp),
        color = MuseColors.TealBg.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MuseColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Kuota Token",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MuseColors.TealInk
                    )
                    if (quota.planName.isNotEmpty()) {
                        CompactTagPill(
                            text = quota.planName,
                            bg = MuseColors.YellowSoft,
                            fg = MuseColors.YellowInk
                        )
                    }
                }
                if (quota.syncedAtText.isNotEmpty()) {
                    Text(
                        text = "Sync ${quota.syncedAtText}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = MuseColors.TextMuted,
                        maxLines = 1
                    )
                }
            }

            quota.weeklyUsedPercent?.let { weeklyPct ->
                val barColor = when {
                    weeklyPct >= 90 -> MuseColors.DangerRed
                    weeklyPct >= 70 -> MuseColors.Yellow
                    else -> MuseColors.Teal
                }
                val rightLabel = buildString {
                    append("$weeklyPct%")
                    if (quota.weeklyResetText.isNotEmpty()) {
                        append(" • reset ${quota.weeklyResetText}")
                    }
                }
                QuotaBarRow(
                    title = "Weekly",
                    valueText = rightLabel,
                    percent = weeklyPct,
                    barColor = barColor
                )
            }

            if (quota.additionalUsedPercent != null || quota.additionalLeftText.isNotEmpty()) {
                val extraPct = quota.additionalUsedPercent ?: 0
                val rightLabel = buildString {
                    if (quota.additionalUsedPercent != null) {
                        append("${quota.additionalUsedPercent}%")
                    }
                    if (quota.additionalLeftText.isNotEmpty()) {
                        if (isNotEmpty()) append(" • ")
                        append(quota.additionalLeftText)
                    }
                }
                val title = if (quota.additionalPermanent) "Additional • Permanen" else "Additional"
                QuotaBarRow(
                    title = title,
                    valueText = rightLabel,
                    percent = extraPct,
                    barColor = MuseColors.LavenderDeep
                )
            }
        }
    }
}

@Composable
private fun QuotaBarRow(
    title: String,
    valueText: String,
    percent: Int,
    barColor: Color
) {
    val clamped = percent.coerceIn(0, 100)
    val animatedPercent by androidx.compose.animation.core.animateIntAsState(
        targetValue = clamped,
        animationSpec = androidx.compose.animation.core.tween(400),
        label = "quota_percent"
    )
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                color = HqColors.Text,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "$animatedPercent%",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                color = HqColors.Tan,
                maxLines = 1,
                softWrap = false
            )
        }
        Text(
            text = valueText,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 15.sp),
            color = HqColors.TextDim,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        HqSegmentedProgress(
            filled = ((clamped * 16 + 50) / 100),
            segmentColor = barColor
        )
    }
}

@Composable
private fun StatusBadge(status: AccountStatus) {
    val (bg, fg, dot) = when (status) {
        AccountStatus.ACTIVE -> Triple(MuseColors.TealBg, MuseColors.TealInk, MuseColors.Teal)
        AccountStatus.NEW -> Triple(MuseColors.YellowBg, MuseColors.YellowInk, MuseColors.Yellow)
    }
    Surface(
        shape = RectangleShape,
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RectangleShape)
                    .background(dot)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun VmStatePill(
    vmState: String?,
    sessionExpired: Boolean
) {
    if (sessionExpired) {
        Surface(shape = RectangleShape, color = MuseColors.DangerRed.copy(alpha = 0.14f)) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RectangleShape)
                        .background(MuseColors.DangerRed)
                )
                Text(
                    text = "Sesi Kedaluwarsa",
                    style = MaterialTheme.typography.labelMedium,
                    color = MuseColors.DangerInk,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        return
    }

    val state = vmState?.trim()?.lowercase().orEmpty()
    if (state.isEmpty()) return

    val (bg, fg, dot) = when (state) {
        "live", "running", "active" -> Triple(MuseColors.TealBg, MuseColors.TealInk, MuseColors.Teal)
        "sleeping", "sleep", "idle", "paused" -> Triple(MuseColors.SurfaceSand, MuseColors.Ink, MuseColors.TextMuted)
        "error", "failed", "dead" -> Triple(MuseColors.DangerRed.copy(alpha = 0.14f), MuseColors.DangerInk, MuseColors.DangerRed)
        else -> Triple(MuseColors.YellowBg, MuseColors.YellowInk, MuseColors.Yellow)
    }

    Surface(shape = RectangleShape, color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RectangleShape)
                    .background(dot)
            )
            Text(
                text = "VM $state",
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun CompactTagPill(
    text: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RectangleShape,
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (LocalConfiguration.current.screenWidthDp < 380) 6.sp else 7.sp
            ),
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun EmptyAccountsCard(
    isFiltered: Boolean,
    onAddClick: () -> Unit
) {
    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MuseColors.SurfaceWhite,
        borderColor = MuseColors.BorderSubtle,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isFiltered) "Tidak ada profil pada filter ini" else "Belum ada akun Muse AI",
                style = MaterialTheme.typography.titleMedium,
                color = MuseColors.Ink,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isFiltered) {
                    "Coba pilih filter Semua atau tambahkan profil baru."
                } else {
                    "Tambahkan profil pertama untuk mulai login ke muse.ai dengan sesi terisolasi."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MuseColors.TextSecondary,
                textAlign = TextAlign.Center
            )
            if (!isFiltered) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(onClick = onAddClick) {
                    Text(
                        text = "+ Tambah Profil Pertama",
                        color = MuseColors.Teal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RenameAccountDialog(
    account: MuseAccount,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember(account.id) { mutableStateOf(account.label) }
    val trimmed = text.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MuseColors.SurfaceWhite,
        title = {
            Text(
                text = "Ubah Nama Profil",
                style = MaterialTheme.typography.titleMedium,
                color = MuseColors.Ink
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 32) text = it },
                singleLine = true,
                label = { Text("Label Akun") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MuseColors.Teal,
                    unfocusedBorderColor = MuseColors.BorderStrong,
                    focusedTextColor = MuseColors.Ink,
                    unfocusedTextColor = MuseColors.Ink,
                    focusedLabelColor = MuseColors.Teal,
                    unfocusedLabelColor = MuseColors.TextSecondary,
                    cursorColor = MuseColors.Teal
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(trimmed) },
                enabled = trimmed.isNotEmpty()
            ) {
                Text("Simpan", color = MuseColors.Teal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MuseColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MuseColors.SurfaceWhite,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MuseColors.Ink
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MuseColors.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    color = if (isDestructive) MuseColors.DangerRed else MuseColors.Teal,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MuseColors.TextSecondary)
            }
        }
    )
}

internal fun formatCompactDuration(totalSeconds: Long): String {
    if (totalSeconds <= 0L) return "0m"
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
        hours > 0L -> "${hours}j ${minutes}m"
        minutes > 0L -> "${minutes}m"
        else -> "${seconds}d"
    }
}

internal fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        else -> String.format(Locale.US, "%.0f KB", kb)
    }
}
