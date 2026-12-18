package com.example.core.localization

import com.example.data.model.AgriAlert
import com.example.data.model.AlertSeverity
import com.example.data.model.DailyForecast
import com.example.data.model.WeatherSummary
import java.text.SimpleDateFormat
import java.util.Locale

object WeatherLocalizer {

    fun wmoConditionLabel(code: Int, language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> when (code) {
            0 -> "निरभ्र आकाश"
            1, 2 -> "अंशतः ढगाळ"
            3 -> "ढगाळ वातावरण"
            45, 48 -> "धुके / दव"
            51, 53, 55 -> "हलकी रिमझिम"
            61, 63, 65 -> "पाऊस"
            80, 81, 82 -> "पावसाच्या सरी"
            95, 96, 99 -> "वादळी पाऊस"
            else -> "चांगले हवामान"
        }
        AppLanguage.HINDI -> when (code) {
            0 -> "साफ आसमान"
            1, 2 -> "आंशिक बादल"
            3 -> "घने बादल"
            45, 48 -> "कोहरा / धुंध"
            51, 53, 55 -> "हल्की फुहार"
            61, 63, 65 -> "बारिश"
            80, 81, 82 -> "बारिश की बौछारें"
            95, 96, 99 -> "आंधी-तूफान"
            else -> "सुहावना मौसम"
        }
        else -> when (code) {
            0 -> "Clear Sky"
            1, 2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Fog / Mist"
            51, 53, 55 -> "Light Drizzle"
            61, 63, 65 -> "Rain"
            80, 81, 82 -> "Rain Showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Fair Weather"
        }
    }

