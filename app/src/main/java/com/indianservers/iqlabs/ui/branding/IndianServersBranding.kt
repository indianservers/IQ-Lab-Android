package com.indianservers.iqlabs.ui.branding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val INDIAN_SERVERS_CREDIT = "Powered by Indian Servers"
const val INDIAN_SERVERS_WEBSITE = "www.IndianServers.com"

/** The single navigation host owns this footer, including standalone games. */
@Composable
fun BrandedAppFrame(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).navigationBarsPadding()) {
        Box(Modifier.weight(1f).fillMaxWidth().consumeWindowInsets(WindowInsets.navigationBars)) { content() }
        IndianServersFooter()
    }
}

@Composable
fun IndianServersFooter(modifier: Modifier = Modifier, cinematic: Boolean = false) {
    val uriHandler = LocalUriHandler.current
    val ink = if (cinematic) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(INDIAN_SERVERS_CREDIT, color = ink, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, lineHeight = 14.sp)
        Text(INDIAN_SERVERS_WEBSITE, color = if (cinematic) androidx.compose.ui.graphics.Color(0xFF72E9FF) else MaterialTheme.colorScheme.primary,
            fontSize = 10.sp, lineHeight = 13.sp,
            modifier = Modifier.clickable(role = Role.Button, onClickLabel = "Open Indian Servers website") {
                runCatching { uriHandler.openUri("https://www.IndianServers.com") }
            })
    }
}
