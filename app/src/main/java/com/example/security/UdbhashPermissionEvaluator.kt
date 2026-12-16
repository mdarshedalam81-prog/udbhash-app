package com.example.security

import com.example.model.AccountStatus
import com.example.model.SchoolUserProfile
import com.example.model.UserRole

enum class AppPermission {
    MANAGE_APP_SETTINGS,
    MANAGE_USER_ACCOUNTS,
    MANAGE_TEACHERS_AND_STAFF,
    MANAGE_STUDENTS_GUARDIANS,
    MANAGE_ACADEMIC_STRUCTURE,
    MANAGE_NOTICES,
    VIEW_AUDIT_LOGS,
    MANAGE_BACKUPS_AND_CONFIG,
    VIEW_FULL_SCHOOL_DASHBOARD,
    APPROVE_LEAVE_REQUESTS,
    APPROVE_EXAM_RESULTS,
    PUBLISH_FINAL_RESULTS,
    PUBLISH_OFFICIAL_NOTICES,
    APPROVE_ADMIN_REQUESTS,
    REVIEW_SCHOOL_AND_SMC_REPORTS,
    VIEW_ASSIGNED_CLASSES_STUDENTS,
    RECORD_CLASS_ATTENDANCE,
    MANAGE_CLASS_NOTICES,
    RECORD_STUDENT_BEHAVIOUR_PROGRESS,
    VIEW_CLASS_SUBJECT_PERFORMANCE,
    SUBMIT_CLASS_REPORTS,
    FORWARD_STUDENT_LEAVES,
    ENTER_SUBJECT_MARKS,
    MANAGE_HOMEWORK,
    MANAGE_LEARNING_MATERIALS,
    RECORD_SUBJECT_ATTENDANCE,
    SUBMIT_SUBJECT_REPORTS,
    VIEW_ASSIGNED_DUTIES,
    MANAGE_OFFICE_RECORDS,
    MANAGE_STUDENT_DOCUMENTS,
    RECORD_OWN_STAFF_ATTENDANCE,
    SUBMIT_STAFF_LEAVE,
    VIEW_OWN_SALARY,
    MANAGE_LIBRARY,
    VIEW_FEE_OPERATIONS,
    VIEW_SMC_OVERSIGHT,
    VIEW_SMC_REPORTS,
    VIEW_SMC_MEETINGS,
    SUBMIT_SMC_SUGGESTIONS,
    VIEW_LINKED_CHILDREN,
    VIEW_CHILD_ATTENDANCE,
    VIEW_CHILD_PUBLISHED_RESULTS,
    VIEW_CHILD_HOMEWORK,
    VIEW_PAY_CHILD_FEES,
    SUBMIT_CHILD_LEAVE,
    MESSAGE_INTERNAL_STAKEHOLDERS,
    VIEW_ROLE_NOTICES,
    VIEW_PUBLIC_SCHOOL_INFO,
    VIEW_PUBLIC_NOTICES,
    VIEW_PUBLIC_ACHIEVEMENTS,
    VIEW_PUBLIC_CALENDAR,
    SUBMIT_PUBLIC_FEEDBACK,
    VIEW_TEACHER_ASSIGNMENTS,
    MANAGE_TEACHER_ASSIGNMENTS,
    VIEW_TEACHER_CONTACT_INFO
}

data class TeacherAssignmentContext(
    val className: String,
    val sectionName: String,
    val subjectName: String
)

object UdbhashPermissionEvaluator {

