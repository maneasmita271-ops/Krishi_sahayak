package com.example.core.localization

import com.example.data.model.SchemeCategory

object LocationLocalization {

    private val stateMarathi: Map<String, String> = mapOf(
        "All India" to "संपूर्ण भारत",
        "Maharashtra" to "महाराष्ट्र",
        "Gujarat" to "गुजरात",
        "Karnataka" to "कर्नाटक",
        "Madhya Pradesh" to "मध्य प्रदेश",
        "Rajasthan" to "राजस्थान",
        "Uttar Pradesh" to "उत्तर प्रदेश",
        "Punjab" to "पंजाब",
        "Haryana" to "हरियाणा",
        "Andhra Pradesh" to "आंध्र प्रदेश",
        "Telangana" to "तेलंगणा",
        "Tamil Nadu" to "तामिळनाडू",
        "Kerala" to "केरळ",
        "Bihar" to "बिहार",
        "West Bengal" to "पश्चिम बंगाल",
        "Odisha" to "ओडिशा",
        "Assam" to "आसाम",
        "Chhattisgarh" to "छत्तीसगड",
        "Jharkhand" to "झारखंड",
        "Other States / UTs" to "इतर राज्ये / केंद्रशासित प्रदेश"
    )

    private val stateHindi: Map<String, String> = mapOf(
        "All India" to "संपूर्ण भारत",
        "Maharashtra" to "महाराष्ट्र",
        "Gujarat" to "गुजरात",
        "Karnataka" to "कर्नाटक",
        "Madhya Pradesh" to "मध्य प्रदेश",
        "Rajasthan" to "राजस्थान",
        "Uttar Pradesh" to "उत्तर प्रदेश",
        "Punjab" to "पंजाब",
        "Haryana" to "हरियाणा",
        "Andhra Pradesh" to "आंध्र प्रदेश",
        "Telangana" to "तेलंगाना",
        "Tamil Nadu" to "तमिलनाडु",
        "Kerala" to "केरल",
        "Bihar" to "बिहार",
        "West Bengal" to "पश्चिम बंगाल",
        "Odisha" to "ओडिशा",
        "Assam" to "असम",
        "Chhattisgarh" to "छत्तीसगढ़",
        "Jharkhand" to "झारखंड",
        "Other States / UTs" to "अन्य राज्य / केंद्र शासित प्रदेश"
    )

