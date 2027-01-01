<template>
    <div class="Google-Home">
        <header class="google-app-bar">
            <div class="app-bar-left">
                <button class="icon-btn menu-trigger" aria-label="切换菜单" @click="ToggleCollapsed">
                    <MenuUnfoldOutlined v-if="siderCollapsed" />
                    <MenuFoldOutlined v-else />
                </button>
                <div class="product-lockup">
                    <span class="g-logo">
                        <span class="g-blue">G</span>
                        <span class="g-red">o</span>
                        <span class="g-yellow">o</span>
                        <span class="g-blue">g</span>
                        <span class="g-green">l</span>
                        <span class="g-red">e</span>
                    </span>
                    <span class="product-name"></span>
                </div>
            </div>

            <div class="app-bar-middle">
                <div class="search-fake-bar">
                    <span class="search-placeholder">{{ title }}</span>
                </div>
            </div>

            <div class="app-bar-right">
                <div v-if="roleWelcomeText" class="role-welcome">{{ roleWelcomeText }}</div>
                <div class="icon-btn">
                    <component :is="'QuestionCircleOutlined'" />
                </div>
                <div class="icon-btn">
                    <component :is="'AppstoreOutlined'" />
                </div>
                <div class="user-profile-trigger" @mouseenter="showUserCard = true" @mouseleave="hideUserCard">
                    <a-avatar :size="32" :src="SetImgUrl(useState.$state.avatarurl)" class="google-avatar">
                        <template #icon><UserOutlined v-if="!useState.$state.avatarurl" /></template>
                    </a-avatar>
                    <div class="user-hover-card" :class="{ visible: showUserCard }" @mouseenter="keepUserCardVisible" @mouseleave="hideUserCard">
                        <div class="user-details">
                            <p class="name">{{ useState.$state.name || '用户' }}</p>
                            <p class="email">{{ useState.$state.username || '-' }}</p>
                        </div>
                        <a-button block class="sign-out-btn" @click="LoginOut">退出账号</a-button>
                    </div>
                </div>
            </div>
        </header>

        <div class="google-layout-body">
            <button v-if="isNarrow && !siderCollapsed" class="drawer-backdrop" aria-label="关闭菜单" @click="siderCollapsed = true"></button>
            <aside class="google-drawer" :class="{ 'drawer-collapsed': siderCollapsed }">
                <a-menu class="google-nav-list" v-model:selectedKeys="selectedKeys" v-model:openKeys="openKeysArr" :inline-collapsed="siderCollapsed" mode="inline" @openChange="HandleOpenChange">
                    <template v-for="(v, k) in menuList" :key="k">
                        <a-menu-item v-if="!Array.isArray(v)" @click="MenuItemClick(v)" :key="v.path">
                            <template #icon>
                                <component :is="v.meta.icon" />
                            </template>
                            <span>{{ k }}</span>
                        </a-menu-item>

                        <a-sub-menu v-else :key="k">
                            <template #title>
                                <span>
                                    <component :is="v[0].icon" class="submenu-icon" />
                                    <span>{{ k }}</span>
                                </span>
                            </template>
                            <a-menu-item v-for="c in v" :key="c.path" @click="MenuItemClick(c)">
                                <template #icon>
                                    <component :is="c.meta.icon" />
                                </template>
                                <span>{{ c.meta.title }}</span>
                            </a-menu-item>
                        </a-sub-menu>
                    </template>
                </a-menu>
            </aside>

            <main class="google-main-content">
                <div class="content-toolbar">
                    <a-breadcrumb class="google-breadcrumb">
                        <template v-for="(i, idx) in breadcrumbList" :key="idx">
                            <a-breadcrumb-item>{{ i.meta.title }}</a-breadcrumb-item>
                        </template>
                    </a-breadcrumb>
                </div>

                <div class="content-card-surface">
                    <router-view v-slot="{ Component }">
                        <transition name="fade-fast" mode="out-in">
                            <component :is="Component" />
                        </transition>
                    </router-view>
                </div>
            </main>
        </div>
    </div>
</template>

<script setup>
import { UserOutlined, MenuFoldOutlined, MenuUnfoldOutlined, QuestionCircleOutlined, AppstoreOutlined } from '@ant-design/icons-vue';
import { SetImgUrl } from '@/utils/auth/index';
import { useStore } from '@/store';

