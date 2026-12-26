package com.culturalflashcards.app.utilities;

import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.models.DailyFact;
import com.culturalflashcards.app.models.Flashcard;
import com.culturalflashcards.app.models.LearnLesson;

import java.util.ArrayList;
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
        lessons.add(new LearnLesson(1, 1, "Hospitality & Greetings in India", "South Asia",
                "Understand Namaste, Atithi Devo Bhava, and warm everyday welcomes.", 4, "Beginner"));
        lessons.add(new LearnLesson(2, 2, "Harmony & Etiquette in Japan", "East Asia",
                "Explore bowing, Wabi-sabi, and mindful daily interactions.", 5, "Beginner"));
        lessons.add(new LearnLesson(3, 7, "Seasons of Light & Remembrance", "World Heritage",
                "Compare Diwali, Hanami, and Día de Muertos traditions.", 6, "Intermediate"));
        lessons.add(new LearnLesson(4, 9, "Stories Woven in Cloth", "Textiles",
                "Discover the symbolism behind Sari weaves, Kimono, and Kente Cloth.", 5, "Intermediate"));
        lessons.add(new LearnLesson(5, 10, "Living Art & Craftsmanship", "Creative Legacy",
                "Learn how Kintsugi and Madhubani preserve cultural memory.", 5, "Intermediate"));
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
