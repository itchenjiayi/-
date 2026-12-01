<template>
  <div>
    <el-alert
        type="info"
        :closable="false"
        show-icon
        title="当前系统没有月度工资明细表，月末处理按现有工资账套实时汇总，不落库。"
        style="margin-bottom: 15px"
    />

    <div style="display: flex;align-items: center;gap: 10px">
      <el-date-picker
          v-model="month"
          type="month"
          value-format="YYYY-MM"
          placeholder="选择月份（可选）"
          style="width: 200px"
      />
      <el-button type="primary" :loading="processing" @click="handleProcess">执行月末处理</el-button>
      <el-button @click="loadSummary">刷新汇总</el-button>
    </div>

    <el-row :gutter="15" style="margin-top: 18px">
      <el-col :span="6" v-for="item in cards" :key="item.key" style="margin-bottom: 15px">
        <el-card shadow="hover">
          <div style="color: #909399;font-size: 13px">{{ item.label }}</div>
          <div style="font-size: 24px;font-weight: bold;margin-top: 8px">{{ format(item.value) }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 5px">
      <template #header>汇总明细</template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="员工人数">{{ format(summary.employeeCount) }}</el-descriptions-item>
        <el-descriptions-item label="配置账套人数">{{ format(summary.salaryRecordCount) }}</el-descriptions-item>
        <el-descriptions-item label="基本工资合计">{{ money(summary.totalBasicSalary) }}</el-descriptions-item>
        <el-descriptions-item label="奖金合计">{{ money(summary.totalBonus) }}</el-descriptions-item>
        <el-descriptions-item label="午餐补贴合计">{{ money(summary.totalLunchSalary) }}</el-descriptions-item>
        <el-descriptions-item label="交通补贴合计">{{ money(summary.totalTrafficSalary) }}</el-descriptions-item>
        <el-descriptions-item label="应发合计">{{ money(summary.totalGrossSalary) }}</el-descriptions-item>
        <el-descriptions-item label="实发合计">{{ money(summary.totalNetSalary) }}</el-descriptions-item>
        <el-descriptions-item label="养老扣款">{{ money(summary.totalPension) }}</el-descriptions-item>
        <el-descriptions-item label="医疗扣款">{{ money(summary.totalMedical) }}</el-descriptions-item>
        <el-descriptions-item label="公积金扣款">{{ money(summary.totalAccumulationFund) }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ processedAt || '未处理' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import {computed, reactive, toRefs} from "vue";
import {ElMessage} from "element-plus";
import {getMonthSummary, processMonth} from "@/api/salary.js";

const data = reactive({
  summary: {},
  month: '',
  processing: false,
  processedAt: ''
});
const {summary, month, processing, processedAt} = toRefs(data);

const cards = computed(() => [
  {key: 'employeeCount', label: '员工人数', value: summary.value.employeeCount},
  {key: 'salaryRecordCount', label: '配置账套人数', value: summary.value.salaryRecordCount},
  {key: 'totalGrossSalary', label: '应发合计', value: summary.value.totalGrossSalary},
  {key: 'totalNetSalary', label: '实发合计', value: summary.value.totalNetSalary},
  {key: 'totalBonus', label: '奖金合计', value: summary.value.totalBonus},
  {key: 'totalLunchSalary', label: '午餐补贴合计', value: summary.value.totalLunchSalary},
  {key: 'totalTrafficSalary', label: '交通补贴合计', value: summary.value.totalTrafficSalary},
  {key: 'totalPension', label: '养老扣款', value: summary.value.totalPension},
  {key: 'totalMedical', label: '医疗扣款', value: summary.value.totalMedical},
  {key: 'totalAccumulationFund', label: '公积金扣款', value: summary.value.totalAccumulationFund},
  {key: 'totalBasicSalary', label: '基本工资合计', value: summary.value.totalBasicSalary}
]);

function format(value) {
  if (value === null || value === undefined || value === '') {
    return 0;
  }
  return value;
}

function money(value) {
  const n = Number(value || 0);
  return n.toLocaleString('zh-CN', {minimumFractionDigits: 2, maximumFractionDigits: 2});
}

function loadSummary() {
  getMonthSummary().then(res => {
    summary.value = res.data || {};
  })
}

function handleProcess() {
  processing.value = true;
  processMonth(month.value).then(res => {
    summary.value = (res.data && res.data.summary) || {};
    processedAt.value = new Date().toLocaleString();
  }).finally(() => {
    processing.value = false;
  })
}

loadSummary();
</script>

<style scoped>
</style>
