package io.github.mthanki.nimesha.engine

/**
 * Individual term meaning & practical cue for every Muhurta (30), Choghadiya (7),
 * Nakshatra (27), Tithi (15), Hora (7), and Prahar (8).
 * Pure Kotlin, zero Android imports, localized across EN / HI / GU / SA.
 */
data class TermMeaning(
    val title: String,
    val deityOrRuler: String,
    val quality: ChoghadiyaQuality,
    val meaning: String,
    val guidance: String,
    val categoryTopic: GuideTopic,
    val eyebrow: String = "",
    val openCosmicGuide: Boolean = false
)

object VedicMeanings {
    private fun pick(lang: Language, en: String, hi: String, gu: String, sa: String): String =
        when (lang) {
            Language.EN -> en
            Language.HI -> hi
            Language.GU -> gu
            Language.SA -> sa
        }

    private fun muhurtaMeta(index: Int): Triple<String, ChoghadiyaQuality, String> {
        // Triple(EN deity/literal meaning, quality, EN guidance)
        return when (index.coerceIn(0, 29)) {
            0 -> Triple("Rudra (Shiva · The Fierce)", ChoghadiyaQuality.AVOID, "Quiet contemplation or routine tasks; avoid gentle negotiations.")
            1 -> Triple("Ahi (Serpent · Hidden Force)", ChoghadiyaQuality.AVOID, "Stay observant and cautious; avoid risky commitments.")
            2 -> Triple("Mitra (Friend · Covenant)", ChoghadiyaQuality.GOOD, "Ideal for friendships, teamwork, agreements, and reconciliations.")
            3 -> Triple("Pitri (Ancestors)", ChoghadiyaQuality.NEUTRAL, "Honoring heritage, remembrance, and steady family duties.")
            4 -> Triple("Vasu (Bright Elemental Deities)", ChoghadiyaQuality.GOOD, "Prosperity, home matters, craftsmanship, and material planning.")
            5 -> Triple("Varaha (Protector · Sustainer)", ChoghadiyaQuality.GOOD, "Groundwork, property, protection, and decisive execution.")
            6 -> Triple("Vishvedeva (All-Gods · Collective)", ChoghadiyaQuality.BEST, "Broadly auspicious for ceremonies, community work, and auspicious starts.")
            7 -> Triple("Vidhi / Abhijit (Victorious)", ChoghadiyaQuality.BEST, "The jewel of midday — traditionally favored for vital beginnings and resolve.")
            8 -> Triple("Satmukhi (Bright · Many-Faced)", ChoghadiyaQuality.GOOD, "Learning, writing, clear speech, and creative exploration.")
            9 -> Triple("Puruhuta (Indra · Invoked)", ChoghadiyaQuality.GOOD, "Leadership, courage, important meetings, and initiative.")
            10 -> Triple("Vahini (Agni · Carrier)", ChoghadiyaQuality.NEUTRAL, "Energy, cooking, discipline, and clearing backlog tasks.")
            11 -> Triple("Naktankara (Night-Maker)", ChoghadiyaQuality.NEUTRAL, "Wrapping up daytime projects and preparing for evening.")
            12 -> Triple("Varuna (Cosmic Order · Waters)", ChoghadiyaQuality.GOOD, "Integrity, oaths, calm reflection, and creative flow.")
            13 -> Triple("Aryaman (Nobility · Honor)", ChoghadiyaQuality.GOOD, "Kindness, social bonds, hospitality, and dignified dealings.")
            14 -> Triple("Bhaga (Fortune · Dusk Blessing)", ChoghadiyaQuality.GOOD, "Gratitude, evening prayers, and closing the day harmoniously.")
            // Night Muhurtas (15..29)
            15 -> Triple("Girisha (Lord of Mountains)", ChoghadiyaQuality.GOOD, "Dusk stillness, meditation, and evening lamp lighting.")
            16 -> Triple("Ajapada (One-Footed Pillar)", ChoghadiyaQuality.NEUTRAL, "Steady quiet focus, reading, and inner grounding.")
            17 -> Triple("Ahirbudhnya (Deep Cosmic Serpent)", ChoghadiyaQuality.GOOD, "Deep study, journaling, and connecting with subtle insights.")
            18 -> Triple("Pushan (Nourisher · Safe Guide)", ChoghadiyaQuality.BEST, "Nourishment, travel safety, family warmth, and caring acts.")
            19 -> Triple("Ashwini (Twin Healers)", ChoghadiyaQuality.BEST, "Rest, healing routines, light wellness, and gentle renewal.")
            20 -> Triple("Yama (Restraint · Dusk Law)", ChoghadiyaQuality.AVOID, "Wind down early; avoid disputes or impulsive decisions.")
            21 -> Triple("Agni (Sacred Fire · Vigilance)", ChoghadiyaQuality.NEUTRAL, "Quiet prayer, warmth, or disciplined nocturnal work.")
            22 -> Triple("Vidhatri (Creator · Orderer)", ChoghadiyaQuality.GOOD, "Dreaming, setting intentions, and restful sleep.")
            23 -> Triple("Chanda (Intense Moon-Force)", ChoghadiyaQuality.AVOID, "Deep midnight stillness — prioritize rest over heated talk.")
            24 -> Triple("Aditi (Boundless Mother)", ChoghadiyaQuality.GOOD, "Deep restoration, compassion, and quiet letting go.")
            25 -> Triple("Jiva (Brihaspati · Life Force)", ChoghadiyaQuality.BEST, "Wisdom, peaceful sleep, and early-dawn spiritual awakening.")
            26 -> Triple("Vishnu (All-Pervading Preserver)", ChoghadiyaQuality.BEST, "Harmony, devotion, early study, and gentle clarity.")
            27 -> Triple("Yumigadyuti (Pre-Dawn Glow)", ChoghadiyaQuality.GOOD, "Waking gently, breathwork, and preparing mind for dawn.")
            28 -> Triple("Brahma (Creator · Dawn Silence)", ChoghadiyaQuality.BEST, "The premier sacred hour for meditation, mantra, study, and clarity.")
            else -> Triple("Samudra (Cosmic Ocean)", ChoghadiyaQuality.GOOD, "Calm pre-sunrise transition; stretch, hydrate, and greet the sun.")
        }
    }

