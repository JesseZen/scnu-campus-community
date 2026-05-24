package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.UploadFileDO;
import org.apache.ibatis.annotations.Param;

/**
 * 上传文件数据访问接口。
 *
 * @author Jesse Zen
 */
public interface UploadFileDao {

    /**
     * 新增上传文件记录。
     *
     * @param uploadFileDO 上传文件记录
     * @return 影响行数
     */
    Integer insert(UploadFileDO uploadFileDO);

    /**
     * 按主键查询上传文件记录。
     *
     * @param id 主键
     * @return 上传文件记录
     */
    UploadFileDO findById(@Param("id") Long id);

    /**
     * 按存储键查询上传文件记录。
     *
     * @param storageKey 存储键
     * @return 上传文件记录
     */
    UploadFileDO findByStorageKey(@Param("storageKey") String storageKey);

    /**
     * 按存储键删除上传文件记录。
     *
     * @param storageKey 存储键
     * @return 影响行数
     */
    Integer deleteByStorageKey(@Param("storageKey") String storageKey);
}
