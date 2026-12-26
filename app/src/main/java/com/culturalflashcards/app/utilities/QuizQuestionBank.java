package com.culturalflashcards.app.utilities;

import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.QuizQuestion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Curated bank of 60 educational cultural quiz questions (6 per category across
 * all 10 cultural categories, spanning Easy, Medium, and Hard difficulties).
 */
public final class QuizQuestionBank {

    private QuizQuestionBank() {
        // Utility class
    }

    public static List<QuizQuestion> getAllQuestions() {
        List<QuizQuestion> list = new ArrayList<>(60);
        addIndianCultureQuestions(list);
        addJapaneseCultureQuestions(list);
        addChineseCultureQuestions(list);
        addAfricanCulturesQuestions(list);
        addEuropeanCulturesQuestions(list);
        addAmericanCulturesQuestions(list);
        addFestivalsQuestions(list);
        addFoodAndCuisineQuestions(list);
        addTraditionalClothingQuestions(list);
        addArtAndHeritageQuestions(list);
        return list;
    }

    private static void add(List<QuizQuestion> list, long id, long categoryId,
                            String categoryName, int difficulty, String question,
                            String opt0, String opt1, String opt2, String opt3,
                            int correctIndex, String explanation) {
        String diffLabel = difficulty == Flashcard.DIFFICULTY_HARD ? "Hard"
                : (difficulty == Flashcard.DIFFICULTY_MEDIUM ? "Medium" : "Easy");
        String hint = categoryName + " • " + diffLabel;
        list.add(new QuizQuestion(
                id,
                categoryId,
                categoryName,
                difficulty,
                question,
                hint,
                Arrays.asList(opt0, opt1, opt2, opt3),
                correctIndex,
                explanation
        ));
    }

    // 1. Indian Culture (IDs 1-6)
    private static void addIndianCultureQuestions(List<QuizQuestion> q) {
        String cat = "Indian Culture";
        add(q, 1, 1, cat, Flashcard.DIFFICULTY_EASY,
                "What gesture accompanies the traditional greeting 'Namaste'?",
                "Pressing palms together near the chest",
                "Touching the left shoulder",
                "Clapping twice",
                "Raising one hand overhead",
                0, "Namaste is spoken with palms pressed together (Anjali Mudra) as a sign of respect.");
        add(q, 2, 1, cat, Flashcard.DIFFICULTY_EASY,
                "Which Tamil greeting is used respectfully at any time of day?",
                "Vanakkam", "Sayonara", "Sawubona", "Aloha",
                0, "Vanakkam is a traditional Tamil greeting paired with folded palms.");
        add(q, 3, 1, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What does the Sanskrit maxim 'Atithi Devo Bhava' teach?",
                "Treat guests with divine respect",
                "Fast before sunrise",
                "Plant trees in spring",
                "Travel only by sea",
                0, "Atithi Devo Bhava means 'the guest is equivalent to God' and guides hospitality.");
        add(q, 4, 1, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What material is traditionally used to draw morning Kolam patterns in South India?",
                "Rice flour", "Crushed charcoal", "Beeswax", "Sea salt",
                0, "Rice flour Kolam welcomes visitors while also nourishing ants and small birds.");
        add(q, 5, 1, cat, Flashcard.DIFFICULTY_HARD,
                "From which ancient text does the phrase 'Atithi Devo Bhava' originate?",
                "Taittiriya Upanishad", "Arthashastra", "Tirukkural", "Natya Shastra",
                0, "The maxim appears in the Taittiriya Upanishad alongside respect for parents and teachers.");
        add(q, 6, 1, cat, Flashcard.DIFFICULTY_HARD,
                "What is the name of the classic Tamil ethical treatise authored by Thiruvalluvar?",
                "Tirukkural", "Rigveda", "Panchatantra", "Meghaduta",
                0, "The Tirukkural consists of 1,330 couplets covering virtue, wealth, and love.");
    }

