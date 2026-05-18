package cn.edu.scnu.platform.biz.service.impl;

import java.nio.file.Files;
import java.nio.file.Path;

import cn.edu.scnu.platform.biz.manager.UploadManager;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.enums.UploadTypeEnum;
import cn.edu.scnu.platform.biz.model.vo.UploadImageVO;
import cn.edu.scnu.platform.biz.service.UploadService;
import cn.edu.scnu.platform.biz.support.AuthContextHolder;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.config.properties.UploadProperties;
import cn.edu.scnu.platform.common.constant.UploadConstants;
import cn.edu.scnu.platform.common.exception.BusinessException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class UploadServiceImpl implements UploadService {

    private final UploadManager uploadManager;
    private final UploadProperties uploadProperties;

    public UploadServiceImpl(UploadManager uploadManager, UploadProperties uploadProperties) {
        this.uploadManager = uploadManager;
        this.uploadProperties = uploadProperties;
    }

    @Override
    public UploadImageVO uploadImage(MultipartFile multipartFile, String type) {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        validateFile(multipartFile);
        UploadTypeEnum uploadTypeEnum = UploadTypeEnum.fromCode(type);
        if (uploadTypeEnum == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        String url = uploadManager.store(currentUserInfoDTO, uploadTypeEnum, multipartFile);
        return new UploadImageVO(url);
    }

    @Override
    public ResponseEntity<Resource> loadAsResponse(String storageKey) {
        String normalizedStorageKey = normalizeStorageKey(storageKey);
        Path path = Path.of(uploadProperties.getLocalDirectory(), normalizedStorageKey);
        if (!Files.exists(path)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        return ResponseEntity.ok(new FileSystemResource(path));
    }

    private void validateFile(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        String contentType = multipartFile.getContentType();
        if (contentType == null || !UploadConstants.SUPPORTED_IMAGE_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessException(ResultCode.FILE_TYPE_UNSUPPORTED);
        }
        Long maxFileSize = uploadProperties.getMaxFileSize();
        if (maxFileSize != null && multipartFile.getSize() > maxFileSize) {
            throw new BusinessException(ResultCode.FILE_SIZE_EXCEEDED);
        }
    }

    private String normalizeStorageKey(String storageKey) {
        if (storageKey == null) {
            return "";
        }
        String normalized = storageKey.startsWith(UploadConstants.PATH_SEPARATOR)
                ? storageKey.substring(1)
                : storageKey;
        String mediaPrefix = UploadConstants.MEDIA_ACCESS_PATH.startsWith(UploadConstants.PATH_SEPARATOR)
                ? UploadConstants.MEDIA_ACCESS_PATH.substring(1)
                : UploadConstants.MEDIA_ACCESS_PATH;
        if (normalized.startsWith(mediaPrefix + UploadConstants.PATH_SEPARATOR)) {
            normalized = normalized.substring(mediaPrefix.length() + 1);
        }
        return normalized.replace(UploadConstants.PARENT_PATH_TOKEN, "");
    }
}
