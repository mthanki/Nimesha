package io.github.mthanki.nimesha.engine

/**
 * Localized pure-Kotlin meanings, origins, and Puranic/Siddhantic context for:
 * - Shwetavaraha Kalpa, Prathama/Dvitiya Parardha, Srishti Samvat, Mahayuga, Kalpa, Mahakalpa
 * - All 14 Manvantaras of Shwetavaraha Kalpa
 * - All 4 Yugas (Satya, Treta, Dwapara, Kali)
 * - All 60 Samvatsaras (Prabhava .. Parabhava .. Akshaya)
 * - 2 Ayanas, 6 Ritus, 12 Maas (+ Adhik Maas), and 2 Pakshas
 *
 * Zero Android imports; full EN / HI / GU / SA support.
 */
object CosmicMeanings {
    private fun pick(lang: Language, en: String, hi: String, gu: String, sa: String): String =
        when (lang) {
            Language.EN -> en
            Language.HI -> hi
            Language.GU -> gu
            Language.SA -> sa
        }

    fun shwetavarahaKalpa(lang: Language): TermMeaning = TermMeaning(
        title = CosmicStrings.label("kalpa_name", lang),
        deityOrRuler = pick(lang, "Vishnu (Varaha Avatar) · Day 1 of Brahma's 51st Year", "विष्णु (वराह अवतार) · ब्रह्मा के ५१वें वर्ष का प्रथम दिन", "વિષ્ણુ (વરાહ અવતાર) · બ્રહ્માના ૫૧મા વર્ષનો પ્રથમ દિવસ", "विष्णुः (वराहावतारः) · ब्रह्मदिनम्"),
        quality = ChoghadiyaQuality.BEST,
        meaning = pick(
            lang,
            "Literally \"White Boar Era\" — the current Day of Brahma lasting 4.32 billion solar years (1,000 Mahayugas).",
            "अर्थात् 'श्वेत वराह काल' — ब्रह्मा का वर्तमान दिन (४.३२ अरब सौर वर्ष / १,००० महायुग)।",
            "અર્થાત્ 'શ્વેત વરાહ કાળ' — બ્રહ્માનો વર્તમાન દિવસ (૪.૩૨ અબજ સૌર વર્ષ / ૧,૦૦૦ મહાયુગ).",
            "अर्थात् श्वेतवराहकालः — ४.३२ अरबसौरवर्षात्मकं वर्तमानं ब्रह्मदिनम्।"
        ),
        guidance = pick(
            lang,
            "According to the Vishnu & Bhagavata Puranas, at the dawn of this Kalpa Vishnu took the luminous white Varaha form to lift the Earth from the cosmic ocean (Garbhodaka). Every sankalpa recited in traditional puja invokes 'Shwetavaraha Kalpe'.",
            "विष्णु एवं भागवत पुराण के अनुसार इस कल्प के प्रारंभ में भगवान विष्णु ने श्वेत वराह रूप धरकर पृथ्वी को प्रलय-सागर से ऊपर उठाया। हर पारंपरिक पूजा के संकल्प में 'श्वेतवराह कल्पे' का स्मरण किया जाता है।",
            "વિષ્ણુ અને ભાગવત પુરાણ મુજબ આ કલ્પની શરૂઆતમાં ભગવાન વિષ્ણુએ શ્વેત વરાહ રૂપ ધારણ કરીને પૃથ્વીને મહાસાગરમાંથી ઉગારી. દરેક પરંપરાગત પૂજાના સંકલ્પમાં 'શ્વેતવરાહ કલ્પે' બોલાય છે.",
            "विष्णुपुराणानुसारम् अस्य कल्पस्य आदौ भगवता वराहरूपेण पृथ्वी उद्धृता।"
        ),
        categoryTopic = GuideTopic.SAMVAT,
        eyebrow = CosmicStrings.label("cosmic_time", lang),
        openCosmicGuide = true
    )