    // 2. Japanese Culture (IDs 7-12)
    private static void addJapaneseCultureQuestions(List<QuizQuestion> q) {
        String cat = "Japanese Culture";
        add(q, 7, 2, cat, Flashcard.DIFFICULTY_EASY,
                "When is the Japanese greeting 'Konnichiwa' typically used?",
                "During the daytime", "Only at midnight", "Only when leaving", "Before sleeping",
                0, "Konnichiwa is a polite daytime greeting equivalent to 'Good afternoon' or 'Hello'.");
        add(q, 8, 2, cat, Flashcard.DIFFICULTY_EASY,
                "What is 'Ojigi' in Japanese social etiquette?",
                "The practice of bowing", "Removing shoes indoors", "Wrapping gifts in cloth", "Pouring tea",
                0, "Ojigi refers to bowing, where angle and duration convey respect or gratitude.");
        add(q, 9, 2, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What does 'Omotenashi' emphasize in Japanese hospitality?",
                "Anticipating a guest's needs wholeheartedly",
                "Serving spicy dishes first",
                "Exchanging business cards with one hand",
                "Speaking loudly in public",
                0, "Omotenashi focuses on thoughtful, selfless care for a guest's comfort.");
        add(q, 10, 2, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What is a 'Furoshiki' traditionally used for in Japan?",
                "Wrapping and carrying items in cloth",
                "Cooking steamed rice",
                "Measuring tatami mats",
                "Playing string music",
                0, "Furoshiki are square wrapping cloths used for gifts, bento boxes, and goods.");
        add(q, 11, 2, cat, Flashcard.DIFFICULTY_HARD,
                "Which aesthetic philosophy celebrates imperfection and impermanence?",
                "Wabi-sabi", "Bushido", "Ikebana", "Kawaii",
                0, "Wabi-sabi finds quiet beauty in natural aging, asymmetry, and simplicity.");
        add(q, 12, 2, cat, Flashcard.DIFFICULTY_HARD,
                "What is 'genkan' in a traditional Japanese home?",
                "The entryway where outdoor shoes are removed",
                "The sliding paper room divider",
                "The rooftop garden",
                "The tea storage alcove",
                0, "Guests step out of outdoor shoes in the genkan before entering the raised floor.");
    }

    // 3. Chinese Culture (IDs 13-18)
    private static void addChineseCultureQuestions(List<QuizQuestion> q) {
        String cat = "Chinese Culture";
        add(q, 13, 3, cat, Flashcard.DIFFICULTY_EASY,
                "What does a red envelope ('Hongbao') symbolize when gifted?",
                "Good fortune and joy", "Mourning", "Academic exams only", "Winter solstice",
                0, "Red symbolizes vitality and good luck in Chinese celebrations and milestones.");
        add(q, 14, 3, cat, Flashcard.DIFFICULTY_EASY,
                "Which Confucian virtue emphasizes care and respect for parents and elders?",
                "Xiao (Filial Piety)", "Wu Wei", "Feng Shui", "Taiji",
                0, "Xiao encourages gratitude, support, and reverence toward parents and ancestors.");
        add(q, 15, 3, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What does 'Guanxi' describe in Chinese social and professional life?",
                "Trusted interpersonal networks and mutual goodwill",
                "Traditional landscape painting",
                "Dragon boat racing rules",
                "Porcelain glazing",
                0, "Guanxi refers to long-term relationships built on trust and reciprocity.");
        add(q, 16, 3, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What is 'Gongfu Cha'?",
                "A mindful tea ceremony prepared with skill",
                "A martial arts tournament",
                "A lunar calendar chart",
                "A silk weaving loom",
                0, "Gongfu Cha uses small clay teapots to highlight tea aroma and hospitality.");
        add(q, 17, 3, cat, Flashcard.DIFFICULTY_HARD,
                "Which region is especially renowned as the birthplace of Gongfu Cha?",
                "Chaozhou and Fujian", "Tibet", "Inner Mongolia", "Harbin",
                0, "Chaozhou (Guangdong) and Fujian popularized the Gongfu oolong tea ritual.");
        add(q, 18, 3, cat, Flashcard.DIFFICULTY_HARD,
                "In Daoist philosophy, what does 'Wu Wei' mean?",
                "Effortless action in harmony with the natural flow",
                "Strict legal governance",
                "Architectural symmetry",
                "Poetry recitation",
                0, "Wu Wei teaches acting naturally without forced struggle against circumstances.");
    }

