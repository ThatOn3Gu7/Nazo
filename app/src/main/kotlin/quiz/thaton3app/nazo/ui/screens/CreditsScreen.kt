package quiz.thaton3app.nazo.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import quiz.thaton3app.nazo.ui.components.SafeRemoteImage
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.data.Contributor
import quiz.thaton3app.nazo.data.GITHUB_AVATAR_OWNER
import quiz.thaton3app.nazo.data.NAZO_CONTRIBUTORS
import quiz.thaton3app.nazo.data.NAZO_SERVICES
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal data class LeadDeveloperProject(
    val title: String,
    val detail: String,
)

/** Current, non-archived highlights from https://github.com/ThatOn3Gu7. */
internal val LEAD_DEVELOPER_PROJECTS = listOf(
    LeadDeveloperProject(
        title = "TwinPane",
        detail = "A lightweight dual-pane terminal file manager for Android (Termux) and Linux.",
    ),
    LeadDeveloperProject(
        title = "Shouze",
        detail = "An offline-first anime and manga tracker for Android with two-way AniList " +
            "sync. Search, track, and sync your library anywhere.",
    ),
    LeadDeveloperProject(
        title = "ShakeIT",
        detail = "A lightweight Android flashlight utility that lets you toggle the torch by " +
            "shaking your phone.",
    ),
    LeadDeveloperProject(
        title = "ghapk",
        detail = "A LazyGit-style terminal UI for browsing GitHub Actions runs, viewing workflow " +
            "YAMLs, auto-scoring, downloading, and installing APKs.",
    ),
)

internal data class LeadDeveloperGarlandBauble(
    val xFraction: Float,
    val dropFraction: Float,
    val radiusFraction: Float,
    val gold: Boolean,
)

/** Fixed, symmetric ornaments keep the developer-card decoration calm and repeatable. */
internal val LEAD_DEVELOPER_GARLAND_BAUBLES = listOf(
    LeadDeveloperGarlandBauble(0.12f, 0.17f, 0.054f, gold = false),
    LeadDeveloperGarlandBauble(0.27f, 0.24f, 0.044f, gold = true),
    LeadDeveloperGarlandBauble(0.73f, 0.24f, 0.044f, gold = false),
    LeadDeveloperGarlandBauble(0.88f, 0.17f, 0.054f, gold = true),
)

/** Shallow double-swag centreline, normalized to the decoration's height. */
internal fun leadDeveloperGarlandY(xFraction: Float): Float {
    val x = xFraction.coerceIn(0f, 1f)
    return 0.10f + sin(x * PI.toFloat()) * 0.17f + sin(x * 2f * PI.toFloat()) * 0.018f
}

internal data class LeadDeveloperGarlandPalette(
    val pineShadow: Color,
    val pine: Color,
    val pineHighlight: Color,
    val berry: Color,
    val gold: Color,
    val goldShadow: Color,
    val shine: Color,
    val usesDarkInk: Boolean,
)

internal fun leadDeveloperGarlandPaletteFor(surface: Color): LeadDeveloperGarlandPalette =
    if (surface.luminance() >= 0.45f) {
        LeadDeveloperGarlandPalette(
            pineShadow = Color(0xFF123D29),
            pine = Color(0xFF286044),
            pineHighlight = Color(0xFF4B7E5F),
            berry = Color(0xFFA52E42),
            gold = Color(0xFFA56D00),
            goldShadow = Color(0xFF6F4B00),
            shine = Color(0xFFFFF1C2),
            usesDarkInk = true,
        )
    } else {
        LeadDeveloperGarlandPalette(
            pineShadow = Color(0xFF173824),
            pine = Color(0xFF4F9362),
            pineHighlight = Color(0xFF83BB8D),
            berry = Color(0xFFEF6575),
            gold = Color(0xFFF4C95D),
            goldShadow = Color(0xFFA97818),
            shine = Color(0xFFFFF4CD),
            usesDarkInk = false,
        )
    }

