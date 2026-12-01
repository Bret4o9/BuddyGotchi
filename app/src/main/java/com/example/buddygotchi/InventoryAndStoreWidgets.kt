package com.example.buddygotchi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.buddygotchi.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * Default 3D Isometric Cube Placeholder visual for Store items / buddies without custom artwork yet.
 */
@Composable
fun PlaceholderCubeVisual(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    accentHighlight: Boolean = false
) {
    val isLight = AppThemeState.isLightModeState.value
    val topFaceColor = if (isLight) Color(0xFFEAEAEA) else Color(0xFF2B2B2B)
    val leftFaceColor = if (isLight) Color(0xFFD6D6D6) else Color(0xFF1E1E1E)
    val rightFaceColor = if (isLight) Color(0xFFC2C2C2) else Color(0xFF151515)
    val edgeColor = if (accentHighlight) NothingRed else (if (isLight) Color(0xFF222222) else Color(0xFFD8D8D8))

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.43f

        fun hexPoint(angleDeg: Float): Offset {
            val rad = Math.toRadians(angleDeg.toDouble())
            return Offset(
                cx + (r * cos(rad)).toFloat(),
                cy + (r * sin(rad)).toFloat()
            )
        }

        val top = hexPoint(-90f)
        val topRight = hexPoint(-30f)
        val bottomRight = hexPoint(30f)
        val bottom = hexPoint(90f)
        val bottomLeft = hexPoint(150f)
        val topLeft = hexPoint(210f)
        val center = Offset(cx, cy)

        // Top face
        val topPath = Path().apply {
            moveTo(top.x, top.y)
            lineTo(topRight.x, topRight.y)
            lineTo(center.x, center.y)
            lineTo(topLeft.x, topLeft.y)
            close()
        }
        drawPath(topPath, color = topFaceColor)

        // Left face
        val leftPath = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(center.x, center.y)
            lineTo(bottom.x, bottom.y)
            lineTo(bottomLeft.x, bottomLeft.y)
            close()
        }
        drawPath(leftPath, color = leftFaceColor)

        // Right face
        val rightPath = Path().apply {
            moveTo(center.x, center.y)
            lineTo(topRight.x, topRight.y)
            lineTo(bottomRight.x, bottomRight.y)
            lineTo(bottom.x, bottom.y)
            close()
        }
        drawPath(rightPath, color = rightFaceColor)

        // Crisp outer hex outline + inner Y edges
        val strokeW = (this.size.minDimension * 0.032f).coerceIn(1.5f, 3.2f)
        val outlinePath = Path().apply {
            moveTo(top.x, top.y)
            lineTo(topRight.x, topRight.y)
            lineTo(bottomRight.x, bottomRight.y)
            lineTo(bottom.x, bottom.y)
            lineTo(bottomLeft.x, bottomLeft.y)
            lineTo(topLeft.x, topLeft.y)
            close()
        }
        drawPath(
            path = outlinePath,
            color = edgeColor,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        drawLine(edgeColor, center, topLeft, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(edgeColor, center, topRight, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(edgeColor, center, bottom, strokeWidth = strokeW, cap = StrokeCap.Round)

        // Signature Nothing Red center vertex dot
        drawCircle(
            color = NothingRed,
            radius = strokeW * 1.45f,
            center = center
        )
    }
}

/**
 * Miniature visual preview of Dark Mode vs Inverted Light Mode for the Themes Store category.
 */
@Composable
fun ThemePreviewVisual(
    isLightThemePreview: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isLightThemePreview) NothingLightBg else NothingDarkBg
    val cardColor = if (isLightThemePreview) NothingLightCard else NothingDarkCard
    val borderColor = if (isLightThemePreview) NothingLightBorderColor else NothingDarkBorderColor
    val textBarColor = if (isLightThemePreview) NothingLightTextPrimary else NothingDarkTextPrimary
    val mutedBarColor = if (isLightThemePreview) NothingLightTextTertiary else NothingDarkTextTertiary

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mini top status header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(textBarColor)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(NothingRed)
                )
            }

            // Mini widget cards preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cardColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(7.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(mutedBarColor)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(textBarColor)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(NothingRed)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cardColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .weight(0.8f)
                        .height(48.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(textBarColor.copy(alpha = 0.14f))
                                .border(1.5.dp, textBarColor, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

/**
 * BUDDY STUDIO WIDGET (Replaces the legacy Pets Widget on the INVENTORY page).
 * Provides direct 2D/3D companion switching, visual buddy selection, and expansion into the full Buddy Studio.
 */
@Composable
fun BuddyStudioWidget(
    size: WidgetSize = WidgetSize.WIDE,
    isEditMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        Buddy3DManager.ensureInitialized(context)
        AccountAndInventoryManager.ensureInitialized(context)
    }

    var showFullStudioDialog by remember { mutableStateOf(false) }

    val displayMode by Buddy3DManager.displayModeState
    val activeModelId by Buddy3DManager.activeModelIdState
    val activeCharIndex by Buddy3DManager.activeCharacterIndexState
    val equippedPetId by AccountAndInventoryManager.equippedPetIdState

    val filteredPets = remember(displayMode) {
        AccountAndInventoryManager.petCatalog.filter { it.displayMode == displayMode }
    }
    val equippedPet = remember(equippedPetId) {
        AccountAndInventoryManager.petCatalog.find { it.id == equippedPetId }
            ?: AccountAndInventoryManager.petCatalog.first()
    }
    val equippedScreenshot = remember(equippedPet.id) {
        Buddy3DManager.getBuddyScreenshotBitmap(context, equippedPet.id)
    }

    val widgetHeight = DashboardGridDefaults.getWidgetHeight(size)
    val isCompact = size.cols == 1 || size.rows == 1

    Surface(
        shape = RoundedCornerShape(if (size == WidgetSize.CUBE) 20.dp else 24.dp),
        color = NothingCardSurface,
        border = BorderStroke(1.dp, NothingBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(widgetHeight)
            .clip(RoundedCornerShape(if (size == WidgetSize.CUBE) 20.dp else 24.dp))
            .clickable(enabled = !isEditMode) {
                showFullStudioDialog = true
            }
            .semantics {
                contentDescription = "Buddy Studio Widget. Active companion: ${equippedPet.name}."
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isCompact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row: BUDDY STUDIO + Inline 2D/3D Toggle + Expand button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                    Text(
                        text = if (size.cols == 1) "STUDIO" else "BUDDY STUDIO",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = NothingWhite
                    )
                }

                if (size.cols >= 2 && !isEditMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Compact 2D / 3D switcher pill
                        val is2D = displayMode == BuddyDisplayMode.CLASSIC_2D
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NothingSurfaceVariant)
                                .border(1.dp, NothingBorder, RoundedCornerShape(8.dp))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (is2D) NothingRed else Color.Transparent)
                                    .clickable {
                                        Buddy3DManager.setDisplayMode(context, BuddyDisplayMode.CLASSIC_2D)
                                        AccountAndInventoryManager.equipPet(context, "pet_2d_classic")
                                    }
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "2D",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (is2D) Color.White else NothingTextSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (!is2D) NothingRed else Color.Transparent)
                                    .clickable {
                                        Buddy3DManager.setDisplayMode(context, BuddyDisplayMode.THREE_D)
                                        if (equippedPetId == "pet_2d_classic") {
                                            AccountAndInventoryManager.equipPet(context, "pet_ssrb_greybie")
                                        }
                                    }
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "3D",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!is2D) Color.White else NothingTextSecondary
                                )
                            }
                        }

                        if (size.cols >= 3) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NothingSurfaceVariant,
                                border = BorderStroke(1.dp, NothingBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showFullStudioDialog = true }
                            ) {
                                Text(
                                    text = "OPEN ↗",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (size.rows == 1) {
                // Slim 1-row visual strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (equippedScreenshot != null) {
                            Image(
                                bitmap = equippedScreenshot.asImageBitmap(),
                                contentDescription = equippedPet.name,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NothingDarkBackground)
                            )
                        } else {
                            PlaceholderCubeVisual(size = 30.dp)
                        }
                        Text(
                            text = equippedPet.name.replace(" (3D)", ""),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (displayMode == BuddyDisplayMode.THREE_D) "3D" else "2D",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NothingRed
                    )
                }
            } else {
                // Visual Buddy Catalog Carousel / Grid right inside the widget
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filteredPets.forEach { pet ->
                        val isSelected = when (pet.displayMode) {
                            BuddyDisplayMode.CLASSIC_2D -> displayMode == BuddyDisplayMode.CLASSIC_2D
                            BuddyDisplayMode.THREE_D -> {
                                displayMode == BuddyDisplayMode.THREE_D &&
                                    activeModelId == pet.modelId &&
                                    activeCharIndex == pet.characterIndex
                            }
                        }
                        val screenshot = remember(pet.id) {
                            Buddy3DManager.getBuddyScreenshotBitmap(context, pet.id)
                        }
                        val shortName = remember(pet.id) {
                            when (pet.id) {
                                "pet_2d_classic" -> "2D Classic"
                                "pet_buddybot_cc0" -> "BuddyBot"
                                "pet_ssrb_greybie" -> "Greybie"
                                "pet_ssrb_camoue" -> "Camoue"
                                "pet_ssrb_boitan" -> "Boitan"
                                "pet_ssrb_trio" -> "Trio"
                                else -> pet.name.replace(" (3D)", "").trim()
                            }
                        }

                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) NothingRed.copy(alpha = 0.14f) else NothingDarkBackground
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) NothingRed else NothingBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = !isEditMode) {
                                    AccountAndInventoryManager.equipPet(context, pet.id)
                                }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (size.rows >= 3) 64.dp else 54.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF101010)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (screenshot != null) {
                                    Image(
                                        bitmap = screenshot.asImageBitmap(),
                                        contentDescription = shortName,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    PlaceholderCubeVisual(size = 38.dp)
                                }
                            }

                            Text(
                                text = shortName.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) NothingRed else NothingWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFullStudioDialog) {
        Buddy3DStudioDialog(onDismiss = { showFullStudioDialog = false })
    }
}

