package io.github.mthanki.nimesha.engine

/**
 * Full EN / HI / GU / SA localization for Cosmic Time (Parmanu → Nimesha → Yuga →
 * Manvantara → Kalpa → Parardha → Mahakalpa) and calm tap-to-cycle Hero modes.
 * Pure Kotlin, zero Android imports.
 */
object CosmicStrings {
    private fun pick(lang: Language, en: String, hi: String, gu: String, sa: String): String =
        when (lang) {
            Language.EN -> en
            Language.HI -> hi
            Language.GU -> gu
            Language.SA -> sa
        }

    fun heroModeTitle(mode: HeroMode, lang: Language): String = when (mode) {
        HeroMode.MUHURTA -> pick(lang, "Muhurta", "मुहूर्त", "મુહૂર્ત", "मुहूर्तः")
        HeroMode.PRAHAR_CHOGHADIYA -> pick(lang, "Choghadiya & Prahar", "चौघड़िया व प्रहर", "ચોઘડિયા અને પ્રહર", "चतुर्घटिका-प्रहरौ")
        HeroMode.KALA -> pick(lang, "Muhurta : Kala", "मुहूर्त : कला", "મુહૂર્ત : કલા", "मुहूर्तः : कला")
        HeroMode.GHATI_PALA -> pick(lang, "Ghati : Pala", "घटी : पल", "ઘટી : પળ", "घटी : पलम्")
        HeroMode.NIMESHA -> pick(lang, "Live Nimesha", "लाइव निमेष", "લાઈવ નિમેષ", "प्रत्यक्षनिमेषः")
    }

    fun learnAbout(mode: HeroMode, lang: Language): String = when (mode) {
        HeroMode.MUHURTA -> pick(lang, "Learn about Muhurta", "मुहूर्त के बारे में जानें", "મુહૂર્ત વિશે જાણો", "मुहूर्तविषये जानन्तु")
        HeroMode.PRAHAR_CHOGHADIYA -> pick(lang, "Learn about Choghadiya & Prahar", "चौघड़िया व प्रहर जानें", "ચોઘડિયા અને પ્રહર જાણો", "चतुर्घटिकाप्रहरौ जानन्तु")
        HeroMode.KALA -> pick(lang, "Learn about Kala", "कला के बारे में जानें", "કલા વિશે જાણો", "कलाविषये जानन्तु")
        HeroMode.GHATI_PALA -> pick(lang, "Learn about Ghati : Pala", "घटी : पल जानें", "ઘટી : પળ જાણો", "घटीपलविषये जानन्तु")
        HeroMode.NIMESHA -> pick(lang, "Learn about Nimesha", "निमेष के बारे में जानें", "નિમેષ વિશે જાણો", "निमेषविषये जानन्तु")
    }

    fun heroModeHint(lang: Language): String = pick(
        lang,
        "Tap to cycle",
        "बदलने हेतु टैप करें",
        "બદલવા ટેપ કરો",
        "परिवर्तनाय स्पृशत"
    )

    fun leftSuffix(lang: Language): String = pick(lang, "left", "शेष", "બાકી", "अवशिष्टम्")
    fun minWord(lang: Language): String = pick(lang, "min", "मिनट", "મિનિટ", "निमेषाः")
    fun hrWord(lang: Language): String = pick(lang, "hr", "घं", "કલાક", "होरा")

    fun yugaName(yuga: Yuga, lang: Language): String = when (yuga) {
        Yuga.SATYA -> pick(lang, "Satya Yuga", "सत्य युग", "સત્ય યુગ", "सत्ययुगम्")
        Yuga.TRETA -> pick(lang, "Treta Yuga", "त्रेता युग", "ત્રેતા યુગ", "त्रेतायुगम्")
        Yuga.DWAPARA -> pick(lang, "Dwapara Yuga", "द्वापर युग", "દ્વાપર યુગ", "द्वापरयुगम्")
        Yuga.KALI -> pick(lang, "Kali Yuga", "कलि युग", "કલિ યુગ", "कलियुगम्")
    }

