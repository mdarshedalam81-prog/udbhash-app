package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.model.UserRole

object SidebarAccentPalette {
    val RoyalBlue = Color(0xFF2763EC) // Blue: #2763EC (Students)
    val Indigo = Color(0xFF7A3AEF)    // Purple: #7A3AEF (Teachers)
    val Teal = Color(0xFF0D9488)      // Teal: #0D9488 (Reports, Routine)
    val Emerald = Color(0xFF18A44B)   // Green: #18A44B (Attendance)
    val Purple = Color(0xFF7A3AEF)    // Purple: #7A3AEF
    val Orange = Color(0xFFF97514)    // Orange: #F97514 (Dashboard, Overview)
    val Rose = Color(0xFFDC2626)      // Red: #DC2626 (Notices)
    val SkyBlue = Color(0xFF2763EC)   // Blue: #2763EC
    val Amber = Color(0xFFD69A00)     // Amber: #D69A00 (Results, Fees)
}

data class NavItem(
    val route: String,
    @StringRes val titleRes: Int,
    val titleEn: String,
    val icon: ImageVector,
    val testTag: String,
    val accentColor: Color = SidebarAccentPalette.RoyalBlue
)

object UdbhashNavigationRegistry {

    // Common Nav Items
    val DASHBOARD = NavItem("dashboard", R.string.nav_dashboard, "Dashboard", Icons.Rounded.Dashboard, "nav_item_dashboard", SidebarAccentPalette.RoyalBlue)
    val PROFILE = NavItem("profile", R.string.nav_profile, "Profile", Icons.Rounded.Person, "nav_item_profile", SidebarAccentPalette.Indigo)
    val NOTIFICATIONS = NavItem("notifications", R.string.nav_notifications, "Notifications", Icons.Rounded.Notifications, "nav_item_notifications", SidebarAccentPalette.Orange)
    val MESSAGES = NavItem("messages", R.string.nav_messages, "Messages", Icons.Rounded.Chat, "nav_item_messages", SidebarAccentPalette.Teal)
    val HELP_SUPPORT = NavItem("help_support", R.string.nav_help, "Help & Support", Icons.AutoMirrored.Rounded.Help, "nav_item_help_support", SidebarAccentPalette.Purple)
    val SETTINGS = NavItem("settings", R.string.nav_settings, "Settings", Icons.Rounded.Settings, "nav_item_settings", SidebarAccentPalette.Emerald)
    val LOGOUT = NavItem("logout", R.string.nav_logout, "Logout", Icons.AutoMirrored.Rounded.Logout, "nav_item_logout", SidebarAccentPalette.Rose)

    // Super Admin Items
    val SA_SCHOOL_MGMT = NavItem("sa_schools", R.string.nav_sa_school_mgmt, "School Management", Icons.Rounded.Apartment, "nav_item_sa_schools", SidebarAccentPalette.RoyalBlue)
    val SA_ADMINS = NavItem("sa_admins", R.string.nav_sa_admins, "School Administrators", Icons.Rounded.AdminPanelSettings, "nav_item_sa_admins", SidebarAccentPalette.Indigo)
    val SA_SYSTEM_OVERVIEW = NavItem("sa_system", R.string.nav_sa_system_overview, "System Overview", Icons.Rounded.Dns, "nav_item_sa_system", SidebarAccentPalette.Teal)
    val SA_GLOBAL_REPORTS = NavItem("sa_reports", R.string.nav_sa_global_reports, "Global Reports", Icons.Rounded.Assessment, "nav_item_sa_reports", SidebarAccentPalette.Orange)
    val SA_SYSTEM_SETTINGS = NavItem("sa_settings", R.string.nav_sa_system_settings, "System Settings", Icons.Rounded.SettingsSuggest, "nav_item_sa_settings", SidebarAccentPalette.Emerald)

