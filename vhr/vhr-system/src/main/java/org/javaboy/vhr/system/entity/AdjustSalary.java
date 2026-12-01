package org.javaboy.vhr.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 员工调薪记录，对应 adjustsalary 表。
 */
@TableName("adjustsalary")
public class AdjustSalary implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 员工 id，对应 adjustsalary.eid，关联 employee.id
     */
    private Integer eid;

    /**
     * 调薪日期，对应 adjustsalary.as_date
     */
    private LocalDate asDate;

    /**
     * 调前薪资，对应 adjustsalary.before_salary
     */
    private Integer beforeSalary;

    /**
     * 调后薪资，对应 adjustsalary.after_salary
     */
    private Integer afterSalary;

    /**
     * 调薪原因，对应 adjustsalary.reason
     */
    private String reason;

    /**
     * 备注，对应 adjustsalary.remark
     */
    private String remark;

    @TableField(exist = false)
    private String employeeName;

    @TableField(exist = false)
    private String workId;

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

    public LocalDate getAsDate() {
        return asDate;
    }

    public void setAsDate(LocalDate asDate) {
        this.asDate = asDate;
    }

    public Integer getBeforeSalary() {
        return beforeSalary;
    }

    public void setBeforeSalary(Integer beforeSalary) {
        this.beforeSalary = beforeSalary;
    }

    public Integer getAfterSalary() {
        return afterSalary;
    }

    public void setAfterSalary(Integer afterSalary) {
        this.afterSalary = afterSalary;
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
}
