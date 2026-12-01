package org.javaboy.vhr.employee.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.time.LocalDate;

public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 部门名称：联表查询展示字段，不是 employee 表的列
     */
    @TableField(exist = false)
    private String departmentName;

    /**
     * 职称名称：联表查询展示字段，不是 employee 表的列
     */
    @TableField(exist = false)
    private String jobLevelName;

    /**
     * 职位名称：联表查询展示字段，不是 employee 表的列
     */
    @TableField(exist = false)
    private String posName;

    /**
     * 民族名称：联表查询展示字段，不是 employee 表的列
     */
    @TableField(exist = false)
    private String nationName;

    /**
     * 政治面貌名称：联表查询展示字段，不是 employee 表的列
     */
    @TableField(exist = false)
    private String politicsName;

    /**
     * 员工姓名，对应 employee.name
     */
    private String name;

    /**
     * 性别，对应 employee.gender
     */
    private String gender;

    /**
     * 出生日期，对应 employee.birthday
     */
    private LocalDate birthday;

    /**
     * 身份证号，对应 employee.idCard
     */
    private String idCard;

    /**
     * 婚姻状况，对应 employee.wedlock
     */
    private String wedlock;

    /**
     * 民族 id，对应 employee.nationId，关联 nation.id
     */
    private Integer nationId;

    /**
     * 籍贯，对应 employee.nativePlace
     */
    private String nativePlace;

    /**
     * 政治面貌 id，对应 employee.politicId，关联 politicsstatus.id
     */
    private Integer politicId;

    /**
     * 邮箱，对应 employee.email
     */
    private String email;

    /**
     * 电话号码，对应 employee.phone
     */
    private String phone;

    /**
     * 联系地址，对应 employee.address
     */
    private String address;

    /**
     * 部门 id，对应 employee.departmentId，关联 department.id
     */
    private Integer departmentId;

    /**
     * 职称 id，对应 employee.jobLevelId，关联 joblevel.id
     */
    private Integer jobLevelId;

    /**
     * 职位 id，对应 employee.posId，关联 position.id
     */
    private Integer posId;

    /**
     * 聘用形式，对应 employee.engageForm
     */
    private String engageForm;

    /**
     * 最高学历，对应 employee.tipTopDegree
     */
    private String tipTopDegree;

    /**
     * 专业，对应 employee.specialty
     */
    private String specialty;

    /**
     * 毕业院校，对应 employee.school
     */
    private String school;

    /**
     * 入职日期，对应 employee.beginDate
     */
    private LocalDate beginDate;

    /**
     * 在职状态，对应 employee.workState
     */
    private String workState;

    /**
     * 工号，对应 employee.workId
     */
    private String workId;

    /**
     * 合同期限（年），对应 employee.contractTerm
     */
    private Double contractTerm;

    /**
     * 转正时间，对应 employee.conversionTime
     */
    private LocalDate conversionTime;

    /**
     * 离职日期，对应 employee.notWorkDate
     */
    private LocalDate notWorkDate;

    /**
     * 合同开始日期，对应 employee.beginContract
     */
    private LocalDate beginContract;

    /**
     * 合同结束日期，对应 employee.endContract
     */
    private LocalDate endContract;

    /**
     * 工龄，对应 employee.workAge
     */
    private Integer workAge;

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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getWedlock() {
        return wedlock;
    }

    public void setWedlock(String wedlock) {
        this.wedlock = wedlock;
    }

    public Integer getNationId() {
        return nationId;
    }

    public void setNationId(Integer nationId) {
        this.nationId = nationId;
    }

    public String getNativePlace() {
        return nativePlace;
    }

    public void setNativePlace(String nativePlace) {
        this.nativePlace = nativePlace;
    }

    public Integer getPoliticId() {
        return politicId;
    }

    public void setPoliticId(Integer politicId) {
        this.politicId = politicId;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getJobLevelId() {
        return jobLevelId;
    }

    public void setJobLevelId(Integer jobLevelId) {
        this.jobLevelId = jobLevelId;
    }

    public Integer getPosId() {
        return posId;
    }

    public void setPosId(Integer posId) {
        this.posId = posId;
    }

    public String getEngageForm() {
        return engageForm;
    }

    public void setEngageForm(String engageForm) {
        this.engageForm = engageForm;
    }

    public String getTipTopDegree() {
        return tipTopDegree;
    }

    public void setTipTopDegree(String tipTopDegree) {
        this.tipTopDegree = tipTopDegree;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public LocalDate getBeginDate() {
        return beginDate;
    }

    public void setBeginDate(LocalDate beginDate) {
        this.beginDate = beginDate;
    }

    public String getWorkState() {
        return workState;
    }

    public void setWorkState(String workState) {
        this.workState = workState;
    }

    public String getWorkId() {
        return workId;
    }

    public void setWorkId(String workId) {
        this.workId = workId;
    }

    public Double getContractTerm() {
        return contractTerm;
    }

    public void setContractTerm(Double contractTerm) {
        this.contractTerm = contractTerm;
    }

    public LocalDate getConversionTime() {
        return conversionTime;
    }

    public void setConversionTime(LocalDate conversionTime) {
        this.conversionTime = conversionTime;
    }

    public LocalDate getNotWorkDate() {
        return notWorkDate;
    }

    public void setNotWorkDate(LocalDate notWorkDate) {
        this.notWorkDate = notWorkDate;
    }

    public LocalDate getBeginContract() {
        return beginContract;
    }

    public void setBeginContract(LocalDate beginContract) {
        this.beginContract = beginContract;
    }

    public LocalDate getEndContract() {
        return endContract;
    }

    public void setEndContract(LocalDate endContract) {
        this.endContract = endContract;
    }

    public Integer getWorkAge() {
        return workAge;
    }

    public void setWorkAge(Integer workAge) {
        this.workAge = workAge;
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

    public String getNationName() {
        return nationName;
    }

    public void setNationName(String nationName) {
        this.nationName = nationName;
    }

    public String getPoliticsName() {
        return politicsName;
    }

    public void setPoliticsName(String politicsName) {
        this.politicsName = politicsName;
    }
}
