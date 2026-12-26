package com.culturalflashcards.app.utilities;

import com.culturalflashcards.app.models.Flashcard;

import java.util.ArrayList;
import java.util.List;

/**
 * Modular content catalog organizing cultural flashcards by category.
 * New flashcards can be appended directly inside the corresponding category method.
 */
public final class CulturalContentCatalog {

    private CulturalContentCatalog() {
        // Utility class
    }

    public static List<Flashcard> buildAllFlashcards() {
        List<Flashcard> cards = new ArrayList<>();
        addIndianCultureCards(cards);
        addJapaneseCultureCards(cards);
        addChineseCultureCards(cards);
        addAfricanCulturesCards(cards);
        addEuropeanCulturesCards(cards);
        addAmericanCulturesCards(cards);
        addFestivalsCards(cards);
        addFoodAndCuisineCards(cards);
        addTraditionalClothingCards(cards);
        addArtAndHeritageCards(cards);
        return cards;
    }

    private static void addCard(List<Flashcard> list, long categoryId, String categoryName,
                                String iconKey, String question, String pronunciation,
                                String shortAnswer, String explanation, String origin,
                                int difficulty) {
        list.add(new Flashcard.Builder()
                .category(categoryId, categoryName)
                .question(question)
                .pronunciation(pronunciation)
                .shortAnswer(shortAnswer)
                .detailedExplanation(explanation)
                .origin(origin)
                .illustrationKey(iconKey)
                .difficulty(difficulty)
                .build());
    }

    // 1. Indian Culture (4 cards)
    private static void addIndianCultureCards(List<Flashcard> cards) {
        addCard(cards, 1, "Indian Culture", "indian",
                "Namaste", "nah-mah-stay",
                "A respectful greeting honoring the dignity in another person",
                "Spoken in Hindi and Sanskrit-derived contexts while pressing palms together (Anjali Mudra) near the heart, often with a gentle nod.",
                "India (Pan-Indian)", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 1, "Indian Culture", "indian",
                "Atithi Devo Bhava", "ah-tee-thee deh-voh bhah-vah",
                "The guest is equivalent to God",
                "A Sanskrit maxim from the Taittiriya Upanishad emphasizing generous, attentive hospitality toward visitors.",
                "India (Sanskrit Tradition)", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 1, "Indian Culture", "indian",
                "Kolam", "koh-lahm",
                "Geometric threshold art drawn with rice flour",
                "Drawn each morning at home entrances in Tamil Nadu and South India to welcome guests and feed ants and small birds.",
                "Tamil Nadu, India", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 1, "Indian Culture", "indian",
                "Vanakkam", "vah-nahk-kahm",
                "Respectful Tamil greeting and expression of gratitude",
                "Used across Tamil-speaking communities in India and the diaspora at any time of day, paired with folded palms.",
                "Tamil Nadu, India", Flashcard.DIFFICULTY_EASY);
    }

    // 2. Japanese Culture (4 cards)
    private static void addJapaneseCultureCards(List<Flashcard> cards) {
        addCard(cards, 2, "Japanese Culture", "japanese",
                "Konnichiwa", "kohn-nee-chee-wah",
                "Hello / Good afternoon",
                "Used politely during daytime hours when greeting acquaintances, neighbors, or colleagues.",
                "Japan", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 2, "Japanese Culture", "japanese",
                "Wabi-sabi", "wah-bee sah-bee",
                "Finding beauty in imperfection and impermanence",
                "An aesthetic rooted in Zen philosophy that values weathered wood, handmade ceramics, and natural aging.",
                "Japan", Flashcard.DIFFICULTY_HARD);
        addCard(cards, 2, "Japanese Culture", "japanese",
                "Omotenashi", "oh-moh-teh-nah-shee",
                "Wholehearted, anticipatory hospitality",
                "Focuses on thoughtfully caring for a guest's comfort without expecting anything in return.",
                "Japan", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 2, "Japanese Culture", "japanese",
                "Ojigi", "oh-jee-gee",
                "Traditional Japanese bowing etiquette",
                "The angle and duration of a bow express respect, gratitude, or apology depending on the social setting.",
                "Japan", Flashcard.DIFFICULTY_EASY);
    }

    // 3. Chinese Culture (4 cards)
    private static void addChineseCultureCards(List<Flashcard> cards) {
        addCard(cards, 3, "Chinese Culture", "chinese",
                "Guanxi", "gwahn-shee",
                "Trusted interpersonal relationships and mutual goodwill",
                "Describes long-term social networks built on reliability, reciprocity, and respect.",
                "China (Mandarin)", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 3, "Chinese Culture", "chinese",
                "Gongfu Cha", "gohng-foo chah",
                "Tea prepared with skill, patience, and care",
                "A ceremonial brewing style originating in Chaozhou and Fujian that uses small clay teapots to highlight aroma and flavor.",
                "Fujian & Guangdong, China", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 3, "Chinese Culture", "chinese",
                "Xiao (Filial Piety)", "shyow",
                "Respect and care for parents and elders",
                "A foundational Confucian virtue encouraging gratitude toward ancestors and support for older family members.",
                "China (Confucian Tradition)", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 3, "Chinese Culture", "chinese",
                "Hongbao", "hohng-bow",
                "Red envelope symbolizing good fortune",
                "Gifted during Lunar New Year, weddings, and milestones; the color red represents vitality and joy.",
                "China & Chinese Diaspora", Flashcard.DIFFICULTY_EASY);
    }

