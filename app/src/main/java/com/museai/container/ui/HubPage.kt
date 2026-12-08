package com.museai.container.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Hub satu pintu, FASE 1: baca saja.
 *
 * Isi: sesi yang benar-benar ada di app (Rin, Saber, profil lain) plus baris
 * kanal yang belum siap. Baris yang belum siap ditandai apa adanya — tidak ada
 * angka karangan, tidak ada tombol yang pura-pura berfungsi.
 */
@Composable
fun HubPage(
    accounts: List<MuseAccount>,
    cookieAccountIds: Set<String>,
    warmAccountIds: Set<String>,
    onOpenAccount: (MuseAccount) -> Unit,
    onAddAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "hub_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HqHeader(
                    title = "Hub",
                    subtitle = "Satu pintu semua sesi · baca saja",
                    focusLine = "Buka akun = sesi muse.ai dibangunkan"
                )
                HqFlatCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HqLabel("Fase 1", color = HqColors.Tan, size = 7)
                        HqBody(
                            text = "Feed hanya membaca. Kirim balasan tetap lewat Telegram/WebView sampai fase 2 disetujui.",
                            color = HqColors.TextDim,
                            size = 15,
                            maxLines = 3
                        )
                    }
                }
            }
        }

        item(key = "hub_sesi_title") {
            HqSectionTitle(text = "Sesi di app ini")
        }

        if (accounts.isEmpty()) {
            item(key = "hub_empty") {
                HqFlatCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HqBody("Belum ada profil.", color = HqColors.Text, size = 16)
                        HqButton(
                            text = "Tambah akun",
                            onClick = onAddAccountClick,
                            fillWidth = true,
                            variant = HqButtonVariant.Secondary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            items(items = accounts, key = { "sesi_" + it.id }) { account ->
                HubSessionRow(
                    account = account,
                    hasCookie = account.id in cookieAccountIds,
                    isWarm = account.id in warmAccountIds,
                    onOpen = { onOpenAccount(account) }
                )
            }
        }

        item(key = "hub_kanal_title") {
            Spacer(Modifier.height(4.dp))
            HqSectionTitle(text = "Kanal lain")
        }

        item(key = "hub_kanal") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HubChannelRow("Grup chat", "Menunggu keputusan kanal: GitHub API atau Telegram.", false)
                HubChannelRow("Office (Hermes)", "Menunggu pilihan bot Telegram untuk pintu masuk.", false)
                HubChannelRow("Fillya", "Profil akun utama belum ditambahkan Boss.", false)
                HubChannelRow("Anya (Damar)", "Terkunci — menunggu acc dan login Damar.", true)
                HubChannelRow("Claude (Builder)", "Hanya di desktop. App ini khusus muse.ai.", true)
            }
        }
    }
}

@Composable
private fun HubSessionRow(
    account: MuseAccount,
    hasCookie: Boolean,
    isWarm: Boolean,
    onOpen: () -> Unit
) {
    HqFlatCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = account.label.uppercase(),
                    color = HqColors.Text,
                    fontFamily = HqPixel,
                    fontSize = 10.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(if (hasCookie) "login tersimpan" else "belum login")
                        if (isWarm) append(" • tab hangat")
                        if (account.lastOpenedText.isNotBlank()) append(" • ${account.lastOpenedText}")
                    },
                    color = HqColors.TextDim,
                    fontFamily = HqMono,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HqButton(text = "Buka", onClick = onOpen)
        }
    }
}

@Composable
private fun HubChannelRow(title: String, note: String, locked: Boolean) {
    HqFlatCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = HqColors.TextDim,
                    modifier = Modifier.padding(end = 2.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title.uppercase(),
                    color = if (locked) HqColors.TextDim else HqColors.Text,
                    fontFamily = HqPixel,
                    fontSize = 9.sp,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = note,
                    color = HqColors.TextDim,
                    fontFamily = HqMono,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
