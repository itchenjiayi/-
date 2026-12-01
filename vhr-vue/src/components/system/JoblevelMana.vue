<template>
  <div>
    <div style="display: flex;align-items: center;gap: 10px">
      <el-input
          v-model="newJoblevel.name"
          style="width: 220px"
          placeholder="请输入职称名称"
      />
      <el-select v-model="newJoblevel.titleLevel" placeholder="请选择职称等级" style="width: 180px">
        <el-option v-for="level in titleLevels" :key="level" :label="level" :value="level"/>
      </el-select>
      <el-button type="primary" @click="handleAdd">添加</el-button>
      <el-button @click="loadJoblevels">刷新</el-button>
    </div>

    <el-table :data="joblevels" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="id" label="编号" width="100"/>
      <el-table-column prop="name" label="职称名称" width="200"/>
      <el-table-column prop="titleLevel" label="职称等级" width="150"/>
      <el-table-column label="创建日期">
        <template #default="scope">
          {{ formatDate(scope.row.createDate) }}
        </template>
      </el-table-column>
      <el-table-column label="是否启用" width="120">
        <template #default="scope">
          <el-switch
              v-model="scope.row.enabled"
              @change="handleUpdate(scope.row)"
              inline-prompt
              active-text="是"
              inactive-text="否"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="编辑职称" width="40%">
      <el-form :model="editJoblevel" label-width="100px">
        <el-form-item label="职称名称">
          <el-input v-model="editJoblevel.name" placeholder="请输入职称名称"/>
        </el-form-item>
        <el-form-item label="职称等级">
          <el-select v-model="editJoblevel.titleLevel" placeholder="请选择职称等级" style="width: 100%">
            <el-option v-for="level in titleLevels" :key="level" :label="level" :value="level"/>
          </el-select>
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="editJoblevel.enabled" inline-prompt active-text="是" inactive-text="否"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate(editJoblevel)">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {reactive, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getAllJoblevels,
  addJoblevel,
  updateJoblevel,
  deleteJoblevelById
} from "@/api/system/joblevel.js";

const titleLevels = ['正高级', '副高级', '中级', '初级', '员级'];

const data = reactive({
  joblevels: [],
  dialogVisible: false,
  newJoblevel: {name: '', titleLevel: ''},
  editJoblevel: {}
});
const {joblevels, dialogVisible, newJoblevel, editJoblevel} = toRefs(data);

function formatDate(value) {
  if (!value) return '';
  return String(value).replace('T', ' ').slice(0, 19);
}

function loadJoblevels() {
  getAllJoblevels().then(res => {
    joblevels.value = res.data || [];
  })
}

function handleAdd() {
  if (!newJoblevel.value.name) {
    ElMessage.warning('请输入职称名称');
    return;
  }
  if (!newJoblevel.value.titleLevel) {
    ElMessage.warning('请选择职称等级');
    return;
  }
  addJoblevel(newJoblevel.value).then(() => {
    newJoblevel.value = {name: '', titleLevel: ''};
    loadJoblevels();
  })
}

function handleEdit(row) {
  editJoblevel.value = {...row};
  dialogVisible.value = true;
}

function handleUpdate(row) {
  updateJoblevel(row).then(() => {
    dialogVisible.value = false;
    loadJoblevels();
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除职称【' + row.name + '】，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteJoblevelById(row.id).then(() => loadJoblevels());
  }).catch(() => {
  })
}

loadJoblevels();
</script>

<style scoped>
</style>