    val ROLE_PERMISSIONS: Map<UserRole, Set<AppPermission>> = mapOf(
        UserRole.ADMIN to setOf(
            AppPermission.MANAGE_APP_SETTINGS,
            AppPermission.MANAGE_USER_ACCOUNTS,
            AppPermission.MANAGE_TEACHERS_AND_STAFF,
            AppPermission.MANAGE_STUDENTS_GUARDIANS,
            AppPermission.MANAGE_ACADEMIC_STRUCTURE,
            AppPermission.MANAGE_NOTICES,
            AppPermission.VIEW_AUDIT_LOGS,
            AppPermission.MANAGE_BACKUPS_AND_CONFIG,
            AppPermission.VIEW_FULL_SCHOOL_DASHBOARD,
            AppPermission.APPROVE_LEAVE_REQUESTS,
            AppPermission.APPROVE_EXAM_RESULTS,
            AppPermission.PUBLISH_FINAL_RESULTS,
            AppPermission.PUBLISH_OFFICIAL_NOTICES,
            AppPermission.APPROVE_ADMIN_REQUESTS,
            AppPermission.REVIEW_SCHOOL_AND_SMC_REPORTS,
            AppPermission.VIEW_ASSIGNED_CLASSES_STUDENTS,
            AppPermission.RECORD_CLASS_ATTENDANCE,
            AppPermission.MANAGE_CLASS_NOTICES,
            AppPermission.RECORD_STUDENT_BEHAVIOUR_PROGRESS,
            AppPermission.VIEW_CLASS_SUBJECT_PERFORMANCE,
            AppPermission.ENTER_SUBJECT_MARKS,
            AppPermission.MANAGE_HOMEWORK,
            AppPermission.MANAGE_LEARNING_MATERIALS,
            AppPermission.MANAGE_OFFICE_RECORDS,
            AppPermission.MANAGE_STUDENT_DOCUMENTS,
            AppPermission.MANAGE_LIBRARY,
            AppPermission.VIEW_FEE_OPERATIONS,
            AppPermission.VIEW_SMC_REPORTS,
            AppPermission.VIEW_SMC_MEETINGS,
            AppPermission.MESSAGE_INTERNAL_STAKEHOLDERS,
            AppPermission.VIEW_ROLE_NOTICES,
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS,
            AppPermission.MANAGE_TEACHER_ASSIGNMENTS,
            AppPermission.VIEW_TEACHER_CONTACT_INFO
        ),
        UserRole.HEAD_TEACHER to setOf(
            AppPermission.VIEW_FULL_SCHOOL_DASHBOARD,
            AppPermission.MANAGE_TEACHERS_AND_STAFF,
            AppPermission.MANAGE_STUDENTS_GUARDIANS,
            AppPermission.MANAGE_ACADEMIC_STRUCTURE,
            AppPermission.APPROVE_LEAVE_REQUESTS,
            AppPermission.APPROVE_EXAM_RESULTS,
            AppPermission.PUBLISH_FINAL_RESULTS,
            AppPermission.PUBLISH_OFFICIAL_NOTICES,
            AppPermission.MANAGE_NOTICES,
            AppPermission.APPROVE_ADMIN_REQUESTS,
            AppPermission.REVIEW_SCHOOL_AND_SMC_REPORTS,
            AppPermission.VIEW_ASSIGNED_CLASSES_STUDENTS,
            AppPermission.VIEW_CLASS_SUBJECT_PERFORMANCE,
            AppPermission.VIEW_FEE_OPERATIONS,
            AppPermission.VIEW_SMC_OVERSIGHT,
            AppPermission.VIEW_SMC_REPORTS,
            AppPermission.VIEW_SMC_MEETINGS,
            AppPermission.MESSAGE_INTERNAL_STAKEHOLDERS,
            AppPermission.VIEW_ROLE_NOTICES,
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS,
            AppPermission.VIEW_TEACHER_CONTACT_INFO
        ),
        UserRole.CLASS_TEACHER to setOf(
            AppPermission.VIEW_ASSIGNED_CLASSES_STUDENTS,
            AppPermission.RECORD_CLASS_ATTENDANCE,
            AppPermission.MANAGE_CLASS_NOTICES,
            AppPermission.RECORD_STUDENT_BEHAVIOUR_PROGRESS,
            AppPermission.VIEW_CLASS_SUBJECT_PERFORMANCE,
            AppPermission.SUBMIT_CLASS_REPORTS,
            AppPermission.FORWARD_STUDENT_LEAVES,
            AppPermission.MANAGE_HOMEWORK,
            AppPermission.MANAGE_LEARNING_MATERIALS,
            AppPermission.MESSAGE_INTERNAL_STAKEHOLDERS,
            AppPermission.VIEW_ROLE_NOTICES,
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS,
            AppPermission.VIEW_TEACHER_CONTACT_INFO
        ),
        UserRole.SUBJECT_TEACHER to setOf(
            AppPermission.VIEW_ASSIGNED_CLASSES_STUDENTS,
            AppPermission.ENTER_SUBJECT_MARKS,
            AppPermission.MANAGE_HOMEWORK,
            AppPermission.MANAGE_LEARNING_MATERIALS,
            AppPermission.RECORD_SUBJECT_ATTENDANCE,
            AppPermission.VIEW_CLASS_SUBJECT_PERFORMANCE,
            AppPermission.SUBMIT_SUBJECT_REPORTS,
            AppPermission.RECORD_STUDENT_BEHAVIOUR_PROGRESS,
            AppPermission.MESSAGE_INTERNAL_STAKEHOLDERS,
            AppPermission.VIEW_ROLE_NOTICES,
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS,
            AppPermission.VIEW_TEACHER_CONTACT_INFO
        ),
        UserRole.STAFF to setOf(
            AppPermission.VIEW_ASSIGNED_DUTIES,
            AppPermission.MANAGE_OFFICE_RECORDS,
            AppPermission.MANAGE_STUDENT_DOCUMENTS,
            AppPermission.RECORD_OWN_STAFF_ATTENDANCE,
            AppPermission.SUBMIT_STAFF_LEAVE,
            AppPermission.VIEW_OWN_SALARY,
            AppPermission.MANAGE_LIBRARY,
            AppPermission.VIEW_FEE_OPERATIONS,
            AppPermission.MESSAGE_INTERNAL_STAKEHOLDERS,
            AppPermission.VIEW_ROLE_NOTICES,
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS
        ),
        UserRole.SMC_MEMBER to setOf(
            AppPermission.VIEW_SMC_OVERSIGHT,
            AppPermission.VIEW_SMC_REPORTS,
            AppPermission.VIEW_SMC_MEETINGS,
            AppPermission.SUBMIT_SMC_SUGGESTIONS,
            AppPermission.MESSAGE_INTERNAL_STAKEHOLDERS,
            AppPermission.VIEW_ROLE_NOTICES,
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS
        ),
        UserRole.GUARDIAN to setOf(
            AppPermission.VIEW_LINKED_CHILDREN,
            AppPermission.VIEW_CHILD_ATTENDANCE,
            AppPermission.VIEW_CHILD_PUBLISHED_RESULTS,
            AppPermission.VIEW_CHILD_HOMEWORK,
            AppPermission.VIEW_PAY_CHILD_FEES,
            AppPermission.SUBMIT_CHILD_LEAVE,
            AppPermission.MESSAGE_INTERNAL_STAKEHOLDERS,
            AppPermission.VIEW_ROLE_NOTICES,
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS
        ),
        UserRole.EDUCATION_ENTHUSIAST to setOf(
            AppPermission.VIEW_PUBLIC_SCHOOL_INFO,
            AppPermission.VIEW_PUBLIC_NOTICES,
            AppPermission.VIEW_PUBLIC_ACHIEVEMENTS,
            AppPermission.VIEW_PUBLIC_CALENDAR,
            AppPermission.SUBMIT_PUBLIC_FEEDBACK,
            AppPermission.VIEW_TEACHER_ASSIGNMENTS
        )
    )

