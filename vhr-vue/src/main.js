import {createApp} from 'vue'
import {createPinia} from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'
import {menusStore} from "@/stores/index.js";
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, {locale: zhCn})

const mStore = menusStore();

router.beforeEach((to, from, next) => {
    if (to.path === '/') {
        next();
        return;
    }
    const token = window.sessionStorage.getItem("token");
    if (token && window.sessionStorage.getItem("hr")) {
        if (mStore.menus && mStore.menus.length !== 0) {
            next();
        } else {
            mStore.initMenus().then(res => {
                res.forEach(r => {
                    router.addRoute(r);
                })
                next({...to});
            }).catch(() => {
                window.sessionStorage.removeItem('token');
                window.sessionStorage.removeItem('hr');
                next({path: '/', query: {redirect: to.path}});
            })
        }
    } else {
        window.sessionStorage.removeItem('token');
        window.sessionStorage.removeItem('hr');
        next({path: '/', query: {redirect: to.path}});
    }
})

app.mount('#app')
