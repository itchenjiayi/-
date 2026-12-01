package org.javaboy.vhr.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 员工调动记录，对应 employeeremove 表。
 */
@TableName("employeeremove")
public class EmployeeRemove implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 员工 id，对应 employeeremove.eid，关联 employee.id
     */
    private Integer eid;

    /**
     * 调动后部门 id，对应 employeeremove.after_dep_id，关联 department.id
     */
    private Integer afterDepId;

    /**
     * 调动后职称 id，对应 employeeremove.after_job_id，关联 joblevel.id
     */
    private Integer afterJobId;

    /**
     * 调动日期，对应 employeeremove.remove_date
     */
    private LocalDate removeDate;

    /**
     * 调动原因，对应 employeeremove.reason
     */
    private String reason;

    /**
     * 备注，对应 employeeremove.remark
     */
    private String remark;

    @TableField(exist = false)
    private String employeeName;

    @TableField(exist = false)
    private String workId;

    /**
     * 调动后部门名称，联表查询展示字段
     */
    @TableField(exist = false)
    private String afterDepName;

    /**
     * 调动后职称名称，联表查询展示字段
     */
    @TableField(exist = false)
    private String afterJobName;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getEid() {
        return eid;
    }

    public void setEid(Integer eid) {
        this.eid = eid;
    }

    public Integer getAfterDepId() {
        return afterDepId;
    }

    public void setAfterDepId(Integer afterDepId) {
        this.afterDepId = afterDepId;
    }

    public Integer getAfterJobId() {
        return afterJobId;
    }

    public void setAfterJobId(Integer afterJobId) {
        this.afterJobId = afterJobId;
    }

    public LocalDate getRemoveDate() {
        return removeDate;
    }

    public void setRemoveDate(LocalDate removeDate) {
        this.removeDate = removeDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getWorkId() {
        return workId;
    }

    public void setWorkId(String workId) {
        this.workId = workId;
    }

    public String getAfterDepName() {
        return afterDepName;
    }

    public void setAfterDepName(String afterDepName) {
        this.afterDepName = afterDepName;
    }

    public String getAfterJobName() {
        return afterJobName;
    }

    public void setAfterJobName(String afterJobName) {
        this.afterJobName = afterJobName;
    }
}
