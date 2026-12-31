package io.github.mthanki.nimesha.engine

/**
 * Pure Kotlin localization dictionary for EN, Hindi (हिं), Gujarati (गुज), and Sanskrit (सं).
 * Keeps the core engine self-contained and testable on JVM without Android resources.
 */
object VedicStrings {
    private fun pick(lang: Language, en: String, hi: String, gu: String, sa: String): String =
        when (lang) {
            Language.EN -> en
            Language.HI -> hi
            Language.GU -> gu
            Language.SA -> sa
        }

    // 12 Lunar Months (Amanta/Purnimanta index 0=Chaitra..11=Phalguna)
    private val MAAS_EN = arrayOf(
        "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
        "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna"
    )
    private val MAAS_HI = arrayOf(
        "चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ़", "श्रावण", "भाद्रपद",
        "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन"
    )
    private val MAAS_GU = arrayOf(
        "ચૈત્ર", "વૈશાખ", "જેઠ", "અષાઢ", "શ્રાવણ", "ભાદરવો",
        "આસો", "કારતક", "માગશર", "પોષ", "મહા", "ફાગણ"
    )
    private val MAAS_SA = arrayOf(
        "चैत्रः", "वैशाखः", "ज्येष्ठः", "आषाढः", "श्रावणः", "भाद्रपदः",
        "आश्विनः", "कार्तिकः", "मार्गशीर्षः", "पौषः", "माघः", "फाल्गुनः"
    )

    fun maas(index: Int, isAdhik: Boolean, lang: Language): String {
        val i = index.coerceIn(0, 11)
        val base = pick(lang, MAAS_EN[i], MAAS_HI[i], MAAS_GU[i], MAAS_SA[i])
        return if (isAdhik) {
            val prefix = pick(lang, "Adhik ", "अधिक ", "અધિક ", "अधिक-")
            prefix + base
        } else base
    }

    fun paksha(paksha: Paksha, lang: Language): String = when (paksha) {
        Paksha.SHUKLA -> pick(lang, "Shukla", "शुक्ल", "સુદ", "शुक्लपक्षः")
        Paksha.KRISHNA -> pick(lang, "Krishna", "कृष्ण", "વદ", "कृष्णपक्षः")
    }