    fun manvantaraName(id: String, lang: Language): String = when (id) {
        "swayambhuva" -> pick(lang, "Swayambhuva", "स्वायम्भुव", "સ્વાયંભુવ", "स्वायम्भुवः")
        "swarochisha" -> pick(lang, "Swarochisha", "स्वारोचिष", "સ્વારોચિષ", "स्वारोचिषः")
        "uttama" -> pick(lang, "Uttama", "उत्तम", "ઉત્તમ", "उत्तमः")
        "tamasa" -> pick(lang, "Tamasa", "तामस", "તામસ", "तामसः")
        "raivata" -> pick(lang, "Raivata", "रैवत", "રૈવત", "रैवतकः")
        "chakshusha" -> pick(lang, "Chakshusha", "चाक्षुष", "ચાક્ષુષ", "चाक्षुषः")
        "vaivasvata" -> pick(lang, "Vaivasvata", "वैवस्वत", "વૈવસ્વત", "वैवस्वतः")
        "savarni" -> pick(lang, "Savarni", "सावर्णि", "સાવર્ણિ", "सावर्णिः")
        "daksha_savarni" -> pick(lang, "Daksha Savarni", "दक्ष सावर्णि", "દક્ષ સાવર્ણિ", "दक्षसावर्णिः")
        "brahma_savarni" -> pick(lang, "Brahma Savarni", "ब्रह्म सावर्णि", "બ્રહ્મ સાવર્ણિ", "ब्रह्मसावर्णिः")
        "dharma_savarni" -> pick(lang, "Dharma Savarni", "धर्म सावर्णि", "ધર્મ સાવર્ણિ", "धर्मसावर्णिः")
        "rudra_savarni" -> pick(lang, "Rudra Savarni", "रुद्र सावर्णि", "રુદ્ર સાવર્ણિ", "रुद्रसावर्णिः")
        "deva_savarni" -> pick(lang, "Deva Savarni", "देव सावर्णि", "દેવ સાવર્ણિ", "देवसावर्णिः")
        "indra_savarni" -> pick(lang, "Indra Savarni", "इन्द्र सावर्णि", "ઇન્દ્ર સાવર્ણિ", "इन्द्रसावर्णिः")
        else -> id
    }

    fun statusLabel(status: ManvantaraStatus, lang: Language): String = when (status) {
        ManvantaraStatus.COMPLETED -> pick(lang, "Completed", "पूर्ण", "પૂર્ણ", "पूर्णम्")
        ManvantaraStatus.CURRENT -> pick(lang, "Current", "वर्तमान", "વર્તમાન", "वर्तमानम्")
        ManvantaraStatus.FUTURE -> pick(lang, "Future", "आगामी", "આગામી", "आगामि")
    }

