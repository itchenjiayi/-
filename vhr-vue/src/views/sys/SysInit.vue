<template>
  <div>
    <el-alert
        type="error"
        :closable="false"
        show-icon
        title="初始化会重新导入数据库脚本并覆盖现有数据，请谨慎操作。"
        style="margin-bottom: 15px"
    />

    <div style="display: flex;align-items: center;gap: 10px;margin-bottom: 15px">
      <el-button type="primary" :loading="initializing" @click="handleInit">执行初始化</el-button>
      <el-button @click="loadStatus">刷新状态</el-button>
      <el-tag v-if="status.initialized" type="success">已初始化</el-tag>
      <el-tag v-else type="danger">未初始化</el-tag>
    </div>

    <el-card shadow="never">
      <template #header>数据库信息</template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="数据库">{{ status.database }}</el-descriptions-item>
        <el-descriptions-item label="主机">{{ status.host }}</el-descriptions-item>
        <el-descriptions-item label="端口">{{ status.port }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card shadow="never" style="margin-top: 15px">
      <template #header>各表数据行数</template>
      <el-table :data="tableRows" border stripe style="width: 100%">
        <el-table-column prop="label" label="数据表" width="220"/>
        <el-table-column prop="table" label="表名" width="220"/>
        <el-table-column label="行数">
          <template #default="scope">
            <span v-if="scope.row.count === -1" style="color: #f56c6c">表不存在或查询失败</span>
            <span v-else>{{ scope.row.count }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import {computed, reactive, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {getInitStatus, initDatabase} from "@/api/system/init.js";

const TABLE_LABELS = [
  {table: 'hr', label: '操作员'},
  {table: 'employee', label: '员工'},
  {table: 'department', label: '部门'},
  {table: 'menu', label: '菜单'},
  {table: 'salary', label: '工资账套'},
  {table: 'employeetrain', label: '员工培训'},
  {table: 'employeeremove', label: '员工调动'},
  {table: 'adjustsalary', label: '员工调薪'}
];

const data = reactive({
  status: {},
  initializing: false
});
const {status, initializing} = toRefs(data);

const tableRows = computed(() => TABLE_LABELS.map(item => ({
  table: item.table,
  label: item.label,
  count: status.value[item.table] === undefined ? 0 : status.value[item.table]
})));

function loadStatus() {
  getInitStatus().then(res => {
    status.value = res.data || {};
  })
}

function handleInit() {
  ElMessageBox.confirm(
      '此操作将重新导入数据库脚本并覆盖现有数据，是否继续?',
      '危险操作',
      {
        confirmButtonText: '确定初始化',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(() => {
    initializing.value = true;
    initDatabase().then(() => {
      loadStatus();
      ElMessage.success('初始化完成');
    }).finally(() => {
      initializing.value = false;
    });
  }).catch(() => {
  })
}

loadStatus();
</script>

<style scoped>
</style>
