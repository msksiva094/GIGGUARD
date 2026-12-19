package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.WelfareCatalog
import com.example.data.model.WelfareCategory
import com.example.data.model.WelfareScheme
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassPanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardUiState

@Composable
fun WelfareScreen(
    state: GigGuardUiState,
    initialCategory: WelfareCategory? = null,
    onToggleBookmark: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) { mutableStateOf<WelfareCategory?>(initialCategory) }
    var savedOnly by remember { mutableStateOf(false) }
    var expandedSchemeId by remember { mutableStateOf<String?>(null) }

    val filteredSchemes = remember(searchQuery, selectedCategory, savedOnly, state.bookmarkedSchemeIds) {
        WelfareCatalog.schemes.filter { scheme ->
            val matchesCat = selectedCategory == null || scheme.category == selectedCategory
            val matchesSaved = !savedOnly || state.bookmarkedSchemeIds.contains(scheme.id)
            val matchesQuery = searchQuery.isBlank() ||
                scheme.name.contains(searchQuery, ignoreCase = true) ||
                scheme.description.contains(searchQuery, ignoreCase = true) ||
                scheme.officialSource.contains(searchQuery, ignoreCase = true) ||
                scheme.category.label.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesSaved && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("welfare_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = state.copy.welfare,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Verified official portals & social security resources for gig workers",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Verification transparency notice
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SkyInfo.copy(alpha = 0.09f),
                border = BorderStroke(1.dp, SkyInfo.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = SkyInfo, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Only official government sources are listed. Schemes whose benefit amounts or eligibility depend on state rules are marked 'Verification Required'. Always confirm terms on the official portal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Search + Saved Toggle + Categories
        item {
            GlassPanel(accentColor = EmeraldIncome) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search e-Shram, health, accident, pension...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search welfare resources") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welfare_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = savedOnly,
                        onClick = { savedOnly = !savedOnly },
                        label = { Text("Saved (${state.bookmarkedSchemeIds.size})") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (savedOnly) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.22f),
                            selectedLabelColor = ElectricCyan
                        ),
                        modifier = Modifier.testTag("welfare_saved_filter")
                    )
                    FilterChip(
                        selected = selectedCategory == null && !savedOnly,
                        onClick = {
                            selectedCategory = null
                            savedOnly = false
                        },
                        label = { Text("All (${WelfareCatalog.schemes.size})") }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WelfareCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldIncome.copy(alpha = 0.2f),
                                selectedLabelColor = EmeraldIncome
                            )
                        )
                    }
                }
            }
        }

        if (filteredSchemes.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Verified,
                    title = "No welfare resources match",
                    description = "Try clearing your search or category filters to view all verified official resources.",
                    actionLabel = "Show All Resources",
                    onAction = {
                        searchQuery = ""
                        selectedCategory = null
                        savedOnly = false
                    }
                )
            }
        } else {
            items(filteredSchemes, key = { it.id }) { scheme ->
                val isBookmarked = state.bookmarkedSchemeIds.contains(scheme.id)
                val isExpanded = expandedSchemeId == scheme.id
                WelfareSchemeCard(
                    scheme = scheme,
                    isBookmarked = isBookmarked,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        expandedSchemeId = if (isExpanded) null else scheme.id
                    },
                    onToggleBookmark = { onToggleBookmark(scheme.id) },
                    onOpenOfficialLink = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(scheme.officialUrl))
                            context.startActivity(intent)
                        }
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun WelfareSchemeCard(
    scheme: WelfareScheme,
    isBookmarked: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenOfficialLink: () -> Unit
) {
    GlassPanel(
        accentColor = if (scheme.verificationRequired) AmberWarning else EmeraldIncome,
        secondaryAccent = NeonViolet,
        onClick = onToggleExpand
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = scheme.category.label, color = ElectricCyan)
                    if (scheme.verificationRequired) {
                        StatusPill(text = "Verification Required", color = AmberWarning)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = scheme.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = scheme.officialSource,
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldIncome
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_scheme_${scheme.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark scheme",
                        tint = if (isBookmarked) ElectricCyan else TextSecondary
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse details" else "Expand details",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = scheme.description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
                DetailBlock("Who May Be Eligible", scheme.eligibility)
                DetailBlock("Key Benefits & Scope", scheme.benefits)
                Column {
                    Text("Required Documents", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                    Spacer(modifier = Modifier.height(4.dp))
                    scheme.requiredDocuments.forEach { doc ->
                        Text("• $doc", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
                DetailBlock("Application Process", scheme.applicationProcess)

                if (!scheme.verificationNote.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AmberWarning.copy(alpha = 0.12f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = scheme.verificationNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarning
                        )
                    }
                }

                Button(
                    onClick = onOpenOfficialLink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_official_${scheme.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = OnAccentDark
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Official Portal (${scheme.officialUrl.removePrefix("https://")})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DetailBlock(title: String, body: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}
