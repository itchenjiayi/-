package org.javaboy.vhr.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 员工培训记录，对应 employeetrain 表。
 */
@TableName("employeetrain")
public class EmployeeTrain implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 员工 id，对应 employeetrain.eid，关联 employee.id
     */
    private Integer eid;

    /**
     * 培训日期，对应 employeetrain.train_date
     */
    private LocalDate trainDate;

    /**
     * 培训内容，对应 employeetrain.train_content
     */
    private String trainContent;

    /**
     * 备注，对应 employeetrain.remark
     */
    private String remark;

    /**
     * 员工姓名，联表查询展示字段
     */
    @TableField(exist = false)
    private String employeeName;

    /**
     * 员工工号，联表查询展示字段
     */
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

    public LocalDate getTrainDate() {
        return trainDate;
    }

    public void setTrainDate(LocalDate trainDate) {
        this.trainDate = trainDate;
    }

    public String getTrainContent() {
        return trainContent;
    }

    public void setTrainContent(String trainContent) {
        this.trainContent = trainContent;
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
