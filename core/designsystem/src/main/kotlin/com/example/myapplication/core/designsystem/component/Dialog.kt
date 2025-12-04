package com.example.myapplication.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * App Alert Dialog
 *
 * Standard alert dialog with title, text, and action buttons.
 */
@Composable
fun AppAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: String,
    confirmButtonText: String,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
    dismissButtonText: String? = null,
    onDismissClick: (() -> Unit)? = null,
    icon: ImageVector? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        icon = icon?.let {
            {
                androidx.compose.material3.Icon(
                    imageVector = it,
                    contentDescription = null,
                )
            }
        },
        title = { Text(text = title) },
        text = { Text(text = text) },
        confirmButton = {
            AppButton(
                text = confirmButtonText,
                onClick = onConfirmClick,
            )
        },
        dismissButton = dismissButtonText?.let {
            {
                AppTextButton(
                    text = it,
                    onClick = { onDismissClick?.invoke() },
                )
            }
        },
        shape = MaterialTheme.shapes.large,
    )
}

/**
 * App Confirmation Dialog
 *
 * Simple confirmation dialog with confirm and cancel actions.
 */
@Composable
fun AppConfirmationDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
) {
    AppAlertDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        text = text,
        confirmButtonText = confirmText,
        onConfirmClick = onConfirm,
        dismissButtonText = dismissText,
        onDismissClick = onDismiss,
        modifier = modifier,
    )
}

/**
 * App Error Dialog
 *
 * Dialog for displaying error messages.
 */
@Composable
fun AppErrorDialog(
    onDismissRequest: () -> Unit,
    title: String = "Error",
    message: String,
    buttonText: String = "OK",
    modifier: Modifier = Modifier,
) {
    AppAlertDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        text = message,
        confirmButtonText = buttonText,
        onConfirmClick = onDismissRequest,
        modifier = modifier,
    )
}