/**
 * STORE WIDGET (Deployed by default on the INVENTORY page).
 * Visual-first showcase focused on the current Featured Item on sale,
 * with a full-width "OPEN STORE" button stretched cleanly below it.
 */
@Composable
fun StoreWidget(
    size: WidgetSize = WidgetSize.MAX,
    buddyXp: Int = 0,
    buddyLevel: Int = 1,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AccountAndInventoryManager.ensureInitialized(context)
    }

    var showStoreDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(StoreCategory.BUDDIES) }

    val storeEntries = AccountAndInventoryManager.storeCatalog
    val featuredEntry = remember(storeEntries) {
        storeEntries.firstOrNull { it.isFeatured } ?: storeEntries.first()
    }
    val isFeaturedOwned = AccountAndInventoryManager.isStoreEntryUnlocked(featuredEntry)
    val featuredPetBitmap = remember(featuredEntry.previewPetId) {
        featuredEntry.previewPetId?.let { Buddy3DManager.getBuddyScreenshotBitmap(context, it) }
    }

    val widgetHeight = DashboardGridDefaults.getWidgetHeight(size)
    val isCompact = size.cols == 1 || size.rows == 1

    Surface(
        shape = RoundedCornerShape(if (size == WidgetSize.CUBE) 20.dp else 24.dp),
        color = NothingCardSurface,
        border = BorderStroke(1.dp, NothingBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(widgetHeight)
            .clip(RoundedCornerShape(if (size == WidgetSize.CUBE) 20.dp else 24.dp))
            .clickable {
                selectedCategory = featuredEntry.category
                showStoreDialog = true
            }
            .semantics {
                contentDescription = "BuddyGotchi Store Widget. Featured item: ${featuredEntry.title}."
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isCompact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 12.dp)
        ) {
            // Minimal Header Row (STORE + Sale Tag)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                    Text(
                        text = "STORE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = NothingWhite
                    )
                }

                if (size.cols >= 2) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NothingRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NothingRed.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = featuredEntry.saleBadge ?: "FEATURED",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = NothingRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (size.rows == 1) {
                // Slim 1-row visual bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlaceholderCubeVisual(size = 32.dp, accentHighlight = true)
                        Text(
                            text = featuredEntry.title,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (isFeaturedOwned) "OWNED" else featuredEntry.priceLabel,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NothingRed
                    )
                }
            } else {
                // Hero Visual Showcase: Featured Item on Sale
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NothingDarkBackground,
                    border = BorderStroke(1.dp, NothingBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            selectedCategory = featuredEntry.category
                            showStoreDialog = true
                        }
                ) {
                    if (size.rows >= 3) {
                        // Tall/MAX visual showcase (Hero Cube / Visual centered + minimal label & price)
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            // Visual stage box
                            Box(
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(NothingCardSurface)
                                    .border(1.dp, NothingBorder, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (featuredPetBitmap != null) {
                                    Image(
                                        bitmap = featuredPetBitmap.asImageBitmap(),
                                        contentDescription = featuredEntry.title,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    PlaceholderCubeVisual(size = 72.dp, accentHighlight = true)
                                }
                            }

                            // Clean minimal item label & price tag
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "FEATURED ITEM",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    color = NothingRed
                                )
                                Text(
                                    text = featuredEntry.title,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (!isFeaturedOwned && featuredEntry.originalPriceLabel != null) {
                                        Text(
                                            text = featuredEntry.originalPriceLabel,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.5.sp,
                                            color = NothingTextTertiary,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = if (isFeaturedOwned) Color(0xFF00E676).copy(alpha = 0.16f) else NothingRed.copy(alpha = 0.18f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isFeaturedOwned) Color(0xFF00E676) else NothingRed
                                        )
                                    ) {
                                        Text(
                                            text = if (isFeaturedOwned) "OWNED" else featuredEntry.priceLabel,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isFeaturedOwned) Color(0xFF00E676) else NothingRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // 2-row compact visual featured card
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NothingCardSurface)
                                    .border(1.dp, NothingBorder, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (featuredPetBitmap != null) {
                                    Image(
                                        bitmap = featuredPetBitmap.asImageBitmap(),
                                        contentDescription = featuredEntry.title,
                                        modifier = Modifier.size(44.dp)
                                    )
                                } else {
                                    PlaceholderCubeVisual(size = 40.dp, accentHighlight = true)
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "FEATURED",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingRed
                                )
                                Text(
                                    text = featuredEntry.title,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (isFeaturedOwned) "OWNED" else featuredEntry.priceLabel,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFeaturedOwned) Color(0xFF00E676) else NothingRed
                            )
                        }
                    }
                }

                // Full-width "OPEN STORE" Button stretched below the featured item
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NothingRed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            selectedCategory = StoreCategory.BUDDIES
                            showStoreDialog = true
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "OPEN STORE  →",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showStoreDialog) {
        BuddyStoreDialog(
            initialCategory = selectedCategory,
            buddyXp = buddyXp,
            buddyLevel = buddyLevel,
            onDismiss = { showStoreDialog = false }
        )
    }
}

