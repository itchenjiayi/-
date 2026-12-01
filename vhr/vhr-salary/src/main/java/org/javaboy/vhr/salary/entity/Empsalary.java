package org.javaboy.vhr.salary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Empsalary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 员工 id，对应 empsalary.eid，关联 employee.id
     */
    private Integer eid;

    /**
     * 账套 id，对应 empsalary.sid，关联 salary.id
     */
    private Integer sid;

    /**
     * 工号：联表查询展示字段，不是 empsalary 表的列
     */
    @TableField(exist = false)
    private String workId;

    /**
     * 员工姓名：联表查询展示字段
     */
    @TableField(exist = false)
    private String name;

    /**
     * 邮箱：联表查询展示字段
     */
    @TableField(exist = false)
    private String email;

    /**
     * 电话：联表查询展示字段
     */
    @TableField(exist = false)
    private String phone;

    /**
     * 部门名称：联表查询展示字段
     */
    @TableField(exist = false)
    private String departmentName;

    /**
     * 职称名称：联表查询展示字段
     */
    @TableField(exist = false)
    private String jobLevelName;

    /**
     * 职位名称：联表查询展示字段
     */
    @TableField(exist = false)
    private String posName;

    /**
     * 账套名称：联表查询展示字段
     */
    @TableField(exist = false)
    private String salaryName;

    /**
     * 基本工资：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer basicSalary;

    /**
     * 奖金：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer bonus;

    /**
     * 午餐补贴：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer lunchSalary;

    /**
     * 交通补贴：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer trafficSalary;

    /**
     * 应发工资总额：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer allSalary;

    /**
     * 养老基数：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer pensionBase;

    /**
     * 养老比例：联表查询展示字段
     */
    @TableField(exist = false)
    private Float pensionPer;

    /**
     * 创建时间：联表查询展示字段
     */
    @TableField(exist = false)
    private LocalDateTime createDate;

    /**
     * 医疗基数：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer medicalBase;

    /**
     * 医疗比例：联表查询展示字段
     */
    @TableField(exist = false)
    private Float medicalPer;

    /**
     * 公积金基数：联表查询展示字段
     */
    @TableField(exist = false)
    private Integer accumulationFundBase;

    /**
     * 公积金比例：联表查询展示字段
     */
    @TableField(exist = false)
    private Float accumulationFundPer;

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

    public Integer getSid() {
        return sid;
    }

    public void setSid(Integer sid) {
        this.sid = sid;
    }

    public String getWorkId() {
        return workId;
    }

    public void setWorkId(String workId) {
        this.workId = workId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getJobLevelName() {
        return jobLevelName;
    }

    public void setJobLevelName(String jobLevelName) {
        this.jobLevelName = jobLevelName;
    }

    public String getPosName() {
        return posName;
    }

    public void setPosName(String posName) {
        this.posName = posName;
    }

    public String getSalaryName() {
        return salaryName;
    }

    public void setSalaryName(String salaryName) {
        this.salaryName = salaryName;
    }

    public Integer getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(Integer basicSalary) {
        this.basicSalary = basicSalary;
    }

    public Integer getBonus() {
        return bonus;
    }

    public void setBonus(Integer bonus) {
        this.bonus = bonus;
    }

    public Integer getLunchSalary() {
        return lunchSalary;
    }

    public void setLunchSalary(Integer lunchSalary) {
        this.lunchSalary = lunchSalary;
    }

    public Integer getTrafficSalary() {
        return trafficSalary;
    }

    public void setTrafficSalary(Integer trafficSalary) {
        this.trafficSalary = trafficSalary;
    }

    public Integer getAllSalary() {
        return allSalary;
    }

    public void setAllSalary(Integer allSalary) {
        this.allSalary = allSalary;
    }

    public Integer getPensionBase() {
        return pensionBase;
    }

    public void setPensionBase(Integer pensionBase) {
        this.pensionBase = pensionBase;
    }

    public Float getPensionPer() {
        return pensionPer;
    }

    public void setPensionPer(Float pensionPer) {
        this.pensionPer = pensionPer;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public Integer getMedicalBase() {
        return medicalBase;
    }

    public void setMedicalBase(Integer medicalBase) {
        this.medicalBase = medicalBase;
    }

    public Float getMedicalPer() {
        return medicalPer;
    }

    public void setMedicalPer(Float medicalPer) {
        this.medicalPer = medicalPer;
    }

    public Integer getAccumulationFundBase() {
        return accumulationFundBase;
    }

    public void setAccumulationFundBase(Integer accumulationFundBase) {
        this.accumulationFundBase = accumulationFundBase;
    }

    public Float getAccumulationFundPer() {
        return accumulationFundPer;
    }

    public void setAccumulationFundPer(Float accumulationFundPer) {
        this.accumulationFundPer = accumulationFundPer;
    }
}
