package cn.edu.scnu.platform.biz.service.impl;

import cn.edu.scnu.platform.biz.dao.UploadFileDao;
import cn.edu.scnu.platform.biz.manager.UploadManager;
import cn.edu.scnu.platform.biz.model.dataobject.UploadFileDO;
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
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 上传服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class UploadServiceImpl implements UploadService {

    private static final byte[] PNG_SIGNATURE = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] JPEG_SIGNATURE = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] GIF87A_SIGNATURE = new byte[] {0x47, 0x49, 0x46, 0x38, 0x37, 0x61};
    private static final byte[] GIF89A_SIGNATURE = new byte[] {0x47, 0x49, 0x46, 0x38, 0x39, 0x61};
    private static final byte[] WEBP_RIFF_SIGNATURE = new byte[] {0x52, 0x49, 0x46, 0x46};
    private static final byte[] WEBP_SIGNATURE = new byte[] {0x57, 0x45, 0x42, 0x50};

    private final UploadManager uploadManager;
    private final UploadFileDao uploadFileDao;
    private final UploadProperties uploadProperties;

    public UploadServiceImpl(UploadManager uploadManager, UploadFileDao uploadFileDao, UploadProperties uploadProperties) {
        this.uploadManager = uploadManager;
        this.uploadFileDao = uploadFileDao;
        this.uploadProperties = uploadProperties;
    }

    @Override
    public UploadImageVO uploadImage(MultipartFile multipartFile, String type) {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        validateFile(multipartFile);
        UploadTypeEnum uploadTypeEnum = resolveUploadType(type);
        String url = uploadManager.store(currentUserInfoDTO, uploadTypeEnum, multipartFile);
        return new UploadImageVO(url);
    }

    @Override
    public List<String> storeImages(CurrentUserInfoDTO currentUserInfoDTO, UploadTypeEnum uploadTypeEnum,
            List<MultipartFile> multipartFiles) {
        if (multipartFiles == null) {
            return List.of();
        }
        List<String> urls = new ArrayList<>();
        try {
            for (MultipartFile multipartFile : multipartFiles) {
                validateFile(multipartFile);
                urls.add(uploadManager.store(currentUserInfoDTO, uploadTypeEnum, multipartFile));
            }
        } catch (RuntimeException exception) {
            cleanupStoredImages(urls);
            throw exception;
        }
        return urls;
    }

    @Override
    public void cleanupStoredImages(List<String> urls) {
        if (urls == null) {
            return;
        }
        for (String url : urls) {
            String storageKey = normalizeStorageKey(url);
            if (!StringUtils.hasText(storageKey)) {
                continue;
            }
            try {
                uploadFileDao.deleteByStorageKey(storageKey);
                Files.deleteIfExists(Path.of(uploadProperties.getLocalDirectory(), storageKey));
            } catch (IOException exception) {
                // best-effort cleanup
            }
        }
    }

    @Override
    public ResponseEntity<Resource> loadAsResponse(String storageKey) {
        String normalizedStorageKey = normalizeStorageKey(storageKey);
        UploadFileDO uploadFileDO = uploadFileDao.findByStorageKey(normalizedStorageKey);
        if (uploadFileDO == null || !UploadConstants.UPLOAD_STATUS_ACTIVE.equals(uploadFileDO.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        Path path = Path.of(uploadProperties.getLocalDirectory(), uploadFileDO.getStorageKey());
        if (!Files.exists(path)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        return ResponseEntity.ok(new FileSystemResource(path));
    }

    private UploadTypeEnum resolveUploadType(String type) {
        if (!StringUtils.hasText(type)) {
            return UploadTypeEnum.POST;
        }
        UploadTypeEnum uploadTypeEnum = UploadTypeEnum.fromCode(type);
        if (uploadTypeEnum == null) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "type:unsupported upload type");
        }
        return uploadTypeEnum;
    }

    private void validateFile(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        Long maxFileSize = uploadProperties.getMaxFileSize();
        if (maxFileSize != null && multipartFile.getSize() > maxFileSize) {
            throw new BusinessException(ResultCode.FILE_SIZE_EXCEEDED);
        }
        String detectedContentType = detectContentType(multipartFile);
        if (detectedContentType == null
                || !UploadConstants.SUPPORTED_IMAGE_CONTENT_TYPES.contains(detectedContentType)) {
            throw new BusinessException(ResultCode.FILE_TYPE_UNSUPPORTED);
        }
    }

    private String detectContentType(MultipartFile multipartFile) {
        try (InputStream inputStream = multipartFile.getInputStream()) {
            byte[] headerBytes = inputStream.readNBytes(UploadConstants.IMAGE_HEADER_BYTES);
            if (startsWith(headerBytes, PNG_SIGNATURE)) {
                return "image/png";
            }
            if (startsWith(headerBytes, JPEG_SIGNATURE)) {
                return "image/jpeg";
            }
            if (startsWith(headerBytes, GIF87A_SIGNATURE) || startsWith(headerBytes, GIF89A_SIGNATURE)) {
                return "image/gif";
            }
            if (startsWith(headerBytes, WEBP_RIFF_SIGNATURE)
                    && headerBytes.length >= UploadConstants.WEBP_SIGNATURE_END
                    && startsWith(slice(headerBytes, UploadConstants.WEBP_SIGNATURE_OFFSET,
                    UploadConstants.WEBP_SIGNATURE_END), WEBP_SIGNATURE)) {
                return "image/webp";
            }
            return null;
        } catch (IOException exception) {
            return null;
        }
    }

    private boolean startsWith(byte[] source, byte[] prefix) {
        if (source == null || prefix == null || source.length < prefix.length) {
            return false;
        }
        for (int index = 0; index < prefix.length; index++) {
            if (source[index] != prefix[index]) {
                return false;
            }
        }
        return true;
    }

    private byte[] slice(byte[] source, int startInclusive, int endExclusive) {
        byte[] result = new byte[endExclusive - startInclusive];
        for (int index = startInclusive; index < endExclusive; index++) {
            result[index - startInclusive] = source[index];
        }
        return result;
    }

    private String normalizeStorageKey(String storageKey) {
        if (storageKey == null) {
            return "";
        }
        String normalized = storageKey;
        int mediaPathIndex = normalized.indexOf(UploadConstants.MEDIA_ACCESS_PATH);
        if (mediaPathIndex >= 0) {
            normalized = normalized.substring(mediaPathIndex);
        }
        normalized = normalized.startsWith(UploadConstants.PATH_SEPARATOR)
                ? normalized.substring(1)
                : normalized;
        String mediaPrefix = UploadConstants.MEDIA_ACCESS_PATH.startsWith(UploadConstants.PATH_SEPARATOR)
                ? UploadConstants.MEDIA_ACCESS_PATH.substring(1)
                : UploadConstants.MEDIA_ACCESS_PATH;
        if (normalized.startsWith(mediaPrefix + UploadConstants.PATH_SEPARATOR)) {
            normalized = normalized.substring(mediaPrefix.length() + 1);
        }
        return normalized.replace(UploadConstants.PARENT_PATH_TOKEN, "");
    }
}
