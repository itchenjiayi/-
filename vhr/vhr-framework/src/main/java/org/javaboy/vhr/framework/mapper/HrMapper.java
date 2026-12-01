package org.javaboy.vhr.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.javaboy.vhr.framework.entity.Hr;
import org.javaboy.vhr.framework.entity.Role;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 */
public interface HrMapper extends BaseMapper<Hr> {

    List<Role> getHrRolesByHrId(Integer hrid);

    /** 查询某个操作员已分配的角色 id */
    @Select("select rid from hr_role where hr_id = #{hrid}")
    List<Integer> getHrRoleIds(@Param("hrid") Integer hrid);

    /** 清空某个操作员的角色 */
    @Delete("delete from hr_role where hr_id = #{hrid}")
    int deleteHrRoles(@Param("hrid") Integer hrid);

    /** 给操作员分配一个角色 */
    @Insert("insert into hr_role(hr_id, rid) values(#{hrid}, #{rid})")
    int insertHrRole(@Param("hrid") Integer hrid, @Param("rid") Integer rid);

    /** 某个角色被多少个操作员使用（删除权限组前校验） */
    @Select("select count(*) from hr_role where rid = #{rid}")
    int countHrRoleByRoleId(@Param("rid") Integer rid);
}
