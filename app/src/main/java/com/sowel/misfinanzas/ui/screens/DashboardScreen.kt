package com.sowel.misfinanzas.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.components.GlassDefaults
import com.sowel.misfinanzas.ui.components.GlassIcon
import com.sowel.misfinanzas.ui.components.GlassIconButton
import com.sowel.misfinanzas.ui.components.LocalGlassChromeInsets
import com.sowel.misfinanzas.ui.theme.AppSurfaceStyle
import com.sowel.misfinanzas.ui.theme.LocalGlassContentColor
import com.sowel.misfinanzas.ui.theme.LocalGlassSecondaryColor
import com.sowel.misfinanzas.ui.theme.LocalSurfaceStyle
import com.sowel.misfinanzas.ui.util.formatCents
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModel
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModelFactory
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs

private val AccountPalette = listOf(
    Color(0xFF8C7BFF),
    Color(0xFF3ED6C5),
    Color(0xFFFF8A5C),
    Color(0xFFFF6FA5),
    Color(0xFF66C7FF),
    Color(0xFFFFD166)
)

private fun accountColor(id: Long): Color =
    AccountPalette[(abs(id) % AccountPalette.size).toInt()]

@Composable
fun DashboardScreen(
    workspaceId: Long,
    hazeState: HazeState,
    onAddMovement: () -> Unit = {},
    onSeeAccounts: () -> Unit = {},
    onSeeAnalysis: () -> Unit = {},
    onAccountClick: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModelFactory(app.container.accountRepository)
    )

    val accounts by remember(workspaceId) { accountViewModel.accountsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val totalCents by remember(workspaceId) { accountViewModel.totalBalanceForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)

    val chrome = LocalGlassChromeInsets.current
    val total = totalCents ?: 0L

    val contentColor = LocalGlassContentColor.current
    val secondaryColor = LocalGlassSecondaryColor.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = chrome.calculateTopPadding() + 8.dp,
            bottom = chrome.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "hero") {
            NetWorthHero(
                totalCents = total,
                accounts = accounts.map { it.id to it.balanceCents },
                hazeState = hazeState
            )
        }

        item(key = "actions") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassIconButton(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Nuevo movimiento",
                    label = "Movimiento",
                    hazeState = hazeState,
                    accent = Color(0xFF8C7BFF),
                    onClick = onAddMovement
                )
                GlassIconButton(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = "Ver cuentas",
                    label = "Cuentas",
                    hazeState = hazeState,
                    accent = Color(0xFF3ED6C5),
                    onClick = onSeeAccounts
                )
                GlassIconButton(
                    imageVector = Icons.Rounded.DonutLarge,
                    contentDescription = "Ver análisis",
                    label = "Análisis",
                    hazeState = hazeState,
                    accent = Color(0xFFFF8A5C),
                    onClick = onSeeAnalysis
                )
            }
        }

        if (accounts.isEmpty()) {
            item(key = "empty") {
                GlassCard(
                    hazeState = hazeState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    material = GlassDefaults.regularMaterial,
                    contentPadding = PaddingValues(24.dp),
                    onClick = onSeeAccounts
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlassIcon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            size = 34.dp,
                            glowAlpha = 0.6f
                        )
                        Text(
                            text = "Todavía no hay cuentas aquí",
                            style = MaterialTheme.typography.titleMedium,
                            color = contentColor
                        )
                        Text(
                            text = "Crea tu primera cuenta para empezar a ver tu patrimonio en este espacio.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = secondaryColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Agregar cuenta",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            item(key = "accountsHeader") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tus cuentas",
                        style = MaterialTheme.typography.titleLarge,
                        color = contentColor,
                        modifier = Modifier.weight(1f)
                    )
                    val interaction = remember { MutableInteractionSource() }
                    Text(
                        text = "Ver todas",
                        style = MaterialTheme.typography.labelLarge,
                        color = secondaryColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = onSeeAccounts
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            items(items = accounts, key = { it.id }) { account ->
                val share = if (total != 0L) {
                    account.balanceCents.toFloat() / total.toFloat()
                } else 0f

                GlassCard(
                    hazeState = hazeState,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    material = GlassDefaults.thinMaterial,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                    onClick = { onAccountClick(account.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val colour = accountColor(account.id)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            colour.copy(alpha = 0.95f),
                                            colour.copy(alpha = 0.55f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = account.name.trim().take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (share > 0f) {
                                Text(
                                    text = "${(share * 100).toInt()}% del total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = secondaryColor
                                )
                            }
                        }

                        Text(
                            text = formatCents(account.balanceCents),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NetWorthHero(
    totalCents: Long,
    accounts: List<Pair<Long, Long>>, // id to balanceCents
    hazeState: HazeState
) {
    val isGlass = LocalSurfaceStyle.current == AppSurfaceStyle.Glass
    val contentColor = LocalGlassContentColor.current
    val secondaryColor = LocalGlassSecondaryColor.current

    var displayed by remember { mutableLongStateOf(0L) }
    LaunchedEffect(totalCents) {
        val start = displayed
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        ) { value, _ ->
            displayed = start + ((totalCents - start) * value).toLong()
        }
        displayed = totalCents
    }

    GlassCard(
        hazeState = hazeState,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        material = GlassDefaults.clearMaterial,
        contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 24.dp, bottom = 22.dp),
        animatedSheen = isGlass
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "PATRIMONIO TOTAL",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.6.sp,
                color = secondaryColor
            )
            Text(
                text = formatCents(displayed),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val positives = accounts.filter { it.second > 0L }
            val positiveTotal = positives.sumOf { it.second }
            if (positives.size > 1 && positiveTotal > 0L) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                ) {
                    positives.forEach { (id, balance) ->
                        Box(
                            modifier = Modifier
                                .weight(balance.toFloat() / positiveTotal.toFloat())
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            accountColor(id).copy(alpha = 1f),
                                            accountColor(id).copy(alpha = 0.65f)
                                        )
                                    )
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${accounts.size} cuentas en este espacio",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryColor
                )
            }
        }
    }
}
