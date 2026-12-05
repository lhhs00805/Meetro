package com.meetro.tools;

import java.util.List;

/**
 * Counts stores for each purpose with the rules we agreed on in #20.
 * 
 * <p>Only food, cafe, karaoke, and study come from the store data.
 * Movie and walk come from other tools (#34, #36).
 */
public class StoreCounter {

    /** How many stores in the list match the purpose ("food", "cafe", "karaoke", or "study") */
    public static int count(List<Store> stores, String purpose) {
        if (!List.of("food", "cafe", "karaoke", "study").contains(purpose)) {
            throw new IllegalArgumentException("Unknown purpose: " + purpose);
        }
        int count = 0;
        for (Store store : stores) {
            if (matches(store, purpose)) {
                count++;                
            }
        }
        return count;
    }

    /** Whether one store matches the purpose */
    private static boolean matches(Store store, String purpose) {
        if (purpose.equals("food")) {
            return isFood(store);
        } else if (purpose.equals("cafe")) {
            return isCafe(store);
        } else if (purpose.equals("karaoke")) {
            return isKaraoke(store);
        } else if (purpose.equals("study")) {
            return isStudy(store);
        } 
        throw new IllegalArgumentException("Unknown purpose: " + purpose);        
    }

    /** Food: I2, without bars (I211) and non-alcoholic drinks (I212). */
    private static boolean isFood(Store store) {
        return store.largeCode().equals("I2")
                && !store.middleCode().equals("I211")
                && !store.middleCode().equals("I212");
    }

    /** Cafe: I21201, without kids' cafés. */
    private static boolean isCafe(Store store) {
        return store.smallCode().equals("I21201")
                && !store.name().contains("키즈");
    }

    /** Karaoke: R10407. */
    private static boolean isKaraoke(Store store) {
        return store.smallCode().equals("R10407");
    }

    /** Study: R10202, study cafés only (not reading rooms). */
    private static boolean isStudy(Store store) {
        String name = store.name().replace(" ", "");
        return store.smallCode().equals("R10202")
                && name.contains("스터디카페");
    }
}
