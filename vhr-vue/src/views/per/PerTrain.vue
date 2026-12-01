<template>
  <div>
    <div style="display: flex;align-items: center;gap: 10px">
      <el-input
          v-model="keyword"
          style="width: 240px"
          placeholder="按员工姓名/工号搜索"
          clearable
          @keyup.enter="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="success" @click="handleAdd">添加培训</el-button>
    </div>

    <el-table :data="records" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="id" label="编号" width="80"/>
      <el-table-column prop="employeeName" label="员工姓名" width="120"/>
      <el-table-column prop="workId" label="工号" width="120"/>
      <el-table-column prop="trainDate" label="培训日期" width="130"/>
      <el-table-column prop="trainContent" label="培训内容"/>
      <el-table-column prop="remark" label="备注" width="200"/>
      <el-table-column label="操作" width="180">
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑培训记录' : '添加培训记录'" width="50%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="员工">
          <el-select v-model="form.eid" filterable placeholder="请选择员工" style="width: 100%">
            <el-option
                v-for="emp in employees"
                :key="emp.id"
                :label="emp.name + '（' + emp.workId + '）'"
                :value="emp.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="培训日期">
          <el-date-picker
              v-model="form.trainDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="请选择日期"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="培训内容">
          <el-input v-model="form.trainContent" type="textarea" placeholder="请输入培训内容"/>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" placeholder="选填"/>
        </el-form-item>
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
  getEmployeeTrainByPage,
  getAllEmployees,
  addEmployeeTrain,
  updateEmployeeTrain,
  deleteEmployeeTrainById
} from "@/api/personnel/train.js";

const data = reactive({
  records: [],
  employees: [],
  total: 0,
  page: 1,
  size: 10,
  keyword: '',
  dialogVisible: false,
  form: {}
});
const {records, employees, total, page, size, keyword, dialogVisible, form} = toRefs(data);

function emptyForm() {
  return {
    id: null,
    eid: null,
    trainDate: '',
    trainContent: '',
    remark: ''
  };
}

function loadRecords() {
  getEmployeeTrainByPage({
    page: page.value,
    size: size.value,
    name: keyword.value
  }).then(res => {
    records.value = res.data || [];
    total.value = res.total || 0;
  })
}

function loadEmployees() {
  getAllEmployees().then(res => {
    employees.value = res.data || [];
  })
}

function handleSearch() {
  page.value = 1;
  loadRecords();
}

function handleReset() {
  keyword.value = '';
  page.value = 1;
  loadRecords();
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadRecords();
}

function handleAdd() {
  form.value = emptyForm();
  dialogVisible.value = true;
}

function handleEdit(row) {
  form.value = {
    id: row.id,
    eid: row.eid,
    trainDate: row.trainDate,
    trainContent: row.trainContent,
    remark: row.remark
  };
  dialogVisible.value = true;
}

function handleSubmit() {
  if (!form.value.eid) {
    ElMessage.warning('请选择员工');
    return;
  }
  if (!form.value.trainContent) {
    ElMessage.warning('请输入培训内容');
    return;
  }
  const action = form.value.id ? updateEmployeeTrain(form.value) : addEmployeeTrain(form.value);
  action.then(() => {
    dialogVisible.value = false;
    loadRecords();
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除该条培训记录，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteEmployeeTrainById(row.id).then(() => loadRecords());
  }).catch(() => {
  })
}

loadEmployees();
loadRecords();
</script>

<style scoped>
</style>
