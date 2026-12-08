package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.core.ExternalIntents
import com.example.core.RazorpayCheckoutBridge
import com.example.data.model.AcademyConfig
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassTooltipAlign
import com.example.ui.components.GlassTooltipHintTrigger
import com.example.ui.components.GlassTooltipPlacement
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.CreamBeige
import com.example.ui.theme.CreamGlowSoft
import com.example.ui.theme.CreamSandFill
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.GlassBorderCream
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.OliveGreen
import com.example.ui.theme.OnDarkCream
import com.example.ui.theme.OnDarkCreamMuted
import com.example.ui.theme.OnGlassInk
import com.example.ui.theme.OnGlassInkMuted
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SmokedGlassBorderBottom
import com.example.ui.theme.SmokedGlassBorderTop
import com.example.ui.theme.SmokedGlassPillFill
import com.example.ui.theme.SmokedSheetSurface
import com.example.ui.theme.SoftEmerald
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningText
import com.example.ui.theme.TextForestMuted

@Composable
fun CoursesScreen(
    profile: UserProfile,
    courses: List<Course>,
    enrollments: List<Enrollment>,
    academyConfig: AcademyConfig,
    onSubmitEnrollment: (
        course: Course,
        studentName: String,
        studentPhone: String,
        feePlan: String,
        preferredTiming: String,
        currentLevel: String,
        upiReference: String,
        notes: String,
        onSubmitted: (String, String) -> Unit
    ) -> Unit,
    onRecordReferralShare: () -> Unit,
    onUpdateEnrollment: (
        enrollmentId: String,
        studentName: String,
        studentPhone: String,
        feePlan: String,
        amountInr: Long,
        preferredTiming: String,
        currentLevel: String,
        notes: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteEnrollment: (enrollmentId: String) -> Unit = {},
    canManageCourses: Boolean = false,
    onSaveCourse: (
        existingDocId: String?,
        courseCode: String,
        title: String,
        arabicTitle: String,
        category: String,
        level: String,
        teacherName: String,
        teacherEmail: String,
        schedule: String,
        groupFee: Long,
        individualFee: Long,
        showGroupFee: Boolean,
        showIndividualFee: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onDeleteCourse: (courseId: String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(if (enrollments.isEmpty()) 1 else 0) }
    var modeFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var enrollingCourse by remember { mutableStateOf<Course?>(null) }
    var editingEnrollment by remember { mutableStateOf<Enrollment?>(null) }
    var pendingDeleteEnrollment by remember { mutableStateOf<Enrollment?>(null) }
    var editingBrowseCourse by remember { mutableStateOf<Course?>(null) }
    var showCreateCourseDialog by remember { mutableStateOf(false) }
    var pendingDeleteBrowseCourse by remember { mutableStateOf<Course?>(null) }

    if (editingEnrollment != null) {
        val target = editingEnrollment!!
        val linkedCourse = courses.firstOrNull { it.id == target.courseId }
        EditEnrollmentDialog(
            enrollment = target,
            groupFeeInr = linkedCourse?.groupFeeInr ?: 1000L,
            individualFeeInr = linkedCourse?.individualFeeInr ?: 1500L,
            showGroupFee = linkedCourse?.showGroupFee ?: true,
            showIndividualFee = linkedCourse?.showIndividualFee ?: true,
            onDismiss = { editingEnrollment = null },
            onSave = { name, phone, plan, amount, timing, level, notes ->
                onUpdateEnrollment(target.id, name, phone, plan, amount, timing, level, notes)
                editingEnrollment = null
            }
        )
    }

    if (pendingDeleteEnrollment != null) {
        val target = pendingDeleteEnrollment!!
        AlertDialog(
            onDismissRequest = { pendingDeleteEnrollment = null },
            containerColor = SmokedSheetSurface,
            title = { Text("Delete Course Registration?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = { Text("Remove your registration for \"${target.courseTitle}\"? You can re-enroll anytime from Browse Courses.", color = OnGlassInkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEnrollment(target.id)
                        pendingDeleteEnrollment = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = PureWhite),
                    modifier = Modifier.testTag("confirm_delete_enrollment_btn")
                ) { Text("Delete", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEnrollment = null }) {
                    Text(strings.cancel, color = CreamBeige)
                }
            }
        )
    }

    if (canManageCourses && (showCreateCourseDialog || editingBrowseCourse != null)) {
        BrowseCourseEditorDialog(
            initial = editingBrowseCourse,
            onDismiss = {
                showCreateCourseDialog = false
                editingBrowseCourse = null
            },
            onSave = { existingId, code, title, arabic, level, teacher, teacherEmail, schedule, groupFee, indFee, showGroup, showInd ->
                onSaveCourse(existingId, code, title, arabic, "Qur'an Program", level, teacher, teacherEmail, schedule, groupFee, indFee, showGroup, showInd)
                showCreateCourseDialog = false
                editingBrowseCourse = null
            }
        )
    }

    if (canManageCourses && pendingDeleteBrowseCourse != null) {
        val target = pendingDeleteBrowseCourse!!
        AlertDialog(
            onDismissRequest = { pendingDeleteBrowseCourse = null },
            containerColor = SmokedSheetSurface,
            title = { Text("Delete Course?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = { Text("Immediately delete \"${target.title}\" from the AL MAQRA course catalog?", color = OnGlassInkMuted) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCourse(target.id)
                        pendingDeleteBrowseCourse = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText, contentColor = PureWhite),
                    modifier = Modifier.testTag("confirm_delete_browse_course_btn")
                ) { Text("Delete Now", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteBrowseCourse = null }) {
                    Text(strings.cancel, color = CreamBeige)
                }
            }
        )
    }

    if (enrollingCourse != null) {
        val activeCourse = enrollingCourse!!
        BackHandler { enrollingCourse = null }
        EnrollmentFlowScreen(
            course = activeCourse,
            profile = profile,
            academyConfig = academyConfig,
            onBack = { enrollingCourse = null },
            onSubmit = { name, phone, plan, timing, level, upiRef, notes, onDone ->
                onSubmitEnrollment(activeCourse, name, phone, plan, timing, level, upiRef, notes, onDone)
            }
        )
        return
    }

    if (selectedCourse != null) {
        val course = selectedCourse!!
        val existingEnrollment = enrollments.firstOrNull { it.courseId == course.id }
        BackHandler { selectedCourse = null }
        CourseDetailScreen(
            course = course,
            existingEnrollment = existingEnrollment,
            academyConfig = academyConfig,
            onBack = { selectedCourse = null },
            onStartEnroll = { enrollingCourse = course }
        )
        return
    }

    val filteredCourses = remember(courses, modeFilter, searchQuery) {
        courses.filter { c ->
            val modeOk = when (modeFilter) {
                "online" -> c.mode.equals("online", true) || c.mode.equals("both", true)
                "offline" -> c.mode.equals("offline", true) || c.mode.equals("both", true)
                else -> true
            }
            val queryOk = searchQuery.isBlank() ||
                c.title.contains(searchQuery, true) ||
                c.category.contains(searchQuery, true) ||
                c.teacherName.contains(searchQuery, true) ||
                c.level.contains(searchQuery, true)
            modeOk && queryOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Frosted Glass Segmented Pill Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                Triple(0, "${strings.tabRegisteredCourses} (${enrollments.size})", "tab_registered_courses"),
                Triple(1, "${strings.tabBrowseCourses} (${courses.size})", "tab_browse_courses")
            ).forEach { (idx, label, tag) ->
                val isSelected = selectedTab == idx
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedTab = idx }
                        .testTag(tag),
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) CreamBeige else CreamBeige.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, if (isSelected) CreamBeige else GlassBorderCream)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) DarkEmerald else OnDarkCream,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTab == 0) {
                if (enrollments.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.School,
                            title = strings.tabRegisteredCourses,
                            subtitle = "You haven't enrolled in any AL MAQRA course yet. Explore our 5 structured Qur'an programs and book your Free Trial Class.",
                            actionLabel = strings.tabBrowseCourses,
                            onAction = { selectedTab = 1 }
                        )
                    }
                } else {
                    items(enrollments, key = { it.id }) { enrollment ->
                        EnrollmentStatusCard(
                            enrollment = enrollment,
                            whatsappNumber = academyConfig.whatsappNumber,
                            onEdit = { editingEnrollment = enrollment },
                            onDelete = { pendingDeleteEnrollment = enrollment },
                            onConfirmWhatsApp = {
                                ExternalIntents.openWhatsApp(
                                    context = context,
                                    message = buildEnrollmentWhatsAppMessage(
                                        studentName = enrollment.studentName,
                                        courseTitle = enrollment.courseTitle,
                                        plan = enrollment.feePlan,
                                        amount = enrollment.amountInr,
                                        timing = enrollment.preferredTiming,
                                        razorpayId = ""
                                    ),
                                    phoneNumber = academyConfig.whatsappNumber
                                )
                            }
                        )
                    }
                }
            } else {
                item {
                    InstantSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = strings.searchPlaceholder,
                        testTag = "courses_search_bar"
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "all" to strings.filterAll,
                            "online" to strings.filterOnline,
                            "offline" to strings.filterOffline
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = modeFilter == key,
                                onClick = { modeFilter = key },
                                shape = RoundedCornerShape(50),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = modeFilter == key,
                                    borderColor = GlassBorderCream,
                                    selectedBorderColor = CreamBeige
                                ),
                                label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CreamBeige,
                                    selectedLabelColor = DarkEmerald,
                                    containerColor = SmokedGlassPillFill,
                                    labelColor = CreamBeige
                                )
                            )
                        }
                    }
                }

                // Teacher Assessment Banner
                item {
                    ParchmentCard(borderColor = HeritageGold.copy(alpha = 0.45f)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = CircleShape,
                                color = CreamBeige.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GlassBorderCream),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = CreamBeige,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.assessmentNoticeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = academyConfig.assessmentNotice.ifBlank { strings.assessmentNoticeBody },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGlassInkMuted
                                )
                            }
                        }
                    }
                }

                // Attractive Pricing Cards Section
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.feeStructureTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        // Featured Free Trial Pricing Card
                        ParchmentCard(
                            borderColor = HeritageGold.copy(alpha = 0.55f),
                            modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessLow))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = HeritageGoldSoft,
                                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.35f)),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Free Trial Class",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Includes teacher level assessment & course guidance",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnGlassInkMuted
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                StatusPill(text = "FREE", containerColor = CreamBeige, contentColor = DarkEmerald)
                            }
                        }
                        // Group & Individual Side-by-Side Pricing Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PricingPlanCard(
                                icon = Icons.Rounded.Groups,
                                title = "Group Classes",
                                price = "₹1,000",
                                period = "/month",
                                subtitle = "Small interactive Halaqah batch",
                                badgeBg = CreamBeige.copy(alpha = 0.14f),
                                badgeFg = CreamBeige,
                                modifier = Modifier.weight(1f)
                            )
                            PricingPlanCard(
                                icon = Icons.Rounded.Person,
                                title = "Individual Classes",
                                price = "₹1,500",
                                period = "/month",
                                subtitle = "Dedicated 1-on-1 personal teacher",
                                badgeBg = HeritageGoldSoft,
                                badgeFg = HeritageGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Available Courses (${filteredCourses.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            GlassTooltipHintTrigger(
                                tooltipId = "tooltip_courses_enroll",
                                title = "Enroll & Free Trial",
                                description = "Tap any course card to view syllabus details, fee plans, and book your live trial class.",
                                icon = Icons.Rounded.School,
                                placement = GlassTooltipPlacement.BELOW,
                                alignment = GlassTooltipAlign.START
                            )
                        }
                        if (canManageCourses) {
                            OutlinedButton(
                                onClick = { showCreateCourseDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GlassBorderCream),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("browse_add_course_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Course", color = CreamBeige, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Course Catalog Cards
                items(filteredCourses, key = { it.id }) { course ->
                    val existing = enrollments.firstOrNull { it.courseId == course.id }
                    CourseCatalogCard(
                        course = course,
                        enrollmentStatus = existing?.status,
                        canManage = canManageCourses,
                        onOpenDetail = { selectedCourse = course },
                        onEnroll = { enrollingCourse = course },
                        onEditCourse = { editingBrowseCourse = course },
                        onDeleteCourse = { pendingDeleteBrowseCourse = course }
                    )
                }

                // Share & Earn ₹250 Discount Referral Card
                item {
                    val code = profile.referralCode.ifBlank { "MAQRA-FRIEND" }
                    val singleReferralLink = "https://almaqra.academy/invite?ref=$code"
                    ParchmentCard(borderColor = HeritageGold.copy(alpha = 0.55f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = HeritageGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.referralTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusPill(
                                text = "1 Link / Email",
                                containerColor = EmeraldSoftTint,
                                contentColor = SoftEmerald
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "One permanent referral link is assigned to your email account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGlassInkMuted
                        )
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SmokedGlassPillFill,
                            border = BorderStroke(1.dp, GlassBorderCream),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = singleReferralLink,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CreamBeige,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { ExternalIntents.copyToClipboard(context, "Referral Link", singleReferralLink) },
                                    modifier = Modifier.testTag("courses_copy_referral_link_btn")
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy referral link", tint = CreamBeige, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onRecordReferralShare()
                                ExternalIntents.shareText(
                                    context = context,
                                    title = "Join AL MAQRA Qur'an Academy",
                                    content = "Assalamu Alaikum! Learn Holy Qur'an & Tajweed with dedicated teachers at AL MAQRA. Use my permanent referral link $singleReferralLink (Code: $code) to book a Free Trial & earn ₹250 discount! WhatsApp: ${academyConfig.whatsappNumber}"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("share_referral_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.shareReferralCta, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeTierRow(
    title: String,
    subtitle: String,
    price: String,
    pillBg: androidx.compose.ui.graphics.Color,
    pillFg: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SmokedGlassPillFill,
        border = BorderStroke(1.dp, GlassBorderCream),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(text = price, containerColor = pillBg, contentColor = pillFg)
        }
    }
}

@Composable
private fun PricingPlanCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    price: String,
    period: String,
    subtitle: String,
    badgeBg: androidx.compose.ui.graphics.Color,
    badgeFg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    ParchmentCard(
        modifier = modifier.animateContentSize(spring(stiffness = Spring.StiffnessLow))
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = badgeBg,
            border = BorderStroke(1.dp, GlassBorderCream),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = badgeFg, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(price, style = MaterialTheme.typography.titleLarge, color = CreamBeige, fontWeight = FontWeight.Bold)
            Text(period, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted, modifier = Modifier.padding(bottom = 2.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted, maxLines = 2)
    }
}

@Composable
private fun CourseCatalogCard(
    course: Course,
    enrollmentStatus: String?,
    canManage: Boolean = false,
    onOpenDetail: () -> Unit,
    onEnroll: () -> Unit,
    onEditCourse: () -> Unit = {},
    onDeleteCourse: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var expanded by remember(course.id) { mutableStateOf(false) }
    ParchmentCard(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .testTag("course_card_${course.id}")
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (course.arabicTitle.isNotBlank()) {
                    Text(course.arabicTitle, fontFamily = AmiriArabic, fontSize = 18.sp, color = CreamBeige)
                }
                Text(course.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = enrollmentStatus?.replace('_', ' ') ?: course.level,
                    containerColor = if (enrollmentStatus != null) HeritageGoldSoft else EmeraldSoftTint,
                    contentColor = if (enrollmentStatus != null) HeritageGold else SoftEmerald
                )
                if (canManage) {
                    IconButton(
                        onClick = onEditCourse,
                        modifier = Modifier.size(34.dp).testTag("browse_edit_course_${course.id}")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit course", tint = CreamBeige, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onDeleteCourse,
                        modifier = Modifier.size(34.dp).testTag("browse_delete_course_${course.id}")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete course", tint = StatusErrorText, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = course.overview,
            style = MaterialTheme.typography.bodySmall,
            color = OnGlassInkMuted,
            maxLines = if (expanded) 10 else 3
        )
        if (expanded && course.outcomes.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            course.outcomes.take(3).forEach { outcome ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(outcome, style = MaterialTheme.typography.labelSmall, color = PureWhite)
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onOpenDetail,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GlassBorderCream),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("View Full Curriculum", color = CreamBeige, style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = OnGlassInkMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(course.teacherName, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = OnGlassInkMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(course.schedule.ifBlank { "Flexible" }, style = MaterialTheme.typography.labelSmall, color = OnGlassInkMuted)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val feeSummary = buildList {
                if (course.showGroupFee) add("Group ₹${course.groupFeeInr}/mo")
                if (course.showIndividualFee) add("1-on-1 ₹${course.individualFeeInr}/mo")
                if (isEmpty()) add("Free Trial Available")
            }.joinToString(" • ")
            Text(
                text = feeSummary,
                style = MaterialTheme.typography.labelMedium,
                color = CreamBeige,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onEnroll,
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.testTag("enroll_btn_${course.id}")
            ) {
                Text(strings.enrollNow, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EnrollmentStatusCard(
    enrollment: Enrollment,
    whatsappNumber: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onConfirmWhatsApp: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isAllocated = enrollment.status == "allocated" || enrollment.status == "active"
    ParchmentCard(modifier = Modifier.testTag("registered_course_card_${enrollment.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = enrollment.courseTitle,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = enrollment.status.replace('_', ' '),
                containerColor = if (isAllocated) EmeraldSoftTint else StatusWarningBg,
                contentColor = if (isAllocated) SoftEmerald else StatusWarningText
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${enrollment.feePlan.replace('_', ' ').uppercase()} • ₹${enrollment.amountInr}/mo • ${enrollment.preferredTiming.ifBlank { "Flexible timing" }}",
            style = MaterialTheme.typography.bodySmall,
            color = OnGlassInkMuted
        )
        if (enrollment.currentLevel.isNotBlank() || enrollment.studentPhone.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = listOfNotNull(
                    enrollment.currentLevel.takeIf { it.isNotBlank() }?.let { "Level: $it" },
                    enrollment.studentPhone.takeIf { it.isNotBlank() }?.let { "Phone: $it" }
                ).joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = OnGlassInkMuted
            )
        }
        if (enrollment.assessmentFeedback.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Teacher Assessment: ${enrollment.assessmentFeedback}",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SmokedGlassPillFill)
                    .padding(10.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onEdit,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GlassBorderCream),
                modifier = Modifier.weight(1f).height(44.dp).testTag("edit_enrollment_btn_${enrollment.id}")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Edit", color = CreamBeige, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onDelete,
                border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp).testTag("delete_enrollment_btn_${enrollment.id}")
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete", color = StatusErrorText, fontWeight = FontWeight.SemiBold)
            }
        }
        if (!isAllocated) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onConfirmWhatsApp,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GlassBorderCream),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = CreamBeige, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("${strings.confirmOnWhatsapp} ($whatsappNumber)", color = CreamBeige)
            }
        }
    }
}

@Composable
private fun EditEnrollmentDialog(
    enrollment: Enrollment,
    groupFeeInr: Long,
    individualFeeInr: Long,
    showGroupFee: Boolean = true,
    showIndividualFee: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, String, String, String) -> Unit
) {
    var studentName by remember(enrollment.id) { mutableStateOf(enrollment.studentName) }
    var studentPhone by remember(enrollment.id) { mutableStateOf(enrollment.studentPhone) }
    var feePlan by remember(enrollment.id) { mutableStateOf(enrollment.feePlan.ifBlank { "free_trial" }) }
    var preferredTiming by remember(enrollment.id) { mutableStateOf(enrollment.preferredTiming) }
    var currentLevel by remember(enrollment.id) { mutableStateOf(enrollment.currentLevel.ifBlank { "Beginner" }) }
    var notes by remember(enrollment.id) { mutableStateOf(enrollment.notes) }

    val availablePlans = remember(showGroupFee, showIndividualFee, groupFeeInr, individualFeeInr) {
        buildList {
            add("free_trial" to "Free Trial")
            if (showGroupFee) add("group" to "Group ₹$groupFeeInr")
            if (showIndividualFee) add("individual" to "1-on-1 ₹$individualFeeInr")
        }
    }

    val amountInr = when (feePlan) {
        "individual" -> individualFeeInr
        "group" -> groupFeeInr
        else -> 0L
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SmokedSheetSurface,
        title = { Text("Edit Registration: ${enrollment.courseTitle}", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Student Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = studentPhone,
                    onValueChange = { studentPhone = it },
                    label = { Text("WhatsApp / Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Learning Plan", style = MaterialTheme.typography.labelMedium, color = PureWhite, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    availablePlans.forEach { (key, label) ->
                        FilterChip(
                            selected = feePlan == key,
                            onClick = { feePlan = key },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = preferredTiming,
                    onValueChange = { preferredTiming = it },
                    label = { Text("Preferred Class Timing") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Beginner", "Intermediate", "Hafiz / Advanced").forEach { lvl ->
                        FilterChip(
                            selected = currentLevel == lvl,
                            onClick = { currentLevel = lvl },
                            label = { Text(lvl, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes for Teacher") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (studentName.isNotBlank()) {
                        onSave(studentName.trim(), studentPhone.trim(), feePlan, amountInr, preferredTiming.trim(), currentLevel, notes.trim())
                    }
                },
                enabled = studentName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                modifier = Modifier.testTag("save_edit_enrollment_btn")
            ) { Text("Save Changes", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = CreamBeige) }
        }
    )
}

@Composable
private fun BrowseCourseEditorDialog(
    initial: Course?,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, String, String, String, String, Long, Long, Boolean, Boolean) -> Unit
) {
    var code by remember(initial?.id) { mutableStateOf(initial?.courseCode.orEmpty()) }
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var arabic by remember(initial?.id) { mutableStateOf(initial?.arabicTitle.orEmpty()) }
    var level by remember(initial?.id) { mutableStateOf(initial?.level?.ifBlank { "Beginner" } ?: "Beginner") }
    var teacher by remember(initial?.id) { mutableStateOf(initial?.teacherName?.ifBlank { "Al Shaikh Salman" } ?: "Al Shaikh Salman") }
    var teacherEmail by remember(initial?.id) { mutableStateOf(initial?.teacherEmail.orEmpty()) }
    var schedule by remember(initial?.id) { mutableStateOf(initial?.schedule?.ifBlank { "Mon, Wed, Fri • 8:00 PM" } ?: "Mon, Wed, Fri • 8:00 PM") }
    var groupFee by remember(initial?.id) { mutableStateOf((initial?.groupFeeInr ?: 1000L).toString()) }
    var indFee by remember(initial?.id) { mutableStateOf((initial?.individualFeeInr ?: 1500L).toString()) }
    var showGroupFee by remember(initial?.id) { mutableStateOf(initial?.showGroupFee ?: true) }
    var showIndividualFee by remember(initial?.id) { mutableStateOf(initial?.showIndividualFee ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SmokedSheetSurface,
        title = {
            Text(
                text = if (initial == null) "Add New Course" else "Edit Course",
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(code, { code = it }, label = { Text("Code") }, singleLine = true, modifier = Modifier.weight(0.8f))
                    OutlinedTextField(level, { level = it }, label = { Text("Level") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(title, { title = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(arabic, { arabic = it }, label = { Text("Arabic Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(teacher, { teacher = it }, label = { Text("Teacher Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(teacherEmail, { teacherEmail = it }, label = { Text("Teacher Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(schedule, { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text(
                    text = "Visible Fee Options (Group / Individual / Both)",
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showGroupFee = !showGroupFee }
                            .testTag("browse_course_chk_group_fee")
                    ) {
                        Checkbox(
                            checked = showGroupFee,
                            onCheckedChange = { showGroupFee = it },
                            colors = CheckboxDefaults.colors(checkedColor = CreamBeige, checkmarkColor = DarkEmerald)
                        )
                        Text("Group Fee", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showIndividualFee = !showIndividualFee }
                            .testTag("browse_course_chk_ind_fee")
                    ) {
                        Checkbox(
                            checked = showIndividualFee,
                            onCheckedChange = { showIndividualFee = it },
                            colors = CheckboxDefaults.colors(checkedColor = CreamBeige, checkmarkColor = DarkEmerald)
                        )
                        Text("Individual Fee", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showGroupFee) {
                        OutlinedTextField(groupFee, { groupFee = it.filter(Char::isDigit) }, label = { Text("Group ₹") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    if (showIndividualFee) {
                        OutlinedTextField(indFee, { indFee = it.filter(Char::isDigit) }, label = { Text("1-on-1 ₹") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            initial?.id,
                            code.trim().uppercase(),
                            title.trim(),
                            arabic.trim(),
                            level.trim(),
                            teacher.trim(),
                            teacherEmail.trim().lowercase(),
                            schedule.trim(),
                            groupFee.toLongOrNull() ?: 1000L,
                            indFee.toLongOrNull() ?: 1500L,
                            showGroupFee,
                            showIndividualFee
                        )
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                modifier = Modifier.testTag("save_browse_course_btn")
            ) { Text(if (initial == null) "Publish" else "Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = CreamBeige) }
        }
    )
}

@Composable
private fun CourseDetailScreen(
    course: Course,
    existingEnrollment: Enrollment?,
    academyConfig: AcademyConfig,
    onBack: () -> Unit,
    onStartEnroll: () -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CreamBeige)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.title, style = MaterialTheme.typography.titleLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                    if (course.arabicTitle.isNotBlank()) {
                        Text(course.arabicTitle, fontFamily = AmiriArabic, fontSize = 18.sp, color = CreamBeige)
                    }
                }
            }
        }
        item {
            ParchmentCard {
                Text(strings.courseOverview, style = MaterialTheme.typography.titleSmall, color = CreamBeige, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(course.overview, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                Spacer(Modifier.height(10.dp))
                Text("Level: ${course.level} • Languages: ${course.languages}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
                Text("Lead Teacher: ${course.teacherName} • ${course.schedule}", style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
            }
        }
        if (course.outcomes.isNotEmpty()) {
            item {
                ParchmentCard {
                    Text(strings.learningOutcomes, style = MaterialTheme.typography.titleSmall, color = CreamBeige, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    course.outcomes.forEach { outcome ->
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(outcome, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        }
                    }
                }
            }
        }
        item {
            ParchmentCard {
                Text(strings.assessmentNoticeTitle, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(course.assessmentNote.ifBlank { academyConfig.assessmentNotice }, style = MaterialTheme.typography.bodySmall, color = OnGlassInkMuted)
            }
        }
        item {
            ParchmentCard {
                Text(strings.feeStructureTitle, style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FeeTierRow(strings.planFreeTrial, strings.planFreeTrialDesc, "Free", CreamBeige, DarkEmerald)
                if (course.showGroupFee) {
                    Spacer(Modifier.height(6.dp))
                    FeeTierRow(strings.planGroup, strings.planGroupDesc, "₹${course.groupFeeInr}/mo", EmeraldSoftTint, SoftEmerald)
                }
                if (course.showIndividualFee) {
                    Spacer(Modifier.height(6.dp))
                    FeeTierRow(strings.planIndividual, strings.planIndividualDesc, "₹${course.individualFeeInr}/mo", HeritageGoldSoft, HeritageGold)
                }
                Spacer(Modifier.height(12.dp))
                if (existingEnrollment != null) {
                    StatusPill(text = "Current Status: ${existingEnrollment.status.replace('_', ' ')}", containerColor = HeritageGoldSoft, contentColor = HeritageGold)
                    Spacer(Modifier.height(10.dp))
                }
                Button(
                    onClick = onStartEnroll,
                    colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("course_detail_enroll_btn")
                ) {
                    Text(strings.enrollNow, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EnrollmentFlowScreen(
    course: Course,
    profile: UserProfile,
    academyConfig: AcademyConfig,
    onBack: () -> Unit,
    onSubmit: (
        studentName: String,
        studentPhone: String,
        feePlan: String,
        preferredTiming: String,
        currentLevel: String,
        upiReference: String,
        notes: String,
        onSubmitted: (String, String) -> Unit
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var selectedPlan by remember { mutableStateOf("free_trial") }
    var studentName by remember { mutableStateOf(profile.displayName) }
    var studentPhone by remember { mutableStateOf(profile.phone) }
    var preferredTiming by remember { mutableStateOf("Evening (7:00 PM – 9:00 PM)") }
    var currentLevel by remember { mutableStateOf("Beginner") }
    var razorpayPaymentId by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var submittedRef by remember { mutableStateOf<String?>(null) }

    val glassFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CreamBeige,
        unfocusedBorderColor = GlassBorderCream,
        focusedContainerColor = com.example.ui.theme.SmokedSheetSurfaceElevated,
        unfocusedContainerColor = SmokedGlassPillFill,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = CreamBeige,
        unfocusedLabelColor = OnGlassInkMuted,
        cursorColor = CreamBeige
    )

    val amountInr = when (selectedPlan) {
        "individual" -> course.individualFeeInr
        "group" -> course.groupFeeInr
        else -> 0L
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CreamBeige)
                }
                Column {
                    Text("${strings.enrollNow}: ${course.title}", style = MaterialTheme.typography.titleLarge, color = PureWhite, fontWeight = FontWeight.Bold)
                    Text(strings.assessmentNoticeTitle, style = MaterialTheme.typography.bodySmall, color = OnDarkCreamMuted)
                }
            }
        }

        if (submittedRef != null) {
            item {
                ParchmentCard(borderColor = GlassBorderCream) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Enrollment Request Submitted", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (razorpayPaymentId.isNotBlank()) {
                            "Your Razorpay Payment ID ($razorpayPaymentId) has been attached to your enrollment. Our academy team will schedule your teacher assessment shortly."
                        } else {
                            strings.paymentPendingNotice
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Reference ID: $submittedRef", style = MaterialTheme.typography.labelMedium, color = OnGlassInkMuted)
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            ExternalIntents.openWhatsApp(
                                context = context,
                                message = buildEnrollmentWhatsAppMessage(
                                    studentName = studentName,
                                    courseTitle = course.title,
                                    plan = selectedPlan,
                                    amount = amountInr,
                                    timing = preferredTiming,
                                    razorpayId = razorpayPaymentId
                                ),
                                phoneNumber = academyConfig.whatsappNumber
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_whatsapp_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.confirmOnWhatsapp} (${academyConfig.whatsappNumber})", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorderCream),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Done", color = CreamBeige)
                    }
                }
            }
            return@LazyColumn
        }

        item {
            ParchmentCard {
                Text("1. Choose Learning Plan", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                val dynamicPlans = buildList {
                    add(Triple("free_trial", strings.planFreeTrial, "Free"))
                    if (course.showGroupFee) add(Triple("group", strings.planGroup, "₹${course.groupFeeInr}/mo"))
                    if (course.showIndividualFee) add(Triple("individual", strings.planIndividual, "₹${course.individualFeeInr}/mo"))
                }
                dynamicPlans.forEach { (key, label, price) ->
                    val selected = selectedPlan == key
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedPlan = key },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) CreamBeige else SmokedGlassPillFill,
                        border = BorderStroke(1.2.dp, if (selected) CreamBeige else GlassBorderCream)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.titleSmall, color = if (selected) DarkEmerald else PureWhite)
                            Text(price, style = MaterialTheme.typography.titleSmall, color = if (selected) DarkEmerald else CreamBeige, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            ParchmentCard {
                Text("2. Student & Assessment Details", style = MaterialTheme.typography.titleSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Student Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("enroll_name_input"),
                    colors = glassFieldColors
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = studentPhone,
                    onValueChange = { studentPhone = it },
                    label = { Text("WhatsApp / Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("enroll_phone_input"),
                    colors = glassFieldColors
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = preferredTiming,
                    onValueChange = { preferredTiming = it },
                    label = { Text("Preferred Class Timing") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = glassFieldColors
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Beginner", "Intermediate", "Hafiz / Advanced").forEach { lvl ->
                        FilterChip(
                            selected = currentLevel == lvl,
                            onClick = { currentLevel = lvl },
                            label = { Text(lvl) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SmokedGlassPillFill,
                                labelColor = CreamBeige,
                                selectedContainerColor = CreamBeige,
                                selectedLabelColor = DarkEmerald
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = currentLevel == lvl,
                                borderColor = GlassBorderCream,
                                selectedBorderColor = CreamBeige
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Goals or Notes for Teacher (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = glassFieldColors
                )
            }
        }

        if (amountInr > 0L) {
            item {
                val hasSdkKey = remember(academyConfig.razorpayKeyId) {
                    RazorpayCheckoutBridge.isSdkKeyConfigured(academyConfig.razorpayKeyId)
                }
                val hasPaymentPage = remember(academyConfig.razorpayPaymentLink) {
                    RazorpayCheckoutBridge.isValidRazorpayPageUrl(academyConfig.razorpayPaymentLink)
                }
                ParchmentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3. Pay with Razorpay",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(
                            text = if (razorpayPaymentId.isNotBlank()) "PAID" else "RAZORPAY",
                            containerColor = if (razorpayPaymentId.isNotBlank()) CreamBeige else SmokedGlassPillFill,
                            contentColor = if (razorpayPaymentId.isNotBlank()) DarkEmerald else CreamBeige
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Pay ₹$amountInr securely via Razorpay (UPI, Cards, NetBanking, Wallets). Your Razorpay Payment ID is automatically recorded with your enrollment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGlassInkMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (studentName.isBlank()) {
                                Toast.makeText(context, "Please enter your name first.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (hasSdkKey) {
                                RazorpayCheckoutBridge.startPayment(
                                    context = context,
                                    merchantName = academyConfig.razorpayMerchantName.ifBlank { "AL MAQRA Qur'an Academy" },
                                    description = "${course.title} (${selectedPlan.replace('_', ' ')})",
                                    amountInr = amountInr,
                                    customerName = studentName.trim(),
                                    customerEmail = profile.email,
                                    customerPhone = studentPhone.trim(),
                                    configKeyId = academyConfig.razorpayKeyId,
                                    onSuccess = { payId ->
                                        razorpayPaymentId = payId
                                        submitting = true
                                        onSubmit(
                                            studentName.trim(),
                                            studentPhone.trim(),
                                            selectedPlan,
                                            preferredTiming.trim(),
                                            currentLevel,
                                            payId,
                                            notes.trim()
                                        ) { enrId, _ ->
                                            submitting = false
                                            submittedRef = enrId.take(10).uppercase()
                                        }
                                    },
                                    onError = { errMsg ->
                                        Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            } else if (hasPaymentPage) {
                                ExternalIntents.openRazorpayPaymentPage(context, academyConfig.razorpayPaymentLink)
                            } else {
                                Toast.makeText(
                                    context,
                                    "Admin: open Admin Dashboard → Settings and enter Razorpay Key ID (rzp_live_.../rzp_test_...) or Razorpay Link (https://rzp.io/...).",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        enabled = !submitting,
                        colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pay_with_razorpay_btn")
                    ) {
                        Text(
                            text = if (hasSdkKey) "Pay ₹$amountInr Now via Razorpay"
                            else if (hasPaymentPage) "Open Razorpay Payment Page (₹$amountInr)"
                            else "Pay ₹$amountInr via Razorpay",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!hasSdkKey && !hasPaymentPage) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Admin can activate instant Razorpay checkout by entering a publishable Key ID (rzp_live_... / rzp_test_...) or Payment Link (https://rzp.io/...) in Admin Dashboard → Settings, or students can submit now & confirm via WhatsApp.",
                            style = MaterialTheme.typography.labelSmall,
                            color = HeritageGold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = razorpayPaymentId,
                        onValueChange = { razorpayPaymentId = it },
                        label = { Text("Razorpay Payment ID (e.g. pay_...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("razorpay_payment_id_input"),
                        colors = glassFieldColors
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (studentName.isBlank()) return@Button
                    submitting = true
                    onSubmit(
                        studentName.trim(),
                        studentPhone.trim(),
                        selectedPlan,
                        preferredTiming.trim(),
                        currentLevel,
                        razorpayPaymentId.trim(),
                        notes.trim()
                    ) { enrId, _ ->
                        submitting = false
                        submittedRef = enrId.take(10).uppercase()
                    }
                },
                enabled = !submitting && studentName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CreamBeige, contentColor = DarkEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_enrollment_btn")
            ) {
                Text(strings.submitEnrollment, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun buildEnrollmentWhatsAppMessage(
    studentName: String,
    courseTitle: String,
    plan: String,
    amount: Long,
    timing: String,
    razorpayId: String
): String = buildString {
    append("Assalamu Alaikum AL MAQRA!\n")
    append("Enrollment Confirmation Request:\n")
    append("• Student: $studentName\n")
    append("• Course: $courseTitle\n")
    append("• Plan: ${plan.replace('_', ' ').uppercase()} (₹$amount/month)\n")
    if (timing.isNotBlank()) append("• Preferred Timing: $timing\n")
    if (razorpayId.isNotBlank()) append("• Razorpay Payment ID: $razorpayId\n")
    append("Please schedule my teacher assessment and verify enrollment.")
}