    fun label(key: String, lang: Language): String = when (key) {
        "cosmic_time" -> pick(lang, "Cosmic Time", "ब्रह्माण्डीय काल", "બ્રહ્માંડીય કાળ", "ब्रह्माण्डकालः")
        "cosmic_subtitle" -> pick(lang, "Parmanu to Brahma's 311.04T-yr life", "परमाणु से ब्रह्मा के ३११.०४ खरब वर्ष", "પરમાણુથી બ્રહ્માના ૩૧૧.૦૪ ટ્રિલિયન વર્ષ", "परमाणुतः महाकल्पपर्यन्तम्")
        "kalpa_name" -> pick(lang, "Shwetavaraha Kalpa", "श्वेतवराह कल्प", "શ્વેતવરાહ કલ્પ", "श्वेतवराहकल्पः")
        "parardha_second" -> pick(lang, "Dvitiya Parardha (2nd Half)", "द्वितीय परार्ध (उत्तरार्ध)", "દ્વિતીય પરાર્ધ (બીજો ભાગ)", "द्वितीयः परार्धः")
        "brahma_age" -> pick(lang, "Brahma Year 51 · Day 1", "ब्रह्मा वर्ष ५१ · दिन १", "બ્રહ્મા વર્ષ ૫૧ · દિવસ ૧", "ब्रह्मणः ५१ वर्षम् · दिनम् १")
        "brahma_clock" -> pick(lang, "Brahma's Day Time", "ब्रह्म दिन समय", "બ્રહ્મ દિવસ સમય", "ब्रह्मदिनसमयः")
        "brahma_day_short" -> pick(lang, "Brahma Day", "ब्रह्म दिन", "બ્રહ્મ દિવસ", "ब्रह्मदिनम्")
        "kali_progress" -> pick(lang, "Kali Yuga", "कलि युग", "કલિ યુગ", "कलियुगम्")
        "kalpa_progress" -> pick(lang, "Current Kalpa (Day of Brahma)", "वर्तमान कल्प (ब्रह्मा का दिन)", "વર્તમાન કલ્પ (બ્રહ્માનો દિવસ)", "वर्तमानकल्पः")
        "brahma_progress" -> pick(lang, "Mahakalpa (Brahma's Lifespan)", "महाकल्प (ब्रह्मा की आयु)", "મહાકલ્પ (બ્રહ્માનું આયુષ્ય)", "महाकल्पः (ब्रह्मायुः)")
        "srishti_samvat" -> pick(lang, "Srishti Samvat", "सृष्टि संवत्", "સૃષ્ટિ સંવત", "सृष्टिसंवत्")
        "kalpa_elapsed" -> pick(lang, "Kalpa Elapsed", "कल्प गत वर्ष", "કલ્પ વીતેલા વર્ષ", "कल्पगतवर्षाणि")
        "brahma_elapsed" -> pick(lang, "Brahma Elapsed", "ब्रह्मा गत वर्ष", "બ્રહ્મા વીતેલા વર્ષ", "ब्रह्मगतवर्षाणि")
        "yrs_elapsed" -> pick(lang, "elapsed", "गत", "વીત્યા", "गतानि")
        "yrs_left" -> pick(lang, "remaining", "शेष", "બાકી", "अवशिष्टानि")
        "yrs_unit" -> pick(lang, "yrs", "वर्ष", "વર્ષ", "वर्षाणि")
        "manvantara_short" -> pick(lang, "Manvantara", "मन्वन्तर", "મન્વંતર", "मन्वन्तरम्")
        "mahayuga_short" -> pick(lang, "Mahayuga", "महायुग", "મહાયુગ", "महायुगम्")
        "running_year" -> pick(lang, "running", "प्रचलित", "ચાલુ", "प्रचलितम्")
        "tap_full_ladder" -> pick(lang, "Tap for full Cosmic Ladder & 14 Manvantaras", "संपूर्ण काल-क्रम व १४ मन्वन्तर देखें", "સંપૂર્ણ કાળક્રમ અને ૧૪ મન્વંતર જુઓ", "पूर्णकालक्रमं पश्यत")
        "section_address" -> pick(lang, "Your Cosmic Address", "आपका ब्रह्माण्डीय पता", "તમારું બ્રહ્માંડીય સરનામું", "ब्रह्माण्डीयसङ्केतः")
        "section_ladder" -> pick(lang, "The Unbroken Time Ladder", "अखंड काल-क्रम", "અખંડ કાળક્રમ", "अखण्डकालक्रमः")
        "section_manvantaras" -> pick(lang, "14 Manvantaras of Shwetavaraha Kalpa", "श्वेतवराह कल्प के १४ मन्वन्तर", "શ્વેતવરાહ કલ્પના ૧૪ મન્વંતર", "चतुर्दश मन्वन्तराणि")
        "section_sources" -> pick(lang, "Scholarly Sources & Notes", "शास्त्रीय स्रोत एवं टिप्पणी", "શાસ્ત્રીય સ્રોત અને નોંધ", "शास्त्रीयस्रोतांसि")
        "sources_body" -> pick(
            lang,
            "• Anchored strictly to classical Surya Siddhanta (1.15–24) and Vishnu Purana (1.3 & 6.3). Micro-divisions below Nimesha follow Bhagavata Purana 3.11.\n\n" +
                "• Srishti Samvat vs Kalpa Elapsed: Surya Siddhanta 1.24 subtracts 47,400 divine years (17,064,000 solar years) of preliminary creation from raw Kalpa elapsed years — both exact figures are displayed live.\n\n" +
                "• Dynamic Rollover: Completed Kali Yuga years derive from this app's astronomy engine (Shaka Samvat + 3,179) and automatically increment every Chaitra Shukla Pratipada (never hardcoded!).\n\n" +
                "• Note on Variants: Minor Sampradaya and Puranic variations exist across texts (and modern reinterpretations like Sri Yukteswar's 24,000-yr cycle are distinct from classical Siddhanta).",
            "• यह गणना सूर्य सिद्धान्त (१.१५–२४) एवं विष्णु पुराण (१.३ व ६.३) पर आधारित है। निमेष से सूक्ष्म माप भागवत पुराण ३.११ के अनुसार हैं।\n\n" +
                "• सृष्टि संवत् बनाम कल्प गत: सूर्य सिद्धान्त १.२४ के अनुसार सृष्टि प्रारंभ के ४७,४०० दिव्य वर्ष (१,७०,६४,००० सौर वर्ष) घटाकर सृष्टि संवत् बनता है — दोनों मान लाइव दिखाए जाते हैं।\n\n" +
                "• स्वतः गणना: कलि गत वर्ष शक संवत् + ३,१७९ से चैत्र शुक्ल प्रतिपदा पर स्वतः बदलते हैं।\n\n" +
                "• विभिन्न मत: कुछ पुराणों व आधुनिक व्याख्याओं (जैसे २४,००० वर्षीय चक्र) में भिन्नता मिलती है; निमेष शास्त्रीय सिद्धान्त से जुड़ा है।",
            "• આ ગણતરી સૂર્ય સિદ્ધાંત (૧.૧૫–૨૪) અને વિષ્ણુ પુરાણ (૧.૩ અને ૬.૩) આધારિત છે. નિમેષથી સૂક્ષ્મ માપ ભાગવત પુરાણ ૩.૧૧ પ્રમાણે છે.\n\n" +
                "• સૃષ્ટિ સંવત વિ. કલ્પ ગત: સૂર્ય સિદ્ધાંત ૧.૨૪ મુજબ પ્રારંભિક સૃષ્ટિના ૪૭,૪૦૦ દિવ્ય વર્ષ (૧,૭૦,૬૪,૦૦૦ સૌર વર્ષ) બાદ કરતાં સૃષ્ટિ સંવત મળે છે — બંને આંકડા લાઈવ છે.\n\n" +
                "• આપમેળે ગણતરી: કલિ ગત વર્ષ શક સંવત + ૩,૧૭૯ થી ચૈત્ર સુદ ૧ ના રોજ આપમેળે વધે છે.\n\n" +
                "• નોંધ: વિવિધ સંપ્રદાયો અને આધુનિક અર્થઘટનોમાં (જેમ કે ૨૪,૦૦૦ વર્ષનું ચક્ર) ભિન્નતા હોઈ શકે છે.",
            "• एषा गणना सूर्यसिद्धान्तात् (१.१५–२४) विष्णुपुराणाच्च (१.३, ६.३) स्वीकृता। निमेषात् सूक्ष्माः विभागाः भागवतपुराणानुसारम् (३.११)।\n\n" +
                "• सृष्टिसंवत् कल्पगतवर्षाणि च: ४७,४०० दिव्यवर्षाणि (१,७०,६४,००० सौरवर्षाणि) विहाय सृष्टिसंवत् गण्यते।\n\n" +
                "• कलिगतवर्षाणि शकसंवत् + ३,१७९ द्वारा चैत्रशुक्लप्रतिपदायां स्वतः वर्धन्ते।"
        )
        "kalpa_nimeshas_note" -> pick(
            lang,
            "1 Kalpa in Nimeshas (BigInteger)",
            "१ कल्प में कुल निमेष",
            "૧ કલ્પમાં કુલ નિમેષ",
            "कल्पनिमेषाः"
        )
        "micro_tag" -> pick(lang, "Bhagavata 3.11", "भागवत ३.११", "ભાગવત ૩.૧૧", "भागवतम् ३.११")
        "purana_tag" -> pick(lang, "Vishnu Purana 1.3", "विष्णु पुराण १.३", "વિષ્ણુ પુરાણ ૧.૩", "विष्णुपुराणम् १.३")
        "siddhanta_tag" -> pick(lang, "Surya Siddhanta", "सूर्य सिद्धान्त", "સૂર્ય સિદ્ધાંત", "सूर्यसिद्धान्तः")
        else -> key
    }

