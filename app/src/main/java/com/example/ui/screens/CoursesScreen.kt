package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.core.ExternalIntents
import com.example.data.model.AcademyConfig
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InstantSearchBar
import com.example.ui.components.ParchmentCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldSoftTint
import com.example.ui.theme.HeritageGoldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryParchment
import com.example.ui.theme.SoftEmerald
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
    onRecordReferralShare: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(if (enrollments.isEmpty()) 1 else 0) }
    var modeFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var enrollingCourse by remember { mutableStateOf<Course?>(null) }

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
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = PureWhite,
            contentColor = DeepForestGreen,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = DeepForestGreen
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("tab_registered_courses"),
                text = { Text("${strings.tabRegisteredCourses} (${enrollments.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("tab_browse_courses"),
                text = { Text("${strings.tabBrowseCourses} (${courses.size})") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTab == 0) {
                if (enrollments.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.School,
                            title = strings.tabRegisteredCourses,
                            subtitle = "You haven't enrolled in any AL MAQRA course yet. Browse our 7 structured Qur'an programs and book your free trial assessment.",
                            actionLabel = strings.tabBrowseCourses,
                            onAction = { selectedTab = 1 }
                        )
                    }
                } else {
                    items(enrollments, key = { it.id }) { enrollment ->
                        EnrollmentStatusCard(
                            enrollment = enrollment,
                            whatsappNumber = academyConfig.whatsappNumber,
                            onConfirmWhatsApp = {
                                ExternalIntents.openWhatsApp(
                                    context = context,
                                    message = buildEnrollmentWhatsAppMessage(
                                        studentName = enrollment.studentName,
                                        courseTitle = enrollment.courseTitle,
                                        plan = enrollment.feePlan,
                                        amount = enrollment.amountInr,
                                        timing = enrollment.preferredTiming,
                                        upiRef = ""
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
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepForestGreen,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }

                // Teacher Assessment Banner
                item {
                    ParchmentCard(containerColor = SecondaryParchment) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = DeepForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.assessmentNoticeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = academyConfig.assessmentNotice.ifBlank { strings.assessmentNoticeBody },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextForestMuted
                                )
                            }
                        }
                    }
                }

                // Transparent Fee Structure Summary
                item {
                    ParchmentCard {
                        Text(
                            text = strings.feeStructureTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        FeeTierRow(strings.planFreeTrial, strings.planFreeTrialDesc, "Free", EmeraldSoftTint, DeepForestGreen)
                        Spacer(Modifier.height(8.dp))
                        FeeTierRow(strings.planGroup, strings.planGroupDesc, "₹1,000/mo", SecondaryParchment, DeepForestGreen)
                        Spacer(Modifier.height(8.dp))
                        FeeTierRow(strings.planIndividual, strings.planIndividualDesc, "₹1,500/mo", HeritageGoldSoft, HeritageGoldDark)
                    }
                }

                // Course Catalog Cards
                items(filteredCourses, key = { it.id }) { course ->
                    val existing = enrollments.firstOrNull { it.courseId == course.id }
                    CourseCatalogCard(
                        course = course,
                        enrollmentStatus = existing?.status,
                        onOpenDetail = { selectedCourse = course },
                        onEnroll = { enrollingCourse = course }
                    )
                }

                // Share & Earn ₹250 Discount Referral Card
                item {
                    ParchmentCard(containerColor = HeritageGoldSoft) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = HeritageGoldDark,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.referralTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.referralBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextForestMuted
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val code = profile.referralCode.ifBlank { "MAQRA-FRIEND" }
                                onRecordReferralShare()
                                ExternalIntents.shareText(
                                    context = context,
                                    title = "Join AL MAQRA Qur'an Academy",
                                    content = "Assalamu Alaikum! Learn Holy Qur'an & Tajweed with dedicated teachers at AL MAQRA. Use my referral code $code to book a Free Trial & earn ₹250 discount! WhatsApp: ${academyConfig.whatsappNumber}"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("share_referral_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.shareReferralCta)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SecondaryParchment.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
        }
        Spacer(Modifier.width(8.dp))
        StatusPill(text = price, containerColor = pillBg, contentColor = pillFg)
    }
}

@Composable
private fun CourseCatalogCard(
    course: Course,
    enrollmentStatus: String?,
    onOpenDetail: () -> Unit,
    onEnroll: () -> Unit
) {
    val strings = LocalAppStrings.current
    ParchmentCard(
        onClick = onOpenDetail,
        modifier = Modifier.testTag("course_card_${course.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (course.arabicTitle.isNotBlank()) {
                    Text(course.arabicTitle, fontFamily = AmiriArabic, fontSize = 18.sp, color = SoftEmerald)
                }
                Text(course.title, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
            }
            StatusPill(
                text = enrollmentStatus?.replace('_', ' ') ?: course.level,
                containerColor = if (enrollmentStatus != null) HeritageGoldSoft else EmeraldSoftTint,
                contentColor = if (enrollmentStatus != null) HeritageGoldDark else DeepForestGreen
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(course.overview, style = MaterialTheme.typography.bodySmall, color = TextForestMuted, maxLines = 3)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = TextForestMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(course.teacherName, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TextForestMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(course.schedule.ifBlank { "Flexible" }, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Group ₹${course.groupFeeInr}/mo • 1-on-1 ₹${course.individualFeeInr}/mo",
                style = MaterialTheme.typography.labelMedium,
                color = DeepForestGreen,
                fontWeight = FontWeight.SemiBold
            )
            Button(
                onClick = onEnroll,
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.testTag("enroll_btn_${course.id}")
            ) {
                Text(strings.enrollNow, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun EnrollmentStatusCard(
    enrollment: Enrollment,
    whatsappNumber: String,
    onConfirmWhatsApp: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isAllocated = enrollment.status == "allocated" || enrollment.status == "active"
    ParchmentCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(enrollment.courseTitle, style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
            StatusPill(
                text = enrollment.status.replace('_', ' '),
                containerColor = if (isAllocated) EmeraldSoftTint else StatusWarningBg,
                contentColor = if (isAllocated) DeepForestGreen else StatusWarningText
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${enrollment.feePlan.replace('_', ' ').uppercase()} • ₹${enrollment.amountInr}/mo • ${enrollment.preferredTiming.ifBlank { "Flexible timing" }}",
            style = MaterialTheme.typography.bodySmall,
            color = TextForestMuted
        )
        if (enrollment.assessmentFeedback.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Teacher Assessment: ${enrollment.assessmentFeedback}",
                style = MaterialTheme.typography.bodySmall,
                color = DeepForestGreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SecondaryParchment)
                    .padding(10.dp)
            )
        }
        if (!isAllocated) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onConfirmWhatsApp,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("${strings.confirmOnWhatsapp} ($whatsappNumber)", color = DeepForestGreen)
            }
        }
    }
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepForestGreen)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.title, style = MaterialTheme.typography.titleLarge, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    if (course.arabicTitle.isNotBlank()) {
                        Text(course.arabicTitle, fontFamily = AmiriArabic, fontSize = 18.sp, color = SoftEmerald)
                    }
                }
            }
        }
        item {
            ParchmentCard {
                Text(strings.courseOverview, style = MaterialTheme.typography.titleSmall, color = SoftEmerald)
                Spacer(Modifier.height(6.dp))
                Text(course.overview, style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                Spacer(Modifier.height(10.dp))
                Text("Level: ${course.level} • Languages: ${course.languages}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                Text("Lead Teacher: ${course.teacherName} • ${course.schedule}", style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
        if (course.outcomes.isNotEmpty()) {
            item {
                ParchmentCard {
                    Text(strings.learningOutcomes, style = MaterialTheme.typography.titleSmall, color = SoftEmerald)
                    Spacer(Modifier.height(8.dp))
                    course.outcomes.forEach { outcome ->
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SoftEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(outcome, style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                        }
                    }
                }
            }
        }
        item {
            ParchmentCard(containerColor = SecondaryParchment) {
                Text(strings.assessmentNoticeTitle, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(course.assessmentNote.ifBlank { academyConfig.assessmentNotice }, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
            }
        }
        item {
            ParchmentCard {
                Text(strings.feeStructureTitle, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FeeTierRow(strings.planFreeTrial, strings.planFreeTrialDesc, "Free", EmeraldSoftTint, DeepForestGreen)
                Spacer(Modifier.height(6.dp))
                FeeTierRow(strings.planGroup, strings.planGroupDesc, "₹${course.groupFeeInr}/mo", SecondaryParchment, DeepForestGreen)
                Spacer(Modifier.height(6.dp))
                FeeTierRow(strings.planIndividual, strings.planIndividualDesc, "₹${course.individualFeeInr}/mo", HeritageGoldSoft, HeritageGoldDark)
                Spacer(Modifier.height(12.dp))
                if (existingEnrollment != null) {
                    StatusPill(text = "Current Status: ${existingEnrollment.status.replace('_', ' ')}", containerColor = HeritageGoldSoft, contentColor = HeritageGoldDark)
                    Spacer(Modifier.height(10.dp))
                }
                Button(
                    onClick = onStartEnroll,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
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
    var upiReference by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var submittedRef by remember { mutableStateOf<String?>(null) }

    val amountInr = when (selectedPlan) {
        "individual" -> course.individualFeeInr
        "group" -> course.groupFeeInr
        else -> 0L
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepForestGreen)
                }
                Column {
                    Text("${strings.enrollNow}: ${course.title}", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Text(strings.assessmentNoticeTitle, style = MaterialTheme.typography.bodySmall, color = TextForestMuted)
                }
            }
        }

        if (submittedRef != null) {
            item {
                ParchmentCard(containerColor = EmeraldSoftTint) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Enrollment Request Submitted", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.paymentPendingNotice, style = MaterialTheme.typography.bodyMedium, color = DeepForestGreen)
                    Spacer(Modifier.height(6.dp))
                    Text("Reference ID: $submittedRef", style = MaterialTheme.typography.labelMedium, color = TextForestMuted)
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
                                    upiRef = upiReference
                                ),
                                phoneNumber = academyConfig.whatsappNumber
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_whatsapp_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.confirmOnWhatsapp} (${academyConfig.whatsappNumber})")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Done", color = DeepForestGreen)
                    }
                }
            }
            return@LazyColumn
        }

        item {
            ParchmentCard {
                Text("1. Choose Learning Plan", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                listOf(
                    Triple("free_trial", strings.planFreeTrial, "Free"),
                    Triple("group", strings.planGroup, "₹${course.groupFeeInr}/mo"),
                    Triple("individual", strings.planIndividual, "₹${course.individualFeeInr}/mo")
                ).forEach { (key, label, price) ->
                    val selected = selectedPlan == key
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedPlan = key },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) EmeraldSoftTint else SecondaryParchment.copy(alpha = 0.5f),
                        border = BorderStroke(1.5.dp, if (selected) DeepForestGreen else ParchmentBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                            Text(price, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            ParchmentCard {
                Text("2. Student & Assessment Details", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Student Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("enroll_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = studentPhone,
                    onValueChange = { studentPhone = it },
                    label = { Text("WhatsApp / Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("enroll_phone_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = preferredTiming,
                    onValueChange = { preferredTiming = it },
                    label = { Text("Preferred Class Timing") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Beginner", "Intermediate", "Hafiz / Advanced").forEach { lvl ->
                        FilterChip(
                            selected = currentLevel == lvl,
                            onClick = { currentLevel = lvl },
                            label = { Text(lvl) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepForestGreen,
                                selectedLabelColor = PureWhite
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
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepForestGreen)
                )
            }
        }

        if (amountInr > 0L) {
            item {
                ParchmentCard(containerColor = SecondaryParchment) {
                    Text("3. UPI Payment Verification (Optional Now)", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Pay ₹$amountInr via any UPI app to the official AL MAQRA UPI ID below, then enter your UTR/Reference ID or share the payment screenshot on WhatsApp (${academyConfig.whatsappNumber}). Payments are verified by an administrator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextForestMuted
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(academyConfig.upiPayeeName, style = MaterialTheme.typography.labelSmall, color = TextForestMuted)
                                Text(academyConfig.upiId, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { ExternalIntents.copyToClipboard(context, "UPI ID", academyConfig.upiId) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI ID", tint = DeepForestGreen)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = upiReference,
                        onValueChange = { upiReference = it },
                        label = { Text("UPI Transaction / UTR Reference (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = DeepForestGreen
                        )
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
                        upiReference.trim(),
                        notes.trim()
                    ) { enrId, _ ->
                        submitting = false
                        submittedRef = enrId.take(10).uppercase()
                    }
                },
                enabled = !submitting && studentName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen),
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
    upiRef: String
): String = buildString {
    append("Assalamu Alaikum AL MAQRA!\n")
    append("Enrollment Confirmation Request:\n")
    append("• Student: $studentName\n")
    append("• Course: $courseTitle\n")
    append("• Plan: ${plan.replace('_', ' ').uppercase()} (₹$amount/month)\n")
    if (timing.isNotBlank()) append("• Preferred Timing: $timing\n")
    if (upiRef.isNotBlank()) append("• UPI Ref: $upiRef\n")
    append("Please schedule my teacher assessment and verify enrollment.")
}
