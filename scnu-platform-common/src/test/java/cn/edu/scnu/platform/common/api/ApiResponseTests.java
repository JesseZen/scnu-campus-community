package cn.edu.scnu.platform.common.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiResponseTests {

    @Test
    void successFactoryUsesSuccessCode() {
        ApiResponse<String> response = ApiResponse.success("ok");

        assertEquals(200, response.getCode());
        assertEquals("ok", response.getData());
    }
}
