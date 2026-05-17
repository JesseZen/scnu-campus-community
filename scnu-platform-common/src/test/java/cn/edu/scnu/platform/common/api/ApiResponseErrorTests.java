package cn.edu.scnu.platform.common.api;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ApiResponseErrorTests {

    @Test
    void failureResponseShouldExposeStructuredErrorFields() {
        ApiResponse<Void> response = ApiResponse.failure(ResultCode.ACCOUNT_NOT_FOUND, null, "账号不存在");

        Assertions.assertEquals(401, response.getCode());
        Assertions.assertEquals("登录失败", response.getMessage());
        Assertions.assertEquals(401, response.getHttpStatus());
        Assertions.assertEquals("A0201", response.getErrorCode());
        Assertions.assertEquals("账号不存在", response.getErrorMessage());
        Assertions.assertEquals("账号不存在", response.getUserTip());
        Assertions.assertNull(response.getData());
    }

    @Test
    void authResultCodesShouldExposeProjectLocalBusinessCodes() {
        Assertions.assertEquals("A0301", ResultCode.UNAUTHORIZED.getErrorCode());
        Assertions.assertEquals("00000", ResultCode.SUCCESS.getErrorCode());
    }

    @Test
    void uploadResultCodesShouldExposeStructuredClientErrors() {
        Assertions.assertEquals("A0701", ResultCode.FILE_TYPE_UNSUPPORTED.getErrorCode());
        Assertions.assertEquals("A0702", ResultCode.FILE_SIZE_EXCEEDED.getErrorCode());
        Assertions.assertEquals(500, ResultCode.UPLOAD_STORAGE_FAILED.getHttpStatus());
    }
}
