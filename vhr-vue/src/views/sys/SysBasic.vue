<template>
  <div>
    <el-tabs v-model="activeName">
      <el-tab-pane label="部门管理" name="dept">
        <department-mana></department-mana>
      </el-tab-pane>
      <el-tab-pane label="职位管理" name="position">
        <position-mana></position-mana>
      </el-tab-pane>
      <el-tab-pane label="职称管理" name="joblevel">
        <joblevel-mana></joblevel-mana>
      </el-tab-pane>
      <el-tab-pane label="奖惩规则" name="ecRule">奖惩规则</el-tab-pane>
      <el-tab-pane label="权限组" name="role">
        <role-mana></role-mana>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>

import {reactive, toRefs} from "vue";
import PositionMana from "@/components/system/PositionMana.vue";
import DepartmentMana from "@/components/system/DepartmentMana.vue";
import JoblevelMana from "@/components/system/JoblevelMana.vue";
import RoleMana from "@/components/system/RoleMana.vue";

const data = reactive({
  activeName: 'position'
})

const {activeName} = toRefs(data);

</script>

<style scoped>

</style>
