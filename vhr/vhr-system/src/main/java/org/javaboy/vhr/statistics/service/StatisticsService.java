package org.javaboy.vhr.statistics.service;

import org.javaboy.vhr.statistics.mapper.StatisticsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    StatisticsMapper statisticsMapper;

    public Map<String, Object> getAllStatistics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", statisticsMapper.getEmployeeSummary());
        result.put("genderDistribution", statisticsMapper.getGenderDistribution());
        result.put("departmentDistribution", statisticsMapper.getDepartmentDistribution());
        result.put("jobLevelDistribution", statisticsMapper.getJobLevelDistribution());
        result.put("educationDistribution", statisticsMapper.getEducationDistribution());
        result.put("ageDistribution", statisticsMapper.getAgeDistribution());
        result.put("workAgeDistribution", statisticsMapper.getWorkAgeDistribution());
        return result;
    }

    public Map<String, Object> getPersonnelStatistics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", statisticsMapper.getEmployeeSummary());
        result.put("genderDistribution", statisticsMapper.getGenderDistribution());
        result.put("educationDistribution", statisticsMapper.getEducationDistribution());
        result.put("politicalDistribution", statisticsMapper.getPoliticalDistribution());
        result.put("marriageDistribution", statisticsMapper.getMarriageDistribution());
        result.put("ageDistribution", statisticsMapper.getAgeDistribution());
        result.put("workAgeDistribution", statisticsMapper.getWorkAgeDistribution());
        result.put("hireTrend", statisticsMapper.getHireTrend());
        return result;
    }

    public Map<String, Object> getScoreStatistics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", statisticsMapper.getScoreSummary());
        result.put("typeDistribution", statisticsMapper.getScoreTypeDistribution());
        result.put("employeeTop", statisticsMapper.getEmployeeScoreTop());
        result.put("monthlyTrend", statisticsMapper.getScoreMonthlyTrend());
        return result;
    }

    public Map<String, Object> getRecordStatistics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("typeDistribution", statisticsMapper.getRecordTypeDistribution());
        result.put("monthlyTrend", statisticsMapper.getRecordMonthlyTrend());
        return result;
    }
}
