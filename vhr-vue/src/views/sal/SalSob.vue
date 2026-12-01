<template>
  <div>
    <div>
      <el-button type="primary" @click="handleAdd">添加工资账套</el-button>
      <el-button @click="loadSalaries">刷新</el-button>
    </div>

    <el-table :data="salaries" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="id" label="编号" width="80"/>
      <el-table-column prop="name" label="账套名称" width="140"/>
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
      <el-table-column prop="createDate" label="创建时间" width="180"/>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑工资账套' : '添加工资账套'" width="50%">
      <el-form :model="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="账套名称">
              <el-input v-model="form.name" placeholder="请输入账套名称"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="基本工资">
              <el-input-number v-model="form.basicSalary" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="奖金">
              <el-input-number v-model="form.bonus" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="午餐补贴">
              <el-input-number v-model="form.lunchSalary" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="交通补贴">
              <el-input-number v-model="form.trafficSalary" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="应发总额">
              <el-input-number v-model="form.allSalary" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="养老基数">
              <el-input-number v-model="form.pensionBase" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="养老比例">
              <el-input-number v-model="form.pensionPer" :min="0" :precision="2" :step="0.01" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="医疗基数">
              <el-input-number v-model="form.medicalBase" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="医疗比例">
              <el-input-number v-model="form.medicalPer" :min="0" :precision="2" :step="0.01" style="width: 100%"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="公积金基数">
              <el-input-number v-model="form.accumulationFundBase" :min="0" style="width: 100%"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公积金比例">
              <el-input-number v-model="form.accumulationFundPer" :min="0" :precision="2" :step="0.01" style="width: 100%"/>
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
import {getSalaryByPage, addSalary, updateSalary, deleteSalaryById} from "@/api/salary.js";

const data = reactive({
  salaries: [],
  total: 0,
  page: 1,
  size: 10,
  dialogVisible: false,
  form: {}
})
const {salaries, total, page, size, dialogVisible, form} = toRefs(data);

function loadSalaries() {
  getSalaryByPage({page: page.value, size: size.value}).then(res => {
    salaries.value = res.data;
    total.value = res.total;
  })
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadSalaries();
}

function handleAdd() {
  form.value = {
    name: '',
    basicSalary: 0,
    bonus: 0,
    lunchSalary: 0,
    trafficSalary: 0,
    allSalary: 0,
    pensionBase: 0,
    pensionPer: 0,
    medicalBase: 0,
    medicalPer: 0,
    accumulationFundBase: 0,
    accumulationFundPer: 0
  };
  dialogVisible.value = true;
}

function handleEdit(row) {
  form.value = {...row};
  dialogVisible.value = true;
}

function handleSubmit() {
  if (!form.value.name) {
    ElMessage.warning('请输入账套名称');
    return;
  }
  const action = form.value.id ? updateSalary(form.value) : addSalary(form.value);
  action.then(() => {
    dialogVisible.value = false;
    loadSalaries();
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除【' + row.name + '】账套，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteSalaryById(row.id).then(() => loadSalaries());
  }).catch(() => {
  })
}

loadSalaries();
</script>

<style scoped>
</style>