    private val MUHURTA_DEITY_HI = arrayOf(
        "रुद्र (शिव)", "अहि (सर्प)", "मित्र (मैत्री)", "पितृ (पूर्वज)", "वसु (समृद्धि)",
        "वराह (रक्षक)", "विश्वेदेव (सर्वदेव)", "अभिजित् (विजय)", "सतमुखी (तेज)", "पुरुहूत (इन्द्र)",
        "वाहिनी (अग्नि)", "नक्तनकर (रात्रिकार)", "वरुण (ऋत/जल)", "अर्यमन (सौजन्य)", "भग (सौभाग्य)",
        "गिरीश (शिव)", "अजपाद (स्थिरता)", "अहिर्बुध्न्य (गहन)", "पूषा (पोषक/मार्गदर्शक)", "अश्विनी (चिकित्सक)",
        "यम (संयम)", "अग्नि (जागरण)", "विधातृ (सृजक)", "चण्ड (तीव्र)", "अदिति (अनंत माता)",
        "जीव (बृहस्पति)", "विष्णु (पालक)", "युमिगद्युति (प्रातः तेज)", "ब्रह्म (सृष्टि/ध्यान)", "समुद्र (अनंत जल)"
    )

    private val MUHURTA_DEITY_GU = arrayOf(
        "રુદ્ર (શિવ)", "આહિ (સર્પ)", "મિત્ર (મૈત્રી)", "પિતૃ (પૂર્વજો)", "વસુ (સમૃદ્ધિ)",
        "વરાહ (રક્ષક)", "વિશ્વેદેવ (સર્વદેવ)", "અભિજિત્ (વિજય)", "સતમુખી (તેજ)", "પુરુહૂત (ઇન્દ્ર)",
        "વાહિની (અગ્નિ)", "નક્તનકર (રાત્રિકાર)", "વરુણ (ઋત/જળ)", "અર્યમન (સૌજન્ય)", "ભગ (સૌભાગ્ય)",
        "ગિરીશ (શિવ)", "અજપાદ (સ્થિરતા)", "અહિર્બુધ્ન્ય (ગહન)", "પૂષા (પોષક/માર્ગદર્શક)", "અશ્વિની (વૈદ્ય)",
        "યમ (સંયમ)", "અગ્નિ (જાગરણ)", "વિધાતૃ (સર્જક)", "ચંડ (તીવ્ર)", "અદિતિ (અનંત માતા)",
        "જીવ (બૃહસ્પતિ)", "વિષ્ણુ (પાલક)", "યુમિગદ્યુતિ (ઉષા તેજ)", "બ્રહ્મ (ધ્યાન/જ્ઞાન)", "સમુદ્ર (અનંત જળ)"
    )

