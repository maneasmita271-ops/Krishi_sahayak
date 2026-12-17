package com.example.data.repository

import com.example.data.model.GovernmentScheme
import com.example.data.model.SchemeCategory

object SchemesCatalogData {
    val officialSchemes: List<GovernmentScheme> = listOf(
        GovernmentScheme(
            id = "pm_kisan",
            name = "PM-KISAN (Pradhan Mantri Kisan Samman Nidhi)",
            department = "Department of Agriculture & Farmers Welfare, Govt. of India",
            category = SchemeCategory.FINANCIAL,
            state = "All India",
            cropTags = listOf("All Crops"),
            description = "Central sector income support scheme providing direct financial assistance to eligible landholding farmer families across India to meet agricultural and household needs.",
            eligibilityCriteria = listOf(
                "Landholding farmer families with cultivable land recorded in state/UT land records.",
                "Valid Aadhaar linked with an active bank account (DBT-enabled).",
                "e-KYC completion is mandatory; institutional landholders and income-tax payers are excluded."
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land Ownership Record (7/12, Khatauni, or RoR)", "Bank Passbook (DBT linked)", "Registered Mobile Number"),
            benefits = "Rs. 6,000 per year transferred directly in three equal 4-monthly installments of Rs. 2,000 via Direct Benefit Transfer (DBT).",
            applicationProcess = listOf(
                "Visit pmkisan.gov.in and select 'New Farmer Registration' or visit your nearest CSC / Patwari.",
                "Enter Aadhaar number, mobile number, and state details.",
                "Complete e-KYC via Aadhaar OTP or biometric verification at CSC.",
                "State/district nodal officer verifies land records before DBT release."
            ),
            deadline = "Open year-round (subject to installment cut-off verification)",
            officialPortal = "https://pmkisan.gov.in/",
            helpline = "PM-KISAN Helpline: 155261 / 011-24300606",
            lastUpdated = "2026-01",
            source = "Ministry of Agriculture & Farmers Welfare (pmkisan.gov.in)"
        ),
        GovernmentScheme(
            id = "pmfby",
            name = "Pradhan Mantri Fasal Bima Yojana (PMFBY)",
            department = "Ministry of Agriculture & Farmers Welfare, Govt. of India",
            category = SchemeCategory.INSURANCE,
            state = "All India",
            cropTags = listOf("Rice", "Wheat", "Cotton", "Soybean", "Maize", "Onion", "Groundnut", "Pulses (Tur/Moong)"),
            description = "Comprehensive crop insurance scheme protecting farmers against non-preventable natural risks from pre-sowing to post-harvest losses.",
            eligibilityCriteria = listOf(
                "All farmers including sharecroppers and tenant farmers growing notified crops in notified areas.",
                "Voluntary enrollment for both loanee and non-loanee farmers."
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land Record / Tenancy Agreement", "Sowing Certificate (where required)", "Bank Account Details"),
            benefits = "Uniform maximum farmer premium: 2% for Kharif food/oilseed crops, 1.5% for Rabi crops, and 5% for annual commercial/horticultural crops; remaining actuarial premium is subsidized by Central and State Governments.",
            applicationProcess = listOf(
                "Apply online via pmfby.gov.in, the Crop Insurance app, your bank branch, or nearest CSC.",
                "Select crop, season (Kharif/Rabi), and insured area.",
                "Pay the applicable farmer share of premium before the state cut-off date.",
                "Report localized crop loss within 72 hours via Krishi Rakshak helpline or app."
            ),
            deadline = "Seasonal cut-off dates notified by each State Government (typically July for Kharif, December for Rabi)",
            officialPortal = "https://pmfby.gov.in/",
            helpline = "Krishi Rakshak Helpline: 14447",
            lastUpdated = "2026-01",
            source = "PMFBY Official Portal (pmfby.gov.in)"
        ),
        GovernmentScheme(
            id = "kcc",
            name = "Kisan Credit Card (KCC) Scheme",
            department = "Department of Financial Services & NABARD / Ministry of Agriculture",
            category = SchemeCategory.FINANCIAL,
            state = "All India",
            cropTags = listOf("All Crops"),
            description = "Provides timely, affordable short-term institutional credit to farmers for cultivation expenses, post-harvest needs, and allied activities.",
            eligibilityCriteria = listOf(
                "All individual/joint owner-cultivators, tenant farmers, oral lessees, and sharecroppers.",
                "SHGs or Joint Liability Groups of farmers including dairy and fisheries farmers."
            ),
            requiredDocuments = listOf("Filled KCC Application Form", "Aadhaar Card / PAN / Voter ID", "Land Cultivation / Ownership Documents", "Passport-size Photographs"),
            benefits = "Revolving credit limit based on scale of finance; short-term crop loans up to Rs. 3 lakh qualify for interest subvention and 3% prompt repayment incentive (effective 4% p.a. under Modified Interest Subvention Scheme).",
            applicationProcess = listOf(
                "Submit KCC application at any Commercial Bank, Regional Rural Bank (RRB), Cooperative Bank, or via PM-KISAN portal / CSC.",
                "Bank verifies land records and existing credit history.",
                "Upon sanction, receive RuPay KCC debit card for withdrawals."
            ),
            deadline = "Open year-round",
            officialPortal = "https://www.myscheme.gov.in/schemes/kcc",
            helpline = "Kisan Call Centre: 1800-180-1551",
            lastUpdated = "2026-01",
            source = "Ministry of Agriculture & NABARD Guidelines"
        ),
        GovernmentScheme(
            id = "pmksy",
            name = "Pradhan Mantri Krishi Sinchai Yojana (PMKSY - Per Drop More Crop)",
            department = "Department of Agriculture & Farmers Welfare",
            category = SchemeCategory.IRRIGATION,
            state = "All India",
            cropTags = listOf("Sugarcane", "Cotton", "Onion", "Tomato", "Vegetables & Fruits", "Groundnut"),
            description = "Promotes water use efficiency at farm level through micro-irrigation technologies such as drip and sprinkler irrigation systems.",
            eligibilityCriteria = listOf(
                "Farmers owning cultivable agricultural land with a dependable water source.",
                "Small and marginal farmers receive higher subsidy percentages per state guidelines."
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land 7/12 / Ownership Proof", "Bank Passbook", "Quotation from empaneled micro-irrigation vendor"),
            benefits = "Financial assistance/subsidy on drip and sprinkler irrigation installation (typically up to 55% for small/marginal farmers and 45% for other farmers under Central norms, with state top-ups where applicable).",
            applicationProcess = listOf(
                "Apply through your State Agriculture/Horticulture portal (e.g., MahaDBT, i-Khedut, etc.) or District Agriculture Office.",
                "Choose an approved micro-irrigation system supplier after pre-approval.",
                "Install system and complete physical verification for DBT subsidy release."
            ),
            deadline = "Subject to annual state district-wise target allocation",
            officialPortal = "https://pmksy.gov.in/",
            helpline = "State Agriculture Dept. / 1800-180-1551",
            lastUpdated = "2026-01",
            source = "PMKSY Official Portal (pmksy.gov.in)"
        ),
        GovernmentScheme(
            id = "soil_health_card",
            name = "Soil Health Card (SHC) Scheme",
            department = "Ministry of Agriculture & Farmers Welfare",
            category = SchemeCategory.CENTRAL,
            state = "All India",
            cropTags = listOf("All Crops"),
            description = "Provides farmers with crop-wise soil nutrient status and balanced fertilizer dosage recommendations to improve soil fertility and reduce input cost.",
            eligibilityCriteria = listOf(
                "All landholding farmers across India.",
                "Soil samples are collected grid-wise or on farmer request through Krishi Vigyan Kendras / State Soil Labs."
            ),
            requiredDocuments = listOf("Farmer Name & Mobile Number", "Land Survey / Khasra Number", "Aadhaar (for portal download)"),
            benefits = "Free soil testing of 12 parameters (N, P, K, S, Zn, Fe, Cu, Mn, Bo, pH, EC, OC) and customized organic + chemical nutrient recommendations.",
            applicationProcess = listOf(
                "Contact your village agriculture assistant / KVK or register on soilhealth.dac.gov.in.",
                "Submit soil sample from your field as guided.",
                "Download your Soil Health Card online or collect printed copy from Gram Panchayat / KVK."
            ),
            deadline = "Open year-round",
            officialPortal = "https://soilhealth.dac.gov.in/",
            helpline = "Kisan Call Centre: 1800-180-1551",
            lastUpdated = "2026-01",
            source = "Soil Health Portal (soilhealth.dac.gov.in)"
        ),
        GovernmentScheme(
            id = "smam_equipment",
            name = "Sub-Mission on Agricultural Mechanization (SMAM)",
            department = "Department of Agriculture & Farmers Welfare",
            category = SchemeCategory.EQUIPMENT,
            state = "All India",
            cropTags = listOf("Wheat", "Rice", "Soybean", "Cotton", "Maize"),
            description = "Provides financial subsidy for purchasing tractors, power tillers, seed drills, sprayers, threshers, and establishing Custom Hiring Centres.",
            eligibilityCriteria = listOf(
                "Individual farmers, FPOs, Cooperative Societies, and Rural Entrepreneurs.",
                "Higher subsidy priority for SC/ST, women, and small/marginal farmers."
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land Record", "Caste Certificate (if applicable)", "Bank Passbook", "Machinery Quotation"),
            benefits = "Capital subsidy ranging from 40% to 50% (and higher for Custom Hiring Centres / North-East states) on approved agricultural machinery.",
            applicationProcess = listOf(
                "Register on agrimachinery.nic.in (FARMS / DBT portal) or your State DBT portal.",
                "Select machine category and approved manufacturer/dealer.",
                "Submit documents and obtain sanction order before purchasing."
            ),
            deadline = "As per state annual budget cycles",
            officialPortal = "https://agrimachinery.nic.in/",
            helpline = "Kisan Call Centre: 1800-180-1551",
            lastUpdated = "2026-01",
            source = "Direct Benefit Transfer in Agriculture Mechanization (agrimachinery.nic.in)"
        ),
        GovernmentScheme(
            id = "pkvy_organic",
            name = "Paramparagat Krishi Vikas Yojana (PKVY)",
            department = "Ministry of Agriculture & Farmers Welfare",
            category = SchemeCategory.SUBSIDY,
            state = "All India",
            cropTags = listOf("Vegetables & Fruits", "Pulses (Tur/Moong)", "Rice", "Wheat", "Soybean"),
            description = "Promotes cluster-based organic farming with Participatory Guarantee System (PGS) certification and direct market linkage.",
            eligibilityCriteria = listOf(
                "Farmers forming organic clusters (typically 20+ hectares) through local groups or FPOs.",
                "Commitment to organic farming practices for 3 years."
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land Records", "Cluster Group Consent", "Bank Account"),
            benefits = "Financial assistance per hectare over 3 years for organic inputs, bio-fertilizers, PGS certification, and organic produce packaging/marketing.",
            applicationProcess = listOf(
                "Connect with your District Agriculture Officer or local FPO/NGO implementing PKVY.",
                "Join a certified organic cluster and register on pgsindia-ncof.gov.in."
            ),
            deadline = "Cluster formation cycles notified by State Agriculture Departments",
            officialPortal = "https://pgsindia-ncof.gov.in/",
            helpline = "1800-180-1551",
            lastUpdated = "2026-01",
            source = "National Centre for Organic and Natural Farming"
        ),
        GovernmentScheme(
            id = "namo_shetkari_mh",
            name = "Namo Shetkari Mahasanman Nidhi Yojana",
            department = "Department of Agriculture, Government of Maharashtra",
            category = SchemeCategory.STATE,
            state = "Maharashtra",
            cropTags = listOf("All Crops"),
            description = "Maharashtra state farmer income support scheme providing additional financial assistance alongside PM-KISAN.",
            eligibilityCriteria = listOf(
                "Farmers residing in Maharashtra who are active, verified beneficiaries of PM-KISAN.",
                "Aadhaar-seeded bank account and updated land verification."
            ),
            requiredDocuments = listOf("PM-KISAN Registration ID", "Aadhaar Card", "7/12 Extract", "DBT Bank Account"),
            benefits = "Rs. 6,000 per year from the Government of Maharashtra in three installments of Rs. 2,000, complementing PM-KISAN.",
            applicationProcess = listOf(
                "Eligible PM-KISAN beneficiaries in Maharashtra are enrolled through state verification.",
                "Check status on mahadbt.maharashtra.gov.in or nsmny.mahait.org."
            ),
            deadline = "Aligned with PM-KISAN installment cycles",
            officialPortal = "https://mahadbt.maharashtra.gov.in/",
            helpline = "MahaDBT Farmer Helpline / Taluka Krishi Adhikari",
            lastUpdated = "2026-01",
            source = "Government of Maharashtra Agriculture Portal"
        ),
        GovernmentScheme(
            id = "ikhedut_gj",
            name = "i-Khedut Farmer Subsidy & Tractor Assistance",
            department = "Agriculture, Farmers Welfare and Co-operation Dept., Govt. of Gujarat",
            category = SchemeCategory.STATE,
            state = "Gujarat",
            cropTags = listOf("Cotton", "Groundnut", "Wheat", "Onion", "Vegetables & Fruits"),
            description = "Unified Gujarat portal providing subsidies on farm equipment, tarpaulin, drip irrigation, solar fencing, and crop storage structures.",
            eligibilityCriteria = listOf(
                "Farmers owning agricultural land in Gujarat with valid 8-A / 7/12 record.",
                "Separate limits for SC/ST and small/marginal farmers."
            ),
            requiredDocuments = listOf("8-A Land Copy", "Aadhaar Card", "Bank Passbook", "Ration Card"),
            benefits = "Direct subsidy transfers for agricultural implements, horticulture inputs, and farm mechanization per official Gujarat GR norms.",
            applicationProcess = listOf(
                "Visit ikhedut.gujarat.gov.in and select 'Schemes'.",
                "Apply online during active component windows and submit signed printout to Gram Sevak / Agriculture Office."
            ),
            deadline = "Component-specific application windows announced on i-Khedut",
            officialPortal = "https://ikhedut.gujarat.gov.in/",
            helpline = "Gujarat Farmer Helpline: 1800-180-1551",
            lastUpdated = "2026-01",
            source = "i-Khedut Portal, Government of Gujarat"
        ),
        GovernmentScheme(
            id = "raitha_siri_ka",
            name = "Krishi Bhagya & Millet Promotion (Raitha Siri)",
            department = "Department of Agriculture, Government of Karnataka",
            category = SchemeCategory.STATE,
            state = "Karnataka",
            cropTags = listOf("Pulses (Tur/Moong)", "Maize", "Groundnut", "Soybean"),
            description = "Supports rainfed dryland farmers in Karnataka with farm ponds (Krishi Honda), polythene lining, diesel/solar pump sets, and millet cultivation incentives.",
            eligibilityCriteria = listOf(
                "Dryland farmers in Karnataka holding RTC (Pahani) land records.",
                "Priority in rainfed talukas notified by the Karnataka Agriculture Department."
            ),
            requiredDocuments = listOf("FRUITS ID", "Aadhaar Card", "RTC (Pahani)", "Bank Account linked to Aadhaar"),
            benefits = "Subsidized farm pond construction and micro-irrigation packages for rainwater harvesting and drought resilience.",
            applicationProcess = listOf(
                "Register on Karnataka FRUITS portal (fruits.karnataka.gov.in) and apply via local Raitha Samparka Kendra (RSK)."
            ),
            deadline = "Notified annually by Karnataka Agriculture Dept.",
            officialPortal = "https://raitamitra.karnataka.gov.in/",
            helpline = "Karnataka Raitha Call Centre: 1800-425-3553",
            lastUpdated = "2026-01",
            source = "Raitha Mitra Portal, Govt. of Karnataka"
        ),
        GovernmentScheme(
            id = "kisan_kalyan_mp",
            name = "Mukhyamantri Kisan Kalyan Yojana",
            department = "Revenue & Agriculture Dept., Govt. of Madhya Pradesh",
            category = SchemeCategory.STATE,
            state = "Madhya Pradesh",
            cropTags = listOf("Wheat", "Soybean", "Pulses (Tur/Moong)", "Maize"),
            description = "State financial assistance scheme providing supplementary income support to PM-KISAN beneficiary farmers in Madhya Pradesh.",
            eligibilityCriteria = listOf(
                "Permanent resident farmers of Madhya Pradesh registered and verified under PM-KISAN."
            ),
            requiredDocuments = listOf("Samagra ID", "Aadhaar Card", "PM-KISAN ID", "Land Khasra/Khatauni"),
            benefits = "Additional annual state financial assistance paid in installments via DBT to verified PM-KISAN farmers in MP.",
            applicationProcess = listOf(
                "Verify PM-KISAN and Samagra e-KYC through saara.mp.gov.in or local Patwari / Tehsil office."
            ),
            deadline = "Continuous with PM-KISAN cycles",
            officialPortal = "https://saara.mp.gov.in/",
            helpline = "MP CM Helpline: 181",
            lastUpdated = "2026-01",
            source = "SAARA Portal, Govt. of Madhya Pradesh"
        ),
        GovernmentScheme(
            id = "up_kusum_kisan",
            name = "UP Solar Pump Subsidy (PM-KUSUM) & Seed DBT",
            department = "Department of Agriculture, Government of Uttar Pradesh",
            category = SchemeCategory.STATE,
            state = "Uttar Pradesh",
            cropTags = listOf("Wheat", "Rice", "Sugarcane", "Potato"),
            description = "Provides subsidized off-grid solar water pumps (2HP–10HP) and certified seed DBT subsidies to registered UP farmers.",
            eligibilityCriteria = listOf(
                "Farmers registered on the UP Agriculture DBT portal with valid Khatauni and boring facility."
            ),
            requiredDocuments = listOf("UP Farmer Registration ID", "Aadhaar Card", "Khatauni", "Bank Passbook"),
            benefits = "Substantial Central + State subsidy on standalone solar agricultural pumps and certified seeds via DBT.",
            applicationProcess = listOf(
                "Register on agriculture.up.gov.in and book solar pump token during district booking window."
            ),
            deadline = "District-wise token booking windows on UP Agriculture portal",
            officialPortal = "https://agriculture.up.gov.in/",
            helpline = "UP Kisan Helpline: 1800-180-1551",
            lastUpdated = "2026-01",
            source = "UP Agriculture Portal (agriculture.up.gov.in)"
        ),
        GovernmentScheme(
            id = "punjab_haryana_welfare",
            name = "Meri Fasal Mera Byora / State Crop Diversification Aid",
            department = "Agriculture & Farmers Welfare Dept., Haryana / Punjab",
            category = SchemeCategory.WELFARE,
            state = "Haryana",
            cropTags = listOf("Wheat", "Rice", "Cotton", "Pulses (Tur/Moong)"),
            description = "Unified crop registration portal enabling MSP procurement, crop loss compensation, and incentives for switching from water-intensive paddy to alternative crops.",
            eligibilityCriteria = listOf(
                "Farmers cultivating land in Haryana/Punjab with verified Jamabandi/Khasra details."
            ),
            requiredDocuments = listOf("Parivar Pehchan Patra (Haryana) / Aadhaar", "Land Jamabandi Record", "Bank Account"),
            benefits = "Smooth MSP procurement, direct DBT payments, and diversification incentives where notified.",
            applicationProcess = listOf(
                "Register sown crop details each Kharif and Rabi season on fasal.haryana.gov.in or agrisnet portals."
            ),
            deadline = "Seasonal sowing registration window",
            officialPortal = "https://fasal.haryana.gov.in/",
            helpline = "Toll-Free: 1800-180-2117",
            lastUpdated = "2026-01",
            source = "Meri Fasal Mera Byora Portal"
        ),
        GovernmentScheme(
            id = "rythu_bharosa_ts_ap",
            name = "Rythu Bharosa / Annadata Sukhibhava Input Support",
            department = "Department of Agriculture, Telangana / Andhra Pradesh",
            category = SchemeCategory.STATE,
            state = "Telangana",
            cropTags = listOf("Rice", "Cotton", "Maize", "Groundnut", "Pulses (Tur/Moong)"),
            description = "Seasonal crop investment support helping farmers purchase quality seeds, fertilizers, and prepare fields ahead of Kharif and Rabi sowing.",
            eligibilityCriteria = listOf(
                "Landholding farmers with valid Pattadar Passbook / land records in Telangana or Andhra Pradesh."
            ),
            requiredDocuments = listOf("Pattadar Passbook", "Aadhaar Card", "DBT Bank Account"),
            benefits = "Direct per-acre seasonal crop investment support credited into farmer bank accounts as per state policy.",
            applicationProcess = listOf(
                "Submit Pattadar Passbook and Aadhaar details at local Rythu Vedika / Agriculture Extension Officer (AEO)."
            ),
            deadline = "Seasonal verification before Kharif and Rabi",
            officialPortal = "https://agri.telangana.gov.in/",
            helpline = "1800-180-1551",
            lastUpdated = "2026-01",
            source = "State Agriculture Department Portals"
        ),
        GovernmentScheme(
            id = "tn_uzhavar_welfare",
            name = "Tamil Nadu Kuruvai Package & Uzhavar Sandhai Support",
            department = "Department of Agriculture & Farmers Welfare, Govt. of Tamil Nadu",
            category = SchemeCategory.STATE,
            state = "Tamil Nadu",
            cropTags = listOf("Rice", "Sugarcane", "Groundnut", "Vegetables & Fruits", "Onion"),
            description = "Provides subsidized certified seeds, micro-nutrients, farm machinery hiring via e-Waadai, and direct farmer market access via Uzhavar Sandhai.",
            eligibilityCriteria = listOf(
                "Farmers in Tamil Nadu registered in the Uzhavan app / GRAINS portal with Chitta/Adangal."
            ),
            requiredDocuments = listOf("Aadhaar Card", "Chitta & Adangal Land Record", "Bank Passbook"),
            benefits = "Subsidized crop inputs, custom machinery hiring at concessional rates, and direct consumer market stalls.",
            applicationProcess = listOf(
                "Register on tn.gov.in / Uzhavan mobile portal or contact your Assistant Director of Agriculture (ADA) office."
            ),
            deadline = "Seasonal distribution windows",
            officialPortal = "https://www.tnagrisnet.tn.gov.in/",
            helpline = "1800-180-1551",
            lastUpdated = "2026-01",
            source = "TNAgrisnet Portal, Govt. of Tamil Nadu"
        )
    )
}