    // School Admin Items
    val ADM_STUDENTS = NavItem("adm_students", R.string.nav_adm_students, "Students", Icons.Rounded.School, "nav_item_adm_students", SidebarAccentPalette.RoyalBlue)
    val ADM_TEACHERS = NavItem("adm_teachers", R.string.nav_adm_teachers, "Teachers", Icons.Rounded.Badge, "nav_item_adm_teachers", SidebarAccentPalette.Indigo)
    val ADM_CLASS_TEACHERS = NavItem("adm_class_teachers", R.string.nav_adm_class_teachers, "Class Teacher Panel", Icons.Rounded.SupervisorAccount, "nav_item_adm_class_teachers", SidebarAccentPalette.Amber)
    val ADM_SUBJECT_TEACHERS = NavItem("adm_subject_teachers", R.string.nav_adm_subject_teachers, "Subject Teacher Panel", Icons.AutoMirrored.Rounded.MenuBook, "nav_item_adm_subject_teachers", SidebarAccentPalette.Rose)
    val ADM_STAFF = NavItem("adm_staff", R.string.nav_adm_staff, "Staff", Icons.Rounded.Groups, "nav_item_adm_staff", SidebarAccentPalette.Teal)
    val ADM_SMC = NavItem("adm_smc", R.string.nav_adm_smc, "SMC Members", Icons.Rounded.SupervisorAccount, "nav_item_adm_smc", SidebarAccentPalette.Purple)
    val ADM_ADMISSIONS = NavItem("adm_admissions", R.string.nav_adm_admissions, "Admissions", Icons.Rounded.HowToReg, "nav_item_adm_admissions", SidebarAccentPalette.Emerald)
    val ADM_CLASSES = NavItem("adm_classes", R.string.nav_adm_classes, "Classes & Sections", Icons.Rounded.Class, "nav_item_adm_classes", SidebarAccentPalette.Orange)
    val ADM_ATTENDANCE = NavItem("adm_attendance", R.string.nav_adm_attendance, "Attendance", Icons.Rounded.EventAvailable, "nav_item_adm_attendance", SidebarAccentPalette.SkyBlue)
    val ADM_EXAMS = NavItem("adm_exams", R.string.nav_adm_exams, "Exams & Results", Icons.AutoMirrored.Rounded.FactCheck, "nav_item_adm_exams", SidebarAccentPalette.Purple)
    val ADM_FEES = NavItem("adm_fees", R.string.nav_adm_fees, "Fees & Payments", Icons.Rounded.AccountBalanceWallet, "nav_item_adm_fees", SidebarAccentPalette.Amber)
    val ADM_LIBRARY = NavItem("adm_library", R.string.nav_library, "Digital Library", Icons.AutoMirrored.Rounded.MenuBook, "nav_item_adm_library", SidebarAccentPalette.Teal)
    val ADM_AI_HUB = NavItem("adm_ai_hub", R.string.nav_ai_hub, "AI Chatbot & Learning", Icons.Rounded.SmartToy, "nav_item_adm_ai_hub", SidebarAccentPalette.Purple)
    val ADM_NOTICES = NavItem("adm_notices", R.string.nav_adm_notices, "Notices", Icons.Rounded.Campaign, "nav_item_adm_notices", SidebarAccentPalette.Rose)
    val ADM_REPORTS = NavItem("adm_reports", R.string.nav_adm_reports, "Reports", Icons.Rounded.BarChart, "nav_item_adm_reports", SidebarAccentPalette.RoyalBlue)

