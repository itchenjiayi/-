import {createRouter, createWebHistory} from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginView from "@/views/LoginView.vue";

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            name: '登录',
            component: LoginView,
            hidden: true
        },
        {
            path: '/home',
            name: '首页',
            component: HomeView
        }
    ]
})

export default router
