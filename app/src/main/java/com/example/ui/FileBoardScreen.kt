package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BoardProject
import com.example.data.FileBoardCard
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileBoardScreen(
    viewModel: FileBoardViewModel,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val selectedCardId by viewModel.selectedProjectId.collectAsStateWithLifecycle()
    val cards by viewModel.allCards.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()
    val selectedCard by viewModel.selectedCard.collectAsStateWithLifecycle()
    val isAddingCard by viewModel.isAddingCard.collectAsStateWithLifecycle()
    val isAddingProject by viewModel.isAddingProject.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()

    val activeProject = projects.find { it.id == selectedCardId }
    
    // Filter cards based on search query
    val filteredCards = remember(cards, searchQuery) {
        if (searchQuery.isBlank()) {
            cards
        } else {
            cards.filter {
                it.fileName.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.tags.contains(searchQuery, ignoreCase = true) ||
                it.aiClass.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F1116),
                        Color(0xFF141822)
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // --- HEADER TITLE & BRANDING ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF4F46E5), Color(0xFF06B6D4))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "FileBoard Logo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "FileBoard",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        TaglineBranding()
                    }
                }

                // Global system action controls
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.resetAndPreseed() },
                        modifier = Modifier
                            .testTag("reset_button")
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .size(36.dp),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF94A3B8))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset Demo Data", modifier = Modifier.size(16.dp))
                    }
                }
            }

            // --- PROJECT WORKSPACE SELECTOR BOARD ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WORKSPACES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.weight(1.0f))
                Button(
                    onClick = { viewModel.setAddingProject(true) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color(0xFFF8FAFC)
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .height(28.dp)
                        .testTag("add_project_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Board", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(projects) { proj ->
                    val isSelected = proj.id == selectedCardId
                    val bgBrush = if (isSelected) {
                        Brush.linearGradient(listOf(Color(0xFF1E1B4B), Color(0xFF111827)))
                    } else {
                        Brush.linearGradient(listOf(Color(0xFF131722), Color(0xFF131722)))
                    }
                    val border = if (isSelected) Color(0xFF4F46E5) else Color(0xFF1E293B)
                    
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgBrush)
                            .border(1.dp, border, RoundedCornerShape(10.dp))
                            .clickable { viewModel.selectProject(proj) }
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = proj.name,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = proj.vertical,
                                color = if (isSelected) Color(0xFF06B6D4) else Color(0xFF64748B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = proj.storageUsed,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF1E293B))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Active",
                                        fontSize = 8.sp,
                                        color = if (isSelected) Color(0xFF10B981) else Color(0xFF94A3B8),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- FILTER, SEARCH, & MODE CONTROLS ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Search layout row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            placeholder = { Text("Search files, tags, AI classes...", fontSize = 12.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("file_search_input"),
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(16.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4F46E5),
                                unfocusedBorderColor = Color(0xFF1E293B)
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.setAddingCard(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("upload_file_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Card")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ingest", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // View Modes Selection Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF10131B), RoundedCornerShape(8.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Kanban", "Folder Explorer", "Analytics").forEach { mode ->
                            val isSelected = viewMode == mode
                            val bg = if (isSelected) Color(0xFF1E293B) else Color.Transparent
                            val tc = if (isSelected) Color(0xFF06B6D4) else Color(0xFF64748B)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bg)
                                    .clickable { viewModel.setViewMode(mode) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val icon = when (mode) {
                                        "Kanban" -> Icons.Default.List
                                        "Folder Explorer" -> Icons.Default.Menu
                                        else -> Icons.Default.Info
                                    }
                                    Icon(icon, contentDescription = null, tint = tc, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = mode,
                                        color = if (isSelected) Color.White else tc,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- WORKFLOW SECTIONS ---
            // If active file ingestion contains a loading process, show floating overlay indicator
            AnimatedVisibility(
                visible = isAnalyzing,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0369A1))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Processing File with Gemini AI Understanding ... Assigning core tags",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (viewMode) {
                    "Kanban" -> KanbanView(
                        viewModel = viewModel,
                        cards = filteredCards,
                        onCardClicked = { viewModel.selectCard(it) }
                    )
                    "Folder Explorer" -> FolderView(
                        cards = filteredCards,
                        onCardClicked = { viewModel.selectCard(it) }
                    )
                    "Analytics" -> AnalyticsView(
                        cards = cards,
                        activeProjectName = activeProject?.name ?: "All Files"
                    )
                }
            }
        }

        // --- SHEET DRAWERS / INTERACTIVE OVERLAYS ---
        // 1. ADD NEW CARD SHEET
        if (isAddingCard) {
            AddCardSheet(
                onDismiss = { viewModel.setAddingCard(false) },
                onSubmit = { name, type, desc, folder ->
                    viewModel.createAndAnalyzeFileCard(name, type, desc, folder)
                }
            )
        }

        // 2. ADD NEW PROJECT WORKSPACE
        if (isAddingProject) {
            AddProjectDialog(
                onDismiss = { viewModel.setAddingProject(false) },
                onSubmit = { name, vertical, description ->
                    viewModel.addProject(name, vertical, description)
                }
            )
        }

        // 3. SELECTION DETAILS PANEL
        selectedCard?.let { card ->
            CardDetailsDrawer(
                card = card,
                onDismiss = { viewModel.selectCard(null) },
                onToggleFavorite = { viewModel.toggleFavorite(card) },
                onShiftColumn = { right -> viewModel.shiftCardColumn(card, right) },
                onDelete = { viewModel.deleteCard(card) }
            )
        }
    }
}

