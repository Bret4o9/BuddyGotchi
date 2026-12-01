package com.example.buddygotchi

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.buddygotchi.ui.theme.Dseg7FontFamily
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import com.example.buddygotchi.ui.nothingDotGrid
import com.example.buddygotchi.ui.DashboardGridBackground
import com.example.buddygotchi.ui.SlimScrollWheel
import com.example.buddygotchi.ui.theme.*
import com.example.buddygotchi.squad.SquadDashboardPage
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    initialTargetPage: String? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun triggerDropHaptic() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(15)
            }
        } catch (_: Exception) {}
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun triggerSnap() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(30)
            }
        } catch (_: Exception) {}
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun triggerTick() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Exception) {}
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun triggerConfirmPulse() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Exception) {}
    }

    var pages by remember {
        mutableStateOf(DashboardPagesManager.loadPages(context))
    }
    var customPageLayouts by remember {
        mutableStateOf(DashboardPagesManager.loadAllCustomLayouts(context, pages))
    }
    var showPagesMenu by remember { mutableStateOf(false) }
    var showAccountLegalDialog by remember { mutableStateOf(false) }
    var accountHubInitialTab by remember { mutableStateOf(AccountHubTab.ACCOUNT) }
    LaunchedEffect(Unit) {
        AccountAndInventoryManager.ensureInitialized(context)
    }
    val isAccountLoggedIn by AccountAndInventoryManager.isLoggedInState
    val accountUsername by AccountAndInventoryManager.accountUsernameState

    val initialPageIndex = remember(initialTargetPage) {
        if (initialTargetPage == "SQUAD") {
            val squadIdx = pages.indexOfFirst { it.type == DashboardPageType.SQUAD }
            if (squadIdx != -1) return@remember squadIdx
        }
        val idx = pages.indexOfFirst { it.type == DashboardPageType.MAIN }
        if (idx != -1) idx else 1
    }
    val pagerState = rememberPagerState(initialPage = initialPageIndex, pageCount = { pages.size })

    LaunchedEffect(initialTargetPage) {
        if (initialTargetPage == "SQUAD") {
            val squadIdx = pages.indexOfFirst { it.type == DashboardPageType.SQUAD }
            if (squadIdx != -1 && squadIdx != pagerState.currentPage) {
                pagerState.animateScrollToPage(squadIdx)
            }
        }
    }

    val currentSnappedPage by remember(pages) {
        derivedStateOf {
            val livePageFloat = pagerState.currentPage + pagerState.currentPageOffsetFraction
            livePageFloat.roundToInt().coerceIn(0, (pages.size - 1).coerceAtLeast(0))
        }
    }
    val isCurrentPageSquad = pages.getOrNull(currentSnappedPage)?.type == DashboardPageType.SQUAD
    val isMainPageActive = pages.getOrNull(currentSnappedPage)?.type == DashboardPageType.MAIN

    LaunchedEffect(isMainPageActive) {
        Buddy3DManager.isRenderingActiveState.value = isMainPageActive
    }
    var lastTickedPage by remember { mutableIntStateOf(initialPageIndex) }
    var hasInitializedSettled by remember { mutableStateOf(false) }
    LaunchedEffect(currentSnappedPage) {
        if (currentSnappedPage != lastTickedPage) {
            triggerTick()
            lastTickedPage = currentSnappedPage
        }
    }
    LaunchedEffect(pagerState.settledPage) {
        if (hasInitializedSettled) {
            triggerConfirmPulse()
        } else {
            hasInitializedSettled = true
        }
    }

    var tasks by remember {
        mutableStateOf(TaskManager.getTasks(context))
    }
    var buddyXp by remember {
        mutableIntStateOf(TaskManager.getBuddyXp(context))
    }
    val liveBuddyXp by TaskManager.buddyXpState
    LaunchedEffect(liveBuddyXp) {
        if (buddyXp != liveBuddyXp) {
            buddyXp = liveBuddyXp
        }
    }
    val buddyLevel = remember(buddyXp) { (buddyXp / 50) + 1 }

    val nextTask = remember(tasks) {
        val now = System.currentTimeMillis()
        tasks.filter { !it.isCompleted && it.taskTime.time >= now }
            .minByOrNull { it.taskTime.time }
            ?: tasks.filter { !it.isCompleted }.minByOrNull { it.taskTime.time }
    }

    var layout by remember {
        mutableStateOf(DashboardLayoutManager.loadLayout(context))
    }

    // Edit Mode state
    var isEditMode by remember { mutableStateOf(false) }
    var isChildPageDraggingWidget by remember { mutableStateOf(false) }
    var isNotesExpanded by remember { mutableStateOf(false) }
    var isPasswordsExpanded by remember { mutableStateOf(false) }
    var isGroceryExpanded by remember { mutableStateOf(false) }
    var activeResizeWidgetId by remember { mutableStateOf<DashboardWidgetId?>(null) }
    var activeResizePreviewSize by remember { mutableStateOf<WidgetSize?>(null) }
    var focusedEditWidgetId by remember { mutableStateOf<DashboardWidgetId?>(null) }
    var editFocusTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(isEditMode) {
        if (!isEditMode) {
            focusedEditWidgetId = null
        }
    }

    var leftLayout by remember {
        mutableStateOf(LeftDashboardLayoutManager.loadLayout(context))
    }

    fun updateLeftLayout(newLayout: List<DashboardWidgetItem>) {
        leftLayout = newLayout
        LeftDashboardLayoutManager.saveLayout(context, newLayout)
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    var notes by remember { mutableStateOf(NotesManager.getNotes(context)) }
    var passwords by remember { mutableStateOf(PasswordsManager.getPasswords(context)) }
    var groceryLists by remember { mutableStateOf(GroceryManager.getLists(context)) }

    var mainExpandedState by remember { mutableStateOf(LeftPageExpandedState.COLLAPSED) }
    var initialEditingMainNoteId by remember { mutableStateOf<String?>(null) }
    var initialEditingMainPasswordId by remember { mutableStateOf<String?>(null) }
    var initialEditingMainGroceryId by remember { mutableStateOf<String?>(null) }

    // Auto-expand if NOTES, PASSWORDS, or GROCERY is the ONLY widget on Main page;
    // Auto-collapse into a smaller widget when a second widget is added.
    val mainSingleWidgetId = if (layout.size == 1) layout[0].widgetId else null
    LaunchedEffect(layout.size, mainSingleWidgetId) {
        if (layout.size == 1) {
            when (layout[0].widgetId) {
                DashboardWidgetId.NOTES -> {
                    mainExpandedState = LeftPageExpandedState.NOTES
                    isNotesExpanded = true
                    isPasswordsExpanded = false
                    isGroceryExpanded = false
                    if (isEditMode) isEditMode = false
                }
                DashboardWidgetId.PASSWORDS -> {
                    mainExpandedState = LeftPageExpandedState.PASSWORDS
                    isPasswordsExpanded = true
                    isNotesExpanded = false
                    isGroceryExpanded = false
                    if (isEditMode) isEditMode = false
                }
                DashboardWidgetId.GROCERY -> {
                    mainExpandedState = LeftPageExpandedState.GROCERY
                    isGroceryExpanded = true
                    isNotesExpanded = false
                    isPasswordsExpanded = false
                    if (isEditMode) isEditMode = false
                }
                else -> {
                    mainExpandedState = LeftPageExpandedState.COLLAPSED
                    isNotesExpanded = false
                    isPasswordsExpanded = false
                    isGroceryExpanded = false
                }
            }
        } else {
            mainExpandedState = LeftPageExpandedState.COLLAPSED
            isNotesExpanded = false
            isPasswordsExpanded = false
            isGroceryExpanded = false
        }
    }

    fun updateLayout(newLayout: List<DashboardWidgetItem>) {
        layout = newLayout
        DashboardLayoutManager.saveLayout(context, newLayout)
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    var isShelfOpen by remember { mutableStateOf(false) }
    var isHoveringShelf by remember { mutableStateOf(false) }
    var shelfBoundsInRoot by remember { mutableStateOf<Rect?>(null) }

    fun checkDropOnShelf(pointerInRoot: Offset?, cardTopInRoot: Float?, dragY: Float, canRemove: Boolean): Boolean {
        if (!canRemove) return false
        val bounds = shelfBoundsInRoot
        val thresholdY = if (bounds != null) {
            bounds.bottom + with(density) { 36.dp.toPx() }
        } else {
            with(density) { 150.dp.toPx() }
        }
        val pointerOver = pointerInRoot?.let { pt ->
            pt.y <= thresholdY
        } ?: false
        val cardTopOver = cardTopInRoot?.let { topY ->
            val cardShelfThreshold = if (bounds != null) bounds.bottom + with(density) { 10.dp.toPx() } else with(density) { 120.dp.toPx() }
            topY <= cardShelfThreshold && dragY <= -with(density) { 30.dp.toPx() }
        } ?: false
        return pointerOver || cardTopOver
    }
    LaunchedEffect(isCurrentPageSquad) {
        if (isCurrentPageSquad && isShelfOpen) {
            isShelfOpen = false
        }
    }

    val shelfWidgets = remember(layout, leftLayout, customPageLayouts) {
        val deployed = (layout.map { it.widgetId } + leftLayout.map { it.widgetId } + customPageLayouts.values.flatMap { it.map { w -> w.widgetId } }).toSet()
        DashboardWidgetId.entries.filter { it.canRemove && it !in deployed }
    }

    fun deployWidget(widgetId: DashboardWidgetId, targetPage: Int) {
        val targetPageItem = pages.getOrNull(targetPage)
        when {
            targetPageItem?.id == "page_left" -> {
                val newLeft = LeftDashboardLayoutManager.addWidget(leftLayout, widgetId)
                updateLeftLayout(newLeft)
            }
            targetPageItem?.type == DashboardPageType.MAIN -> {
                val newMain = DashboardLayoutManager.addWidget(layout, widgetId)
                updateLayout(newMain)
            }
            targetPageItem?.type == DashboardPageType.CUSTOM_GRID -> {
                val curr = customPageLayouts[targetPageItem.id] ?: emptyList()
                val updated = LeftDashboardLayoutManager.addWidget(curr, widgetId)
                customPageLayouts = customPageLayouts + (targetPageItem.id to updated)
                DashboardPagesManager.saveCustomPageLayout(context, targetPageItem.id, updated)
            }
            else -> {
                val newLeft = LeftDashboardLayoutManager.addWidget(leftLayout, widgetId)
                updateLeftLayout(newLeft)
            }
        }
    }

    val scrollState = rememberScrollState()

    fun resetCurrentPage() {
        val currentPageItem = pages.getOrNull(pagerState.currentPage)
        when {
            currentPageItem?.type == DashboardPageType.MAIN -> {
                val defaultMainLayout = DashboardLayoutManager.getDefaultLayout()
                val defaultIds = defaultMainLayout.map { it.widgetId }.toSet()

                // Remove any default Main page widgets from secondary/custom pages to prevent duplicates
                if (leftLayout.any { it.widgetId in defaultIds }) {
                    updateLeftLayout(leftLayout.filter { it.widgetId !in defaultIds })
                }
                val updatedCustomLayouts = customPageLayouts.toMutableMap()
                var customChanged = false
                customPageLayouts.forEach { (pageId, pageWidgets) ->
                    if (pageWidgets.any { it.widgetId in defaultIds }) {
                        val filtered = pageWidgets.filter { it.widgetId !in defaultIds }
                        updatedCustomLayouts[pageId] = filtered
                        DashboardPagesManager.saveCustomPageLayout(context, pageId, filtered)
                        customChanged = true
                    }
                }
                if (customChanged) {
                    customPageLayouts = updatedCustomLayouts
                }

                updateLayout(defaultMainLayout)
                activeResizeWidgetId = null
                activeResizePreviewSize = null
                focusedEditWidgetId = null
                triggerSnap()
                coroutineScope.launch {
                    scrollState.animateScrollTo(0)
                }
                Toast.makeText(context, "MAIN PAGE RESET TO DEFAULT", Toast.LENGTH_SHORT).show()
            }
            currentPageItem?.id == "page_left" -> {
                updateLeftLayout(emptyList())
                triggerSnap()
                Toast.makeText(context, "${currentPageItem.title} RESET TO SHELF", Toast.LENGTH_SHORT).show()
            }
            currentPageItem?.type == DashboardPageType.CUSTOM_GRID -> {
                val pageId = currentPageItem.id
                customPageLayouts = customPageLayouts + (pageId to emptyList())
                DashboardPagesManager.saveCustomPageLayout(context, pageId, emptyList())
                triggerSnap()
                Toast.makeText(context, "${currentPageItem.title} RESET TO SHELF", Toast.LENGTH_SHORT).show()
            }
        }
    }
    var draggedIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val dropAnimOffsetY = remember { Animatable(0f) }
    var isDropping by remember { mutableStateOf(false) }
    val gapPx = with(density) { 14.dp.toPx() }

    val activeDragY = if (isDropping) dropAnimOffsetY.value else dragOffsetY
    val currentTargetIndex = remember(draggedIndex, activeDragY, layout) {
        draggedIndex?.let { d ->
            computeTargetIndex(d, activeDragY, layout, density, gapPx)
        } ?: 0
    }

    val packedRows = remember(layout) {
        DashboardLayoutManager.packIntoRows(layout)
    }

    val globalTouchPosition = remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
            .pointerInput(Unit) {
                try {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val pressed = event.changes.firstOrNull { it.pressed }
                            globalTouchPosition.value = pressed?.position
                        }
                    }
                } finally {
                    globalTouchPosition.value = null
                }
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Dashboard Header (Left: BUDDYGOTCHI, Center: ACCOUNT pill, Right: Page Drum Roll; generous spacing above SHELF)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 56.dp,
                        bottom = 16.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                    Text(
                        text = if (isEditMode) "EDITING LAYOUT" else "BUDDYGOTCHI",
                        fontSize = if (isEditMode) 12.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (isEditMode) 1.4.sp else 2.sp,
                        color = NothingRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isEditMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isCurrentPageSquad) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = NothingCardSurface,
                                border = BorderStroke(1.dp, NothingBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        resetCurrentPage()
                                    }
                                    .semantics { contentDescription = "Reset current page layout" }
                            ) {
                                Text(
                                    text = "RESET",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = NothingWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(NothingRed)
                                .clickable {
                                    isEditMode = false
                                    triggerDropHaptic()
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "✓ DONE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                } else {
                    // Centered Account Pill with generous spacing between BUDDYGOTCHI and Page Drum Roll
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NothingCardSurface,
                        border = BorderStroke(1.dp, if (isAccountLoggedIn) NothingRed else NothingBorder),
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                accountHubInitialTab = AccountHubTab.ACCOUNT
                                showAccountLegalDialog = true
                                triggerTick()
                            }
                            .semantics {
                                contentDescription = "Open Account, Pets and Items Inventory, and Legal Settings"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isAccountLoggedIn) Color(0xFF00E676) else NothingTextSecondary)
                            )
                            Text(
                                text = if (isAccountLoggedIn) accountUsername.take(10) else "ACCOUNT",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = NothingWhite
                            )
                        }
                    }

                    // Drum Roll Page Indicator on the right
                    PageDrumRollIndicator(
                        pagerState = pagerState,
                        pages = pages,
                        isMenuOpen = showPagesMenu,
                        onClick = {
                            showPagesMenu = !showPagesMenu
                            triggerTick()
                        }
                    )
                }
            }

            // Shelf Strip (resides below the title and above the widgets grid; hidden on dedicated Squad page)
            AnimatedVisibility(
                visible = !isCurrentPageSquad,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ShelfStrip(
                    isOpen = isShelfOpen,
                    stashedCount = shelfWidgets.size,
                    isDropTargetHovered = isHoveringShelf,
                    onClick = { isShelfOpen = !isShelfOpen },
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            shelfBoundsInRoot = coords.boundsInRoot()
                        }
                        .padding(
                            start = DashboardGridDefaults.HORIZONTAL_PADDING,
                            end = DashboardGridDefaults.HORIZONTAL_PADDING,
                            bottom = 10.dp
                        )
                )
            }

            // HorizontalPager holding Left Page, Main Dashboard, Right Page
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 2,
                userScrollEnabled = !isEditMode && draggedIndex == null && !isChildPageDraggingWidget && !Buddy3DManager.isInteractingWith3DState.value,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val pageOffset = ((pageIndex - pagerState.currentPage) - pagerState.currentPageOffsetFraction)
                            val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                            val clampedOffset = pageOffset.coerceIn(-1f, 1f)
                            val isLeft = clampedOffset < 0f

                            // Pivot at the seam between adjacent pages
                            transformOrigin = TransformOrigin(
                                pivotFractionX = if (isLeft) 1f else 0f,
                                pivotFractionY = 0.5f
                            )

                            // 3D Drum roll cylinder rotation (55 deg polygon face)
                            rotationY = clampedOffset * 55f

                            // Perspective camera distance for pronounced mechanical depth
                            cameraDistance = 12f * density.density

                            // Cylinder scale: curves away into depth
                            val scale = (1f - absOffset * 0.14f).coerceIn(0.82f, 1f)
                            scaleX = scale
                            scaleY = scale

                            // Atmospheric cylindrical lighting fade
                            alpha = (1f - absOffset * 0.45f).coerceIn(0.50f, 1f)
                        }
                ) {
                    val currentPageItem = pages.getOrNull(pageIndex)
                    when {
                        currentPageItem == null -> Box(Modifier.fillMaxSize())
                        currentPageItem.id == "page_left" -> {
                            LeftDashboardPage(
                                layout = leftLayout,
                                onUpdateLayout = { updateLeftLayout(it) },
                                notes = notes,
                                onNotesUpdated = { notes = it },
                                passwords = passwords,
                                onPasswordsUpdated = { passwords = it },
                                groceryLists = groceryLists,
                                onGroceryListsUpdated = { groceryLists = it },
                                onFinishGroceryTaskReward = { buddyXp = TaskManager.getBuddyXp(context) },
                                tasks = tasks,
                                onToggleTask = { task -> tasks = TaskManager.toggleTask(context, task.id) },
                                onClearDoneTasks = { tasks = TaskManager.clearDoneTasks(context) },
                                nextTask = nextTask,
                                buddyXp = buddyXp,
                                buddyLevel = buddyLevel,
                                onTaskCreated = { task -> tasks = TaskManager.addTask(context, task) },
                                isEditMode = isEditMode,
                                onSetEditMode = { isEditMode = it },
                                onNotesExpandedChanged = { isNotesExpanded = it },
                                onPasswordsExpandedChanged = { isPasswordsExpanded = it },
                                onGroceryExpandedChanged = { isGroceryExpanded = it },
                                onDraggingChanged = { isChildPageDraggingWidget = it },
                                isShelfHovered = isHoveringShelf,
                                onHoverShelf = { isHoveringShelf = it },
                                shelfBounds = shelfBoundsInRoot
                            )
                        }
                        currentPageItem.type == DashboardPageType.MAIN -> {
                        AnimatedContent(
                            targetState = mainExpandedState,
                            transitionSpec = {
                                if (targetState != LeftPageExpandedState.COLLAPSED) {
                                    (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                            scaleIn(initialScale = 0.94f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                                        .togetherWith(
                                            fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                                    scaleOut(targetScale = 1.04f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                                        )
                                } else {
                                    (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                            scaleIn(initialScale = 1.04f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                                        .togetherWith(
                                            fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                                    scaleOut(targetScale = 0.94f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                                        )
                                }
                            },
                            label = "MainPageExpandTransition"
                        ) { state ->
                            when (state) {
                                LeftPageExpandedState.NOTES -> {
                                    NotesExpandedView(
                                        notes = notes,
                                        initialEditingNoteId = initialEditingMainNoteId,
                                        onNotesUpdated = { notes = it },
                                        onCollapse = {
                                            mainExpandedState = LeftPageExpandedState.COLLAPSED
                                            isNotesExpanded = false
                                            initialEditingMainNoteId = null
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                LeftPageExpandedState.PASSWORDS -> {
                                    PasswordsExpandedView(
                                        passwords = passwords,
                                        initialEditingPasswordId = initialEditingMainPasswordId,
                                        onPasswordsUpdated = { passwords = it },
                                        onCollapse = {
                                            mainExpandedState = LeftPageExpandedState.COLLAPSED
                                            isPasswordsExpanded = false
                                            initialEditingMainPasswordId = null
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                LeftPageExpandedState.GROCERY -> {
                                    GroceryExpandedView(
                                        groceryLists = groceryLists,
                                        initialEditingListId = initialEditingMainGroceryId,
                                        onListsUpdated = { groceryLists = it },
                                        onFinishTaskReward = { buddyXp = TaskManager.getBuddyXp(context) },
                                        onCollapse = {
                                            mainExpandedState = LeftPageExpandedState.COLLAPSED
                                            isGroceryExpanded = false
                                            initialEditingMainGroceryId = null
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                LeftPageExpandedState.COLLAPSED -> {
                                    BoxWithConstraints(
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                            val contentWidth = maxWidth - (DashboardGridDefaults.HORIZONTAL_PADDING * 2)
                            val viewportHeightPx = with(density) { maxHeight.toPx() }

                            AutoScrollToEditingWidgetEffect(
                                isEditMode = isEditMode,
                                focusedWidgetId = focusedEditWidgetId,
                                focusTrigger = editFocusTrigger,
                                packedRows = packedRows,
                                activeResizeWidgetId = activeResizeWidgetId,
                                activeResizePreviewSize = activeResizePreviewSize,
                                viewportHeightPx = viewportHeightPx,
                                scrollState = scrollState
                            )

                            // Aligned Modular Dot Grid Background (with connecting blueprint lines in edit mode & resize illumination)
                            DashboardGridBackground(
                                isEditMode = isEditMode,
                                packedRows = packedRows,
                                activeResizeWidgetId = activeResizeWidgetId,
                                activeResizePreviewSize = activeResizePreviewSize,
                                scrollYProvider = { scrollState.value.toFloat() },
                                modifier = Modifier.fillMaxSize()
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState, enabled = draggedIndex == null && !Buddy3DManager.isInteractingWith3DState.value)
                                    .padding(
                                        start = DashboardGridDefaults.HORIZONTAL_PADDING,
                                        end = DashboardGridDefaults.HORIZONTAL_PADDING,
                                        top = 2.dp,
                                        bottom = 32.dp
                                    )
                                    .animateContentSize(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ),
                                verticalArrangement = Arrangement.spacedBy(DashboardGridDefaults.GAP)
                            ) {
                                // Render Rows of Widgets
                                packedRows.forEach { rowItems ->
                                    if (rowItems.size == 1) {
                                        val item = rowItems[0]
                                        val itemIndex = layout.indexOfFirst { it.widgetId == item.widgetId }
                                        val isThisItemDragged = (itemIndex == draggedIndex && itemIndex != -1)

                                        val itemScale by animateFloatAsState(
                                            targetValue = if (isThisItemDragged) (if (isHoveringShelf) 0.84f else 0.94f) else 1f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            ),
                                            label = "itemScale_${item.widgetId}"
                                        )
                                        val targetDisplacement = remember(itemIndex, draggedIndex, currentTargetIndex, layout) {
                                            if (itemIndex != -1) {
                                                computeDisplacementForIndex(itemIndex, draggedIndex, currentTargetIndex, layout, density, gapPx)
                                            } else 0f
                                        }
                                        val animatedDisplacement by animateFloatAsState(
                                            targetValue = targetDisplacement,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            ),
                                            label = "itemDisplacement_${item.widgetId}"
                                        )
                                        val effectiveOffsetY = if (isThisItemDragged) activeDragY else animatedDisplacement

                                        val widgetWidth = DashboardGridDefaults.getWidgetWidth(item.size.cols, contentWidth)

                                        key(item.widgetId) {
                                            DashboardWidgetContainer(
                                                item = item,
                                                isEditMode = isEditMode,
                                                onEnterEditMode = {
                                                    focusedEditWidgetId = item.widgetId
                                                    editFocusTrigger++
                                                    isEditMode = true
                                                },
                                                onFocusInEditMode = {
                                                    focusedEditWidgetId = item.widgetId
                                                    editFocusTrigger++
                                                },
                                                onResize = { newSize ->
                                                    focusedEditWidgetId = item.widgetId
                                                    editFocusTrigger++
                                                    updateLayout(DashboardLayoutManager.updateWidgetSize(layout, item.widgetId, newSize))
                                                },
                                                onResizePreview = { previewSize, _ ->
                                                    if (previewSize != null) {
                                                        focusedEditWidgetId = item.widgetId
                                                    }
                                                    activeResizeWidgetId = if (previewSize != null) item.widgetId else null
                                                    activeResizePreviewSize = previewSize
                                                },
                                                onStashToShelf = {
                                                    updateLayout(DashboardLayoutManager.removeWidget(layout, item.widgetId))
                                                },
                                                isPickedUp = isThisItemDragged,
                                                isHoveringShelf = isThisItemDragged && isHoveringShelf,
                                                onCheckOverShelf = { rootPos, cardTop ->
                                                    val over = checkDropOnShelf(rootPos, cardTop, dragOffsetY, item.widgetId.canRemove)
                                                    isHoveringShelf = over
                                                    over
                                                },
                                                onDragReorderStart = {
                                                    if (itemIndex != -1) {
                                                        focusedEditWidgetId = item.widgetId
                                                        draggedIndex = itemIndex
                                                        dragOffsetY = 0f
                                                        isDropping = false
                                                        isHoveringShelf = false
                                                    }
                                                },
                                                onDragReorderMove = { dy ->
                                                    dragOffsetY += dy
                                                },
                                                onDragReorderEnd = { droppedOnShelf ->
                                                    coroutineScope.launch {
                                                        val d = draggedIndex
                                                        isHoveringShelf = false
                                                        if (d != null && d != -1) {
                                                            val draggedItem = layout.getOrNull(d)
                                                            if (droppedOnShelf && draggedItem != null && draggedItem.widgetId.canRemove) {
                                                                triggerSnap()
                                                                updateLayout(DashboardLayoutManager.removeWidget(layout, draggedItem.widgetId))
                                                                dragOffsetY = 0f
                                                                dropAnimOffsetY.snapTo(0f)
                                                                isDropping = false
                                                                draggedIndex = null
                                                                return@launch
                                                            }
                                                            try {
                                                                val t = computeTargetIndex(d, dragOffsetY, layout, density, gapPx)
                                                                isDropping = true
                                                                dropAnimOffsetY.snapTo(dragOffsetY)
                                                                if (t != d) {
                                                                    val landingOffset = computeLandingOffset(d, t, layout, density, gapPx)
                                                                    dropAnimOffsetY.animateTo(
                                                                        targetValue = landingOffset,
                                                                        animationSpec = spring(
                                                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                                                            stiffness = Spring.StiffnessMedium
                                                                        )
                                     )
                                                                    val newLayout = DashboardLayoutManager.moveItem(layout, d, t)
                                                                    updateLayout(newLayout)
                                                                    triggerDropHaptic()
                                                                } else {
                                                                    dropAnimOffsetY.animateTo(0f, spring(Spring.DampingRatioLowBouncy))
                                                                }
                                                                if (draggedItem != null) {
                                                                    focusedEditWidgetId = draggedItem.widgetId
                                                                    editFocusTrigger++
                                                                }
                                                            } finally {
                                                                dragOffsetY = 0f
                                                                dropAnimOffsetY.snapTo(0f)
                                                                isDropping = false
                                                                draggedIndex = null
                                                            }
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .width(widgetWidth)
                                                    .zIndex(if (isThisItemDragged) 100f else 1f)
                                                    .offset { IntOffset(0, effectiveOffsetY.roundToInt()) }
                                                    .graphicsLayer {
                                                        scaleX = itemScale
                                                        scaleY = itemScale
                                                        shadowElevation = if (isThisItemDragged) with(density) { 12.dp.toPx() } else 0f
                                                        shape = RoundedCornerShape(if (item.size.cols == 1 && item.size.rows == 1) 20.dp else 24.dp)
                                                        clip = false
                                                    }
                                            ) { liveSize ->
                                                RenderDashboardWidgetContent(
                                                    item = item,
                                                    liveSize = liveSize,
                                                    isEditMode = isEditMode,
                                                    tasks = tasks,
                                                    onToggleTask = { task -> tasks = TaskManager.toggleTask(context, task.id) },
                                                    onClearDoneTasks = { tasks = TaskManager.clearDoneTasks(context) },
                                                    nextTask = nextTask,
                                                    buddyXp = buddyXp,
                                                    buddyLevel = buddyLevel,
                                                    onTaskCreated = { newTask ->
                                                        tasks = TaskManager.addTask(context, newTask)
                                                        buddyXp = TaskManager.getBuddyXp(context)
                                                    },
                                                    getTouchPosition = { globalTouchPosition.value },
                                                    notes = notes,
                                                    onNotesUpdated = { notes = it },
                                                    onExpandNotes = {
                                                        if (!isEditMode) {
                                                            initialEditingMainNoteId = null
                                                            mainExpandedState = LeftPageExpandedState.NOTES
                                                            isNotesExpanded = true
                                                        }
                                                    },
                                                    onQuickCreateNote = {
                                                        if (!isEditMode) {
                                                            val newNote = NoteItem(
                                                                title = "",
                                                                content = "",
                                                                updatedAt = System.currentTimeMillis()
                                                            )
                                                            notes = NotesManager.upsertNote(context, newNote)
                                                            initialEditingMainNoteId = newNote.id
                                                            mainExpandedState = LeftPageExpandedState.NOTES
                                                            isNotesExpanded = true
                                                        }
                                                    },
                                                    passwords = passwords,
                                                    onPasswordsUpdated = { passwords = it },
                                                    onExpandPasswords = {
                                                        if (!isEditMode) {
                                                            initialEditingMainPasswordId = null
                                                            mainExpandedState = LeftPageExpandedState.PASSWORDS
                                                            isPasswordsExpanded = true
                                                        }
                                                    },
                                                    onQuickCreatePassword = {
                                                        if (!isEditMode) {
                                                            val newPass = PasswordItem(
                                                                title = "",
                                                                password = "",
                                                                username = "",
                                                                updatedAt = System.currentTimeMillis()
                                                            )
                                                            passwords = PasswordsManager.upsertPassword(context, newPass)
                                                            initialEditingMainPasswordId = newPass.id
                                                            mainExpandedState = LeftPageExpandedState.PASSWORDS
                                                            isPasswordsExpanded = true
                                                        }
                                                    },
                                                    groceryLists = groceryLists,
                                                    onGroceryListsUpdated = { groceryLists = it },
                                                    onExpandGrocery = {
                                                        if (!isEditMode) {
                                                            initialEditingMainGroceryId = null
                                                            mainExpandedState = LeftPageExpandedState.GROCERY
                                                            isGroceryExpanded = true
                                                        }
                                                    },
                                                    onQuickCreateGrocery = {
                                                        if (!isEditMode) {
                                                            val newGrocery = GroceryList(
                                                                title = "GROCERY LIST",
                                                                entries = emptyList(),
                                                                viewMode = GroceryViewMode.LIST,
                                                                updatedAt = System.currentTimeMillis()
                                                            )
                                                            groceryLists = GroceryManager.upsertList(context, newGrocery)
                                                            initialEditingMainGroceryId = newGrocery.id
                                                            mainExpandedState = LeftPageExpandedState.GROCERY
                                                            isGroceryExpanded = true
                                                        }
                                                    },
                                                    onFinishGroceryTaskReward = { buddyXp = TaskManager.getBuddyXp(context) }
                                                )
                                            }
                                        }
                                    } else {
                                        // Multiple widgets side-by-side in this row (e.g. Next + Buddy, or Cubes)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .animateContentSize(
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                                        stiffness = Spring.StiffnessMediumLow
                                                    )
                                                ),
                                            horizontalArrangement = Arrangement.spacedBy(DashboardGridDefaults.GAP),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            rowItems.forEach { item ->
                                                val itemIndex = layout.indexOfFirst { it.widgetId == item.widgetId }
                                                val isThisItemDragged = (itemIndex == draggedIndex && itemIndex != -1)

                                                val itemScale by animateFloatAsState(
                                                    targetValue = if (isThisItemDragged) (if (isHoveringShelf) 0.84f else 0.94f) else 1f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                                        stiffness = Spring.StiffnessMediumLow
                                                    ),
                                                    label = "itemScale_${item.widgetId}"
                                                )
                                                val targetDisplacement = remember(itemIndex, draggedIndex, currentTargetIndex, layout) {
                                                    if (itemIndex != -1) {
                                                        computeDisplacementForIndex(itemIndex, draggedIndex, currentTargetIndex, layout, density, gapPx)
                                                    } else 0f
                                                }
                                                val animatedDisplacement by animateFloatAsState(
                                                    targetValue = targetDisplacement,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                                        stiffness = Spring.StiffnessMediumLow
                                                    ),
                                                    label = "itemDisplacement_${item.widgetId}"
                                                )
                                                val effectiveOffsetY = if (isThisItemDragged) activeDragY else animatedDisplacement

                                                val itemWidth = DashboardGridDefaults.getWidgetWidth(item.size.cols, contentWidth)

                                                key(item.widgetId) {
                                                    DashboardWidgetContainer(
                                                        item = item,
                                                        isEditMode = isEditMode,
                                                        onEnterEditMode = {
                                                            focusedEditWidgetId = item.widgetId
                                                            editFocusTrigger++
                                                            isEditMode = true
                                                        },
                                                        onFocusInEditMode = {
                                                            focusedEditWidgetId = item.widgetId
                                                            editFocusTrigger++
                                                        },
                                                        onResize = { newSize ->
                                                            focusedEditWidgetId = item.widgetId
                                                            editFocusTrigger++
                                                            updateLayout(DashboardLayoutManager.updateWidgetSize(layout, item.widgetId, newSize))
                                                        },
                                                        onResizePreview = { previewSize, _ ->
                                                            if (previewSize != null) {
                                                                focusedEditWidgetId = item.widgetId
                                                            }
                                                            activeResizeWidgetId = if (previewSize != null) item.widgetId else null
                                                            activeResizePreviewSize = previewSize
                                                        },
                                                        onStashToShelf = {
                                                            updateLayout(DashboardLayoutManager.removeWidget(layout, item.widgetId))
                                                        },
                                                        isPickedUp = isThisItemDragged,
                                                        isHoveringShelf = isThisItemDragged && isHoveringShelf,
                                                        onCheckOverShelf = { rootPos, cardTop ->
                                                            val over = checkDropOnShelf(rootPos, cardTop, dragOffsetY, item.widgetId.canRemove)
                                                            isHoveringShelf = over
                                                            over
                                                        },
                                                        onDragReorderStart = {
                                                            if (itemIndex != -1) {
                                                                focusedEditWidgetId = item.widgetId
                                                                draggedIndex = itemIndex
                                                                dragOffsetY = 0f
                                                                isDropping = false
                                                                isHoveringShelf = false
                                                            }
                                                        },
                                                        onDragReorderMove = { dy ->
                                                            dragOffsetY += dy
                                                        },
                                                        onDragReorderEnd = { droppedOnShelf ->
                                                            coroutineScope.launch {
                                                                val d = draggedIndex
                                                                isHoveringShelf = false
                                                                if (d != null && d != -1) {
                                                                    val draggedItem = layout.getOrNull(d)
                                                                    if (droppedOnShelf && draggedItem != null && draggedItem.widgetId.canRemove) {
                                                                        triggerSnap()
                                                                        updateLayout(DashboardLayoutManager.removeWidget(layout, draggedItem.widgetId))
                                                                        dragOffsetY = 0f
                                                                        dropAnimOffsetY.snapTo(0f)
                                                                        isDropping = false
                                                                        draggedIndex = null
                                                                        return@launch
                                                                    }
                                                                    try {
                                                                        val t = computeTargetIndex(d, dragOffsetY, layout, density, gapPx)
                                                                        isDropping = true
                                                                        dropAnimOffsetY.snapTo(dragOffsetY)
                                                                        if (t != d) {
                                                                            val landingOffset = computeLandingOffset(d, t, layout, density, gapPx)
                                                                            dropAnimOffsetY.animateTo(
                                                                                targetValue = landingOffset,
                                                                                animationSpec = spring(
                                                                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                                                                    stiffness = Spring.StiffnessMedium
                                                                                )
                                                                            )
                                                                            val newLayout = DashboardLayoutManager.moveItem(layout, d, t)
                                                                            updateLayout(newLayout)
                                                                            triggerDropHaptic()
                                                                        } else {
                                                                            dropAnimOffsetY.animateTo(0f, spring(Spring.DampingRatioLowBouncy))
                                                                        }
                                                                        if (draggedItem != null) {
                                                                            focusedEditWidgetId = draggedItem.widgetId
                                                                            editFocusTrigger++
                                                                        }
                                                                    } finally {
                                                                        dragOffsetY = 0f
                                                                        dropAnimOffsetY.snapTo(0f)
                                                                        isDropping = false
                                                                        draggedIndex = null
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier
                                                            .width(itemWidth)
                                                            .zIndex(if (isThisItemDragged) 100f else 1f)
                                                            .offset { IntOffset(0, effectiveOffsetY.roundToInt()) }
                                                            .graphicsLayer {
                                                                scaleX = itemScale
                                                                scaleY = itemScale
                                                                shadowElevation = if (isThisItemDragged) with(density) { 12.dp.toPx() } else 0f
                                                                shape = RoundedCornerShape(if (item.size.cols == 1 && item.size.rows == 1) 20.dp else 24.dp)
                                                                clip = false
                                                            }
                                                    ) { liveSize ->
                                                        RenderDashboardWidgetContent(
                                                            item = item,
                                                            liveSize = liveSize,
                                                            isEditMode = isEditMode,
                                                            tasks = tasks,
                                                            onToggleTask = { task -> tasks = TaskManager.toggleTask(context, task.id) },
                                                            onClearDoneTasks = { tasks = TaskManager.clearDoneTasks(context) },
                                                            nextTask = nextTask,
                                                            buddyXp = buddyXp,
                                                            buddyLevel = buddyLevel,
                                                            onTaskCreated = { newTask ->
                                                                tasks = TaskManager.addTask(context, newTask)
                                                                buddyXp = TaskManager.getBuddyXp(context)
                                                            },
                                                            getTouchPosition = { globalTouchPosition.value },
                                                            notes = notes,
                                                            onNotesUpdated = { notes = it },
                                                            onExpandNotes = {
                                                                if (!isEditMode) {
                                                                    initialEditingMainNoteId = null
                                                                    mainExpandedState = LeftPageExpandedState.NOTES
                                                                    isNotesExpanded = true
                                                                }
                                                            },
                                                            onQuickCreateNote = {
                                                                if (!isEditMode) {
                                                                    val newNote = NoteItem(
                                                                        title = "",
                                                                        content = "",
                                                                        updatedAt = System.currentTimeMillis()
                                                                    )
                                                                    notes = NotesManager.upsertNote(context, newNote)
                                                                    initialEditingMainNoteId = newNote.id
                                                                    mainExpandedState = LeftPageExpandedState.NOTES
                                                                    isNotesExpanded = true
                                                                }
                                                            },
                                                            passwords = passwords,
                                                            onPasswordsUpdated = { passwords = it },
                                                            onExpandPasswords = {
                                                                if (!isEditMode) {
                                                                    initialEditingMainPasswordId = null
                                                                    mainExpandedState = LeftPageExpandedState.PASSWORDS
                                                                    isPasswordsExpanded = true
                                                                }
                                                            },
                                                            onQuickCreatePassword = {
                                                                if (!isEditMode) {
                                                                    val newPass = PasswordItem(
                                                                        title = "",
                                                                        password = "",
                                                                        username = "",
                                                                        updatedAt = System.currentTimeMillis()
                                                                    )
                                                                    passwords = PasswordsManager.upsertPassword(context, newPass)
                                                                    initialEditingMainPasswordId = newPass.id
                                                                    mainExpandedState = LeftPageExpandedState.PASSWORDS
                                                                    isPasswordsExpanded = true
                                                                }
                                                            },
                                                            groceryLists = groceryLists,
                                                            onGroceryListsUpdated = { groceryLists = it },
                                                            onExpandGrocery = {
                                                                if (!isEditMode) {
                                                                    initialEditingMainGroceryId = null
                                                                    mainExpandedState = LeftPageExpandedState.GROCERY
                                                                    isGroceryExpanded = true
                                                                }
                                                            },
                                                            onQuickCreateGrocery = {
                                                                if (!isEditMode) {
                                                                    val newGrocery = GroceryList(
                                                                        title = "GROCERY LIST",
                                                                        entries = emptyList(),
                                                                        viewMode = GroceryViewMode.LIST,
                                                                        updatedAt = System.currentTimeMillis()
                                                                    )
                                                                    groceryLists = GroceryManager.upsertList(context, newGrocery)
                                                                    initialEditingMainGroceryId = newGrocery.id
                                                                    mainExpandedState = LeftPageExpandedState.GROCERY
                                                                    isGroceryExpanded = true
                                                                }
                                                            },
                                                            onFinishGroceryTaskReward = { buddyXp = TaskManager.getBuddyXp(context) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Box(modifier = Modifier.fillMaxSize()) {
                                    SlimScrollWheel(
                                        scrollState = scrollState,
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .padding(top = 16.dp, bottom = 48.dp, end = 3.dp)
                                            .fillMaxHeight()
                                    )
                                }
                        }
                    }
                }
            }
        }
                        currentPageItem.type == DashboardPageType.SQUAD -> {
                            SquadDashboardPage()
                        }
                        else -> {
                            val pageId = currentPageItem.id
                            val pageLayout = customPageLayouts[pageId] ?: emptyList()
                            LeftDashboardPage(
                                layout = pageLayout,
                                onUpdateLayout = { newL ->
                                    customPageLayouts = customPageLayouts + (pageId to newL)
                                    DashboardPagesManager.saveCustomPageLayout(context, pageId, newL)
                                },
                                saveLayout = { newL ->
                                    DashboardPagesManager.saveCustomPageLayout(context, pageId, newL)
                                },
                                notes = notes,
                                onNotesUpdated = { notes = it },
                                passwords = passwords,
                                onPasswordsUpdated = { passwords = it },
                                groceryLists = groceryLists,
                                onGroceryListsUpdated = { groceryLists = it },
                                onFinishGroceryTaskReward = { buddyXp = TaskManager.getBuddyXp(context) },
                                tasks = tasks,
                                onToggleTask = { task -> tasks = TaskManager.toggleTask(context, task.id) },
                                onClearDoneTasks = { tasks = TaskManager.clearDoneTasks(context) },
                                nextTask = nextTask,
                                buddyXp = buddyXp,
                                buddyLevel = buddyLevel,
                                onTaskCreated = { task -> tasks = TaskManager.addTask(context, task) },
                                isEditMode = isEditMode,
                                onSetEditMode = { isEditMode = it },
                                onNotesExpandedChanged = { isNotesExpanded = it },
                                onPasswordsExpandedChanged = { isPasswordsExpanded = it },
                                onGroceryExpandedChanged = { isGroceryExpanded = it },
                                onDraggingChanged = { isChildPageDraggingWidget = it },
                                isShelfHovered = isHoveringShelf,
                                onHoverShelf = { isHoveringShelf = it },
                                shelfBounds = shelfBoundsInRoot
                            )
                        }
                    }
            }
        }
    }

    // Shelf Overlay (extends down over everything else when opened)
    ShelfOverlay(
        isOpen = isShelfOpen && !isCurrentPageSquad,
        shelfWidgets = shelfWidgets,
        currentPageIndex = pagerState.currentPage,
        onClose = { isShelfOpen = false },
        onDeployWidget = { widgetId, targetPage ->
            deployWidget(widgetId, targetPage)
        },
        tasks = tasks,
        onToggleTask = { task -> tasks = TaskManager.toggleTask(context, task.id) },
        onClearDoneTasks = { tasks = TaskManager.clearDoneTasks(context) },
        nextTask = nextTask,
        buddyXp = buddyXp,
        buddyLevel = buddyLevel,
        notes = notes,
        onExpandNotes = {
            isShelfOpen = false
            coroutineScope.launch {
                pagerState.animateScrollToPage(0)
            }
        },
        onQuickCreateNote = {
            val newNote = NoteItem(
                title = "",
                content = "",
                updatedAt = System.currentTimeMillis()
            )
            notes = NotesManager.upsertNote(context, newNote)
            isShelfOpen = false
            coroutineScope.launch {
                pagerState.animateScrollToPage(0)
            }
        },
        passwords = passwords,
        onExpandPasswords = {
            isShelfOpen = false
            coroutineScope.launch {
                pagerState.animateScrollToPage(0)
            }
        },
        onQuickCreatePassword = {
            val newPass = PasswordItem(
                title = "",
                password = "",
                username = "",
                updatedAt = System.currentTimeMillis()
            )
            passwords = PasswordsManager.upsertPassword(context, newPass)
            isShelfOpen = false
            coroutineScope.launch {
                pagerState.animateScrollToPage(0)
            }
        },
        groceryLists = groceryLists,
        onGroceryListsUpdated = { groceryLists = it },
        onExpandGrocery = {
            isShelfOpen = false
            deployWidget(DashboardWidgetId.GROCERY, pagerState.currentPage)
        },
        onQuickCreateGrocery = {
            val newGrocery = GroceryList(
                title = "GROCERY LIST",
                entries = emptyList(),
                viewMode = GroceryViewMode.LIST,
                updatedAt = System.currentTimeMillis()
            )
            groceryLists = GroceryManager.upsertList(context, newGrocery)
            isShelfOpen = false
            deployWidget(DashboardWidgetId.GROCERY, pagerState.currentPage)
        }
    )

    PagesMenuDropdown(
        isOpen = showPagesMenu,
        pages = pages,
        currentPageIndex = pagerState.currentPage,
        onSelectPage = { pageIdx ->
            showPagesMenu = false
            coroutineScope.launch {
                pagerState.animateScrollToPage(pageIdx)
            }
        },
        onMovePage = { fromIdx, toIdx ->
            if (fromIdx in pages.indices && toIdx in pages.indices && fromIdx != toIdx) {
                val currentPageId = pages.getOrNull(pagerState.currentPage)?.id
                val updatedPages = DashboardPagesManager.movePage(context, fromIdx, toIdx)
                pages = updatedPages
                triggerTick()
                if (currentPageId != null) {
                    val newCurrentPage = updatedPages.indexOfFirst { it.id == currentPageId }
                    if (newCurrentPage != -1 && newCurrentPage != pagerState.currentPage) {
                        coroutineScope.launch {
                            pagerState.scrollToPage(newCurrentPage)
                        }
                    }
                }
            }
        },
        onCreatePage = { template ->
            val newPage = DashboardPagesManager.createPage(context, template)
            val updatedPages = DashboardPagesManager.loadPages(context)
            pages = updatedPages
            customPageLayouts = DashboardPagesManager.loadAllCustomLayouts(context, updatedPages)
            showPagesMenu = false
            coroutineScope.launch {
                kotlinx.coroutines.delay(80)
                pagerState.animateScrollToPage(updatedPages.lastIndex)
            }
        },
        onDeletePage = { pageId ->
            val updatedPages = DashboardPagesManager.deletePage(context, pageId)
            pages = updatedPages
            customPageLayouts = DashboardPagesManager.loadAllCustomLayouts(context, updatedPages)
            val targetPage = pagerState.currentPage.coerceAtMost(updatedPages.lastIndex)
            coroutineScope.launch {
                kotlinx.coroutines.delay(50)
                pagerState.scrollToPage(targetPage)
            }
        },
        onDismiss = {
            showPagesMenu = false
        }
    )

    // Non-intrusive Cookie / Storage & Cloud Sync Consent Banner at bottom
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        StorageAndPrivacyConsentBanner(
            onOpenLegalDetails = {
                accountHubInitialTab = AccountHubTab.LEGAL
                showAccountLegalDialog = true
            }
        )
    }

    if (showAccountLegalDialog) {
        AccountAndLegalHubDialog(
            initialTab = accountHubInitialTab,
            onDismiss = { showAccountLegalDialog = false },
            onDataChanged = {
                buddyXp = TaskManager.getBuddyXp(context)
                notes = NotesManager.getNotes(context)
                passwords = PasswordsManager.getPasswords(context)
                groceryLists = GroceryManager.getLists(context)
                tasks = TaskManager.getTasks(context)
            }
        )
    }
}
}

private fun getItemHeightPx(item: DashboardWidgetItem, density: Density): Float = with(density) {
    DashboardGridDefaults.getWidgetHeight(item.size).toPx()
}

private fun computeTargetIndex(
    draggedIndex: Int,
    dy: Float,
    layout: List<DashboardWidgetItem>,
    density: Density,
    gapPx: Float
): Int {
    var target = draggedIndex
    if (dy > 0) {
        var threshold = 0f
        for (i in (draggedIndex + 1)..layout.lastIndex) {
            val h = getItemHeightPx(layout[i], density) + gapPx
            if (dy > threshold + h * 0.45f) {
                target = i
                threshold += h
            } else {
                break
            }
        }
    } else if (dy < 0) {
        var threshold = 0f
        val absDy = abs(dy)
        for (i in (draggedIndex - 1) downTo 0) {
            val h = getItemHeightPx(layout[i], density) + gapPx
            if (absDy > threshold + h * 0.45f) {
                target = i
                threshold += h
            } else {
                break
            }
        }
    }
    return target
}

private fun computeLandingOffset(
    draggedIndex: Int,
    targetIndex: Int,
    layout: List<DashboardWidgetItem>,
    density: Density,
    gapPx: Float
): Float {
    if (targetIndex > draggedIndex) {
        var offset = 0f
        for (k in (draggedIndex + 1)..targetIndex) {
            offset += getItemHeightPx(layout[k], density) + gapPx
        }
        return offset
    } else if (targetIndex < draggedIndex) {
        var offset = 0f
        for (k in targetIndex until draggedIndex) {
            offset -= (getItemHeightPx(layout[k], density) + gapPx)
        }
        return offset
    }
    return 0f
}

private fun computeDisplacementForIndex(
    i: Int,
    draggedIndex: Int?,
    targetIndex: Int,
    layout: List<DashboardWidgetItem>,
    density: Density,
    gapPx: Float
): Float {
    if (draggedIndex == null || i == draggedIndex) return 0f
    val draggedHeight = getItemHeightPx(layout[draggedIndex], density) + gapPx
    return if (targetIndex > draggedIndex) {
        if (i in (draggedIndex + 1)..targetIndex) -draggedHeight else 0f
    } else if (targetIndex < draggedIndex) {
        if (i in targetIndex until draggedIndex) draggedHeight else 0f
    } else {
        0f
    }
}

@Composable
fun RenderDashboardWidgetContent(
    item: DashboardWidgetItem,
    liveSize: WidgetSize,
    isEditMode: Boolean = false,
    tasks: List<ReminderTask>,
    onToggleTask: (ReminderTask) -> Unit,
    onClearDoneTasks: () -> Unit = {},
    nextTask: ReminderTask?,
    buddyXp: Int,
    buddyLevel: Int,
    onTaskCreated: (ReminderTask) -> Unit,
    getTouchPosition: () -> Offset? = { null },
    notes: List<NoteItem> = emptyList(),
    onNotesUpdated: (List<NoteItem>) -> Unit = {},
    onExpandNotes: () -> Unit = {},
    onQuickCreateNote: () -> Unit = {},
    passwords: List<PasswordItem> = emptyList(),
    onPasswordsUpdated: (List<PasswordItem>) -> Unit = {},
    onExpandPasswords: () -> Unit = {},
    onQuickCreatePassword: () -> Unit = {},
    groceryLists: List<GroceryList> = emptyList(),
    onGroceryListsUpdated: (List<GroceryList>) -> Unit = {},
    onExpandGrocery: () -> Unit = {},
    onQuickCreateGrocery: () -> Unit = {},
    onFinishGroceryTaskReward: () -> Unit = {}
) {
    when (item.widgetId) {
        DashboardWidgetId.CLOCK -> {
            ClockWidget(
                size = liveSize,
                onTaskCreated = onTaskCreated
            )
        }
        DashboardWidgetId.TODAY -> {
            TodayWidget(
                tasks = tasks,
                onToggleTask = onToggleTask,
                onClearDoneTasks = onClearDoneTasks,
                size = liveSize
            )
        }
        DashboardWidgetId.NEXT -> {
            NextWidget(
                nextTask = nextTask,
                size = liveSize
            )
        }
        DashboardWidgetId.BUDDY -> {
            BuddyWidget(
                xp = buddyXp,
                level = buddyLevel,
                size = liveSize,
                isEditMode = isEditMode,
                getTouchPosition = getTouchPosition
            )
        }
        DashboardWidgetId.WATER -> {
            WaterTrackerWidget(size = liveSize)
        }
        DashboardWidgetId.NOTES -> {
            NotesCollapsedWidget(
                size = liveSize,
                notes = notes,
                onExpand = onExpandNotes,
                onQuickCreate = onQuickCreateNote
            )
        }
        DashboardWidgetId.PASSWORDS -> {
            PasswordsCollapsedWidget(
                size = liveSize,
                passwords = passwords,
                onExpand = onExpandPasswords,
                onQuickCreate = onQuickCreatePassword
            )
        }
        DashboardWidgetId.GROCERY -> {
            GroceryCollapsedWidget(
                size = liveSize,
                groceryLists = groceryLists,
                onListsUpdated = onGroceryListsUpdated,
                onExpand = onExpandGrocery,
                onQuickCreate = onQuickCreateGrocery,
                onFinishTaskReward = onFinishGroceryTaskReward
            )
        }
        DashboardWidgetId.PETS -> {
            BuddyStudioWidget(
                size = liveSize,
                isEditMode = isEditMode
            )
        }
        DashboardWidgetId.ITEMS -> {
            ItemsWidget(
                size = liveSize,
                buddyLevel = buddyLevel
            )
        }
        DashboardWidgetId.STORE -> {
            StoreWidget(
                size = liveSize,
                buddyXp = buddyXp,
                buddyLevel = buddyLevel
            )
        }
        DashboardWidgetId.TEST_ALERT -> {
            TestAlertWidget(
                size = liveSize
            )
        }
    }
}

@Composable
fun PageDrumRollIndicator(
    pagerState: PagerState,
    pages: List<DashboardPageItem>,
    isMenuOpen: Boolean,
    onClick: () -> Unit
) {
    val itemHeight = 24.dp
    val itemHeightPx = with(LocalDensity.current) { itemHeight.toPx() }
    val density = LocalDensity.current

    val livePage = pagerState.currentPage + pagerState.currentPageOffsetFraction

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NothingCardSurface,
        border = BorderStroke(1.dp, if (isMenuOpen) NothingRed else NothingBorder),
        modifier = Modifier
            .width(116.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onClick()
            }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            pages.forEachIndexed { i, page ->
                val pageNumber = String.format(java.util.Locale.US, "%02d", i + 1)
                val relPos = i - livePage
                val yOffset = relPos * itemHeightPx
                val absDist = abs(relPos)
                val scale = (1f - absDist * 0.16f).coerceIn(0.72f, 1f)
                val alpha = (1f - absDist * 0.70f).coerceIn(0f, 1f)
                val rotX = (-relPos * 36f).coerceIn(-75f, 75f)

                if (absDist < 1.4f) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, yOffset.roundToInt()) }
                            .graphicsLayer {
                                rotationX = rotX
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                                cameraDistance = 16f * density.density
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = pageNumber,
                                fontFamily = Dseg7FontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = if (absDist < 0.45f) NothingRed else NothingTextSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .size(3.dp)
                                    .clip(CircleShape)
                                    .background(if (absDist < 0.45f) NothingRed else NothingTextTertiary)
                            )
                            Text(
                                text = page.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                color = if (absDist < 0.45f) NothingWhite else NothingTextSecondary
                            )
                        }
                    }
                }
            }

            // Top fade slit mask
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NothingCardSurface,
                                NothingCardSurface.copy(alpha = 0f)
                            )
                        )
                    )
            )

            // Bottom fade slit mask
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NothingCardSurface.copy(alpha = 0f),
                                NothingCardSurface
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun BlankTabPage(
    pageNumber: String,
    label: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .nothingDotGrid()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = NothingCardSurface,
            border = BorderStroke(1.dp, NothingBorder),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.72f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(NothingRed)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = pageNumber,
                    fontFamily = Dseg7FontFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = NothingWhite.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "PAGE $pageNumber // $label",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = NothingTextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "CANVAS EMPTY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.5.sp,
                    color = NothingTextTertiary
                )
            }
        }
    }
}