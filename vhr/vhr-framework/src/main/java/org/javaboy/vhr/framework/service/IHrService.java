package org.javaboy.vhr.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.Hr;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 */
public interface IHrService extends IService<Hr>, UserDetailsService {

    /** 操作员分页查询，带上各自已分配的角色 */
    RespPageBean getHrByPage(Integer page, Integer size, String name);

    /** 新增操作员 */
    RespBean addHr(Hr hr);

    /** 更新操作员（密码留空则不修改） */
    RespBean updateHr(Hr hr);

    /** 删除操作员（有关联操作日志时禁止删除） */
    RespBean deleteHr(Integer id);

    /** 查询操作员已分配的角色 id */
    List<Integer> getHrRoleIds(Integer hrid);

    /** 覆盖式更新操作员角色 */
    RespBean updateHrRoles(Integer hrid, List<Integer> rids);
}
