package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.FeedbackEntry
import com.example.ui.components.GlassBentoCard
import com.example.ui.components.StatusPill
import com.example.ui.components.glassDropShadow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedbackScreen(
    studentName: String,
    myFeedbacks: List<FeedbackEntry>,
    onSubmitFeedback: (rating: Int, category: String, message: String) -> Unit
) {
    val categories = remember {
        listOf(
            "Teacher & Classes",
            "Holy Qur'an",
            "App Experience",
            "Courses & Fees"
        )
    }

    var selectedRating by remember { mutableIntStateOf(5) }
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var commentText by remember { mutableStateOf("") }
    var showSubmittedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(showSubmittedBanner) {
        if (showSubmittedBanner) {
            delay(3500L)
            showSubmittedBanner = false
        }
    }

    val ratingLabel = when (selectedRating) {
        5 -> "Excellent"
        4 -> "Very Good"
        3 -> "Good"
        2 -> "Needs Improvement"
        else -> "Poor"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("feedback_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "feedback_form_card") {
            GlassBentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                contentPadding = 20.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(SmokedGlassPillFill)
                            .border(1.dp, SmokedGlassBorderTop, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RateReview,
                            contentDescription = "Feedback",
                            tint = CreamBeige,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "We Value Your Feedback",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnGlassInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Assalamu Alaikum, $studentName. Share your experience with AL MAQRA.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGlassInkMuted
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Star Rating Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Rating",
                        style = MaterialTheme.typography.labelLarge,
                        color = CreamBeige,
                        fontWeight = FontWeight.SemiBold
                    )
                    StatusPill(
                        text = "$selectedRating / 5 • $ratingLabel",
                        containerColor = SmokedGlassPillFill,
                        contentColor = ChampagneGold
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CreamSandFill)
                        .border(1.dp, GlassBorderCream.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val isSelected = star <= selectedRating
                        val scale by animateFloatAsState(
                            targetValue = if (star == selectedRating) 1.16f else 1f,
                            animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                            label = "feedback_star_scale_$star"
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedRating = star }
                                .testTag("feedback_star_$star"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star star rating",
                                tint = if (isSelected) ChampagneGold else OnGlassInkMuted.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .size(30.dp)
                                    .scale(scale)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Category Selector
                Text(
                    text = "Topic",
                    style = MaterialTheme.typography.labelLarge,
                    color = CreamBeige,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.forEach { category ->
                        val active = selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) CreamBeige else SmokedGlassPillFill,
                            border = BorderStroke(
                                1.dp,
                                if (active) CreamBeige else GlassBorderCream.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedCategory = category }
                                .testTag("feedback_cat_${category.lowercase().replace(" ", "_")}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) DarkEmerald else CreamBeige,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Feedback Message Input
                Text(
                    text = "Your Message",
                    style = MaterialTheme.typography.labelLarge,
                    color = CreamBeige,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feedback_comment_input"),
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(20.dp),
                    placeholder = {
                        Text(
                            text = "Share suggestions, teacher appreciation, or improvements...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnGlassInkMuted.copy(alpha = 0.72f)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CreamSandFill,
                        unfocusedContainerColor = CreamSandFill,
                        focusedBorderColor = CreamBeige,
                        unfocusedBorderColor = GlassBorderCream.copy(alpha = 0.65f),
                        focusedTextColor = OnGlassInk,
                        unfocusedTextColor = OnGlassInk,
                        cursorColor = CreamBeige
                    )
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        val trimmed = commentText.trim()
                        if (trimmed.isNotBlank()) {
                            onSubmitFeedback(selectedRating, selectedCategory, trimmed)
                            commentText = ""
                            showSubmittedBanner = true
                        }
                    },
                    enabled = commentText.trim().isNotBlank(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CreamBeige,
                        contentColor = DarkEmerald,
                        disabledContainerColor = CreamBeige.copy(alpha = 0.34f),
                        disabledContentColor = DarkEmerald.copy(alpha = 0.60f)
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .glassDropShadow(cornerRadius = 50.dp, blurRadius = 14.dp, offsetY = 5.dp)
                        .testTag("submit_feedback_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Submit Feedback",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedVisibility(
                    visible = showSubmittedBanner,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = OliveGreen.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldLive,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "JazakAllahu Khayran! Your feedback was sent to AL MAQRA Admin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnGlassInk,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Section Header for Past Feedbacks & Replies
        item(key = "feedback_history_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Feedback & Replies",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnGlassInk,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(
                    text = "${myFeedbacks.size} Sent",
                    containerColor = SmokedGlassPillFill,
                    contentColor = CreamBeige
                )
            }
        }

        if (myFeedbacks.isEmpty()) {
            item(key = "feedback_empty_state") {
                GlassBentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = 22.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SmokedGlassPillFill)
                                .border(1.dp, GlassBorderCream, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "No Feedback Yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = OnGlassInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Send your first rating or suggestion above. Replies from the AL MAQRA administration team will appear right here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGlassInkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(myFeedbacks, key = { it.id.ifBlank { "${it.category}_${it.message.hashCode()}" } }) { entry ->
                FeedbackHistoryCard(entry = entry)
            }
        }
    }
}

@Composable
private fun FeedbackHistoryCard(entry: FeedbackEntry) {
    val hasReply = entry.adminNote.isNotBlank()
    val isReviewed = entry.status.equals("reviewed", ignoreCase = true) || hasReply

    GlassBentoCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feedback_history_item_${entry.id}"),
        cornerRadius = 24.dp,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = entry.category.ifBlank { "General" },
                containerColor = SmokedGlassPillFill,
                contentColor = CreamBeige
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    text = "${entry.rating}/5 ★",
                    containerColor = CreamBeige,
                    contentColor = DarkEmerald
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = entry.message,
            style = MaterialTheme.typography.bodyMedium,
            color = OnGlassInk
        )

        Spacer(Modifier.height(12.dp))

        if (hasReply) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = OliveGreen.copy(alpha = 0.52f),
                border = BorderStroke(1.dp, GlassBorderCream.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "AL MAQRA Admin Reply",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = entry.adminNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGlassInk
                    )
                }
            }
        } else {
            Text(
                text = if (isReviewed) {
                    "Reviewed by AL MAQRA Admin"
                } else {
                    "Sent to AL MAQRA Admin • Awaiting reply"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isReviewed) EmeraldLive else OnGlassInkMuted,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
