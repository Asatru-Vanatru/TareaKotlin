package com.example.myapplication.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Icono que acompana a un campo con error, ademas del mensaje bajo el campo. */
@Composable
fun IconoError() {
    Icon(
        imageVector = Icons.Filled.Error,
        contentDescription = "Campo con error",
        tint = MaterialTheme.colorScheme.error
    )
}

/** Para usar como trailingIcon: solo aparece cuando el campo tiene error. */
fun iconoDeError(hayError: Boolean): (@Composable () -> Unit)? =
    if (hayError) ({ IconoError() }) else null
