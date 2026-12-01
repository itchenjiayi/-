<template>
  <div>
    <div>
      <el-button @click="loadSalaryTable">刷新</el-button>
    </div>

    <el-table :data="rows" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="workId" label="工号" width="100"/>
      <el-table-column prop="name" label="姓名" width="100"/>
      <el-table-column prop="departmentName" label="部门" width="120"/>
      <el-table-column prop="jobLevelName" label="职称" width="120"/>
      <el-table-column prop="posName" label="职位" width="120"/>
      <el-table-column prop="salaryName" label="账套" width="140"/>
      <el-table-column prop="basicSalary" label="基本工资"/>
      <el-table-column prop="bonus" label="奖金"/>
      <el-table-column prop="lunchSalary" label="午餐补贴"/>
      <el-table-column prop="trafficSalary" label="交通补贴"/>
      <el-table-column prop="allSalary" label="应发总额"/>
      <el-table-column prop="pensionBase" label="养老基数"/>
      <el-table-column prop="pensionPer" label="养老比例"/>
      <el-table-column prop="medicalBase" label="医疗基数"/>
      <el-table-column prop="medicalPer" label="医疗比例"/>
      <el-table-column prop="accumulationFundBase" label="公积金基数"/>
      <el-table-column prop="accumulationFundPer" label="公积金比例"/>
    </el-table>

    <div style="display: flex;justify-content: flex-end;margin-top: 10px">
      <el-pagination
          background
          @change="paginationChange"
          :page-sizes="[5,10,20,30,50]"
          layout="sizes,prev, pager, next, jumper, ->, total"
          :total="total"
      />
    </div>
  </div>
</template>

<script setup>
import {reactive, toRefs} from "vue";
import {getSalaryTable} from "@/api/salary.js";

const data = reactive({
  rows: [],
  total: 0,
  page: 1,
  size: 10
})
const {rows, total, page, size} = toRefs(data);

function loadSalaryTable() {
  getSalaryTable({page: page.value, size: size.value}).then(res => {
    rows.value = res.data;
    total.value = res.total;
  })
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadSalaryTable();
}

loadSalaryTable();
</script>

<style scoped>
</style>