    // 4. African Cultures (4 cards)
    private static void addAfricanCulturesCards(List<Flashcard> cards) {
        addCard(cards, 4, "African Cultures", "african",
                "Ubuntu", "oo-boon-too",
                "I am because we are",
                "An Nguni Bantu philosophy from Southern Africa emphasizing shared humanity, compassion, and community responsibility.",
                "Southern Africa (Nguni)", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 4, "African Cultures", "african",
                "Sawubona", "sah-woo-boh-nah",
                "We see you",
                "A Zulu greeting that acknowledges a person's full dignity and presence; the traditional reply is 'Ngikhona' (I am here).",
                "Zulu, South Africa", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 4, "African Cultures", "african",
                "Griot", "gree-oh",
                "West African oral historian, poet, and musician",
                "Custodians of genealogy, proverbs, and community memory in Mande and neighboring West African societies.",
                "West Africa (Mande)", Flashcard.DIFFICULTY_HARD);
        addCard(cards, 4, "African Cultures", "african",
                "Buna (Ethiopian Coffee Ceremony)", "boo-nah",
                "Communal coffee roasting and hospitality ritual",
                "Green coffee beans are roasted fresh over embers and served in three rounds—Abol, Tona, and Baraka—to honor guests.",
                "Ethiopia", Flashcard.DIFFICULTY_MEDIUM);
    }

    // 5. European Cultures (4 cards)
    private static void addEuropeanCulturesCards(List<Flashcard> cards) {
        addCard(cards, 5, "European Cultures", "european",
                "Hygge", "hoo-guh",
                "Cozy contentment and warm togetherness",
                "A Danish and Norwegian cultural concept centered on candlelight, comfort, and unhurried time with loved ones.",
                "Denmark & Norway", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 5, "European Cultures", "european",
                "Fika", "fee-kah",
                "Intentional coffee and pastry break with others",
                "A cherished Swedish daily custom of stepping away from work to converse over coffee and cinnamon buns.",
                "Sweden", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 5, "European Cultures", "european",
                "Philoxenia", "fee-loh-kseh-nee-ah",
                "Warmth and generosity toward strangers",
                "A Greek cultural value dating to antiquity that treats welcoming travelers as a moral and social honor.",
                "Greece", Flashcard.DIFFICULTY_HARD);
        addCard(cards, 5, "European Cultures", "european",
                "Passeggiata", "pahs-seh-jah-tah",
                "Evening community stroll through town",
                "An Italian tradition where neighbors dress neatly and walk through piazzas at dusk to socialize.",
                "Italy", Flashcard.DIFFICULTY_MEDIUM);
    }

    // 6. American Cultures (4 cards)
    private static void addAmericanCulturesCards(List<Flashcard> cards) {
        addCard(cards, 6, "American Cultures", "american",
                "Sobremesa", "soh-breh-meh-sah",
                "Relaxed conversation around the table after a meal",
                "Widely practiced across Latin America, where lingering after eating strengthens family and community bonds.",
                "Latin America", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 6, "American Cultures", "american",
                "Pura Vida", "poo-rah vee-dah",
                "Pure life — gratitude and optimistic living",
                "Used in Costa Rica as a friendly hello, goodbye, thank you, and reminder to appreciate simple joys.",
                "Costa Rica", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 6, "American Cultures", "american",
                "Hózhó", "hoh-zhoh",
                "Harmony, balance, and beauty in life",
                "A core Diné (Navajo) philosophy guiding how people live in respectful balance with nature, community, and self.",
                "Diné (Navajo Nation), USA", Flashcard.DIFFICULTY_HARD);
        addCard(cards, 6, "American Cultures", "american",
                "Ayni", "eye-nee",
                "Sacred reciprocity and mutual aid",
                "An Andean Quechua principle practiced in Peru and Bolivia: 'Today for you, tomorrow for me.'",
                "Quechua (Andean Region)", Flashcard.DIFFICULTY_MEDIUM);
    }

