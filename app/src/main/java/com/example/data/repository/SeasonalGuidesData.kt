package com.example.data.repository

import com.example.data.model.SeasonalGuide

object SeasonalGuidesData {
    val allGuides: List<SeasonalGuide> = listOf(
        // --- 3 PRIMARY INDIAN CROPPING SEASONS ---
        SeasonalGuide(
            id = "season_kharif",
            type = "SEASON",
            title = "Kharif Season (Monsoon Farming)",
            subtitle = "Sown with the onset of South-West Monsoon (June–July) and harvested in September–October",
            periodLabel = "June – October",
            recommendedCrops = listOf("Rice (Paddy)", "Cotton", "Soybean", "Maize", "Tur (Pigeon Pea)", "Moong", "Groundnut", "Sugarcane"),
            sowingPeriod = "Mid-June to late July once cumulative monsoon rain reaches 75–100 mm and topsoil moisture is adequate.",
            soilRequirements = "Deep ploughing in summer (May) followed by 2 harrowings; ensure well-levelled fields with drainage channels to prevent waterlogging.",
            waterRequirements = "Primarily rainfed; provide critical protective irrigation during dry spells at flowering and pod/grain filling stages.",
            commonDiseases = listOf("Rice Blast & Bacterial Leaf Blight", "Soybean Rust & Yellow Mosaic", "Cotton Bollworm & Wilt", "Maize Downy Mildew"),
            preventiveMeasures = listOf(
                "Treat seeds with Trichoderma or recommended bio-agents before sowing.",
                "Maintain field bunds and clear drainage furrows before heavy July rains.",
                "Use pheromone traps and yellow sticky traps early for pest monitoring."
            ),
            farmingTips = listOf(
                "Avoid sowing in dry soil if monsoon forecast shows a >10 day dry break.",
                "Practice intercropping (e.g., Soybean + Tur or Cotton + Green Gram) to stabilize income.",
                "Harvest at physiological maturity and dry grains below 12–14% moisture before storage."
            ),
            relevantRegions = "Pan-India (especially Maharashtra, MP, Punjab, Haryana, Telangana, AP, Odisha, West Bengal, Gujarat)"
        ),
        SeasonalGuide(
            id = "season_rabi",
            type = "SEASON",
            title = "Rabi Season (Winter Farming)",
            subtitle = "Cool-season crops sown after monsoon withdrawal (Oct–Dec) and harvested in March–April",
            periodLabel = "October – April",
            recommendedCrops = listOf("Wheat", "Gram (Chana)", "Mustard", "Rabi Onion", "Potato", "Rabi Maize", "Tomato"),
            sowingPeriod = "Mid-October to mid-December when day temperatures drop below 25–28°C.",
            soilRequirements = "Conserve residual Kharif soil moisture with light harrowing and planking; apply well-decomposed FYM/compost before final seedbed prep.",
            waterRequirements = "Planned irrigation at critical stages (e.g., Wheat Crown Root Initiation at 21 DAS, tillering, flowering, and milk stage).",
            commonDiseases = listOf("Wheat Rust (Yellow/Brown)", "Gram Wilt & Ascochyta Blight", "Potato Late Blight", "Onion Purple Blotch"),
            preventiveMeasures = listOf(
                "Use rust-resistant certified wheat and blight-tolerant potato varieties.",
                "Apply balanced Phosphorus and Potash at basal dose based on Soil Health Card.",
                "Avoid excess nitrogen to prevent lodging and fungal susceptibility."
            ),
            farmingTips = listOf(
                "Zero-tillage sowing of wheat after rice saves fuel, water, and prevents terminal heat stress.",
                "Monitor morning dew/fog conditions closely for Late Blight in potato and tomato.",
                "Harvest before peak April heatwaves to avoid grain shattering."
            ),
            relevantRegions = "Punjab, Haryana, UP, MP, Rajasthan, Bihar, Maharashtra, Gujarat"
        ),
        SeasonalGuide(
            id = "season_zaid",
            type = "SEASON",
            title = "Zaid Season (Summer Farming)",
            subtitle = "Short-duration summer crops grown between Rabi harvest and Kharif sowing (March–June)",
            periodLabel = "March – June",
            recommendedCrops = listOf("Summer Moong", "Summer Groundnut", "Watermelon", "Muskmelon", "Cucumber", "Bitter Gourd", "Fodder Maize"),
            sowingPeriod = "Late February to mid-April immediately after Rabi harvest.",
            soilRequirements = "Light to medium sandy-loam soils with high organic matter to retain moisture under hot winds.",
            waterRequirements = "Frequent light irrigation every 5–8 days (preferably drip or early-morning/evening furrow irrigation) to minimize evaporation.",
            commonDiseases = listOf("Powdery Mildew in Cucurbits", "Yellow Mosaic Virus (Whitefly-borne)", "Thrips & Mite Curl", "Sunscald"),
            preventiveMeasures = listOf(
                "Use crop residue / plastic mulch to reduce soil evaporation by 30–40%.",
                "Install border rows of tall crops or shade nets in nurseries to block hot loo winds.",
                "Control sucking pests (whitefly/thrips) early with neem oil sprays in the evening."
            ),
            farmingTips = listOf(
                "Select short-duration (60–70 day) pulse varieties so fields are free before Kharif monsoon.",
                "Never spray foliage during peak midday sun (11 AM – 4 PM) to prevent leaf scorching.",
                "Harvest vegetables early in the morning to retain freshness during transport."
            ),
            relevantRegions = "River basins, irrigated belts across UP, Bihar, Gujarat, Maharashtra, AP, Tamil Nadu"
        ),

        // --- 7 SPECIAL WEATHER CONDITION GUIDES ---
        SeasonalGuide(
            id = "weather_normal",
            type = "WEATHER",
            title = "Normal Weather Conditions",
            subtitle = "Balanced sunlight, mild winds, and seasonal rainfall",
            periodLabel = "Standard Schedule",
            recommendedCrops = listOf("All region-appropriate Kharif, Rabi, or Zaid crops"),
            sowingPeriod = "Follow standard state agricultural university sowing windows.",
            soilRequirements = "Maintain organic carbon through compost, green manuring, and crop rotation.",
            waterRequirements = "Follow scheduled irrigation based on soil moisture feel rather than fixed flooding.",
            commonDiseases = listOf("Routine early-stage leaf spots and minor sucking pests"),
            preventiveMeasures = listOf(
                "Conduct weekly field scouting along field borders and inner rows.",
                "Apply sprays only in calm morning or late-afternoon hours (wind < 12 km/h)."
            ),
            farmingTips = listOf(
                "Keep drainage channels clean even in normal weather.",
                "Maintain farm logbook of sowing date, fertilizer, and spray dates."
            ),
            relevantRegions = "All Indian Agro-Climatic Zones"
        ),
        SeasonalGuide(
            id = "weather_heavy_rain",
            type = "WEATHER",
            title = "Heavy Rainfall Preparedness",
            subtitle = "Protecting standing crops from intense downpours (> 64 mm/24h)",
            periodLabel = "Monsoon / Depression Alert",
            recommendedCrops = listOf("Rice (bunded), Ridge-planted Soybean, Raised-bed Vegetables"),
            sowingPeriod = "Pause fresh sowing until excess rainwater drains and field reaches workable condition.",
            soilRequirements = "Prepare broad-bed and furrow (BBF) or ridge-and-furrow geometry before rain.",
            waterRequirements = "Stop all irrigation immediately; open outlet bunds to drain standing water within 24 hours.",
            commonDiseases = listOf("Root Rot & Damping-Off", "Bacterial Leaf Blight", "Phytophthora Blight"),
            preventiveMeasures = listOf(
                "Clear field drains and farm-pond inlets before forecasted heavy rain.",
                "Delay top-dressing of urea or foliar sprays until rain stops for 24+ hours.",
                "Stake tall vegetable crops (tomato, banana) to prevent wind-rain lodging."
            ),
            farmingTips = listOf(
                "Never allow water to stagnate > 24 hours in cotton, soybean, pulses, or onion.",
                "Move harvested produce under waterproof tarpaulins on raised pallets."
            ),
            relevantRegions = "Coastal belts, Konkan, Western Ghats, Assam, Central & Eastern India"
        ),
        SeasonalGuide(
            id = "weather_flood",
            type = "WEATHER",
            title = "Flood & Waterlogging Recovery",
            subtitle = "Emergency steps during and after field submergence",
            periodLabel = "Emergency Action",
            recommendedCrops = listOf("Submergence-tolerant Paddy (e.g., Swarna-Sub1), Post-flood Short Vegetables"),
            sowingPeriod = "After floodwater recedes, sow quick-maturing contingency crops (black gram, fodder, leafy greens).",
            soilRequirements = "Do not enter waterlogged clay soils with heavy machinery; wait until soil cracks/firms up.",
            waterRequirements = "Cut perimeter trenches to speed gravitational drainage into nearby drains.",
            commonDiseases = listOf("Collar Rot, Wilt Complex, Stem Rot, Fungal Leaf Spots"),
            preventiveMeasures = listOf(
                "Wash silt off crop leaves gently if feasible once water recedes.",
                "Apply light foliar nutrients (e.g., 1% Urea or NPK 19:19:19 as advised by KVK) once roots recover.",
                "Document crop damage with geo-tagged photos within 72 hours for PMFBY insurance claim."
            ),
            farmingTips = listOf(
                "Report flood crop damage promptly on PMFBY Krishi Rakshak helpline (14447).",
                "Prioritize human/livestock safety and protect stored seed stocks on elevated platforms."
            ),
            relevantRegions = "Flood-prone river basins (Bihar, Assam, WB, Odisha, Eastern UP, Coastal AP/MH)"
        ),
        SeasonalGuide(
            id = "weather_drought",
            type = "WEATHER",
            title = "Drought & Dry-Spell Management",
            subtitle = "Conserving every drop of moisture during prolonged rain gaps",
            periodLabel = "Moisture Stress",
            recommendedCrops = listOf("Bajra (Pearl Millet)", "Jowar (Sorghum)", "Tur", "Castor", "Moth Bean", "Sesame"),
            sowingPeriod = "Adopt dryland contingent sowing with short-duration, drought-tolerant varieties.",
            soilRequirements = "Deep summer ploughing and compartment bunding to trap rainwater in situ.",
            waterRequirements = "Use alternate-furrow irrigation or drip irrigation strictly at critical growth stages; apply straw mulch.",
            commonDiseases = listOf("Charcoal Rot, Wilt, Thrips, Mites, White Grub"),
            preventiveMeasures = listOf(
                "Keep fields weed-free so weeds do not steal scarce soil moisture.",
                "Thin weak plants to reduce plant population water demand during severe dry spells.",
                "Apply anti-transpirant sprays (like kaolin clay solution) as advised by local KVK."
            ),
            farmingTips = listOf(
                "Avoid heavy basal nitrogen during moisture deficit; split doses only after rain.",
                "Store runoff in farm ponds (Shettale / Krishi Honda) for life-saving irrigation."
            ),
            relevantRegions = "Marathwada, Vidarbha, Saurashtra, Bundelkhand, Rajasthan, Rayalaseema, North Karnataka"
        ),
        SeasonalGuide(
            id = "weather_extreme_heat",
            type = "WEATHER",
            title = "Extreme Summer Heat & Heatwaves",
            subtitle = "Protecting crops and farm workers when temperatures exceed 40–44°C",
            periodLabel = "Summer / Heatwave",
            recommendedCrops = listOf("Heat-tolerant Cotton/Moong, Mulched Vegetables, Orchard Crops"),
            sowingPeriod = "Avoid midday transplanting; transplant seedlings only in late evening.",
            soilRequirements = "Cover exposed soil with 5–7 cm organic straw mulch to cool root zones by 4–6°C.",
            waterRequirements = "Irrigate early morning (5–8 AM) or evening (after 5 PM) to avoid scalding and evaporation loss.",
            commonDiseases = listOf("Flower/Fruit Drop, Sunscald on Tomato/Chilli, Red Spider Mites"),
            preventiveMeasures = listOf(
                "Use 35–50% shade nets over nurseries and high-value vegetable rows.",
                "Apply light sprinkler misting in orchards during peak afternoon heatwaves if water permits.",
                "Keep livestock shaded with continuous cool drinking water."
            ),
            farmingTips = listOf(
                "Schedule all outdoor farm labor before 10:30 AM and after 4:30 PM; stay hydrated.",
                "Do not spray sulfur or oil-based sprays when air temperature exceeds 35°C."
            ),
            relevantRegions = "Rajasthan, MP, Vidarbha, UP, Haryana, Punjab, Telangana, Gujarat"
        ),
        SeasonalGuide(
            id = "weather_unseasonal_rain",
            type = "WEATHER",
            title = "Unseasonal Rain & Hailstorm Protection",
            subtitle = "Safeguarding mature Rabi crops, orchards, and harvested produce",
            periodLabel = "Pre-Monsoon / Winter Squall",
            recommendedCrops = listOf("Wheat, Onion, Grapes, Mango, Pomegranate, Gram"),
            sowingPeriod = "If ripe crop is ready (Wheat/Gram), harvest immediately ahead of forecasted squalls.",
            soilRequirements = "Ensure orchard inter-rows have surface run-off drains.",
            waterRequirements = "Halt irrigation immediately upon receiving unseasonal rain warnings.",
            commonDiseases = listOf("Onion Stemphylium Blight, Grape Downy Mildew, Grain Blackening"),
            preventiveMeasures = listOf(
                "Cover harvested sheaves/onion heaps immediately with waterproof tarpaulins.",
                "Use anti-hail nets in high-value apple, grape, or pomegranate orchards.",
                "Shake excess water from tender saplings and inspect for fungal spots 48 hours after rain."
            ),
            farmingTips = listOf(
                "Dry wet harvested grain immediately in sun/dryers before bagging to prevent aflatoxin.",
                "Report hailstorm damage to PMFBY within 72 hours."
            ),
            relevantRegions = "Maharashtra, MP, Rajasthan, UP, Himachal, Haryana, Punjab"
        ),
        SeasonalGuide(
            id = "weather_unexpected",
            type = "WEATHER",
            title = "Sudden Weather Shifts & Frost/Fog",
            subtitle = "Managing abrupt cold waves, dense fog, or erratic wind gusts",
            periodLabel = "Sudden Weather Shift",
            recommendedCrops = listOf("Potato, Mustard, Tomato, Banana, Pea"),
            sowingPeriod = "Monitor 5-day district weather forecast before fertilizer or spray schedules.",
            soilRequirements = "Moist soil retains more daytime heat and protects roots from night frost.",
            waterRequirements = "Apply light evening irrigation before a forecasted frost night to raise canopy air temperature by 1–2°C.",
            commonDiseases = listOf("Late Blight (foggy nights), Frost Injury, Aphids in Mustard"),
            preventiveMeasures = listOf(
                "Create gentle smoke/windbreaks on the northern/western boundary of sensitive crops during frost nights.",
                "Pause all pesticide spraying when wind gusts exceed 15 km/h to prevent drift waste.",
                "Inspect undersides of leaves after sudden cloudy humid spells."
            ),
            farmingTips = listOf(
                "Check the Krushi Sahayak Weather Dashboard daily before planning spraying or harvesting."
            ),
            relevantRegions = "North & Central India (Punjab, Haryana, UP, Rajasthan, MP, Bihar)"
        )
    )
}