const useState = useStore();
const router = useRouter();
const route = useRoute();
const title = import.meta.env.VITE_WEB_TITLE;

const narrowQuery = window.matchMedia('(max-width: 768px)');
const isNarrow = ref(narrowQuery.matches);
const siderCollapsed = ref(narrowQuery.matches);
const updateNarrowLayout = (event) => { isNarrow.value = event.matches; siderCollapsed.value = event.matches; };
const selectedKeys = ref([]);
const openKeysArr = ref([]);
const menuList = ref([]);
const breadcrumbList = ref([]);
const showUserCard = ref(false);
const hideTimer = ref(null);
const staticMenuRouteNames = new Set(['PersonalCenter', 'ChangePassword']);
const roleWelcomeText = computed(() => {
    switch (useState.$state.backendrole) {
        case 'ADMIN':
            return '系统管理员';
        case 'HR':
            return 'Welcome, HR!';
        case 'DEPT_MANAGER':
            return 'Welcome, Department Manager!';
        default:
            return 'Welcome!';
    }
});

const getParentTitle = (item) => {
    const currentParentTitle = item?.meta?.parentTitle;
    if (item?.name === 'OvertimeList' || currentParentTitle === '考勤打卡管理') {
        return '考勤打卡管理';
    }
    return currentParentTitle;
};

const ToggleCollapsed = () => {
    siderCollapsed.value = !siderCollapsed.value;
    if (siderCollapsed.value) {
        openKeysArr.value = [];
    }
};

const hideUserCard = () => {
    if (hideTimer.value) {
        clearTimeout(hideTimer.value);
    }
    hideTimer.value = setTimeout(() => {
        showUserCard.value = false;
    }, 100);
};

const keepUserCardVisible = () => {
    if (hideTimer.value) {
        clearTimeout(hideTimer.value);
    }
    showUserCard.value = true;
};

const MenuItemClick = (target) => {
    router.push({ name: target.name });
    if (isNarrow.value) siderCollapsed.value = true;
};

const HandleOpenChange = (keys) => {
    if (siderCollapsed.value) {
        openKeysArr.value = [];
        return;
    }
    openKeysArr.value = keys;
};

const LoginOut = async () => {
    const flag = await useState.LoginOut();
    if (flag) router.push({ name: 'Login' });
};

const RefreshMenuList = () => {
    if (router.options?.routes) {
        const homeRoute = router.options.routes.find((item) => item.name == 'Home');
        if (homeRoute?.children) {
            const allowedRouteNames = new Set([
                ...staticMenuRouteNames,
                ...((useState.gettersRouter[useState.$state.backendrole] || []).map((item) => item.name)),
            ]);
            const childrenArr = homeRoute.children.filter((item) => allowedRouteNames.has(item.name) && item.meta?.isShow !== false);
            const newMenuList = childrenArr.reduce((res, item) => {
                const parentTitle = getParentTitle(item);
                if (!parentTitle) {
                    res[item.meta?.title || '未命名'] = item;
                } else {
                    res[parentTitle] ? res[parentTitle].push(item) : (res[parentTitle] = [item]);
                }
                return res;
            }, {});
            menuList.value = newMenuList;
        }
    }
};

onMounted(() => {
    RefreshMenuList();
    narrowQuery.addEventListener('change', updateNarrowLayout);
});
onBeforeUnmount(() => narrowQuery.removeEventListener('change', updateNarrowLayout));

watchEffect(() => {
    RefreshMenuList();
    selectedKeys.value = [route.path];
    const parentTitle = getParentTitle(route);
    if (siderCollapsed.value) {
        openKeysArr.value = [];
    } else if (parentTitle) {
        openKeysArr.value = [parentTitle];
    } else {
        openKeysArr.value = [];
    }
    breadcrumbList.value = route.matched;
});
</script>

<style lang="scss" scoped>
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500&display=swap');

.Google-Home {
    display: flex;
    flex-direction: column;
    height: 100vh;
    width: 100vw;
    font-family: 'Roboto', arial, sans-serif;
    background-color: #fff;
    color: #202124;
}

.google-app-bar {
    height: 64px;
    background-color: #fff;
    border-bottom: 1px solid #dadce0;
    display: flex;
    align-items: center;
    padding: 0 8px;
    flex-shrink: 0;
    z-index: 20;
    position: relative;
}

