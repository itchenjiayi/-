<template>
  <el-card shadow="never" class="dist-card">
    <template #header>
      <span>{{ title }}</span>
    </template>
    <el-empty v-if="!list.length" description="暂无数据" :image-size="60"/>
    <div v-else>
      <div v-for="item in list" :key="item.name" class="dist-row">
        <span class="dist-name" :title="item.name">{{ item.name }}</span>
        <div class="dist-bar-wrap">
          <div class="dist-bar" :style="{width: percent(item.value)}"></div>
        </div>
        <span class="dist-value">{{ item.value }}{{ unit }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import {computed} from "vue";

const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  items: {
    type: Array,
    default: () => []
  },
  unit: {
    type: String,
    default: ''
  }
});

const list = computed(() => (props.items || []).filter(i => i != null));

const maxValue = computed(() => {
  let max = 0;
  list.value.forEach(i => {
    const v = Number(i.value || 0);
    if (v > max) {
      max = v;
    }
  });
  return max || 1;
});

function percent(value) {
  const ratio = Number(value || 0) / maxValue.value;
  return Math.max(ratio * 100, 2) + '%';
}
</script>

<style scoped>
.dist-card {
  height: 100%;
}

.dist-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.dist-name {
  width: 96px;
  flex-shrink: 0;
  color: #606266;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dist-bar-wrap {
  flex: 1;
  background: #f0f2f5;
  border-radius: 4px;
  height: 14px;
  overflow: hidden;
}

.dist-bar {
  height: 100%;
  border-radius: 4px;
  background: linear-gradient(90deg, #409eff, #79bbff);
  transition: width 0.3s;
}

.dist-value {
  width: 56px;
  text-align: right;
  font-weight: bold;
  color: #303133;
  font-size: 13px;
  flex-shrink: 0;
}
</style>
