<template>
    <div class="Menu">
        <div class="contentTop">
            <div class="contentTop-content">
                <div class="left">
                    <p class="left-name" @click="CommonClick('账号登录')">账号登录</p>
                    <a-divider type="vertical" />
                    <p class="left-name" @click="CommonClick('注册')">注册</p>
                </div>
                <div class="right">
                    <a-avatar size="small" :src="SetImgUrl(useState.$state.avatarurl)" />
                    <p class="right-name">{{ useState.$state.name ? useState.$state.name : '请登录' }}</p>
                    <a-divider type="vertical" />
                    <p class="right-name" v-if="useState.$state.name" @click="CommonClick('登出')">登出</p>
                    <a-divider type="vertical" v-if="useState.$state.name" />
                    <p class="right-name" @click="CommonClick('我的资料')">我的资料</p>
                </div>
            </div>
        </div>
        <div class="contentBottom">
            <div class="contentBottom-content">
                <p class="contentBottom-title">
                    <i>
                        <img src="../../assets/image/logo1.png" alt />
                    </i>
                    {{ title }}
                </p>
                <div class="contentBottom-menu">
                    <div class="contentBottom-menu-item" @click="CommonClick('首页')">
                        <p class="contentBottom-menu-item-name">首页</p>
                    </div>


                    <div class="contentBottom-menu-item" @click="CommonClick('业务')">
                        <p class="contentBottom-menu-item-name">业务</p>
                    </div>


                    <div class="contentBottom-menu-item" @click="CommonClick('在线沟通')">
                        <p class="contentBottom-menu-item-name">在线沟通</p>
                    </div>


                    <div class="contentBottom-menu-item" @click="CommonClick('公告')">
                        <p class="contentBottom-menu-item-name">公告</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div class="contentBottomBack" v-show="contentBottomFlag"></div>
</template>
<script setup>
import { message } from 'ant-design-vue';
import { SetImgUrl } from '@/utils/auth/index';
import { useStore } from '@/store';
const useState = useStore();
const router = useRouter();
const title = import.meta.env.VITE_WEB_TITLE;
const contentBottomFlag = ref(false);
const LeftMouseenter = (e) => {
    contentBottomFlag.value = true;
};
const contentMouseleave = (e) => {
    contentBottomFlag.value = false;
};
// 处理点击跳转
const CommonClick = (name) => {
    switch (name) {
        case '首页':
            router.push('/index');
            break;
        case '账号登录':
            router.push('/login');
            break;
        case '注册':
            router.push('/register');
            break;
        case '公告':
            router.push('/announcement');
            break;
        case '我的资料':
            DisLogin();
            router.push('/myProfile');
            break;
        case '智能办公':
            DisLogin();
            router.push('/zhiNengDaYi');
            break;
        case '关于我们':
            router.push('/abouts');
            break;
        case '登出':
            if (useState.$state.username == '' || useState.$state.username == undefined) return;
            useState.LoginOut().then((res) => {
                if (res) {
                    message.success('已登出');
                    router.push('/index');
                }
            });
            break;

        case '在线沟通':
            DisLogin();
            router.push('/customerService');
            break;



        case '业务':
            DisLogin();
            router.push('/rests');
            break;

    }
};
const DisLogin = async () => {
    let resultRes = await useState.IsLogin();
    if (!resultRes) return router.push('/login');
};
</script>
<style lang="scss" scoped>
.Menu {
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    z-index: 999;
    background: #f5f4f1;

    .contentTop {
        width: 100%;
        background: linear-gradient(45deg, #0e90d5, #3032a2) !important;
        background-size: cover;

        &-content {
            width: 85%;
            height: 50px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            color: #fff;
            margin: 0 auto;

            .left {
                height: 100%;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 12px;
                font-weight: 500;

                cursor: pointer;

                &-name {
                    line-height: 50px;
                    margin: 0 5px;
                }
            }

            .right {
                display: flex;
                align-items: center;
                font-size: 12px;
                cursor: pointer;
                font-weight: 500;

                &-name {
                    line-height: 50px;
                    margin: 0 5px;
                }
            }
        }
    }

    .contentBottom {
        width: 100%;
        height: 92px;
        box-sizing: border-box;
        display: flex;
        align-items: center;
        justify-content: space-between;
        background: #fff;
        position: relative;

        &-title {
            display: block;
            transition: all 0.3s ease;
            cursor: pointer;

            &:hover {
                transform: scale(1.05);
                text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }

            img {
                height: 42px;
                width: 42px;
                padding-right: 5px;
            }

            display: flex;
            align-items: center;
            color: #2a2134;
            font-weight: bold;
            font-size: 32px;
            letter-spacing: 1px;
            text-align: center;
        }

        &-content {
            width: 85%;
            height: 100%;
            margin: 0 auto;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        &-menu {
            display: flex;
            align-items: center;
            justify-content: space-between;

            &-item {
                cursor: pointer;
                padding: 0 16px;
                transition: all 0.3s ease;
                border-radius: 4px;
                height: 40px;
                display: flex;
                align-items: center;

                &:hover {
                    background-color: rgba(12, 89, 219, 0.1);
                    transform: translateX(5px);
                    color: #0c59db;
                }

                &-name {
                    color: #272727;
                    font-size: 16px;
                    font-weight: 600;
                }
            }
        }
    }
}
</style>