    // 4. African Cultures (IDs 19-24)
    private static void addAfricanCulturesQuestions(List<QuizQuestion> q) {
        String cat = "African Cultures";
        add(q, 19, 4, cat, Flashcard.DIFFICULTY_EASY,
                "What is the traditional meaning of the Zulu greeting 'Sawubona'?",
                "We see you", "Good night", "Safe travels", "Bon appétit",
                0, "Sawubona acknowledges a person's full dignity; the reply 'Ngikhona' means 'I am here'.");
        add(q, 20, 4, cat, Flashcard.DIFFICULTY_EASY,
                "Which West African drum is played with bare hands and shaped like a goblet?",
                "Djembe", "Sitar", "Koto", "Balalaika",
                0, "The djembe originated in West Africa and is central to Mande musical traditions.");
        add(q, 21, 4, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What does the Southern African philosophy 'Ubuntu' express?",
                "I am because we are", "Knowledge is power", "Silence is golden", "Time is money",
                0, "Ubuntu highlights shared humanity, compassion, and community interdependence.");
        add(q, 22, 4, cat, Flashcard.DIFFICULTY_MEDIUM,
                "In Ethiopia, what are the three traditional rounds of the Buna coffee ceremony?",
                "Abol, Tona, and Baraka", "Alpha, Beta, and Gamma", "Dawn, Noon, and Dusk", "First, Second, and Last",
                0, "Green beans are roasted fresh and brewed across Abol, Tona, and Baraka rounds.");
        add(q, 23, 4, cat, Flashcard.DIFFICULTY_HARD,
                "What role does a 'Griot' serve in Mande and neighboring West African societies?",
                "Oral historian, genealogist, and musician",
                "Stone mason",
                "Maritime navigator",
                "Silk merchant",
                0, "Griots preserve centuries of history, proverbs, and lineage through song and story.");
        add(q, 24, 4, cat, Flashcard.DIFFICULTY_HARD,
                "Which Ghanaian symbol system encodes proverbs and values in stamped cloth?",
                "Adinkra", "Runes", "Hangul", "Kanji",
                0, "Adinkra symbols—such as Gye Nyame and Sankofa—express Akan wisdom visually.");
    }

    // 5. European Cultures (IDs 25-30)
    private static void addEuropeanCulturesQuestions(List<QuizQuestion> q) {
        String cat = "European Cultures";
        add(q, 25, 5, cat, Flashcard.DIFFICULTY_EASY,
                "Which Scandinavian concept describes cozy contentment and togetherness?",
                "Hygge", "Siesta", "Fado", "Flamenco",
                0, "Hygge is cherished in Denmark and Norway for warmth, calm, and simple company.");
        add(q, 26, 5, cat, Flashcard.DIFFICULTY_EASY,
                "What is 'Fika' in Swedish daily culture?",
                "An intentional coffee and pastry break with others",
                "A winter ice-skating race",
                "A formal wedding dance",
                "A parliamentary vote",
                0, "Fika is a daily social pause to slow down, converse, and share pastries.");
        add(q, 27, 5, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What is the Italian evening tradition of 'Passeggiata'?",
                "A leisurely community stroll through town squares",
                "A midday nap",
                "A boat parade",
                "A cheese aging method",
                0, "Neighbors gather in piazzas at dusk during the passeggiata to walk and socialize.");
        add(q, 28, 5, cat, Flashcard.DIFFICULTY_MEDIUM,
                "Which musical genre from Portugal is known for soulful, expressive vocals?",
                "Fado", "Polka", "Rembetiko", "Klezmer",
                0, "Fado, accompanied by the 12-string Portuguese guitar, is UNESCO Intangible Heritage.");
        add(q, 29, 5, cat, Flashcard.DIFFICULTY_HARD,
                "What does the Greek cultural value 'Philoxenia' mean?",
                "Warmth and generosity toward strangers",
                "Love of philosophy",
                "Civic architecture",
                "Harvest thanksgiving",
                0, "Philoxenia literally translates to 'friend to the stranger' and honors hospitality.");
        add(q, 30, 5, cat, Flashcard.DIFFICULTY_HARD,
                "What Scottish celebration on January 25 honors poet Robert Burns?",
                "Burns Night", "Hogmanay", "Up Helly Aa", "Beltane",
                0, "Burns Night features poetry recitations, music, and traditional Scottish supper.");
    }

