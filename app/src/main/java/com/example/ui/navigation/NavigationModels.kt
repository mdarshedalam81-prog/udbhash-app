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
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.model.UserRole

data class NavItem(
    val route: String,
    @StringRes val titleRes: Int,
    val titleEn: String,
    val icon: ImageVector,
    val testTag: String
)

object UdbhashNavigationRegistry {

    // Common Nav Items
    val DASHBOARD = NavItem("dashboard", R.string.nav_dashboard, "Dashboard", Icons.Rounded.Dashboard, "nav_item_dashboard")
    val PROFILE = NavItem("profile", R.string.nav_profile, "Profile", Icons.Rounded.Person, "nav_item_profile")
    val NOTIFICATIONS = NavItem("notifications", R.string.nav_notifications, "Notifications", Icons.Rounded.Notifications, "nav_item_notifications")
    val MESSAGES = NavItem("messages", R.string.nav_messages, "Messages", Icons.Rounded.Chat, "nav_item_messages")
    val HELP_SUPPORT = NavItem("help_support", R.string.nav_help, "Help & Support", Icons.AutoMirrored.Rounded.Help, "nav_item_help_support")
    val SETTINGS = NavItem("settings", R.string.nav_settings, "Settings", Icons.Rounded.Settings, "nav_item_settings")
    val LOGOUT = NavItem("logout", R.string.nav_logout, "Logout", Icons.AutoMirrored.Rounded.Logout, "nav_item_logout")

    // Super Admin Items
    val SA_SCHOOL_MGMT = NavItem("sa_schools", R.string.nav_sa_school_mgmt, "School Management", Icons.Rounded.Apartment, "nav_item_sa_schools")
    val SA_ADMINS = NavItem("sa_admins", R.string.nav_sa_admins, "School Administrators", Icons.Rounded.AdminPanelSettings, "nav_item_sa_admins")
    val SA_SYSTEM_OVERVIEW = NavItem("sa_system", R.string.nav_sa_system_overview, "System Overview", Icons.Rounded.Dns, "nav_item_sa_system")
    val SA_GLOBAL_REPORTS = NavItem("sa_reports", R.string.nav_sa_global_reports, "Global Reports", Icons.Rounded.Assessment, "nav_item_sa_reports")
    val SA_SYSTEM_SETTINGS = NavItem("sa_settings", R.string.nav_sa_system_settings, "System Settings", Icons.Rounded.SettingsSuggest, "nav_item_sa_settings")

    // School Admin Items
    val ADM_STUDENTS = NavItem("adm_students", R.string.nav_adm_students, "Students", Icons.Rounded.School, "nav_item_adm_students")
    val ADM_TEACHERS = NavItem("adm_teachers", R.string.nav_adm_teachers, "Teachers", Icons.Rounded.Badge, "nav_item_adm_teachers")
    val ADM_STAFF = NavItem("adm_staff", R.string.nav_adm_staff, "Staff", Icons.Rounded.Groups, "nav_item_adm_staff")
    val ADM_ADMISSIONS = NavItem("adm_admissions", R.string.nav_adm_admissions, "Admissions", Icons.Rounded.HowToReg, "nav_item_adm_admissions")
    val ADM_CLASSES = NavItem("adm_classes", R.string.nav_adm_classes, "Classes & Sections", Icons.Rounded.Class, "nav_item_adm_classes")
    val ADM_ATTENDANCE = NavItem("adm_attendance", R.string.nav_adm_attendance, "Attendance", Icons.Rounded.EventAvailable, "nav_item_adm_attendance")
    val ADM_EXAMS = NavItem("adm_exams", R.string.nav_adm_exams, "Exams & Results", Icons.AutoMirrored.Rounded.FactCheck, "nav_item_adm_exams")
    val ADM_FEES = NavItem("adm_fees", R.string.nav_adm_fees, "Fees & Payments", Icons.Rounded.AccountBalanceWallet, "nav_item_adm_fees")
    val ADM_LIBRARY = NavItem("adm_library", R.string.nav_library, "Digital Library", Icons.AutoMirrored.Rounded.MenuBook, "nav_item_adm_library")
    val ADM_AI_HUB = NavItem("adm_ai_hub", R.string.nav_ai_hub, "AI Chatbot & Learning", Icons.Rounded.SmartToy, "nav_item_adm_ai_hub")
    val ADM_NOTICES = NavItem("adm_notices", R.string.nav_adm_notices, "Notices", Icons.Rounded.Campaign, "nav_item_adm_notices")
    val ADM_REPORTS = NavItem("adm_reports", R.string.nav_adm_reports, "Reports", Icons.Rounded.BarChart, "nav_item_adm_reports")

