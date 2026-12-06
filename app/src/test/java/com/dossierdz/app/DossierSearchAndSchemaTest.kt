package com.dossierdz.app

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
    fun `dossiers json contains all 10 starter Algerian procedures with valid schema`() {
        val catalog = repository.parseDossiersJson(loadAssetsJson())
        assertEquals(10, catalog.dossiers.size)

        val expectedIds = setOf(
            "biometric_passport",
            "cnibe_national_id",
            "driving_license",
            "birth_certificate_12s",
            "marriage_dossier",
            "criminal_record",
            "tasdik_legalization",
            "residence_certificate",
            "university_enrollment",
            "cnas_chifa_card"
        )
        assertEquals(expectedIds, catalog.dossiers.map { it.id }.toSet())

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
    fun `search matches Arabic French and English keywords with normalization`() {
        val dossiers = repository.parseDossiersJson(loadAssetsJson()).dossiers

        // Arabic search (with normalized alef/teh marbuta)
        val residenceMatches = dossiers.filter { DossierRepository.matchesQuery(it, "بطاقه الاقامه") }
        assertTrue(residenceMatches.any { it.id == "residence_certificate" })

        // French search without accents
        val passportMatches = dossiers.filter { DossierRepository.matchesQuery(it, "passeport biometrique") }
        assertTrue(passportMatches.any { it.id == "biometric_passport" })

        // Specific Algerian codes (12S / 12خ / T@SDIK / CNAS)
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "12خ") }.any { it.id == "birth_certificate_12s" })
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "T@SDIK") }.any { it.id == "tasdik_legalization" })
        assertTrue(dossiers.filter { DossierRepository.matchesQuery(it, "Chifa") }.any { it.id == "cnas_chifa_card" })
        assertFalse(dossiers.any { DossierRepository.matchesQuery(it, "zzzz_non_existent_999") })
    }

    @Test
    fun `official portals include mandatory verified Algerian portals`() {
        val urls = repository.getOfficialPortals().map { it.url }.toSet()
        assertTrue("https://dzds.dz" in urls)
        assertTrue("https://services.interieur.gov.dz" in urls)
        assertTrue("https://www.mfa.gov.dz" in urls)
    }
}
