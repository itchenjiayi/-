package org.javaboy.vhr.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * <p>
 * 
 * </p>
 *
 */
public class Employeeec implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 员工 id，对应 employeeec.eid，关联 employee.id
     */
    private Integer eid;

    /**
     * 奖惩日期，对应 employeeec.ecDate
     */
    private LocalDate ecDate;

    /**
     * 奖惩原因，对应 employeeec.ecReason
     */
    private String ecReason;

    /**
     * 奖惩分数，对应 employeeec.ecPoint
     */
    private Integer ecPoint;

    /**
     * 奖惩类型，对应 employeeec.ecType，0：奖励，1：惩罚
     */
    private Integer ecType;

    /**
     * 备注，对应 employeeec.remark
     */
    private String remark;

    /**
     * 员工姓名，联表查询展示用，employeeec 表中不存在该列
     */
    @TableField(exist = false)
    private String employeeName;

    /**
     * 员工工号，联表查询展示用，employeeec 表中不存在该列
     */
    @TableField(exist = false)
    private String workId;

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

    public LocalDate getEcDate() {
        return ecDate;
    }

    public void setEcDate(LocalDate ecDate) {
        this.ecDate = ecDate;
    }

    public String getEcReason() {
        return ecReason;
    }

    public void setEcReason(String ecReason) {
        this.ecReason = ecReason;
    }

    public Integer getEcPoint() {
        return ecPoint;
    }

    public void setEcPoint(Integer ecPoint) {
        this.ecPoint = ecPoint;
    }

    public Integer getEcType() {
        return ecType;
    }

    public void setEcType(Integer ecType) {
        this.ecType = ecType;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "Employeeec{" +
            "id = " + id +
            ", eid = " + eid +
            ", ecDate = " + ecDate +
            ", ecReason = " + ecReason +
            ", ecPoint = " + ecPoint +
            ", ecType = " + ecType +
            ", remark = " + remark +
        "}";
    }
}
