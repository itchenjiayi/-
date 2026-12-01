package org.javaboy.vhr.framework.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜单-角色关联表 menu_role 的操作。
 * 该表没有独立实体，直接用注解写 SQL 更简洁。
 */
public interface MenuRoleMapper {

    /** 查询某个角色已分配的菜单 id */
    @Select("select mid from menu_role where rid = #{rid}")
    List<Integer> getMenuIdsByRoleId(@Param("rid") Integer rid);

    /** 清空某个角色的菜单分配 */
    @Delete("delete from menu_role where rid = #{rid}")
    int deleteByRoleId(@Param("rid") Integer rid);

    /** 给角色分配一个菜单 */
    @Insert("insert into menu_role(mid, rid) values(#{mid}, #{rid})")
    int insertMenuRole(@Param("mid") Integer mid, @Param("rid") Integer rid);
}
