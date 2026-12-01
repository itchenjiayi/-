<template>
  <div>
    <div>
      <el-button type="primary" @click="handleAdd">添加部门</el-button>
      <el-button @click="loadDepartments">刷新</el-button>
    </div>
    <el-table
        :data="treeData"
        row-key="id"
        border
        :tree-props="{ children: 'children' }"
        style="width: 100%;margin-top: 10px"
    >
      <el-table-column prop="name" label="部门名称"/>
      <el-table-column prop="id" label="编号" width="100"/>
      <el-table-column prop="depPath" label="层级路径"/>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑部门' : '添加部门'" width="40%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="部门名称">
          <el-input v-model="form.name" placeholder="请输入部门名称"/>
        </el-form-item>
        <el-form-item label="上级部门">
          <el-select v-model="form.parentId" placeholder="不选则为顶级部门" clearable style="width: 100%">
            <el-option v-for="dep in departments" :key="dep.id" :label="dep.name" :value="dep.id"/>
          </el-select>
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="form.enabled" inline-prompt active-text="是" inactive-text="否"/>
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
import {getDepartments, addDepartment, updateDepartment, deleteDepartmentById} from "@/api/system/department.js";

const data = reactive({
  departments: [],
  treeData: [],
  dialogVisible: false,
  form: {name: '', parentId: null, enabled: true}
})
const {departments, treeData, dialogVisible, form} = toRefs(data);

// 把扁平列表按 parentId 组装成树，供 el-table 的树形展示使用
function buildTree(list) {
  const map = new Map();
  list.forEach(item => map.set(item.id, {...item, children: []}));
  const roots = [];
  map.forEach(item => {
    if (item.parentId && map.has(item.parentId)) {
      map.get(item.parentId).children.push(item);
    } else {
      roots.push(item);
    }
  });
  map.forEach(item => {
    if (item.children.length === 0) {
      delete item.children;
    }
  });
  return roots;
}

function loadDepartments() {
  getDepartments().then(res => {
    departments.value = res.data || [];
    treeData.value = buildTree(departments.value);
  })
}

function handleAdd() {
  form.value = {name: '', parentId: null, enabled: true};
  dialogVisible.value = true;
}

function handleEdit(row) {
  form.value = {id: row.id, name: row.name, parentId: row.parentId, enabled: row.enabled};
  dialogVisible.value = true;
}

function handleUpdate(row) {
  // 只回传实体字段，避免把树形用的 children 一起提交
  const department = {
    id: row.id,
    name: row.name,
    parentId: row.parentId,
    depPath: row.depPath,
    enabled: row.enabled,
    isParent: row.isParent
  };
  updateDepartment(department).then(() => loadDepartments());
}

function handleSubmit() {
  if (!form.value.name) {
    ElMessage.warning('请输入部门名称');
    return;
  }
  const action = form.value.id ? updateDepartment(form.value) : addDepartment(form.value);
  action.then(() => {
    dialogVisible.value = false;
    loadDepartments();
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除【' + row.name + '】部门，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteDepartmentById(row.id).then(() => loadDepartments());
  }).catch(() => {
  })
}

loadDepartments();
</script>

<style scoped>
</style>
