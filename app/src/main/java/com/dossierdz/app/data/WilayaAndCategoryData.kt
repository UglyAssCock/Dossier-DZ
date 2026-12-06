package com.dossierdz.app.data

enum class ArtworkKind {
    PASSPORT,
    ID_CARD,
    HOUSE,
    BRIEFCASE,
    JUSTICE_SCALES,
    GRADUATION_CAP,
    CAR,
    CALCULATOR,
    FAMILY,
    HEART_HEALTH,
    MINISTRY_BUILDING,
    DIGITAL_GLOBE
}

data class CategoryTile(
    val id: String,
    val title: LocalizedText,
    val artwork: ArtworkKind,
    val matchingDossierIds: Set<String>,
    val opensPortals: Boolean = false
)

data class Wilaya(
    val code: String,
    val nameAr: String,
    val nameFr: String
) {
    fun displayName(language: AppLanguage): String = when (language) {
        AppLanguage.AR -> "$code - $nameAr"
        AppLanguage.FR, AppLanguage.EN -> "$code - $nameFr"
    }
}

object AlgerianDirectoryData {

    fun artworkForDossier(dossierId: String): ArtworkKind = when (dossierId) {
        "biometric_passport" -> ArtworkKind.PASSPORT
        "cnibe_national_id" -> ArtworkKind.ID_CARD
        "driving_license" -> ArtworkKind.CAR
        "birth_certificate_12s" -> ArtworkKind.FAMILY
        "marriage_dossier" -> ArtworkKind.FAMILY
        "criminal_record" -> ArtworkKind.JUSTICE_SCALES
        "tasdik_legalization" -> ArtworkKind.MINISTRY_BUILDING
        "residence_certificate" -> ArtworkKind.HOUSE
        "university_enrollment" -> ArtworkKind.GRADUATION_CAP
        "cnas_chifa_card" -> ArtworkKind.HEART_HEALTH
        else -> ArtworkKind.PASSPORT
    }

    // Exact 12 categories from the الأقسام (Categories) screen design
    val categories: List<CategoryTile> = listOf(
        CategoryTile(
            id = "civil_status",
            title = LocalizedText("الأحوال المدنية", "État Civil", "Civil Status"),
            artwork = ArtworkKind.FAMILY,
            matchingDossierIds = setOf("birth_certificate_12s", "marriage_dossier", "residence_certificate")
        ),
        CategoryTile(
            id = "identity_cards",
            title = LocalizedText("بطاقات الهوية", "Pièces d'Identité", "Identity Cards"),
            artwork = ArtworkKind.ID_CARD,
            matchingDossierIds = setOf("cnibe_national_id", "biometric_passport")
        ),
        CategoryTile(
            id = "justice",
            title = LocalizedText("العدالة", "Justice", "Justice"),
            artwork = ArtworkKind.JUSTICE_SCALES,
            matchingDossierIds = setOf("criminal_record")
        ),
        CategoryTile(
            id = "work_cnas",
            title = LocalizedText("العمل والضمان الاجتماعي", "Travail & Sécurité Sociale", "Work & Social Security"),
            artwork = ArtworkKind.BRIEFCASE,
            matchingDossierIds = setOf("cnas_chifa_card")
        ),
        CategoryTile(
            id = "housing",
            title = LocalizedText("السكن", "Logement & Résidence", "Housing & Residence"),
            artwork = ArtworkKind.HOUSE,
            matchingDossierIds = setOf("residence_certificate")
        ),
        CategoryTile(
            id = "education",
            title = LocalizedText("التعليم", "Enseignement", "Education"),
            artwork = ArtworkKind.GRADUATION_CAP,
            matchingDossierIds = setOf("university_enrollment")
        ),
        CategoryTile(
            id = "vehicles",
            title = LocalizedText("إدارة المركبات", "Véhicules & Permis", "Vehicles & Driving"),
            artwork = ArtworkKind.CAR,
            matchingDossierIds = setOf("driving_license")
        ),
        CategoryTile(
            id = "finance_tax",
            title = LocalizedText("المالية والضرائب", "Finances & Timbres", "Finance & Tax Stamps"),
            artwork = ArtworkKind.CALCULATOR,
            matchingDossierIds = setOf("biometric_passport", "driving_license", "tasdik_legalization")
        ),
        CategoryTile(
            id = "family_personal",
            title = LocalizedText("العائلة والشؤون الشخصية", "Famille & Affaires Personnelles", "Family & Personal"),
            artwork = ArtworkKind.FAMILY,
            matchingDossierIds = setOf("marriage_dossier", "birth_certificate_12s")
        ),
        CategoryTile(
            id = "health",
            title = LocalizedText("الصحة", "Santé & Carte Chifa", "Health & Chifa"),
            artwork = ArtworkKind.HEART_HEALTH,
            matchingDossierIds = setOf("cnas_chifa_card", "marriage_dossier", "driving_license")
        ),
        CategoryTile(
            id = "other_admin",
            title = LocalizedText("الخدمات الإدارية الأخرى", "Autres Démarches & Légalisation", "Other Admin & T@SDIK"),
            artwork = ArtworkKind.MINISTRY_BUILDING,
            matchingDossierIds = setOf("tasdik_legalization", "residence_certificate")
        ),
        CategoryTile(
            id = "digital_services",
            title = LocalizedText("خدمات رقمية", "Services Numériques", "Digital Services"),
            artwork = ArtworkKind.DIGITAL_GLOBE,
            matchingDossierIds = emptySet(),
            opensPortals = true
        )
    )