    fun parardha(isSecond: Boolean, lang: Language): TermMeaning = TermMeaning(
        title = if (isSecond) {
            pick(lang, "Dvitiya Parardha", "द्वितीय परार्ध", "દ્વિતીય પરાર્ધ", "द्वितीयः परार्धः")
        } else {
            pick(lang, "Prathama Parardha", "प्रथम परार्ध", "પ્રથમ પરાર્ધ", "प्रथमः परार्धः")
        },
        deityOrRuler = pick(lang, "50 Brahma Years (155.52 Trillion Solar Years)", "५० ब्रह्म वर्ष (१५५.५२ खरब सौर वर्ष)", "૫૦ બ્રહ્મ વર્ષ (૧૫૫.૫૨ ટ્રિલિયન વર્ષ)", "५० ब्रह्मवर्षाणि"),
        quality = ChoghadiyaQuality.GOOD,
        meaning = if (isSecond) {
            pick(
                lang,
                "The second half of Brahma's 100-year lifespan (Mahakalpa). We stand on Day 1 of Brahma's 51st year.",
                "ब्रह्मा की १००-वर्षीय आयु (महाकल्प) का दूसरा आधा भाग। अभी ५१वें वर्ष का प्रथम दिन चल रहा है।",
                "બ્રહ્માના ૧૦૦ વર્ષના આયુષ્યનો બીજો અર્ધભાગ. અત્યારે ૫૧મા વર્ષનો પ્રથમ દિવસ ચાલી રહ્યો છે.",
                "ब्रह्मायुषः द्वितीयः अर्धभागः। ५१तमस्य वर्षस्य प्रथमं दिनम्।"
            )
        } else {
            pick(
                lang,
                "The first half (Years 1–50) of Brahma's lifespan — completed before the current Shwetavaraha Kalpa.",
                "ब्रह्मा की आयु का प्रथम अर्धभाग (वर्ष १–५०), जो श्वेतवराह कल्प से पहले पूर्ण हो चुका है।",
                "બ્રહ્માના આયુષ્યનો પ્રથમ અર્ધભાગ (વર્ષ ૧–૫૦), જે શ્વેતવરાહ કલ્પ પહેલા પૂર્ણ થયો.",
                "ब्रह्मायुषः प्रथमः अर्धभागः (१–५० वर्षाणि) पूर्णः।"
            )
        },
        guidance = pick(
            lang,
            "'Parardha' combines 'para' (supreme full span) + 'ardha' (half). Each ritual sankalpa names 'Dvitiya Parardhe' right before 'Shwetavaraha Kalpe'.",
            "'परार्ध' का अर्थ है पूर्ण आयु (पर) का आधा (अर्ध)। पारंपरिक संकल्प में 'द्वितीय परार्धे' बोला जाता है।",
            "'પરાર્ધ' એટલે પૂર્ણ આયુષ્ય (પર) નો અડધો ભાગ (અર્ધ). સંકલ્પમાં 'દ્વિતીય પરાર્ધે' બોલાય છે.",
            "परस्य अर्धं परार्धम् — संकल्पे द्वितीयपरार्धे इति उच्चार्यते।"
        ),
        categoryTopic = GuideTopic.SAMVAT,
        eyebrow = CosmicStrings.label("cosmic_time", lang),
        openCosmicGuide = true
    )

    fun srishtiSamvat(lang: Language): TermMeaning = TermMeaning(
        title = CosmicStrings.label("srishti_samvat", lang),
        deityOrRuler = pick(lang, "Surya Siddhanta 1.24", "सूर्य सिद्धान्त १.२४", "સૂર્ય સિદ્ધાંત ૧.૨૪", "सूर्यसिद्धान्तः १.२४"),
        quality = ChoghadiyaQuality.GOOD,
        meaning = pick(
            lang,
            "Years elapsed since active planetary creation began in this Kalpa (Kalpa elapsed minus 17,064,000 years).",
            "वर्तमान कल्प में सक्रिय सृष्टि प्रारंभ से बीते सौर वर्ष (कल्प गत वर्ष − १,७०,६४,०००)।",
            "આ કલ્પમાં સક્રિય સૃષ્ટિ આરંભથી વીતેલા સૌર વર્ષ (કલ્પ ગત વર્ષ − ૧,૭૦,૬૪,૦૦૦).",
            "सक्रियसृष्ट्यारम्भात् गतानि वर्षाणि (कल्पगत − १७,०६४,०००)।"
        ),
        guidance = pick(
            lang,
            "Surya Siddhanta 1.24 records 47,400 divine years (17,064,000 solar years) of quiet preliminary formation before planetary motion began; subtracting this gives exact Srishti Samvat.",
            "सूर्य सिद्धान्त १.२४ के अनुसार ग्रह-गति से पूर्व ४७,४०० दिव्य वर्ष (१,७०,६४,००० सौर वर्ष) प्रारंभिक रचना में लगे।",
            "સૂર્ય સિદ્ધાંત ૧.૨૪ મુજબ ગ્રહ-ગતિ પહેલા ૪૭,૪૦૦ દિવ્ય વર્ષ (૧,૭૦,૬૪,૦૦૦ સૌર વર્ષ) પ્રારંભિક રચનામાં લાગ્યા.",
            "ग्रहगतेः पूर्वं ४७,४०० दिव्यवर्षाणि प्रारम्भरचनायाम् अतीतानि।"
        ),
        categoryTopic = GuideTopic.SAMVAT,
        eyebrow = CosmicStrings.label("cosmic_time", lang),
        openCosmicGuide = true
    )