    // 7. Festivals (4 cards)
    private static void addFestivalsCards(List<Flashcard> cards) {
        addCard(cards, 7, "Festivals", "festivals",
                "Diwali", "dee-wah-lee",
                "Festival of Lights",
                "Celebrated by Hindus, Jains, Sikhs, and many communities with clay lamps (diyas), sweets, and family gatherings.",
                "India & Global Diaspora", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 7, "Festivals", "festivals",
                "Hanami", "hah-nah-mee",
                "Springtime cherry blossom viewing",
                "Friends and families picnic under blooming sakura trees in Japan, reflecting on renewal and fleeting beauty.",
                "Japan", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 7, "Festivals", "festivals",
                "Día de Muertos", "dee-ah deh mwehr-tohs",
                "Day of the Dead remembrance celebration",
                "A joyful Mexican tradition honoring deceased loved ones with marigold petals, candles, and ofrendas (altars).",
                "Mexico", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 7, "Festivals", "festivals",
                "Songkran", "sohng-krahn",
                "Traditional Thai New Year water festival",
                "Celebrated in mid-April with respectful water blessings for elders and lively community water play symbolizing renewal.",
                "Thailand", Flashcard.DIFFICULTY_EASY);
    }

    // 8. Food and Cuisine (4 cards)
    private static void addFoodAndCuisineCards(List<Flashcard> cards) {
        addCard(cards, 8, "Food and Cuisine", "food",
                "Itadakimasu", "ee-tah-dah-kee-mah-soo",
                "I humbly receive this meal",
                "Spoken in Japan before eating to express gratitude to the cooks, farmers, and ingredients.",
                "Japan", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 8, "Food and Cuisine", "food",
                "Thali", "thah-lee",
                "Balanced platter of regional Indian dishes",
                "Combines grains, lentils, vegetables, pickles, and sweets on one round tray; flavors vary widely by region.",
                "India", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 8, "Food and Cuisine", "food",
                "Dim Sum", "dim sum",
                "Small Cantonese dishes shared over tea",
                "Literally 'touch the heart,' served in bamboo steamers during yum cha gatherings with family and friends.",
                "Guangdong, China", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 8, "Food and Cuisine", "food",
                "Injera", "een-jeh-rah",
                "Spongy sourdough flatbread made from teff",
                "Serves as both plate and utensil for sharing stews communally in Ethiopian and Eritrean dining.",
                "Ethiopia & Eritrea", Flashcard.DIFFICULTY_MEDIUM);
    }

    // 9. Traditional Clothing (4 cards)
    private static void addTraditionalClothingCards(List<Flashcard> cards) {
        addCard(cards, 9, "Traditional Clothing", "clothing",
                "Sari", "sah-ree",
                "Draped unstitched silk or cotton garment",
                "Worn across South Asia in dozens of regional weaves and draping styles, from Banarasi silk to Kanjeevaram.",
                "South Asia", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 9, "Traditional Clothing", "clothing",
                "Kimono", "kee-moh-noh",
                "Traditional Japanese T-shaped robe",
                "Literally 'thing to wear,' fastened with an obi sash and tailored with motifs suited to each season.",
                "Japan", Flashcard.DIFFICULTY_EASY);
        addCard(cards, 9, "Traditional Clothing", "clothing",
                "Kente Cloth", "ken-teh",
                "Handwoven Ashanti and Ewe silk-cotton textile",
                "Originating in Ghana, each geometric pattern and color conveys a specific proverb, rank, or historical story.",
                "Ghana", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 9, "Traditional Clothing", "clothing",
                "Hanbok", "hahn-bohk",
                "Traditional Korean attire with vibrant lines",
                "Consists of a cropped jacket (jeogori) and flowing skirt (chima) or trousers (baji), worn during festivals and milestones.",
                "Korea", Flashcard.DIFFICULTY_MEDIUM);
    }

    // 10. Art and Heritage (4 cards)
    private static void addArtAndHeritageCards(List<Flashcard> cards) {
        addCard(cards, 10, "Art and Heritage", "art",
                "Kintsugi", "keen-tsoo-gee",
                "Golden joinery ceramic repair",
                "Mends broken pottery with lacquer dusted in gold, celebrating resilience and history rather than hiding cracks.",
                "Japan", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 10, "Art and Heritage", "art",
                "Madhubani", "mah-dhoo-bah-nee",
                "Folk painting from Bihar using natural pigments",
                "Created traditionally by women on walls and paper with twigs and brushes, depicting nature, folklore, and geometric borders.",
                "Bihar, India", Flashcard.DIFFICULTY_HARD);
        addCard(cards, 10, "Art and Heritage", "art",
                "Azulejo", "ah-zoo-leh-zhoo",
                "Tin-glazed painted ceramic tilework",
                "Adorns facades, churches, and train stations across Portugal, telling historical narratives in cobalt blue and white.",
                "Portugal", Flashcard.DIFFICULTY_MEDIUM);
        addCard(cards, 10, "Art and Heritage", "art",
                "Batik", "bah-teek",
                "Wax-resist textile dyeing art",
                "Practiced across Indonesia—especially Java—using molten beeswax and a canting tool; recognized by UNESCO as Intangible Heritage.",
                "Indonesia (Java)", Flashcard.DIFFICULTY_MEDIUM);
    }
}