    fun muhurta(index: Int, lang: Language): TermMeaning {
        val i = index.coerceIn(0, 29)
        val (enMeta, quality, enGuide) = muhurtaMeta(i)
        val dayNight = if (i < 15) {
            pick(lang, "Day Muhurta ${i + 1}/15", "दिन मुहूर्त ${i + 1}/15", "દિવસ મુહૂર્ત ${i + 1}/15", "दिवामुहूर्तः ${i + 1}/15")
        } else {
            pick(lang, "Night Muhurta ${i - 14}/15", "रात्रि मुहूर्त ${i - 14}/15", "રાત્રિ મુહૂર્ત ${i - 14}/15", "रात्रिमुहूर्तः ${i - 14}/15")
        }
        val deity = pick(lang, enMeta, MUHURTA_DEITY_HI[i], MUHURTA_DEITY_GU[i], MUHURTA_DEITY_HI[i])
        val qHintHi = when (quality) {
            ChoghadiyaQuality.BEST -> "अत्यंत शुभ · नए प्रारंभ, साधना व मुख्य कार्यों हेतु श्रेष्ठ।"
            ChoghadiyaQuality.GOOD -> "शुभ · अध्ययन, मेल-मिलाप व दैनिक शुभ कार्यों हेतु उत्तम।"
            ChoghadiyaQuality.NEUTRAL -> "सामान्य · नियमित एवं शांत कार्यों हेतु उपयुक्त।"
            ChoghadiyaQuality.AVOID -> "सावधानी · विवाद व महत्वपूर्ण शुभारंभ टालें।"
        }
        val qHintGu = when (quality) {
            ChoghadiyaQuality.BEST -> "અત્યંત શુભ · નવા આરંભ, સાધના અને મુખ્ય કાર્યો માટે શ્રેષ્ઠ."
            ChoghadiyaQuality.GOOD -> "શુભ · અભ્યાસ, સંવાદ અને દૈનિક શુભ કાર્યો માટે ઉત્તમ."
            ChoghadiyaQuality.NEUTRAL -> "સામાન્ય · નિયમિત અને શાંત કાર્યો માટે યોગ્ય."
            ChoghadiyaQuality.AVOID -> "સાવચેતી · વિવાદ અને મહત્વની નવી શરૂઆત ટાળો."
        }
        val qHintSa = when (quality) {
            ChoghadiyaQuality.BEST -> "अतीव शुभम् · शुभकार्यारम्भाय साधनायै च श्रेष्ठम्।"
            ChoghadiyaQuality.GOOD -> "शुभम् · अध्ययनाय नित्यकार्येषु च उत्तमम्।"
            ChoghadiyaQuality.NEUTRAL -> "सामान्यम् · नियमितकार्येषु उपयुक्तम्।"
            ChoghadiyaQuality.AVOID -> "सावधानम् · विवादः नवशुभारम्भश्च त्याज्यः।"
        }
        val eyebrow = if (i < 15) {
            pick(lang, "Day Muhurta", "दिन मुहूर्त", "દિવસ મુહૂર્ત", "दिवामुहूर्तः")
        } else {
            pick(lang, "Night Muhurta", "रात्रि मुहूर्त", "રાત્રિ મુહૂર્ત", "रात्रिमुहूर्तः")
        }
        return TermMeaning(
            title = VedicStrings.muhurta(i, lang),
            deityOrRuler = deity,
            quality = quality,
            meaning = "$dayNight — $deity",
            guidance = pick(lang, enGuide, qHintHi, qHintGu, qHintSa),
            categoryTopic = if (i == 7 || i == 28) GuideTopic.BRAHMA_ABHIJIT else GuideTopic.MUHURTA,
            eyebrow = eyebrow
        )
    }

