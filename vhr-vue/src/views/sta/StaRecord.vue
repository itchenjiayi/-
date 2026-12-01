<template>
  <div>
    <div style="display: flex;justify-content: flex-end;margin-bottom: 10px">
      <el-button @click="loadData">刷新</el-button>
    </div>

    <el-row :gutter="15">
      <el-col :span="8" style="margin-bottom: 15px">
        <distribution-bars title="人事记录类型分布" :items="stats.typeDistribution"/>
      </el-col>
      <el-col :span="16" style="margin-bottom: 15px">
        <distribution-bars title="近 12 个月人事记录趋势" :items="stats.monthlyTrend"/>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import {reactive, toRefs} from "vue";
import DistributionBars from "@/components/stat/DistributionBars.vue";
import {getRecordStatistics} from "@/api/statistics.js";

const data = reactive({
  stats: {
    typeDistribution: [],
    monthlyTrend: []
  }
});
const {stats} = toRefs(data);

function loadData() {
  getRecordStatistics().then(res => {
    stats.value = Object.assign({}, stats.value, res.data || {});
  })
}

loadData();
</script>

<style scoped>
</style>