    fun mahayuga(lang: Language): TermMeaning = TermMeaning(
        title = CosmicStrings.label("mahayuga_short", lang),
        deityOrRuler = pick(lang, "Chaturyuga · 12,000 Divine Years (4,320,000 Solar Years)", "चतुर्युग · १२,००० दिव्य वर्ष (४३,२०,००० सौर वर्ष)", "ચતુર્યુગ · ૧૨,૦૦૦ દિવ્ય વર્ષ (૪૩,૨૦,૦૦૦ વર્ષ)", "चतुर्युगम् · ४,३२०,००० वर्षाणि"),
        quality = ChoghadiyaQuality.GOOD,
        meaning = pick(
            lang,
            "One complete cycle of Satya + Treta + Dwapara + Kali Yuga in a 4 : 3 : 2 : 1 ratio.",
            "सत्य, त्रेता, द्वापर और कलि — चारों युगों का ४:३:२:१ अनुपात में एक पूर्ण चक्र।",
            "સત્ય, ત્રેતા, દ્વાપર અને કલિ — ચારેય યુગનું ૪:૩:૨:૧ પ્રમાણમાં એક પૂર્ણ ચક્ર.",
            "सत्य-त्रेता-द्वापर-कलीनां चतुर्णां युगानामेकं चक्रम्।"
        ),
        guidance = pick(
            lang,
            "Each Manvantara contains 71 Mahayugas. We are currently inside the 28th Mahayuga of Vaivasvata Manvantara.",
            "एक मन्वन्तर में ७१ महायुग होते हैं। हम वर्तमान में वैवस्वत मन्वन्तर के २८वें महायुग में हैं।",
            "એક મન્વંતરમાં ૭૧ મહાયુગ હોય છે. આપણે અત્યારે વૈવસ્વત મન્વંતરના ૨૮મા મહાયુગમાં છીએ.",
            "एकस्मिन् मन्वन्तरे ७१ महायुगानि। वयम् अष्टाविंशतितमे महायुगे स्मः।"
        ),
        categoryTopic = GuideTopic.SAMVAT,
        eyebrow = CosmicStrings.label("cosmic_time", lang),
        openCosmicGuide = true
    )

    fun kalpa(lang: Language): TermMeaning = shwetavarahaKalpa(lang)

    fun mahakalpa(lang: Language): TermMeaning = TermMeaning(
        title = pick(lang, "Mahakalpa (Para)", "महाकल्प (पर)", "મહાકલ્પ (પર)", "महाकल्पः (परम्)"),
        deityOrRuler = pick(lang, "100 Brahma Years · 311.04 Trillion Solar Years", "१०० ब्रह्म वर्ष · ३११.०४ खरब सौर वर्ष", "૧૦૦ બ્રહ્મ વર્ષ · ૩૧૧.૦૪ ટ્રિલિયન વર્ષ", "१०० ब्रह्मवर्षाणि"),
        quality = ChoghadiyaQuality.BEST,
        meaning = pick(
            lang,
            "One complete lifespan of Brahma — 2 Parardhas, or 72,000 Kalpas (36,000 days + 36,000 nights).",
            "ब्रह्मा का संपूर्ण जीवनकाल — २ परार्ध अर्थात् ७२,००० कल्प (३६,००० दिन व ३६,००० रात्रि)।",
            "બ્રહ્માનું સંપૂર્ણ આયુષ્ય — ૨ પરાર્ધ એટલે ૭૨,૦૦૦ કલ્પ (૩૬,૦૦૦ દિવસ અને ૩૬,૦૦૦ રાત).",
            "ब्रह्मणः सम्पूर्णम् आयुः — द्वौ परार्धौ (७२,००० कल्पाः)।"
        ),
        guidance = pick(
            lang,
            "At the end of a Mahakalpa comes Prakrita Pralaya (great cosmic dissolution), followed by serene rest before a fresh cosmos arises.",
            "महाकल्प के अंत में प्राकृत प्रलय होता है, और विश्राम के बाद पुनः नवीन सृष्टि का चक्र चलता है।",
            "મહાકલ્પના અંતે પ્રાકૃત પ્રલય થાય છે અને વિશ્રામ બાદ ફરી નવી સૃષ્ટિ રચાય છે.",
            "महाकल्पान्ते प्राकृतप्रलयः भवति, ततः पुनः नवसृष्टिः।"
        ),
        categoryTopic = GuideTopic.SAMVAT,
        eyebrow = CosmicStrings.label("cosmic_time", lang),
        openCosmicGuide = true
    )

