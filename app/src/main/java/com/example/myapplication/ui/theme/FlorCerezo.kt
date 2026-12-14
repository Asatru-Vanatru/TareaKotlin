package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.unit.dp

/**
 * Icono de flor de cerezo: cinco petalos con la muesca en la punta y un
 * centro hueco. Material Icons no trae uno, por eso se dibuja aqui.
 *
 * Cada petalo es el mismo, girado 72 grados alrededor del centro.
 */
val FlorCerezo: ImageVector by lazy {
    val flor = ImageVector.Builder(
        name = "FlorCerezo",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )

    val petalo = PathData {
        moveTo(12f, 12f)
        curveTo(8.5f, 10f, 6.3f, 6.8f, 7.6f, 4f)
        curveTo(8.4f, 2.3f, 9.6f, 1.4f, 10.6f, 1.2f)
        lineTo(12f, 3.2f)
        lineTo(13.4f, 1.2f)
        curveTo(14.4f, 1.4f, 15.6f, 2.3f, 16.4f, 4f)
        curveTo(17.7f, 6.8f, 15.5f, 10f, 12f, 12f)
        close()
        // Hueco entre el petalo y el centro, para que se distingan los cinco.
        moveTo(12f, 9.6f)
        lineTo(12.6f, 6.4f)
        lineTo(11.4f, 6.4f)
        close()
    }

    repeat(5) { i ->
        flor.addGroup(rotate = i * 72f, pivotX = 12f, pivotY = 12f)
        flor.addPath(
            pathData = petalo,
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color.Black)
        )
        flor.clearGroup()
    }

    flor.build()
}