    // Teacher Items
    val TEA_CLASSES = NavItem("tea_classes", R.string.nav_tea_classes, "My Classes", Icons.Rounded.Class, "nav_item_tea_classes")
    val TEA_ROUTINE = NavItem("tea_routine", R.string.nav_tea_routine, "Class Routine", Icons.Rounded.Schedule, "nav_item_tea_routine")
    val TEA_ATTENDANCE = NavItem("tea_attendance", R.string.nav_tea_attendance, "Student Attendance", Icons.AutoMirrored.Rounded.FactCheck, "nav_item_tea_attendance")
    val TEA_HOMEWORK = NavItem("tea_homework", R.string.nav_tea_homework, "Homework", Icons.AutoMirrored.Rounded.Assignment, "nav_item_tea_homework")
    val TEA_EXAMS = NavItem("tea_exams", R.string.nav_tea_exams, "Exams & Marks", Icons.Rounded.Grade, "nav_item_tea_exams")
    val TEA_MATERIALS = NavItem("tea_materials", R.string.nav_tea_materials, "Study Materials", Icons.AutoMirrored.Rounded.MenuBook, "nav_item_tea_materials")
    val TEA_NOTICES = NavItem("tea_notices", R.string.nav_tea_notices, "Notices", Icons.Rounded.Notifications, "nav_item_tea_notices")

    // Student Items
    val STU_ROUTINE = NavItem("stu_routine", R.string.nav_stu_routine, "My Routine", Icons.Rounded.Schedule, "nav_item_stu_routine")
    val STU_ATTENDANCE = NavItem("stu_attendance", R.string.nav_stu_attendance, "My Attendance", Icons.Rounded.EventAvailable, "nav_item_stu_attendance")
    val STU_RESULTS = NavItem("stu_results", R.string.nav_stu_results, "My Results", Icons.Rounded.Grade, "nav_item_stu_results")
    val STU_HOMEWORK = NavItem("stu_homework", R.string.nav_stu_homework, "Homework", Icons.AutoMirrored.Rounded.Assignment, "nav_item_stu_homework")
    val STU_MATERIALS = NavItem("stu_materials", R.string.nav_stu_materials, "Study Materials", Icons.AutoMirrored.Rounded.MenuBook, "nav_item_stu_materials")
    val STU_NOTICES = NavItem("stu_notices", R.string.nav_stu_notices, "Notices", Icons.Rounded.Notifications, "nav_item_stu_notices")
    val STU_CALENDAR = NavItem("stu_calendar", R.string.nav_stu_calendar, "School Calendar", Icons.Rounded.CalendarMonth, "nav_item_stu_calendar")
    val STU_FEES = NavItem("stu_fees", R.string.nav_gua_fees, "Fees & Payments", Icons.Rounded.Payment, "nav_item_stu_fees")