    fun yuga(yuga: Yuga, lang: Language): TermMeaning = when (yuga) {
        Yuga.SATYA -> TermMeaning(
            title = CosmicStrings.yugaName(yuga, lang),
            deityOrRuler = pick(lang, "4,800 Divine Yrs · 1,728,000 Solar Yrs (4×)", "४,८०० दिव्य वर्ष · १७,२८,००० सौर वर्ष (४×)", "૪,૮૦૦ દિવ્ય વર્ષ · ૧૭,૨૮,૦૦૦ વર્ષ (૪×)", "१,७२८,००० वर्षाणि (४×)"),
            quality = ChoghadiyaQuality.BEST,
            meaning = pick(lang, "Golden Age of Truth (Krita Yuga) — Dharma stands firm on all four legs.", "सत्य और कृत का स्वर्ण युग — धर्म चारों चरणों पर पूर्ण स्थित।", "સત્ય અને કૃતનો સુવર્ણ યુગ — ધર્મ ચારેય પગ પર પૂર્ણ સ્થિત.", "सत्यस्य स्वर्णयुगम् — धर्मः चतुष्पाद् भवति।"),
            guidance = pick(lang, "Traditionally marked by clarity, meditation, harmony, and effortless truthfulness.", "परंपरा अनुसार ज्ञान, ध्यान, शांति और सत्यनिष्ठा का काल।", "પરંપરા મુજબ જ્ઞાન, ધ્યાન, શાંતિ અને સત્યનિષ્ઠાનો કાળ.", "ध्यानाय सत्यनिष्ठायै च प्रसिद्धं युगम्।"),
            categoryTopic = GuideTopic.SAMVAT,
            eyebrow = CosmicStrings.label("cosmic_time", lang),
            openCosmicGuide = true
        )
        Yuga.TRETA -> TermMeaning(
            title = CosmicStrings.yugaName(yuga, lang),
            deityOrRuler = pick(lang, "3,600 Divine Yrs · 1,296,000 Solar Yrs (3×)", "३,६०० दिव्य वर्ष · १२,९६,००० सौर वर्ष (३×)", "૩,૬૦૦ દિવ્ય વર્ષ · ૧૨,૯૬,૦૦૦ વર્ષ (૩×)", "१,२९६,००० वर्षाणि (३×)"),
            quality = ChoghadiyaQuality.GOOD,
            meaning = pick(lang, "Age of Three — Dharma stands on three legs; sacred yajna and righteous duty flourish.", "त्रेता युग — धर्म तीन चरणों पर; यज्ञ व कर्तव्य निष्ठा का युग।", "ત્રેતા યુગ — ધર્મ ત્રણ પગ પર; યજ્ઞ અને કર્તવ્ય નિષ્ઠાનો યુગ.", "त्रेतायुगम् — धर्मः त्रिपाद् भवति।"),
            guidance = pick(lang, "Traditional era of Sri Rama and the Ramayana.", "मर्यादा पुरुषोत्तम श्री राम एवं रामायण का पारंपरिक युग।", "મર્યાદા પુરુષોત્તમ શ્રી રામ અને રામાયણનો પરંપરાગત યુગ.", "श्रीरामस्य रामायणस्य च कालः।"),
            categoryTopic = GuideTopic.SAMVAT,
            eyebrow = CosmicStrings.label("cosmic_time", lang),
            openCosmicGuide = true
        )
        Yuga.DWAPARA -> TermMeaning(
            title = CosmicStrings.yugaName(yuga, lang),
            deityOrRuler = pick(lang, "2,400 Divine Yrs · 864,000 Solar Yrs (2×)", "२,४०० दिव्य वर्ष · ८,६४,००० सौर वर्ष (२×)", "૨,૪૦૦ દિવ્ય વર્ષ · ૮,૬૪,૦૦૦ વર્ષ (૨×)", "८६४,००० वर्षाणि (२×)"),
            quality = ChoghadiyaQuality.NEUTRAL,
            meaning = pick(lang, "Age of Two — Dharma stands balanced on two legs; devotion, scripture, and inquiry grow.", "द्वापर युग — धर्म दो चरणों पर; भक्ति, शास्त्र व विवेक का काल।", "દ્વાપર યુગ — ધર્મ બે પગ પર; ભક્તિ, શાસ્ત્ર અને વિવેકનો કાળ.", "द्वापरयुगम् — धर्मः द्विपाद् भवति।"),
            guidance = pick(lang, "Traditional era of Sri Krishna, Vyasa's compilation of the Vedas, and the Mahabharata.", "श्री कृष्ण, महर्षि वेदव्यास एवं महाभारत का पारंपरिक युग।", "શ્રી કૃષ્ણ, મહર્ષિ વેદવ્યાસ અને મહાભારતનો પરંપરાગત યુગ.", "श्रीकृष्णस्य महाभारतस्य च कालः।"),
            categoryTopic = GuideTopic.SAMVAT,
            eyebrow = CosmicStrings.label("cosmic_time", lang),
            openCosmicGuide = true
        )
        Yuga.KALI -> TermMeaning(
            title = CosmicStrings.yugaName(yuga, lang),
            deityOrRuler = pick(lang, "1,200 Divine Yrs · 432,000 Solar Yrs (1×) · Current", "१,२०० दिव्य वर्ष · ४,३२,००० सौर वर्ष (१×) · वर्तमान", "૧,૨૦૦ દિવ્ય વર્ષ · ૪,૩૨,૦૦૦ વર્ષ (૧×) · વર્તમાન", "४३२,००० वर्षाणि (१×) · वर्तमानम्"),
            quality = ChoghadiyaQuality.NEUTRAL,
            meaning = pick(lang, "The present age (begun Feb 18, 3102 BCE) — Dharma stands on one leg, yet sincere remembrance bears immense fruit.", "वर्तमान युग (प्रारंभ ३१०२ ई.पू.) — धर्म एक चरण पर; पर सच्चा स्मरण व सेवा असीम फल देते हैं।", "વર્તમાન યુગ (આરંભ ૩૧૦૨ ઈ.પૂ.) — ધર્મ એક પગ પર; છતાં સાચું સ્મરણ અને સેવા અનંત ફળ આપે છે.", "वर्तमानं कलियुगम् — धर्मः एकपाद्, तथापि स्मरणेन सिद्धिः।"),
            guidance = pick(lang, "Completed Kali years advance automatically every Chaitra Shukla Pratipada via Shaka Samvat + 3,179.", "कलि गत वर्ष प्रत्येक चैत्र शुक्ल प्रतिपदा पर शक संवत् + ३,१७९ से स्वतः बढ़ते हैं।", "કલિ ગત વર્ષ દર ચૈત્ર સુદ ૧ ના રોજ શક સંવત + ૩,૧૭૯ થી આપમેળે વધે છે.", "चैत्रशुक्लप्रतिपदायां स्वतः वर्धते।"),
            categoryTopic = GuideTopic.SAMVAT,
            eyebrow = CosmicStrings.label("cosmic_time", lang),
            openCosmicGuide = true
        )
    }