/**
 * Credits: the lead developer, then everyone else who contributed, then the
 * third-party services the app talks to.
 *
 * This replaces the old "About the Developer" dialog. The dialog crammed the
 * story, the bio, the project list and four links into a scrolling
 * `AlertDialog`; the reference treats the developer as a proper section with an
 * avatar, a one-line bio and a row of link tiles, which is what this does.
 *
 * There is deliberately no donation banner — the reference has one, but Nazo
 * has no support link to point at, and inventing one would be worse than
 * omitting it.
 */
@Composable
fun CreditsScreen(
    onBackClick: () -> Unit = {},
    onOpenUrl: (String) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
        ) {
            Spacer(Modifier.height(28.dp))
            AboutSubScreenHeader(title = "Credits", onBackClick = onBackClick)
            Spacer(Modifier.height(24.dp))

            SubSectionLabel("Lead developer")
            Spacer(Modifier.height(12.dp))
            LeadDeveloperCard(onOpenUrl = onOpenUrl)

            Spacer(Modifier.height(28.dp))

            SubSectionLabel("Contributors")
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(22.dp)),
            ) {
                NAZO_CONTRIBUTORS.forEachIndexed { index, contributor ->
                    ContributorRow(contributor = contributor, onOpenUrl = onOpenUrl)
                    if (index != NAZO_CONTRIBUTORS.lastIndex) {
                        HorizontalDivider(
                            color = NazoTextSecondary.copy(alpha = 0.10f),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            SubSectionLabel("Built with")
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Nazo is built with Kotlin and Jetpack Compose, with a local " +
                        "question bank and an optional AI provider for fresh questions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextPrimary,
                    lineHeight = 21.sp,
                )
                Text(
                    text = "Services used",
                    style = MaterialTheme.typography.labelMedium,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Bold,
                )
                NAZO_SERVICES.forEach { service ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("•  ", color = NazoTextSecondary)
                        Text(
                            text = service,
                            style = MaterialTheme.typography.bodySmall,
                            color = NazoTextSecondary,
                            lineHeight = 19.sp,
                        )
                    }
                }
                Text(
                    text = "These services are not affiliated with or endorsed by Nazo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

/** Avatar, name, bio and link tiles — the reference's "Lead developer" block. */
@Composable
private fun LeadDeveloperCard(onOpenUrl: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
    ) {
        LeadDeveloperHolidayGarland(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .align(Alignment.TopCenter),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, top = 62.dp, end = 18.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The live GitHub avatar, so changing the picture on GitHub changes it
            // here with no release. Falls back to the monogram while loading or if
            // the device is offline.
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(NazoPrimary.copy(alpha = 0.15f))
                    .border(2.dp, NazoPrimary.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                SafeRemoteImage(
                    url = GITHUB_AVATAR_OWNER,
                    contentDescription = "ThatOn3Gu7's GitHub profile picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholder = { AvatarMonogram() },
                    errorContent = { AvatarMonogram() },
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "ThatOn3Gu7",
                style = MaterialTheme.typography.titleLarge,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Sahil R. — learns by building, lives in the terminal.",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(18.dp))

            // Link tiles.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NazoPrimary.copy(alpha = 0.12f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DevLinkTile(
                    icon = Icons.Filled.MailOutline,
                    label = "E-mail",
                    modifier = Modifier.weight(1f),
                ) { onOpenUrl("mailto:socialzoneop@gmail.com") }
                TileDivider()
                DevLinkTile(
                    icon = Icons.Filled.Code,
                    label = "GitHub",
                    modifier = Modifier.weight(1f),
                ) { onOpenUrl("https://github.com/ThatOn3Gu7") }
                TileDivider()
                DevLinkTile(
                    icon = Icons.Filled.PhotoCamera,
                    label = "Instagram",
                    modifier = Modifier.weight(1f),
                ) { onOpenUrl("https://instagram.com/thaton3gu7") }
            }

            Spacer(Modifier.height(18.dp))

            // The story, kept from the old dialog — it is good copy, it just did not
            // belong in a popup.
            Text(
                text = "Nazo started as a learning project: I wanted to learn how to code, and " +
                    "an anime quiz app felt like the perfect first one — simple to start, but " +
                    "with enough real pieces to actually learn from.",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
                lineHeight = 21.sp,
            )

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Other projects",
                    style = MaterialTheme.typography.labelMedium,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Bold,
                )
                LEAD_DEVELOPER_PROJECTS.forEach { project ->
                    ProjectRow(
                        title = project.title,
                        detail = project.detail,
                    )
                }
            }
        }
    }
}

