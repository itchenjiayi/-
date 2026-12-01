<template>
  <div>
    <el-alert
        type="warning"
        :closable="false"
        show-icon
        title="当前没有 sys_config 表，配置保存在内存中，重启服务后恢复默认值。"
        style="margin-bottom: 15px"
    />

    <el-row :gutter="15">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>运行环境</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="Java 版本">{{ info.javaVersion }}</el-descriptions-item>
            <el-descriptions-item label="操作系统">{{ info.osName }}</el-descriptions-item>
            <el-descriptions-item label="系统架构">{{ info.osArch }}</el-descriptions-item>
            <el-descriptions-item label="运行目录">{{ info.userDir }}</el-descriptions-item>
            <el-descriptions-item label="服务器时间">{{ info.serverTime }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never">
          <template #header>系统配置</template>
          <el-form :model="form" label-width="120px">
            <el-form-item label="系统名称">
              <el-input v-model="form.systemName"/>
            </el-form-item>
            <el-form-item label="公司名称">
              <el-input v-model="form.company"/>
            </el-form-item>
            <el-form-item label="版本号">
              <el-input v-model="form.version"/>
            </el-form-item>
            <el-form-item label="默认分页大小">
              <el-input v-model="form.pageSize"/>
            </el-form-item>
            <el-form-item label="主题">
              <el-select v-model="form.theme" style="width: 100%">
                <el-option label="light" value="light"/>
                <el-option label="dark" value="dark"/>
              </el-select>
            </el-form-item>
            <el-form-item label="备份保留天数">
              <el-input v-model="form.backupKeepDays"/>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave">保存配置</el-button>
              <el-button @click="handleReset">恢复默认</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import {reactive, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {getSystemCfg, updateSystemCfg, resetSystemCfg} from "@/api/system/cfg.js";

const data = reactive({
  info: {},
  form: {}
});
const {info, form} = toRefs(data);

function loadCfg() {
  getSystemCfg().then(res => {
    info.value = res.data || {};
    form.value = Object.assign({}, res.data && res.data.config);
  })
}

function handleSave() {
  updateSystemCfg(form.value).then(() => loadCfg());
}

function handleReset() {
  ElMessageBox.confirm('此操作将恢复默认配置，是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    resetSystemCfg().then(() => {
      loadCfg();
      ElMessage.success('已恢复默认配置');
    });
  }).catch(() => {
  })
}

loadCfg();
</script>

<style scoped>
</style>
