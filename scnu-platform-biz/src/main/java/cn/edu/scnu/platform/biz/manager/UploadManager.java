package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.enums.UploadTypeEnum;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传域管理器。
 *
 * @author Jesse Zen
 */
public interface UploadManager {

    /**
     * 存储上传文件并返回可访问 URL。
     *
     * @param currentUserInfoDTO 当前用户
     * @param uploadTypeEnum 上传类型
     * @param multipartFile 文件
     * @return 访问 URL
     */
    String store(CurrentUserInfoDTO currentUserInfoDTO, UploadTypeEnum uploadTypeEnum, MultipartFile multipartFile);
}
