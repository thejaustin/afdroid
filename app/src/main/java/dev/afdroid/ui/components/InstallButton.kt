package dev.afdroid.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.afdroid.R
import dev.afdroid.installer.InstallState

@Composable
fun InstallButton(
    state: InstallState,
    progress: Float = 0f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = state,
        transitionSpec = {
            (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                scaleIn(spring(Spring.DampingRatioMediumBouncy), initialScale = 0.85f))
                .togetherWith(
                    fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                        scaleOut(spring(Spring.DampingRatioMediumBouncy), targetScale = 0.85f)
                )
        },
        label = "install_button"
    ) { s ->
        when (s) {
            InstallState.NOT_INSTALLED -> {
                Button(onClick = onClick, modifier = modifier) {
                    Text(stringResource(R.string.install))
                }
            }
            InstallState.DOWNLOADING -> {
                FilledTonalButton(onClick = {}, enabled = false, modifier = modifier) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.downloading))
                    }
                }
            }
            InstallState.INSTALLING -> {
                FilledTonalButton(onClick = {}, enabled = false, modifier = modifier) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.installing))
                    }
                }
            }
            InstallState.INSTALLED -> {
                OutlinedButton(onClick = onClick, modifier = modifier) {
                    Text(stringResource(R.string.open))
                }
            }
            InstallState.UPDATE_AVAILABLE -> {
                Button(
                    onClick = onClick,
                    modifier = modifier,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary
                    )
                ) {
                    Text(stringResource(R.string.update))
                }
            }
        }
    }
}
