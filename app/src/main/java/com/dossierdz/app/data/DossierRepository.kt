package com.dossierdz.app.data

import android.content.Context
import kotlinx.serialization.json.Json
import java.text.Normalizer

class DossierRepository(private val context: Context? = null) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun loadDossiersFromAssets(): List<Dossier> {
        val appContext = requireNotNull(context) { "Context is required to read assets/dossiers.json" }
        val rawJson = appContext.assets.open(ASSETS_FILE_NAME).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return parseDossiersJson(rawJson).dossiers
    }

    fun parseDossiersJson(rawJson: String): DossierCatalog {
        return json.decodeFromString<DossierCatalog>(rawJson)
    }

    fun getOfficialPortals(): List<OfficialPortal> = listOf(
        OfficialPortal(
            id = "dzds",
            title = LocalizedText(
                ar = "البوابة الوطنية للخدمات الرقمية (بوابة الجزائر الرقمية)",
                fr = "Portail National des Services Numériques (Bawabatic / DZDS)",
                en = "National Digital Services Portal (DZDS)"
            ),
            authority = LocalizedText(
                ar = "المحافظة السامية للرقمنة",
                fr = "Haut-Commissariat à la Numérisation",
                en = "High Commission for Digitalization"
            ),
            description = LocalizedText(
                ar = "الدليل الرسمي الموحد لمختلف المنصات والخدمات العمومية الرقمية الموجهة للمواطن في الجزائر.",
                fr = "Annuaire officiel unifié des plateformes et téléservices publics algériens destinés aux citoyens.",
                en = "Unified official directory of Algerian government digital platforms and citizen e-services."
            ),
            url = "https://dzds.dz",
            isPrimary = true
        ),
        OfficialPortal(
            id = "interieur",
            title = LocalizedText(
                ar = "بوابة الخدمات الإلكترونية لوزارة الداخلية والحالة المدنية",
                fr = "Services du Ministère de l'Intérieur & État Civil",
                en = "Ministry of Interior & Civil Status E-Services"
            ),
            authority = LocalizedText(
                ar = "وزارة الداخلية والجماعات المحلية والتهيئة العمرانية",
                fr = "Ministère de l'Intérieur, des Collectivités Locales et de l'Aménagement du Territoire",
                en = "Ministry of Interior, Local Authorities and National Planning"
            ),
            description = LocalizedText(
                ar = "استخراج وثائق الحالة المدنية (الميلاد، الزواج، 12خ)، طلب بطاقة التعريف البيومترية CNIBE ومتابعة جواز السفر.",
                fr = "Actes d'état civil en ligne (naissance, mariage, 12S), demande de CNIBE et suivi du passeport biométrique.",
                en = "Online civil status certificates (birth, marriage, 12S), CNIBE ID request, and biometric passport tracking."
            ),
            url = "https://services.interieur.gov.dz",
            isPrimary = true
        ),
        OfficialPortal(
            id = "mfa_tasdik",
            title = LocalizedText(
                ar = "وزارة الشؤون الخارجية - التصديق القنصلي (T@SDIK)",
                fr = "Ministère des Affaires Étrangères & Service T@SDIK",
                en = "Ministry of Foreign Affairs & T@SDIK Legalization"
            ),
            authority = LocalizedText(
                ar = "وزارة الشؤون الخارجية والجالية الوطنية بالخارج",
                fr = "Ministère des Affaires Étrangères et de la Communauté Nationale à l'Étranger",
                en = "Ministry of Foreign Affairs and National Community Abroad"
            ),
            description = LocalizedText(
                ar = "إجراءات تصديق الوثائق الإدارية الموجهة للخارج (T@SDIK) والخدمات القنصلية وشهادة 12خ للمولودين بالخارج.",
                fr = "Légalisation des documents publics destinés à l'étranger (T@SDIK) et services consulaires (12S né à l'étranger).",
                en = "Document legalization for international use (T@SDIK), consular services, and 12S for citizens born abroad."
            ),
            url = "https://www.mfa.gov.dz",
            isPrimary = true
        ),
        OfficialPortal(
            id = "mjustice",
            title = LocalizedText(
                ar = "الشباك الإلكتروني لوزارة العدل",
                fr = "Guichet Électronique du Ministère de la Justice",
                en = "Ministry of Justice National E-Counter"
            ),
            authority = LocalizedText(
                ar = "وزارة العدل",
                fr = "Ministère de la Justice",
                en = "Ministry of Justice"
            ),
            description = LocalizedText(
                ar = "استخراج صحيفة السوابق العدلية (القسيمة رقم 3) وشهادة الجنسية الجزائرية إلكترونياً برمز التحقق QR.",
                fr = "Téléchargement en ligne du Casier Judiciaire (Bulletin n°3) et du Certificat de Nationalité signés numériquement.",
                en = "Download digitally signed Criminal Record (Bulletin n°3) and Nationality Certificates online."
            ),
            url = "https://www.mjustice.dz",
            isPrimary = false
        ),
        OfficialPortal(
            id = "progres_mesrs",
            title = LocalizedText(
                ar = "أرضية PROGRES للتسجيلات الجامعية",
                fr = "Plateforme PROGRES - Enseignement Supérieur",
                en = "PROGRES University Enrollment Platform"
            ),
            authority = LocalizedText(
                ar = "وزارة التعليم العالي والبحث العلمي",
                fr = "Ministère de l'Enseignement Supérieur et de la Recherche Scientifique",
                en = "Ministry of Higher Education and Scientific Research"
            ),
            description = LocalizedText(
                ar = "التوجيه والتسجيل الجامعي الأولي والنهائي، دفع الرسوم والخدمات الجامعية (الإيواء والنقل والمنحة).",
                fr = "Orientation des bacheliers, inscription universitaire définitive, paiement des droits et œuvres universitaires.",
                en = "Baccalaureate orientation, final university registration, fee payment, and student housing/transport services."
            ),
            url = "https://progres.mesrs.dz",
            isPrimary = false
        ),
        OfficialPortal(
            id = "cnas_elhanaa",
            title = LocalizedText(
                ar = "فضاء الهناء (CNAS - بطاقة الشفاء)",
                fr = "Espace El Hanaa (CNAS - Carte Chifa)",
                en = "CNAS El Hanaa Citizen Space (Chifa Card)"
            ),
            authority = LocalizedText(
                ar = "الصندوق الوطني للتأمينات الاجتماعية للعمال الأجراء",
                fr = "Caisse Nationale des Assurances Sociales des Travailleurs Salariés",
                en = "National Social Insurance Fund for Salaried Workers"
            ),
            description = LocalizedText(
                ar = "طلب بطاقة الشفاء عن بعد، استخراج شهادة الانتساب ومتابعة تعويضات الأداءات الصحية.",
                fr = "Demande de carte Chifa à distance, attestation d'affiliation et suivi des remboursements médicaux.",
                en = "Remote Chifa card application, affiliation certificates, and medical reimbursement tracking."
            ),
            url = "https://elhanaa.cnas.dz",
            isPrimary = false
        )
    )

    companion object {
        const val ASSETS_FILE_NAME = "dossiers.json"

        fun matchesQuery(dossier: Dossier, rawQuery: String): Boolean {
            val normalizedQuery = normalizeForSearch(rawQuery)
            if (normalizedQuery.isBlank()) return true

            val tokens = normalizedQuery.split(" ").filter { it.isNotBlank() }
            if (tokens.isEmpty()) return true

            val searchableCorpus = buildString {
                append(dossier.id).append(' ')
                dossier.title.allValues().forEach { append(it).append(' ') }
                dossier.category.allValues().forEach { append(it).append(' ') }
                dossier.summary.allValues().forEach { append(it).append(' ') }
                dossier.officialSourceName.allValues().forEach { append(it).append(' ') }
                dossier.keywords.forEach { append(it).append(' ') }
                dossier.requiredDocuments.forEach { doc ->
                    doc.allValues().forEach { append(it).append(' ') }
                }
            }.let(::normalizeForSearch)

            return tokens.all { token -> searchableCorpus.contains(token) }
        }

        fun normalizeForSearch(input: String): String {
            if (input.isBlank()) return ""
            // Strip Latin accents/diacritics (e.g., é -> e, à -> a, ç -> c)
            val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            val withoutMarks = decomposed.replace(Regex("\\p{Mn}+"), "")

            // Normalize common Arabic character variants (alef hamza, teh marbuta, alef maqsura, tatweel)
            return buildString(withoutMarks.length) {
                for (ch in withoutMarks) {
                    when (ch) {
                        'أ', 'إ', 'آ', 'ٱ' -> append('ا')
                        'ة' -> append('ه')
                        'ى' -> append('ي')
                        'ؤ' -> append('و')
                        'ئ' -> append('ي')
                        '\u0640' -> Unit // skip Arabic tatweel
                        else -> append(ch)
                    }
                }
            }.replace(Regex("\\s+"), " ").trim()
        }
    }
}
