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
    DIGITAL_GLOBE,
    MILITARY_SHIELD,
    STORE_BUSINESS,
    AGRICULTURE_LEAF,
    AIRPLANE_TRAVEL,
    LETTER_TEMPLATE
}

data class CategoryTile(
    val id: String,
    val title: LocalizedText,
    val artwork: ArtworkKind,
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

    fun artworkForDossier(dossier: Dossier): ArtworkKind {
        return when {
            dossier.id.contains("passport") -> ArtworkKind.PASSPORT
            dossier.id.contains("cnibe") -> ArtworkKind.ID_CARD
            dossier.categoryId == "cat_01_civil_status" -> ArtworkKind.FAMILY
            dossier.categoryId == "cat_02_id_passports" -> ArtworkKind.PASSPORT
            dossier.categoryId == "cat_03_driving_vehicles" -> ArtworkKind.CAR
            dossier.categoryId == "cat_04_housing_realestate" -> ArtworkKind.HOUSE
            dossier.categoryId == "cat_05_employment" -> ArtworkKind.BRIEFCASE
            dossier.categoryId == "cat_06_social_security" -> ArtworkKind.HEART_HEALTH
            dossier.categoryId == "cat_07_education_university" -> ArtworkKind.GRADUATION_CAP
            dossier.categoryId == "cat_08_justice_legal" -> ArtworkKind.JUSTICE_SCALES
            dossier.categoryId == "cat_09_military_service" -> ArtworkKind.MILITARY_SHIELD
            dossier.categoryId == "cat_10_health_social" -> ArtworkKind.HEART_HEALTH
            dossier.categoryId == "cat_11_business" -> ArtworkKind.STORE_BUSINESS
            dossier.categoryId == "cat_12_taxes_banking" -> ArtworkKind.CALCULATOR
            dossier.categoryId == "cat_13_agriculture_fishing" -> ArtworkKind.AGRICULTURE_LEAF
            dossier.categoryId == "cat_14_immigration_travel" -> ArtworkKind.AIRPLANE_TRAVEL
            dossier.categoryId == "cat_15_letters_templates" -> ArtworkKind.LETTER_TEMPLATE
            else -> ArtworkKind.MINISTRY_BUILDING
        }
    }

    // Complete 15 Algerian Administrative Categories (3 x 5 Grid)
    val categories: List<CategoryTile> = listOf(
        CategoryTile(
            id = "cat_01_civil_status",
            title = LocalizedText("الهوية والحالة المدنية", "Identité & État Civil", "Identity & Civil Status"),
            artwork = ArtworkKind.FAMILY
        ),
        CategoryTile(
            id = "cat_02_id_passports",
            title = LocalizedText("بطاقة التعريف وجواز السفر", "CNIBE & Passeports", "National Identity & Passports"),
            artwork = ArtworkKind.ID_CARD
        ),
        CategoryTile(
            id = "cat_03_driving_vehicles",
            title = LocalizedText("رخص السياقة والمركبات", "Permis & Véhicules", "Driving & Vehicles"),
            artwork = ArtworkKind.CAR
        ),
        CategoryTile(
            id = "cat_04_housing_realestate",
            title = LocalizedText("السكن والعقار", "Logement & Immobilier", "Housing & Real Estate"),
            artwork = ArtworkKind.HOUSE
        ),
        CategoryTile(
            id = "cat_05_employment",
            title = LocalizedText("العمل والتوظيف", "Emploi & Recrutement", "Employment & Recruitment"),
            artwork = ArtworkKind.BRIEFCASE
        ),
        CategoryTile(
            id = "cat_06_social_security",
            title = LocalizedText("الضمان الاجتماعي والتقاعد", "Sécurité Sociale & Retraite", "Social Security & Retirement"),
            artwork = ArtworkKind.HEART_HEALTH
        ),
        CategoryTile(
            id = "cat_07_education_university",
            title = LocalizedText("التعليم والجامعة", "Éducation & Université", "Education & University"),
            artwork = ArtworkKind.GRADUATION_CAP
        ),
        CategoryTile(
            id = "cat_08_justice_legal",
            title = LocalizedText("العدالة والوثائق القانونية", "Justice & Actes Juridiques", "Justice & Legal Documents"),
            artwork = ArtworkKind.JUSTICE_SCALES
        ),
        CategoryTile(
            id = "cat_09_military_service",
            title = LocalizedText("الخدمة الوطنية", "Service National", "National Military Service"),
            artwork = ArtworkKind.MILITARY_SHIELD
        ),
        CategoryTile(
            id = "cat_10_health_social",
            title = LocalizedText("الصحة والمساعدة الاجتماعية", "Santé & Aide Sociale", "Health & Social Assistance"),
            artwork = ArtworkKind.HEART_HEALTH
        ),
        CategoryTile(
            id = "cat_11_business",
            title = LocalizedText("التجارة وإنشاء المؤسسات", "Commerce & Entreprises", "Business & Entrepreneurship"),
            artwork = ArtworkKind.STORE_BUSINESS
        ),
        CategoryTile(
            id = "cat_12_taxes_banking",
            title = LocalizedText("الضرائب والبنوك", "Impôts & Banques", "Taxes & Banking"),
            artwork = ArtworkKind.CALCULATOR
        ),
        CategoryTile(
            id = "cat_13_agriculture_fishing",
            title = LocalizedText("الفلاحة والصيد", "Agriculture & Pêche", "Agriculture & Fishing"),
            artwork = ArtworkKind.AGRICULTURE_LEAF
        ),
        CategoryTile(
            id = "cat_14_immigration_travel",
            title = LocalizedText("الهجرة والسفر", "Immigration & Voyages", "Immigration & Travel"),
            artwork = ArtworkKind.AIRPLANE_TRAVEL
        ),
        CategoryTile(
            id = "cat_15_letters_templates",
            title = LocalizedText("نماذج الطلبات الخطية", "Modèles de Demandes", "Administrative Letters"),
            artwork = ArtworkKind.LETTER_TEMPLATE
        )
    )

    // Featured dossiers displayed directly on the Home screen before "Browse All 304 Procedures"
    val featuredHomeDossierIds: List<String> = listOf(
        "biometric_passport",
        "cnibe_national_id",
        "birth_certificate_12s",
        "driving_license",
        "housing_aadl_3",
        "unemployment_grant_minha",
        "cnas_chifa_card",
        "university_enrollment",
        "criminal_record",
        "auto_entrepreneur_card",
        "edahabia_card_first",
        "visa_schengen_general"
    )

    // All 69 Algerian Wilayas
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
        Wilaya("58", "المنيعة", "El Meniaa"),
        Wilaya("59", "أفلو", "Aflou"),
        Wilaya("60", "بريكة", "Barika"),
        Wilaya("61", "القنطرة", "El Kantara"),
        Wilaya("62", "بئر العاتر", "Bir El Ater"),
        Wilaya("63", "العريشة", "El Aricha"),
        Wilaya("64", "قصر الشلالة", "Ksar Chellala"),
        Wilaya("65", "عين وسارة", "Aïn Ouessara"),
        Wilaya("66", "مسعد", "Messaad"),
        Wilaya("67", "قصر البخاري", "Ksar El Boukhari"),
        Wilaya("68", "بوسعادة", "Bou Saâda"),
        Wilaya("69", "الأبيض سيدي الشيخ", "El Abiodh Sidi Cheikh")
    )
}
