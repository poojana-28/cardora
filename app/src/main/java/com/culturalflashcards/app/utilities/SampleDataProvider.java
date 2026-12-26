package com.culturalflashcards.app.utilities;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.DailyFact;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.LearnLesson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

/**
 * Provides the 10 cultural categories, flashcards, guided lessons, and daily facts.
 */
public final class SampleDataProvider {

    private SampleDataProvider() {
        // Utility class
    }

    public static List<CultureCategory> getInitialCategories() {
        List<CultureCategory> categories = new ArrayList<>();
        categories.add(new CultureCategory(1, "Indian Culture", "South Asia",
                "Greetings, hospitality, classical traditions, and philosophical roots.",
                "#5B21B6", "indian", 0, 0));
        categories.add(new CultureCategory(2, "Japanese Culture", "East Asia",
                "Mindful etiquette, seasonal appreciation, and everyday harmony.",
                "#4338CA", "japanese", 0, 0));
        categories.add(new CultureCategory(3, "Chinese Culture", "East Asia",
                "Confucian values, tea ceremonies, calligraphy, and auspicious symbols.",
                "#6D28D9", "chinese", 0, 0));
        categories.add(new CultureCategory(4, "African Cultures", "Africa",
                "Community philosophies, oral storytelling, music, and heritage.",
                "#3730A3", "african", 0, 0));
        categories.add(new CultureCategory(5, "European Cultures", "Europe",
                "Regional customs, cozy living ideals, and historic social rituals.",
                "#4C1D95", "european", 0, 0));
        categories.add(new CultureCategory(6, "American Cultures", "The Americas",
                "Indigenous roots, Latin traditions, and vibrant regional expressions.",
                "#4F46E5", "american", 0, 0));
        categories.add(new CultureCategory(7, "Festivals", "World Heritage",
                "Global celebrations of light, harvest, renewal, and remembrance.",
                "#7C3AED", "festivals", 0, 0));
        categories.add(new CultureCategory(8, "Food and Cuisine", "Global Tables",
                "Culinary rituals, shared dining customs, and signature dishes.",
                "#312E81", "food", 0, 0));
        categories.add(new CultureCategory(9, "Traditional Clothing", "Textiles",
                "Iconic garments, handwoven fabrics, and ceremonial attire.",
                "#5B21B6", "clothing", 0, 0));
        categories.add(new CultureCategory(10, "Art and Heritage", "Creative Legacy",
                "Timeless crafts, architecture, painting, and living art forms.",
                "#4338CA", "art", 0, 0));
        return categories;
    }

    public static List<Flashcard> getInitialFlashcards() {
        return CulturalContentCatalog.buildAllFlashcards();
    }

