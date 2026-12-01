<template>
  <div>
    <div style="display: flex;align-items: center;gap: 10px;flex-wrap: wrap">
      <el-input
          v-model="keyword"
          style="width: 220px"
          placeholder="按姓名/工号搜索"
          clearable
          @keyup.enter="handleSearch"
      />
      <el-select v-model="departmentId" placeholder="全部部门" clearable style="width: 180px">
        <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id"/>
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <el-table :data="rows" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="workId" label="工号" width="110" fixed="left"/>
      <el-table-column prop="name" label="姓名" width="100" fixed="left"/>
      <el-table-column prop="departmentName" label="部门" width="120"/>
      <el-table-column prop="jobLevelName" label="职称" width="120"/>
      <el-table-column prop="posName" label="职位" width="120"/>
      <el-table-column prop="salaryName" label="账套" width="140"/>
      <el-table-column prop="basicSalary" label="基本工资" width="110"/>
      <el-table-column prop="bonus" label="奖金" width="100"/>
      <el-table-column prop="lunchSalary" label="午餐补贴" width="110"/>
      <el-table-column prop="trafficSalary" label="交通补贴" width="110"/>
      <el-table-column prop="allSalary" label="应发总额" width="110"/>
      <el-table-column prop="pensionBase" label="养老基数" width="110"/>
      <el-table-column prop="pensionPer" label="养老比例" width="110"/>
      <el-table-column prop="medicalBase" label="医疗基数" width="110"/>
      <el-table-column prop="medicalPer" label="医疗比例" width="110"/>
      <el-table-column prop="accumulationFundBase" label="公积金基数" width="120"/>
      <el-table-column prop="accumulationFundPer" label="公积金比例" width="120"/>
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
import {getSalarySearch, getSalarySearchDepartments} from "@/api/salary.js";

const data = reactive({
  rows: [],
  departments: [],
  total: 0,
  page: 1,
  size: 10,
  keyword: '',
  departmentId: null
});
const {rows, departments, total, page, size, keyword, departmentId} = toRefs(data);

function loadRows() {
  getSalarySearch({
    page: page.value,
    size: size.value,
    name: keyword.value,
    departmentId: departmentId.value || undefined
  }).then(res => {
    rows.value = res.data || [];
    total.value = res.total || 0;
  })
}

function loadDepartments() {
  getSalarySearchDepartments().then(res => {
    departments.value = res.data || [];
  })
}

function handleSearch() {
  page.value = 1;
  loadRows();
}

function handleReset() {
  keyword.value = '';
  departmentId.value = null;
  page.value = 1;
  loadRows();
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadRows();
}

loadDepartments();
loadRows();
</script>

<style scoped>
</style>
