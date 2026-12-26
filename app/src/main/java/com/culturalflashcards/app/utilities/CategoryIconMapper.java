package com.culturalflashcards.app.utilities;

import androidx.annotation.DrawableRes;

import com.culturalflashcards.app.R;

/**
 * Maps category icon keys to vector illustration resources.
 */
public final class CategoryIconMapper {

    private CategoryIconMapper() {
        // Utility class
    }

    @DrawableRes
    public static int resolveIcon(String iconKey) {
        if (iconKey == null) {
            return R.drawable.ic_globe;
        }
        switch (iconKey) {
            case "indian":
                return R.drawable.ic_cat_indian;
            case "japanese":
                return R.drawable.ic_cat_japanese;
            case "chinese":
                return R.drawable.ic_cat_chinese;
            case "african":
                return R.drawable.ic_cat_african;
            case "european":
                return R.drawable.ic_cat_european;
            case "american":
                return R.drawable.ic_cat_american;
            case "festivals":
                return R.drawable.ic_cat_festivals;
            case "food":
                return R.drawable.ic_cat_food;
            case "clothing":
                return R.drawable.ic_cat_clothing;
            case "art":
                return R.drawable.ic_cat_art;
            default:
                return R.drawable.ic_globe;
        }
    }
}
