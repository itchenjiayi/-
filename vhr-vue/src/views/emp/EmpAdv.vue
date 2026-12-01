<template>
  <div>
    <el-form :inline="true" :model="query">
      <el-form-item label="姓名">
        <el-input v-model="query.name" placeholder="员工姓名" clearable style="width: 150px"/>
      </el-form-item>
      <el-form-item label="部门">
        <el-select v-model="query.departmentId" placeholder="全部" clearable style="width: 150px">
          <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id"/>
        </el-select>
      </el-form-item>
      <el-form-item label="职称">
        <el-select v-model="query.jobLevelId" placeholder="全部" clearable style="width: 150px">
          <el-option v-for="j in joblevels" :key="j.id" :label="j.name" :value="j.id"/>
        </el-select>
      </el-form-item>
      <el-form-item label="职位">
        <el-select v-model="query.posId" placeholder="全部" clearable style="width: 150px">
          <el-option v-for="p in positions" :key="p.id" :label="p.name" :value="p.id"/>
        </el-select>
      </el-form-item>
      <el-form-item label="政治面貌">
        <el-select v-model="query.politicId" placeholder="全部" clearable style="width: 150px">
          <el-option v-for="p in politicsstatus" :key="p.id" :label="p.name" :value="p.id"/>
        </el-select>
      </el-form-item>
      <el-form-item label="民族">
        <el-select v-model="query.nationId" placeholder="全部" clearable style="width: 150px">
          <el-option v-for="n in nations" :key="n.id" :label="n.name" :value="n.id"/>
        </el-select>
      </el-form-item>
      <el-form-item label="聘用形式">
        <el-select v-model="query.engageForm" placeholder="全部" clearable style="width: 150px">
          <el-option label="劳动合同" value="劳动合同"/>
          <el-option label="劳务合同" value="劳务合同"/>
          <el-option label="实习协议" value="实习协议"/>
          <el-option label="兼职" value="兼职"/>
          <el-option label="其他" value="其他"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="employees" border stripe style="width: 100%">
      <el-table-column prop="workId" label="工号" width="110" fixed="left"/>
      <el-table-column prop="name" label="姓名" width="100" fixed="left"/>
      <el-table-column prop="gender" label="性别" width="70"/>
      <el-table-column prop="birthday" label="出生日期" width="120"/>
      <el-table-column prop="idCard" label="身份证号" width="190"/>
      <el-table-column prop="wedlock" label="婚姻状况" width="100"/>
      <el-table-column prop="nationName" label="民族" width="100"/>
      <el-table-column prop="politicsName" label="政治面貌" width="120"/>
      <el-table-column prop="nativePlace" label="籍贯" width="120"/>
      <el-table-column prop="phone" label="电话" width="130"/>
      <el-table-column prop="email" label="邮箱" width="180"/>
      <el-table-column prop="address" label="联系地址" width="180"/>
      <el-table-column prop="departmentName" label="部门" width="120"/>
      <el-table-column prop="jobLevelName" label="职称" width="120"/>
      <el-table-column prop="posName" label="职位" width="120"/>
      <el-table-column prop="engageForm" label="聘用形式" width="120"/>
      <el-table-column prop="tipTopDegree" label="最高学历" width="110"/>
      <el-table-column prop="specialty" label="专业" width="140"/>
      <el-table-column prop="school" label="毕业院校" width="160"/>
      <el-table-column prop="beginDate" label="入职日期" width="120"/>
      <el-table-column prop="workState" label="在职状态" width="100"/>
      <el-table-column prop="contractTerm" label="合同期限" width="100"/>
      <el-table-column prop="beginContract" label="合同开始" width="120"/>
      <el-table-column prop="endContract" label="合同结束" width="120"/>
      <el-table-column prop="conversionTime" label="转正时间" width="120"/>
      <el-table-column prop="notWorkDate" label="离职日期" width="120"/>
      <el-table-column prop="workAge" label="工龄" width="80"/>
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
import {
  getEmployeeByPage,
  getNations,
  getPoliticsstatus,
  getDepartments,
  getJoblevels,
  getPositions
} from "@/api/employee.js";

const data = reactive({
  employees: [],
  nations: [],
  politicsstatus: [],
  departments: [],
  joblevels: [],
  positions: [],
  total: 0,
  page: 1,
  size: 10,
  query: {
    name: '',
    departmentId: null,
    jobLevelId: null,
    posId: null,
    politicId: null,
    nationId: null,
    engageForm: ''
  }
});
const {
  employees, nations, politicsstatus, departments, joblevels, positions, total, page, size, query
} = toRefs(data);

function loadEmployees() {
  const params = {
    page: page.value,
    size: size.value,
    name: query.value.name
  };
  ['departmentId', 'jobLevelId', 'posId', 'politicId', 'nationId', 'engageForm'].forEach(key => {
    if (query.value[key] !== null && query.value[key] !== '') {
      params[key] = query.value[key];
    }
  });
  getEmployeeByPage(params).then(res => {
    employees.value = res.data || [];
    total.value = res.total || 0;
  })
}

function loadOptions() {
  getNations().then(res => nations.value = res.data || []);
  getPoliticsstatus().then(res => politicsstatus.value = res.data || []);
  getDepartments().then(res => departments.value = res.data || []);
  getJoblevels().then(res => joblevels.value = res.data || []);
  getPositions().then(res => positions.value = res.data || []);
}

function handleSearch() {
  page.value = 1;
  loadEmployees();
}

function handleReset() {
  query.value = {
    name: '',
    departmentId: null,
    jobLevelId: null,
    posId: null,
    politicId: null,
    nationId: null,
    engageForm: ''
  };
  page.value = 1;
  loadEmployees();
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadEmployees();
}

loadOptions();
loadEmployees();
</script>

<style scoped>
</style>