    public static List<LearnLesson> getStarterLessons() {
        List<LearnLesson> lessons = new ArrayList<>();

        lessons.add(new LearnLesson(
                1, 10, "History and Heritage", "art",
                "Living Monuments & Oral Memory", "Global",
                "How ancient architecture, stepwells, and oral storytellers preserve community history.",
                "Every culture preserves its past in distinct ways—from carved stone monuments to living oral traditions passed down through generations.",
                Arrays.asList(
                        "Monumental sites often served practical daily needs alongside spiritual or civic roles.",
                        "Oral historians carry genealogies and proverbs across centuries without relying on paper.",
                        "Tactile systems like knotted cords encoded complex census and trade records."
                ),
                Arrays.asList(
                        "Rani ki Vav (Gujarat, India): An 11th-century subterranean stepwell blending water conservation with intricate sculpture.",
                        "Mande Griots (West Africa): Oral poets and musicians preserving centuries of community lineage.",
                        "Inca Quipu (Andes): Dyed, knotted cords used by record-keepers to track harvests and censuses."
                ),
                "Many UNESCO heritage sites are still living community spaces rather than silent ruins.",
                Arrays.asList(5L, 7L),
                "Heritage lives in both physical landmarks and the voices of people who carry stories forward.",
                4, "Beginner"));

        lessons.add(new LearnLesson(
                2, 7, "Festivals and Celebrations", "festivals",
                "Seasons of Light, Renewal & Remembrance", "World Heritage",
                "Compare how communities celebrate light, springtime blossoms, water blessings, and ancestors.",
                "Festivals bring families and neighbors together to mark seasonal shifts, honor loved ones, and share hope for the year ahead.",
                Arrays.asList(
                        "Light symbolizes wisdom, renewal, and hope across many autumn and winter celebrations.",
                        "Spring festivals often celebrate nature's rebirth through flowers, water, and outdoor gatherings.",
                        "Remembrance holidays honor ancestors with joy, food, music, and storytelling."
                ),
                Arrays.asList(
                        "Diwali (India & Diaspora): Families light clay diyas and share sweets to celebrate light over darkness.",
                        "Día de Muertos (Mexico): Families build marigold-decorated ofrendas to remember loved ones joyfully.",
                        "Songkran (Thailand): Mid-April New Year marked by gentle water blessings for elders."
                ),
                "In Korea, Chuseok families shape half-moon rice cakes (songpyeon) together under the autumn harvest moon.",
                Arrays.asList(3L, 7L),
                "Across continents, shared light, flowers, and water symbolize renewal and gratitude.",
                5, "Beginner"));

        lessons.add(new LearnLesson(
                3, 8, "Traditional Food", "food",
                "Shared Tables & Culinary Gratitude", "Global Tables",
                "Explore communal platters, tea rituals, and phrases of thanks before meals.",
                "Food traditions reflect local climate, agriculture, and beliefs about generosity and community.",
                Arrays.asList(
                        "Communal dining strengthens trust and equality around the table.",
                        "Regional staple grains—rice, teff, wheat, maize—shape distinct breads and cooking vessels.",
                        "Gratitude phrases before meals remind diners of the farmers, cooks, and nature involved."
                ),
                Arrays.asList(
                        "Itadakimasu (Japan): Spoken before meals to thank cooks, farmers, and ingredients.",
                        "Injera (Ethiopia & Eritrea): Spongy teff flatbread serving as both plate and utensil for shared stews.",
                        "Thali (India): A balanced round platter combining sweet, sour, salty, and spiced regional dishes."
                ),
                "North African tagines use a conical clay lid that traps steam so stews stay tender with very little water.",
                Arrays.asList(2L, 7L),
                "Sharing a meal is one of the most universal ways cultures express welcome and belonging.",
                4, "Beginner"));

        lessons.add(new LearnLesson(
                4, 9, "Clothing and Fashion", "clothing",
                "Stories Woven in Traditional Attire", "Textiles",
                "Discover how Saris, Kimonos, Kente Cloth, and Hanbok express identity and artistry.",
                "Traditional garments carry centuries of weaving knowledge, seasonal symbolism, and community pride.",
                Arrays.asList(
                        "Colors, motifs, and weaves often indicate region, season, or ceremonial milestones.",
                        "Unstitched and draped garments rely on precise folding and sashes rather than heavy tailoring.",
                        "Handloom traditions support rural artisans and preserve natural dyeing techniques."
                ),
                Arrays.asList(
                        "Kente Cloth (Ghana): Handwoven silk-cotton strips where each pattern encodes a proverb.",
                        "Kimono (Japan): T-shaped robe secured with an obi sash and decorated with seasonal motifs.",
                        "Hanbok (Korea): Features a curved jacket (jeogori) paired with flowing lines and natural dyes."
                ),
                "In Guatemala, a Maya woman's handwoven huipil features patterns that identify her specific home village.",
                Arrays.asList(5L, 1L),
                "Traditional clothing is wearable heritage—each weave and pattern tells a story.",
                5, "Intermediate"));

        lessons.add(new LearnLesson(
                5, 10, "Art and Architecture", "european",
                "Craftsmanship, Tiles & Mindful Beauty", "Creative Legacy",
                "Learn about Kintsugi, Portuguese Azulejos, Moroccan Zellige, and Madhubani painting.",
                "Art and architecture turn everyday materials—clay, stone, wood, and natural dyes—into lasting cultural expressions.",
                Arrays.asList(
                        "Many traditional crafts emphasize harmony with natural materials and local climate.",
                        "Geometric patterns often reflect mathematical precision alongside spiritual symbolism.",
                        "Repairing and reusing objects can itself become a celebrated art form."
                ),
                Arrays.asList(
                        "Kintsugi (Japan): Mends broken pottery with gold lacquer, honoring its history.",
                        "Zellige (Morocco): Hand-chiseled glazed terracotta tiles fitted into geometric courtyard stars.",
                        "Madhubani (Bihar, India): Folk painting created with twigs, brushes, and natural pigments."
                ),
                "Indonesian Batik artisans draw molten beeswax resist lines using a spouted copper pen called a canting.",
                Arrays.asList(1L, 4L),
                "Great craftsmanship turns patience, local materials, and care into timeless beauty.",
                5, "Intermediate"));

        lessons.add(new LearnLesson(
                6, 4, "Music and Dance", "african",
                "Rhythms, Storytelling & Movement", "Global",
                "Explore the West African Djembe, Portuguese Fado, and New Orleans Jazz.",
                "Music and dance capture emotion, history, and celebration in ways words alone cannot.",
                Arrays.asList(
                        "Percussion instruments often serve as both musical accompaniment and community communication.",
                        "Traditional songs preserve emotional memory and local dialects across generations.",
                        "Cross-cultural encounters frequently give birth to vibrant new musical genres."
                ),
                Arrays.asList(
                        "Djembe (West Africa): Goblet-shaped hand drum central to Mande rhythm and dance.",
                        "Fado (Portugal): Expressive vocal tradition accompanied by the 12-string Portuguese guitar.",
                        "Jazz (New Orleans, USA): Born from African American communities blending blues, ragtime, and improvisation."
                ),
                "Portuguese Fado is deeply tied to the word 'saudade'—a poetic feeling of bittersweet longing.",
                Arrays.asList(1L, 7L),
                "Every musical tradition carries the heartbeat and lived experience of its community.",
                4, "Beginner"));

        lessons.add(new LearnLesson(
                7, 1, "Customs and Traditions", "indian",
                "Everyday Etiquette & Guiding Values", "Cross-Cultural",
                "Understand Namaste, Ubuntu, Hygge, Fika, and respectful daily greetings.",
                "Small daily habits—how we greet, host, pause, and listen—reveal what a culture values most.",
                Arrays.asList(
                        "Greetings often express philosophical ideas about dignity, peace, and presence.",
                        "Hospitality rituals treat the arrival of a guest as an honor rather than an inconvenience.",
                        "Many societies build intentional daily pauses for rest and conversation."
                ),
                Arrays.asList(
                        "Ubuntu (Southern Africa): 'I am because we are'—emphasizing shared humanity.",
                        "Fika (Sweden) & Hygge (Denmark): Everyday rituals of slowing down and connecting warmly.",
                        "Atithi Devo Bhava (India) & Philoxenia (Greece): Honoring guests with generous warmth."
                ),
                "In Zulu, the greeting 'Sawubona' ('We see you') is answered with 'Ngikhona' ('I am here').",
                Arrays.asList(2L, 3L),
                "Understanding everyday customs helps us greet every culture with curiosity and respect.",
                5, "Beginner"));

        return lessons;
    }

    public static List<DailyFact> getDailyFacts() {
        List<DailyFact> facts = new ArrayList<>();
        facts.add(new DailyFact("The Art of Kintsugi", "Japan",
                "Broken pottery is repaired with gold lacquer, honoring repair and history instead of hiding flaws."));
        facts.add(new DailyFact("Rangoli Doorways", "India",
                "Colorful rice-flour or petal patterns drawn at home entrances welcome guests and good fortune."));
        facts.add(new DailyFact("The Ritual of Fika", "Sweden",
                "A cherished daily pause to share coffee, pastries, and unhurried conversation with colleagues or friends."));
        facts.add(new DailyFact("Mint Tea Hospitality", "Morocco",
                "Pouring mint tea from high above creates a fragrant foam and signals warmth toward every visitor."));
        facts.add(new DailyFact("Kente Cloth Proverbs", "Ghana",
                "Every color and woven pattern in traditional Kente cloth encodes a distinct proverb or historical story."));
        return facts;
    }

    public static DailyFact getDailyFactOfTheDay() {
        List<DailyFact> facts = getDailyFacts();
        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        return facts.get(Math.abs(dayOfYear) % facts.size());
    }
}