    // 6. American Cultures (IDs 31-36)
    private static void addAmericanCulturesQuestions(List<QuizQuestion> q) {
        String cat = "American Cultures";
        add(q, 31, 6, cat, Flashcard.DIFFICULTY_EASY,
                "What does the Costa Rican phrase 'Pura Vida' express?",
                "Optimism, gratitude, and relaxed living",
                "Urgency at work",
                "Mountain climbing",
                "Rainy season",
                0, "Pura Vida is used as a friendly hello, goodbye, thank you, and life motto.");
        add(q, 32, 6, cat, Flashcard.DIFFICULTY_EASY,
                "Where did Jazz music originate in the early 20th century?",
                "New Orleans, Louisiana", "Seattle, Washington", "Montreal, Quebec", "Lima, Peru",
                0, "Jazz grew out of African American communities in New Orleans blending blues and ragtime.");
        add(q, 33, 6, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What is 'Sobremesa' across Latin America?",
                "Lingering conversation at the table after a meal",
                "A breakfast pastry",
                "A harvest dance",
                "A desert caravan",
                0, "Sobremesa values unhurried family and friend conversation long after eating.");
        add(q, 34, 6, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What does the Andean Quechua principle 'Ayni' represent?",
                "Sacred reciprocity and mutual aid",
                "Solitary meditation",
                "Royal succession",
                "Ocean navigation",
                0, "Ayni means 'today for you, tomorrow for me' in Andean community cooperation.");
        add(q, 35, 6, cat, Flashcard.DIFFICULTY_HARD,
                "In Diné (Navajo) philosophy, what does 'Hózhó' signify?",
                "Harmony, balance, and beauty in life",
                "Winter storytelling",
                "Pottery firing",
                "Trade routes",
                0, "Hózhó guides respectful balance with nature, community, and oneself.");
        add(q, 36, 6, cat, Flashcard.DIFFICULTY_HARD,
                "What is a 'Quipu' used by the Inca civilization?",
                "Knotted cords for recording data and accounts",
                "A bronze sundial",
                "A reed canoe",
                "A stone aqueduct",
                0, "Inca record-keepers (quipucamayocs) used knotted, dyed cords to track censuses and tribute.");
    }