    // 1..15 Tithi names (index 0..14)
    private val TITHI_NUM_EN = arrayOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi"
    )
    private val TITHI_NUM_HI = arrayOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी"
    )
    private val TITHI_NUM_GU = arrayOf(
        "પડવો", "બીજ", "ત્રીજ", "ચોથ", "પાંચમ",
        "છઠ્ઠ", "સાતમ", "આઠમ", "નોમ", "દશમ",
        "અગિયારસ", "બારસ", "તેરસ", "ચૌદશ"
    )
    private val TITHI_NUM_SA = arrayOf(
        "प्रतिपत्", "द्वितीया", "तृतीया", "चतुर्थी", "पञ्चमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी"
    )

    fun tithi(tithi: TithiInfo, lang: Language): String {
        return when (tithi.index) {
            14 -> pick(lang, "Purnima", "पूर्णिमा", "પૂનમ", "पूर्णिमा")
            29 -> pick(lang, "Amavasya", "अमावस्या", "અમાસ", "अमावस्या")
            else -> {
                val n = (tithi.numberInPaksha - 1).coerceIn(0, 13)
                pick(lang, TITHI_NUM_EN[n], TITHI_NUM_HI[n], TITHI_NUM_GU[n], TITHI_NUM_SA[n])
            }
        }
    }

    fun tithiShort(tithi: TithiInfo, lang: Language): String {
        val p = when (tithi.paksha) {
            Paksha.SHUKLA -> pick(lang, "Shukla", "शुक्ल", "સુદ", "शुक्ल")
            Paksha.KRISHNA -> pick(lang, "Krishna", "कृष्ण", "વદ", "कृष्ण")
        }
        return if (tithi.index == 14 || tithi.index == 29) {
            tithi(tithi, lang)
        } else {
            "$p ${tithi(tithi, lang)}"
        }
    }

    // 7 Varas (0=Sun..6=Sat)
    private val VARA_EN = arrayOf(
        "Ravivara", "Somavara", "Mangalavara", "Budhavara", "Guruvara", "Shukravara", "Shanivara"
    )
    private val VARA_HI = arrayOf(
        "रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"
    )
    private val VARA_GU = arrayOf(
        "રવિવાર", "સોમવાર", "મંગળવાર", "બુધવાર", "ગુરુવાર", "શુક્રવાર", "શનિવાર"
    )
    private val VARA_SA = arrayOf(
        "रविवासरः", "सोमवासरः", "मङ्गलवासरः", "बुधवासरः", "गुरुवासरः", "शुक्रवासरः", "शनिवासरः"
    )

    fun vara(index: Int, lang: Language): String {
        val i = index.coerceIn(0, 6)
        return pick(lang, VARA_EN[i], VARA_HI[i], VARA_GU[i], VARA_SA[i])
    }

    // 27 Nakshatras
    private val NAK_EN = arrayOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", "Punarvasu", "Pushya",
        "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta", "Chitra", "Swati",
        "Vishakha", "Anuradha", "Jyeshtha", "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana",
        "Dhanishta", "Shatabhisha", "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )
    private val NAK_HI = arrayOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा", "पुनर्वसु", "पुष्य",
        "आश्लेषा", "मघा", "पूर्वाफाल्गुनी", "उत्तराफाल्गुनी", "हस्त", "चित्रा", "स्वाति",
        "विशाखा", "अनुराधा", "ज्येष्ठा", "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण",
        "धनिष्ठा", "शतभिषा", "पूर्वभाद्रपद", "उत्तरभाद्रपद", "रेवती"
    )
    private val NAK_GU = arrayOf(
        "અશ્વિની", "ભરણી", "કૃતિકા", "રોહિણી", "મૃગશીર્ષ", "આર્દ્રા", "પુનર્વસુ", "પુષ્ય",
        "આશ્લેષા", "મઘા", "પૂર્વાફાલ્ગુની", "ઉત્તરાફાલ્ગુની", "હસ્ત", "ચિત્રા", "સ્વાતિ",
        "વિશાખા", "અનુરાધા", "જ્યેષ્ઠા", "મૂળ", "પૂર્વાષાઢા", "ઉત્તરાષાઢા", "શ્રવણ",
        "ધનિષ્ઠા", "શતભિષા", "પૂર્વાભાદ્રપદ", "ઉત્તરાભાદ્રપદ", "રેવતી"
    )
    private val NAK_SA = arrayOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशीर्षम्", "आर्द्रा", "पुनर्वसुः", "पुष्यः",
        "आश्लेषा", "मघा", "पूर्वफल्गुनी", "उत्तरफल्गुनी", "हस्तः", "चित्रा", "स्वाती",
        "विशाखा", "अनुराधा", "ज्येष्ठा", "मूलम्", "पूर्वाषाढा", "उत्तराषाढा", "श्रवणः",
        "धनिष्ठा", "शतभिषा", "पूर्वभाद्रपदा", "उत्तरभाद्रपदा", "रेवती"
    )

    fun nakshatra(index: Int, lang: Language): String {
        val i = index.coerceIn(0, 26)
        return pick(lang, NAK_EN[i], NAK_HI[i], NAK_GU[i], NAK_SA[i])
    }

    // 27 Yogas
    private val YOGA_EN = arrayOf(
        "Vishkumbha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma", "Dhriti",
        "Shula", "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra", "Siddhi",
        "Vyatipata", "Variyan", "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla",
        "Brahma", "Indra", "Vaidhriti"
    )
    private val YOGA_HI = arrayOf(
        "विष्कुम्भ", "प्रीति", "आयुष्मान", "सौभाग्य", "शोभन", "अतिगण्ड", "सुकर्मा", "धृति",
        "शूल", "गण्ड", "वृद्धि", "ध्रुव", "व्याघात", "हर्षण", "वज्र", "सिद्धि",
        "व्यतीपात", "वरीयान", "परिघ", "शिव", "सिद्ध", "साध्य", "शुभ", "शुक्ल",
        "ब्रह्म", "इन्द्र", "वैधृति"
    )
    private val YOGA_GU = arrayOf(
        "વિષ્કુંભ", "પ્રીતિ", "આયુષ્માન", "સૌભાગ્ય", "શોભન", "અતિગંડ", "સુકર્મા", "ધૃતિ",
        "શૂલ", "ગંડ", "વૃદ્ધિ", "ધ્રુવ", "વ્યાઘાત", "હર્ષણ", "વજ્ર", "સિદ્ધિ",
        "વ્યતીપાત", "વરીયાન", "પરિઘ", "શિવ", "સિદ્ધ", "સાધ્ય", "શુભ", "શુક્લ",
        "બ્રહ્મ", "ઇન્દ્ર", "વૈધૃતિ"
    )

    fun yoga(index: Int, lang: Language): String {
        val i = index.coerceIn(0, 26)
        return pick(lang, YOGA_EN[i], YOGA_HI[i], YOGA_GU[i], YOGA_HI[i])
    }

    // 11 Karanas
    private val KARANA_EN = arrayOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti (Bhadra)",
        "Shakuni", "Chatushpada", "Naga", "Kimstughna"
    )
    private val KARANA_HI = arrayOf(
        "बव", "बालव", "कौलव", "तैतिल", "गर", "वणिज", "विष्टि (भद्रा)",
        "शकुनि", "चतुष्पाद", "नाग", "किंस्तुघ्न"
    )
    private val KARANA_GU = arrayOf(
        "બવ", "બાલવ", "કૌલવ", "તૈતિલ", "ગર", "વણિજ", "વિષ્ટિ (ભદ્રા)",
        "શકુનિ", "ચતુષ્પાદ", "નાગ", "કિંસ્તુઘ્ન"
    )

    fun karana(nameIndex: Int, lang: Language): String {
        val i = nameIndex.coerceIn(0, 10)
        return pick(lang, KARANA_EN[i], KARANA_HI[i], KARANA_GU[i], KARANA_HI[i])
    }

    // 30 Named Muhurtas (0..14 Day, 15..29 Night)
    private val MUHURTA_EN = arrayOf(
        "Rudra", "Ahi", "Mitra", "Pitri", "Vasu", "Varaha", "Vishvedeva", "Abhijit (Vidhi)",
        "Satmukhi", "Puruhuta", "Vahini", "Naktankara", "Varuna", "Aryaman", "Bhaga",
        "Girisha", "Ajapada", "Ahirbudhnya", "Pushan", "Ashwini", "Yama", "Agni", "Vidhatri",
        "Chanda", "Aditi", "Jiva", "Vishnu", "Yumigadyuti", "Brahma", "Samudra"
    )
    private val MUHURTA_HI = arrayOf(
        "रुद्र", "आहि", "मित्र", "पितृ", "वसु", "वराह", "विश्वेदेव", "अभिजित् (विधि)",
        "सतमुखी", "पुरुहूत", "वाहिनी", "नक्तनकर", "वरुण", "अर्यमन", "भग",
        "गिरीश", "अजपाद", "अहिर्बुध्न्य", "पूषा", "अश्विनी", "यम", "अग्नि", "विधातृ",
        "चण्ड", "अदिति", "जीव", "विष्णु", "युमिगद्युति", "ब्रह्म", "समुद्र"
    )
    private val MUHURTA_GU = arrayOf(
        "રુદ્ર", "આહિ", "મિત્ર", "પિતૃ", "વસુ", "વરાહ", "વિશ્વેદેવ", "અભિજિત્ (વિધિ)",
        "સતમુખી", "પુરુહૂત", "વાહિની", "નક્તનકર", "વરુણ", "અર્યમન", "ભગ",
        "ગિરીશ", "અજપાદ", "અહિર્બુધ્ન્ય", "પૂષા", "અશ્વિની", "યમ", "અગ્નિ", "વિધાતૃ",
        "ચંડ", "અદિતિ", "જીવ", "વિષ્ણુ", "યુમિગદ્યુતિ", "બ્રહ્મ", "સમુદ્ર"
    )

    fun muhurta(index: Int, lang: Language): String {
        val i = index.coerceIn(0, 29)
        return pick(lang, MUHURTA_EN[i], MUHURTA_HI[i], MUHURTA_GU[i], MUHURTA_HI[i])
    }

    // 7 Choghadiyas (0=Udveg, 1=Amrit, 2=Rog, 3=Labh, 4=Shubh, 5=Chal, 6=Kaal)
    private val CHOGHADIYA_EN = arrayOf("Udveg", "Amrit", "Rog", "Labh", "Shubh", "Chal", "Kaal")
    private val CHOGHADIYA_HI = arrayOf("उद्वेग", "अमृत", "रोग", "लाभ", "शुभ", "चल", "काल")
    private val CHOGHADIYA_GU = arrayOf("ઉદ્વેગ", "અમૃત", "રોગ", "લાભ", "શુભ", "ચલ", "કાળ")
    private val CHOGHADIYA_SA = arrayOf("उद्वेगः", "अमृतम्", "रोगः", "लाभः", "शुभम्", "चलम्", "कालः")

    fun choghadiya(nameIndex: Int, lang: Language): String {
        val i = nameIndex.coerceIn(0, 6)
        return pick(lang, CHOGHADIYA_EN[i], CHOGHADIYA_HI[i], CHOGHADIYA_GU[i], CHOGHADIYA_SA[i])
    }

    // 7 Hora Lords (Chaldean: 0=Sun, 1=Venus, 2=Mercury, 3=Moon, 4=Saturn, 5=Jupiter, 6=Mars)
    private val HORA_EN = arrayOf("Surya", "Shukra", "Budha", "Chandra", "Shani", "Guru", "Mangala")
    private val HORA_HI = arrayOf("सूर्य", "शुक्र", "बुध", "चन्द्र", "शनि", "गुरु", "मंगल")
    private val HORA_GU = arrayOf("સૂર્ય", "શુક્ર", "બુધ", "ચંદ્ર", "શનિ", "ગુરુ", "મંગળ")

    fun hora(nameIndex: Int, lang: Language): String {
        val i = nameIndex.coerceIn(0, 6)
        return pick(lang, HORA_EN[i], HORA_HI[i], HORA_GU[i], HORA_HI[i])
    }

    // 8 Prahars (0..3 Day, 4..7 Night)
    private val PRAHAR_EN = arrayOf(
        "Day Prahar 1 (Pratah)", "Day Prahar 2 (Sangava)",
        "Day Prahar 3 (Madhyahna)", "Day Prahar 4 (Aparahna)",
        "Night Prahar 1 (Sayahna)", "Night Prahar 2 (Pradosh/Nishita)",
        "Night Prahar 3 (Triyama)", "Night Prahar 4 (Usha)"
    )
    private val PRAHAR_HI = arrayOf(
        "दिन प्रहर १ (प्रातः)", "दिन प्रहर २ (संगव)",
        "दिन प्रहर ३ (मध्याह्न)", "दिन प्रहर ४ (अपराह्ण)",
        "रात्रि प्रहर १ (सायाह्न)", "रात्रि प्रहर २ (निशीथ)",
        "रात्रि प्रहर ३ (त्रियामा)", "रात्रि प्रहर ४ (उषा)"
    )
    private val PRAHAR_GU = arrayOf(
        "દિવસ પ્રહર ૧ (પ્રાતઃ)", "દિવસ પ્રહર ૨ (સંગવ)",
        "દિવસ પ્રહર ૩ (મધ્યાહ્ન)", "દિવસ પ્રહર ૪ (અપરાહ્ણ)",
        "રાત્રિ પ્રહર ૧ (સાયાહ્ન)", "રાત્રિ પ્રહર ૨ (નિશીથ)",
        "રાત્રિ પ્રહર ૩ (ત્રિયામા)", "રાત્રિ પ્રહર ૪ (ઉષા)"
    )

    fun prahar(index: Int, lang: Language): String {
        val i = index.coerceIn(0, 7)
        return pick(lang, PRAHAR_EN[i], PRAHAR_HI[i], PRAHAR_GU[i], PRAHAR_HI[i])
    }

    // 6 Ritus
    private val RITU_EN = arrayOf("Vasanta", "Grishma", "Varsha", "Sharad", "Hemanta", "Shishira")
    private val RITU_HI = arrayOf("वसंत", "ग्रीष्म", "वर्षा", "शरद", "हेमंत", "शिशिर")
    private val RITU_GU = arrayOf("વસંત", "ગ્રીષ્મ", "વર્ષા", "શરદ", "હેમંત", "શિશિર")
    private val RITU_SA = arrayOf("वसन्तः", "ग्रीष्मः", "वर्षा", "शरद्", "हेमन्तः", "शिशिरः")

    fun ritu(index: Int, lang: Language): String {
        val i = index.coerceIn(0, 5)
        return pick(lang, RITU_EN[i], RITU_HI[i], RITU_GU[i], RITU_SA[i])
    }

    fun ayana(index: Int, lang: Language): String =
        if (index == 0) pick(lang, "Uttarayana", "उत्तरायण", "ઉત્તરાયણ", "उत्तरायणम्")
        else pick(lang, "Dakshinayana", "दक्षिणायन", "દક્ષિણાયન", "दक्षिणायनम्")

    // 60 Samvatsaras (0=Prabhava..59=Akshaya)
    private val SAMVATSARA_EN = arrayOf(
        "Prabhava", "Vibhava", "Shukla", "Pramoda", "Prajapati", "Angirasa", "Shrimukha", "Bhava",
        "Yuva", "Dhatri", "Ishvara", "Bahudhanya", "Pramathi", "Vikrama", "Vrisha", "Chitrabhanu",
        "Svabhanu", "Tarana", "Parthiva", "Vyaya", "Sarvajit", "Sarvadhari", "Virodhi", "Vikrita",
        "Khara", "Nandana", "Vijaya", "Jaya", "Manmatha", "Durmukhi", "Hevilambi", "Vilambi",
        "Vikari", "Sharvari", "Plava", "Shubhakrit", "Shobhakrit", "Krodhi", "Vishvavasu", "Parabhava",
        "Plavanga", "Kilaka", "Saumya", "Sadharana", "Virodhikrit", "Paridhavi", "Pramadicha", "Ananda",
        "Rakshasa", "Nala", "Pingala", "Kalayukti", "Siddharthi", "Raudra", "Durmati", "Dundubhi",
        "Rudhirodgari", "Raktakshi", "Krodhana", "Akshaya"
    )
    private val SAMVATSARA_HI = arrayOf(
        "प्रभव", "विभव", "शुक्ल", "प्रमोद", "प्रजापति", "अंगिरस", "श्रीमुख", "भाव",
        "युवा", "धाता", "ईश्वर", "बहुधान्य", "प्रमाथी", "विक्रम", "वृष", "चित्रभानु",
        "स्वभानु", "तारण", "पार्थिव", "व्यय", "सर्वजित", "सर्वधारी", "विरोधी", "विकृत",
        "खर", "नन्दन", "विजय", "जय", "मन्मथ", "दुर्मुखी", "हेविलम्बी", "विलम्बी",
        "विकारी", "शार्वरी", "प्लव", "शुभकृत", "शोभकृत", "क्रोधी", "विश्वावसु", "पराभव",
        "प्लवंग", "कीलक", "सौम्य", "साधारण", "विरोधिकृत", "परिधावी", "प्रमादीच", "आनन्द",
        "राक्षस", "नल", "पिंगल", "कालयुक्ति", "सिद्धार्थी", "रौद्र", "दुर्मति", "दुन्दुभि",
        "रुधिरोद्गारी", "रक्ताक्षी", "क्रोधन", "अक्षय"
    )

    private val SAMVATSARA_GU = arrayOf(
        "પ્રભવ", "વિભવ", "શુક્લ", "પ્રમોદ", "પ્રજાપતિ", "અંગિરસ", "શ્રીમુખ", "ભાવ",
        "યુવા", "ધાતા", "ઈશ્વર", "બહુધાન્ય", "પ્રમાથી", "વિક્રમ", "વૃષ", "ચિત્રભાનુ",
        "સ્વભાનુ", "તારણ", "પાર્થિવ", "વ્યય", "સર્વજિત", "સર્વધારી", "વિરોધી", "વિકૃત",
        "ખર", "નંદન", "વિજય", "જય", "મન્મથ", "દુર્મુખી", "હેવિલંબી", "વિલંબી",
        "વિકારી", "શાર્વરી", "પ્લવ", "શુભકૃત", "શોભકૃત", "ક્રોધી", "વિશ્વાવસુ", "પરાભવ",
        "પ્લવંગ", "કીલક", "સૌમ્ય", "સાધારણ", "વિરોધિકૃત", "પરિધાવી", "પ્રમાદીચ", "આનંદ",
        "રાક્ષસ", "નલ", "પિંગલ", "કાલયુક્તિ", "સિદ્ધાર્થી", "રૌદ્ર", "દુર્મતિ", "દુંદુભિ",
        "રુધિરોદ્ગારી", "રક્તાક્ષી", "ક્રોધન", "અક્ષય"
    )

    fun samvatsara(index: Int, lang: Language): String {
        val i = ((index % 60) + 60) % 60
        return pick(lang, SAMVATSARA_EN[i], SAMVATSARA_HI[i], SAMVATSARA_GU[i], SAMVATSARA_HI[i])
    }

    // 12 Rashis
    private val RASHI_EN = arrayOf(
        "Mesha", "Vrishabha", "Mithuna", "Karkata", "Simha", "Kanya",
        "Tula", "Vrishchika", "Dhanu", "Makara", "Kumbha", "Meena"
    )
    private val RASHI_HI = arrayOf(
        "मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या",
        "तुला", "वृश्चिक", "धनु", "मकर", "कुम्भ", "मीन"
    )
    private val RASHI_GU = arrayOf(
        "મેષ", "વૃષભ", "મિથુન", "કર્ક", "સિંહ", "કન્યા",
        "તુલા", "વૃશ્ચિક", "ધનુ", "મકર", "કુંભ", "મીન"
    )

    fun rashi(index: Int, lang: Language): String {
        val i = index.coerceIn(0, 11)
        return pick(lang, RASHI_EN[i], RASHI_HI[i], RASHI_GU[i], RASHI_HI[i])
    }

    fun vratTitle(key: String, lang: Language): String = when (key) {
        "ekadashi" -> pick(lang, "Ekadashi", "एकादशी", "એકાદશી", "एकादशी")
        "purnima" -> pick(lang, "Purnima", "पूर्णिमा", "પૂનમ", "पूर्णिमा")
        "amavasya" -> pick(lang, "Amavasya", "अमावस्या", "અમાસ", "अमावस्या")
        "pradosh" -> pick(lang, "Pradosh Vrat", "प्रदोष व्रत", "પ્રદોષ વ્રત", "प्रदोषव्रतम्")
        "sankashti" -> pick(lang, "Sankashti Chaturthi", "संकष्टी चतुर्थी", "સંકષ્ટી ચોથ", "सङ्कष्टी चतुर्थी")
        "makar_sankranti" -> pick(lang, "Makar Sankranti", "मकर संक्रांति", "મકરસંક્રાંતિ (ઉત્તરાયણ)", "मकरसङ्क्रान्तिः")
        "maha_shivaratri" -> pick(lang, "Maha Shivaratri", "महाशिवरात्रि", "મહાશિવરાત્રિ", "महाशिवरात्रिः")
        "holika_dahan" -> pick(lang, "Holika Dahan", "होलिका दहन", "હોલિકા દહન", "होलिकादहनम्")
        "gudi_padwa" -> pick(lang, "Chaitra Navratri / Ugadi", "चैत्र नवरात्रि / गुड़ी पड़वा", "ચૈત્ર નવરાત્રિ / ગુડી પડવો", "चैत्रनवरात्रिः / युगादिः")
        "ram_navami" -> pick(lang, "Ram Navami", "राम नवमी", "રામ નવમી", "रामनवमी")
        "akshaya_tritiya" -> pick(lang, "Akshaya Tritiya", "अक्षय तृतीया", "અક્ષય તૃતીયા", "अक्षयतृतीया")
        "guru_purnima" -> pick(lang, "Guru Purnima", "गुरु पूर्णिमा", "ગુરુ પૂર્ણિમા", "गुरुपूर्णिमा")
        "raksha_bandhan" -> pick(lang, "Raksha Bandhan", "रक्षाबंधन", "રક્ષાબંધન", "रक्षाबन्धनम्")
        "janmashtami" -> pick(lang, "Janmashtami", "जन्माष्टमी", "જન્માષ્ટમી", "जन्माष्टमी")
        "ganesh_chaturthi" -> pick(lang, "Ganesh Chaturthi", "गणेश चतुर्थी", "ગણેશ ચતુર્થી", "गणेशचतुर्थी")
        "sharad_navratri" -> pick(lang, "Sharad Navratri", "शारदीय नवरात्रि", "શરદ નવરાત્રિ", "शरन्नवरात्रिः")
        "dussehra" -> pick(lang, "Dussehra", "दशहरा", "દશેરા", "विजयादशमी")
        "diwali" -> pick(lang, "Diwali", "दीपावली", "દિવાળી", "दीपावली")
        "bestu_varsh" -> pick(lang, "Bestu Varsh (New Year)", "नव वर्ष (कार्तिक)", "બેસતું વર્ષ", "नूतनवर्षम्")
        else -> key
    }

    // Core UI labels
    fun label(key: String, lang: Language): String = when (key) {
        "app_name" -> pick(lang, "Nimesha", "निमेष", "નિમેષ", "निमेषः")
        "tab_now" -> pick(lang, "Now", "अभी", "અત્યારે", "अद्य")
        "tab_timeline" -> pick(lang, "Timeline", "चक्र", "ચક્ર", "चक्रम्")
        "tab_calendar" -> pick(lang, "Calendar", "पंचांग", "પંચાંગ", "पञ्चाङ्गम्")
        "tab_guide" -> pick(lang, "Guide", "ज्ञान", "માર્ગ", "ज्ञानम्")
        "tab_settings" -> pick(lang, "Settings", "सेटिंग्स", "સેટિંગ્સ", "विन्यासः")
        "muhurta" -> pick(lang, "Muhurta", "मुहूर्त", "મુહૂર્ત", "मुहूर्तः")
        "kala" -> pick(lang, "Kala", "कला", "કલા", "कला")
        "kashtha" -> pick(lang, "Kashtha", "काष्ठा", "કાષ્ઠા", "काष्ठा")
        "nimesha" -> pick(lang, "Nimesha", "निमेष", "નિમેષ", "निमेषः")
        "ghati" -> pick(lang, "Ghati", "घटी", "ઘટી", "घटी")
        "pala" -> pick(lang, "Pala", "पल", "પળ", "पलम्")
        "vipala" -> pick(lang, "Vipala", "विपल", "વિપળ", "विपलम्")
        "puranic" -> pick(lang, "Puranic", "पौराणिक", "પૌરાણિક", "पौराणिकम्")
        "siddhantic" -> pick(lang, "Siddhantic", "सिद्धान्त", "સિદ્ધાંત", "सिद्धान्तः")
        "sunrise" -> pick(lang, "Sunrise", "सूर्योदय", "સૂર્યોદય", "सूर्योदयः")
        "sunset" -> pick(lang, "Sunset", "सूर्यास्त", "સૂર્યાસ્ત", "सूर्यास्तः")
        "tithi" -> pick(lang, "Tithi", "तिथि", "તિથિ", "तिथिः")
        "nakshatra" -> pick(lang, "Nakshatra", "नक्षत्र", "નક્ષત્ર", "नक्षत्रम्")
        "pada" -> pick(lang, "Pada", "पाद", "ચરણ", "पादः")
        "yoga" -> pick(lang, "Yoga", "योग", "યોગ", "योगः")
        "karana" -> pick(lang, "Karana", "करण", "કરણ", "करणम्")
        "vara" -> pick(lang, "Vara", "वार", "વાર", "वासरः")
        "maas" -> pick(lang, "Maas", "मास", "માસ", "मासः")
        "paksha" -> pick(lang, "Paksha", "पक्ष", "પક્ષ", "पक्षः")
        "ayana" -> pick(lang, "Ayana", "अयन", "અયન", "अयनम्")
        "ritu" -> pick(lang, "Ritu", "ऋतु", "ઋતુ", "ऋतुः")
        "vikram_samvat" -> pick(lang, "Vikram Samvat", "विक्रम संवत्", "વિક્રમ સંવત", "विक्रमसंवत्")
        "shaka_samvat" -> pick(lang, "Shaka Samvat", "शक संवत्", "શક સંવત", "शकसंवत्")
        "samvatsara" -> pick(lang, "Samvatsara", "संवत्सर", "સંવત્સર", "संवत्सरः")
        "choghadiya" -> pick(lang, "Choghadiya", "चौघड़िया", "ચોઘડિયા", "चतुर्घटिका")
        "rahu_kaal" -> pick(lang, "Rahu Kaal", "राहु काल", "રાહુ કાળ", "राहुकालः")
        "yamaganda" -> pick(lang, "Yamaganda", "यमगण्ड", "યમગંડ", "यमगण्डः")
        "gulika" -> pick(lang, "Gulika Kaal", "गुलिक काल", "ગુલિક કાળ", "गुलिककालः")
        "hora" -> pick(lang, "Hora", "होरा", "હોરા", "होरा")
        "prahar" -> pick(lang, "Prahar", "प्रहर", "પ્રહર", "प्रहरः")
        "brahma_muhurta" -> pick(lang, "Brahma Muhurta", "ब्रह्म मुहूर्त", "બ્રહ્મ મુહૂર્ત", "ब्रह्ममुहूर्तः")
        "abhijit_muhurta" -> pick(lang, "Abhijit Muhurta", "अभिजित् मुहूर्त", "અભિજિત્ મુહૂર્ત", "अभिजिन्मुहूर्तः")
        "until" -> pick(lang, "until", "तक", "સુધી", "पर्यन्तम्")
        "desk_clock" -> pick(lang, "Desk Clock", "डेस्क घड़ी", "ડેસ્ક ઘડિયાળ", "पीठघटी")
        "night_mode" -> pick(lang, "Red Night", "लाल रात्रि", "લાલ રાત્રિ", "रक्तरात्रिः")
        "vrat_today" -> pick(lang, "Vrat & Observances", "व्रत एवं पर्व", "વ્રત અને તહેવાર", "व्रतानि")
        "no_vrat" -> pick(lang, "No major Vrat today", "आज कोई प्रमुख व्रत नहीं", "આજે કોઈ મુખ્ય વ્રત નથી", "अद्य मुख्यव्रतं नास्ति")
        "widget_note_title" -> pick(
            lang,
            "Widget battery note",
            "विजेट बैटरी सूचना",
            "વિજેટ બેટરી નોંધ",
            "विजेट्-विद्युत्-सूचना"
        )
        "widget_note_body" -> pick(
            lang,
            "The ~213 ms Nimesha pulse runs live inside the app and Desk Clock. Home-screen widgets use zero-wakeup Chronometer countdowns and refresh only at exact Muhurta, Choghadiya, Tithi, and sunrise boundaries for near-zero battery drain.",
            "~213 ms निमेष स्पंदन ऐप और डेस्क घड़ी में लाइव चलता है। होम-स्क्रीन विजेट शून्य-वेकअप काउंटडाउन और सटीक मुहूर्त/चौघड़िया/तिथि सीमाओं पर अपडेट होते हैं ताकि बैटरी लगभग शून्य खर्च हो।",
            "~213 ms નિમેષ સ્પંદન એપ અને ડેસ્ક ઘડિયાળમાં લાઈવ ચાલે છે. હોમ-સ્ક્રીન વિજેટ બેટરી બચાવવા માટે ઝીરો-વેકઅપ કાઉન્ટડાઉન અને મુહૂર્ત/ચોઘડિયા/તિથિ બદલાય ત્યારે જ અપડેટ થાય છે.",
            "~213 ms निमेषस्पन्दनं केवलम् अनुप्रयोगे पीठघट्यां च प्रत्यक्षं चलति। गृहपटलविजेटाः विद्युत्संरक्षणाय मुहूर्त-चतुर्घटिका-तिथि-सीमासु एव नवीक्रियन्ते।"
        )
        "day" -> pick(lang, "Day", "दिन", "દિવસ", "दिनम्")
        "night" -> pick(lang, "Night", "रात्रि", "રાત્રિ", "रात्रिः")
        "vs_short" -> pick(lang, "VS", "वि.सं.", "વિ.સં.", "वि.सं.")
        "era_header" -> pick(lang, "Samvat & Era", "संवत् एवं संवत्सर", "સંવત અને યુગ", "संवत्सरादि")
        "kartikadi" -> pick(lang, "Kartikadi", "कार्तिकादि", "કારતકાદિ", "कार्तिकादि")
        "chaitradi" -> pick(lang, "Chaitradi", "चैत्रादि", "ચૈત્રાદિ", "चैत्रादि")
        "amanta" -> pick(lang, "Amanta", "अमांत", "અમાંત", "अमान्त")
        "purnimanta" -> pick(lang, "Purnimanta", "पूर्णिमांत", "પૂર્ણિમાંત", "पूर्णिमान्त")
        "panchang" -> pick(lang, "Panchang", "पंचांग", "પંચાંગ", "पञ्चाङ्गम्")
        "rashi_sun_moon" -> pick(lang, "Rashi (Sun / Moon)", "राशि (सूर्य / चन्द्र)", "રાશિ (સૂર્ય / ચંદ્ર)", "राशिः (सूर्य/चन्द्र)")
        "sacred_windows" -> pick(lang, "Sacred & Caution Windows", "शुभ एवं अशुभ काल", "શુભ અને અશુભ કાળ", "शुभाशुभकालाः")
        "smarta" -> pick(lang, "Smarta", "स्मार्त", "સ્માર્ત", "स्मार्त")
        "vaishnava" -> pick(lang, "Vaishnava", "वैष्णव", "વૈષ્ણવ", "वैष्णव")
        "vp_source" -> pick(lang, "Vishnu Purana 1.3", "विष्णु पुराण १.३", "વિષ્ણુ પુરાણ ૧.૩", "विष्णुपुराणम् १.३")
        "ss_source" -> pick(lang, "Surya Siddhanta", "सूर्य सिद्धान्त", "સૂર્ય સિદ્ધાંત", "सूर्यसिद्धान्तः")
        "nimeshas_unit" -> pick(lang, "Nimeshas", "निमेष", "નિમેષ", "निमेषाः")
        "vipalas_unit" -> pick(lang, "Vipalas", "विपल", "વિપળ", "विपलानि")
        "today" -> pick(lang, "Today", "आज", "આજે", "अद्य")
        "ekadashi" -> pick(lang, "Ekadashi", "एकादशी", "એકાદશી", "एकादशी")
        "purnima" -> pick(lang, "Purnima", "पूर्णिमा", "પૂનમ", "पूर्णिमा")
        "amavasya" -> pick(lang, "Amavasya", "अमावस्या", "અમાસ", "अमावस्या")
        "pradosh" -> pick(lang, "Pradosh", "प्रदोष", "પ્રદોષ", "प्रदोषः")
        "sankashti" -> pick(lang, "Sankashti", "संकष्टी", "સંકષ્ટી", "सङ्कष्टी")
        "now_badge" -> pick(lang, "NOW", "अभी", "અત્યારે", "अद्य")
        "abhijit_badge" -> pick(lang, "ABHIJIT", "अभिजित्", "અભિજિત્", "अभिजित्")
        "brahma_badge" -> pick(lang, "BRAHMA", "ब्रह्म", "બ્રહ્મ", "ब्रह्म")
        "switch_ghati" -> pick(lang, "Switch to Ghati", "घटी देखें", "ઘટી જુઓ", "घटीं पश्य")
        "switch_nimesha" -> pick(lang, "Switch to Nimesha", "निमेष देखें", "નિમેષ જુઓ", "निमेषं पश्य")
        "exit" -> pick(lang, "Exit", "बाहर", "બહાર", "निर्गच्छ")
        "pre_sunrise_prefix" -> pick(lang, "Pre-sunrise: Vara stays on", "सूर्योदय पूर्व: वार", "સૂર્યોદય પહેલા: વાર", "सूर्योदयात् पूर्वम्:")
        "pada_short" -> pick(lang, "P", "पा.", "ચ.", "पा.")
        "guide" -> pick(lang, "Guide", "मार्गदर्शिका", "માર્ગદર્શિકા", "मार्गदर्शिका")
        "guide_subtitle" -> pick(lang, "Plain-language explanations of every term", "हर शब्द की सरल व्याख्या", "દરેક શબ્દની સરળ સમજ", "प्रत्येकपदस्य सरलव्याख्या")
        "view_full_guide" -> pick(lang, "Open full guide", "पूरी मार्गदर्शिका खोलें", "સંપૂર્ણ માર્ગદર્શિકા ખોલો", "पूर्णमार्गदर्शिका")
        "all" -> pick(lang, "All", "सभी", "બધા", "सर्वम्")
        "time_format" -> pick(lang, "Clock Format", "समय प्रारूप", "સમય ફોર્મેટ", "कालप्रारूपम्")
        "time_12h" -> pick(lang, "12-hour (AM/PM)", "१२ घंटे (AM/PM)", "૧૨ કલાક (AM/PM)", "१२-होरा (AM/PM)")
        "time_24h" -> pick(lang, "24-hour", "२४ घंटे", "૨૪ કલાક", "२४-होरा")
        "close" -> pick(lang, "Close", "बंद करें", "બંધ કરો", "पिदधातु")
        "reference" -> pick(lang, "Reference", "संदर्भ", "સંદર્ભ", "सन्दर्भः")
        "search_guide" -> pick(lang, "Search concepts or terms...", "विषय या शब्द खोजें...", "વિષય કે શબ્દ શોધો...", "विषयं पदं वा अन्विष्यताम्...")
        "learn_more" -> pick(lang, "Learn more", "अधिक जानें", "વધુ જાણો", "अधिकं जानन्तु")
        "adhik_badge" -> pick(lang, "Adhik", "अधिक", "અધિક", "अधिक")
        "jump_month_title" -> pick(lang, "Jump to Month & Year", "माह और वर्ष चुनें", "મહિનો અને વર્ષ પસંદ કરો", "मासवर्षचयनम्")
        "reference_dict" -> pick(lang, "Reference Dictionary", "संदर्भ शब्दकोश", "સંદર્ભ શબ્દકોશ", "सन्दर्भकोशः")
        "topics_word" -> pick(lang, "topics", "विषय", "વિષયો", "विषयाः")
        "note_single" -> pick(lang, "1 note", "१ सूचना", "૧ નોંધ", "१ सूचना")
        "no_results" -> pick(lang, "No matches found", "कोई परिणाम नहीं मिला", "કોઈ પરિણામ મળ્યું નથી", "किमपि न लब्धम्")
        "cat_sub_time" -> pick(lang, "Nimesha & Ghati", "निमेष व घटी", "નિમેષ અને ઘટી", "निमेषघट्यौ")
        "cat_sub_day" -> pick(lang, "Muhurta & Kaals", "मुहूर्त व काल", "મુહૂર્ત અને કાળ", "मुहूर्तकालाः")
        "cat_sub_cal" -> pick(lang, "Tithi, Maas, Era", "तिथि, मास, संवत्", "તિથિ, માસ, સંવત", "तिथिमाससंवतः")
        "cat_sub_widget" -> pick(lang, "Battery & refresh", "बैटरी व अपडेट", "બેટરી અને અપડેટ", "विद्युत्सूचना")
        else -> key
    }

    fun weekdayShort(dayIndexSun0: Int, lang: Language): String {
        val i = dayIndexSun0.coerceIn(0, 6)
        return when (lang) {
            Language.EN -> arrayOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")[i]
            Language.HI -> arrayOf("रवि", "सोम", "मंग", "बुध", "गुरु", "शुक्र", "शनि")[i]
            Language.GU -> arrayOf("રવિ", "સોમ", "મંગ", "બુધ", "ગુરુ", "શુક્ર", "શનિ")[i]
            Language.SA -> arrayOf("रवि", "सोम", "भौम", "बुध", "गुरु", "शुक्र", "शनि")[i]
        }
    }

    fun boundaryLabel(kind: BoundaryKind, lang: Language): String = when (kind) {
        BoundaryKind.MUHURTA -> label("muhurta", lang).uppercase()
        BoundaryKind.CHOGHADIYA -> label("choghadiya", lang).uppercase()
        BoundaryKind.TITHI -> label("tithi", lang).uppercase()
        BoundaryKind.NAKSHATRA -> label("nakshatra", lang).uppercase()
        BoundaryKind.SUNRISE -> label("sunrise", lang).uppercase()
        BoundaryKind.SUNSET -> label("sunset", lang).uppercase()
        BoundaryKind.RAHU_START -> label("rahu_kaal", lang).uppercase()
        BoundaryKind.RAHU_END -> pick(lang, "RAHU END", "राहु समाप्ति", "રાહુ પૂર્ણ", "राहुसमाप्तिः")
    }
}