@Composable
fun TaglineBranding() {
    Text(
        text = "Deep AI understanding for multi-format B2B workflows",
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = Color(0xFF64748B)
    )
}

// ==========================================
// KANBAN BOARD SYSTEM WORKSPACE
// ==========================================
@Composable
fun KanbanView(
    viewModel: FileBoardViewModel,
    cards: List<FileBoardCard>,
    onCardClicked: (FileBoardCard) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val scrollState = rememberScrollState()
        
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(scrollState)
                .padding(vertical = 4.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            viewModel.columns.forEach { columnName ->
                val columnCards = cards.filter { it.columnName == columnName }
                
                Column(
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF10131B), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    // Column Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(getColumnAccentColor(columnName))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = columnName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF151B26))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = columnCards.size.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    // Column cards stack list
                    if (columnCards.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .border(
                                    BorderStroke(1.dp, Color(0xFF1E232F)),
                                    RoundedCornerShape(8.dp)
                                )
                                .background(Color(0xFF0C0E14)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF334155), modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Empty Column", fontSize = 11.sp, color = Color(0xFF475569))
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(columnCards) { card ->
                                FileMiniCard(
                                    card = card,
                                    onClicked = { onCardClicked(card) },
                                    onShiftLeft = { viewModel.shiftCardColumn(card, false) },
                                    onShiftRight = { viewModel.shiftCardColumn(card, true) },
                                    hasLeftLimit = viewModel.columns.first() == card.columnName,
                                    hasRightLimit = viewModel.columns.last() == card.columnName
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileMiniCard(
    card: FileBoardCard,
    onClicked: () -> Unit,
    onShiftLeft: () -> Unit,
    onShiftRight: () -> Unit,
    hasLeftLimit: Boolean,
    hasRightLimit: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClicked() }
            .testTag("file_card_${card.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
        border = BorderStroke(1.dp, if (card.duplicateWarning.isNotEmpty()) Color(0xFFF59E0B) else Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            
            // Visual File Type Indicator & Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(getFileTypeAccentColor(card.fileType).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getFileTypeIcon(card.fileType),
                        contentDescription = null,
                        tint = getFileTypeAccentColor(card.fileType),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1.0f)) {
                    Text(
                        text = card.fileName,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = card.fileSize,
                        fontSize = 10.sp,
                        color = Color(0xFF64748B)
                    )
                }
                
                if (card.isFavorite) {
                    Icon(Icons.Default.Star, contentDescription = "Pin", tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            
            // Sub-classification extracted by AI
            if (card.aiClass.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF1E2430), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "AI: ${card.aiClass}",
                        color = Color(0xFF06B6D4),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = card.description,
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Embedded Tags Chips Flow
            val tagList = card.tags.split("|").filter { it.isNotBlank() }
            if (tagList.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tagList.take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF1A1F2B))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(text = tag, color = Color(0xFF94A3B8), fontSize = 8.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Warnings row for Duplicates
            if (card.duplicateWarning.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1D1405), RoundedCornerShape(4.dp))
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Potential Duplicate Identified", color = Color(0xFFF59E0B), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // TOUCH DIRECTION CONTROLS FOR DRAGGING ALTERNATIVES
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF10131B), RoundedCornerShape(6.dp))
                    .padding(vertical = 2.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onShiftLeft,
                    enabled = !hasLeftLimit,
                    modifier = Modifier.size(28.dp).testTag("move_left_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Move Left",
                        tint = if (!hasLeftLimit) Color(0xFF64748B) else Color(0xFF334155),
                        modifier = Modifier.size(14.dp)
                    )
                }

                Text(
                    text = "Shift Status",
                    color = Color(0xFF475569),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = onShiftRight,
                    enabled = !hasRightLimit,
                    modifier = Modifier.size(28.dp).testTag("move_right_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Move Right",
                        tint = if (!hasRightLimit) Color(0xFF64748B) else Color(0xFF334155),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// DIRECTORY TREE EXPLORER VIEW (FOLDER STYLE)
// ==========================================
@Composable
fun FolderView(
    cards: List<FileBoardCard>,
    onCardClicked: (FileBoardCard) -> Unit
) {
    if (cards.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No files currently registered", color = Color(0xFF64748B))
        }
    } else {
        // Group cards by their mock ingested folder
        val groupedFolders = remember(cards) {
            cards.groupBy { it.originalFolder }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            groupedFolders.forEach { (folderPath, folderCards) ->
                item {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Menu, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = folderPath,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(${folderCards.size} files tracked)",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        
                        Divider(
                            color = Color(0xFF1E293B),
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                        )

                        // File stack under this folder
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            folderCards.forEach { card ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF161A23))
                                        .clickable { onCardClicked(card) }
                                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(getFileTypeAccentColor(card.fileType).copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            getFileTypeIcon(card.fileType),
                                            contentDescription = null,
                                            tint = getFileTypeAccentColor(card.fileType),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(card.fileName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("Stage: ${card.columnName} | Size: ${card.fileSize}", color = Color(0xFF64748B), fontSize = 10.sp)
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(getColumnAccentColor(card.columnName).copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            card.columnName,
                                            color = getColumnAccentColor(card.columnName),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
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

// ==========================================
// KNOWLEDGE GRAPH & AI STATS OVERVIEW
// ==========================================
@Composable
fun AnalyticsView(
    cards: List<FileBoardCard>,
    activeProjectName: String
) {
    val totalProcessed = cards.size
    val totalApproved = cards.count { it.columnName == "Approved" }
    val duplicateWarnings = cards.count { it.duplicateWarning.isNotEmpty() }
    val typeBreakdown = remember(cards) {
        cards.groupBy { it.fileType }.mapValues { it.value.size }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Document Intel Dashboard — $activeProjectName",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Metrics Grid Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricItem(
                    title = "Total Files",
                    value = totalProcessed.toString(),
                    color = Color(0xFF4F46E5),
                    subtitle = "Ingested & Indexed",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    title = "Verified Clean",
                    value = totalApproved.toString(),
                    color = Color(0xFF10B981),
                    subtitle = "Stage: Approved",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    title = "Duplicate Alerts",
                    value = duplicateWarnings.toString(),
                    color = Color(0xFFF59E0B),
                    subtitle = "Audit Warning",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Warning panel if duplicates exist
        if (duplicateWarnings > 0) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                        .background(Color(0xFF1F1607), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("B2B Compliance Warning", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("We flagged $duplicateWarnings files sharing strong overlap references. Move to 'Reviewing' or delete to maintain clean governance.", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    }
                }
            }
        }

        // Document Class Breakdown
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Auto-Classification Mix", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (typeBreakdown.isEmpty()) {
                        Text("No file data found.", color = Color(0xFF64748B), fontSize = 11.sp)
                    } else {
                        typeBreakdown.forEach { (type, count) ->
                            val pct = if (totalProcessed > 0) count.toFloat() / totalProcessed else 0.0f
                            
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(8.dp).background(getFileTypeAccentColor(type), RoundedCornerShape(4.dp)))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(type, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text("$count file(s) (${(pct * 100).toInt()}%)", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                LinearProgressIndicator(
                                    progress = pct,
                                    color = getFileTypeAccentColor(type),
                                    trackColor = Color(0xFF10131B),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Key-Value entities list compiled from files
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Audited Corporate Entities", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Auto-extracted by LLM metadata analysis", color = Color(0xFF64748B), fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    val allEntities = cards.filter { it.aiEntities.isNotEmpty() }.flatMap { card ->
                        card.aiEntities.split(",").map { it.trim() }
                    }

                    if (allEntities.isEmpty()) {
                        Text("No entities gathered yet. Direct ingest visual files to extract keys.", color = Color(0xFF64748B), fontSize = 11.sp)
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allEntities.distinct().take(12).forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF1E2430), RoundedCornerShape(6.dp))
                                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(item, color = Color(0xFF38BDF8), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricItem(
    title: String,
    value: String,
    color: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
        border = BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = Color(0xFF475569), fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ==========================================
// VIRTUAL FILE INGESTION SHEET DESIGN
// ==========================================
@Composable
fun AddCardSheet(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("PDF") }
    var desc by remember { mutableStateOf("") }
    var folder by remember { mutableStateOf("SharedDrive/Uploads") }

    val fileTypes = listOf("PDF", "CONTRACT", "CAD", "VIDEO", "CODE", "RESEARCH", "IMAGE")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ingest Corporate Resource", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                
                Divider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 10.dp))

                // File Name Input
                Text("File Name (with extension)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("e.g. lease_agreement_signed.pdf", fontSize = 12.sp, color = Color(0xFF64748B)) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ingest_name_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4F46E5),
                        unfocusedBorderColor = Color(0xFF1E293B)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Ingest Folder Origin
                Text("Directory Folder Route", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = folder,
                    onValueChange = { folder = it },
                    placeholder = { Text("e.g. Finance/Audits", fontSize = 12.sp, color = Color(0xFF64748B)) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ingest_folder_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4F46E5),
                        unfocusedBorderColor = Color(0xFF1E293B)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Classification Picker
                Text("Ingestion Classification Category", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    fileTypes.forEach { item ->
                        val isSelected = type == item
                        val bg = if (isSelected) Color(0xFF4F46E5) else Color(0xFF1C2230)
                        val tc = if (isSelected) Color.White else Color(0xFF94A3B8)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(bg)
                                .clickable { type = item }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(text = item, color = tc, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Document Description
                Text("Context / Purpose Description", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = { Text("Describe the purpose to aid AI analysis context understanding...", fontSize = 12.sp, color = Color(0xFF64748B)) },
                    modifier = Modifier.fillMaxWidth().height(80.dp).testTag("ingest_desc_field"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4F46E5),
                        unfocusedBorderColor = Color(0xFF1E293B)
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSubmit(name, type, desc, folder)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("ingest_submit"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Initiate Core AI Audit Ingest", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// WORKSPACE CREATION COMPOSABLE
// ==========================================
@Composable
fun AddProjectDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var vertical by remember { mutableStateOf("Architecture & CAD") }
    var desc by remember { mutableStateOf("") }

    val verticals = listOf("Architecture & CAD", "Legal Case Workflows", "Video Production Studio", "Creative Ad Design")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Provision FileBoard Workspace", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                
                Divider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 10.dp))

                Text("Board Name", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("e.g. Q4 Real Estate Mergers", fontSize = 12.sp, color = Color(0xFF64748B)) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("board_name_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4F46E5),
                        unfocusedBorderColor = Color(0xFF1E293B)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Industry Vertical Profile", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                verticals.forEach { item ->
                    val isSelected = vertical == item
                    val icon = if (isSelected) Icons.Default.Check else null
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) Color(0xFF1E293B) else Color.Transparent)
                            .clickable { vertical = item }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = isSelected, onClick = { vertical = item })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(item, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Strategic Description", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = { Text("Describe the purpose of this file-native board workflow...", fontSize = 12.sp, color = Color(0xFF64748B)) },
                    modifier = Modifier.fillMaxWidth().height(60.dp).testTag("board_desc_field"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4F46E5),
                        unfocusedBorderColor = Color(0xFF1E293B)
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSubmit(name, vertical, desc)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("board_submit"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Provision Workspace Pipeline", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// CARD AI SUMMARY + METADATA SIDE-SHEET
// ==========================================
@Composable
fun CardDetailsDrawer(
    card: FileBoardCard,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShiftColumn: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161A23)),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header with custom title & close actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(getFileTypeAccentColor(card.fileType).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = getFileTypeIcon(card.fileType),
                                contentDescription = null,
                                tint = getFileTypeAccentColor(card.fileType),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = card.fileName,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("System Path: ${card.originalFolder}", color = Color(0xFF64748B), fontSize = 10.sp)
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Divider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 10.dp))

                // Duplicate Alerts Visual Panel
                if (card.duplicateWarning.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1F1607))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = "Warning", tint = Color(0xFFF59E0B))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Automated Version Inconsistency Detached", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(card.duplicateWarning, color = Color(0xFFF59E0B), fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Stage & Favorite indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Active Board Status", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(getColumnAccentColor(card.columnName).copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(card.columnName, color = getColumnAccentColor(card.columnName), fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    Row {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Favorite",
                                tint = if (card.isFavorite) Color(0xFFF59E0B) else Color(0xFF475569)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .border(1.dp, Color(0xFFE11D48), RoundedCornerShape(8.dp))
                                .size(36.dp)
                                .testTag("delete_card_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete File", tint = Color(0xFFE11D48))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Basic details
                Text("Ingested Dimensions", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Size: ${card.fileSize} | Created: ${formatDate(card.addedDate)}", color = Color.White, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(14.dp))

                Text("Original Context Notes", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (card.description.isBlank()) "No strategic notes provided." else card.description,
                    color = Color.White,
                    fontSize = 12.sp
                )

                // --- AI CORE INTELLIGENCE BLOCK ---
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1E2430), Color(0xFF10131B))
                            )
                        )
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gemini AI Deep File Insights", color = Color(0xFF06B6D4), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        
                        Divider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 8.dp))

                        // AI Classification
                        Text("Auto-Assigned Class Profile", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (card.aiClass.isNotEmpty()) card.aiClass else "Unassigned",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // AI OCR and content outline summary
                        Text("LLM Summary & Compliance Audit Flow", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (card.aiSummary.isNotEmpty()) card.aiSummary else "Processing completed but returned no text elements.",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Extracted Entities
                        Text("Extracted Legal / Technical Keys", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        val entities = card.aiEntities.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        if (entities.isEmpty()) {
                            Text("No tags parsed.", color = Color(0xFF475569), fontSize = 11.sp)
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                entities.forEach { item ->
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF1A1F2B), RoundedCornerShape(4.dp))
                                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(item, color = Color(0xFF22D3EE), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // MANUAL COLUMN OVERRIDES FOR FAST MOBILE ACCESS
                Text("Transition Lifecycle Status", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val columns = listOf("Incoming", "Reviewing", "Approved", "Published", "Archived")
                    val currentIndex = columns.indexOf(card.columnName)
                    
                    Button(
                        onClick = { onShiftColumn(false) },
                        enabled = currentIndex > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("← Prev", fontSize = 11.sp)
                    }

                    Text("Lifecycle", fontSize = 11.sp, color = Color(0xFF475569), fontWeight = FontWeight.Bold)

                    Button(
                        onClick = { onShiftColumn(true) },
                        enabled = currentIndex < columns.lastIndex,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Next →", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// STATIC/DETERMINISTIC STYLING HELPERS
// ==========================================
private fun getColumnAccentColor(columnName: String): Color {
    return when (columnName) {
        "Incoming" -> Color(0xFF38BDF8)   // Sky Blue
        "Reviewing" -> Color(0xFFF59E0B)  // Amber
        "Approved" -> Color(0xFF10B981)   // Green
        "Published" -> Color(0xFF8B5CF6)  // Purple
        "Archived" -> Color(0xFF64748B)   // Muted Slate
        else -> Color.White
    }
}

private fun getFileTypeAccentColor(fileType: String): Color {
    return when (fileType.uppercase()) {
        "PDF" -> Color(0xFFEF4444)       // Red
        "CONTRACT" -> Color(0xFF10B981)  // Emerald Green
        "CAD" -> Color(0xFF06B6D4)       // Cyan
        "VIDEO" -> Color(0xFF8B5CF6)     // Purple
        "CODE" -> Color(0xFFF59E0B)      // Orange Amber
        "RESEARCH" -> Color(0xFFF43F5E)  // Rose
        "IMAGE" -> Color(0xFFEC4899)     // Pink
        "ZIP" -> Color(0xFFD946EF)       // Fuchsia
        else -> Color(0xFF3B82F6)        // Blue
    }
}

private fun getFileTypeIcon(fileType: String): ImageVector {
    return when (fileType.uppercase()) {
        "PDF" -> Icons.Default.Info
        "CONTRACT" -> Icons.Default.Share
        "CAD" -> Icons.Default.Add
        "VIDEO" -> Icons.Default.Search
        "CODE" -> Icons.Default.List
        "RESEARCH" -> Icons.Default.Info
        "IMAGE" -> Icons.Default.Check
        "ZIP" -> Icons.Default.List
        else -> Icons.Default.List
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}
