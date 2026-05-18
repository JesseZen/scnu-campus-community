package cn.edu.scnu.platform.common.constant;

import java.util.Set;

/**
 * 上传模块常量定义。
 *
 * @author Jesse Zen
 */
public final class UploadConstants {

    public static final String STORAGE_MODE_LOCAL = "local";
    public static final String MEDIA_ACCESS_PATH = "/api/uploads";
    public static final String UPLOAD_STATUS_ACTIVE = "active";
    public static final String PATH_SEPARATOR = "/";
    public static final String PARENT_PATH_TOKEN = "..";
    public static final String DEFAULT_UPLOAD_FILE_NAME = "upload.bin";
    public static final int IMAGE_HEADER_BYTES = 16;
    public static final int WEBP_SIGNATURE_OFFSET = 8;
    public static final int WEBP_SIGNATURE_END = 12;
    public static final Set<String> SUPPORTED_IMAGE_CONTENT_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/jpg",
            "image/gif",
            "image/webp");

    private UploadConstants() {
    }
}
