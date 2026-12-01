import {defineStore} from 'pinia'
import {loadMenus} from "@/api/menus.js";
import HomeView from "@/views/HomeView.vue";

const modules = import.meta.glob('@/views/**/*.vue');

export const menusStore = defineStore('menus', {
    state: () => (
        {
            menus: []
        }
    ),
    actions: {
        clearMenus() {
            this.menus = [];
        },
        async initMenus() {
            const res = await loadMenus();
            this.menus = res.data;
            return formatMenus(res.data);
        },
    }
})

function formatMenus(menus) {
    let result = [];
    menus.forEach(menu => {
        let {path, name, children, component} = menu;
        if (children && children instanceof Array) {
            children = formatMenus(children);
        }
        let formatM = {
            path: path,
            name: 'menu-' + (menu.id != null ? menu.id : path),
            meta: {title: name},
            children: children,
            component: loadView(component)
        }
        result.push(formatM);
    })
    return result;
}

function loadView(viewPath) {
    if (viewPath == '/src/views/HomeView.vue') {
        return HomeView;
    } else {
        return modules[viewPath];
    }
}
