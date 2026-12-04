package com.nep.shiori.file.mapper;

import java.time.OffsetDateTime;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nep.shiori.file.model.entity.FileObject;

/**
 * 文件资产数据访问接口
 */
@Mapper
public interface FileObjectMapper extends BaseMapper<FileObject> {

    /**
     * 批量将已超过上传有效期的文件记录更新为过期状态
     *
     * @param now   当前基准时间 (UTC)
     * @param limit 单次最大处理条数
     * @return 更新成功的记录数
     */
    int expireTimeoutUploads(
            @Param("now") OffsetDateTime now,
            @Param("limit") int limit);
}