    fun choghadiya(nameIndex: Int, lang: Language): TermMeaning {
        val i = nameIndex.coerceIn(0, 6)
        val q = PanchangEngine.choghadiyaQuality(i)
        val ruler = when (i) {
            0 -> pick(lang, "Sun (Surya)", "सूर्य", "સૂર્ય", "सूर्यः")
            1 -> pick(lang, "Moon (Chandra)", "चन्द्र", "ચંદ્ર", "चन्द्रः")
            2 -> pick(lang, "Mars (Mangala)", "मंगल", "મંગળ", "मङ्गलः")
            3 -> pick(lang, "Mercury (Budha)", "बुध", "બુધ", "बुधः")
            4 -> pick(lang, "Jupiter (Guru)", "गुरु", "ગુરુ", "गुरुः")
            5 -> pick(lang, "Venus (Shukra)", "शुक्र", "શુક્ર", "शुक्रः")
            else -> pick(lang, "Saturn (Shani)", "शनि", "શનિ", "शनिः")
        }
        val (enM, hiM, guM) = when (i) {
            0 -> Triple("Restlessness / Anxiety", "उद्वेग / अशांति", "ઉદ્વેગ / અશાંતિ")
            1 -> Triple("Nectar / Highest Blessing", "अमृत / सर्वोत्तम फल", "અમૃત / સર્વોત્તમ ફળ")
            2 -> Triple("Illness / Friction", "रोग / अवरोध", "રોગ / અવરોધ")
            3 -> Triple("Gain / Profit & Growth", "लाभ / उन्नति", "લાભ / ઉન્નતિ")
            4 -> Triple("Auspicious / Harmony", "शुभ / कल्याण", "શુભ / કલ્યાણ")
            5 -> Triple("Movement / Neutral Flow", "चल / गतिशीलता", "ચલ / ગતિશીલતા")
            else -> Triple("Time / Obstruction", "काल / विलंब", "કાળ / વિલંબ")
        }
        val (enG, hiG, guG) = when (i) {
            0 -> Triple("Routine or government paperwork; avoid sensitive negotiations.", "सामान्य व सरकारी कार्य; तनावपूर्ण निर्णय टालें।", "સામાન્ય/સરકારી કામ; સંવેદનશીલ નિર્ણય ટાળો.")
            1 -> Triple("Best window for almost every auspicious beginning, prayer, or milestone.", "लगभग सभी शुभ कार्य, पूजा और बड़े निर्णय हेतु श्रेष्ठ।", "લગભગ દરેક શુભ કાર્ય, પૂજા અને મોટા નિર્ણય માટે શ્રેષ્ઠ.")
            2 -> Triple("Avoid major launches, medical electives, or conflict.", "नया शुभारंभ, अनावश्यक जोखिम और विवाद टालें।", "નવી શરૂઆત, બિનજરૂરી જોખમ અને વિવાદ ટાળો.")
            3 -> Triple("Great for business, learning, commerce, and constructive starts.", "व्यापार, लाभ, शिक्षा और प्रगतिशील कार्यों हेतु उत्तम।", "વેપાર, લાભ, અભ્યાસ અને પ્રગતિશીલ કામ માટે ઉત્તમ.")
            4 -> Triple("Favored for ceremonies, family harmony, education, and weddings.", "संस्कार, परिवार, शिक्षा और मांगलिक कार्यों हेतु उत्तम।", "સંસ્કાર, પરિવાર, શિક્ષણ અને માંગલિક કાર્યો માટે ઉત્તમ.")
            5 -> Triple("Good for travel, errands, shifting, and everyday motion.", "यात्रा, आवागमन और दैनिक कार्यों हेतु उपयुक्त।", "મુસાફરી, હરવાફરવા અને રોજિંદા કાર્યો માટે યોગ્ય.")
            else -> Triple("Pause before starting important ventures; stick to maintenance.", "महत्वपूर्ण कार्य प्रारंभ न करें; नियमित कार्य करें।", "મહત્વનું નવું કાર્ય શરૂ ન કરો; નિયમિત કામ કરો.")
        }
        return TermMeaning(
            title = VedicStrings.choghadiya(i, lang),
            deityOrRuler = ruler,
            quality = q,
            meaning = pick(lang, enM, hiM, guM, hiM),
            guidance = pick(lang, enG, hiG, guG, hiG),
            categoryTopic = GuideTopic.CHOGHADIYA,
            eyebrow = VedicStrings.label("choghadiya", lang)
        )
    }

