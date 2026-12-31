package io.github.mthanki.nimesha.engine

enum class GuideCategory { TIME, DAY, CALENDAR, WIDGETS }

enum class GuideTopic(val category: GuideCategory) {
    TIME_PURANIC(GuideCategory.TIME),
    TIME_SIDDHANTIC(GuideCategory.TIME),
    WALL_CLOCK(GuideCategory.TIME),
    MUHURTA(GuideCategory.DAY),
    BRAHMA_ABHIJIT(GuideCategory.DAY),
    CHOGHADIYA(GuideCategory.DAY),
    CAUTION_KAALS(GuideCategory.DAY),
    HORA(GuideCategory.DAY),
    PRAHAR(GuideCategory.DAY),
    VARA_SUNRISE(GuideCategory.DAY),
    SAMVAT(GuideCategory.CALENDAR),
    SAMVATSARA(GuideCategory.CALENDAR),
    AYANA_RITU(GuideCategory.CALENDAR),
    MAAS(GuideCategory.CALENDAR),
    ADHIK_MAAS(GuideCategory.CALENDAR),
    PAKSHA(GuideCategory.CALENDAR),
    TITHI(GuideCategory.CALENDAR),
    NAKSHATRA(GuideCategory.CALENDAR),
    YOGA_KARANA(GuideCategory.CALENDAR),
    EKADASHI(GuideCategory.CALENDAR),
    WIDGET_BATTERY(GuideCategory.WIDGETS)
}

data class GuideEntry(
    val topic: GuideTopic,
    val title: String,
    val summary: String,
    val detail: String
)

/**
 * Built-in, beginner-friendly Vedic time & Panchang guide in EN, HI, GU, and SA.
 * Pure Kotlin, zero Android imports, 100% offline.
 */
object VedicGuide {
    private fun pick(lang: Language, en: String, hi: String, gu: String, sa: String): String =
        when (lang) {
            Language.EN -> en
            Language.HI -> hi
            Language.GU -> gu
            Language.SA -> sa
        }

    fun categoryLabel(cat: GuideCategory, lang: Language): String = when (cat) {
        GuideCategory.TIME -> pick(lang, "Time Scales", "काल मापन", "સમય માપન", "कालमानम्")
        GuideCategory.DAY -> pick(lang, "Day Windows", "दैनिक काल", "દૈનિક કાળ", "दैनिककालाः")
        GuideCategory.CALENDAR -> pick(lang, "Calendar Terms", "पंचांग अंग", "પંચાંગ અંગ", "पञ्चाङ्गाङ्गानि")
        GuideCategory.WIDGETS -> pick(lang, "Widgets", "विजेट", "વિજેટ", "विजेटाः")
    }

    fun allEntries(lang: Language): List<GuideEntry> =
        GuideTopic.entries.map { entry(it, lang) }

