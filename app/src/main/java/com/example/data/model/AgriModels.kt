package com.example.data.model

enum class SchemeCategory(val label: String) {
    CENTRAL("Central Government"),
    STATE("State Government"),
    SUBSIDY("Agricultural Subsidies"),
    INSURANCE("Crop Insurance"),
    IRRIGATION("Irrigation & Water"),
    EQUIPMENT("Equipment & Machinery"),
    FINANCIAL("Financial Assistance"),
    WELFARE("Farmer Welfare")
}

data class GovernmentScheme(
    val id: String,
    val name: String,
    val department: String,
    val category: SchemeCategory,
    val state: String,
    val cropTags: List<String>,
    val description: String,
    val eligibilityCriteria: List<String>,
    val requiredDocuments: List<String>,
    val benefits: String,
    val applicationProcess: List<String>,
    val deadline: String,
    val officialPortal: String,
    val helpline: String,
    val lastUpdated: String,
    val source: String,
    val nameMr: String? = null,
    val departmentMr: String? = null,
    val descriptionMr: String? = null,
    val benefitsMr: String? = null,
    val eligibilityCriteriaMr: List<String>? = null,
    val requiredDocumentsMr: List<String>? = null,
    val applicationProcessMr: List<String>? = null,
    val deadlineMr: String? = null,
    val helplineMr: String? = null,
    val sourceMr: String? = null,
    val translationMissing: Boolean = false
)

data class SeasonalGuide(
    val id: String,
    val type: String, // "SEASON" or "WEATHER"
    val title: String,
    val subtitle: String,
    val periodLabel: String,
    val recommendedCrops: List<String>,
    val sowingPeriod: String,
    val soilRequirements: String,
    val waterRequirements: String,
    val commonDiseases: List<String>,
    val preventiveMeasures: List<String>,
    val farmingTips: List<String>,
    val relevantRegions: String
)

data class CropInfo(
    val id: String,
    val name: String,
    val localNameHint: String,
    val category: String,
    val season: String,
    val introduction: String,
    val suitableClimate: String,
    val soilRequirements: String,
    val sowingPeriod: String,
    val seedSelection: String,
    val fertilizerManagement: String,
    val irrigation: String,
    val commonDiseases: List<String>,
    val pestManagement: String,
    val harvestingMethods: String,
    val expectedDuration: String
)

object IndiaLocations {
    val stateDistricts: Map<String, List<String>> = linkedMapOf(
        "Maharashtra" to listOf("Pune", "Nashik", "Nagpur", "Ahmednagar", "Satara", "Kolhapur", "Solapur", "Amravati", "Jalgaon", "Latur", "Aurangabad"),
        "Gujarat" to listOf("Ahmedabad", "Rajkot", "Surat", "Vadodara", "Junagadh", "Bhavnagar", "Anand", "Mehsana", "Banaskantha"),
        "Karnataka" to listOf("Bengaluru Rural", "Mysuru", "Belagavi", "Dharwad", "Mandya", "Tumakuru", "Hassan", "Raichur", "Shivamogga"),
        "Madhya Pradesh" to listOf("Indore", "Bhopal", "Ujjain", "Jabalpur", "Sehore", "Dewas", "Hoshangabad", "Vidisha", "Sagar"),
        "Rajasthan" to listOf("Jaipur", "Jodhpur", "Udaipur", "Kota", "Bikaner", "Alwar", "Sikar", "Sri Ganganagar", "Nagaur"),
        "Uttar Pradesh" to listOf("Lucknow", "Varanasi", "Meerut", "Agra", "Kanpur", "Prayagraj", "Bareilly", "Gorakhpur", "Jhansi"),
        "Punjab" to listOf("Ludhiana", "Amritsar", "Patiala", "Jalandhar", "Bathinda", "Sangrur", "Ferozepur", "Moga"),
        "Haryana" to listOf("Karnal", "Hisar", "Rohtak", "Sirsa", "Kurukshetra", "Ambala", "Sonipat", "Bhiwani"),
        "Andhra Pradesh" to listOf("Guntur", "Krishna", "East Godavari", "Kurnool", "Anantapur", "Chittoor", "Nellore"),
        "Telangana" to listOf("Warangal", "Nizamabad", "Karimnagar", "Khammam", "Nalgonda", "Medak", "Mahabubnagar"),
        "Tamil Nadu" to listOf("Coimbatore", "Thanjavur", "Madurai", "Salem", "Erode", "Tiruchirappalli", "Vellore", "Dindigul"),
        "Kerala" to listOf("Palakkad", "Thrissur", "Wayanad", "Idukki", "Kottayam", "Alappuzha", "Kozhikode"),
        "Bihar" to listOf("Patna", "Muzaffarpur", "Nalanda", "Bhagalpur", "Gaya", "Purnia", "Darbhanga"),
        "West Bengal" to listOf("Bardhaman", "Hooghly", "Nadia", "Murshidabad", "Bankura", "Medinipur"),
        "Odisha" to listOf("Cuttack", "Sambalpur", "Bargarh", "Puri", "Balasore", "Ganjam"),
        "Assam" to listOf("Kamrup", "Nagaon", "Jorhat", "Dibrugarh", "Sonitpur"),
        "Chhattisgarh" to listOf("Raipur", "Durg", "Bilaspur", "Dhamtari", "Rajnandgaon"),
        "Jharkhand" to listOf("Ranchi", "Hazaribagh", "Dhanbad", "Dumka", "East Singhbhum"),
        "Other States / UTs" to listOf("Central District", "North District", "South District", "East District", "West District")
    )

