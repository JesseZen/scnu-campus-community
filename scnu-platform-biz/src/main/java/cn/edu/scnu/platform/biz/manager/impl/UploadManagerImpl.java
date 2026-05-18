package cn.edu.scnu.platform.biz.manager.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import cn.edu.scnu.platform.biz.dao.UploadFileDao;
import cn.edu.scnu.platform.biz.manager.UploadManager;
import cn.edu.scnu.platform.biz.model.dataobject.UploadFileDO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.dto.UploadStoreDTO;
import cn.edu.scnu.platform.biz.model.enums.UploadTypeEnum;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.config.properties.UploadProperties;
import cn.edu.scnu.platform.common.constant.UploadConstants;
import cn.edu.scnu.platform.common.exception.BusinessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class UploadManagerImpl implements UploadManager {

    private final UploadFileDao uploadFileDao;
    private final UploadProperties uploadProperties;

    public UploadManagerImpl(UploadFileDao uploadFileDao, UploadProperties uploadProperties) {
        this.uploadFileDao = uploadFileDao;
        this.uploadProperties = uploadProperties;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String store(CurrentUserInfoDTO currentUserInfoDTO, UploadTypeEnum uploadTypeEnum,
            MultipartFile multipartFile) {
        if (currentUserInfoDTO == null || currentUserInfoDTO.getId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (uploadTypeEnum == null || multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID);
        }
        UploadStoreDTO uploadStoreDTO = buildUploadStoreDTO(currentUserInfoDTO, uploadTypeEnum, multipartFile);
        try {
            storeFile(multipartFile, uploadStoreDTO.getLocalPath());
            persistUploadFile(uploadStoreDTO);
        } catch (RuntimeException exception) {
            cleanupStoredFile(uploadStoreDTO.getLocalPath());
            throw new BusinessException(ResultCode.UPLOAD_STORAGE_FAILED, ResultCode.UPLOAD_STORAGE_FAILED.getErrorMessage());
        }
        return uploadStoreDTO.getPublicUrl();
    }

    private UploadStoreDTO buildUploadStoreDTO(CurrentUserInfoDTO currentUserInfoDTO, UploadTypeEnum uploadTypeEnum,
            MultipartFile multipartFile) {
        String originalFileName = sanitizeFileName(multipartFile.getOriginalFilename());
        String storageKey = buildStorageKey(uploadTypeEnum, originalFileName);
        String localPath = buildLocalPath(storageKey);
        String publicUrl = buildAccessUrl(storageKey);
        UploadStoreDTO uploadStoreDTO = new UploadStoreDTO();
        uploadStoreDTO.setUploaderId(currentUserInfoDTO.getId());
        uploadStoreDTO.setUploadType(uploadTypeEnum.getCode());
        uploadStoreDTO.setOriginalFileName(originalFileName);
        uploadStoreDTO.setContentType(multipartFile.getContentType());
        uploadStoreDTO.setFileSize(multipartFile.getSize());
        uploadStoreDTO.setStorageKey(storageKey);
        uploadStoreDTO.setPublicUrl(publicUrl);
        uploadStoreDTO.setLocalPath(localPath);
        uploadStoreDTO.setCreateTime(LocalDateTime.now());
        uploadStoreDTO.setUpdateTime(LocalDateTime.now());
        return uploadStoreDTO;
    }

    private void persistUploadFile(UploadStoreDTO uploadStoreDTO) {
        UploadFileDO uploadFileDO = new UploadFileDO();
        uploadFileDO.setUploaderId(uploadStoreDTO.getUploaderId());
        uploadFileDO.setUploadType(uploadStoreDTO.getUploadType());
        uploadFileDO.setOriginalFileName(uploadStoreDTO.getOriginalFileName());
        uploadFileDO.setContentType(uploadStoreDTO.getContentType());
        uploadFileDO.setFileSize(uploadStoreDTO.getFileSize());
        uploadFileDO.setStorageKey(uploadStoreDTO.getStorageKey());
        uploadFileDO.setPublicUrl(uploadStoreDTO.getPublicUrl());
        uploadFileDO.setStatus(UploadConstants.UPLOAD_STATUS_ACTIVE);
        uploadFileDO.setCreateTime(uploadStoreDTO.getCreateTime());
        uploadFileDO.setUpdateTime(uploadStoreDTO.getUpdateTime());
        uploadFileDao.insert(uploadFileDO);
    }

    private void storeFile(MultipartFile multipartFile, String localPath) {
        try {
            Path targetPath = Path.of(localPath);
            Files.createDirectories(targetPath.getParent());
            Files.copy(multipartFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.UPLOAD_STORAGE_FAILED, ResultCode.UPLOAD_STORAGE_FAILED.getErrorMessage());
        }
    }

    private void cleanupStoredFile(String localPath) {
        try {
            Path targetPath = Path.of(localPath);
            Files.deleteIfExists(targetPath);
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.UPLOAD_STORAGE_FAILED, ResultCode.UPLOAD_STORAGE_FAILED.getErrorMessage());
        }
    }

    public String buildAccessUrl(String storageKey) {
        return normalizeBaseUrl(uploadProperties.getPublicBaseUrl()) + UploadConstants.MEDIA_ACCESS_PATH + "/"
                + storageKey;
    }

    private String buildLocalPath(String storageKey) {
        return Path.of(uploadProperties.getLocalDirectory(), storageKey).toString();
    }

    private String buildStorageKey(UploadTypeEnum uploadTypeEnum, String originalFileName) {
        LocalDate currentDate = LocalDate.now();
        return uploadTypeEnum.getCode() + UploadConstants.PATH_SEPARATOR + currentDate.getYear()
                + UploadConstants.PATH_SEPARATOR
                + String.format("%02d", currentDate.getMonthValue()) + UploadConstants.PATH_SEPARATOR
                + String.format("%02d", currentDate.getDayOfMonth()) + UploadConstants.PATH_SEPARATOR
                + UUID.randomUUID().toString().replace("-", "") + "-" + originalFileName;
    }

    private String sanitizeFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return UploadConstants.DEFAULT_UPLOAD_FILE_NAME;
        }
        return Path.of(originalFilename).getFileName().toString()
                .replace(UploadConstants.PARENT_PATH_TOKEN, "");
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl.endsWith(UploadConstants.PATH_SEPARATOR)) {
            return baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }
}