    private val districtMarathi: Map<String, String> = mapOf(
        // Maharashtra
        "Pune" to "पुणे",
        "Nashik" to "नाशिक",
        "Nagpur" to "नागपूर",
        "Ahmednagar" to "अहिल्यानगर (अहमदनगर)",
        "Satara" to "सातारा",
        "Kolhapur" to "कोल्हापूर",
        "Solapur" to "सोलापूर",
        "Amravati" to "अमरावती",
        "Jalgaon" to "जळगाव",
        "Latur" to "लातूर",
        "Aurangabad" to "छत्रपती संभाजीनगर (औरंगाबाद)",
        // Gujarat
        "Ahmedabad" to "अहमदाबाद",
        "Rajkot" to "राजकोट",
        "Surat" to "सुरत",
        "Vadodara" to "वडोदरा",
        "Junagadh" to "जुनागड",
        "Bhavnagar" to "भावनगर",
        "Anand" to "आणंद",
        "Mehsana" to "मेहसाणा",
        "Banaskantha" to "बनासकांठा",
        // Karnataka
        "Bengaluru Rural" to "बेंगळुरू ग्रामीण",
        "Mysuru" to "म्हैसूर",
        "Belagavi" to "बेळगाव",
        "Dharwad" to "धारवाड",
        "Mandya" to "मांड्या",
        "Tumakuru" to "तुमकूर",
        "Hassan" to "हासन",
        "Raichur" to "रायचूर",
        "Shivamogga" to "शिवमोग्गा",
        // Madhya Pradesh
        "Indore" to "इंदूर",
        "Bhopal" to "भोपाळ",
        "Ujjain" to "उज्जैन",
        "Jabalpur" to "जबलपूर",
        "Sehore" to "सीहोर",
        "Dewas" to "देवास",
        "Hoshangabad" to "नर्मदापुरम (होशंगाबाद)",
        "Vidisha" to "विदिशा",
        "Sagar" to "सागर",
        // Rajasthan
        "Jaipur" to "जयपूर",
        "Jodhpur" to "जोधपूर",
        "Udaipur" to "उदयपूर",
        "Kota" to "कोटा",
        "Bikaner" to "बिकानेर",
        "Alwar" to "अलवर",
        "Sikar" to "सीकर",
        "Sri Ganganagar" to "श्रीगंगानगर",
        "Nagaur" to "नागौर",
        // Uttar Pradesh
        "Lucknow" to "लखनौ",
        "Varanasi" to "वाराणसी",
        "Meerut" to "मेरठ",
        "Agra" to "आग्रा",
        "Kanpur" to "कानपूर",
        "Prayagraj" to "प्रयागराज",
        "Bareilly" to "बरेली",
        "Gorakhpur" to "गोरखपूर",
        "Jhansi" to "झाशी",
        // Punjab
        "Ludhiana" to "लुधियाना",
        "Amritsar" to "अमृतसर",
        "Patiala" to "पटियाला",
        "Jalandhar" to "जालंधर",
        "Bathinda" to "भटिंडा",
        "Sangrur" to "संगरूर",
        "Ferozepur" to "फिरोजपूर",
        "Moga" to "मोगा",
        // Haryana
        "Karnal" to "कर्नाल",
        "Hisar" to "हिसार",
        "Rohtak" to "रोहतक",
        "Sirsa" to "सिरसा",
        "Kurukshetra" to "कुरुक्षेत्र",
        "Ambala" to "अंबाला",
        "Sonipat" to "सोनीपत",
        "Bhiwani" to "भिवानी",
        // Andhra Pradesh
        "Guntur" to "गुंटूर",
        "Krishna" to "कृष्णा",
        "East Godavari" to "पूर्व गोदावरी",
        "Kurnool" to "कुर्नूल",
        "Anantapur" to "अनंतपूर",
        "Chittoor" to "चित्तूर",
        "Nellore" to "नेल्लोर",
        // Telangana
        "Warangal" to "वारंगल",
        "Nizamabad" to "निजामाबाद",
        "Karimnagar" to "करीमनगर",
        "Khammam" to "खम्मम",
        "Nalgonda" to "नलगोंडा",
        "Medak" to "मेदक",
        "Mahabubnagar" to "महबूबनगर",
        // Tamil Nadu
        "Coimbatore" to "कोईम्बतूर",
        "Thanjavur" to "तंजावर",
        "Madurai" to "मदुराई",
        "Salem" to "सेलम",
        "Erode" to "इरोड",
        "Tiruchirappalli" to "तिरुचिरापल्ली",
        "Vellore" to "वेल्लोर",
        "Dindigul" to "दिंडीगुल",
        // Kerala
        "Palakkad" to "पलक्कड",
        "Thrissur" to "त्रिशूर",
        "Wayanad" to "वायनाड",
        "Idukki" to "इडुक्की",
        "Kottayam" to "कोट्टायम",
        "Alappuzha" to "अलप्पुझा",
        "Kozhikode" to "कोझिकोड",
        // Bihar
        "Patna" to "पाटणा",
        "Muzaffarpur" to "मुझफ्फरपूर",
        "Nalanda" to "नालंदा",
        "Bhagalpur" to "भागलपूर",
        "Gaya" to "गया",
        "Purnia" to "पूर्णिया",
        "Darbhanga" to "दरभंगा",
        // West Bengal
        "Bardhaman" to "बर्धमान",
        "Hooghly" to "हुगळी",
        "Nadia" to "नदिया",
        "Murshidabad" to "मुर्शिदाबाद",
        "Bankura" to "बांकुरा",
        "Medinipur" to "मेदिनीपूर",
        // Odisha
        "Cuttack" to "कटक",
        "Sambalpur" to "संबलपूर",
        "Bargarh" to "बरगढ",
        "Puri" to "पुरी",
        "Balasore" to "बालासोर",
        "Ganjam" to "गंजम",
        // Assam
        "Kamrup" to "कामरूप",
        "Nagaon" to "नगाव",
        "Jorhat" to "जोरहाट",
        "Dibrugarh" to "दिब्रूगड",
        "Sonitpur" to "सोनितपूर",
        // Chhattisgarh
        "Raipur" to "रायपूर",
        "Durg" to "दुर्ग",
        "Bilaspur" to "बिलासपूर",
        "Dhamtari" to "धमतरी",
        "Rajnandgaon" to "राजनांदगाव",
        // Jharkhand
        "Ranchi" to "रांची",
        "Hazaribagh" to "हजारीबाग",
        "Dhanbad" to "धनबाद",
        "Dumka" to "दुमका",
        "East Singhbhum" to "पूर्व सिंहभूम",
        // Fallback generic
        "Central District" to "मध्य जिल्हा",
        "North District" to "उत्तर जिल्हा",
        "South District" to "दक्षिण जिल्हा",
        "East District" to "पूर्व जिल्हा",
        "West District" to "पश्चिम जिल्हा"
    )

