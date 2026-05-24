package cn.edu.scnu.platform.biz.service;

import cn.edu.scnu.platform.biz.model.vo.UploadImageVO;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 上传服务。
 *
 * @author Jesse Zen
 */
public interface UploadService {

    /**
     * 上传图片。
     *
     * @param multipartFile 图片文件
     * @param type 上传类型
     * @return 上传结果
     */
    UploadImageVO uploadImage(MultipartFile multipartFile, String type);

    /**
     * 存储多张图片并返回 URL 列表。
     *
     * @param currentUserInfoDTO 当前用户
     * @param uploadTypeEnum 上传类型
     * @param multipartFiles 图片文件列表
     * @return 图片 URL 列表
     */
    List<String> storeImages(cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO currentUserInfoDTO,
            cn.edu.scnu.platform.biz.model.enums.UploadTypeEnum uploadTypeEnum, List<MultipartFile> multipartFiles);

    /**
     * best-effort 清理已存储图片。
     *
     * @param urls 已存储图片 URL
     */
    void cleanupStoredImages(List<String> urls);

    /**
     * 读取已上传文件。
     *
     * @param storageKey 存储键
     * @return 文件响应
     */
    ResponseEntity<Resource> loadAsResponse(String storageKey);
}
