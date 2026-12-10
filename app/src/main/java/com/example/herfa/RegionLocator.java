package com.example.herfa;

/**
 * Finds which of the five regions a location belongs to by looking for the nearest
 * Saudi city. It needs no internet, so it fits the offline app. (Used with Lab 12.)
 */
public class RegionLocator {

    // Latitude and longitude of the main cities in each region.
    private static final double[][] CITY_POINTS = {
            // الشرقية
            {26.43, 50.10}, {26.28, 50.21}, {25.38, 49.59}, {27.01, 49.66}, {28.43, 45.96},
            // الوسطى
            {24.71, 46.68}, {26.33, 43.97}, {24.15, 47.30}, {25.90, 45.35}, {20.46, 44.80},
            // الغربية
            {21.49, 39.19}, {21.39, 39.86}, {24.47, 39.61}, {21.27, 40.42}, {24.09, 38.06},
            // الجنوبية
            {18.22, 42.51}, {18.30, 42.73}, {16.89, 42.55}, {17.49, 44.13}, {20.01, 41.47},
            // الشمالية
            {28.38, 36.57}, {27.52, 41.69}, {29.97, 40.21}, {30.98, 41.04}, {31.33, 37.34}
    };

    // The region of each city above, in the same order.
    private static final int[] CITY_REGIONS = {
            R.string.region_east, R.string.region_east, R.string.region_east,
            R.string.region_east, R.string.region_east,
            R.string.region_central, R.string.region_central, R.string.region_central,
            R.string.region_central, R.string.region_central,
            R.string.region_west, R.string.region_west, R.string.region_west,
            R.string.region_west, R.string.region_west,
            R.string.region_south, R.string.region_south, R.string.region_south,
            R.string.region_south, R.string.region_south,
            R.string.region_north, R.string.region_north, R.string.region_north,
            R.string.region_north, R.string.region_north
    };

    /** Returns the region's string id, or 0 if the location is outside Saudi Arabia. */
    static int regionFor(double latitude, double longitude) {
        if (latitude < 16 || latitude > 32.5 || longitude < 34.5 || longitude > 55.7) {
            return 0;
        }
        int nearest = 0;
        double nearestDistance = Double.MAX_VALUE;
        for (int i = 0; i < CITY_POINTS.length; i++) {
            double dLat = latitude - CITY_POINTS[i][0];
            double dLng = longitude - CITY_POINTS[i][1];
            double distance = dLat * dLat + dLng * dLng;
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = i;
            }
        }
        return CITY_REGIONS[nearest];
    }
}