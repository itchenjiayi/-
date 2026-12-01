<template>
  <div>
    <div style="display: flex;justify-content: flex-end;margin-bottom: 10px">
      <el-button @click="loadData">刷新</el-button>
    </div>

    <el-row :gutter="15">
      <el-col :span="6" v-for="item in summaryCards" :key="item.label" style="margin-bottom: 15px">
        <el-card shadow="hover">
          <div style="color: #909399;font-size: 13px">{{ item.label }}</div>
          <div style="font-size: 24px;font-weight: bold;margin-top: 8px">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="15">
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="性别分布" :items="stats.genderDistribution"/>
      </el-col>
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="学历分布" :items="stats.educationDistribution"/>
      </el-col>
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="政治面貌分布" :items="stats.politicalDistribution"/>
      </el-col>
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="婚姻状况分布" :items="stats.marriageDistribution"/>
      </el-col>
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="年龄分布" :items="stats.ageDistribution"/>
      </el-col>
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="工龄分布" :items="stats.workAgeDistribution"/>
      </el-col>
      <el-col :span="24" style="margin-bottom: 15px">
        <distribution-bars title="入职趋势（按年）" :items="stats.hireTrend" unit=" 人"/>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import {computed, reactive, toRefs} from "vue";
import DistributionBars from "@/components/stat/DistributionBars.vue";
import {getPersonnelStatistics} from "@/api/statistics.js";

const data = reactive({
  stats: {
    summary: {},
    genderDistribution: [],
    educationDistribution: [],
    politicalDistribution: [],
    marriageDistribution: [],
    ageDistribution: [],
    workAgeDistribution: [],
    hireTrend: []
  }
});
const {stats} = toRefs(data);

const summaryCards = computed(() => [
  {label: '员工总数', value: valueOf('total')},
  {label: '在职人数', value: valueOf('onJob')},
  {label: '离职人数', value: valueOf('offJob')},
  {label: '部门数', value: valueOf('departmentCount')},
  {label: '男性', value: valueOf('male')},
  {label: '女性', value: valueOf('female')},
  {label: '平均年龄', value: valueOf('avgAge')},
  {label: '平均工龄', value: valueOf('avgWorkAge')}
]);

function valueOf(key) {
  const value = stats.value.summary && stats.value.summary[key];
  return value === null || value === undefined ? 0 : value;
}

function loadData() {
  getPersonnelStatistics().then(res => {
    stats.value = Object.assign({}, stats.value, res.data || {});
  })
}

loadData();
</script>

<style scoped>
</style>
