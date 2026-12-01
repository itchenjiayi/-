<template>
  <div>
    <div style="display: flex;align-items: center;gap: 10px">
      <el-input
          v-model="keyword"
          style="width: 240px"
          placeholder="按姓名/用户名搜索"
          clearable
          @keyup.enter="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="success" @click="handleAdd">添加操作员</el-button>
    </div>

    <el-table :data="hrs" border stripe style="width: 100%;margin-top: 10px">
      <el-table-column prop="id" label="编号" width="80"/>
      <el-table-column prop="name" label="姓名" width="120"/>
      <el-table-column prop="username" label="用户名" width="140"/>
      <el-table-column prop="phone" label="手机号" width="140"/>
      <el-table-column prop="address" label="联系地址"/>
      <el-table-column label="角色">
        <template #default="scope">
          <template v-if="scope.row.roles && scope.row.roles.length > 0">
            <el-tag
                v-for="role in scope.row.roles"
                :key="role.id"
                size="small"
                style="margin-right: 6px"
            >{{ role.nameZh }}
            </el-tag>
          </template>
          <span v-else style="color: #999">未分配</span>
        </template>
      </el-table-column>
      <el-table-column label="是否启用" width="110">
        <template #default="scope">
          <el-switch
              v-model="scope.row.enabled"
              @change="handleUpdateEnabled(scope.row)"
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

    <div style="display: flex;justify-content: flex-end;margin-top: 10px">
      <el-pagination
          background
          @change="paginationChange"
          :page-sizes="[5,10,20,30,50]"
          layout="sizes,prev, pager, next, jumper, ->, total"
          :total="total"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑操作员' : '添加操作员'" width="50%">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名">
          <el-input v-model="form.name" placeholder="请输入姓名"/>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="登录用户名"/>
        </el-form-item>
        <el-form-item label="密码">
          <el-input
              v-model="form.password"
              type="password"
              show-password
              :placeholder="form.id ? '留空则不修改密码' : '留空则默认 123456'"
          />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号"/>
        </el-form-item>
        <el-form-item label="住宅电话">
          <el-input v-model="form.telephone" placeholder="请输入住宅电话"/>
        </el-form-item>
        <el-form-item label="联系地址">
          <el-input v-model="form.address" placeholder="请输入联系地址"/>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.rids" multiple placeholder="请选择角色" style="width: 100%">
            <el-option
                v-for="role in roleOptions"
                :key="role.id"
                :label="role.nameZh"
                :value="role.id"
            />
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
import {
  getHrByPage,
  getAllHrRoles,
  getHrRoleIds,
  addHr,
  updateHr,
  deleteHrById,
  updateHrRoles
} from "@/api/system/hr.js";

const data = reactive({
  hrs: [],
  total: 0,
  page: 1,
  size: 10,
  keyword: '',
  dialogVisible: false,
  roleOptions: [],
  form: {}
});
const {hrs, total, page, size, keyword, dialogVisible, roleOptions, form} = toRefs(data);

function emptyForm() {
  return {
    id: null,
    name: '',
    username: '',
    password: '',
    phone: '',
    telephone: '',
    address: '',
    enabled: true,
    rids: []
  };
}

function loadHrs() {
  getHrByPage({
    page: page.value,
    size: size.value,
    name: keyword.value
  }).then(res => {
    hrs.value = res.data || [];
    total.value = res.total || 0;
  })
}

function loadRoles() {
  getAllHrRoles().then(res => {
    roleOptions.value = res.data || [];
  })
}

function handleSearch() {
  page.value = 1;
  loadHrs();
}

function handleReset() {
  keyword.value = '';
  page.value = 1;
  loadHrs();
}

function paginationChange(newPage, newSize) {
  page.value = newPage;
  size.value = newSize;
  loadHrs();
}

function handleAdd() {
  form.value = emptyForm();
  dialogVisible.value = true;
}

function handleEdit(row) {
  form.value = {
    id: row.id,
    name: row.name,
    username: row.username,
    password: '',
    phone: row.phone,
    telephone: row.telephone,
    address: row.address,
    enabled: row.enabled,
    rids: []
  };
  getHrRoleIds(row.id).then(res => {
    form.value.rids = res.data || [];
    dialogVisible.value = true;
  })
}

function handleSubmit() {
  if (!form.value.name || !form.value.username) {
    ElMessage.warning('姓名和用户名不能为空');
    return;
  }
  if (form.value.id) {
    updateHr(form.value).then(() => {
      return updateHrRoles(form.value.id, form.value.rids);
    }).then(() => {
      dialogVisible.value = false;
      loadHrs();
    })
  } else {
    addHr(form.value).then(res => {
      const newId = res.data && res.data.id;
      if (newId) {
        return updateHrRoles(newId, form.value.rids);
      }
    }).then(() => {
      dialogVisible.value = false;
      loadHrs();
    })
  }
}

function handleUpdateEnabled(row) {
  updateHr({
    id: row.id,
    name: row.name,
    username: row.username,
    phone: row.phone,
    telephone: row.telephone,
    address: row.address,
    enabled: row.enabled,
    password: null
  }).then(() => loadHrs());
}

function handleDelete(row) {
  ElMessageBox.confirm(
      '此操作将删除操作员【' + row.name + '】，是否继续?',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    deleteHrById(row.id).then(() => loadHrs());
  }).catch(() => {
  })
}

loadRoles();
loadHrs();
</script>

<style scoped>
</style>