/**
 * FULL BUDDYGOTCHI STORE DIALOG:
 * Visual-first full-screen store with BUDDIES, ITEMS, and THEMES categories (ALL removed).
 * Uses real pet thumbnails, live Theme previews (Dark & Inverted Light Mode), and default 3D Cube placeholders.
 */
@Composable
fun BuddyStoreDialog(
    initialCategory: StoreCategory = StoreCategory.BUDDIES,
    buddyXp: Int,
    buddyLevel: Int,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var activeFilter by remember { mutableStateOf(initialCategory) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    val activeThemeId by AccountAndInventoryManager.activeThemeIdState
    val equippedPetId by AccountAndInventoryManager.equippedPetIdState
    val allEntries = AccountAndInventoryManager.storeCatalog
    val filteredEntries = remember(activeFilter, allEntries) {
        allEntries.filter { it.category == activeFilter }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = NothingDarkBackground,
            border = BorderStroke(1.dp, NothingBorder),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NothingRed)
                        )
                        Column {
                            Text(
                                text = "STORE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.8.sp,
                                color = NothingWhite
                            )
                            Text(
                                text = "$buddyXp XP  •  LVL $buddyLevel",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = NothingTextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NothingSurfaceVariant,
                        border = BorderStroke(1.dp, NothingBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onDismiss() }
                    ) {
                        Text(
                            text = "✕ CLOSE",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                // Category Tabs: BUDDIES | ITEMS | THEMES (ALL removed)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StoreCategory.entries.forEach { cat ->
                        val isSelected = activeFilter == cat
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) NothingRed else NothingCardSurface,
                            border = BorderStroke(1.dp, if (isSelected) NothingRed else NothingBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    activeFilter = cat
                                    feedbackBanner = null
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat.label,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = if (isSelected) Color.White else NothingWhite
                                )
                            }
                        }
                    }
                }

                if (feedbackBanner != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NothingCardSurface,
                        border = BorderStroke(1.dp, NothingRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackBanner!!,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }

                // Visual 2-Column Store Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(filteredEntries, key = { it.id }) { entry ->
                        val isTheme = entry.unlocksThemeId != null
                        val isThemeActive = isTheme && activeThemeId == entry.unlocksThemeId
                        val isUnlocked = AccountAndInventoryManager.isStoreEntryUnlocked(entry)
                        val isPetEquipped = entry.unlocksPetId != null && equippedPetId == entry.unlocksPetId
                        val petBitmap = remember(entry.previewPetId) {
                            entry.previewPetId?.let { Buddy3DManager.getBuddyScreenshotBitmap(context, it) }
                        }

                        val cardBorderColor = when {
                            isThemeActive || isPetEquipped -> NothingRed
                            isUnlocked && !isTheme -> Color(0xFF00E676).copy(alpha = 0.7f)
                            entry.isFeatured -> NothingRed.copy(alpha = 0.65f)
                            else -> NothingBorder
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = NothingCardSurface,
                            border = BorderStroke(if (isThemeActive || isPetEquipped) 1.5.dp else 1.dp, cardBorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = entry.isAvailableNow) {
                                    when {
                                        isTheme -> {
                                            val res = AccountAndInventoryManager.claimStoreEntry(context, entry)
                                            feedbackBanner = res.getOrElse { it.message }
                                        }
                                        isUnlocked && entry.unlocksPetId != null -> {
                                            AccountAndInventoryManager.equipPet(context, entry.unlocksPetId)
                                            feedbackBanner = "EQUIPPED: ${entry.title}"
                                        }
                                        !isUnlocked -> {
                                            val res = AccountAndInventoryManager.claimStoreEntry(context, entry)
                                            feedbackBanner = res.getOrElse { it.message ?: "Unable to unlock" }
                                        }
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Visual Preview Container
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(NothingDarkBackground)
                                        .border(1.dp, NothingBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isTheme -> {
                                            ThemePreviewVisual(
                                                isLightThemePreview = entry.unlocksThemeId == "theme_light",
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(6.dp)
                                            )
                                        }
                                        petBitmap != null -> {
                                            Image(
                                                bitmap = petBitmap.asImageBitmap(),
                                                contentDescription = entry.title,
                                                modifier = Modifier
                                                    .size(82.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                        }
                                        else -> {
                                            PlaceholderCubeVisual(
                                                size = 64.dp,
                                                accentHighlight = entry.isFeatured
                                            )
                                        }
                                    }

                                    // Sale / Featured badge pill on top-left corner
                                    if (entry.saleBadge != null) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = NothingRed,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(6.dp)
                                        ) {
                                            Text(
                                                text = "SALE",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                // Minimal Item Name
                                Text(
                                    text = entry.title,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )

                                // Action / Price Pill Button
                                val btnColor = when {
                                    isThemeActive -> NothingRed
                                    isTheme -> NothingSurfaceVariant
                                    isPetEquipped -> Color(0xFF00E676).copy(alpha = 0.16f)
                                    isUnlocked -> Color(0xFF00E676).copy(alpha = 0.16f)
                                    entry.isAvailableNow -> NothingRed
                                    else -> NothingSurfaceVariant
                                }
                                val btnBorder = when {
                                    isThemeActive -> NothingRed
                                    isTheme -> NothingBorder
                                    isUnlocked -> Color(0xFF00E676)
                                    entry.isAvailableNow -> NothingRed
                                    else -> NothingBorder
                                }
                                val btnText = when {
                                    isThemeActive -> "✓ ACTIVE"
                                    isTheme -> "APPLY"
                                    isPetEquipped -> "✓ EQUIPPED"
                                    isUnlocked && entry.unlocksPetId != null -> "EQUIP"
                                    isUnlocked -> "✓ OWNED"
                                    entry.isAvailableNow -> entry.priceLabel
                                    else -> "SOON"
                                }
                                val btnTextColor = when {
                                    isThemeActive -> Color.White
                                    isTheme -> NothingWhite
                                    isUnlocked -> Color(0xFF00E676)
                                    entry.isAvailableNow -> Color.White
                                    else -> NothingTextTertiary
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = btnColor,
                                    border = BorderStroke(1.dp, btnBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = btnText,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = btnTextColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