    fun permissionsForRole(role: UserRole): Set<AppPermission> =
        ROLE_PERMISSIONS[role].orEmpty()

    fun hasPermission(profile: SchoolUserProfile?, permission: AppPermission): Boolean {
        if (profile == null) return false
        if (!profile.isAccountActive) return false
        return permission in permissionsForRole(profile.resolvedRole)
    }

    fun isAdmin(profile: SchoolUserProfile?): Boolean =
        profile != null && profile.isAccountActive && profile.resolvedRole == UserRole.ADMIN

    fun isHeadTeacher(profile: SchoolUserProfile?): Boolean =
        profile != null && profile.isAccountActive && profile.resolvedRole == UserRole.HEAD_TEACHER

    fun isAdminOrHeadTeacher(profile: SchoolUserProfile?): Boolean =
        isAdmin(profile) || isHeadTeacher(profile)

    fun canManageAppSettings(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.MANAGE_APP_SETTINGS)

    fun canManageUserAccounts(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.MANAGE_USER_ACCOUNTS)

    fun canViewAuditLogs(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.VIEW_AUDIT_LOGS)

    fun canManageStaffAndTeachers(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.MANAGE_TEACHERS_AND_STAFF)

    fun canManageAcademicStructure(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.MANAGE_ACADEMIC_STRUCTURE)

    fun canManageTeacherAssignments(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.MANAGE_TEACHER_ASSIGNMENTS)

    fun canViewTeacherAssignments(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.VIEW_TEACHER_ASSIGNMENTS)

    fun canViewTeacherContactInfo(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.VIEW_TEACHER_CONTACT_INFO)

    fun canApproveLeave(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.APPROVE_LEAVE_REQUESTS)

    fun canApproveExamResults(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.APPROVE_EXAM_RESULTS)

    fun canPublishFinalResults(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.PUBLISH_FINAL_RESULTS)