.app-bar-left {
    display: flex;
    align-items: center;
    width: 240px;
    padding-left: 12px;
}

.menu-trigger {
    border: none;
    padding: 0;
    background: transparent;
    flex-shrink: 0;
    margin-right: 16px;
    color: #5f6368;
}

.product-lockup {
    display: flex;
    align-items: center;
    font-size: 22px;
    line-height: 24px;
    color: #5f6368;
    white-space: nowrap;

    .g-logo {
        font-weight: bold;
        margin-right: 4px;
        letter-spacing: -1px;
    }
    .g-blue { color: #4285f4; }
    .g-red { color: #db4437; }
    .g-yellow { color: #f4b400; }
    .g-green { color: #0f9d58; }

    .product-name {
        color: #5f6368;
        font-size: 18px;
        padding-left: 4px;
        font-weight: 400;
    }
}

.app-bar-middle {
    min-width: 0;
    flex: 1;
    display: flex;
    padding: 0 10px;
    max-width: 720px;
}

.search-fake-bar {
    background: #f1f3f4;
    border-radius: 8px;
    height: 46px;
    width: 100%;
    max-width: 720px;
    display: flex;
    align-items: center;
    padding: 0 16px;
    color: #5f6368;
    overflow: hidden;
    white-space: nowrap;
}

.app-bar-right {
    display: flex;
    align-items: center;
    margin-left: auto;
    padding-right: 10px;
    gap: 8px;
}

.role-welcome {
    color: #5f6368;
    font-size: 14px;
    white-space: nowrap;
}

.icon-btn {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    color: #5f6368;
    font-size: 20px;
}

.user-profile-trigger {
    margin-left: 4px;
    position: relative;
    cursor: pointer;
}

.google-avatar {
    border: 2px solid transparent;
}

.user-hover-card {
    position: absolute;
    top: 40px;
    right: -8px;
    width: 280px;
    background: #fff;
    border: 1px solid #dadce0;
    border-radius: 8px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
    padding: 20px;
    z-index: 100;
    text-align: center;
    opacity: 0;
    visibility: hidden;
    transform: translateY(-10px);
    transition: all 0.2s ease;

    &.visible {
        opacity: 1;
        visibility: visible;
        transform: translateY(0);
    }

    .name {
        font-weight: 500;
        font-size: 16px;
        color: #202124;
        margin-bottom: 4px;
    }

    .email {
        font-size: 14px;
        color: #5f6368;
        margin-bottom: 20px;
    }
}

.google-layout-body {
    display: flex;
    flex: 1;
    overflow: hidden;
}

.google-drawer {
    width: 256px;
    background: #fff;
    display: flex;
    flex-direction: column;
    padding-top: 8px;
    transition: width 0.2s;
    overflow-y: auto;

    &.drawer-collapsed {
        width: 72px;
    }
}

.google-nav-list {
    border-right: none !important;
    background: transparent !important;
    padding-right: 16px;
}

.google-main-content {
    min-width: 0;
    flex: 1;
    background-color: #fff;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

.content-toolbar {
    height: 48px;
    display: flex;
    align-items: center;
    padding: 0 24px;
    border-bottom: 1px solid #f1f3f4;
}

.content-card-surface {
    flex: 1;
    margin: 0;
    padding: 24px;
    overflow: auto;
    background: #fff;
}

.drawer-backdrop { position: fixed; inset: 64px 0 0 240px; border: 0; border-radius: 0; background: rgba(0, 0, 0, .2); z-index: 25; }
@media (max-width: 768px) {
    .app-bar-left { width: auto; padding-left: 0; }
    .app-bar-middle { display: none; }
    .app-bar-right { gap: 4px; padding-right: 0; }
    .app-bar-right > .icon-btn { display: none; }
    .role-welcome { font-size: 12px; }
    .google-drawer { position: fixed; top: 64px; bottom: 0; left: 0; width: 240px; z-index: 30; }
    .google-drawer.drawer-collapsed { width: 0; visibility: hidden; }
    .content-card-surface { padding: 8px; }
    .content-toolbar { padding: 0 20px; flex-shrink: 0; }
}

.fade-fast-enter-active,
.fade-fast-leave-active {
    transition: opacity 0.15s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
    opacity: 0;
}
</style>
