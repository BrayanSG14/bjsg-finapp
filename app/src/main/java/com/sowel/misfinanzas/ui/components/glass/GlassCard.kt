package com.sowel.misfinanzas.ui.components.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.data.repository.ThemeMode
import com.sowel.misfinanzas.ui.components.FigureRow
import com.sowel.misfinanzas.ui.components.MoneyText
import com.sowel.misfinanzas.ui.theme.MisFinanzasTheme
import com.sowel.misfinanzas.ui.theme.Radius

/**
 * Tarjeta hero: la cifra principal de una pantalla. Como mucho una por pantalla y nunca dentro de
 * otra; el resto del contenido va directo sobre el fondo, separado con espacio y líneas finas.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = Radius.card,
        material = GlassDefaults.hero,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(contentPadding), content = content)
    }
}

@Preview(name = "GlassCard - Claro")
@Composable
private fun GlassCardLightPreview() = GlassCardPreview(ThemeMode.LIGHT)

@Preview(name = "GlassCard - Oscuro")
@Composable
private fun GlassCardDarkPreview() = GlassCardPreview(ThemeMode.DARK)

@Composable
private fun GlassCardPreview(themeMode: ThemeMode) {
    MisFinanzasTheme(themeMode = themeMode) {
        Surface {
            Box(Modifier.padding(20.dp)) {
                GlassCard {
                    Text("Disponible real", style = MaterialTheme.typography.bodyMedium)
                    MoneyText("$15,500.00", style = MaterialTheme.typography.displayMedium)
                    FigureRow("En cuentas líquidas", "$18,000.00")
                }
            }
        }
    }
}
