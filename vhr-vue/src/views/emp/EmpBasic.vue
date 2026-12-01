<template>
  <div>
    <div>
      <el-input
          v-model="query.name"
          placeholder="请输入员工姓名"
          clearable
          style="width: 220px"
          @keydown.enter="handleSearch"
      />
      <el-button type="primary" style="margin-left: 10px" @click="handleSearch">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button type="success" style="margin-left: 20px" @click="handleAdd">添加员工</el-button>
    </div>

    <el-table :data="employees" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="workId" label="工号" width="100"/>
      <el-table-column prop="name" label="姓名" width="100"/>
      <el-table-column prop="gender" label="性别" width="70"/>
      <el-table-column prop="birthday" label="出生日期" width="120"/>
      <el-table-column prop="idCard" label="身份证号" width="190"/>
      <el-table-column prop="departmentName" label="部门" width="120"/>
      <el-table-column prop="jobLevelName" label="职称" width="120"/>
      <el-table-column prop="posName" label="职位" width="120"/>
      <el-table-column prop="workState" label="在职状态" width="100"/>
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑员工' : '添加员工'" width="75%">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="工号">
              <el-input v-model="form.workId" placeholder="留空自动生成"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="姓名">
              <el-input v-model="form.name" placeholder="请输入姓名"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="性别">
              <el-select v-model="form.gender" style="width: 100%">
                <el-option label="男" value="男"/>
                <el-option label="女" value="女"/>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="身份证号">
              <el-input v-model="form.idCard"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="婚姻状况">
              <el-select v-model="form.wedlock" style="width: 100%">
                <el-option label="未婚" value="未婚"/>
                <el-option label="已婚" value="已婚"/>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="民族">
              <el-select v-model="form.nationId" placeholder="请选择民族" style="width: 100%">
                <el-option v-for="n in nations" :key="n.id" :label="n.name" :value="n.id"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="政治面貌">
              <el-select v-model="form.politicId" placeholder="请选择政治面貌" style="width: 100%">
                <el-option v-for="p in politicsstatus" :key="p.id" :label="p.name" :value="p.id"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="籍贯">
              <el-input v-model="form.nativePlace"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="部门">
              <el-select v-model="form.departmentId" placeholder="请选择部门" style="width: 100%">
                <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="职称">
              <el-select v-model="form.jobLevelId" placeholder="请选择职称" style="width: 100%">
                <el-option v-for="j in joblevels" :key="j.id" :label="j.name" :value="j.id"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="职位">
              <el-select v-model="form.posId" placeholder="请选择职位" style="width: 100%">
                <el-option v-for="p in positions" :key="p.id" :label="p.name" :value="p.id"/>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="邮箱">
              <el-input v-model="form.email"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="电话">
              <el-input v-model="form.phone"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="联系地址">
              <el-input v-model="form.address"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="聘用形式">
              <el-select v-model="form.engageForm" style="width: 100%">
                <el-option label="劳动合同" value="劳动合同"/>
                <el-option label="劳务合同" value="劳务合同"/>
                <el-option label="实习协议" value="实习协议"/>
                <el-option label="兼职" value="兼职"/>
                <el-option label="其他" value="其他"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最高学历">
              <el-select v-model="form.tipTopDegree" style="width: 100%">
                <el-option label="博士" value="博士"/>
                <el-option label="硕士" value="硕士"/>
                <el-option label="本科" value="本科"/>
                <el-option label="大专" value="大专"/>
                <el-option label="高中" value="高中"/>
                <el-option label="其他" value="其他"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="在职状态">
              <el-select v-model="form.workState" style="width: 100%">
                <el-option label="在职" value="在职"/>
                <el-option label="离职" value="离职"/>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="专业">
              <el-input v-model="form.specialty"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="毕业院校">
              <el-input v-model="form.school"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="入职日期">
              <el-date-picker v-model="form.beginDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="合同期限">
              <el-input-number v-model="form.contractTerm" :precision="1" :step="0.5" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="合同开始">
              <el-date-picker v-model="form.beginContract" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="合同结束">
              <el-date-picker v-model="form.endContract" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="转正时间">
              <el-date-picker v-model="form.conversionTime" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="离职日期">
              <el-date-picker v-model="form.notWorkDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {reactive, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getEmployeeByPage,
  addEmployee,
  updateEmployee,
  deleteEmployeeById,
  getNations,
  getPoliticsstatus,
  getDepartments,
  getJoblevels,
  getPositions
} from "@/api/employee.js";

const data = reactive({
  employees: [],
  total: 0,
  page: 1,
  size: 10,
  query: {name: ''},
  dialogVisible: false,
  form: {},
  nations: [],
  politicsstatus: [],
  departments: [],
  joblevels: [],
  positions: []
})
const {
  employees, total, page, size, query, dialogVisible, form,
  nations, politicsstatus, departments, joblevels, positions
} = toRefs(data);

function loadEmployees() {
  getEmployeeByPage({page: page.value, size: size.value, name: query.value.name}).then(res => {
    employees.value = res.data;
    total.value = res.total;
  })
}

function handleSearch() {
  page.value = 1;
  loadEmployees();
}

function resetSearch() {
  query.value.name = '';
  handleSearch();
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadEmployees();
}

function loadOptions() {
  getNations().then(res => nations.value = res.data || []);
  getPoliticsstatus().then(res => politicsstatus.value = res.data || []);
  getDepartments().then(res => departments.value = res.data || []);
  getJoblevels().then(res => joblevels.value = res.data || []);
  getPositions().then(res => positions.value = res.data || []);
}

function handleAdd() {
  form.value = {
    gender: '男',
    wedlock: '未婚',
    workState: '在职',
    engageForm: '劳动合同',
    tipTopDegree: '本科'
  };
  loadOptions();
  dialogVisible.value = true;
}

function handleEdit(row) {
  form.value = {...row};
  loadOptions();
  dialogVisible.value = true;
}

function handleSubmit() {
  if (!form.value.name) {
    ElMessage.warning('请输入员工姓名');
    return;
  }
  const action = form.value.id ? updateEmployee(form.value) : addEmployee(form.value);
  action.then(() => {
    dialogVisible.value = false;
    loadEmployees();
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除【' + row.name + '】员工，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteEmployeeById(row.id).then(() => loadEmployees());
  }).catch(() => {
  })
}

loadEmployees();
</script>

<style scoped>
</style>
