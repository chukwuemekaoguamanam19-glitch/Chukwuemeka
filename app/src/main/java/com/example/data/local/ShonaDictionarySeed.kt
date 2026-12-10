package com.example.data.local

object ShonaDictionarySeed {

    private fun entry(
        shona: String,
        english: String,
        partOfSpeech: String,
        category: String,
        pronunciation: String,
        exampleShona: String,
        exampleEnglish: String,
        culturalNote: String = ""
    ): DictionaryEntry = DictionaryEntry(
        shona = shona,
        shonaNormalized = normalizeTerm(shona),
        english = english,
        englishNormalized = normalizeTerm(english),
        partOfSpeech = partOfSpeech,
        category = category,
        pronunciation = pronunciation,
        exampleShona = exampleShona,
        exampleEnglish = exampleEnglish,
        culturalNote = culturalNote
    )

    fun normalizeTerm(text: String): String =
        text.trim()
            .lowercase()
            .replace(Regex("[?!.,;:\"']"), "")
            .replace(Regex("\\s+"), " ")

    val entries: List<DictionaryEntry> = listOf(
        // --- Greetings & Politeness ---
        entry(
            "Mangwanani", "Good morning", "Greeting", "Greetings",
            "mah-ngwah-NAH-nee",
            "Mangwanani, marara sei?", "Good morning, how did you sleep?",
            "Used from sunrise until late morning; often paired with 'marara sei?'."
        ),
        entry(
            "Masikati", "Good afternoon", "Greeting", "Greetings",
            "mah-see-KAH-tee",
            "Masikati, maswera sei?", "Good afternoon, how has your day been?",
            "Used from midday until late afternoon."
        ),
        entry(
            "Manheru", "Good evening", "Greeting", "Greetings",
            "mahn-HEH-roo",
            "Manheru, makadii henyu?", "Good evening, how are you?",
            "Used from dusk through the night."
        ),
        entry(
            "Makadii", "How are you", "Greeting", "Greetings",
            "mah-kah-DEE",
            "Makadii henyu shamwari?", "How are you, my friend?",
            "Respectful plural or formal form; singular informal is 'Wakadii'."
        ),
        entry(
            "Makadini", "How are you", "Greeting", "Greetings",
            "mah-kah-DEE-nee",
            "Makadini mhuri yese?", "How is the whole family?",
            "Common variant of 'Makadii'."
        ),
        entry(
            "Wakadii", "How are you (informal)", "Greeting", "Greetings",
            "wah-kah-DEE",
            "Wakadii nhasi?", "How are you today?",
            "Used with peers, friends, or younger people."
        ),
        entry(
            "Ndiripo", "I am fine", "Phrase", "Greetings",
            "ndee-REE-poh",
            "Ndiripo kana makadiiwo.", "I am fine if you are fine too.",
            "Literally 'I am here'; standard reply to 'Makadii?'."
        ),
        entry(
            "Tiripo", "We are fine", "Phrase", "Greetings",
            "tee-REE-poh",
            "Tiripo kana makadiiwo.", "We are fine if you are well too.",
            "Plural or respectful response showing mutual care."
        ),
        entry(
            "Marara sei", "How did you sleep", "Greeting", "Greetings",
            "mah-RAH-rah SAY",
            "Mangwanani, marara sei?", "Good morning, how did you sleep?",
            "Traditional morning follow-up greeting."
        ),
        entry(
            "Ndarara kana mararawo", "I slept well if you slept well too", "Phrase", "Greetings",
            "ndah-RAH-rah KAH-nah mah-rah-RAH-woh",
            "Ndarara kana mararawo, ndatenda.", "I slept well if you did too, thank you.",
            "Polite Shona reciprocity in morning greetings."
        ),
        entry(
            "Maswera sei", "How did you spend the day", "Greeting", "Greetings",
            "mah-SWEH-rah SAY",
            "Masikati, maswera sei?", "Good afternoon, how has your day been?",
            "Used from midday onward."
        ),
        entry(
            "Ndaswera kana maswerawo", "I spent the day well if you did too", "Phrase", "Greetings",
            "ndah-SWEH-rah KAH-nah mah-sweh-RAH-woh",
            "Ndaswera kana maswerawo!", "I have had a good day if you have too!",
            "Standard reply to 'Maswera sei?'."
        ),
        entry(
            "Tatenda", "Thank you", "Expression", "Greetings",
            "tah-TEN-dah",
            "Tatenda nekubatsira kwenyu.", "Thank you for your help.",
            "Literally 'We are grateful'; singular is 'Ndatenda'."
        ),
        entry(
            "Ndatenda", "Thank you (singular)", "Expression", "Greetings",
            "ndah-TEN-dah",
            "Ndatenda zvakanyanya.", "Thank you very much.",
            "Personal expression of thanks."
        ),
        entry(
            "Maita basa", "Thank you (for your work)", "Expression", "Greetings",
            "mah-EE-tah BAH-sah",
            "Maita basa nebasa rakanaka.", "Thank you for the good work.",
            "Warm, respectful Shona gratitude acknowledging effort."
        ),
        entry(
            "Zvakanaka", "Okay / Good / Fine", "Adjective", "Greetings",
            "zvah-kah-NAH-kah",
            "Zvakanaka, tichaonana mangwana.", "Okay, we will see each other tomorrow.",
            "The 'zv' is a whistled labiodental sound."
        ),
        entry(
            "Ndapota", "Please", "Expression", "Greetings",
            "ndah-POH-tah",
            "Ndapota, ndipeiwo mvura.", "Please, give me some water.",
            "Polite request marker."
        ),
        entry(
            "Pamusoroi", "Excuse me / Pardon me", "Expression", "Greetings",
            "pah-moo-soh-ROY",
            "Pamusoroi, ndiri kupfuura.", "Excuse me, I am passing by.",
            "Also used respectfully before speaking to elders or entering a room."
        ),
        entry(
            "Ndine urombo", "I am sorry", "Phrase", "Greetings",
            "ndee-neh oo-ROHM-boh",
            "Ndine urombo nekukanganisa.", "I am sorry for the mistake.",
            "Expresses sincere apology or sympathy."
        ),
        entry(
            "Mauya", "Welcome", "Greeting", "Greetings",
            "mah-OO-yah",
            "Mauya kumusha kwedu.", "Welcome to our home.",
            "Plural/respectful welcome; singular is 'Wauya'."
        ),
        entry(
            "Fambai zvakanaka", "Travel safely / Goodbye", "Phrase", "Greetings",
            "fahm-BAI zvah-kah-NAH-kah",
            "Fambai zvakanaka kusvika kumba.", "Travel safely until you reach home.",
            "Said to someone who is departing."
        ),
        entry(
            "Sarai zvakanaka", "Stay well / Goodbye", "Phrase", "Greetings",
            "sah-RAI zvah-kah-NAH-kah",
            "Sarai zvakanaka, tichaonana.", "Stay well, we will see each other again.",
            "Said by the person leaving to those staying behind."
        ),
        entry(
            "Tichaonana", "See you later", "Phrase", "Greetings",
            "tee-chah-oh-NAH-nah",
            "Tichaonana mangwana mangwanani.", "See you tomorrow morning.",
            "Literally 'We will see each other'."
        ),
        entry(
            "Hongu", "Yes", "Particle", "Greetings",
            "HOHN-goo",
            "Hongu, ndinonzwisisa.", "Yes, I understand.",
            "Standard affirmative."
        ),
        entry(
            "Kwete", "No", "Particle", "Greetings",
            "KWEH-teh",
            "Kwete, handidi izvozvo.", "No, I do not want that.",
            "Direct polite negation."
        ),
        entry(
            "Aewa", "No", "Particle", "Greetings",
            "ah-EH-wah",
            "Aewa, hazvina mhosva.", "No, it does not matter.",
            "Common conversational 'no'."
        ),
        entry(
            "Ndinofara kukuzivai", "Nice to meet you", "Phrase", "Greetings",
            "ndee-noh-FAH-rah koo-koo-zee-VAI",
            "Ndinofara kukuzivai nhasi.", "I am happy to meet you today.",
            "Literally 'I am happy to know you'."
        ),

        // --- Everyday Conversation & Questions ---
        entry(
            "Zita rako ndiani", "What is your name", "Question", "Everyday",
            "ZEE-tah RAH-koh ndee-AH-nee",
            "Zita rako ndiani shamwari?", "What is your name, friend?",
            "Respectful form is 'Zita renyu ndiani?'."
        ),
        entry(
            "Zita rangu ndi", "My name is", "Phrase", "Everyday",
            "ZEE-tah RAHN-goo ndee",
            "Zita rangu ndi Tendai.", "My name is Tendai.",
            "Follow with your name."
        ),
        entry(
            "Unobva kupi", "Where are you from", "Question", "Everyday",
            "oo-NOHB-vah KOO-pee",
            "Unobva kupi muZimbabwe?", "Where are you from in Zimbabwe?",
            "Respectful plural is 'Munobva kupi?'."
        ),
        entry(
            "Ndinobva ku", "I am from", "Phrase", "Everyday",
            "ndee-NOHB-vah koo",
            "Ndinobva kuHarare.", "I am from Harare.",
            "Prefix 'ku-' indicates origin or direction."
        ),
        entry(
            "Chii ichi", "What is this", "Question", "Everyday",
            "CHEE ee-chee",
            "Pamusoroi, chii ichi?", "Excuse me, what is this?",
            "Handy for markets, food, and learning vocabulary."
        ),
        entry(
            "Kupi", "Where", "Question", "Everyday",
            "KOO-pee",
            "Chitoro chiri kupi?", "Where is the shop?",
            "Question word for location."
        ),
        entry(
            "Riini", "When", "Question", "Everyday",
            "ree-EE-nee",
            "Bhazi rinouya riini?", "When does the bus arrive?",
            "Question word for time."
        ),
        entry(
            "Sei", "How / Why", "Question", "Everyday",
            "SAY",
            "Zvinoitwa sei izvi?", "How is this done?",
            "Context determines whether it means 'how' or 'why'."
        ),
        entry(
            "Ndiani", "Who", "Question", "Everyday",
            "ndee-AH-nee",
            "Ndiani ari pamusuwo?", "Who is at the door?",
            "Used for asking about a person."
        ),
        entry(
            "Chii", "What", "Question", "Everyday",
            "CHEE",
            "Chii chaitika?", "What happened?",
            "Singular interrogative pronoun."
        ),
        entry(
            "Marii", "How much does it cost", "Question", "Everyday",
            "mah-REE",
            "Chingwa ichi chimarii?", "How much is this bread?",
            "Essential phrase for shopping."
        ),
        entry(
            "Handizivi", "I do not know", "Phrase", "Everyday",
            "hahn-dee-ZEE-vee",
            "Ndine urombo, handizivi.", "I am sorry, I do not know.",
            "Prefix 'ha-' marks negation in Shona verbs."
        ),
        entry(
            "Ndanzwisisa", "I understand", "Phrase", "Everyday",
            "ndahn-zwee-SEE-sah",
            "Hongu, ndanzwisisa zvamataura.", "Yes, I understand what you said.",
            "Completed action 'I have understood'."
        ),
        entry(
            "Handinzwisisi", "I do not understand", "Phrase", "Everyday",
            "hahn-deen-zwee-SEE-see",
            "Handinzwisisi ChiShona zvakanaka.", "I do not understand Shona well.",
            "Useful when asking someone to repeat."
        ),
        entry(
            "Taura zvishoma nezvishoma", "Speak slowly", "Phrase", "Everyday",
            "tah-OO-rah zwee-SHOH-mah nez-wee-SHOH-mah",
            "Ndapota taura zvishoma nezvishoma.", "Please speak slowly.",
            "Literally 'speak little by little'."
        ),
        entry(
            "Unogona kundibatsira here", "Can you help me", "Question", "Everyday",
            "oo-noh-GOH-nah koon-dee-bah-TSEE-rah HEH-reh",
            "Pamusoroi, unogona kundibatsira here?", "Excuse me, can you help me?",
            "'Here' at the end marks a yes/no question."
        ),
        entry(
            "Ndinokuda", "I love you", "Phrase", "Everyday",
            "ndee-noh-KOO-dah",
            "Ndinokuda nemoyo wese.", "I love you with all my heart.",
            "Built from ndi- (I) + -no- (present) + -ku- (you) + -da (love/want)."
        ),
        entry(
            "Shamwari", "Friend", "Noun", "Everyday",
            "shahm-WAH-ree",
            "Uri shamwari yangu yepamoyo.", "You are my close friend.",
            "Used for both close friends and warm acquaintances."
        ),
        entry(
            "Mufaro", "Joy / Happiness", "Noun", "Everyday",
            "moo-FAH-roh",
            "Kune mufaro mukuru mumba.", "There is great joy in the house.",
            "Derived from the verb 'kufara' (to be happy)."
        ),
        entry(
            "Rudo", "Love", "Noun", "Everyday",
            "ROO-doh",
            "Rudo runokosha muupenyu.", "Love is important in life.",
            "Derived from 'kuda' (to love/want)."
        ),
        entry(
            "Runyararo", "Peace / Calm", "Noun", "Everyday",
            "roon-yah-RAH-roh",
            "Tinoshuvira runyararo munyika.", "We wish for peace in the country.",
            "Derived from 'kunyarara' (to be quiet/peaceful)."
        ),
        entry(
            "Shoko", "Word / Message", "Noun", "Everyday",
            "SHOH-koh",
            "Ndine shoko rakanaka.", "I have good news.",
            "Plural is 'mashoko'."
        ),
        entry(
            "Mutauro", "Language", "Noun", "Everyday",
            "moo-tah-OO-roh",
            "Mutauro weChiShona wakanaka.", "The Shona language is beautiful.",
            "From 'kutaura' (to speak)."
        ),
        entry(
            "ChiShona", "Shona language", "Noun", "Everyday",
            "chee-SHOH-nah",
            "Ndiri kudzidza ChiShona.", "I am learning Shona.",
            "Class 7 'chi-' prefix denotes languages and styles."
        ),
        entry(
            "Chirungu", "English language", "Noun", "Everyday",
            "chee-ROON-goo",
            "Unogona kutaura Chirungu here?", "Can you speak English?",
            "Also spelled 'Chingezi'."
        ),

        // --- Verbs & Actions ---
        entry("Kudya", "To eat", "Verb", "Verbs", "KOOD-yah", "Ndiri kuda kudya sadza.", "I want to eat sadza."),
        entry("Kunwa", "To drink", "Verb", "Verbs", "KOON-wah", "Ndapota ndipe mvura yekunwa.", "Please give me water to drink."),
        entry("Kuenda", "To go", "Verb", "Verbs", "koo-EN-dah", "Tiri kuenda kumusha.", "We are going to the rural home."),
        entry("Kuuya", "To come", "Verb", "Verbs", "koo-OO-yah", "Uya kuno shamwari.", "Come here, friend."),
        entry("Kuvata", "To sleep", "Verb", "Verbs", "koo-VAH-tah", "Ndiri kuda kuvata zvino.", "I want to sleep now."),
        entry("Kufara", "To be happy", "Verb", "Verbs", "koo-FAH-rah", "Ndinofara kukuona.", "I am happy to see you."),
        entry("Kuchema", "To cry", "Verb", "Verbs", "koo-CHEH-mah", "Mwana ari kuchema.", "The child is crying."),
        entry("Kuseka", "To laugh", "Verb", "Verbs", "koo-SEH-kah", "Tese takaseka zvikuru.", "We all laughed a lot."),
        entry("Kutaura", "To speak / talk", "Verb", "Verbs", "koo-tah-OO-rah", "Ari kutaura ChiShona.", "She is speaking Shona."),
        entry("Kunzwa", "To hear / feel", "Verb", "Verbs", "KOON-zwah", "Uri kunzwa sei nhasi?", "How are you feeling today?"),
        entry("Kuona", "To see", "Verb", "Verbs", "koo-OH-nah", "Ndakaona shumba musango.", "I saw a lion in the bush."),
        entry("Kuziva", "To know", "Verb", "Verbs", "koo-ZEE-vah", "Ndinoziva nzira yacho.", "I know the way."),
        entry("Kuda", "To want / love", "Verb", "Verbs", "KOO-dah", "Ndinoda tii inopisa.", "I want hot tea."),
        entry("Kubatsira", "To help", "Verb", "Verbs", "koo-bah-TSEE-rah", "Ndibatsirewo kutakura bhegi.", "Help me carry the bag."),
        entry("Kutenga", "To buy", "Verb", "Verbs", "koo-TEN-gah", "Ndiri kutenga michero pamusika.", "I am buying fruit at the market."),
        entry("Kutengesa", "To sell", "Verb", "Verbs", "koo-ten-GEH-sah", "Vanotengesa muriwo mutsva.", "They sell fresh vegetables."),
        entry("Kubika", "To cook", "Verb", "Verbs", "koo-BEE-kah", "Amai vari kubika sadza.", "Mother is cooking sadza."),
        entry("Kudzidza", "To learn / study", "Verb", "Verbs", "kood-ZEE-dzah", "Ndiri kudzidza ChiShona zuva nezuva.", "I am learning Shona every day."),
        entry("Kushanda", "To work", "Verb", "Verbs", "koo-SHAHN-dah", "Baba vanoshanda muguta.", "Father works in the city."),
        entry("Kufamba", "To walk / travel", "Verb", "Verbs", "koo-FAHM-bah", "Tiri kufamba netsoka.", "We are walking on foot."),
        entry("Kumira", "To stand / wait", "Verb", "Verbs", "koo-MEE-rah", "Mira apa zvishoma.", "Wait here for a moment."),
        entry("Kugara", "To sit / stay / live", "Verb", "Verbs", "koo-GAH-rah", "Gara pasi, titaure.", "Sit down, let us talk."),
        entry("Kupa", "To give", "Verb", "Verbs", "KOO-pah", "Ndipewo bhuku iroro.", "Please give me that book."),
        entry("Kutora", "To take", "Verb", "Verbs", "koo-TOH-rah", "Tora nguva yako.", "Take your time."),
        entry("Kunzwisisa", "To understand", "Verb", "Verbs", "koon-zwee-SEE-sah", "Zviri nyore kunzwisisa.", "It is easy to understand."),
        entry("Kukumbira", "To ask for / request", "Verb", "Verbs", "koo-koom-BEE-rah", "Ndiri kukumbira mvura.", "I am asking for water."),
        entry("Kupindura", "To answer / reply", "Verb", "Verbs", "koo-peen-DOO-rah", "Ndapota pindura mubvunzo.", "Please answer the question."),
        entry("Kunyora", "To write", "Verb", "Verbs", "koon-YOH-rah", "Nyora zita rako apa.", "Write your name here."),
        entry("Kuverenga", "To read / count", "Verb", "Verbs", "koo-veh-REN-gah", "Ndinoda kuverenga nyaya iyi.", "I want to read this story."),
        entry("Kuimba", "To sing", "Verb", "Verbs", "koo-EEM-bah", "Vanoda kuimba nziyo dzechivanhu.", "They love to sing traditional songs."),
        entry("Ndinoda", "I want / I need", "Phrase", "Verbs", "ndee-NOH-dah", "Ndinoda rubatsiro rwenyu.", "I need your help."),
        entry("Ndiri kuenda", "I am going", "Phrase", "Verbs", "ndee-ree koo-EN-dah", "Ndiri kuenda kuchitoro.", "I am going to the store."),
        entry("Ndiri kuuya", "I am coming", "Phrase", "Verbs", "ndee-ree koo-OO-yah", "Ndiri kuuya izvozvi.", "I am coming right now."),

        // --- Family & People ---
        entry("Mhuri", "Family", "Noun", "Family", "MHOO-ree", "Mhuri yangu inogara kuBulawayo.", "My family lives in Bulawayo."),
        entry("Amai", "Mother", "Noun", "Family", "ah-MAI", "Amai vangu vane moyo munyoro.", "My mother has a kind heart.", "Also used respectfully for any adult woman."),
        entry("Baba", "Father", "Noun", "Family", "BAH-bah", "Baba vari kumusha.", "Father is at home.", "Also used respectfully for any adult man."),
        entry("Mwana", "Child", "Noun", "Family", "MWAH-nah", "Mwana uyu akachenjera.", "This child is clever."),
        entry("Vana", "Children", "Noun", "Family", "VAH-nah", "Vana vari kutamba panze.", "The children are playing outside."),
        entry("Mukoma", "Older sibling (same gender)", "Noun", "Family", "moo-KOH-mah", "Mukoma wangu anogara kuGweru.", "My older brother/sister lives in Gweru."),
        entry("Munin'ina", "Younger sibling (same gender)", "Noun", "Family", "moo-neen-GEE-nah", "Munin'ina wangu ari kuchikoro.", "My younger sibling is at school."),
        entry("Hanzvadzi", "Sibling of opposite gender", "Noun", "Family", "hahn-ZVAH-dzee", "Hanzvadzi yangu ichauya mangwana.", "My brother/sister will come tomorrow."),
        entry("Sekuru", "Grandfather / Maternal uncle", "Noun", "Family", "seh-KOO-roo", "Sekuru vanotaura ngano dzakanaka.", "Grandfather tells wonderful folktales."),
        entry("Ambuya", "Grandmother", "Noun", "Family", "ahm-BOO-yah", "Ambuya vanobika dovi rakanaka.", "Grandmother makes delicious peanut butter."),
        entry("Tete", "Paternal aunt", "Noun", "Family", "TEH-teh", "Tete vauya kuzotishanyira.", "Aunt came to visit us."),
        entry("Murume", "Husband / Man", "Noun", "Family", "moo-ROO-meh", "Murume uyu anoshanda nesimba.", "This man works hard."),
        entry("Mukadzi", "Wife / Woman", "Noun", "Family", "moo-KAH-dzee", "Mukadzi wangu ane rudo.", "My wife is loving."),
        entry("Musikana", "Girl", "Noun", "Family", "moo-see-KAH-nah", "Musikana ari kuverenga bhuku.", "The girl is reading a book."),
        entry("Mukomana", "Boy", "Noun", "Family", "moo-koh-MAH-nah", "Mukomana ari kutamba bhora.", "The boy is playing soccer."),
        entry("Munhu", "Person", "Noun", "Family", "MOON-hoo", "Munhu wese anokosha.", "Every person matters.", "Root of 'Unhu / Ubuntu' (humanity)."),
        entry("Vanhu", "People", "Noun", "Family", "VAHN-hoo", "Vanhu vazhinji vauya kumutambo.", "Many people came to the ceremony."),
        entry("Muvakidzani", "Neighbor", "Noun", "Family", "moo-vah-kee-DZAH-nee", "Muvakidzani wedu akatipa michero.", "Our neighbor gave us fruit."),

        // --- Food & Drink ---
        entry("Chikafu", "Food", "Noun", "Food & Drink", "chee-KAH-foo", "Chikafu chacho chakanaka kwazvo.", "The food is very good."),
        entry("Mvura", "Water / Rain", "Noun", "Food & Drink", "MVOO-rah", "Ndinoda mvura inotonhora.", "I want cold water."),
        entry("Sadza", "Stiff maize porridge (staple dish)", "Noun", "Food & Drink", "SAH-dzah", "Sadza nemuriwo ndizvo zvandinoda.", "Sadza and greens are what I want.", "Zimbabwe's beloved staple dish made from white cornmeal."),
        entry("Nyama", "Meat", "Noun", "Food & Drink", "NYAH-mah", "Nyama yemombe yakagochwa.", "Grilled beef."),
        entry("Muriwo", "Vegetables / Greens", "Noun", "Food & Drink", "moo-REE-woh", "Muriwo une dovi unonaka.", "Leafy greens with peanut butter are delicious."),
        entry("Dovi", "Peanut butter", "Noun", "Food & Drink", "DOH-vee", "Amai vakagadzira dovi mutsva.", "Mother made fresh peanut butter."),
        entry("Mazai", "Eggs", "Noun", "Food & Drink", "mah-ZAI", "Mangwanani ndinodya mazai nechingwa.", "In the morning I eat eggs and bread."),
        entry("Chingwa", "Bread", "Noun", "Food & Drink", "CHEEN-gwah", "Tenga chingwa chitsva kuchitoro.", "Buy fresh bread at the shop."),
        entry("Mukaka", "Milk", "Noun", "Food & Drink", "moo-KAH-kah", "Unoda mukaka mutii yako here?", "Do you want milk in your tea?"),
        entry("Mupunga", "Rice", "Noun", "Food & Drink", "moo-POON-gah", "Mupunga nedovi unonaka.", "Rice with peanut butter tastes great."),
        entry("Huku", "Chicken", "Noun", "Food & Drink", "HOO-koo", "Huku yakabikwa zvakanaka.", "The chicken is cooked well."),
        entry("Hove", "Fish", "Noun", "Food & Drink", "HOH-veh", "Hove dzekwaKariba dzinonaka.", "Fish from Kariba is delicious."),
        entry("Michero", "Fruits", "Noun", "Food & Drink", "mee-CHEH-roh", "Michero yakanakira utano.", "Fruits are good for health."),
        entry("Manhanga", "Pumpkin", "Noun", "Food & Drink", "mahn-HAHN-gah", "Manhanga akabikwa ane dovi.", "Cooked pumpkin with peanut butter."),
        entry("Nzungu", "Peanuts / Groundnuts", "Noun", "Food & Drink", "NZOON-goo", "Nzungu dzakakangwa dzinonaka.", "Roasted peanuts are tasty."),
        entry("Chibage", "Maize / Corn", "Noun", "Food & Drink", "chee-BAH-geh", "Chibage chakagochwa mumoto.", "Roasted maize over the fire."),
        entry("Munyu", "Salt", "Noun", "Food & Drink", "MOON-yoo", "Isa munyu mushoma mumuriwo.", "Put a little salt in the vegetables."),
        entry("Shuga", "Sugar", "Noun", "Food & Drink", "SHOO-gah", "Handisi kuda shuga yakawanda.", "I do not want too much sugar."),
        entry("Tii", "Tea", "Noun", "Food & Drink", "TEE", "Ndinonwa tii mangwanani ega ega.", "I drink tea every morning."),
        entry("Nzara", "Hunger", "Noun", "Food & Drink", "NZAH-rah", "Ndine nzara huru.", "I am very hungry."),
        entry("Nyota", "Thirst", "Noun", "Food & Drink", "NYOH-tah", "Ndine nyota, ndipe mvura.", "I am thirsty, give me water."),
        entry("Zvinonaka", "It is delicious", "Phrase", "Food & Drink", "zvee-noh-NAH-kah", "Chikafu ichi zvinonaka!", "This food is delicious!"),

        // --- Travel & Places ---
        entry("Imba", "House / Home", "Noun", "Travel", "EEM-bah", "Imba yavo yakakura.", "Their house is big."),
        entry("Musha", "Home / Village / Homestead", "Noun", "Travel", "MOO-shah", "Ndiri kuenda kumusha pazororo.", "I am going to the village for the holidays."),
        entry("Guta", "City / Town", "Noun", "Travel", "GOO-tah", "Harare iguta guru reZimbabwe.", "Harare is the capital city of Zimbabwe."),
        entry("Chikoro", "School", "Noun", "Travel", "chee-KOH-roh", "Vana vari kuchikoro.", "The children are at school."),
        entry("Chipatara", "Hospital / Clinic", "Noun", "Travel", "chee-pah-TAH-rah", "Chipatara chiri pedyo nepano.", "The hospital is near here."),
        entry("Chitoro", "Shop / Store", "Noun", "Travel", "chee-TOH-roh", "Chitoro chinovhurwa na8.", "The shop opens at 8."),
        entry("Musika", "Market", "Noun", "Travel", "moo-SEE-kah", "Musika weMbare unozara vanhu.", "Mbare market is full of people."),
        entry("Mugwagwa", "Road / Street", "Noun", "Travel", "moog-WAHG-wah", "Mugwagwa uyu unoenda kuMutare.", "This road goes to Mutare."),
        entry("Bhazi", "Bus", "Noun", "Travel", "BAH-zee", "Bhazi rinosimuka nguva dzei?", "What time does the bus depart?"),
        entry("Motokari", "Car", "Noun", "Travel", "moh-toh-KAH-ree", "Motokari yedu itsva.", "Our car is new."),
        entry("Ndege", "Airplane", "Noun", "Travel", "NDEH-geh", "Ndege yakamhara paHarare.", "The plane landed in Harare."),
        entry("Ruboshwe", "Left", "Direction", "Travel", "roo-BOHSH-weh", "Tendeuka kuruboshwe.", "Turn to the left."),
        entry("Rudyi", "Right", "Direction", "Travel", "ROOD-yee", "Chitoro chiri kurudyi.", "The shop is on the right."),
        entry("Mberi", "Ahead / Forward", "Direction", "Travel", "MBEH-ree", "Enda mberi zvishoma.", "Go straight ahead a little."),
        entry("Shure", "Behind / Back", "Direction", "Travel", "SHOO-reh", "Tarisa shure kwako.", "Look behind you."),
        entry("Pedyo", "Near / Close", "Direction", "Travel", "PED-yoh", "Nzvimbo yacho iri pedyo.", "The place is nearby."),
        entry("Kure", "Far", "Direction", "Travel", "KOO-reh", "Zviri kure kubva pano here?", "Is it far from here?"),
        entry("Nzvimbo", "Place / Location", "Noun", "Travel", "NZVEEM-boh", "Nzvimbo iyi yakanaka zvikuru.", "This place is very beautiful."),
        entry("Nyika", "Country / Land", "Noun", "Travel", "NYEE-kah", "Zimbabwe inyika yakanaka.", "Zimbabwe is a beautiful country."),

        // --- Nature & Time ---
        entry("Zuva", "Sun / Day", "Noun", "Nature", "ZOO-vah", "Zuva riri kupenya nhasi.", "The sun is shining today."),
        entry("Mwedzi", "Moon / Month", "Noun", "Nature", "MWEH-dzee", "Mwedzi wakajeka usiku.", "The moon is bright at night."),
        entry("Nyeredzi", "Star", "Noun", "Nature", "nyeh-REH-dzee", "Denga rizere nenyeredzi.", "The sky is full of stars."),
        entry("Denga", "Sky / Heaven", "Noun", "Nature", "DEN-gah", "Denga riri bhuruu nhasi.", "The sky is blue today."),
        entry("Mhepo", "Wind / Air", "Noun", "Nature", "MHEH-poh", "Mhepo iri kutonhora manheru.", "The wind is cool in the evening."),
        entry("Moto", "Fire", "Noun", "Nature", "MOH-toh", "Vesera moto tikudziye.", "Light a fire so we keep warm."),
        entry("Ivhu", "Soil / Earth", "Noun", "Nature", "EEV-hoo", "Ivhu rinoita kuti mbesa dzikure.", "The soil makes crops grow."),
        entry("Dombo", "Stone / Rock", "Noun", "Nature", "DOHM-boh", "Masvingo eZimbabwe akavakwa nematombo.", "Great Zimbabwe was built with stones."),
        entry("Muti", "Tree / Medicine", "Noun", "Nature", "MOO-tee", "Gara mumvuri wemuti.", "Sit in the shade of the tree."),
        entry("Maruva", "Flowers", "Noun", "Nature", "mah-ROO-vah", "Maruva ari kutumbuka.", "The flowers are blooming."),
        entry("Shiri", "Bird", "Noun", "Nature", "SHEE-ree", "Shiri dziri kuimba mangwanani.", "The birds are singing in the morning."),
        entry("Shumba", "Lion", "Noun", "Nature", "SHOOM-bah", "Shumba ndiyo mambo wesango.", "The lion is the king of the forest."),
        entry("Nzou", "Elephant", "Noun", "Nature", "NZOH-oo", "Nzou imhuka hombe.", "An elephant is a huge animal."),
        entry("Mombe", "Cattle / Cow", "Noun", "Nature", "MOHM-beh", "Mombe dziri kufura musango.", "The cattle are grazing in the pasture."),
        entry("Imbwa", "Dog", "Noun", "Nature", "EEMB-wah", "Imbwa yedu inorinda musha.", "Our dog guards the home."),
        entry("Katsi", "Cat", "Noun", "Nature", "KAH-tsee", "Katsi iri kuvata pazuva.", "The cat is sleeping in the sun."),
        entry("Nhasi", "Today", "Time", "Nature", "NHAH-see", "Nhasi izuva rakanaka.", "Today is a good day."),
        entry("Mangwana", "Tomorrow", "Time", "Nature", "mahn-GWAH-nah", "Tichaonana mangwana.", "We will meet tomorrow."),
        entry("Nezuro", "Yesterday", "Time", "Nature", "neh-ZOO-roh", "Nezuro kwakanaya mvura.", "Yesterday it rained."),
        entry("Zvino", "Now", "Time", "Nature", "ZVEE-noh", "Ndiri kugadzirira zvino.", "I am getting ready now."),
        entry("Usiku", "Night", "Time", "Nature", "oo-SEE-koo", "Usiku hwakanaka.", "Good night."),
        entry("Gore", "Year / Cloud", "Noun", "Nature", "GOH-reh", "Gore rino richave rakanaka.", "This year will be good."),
        entry("Vhiki", "Week", "Noun", "Nature", "VHEE-kee", "Ndichadzoka vhiki rinouya.", "I will return next week."),

        // --- Numbers ---
        entry("Posi", "One", "Number", "Numbers", "POH-see", "Ndipewo apuro posi.", "Give me one apple."),
        entry("Piri", "Two", "Number", "Numbers", "PEE-ree", "Mazuva piri apfuura.", "Two days ago."),
        entry("Tatu", "Three", "Number", "Numbers", "TAH-too", "Ndine vana vatatu.", "I have three children."),
        entry("Ina", "Four", "Number", "Numbers", "EE-nah", "Tichazosangana na4.", "We will meet at 4."),
        entry("Shanu", "Five", "Number", "Numbers", "SHAH-noo", "Minwe shanu paruoko.", "Five fingers on a hand."),
        entry("Tanhatu", "Six", "Number", "Numbers", "tahn-HAH-too", "Mabhuku matanhatu.", "Six books."),
        entry("Nomwe", "Seven", "Number", "Numbers", "NOHM-weh", "Mazuva manomwe muvhiki.", "Seven days in a week."),
        entry("Sere", "Eight", "Number", "Numbers", "SEH-reh", "Nguva dzesere mangwanani.", "Eight o'clock in the morning."),
        entry("Pfumbamwe", "Nine", "Number", "Numbers", "pfoom-BAHM-weh", "Mwedzi wepfumbamwe.", "The ninth month."),
        entry("Gumi", "Ten", "Number", "Numbers", "GOO-mee", "Ndine madhora gumi.", "I have ten dollars."),
        entry("Zana", "One hundred", "Number", "Numbers", "ZAH-nah", "Vanhu zana vakaungana.", "One hundred people gathered."),
        entry("Churu", "One thousand", "Number", "Numbers", "CHOO-roo", "Makore churu.", "A thousand years."),

        // --- Health & Emergency ---
        entry("Rubatsiro", "Help / Assistance", "Noun", "Emergency", "roo-bah-TSEE-roh", "Ndinoda rubatsiro nekukasika.", "I need help urgently."),
        entry("Ndapota ndibatsirei", "Please help me", "Phrase", "Emergency", "ndah-POH-tah ndee-bah-tsee-RAY", "Ndapota ndibatsirei, ndarasika.", "Please help me, I am lost."),
        entry("Ndiri kurwara", "I am sick / unwell", "Phrase", "Emergency", "ndee-ree koor-WAH-rah", "Ndiri kurwara, ndoda kuona chiremba.", "I am sick, I need to see a doctor."),
        entry("Chiremba", "Doctor / Healer", "Noun", "Emergency", "chee-REM-bah", "Chiremba ari kuchipatara.", "The doctor is at the hospital."),
        entry("Mushonga", "Medicine", "Noun", "Emergency", "moo-SHOHN-gah", "Nwa mushonga wako panguva.", "Take your medicine on time."),
        entry("Marwadzo", "Pain", "Noun", "Emergency", "mahr-WAH-dzoh", "Ndine marwadzo mumusoro.", "I have pain in my head."),
        entry("Musoro", "Head", "Noun", "Emergency", "moo-SOH-roh", "Musoro wangu uri kutema.", "My head is aching."),
        entry("Dumbu", "Stomach", "Noun", "Emergency", "DOOM-boo", "Dumbu rangu riri kurwadza.", "My stomach hurts."),
        entry("Mapurisa", "Police", "Noun", "Emergency", "mah-poo-REE-sah", "Danai mapurisa nekukasika.", "Call the police quickly."),
        entry("Ngozi", "Danger / Accident", "Noun", "Emergency", "NGOH-zee", "Pane ngozi mumugwagwa.", "There is an accident on the road."),

        // --- Shona Proverbs (Tsumo) ---
        entry(
            "Chara chimwe hachitswanyi inda",
            "One finger cannot crush a louse (Unity is strength)",
            "Proverb", "Proverbs",
            "CHAH-rah CHEEM-weh hah-cheet-SWAHN-yee EEN-dah",
            "Ngatishande pamwe, chara chimwe hachitswanyi inda.",
            "Let us work together; one finger alone cannot succeed.",
            "Classic Shona tsumo (proverb) teaching teamwork and community."
        ),
        entry(
            "Rume rimwe harikombi churu",
            "One man cannot surround an anthill (Collaboration is essential)",
            "Proverb", "Proverbs",
            "ROO-meh REEM-weh hah-ree-KOHM-bee CHOO-roo",
            "Basa iri rakakura, rume rimwe harikombi churu.",
            "This task is big; one person cannot do it alone.",
            "Teaches that big goals require community effort."
        ),
        entry(
            "Kugara hunzwana",
            "Living together requires mutual understanding",
            "Proverb", "Proverbs",
            "koo-GAH-rah hoon-ZWAH-nah",
            "Mumhuri medu tinotenda kuti kugara hunzwana.",
            "In our family we believe living together requires harmony.",
            "Emphasizes empathy and listening in relationships."
        ),
        entry(
            "Aiva madziva ave mazambuko",
            "What were deep pools have become shallow crossings (Times change)",
            "Proverb", "Proverbs",
            "ah-EE-vah mah-DZEE-vah AH-veh mah-zahm-BOO-koh",
            "Usanetseka, aiva madziva ave mazambuko.",
            "Do not worry; times change and hard things pass.",
            "Encourages patience and resilience through change."
        ),
        entry(
            "Mwana washe muranda kumwe",
            "A chief's child is a servant elsewhere (Stay humble)",
            "Proverb", "Proverbs",
            "MWAH-nah WAH-sheh moo-RAHN-dah KOOM-weh",
            "Rangarira kuti mwana washe muranda kumwe.",
            "Remember to treat everyone with humility wherever you go.",
            "Reminds travelers and leaders to remain humble."
        ),
        entry(
            "Simba mukaka rinosinira",
            "Strength is like milk; it can run dry",
            "Proverb", "Proverbs",
            "SEEM-bah moo-KAH-kah ree-noh-see-NEE-rah",
            "Shanda wakachenjera nokuti simba mukaka rinosinira.",
            "Work wisely because youthful strength fades over time.",
            "Encourages planning ahead and caring for one's energy."
        ),

        // --- Pronouns & Connectors ---
        entry("Ini", "I / Me", "Pronoun", "Everyday", "EE-nee", "Ini ndini shamwari yako.", "I am your friend."),
        entry("Iwe", "You (singular)", "Pronoun", "Everyday", "EE-weh", "Iwe unogona kuita izvi.", "You can do this."),
        entry("Iye", "He / She", "Pronoun", "Everyday", "EE-yeh", "Iye ari kumba.", "He/She is at home."),
        entry("Isu", "We / Us", "Pronoun", "Everyday", "EE-soo", "Isu tese tiri mhuri imwe.", "All of us are one family."),
        entry("Imi", "You (plural / respectful)", "Pronoun", "Everyday", "EE-mee", "Imi muri vanhu vakanaka.", "You are good people."),
        entry("Ivo", "They / Them", "Pronoun", "Everyday", "EE-voh", "Ivo vachasvika manheru.", "They will arrive in the evening."),
        entry("Ne", "And / With", "Connector", "Everyday", "neh", "Sadza nenyama.", "Sadza and meat."),
        entry("Kana", "Or / If / When", "Connector", "Everyday", "KAH-nah", "Tii kana mvura.", "Tea or water."),
        entry("Asi", "But / However", "Connector", "Everyday", "AH-see", "Ndinoda kuenda, asi ndakaneta.", "I want to go, but I am tired."),
        entry("Nokuti", "Because", "Connector", "Everyday", "noh-KOO-tee", "Ndiri kufara nokuti wauya.", "I am happy because you came.")
    )
}