    private data class NakMeta(val deity: String, val symbol: String, val ruler: String, val hint: String)

    private val NAK_META = arrayOf(
        NakMeta("Ashwini Kumaras", "Horse head", "Ketu", "Swiftness, healing, fresh starts, and vitality."),
        NakMeta("Yama", "Yoni / Vessel", "Venus", "Discipline, transformation, restraint, and creativity."),
        NakMeta("Agni", "Flame / Razor", "Sun", "Clarity, cutting through illusion, courage, and learning."),
        NakMeta("Brahma / Prajapati", "Chariot / Ox cart", "Moon", "Growth, abundance, nourishment, and steadiness."),
        NakMeta("Soma", "Deer head", "Mars", "Curiosity, gentle searching, charm, and refinement."),
        NakMeta("Rudra", "Teardrop / Diamond", "Rahu", "Intense renewal, honesty, and releasing the old."),
        NakMeta("Aditi", "Bow & quiver", "Jupiter", "Safe return, optimism, renewal, and generosity."),
        NakMeta("Brihaspati", "Lotus / Udder", "Saturn", "Premier star of nourishment, wisdom, and auspicious growth."),
        NakMeta("Nagas (Serpents)", "Coiled serpent", "Mercury", "Deep intuition, mystery, focus, and inner resilience."),
        NakMeta("Pitris (Ancestors)", "Royal throne", "Ketu", "Heritage, dignity, gratitude, and leadership."),
        NakMeta("Bhaga", "Front legs of couch", "Venus", "Joy, rest, affection, beauty, and creative pleasure."),
        NakMeta("Aryaman", "Back legs of couch", "Sun", "Honor, reliability, partnership, and stewardship."),
        NakMeta("Savitr (Sun)", "Open hand", "Moon", "Skill, craft, precision, service, and healing touch."),
        NakMeta("Tvashtar (Vishvakarma)", "Bright jewel", "Mars", "Architecture, artistry, design, and brilliance."),
        NakMeta("Vayu", "Coral / Young shoot", "Rahu", "Independence, adaptability, commerce, and travel."),
        NakMeta("Indragni", "Triumphal arch", "Jupiter", "Focus, determination, triumph through patience."),
        NakMeta("Mitra", "Lotus", "Saturn", "Devotion, lasting friendship, balance, and teamwork."),
        NakMeta("Indra", "Protective talisman", "Mercury", "Protection, seniority, courage, and discernment."),
        NakMeta("Nirriti", "Tied roots", "Ketu", "Getting to the root cause, research, and release."),
        NakMeta("Apah (Waters)", "Elephant tusk / Fan", "Venus", "Invigoration, truth, creative flow, and perseverance."),
        NakMeta("Vishvedevas", "Elephant tusk", "Sun", "Enduring victory, ethics, unity, and responsibility."),
        NakMeta("Vishnu", "Ear / Three footprints", "Moon", "Listening deeply, learning, travel, and connection."),
        NakMeta("Vasus", "Drum (Mridanga)", "Mars", "Rhythm, music, prosperity, and group harmony."),
        NakMeta("Varuna", "Empty circle", "Rahu", "Healing, insight, introspection, and vast perspective."),
        NakMeta("Aja Ekapada", "Front of cot", "Jupiter", "Idealism, spiritual fire, and elevated purpose."),
        NakMeta("Ahirbudhnya", "Back of cot", "Saturn", "Stillness, deep wisdom, stability, and charity."),
        NakMeta("Pushan", "Fish / Drum", "Mercury", "Safe journeys, completion, compassion, and closure.")
    )