    // Teacher Items
    val TEA_CLASSES = NavItem("tea_classes", R.string.nav_tea_classes, "My Classes", Icons.Rounded.Class, "nav_item_tea_classes", SidebarAccentPalette.RoyalBlue)
    val TEA_ROUTINE = NavItem("tea_routine", R.string.nav_tea_routine, "Class Routine", Icons.Rounded.Schedule, "nav_item_tea_routine", SidebarAccentPalette.Indigo)
    val TEA_ATTENDANCE = NavItem("tea_attendance", R.string.nav_tea_attendance, "Student Attendance", Icons.AutoMirrored.Rounded.FactCheck, "nav_item_tea_attendance", SidebarAccentPalette.Emerald)
    val TEA_HOMEWORK = NavItem("tea_homework", R.string.nav_tea_homework, "Homework", Icons.AutoMirrored.Rounded.Assignment, "nav_item_tea_homework", SidebarAccentPalette.Orange)
    val TEA_EXAMS = NavItem("tea_exams", R.string.nav_tea_exams, "Exams & Marks", Icons.Rounded.Grade, "nav_item_tea_exams", SidebarAccentPalette.Rose)
    val TEA_MATERIALS = NavItem("tea_materials", R.string.nav_tea_materials, "Study Materials", Icons.AutoMirrored.Rounded.MenuBook, "nav_item_tea_materials", SidebarAccentPalette.SkyBlue)
    val TEA_NOTICES = NavItem("tea_notices", R.string.nav_tea_notices, "Notices", Icons.Rounded.Notifications, "nav_item_tea_notices", SidebarAccentPalette.Amber)

    // Student Items
    val STU_ROUTINE = NavItem("stu_routine", R.string.nav_stu_routine, "My Routine", Icons.Rounded.Schedule, "nav_item_stu_routine", SidebarAccentPalette.RoyalBlue)
    val STU_ATTENDANCE = NavItem("stu_attendance", R.string.nav_stu_attendance, "My Attendance", Icons.Rounded.EventAvailable, "nav_item_stu_attendance", SidebarAccentPalette.Emerald)
    val STU_RESULTS = NavItem("stu_results", R.string.nav_stu_results, "My Results", Icons.Rounded.Grade, "nav_item_stu_results", SidebarAccentPalette.Purple)
    val STU_HOMEWORK = NavItem("stu_homework", R.string.nav_stu_homework, "Homework", Icons.AutoMirrored.Rounded.Assignment, "nav_item_stu_homework", SidebarAccentPalette.Orange)
    val STU_MATERIALS = NavItem("stu_materials", R.string.nav_stu_materials, "Study Materials", Icons.AutoMirrored.Rounded.MenuBook, "nav_item_stu_materials", SidebarAccentPalette.SkyBlue)
    val STU_NOTICES = NavItem("stu_notices", R.string.nav_stu_notices, "Notices", Icons.Rounded.Notifications, "nav_item_stu_notices", SidebarAccentPalette.Rose)
    val STU_CALENDAR = NavItem("stu_calendar", R.string.nav_stu_calendar, "School Calendar", Icons.Rounded.CalendarMonth, "nav_item_stu_calendar", SidebarAccentPalette.Indigo)
    val STU_FEES = NavItem("stu_fees", R.string.nav_gua_fees, "Fees & Payments", Icons.Rounded.Payment, "nav_item_stu_fees", SidebarAccentPalette.Amber)

    // Guardian Items
    val GUA_CHILDREN = NavItem("gua_children", R.string.nav_gua_children, "My Children", Icons.Rounded.FamilyRestroom, "nav_item_gua_children", SidebarAccentPalette.RoyalBlue)
    val GUA_HOMEWORK = NavItem("gua_homework", R.string.nav_gua_homework, "Homework & Learning", Icons.AutoMirrored.Rounded.Assignment, "nav_item_gua_homework", SidebarAccentPalette.Orange)
    val GUA_ATTENDANCE = NavItem("gua_attendance", R.string.nav_gua_attendance, "Attendance", Icons.Rounded.EventAvailable, "nav_item_gua_attendance", SidebarAccentPalette.Emerald)
    val GUA_RESULTS = NavItem("gua_results", R.string.nav_gua_results, "Academic Results", Icons.Rounded.Grade, "nav_item_gua_results", SidebarAccentPalette.Indigo)
    val GUA_FEES = NavItem("gua_fees", R.string.nav_gua_fees, "Fees & Payments", Icons.Rounded.Payment, "nav_item_gua_fees", SidebarAccentPalette.Amber)
    val GUA_TEACHERS = NavItem("gua_teachers", R.string.nav_gua_teachers, "Teacher Communication", Icons.Rounded.Chat, "nav_item_gua_teachers", SidebarAccentPalette.Teal)
    val GUA_NOTICES = NavItem("gua_notices", R.string.nav_gua_notices, "Notices", Icons.Rounded.Campaign, "nav_item_gua_notices", SidebarAccentPalette.Rose)

