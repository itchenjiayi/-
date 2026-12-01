<template>
  <div>
    <el-container>
      <el-header style="background-color: #02adff;align-items: center;display: flex;justify-content: space-between">
        <div style="font-family: 华文行楷;font-size: 30px">微人事</div>
        <div>
          <el-dropdown style="cursor:pointer;" @command="menuHandle">
    <span class="el-dropdown-link" style="display: flex;align-items: center">
      {{ hr.name }}
      <img :src="hr.userface" style="width: 48px;height: 48px;border-radius: 24px" alt="">
    </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="usercenter">个人中心</el-dropdown-item>
                <el-dropdown-item command="settings">设置</el-dropdown-item>
                <el-dropdown-item command="logout" divided>注销登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu router>
            <template v-for="(menu,indexi) in menus">
              <el-sub-menu :index="indexi+''" v-if="!menu.hidden" :key="indexi">
                <template #title>
                  <el-icon>
                    <avatar/>
                  </el-icon>
                  <span>{{ menu.name }}</span>
                </template>
                <el-menu-item :index="child.path" v-for="(child,indexj) in menu.children" :key="indexj">{{
                    child.name
                  }}
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </el-aside>
        <el-main>
          <el-breadcrumb :separator-icon="ArrowRight" v-if="proxy.$router.currentRoute.value.path!='/home'">
            <el-breadcrumb-item :to="{ path: '/home' }">主页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ proxy.$router.currentRoute.value.meta.title || proxy.$router.currentRoute.value.name }}</el-breadcrumb-item>
          </el-breadcrumb>
          <div v-if="proxy.$router.currentRoute.value.path=='/home'" style="font-size: 35px;font-family: 华文行楷;color: red;text-align: center">欢迎来到微人事脚手架！</div>
          <RouterView/>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>
<script setup>
import {ArrowRight, Avatar} from '@element-plus/icons-vue'
import {RouterView} from 'vue-router'
import {getCurrentInstance, reactive, toRefs} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {logout} from "@/api/login.js";
import {menusStore} from "@/stores/index.js";

const mStore = menusStore();
const {proxy} = getCurrentInstance();

const data = reactive({
  hr: JSON.parse(window.sessionStorage.getItem("hr")),
  menus: mStore.menus,
})
const {hr, menus} = toRefs(data);

function menuHandle(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm(
        '此操作将注销登录，是否继续?',
        '提示',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning',
        }
    )
        .then(() => {
          logout().then(res => {
            window.sessionStorage.removeItem('token');
            window.sessionStorage.removeItem('hr');
            proxy.$router.replace('/');
            mStore.clearMenus();
          })
        })
        .catch(() => {
          ElMessage.info('已取消操作')
        })
  }
}
</script>
