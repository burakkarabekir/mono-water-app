package com.bksd.mono.water.water

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.privacy_policy
import com.bksd.mono.water.resources.privacy_policy_url
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun PrivacyButton(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val label = stringResource(Res.string.privacy_policy)
    val url = stringResource(Res.string.privacy_policy_url)
    val open = { uriHandler.openUri(url) }
    Box(
        modifier =
            modifier
                .size(MonoWaterDimens.counterSize)
                .focusRing(CircleShape)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = open,
                ).clearAndSetSemantics {
                    contentDescription = label
                    role = Role.Button
                    onClick {
                        open()
                        true
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        InfoIcon()
    }
}

@Preview
@Composable
private fun PrivacyButtonPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(modifier = Modifier.size(80.dp).background(Tokens.colors.background), contentAlignment = Alignment.Center) {
            PrivacyButton()
        }
    }
}
