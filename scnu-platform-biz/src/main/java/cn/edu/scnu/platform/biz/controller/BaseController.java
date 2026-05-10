package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.common.api.ApiResponse;

/**
 * 控制器基础能力封装。
 *
 * @author Jesse Zen
 */
public abstract class BaseController {

    protected <T> ApiResponse<T> success(T data) {
        return ApiResponse.success(data);
    }
}
