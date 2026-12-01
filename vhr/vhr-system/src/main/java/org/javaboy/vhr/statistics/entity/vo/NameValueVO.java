package org.javaboy.vhr.statistics.entity.vo;

/**
 * 统计图通用数据：name 是维度（部门/学历/月份...），value 是数量或金额。
 */
public class NameValueVO {

    private String name;

    private Long value;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getValue() {
        return value;
    }

    public void setValue(Long value) {
        this.value = value;
    }
}
