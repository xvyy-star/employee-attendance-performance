<template>
    <div class="Register">
        <img src="@/assets/image/vid.jpg" alt class="rightBack" />
        <div class="Register-box">
            <div class="content">
                <h2>注 册</h2>
                <a-form
                    v-bind="{
                    labelCol: {
                        span: 5,
                    },
                    wrapperCol: {

                    }
                }"
                    :model="registerForm"
                    :rules="registerRules"
                    @finish="RegisterFinish"
                >
                    <a-form-item name="username">
                        <a-input class="box" v-model:value="registerForm.username" placeholder="请输入账号"></a-input>
                    </a-form-item>
                    <a-form-item name="password">
                        <a-input-password class="box" v-model:value="registerForm.password" type="password" placeholder="请输入密码"></a-input-password>
                    </a-form-item>
                    <a-form-item name="configPassword">
                        <a-input-password class="box" v-model:value="registerForm.configPassword" type="password" placeholder="请再次输入密码"></a-input-password>
                    </a-form-item>
                    <a-form-item name="name">
                        <a-input class="box" v-model:value="registerForm.name" placeholder="请输入昵称"></a-input>
                    </a-form-item>
                    <a-form-item name="email">
                        <a-input class="box" v-model:value="registerForm.email" placeholder="请输入邮箱"></a-input>
                    </a-form-item>
                    <a-form-item name="phone">
                        <a-input class="box" v-model:value="registerForm.phone" placeholder="请输入手机号"></a-input>
                    </a-form-item>
                    <a-form-item>
                        <a-upload
                            v-model:file-list="registerForm.avatarurl"
                            name="file"
                            list-type="picture-card"
                            class="cover-uploader"
                            :show-upload-list="false"
                            :action="`${apiUrl}/api/file/upload`"
                            :maxCount="1"
                            @change="AvatarurlUploadChange"
                        >
                            <a-image v-if="avatarurlImageUrl" :src="avatarurlImageUrl" :preview="false" />
                            <a-image v-else-if="registerForm.avatarurl" :src="registerForm.avatarurl[0].url" :preview="false" />
                            <div v-else class="coverDefault">
                                <PlusOutlined />
                                <div class="ant-upload-text">上传图片</div>
                            </div>
                        </a-upload>
                    </a-form-item>
                    <a-form-item>
                        <a-button class="registerBtn" html-type="submit">注册</a-button>
                    </a-form-item>
                </a-form>
                <div class="content-footer">
                    <div class="content-footer-back" @click="router.go(-1)">
                        <p>返回</p>
                        <RightOutlined />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { message } from "ant-design-vue";
import verify from "@/utils/verify";
import { ClearReactiveObj } from "@/utils/func";
import { GetAppApiUrl, SetImgUrl } from '@/utils/auth/index';
const apiUrl = GetAppApiUrl();
import { POST } from "@/utils/axios";
import { useStore } from "@/store";
const useState = useStore();
const router = useRouter();
const route = useRoute();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
const registerForm = reactive({});
const registerRules = {
    username: [
        {
            required: true,
            message: "请输入账号!",
            trigger: "blur",
        },
    ],
    password: [
        {
            required: true,
            message: "请输入密码!",
            trigger: "blur",
        },
    ],
    configPassword: [
        {
            required: true,
            trigger: "blur",
            validator: (rule, value) => {
                if (value == registerForm["password"])
                    return Promise.resolve("");
                else return Promise.reject("密码不一致，请重新输入。");
            },
        },
    ],
    name: [
        {
            required: true,
            message: "请输入姓名!",
            trigger: "blur",
        },
    ],
    email: [
        {
            required: true,
            trigger: "blur",
            validator: verify.isEmailNotNull,
        },
    ],
    phone: [
        {
            required: true,
            trigger: "blur",
            validator: verify.isPhoneNotNull,
        },
    ],
};
const avatarurlImageUrl = ref();
const AvatarurlUploadChange = (info) => {
    if (info.file.status === "uploading") {
        return;
    }
    if (info.file.status === "done") {
        // Get this url from response in real world.
        GetBase64(info.file.originFileObj, (base64Url) => {
            avatarurlImageUrl.value = base64Url;
        });
    }
    if (info.file.status === "error") {
        message.error("上传失败！");
    }
};
const GetBase64 = (img, callback) => {
    const reader = new FileReader();
    reader.addEventListener("load", () => callback(reader.result));
    reader.readAsDataURL(img);
};

// 提交注册
const RegisterFinish = async () => {
    const resultFlag = await useState.Register(
        Object.assign({}, registerForm, {
            avatarurl: registerForm.avatarurl
                ? registerForm.avatarurl[0]?.response?.data?.url
                : undefined,
        })
    );
    if (resultFlag == true) {
        message.success({ content: "注册成功！" });
        router.push("/login");
    } else {
        message.error({ content: `${resultFlag}!` });
    }
};
</script>
<style lang="scss" scoped>
$bgcolor: #0c59db;
$hovercolor: #3032a2;

.Register {
    width: 100%;
    min-height: 80vh;

    background: url(@/assets/image/3.jpg);
    position: relative;

    &::before {
        content: "";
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
        width: 50%;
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
            border-color: #0c59db transparent transparent #3032a2;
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
            border-color: #0c59db #3032a2 transparent transparent;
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

            &-back {
                display: flex;
                cursor: pointer;

                > p {
                    margin-right: 5px;
                }
            }
        }

        .registerBtn {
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

                > img {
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