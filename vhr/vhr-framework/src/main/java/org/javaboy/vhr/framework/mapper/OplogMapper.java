package org.javaboy.vhr.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.javaboy.vhr.framework.entity.Oplog;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 */
public interface OplogMapper extends BaseMapper<Oplog> {

    /** 分页查询操作日志，联表带出操作员姓名 */
    IPage<Oplog> getOplogByPage(Page<Oplog> page, @Param("operate") String operate);

    /** 某个操作员名下的日志条数（删除操作员前校验） */
    @Select("select count(*) from oplog where hr_id = #{hrId}")
    int countOplogByHrId(@Param("hrId") Integer hrId);
}
