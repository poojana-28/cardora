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
                        "In West Africa, Mande Griots preserve centuries of genealogy, poetry, and history through music and spoken word.",
                        "In Gujarat, India, 11th-century stepwells like Rani ki Vav served as both water sanctuaries and sculpted community spaces.",
                        "In the Andes, Inca record-keepers used knotted cords called Quipu to track censuses, harvests, and history."
                ),
                "Heritage lives in both physical landmarks and the voices of people who carry stories forward.",
                4, "Beginner"));

        lessons.add(new LearnLesson(
                2, 7, "Festivals and Celebrations", "festivals",
                "Seasons of Light, Renewal & Remembrance", "World Heritage",
                "Compare how communities celebrate light, springtime blossoms, water blessings, and ancestors.",
                "Festivals bring families and neighbors together to mark seasonal shifts, honor loved ones, and share hope for the year ahead.",
                Arrays.asList(
                        "Diwali in India and the diaspora lights homes with clay diyas to symbolize wisdom and light over darkness.",
                        "Día de Muertos in Mexico welcomes the memory of departed loved ones with marigold petals and family altars.",
                        "Songkran in Thailand celebrates New Year in mid-April with respectful water blessings for elders."
                ),
                "Across continents, shared light, flowers, and water symbolize renewal and gratitude.",
                5, "Beginner"));

        lessons.add(new LearnLesson(
                3, 8, "Traditional Food", "food",
                "Shared Tables & Culinary Gratitude", "Global Tables",
                "Explore communal platters, tea rituals, and phrases of thanks before meals.",
                "Food traditions reflect local climate, agriculture, and beliefs about generosity and community.",
                Arrays.asList(
                        "In Japan, saying 'Itadakimasu' before eating honors the cooks, farmers, and nature behind the meal.",
                        "In Ethiopia and Eritrea, spongy teff Injera serves as both plate and utensil for sharing stews together.",
                        "In India, a regional Thali balances sweet, sour, salty, and spiced dishes on a single platter."
                ),
                "Sharing a meal is one of the most universal ways cultures express welcome and belonging.",
                4, "Beginner"));

        lessons.add(new LearnLesson(
                4, 9, "Clothing and Fashion", "clothing",
                "Stories Woven in Traditional Attire", "Textiles",
                "Discover how Saris, Kimonos, Kente Cloth, and Hanbok express identity and artistry.",
                "Traditional garments carry centuries of weaving knowledge, seasonal symbolism, and community pride.",
                Arrays.asList(
                        "Ghanaian Kente cloth encodes specific proverbs and historical meanings in its colors and geometric patterns.",
                        "A Japanese Kimono is tailored with seasonal motifs and fastened with a woven sash called an obi.",
                        "Korean Hanbok pairs a curved jacket (jeogori) with a flowing skirt or trousers in natural-dyed hues."
                ),
                "Traditional clothing is wearable heritage—each weave and pattern tells a story.",
                5, "Intermediate"));

        lessons.add(new LearnLesson(
                5, 10, "Art and Architecture", "european",
                "Craftsmanship, Tiles & Mindful Beauty", "Creative Legacy",
                "Learn about Kintsugi, Portuguese Azulejos, Moroccan Zellige, and Madhubani painting.",
                "Art and architecture turn everyday materials—clay, stone, wood, and natural dyes—into lasting cultural expressions.",
                Arrays.asList(
                        "Japanese Kintsugi repairs broken pottery with gold lacquer, honoring its history rather than hiding cracks.",
                        "Moroccan Zellige fits hand-chiseled glazed terracotta pieces into intricate geometric courtyard patterns.",
                        "Madhubani folk art from Bihar, India uses natural pigments and fine geometric borders."
                ),
                "Great craftsmanship turns patience, local materials, and care into timeless beauty.",
                5, "Intermediate"));

        lessons.add(new LearnLesson(
                6, 4, "Music and Dance", "african",
                "Rhythms, Storytelling & Movement", "Global",
                "Explore the West African Djembe, Portuguese Fado, and New Orleans Jazz.",
                "Music and dance capture emotion, history, and celebration in ways words alone cannot.",
                Arrays.asList(
                        "The goblet-shaped Djembe drum from West Africa drives community dances and ceremonial storytelling.",
                        "Portuguese Fado pairs expressive vocals with the 12-string guitar to convey 'saudade' (deep longing).",
                        "Jazz emerged in early 20th-century New Orleans, uniting blues, ragtime, and improvisation."
                ),
                "Every musical tradition carries the heartbeat and lived experience of its community.",
                4, "Beginner"));

        lessons.add(new LearnLesson(
                7, 1, "Customs and Traditions", "indian",
                "Everyday Etiquette & Guiding Values", "Cross-Cultural",
                "Understand Namaste, Ubuntu, Hygge, Fika, and respectful daily greetings.",
                "Small daily habits—how we greet, host, pause, and listen—reveal what a culture values most.",
                Arrays.asList(
                        "Southern African Ubuntu ('I am because we are') centers compassion and shared responsibility.",
                        "Swedish Fika and Danish Hygge remind people to slow down and connect warmly with others.",
                        "Indian 'Atithi Devo Bhava' and Greek 'Philoxenia' elevate hospitality toward guests to a core virtue."
                ),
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