    // Staff Items
    val STF_DUTIES = NavItem("stf_duties", R.string.nav_stf_duties, "My Duties", Icons.AutoMirrored.Rounded.FactCheck, "nav_item_stf_duties", SidebarAccentPalette.RoyalBlue)
    val STF_ATTENDANCE = NavItem("stf_attendance", R.string.nav_stf_attendance, "Staff Attendance", Icons.Rounded.EventAvailable, "nav_item_stf_attendance", SidebarAccentPalette.Emerald)
    val STF_LEAVE = NavItem("stf_leave", R.string.nav_stf_leave, "Leave Application", Icons.Rounded.EventBusy, "nav_item_stf_leave", SidebarAccentPalette.Rose)
    val STF_SALARY = NavItem("stf_salary", R.string.nav_stf_salary, "Salary Information", Icons.Rounded.AccountBalance, "nav_item_stf_salary", SidebarAccentPalette.Amber)
    val STF_NOTICES = NavItem("stf_notices", R.string.nav_stf_notices, "Staff Notices", Icons.Rounded.Campaign, "nav_item_stf_notices", SidebarAccentPalette.Orange)
    val STF_SCHEDULE = NavItem("stf_schedule", R.string.nav_stf_schedule, "Work Schedule", Icons.Rounded.Schedule, "nav_item_stf_schedule", SidebarAccentPalette.Indigo)

    fun getRoleSpecificDrawerItems(role: UserRole): List<NavItem> = when (role) {
        UserRole.ADMIN -> listOf(
            SA_SCHOOL_MGMT,
            SA_ADMINS,
            SA_SYSTEM_OVERVIEW,
            ADM_AI_HUB,
            SA_GLOBAL_REPORTS,
            SA_SYSTEM_SETTINGS,
            ADM_STUDENTS,
            ADM_TEACHERS,
            ADM_CLASS_TEACHERS,
            ADM_SUBJECT_TEACHERS,
            ADM_STAFF,
            ADM_SMC,
            ADM_ADMISSIONS,
            ADM_CLASSES,
            ADM_ATTENDANCE,
            ADM_EXAMS,
            ADM_FEES,
            ADM_LIBRARY,
            ADM_NOTICES,
            ADM_REPORTS
        )
        UserRole.HEAD_TEACHER -> listOf(
            ADM_STUDENTS,
            ADM_TEACHERS,
            ADM_CLASS_TEACHERS,
            ADM_SUBJECT_TEACHERS,
            ADM_STAFF,
            ADM_SMC,
            ADM_ADMISSIONS,
            ADM_CLASSES,
            ADM_ATTENDANCE,
            ADM_EXAMS,
            ADM_FEES,
            ADM_LIBRARY,
            ADM_AI_HUB,
            ADM_NOTICES,
            ADM_REPORTS
        )
        UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> listOf(
            TEA_CLASSES,
            ADM_CLASS_TEACHERS,
            ADM_SUBJECT_TEACHERS,
            TEA_ROUTINE,
            TEA_ATTENDANCE,
            TEA_HOMEWORK,
            TEA_EXAMS,
            TEA_MATERIALS,
            ADM_LIBRARY,
            ADM_AI_HUB,
            TEA_NOTICES
        )
        UserRole.EDUCATION_ENTHUSIAST -> listOf(
            STU_ROUTINE,
            ADM_CLASS_TEACHERS,
            ADM_SUBJECT_TEACHERS,
            STU_ATTENDANCE,
            STU_RESULTS,
            STU_HOMEWORK,
            STU_MATERIALS,
            ADM_LIBRARY,
            ADM_AI_HUB,
            STU_NOTICES,
            STU_CALENDAR
        )
        UserRole.GUARDIAN -> listOf(
            GUA_CHILDREN,
            ADM_CLASS_TEACHERS,
            ADM_SUBJECT_TEACHERS,
            GUA_HOMEWORK,
            GUA_ATTENDANCE,
            GUA_RESULTS,
            GUA_FEES,
            GUA_TEACHERS,
            ADM_AI_HUB,
            GUA_NOTICES
        )
        UserRole.STAFF -> listOf(
            STF_DUTIES,
            ADM_CLASS_TEACHERS,
            ADM_SUBJECT_TEACHERS,
            STF_ATTENDANCE,
            STF_LEAVE,
            STF_SALARY,
            ADM_LIBRARY,
            ADM_AI_HUB,
            STF_NOTICES,
            STF_SCHEDULE
        )
        UserRole.SMC_MEMBER -> listOf(
            ADM_SMC,
            ADM_CLASS_TEACHERS,
            ADM_SUBJECT_TEACHERS,
            ADM_AI_HUB,
            ADM_NOTICES,
            ADM_REPORTS
        )
    }