    fun nakshatra(index: Int, lang: Language): TermMeaning {
        val i = index.coerceIn(0, 26)
        val m = NAK_META[i]
        return TermMeaning(
            title = VedicStrings.nakshatra(i, lang),
            deityOrRuler = "${m.deity} · ${m.ruler}",
            quality = ChoghadiyaQuality.GOOD,
            meaning = pick(
                lang,
                "Symbol: ${m.symbol} · Deity: ${m.deity}",
                "प्रतीक: ${m.symbol} · देवता: ${m.deity}",
                "પ્રતીક: ${m.symbol} · દેવતા: ${m.deity}",
                "प्रतीकम्: ${m.symbol} · देवता: ${m.deity}"
            ),
            guidance = m.hint,
            categoryTopic = GuideTopic.NAKSHATRA,
            eyebrow = VedicStrings.label("nakshatra", lang)
        )
    }

    private data class TithiMeta(val deity: String, val nature: String, val quality: ChoghadiyaQuality)

    private val TITHI_META = arrayOf(
        TithiMeta("Agni", "Nanda · New beginnings & lighting the spark of a fortnight.", ChoghadiyaQuality.GOOD),
        TithiMeta("Brahma", "Bhadra · Learning, foundations, travel, and steady progress.", ChoghadiyaQuality.GOOD),
        TithiMeta("Gauri", "Jaya · Auspicious harmony, creativity, and bold starts.", ChoghadiyaQuality.BEST),
        TithiMeta("Ganesha", "Rikta · Clearing obstacles; traditional Sankashti / Vinayaka observance.", ChoghadiyaQuality.NEUTRAL),
        TithiMeta("Nagas", "Purna · Healing, knowledge, arts, and gentle prosperity.", ChoghadiyaQuality.BEST),
        TithiMeta("Kartikeya", "Nanda · Discipline, vitality, victory, and teamwork.", ChoghadiyaQuality.GOOD),
        TithiMeta("Surya", "Bhadra · Health, travel, leadership, and bright clarity.", ChoghadiyaQuality.BEST),
        TithiMeta("Shiva / Durga", "Jaya · Courage, protection, inner strength, and debate.", ChoghadiyaQuality.NEUTRAL),
        TithiMeta("Durga / Ambika", "Rikta · Focus, clearing clutter, courage; avoid gentle ceremonies.", ChoghadiyaQuality.AVOID),
        TithiMeta("Dharma / Yama", "Purna · Righteous action, commerce, travel, and success.", ChoghadiyaQuality.BEST),
        TithiMeta("Vishnu", "Nanda · Fasting, clarity, devotion, and mindful reset (Ekadashi).", ChoghadiyaQuality.BEST),
        TithiMeta("Vishnu", "Bhadra · Breaking Ekadashi fast (Parana), charity, and nourishment.", ChoghadiyaQuality.GOOD),
        TithiMeta("Shiva / Kamadeva", "Jaya · Joy, friendship, evening Pradosh prayer, and harmony.", ChoghadiyaQuality.BEST),
        TithiMeta("Shiva", "Rikta · Deep reflection, stillness, and completion before Purnima/Amavasya.", ChoghadiyaQuality.NEUTRAL),
        TithiMeta("Soma / Pitris", "Purna · Peak fullness (Purnima) or quiet renewal & remembrance (Amavasya).", ChoghadiyaQuality.BEST)
    )

    fun tithi(tithiInfo: TithiInfo, lang: Language): TermMeaning {
        val metaIdx = (tithiInfo.numberInPaksha - 1).coerceIn(0, 14)
        val m = TITHI_META[metaIdx]
        val pakshaLbl = VedicStrings.paksha(tithiInfo.paksha, lang)
        val title = VedicStrings.tithiShort(tithiInfo, lang)
        return TermMeaning(
            title = title,
            deityOrRuler = "${m.deity} · $pakshaLbl",
            quality = m.quality,
            meaning = if (tithiInfo.index == 14) {
                pick(lang, "Full Moon (Purnima) — peak lunar illumination.", "पूर्णिमा — पूर्ण चंद्र प्रकाश।", "પૂનમ — પૂર્ણ ચંદ્ર પ્રકાશ.", "पूर्णिमा — पूर्णचन्द्रः।")
            } else if (tithiInfo.index == 29) {
                pick(lang, "New Moon (Amavasya) — quiet renewal & ancestral remembrance.", "अमावस्या — शांत नव-चक्र एवं पितृ स्मरण।", "અમાસ — શાંત નવું ચક્ર અને પિતૃ સ્મરણ.", "अमावस्या — नवचक्रारम्भः पितृस्मरणं च।")
            } else {
                "$pakshaLbl · ${tithiInfo.numberInPaksha}/15"
            },
            guidance = m.nature,
            categoryTopic = GuideTopic.TITHI,
            eyebrow = VedicStrings.label("tithi", lang)
        )
    }