    private fun manvantaraNote(id: String): String = when (id) {
        "swayambhuva" -> "1st Manu (self-born, son of Brahma) — established early social order and the Manusmriti lineage."
        "swarochisha" -> "2nd Manu (son of Agni) — revered for luminous asceticism and fire-wisdom."
        "uttama" -> "3rd Manu (son of Uttanapada / brother of Dhruva) — era of steadfast devotion."
        "tamasa" -> "4th Manu (brother of Uttama) — remembered for Vishnu's Gajendra Moksha protection."
        "raivata" -> "5th Manu (son of Tamasa) — era of peaceful Vedic flourishing."
        "chakshusha" -> "6th Manu (descendant of Dhruva) — the epoch immediately preceding ours; Samudra Manthana."
        "vaivasvata" -> "7th Manu (Shraddhadeva, son of Surya/Vivasvan) — OUR CURRENT MANVANTARA. All recorded human history, Ramayana, and Mahabharata occur here."
        "savarni" -> "8th Manu (son of Surya & Chhaya) — first of the seven upcoming Manvantaras."
        "daksha_savarni" -> "9th Manu (son of Varuna) — future epoch in Shwetavaraha Kalpa."
        "brahma_savarni" -> "10th Manu (son of Upashloka) — future epoch in Shwetavaraha Kalpa."
        "dharma_savarni" -> "11th Manu — future epoch dedicated to upholding cosmic law (Dharma)."
        "rudra_savarni" -> "12th Manu — future epoch in Shwetavaraha Kalpa."
        "deva_savarni" -> "13th Manu (Rauchya / Deva Savarni) — future epoch in Shwetavaraha Kalpa."
        else -> "14th & final Manu (Bhautya / Indra Savarni) — closes Shwetavaraha Kalpa before Brahma's night."
    }

    fun manvantara(info: ManvantaraInfo, lang: Language): TermMeaning {
        val statusStr = CosmicStrings.statusLabel(info.status, lang)
        val name = CosmicStrings.manvantaraName(info.id, lang)
        val isCurr = info.status == ManvantaraStatus.CURRENT
        return TermMeaning(
            title = "$name ${CosmicStrings.label("manvantara_short", lang)}",
            deityOrRuler = "#${info.number} / 14 · $statusStr · 71 Mahayugas",
            quality = when (info.status) {
                ManvantaraStatus.CURRENT -> ChoghadiyaQuality.BEST
                ManvantaraStatus.COMPLETED -> ChoghadiyaQuality.GOOD
                ManvantaraStatus.FUTURE -> ChoghadiyaQuality.NEUTRAL
            },
            meaning = pick(
                lang,
                "306,720,000 solar years (plus a 1,728,000-yr Satya twilight Sandhi).",
                "३०,६७,२०,००० सौर वर्ष (+ १७,२८,००० वर्ष सत्य संधि)।",
                "૩૦,૬૭,૨૦,૦૦૦ સૌર વર્ષ (+ ૧૭,૨૮,૦૦૦ વર્ષ સત્ય સંધિ).",
                "३०६,७२०,००० सौरवर्षाणि (+ सन्ध्याकालः)।"
            ),
            guidance = manvantaraNote(info.id) + if (isCurr) {
                pick(lang, " (Active now: 28th Mahayuga, Kali Yuga.)", " (वर्तमान: २८वाँ महायुग, कलि युग।)", " (વર્તમાન: ૨૮મું મહાયુગ, કલિ યુગ.)", " (वर्तमानम्)")
            } else "",
            categoryTopic = GuideTopic.SAMVAT,
            eyebrow = CosmicStrings.label("manvantara_short", lang),
            openCosmicGuide = true
        )
    }

