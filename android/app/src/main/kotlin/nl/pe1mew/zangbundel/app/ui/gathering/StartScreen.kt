// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.ui.gathering

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import nl.pe1mew.zangbundel.app.R
import nl.pe1mew.zangbundel.app.ZangbundelApp
import nl.pe1mew.zangbundel.app.gathering.Gathering
import nl.pe1mew.zangbundel.app.ui.ConfigurationScreen
import nl.pe1mew.zangbundel.app.ui.textPanel
import nl.pe1mew.zangbundel.app.ui.theme.Palette
import nl.pe1mew.zangbundel.core.protocol.Transport
import nl.pe1mew.zangbundel.platform.storage.PreparedSetlist
import java.util.Date

/**
 * Starting a gathering (guiDesign D-25): the proposed neutral name, never the device's name
 * [FR-GATH-01, assessment SP-01], and the prepared setlist to begin with, or none [FR-LEAD-02];
 * how singers join (FR-GATH-05, FR-GATH-21, D-71): open, with a four-digit code the leader can say, or
 * only through the QR code; *Starten* switches into leader mode. The code is drawn when the fire starts.
 * With battery saver on or the battery low, a line asks for a power bank (D-68). On Android 13 and later the
 * first *Starten* explains the campfire's notification and then asks for the notification permission, once
 * (architecture A-06, assessment SP-18); a refusal changes nothing, and a singer is never asked.
 */
@Composable
fun StartScreen() {
    val context = LocalContext.current
    val container = remember { (context.applicationContext as ZangbundelApp).container }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val proposed = CampfireName.proposed({ resources.getString(R.string.start_default_name, it) }, LocalConfiguration.current.locales[0], Date())
    var name by rememberSaveable { mutableStateOf(proposed) }
    var chosen by rememberSaveable { mutableStateOf<Long?>(null) }
    var protection by rememberSaveable { mutableIntStateOf(PROTECTION_OPEN) }
    var setlists by remember { mutableStateOf<List<PreparedSetlist>>(emptyList()) }
    var starting by remember { mutableStateOf(false) }
    /** The text of a start that failed, null while none. */
    var failed by remember { mutableStateOf<Int?>(null) }
    val power = rememberPower()
    val notificationAsked by container.storage.settings.notificationAsked.collectAsState(initial = true)
    var explainNotification by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { setlists = container.setlists.all() }
    ConfigurationScreen {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            // Issue 18: everything above *Starten* scrolls, so the button stays on screen on a small phone held
            // sideways, under the ‹ row of D-98 and the name's hint; the setlists are a plain list inside it.
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(stringResource(R.string.start_title), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            // D-25 (v0.95): no longer than the beacon carries, so singers see the whole name in their list.
            OutlinedTextField(
                // A letter that does not fit is refused; text pasted at the end is cut to fit. Cutting an insertion in
                // the middle would drop the name's end instead, unseen.
                name, { name = if (CampfireName.fits(it)) it else if (it.startsWith(name)) CampfireName.fit(it) else name }, singleLine = true,
                label = { Text(stringResource(R.string.start_name)) },
                supportingText = { Text(stringResource(R.string.start_name_hint, CampfireName.MAX_BYTES)) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.start_protection), style = MaterialTheme.typography.titleMedium)
            Choice(stringResource(R.string.start_open), null, protection == PROTECTION_OPEN) { protection = PROTECTION_OPEN }
            Choice(stringResource(R.string.start_code), stringResource(R.string.start_code_detail), protection == PROTECTION_CODE) { protection = PROTECTION_CODE }
            Choice(stringResource(R.string.start_qr_only), stringResource(R.string.start_qr_only_detail), protection == PROTECTION_QR) { protection = PROTECTION_QR }
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.start_setlist), style = MaterialTheme.typography.titleMedium)
            Column(Modifier.fillMaxWidth().textPanel()) {
                Choice(stringResource(R.string.start_no_setlist), null, chosen == null) { chosen = null }
                for (s in setlists) key(s.uid) {
                    Choice(s.title, pluralStringResource(R.plurals.library_songs, s.songs, s.songs), chosen == s.uid) { chosen = s.uid }
                }
            }
            // D-68: the battery is settled before the fire; starting stays allowed [FR-GATH-15].
            if (power.warnBeforeStart) {
                // The button under the line: beside it the line was squeezed to a narrow column (S23, 2026-10-27).
                Column(Modifier.fillMaxWidth().padding(top = 8.dp).textPanel().padding(start = 12.dp, end = 4.dp, top = 8.dp)) {
                    Text(stringResource(R.string.start_battery), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 8.dp))
                    TextButton(onClick = { openBatterySettings(context) }, modifier = Modifier.align(Alignment.End)) { Text(stringResource(R.string.battery_settings)) }
                }
            }
            }
            // guiDesign D-24 (v0.77): a failed start is a dialog, so that the text never takes the setlist's room.
            failed?.let { StartFailedDialog(it) { failed = null } }
            Spacer(Modifier.height(16.dp))
            fun start() {
                starting = true
                failed = null
                scope.launch {
                    // On success the mode changes and the app opens the leader's page.
                    failed = runCatching {
                        val p = when (protection) {
                            PROTECTION_CODE -> Gathering.Protection.newCode()
                            PROTECTION_QR -> Gathering.Protection.newQrOnly()
                            else -> Gathering.Protection.Open
                        }
                        container.gathering.lead(name.trim().ifEmpty { proposed }, chosen, p)
                    }.exceptionOrNull()?.let { if (it is Transport.NoFreeAdvertiser) R.string.start_failed_taken else R.string.start_failed }
                    starting = false
                }
            }
            // A-06, SP-18: whatever the answer, the campfire starts after it; the permission is asked only this once.
            val askNotification = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { start() }
            Button(
                onClick = { if (!notificationAsked && needsNotificationQuestion(context)) explainNotification = true else start() },
                enabled = !starting,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) { Text(stringResource(R.string.start_start)) }
            // FR-GEN-05: the reason in plain words before Android's own question.
            if (explainNotification) AlertDialog(
                onDismissRequest = { explainNotification = false },
                title = { Text(stringResource(R.string.start_notification_title)) },
                text = { Text(stringResource(R.string.start_notification_text)) },
                confirmButton = {
                    TextButton(onClick = {
                        explainNotification = false
                        scope.launch { container.storage.settings.setNotificationAsked() }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) askNotification.launch(Manifest.permission.POST_NOTIFICATIONS) else start()
                    }) { Text(stringResource(R.string.start_notification_continue)) }
                },
            )
        }
    }
}

@Composable
private fun Choice(title: String, detail: String?, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Column {
            Text(title)
            detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Palette.OffWhite) }
        }
    }
}

/** Android 13 and later, and not granted yet. */
private fun needsNotificationQuestion(context: android.content.Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

private const val PROTECTION_OPEN = 0
private const val PROTECTION_CODE = 1
private const val PROTECTION_QR = 2

/**
 * Why a campfire could not start, or be resumed (guiDesign D-24, D-67): over the screen, which stays as it was,
 * so the leader can choose again and try once more. A dialog has room for the longest text at any font size.
 */
@Composable
internal fun StartFailedDialog(text: Int, onDismiss: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    // The slot does not scroll by itself: at a large font the longest text would be cut off.
    text = { Text(stringResource(text), Modifier.verticalScroll(rememberScrollState())) },
    confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) } },
)
