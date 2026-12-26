package com.culturalflashcards.app.models;

/**
 * Represents a cultural category or topic deck (e.g., Indian Culture, Festivals).
 */
public class CultureCategory {

    private long id;
    private String name;
    private String region;
    private String description;
    private String accentColorHex;
    private String iconKey;
    private int cardCount;
    private int masteredCount;

    public CultureCategory() {
    }

    public CultureCategory(long id, String name, String region, String description,
                           String accentColorHex, int cardCount, int masteredCount) {
        this(id, name, region, description, accentColorHex, "", cardCount, masteredCount);
    }

    public CultureCategory(long id, String name, String region, String description,
                           String accentColorHex, String iconKey,
                           int cardCount, int masteredCount) {
        this.id = id;
        this.name = name;
        this.region = region;
        this.description = description;
        this.accentColorHex = accentColorHex;
        this.iconKey = iconKey;
        this.cardCount = cardCount;
        this.masteredCount = masteredCount;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAccentColorHex() {
        return accentColorHex;
    }

    public void setAccentColorHex(String accentColorHex) {
        this.accentColorHex = accentColorHex;
    }

    public String getIconKey() {
        return iconKey;
    }

    public void setIconKey(String iconKey) {
        this.iconKey = iconKey;
    }

    public int getCardCount() {
        return cardCount;
    }

    public void setCardCount(int cardCount) {
        this.cardCount = cardCount;
    }

    public int getMasteredCount() {
        return masteredCount;
    }

    public void setMasteredCount(int masteredCount) {
        this.masteredCount = masteredCount;
    }

    public int getProgressPercent() {
        if (cardCount <= 0) {
            return 0;
        }
        return Math.min(100, Math.round((masteredCount * 100f) / cardCount));
    }
}
