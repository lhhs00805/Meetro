package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreCounterTest {

    /** A small fake list with stores that each rule should count or skip. */
    private static final List<Store> STORES = List.of(
            new Store("김밥천국", "I2", "I201", "I20101"),
            new Store("홍콩반점", "I2", "I202", "I20201"),
            new Store("맥주집", "I2", "I211", "I21101"),
            new Store("스타벅스", "I2", "I212", "I21201"),
            new Store("뽀로로 키즈카페", "I2", "I212", "I21201"),
            new Store("코인노래방", "R1", "R104", "R10407"),
            new Store("작심 스터디 카페", "R1", "R102", "R10202"),
            new Store("행복독서실", "R1", "R102", "R10202"));

    @Test
    void foodSkipsBarsAndDrinks() {
        assertEquals(2, StoreCounter.count(STORES, "food"));
    }

    @Test
    void cafeSkipsKidsCafes() {
        assertEquals(1, StoreCounter.count(STORES, "cafe"));
    }

    @Test
    void karaokeCountsKaraokeCode() {
        assertEquals(1, StoreCounter.count(STORES, "karaoke"));
    }

    @Test
    void studyCountsOnlyStudyCafes() {
        assertEquals(1, StoreCounter.count(STORES, "study"));
    }

    @Test
    void noStoresCountsZero() {
        assertEquals(0, StoreCounter.count(List.of(), "food"));
    }

    @Test
    void unknownPurposeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> StoreCounter.count(STORES, "caffe"));
    }
    
    @Test
    void unknownPurposeThrowsEvenWithNoStores() {
        assertThrows(IllegalArgumentException.class,
                () -> StoreCounter.count(List.of(), "caffe"));
    }
}