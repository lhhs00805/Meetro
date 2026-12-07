package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreApiTest {

    @Test
    void readsStoresAndTotal() throws IOException {
        String answer = """
                {"header": {"resultCode": "00", "resultMsg": "NORMAL SERVICE"},
                 "body": {"items": [
                   {"bizesNm": "스타벅스", "indsLclsCd": "I2", "indsMclsCd": "I212", "indsSclsCd": "I21201"},
                   {"bizesNm": "코인노래방", "indsLclsCd": "R1", "indsMclsCd": "R104", "indsSclsCd": "R10407"}
                 ], "totalCount": 1500}}
                """;
        StoreApi.Page page = StoreApi.parse(answer);
        assertEquals(List.of(
                new Store("스타벅스", "I2", "I212", "I21201"),
                new Store("코인노래방", "R1", "R104", "R10407")), page.stores());
        assertEquals(1500, page.totalCount());
    }

    @Test
    void noDataMeansZeroStores() throws IOException {
        StoreApi.Page page = StoreApi.parse(
                "{\"header\": {\"resultCode\": \"03\", \"resultMsg\": \"NODATA_ERROR\"}}");
        assertEquals(List.of(), page.stores());
        assertEquals(0, page.totalCount());
    }

    @Test
    void errorCodeThrows() {
        assertThrows(IOException.class, () -> StoreApi.parse(
                "{\"header\": {\"resultCode\": \"30\", \"resultMsg\": \"SERVICE_KEY_IS_NOT_REGISTERED_ERROR\"}}"));
    }

    @Test
    void notJsonThrows() {
        assertThrows(IOException.class, () -> StoreApi.parse(
                "<OpenAPI_ServiceResponse>error</OpenAPI_ServiceResponse>"));
    }

    // Pages for collect(): fake pages, so no key and no internet.

    private static final Store A = new Store("김밥천국", "I2", "I201", "I20101");
    private static final Store B = new Store("스타벅스", "I2", "I212", "I21201");
    private static final Store C = new Store("코인노래방", "R1", "R104", "R10407");

    @Test
    void collectsEveryPage() throws Exception {
        Map<Integer, StoreApi.Page> pages = Map.of(
                1, new StoreApi.Page(List.of(A, B), 3),
                2, new StoreApi.Page(List.of(C), 3));
        assertEquals(List.of(A, B, C), StoreApi.collect(pages::get));
    }

    @Test
    void noStoresOnTheFirstPageIsARealZero() throws Exception {
        Map<Integer, StoreApi.Page> pages = Map.of(1, new StoreApi.Page(List.of(), 0));
        assertEquals(List.of(), StoreApi.collect(pages::get));
    }

    @Test
    void noDataOnALaterPageThrows() {
        // Page 1 says 3 stores, but page 2 answers "03" (no data): parse() gives 0 stores, total 0.
        Map<Integer, StoreApi.Page> pages = Map.of(
                1, new StoreApi.Page(List.of(A, B), 3),
                2, new StoreApi.Page(List.of(), 0));
        assertThrows(IOException.class, () -> StoreApi.collect(pages::get));
    }

    @Test
    void emptyPageBeforeTheEndThrows() {
        Map<Integer, StoreApi.Page> pages = Map.of(
                1, new StoreApi.Page(List.of(A, B), 3),
                2, new StoreApi.Page(List.of(), 3));
        assertThrows(IOException.class, () -> StoreApi.collect(pages::get));
    }

    @Test
    void differentTotalCountThrows() {
        Map<Integer, StoreApi.Page> pages = Map.of(
                1, new StoreApi.Page(List.of(A, B), 3),
                2, new StoreApi.Page(List.of(C), 5));
        assertThrows(IOException.class, () -> StoreApi.collect(pages::get));
    }}