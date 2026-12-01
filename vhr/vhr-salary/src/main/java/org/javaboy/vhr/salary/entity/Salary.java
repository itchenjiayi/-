package org.javaboy.vhr.salary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Salary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 基本工资，对应 salary.basicSalary
     */
    private Integer basicSalary;

    /**
     * 奖金，对应 salary.bonus
     */
    private Integer bonus;

    /**
     * 午餐补贴，对应 salary.lunchSalary
     */
    private Integer lunchSalary;

    /**
     * 交通补贴，对应 salary.trafficSalary
     */
    private Integer trafficSalary;

    /**
     * 应发工资总额，对应 salary.allSalary
     */
    private Integer allSalary;

    /**
     * 养老基数，对应 salary.pensionBase
     */
    private Integer pensionBase;

    /**
     * 养老比例，对应 salary.pensionPer
     */
    private Float pensionPer;

    /**
     * 创建时间，对应 salary.createDate
     */
    private LocalDateTime createDate;

    /**
     * 医疗基数，对应 salary.medicalBase
     */
    private Integer medicalBase;

    /**
     * 医疗比例，对应 salary.medicalPer
     */
    private Float medicalPer;

    /**
     * 公积金基数，对应 salary.accumulationFundBase
     */
    private Integer accumulationFundBase;

    /**
     * 公积金比例，对应 salary.accumulationFundPer
     */
    private Float accumulationFundPer;

    /**
     * 账套名称，对应 salary.name
     */
    private String name;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
