<template>
  <div>
    <div>
      <el-button @click="loadAll">刷新</el-button>
    </div>

    <el-table :data="rows" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="workId" label="工号" width="100"/>
      <el-table-column prop="name" label="姓名" width="100"/>
      <el-table-column prop="email" label="邮箱" width="180"/>
      <el-table-column prop="phone" label="电话" width="130"/>
      <el-table-column prop="departmentName" label="部门" width="120"/>
      <el-table-column prop="jobLevelName" label="职称" width="120"/>
      <el-table-column prop="posName" label="职位" width="120"/>
      <el-table-column label="工资账套" width="220">
        <template #default="scope">
          <el-select
              v-model="scope.row.sid"
              placeholder="请选择账套"
              clearable
              style="width: 180px"
              @change="val => handleChange(scope.row, val)"
          >
            <el-option v-for="s in salaries" :key="s.id" :label="s.name" :value="s.id"/>
          </el-select>
        </template>
      </el-table-column>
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
import {getEmployeeSalaryByPage, updateEmployeeSalary, getSalaryByPage} from "@/api/salary.js";

const data = reactive({
  rows: [],
  salaries: [],
  total: 0,
  page: 1,
  size: 10
})
const {rows, salaries, total, page, size} = toRefs(data);

// 下拉可选的全部工资账套
function loadSalaries() {
  getSalaryByPage({page: 1, size: 100}).then(res => {
    salaries.value = res.data || [];
  })
}

// 员工 + 当前绑定的账套
function loadEmployees() {
  getEmployeeSalaryByPage({page: page.value, size: size.value}).then(res => {
    rows.value = res.data;
    total.value = res.total;
  })
}

function loadAll() {
  loadSalaries();
  loadEmployees();
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadEmployees();
}

// 选中账套后立即保存该员工的配置（按 eid upsert）
function handleChange(row, sid) {
  if (sid == null) {
    return;
  }
  updateEmployeeSalary(row.eid, sid).then(() => loadEmployees());
}

loadAll();
</script>

<style scoped>
</style>
