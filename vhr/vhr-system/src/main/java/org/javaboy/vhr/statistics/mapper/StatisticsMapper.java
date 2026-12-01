package org.javaboy.vhr.statistics.mapper;

import org.javaboy.vhr.statistics.entity.vo.EmployeeScoreVO;
import org.javaboy.vhr.statistics.entity.vo.NameValueVO;

import java.util.List;
import java.util.Map;

/**
 * 统计模块只做只读查询，SQL 全部写在 StatisticsMapper.xml。
 * 这里不继承 BaseMapper，因为统计没有单表 CRUD 需求。
 */
public interface StatisticsMapper {

    Map<String, Object> getEmployeeSummary();

    List<NameValueVO> getGenderDistribution();

    List<NameValueVO> getDepartmentDistribution();

    List<NameValueVO> getJobLevelDistribution();

    List<NameValueVO> getEducationDistribution();

    List<NameValueVO> getAgeDistribution();

    List<NameValueVO> getWorkAgeDistribution();

    List<NameValueVO> getMarriageDistribution();

    List<NameValueVO> getPoliticalDistribution();

    List<NameValueVO> getHireTrend();

    Map<String, Object> getScoreSummary();

    List<NameValueVO> getScoreTypeDistribution();

    List<EmployeeScoreVO> getEmployeeScoreTop();

    List<NameValueVO> getScoreMonthlyTrend();

    List<NameValueVO> getRecordTypeDistribution();

    List<NameValueVO> getRecordMonthlyTrend();
}
