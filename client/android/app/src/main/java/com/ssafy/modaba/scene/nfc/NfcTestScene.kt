package com.ssafy.modaba.scene.nfc

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ssafy.modaba.nfc.NfcApduUtils
import com.ssafy.modaba.nfc.NfcBackgroundManager
import com.ssafy.modaba.nfc.NfcTagStore
import com.ssafy.modaba.nfc.NfcTestIdStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class NfcMode {
    TAG,
    CARD
}

private enum class NfcRole(val label: String, val mode: NfcMode) {
    POLICE("Police", NfcMode.TAG),
    THIEF("Thief", NfcMode.CARD),
    CAUGHT_THIEF("Caught Thief", NfcMode.TAG)
}

private data class TagReadResult(
    val thiefId: String?,
    val message: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NfcTestScene(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }
    val nfcAdapter = remember { NfcAdapter.getDefaultAdapter(context) }
    val thiefId = remember { NfcTestIdStore.getOrCreate(context) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val readerFlags = remember {
        NfcAdapter.FLAG_READER_NFC_A or
            NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_NFC_F or
            NfcAdapter.FLAG_READER_NFC_V or
            NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK
    }

    var selectedRole by remember { mutableStateOf(NfcRole.POLICE) }
    var lastTaggedId by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf("Ready to scan") }
    var backgroundEnabled by remember { mutableStateOf(NfcBackgroundManager.isEnabled(context)) }
    val pendingTag by NfcTagStore.tag.collectAsState()

    val readerCallback = remember {
        NfcAdapter.ReaderCallback { tag ->
            val result = readThiefId(tag)
            mainHandler.post {
                statusMessage = result.message
                lastTaggedId = result.thiefId
            }
        }
    }

    val isTagMode = selectedRole.mode == NfcMode.TAG

    LaunchedEffect(pendingTag, isTagMode) {
        val tag = pendingTag ?: return@LaunchedEffect
        if (isTagMode) {
            val result = withContext(Dispatchers.IO) { readThiefId(tag) }
            statusMessage = result.message
            lastTaggedId = result.thiefId
        } else {
            statusMessage = "Background tag ignored (card mode)"
        }
        NfcTagStore.clear()
    }

    DisposableEffect(lifecycleOwner, isTagMode, nfcAdapter, activity) {
        if (activity == null || nfcAdapter == null) {
            return@DisposableEffect onDispose { }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (isTagMode && nfcAdapter.isEnabled) {
                        nfcAdapter.enableReaderMode(activity, readerCallback, readerFlags, null)
                    }
                }
                Lifecycle.Event.ON_PAUSE -> nfcAdapter.disableReaderMode(activity)
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            if (isTagMode && nfcAdapter.isEnabled) {
                nfcAdapter.enableReaderMode(activity, readerCallback, readerFlags, null)
            } else {
                nfcAdapter.disableReaderMode(activity)
            }
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            nfcAdapter.disableReaderMode(activity)
        }
    }

    val nfcStatus = when {
        nfcAdapter == null -> "NFC not supported on this device"
        !nfcAdapter.isEnabled -> "NFC is off (enable it in Settings)"
        else -> "NFC is on"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NFC Tag Test") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(nfcStatus, style = MaterialTheme.typography.bodyMedium)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Role", style = MaterialTheme.typography.titleMedium)
                    NfcRole.values().forEach { role ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(role.label)
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Background tagging", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Opens the app when a tag is scanned.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = backgroundEnabled,
                        onCheckedChange = { enabled ->
                            backgroundEnabled = enabled
                            NfcBackgroundManager.setEnabled(context, enabled)
                        }
                    )
                }
            }

            Text(
                text = "Mode: ${if (isTagMode) "Tag" else "Card"}",
                style = MaterialTheme.typography.titleMedium
            )

            if (isTagMode) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Status: $statusMessage", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Tagged thief ID: ${lastTaggedId ?: "-"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Tap the thief device to read its ID.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Card mode is active (HCE).", style = MaterialTheme.typography.bodyMedium)
                        Text("My thief ID: $thiefId", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Keep the screen on and unlocked during tagging.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun readThiefId(tag: Tag): TagReadResult {
    val isoDep = IsoDep.get(tag)
    if (isoDep == null) {
        return TagReadResult(null, "Not an HCE tag (ISO-DEP unsupported)")
    }

    return try {
        isoDep.connect()
        val response = isoDep.transceive(NfcApduUtils.SELECT_APDU)
        val payload = NfcApduUtils.stripStatus(response)
        if (payload != null && payload.isNotEmpty()) {
            TagReadResult(String(payload, Charsets.UTF_8), "Thief ID read (HCE)")
        } else {
            TagReadResult(null, "HCE response invalid")
        }
    } catch (_: Exception) {
        TagReadResult(null, "HCE read failed")
    } finally {
        try {
            isoDep.close()
        } catch (_: Exception) {
            // Ignore close errors.
        }
    }
}

private fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
