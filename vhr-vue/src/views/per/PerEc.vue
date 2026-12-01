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
      <el-button type="success" @click="handleAdd">添加奖惩</el-button>
    </div>

    <el-table :data="records" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="id" label="编号" width="80"/>
      <el-table-column prop="employeeName" label="员工姓名" width="120"/>
      <el-table-column prop="workId" label="工号" width="120"/>
      <el-table-column prop="ecDate" label="奖惩日期" width="130"/>
      <el-table-column prop="ecReason" label="奖惩原因"/>
      <el-table-column prop="ecPoint" label="奖惩分" width="100"/>
      <el-table-column label="奖惩类型" width="110">
        <template #default="scope">
          <el-tag v-if="scope.row.ecType === 0" type="success">奖励</el-tag>
          <el-tag v-else type="danger">惩罚</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" width="160"/>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑奖惩记录' : '添加奖惩记录'" width="50%">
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
        <el-form-item label="奖惩日期">
          <el-date-picker
              v-model="form.ecDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="请选择日期"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="奖惩原因">
          <el-input v-model="form.ecReason" placeholder="请输入奖惩原因"/>
        </el-form-item>
        <el-form-item label="奖惩分数">
          <el-input-number v-model="form.ecPoint" :min="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="奖惩类型">
          <el-select v-model="form.ecType" style="width: 100%">
            <el-option label="奖励" :value="0"/>
            <el-option label="惩罚" :value="1"/>
          </el-select>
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
  getEmployeeecByPage,
  getAllEmployees,
  addEmployeeec,
  updateEmployeeec,
  deleteEmployeeecById
} from "@/api/personnel/ec.js";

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
    ecDate: '',
    ecReason: '',
    ecPoint: 0,
    ecType: 0,
    remark: ''
  };
}

function loadRecords() {
  getEmployeeecByPage({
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
    ecDate: row.ecDate,
    ecReason: row.ecReason,
    ecPoint: row.ecPoint,
    ecType: row.ecType,
    remark: row.remark
  };
  dialogVisible.value = true;
}

function handleSubmit() {
  if (!form.value.eid) {
    ElMessage.warning('请选择员工');
    return;
  }
  if (!form.value.ecReason) {
    ElMessage.warning('请输入奖惩原因');
    return;
  }
  const action = form.value.id ? updateEmployeeec(form.value) : addEmployeeec(form.value);
  action.then(() => {
    dialogVisible.value = false;
    loadRecords();
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除该条奖惩记录，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteEmployeeecById(row.id).then(() => loadRecords());
  }).catch(() => {
  })
}

loadEmployees();
loadRecords();
</script>

<style scoped>
</style>
