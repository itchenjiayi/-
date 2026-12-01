<template>
  <div>
    <div style="display: flex;align-items: center;gap: 10px">
      <el-input
          v-model="searchOperate"
          style="width: 260px"
          placeholder="按操作内容搜索"
          clearable
          @keyup.enter="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <el-table :data="logs" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="id" label="编号" width="100"/>
      <el-table-column prop="addDate" label="操作日期" width="180"/>
      <el-table-column prop="operate" label="操作内容"/>
      <el-table-column prop="hrName" label="操作员" width="150"/>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="display: flex;justify-content: flex-end;margin-top: 10px">
      <el-pagination
          background
          @change="paginationChange"
          :page-sizes="[5,10,20,30,50,100]"
          layout="sizes,prev, pager, next, jumper, ->, total"
          :total="total"
      />
    </div>
  </div>
</template>

<script setup>
import {reactive, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {getOplogByPage, deleteOplogById} from "@/api/system/log.js";

const data = reactive({
  logs: [],
  total: 0,
  page: 1,
  size: 10,
  searchOperate: ''
});
const {logs, total, page, size, searchOperate} = toRefs(data);

function loadLogs() {
  getOplogByPage({
    page: page.value,
    size: size.value,
    operate: searchOperate.value
  }).then(res => {
    logs.value = res.data || [];
    total.value = res.total || 0;
  })
}

function handleSearch() {
  page.value = 1;
  loadLogs();
}

function handleReset() {
  searchOperate.value = '';
  page.value = 1;
  loadLogs();
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadLogs();
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除该条操作日志，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteOplogById(row.id).then(() => loadLogs()).catch(() => {});
  }).catch(() => {
  })
}

loadLogs();
</script>

<style scoped>
</style>
