package com.example.data.world

import com.example.domain.model.CountryItem
import com.example.domain.model.GovernorateItem
import java.util.Locale

object WorldDirectoryProvider {

    private val arabCountryCodes = listOf(
        "IQ", "SA", "EG", "AE", "JO", "KW", "QA", "BH", "OM",
        "LB", "SY", "PS", "YE", "MA", "DZ", "TN", "LY", "SD",
        "MR", "SO", "DJ", "KM"
    )

    private val arabOrderMap = arabCountryCodes.withIndex().associate { it.value to it.index }

    fun countryCodeToFlag(isoCode: String): String {
        val clean = isoCode.uppercase(Locale.US)
        if (clean.length != 2 || !clean[0].isLetter() || !clean[1].isLetter()) return "🌍"
        val first = Character.codePointAt(clean, 0) - 'A'.code + 0x1F1E6
        val second = Character.codePointAt(clean, 1) - 'A'.code + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    val allCountries: List<CountryItem> by lazy {
        val arabicLocale = Locale.forLanguageTag("ar")
        val englishLocale = Locale.ENGLISH
        Locale.getISOCountries()
            .asSequence()
            .filter { it.length == 2 }
            .map { code ->
                val locale = Locale.Builder().setRegion(code).build()
                val arName = locale.getDisplayCountry(arabicLocale).ifBlank { code }
                val enName = locale.getDisplayCountry(englishLocale).ifBlank { code }
                CountryItem(
                    isoCode = code.uppercase(Locale.US),
                    arabicName = arName,
                    englishName = enName,
                    flagEmoji = countryCodeToFlag(code),
                    isArabWorld = code.uppercase(Locale.US) in arabOrderMap,
                )
            }
            .distinctBy { it.isoCode }
            .sortedWith(
                compareBy<CountryItem>(
                    { if (it.isArabWorld) 0 else 1 },
                    { arabOrderMap[it.isoCode] ?: Int.MAX_VALUE },
                    { it.arabicName }
                )
            )
            .toList()
    }

    fun findCountryByCode(isoCode: String): CountryItem? =
        allCountries.firstOrNull { it.isoCode.equals(isoCode, ignoreCase = true) }

    fun curatedGovernoratesFor(countryCode: String): List<GovernorateItem> {
        val code = countryCode.uppercase(Locale.US)
        val pairs: List<Pair<String, String>> = when (code) {
            "IQ" -> listOf(
                "بغداد" to "Baghdad",
                "البصرة" to "Basra",
                "نينوى (الموصل)" to "Mosul",
                "أربيل" to "Erbil",
                "النجف الأشرف" to "Najaf",
                "كربلاء المقدسة" to "Karbala",
                "كركوك" to "Kirkuk",
                "الأنبار" to "Ramadi",
                "بابل" to "Hillah",
                "ذي قار" to "Nasiriyah",
                "ديالى" to "Baqubah",
                "واسط" to "Kut",
                "صلاح الدين" to "Tikrit",
                "السليمانية" to "Sulaymaniyah",
                "دهوك" to "Duhok",
                "ميسان" to "Amarah",
                "القادسية (الديوانية)" to "Diwaniyah",
                "المثنى" to "Samawah",
            )
            "SA" -> listOf(
                "الرياض" to "Riyadh",
                "مكة المكرمة" to "Mecca",
                "المدينة المنورة" to "Medina",
                "المنطقة الشرقية" to "Dammam",
                "القصيم" to "Buraidah",
                "عسير" to "Abha",
                "تبوك" to "Tabuk",
                "حائل" to "Hail",
                "الحدود الشمالية" to "Arar",
                "جازان" to "Jazan",
                "نجران" to "Najran",
                "الباحة" to "Al Bahah",
                "الجوف" to "Sakaka",
            )
            "EG" -> listOf(
                "القاهرة" to "Cairo",
                "الجيزة" to "Giza",
                "الإسكندرية" to "Alexandria",
                "القليوبية" to "Banha",
                "الدقهلية" to "Mansoura",
                "الشرقية" to "Zagazig",
                "الغربية" to "Tanta",
                "المنوفية" to "Shibin El Kom",
                "البحيرة" to "Damanhur",
                "كفر الشيخ" to "Kafr El Sheikh",
                "دمياط" to "Damietta",
                "بورسعيد" to "Port Said",
                "الإسماعيلية" to "Ismailia",
                "السويس" to "Suez",
                "الفيوم" to "Faiyum",
                "بني سويف" to "Beni Suef",
                "المنيا" to "Minya",
                "أسيوط" to "Asyut",
                "سوهاج" to "Sohag",
                "قنا" to "Qena",
                "الأقصر" to "Luxor",
                "أسوان" to "Aswan",
                "البحر الأحمر" to "Hurghada",
                "الوادي الجديد" to "Kharga",
                "مطروح" to "Marsa Matruh",
                "شمال سيناء" to "Arish",
                "جنوب سيناء" to "Sharm El Sheikh",
            )
            "AE" -> listOf(
                "أبوظبي" to "Abu Dhabi",
                "دبي" to "Dubai",
                "الشارقة" to "Sharjah",
                "عجمان" to "Ajman",
                "أم القيوين" to "Umm Al Quwain",
                "رأس الخيمة" to "Ras Al Khaimah",
                "الفجيرة" to "Fujairah",
            )
            "JO" -> listOf(
                "عمّان" to "Amman",
                "إربد" to "Irbid",
                "الزرقاء" to "Zarqa",
                "البلقاء" to "Salt",
                "مادبا" to "Madaba",
                "المفرق" to "Mafraq",
                "جرش" to "Jerash",
                "عجلون" to "Ajloun",
                "الكرك" to "Karak",
                "الطفيلة" to "Tafilah",
                "معان" to "Maan",
                "العقبة" to "Aqaba",
            )
            "SY" -> listOf(
                "دمشق" to "Damascus",
                "ريف دمشق" to "Douma",
                "حلب" to "Aleppo",
                "حمص" to "Homs",
                "حماة" to "Hama",
                "اللاذقية" to "Latakia",
                "طرطوس" to "Tartus",
                "إدلب" to "Idlib",
                "دير الزور" to "Deir ez-Zor",
                "الحسكة" to "Al-Hasakah",
                "الرقة" to "Raqqa",
                "درعا" to "Daraa",
                "السويداء" to "As-Suwayda",
                "القنيطرة" to "Quneitra",
            )
            "LB" -> listOf(
                "بيروت" to "Beirut",
                "جبل لبنان" to "Jounieh",
                "لبنان الشمالي" to "Tripoli",
                "عكار" to "Halba",
                "البقاع" to "Zahle",
                "بعلبك الهرمل" to "Baalbek",
                "لبنان الجنوبي" to "Sidon",
                "النبطية" to "Nabatieh",
            )
            "PS" -> listOf(
                "القدس" to "Jerusalem",
                "رام الله والبيرة" to "Ramallah",
                "نابلس" to "Nablus",
                "الخليل" to "Hebron",
                "بيت لحم" to "Bethlehem",
                "جنين" to "Jenin",
                "طولكرم" to "Tulkarm",
                "قلقيلية" to "Qalqilya",
                "أريحا والأغوار" to "Jericho",
                "طوباس" to "Tubas",
                "سلفيت" to "Salfit",
                "غزة" to "Gaza",
                "شمال غزة" to "Jabalia",
                "دير البلح" to "Deir al-Balah",
                "خان يونس" to "Khan Yunis",
                "رفح" to "Rafah",
            )
            "KW" -> listOf(
                "العاصمة (الكويت)" to "Kuwait City",
                "حولي" to "Hawalli",
                "الفروانية" to "Farwaniya",
                "الأحمدي" to "Ahmadi",
                "الجهراء" to "Jahra",
                "مبارك الكبير" to "Mubarak Al-Kabeer",
            )
            "QA" -> listOf(
                "الدوحة" to "Doha",
                "الريان" to "Al Rayyan",
                "الوكرة" to "Al Wakrah",
                "الخور" to "Al Khor",
                "الشمال" to "Madinat ash Shamal",
                "أم صلال" to "Umm Salal",
                "الشيحانية" to "Al Shahaniya",
                "الظعاين" to "Al Daayen",
            )
            "BH" -> listOf(
                "العاصمة (المنامة)" to "Manama",
                "المحرق" to "Muharraq",
                "الشمالية" to "Budaiya",
                "الجنوبية" to "Riffa",
            )
            "OM" -> listOf(
                "مسقط" to "Muscat",
                "ظفار (صلالة)" to "Salalah",
                "شمال الباطنة" to "Sohar",
                "جنوب الباطنة" to "Rustaq",
                "الداخلية" to "Nizwa",
                "الظاهرة" to "Ibri",
                "البريمي" to "Buraimi",
                "شمال الشرقية" to "Ibra",
                "جنوب الشرقية" to "Sur",
                "الوسطى" to "Haima",
                "مسندم" to "Khasab",
            )
            "YE" -> listOf(
                "أمانة العاصمة (صنعاء)" to "Sanaa",
                "عدن" to "Aden",
                "تعز" to "Taiz",
                "الحديدة" to "Al Hudaydah",
                "حضرموت (المكلا)" to "Mukalla",
                "إب" to "Ibb",
                "ذمار" to "Dhamar",
                "مأرب" to "Marib",
                "شبوة" to "Ataq",
                "المهرة" to "Al Ghaydah",
                "صعدة" to "Saada",
                "عمران" to "Amran",
                "حجة" to "Hajjah",
                "أبين" to "Zinjibar",
                "لحج" to "Lahij",
                "الضالع" to "Dhale",
                "البيضاء" to "Al Bayda",
                "سقطرى" to "Hadibu",
            )
            "MA" -> listOf(
                "الدار البيضاء - سطات" to "Casablanca",
                "الرباط - سلا - القنيطرة" to "Rabat",
                "مراكش - آسفي" to "Marrakesh",
                "فاس - مكناس" to "Fez",
                "طنجة - تطوان - الحسيمة" to "Tangier",
                "سوس - ماسة (أكادير)" to "Agadir",
                "الشرق (وجدة)" to "Oujda",
                "بني ملال - خنيفرة" to "Beni Mellal",
                "درعة - تافيلالت" to "Errachidia",
                "كلميم - واد نون" to "Guelmim",
                "العيون - الساقية الحمراء" to "Laayoune",
                "الداخلة - وادي الذهب" to "Dakhla",
            )
            "DZ" -> listOf(
                "الجزائر العاصمة" to "Algiers",
                "وهران" to "Oran",
                "قسنطينة" to "Constantine",
                "عنابة" to "Annaba",
                "البليدة" to "Blida",
                "سطيف" to "Setif",
                "باتنة" to "Batna",
                "تلمسان" to "Tlemcen",
                "بجاية" to "Bejaia",
                "تيزي وزو" to "Tizi Ouzou",
                "ورقلة" to "Ouargla",
                "تمنراست" to "Tamanrasset",
                "بشار" to "Bechar",
                "أدرار" to "Adrar",
                "غرداية" to "Ghardaia",
                "بسكرة" to "Biskra",
            )
            "TN" -> listOf(
                "تونس العاصمة" to "Tunis",
                "أريانة" to "Ariana",
                "بن عروس" to "Ben Arous",
                "منوبة" to "Manouba",
                "نابل" to "Nabeul",
                "بنزرت" to "Bizerte",
                "سوسة" to "Sousse",
                "المنستير" to "Monastir",
                "المهدية" to "Mahdia",
                "صفاقس" to "Sfax",
                "القيروان" to "Kairouan",
                "قابس" to "Gabes",
                "مدنين" to "Medenine",
                "توزر" to "Tozeur",
                "قفصة" to "Gafsa",
                "تطاوين" to "Tataouine",
            )
            "LY" -> listOf(
                "طرابلس" to "Tripoli",
                "بنغازي" to "Benghazi",
                "مصراتة" to "Misrata",
                "الزاوية" to "Zawiya",
                "سبها" to "Sabha",
                "درنة" to "Derna",
                "طبرق" to "Tobruk",
                "سرت" to "Sirte",
                "البيضاء" to "Bayda",
                "غدامس" to "Ghadames",
            )
            "SD" -> listOf(
                "الخرطوم" to "Khartoum",
                "البحر الأحمر (بورتسودان)" to "Port Sudan",
                "الجزيرة (ود مدني)" to "Wad Madani",
                "نهر النيل (عطبرة)" to "Atbara",
                "الشمالية (دنقلا)" to "Dongola",
                "كسلا" to "Kassala",
                "القضارف" to "Gedaref",
                "شمال كردفان (الأبيض)" to "El Obeid",
                "شمال دارفور (الفاشر)" to "El Fasher",
                "جنوب دارفور (نيالا)" to "Nyala",
            )
            else -> emptyList()
        }
        return pairs.map { (ar, en) ->
            GovernorateItem(
                countryCode = code,
                arabicName = ar,
                queryName = en,
            )
        }
    }
}
