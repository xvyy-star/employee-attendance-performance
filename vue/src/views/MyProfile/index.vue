
<template>
    <div class="MyProfile_1">
        <!-- 页面标题区域 -->
        <div class="page-header">
            <div class="header-content">
                <h1 class="page-title">
                    <UserOutlined class="title-icon" />
                    个人中心
                </h1>
                <p class="page-description">
                    管理您的个人信息、账户设置和偏好配置
                </p>
            </div>
        </div>

        <!-- 主内容区域 -->
        <main class="middle">
            <div class="layout-wrapper">
                <!-- 侧边菜单 -->
                <aside class="sidebar">
                    <a-menu class="profile-menu" v-model:selectedKeys="selectedKey" mode="inline" @click="MenuClick"
                        :default-open-keys="['sub1']">
                        <a-menu-item v-for="(i) in items" :key="i.key" class="menu-item">
                            <component :is="i?.icon" class="menu-icon"></component>
                            <span>{{ i?.label }}</span>
                        </a-menu-item>
                    </a-menu>
                </aside>

                <!-- 内容区域 -->
                <main class="content-area">
                    <div class="content-card">
                        <router-view></router-view>
                    </div>
                </main>
            </div>
        </main>
    </div>
</template>
<script setup>
import { ref, watchEffect, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useStore } from '@/store';
import { UserOutlined, KeyOutlined, HeartOutlined, PayCircleOutlined, AccountBookOutlined, TrophyOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';

const router = useRouter();
const route = useRoute();
const useState = useStore();

const items = ref([{"icon":"UserOutlined","key":"Personal","label":"个人中心","title":"个人中心"},{"icon":"KeyOutlined","key":"ChangePassword","label":"修改密码","title":"修改密码"}]);
// 状态管理
const selectedKey = ref([router.currentRoute.value.name]);

// 菜单点击事件
const MenuClick = ({ item, key, keyPath }) => {
    router.push({
        name: key
    });
};

// 监听路由变化更新选中菜单
watchEffect(() => {
    selectedKey.value = [router.currentRoute.value.name];
});

// 检查登录状态并获取用户信息
const checkLoginAndGetUserInfo = async () => {
    try {
        const isLoggedIn = await useState.IsLogin();
        if (!isLoggedIn) {
            router.push('/login');
            return;
        }
    } catch (error) {
        message.error('获取用户信息失败');
        console.error('Failed to get user info:', error);
    }
};

// 组件挂载时执行
onMounted(() => {
    checkLoginAndGetUserInfo();
});
</script>

<style lang="scss" scoped>
// 颜色变量定义
$text-primary: #333;
$text-secondary: #666;
$text-light: #999;
$border-color: #e8e8e8;
$bg-color: #f7f8fa;
$card-bg: #ffffff;
$shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
$transition: all 0.3s ease;

// 页面容器
.MyProfile_1 {
    width: 100%;
    min-height: 100vh;
   background: $bg-color;
}

// 页面标题区域
.page-header {
    background: #ffffff;
    border-bottom: 1px solid $border-color;
    padding: 32px 0 24px;
    margin-bottom: 24px;

    .header-content {
        max-width: 1600px;
        margin: 0 auto;
        padding: 0 24px;
    }
}

.page-title {
    margin: 0 0 8px 0;
    font-size: 24px;
    font-weight: 600;
    color: #262626;
    display: flex;
    align-items: center;
}

.title-icon {
    margin-right: 12px;
    color: all.$mainBack;
    font-size: 22px;
}

.page-description {
    margin: 0;
    color: #8c8c8c;
    font-size: 14px;
    line-height: 1.5;
}

.middle {
    width: 100%;
    max-width: 1600px;
    margin: 0 auto;
    padding: 0 24px;
    box-sizing: border-box;
}

.layout-wrapper {
    display: flex;
    gap: 24px;
    margin: 0 0 16px;
}

// 侧边栏
.sidebar {
    width: 240px;
    flex-shrink: 0;
}

.profile-menu {
   background: $card-bg;
    border-radius: 12px;
    box-shadow: $shadow;
    padding: 16px 0;
    overflow: hidden;
}

.menu-item {
    transition: $transition;
    height: 48px;
    display: flex;
    align-items: center;
    padding: 0 24px;
    margin: 4px 8px;
    border-radius: 8px;
    border-left: none;

    &:hover {
       background: #f0f8ff;
        color: #1890ff;
    }
}

:deep(.ant-menu-item-selected) {
    background: all.$mainOperaBack !important;
    color: all.$mainOperaColor !important;
    font-weight: 500;
    border-left: 3px solid all.$mainBack;
    border-radius: 0 8px 8px 0;

}

:deep(.ant-menu) {
    background: transparent;
    border: none;
}

.menu-icon {
    margin-right: 12px;
    font-size: 16px;
}

// 内容区域
.content-area {
    flex: 1;
}

.content-card {
    background: $card-bg;
    border-radius: 12px;
    box-shadow: $shadow;
    padding: 24px;
    min-height: 600px;
    transition: $transition;

    &:hover {
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08), 0 3px 6px rgba(0, 0, 0, 0.12);
    }
}

// 响应式设计
@media (max-width: 768px) {
    .page-header {
        padding: 20px 0 16px;
        margin-bottom: 16px;

        .header-content {
            padding: 0 16px;
        }

        .page-title {
            font-size: 20px;

            .title-icon {
                font-size: 18px;
            }
        }

        .page-description {
            font-size: 13px;
        }
    }

    .middle {
        padding: 0 16px;
    }

    .layout-wrapper {
        flex-direction: column;
    }

    .sidebar {
        width: 100%;
        margin-bottom: 20px;
    }

    .profile-menu {
        padding: 8px 0;
    }

    .menu-item {
        padding: 0 16px;
    }

    .content-card {
        padding: 16px;
        min-height: 400px;
    }
}
</style>       
        