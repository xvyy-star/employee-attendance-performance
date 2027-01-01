<template>
    <div class="Login">
        <img src="@/assets/image/vid.jpg" alt="" class="rightBack">
        <div class="Login-box">
            <div class="content">
                <h2>立 即 登 录</h2>
                <a-form :model="loginForm" @finish="LoginFinish">
                    <a-form-item name="username">
                        <a-input class="box" v-model:value="loginForm.username" placeholder="请输入账号"></a-input>
                    </a-form-item>
                    <a-form-item name="password">
                        <a-input-password class="box" v-model:value="loginForm.password" type="password"
                            placeholder="请输入密码"></a-input-password>
                    </a-form-item>
                    <a-form-item name="password">
                        <div class="verificationCode">
                            <a-input class="box" v-model:value="loginForm.captcha">
                            </a-input>
                            <div class="verificationCode-code" @click="GetVerificationCode">
                                <p class="verificationCode-code-content" v-if="codeBase64 == ''">点击获取验证码</p>
                                <img :src="codeBase64" v-else>
                            </div>
                        </div>
                    </a-form-item>
                    <a-form-item>
                        <a-button class="loginBtn mainOpera" html-type="submit">登陆</a-button>
                    </a-form-item>
                </a-form>
                <div class="content-footer">
                    <div class="content-footer-goRegister" @click="GoRegister">
                        <p>前往注册</p>
                        <RightOutlined />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import verify from '@/utils/verify';
import { ClearReactiveObj } from '@/utils/func';
import { useStore } from '@/store';
import { POST } from '@/utils/axios';
import { message } from 'ant-design-vue';
const useState = useStore();
const router = useRouter();
const route = useRoute();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
const loginForm = reactive({});
const codeBase64 = ref('');
const verificationCodeData = reactive({});
// 获取账号登录验证码
const GetVerificationCode = async () => {
    let resultObj = await useState.GetCodeImage();
    Object.assign(verificationCodeData, resultObj);
    codeBase64.value = 'data:image/jpeg;base64,' + resultObj.img;
}
// 提交注册
const LoginFinish = async () => {
    const resultFlag = await useState.Login(Object.assign(loginForm, {
        key: verificationCodeData?.uuid
    }));
    if (resultFlag === true) {
        router.push('/index')
        message.success({ content: '登录成功!' });
    } else {
        message.error({ content: resultFlag + '!' })
    }
}
// 前往注册
const GoRegister = () => {
    router.push('/register');
}
</script>
<style lang="scss" scoped>
$bgcolor: #0c59db;
$hovercolor: #3032A2;



.Login {
    width: 100%;
    min-height: 80vh;

    background: url(@/assets/image/3.jpg);
    position: relative;

    &::before {
        content: '';
        position: absolute;
        width: 100%;
        height: 100%;
        top: 0;
        left: 0;
        z-index: 0;
        background: #131c34;
        opacity: 0.8;
    }

    &-box {
        width: 70%;
        margin: 100px auto;
        display: flex;
        align-items: stretch;
    }

    .content {
        width: 38%;
        background: #fff;
        background-size: cover;
        display: flex;
        margin-left: 52%;
        flex-direction: column;
        box-sizing: border-box;
        padding: 40px 40px 70px;
        z-index: 20;
        position: relative;

        &::after {
            border-color: #0c59db transparent transparent #3032A2;
            content: "";
            position: absolute;
            border-width: 12px 12px 12px 12px;
            height: 64px;
            width: 64px;
            border-style: solid;
            top: 0;
            opacity: 0.75;
            left: 0;
        }

        &::before {
            position: absolute;
            content: "";
            border-width: 12px 12px 12px 12px;
            border-color: #0c59db #3032A2 transparent transparent;
            top: 0;
            right: 0;
            height: 64px;
            width: 64px;
            border-style: solid;
            opacity: 0.75;
        }

        :deep(.ant-form) {
            padding: 0;
        }

        h2 {
            font-size: 38px;
            margin: 0 auto;
            margin-bottom: 50px;
        }

        .box {
            outline: none;
            width: 100%;
            height: 50px;
            padding: 0 20px;
            margin-right: 15px;
            font-size: 14px;
            border: 1px solid #dfdce6;
            border-radius: 5px;

            &:hover {
                border-color: $bgcolor;
            }

        }

        &-footer {
            display: flex;
            flex-direction: column;

            &-goRegister {
                display: flex;
                cursor: pointer;

                >p {
                    margin-right: 5px;
                }
            }
        }

        .loginBtn {
            width: 100%;
            height: 50px;
            background-color: $bgcolor;
            font-weight: 600;
            outline: none;
            border: none;
            border-radius: 5px;
            color: #fff;

            &:hover {
                background-color: $hovercolor;
            }
        }

        .verificationCode {
            width: 100%;
            display: flex;

            &-code {
                width: 200px;
                height: 50px;
                margin-left: 10px;
                border: 1px solid #eee;
                border-radius: 8px;
                cursor: pointer;
                display: flex;
                align-items: center;
                justify-content: center;

                &-content {
                    font-size: 12px;
                    color: #999;
                }

                >img {
                    width: 100%;
                    height: 100%;

                }
            }
        }
    }

    .rightBack {
        top: 0;
        position: absolute;
        left: 20%;
    }

}
</style>