    fun entry(topic: GuideTopic, lang: Language): GuideEntry = when (topic) {
        GuideTopic.TIME_PURANIC -> GuideEntry(
            topic,
            pick(lang, "Puranic Clock (Vishnu Purana 1.3)", "पौराणिक घड़ी (विष्णु पुराण १.३)", "પૌરાણિક ઘડિયાળ (વિષ્ણુ પુરાણ ૧.૩)", "पौराणिकी घटी (विष्णुपुराणम् १.३)"),
            pick(lang, "15 Nimeshas = 1 Kashtha · 30 Kashthas = 1 Kala · 30 Kalas = 1 Muhurta · 30 Muhurtas = 1 Day", "१५ निमेष = १ काष्ठा · ३० काष्ठा = १ कला · ३० कला = १ मुहूर्त · ३० मुहूर्त = १ अहोरात्र", "૧૫ નિમેષ = ૧ કાષ્ઠા · ૩૦ કાષ્ઠા = ૧ કલા · ૩૦ કલા = ૧ મુહૂર્ત · ૩૦ મુહૂર્ત = ૧ અહોરાત્ર", "१५ निमेषाः = काष्ठा · ३० काष्ठाः = कला · ३० कलाः = मुहूर्तः · ३० मुहूर्ताः = अहोरात्रम्"),
            pick(
                lang,
                "A sunrise-to-sunrise day (Ahoratra) divides into exactly 405,000 Nimeshas — roughly 213 milliseconds per 'blink of an eye'. The dial starts at 00:00:00:00 at your local sunrise.",
                "एक सूर्योदय से अगले सूर्योदय तक के अहोरात्र में ४,०५,००० निमेष होते हैं (लगभग २१३ मिलीसेकंड प्रति निमेष)। घड़ी स्थानीय सूर्योदय पर 00:00:00:00 से प्रारंभ होती है।",
                "એક સૂર્યોદયથી બીજા સૂર્યોદય સુધીના અહોરાત્રમાં ૪,૦૫,૦૦૦ નિમેષ હોય છે (આશરે ૨૧૩ મિલીસેકંડ પ્રતિ નિમેષ). સ્થાનિક સૂર્યોદયે ઘડિયાળ 00:00:00:00 થી શરૂ થાય છે.",
                "सूर्योदयात् सूर्योदयपर्यन्तं ४,०५,००० निमेषाः भवन्ति (प्रायः २१३ मिलिसेकण्डमितः एकः निमेषः)। स्थानीयसूर्योदये 00:00:00:00 आरभ्यते।"
            )
        )
        GuideTopic.TIME_SIDDHANTIC -> GuideEntry(
            topic,
            pick(lang, "Siddhantic Clock (Ghati : Pala : Vipala)", "सिद्धान्त घड़ी (घटी : पल : विपल)", "સિદ્ધાંત ઘડિયાળ (ઘટી : પળ : વિપળ)", "सिद्धान्तघटी (घटी : पलम् : विपलम्)"),
            pick(lang, "60 Vipalas = 1 Pala · 60 Palas = 1 Ghati · 60 Ghatis = 1 Day", "६० विपल = १ पल · ६० पल = १ घटी · ६० घटी = १ अहोरात्र", "૬૦ વિપળ = ૧ પળ · ૬૦ પળ = ૧ ઘટી · ૬૦ ઘટી = ૧ અહોરાત્ર", "६० विपलानि = पलम् · ६० पलानि = घटी · ६० घट्यः = अहोरात्रम्"),
            pick(
                lang,
                "Used in Surya Siddhanta and traditional Panchangs. 1 Ghati equals ~24 minutes, 1 Pala ~24 seconds, and 1 Vipala ~0.4 seconds (216,000 Vipalas per Ahoratra).",
                "सूर्य सिद्धान्त और पारंपरिक पंचांगों की प्रणाली। १ घटी ≈ २४ मिनट, १ पल ≈ २४ सेकंड, १ विपल ≈ ०.४ सेकंड (कुल २,१६,००० विपल प्रति दिन)।",
                "સૂર્ય સિદ્ધાંત અને પરંપરાગત પંચાંગોમાં વપરાતી પદ્ધતિ. ૧ ઘટી ≈ ૨૪ મિનિટ, ૧ પળ ≈ ૨૪ સેકંડ, ૧ વિપળ ≈ ૦.૪ સેકંડ (કુલ ૨,૧૬,૦૦૦ વિપળ).",
                "सूर्यसिद्धान्ते पञ्चाङ्गेषु च प्रयुक्ता गणना। १ घटी ≈ २४ निमेषाः, १ पलम् ≈ २४ सेकण्डाः, १ विपलम् ≈ ०.४ सेकण्डः।"
            )
        )
        GuideTopic.WALL_CLOCK -> GuideEntry(
            topic,
            pick(lang, "Modern Wall Clock", "आधुनिक घड़ी समय", "આધુનિક ઘડિયાળ સમય", "आधुनिकः समयः"),
            pick(lang, "Shown alongside Vedic time so you can orient instantly.", "वैदिक समय को सहजता से समझने हेतु साथ में आधुनिक समय।", "વૈદિક સમય સરળતાથી સમજવા માટે સાથે આધુનિક સમય.", "वैदिकसमयस्य सहजज्ञानाय सह दर्शितः।"),
            pick(
                lang,
                "Switch between 12-hour AM/PM (default) and 24-hour format anytime in Settings. The preference applies across the app, Desk Clock, and both home-screen widgets.",
                "सेटिंग्स में कभी भी १२ घंटे (AM/PM) या २४ घंटे प्रारूप चुनें। यह ऐप, डेस्क घड़ी और दोनों विजेट पर लागू होता है।",
                "સેટિંગ્સમાં ક્યારેય પણ ૧૨ કલાક (AM/PM) અથવા ૨૪ કલાક પસંદ કરો. એપ, ડેસ્ક ઘડિયાળ અને બંને વિજેટ પર લાગુ પડે છે.",
                "विन्यासे १२-होरा (AM/PM) वा २४-होरा प्रारूपं चिनुत। सर्वत्र समानं प्रयुज्यते।"
            )
        )
        GuideTopic.MUHURTA -> GuideEntry(
            topic,
            pick(lang, "30 Named Muhurtas", "३० नामित मुहूर्त", "૩૦ નામાંકિત મુહૂર્ત", "३० नामानि मुहूर्ताः"),
            pick(lang, "15 daytime + 15 nighttime segments (~48 min avg).", "दिन के १५ और रात्रि के १५ खंड (औसतन ~४८ मिनट)।", "દિવસના ૧૫ અને રાત્રિના ૧૫ ભાગ (સરેરાશ ~૪૮ મિનિટ).", "दिवसस्य १५ रात्रेः १५ भागाः (प्रायः ४८ निमेषाः)।"),
            pick(
                lang,
                "Nimesha divides actual local sunrise-to-sunset into 15 equal daytime Muhurtas and sunset-to-next-sunrise into 15 nighttime Muhurtas, so winter day Muhurtas are shorter and summer ones longer.",
                "स्थानीय सूर्योदय से सूर्यास्त तक १५ समान दिन मुहूर्त और सूर्यास्त से अगले सूर्योदय तक १५ रात्रि मुहूर्त बनते हैं।",
                "સ્થાનિક સૂર્યોદયથી સૂર્યાસ્ત સુધી ૧૫ દિવસના અને સૂર્યાસ્તથી બીજા સૂર્યોદય સુધી ૧૫ રાત્રિના સમાન મુહૂર્ત બને છે.",
                "सूर्योदयात् सूर्यास्तं यावत् १५, सूर्यास्तात् सूर्योदयं यावत् १५ च समानाः भागाः।"
            )
        )
        GuideTopic.BRAHMA_ABHIJIT -> GuideEntry(
            topic,
            pick(lang, "Brahma & Abhijit Muhurta", "ब्रह्म एवं अभिजित् मुहूर्त", "બ્રહ્મ અને અભિજિત્ મુહૂર્ત", "ब्रह्म-अभिजिन्मुहूर्तौ"),
            pick(lang, "Two revered daily windows for study, prayer, and fresh starts.", "साधना, अध्ययन व शुभ प्रारंभ के दो श्रेष्ठ दैनिक काल।", "સાધના, અભ્યાસ અને શુભ આરંભ માટેના બે શ્રેષ્ઠ સમય.", "साधनायै शुभकार्यारम्भाय च श्रेष्ठौ कालौ।"),
            pick(
                lang,
                "Brahma Muhurta is the 14th night Muhurta (~96 to ~48 min before sunrise) — traditionally valued for meditation and quiet study. Abhijit Muhurta is the 8th daytime Muhurta centered around local solar noon.",
                "ब्रह्म मुहूर्त रात्रि का १४वाँ मुहूर्त है (सूर्योदय से ~९६ से ~४८ मिनट पूर्व)। अभिजित् मुहूर्त दिन का ८वाँ मुहूर्त है, जो मध्याह्न के आसपास होता है।",
                "બ્રહ્મ મુહૂર્ત રાત્રિનું ૧૪મું મુહૂર્ત છે (સૂર્યોદયથી ~૯૬ થી ~૪૮ મિનિટ પહેલા). અભિજિત્ મુહૂર્ત દિવસનું ૮મું મુહૂર્ત છે.",
                "ब्रह्ममुहूर्तः रात्रेः चतुर्दशः भागः। अभिजिन्मुहूर्तः दिवसस्य अष्टमः भागः मध्याह्ने भवति।"
            )
        )
        GuideTopic.CHOGHADIYA -> GuideEntry(
            topic,
            pick(lang, "Choghadiya (7 Types)", "चौघड़िया (७ प्रकार)", "ચોઘડિયા (૭ પ્રકાર)", "चतुर्घटिका (७ प्रकाराः)"),
            pick(lang, "8 day + 8 night practical activity windows.", "दिन के ८ और रात्रि के ८ व्यावहारिक समय खंड।", "દિવસના ૮ અને રાત્રિના ૮ વ્યવહારુ સમય ખંડ.", "दिवसस्य ८ रात्रेः ८ व्यावहारिकाः कालाः।"),
            pick(
                lang,
                "• Amrit (Best): auspicious for almost all good work.\n• Shubh (Good): ceremonies, learning, harmony.\n• Labh (Good): business, gain, starting new efforts.\n• Chal (Neutral): travel and routine tasks.\n• Udveg (Caution): avoid calm negotiations.\n• Kaal (Avoid): avoid starting important work.\n• Rog (Avoid): avoid health risks or big launches.",
                "• अमृत (सर्वोत्तम): सभी शुभ कार्यों हेतु श्रेष्ठ।\n• शुभ (उत्तम): संस्कार, अध्ययन, मंगल कार्य।\n• लाभ (उत्तम): व्यापार, लाभ व नवीन प्रारंभ।\n• चल (सामान्य): यात्रा एवं दैनिक कार्य।\n• उद्वेग (सावधानी): तनावपूर्ण निर्णय टालें।\n• काल (वर्ज्य): महत्वपूर्ण कार्य प्रारंभ न करें।\n• रोग (वर्ज्य): बड़े शुभारंभ टालें।",
                "• અમૃત (સર્વોત્તમ): બધા શુભ કાર્યો માટે શ્રેષ્ઠ.\n• શુભ (ઉત્તમ): સંસ્કાર, અભ્યાસ, મંગલ કાર્ય.\n• લાભ (ઉત્તમ): વેપાર, લાભ અને નવી શરૂઆત.\n• ચલ (સામાન્ય): મુસાફરી અને રોજિંદા કામ.\n• ઉદ્વેગ (સાવચેતી): મહત્વના નિર્ણય ટાળવા.\n• કાળ (ટાળો): મોટું નવું કાર્ય શરૂ ન કરવું.\n• રોગ (ટાળો): જોખમી શરૂઆત ટાળવી.",
                "• अमृतम् (श्रेष्ठम्) · शुभम् (उत्तमम्) · लाभः (उत्तमम्) · चलम् (सामान्यम्) · उद्वेगः, कालः, रोगः (प्रायः त्याज्याः)।"
            )
        )
        GuideTopic.CAUTION_KAALS -> GuideEntry(
            topic,
            pick(lang, "Rahu Kaal · Yamaganda · Gulika", "राहु काल · यमगण्ड · गुलिक", "રાહુ કાળ · યમગંડ · ગુલિક", "राहुकालः · यमगण्डः · गुलिकः"),
            pick(lang, "Three daily eighth-of-day caution slots.", "दिन के आठवें हिस्से में तीन दैनिक सावधानी काल।", "દિવસના આઠમા ભાગના ત્રણ દૈનિક સાવચેતી કાળ.", "दिवसस्य अष्टमांशाः त्रयः कालाः।"),
            pick(
                lang,
                "Daylight (sunrise to sunset) is split into 8 equal parts; each weekday assigns one slot to Rahu Kaal, Yamaganda, and Gulika. Traditionally, new auspicious ventures are started outside these windows.",
                "सूर्योदय से सूर्यास्त तक ८ समान भाग होते हैं। प्रत्येक वार के अनुसार एक भाग राहु काल, यमगण्ड और गुलिक कहलाता है। नए शुभ कार्य सामान्यतः इनके बाहर शुरू किए जाते हैं।",
                "સૂર્યોદયથી સૂર્યાસ્ત સુધી ૮ સરખા ભાગ થાય છે. દરેક વાર પ્રમાણે રાહુ કાળ, યમગંડ અને ગુલિક આવે છે. નવા શુભ કાર્યો સામાન્ય રીતે આ સમય બહાર શરૂ થાય છે.",
                "दिवाकालस्य अष्टसु भागेषु प्रत्येकस्मिन् वासरे राहु-यमगण्ड-गुलिककालाः निर्दिश्यन्ते।"
            )
        )
        GuideTopic.HORA -> GuideEntry(
            topic,
            pick(lang, "Hora (24 Planetary Hours)", "होरा (२४ ग्रह घंटे)", "હોરા (૨૪ ગ્રહ કલાક)", "होरा (२४ ग्रहाः)"),
            pick(lang, "12 day + 12 night hours ruled by the 7 classical planets.", "दिन के १२ और रात के १२ घंटे, ७ ग्रहों के क्रम में।", "દિવસના ૧૨ અને રાતના ૧૨ કલાક, ૭ ગ્રહોના ક્રમમાં.", "दिवा १२ रात्रौ १२ च ग्रहाहोराः।"),
            pick(
                lang,
                "Daylight (sunrise → sunset) and night (sunset → sunrise) are each split into 12 Horas (~1 h avg). The first Hora after sunrise belongs to the weekday's ruler (Sun on Sunday, Moon on Monday, etc.), then cycles: Sun → Venus → Mercury → Moon → Saturn → Jupiter → Mars.",
                "सूर्योदय से सूर्यास्त और सूर्यास्त से अगले सूर्योदय तक १२-१२ होरा होते हैं। सूर्योदय की प्रथम होरा उस वार के स्वामी ग्रह की होती है, फिर सूर्य → शुक्र → बुध → चन्द्र → शनि → गुरु → मंगल का क्रम चलता है।",
                "સૂર્યોદયથી સૂર્યાસ્ત અને રાત્રે ૧૨-૧૨ હોરા હોય છે. સૂર્યોદયની પ્રથમ હોરા તે વારના સ્વામીની હોય છે, પછી સૂર્ય → શુક્ર → બુધ → ચંદ્ર → શનિ → ગુરુ → મંગળ ક્રમ ચાલે છે.",
                "सूर्योदयात् प्रथमा होरा वारस्वामिनः भवति, ततः सूर्य-शुक्र-बुध-चन्द्र-शनि-गुरु-मङ्गलक्रमेण चलति।"
            )
        )
        GuideTopic.PRAHAR -> GuideEntry(
            topic,
            pick(lang, "Prahar (8 Watches of the Day)", "प्रहर (दिन-रात के ८ पहर)", "પ્રહર (દિવસ-રાતના ૮ પહોર)", "प्रहराः (अष्टयामाः)"),
            pick(lang, "4 day + 4 night watches (~3 hours each) — classical temple & raga rhythm.", "दिन के ४ और रात के ४ पहर (~३ घंटे प्रत्येक) — मंदिर व शास्त्रीय राग चक्र।", "દિવસના ૪ અને રાતના ૪ પહોર (~૩ કલાક) — મંદિર અને શાસ્ત્રીય રાગ ચક્ર.", "दिवा चत्वारः रात्रौ चत्वारः यामाः (~३ होराः)।"),
            pick(
                lang,
                "Day watches:\n• 1 Pratah (Early Morning): fresh start, prayer, raga Bhairav.\n• 2 Sangava (Mid-Morning): active learning, trade, gathering.\n• 3 Madhyahna (Afternoon): peak sun, nourishment, steady work.\n• 4 Aparahna (Late Afternoon): wrapping up, travel, unwinding.\n\nNight watches:\n• 1 Sayahna (Evening/Dusk): lamps, aarti, raga Yaman, family.\n• 2 Pradosh / Nishita (Pre-Midnight): quiet reflection & stillness.\n• 3 Triyama (Deep Night): deepest rest & restoration.\n• 4 Usha (Pre-Dawn): awakening into Brahma Muhurta.",
                "दिन के पहर:\n• १ प्रातः: नव प्रारंभ, प्रार्थना, राग भैरव।\n• २ संगव: अध्ययन, व्यापार व मुख्य कार्य।\n• ३ मध्याह्न: भोजन, स्थिर कार्य व पराक्रम।\n• ४ अपराह्ण: समापन, यात्रा व विश्रांति।\n\nरात्रि के पहर:\n• १ सायाह्न: दीप, आरती, राग यमन, परिवार।\n• २ निशीथ: शांति, चिंतन व विश्राम।\n• ३ त्रियामा: गहन निद्रा व पुनर्निर्माण।\n• ४ उषा: जागरण व ब्रह्म मुहूर्त की तैयारी।",
                "દિવસના પહોર:\n• ૧ પ્રાતઃ: નવી શરૂઆત, પ્રાર્થના, રાગ ભૈરવ.\n• ૨ સંગવ: અભ્યાસ, વેપાર અને મુખ્ય કામ.\n• ૩ મધ્યાહ્ન: ભોજન અને સ્થિર કાર્ય.\n• ૪ અપરાહ્ણ: કામનું સમાપન અને મુસાફરી.\n\nરાત્રિના પહોર:\n• ૧ સાયાહ્ન: દીવો, આરતી, રાગ યમન, પરિવાર.\n• ૨ નિશીથ: શાંતિ, ચિંતન અને વિશ્રામ.\n• ૩ ત્રિયામા: ગાઢ નિદ્રા.\n• ૪ ઉષા: જાગરણ અને બ્રહ્મ મુહૂર્તની તૈયારી.",
                "दिवसप्रहराः: प्रातः, संगवः, मध्याह्नः, अपराह्णः। रात्रिप्रहराः: सायाह्नः, निशीथः, त्रियामा, उषा।"
            )
        )
        GuideTopic.VARA_SUNRISE -> GuideEntry(
            topic,
            pick(lang, "Why Vara flips at Sunrise", "वार सूर्योदय पर क्यों बदलता है?", "વાર સૂર્યોદયે કેમ બદલાય છે?", "वासरः सूर्योदये परिवर्तते"),
            pick(lang, "A Vedic day runs sunrise → sunrise, not midnight → midnight.", "वैदिक दिन सूर्योदय से सूर्योदय तक होता है, मध्यरात्रि से नहीं।", "વૈદિક દિવસ સૂર્યોદયથી સૂર્યોદય સુધી હોય છે, મધ્યરાત્રિથી નહીં.", "वैदिकदिनं सूर्योदयात् सूर्योदयपर्यन्तम्।"),
            pick(
                lang,
                "At 3:00 AM on Thursday morning (before sunrise), traditional Panchang still counts it as Wednesday night (Budhavara). As soon as the Sun rises locally, the new Vara begins.",
                "गुरुवार सुबह ३:०० बजे (सूर्योदय से पहले) पंचांग में अभी भी बुधवार की रात्रि ही गिनी जाती है। स्थानीय सूर्योदय होते ही नया वार प्रारंभ होता है।",
                "ગુરુવારે સવારે ૩:૦૦ વાગ્યે (સૂર્યોદય પહેલા) પંચાંગમાં હજી બુધવારની રાત્રિ જ ગણાય છે. સ્થાનિક સૂર્યોદય થતાં નવો વાર શરૂ થાય છે.",
                "सूर्योदयात् पूर्वं पूर्ववासरः एव तिष्ठति। सूर्योदये नववासरारम्भः।"
            )
        )
        GuideTopic.SAMVAT -> GuideEntry(
            topic,
            pick(lang, "Vikram Samvat & Shaka Samvat", "विक्रम संवत् एवं शक संवत्", "વિક્રમ સંવત અને શક સંવત", "विक्रमसंवत् शकसंवत् च"),
            pick(lang, "Kartikadi (Gujarati), Chaitradi, and Shaka eras.", "कार्तिकादि (गुजराती), चैत्रादि एवं शक संवत्।", "કારતકાદિ (ગુજરાતી), ચૈત્રાદિ અને શક સંવત.", "कार्तिकादि-चैत्रादि-शकसंवत्सराः।"),
            pick(
                lang,
                "• Kartikadi VS (Gujarati default): starts on Bestu Varsh (Kartika Shukla 1, right after Diwali).\n• Chaitradi VS: starts on Chaitra Shukla 1 (~March/April). Between Chaitra and Diwali it is 1 year ahead of Kartikadi!\n• Shaka Samvat: official Indian astronomical era (Chaitra 1, trails Chaitradi VS by 135 years).",
                "• कार्तिकादि वि.सं. (गुजराती): दीपावली के बाद कार्तिक शुक्ल १ (बेसतु वर्ष) से।\n• चैत्रादि वि.सं.: चैत्र शुक्ल १ से (चैत्र से दीवाली तक कार्तिकादि से १ वर्ष आगे रहता है)।\n• शक संवत्: भारतीय राष्ट्रीय पंचांग संवत् (चैत्रादि वि.सं. से १३५ वर्ष पीछे)।",
                "• કારતકાદિ વિ.સં. (ગુજરાતી): દિવાળી પછી બેસતા વર્ષે (કારતક સુદ ૧) થી.\n• ચૈત્રાદિ વિ.સં.: ચૈત્ર સુદ ૧ થી (ચૈત્રથી દિવાળી સુધી કારતકાદિ કરતાં ૧ વર્ષ આગળ!).\n• શક સંવત: ભારતીય ખગોળીય સંવત (ચૈત્રાદિ કરતાં ૧૩૫ વર્ષ પાછળ).",
                "• कार्तिकादिः: दीपावल्याः अनन्तरं कार्तिकशुक्लप्रतिपदायाम्।\n• चैत्रादिः: चैत्रशुक्लप्रतिपदायाम्।\n• शकसंवत्: चैत्रादितः १३५ वर्षैः न्यूनः।"
            )
        )
        GuideTopic.SAMVATSARA -> GuideEntry(
            topic,
            pick(lang, "60-Year Samvatsara Cycle", "६० वर्षीय संवत्सर चक्र", "૬૦ વર્ષનું સંવત્સર ચક્ર", "षष्टिसंवत्सरचक्रम्"),
            pick(lang, "Named years cycling from Prabhava to Akshaya.", "प्रभव से अक्षय तक ६० नामित वर्षों का चक्र।", "પ્રભવથી અક્ષય સુધીના ૬૦ નામાંકિત વર્ષો.", "प्रभवादि-अक्षयान्तानि ६० वर्षाणि।"),
            pick(
                lang,
                "Every year in the 60-year Jovian-calendar cycle carries its own traditional name (for example, Shaka 1948 / 2026–27 is Parabhava).",
                "हर वर्ष का एक पारंपरिक नाम होता है — जैसे शक १९४८ (२०२६–२७) का नाम 'पराभव' है।",
                "દરેક વર્ષનું એક પરંપરાગત નામ હોય છે — જેમ કે શક ૧૯૪૮ (૨૦૨૬–૨૭) નું નામ 'પરાભવ' છે.",
                "प्रत्येकं वर्षं स्वनाम्ना ज्ञायते — यथा शकः १९४८ 'पराभवः'।"
            )
        )
        GuideTopic.AYANA_RITU -> GuideEntry(
            topic,
            pick(lang, "Ayana & Ritu", "अयन एवं ऋतु", "અયન અને ઋતુ", "अयनम् ऋतुश्च"),
            pick(lang, "Solar half-years and 6 Vedic seasons.", "सूर्य के दो अयन और ६ वैदिक ऋतुएँ।", "સૂર્યના બે અયન અને ૬ વૈદિક ઋતુઓ.", "द्वे अयने षट् ऋतवश्च।"),
            pick(
                lang,
                "Uttarayana runs from Makara Sankranti (~Jan 14) to Karkata Sankranti (~Jul 16); Dakshinayana covers the other half. The year holds 6 Ritus: Vasanta, Grishma, Varsha, Sharad, Hemanta, and Shishira.",
                "मकर संक्रांति से कर्क संक्रांति तक उत्तरायण और शेष वर्ष दक्षिणायन होता है। ६ ऋतुएँ: वसंत, ग्रीष्म, वर्षा, शरद, हेमंत, शिशिर।",
                "મકરસંક્રાંતિથી કર્કસંક્રાંતિ સુધી ઉત્તરાયણ અને બાકીના છ મહિના દક્ષિણાયન. ૬ ઋતુઓ: વસંત, ગ્રીષ્મ, વર્ષા, શરદ, હેમંત, શિશિર.",
                "मकरसङ्क्रान्तितः उत्तरायणं, कर्कसङ्क्रान्तितः दक्षिणायनम्। वसन्तादयः षट् ऋतवः।"
            )
        )
        GuideTopic.MAAS -> GuideEntry(
            topic,
            pick(lang, "Maas: Amanta vs Purnimanta", "मास: अमांत बनाम पूर्णिमांत", "માસ: અમાંત વિ. પૂર્ણિમાંત", "मासः: अमान्तः पूर्णिमान्तश्च"),
            pick(lang, "Two ways of naming the lunar month's dark fortnight.", "कृष्ण पक्ष के नामकरण की दो पारंपरिक पद्धतियाँ।", "વદ (કૃષ્ણ) પક્ષના નામકરણની બે પદ્ધતિઓ.", "कृष्णपक्षनाम्नोः द्वे पद्धती।"),
            pick(
                lang,
                "Amanta (Gujarat, Maharashtra, South India — default) ends each month at New Moon (Amavasya). Purnimanta (much of North India) ends each month at Full Moon (Purnima), so during Krishna Paksha Purnimanta is 1 month name ahead.",
                "अमांत (गुजरात, महाराष्ट्र, दक्षिण भारत) अमावस्या पर समाप्त होता है। पूर्णिमांत (उत्तर भारत) पूर्णिमा पर समाप्त होता है — इसलिए कृष्ण पक्ष में पूर्णिमांत एक माह आगे रहता है।",
                "અમાંત (ગુજરાત, મહારાષ્ટ્ર, દક્ષિણ ભારત) અમાસે પૂર્ણ થાય છે. પૂર્ણિમાંત (ઉત્તર ભારત) પૂનમે પૂર્ણ થાય છે — એટલે વદ પક્ષમાં પૂર્ણિમાંત એક મહિનો આગળ દેખાય છે.",
                "अमान्तः अमावस्यायाम्, पूर्णिमान्तः पूर्णिमायां समाप्यते।"
            )
        )
        GuideTopic.ADHIK_MAAS -> GuideEntry(
            topic,
            pick(lang, "Adhik Maas (Leap Month)", "अधिक मास (पुरुषोत्तम मास)", "અધિક માસ (પુરુષોત્તમ માસ)", "अधिकमासः (पुरुषोत्तममासः)"),
            pick(lang, "Added automatically when a lunar month has no Sankranti.", "जिस चंद्र माह में सूर्य राशि नहीं बदलता, वह अधिक मास होता है।", "જે ચંદ્ર માસમાં સૂર્ય રાશિ ન બદલે તે અધિક માસ કહેવાય.", "संक्रान्तिरहितश्चान्द्रमासः अधिकमासः।"),
            pick(
                lang,
                "Roughly every 32.5 months, an extra lunar month keeps lunar festivals aligned with seasons. In 2026, Adhik Jyeshtha runs May 17 – Jun 15, detected automatically by checking sidereal Sun ingress.",
                "लगभग हर ३२.५ महीने में ऋतुओं से तालमेल रखने हेतु अधिक मास आता है। २०२६ में अधिक ज्येष्ठ (१७ मई – १५ जून) स्वतः पहचान लिया जाता है।",
                "આશરે દર ૩૨.૫ મહિને ઋતુઓ સાથે મેળ રાખવા અધિક માસ આવે છે. ૨૦૨૬માં અધિક જેઠ (૧૭ મે – ૧૫ જૂન) આપમેળે ઓળખાય છે.",
                "प्रायः ३२.५ मासेषु एकवारम् अधिकमासः आगच्छति। २०२६ तमे वर्षे अधिकज्येष्ठः अस्ति।"
            )
        )
        GuideTopic.PAKSHA -> GuideEntry(
            topic,
            pick(lang, "Paksha (Shukla & Krishna)", "पक्ष (शुक्ल एवं कृष्ण)", "પક્ષ (સુદ અને વદ)", "पक्षः (शुक्लः कृष्णश्च)"),
            pick(lang, "Waxing (bright) and waning (dark) lunar fortnights.", "बढ़ते (शुक्ल) और घटते (कृष्ण) चंद्रमा का पखवाड़ा।", "વધતા (સુદ) અને ઘટતા (વદ) ચંદ્રના પખવાડિયા.", "शुक्लः वृद्धिपक्षः कृष्णः क्षयपक्षः।"),
            pick(
                lang,
                "Shukla Paksha (Sud) runs from Pratipada after New Moon up to Purnima. Krishna Paksha (Vad) runs from Pratipada after Full Moon down to Amavasya.",
                "शुक्ल पक्ष अमावस्या के बाद प्रतिपदा से पूर्णिमा तक चलता है; कृष्ण पक्ष पूर्णिमा के बाद अमावस्या तक।",
                "સુદ (શુક્લ) પક્ષ અમાસ પછી પડવાથી પૂનમ સુધી અને વદ (કૃષ્ણ) પક્ષ પૂનમ પછી અમાસ સુધી ચાલે છે.",
                "शुक्लपक्षः पूर्णिमापर्यन्तं कृष्णपक्षश्च अमावस्यापर्यन्तं भवति।"
            )
        )
        GuideTopic.TITHI -> GuideEntry(
            topic,
            pick(lang, "Tithi (+ Vriddhi & Kshaya)", "तिथि (वृद्धि एवं क्षय सहित)", "તિથિ (વૃદ્ધિ અને ક્ષય સહિત)", "तिथिः (वृद्धिक्षयौ)"),
            pick(lang, "Every 12° gain of the Moon ahead of the Sun.", "सूर्य से चंद्रमा के प्रत्येक १२° अंतर से एक तिथि बनती है।", "સૂર્યથી ચંદ્રના દરેક ૧૨° અંતરે એક તિથિ બદલાય છે.", "सूर्यचन्द्रयोः १२ अंशात्मकम् अन्तरम् एका तिथिः।"),
            pick(
                lang,
                "Because the Moon's orbit is elliptical, a Tithi lasts ~19–26 hours. When one spans two sunrises (like Dec 9 & 10, 2026 in Ahmedabad!), both mornings show the same Tithi — called a Vriddhi Tithi. When one begins and ends between two sunrises, it is a Kshaya Tithi.",
                "चंद्रमा की कक्षा अंडाकार होने से तिथि ~१९ से २६ घंटे की होती है। जब एक तिथि दो सूर्योदयों को छूती है (जैसे ९–१० दिसंबर २०२६!), तो वह 'वृद्धि तिथि' कहलाती है। जो दो सूर्योदयों के बीच ही समाप्त हो जाए, वह 'क्षय तिथि' है।",
                "ચંદ્રની કક્ષા લંબગોળ હોવાથી તિથિ ~૧૯ થી ૨૬ કલાકની હોય છે. એક તિથિ બે સૂર્યોદય સુધી રહે (જેમ ૯–૧૦ ડિસેમ્બર ૨૦૨૬!) તો તેને 'વૃદ્ધિ તિથિ' કહેવાય અને બે સૂર્યોદયની વચ્ચે જ પૂરી થાય તો 'ક્ષય તિથિ'.",
                "तिथिः प्रायः १९–२६ होरात्मिका भवति। द्विसूर्योदयव्यापिनी वृद्धितिथिः, सूर्योदयमध्ये समाप्ता क्षयतिथिः।"
            )
        )
        GuideTopic.NAKSHATRA -> GuideEntry(
            topic,
            pick(lang, "Nakshatra & Pada", "नक्षत्र एवं पाद", "નક્ષત્ર અને ચરણ", "नक्षत्रं पादश्च"),
            pick(lang, "27 lunar mansions (13°20′ each), 4 Padas per Nakshatra.", "आकाश के २७ नक्षत्र (१३°२०′ प्रत्येक), हर नक्षत्र में ४ पाद।", "આકાશના ૨૭ નક્ષત્ર (દરેક ૧૩°૨૦′), દરેકમાં ૪ ચરણ.", "२७ नक्षत्राणि, प्रत्येकं ४ पादाः।"),
            pick(
                lang,
                "Calculated using the sidereal Moon position (Lahiri / Chitrapaksha ayanamsha). Each Pada covers 3°20′ and maps cleanly to traditional Navamsha astrology.",
                "यह निरयण (लाहिड़ी / चित्रपक्ष) अयनांश से चंद्रमा की स्थिति द्वारा निकाला जाता है। प्रत्येक पाद/चरण ३°२०′ का होता है।",
                "આ નિરયન (લાહિડી / ચિત્રપક્ષ) અયનાંશ વડે ચંદ્રની સ્થિતિથી ગણાય છે. દરેક ચરણ ૩°૨૦′ નું હોય છે.",
                "लाहिरि-अयनांशेन चन्द्रस्य निरयणस्थित्या गण्यते। प्रत्येकं पादः ३°२०′।"
            )
        )
        GuideTopic.YOGA_KARANA -> GuideEntry(
            topic,
            pick(lang, "Yoga & Karana", "योग एवं करण", "યોગ અને કરણ", "योगः करणं च"),
            pick(lang, "27 Yogas (Sun+Moon angle) & 11 Karanas (half-Tithi).", "२७ योग (सूर्य+चंद्र कोण) और ११ करण (आधी तिथि)।", "૨૭ યોગ (સૂર્ય+ચંદ્ર સરવાળો) અને ૧૧ કરણ (અડધી તિથિ).", "२७ योगाः ११ करणानि च।"),
            pick(
                lang,
                "Together with Tithi, Vara, and Nakshatra, Yoga and Karana complete the 5 limbs ('Panch-Anga') of the Panchang. Each Tithi contains two 6° Karanas.",
                "तिथि, वार और नक्षत्र के साथ योग और करण मिलकर पंचांग के ५ अंग पूर्ण करते हैं। एक तिथि में दो ६° करण होते हैं।",
                "તિથિ, વાર અને નક્ષત્ર સાથે યોગ અને કરણ મળીને પંચાંગના ૫ અંગ પૂરા કરે છે. એક તિથિમાં બે ૬° કરણ હોય છે.",
                "तिथि-वार-नक्षत्रैः सह योगकरणे पञ्चाङ्गं पूरयतः।"
            )
        )
        GuideTopic.EKADASHI -> GuideEntry(
            topic,
            pick(lang, "Ekadashi: Smarta vs Vaishnava", "एकादशी: स्मार्त बनाम वैष्णव", "એકાદશી: સ્માર્ત વિ. વૈષ્ણવ", "एकादशी: स्मार्त-वैष्णवभेदाः"),
            pick(lang, "Why two communities sometimes fast 1 day apart.", "कभी-कभी दोनों परंपराओं में व्रत १ दिन के अंतर से क्यों आता है।", "ક્યારેક બંને પરંપરામાં વ્રત ૧ દિવસના અંતરે કેમ આવે છે.", "कदाचित् एकदिनभेदकारणाम्।"),
            pick(
                lang,
                "Smarta tradition (default) generally observes the sunrise Ekadashi day. Vaishnava tradition avoids Dashami-vedha at Arunodaya (~96 min before sunrise) and shifts fasting to the next (Dwadashi-yukta) day when touched by Dashami.",
                "स्मार्त परंपरा सामान्यतः सूर्योदय वाली एकादशी पर व्रत रखती है। वैष्णव परंपरा अरुणोदय (सूर्योदय से ~९६ मिनट पूर्व) पर दशमी वेध होने पर अगले दिन (द्वादशी-युक्त) उपवास करती है।",
                "સ્માર્ત પરંપરા સામાન્ય રીતે સૂર્યોદયની એકાદશીએ વ્રત રાખે છે. વૈષ્ણવ પરંપરા અરુણોદયે (સૂર્યોદયથી ~૯૬ મિનિટ પહેલા) દશમ વેધ હોય તો બીજા દિવસે (બારસ-યુક્ત) ઉપવાસ કરે છે.",
                "स्मार्ताः सूर्योदयतिथिं मानयन्ति, वैष्णवाः अरुणोदये दशमीवेधं परिहृत्य परेद्युः उपवसन्ति।"
            )
        )
        GuideTopic.WIDGET_BATTERY -> GuideEntry(
            topic,
            pick(lang, "Why widgets don't tick every 213 ms", "विजेट हर २१३ ms पर क्यों नहीं बदलते?", "વિજેટ દર ૨૧૩ ms પર કેમ નથી બદલાતા?", "विजेटाः २१३ ms न स्पन्दन्ते"),
            pick(lang, "Zero-wakeup countdowns preserve battery life.", "शून्य-वेकअप काउंटडाउन से बैटरी सुरक्षित रहती है।", "ઝીરો-વેકઅપ કાઉન્ટડાઉનથી બેટરી બચે છે.", "विद्युत्संरक्षणाय सीमा-नवीकरणम्।"),
            pick(
                lang,
                VedicStrings.label("widget_note_body", lang),
                VedicStrings.label("widget_note_body", lang),
                VedicStrings.label("widget_note_body", lang),
                VedicStrings.label("widget_note_body", lang)
            )
        )
    }
}