    val allStates: List<String> = stateDistricts.keys.toList()

    val commonCrops: List<String> = listOf(
        "Rice", "Wheat", "Cotton", "Sugarcane", "Soybean",
        "Maize", "Onion", "Tomato", "Potato", "Pulses (Tur/Moong)",
        "Groundnut", "Vegetables & Fruits", "Other Crop"
    )

    val farmerCategories: List<String> = listOf(
        "Marginal (< 1 Hectare)",
        "Small (1–2 Hectares)",
        "Semi-Medium (2–4 Hectares)",
        "Medium (4–10 Hectares)",
        "Large (> 10 Hectares)"
    )

    // Accurate district / state capital coordinates for instant fallback weather lookups
    val districtCoordinates: Map<String, Pair<Double, Double>> = mapOf(
        "Pune" to (18.5204 to 73.8567),
        "Nashik" to (19.9975 to 73.7898),
        "Nagpur" to (21.1458 to 79.0882),
        "Ahmednagar" to (19.0948 to 74.7480),
        "Satara" to (17.6805 to 74.0183),
        "Kolhapur" to (16.7050 to 74.2433),
        "Solapur" to (17.6599 to 75.9064),
        "Amravati" to (20.9320 to 77.7523),
        "Jalgaon" to (21.0077 to 75.5626),
        "Latur" to (18.4088 to 76.5604),
        "Aurangabad" to (19.8762 to 75.3433),
        "Ahmedabad" to (23.0225 to 72.5714),
        "Rajkot" to (22.3039 to 70.8022),
        "Surat" to (21.1702 to 72.8311),
        "Junagadh" to (21.5222 to 70.4579),
        "Bengaluru Rural" to (13.2846 to 77.6078),
        "Mysuru" to (12.2958 to 76.6394),
        "Belagavi" to (15.8497 to 74.4977),
        "Indore" to (22.7196 to 75.8577),
        "Bhopal" to (23.2599 to 77.4126),
        "Jaipur" to (26.9124 to 75.7873),
        "Jodhpur" to (26.2389 to 73.0243),
        "Lucknow" to (26.8467 to 80.9462),
        "Varanasi" to (25.3176 to 82.9739),
        "Ludhiana" to (30.9010 to 75.8573),
        "Amritsar" to (31.6340 to 74.8723),
        "Karnal" to (29.6857 to 76.9905),
        "Hisar" to (29.1492 to 75.7217),
        "Guntur" to (16.3067 to 80.4365),
        "Warangal" to (17.9689 to 79.5941),
        "Coimbatore" to (11.0168 to 76.9558),
        "Thanjavur" to (10.7870 to 79.1378),
        "Palakkad" to (10.7867 to 76.6548),
        "Patna" to (25.5941 to 85.1376),
        "Raipur" to (21.2514 to 81.6296)
    )

    val stateCenterCoordinates: Map<String, Pair<Double, Double>> = mapOf(
        "Maharashtra" to (19.0760 to 74.7777),
        "Gujarat" to (22.2587 to 71.1924),
        "Karnataka" to (15.3173 to 75.7139),
        "Madhya Pradesh" to (23.4733 to 77.9479),
        "Rajasthan" to (26.9124 to 74.7873),
        "Uttar Pradesh" to (26.8467 to 80.9462),
        "Punjab" to (30.9010 to 75.8573),
        "Haryana" to (29.0588 to 76.0856),
        "Andhra Pradesh" to (15.9129 to 79.7400),
        "Telangana" to (17.8495 to 79.1151),
        "Tamil Nadu" to (11.1271 to 78.6569),
        "Kerala" to (10.8505 to 76.2711),
        "Bihar" to (25.5941 to 85.1376),
        "West Bengal" to (22.9868 to 87.8550),
        "Odisha" to (20.9517 to 85.0985),
        "Assam" to (26.2006 to 92.9376),
        "Chhattisgarh" to (21.2787 to 81.8661),
        "Jharkhand" to (23.6102 to 85.2799)
    )

    fun coordinatesFor(state: String, district: String): Pair<Double, Double> =
        districtCoordinates[district] ?: stateCenterCoordinates[state] ?: (19.0760 to 73.8567)
}