    private val cropMarathi: Map<String, String> = mapOf(
        "Rice" to "भात",
        "Wheat" to "गहू",
        "Cotton" to "कापूस",
        "Sugarcane" to "ऊस",
        "Soybean" to "सोयाबीन",
        "Maize" to "मका",
        "Onion" to "कांदा",
        "Tomato" to "टोमॅटो",
        "Potato" to "बटाटा",
        "Pulses (Tur/Moong)" to "कडधान्ये (तूर/मूग)",
        "Groundnut" to "भुईमूग",
        "Vegetables & Fruits" to "भाजीपाला व फळबाग",
        "Other Crop" to "इतर पीक"
    )

    private val farmerCategoryMarathi: Map<String, String> = mapOf(
        "Marginal (< 1 Hectare)" to "अल्पभूधारक (< १ हेक्टर)",
        "Small (1–2 Hectares)" to "लहान शेतकरी (१–२ हेक्टर)",
        "Semi-Medium (2–4 Hectares)" to "अर्ध-मध्यम (२–४ हेक्टर)",
        "Medium (4–10 Hectares)" to "मध्यम शेतकरी (४–१० हेक्टर)",
        "Large (> 10 Hectares)" to "मोठा शेतकरी (> १० हेक्टर)"
    )

    private val cropCategoryMarathi: Map<String, String> = mapOf(
        "All" to "सर्व",
        "Cereals" to "तृणधान्ये",
        "Cash Crops" to "नगदी पिके",
        "Oilseeds & Pulses" to "तेलबिया व कडधान्ये",
        "Vegetables" to "भाजीपाला",
        "Horticulture" to "फलोत्पादन"
    )

    fun stateLabel(canonical: String, language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> stateMarathi[canonical] ?: canonical
        AppLanguage.HINDI -> stateHindi[canonical] ?: canonical
        else -> canonical
    }

    fun districtLabel(canonical: String, language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> districtMarathi[canonical] ?: canonical
        else -> canonical
    }

    fun cropLabel(canonical: String, language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> cropMarathi[canonical] ?: canonical
        else -> canonical
    }

    fun farmerCategoryLabel(canonical: String, language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> farmerCategoryMarathi[canonical] ?: canonical
        else -> canonical
    }

    fun cropCategoryLabel(canonical: String, language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> cropCategoryMarathi[canonical] ?: canonical
        else -> canonical
    }

    fun schemeCategoryLabel(category: SchemeCategory, strings: AppStrings): String = when (category) {
        SchemeCategory.CENTRAL -> strings.schemeCatCentral
        SchemeCategory.STATE -> strings.schemeCatState
        SchemeCategory.SUBSIDY -> strings.schemeCatSubsidy
        SchemeCategory.INSURANCE -> strings.schemeCatInsurance
        SchemeCategory.IRRIGATION -> strings.schemeCatIrrigation
        SchemeCategory.EQUIPMENT -> strings.schemeCatEquipment
        SchemeCategory.FINANCIAL -> strings.schemeCatFinancial
        SchemeCategory.WELFARE -> strings.schemeCatWelfare
    }

    fun severityLabel(wireValue: String, strings: AppStrings): String = when (wireValue.uppercase()) {
        "LOW" -> strings.severityLow
        "MEDIUM" -> strings.severityMedium
        "HIGH" -> strings.severityHigh
        else -> strings.severityUnknown
    }
}
