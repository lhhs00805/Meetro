package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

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
}