    fun canReviewReports(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.REVIEW_SCHOOL_AND_SMC_REPORTS)

    fun canEditClassStudentData(
        profile: SchoolUserProfile?,
        targetClassName: String,
        targetSection: String
    ): Boolean {
        if (profile == null || !profile.isAccountActive) return false
        if (isAdminOrHeadTeacher(profile)) return true
        val role = profile.resolvedRole
        if (role != UserRole.CLASS_TEACHER && role != UserRole.SUBJECT_TEACHER) return false
        val assigned = profile.resolvedAssignedClasses
        if (assigned.isEmpty()) return false
        val combined = "$targetClassName $targetSection".trim()
        return assigned.any { cls ->
            targetClassName.contains(cls, ignoreCase = true) ||
                cls.contains(targetClassName, ignoreCase = true) ||
                combined.contains(cls, ignoreCase = true)
        }
    }

    fun canEditSubjectGradeData(
        profile: SchoolUserProfile?,
        targetClassName: String,
        targetSubject: String
    ): Boolean {
        if (profile == null || !profile.isAccountActive) return false
        if (isAdminOrHeadTeacher(profile)) return true
        if (profile.resolvedRole != UserRole.SUBJECT_TEACHER) return false
        val assignedClasses = profile.resolvedAssignedClasses
        val assignedSubjects = profile.resolvedAssignedSubjects
        if (assignedSubjects.isEmpty()) return false
        val classMatches = assignedClasses.isEmpty() || assignedClasses.any {
            targetClassName.contains(it, ignoreCase = true) || it.contains(targetClassName, ignoreCase = true)
        }
        val subjectMatches = assignedSubjects.any {
            targetSubject.contains(it, ignoreCase = true) || it.contains(targetSubject, ignoreCase = true)
        }
        return classMatches && subjectMatches
    }

    fun canPublishNotice(profile: SchoolUserProfile?, targetRoleScope: String): Boolean {
        if (profile == null || !profile.isAccountActive) return false
        return when (profile.resolvedRole) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> true
            UserRole.CLASS_TEACHER -> targetRoleScope.equals("CLASS", ignoreCase = true) ||
                targetRoleScope.equals("GUARDIAN", ignoreCase = true) ||
                targetRoleScope.equals("CLASS_TEACHER", ignoreCase = true)
            else -> false
        }
    }

    fun canForwardStudentLeaves(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.FORWARD_STUDENT_LEAVES) || canApproveLeave(profile)

    fun canSubmitClassReport(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.SUBMIT_CLASS_REPORTS)

    fun canSubmitSubjectReport(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.SUBMIT_SUBJECT_REPORTS)

    fun canAccessSmcOversight(profile: SchoolUserProfile?): Boolean =
        hasPermission(profile, AppPermission.VIEW_SMC_OVERSIGHT)

    fun canAccessAdminDashboard(profile: SchoolUserProfile?): Boolean =
        isAdmin(profile)

    fun canAccessHeadTeacherDashboard(profile: SchoolUserProfile?): Boolean =
        isHeadTeacher(profile)

    fun canAccessClassTeacherDashboard(profile: SchoolUserProfile?): Boolean =
        profile != null && profile.isAccountActive &&
            (profile.resolvedRole == UserRole.CLASS_TEACHER || isAdminOrHeadTeacher(profile))

    fun canAccessSubjectTeacherDashboard(profile: SchoolUserProfile?): Boolean =
        profile != null && profile.isAccountActive &&
            (profile.resolvedRole == UserRole.SUBJECT_TEACHER || isAdminOrHeadTeacher(profile))

    fun canAccessTeacherDashboard(profile: SchoolUserProfile?): Boolean =
        canAccessClassTeacherDashboard(profile) || canAccessSubjectTeacherDashboard(profile)

    fun canAccessStaffDashboard(profile: SchoolUserProfile?): Boolean =
        profile != null && profile.isAccountActive && profile.resolvedRole == UserRole.STAFF

    fun canAccessGuardianDashboard(profile: SchoolUserProfile?): Boolean =
        profile != null && profile.isAccountActive && profile.resolvedRole == UserRole.GUARDIAN

    fun canAccessPublicEnthusiastDashboard(profile: SchoolUserProfile?): Boolean =
        profile != null && profile.resolvedRole == UserRole.EDUCATION_ENTHUSIAST &&
            profile.resolvedStatus != AccountStatus.REJECTED &&
            profile.resolvedStatus != AccountStatus.SUSPENDED
}
