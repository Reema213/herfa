package com.example.herfa;

import java.util.ArrayList;
import java.util.List;

// Handles craft search and region filtering.
public class CraftFilter {

    // Returns crafts matching the search text and region.
    public static List<Craft> apply(
            List<Craft> list,
            String searchText,
            String region) {

        List<Craft> results = new ArrayList<>();

        if (list == null) {
            return results;
        }

        searchText = searchText.trim();

        for (Craft craft : list) {

            boolean matchesName =
                    craft.getCraftName().contains(searchText);

            boolean matchesRegion =
                    region.equals("الكل") ||
                            craft.getRegion().equals(region);

            if (matchesName && matchesRegion) {
                results.add(craft);
            }
        }

        return results;
    }
}