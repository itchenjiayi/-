package org.javaboy.vhr.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 员工实体，对应数据库 hr 表。
 *
 * <p>它同时实现了两个接口，各有各的用处：
 * <ul>
 *   <li>{@code UserDetails}
 *       —— Spring Security 的"用户"契约。实现了它，这个类就能被
 *       {@code loadUserByUsername()} 直接返回给认证器（HrServiceImpl.java:28），
 *       并且 {@code getAuthorities()} 会被用来获取角色权限（见下方实现）。</li>
 *   <li>{@code Serializable}
 *       —— 保留该接口以兼容需要序列化的场景；JWT 无状态下不再把用户写进 HttpSession。</li>
 * </ul>
 *
 * <p>★ 这个对象是整条"登录→取用户"链路的主角：
 * <pre>
 *   登录时：查库得到 Hr → 被塞进 Authentication.principal → 签发 token 返回
 *   请求时：JwtAuthenticationFilter 验 token → 查库拿最新 Hr → 放进 SecurityContextHolder
 *          业务代码从 SecurityContextHolder 取出 Hr
 * </pre>
 */
public class Hr implements Serializable, UserDetails {

    private static final long serialVersionUID = 1L;

    /**
     * hrID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 住宅电话
     */
    private String telephone;

    /**
     * 联系地址
     */
    private String address;

    private Boolean enabled;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    private String userface;

    private String remark;

    /**
     * 因为我们使用了 MyBatisPLus，那么这里的 hr 就会和数据表中的 hr 表一一对应起来，当然 roles 字段也会对应，但是实际上数据表中并没有该字段，所以这里添加注解表示表中无该字段
     */
    @TableField(exist = false)
    private List<Role> roles;

    public List<Role> getRoles() {
        return roles;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getUsername() {
        return username;
    }

    /**
     * 账户是否没有过期，如果账户过期，就会登录失败
     * @return
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }//是否过期

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }//是否锁定

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }//密码是否过期

    @Override
    public boolean isEnabled() {
        return enabled;
    }//是否启用

    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 用户的角色/权限
     * @return
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(r->new SimpleGrantedAuthority(r.getName())).collect(Collectors.toList());
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserface() {
        return userface;
    }

    public void setUserface(String userface) {
        this.userface = userface;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "Hr{" +
            "id = " + id +
            ", name = " + name +
            ", phone = " + phone +
            ", telephone = " + telephone +
            ", address = " + address +
            ", enabled = " + enabled +
            ", username = " + username +
            ", password = " + password +
            ", userface = " + userface +
            ", remark = " + remark +
        "}";
    }
}
