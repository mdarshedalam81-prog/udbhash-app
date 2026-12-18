package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.InMemorySmcMemberRepository
import com.example.data.ProfilePhotoStorageHelper
import com.example.data.UnconfiguredStaffManagementRepository
import com.example.data.UnconfiguredTeacherRepository
import com.example.model.SmcMemberRecord
import com.example.ui.smc.SmcMemberViewModel
import com.example.ui.staff.StaffManagementViewModel
import com.example.ui.teacher.TeacherManagementViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MemberPhotoAndSmcUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `SmcMemberRecord serialization omits blank photo on create and clears on update`() {
        val fresh = SmcMemberRecord(
            memberCode = "SMC-2026-101",
            fullName = "আলহাজ্ব করিম উদ্দিন",
            photoUrl = "   ",
            designation = "সভাপতি",
            committeeCategory = "executive",
            mobileNumber = "01711223344",
            termPeriod = "২০২৫ - ২০২৭",
            occupationOrDetails = "শিক্ষানুরাগী"
        )
        val createMap = fresh.toCreateMap()
        assertTrue(!createMap.containsKey("photoUrl"))
        assertEquals("EXECUTIVE", createMap["committeeCategory"])
        assertEquals("ACTIVE", createMap["memberStatus"])

        val cleared = fresh.copy(photoUrl = null)
        val updateMap = cleared.toUpdateMap()
        assertEquals("", updateMap["photoUrl"])
        assertEquals("President (Chairman)", fresh.localizedDesignation(false))
        assertEquals("Executive Board", fresh.localizedCategory(false))
    }

    @Test
    fun `SmcMemberViewModel supports add edit delete and inline photo removal`() = runTest(testDispatcher) {
        val repo = InMemorySmcMemberRepository()
        val vm = SmcMemberViewModel(repo)
        advanceUntilIdle()

        val initialCount = vm.members.value.size
        assertTrue(initialCount >= 1)

        var addedCalled = false
        val fakeDataUrl = "data:image/webp;base64,UklGRh4AAABXRUJQVlA4TBEAAAAvAAAAAAfQ"
        vm.addSmcMember(
            fullName = "মোঃ সাখাওয়াত হোসেন",
            designation = "অভিভাবক প্রতিনিধি",
            committeeCategory = "GUARDIAN_REP",
            mobileNumber = "01811223344",
            termPeriod = "২০২৫ - ২০২৭",
            occupationOrDetails = "ব্যবসায়ী",
            photoUrl = fakeDataUrl,
            onSuccess = { addedCalled = true }
        )
        advanceUntilIdle()

        assertTrue(addedCalled)
        assertEquals(initialCount + 1, vm.members.value.size)
        val added = vm.members.value.first { it.fullName == "মোঃ সাখাওয়াত হোসেন" }
        assertEquals(fakeDataUrl, added.photoUrl)

        vm.removeSmcPhoto(added.id)
        advanceUntilIdle()
        val afterPhotoDelete = vm.members.value.first { it.id == added.id }
        assertNull(afterPhotoDelete.photoUrl)

        vm.updateSmcMember(
            existing = afterPhotoDelete,
            fullName = "মোঃ সাখাওয়াত হোসেন (আপডেট)",
            designation = "সহ-সভাপতি",
            committeeCategory = "EXECUTIVE",
            mobileNumber = "01811223344",
            termPeriod = "২০২৫ - ২০২৮",
            occupationOrDetails = "সমাজসেবক",
            photoUrl = fakeDataUrl
        )
        advanceUntilIdle()
        val updated = vm.members.value.first { it.id == added.id }
        assertEquals("মোঃ সাখাওয়াত হোসেন (আপডেট)", updated.fullName)
        assertEquals("সহ-সভাপতি", updated.designation)
        assertEquals(fakeDataUrl, updated.photoUrl)

        vm.deleteSmcMember(added.id)
        advanceUntilIdle()
        assertEquals(initialCount, vm.members.value.size)
    }

    @Test
    fun `Teacher and Staff ViewModels support adding with gallery photo and removing photo`() = runTest(testDispatcher) {
        val teacherVm = TeacherManagementViewModel(UnconfiguredTeacherRepository())
        val staffVm = StaffManagementViewModel(UnconfiguredStaffManagementRepository())
        advanceUntilIdle()

        val samplePhoto = "data:image/webp;base64,UklGRh4AAABXRUJQVlA4TBEAAAAvAAAAAAfQ"
        teacherVm.addTeacher(
            fullName = "নাসরিন আক্তার",
            designation = "সহকারী শিক্ষক",
            qualifications = "M.Sc",
            subjectSpecialization = "গণিত",
            mobileNumber = "01799887766",
            joiningDate = "01-01-2026",
            assignedClasses = "শ্রেণি ৮",
            salaryAmount = 40000.0,
            photoUrl = samplePhoto,
            onSuccess = {}
        )
        staffVm.addStaff(
            fullName = "রহিম মিয়া",
            staffCategory = "IT_SUPPORT",
            designation = "আইটি সাপোর্ট",
            department = "প্রশাসন শাখা",
            mobileNumber = "01611223344",
            joiningDate = "01-01-2026",
            assignedDuty = "ল্যাব রক্ষণাবেক্ষণ",
            salaryAmount = 26000.0,
            photoUrl = samplePhoto,
            onSuccess = {}
        )
        advanceUntilIdle()

        val createdTeacher = teacherVm.teachers.value.first { it.fullName == "নাসরিন আক্তার" }
        assertEquals(samplePhoto, createdTeacher.photoUrl)
        teacherVm.removeTeacherPhoto(createdTeacher.id)
        advanceUntilIdle()
        assertNull(teacherVm.teachers.value.first { it.id == createdTeacher.id }.photoUrl)

        val createdStaff = staffVm.staffList.value.first { it.fullName == "রহিম মিয়া" }
        assertEquals(samplePhoto, createdStaff.photoUrl)
        staffVm.removeStaffPhoto(createdStaff.id)
        advanceUntilIdle()
        assertNull(staffVm.staffList.value.first { it.id == createdStaff.id }.photoUrl)
    }

    @Test
    fun `ProfilePhotoStorageHelper compresses picked image into compact WebP data url`() = runTest(testDispatcher) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val helper = ProfilePhotoStorageHelper(context)

        assertEquals("image/jpeg", ProfilePhotoStorageHelper.normalizeAllowedMimeType("IMAGE/JPG"))
        assertNull(ProfilePhotoStorageHelper.normalizeAllowedMimeType("application/pdf"))

        val tempFile = File(context.cacheDir, "sample_avatar_test.png")
        val bmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.BLUE)
        }
        FileOutputStream(tempFile).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bmp.recycle()

        val result = helper.uploadSmcMemberPhoto("smc_01", Uri.fromFile(tempFile))
        assertTrue("Expected compression success: ${result.exceptionOrNull()}", result.isSuccess)
        val encoded = result.getOrNull()
        assertNotNull(encoded)
        assertTrue(encoded!!.startsWith("data:image/webp;base64,"))
        assertTrue(encoded.length <= ProfilePhotoStorageHelper.MAX_ENCODED_DATA_URL_CHARS)

        val invalidIdResult = helper.uploadTeacherPhoto("bad/id", Uri.fromFile(tempFile))
        assertTrue(invalidIdResult.isFailure)
        tempFile.delete()
    }
}
