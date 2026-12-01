<template>
  <div>
    <div style="display: flex;align-items: center;gap: 10px">
      <el-input v-model="newRole.name" style="width: 200px" placeholder="ROLE_xxx"/>
      <el-input v-model="newRole.nameZh" style="width: 200px" placeholder="权限组中文名"/>
      <el-button type="primary" @click="handleAdd">添加</el-button>
      <el-button @click="loadRoles">刷新</el-button>
    </div>

    <el-table :data="roles" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="id" label="编号" width="100"/>
      <el-table-column prop="name" label="角色英文名"/>
      <el-table-column prop="nameZh" label="角色中文名"/>
      <el-table-column label="操作" width="280">
        <template #default="scope">
          <el-button size="small" type="success" @click="handleAssign(scope.row)">分配权限</el-button>
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="编辑权限组" width="40%">
      <el-form :model="editRole" label-width="100px">
        <el-form-item label="英文名">
          <el-input v-model="editRole.name" placeholder="ROLE_xxx"/>
        </el-form-item>
        <el-form-item label="中文名">
          <el-input v-model="editRole.nameZh" placeholder="权限组中文名"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate(editRole)">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="menuDialogVisible" title="分配菜单权限" width="40%">
      <div v-if="menuTree.length === 0" style="color: #999">暂无菜单数据</div>
      <el-tree
          v-else
          ref="treeRef"
          :data="menuTree"
          node-key="id"
          show-checkbox
          check-strictly
          default-expand-all
          :props="{label: 'name', children: 'children'}"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMenus">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {nextTick, reactive, ref, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getAllRoles,
  addRole,
  updateRole,
  deleteRoleById,
  getRoleMenus,
  updateRoleMenus
} from "@/api/system/role.js";

const treeRef = ref(null);
const data = reactive({
  roles: [],
  menuTree: [],
  currentRoleId: null,
  dialogVisible: false,
  menuDialogVisible: false,
  newRole: {name: '', nameZh: ''},
  editRole: {}
});
const {roles, menuTree, currentRoleId, dialogVisible, menuDialogVisible, newRole, editRole} = toRefs(data);

// 把后端返回的扁平菜单列表组装成树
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

function loadRoles() {
  getAllRoles().then(res => {
    roles.value = res.data || [];
  })
}

function handleAdd() {
  if (!newRole.value.name || !newRole.value.nameZh) {
    ElMessage.warning('请填写权限组英文名和中文名');
    return;
  }
  addRole(newRole.value).then(() => {
    newRole.value = {name: '', nameZh: ''};
    loadRoles();
  })
}

function handleEdit(row) {
  editRole.value = {...row};
  dialogVisible.value = true;
}

function handleUpdate(row) {
  updateRole(row).then(() => {
    dialogVisible.value = false;
    loadRoles();
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除权限组【' + row.nameZh + '】，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteRoleById(row.id).then(() => loadRoles());
  }).catch(() => {
  })
}

function handleAssign(row) {
  currentRoleId.value = row.id;
  getRoleMenus(row.id).then(res => {
    menuTree.value = buildTree(res.data.menus || []);
    menuDialogVisible.value = true;
    nextTick(() => {
      treeRef.value?.setCheckedKeys(res.data.menuIds || []);
    })
  })
}

function handleSaveMenus() {
  const checked = treeRef.value?.getCheckedKeys() || [];
  updateRoleMenus(currentRoleId.value, checked).then(() => {
    menuDialogVisible.value = false;
  })
}

loadRoles();
</script>

<style scoped>
</style>
