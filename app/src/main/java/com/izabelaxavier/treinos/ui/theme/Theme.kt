
package com.izabelaxavier.treinos.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val EsquemaClaro = lightColorScheme(
    primary = VerdePrincipal,
    secondary = VerdeSecundario,
    tertiary = VerdeClaro,
    background = FundoClaro,
    surface = Branco,
    onPrimary = Branco,
    onSecondary = Branco,
    onBackground = PretoEsverdeado,
    onSurface = PretoEsverdeado,
    error = VermelhoErro
)

private val EsquemaEscuro = darkColorScheme(
    primary = VerdeSecundario,
    secondary = VerdeClaro,
    tertiary = VerdePrincipal,
    background = PretoEsverdeado,
    surface = PretoEsverdeado,
    onPrimary = Branco,
    onSecondary = PretoEsverdeado,
    onBackground = Branco,
    onSurface = Branco,
    error = VermelhoErro
)

@Composable
fun TreinoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        EsquemaEscuro
    } else {
        EsquemaClaro
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