    // 7. Festivals (IDs 37-42)
    private static void addFestivalsQuestions(List<QuizQuestion> q) {
        String cat = "Festivals";
        add(q, 37, 7, cat, Flashcard.DIFFICULTY_EASY,
                "What is the festival of Diwali commonly known as?",
                "Festival of Lights", "Festival of Winds", "Snow Festival", "Harvest Moon",
                0, "Diwali is celebrated with clay lamps (diyas) symbolizing light over darkness.");
        add(q, 38, 7, cat, Flashcard.DIFFICULTY_EASY,
                "How is Songkran, the traditional Thai New Year, famously celebrated?",
                "With respectful water blessings and water play",
                "With ice sculptures",
                "With silent fasting",
                "With bonfires on beaches",
                0, "Mid-April Songkran water rituals symbolize cleansing and renewal for the new year.");
        add(q, 39, 7, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What flower is traditionally associated with Día de Muertos altars in Mexico?",
                "Cempasúchil (Marigold)", "Cherry blossom", "Bluebell", "Edelweiss",
                0, "Vibrant marigold petals are arranged to guide loved ones' spirits to family ofrendas.");
        add(q, 40, 7, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What does 'Hanami' celebrate each spring in Japan?",
                "Viewing blooming cherry blossoms",
                "Autumn rice harvest",
                "Summer solstice",
                "Mountain climbing",
                0, "During Hanami, people gather under sakura trees to appreciate fleeting spring beauty.");
        add(q, 41, 7, cat, Flashcard.DIFFICULTY_HARD,
                "Which Korean autumn harvest festival honors ancestors with half-moon rice cakes (songpyeon)?",
                "Chuseok", "Seollal", "Dano", "Boryeong",
                0, "Chuseok is a major three-day harvest celebration centered on family and gratitude.");
        add(q, 42, 7, cat, Flashcard.DIFFICULTY_HARD,
                "In Ethiopia, what festival marks the finding of the True Cross with a tall bonfire (Demera)?",
                "Meskel", "Timkat", "Genna", "Enkutatash",
                0, "Meskel features yellow Meskel daisies and the lighting of the ceremonial Demera bonfire.");
    }

    // 8. Food and Cuisine (IDs 43-48)
    private static void addFoodAndCuisineQuestions(List<QuizQuestion> q) {
        String cat = "Food and Cuisine";
        add(q, 43, 8, cat, Flashcard.DIFFICULTY_EASY,
                "What is a traditional Indian 'Thali'?",
                "A balanced platter of regional dishes served together",
                "A sweet mango drink",
                "A clay baking oven",
                "A spice mortar",
                0, "A Thali combines grains, lentils, vegetables, pickles, and sweets on one round tray.");
        add(q, 44, 8, cat, Flashcard.DIFFICULTY_EASY,
                "What does the Cantonese term 'Dim Sum' literally mean?",
                "Touch the heart", "Boil in water", "Midnight snack", "Golden rice",
                0, "Dim Sum consists of bite-sized steamed and baked dishes shared over tea.");
        add(q, 45, 8, cat, Flashcard.DIFFICULTY_MEDIUM,
                "Why do people in Japan say 'Itadakimasu' before eating?",
                "To thank everyone and nature for the meal",
                "To ask for extra spice",
                "To signal the meal is over",
                "To praise the weather",
                0, "Itadakimasu ('I humbly receive') expresses gratitude to cooks, farmers, and ingredients.");
        add(q, 46, 8, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What grain is traditional Ethiopian and Eritrean 'Injera' flatbread made from?",
                "Teff", "Buckwheat", "Quinoa", "Rye",
                0, "Teff flour is fermented to create spongy, tangy Injera used to scoop up stews.");
        add(q, 47, 8, cat, Flashcard.DIFFICULTY_HARD,
                "What is the traditional conical clay pot used for slow-simmered dishes in North Africa?",
                "Tagine", "Tandoor", "Samovar", "Paellera",
                0, "A tagine's cone-shaped lid returns steam condensation to keep stews tender with little water.");
        add(q, 48, 8, cat, Flashcard.DIFFICULTY_HARD,
                "Which fermented cabbage and radish dish is a staple of Korean cuisine?",
                "Kimchi", "Miso", "Tempeh", "Sauerkraut",
                0, "Kimjang—the communal autumn preparation of kimchi—is recognized by UNESCO.");
    }

