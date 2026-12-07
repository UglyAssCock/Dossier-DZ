package com.dossierdz.app

import com.dossierdz.app.data.AlgerianDirectoryData
import com.dossierdz.app.data.AppLanguage
import com.dossierdz.app.data.DossierRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DossierSearchAndSchemaTest {

    private val repository = DossierRepository()

    private fun loadAssetsJson(): String {
        val candidates = listOf(
            File("src/main/assets/dossiers.json"),
            File("app/src/main/assets/dossiers.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate src/main/assets/dossiers.json")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun `dossiers json contains all 15 Algerian categories and 300+ procedures with valid schema`() {
        val catalog = repository.parseDossiersJson(loadAssetsJson())
        assertTrue("Expected 300+ dossiers, found ${catalog.dossiers.size}", catalog.dossiers.size >= 303)
        assertEquals(catalog.dossiers.size, catalog.dossiers.map { it.id }.toSet().size)

        val expectedCategoryIds = AlgerianDirectoryData.categories.map { it.id }.toSet()
        assertEquals(15, expectedCategoryIds.size)
        assertEquals(expectedCategoryIds, catalog.dossiers.map { it.categoryId }.toSet())

        catalog.dossiers.forEach { dossier ->
            AppLanguage.entries.forEach { lang ->
                assertTrue(dossier.title.get(lang).isNotBlank())
                assertTrue(dossier.category.get(lang).isNotBlank())
                assertTrue(dossier.processingTime.get(lang).isNotBlank())
                assertTrue(dossier.officialSourceName.get(lang).isNotBlank())
            }
            assertTrue(dossier.requiredDocuments.isNotEmpty())
            assertTrue(dossier.steps.isNotEmpty())
            assertTrue(dossier.estimatedFeesDzd >= 0)
            assertTrue(dossier.officialSourceUrl.startsWith("https://"))
        }
    }

    @Test
    fun `search matches Arabic French and English keywords across all 15 categories`() {
        val dossiers = repository.parseDossiersJson(loadAssetsJson()).dossiers

        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "شهاده الاقامه") }.any { it.id == "residence_certificate" })
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "passeport biometrique") }.any { it.id == "biometric_passport" })
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "AADL 3") }.any { it.id == "housing_aadl_3" })
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "منحة البطالة") }.any { it.id == "unemployment_grant_minha" })
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "المقاول الذاتي") }.any { it.id == "auto_entrepreneur_dossier" })
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "نموذج طلب خطي") }.any { it.id == "tpl_general_written_req" })
        assertFalse(dossiers.any { DossierRepository.matchesQuery(it, "zzzz_non_existent_999") })
    }

    @Test
    fun `official portals and 58 wilayas are complete`() {
        val urls = repository.getOfficialPortals().map { it.url }.toSet()
        assertTrue("https://dzds.dz" in urls)
        assertTrue("https://services.interieur.gov.dz" in urls)
        assertTrue("https://www.mfa.gov.dz" in urls)
        assertEquals(58, AlgerianDirectoryData.wilayas.size)
    }
}
