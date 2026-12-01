package org.javaboy.vhr.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

public class Department implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 部门名称，对应 department.name
     */
    private String name;

    /**
     * 上级部门 id，对应 department.parentId
     */
    private Integer parentId;

    /**
     * 部门层级路径，对应 department.depPath
     */
    private String depPath;

    /**
     * 是否启用，对应 department.enabled
     */
    private Boolean enabled;

    /**
     * 是否为父部门，对应 department.isParent
     */
    private Boolean isParent;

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

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getDepPath() {
        return depPath;
    }

    public void setDepPath(String depPath) {
        this.depPath = depPath;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getIsParent() {
        return isParent;
    }

    public void setIsParent(Boolean isParent) {
        this.isParent = isParent;
    }

    @Override
    public String toString() {
        return "Department{" +
            "id = " + id +
            ", name = " + name +
            ", parentId = " + parentId +
            ", depPath = " + depPath +
            ", enabled = " + enabled +
            ", isParent = " + isParent +
        "}";
    }
}
