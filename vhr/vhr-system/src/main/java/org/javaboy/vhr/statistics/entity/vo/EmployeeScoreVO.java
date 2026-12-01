package org.javaboy.vhr.statistics.entity.vo;

/**
 * 员工奖惩积分：奖励记正分，惩罚记负分，totalPoints = rewardPoints - punishPoints。
 */
public class EmployeeScoreVO {

    private Integer eid;

    private String name;

    private String workId;

    private Long rewardPoints;

    private Long punishPoints;

    private Long totalPoints;

    public Integer getEid() {
        return eid;
    }

    public void setEid(Integer eid) {
        this.eid = eid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWorkId() {
        return workId;
    }

    public void setWorkId(String workId) {
        this.workId = workId;
    }

    public Long getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(Long rewardPoints) {
        this.rewardPoints = rewardPoints;
    }

    public Long getPunishPoints() {
        return punishPoints;
    }

    public void setPunishPoints(Long punishPoints) {
        this.punishPoints = punishPoints;
    }

    public Long getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Long totalPoints) {
        this.totalPoints = totalPoints;
    }
}