    // Guardian Items
    val GUA_CHILDREN = NavItem("gua_children", R.string.nav_gua_children, "My Children", Icons.Rounded.FamilyRestroom, "nav_item_gua_children")
    val GUA_HOMEWORK = NavItem("gua_homework", R.string.nav_gua_homework, "Homework & Learning", Icons.AutoMirrored.Rounded.Assignment, "nav_item_gua_homework")
    val GUA_ATTENDANCE = NavItem("gua_attendance", R.string.nav_gua_attendance, "Attendance", Icons.Rounded.EventAvailable, "nav_item_gua_attendance")
    val GUA_RESULTS = NavItem("gua_results", R.string.nav_gua_results, "Academic Results", Icons.Rounded.Grade, "nav_item_gua_results")
    val GUA_FEES = NavItem("gua_fees", R.string.nav_gua_fees, "Fees & Payments", Icons.Rounded.Payment, "nav_item_gua_fees")
    val GUA_TEACHERS = NavItem("gua_teachers", R.string.nav_gua_teachers, "Teacher Communication", Icons.Rounded.Chat, "nav_item_gua_teachers")
    val GUA_NOTICES = NavItem("gua_notices", R.string.nav_gua_notices, "Notices", Icons.Rounded.Campaign, "nav_item_gua_notices")

    // Staff Items
    val STF_DUTIES = NavItem("stf_duties", R.string.nav_stf_duties, "My Duties", Icons.AutoMirrored.Rounded.FactCheck, "nav_item_stf_duties")
    val STF_ATTENDANCE = NavItem("stf_attendance", R.string.nav_stf_attendance, "Staff Attendance", Icons.Rounded.EventAvailable, "nav_item_stf_attendance")
    val STF_LEAVE = NavItem("stf_leave", R.string.nav_stf_leave, "Leave Application", Icons.Rounded.EventBusy, "nav_item_stf_leave")
    val STF_SALARY = NavItem("stf_salary", R.string.nav_stf_salary, "Salary Information", Icons.Rounded.AccountBalance, "nav_item_stf_salary")
    val STF_NOTICES = NavItem("stf_notices", R.string.nav_stf_notices, "Staff Notices", Icons.Rounded.Campaign, "nav_item_stf_notices")
    val STF_SCHEDULE = NavItem("stf_schedule", R.string.nav_stf_schedule, "Work Schedule", Icons.Rounded.Schedule, "nav_item_stf_schedule")

    fun getRoleSpecificDrawerItems(role: UserRole): List<NavItem> = when (role) {
        UserRole.SUPER_ADMIN -> listOf(
            SA_SCHOOL_MGMT,
            SA_ADMINS,
            SA_SYSTEM_OVERVIEW,
            ADM_AI_HUB,
            SA_GLOBAL_REPORTS,
            SA_SYSTEM_SETTINGS
        )
        UserRole.SCHOOL_ADMIN -> listOf(
            ADM_STUDENTS,
            ADM_TEACHERS,
            ADM_STAFF,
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
        UserRole.TEACHER -> listOf(
            TEA_CLASSES,
            TEA_ROUTINE,
            TEA_ATTENDANCE,
            TEA_HOMEWORK,
            TEA_EXAMS,
            TEA_MATERIALS,
            ADM_LIBRARY,
            ADM_AI_HUB,
            TEA_NOTICES
        )
        UserRole.STUDENT -> listOf(
            STU_ROUTINE,
            STU_ATTENDANCE,
            STU_RESULTS,
            STU_HOMEWORK,
            STU_MATERIALS,
            STU_FEES,
            ADM_LIBRARY,
            ADM_AI_HUB,
            STU_NOTICES,
            STU_CALENDAR
        )
        UserRole.GUARDIAN -> listOf(
            GUA_CHILDREN,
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
            STF_ATTENDANCE,
            STF_LEAVE,
            STF_SALARY,
            ADM_LIBRARY,
            ADM_AI_HUB,
            STF_NOTICES,
            STF_SCHEDULE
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
        UserRole.SUPER_ADMIN -> listOf(
            DASHBOARD,
            SA_SCHOOL_MGMT,
            SA_ADMINS,
            SA_GLOBAL_REPORTS,
            PROFILE
        )
        UserRole.SCHOOL_ADMIN -> listOf(
            DASHBOARD,
            ADM_STUDENTS,
            ADM_STAFF,
            ADM_FEES,
            PROFILE
        )
        UserRole.TEACHER -> listOf(
            DASHBOARD,
            TEA_ROUTINE,
            TEA_ATTENDANCE,
            TEA_HOMEWORK,
            PROFILE
        )
        UserRole.STUDENT -> listOf(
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
    }
}