/** Static festive trim scoped only to the top of the lead-developer card. */
@Composable
private fun LeadDeveloperHolidayGarland(modifier: Modifier = Modifier) {
    val surface = NazoSurface
    val palette = remember(surface) { leadDeveloperGarlandPaletteFor(surface) }
    Canvas(modifier = modifier) {
        drawLeadDeveloperHolidayGarland(palette)
    }
}

private fun DrawScope.drawLeadDeveloperHolidayGarland(
    palette: LeadDeveloperGarlandPalette,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val garland = Path()
    repeat(33) { index ->
        val fraction = index / 32f
        val x = fraction * w
        val y = leadDeveloperGarlandY(fraction) * h
        if (index == 0) garland.moveTo(x, y) else garland.lineTo(x, y)
    }
    drawPath(
        path = garland,
        color = palette.pineShadow.copy(alpha = 0.48f),
        style = Stroke(
            width = h * 0.18f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
    drawPath(
        path = garland,
        color = palette.pine.copy(alpha = 0.82f),
        style = Stroke(
            width = h * 0.075f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )

    repeat(31) { index ->
        val fraction = (index + 1f) / 32f
        val before = (fraction - 0.012f).coerceAtLeast(0f)
        val after = (fraction + 0.012f).coerceAtMost(1f)
        val center = Offset(fraction * w, leadDeveloperGarlandY(fraction) * h)
        val tangentX = (after - before) * w
        val tangentY = (leadDeveloperGarlandY(after) - leadDeveloperGarlandY(before)) * h
        val magnitude = sqrt(tangentX * tangentX + tangentY * tangentY).coerceAtLeast(0.001f)
        val unitX = tangentX / magnitude
        val unitY = tangentY / magnitude
        val perpendicularX = -unitY
        val perpendicularY = unitX
        val needle = h * (0.105f + (index % 3) * 0.012f)
        val root = Offset(
            center.x - unitX * needle * 0.30f,
            center.y - unitY * needle * 0.30f,
        )
        drawLine(
            color = palette.pine.copy(alpha = 0.76f),
            start = root,
            end = Offset(
                center.x + perpendicularX * needle,
                center.y + perpendicularY * needle,
            ),
            strokeWidth = (h * 0.026f).coerceAtLeast(1f),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = palette.pine.copy(alpha = 0.76f),
            start = root,
            end = Offset(
                center.x - perpendicularX * needle,
                center.y - perpendicularY * needle,
            ),
            strokeWidth = (h * 0.026f).coerceAtLeast(1f),
            cap = StrokeCap.Round,
        )
        if (index % 2 == 0) {
            drawLine(
                color = palette.pineHighlight.copy(alpha = 0.52f),
                start = center,
                end = Offset(
                    center.x + perpendicularX * needle * 0.64f,
                    center.y + perpendicularY * needle * 0.64f,
                ),
                strokeWidth = (h * 0.014f).coerceAtLeast(1f),
                cap = StrokeCap.Round,
            )
        }
    }

    intArrayOf(4, 10, 22, 28).forEachIndexed { cluster, index ->
        val fraction = index / 32f
        val center = Offset(fraction * w, leadDeveloperGarlandY(fraction) * h)
        val radius = h * 0.026f
        val direction = if (cluster % 2 == 0) 1f else -1f
        drawCircle(
            color = palette.berry.copy(alpha = 0.86f),
            radius = radius,
            center = Offset(center.x - radius * 0.8f, center.y + radius * direction),
        )
        drawCircle(
            color = palette.berry.copy(alpha = 0.78f),
            radius = radius * 0.88f,
            center = Offset(center.x + radius * 0.9f, center.y + radius * 0.3f),
        )
    }

    LEAD_DEVELOPER_GARLAND_BAUBLES.forEach { bauble ->
        val x = bauble.xFraction * w
        val garlandY = leadDeveloperGarlandY(bauble.xFraction) * h
        val y = garlandY + bauble.dropFraction * h
        val radius = bauble.radiusFraction * h
        val color = if (bauble.gold) palette.gold else palette.berry
        drawLine(
            color = palette.goldShadow.copy(alpha = 0.64f),
            start = Offset(x, garlandY),
            end = Offset(x, y - radius),
            strokeWidth = (h * 0.014f).coerceAtLeast(1f),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = color.copy(alpha = 0.12f),
            radius = radius * 1.55f,
            center = Offset(x, y),
        )
        drawCircle(
            color = color.copy(alpha = 0.90f),
            radius = radius,
            center = Offset(x, y),
        )
        drawCircle(
            color = palette.shine.copy(alpha = 0.60f),
            radius = radius * 0.22f,
            center = Offset(x - radius * 0.30f, y - radius * 0.30f),
        )
    }

    val bowY = leadDeveloperGarlandY(0.5f) * h - h * 0.018f
    val bowX = w * 0.5f
    val bowWidth = h * 0.14f
    val leftLoop = Path().apply {
        moveTo(bowX, bowY)
        cubicTo(
            bowX - bowWidth * 0.62f,
            bowY - bowWidth * 0.52f,
            bowX - bowWidth * 1.14f,
            bowY - bowWidth * 0.10f,
            bowX - bowWidth * 0.42f,
            bowY + bowWidth * 0.34f,
        )
        close()
    }
    val rightLoop = Path().apply {
        moveTo(bowX, bowY)
        cubicTo(
            bowX + bowWidth * 0.62f,
            bowY - bowWidth * 0.52f,
            bowX + bowWidth * 1.14f,
            bowY - bowWidth * 0.10f,
            bowX + bowWidth * 0.42f,
            bowY + bowWidth * 0.34f,
        )
        close()
    }
    drawPath(leftLoop, palette.berry.copy(alpha = 0.94f))
    drawPath(rightLoop, palette.berry.copy(alpha = 0.94f))
    drawCircle(
        color = palette.berry,
        radius = bowWidth * 0.34f,
        center = Offset(bowX, bowY),
    )
    drawCircle(
        color = palette.shine.copy(alpha = 0.34f),
        radius = bowWidth * 0.10f,
        center = Offset(bowX - bowWidth * 0.08f, bowY - bowWidth * 0.08f),
    )

    val bellRadius = h * 0.070f
    val bellTop = bowY + h * 0.075f
    val leftBellX = bowX - bellRadius * 0.62f
    val rightBellX = bowX + bellRadius * 0.62f
    drawLine(
        color = palette.goldShadow.copy(alpha = 0.74f),
        start = Offset(bowX - bowWidth * 0.08f, bowY + bowWidth * 0.14f),
        end = Offset(leftBellX, bellTop),
        strokeWidth = (h * 0.016f).coerceAtLeast(1f),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.goldShadow.copy(alpha = 0.74f),
        start = Offset(bowX + bowWidth * 0.08f, bowY + bowWidth * 0.14f),
        end = Offset(rightBellX, bellTop),
        strokeWidth = (h * 0.016f).coerceAtLeast(1f),
        cap = StrokeCap.Round,
    )
    drawLeadDeveloperBell(leftBellX, bellTop, bellRadius, palette)
    drawLeadDeveloperBell(rightBellX, bellTop + bellRadius * 0.16f, bellRadius, palette)
}

private fun DrawScope.drawLeadDeveloperBell(
    centerX: Float,
    top: Float,
    radius: Float,
    palette: LeadDeveloperGarlandPalette,
) {
    val bell = Path().apply {
        moveTo(centerX, top)
        cubicTo(
            centerX - radius * 0.55f,
            top + radius * 0.20f,
            centerX - radius * 0.52f,
            top + radius * 0.98f,
            centerX - radius * 0.82f,
            top + radius * 1.18f,
        )
        quadraticBezierTo(
            centerX,
            top + radius * 1.43f,
            centerX + radius * 0.82f,
            top + radius * 1.18f,
        )
        cubicTo(
            centerX + radius * 0.52f,
            top + radius * 0.98f,
            centerX + radius * 0.55f,
            top + radius * 0.20f,
            centerX,
            top,
        )
        close()
    }
    drawPath(bell, palette.gold.copy(alpha = 0.94f))
    drawPath(
        path = bell,
        color = palette.goldShadow.copy(alpha = 0.70f),
        style = Stroke(width = (radius * 0.13f).coerceAtLeast(1f), join = StrokeJoin.Round),
    )
    drawCircle(
        color = palette.goldShadow.copy(alpha = 0.90f),
        radius = radius * 0.19f,
        center = Offset(centerX, top + radius * 1.42f),
    )
    drawCircle(
        color = palette.shine.copy(alpha = 0.52f),
        radius = radius * 0.11f,
        center = Offset(centerX - radius * 0.18f, top + radius * 0.44f),
    )
}

/** The 謎 monogram, used while an avatar loads or when it cannot be fetched. */
@Composable
private fun AvatarMonogram() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NazoPrimary.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "謎",
            style = MaterialTheme.typography.headlineLarge,
            color = NazoPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ProjectRow(title: String, detail: String) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
        Icon(
            Icons.Filled.Code,
            contentDescription = null,
            tint = NazoPrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun TileDivider() {
    Box(
        modifier = Modifier
            .height(44.dp)
            .width(1.dp)
            .background(NazoTextSecondary.copy(alpha = 0.18f)),
    )
}

@Composable
private fun DevLinkTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 10.dp,
    )
    Column(
        modifier = modifier
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = NazoTextPrimary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ContributorRow(contributor: Contributor, onOpenUrl: (String) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
        enabled = contributor.url != null,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (contributor.url != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                    ) { onOpenUrl(contributor.url) }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(NazoPrimary),
            contentAlignment = Alignment.Center,
        ) {
            val initial: @Composable () -> Unit = {
                Text(
                    text = contributor.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoOnPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            val avatarUrl = contributor.avatarUrl
            if (avatarUrl != null) {
                SafeRemoteImage(
                    url = avatarUrl,
                    contentDescription = "${contributor.name}'s profile picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholder = initial,
                    errorContent = initial,
                )
            } else {
                initial()
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contributor.name,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = contributor.role,
                style = MaterialTheme.typography.bodySmall,
                color = NazoPrimary,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = contributor.detail,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
internal fun SubSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = NazoPrimary,
        fontWeight = FontWeight.Bold,
    )
}

/**
 * Shared header for the About sub-screens (Changelog, Credits, Licenses),
 * matching the canonical settings-family header: 44dp circular back button and
 * a bold titleLarge — the same treatment Settings and Backup & Restore use.
 */
@Composable
internal fun AboutSubScreenHeader(title: String, onBackClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interactionSource,
        pressedCornerPercent = 28f,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = rememberHapticBack(onBackClick),
            interactionSource = interactionSource,
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(NazoSurface, shape)
                .border(1.dp, NazoTextSecondary.copy(alpha = 0.1f), shape),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = NazoTextPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}