    // 9. Traditional Clothing (IDs 49-54)
    private static void addTraditionalClothingQuestions(List<QuizQuestion> q) {
        String cat = "Traditional Clothing";
        add(q, 49, 9, cat, Flashcard.DIFFICULTY_EASY,
                "What is the woven sash used to secure a Japanese Kimono called?",
                "Obi", "Sari", "Kilt", "Poncho",
                0, "The obi wraps around the waist and is tied in decorative knots suited to the occasion.");
        add(q, 50, 9, cat, Flashcard.DIFFICULTY_EASY,
                "In South Asia, what distinguishes a traditional Sari?",
                "An unstitched length of cloth draped gracefully",
                "A fur-lined coat",
                "A pleated wool skirt",
                "A wooden clog",
                0, "Saris range from 5 to 9 yards and vary in weave and draping style across regions.");
        add(q, 51, 9, cat, Flashcard.DIFFICULTY_MEDIUM,
                "Which West African country is the historic home of handwoven Kente Cloth?",
                "Ghana", "Morocco", "Kenya", "Namibia",
                0, "Ashanti and Ewe weavers in Ghana encode proverbs into Kente patterns and colors.");
        add(q, 52, 9, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What are the two main garments of a traditional Korean Hanbok?",
                "Jeogori (jacket) and Chima (skirt) or Baji (trousers)",
                "Toga and Tunic",
                "Kurta and Dupatta",
                "Dirndl and Lederhosen",
                0, "Hanbok silhouettes feature curved sleeves and vibrant natural-dyed fabrics.");
        add(q, 53, 9, cat, Flashcard.DIFFICULTY_HARD,
                "What traditional woven garment of the Scottish Highlands displays clan tartan patterns?",
                "Kilt", "Ao Dai", "Boubou", "Huipil",
                0, "Tartans are woven with intersecting horizontal and vertical bands of color.");
        add(q, 54, 9, cat, Flashcard.DIFFICULTY_HARD,
                "What is the name of the traditional embroidered tunic blouse worn by Maya women in Guatemala?",
                "Huipil", "Sarong", "Dashiki", "Yukata",
                0, "Handwoven huipiles feature motifs that identify the wearer's village and heritage.");
    }

    // 10. Art and Heritage (IDs 55-60)
    private static void addArtAndHeritageQuestions(List<QuizQuestion> q) {
        String cat = "Art and Heritage";
        add(q, 55, 10, cat, Flashcard.DIFFICULTY_EASY,
                "What precious metal is traditionally dusted onto lacquer in Japanese Kintsugi?",
                "Gold", "Lead", "Zinc", "Nickel",
                0, "Kintsugi ('golden joinery') highlights ceramic repairs with gold rather than hiding them.");
        add(q, 56, 10, cat, Flashcard.DIFFICULTY_EASY,
                "Which country is famous for blue-and-white 'Azulejo' painted ceramic tiles?",
                "Portugal", "Norway", "Thailand", "Canada",
                0, "Azulejos adorn churches, palaces, and train stations across Portugal.");
        add(q, 57, 10, cat, Flashcard.DIFFICULTY_MEDIUM,
                "What tool is used to apply molten beeswax in traditional Indonesian Batik?",
                "Canting", "Chisel", "Loom shuttle", "Palette knife",
                0, "Artisans use a spouted copper pen called a canting to draw wax-resist patterns.");
        add(q, 58, 10, cat, Flashcard.DIFFICULTY_MEDIUM,
                "Where did Madhubani (Mithila) folk painting originate?",
                "Bihar, India", "Kyoto, Japan", "Cusco, Peru", "Seville, Spain",
                0, "Madhubani paintings use natural pigments and intricate geometric borders.");
        add(q, 59, 10, cat, Flashcard.DIFFICULTY_HARD,
                "What ancient monumental rock-cut stepwell in Gujarat is a UNESCO World Heritage Site?",
                "Rani ki Vav", "Petra", "Angkor Wat", "Alhambra",
                0, "Rani ki Vav in Patan is an 11th-century subterranean stepwell rich in stone sculpture.");
        add(q, 60, 10, cat, Flashcard.DIFFICULTY_HARD,
                "Which intricate geometric tilework tradition adorns Moroccan courtyards and fountains?",
                "Zellige", "Fresco", "Cloisonné", "Origami",
                0, "Zellige consists of hand-chiseled glazed terracotta pieces fitted into geometric stars.");
    }
}