    fun formatDayLabel(dateIso: String, index: Int, language: AppLanguage): String {
        if (index == 0) {
            return when (language) {
                AppLanguage.MARATHI -> "आज"
                AppLanguage.HINDI -> "आज"
                else -> "Today"
            }
        }
        if (index == 1) {
            return when (language) {
                AppLanguage.MARATHI -> "उद्या"
                AppLanguage.HINDI -> "कल"
                else -> "Tomorrow"
            }
        }
        val locale = when (language) {
            AppLanguage.MARATHI -> Locale("mr", "IN")
            AppLanguage.HINDI -> Locale("hi", "IN")
            else -> Locale.US
        }
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val formatter = SimpleDateFormat("EEE, dd MMM", locale)
            val date = parser.parse(dateIso)
            if (date != null) formatter.format(date) else dateIso
        } catch (_: Exception) {
            dateIso
        }
    }

    fun localize(summary: WeatherSummary, language: AppLanguage): WeatherSummary {
        if (language != AppLanguage.MARATHI && language != AppLanguage.HINDI) {
            return summary
        }

        val localizedLocation = if (summary.district.isNotBlank() || summary.state.isNotBlank()) {
            listOfNotNull(
                summary.district.takeIf { it.isNotBlank() }?.let { LocationLocalization.districtLabel(it, language) },
                summary.state.takeIf { it.isNotBlank() }?.let { LocationLocalization.stateLabel(it, language) }
            ).joinToString(", ")
        } else {
            summary.locationLabel
        }

        val localizedDays = summary.dailyForecast.mapIndexed { idx, day ->
            day.copy(
                dayLabel = formatDayLabel(day.dateIso, idx, language),
                conditionLabel = wmoConditionLabel(day.conditionCode, language)
            )
        }

        val wind = summary.windSpeedKmh
        val rainProb = summary.rainProbabilityPercent
        val precip = summary.precipitationMm
        val curTemp = summary.currentTempC
        val maxTemp = summary.maxTempC
        val humidity = summary.humidityPercent

        val sprayingAdvice = if (language == AppLanguage.MARATHI) {
            when {
                wind > 15.0 -> "फवारणीसाठी योग्य वेळ नाही: वाऱ्याचा वेग ${wind.toInt()} किमी/तास आहे (औषध वाहून जाण्याचा धोका)."
                rainProb >= 45 || precip >= 1.0 -> "पानांवरील फवारणी पुढे ढकला: पावसाची $rainProb% शक्यता आहे."
                curTemp > 36.0 -> "जास्त उष्णतेमुळे (${curTemp.toInt()}°C) फवारणी केवळ सकाळी लवकर किंवा संध्याकाळीच करा."
                else -> "शांत हवामानामुळे सकाळी किंवा संध्याकाळी फवारणीसाठी अनुकूल वेळ आहे."
            }
        } else {
            when {
                wind > 15.0 -> "छिड़काव के लिए उपयुक्त नहीं: हवा की गति ${wind.toInt()} किमी/घंटा है।"
                rainProb >= 45 || precip >= 1.0 -> "छिड़काव टालें: बारिश की $rainProb% संभावना है।"
                curTemp > 36.0 -> "अधिक गर्मी (${curTemp.toInt()}°C) के कारण सुबह या शाम को ही छिड़काव करें।"
                else -> "शांत हवा के कारण सुबह या शाम को छिड़काव के लिए अनुकूल समय है।"
            }
        }

        val localizedAlerts = buildLocalizedAlerts(curTemp, maxTemp, wind, humidity, localizedDays, language)
        val localizedAdvice = buildLocalizedAdvice(curTemp, maxTemp, wind, humidity, localizedDays, language)

        return summary.copy(
            locationLabel = localizedLocation,
            conditionLabel = wmoConditionLabel(summary.conditionCode, language),
            sprayingAdvice = sprayingAdvice,
            dailyForecast = localizedDays,
            alerts = localizedAlerts,
            farmingAdvice = localizedAdvice
        )
    }

    private fun buildLocalizedAlerts(
        curTemp: Double,
        maxTemp: Double,
        wind: Double,
        humidity: Int,
        days: List<DailyForecast>,
        language: AppLanguage
    ): List<AgriAlert> {
        val alerts = mutableListOf<AgriAlert>()
        val peakRain3Days = days.take(3).maxOfOrNull { it.rainMm } ?: 0.0
        val sumRain3Days = days.take(3).sumOf { it.rainMm }
        val peakTemp7Days = days.maxOfOrNull { it.maxTempC } ?: maxTemp
        val peakWind3Days = days.take(3).maxOfOrNull { it.maxWindKmh } ?: wind
        val dryHotDays = days.count { it.rainMm < 1.0 && it.maxTempC >= 33.0 }

        if (language == AppLanguage.MARATHI) {
            if (sumRain3Days >= 70.0 || peakRain3Days >= 45.0) {
                alerts.add(
                    AgriAlert(
                        id = "flood_heavy_rain",
                        title = "अतिवृष्टी व पाणी साचण्याचा इशारा",
                        description = "दैनिक ${peakRain3Days.toInt()} मिमी पर्यंत (३ दिवसांत ${sumRain3Days.toInt()} मिमी) पावसाचा अंदाज आहे.",
                        severity = AlertSeverity.CRITICAL,
                        recommendation = "शेतातील पाण्याचा निचरा होणारे चर ताबडतोब मोकळे करा, सिंचन थांबवा आणि काढलेला माल वॉटरप्रूफ ताडपत्रीखाली ठेवा."
                    )
                )
            } else if (days.take(2).any { it.rainProbabilityPercent >= 65 || it.rainMm >= 12.0 }) {
                alerts.add(
                    AgriAlert(
                        id = "rain_warning",
                        title = "पुढील ४८ तासांत पावसाची शक्यता",
                        description = "येत्या दोन दिवसांत लक्षणीय पाऊस पडण्याची शक्यता आहे.",
                        severity = AlertSeverity.WARNING,
                        recommendation = "खत देणे आणि फवारणी पुढे ढकला; तयार झालेले धान्य किंवा कांदा काढून सुरक्षित ठिकाणी ठेवा."
                    )
                )
            }
            if (peakTemp7Days >= 40.0 || curTemp >= 39.0) {
                alerts.add(
                    AgriAlert(
                        id = "heatwave",
                        title = "उष्णतेची लाट / कडक उन्हाळा इशारा",
                        description = "दिवसाचे कमाल तापमान ${peakTemp7Days.toInt()}°C पर्यंत पोहोचण्याचा अंदाज आहे.",
                        severity = AlertSeverity.CRITICAL,
                        recommendation = "पहाटे किंवा संध्याकाळीच पाणी द्या, सेंद्रिय आच्छादन करा आणि रोपवाटिकेवर शेडनेट वापरा."
                    )
                )
            }
            if (peakWind3Days >= 25.0 || wind >= 20.0) {
                alerts.add(
                    AgriAlert(
                        id = "strong_wind",
                        title = "जोरदार वारे — फवारणीसाठी प्रतिकूल",
                        description = "वाऱ्याचा वेग ${maxOf(wind, peakWind3Days).toInt()} किमी/तास राहण्याची शक्यता आहे.",
                        severity = AlertSeverity.WARNING,
                        recommendation = "जोरदार वाऱ्यात कीटकनाशक फवारणी टाळा आणि उंच भाजीपाला/केळीच्या पिकांना आधार द्या."
                    )
                )
            }
            if (dryHotDays >= 6 && sumRain3Days < 2.0) {
                alerts.add(
                    AgriAlert(
                        id = "dry_spell",
                        title = "पावसाचा खंड / ओलावा ताण इशारा",
                        description = "पुढील आठवड्यात अत्यल्प पाऊस व उबदार तापमान राहण्याचा अंदाज आहे.",
                        severity = AlertSeverity.INFO,
                        recommendation = "फुलोरा/शेंगा अवस्थेत ठिबक किंवा एक आड एक सरीने पाणी द्या व शेत तणमुक्त ठेवा."
                    )
                )
            }
            if (humidity >= 82 && alerts.none { it.id == "heatwave" }) {
                alerts.add(
                    AgriAlert(
                        id = "fungal_humidity",
                        title = "वाढलेल्या आर्द्रतेमुळे बुरशीजन्य रोगांचा धोका",
                        description = "हवेतील आर्द्रता $humidity% आहे; करपा, ठिपके व भुरी रोगांसाठी ही स्थिती पोषक आहे.",
                        severity = AlertSeverity.INFO,
                        recommendation = "खालच्या पानांचे बारकाईने निरीक्षण करा आणि दाट तण काढून हवा खेळती ठेवा."
                    )
                )
            }
        } else {
            if (sumRain3Days >= 70.0 || peakRain3Days >= 45.0) {
                alerts.add(
                    AgriAlert(
                        id = "flood_heavy_rain",
                        title = "भारी बारिश व जलभराव चेतावनी",
                        description = "3 दिनों में ${sumRain3Days.toInt()} मिमी तक भारी वर्षा का अनुमान है।",
                        severity = AlertSeverity.CRITICAL,
                        recommendation = "खेत की नालियां तुरंत साफ करें और सिंचाई रोक दें।"
                    )
                )
            } else if (days.take(2).any { it.rainProbabilityPercent >= 65 || it.rainMm >= 12.0 }) {
                alerts.add(
                    AgriAlert(
                        id = "rain_warning",
                        title = "आगामी बारिश की चेतावनी",
                        description = "अगले 48 घंटों में अच्छी बारिश की संभावना है।",
                        severity = AlertSeverity.WARNING,
                        recommendation = "छिड़काव और उर्वरक उपयोग को फिलहाल टाल दें।"
                    )
                )
            }
            if (peakTemp7Days >= 40.0 || curTemp >= 39.0) {
                alerts.add(
                    AgriAlert(
                        id = "heatwave",
                        title = "लू / तेज गर्मी चेतावनी",
                        description = "तापमान ${peakTemp7Days.toInt()}°C तक पहुँच सकता है।",
                        severity = AlertSeverity.CRITICAL,
                        recommendation = "सुबह या शाम को ही हल्की सिंचाई करें।"
                    )
                )
            }
            if (peakWind3Days >= 25.0 || wind >= 20.0) {
                alerts.add(
                    AgriAlert(
                        id = "strong_wind",
                        title = "तेज हवा की चेतावनी",
                        description = "हवा की गति लगभग ${maxOf(wind, peakWind3Days).toInt()} किमी/घंटा हो सकती है।",
                        severity = AlertSeverity.WARNING,
                        recommendation = "तेज हवा के दौरान छिड़काव से बचें।"
                    )
                )
            }
        }
        return alerts
    }

    private fun buildLocalizedAdvice(
        curTemp: Double,
        maxTemp: Double,
        wind: Double,
        humidity: Int,
        days: List<DailyForecast>,
        language: AppLanguage
    ): List<String> {
        val tips = mutableListOf<String>()
        val rainSoon = days.take(2).any { it.rainMm >= 5.0 || it.rainProbabilityPercent >= 60 }
        if (language == AppLanguage.MARATHI) {
            if (rainSoon) {
                tips.add("पुढील पावसाचा काळ संपेपर्यंत युरिया खत व पानांवरील फवारणी पुढे ढकला.")
            } else {
                tips.add("पुढे कोरडे हवामान राहणार असल्याने आंतरमशागत, खुरपणी आणि ओलावा संवर्धनासाठी ही योग्य वेळ आहे.")
            }
            if (wind > 15.0) {
                tips.add("दुपारी जोरदार वाऱ्यामुळे (${wind.toInt()} किमी/तास) औषधाची फवारणी टाळा.")
            } else {
                tips.add("वारा शांत असल्याने गरजेनुसार सकाळी किंवा संध्याकाळी अचूक फवारणी करता येईल.")
            }
            if (maxTemp >= 36.0) {
                tips.add("पाण्याचे बाष्पीभवन कमी करण्यासाठी सकाळी ८ पूर्वी किंवा संध्याकाळी ५ नंतर पाणी द्या.")
            } else if (curTemp <= 14.0) {
                tips.add("रात्रीची थंडी (${days.firstOrNull()?.minTempC?.toInt() ?: curTemp.toInt()}°C) — बटाटा, टोमॅटो व मोहरीवर करपा किंवा दवबिंदू ताणावर लक्ष ठेवा.")
            }
            if (humidity >= 75) {
                tips.add("वाढलेली आर्द्रता ($humidity%) — लवकर/उशिरा येणारा करपा, तांबेरा व भुरी रोगाच्या लक्षणांवर लक्ष ठेवा.")
            }
        } else {
            if (rainSoon) {
                tips.add("बारिश समाप्त होने तक यूरिया और छिड़काव टाल दें।")
            } else {
                tips.add("मौसम साफ है — निराई-गुड़ाई और नमी संरक्षण के लिए उपयुक्त समय।")
            }
            if (wind > 15.0) {
                tips.add("तेज हवा (${wind.toInt()} किमी/घंटा) में छिड़काव न करें।")
            }
            if (maxTemp >= 36.0) {
                tips.add("सुबह 8 बजे से पहले या शाम 5 बजे के बाद सिंचाई करें।")
            }
        }
        return tips
    }
}