    // Concise traditional meaning for all 60 Samvatsaras (0=Prabhava..59=Akshaya)
    private val SAMVATSARA_MEANINGS_EN = arrayOf(
        "Origin / Manifestation — first year of the 60-year Jovian cycle.",
        "Splendor / Radiance — abundant expression and prosperity.",
        "Pure / Bright — clarity, virtue, and auspiciousness.",
        "Joy / Gladness — uplifting spirit and celebration.",
        "Lord of Creatures — creative stewardship and growth.",
        "Luminous Sage — devotion, fire, and wisdom.",
        "Auspicious Face — gracious beginnings and harmony.",
        "Being / Becoming — steady unfoldment and composure.",
        "Youthful — vigor, fresh energy, and momentum.",
        "Creator / Supporter — order, patience, and building.",
        "Supreme Ruler — dignity, sovereignty, and clarity.",
        "Abundant Harvest — nourishment and ample resources.",
        "Churning / Energetic — dynamic effort and change.",
        "Valor / Courage — overcoming obstacles boldly.",
        "Dharma Bull / Steadfast — strength and uprightness.",
        "Bright-Rayed — brilliance, creativity, and insight.",
        "Self-Luminous — inner confidence and integrity.",
        "Crossing Over — safe passage and resolution.",
        "Earthly — grounded work, home, and stability.",
        "Expenditure / Release — letting go and prudent budgeting.",
        "All-Victorious — triumph through calm persistence.",
        "All-Sustaining — holding responsibilities steadily.",
        "Opposing / Contrast — resolving tension with patience.",
        "Transformed — adaptation and unexpected turns.",
        "Intense / Sharp — focus, heat, and decisive trimming.",
        "Delight / Joy-Giver — warmth, family, and comfort.",
        "Victory — constructive success and milestones.",
        "Conquest / Triumph — perseverance rewarded.",
        "Heart-Stirring — affection, arts, and beauty.",
        "Stern-Faced — candor and careful speech.",
        "Steady / Golden-Balanced — calm pacing and wealth.",
        "Measured / Lingering — patience pays dividends.",
        "Shifting — flexible planning and calm adaptability.",
        "Night / Quiet Grace — introspection and renewal.",
        "Floating / Swift — travel, trade, and movement.",
        "Doing Good — generosity and constructive harmony.",
        "Radiant / Gracious — beauty and well-earned praise.",
        "Fierce / Driven — channel strong energy wisely.",
        "All-Wealthy / Universal Good — broad abundance.",
        "Humbling / Overturning Pride — current Shaka 1948 (2026–27); calls for humility and steady dharma.",
        "Leaping Forward — nimble breakthroughs.",
        "Pivot / Anchor — turning point and firm resolve.",
        "Gentle / Benevolent — kindness, peace, and balance.",
        "Ordinary / Simple — honest everyday steadiness.",
        "Counteracting Obstacles — clearing stuck patterns.",
        "Surrounding / Embracing — protection and completion.",
        "Reckless / Alert — stay attentive and measured.",
        "Bliss / Deep Joy — gratitude and contentment.",
        "Fierce Protector — courage against negativity.",
        "Reed / Pure Light — resilience and clean conduct.",
        "Golden-Tawny — warm insight and vitality.",
        "Bound by Time — respecting rhythm and patience.",
        "Accomplished — goals fulfilled cleanly.",
        "Awakening Fire — transformative discipline.",
        "Restless Mind — calm reflection before acting.",
        "Great Drum — announcements, fame, and celebration.",
        "Vital Flow — energetic renewal and healing.",
        "Red-Eyed / Intense — steady temper and compassion.",
        "Fiery — channel zeal toward constructive work.",
        "Imperishable — enduring legacy closing the 60-year cycle."
    )

    fun samvatsara(index: Int, lang: Language): TermMeaning {
        val i = ((index % 60) + 60) % 60
        val name = VedicStrings.samvatsara(i, lang)
        val enMeaning = SAMVATSARA_MEANINGS_EN[i]
        return TermMeaning(
            title = name,
            deityOrRuler = pick(lang, "Samvatsara ${i + 1} / 60", "संवत्सर ${i + 1} / 60", "સંવત્સર ${i + 1} / 60", "संवत्सरः ${i + 1} / 60"),
            quality = ChoghadiyaQuality.GOOD,
            meaning = pick(lang, enMeaning, "$name — ६०-वर्षीय संवत्सर चक्र का वर्ष ${i + 1}/60।", "$name — ૬૦ વર્ષના સંવત્સર ચક્રનું વર્ષ ${i + 1}/60.", "$name — षष्टिसंवत्सरचक्रस्य ${i + 1}/60 वर्षम्।"),
            guidance = pick(
                lang,
                "Each year in the 60-year Jovian-calendar cycle bears a poetic Sanskrit name from Prabhava (1) to Akshaya (60), shared across traditional Indian Panchangs.",
                "प्रभव (१) से अक्षय (६०) तक हर वर्ष का एक विशेष पारंपरिक नाम होता है, जो सभी पंचांगों में संकल्प हेतु प्रयुक्त होता है।",
                "પ્રભવ (૧) થી અક્ષય (૬૦) સુધી દરેક વર્ષનું એક વિશેષ પરંપરાગત નામ હોય છે, જે પૂજા સંકલ્પમાં વપરાય છે.",
                "प्रभवात् अक्षयान्तं ६० नामानि वर्षाणि सन्ति।"
            ),
            categoryTopic = GuideTopic.SAMVATSARA,
            eyebrow = VedicStrings.label("samvatsara", lang)
        )
    }

