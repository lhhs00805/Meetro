package com.meetro.tools;

/**
 * One store from the public data API (소상공인 상가정보).
 *
 * @param name       the store name, like "스타벅스 홍대점"
 * @param largeCode  the large business code, like "I2" (food)
 * @param middleCode the middle business code, like "I212" (non-alcoholic drinks)
 * @param smallCode  the small business code, like "I21201" (cafe)
 */
public record Store(String name, String largeCode, String middleCode, String smallCode) {
}