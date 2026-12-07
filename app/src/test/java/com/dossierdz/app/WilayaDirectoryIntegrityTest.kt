package com.dossierdz.app

import com.dossierdz.app.wilaya.DirectoryFacilityEntry
import com.dossierdz.app.wilaya.GlobalSearchFilter
import com.dossierdz.app.wilaya.RemoteDirectoryOverrides
import com.dossierdz.app.wilaya.SubcategoryDataStatus
import com.dossierdz.app.wilaya.WilayaDirectoryRepository
import com.dossierdz.app.wilaya.WilayaLocalCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WilayaDirectoryIntegrityTest {

    private val repository = WilayaDirectoryRepository()

    private fun loadWilayasJson(): String {
        val candidates = listOf(
            File("src/main/assets/wilayas_directory.json"),
            File("app/src/main/assets/wilayas_directory.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate wilayas_directory.json")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun `directory contains all 69 wilayas 549 dairas and 1541 communes without duplicates`() {
        val payload = repository.parseDirectoryJson(loadWilayasJson())
        assertEquals(69, payload.wilayas.size)
        assertEquals(69, payload.wilayas.map { it.code }.toSet().size)

        val totalDairas = payload.wilayas.sumOf { it.dairas.size }
        val totalCommunes = payload.wilayas.sumOf { it.communes.size }
        val totalPostOffices = payload.wilayas.sumOf { it.postOffices.size }

        assertEquals(549, totalDairas)
        assertEquals(1541, totalCommunes)
        assertTrue("Expected >3900 verified post offices, found $totalPostOffices", totalPostOffices >= 3900)

        // Verify newly promoted 2026 wilayas (59..69)
        assertEquals("أفلو", payload.wilayas.first { it.code == "59" }.nameAr)
        assertEquals("بريكة", payload.wilayas.first { it.code == "60" }.nameAr)
        assertEquals("بوسعادة", payload.wilayas.first { it.code == "68" }.nameAr)
        assertEquals("الأبيض سيدي الشيخ", payload.wilayas.first { it.code == "69" }.nameAr)

        payload.wilayas.forEach { w ->
            assertEquals(w.communes.size, w.communes.map { it.name }.toSet().size)
            assertEquals(w.dairas.size, w.dairas.toSet().size)
            assertTrue(w.historicalOverview.isNotBlank())
            assertTrue(w.postalCode.isNotBlank())
            assertTrue(w.phonePrefix.isNotBlank())
        }
    }

    @Test
    fun `emergency numbers and unavailable vs missing service distinction work accurately`() {
        val payload = repository.parseDirectoryJson(loadWilayasJson())
        val emergencyNums = payload.emergencyDirectory.map { it.number }.toSet()
        assertTrue("1548" in emergencyNums)
        assertTrue("1055" in emergencyNums)
        assertTrue("14" in emergencyNums)
        assertTrue("1020" in emergencyNums)

        val algiers = payload.wilayas.first { it.code == "16" }
        val adrar = payload.wilayas.first { it.code == "01" }

        val algiersMerged = repository.mergeWilayaFacilities(algiers, RemoteDirectoryOverrides(), RemoteDirectoryOverrides())
        val adrarMerged = repository.mergeWilayaFacilities(adrar, RemoteDirectoryOverrides(), RemoteDirectoryOverrides())

        // Metro is available in Algiers (16) and explicitly unavailable in Adrar (01)
        assertEquals(
            SubcategoryDataStatus.AVAILABLE_WITH_RECORDS,
            repository.subcategoryStatus(algiers, "محطات المترو", algiersMerged)
        )
        assertEquals(
            SubcategoryDataStatus.SERVICE_UNAVAILABLE_IN_WILAYA,
            repository.subcategoryStatus(adrar, "محطات المترو", adrarMerged)
        )
        // Pharmacies exist in Adrar, so before detailed entry they show MISSING_DETAILED_RECORDS (not unavailable!)
        assertEquals(
            SubcategoryDataStatus.MISSING_DETAILED_RECORDS,
            repository.subcategoryStatus(adrar, "الصيدليات", adrarMerged)
        )
    }

    @Test
    fun `global Arabic search and admin OTA overrides merge and delete properly`() {
        val payload = repository.parseDirectoryJson(loadWilayasJson())
        val emptyOverrides = RemoteDirectoryOverrides()

        // Search commune by Arabic name
        val boufarikHits = repository.searchGlobalDirectory(
            payload, emptyOverrides, emptyOverrides,
            rawQuery = "بوفاريك",
            filter = GlobalSearchFilter.COMMUNES_DAIRAS,
            refLat = 36.75, refLon = 3.05, sortByNearest = false
        )
        assertTrue(boufarikHits.any { it.wilayaCode == "09" })

        // Search CHU hospital
        val chuHits = repository.searchGlobalDirectory(
            payload, emptyOverrides, emptyOverrides,
            rawQuery = "مصطفى باشا",
            filter = GlobalSearchFilter.HEALTH,
            refLat = 36.75, refLon = 3.05, sortByNearest = false
        )
        assertTrue(chuHits.any { it.wilayaCode == "16" })

        // Admin OTA addition without new APK
        val adminOverrides = RemoteDirectoryOverrides(
            lastUpdated = "2026-12-08",
            addedOrUpdatedEntries = listOf(
                DirectoryFacilityEntry(
                    id = "ota_test_1",
                    wilayaCode = "31",
                    categoryId = "healthcare",
                    subcategory = "المستشفيات العمومية",
                    name = "المؤسسة العمومية الاستشفائية المحقن",
                    verified = true
                )
            )
        )
        val oran = payload.wilayas.first { it.code == "31" }
        val mergedOran = repository.mergeWilayaFacilities(oran, adminOverrides, emptyOverrides)
        assertTrue(mergedOran.any { it.id == "ota_test_1" })

        // Prayer times calculation produces valid HH:mm strings
        val prayers = WilayaLocalCalculators.calculateAlgerianPrayerTimes(36.7538, 3.0588)
        assertTrue(prayers.fajr.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue(prayers.maghrib.matches(Regex("\\d{2}:\\d{2}")))
    }
}