    // All 58 Algerian Wilayas (01 Adrar to 58 El Meniaa)
    val wilayas: List<Wilaya> = listOf(
        Wilaya("01", "أدرار", "Adrar"),
        Wilaya("02", "الشلف", "Chlef"),
        Wilaya("03", "الأغواط", "Laghouat"),
        Wilaya("04", "أم البواقي", "Oum El Bouaghi"),
        Wilaya("05", "باتنة", "Batna"),
        Wilaya("06", "بجاية", "Béjaïa"),
        Wilaya("07", "بسكرة", "Biskra"),
        Wilaya("08", "بشار", "Béchar"),
        Wilaya("09", "البليدة", "Blida"),
        Wilaya("10", "البويرة", "Bouira"),
        Wilaya("11", "تمنراست", "Tamanrasset"),
        Wilaya("12", "تبسة", "Tébessa"),
        Wilaya("13", "تلمسان", "Tlemcen"),
        Wilaya("14", "تيارت", "Tiaret"),
        Wilaya("15", "تيزي وزو", "Tizi Ouzou"),
        Wilaya("16", "الجزائر", "Alger"),
        Wilaya("17", "الجلفة", "Djelfa"),
        Wilaya("18", "جيجل", "Jijel"),
        Wilaya("19", "سطيف", "Sétif"),
        Wilaya("20", "سعيدة", "Saïda"),
        Wilaya("21", "سكيكدة", "Skikda"),
        Wilaya("22", "سيدي بلعباس", "Sidi Bel Abbès"),
        Wilaya("23", "عنابة", "Annaba"),
        Wilaya("24", "قالمة", "Guelma"),
        Wilaya("25", "قسنطينة", "Constantine"),
        Wilaya("26", "المدية", "Médéa"),
        Wilaya("27", "مستغانم", "Mostaganem"),
        Wilaya("28", "المسيلة", "M'Sila"),
        Wilaya("29", "معسكر", "Mascara"),
        Wilaya("30", "ورقلة", "Ouargla"),
        Wilaya("31", "وهران", "Oran"),
        Wilaya("32", "البيض", "El Bayadh"),
        Wilaya("33", "إليزي", "Illizi"),
        Wilaya("34", "برج بوعريريج", "Bordj Bou Arréridj"),
        Wilaya("35", "بومرداس", "Boumerdès"),
        Wilaya("36", "الطارف", "El Tarf"),
        Wilaya("37", "تندوف", "Tindouf"),
        Wilaya("38", "تيسمسيلت", "Tissemsilt"),
        Wilaya("39", "الوادي", "El Oued"),
        Wilaya("40", "خنشلة", "Khenchela"),
        Wilaya("41", "سوق أهراس", "Souk Ahras"),
        Wilaya("42", "تيبازة", "Tipaza"),
        Wilaya("43", "ميلة", "Mila"),
        Wilaya("44", "عين الدفلى", "Aïn Defla"),
        Wilaya("45", "النعامة", "Naâma"),
        Wilaya("46", "عين تموشنت", "Aïn Témouchent"),
        Wilaya("47", "غرداية", "Ghardaïa"),
        Wilaya("48", "غليزان", "Relizane"),
        Wilaya("49", "تيميمون", "Timimoun"),
        Wilaya("50", "برج باجي مختار", "Bordj Badji Mokhtar"),
        Wilaya("51", "أولاد جلال", "Ouled Djellal"),
        Wilaya("52", "بني عباس", "Béni Abbès"),
        Wilaya("53", "عين صالح", "In Salah"),
        Wilaya("54", "عين قزام", "In Guezzam"),
        Wilaya("55", "تقرت", "Touggourt"),
        Wilaya("56", "جانت", "Djanet"),
        Wilaya("57", "المغير", "El M'Ghair"),
        Wilaya("58", "المنيعة", "El Meniaa")
    )
}
