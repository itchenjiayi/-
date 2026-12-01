<template>
  <div>
    <div style="display: flex;justify-content: flex-end;margin-bottom: 10px">
      <el-button @click="loadData">刷新</el-button>
    </div>

    <el-row :gutter="15">
      <el-col :span="4" v-for="item in summaryCards" :key="item.label" style="margin-bottom: 15px">
        <el-card shadow="hover">
          <div style="color: #909399;font-size: 13px">{{ item.label }}</div>
          <div style="font-size: 22px;font-weight: bold;margin-top: 8px">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="15">
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="奖惩类型分布" :items="stats.typeDistribution"/>
      </el-col>
      <el-col :span="16" style="margin-bottom: 15px">
        <distribution-bars title="近 12 个月积分趋势" :items="stats.monthlyTrend"/>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>员工积分排行（前 20）</template>
      <el-table :data="stats.employeeTop" border stripe style="width: 100%">
        <el-table-column prop="workId" label="工号" width="120"/>
        <el-table-column prop="name" label="姓名" width="120"/>
        <el-table-column prop="rewardPoints" label="奖励积分" width="120"/>
        <el-table-column prop="punishPoints" label="惩罚积分" width="120"/>
        <el-table-column prop="totalPoints" label="总积分"/>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import {computed, reactive, toRefs} from "vue";
import DistributionBars from "@/components/stat/DistributionBars.vue";
import {getScoreStatistics} from "@/api/statistics.js";

const data = reactive({
  stats: {
    summary: {},
    typeDistribution: [],
    employeeTop: [],
    monthlyTrend: []
  }
});
const {stats} = toRefs(data);

const summaryCards = computed(() => [
  {label: '奖惩记录数', value: valueOf('totalRecords')},
  {label: '奖励次数', value: valueOf('rewardCount')},
  {label: '惩罚次数', value: valueOf('punishCount')},
  {label: '奖励积分', value: valueOf('rewardPoints')},
  {label: '惩罚积分', value: valueOf('punishPoints')}
]);

function valueOf(key) {
  const value = stats.value.summary && stats.value.summary[key];
  return value === null || value === undefined ? 0 : value;
}

function loadData() {
  getScoreStatistics().then(res => {
    stats.value = Object.assign({}, stats.value, res.data || {});
  })
}

loadData();
</script>

<style scoped>
</style>