    fun ayana(index: Int, lang: Language): TermMeaning {
        val isUttara = index == 0
        val title = VedicStrings.ayana(index, lang)
        return TermMeaning(
            title = title,
            deityOrRuler = if (isUttara) {
                pick(lang, "Makara → Mithuna (~Jan 14 – Jul 16)", "मकर → मिथुन (~१४ जन – १६ जुला)", "મકર → મિથુન (~૧૪ જાન્યુ – ૧૬ જુલાઈ)", "मकरतः मिथुनपर्यन्तम्")
            } else {
                pick(lang, "Karkata → Dhanu (~Jul 16 – Jan 14)", "कर्क → धनु (~१६ जुला – १४ जन)", "કર્ક → ધનુ (~૧૬ જુલાઈ – ૧૪ જાન્યુ)", "कर्कतः धनुपर्यन्तम्")
            },
            quality = if (isUttara) ChoghadiyaQuality.BEST else ChoghadiyaQuality.GOOD,
            meaning = if (isUttara) {
                pick(lang, "Northward apparent solar course — traditionally the 'daytime' of the Devas.", "सूर्य की उत्तराभिमुख गति — परंपरा में देवताओं का दिन।", "સૂર્યની ઉત્તર તરફની ગતિ — પરંપરામાં દેવોનો દિવસ.", "सूर्यस्य उत्तरगतिः — देवदिनम्।")
            } else {
                pick(lang, "Southward apparent solar course — traditionally the 'nighttime' of the Devas.", "सूर्य की दक्षिणाभिमुख गति — परंपरा में देवताओं की रात्रि।", "સૂર્યની દક્ષિણ તરફની ગતિ — પરંપરામાં દેવોની રાત્રિ.", "सूर्यस्य दक्षिणगतिः — देवरात्रिः।")
            },
            guidance = if (isUttara) {
                pick(lang, "Begins at Makara Sankranti (Uttarayan). Associated with lengthening days, renewal, and auspicious beginnings.", "मकर संक्रांति से प्रारंभ; बढ़ते दिन, प्रकाश व शुभ कार्यों से जुड़ा।", "મકરસંક્રાંતિથી શરૂ; વધતા દિવસ, પ્રકાશ અને શુભ પ્રારંભ સાથે જોડાયેલું.", "मकरसङ्क्रान्तितः आरभ्यते।")
            } else {
                pick(lang, "Begins at Karkata Sankranti. Associated with monsoon/autumn/early-winter inwardness, devotion, and study (Chaturmas).", "कर्क संक्रांति से प्रारंभ; वर्षा/शरद/हेमंत, साधना व अध्ययन का काल।", "કર્કસંક્રાંતિથી શરૂ; વર્ષા/શરદ/હેમંત અને સાધના-અધ્યયનનો કાળ.", "कर्कसङ्क्रान्तितः आरभ्यते।")
            },
            categoryTopic = GuideTopic.AYANA_RITU,
            eyebrow = VedicStrings.label("ayana", lang)
        )
    }

    fun ritu(index: Int, lang: Language): TermMeaning {
        val i = index.coerceIn(0, 5)
        val title = VedicStrings.ritu(i, lang)
        val (months, desc) = when (i) {
            0 -> "Chaitra · Vaishakha" to "Spring (Vasanta) — blossoming renewal, balanced warmth, and lively vitality."
            1 -> "Jyeshtha · Ashadha" to "Summer (Grishma) — bright heat, stillness, hydration, and rest."
            2 -> "Shravana · Bhadrapada" to "Monsoon (Varsha) — renewing rains, devotion, and inward contemplation."
            3 -> "Ashwin · Kartika" to "Autumn (Sharad) — clear skies, bright moonlight, Navratri & Deepavali."
            4 -> "Margashirsha · Pausha" to "Early Winter (Hemanta) — crisp mornings, strong digestion, nourishment, and grounding."
            else -> "Magha · Phalguna" to "Late Winter / Dew (Shishira) — cool clarity yielding into Vasant Panchami & Holi."
        }
        return TermMeaning(
            title = title,
            deityOrRuler = months,
            quality = ChoghadiyaQuality.GOOD,
            meaning = pick(lang, desc, "$title — ६ वैदिक ऋतुओं में से एक ($months)।", "$title — ૬ વૈદિક ઋતુઓમાંની એક ($months).", "$title — षड्रितुषु एकः।"),
            guidance = pick(
                lang,
                "Ayurveda and Vedic calendars pair two lunar months per Ritu to harmonize daily rhythm with Earth's seasons.",
                "आयुर्वेद व पंचांग दो चंद्र मासों की एक ऋतु मानते हैं ताकि जीवन प्रकृति से जुड़े।",
                "આયુર્વેદ અને પંચાંગ બે ચંદ્ર માસની એક ઋતુ ગણે છે જેથી દિનચર્યા ઋતુ સાથે રહે.",
                "द्वौ मासौ एका ऋतुः इति वैदिकगणना।"
            ),
            categoryTopic = GuideTopic.AYANA_RITU,
            eyebrow = VedicStrings.label("ritu", lang)
        )
    }

    private val MAAS_NOTES_EN = arrayOf(
        "Spring's opening month — Chaitra Navratri, Ugadi/Gudi Padwa, Ram Navami.",
        "Peak spring/early summer — Akshaya Tritiya, Buddha Purnima.",
        "Early summer — Vat Savitri, Ganga Dussehra, Nirjala Ekadashi.",
        "Monsoon onset — Guru Purnima, Rath Yatra, Devshayani Ekadashi.",
        "Sacred Shiva month — Shravana Mondays, Raksha Bandhan, Janmashtami.",
        "Monsoon harvest & wisdom — Ganesh Chaturthi, Pitru Paksha.",
        "Autumn brilliance — Sharad Navratri, Dussehra, Sharad Purnima.",
        "Festival of lights — Deepavali, Bestu Varsh (Gujarati New Year), Dev Uthani.",
        "Early winter serenity (Agrahayana) — Gita Jayanti; praised in the Gita ('Among months I am Margashirsha').",
        "Quiet winter solstice season — Makara Sankranti approaches near its close.",
        "Pure bathing & learning — Vasant Panchami, Maha Shivaratri.",
        "Final lunar month closing the year — Holika Dahan & Holi."
    )

