package com.example.security

import com.example.model.SchoolUserProfile
import com.example.model.UserRole

data class TeacherAssignmentContext(
    val className: String,
    val sectionName: String,
    val subjectName: String
)

object UdbhashPermissionEvaluator {

    fun isAdminOrHeadTeacher(profile: SchoolUserProfile?): Boolean {
        if (profile == null) return false
        val role = profile.resolvedRole
        return role == UserRole.SUPER_ADMIN || role == UserRole.SCHOOL_ADMIN ||
                profile.designation?.contains("প্রধান শিক্ষক", ignoreCase = true) == true ||
                profile.designation?.contains("Head Teacher", ignoreCase = true) == true
    }

    fun canManageStaffAndTeachers(profile: SchoolUserProfile?): Boolean {
        return isAdminOrHeadTeacher(profile)
    }

    fun canManageAcademicStructure(profile: SchoolUserProfile?): Boolean {
        return isAdminOrHeadTeacher(profile)
    }

    fun canEditClassStudentData(profile: SchoolUserProfile?, targetClassName: String, targetSection: String): Boolean {
        if (profile == null) return false
        if (isAdminOrHeadTeacher(profile)) return true
        if (profile.resolvedRole == UserRole.TEACHER) {
            val assigned = profile.resolvedAssignedClasses
            // Check if teacher is assigned to this class/section
            return assigned.any { it.contains(targetClassName, ignoreCase = true) }
        }
        return false
    }

    fun canEditSubjectGradeData(profile: SchoolUserProfile?, targetClassName: String, targetSubject: String): Boolean {
        if (profile == null) return false
        if (isAdminOrHeadTeacher(profile)) return true
        if (profile.resolvedRole == UserRole.TEACHER) {
            val assignedClasses = profile.resolvedAssignedClasses
            val assignedSubjects = profile.resolvedAssignedSubjects
            val classMatches = assignedClasses.isEmpty() || assignedClasses.any { targetClassName.contains(it, ignoreCase = true) }
            val subjectMatches = assignedSubjects.isEmpty() || assignedSubjects.any { targetSubject.contains(it, ignoreCase = true) }
            return classMatches && subjectMatches
        }
        return false
    }

    fun canPublishNotice(profile: SchoolUserProfile?, targetRoleScope: String): Boolean {
        if (profile == null) return false
        val role = profile.resolvedRole
        if (role == UserRole.SUPER_ADMIN || role == UserRole.SCHOOL_ADMIN) return true
        if (role == UserRole.TEACHER) {
            // Teachers can publish to class or subject
            return targetRoleScope.equals("STUDENT", ignoreCase = true) ||
                    targetRoleScope.equals("GUARDIAN", ignoreCase = true) ||
                    targetRoleScope.equals("CLASS", ignoreCase = true)
        }
        return false
    }

    fun canApproveLeave(profile: SchoolUserProfile?): Boolean {
        return isAdminOrHeadTeacher(profile)
    }

    fun canAccessAdminDashboard(profile: SchoolUserProfile?): Boolean {
        return isAdminOrHeadTeacher(profile)
    }

    fun canAccessTeacherDashboard(profile: SchoolUserProfile?): Boolean {
        if (profile == null) return false
        val role = profile.resolvedRole
        return role == UserRole.TEACHER || isAdminOrHeadTeacher(profile)
    }

    fun canAccessStudentDashboard(profile: SchoolUserProfile?): Boolean {
        if (profile == null) return false
        return profile.resolvedRole == UserRole.STUDENT
    }

    fun canAccessGuardianDashboard(profile: SchoolUserProfile?): Boolean {
        if (profile == null) return false
        return profile.resolvedRole == UserRole.GUARDIAN
    }
}