    fun getCommonDrawerItems(): List<NavItem> = listOf(
        DASHBOARD,
        PROFILE,
        NOTIFICATIONS,
        MESSAGES,
        HELP_SUPPORT,
        SETTINGS
    )

    fun getBottomNavItems(role: UserRole): List<NavItem> = when (role) {
        UserRole.ADMIN -> listOf(
            DASHBOARD,
            SA_SCHOOL_MGMT,
            SA_ADMINS,
            SA_GLOBAL_REPORTS,
            PROFILE
        )
        UserRole.HEAD_TEACHER -> listOf(
            DASHBOARD,
            ADM_STUDENTS,
            ADM_STAFF,
            ADM_FEES,
            PROFILE
        )
        UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> listOf(
            DASHBOARD,
            TEA_ROUTINE,
            TEA_ATTENDANCE,
            TEA_HOMEWORK,
            PROFILE
        )
        UserRole.EDUCATION_ENTHUSIAST -> listOf(
            DASHBOARD,
            STU_ROUTINE,
            STU_ATTENDANCE,
            STU_RESULTS,
            PROFILE
        )
        UserRole.GUARDIAN -> listOf(
            DASHBOARD,
            GUA_CHILDREN,
            GUA_RESULTS,
            GUA_FEES,
            PROFILE
        )
        UserRole.STAFF -> listOf(
            DASHBOARD,
            STF_ATTENDANCE,
            STF_DUTIES,
            STF_SALARY,
            PROFILE
        )
        UserRole.SMC_MEMBER -> listOf(
            DASHBOARD,
            ADM_NOTICES,
            PROFILE
        )
    }

    fun canAccessRoute(role: UserRole, route: String): Boolean {
        val commonRoutes = getCommonDrawerItems().map { it.route }.toSet()
        if (route in commonRoutes) return true
        val allowedRoleRoutes = getRoleSpecificDrawerItems(role).map { it.route }.toSet() +
            getBottomNavItems(role).map { it.route }.toSet()
        if (route in allowedRoleRoutes) return true
        return when (role) {
            UserRole.ADMIN -> route in setOf("sa_notices", "adm_routine")
            UserRole.HEAD_TEACHER -> route == "adm_routine"
            UserRole.GUARDIAN -> route == "gua_children_routine"
            UserRole.STAFF -> route == "staff_calendar_only"
            else -> false
        }
    }
}
