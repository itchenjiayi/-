<template>
  <div>
    <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="恢复数据库会覆盖现有数据，请谨慎操作。备份文件保存在后端配置的 VHR_BACKUP_DIR 目录。"
        style="margin-bottom: 15px"
    />

    <div style="display: flex;align-items: center;gap: 10px">
      <el-button type="primary" :loading="backingUp" @click="handleBackup">立即备份</el-button>
      <el-button @click="loadBackups">刷新列表</el-button>
    </div>

    <el-table :data="backups" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="fileName" label="备份文件"/>
      <el-table-column label="文件大小" width="140">
        <template #default="scope">{{ formatSize(scope.row.size) }}</template>
      </el-table-column>
      <el-table-column prop="lastModified" label="修改时间" width="240"/>
      <el-table-column label="操作" width="140">
        <template #default="scope">
          <el-button size="small" type="danger" @click="handleRestore(scope.row)">恢复</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import {reactive, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {listBackups, backupDatabase, restoreDatabase} from "@/api/system/data.js";

const data = reactive({
  backups: [],
  backingUp: false
});
const {backups, backingUp} = toRefs(data);

function loadBackups() {
  listBackups().then(res => {
    backups.value = res.data || [];
  })
}

function formatSize(size) {
  const bytes = Number(size || 0);
  if (bytes < 1024) {
    return bytes + ' B';
  }
  if (bytes < 1024 * 1024) {
    return (bytes / 1024).toFixed(1) + ' KB';
  }
  return (bytes / 1024 / 1024).toFixed(2) + ' MB';
}

function handleBackup() {
  backingUp.value = true;
  backupDatabase().then(() => {
    loadBackups();
  }).finally(() => {
    backingUp.value = false;
  })
}

function handleRestore(row) {
  ElMessageBox.confirm(
      '此操作将使用【' + row.fileName + '】覆盖当前数据库，是否继续?',
      '危险操作',
      {
        confirmButtonText: '确定恢复',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(() => {
    restoreDatabase(row.fileName).then(() => {
      ElMessage.success('恢复完成');
      loadBackups();
    });
  }).catch(() => {
  })
}

loadBackups();
</script>

<style scoped>
</style>