    fun maas(index: Int, isAdhik: Boolean, lang: Language): TermMeaning {
        val i = index.coerceIn(0, 11)
        val title = VedicStrings.maas(i, isAdhik, lang)
        val note = if (isAdhik) {
            pick(
                lang,
                "Adhik Maas (Purushottama Maas) — extra leap month inserted automatically when no sidereal Sankranti falls inside a lunation, keeping lunar festivals aligned with seasons.",
                "अधिक मास (पुरुषोत्तम मास) — बिना संक्रांति वाला अतिरिक्त चंद्र माह जो त्योहारों को ऋतुओं से जोड़े रखता है।",
                "અધિક માસ (પુરુષોત્તમ માસ) — સંક્રાંતિ વિનાનો વધારાનો ચંદ્ર માસ જે તહેવારોને ઋતુઓ સાથે રાખે છે.",
                "अधिकमासः (पुरुषोत्तममासः) — संक्रान्तिरहितश्चान्द्रमासः।"
            )
        } else {
            MAAS_NOTES_EN[i]
        }
        return TermMeaning(
            title = title,
            deityOrRuler = pick(lang, "Lunar Month ${i + 1} / 12", "चंद्र मास ${i + 1} / 12", "ચંદ્ર માસ ${i + 1} / 12", "चान्द्रमासः ${i + 1} / 12"),
            quality = if (isAdhik) ChoghadiyaQuality.BEST else ChoghadiyaQuality.GOOD,
            meaning = pick(lang, "Named after the Nakshatra near the month's Full Moon.", "मास का नाम उसकी पूर्णिमा के निकट स्थित नक्षत्र पर आधारित है।", "માસનું નામ તેની પૂનમ પાસેના નક્ષત્ર પરથી પડ્યું છે.", "पूर्णिमानक्षत्राधारितं मासनाम।"),
            guidance = note,
            categoryTopic = if (isAdhik) GuideTopic.ADHIK_MAAS else GuideTopic.MAAS,
            eyebrow = VedicStrings.label("maas", lang)
        )
    }

    fun paksha(paksha: Paksha, lang: Language): TermMeaning {
        val isShukla = paksha == Paksha.SHUKLA
        return TermMeaning(
            title = VedicStrings.paksha(paksha, lang),
            deityOrRuler = if (isShukla) {
                pick(lang, "Bright / Waxing Fortnight (Sud)", "शुक्ल / बढ़ता पक्ष", "સુદ / વધતો પક્ષ", "शुक्लपक्षः (वृद्धिः)")
            } else {
                pick(lang, "Dark / Waning Fortnight (Vad)", "कृष्ण / घटता पक्ष", "વદ / ઘટતો પક્ષ", "कृष्णपक्षः (क्षयः)")
            },
            quality = ChoghadiyaQuality.GOOD,
            meaning = if (isShukla) {
                pick(lang, "15 Tithis from Amavasya toward luminous Purnima (Full Moon).", "अमावस्या से पूर्णिमा तक की १५ तिथियाँ।", "અમાસથી પૂનમ સુધીની ૧૫ તિથિઓ.", "अमावस्यायाः पूर्णिमापर्यन्तम्।")
            } else {
                pick(lang, "15 Tithis from Purnima toward quiet Amavasya (New Moon).", "पूर्णिमा से अमावस्या तक की १५ तिथियाँ।", "પૂનમથી અમાસ સુધીની ૧૫ તિથિઓ.", "पूर्णिमायाः अमावस्यापर्यन्तम्।")
            },
            guidance = if (isShukla) {
                pick(lang, "Growth, visibility, and outward beginnings; identical month name in Amanta and Purnimanta systems.", "वृद्धि व नवीन प्रारंभ; अमांत व पूर्णिमांत दोनों में मास नाम समान रहता है।", "વૃદ્ધિ અને નવી શરૂઆત; અમાંત અને પૂર્ણિમાંત બંનેમાં નામ સરખું રહે છે.", "उभयपद्धत्योः समानं मासनाम।")
            } else {
                pick(lang, "Rest, reflection, and ancestral remembrance (Purnimanta names this fortnight 1 month ahead of Amanta).", "विश्राम, चिंतन व पितृ स्मरण (पूर्णिमांत में मास नाम १ माह आगे रहता है)।", "વિશ્રામ, ચિંતન અને પિતૃ સ્મરણ (પૂર્ણિમાંતમાં માસ નામ ૧ મહિનો આગળ હોય છે).", "पूर्णिमान्ते एकमासः अग्रे गण्यते।")
            },
            categoryTopic = GuideTopic.PAKSHA,
            eyebrow = VedicStrings.label("paksha", lang)
        )
    }
}