    fun hora(nameIndex: Int, lang: Language): TermMeaning {
        val i = nameIndex.coerceIn(0, 6)
        val (meaning, guide) = when (i) {
            0 -> "Sun · Authority & Vitality" to "Leadership, government work, clarity, and confident decisions."
            1 -> "Venus · Harmony & Arts" to "Design, relationships, comfort, music, and creative refinement."
            2 -> "Mercury · Mind & Trade" to "Writing, study, finance, coding, and clear communication."
            3 -> "Moon · Care & Flow" to "Family, nurturing, intuition, food, and calm conversation."
            4 -> "Saturn · Patience & Craft" to "Deep maintenance, discipline, organizing, and long-term work."
            5 -> "Jupiter · Wisdom & Growth" to "Teaching, planning, ethics, generosity, and auspicious starts."
            else -> "Mars · Energy & Action" to "Physical training, courage, fixing things, and decisive effort."
        }
        val q = when (i) {
            1, 2, 3, 5 -> ChoghadiyaQuality.GOOD
            0 -> ChoghadiyaQuality.NEUTRAL
            else -> ChoghadiyaQuality.AVOID
        }
        return TermMeaning(
            title = VedicStrings.hora(i, lang),
            deityOrRuler = meaning,
            quality = q,
            meaning = meaning,
            guidance = guide,
            categoryTopic = GuideTopic.HORA,
            eyebrow = VedicStrings.label("hora", lang)
        )
    }

    fun prahar(index: Int, lang: Language): TermMeaning {
        val i = index.coerceIn(0, 7)
        val (meaning, guide) = when (i) {
            0 -> "Pratah · 1st Day Watch (Sunrise to +~3h)" to "Dawn awakening, morning prayer, classical raga Bhairav, and fresh intentional starts."
            1 -> "Sangava · 2nd Day Watch (Mid-morning)" to "Cattle-gathering watch of old — prime focus for trade, study, teamwork, and clear planning."
            2 -> "Madhyahna · 3rd Day Watch (Afternoon)" to "Peak solar strength — steady execution, main meal, and grounded practical progress."
            3 -> "Aparahna · 4th Day Watch (Pre-sunset)" to "Transition toward dusk — wrapping up tasks, travel, review, and winding down effort."
            4 -> "Sayahna · 1st Night Watch (Sunset to +~3h)" to "Twilight aarti & lamps, raga Yaman, warm family meals, conversation, and gentle reflection."
            5 -> "Pradosh / Nishita · 2nd Night Watch (Pre-midnight)" to "Quiet stillness of the evening — reading, contemplation, Shiva prayer on Pradosh/Shivaratri, and preparing for rest."
            6 -> "Triyama · 3rd Night Watch (Deep Night)" to "Midnight restoration watch — deep uninterrupted sleep and inner calm."
            else -> "Usha · 4th Night Watch (Pre-dawn)" to "Luminous watch before sunrise — serene awakening leading directly into Brahma Muhurta."
        }
        return TermMeaning(
            title = VedicStrings.prahar(i, lang),
            deityOrRuler = if (i < 4) VedicStrings.label("day", lang) else VedicStrings.label("night", lang),
            quality = if (i in listOf(0, 1, 7)) ChoghadiyaQuality.GOOD else ChoghadiyaQuality.NEUTRAL,
            meaning = meaning,
            guidance = guide,
            categoryTopic = GuideTopic.PRAHAR,
            eyebrow = VedicStrings.label("prahar", lang)
        )
    }
}
