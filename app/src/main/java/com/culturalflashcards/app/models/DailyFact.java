package com.culturalflashcards.app.models;

/**
 * Represents a short daily cultural insight displayed on the Home screen.
 */
public class DailyFact {

    private final String title;
    private final String region;
    private final String fact;

    public DailyFact(String title, String region, String fact) {
        this.title = title;
        this.region = region;
        this.fact = fact;
    }

    public String getTitle() {
        return title;
    }

    public String getRegion() {
        return region;
    }

    public String getFact() {
        return fact;
    }
}