    fun ladder(snap: CosmicTime.CosmicSnapshot, lang: Language): List<CosmicLadderItem> {
        val micro = label("micro_tag", lang)
        val vp = label("purana_tag", lang)
        val ss = label("siddhanta_tag", lang)
        return listOf(
            CosmicLadderItem(
                "parmanu",
                pick(lang, "Parmanu (Atom of Time)", "परमाणु", "પરમાણુ", "परमाणुः"),
                pick(lang, "Smallest indivisible unit", "अविभाज्य सूक्ष्मतम इकाई", "અવિભાજ્ય સૂક્ષ્મતમ એકમ", "सूक्ष्मतमः कालः"),
                pick(lang, "~0.000016 s", "~0.000016 से.", "~0.000016 સે.", "~0.000016 s"),
                micro
            ),
            CosmicLadderItem(
                "trasarenu",
                pick(lang, "Trasarenu", "त्रसरेणु", "ત્રસરેણુ", "त्रसरेणुः"),
                pick(lang, "3 Anus (2 Parmanus = 1 Anu)", "३ अणु (२ परमाणु = १ अणु)", "૩ અણુ (૨ પરમાણુ = ૧ અણુ)", "३ अणवः"),
                pick(lang, "~0.0001 s", "~0.0001 से.", "~0.0001 સે.", "~0.0001 s"),
                micro
            ),
            CosmicLadderItem(
                "truti",
                pick(lang, "Truti", "त्रुटि", "ત્રુટિ", "त्रुटिः"),
                pick(lang, "3 Trasarenus", "३ त्रसरेणु", "૩ ત્રસરેણુ", "३ त्रसरेणवः"),
                pick(lang, "~0.0003 s", "~0.0003 से.", "~0.0003 સે.", "~0.0003 s"),
                micro
            ),
            CosmicLadderItem(
                "vedha",
                pick(lang, "Vedha", "वेध", "વેધ", "वेधः"),
                pick(lang, "100 Trutis", "१०० त्रुटि", "૧૦૦ ત્રુટિ", "१०० त्रुटयः"),
                pick(lang, "~0.029 s", "~0.029 से.", "~0.029 સે.", "~0.029 s"),
                micro
            ),
            CosmicLadderItem(
                "lava",
                pick(lang, "Lava", "लव", "લવ", "लवः"),
                pick(lang, "3 Vedhas", "३ वेध", "૩ વેધ", "३ वेधाः"),
                pick(lang, "~0.088 s", "~0.088 से.", "~0.088 સે.", "~0.088 s"),
                micro
            ),
            CosmicLadderItem(
                "nimesha",
                pick(lang, "Nimesha (Blink of an Eye)", "निमेष (पलक झपकना)", "નિમેષ (પલકારો)", "निमेषः"),
                pick(lang, "3 Lavas · 1/405,000 Ahoratra", "३ लव · दिन का ४,०५,०००वाँ भाग", "૩ લવ · દિવસનો ૪,૦૫,૦૦૦મો ભાગ", "३ लवाः"),
                pick(lang, "~0.213 s (Live clock)", "~०.२१३ से. (लाइव)", "~૦.૨૧૩ સે. (લાઈવ)", "~०.२१३ s"),
                vp,
                isCurrent = true
            ),
            CosmicLadderItem(
                "kashtha",
                pick(lang, "Kashtha", "काष्ठा", "કાષ્ઠા", "काष्ठा"),
                pick(lang, "15 Nimeshas", "१५ निमेष", "૧૫ નિમેષ", "१५ निमेषाः"),
                pick(lang, "~3.2 s", "~३.२ से.", "~૩.૨ સે.", "~३.२ s"),
                vp
            ),
            CosmicLadderItem(
                "kala",
                pick(lang, "Kala", "कला", "કલા", "कला"),
                pick(lang, "30 Kashthas", "३० काष्ठा", "૩૦ કાષ્ઠા", "३० काष्ठाः"),
                pick(lang, "~96 s (1.6 min)", "~९६ से. (१.६ मि.)", "~૯૬ સે. (૧.૬ મિ.)", "~९६ s"),
                vp
            ),
            CosmicLadderItem(
                "muhurta",
                pick(lang, "Muhurta", "मुहूर्त", "મુહૂર્ત", "मुहूर्तः"),
                pick(lang, "30 Kalas", "३० कला", "૩૦ કલા", "३० कलाः"),
                pick(lang, "~48 min", "~४८ मिनट", "~૪૮ મિનિટ", "~४८ मि."),
                vp
            ),
            CosmicLadderItem(
                "ahoratra",
                pick(lang, "Ahoratra (Human Day)", "अहोरात्र (मानव दिन)", "અહોરાત્ર (માનવ દિવસ)", "अहोरात्रम्"),
                pick(lang, "30 Muhurtas · 60 Ghatis", "३० मुहूर्त · ६० घटी", "૩૦ મુહૂર્ત · ૬૦ ઘટી", "३० मुहूर्ताः"),
                pick(lang, "Sunrise → Sunrise (~24 h)", "सूर्योदय → सूर्योदय", "સૂર્યોદય → સૂર્યોદય", "सूर्योदयात् सूर्योदयम्"),
                vp
            ),
            CosmicLadderItem(
                "paksha_maas",
                pick(lang, "Paksha · Maas · Ritu · Ayana · Varsha", "पक्ष · मास · ऋतु · अयन · वर्ष", "પક્ષ · માસ · ઋતુ · અયન · વર્ષ", "पक्षमासर्त्वयनवर्षाणि"),
                pick(lang, "15 d · 2 Paksha · 2 Maas · 3 Ritu · 2 Ayana", "१५ दिन · २ पक्ष · २ मास · ३ ऋतु · २ अयन", "૧૫ દિ · ૨ પક્ષ · ૨ માસ · ૩ ઋતુ · ૨ અયન", "१५ दिनानि → १ वर्षम्"),
                pick(lang, "1 Human Solar Year", "१ मानव सौर वर्ष", "૧ માનવ સૌર વર્ષ", "१ सौरवर्षम्"),
                ss
            ),
            CosmicLadderItem(
                "pitri",
                pick(lang, "Pitri Day & Month (Ancestors)", "पितृ दिवस व मास", "પિતૃ દિવસ અને માસ", "पितृदिनम् मासश्च"),
                pick(lang, "1 Pitri day = 1 lunar month", "१ पितृ दिन = १ चंद्र मास", "૧ પિતૃ દિવસ = ૧ ચંદ્ર માસ", "१ पितृदिनम् = चान्द्रमासः"),
                pick(lang, "1 Pitri yr ≈ 30 human yrs", "१ पितृ वर्ष ≈ ३० मानव वर्ष", "૧ પિતૃ વર્ષ ≈ ૩૦ માનવ વર્ષ", "≈ ३० वर्षाणि"),
                vp
            ),
            CosmicLadderItem(
                "deva",
                pick(lang, "Deva Day & Year (Divya Varsha)", "देव दिवस व दिव्य वर्ष", "દેવ દિવસ અને દિવ્ય વર્ષ", "दिव्यवर्षम्"),
                pick(lang, "1 Deva day = 1 human yr (Uttara/Dakshin)", "१ देव दिन = १ मानव वर्ष", "૧ દેવ દિવસ = ૧ માનવ વર્ષ", "१ देवदिनम् = मानववर्षम्"),
                pick(lang, "1 Divya yr = 360 human yrs", "१ दिव्य वर्ष = ३६० मानव वर्ष", "૧ દિવ્ય વર્ષ = ૩૬૦ માનવ વર્ષ", "३६० मानववर्षाणि"),
                ss
            ),
            CosmicLadderItem(
                "satya",
                pick(lang, "Satya / Krita Yuga (4×)", "सत्य / कृत युग (४×)", "સત્ય / કૃત યુગ (૪×)", "सत्ययुगम् (४×)"),
                pick(lang, "4,800 Divya yrs", "४,८०० दिव्य वर्ष", "૪,૮૦૦ દિવ્ય વર્ષ", "४,८०० दिव्यवर्षाणि"),
                pick(lang, "1,728,000 yrs", "१७,२८,००० वर्ष", "૧૭,૨૮,૦૦૦ વર્ષ", "१,७२८,००० वर्षाणि"),
                ss
            ),
            CosmicLadderItem(
                "treta",
                pick(lang, "Treta Yuga (3×)", "त्रेता युग (३×)", "ત્રેતા યુગ (૩×)", "त्रेतायुगम् (३×)"),
                pick(lang, "3,600 Divya yrs", "३,६०० दिव्य वर्ष", "૩,૬૦૦ દિવ્ય વર્ષ", "३,६०० दिव्यवर्षाणि"),
                pick(lang, "1,296,000 yrs", "१२,९६,००० वर्ष", "૧૨,૯૬,૦૦૦ વર્ષ", "१,२९६,००० वर्षाणि"),
                ss
            ),
            CosmicLadderItem(
                "dwapara",
                pick(lang, "Dwapara Yuga (2×)", "द्वापर युग (२×)", "દ્વાપર યુગ (૨×)", "द्वापरयुगम् (२×)"),
                pick(lang, "2,400 Divya yrs", "२,४०० दिव्य वर्ष", "૨,૪૦૦ દિવ્ય વર્ષ", "२,४०० दिव्यवर्षाणि"),
                pick(lang, "864,000 yrs", "८,६४,००० वर्ष", "૮,૬૪,૦૦૦ વર્ષ", "८६४,००० वर्षाणि"),
                ss
            ),
            CosmicLadderItem(
                "kali",
                pick(lang, "Kali Yuga (1×) — WE ARE HERE", "कलि युग (१×) — हम यहाँ हैं", "કલિ યુગ (૧×) — આપણે અહીં છીએ", "कलियुगम् (१×) — वर्तमानम्"),
                pick(lang, "1,200 Divya yrs · Yr ${CosmicTime.formatNumber(snap.kaliRunningYear)}", "१,२०० दिव्य वर्ष · वर्ष ${CosmicTime.formatNumber(snap.kaliRunningYear)}", "૧,૨૦૦ દિવ્ય વર્ષ · વર્ષ ${CosmicTime.formatNumber(snap.kaliRunningYear)}", "१,२०० दिव्यवर्षाणि"),
                pick(lang, "432,000 yrs", "४,३२,००० वर्ष", "૪,૩૨,૦૦૦ વર્ષ", "४३२,००० वर्षाणि"),
                ss,
                isCurrent = true
            ),
            CosmicLadderItem(
                "mahayuga",
                pick(lang, "Mahayuga (Chaturyuga)", "महायुग (चतुर्युग)", "મહાયુગ (ચતુર્યુગ)", "महायुगम्"),
                pick(lang, "Satya + Treta + Dwapara + Kali (12,000 Divya)", "चारों युगों का चक्र (१२,००० दिव्य वर्ष)", "ચારેય યુગનું ચક્ર (૧૨,૦૦૦ દિવ્ય)", "१२,००० दिव्यवर्षाणि"),
                pick(lang, "4,320,000 yrs (28th running)", "४३,२०,००० वर्ष (२८वाँ)", "૪૩,૨૦,૦૦૦ વર્ષ (૨૮મું)", "४,३२०,००० वर्षाणि"),
                ss
            ),
            CosmicLadderItem(
                "manvantara",
                pick(lang, "Manvantara (Age of a Manu)", "मन्वन्तर (एक मनु का काल)", "મન્વંતર (એક મનુનો કાળ)", "मन्वन्तरम्"),
                pick(lang, "71 Mahayugas (+ 1 Satya Sandhi)", "७१ महायुग (+ १ सत्य संधि)", "૭૧ મહાયુગ (+ ૧ સત્ય સંધિ)", "७१ महायुगानि"),
                pick(lang, "306,720,000 yrs (+1.728M)", "३०.६७ करोड़ वर्ष", "૩૦.૬૭ કરોડ વર્ષ", "३०६,७२०,००० वर्षाणि"),
                vp
            ),
            CosmicLadderItem(
                "kalpa",
                pick(lang, "Kalpa (1 Day of Brahma)", "कल्प (ब्रह्मा का १ दिन)", "કલ્પ (બ્રહ્માનો ૧ દિવસ)", "कल्पः (ब्रह्मदिनम्)"),
                pick(lang, "14 Manvantaras + 15 Sandhis = 1,000 Mahayugas", "१४ मन्वन्तर + १५ संधि = १,००० महायुग", "૧૪ મન્વંતર + ૧૫ સંધિ = ૧,૦૦૦ મહાયુગ", "१,००० महायुगानि"),
                pick(lang, "4.32 Billion yrs (Shwetavaraha)", "४.३२ अरब वर्ष", "૪.૩૨ અબજ વર્ષ", "४,३२०,०००,००० वर्षाणि"),
                vp
            ),
            CosmicLadderItem(
                "brahma_year",
                pick(lang, "1 Year of Brahma", "ब्रह्मा का १ वर्ष", "બ્રહ્માનું ૧ વર્ષ", "ब्रह्मवर्षम्"),
                pick(lang, "360 Brahma days + 360 nights (720 Kalpas)", "३६० दिन + ३६० रात्रि (७२० कल्प)", "૩૬૦ દિવસ + ૩૬૦ રાત (૭૨૦ કલ્પ)", "७२० कल्पाः"),
                pick(lang, "3.1104 Trillion yrs", "३.११०४ खरब वर्ष", "૩.૧૧૦૪ ટ્રિલિયન વર્ષ", "३.११०४×१०¹² वर्षाणि"),
                vp
            ),
            CosmicLadderItem(
                "parardha",
                pick(lang, "Parardha (Half-Life of Brahma)", "परार्ध (ब्रह्मा की अर्ध-आयु)", "પરાર્ધ (બ્રહ્માનું અર્ધ-આયુષ્ય)", "परार्धम्"),
                pick(lang, "50 Brahma years (now in Dvitiya Parardha)", "५० ब्रह्म वर्ष (अभी द्वितीय परार्ध)", "૫૦ બ્રહ્મ વર્ષ (અત્યારે દ્વિતીય પરાર્ધ)", "५० ब्रह्मवर्षाणि"),
                pick(lang, "155.52 Trillion yrs", "१५५.५२ खरब वर्ष", "૧૫૫.૫૨ ટ્રિલિયન વર્ષ", "१५५.५२×१०¹² वर्षाणि"),
                vp
            ),
            CosmicLadderItem(
                "mahakalpa",
                pick(lang, "Mahakalpa / Para (Brahma's Full Life)", "महाकल्प / पर (पूर्ण ब्रह्मायु)", "મહાકલ્પ / પર (પૂર્ણ બ્રહ્માયુ)", "महाकल्पः (परम्)"),
                pick(lang, "100 Brahma years = 2 Parardhas", "१०० ब्रह्म वर्ष = २ परार्ध", "૧૦૦ બ્રહ્મ વર્ષ = ૨ પરાર્ધ", "१०० ब्रह्मवर्षाणि"),
                pick(lang, "311.04 Trillion yrs", "३११.०४ खरब वर्ष", "૩૧૧.૦૪ ટ્રિલિયન વર્ષ", "३११.०४×१०¹² वर्षाणि"),
                vp
            )
        )
    }
}
