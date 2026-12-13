package com.ipvio.stream

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

/** Run the pending start only if its screen still owns the request. */
@Composable
internal fun rememberLanStart(): (() -> Unit) -> Unit {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val permission = "android.permission.ACCESS_LOCAL_NETWORK"
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        val start = pending
        pending = null
        if (allowed) start?.invoke()
        else android.widget.Toast.makeText(context, "Allow local network access in Android settings to connect a phone.", android.widget.Toast.LENGTH_LONG).show()
    }
    return { start ->
        if (Build.VERSION.SDK_INT < 37 || context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) start()
        else if (pending == null) {
            pending = start
            launcher.launch(permission)
        }
    }
}
