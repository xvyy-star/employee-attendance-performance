<template>
    <div class="ChangePassword CreateTemplate">
        <p class="title">修改密码</p>
        <a-divider />
        <a-form ref="formRef" :model="formData" :rules="formRules" v-bind="layout" @finish="UpdatePassWord">
            <a-form-item label="新密码" name="password">
                <a-input v-model:value="formData.password" allowClear placeholder="请输入密码" />
            </a-form-item>
            <a-form-item label="确认新密码" name="newPassword">
                <a-input v-model:value="formData.newPassword" allowClear placeholder="请再次输入密码" />
            </a-form-item>
            <a-form-item :wrapper-col="{ offset: 4, span: 10 }">
                <a-button type="primary" html-type="submit">修改密码</a-button>
            </a-form-item>
        </a-form>
    </div>
</template>

<script setup>
import { useStore } from '@/store';
import { POST } from '@/utils/axios';
import { message } from 'ant-design-vue';
const useState = useStore();
// form
const formRef = ref(null);
const formData = reactive({});
const formRules = {
    password: [
        {
            required: true,
            message: '请输入密码!',
            trigger: 'blur',
        }
    ],
    newPassword: [
        {
            required: true,
            message: '请再次输入密码!',
            trigger: 'blur',
        }
    ],
};
const layout = {
    labelCol: { style: { width: '100px' } },
    wrapperCol: { span: 6 },
};
// 修改密码
const UpdatePassWord = async (value) => {
    if (value.password !== value.newPassword) {
        return message.error('两次密码不一致!');
    }
    let resultRes = await POST(`/${useState.GetReqUrl()}/update`, {
        password: value.password
    });
    let { code, msg } = resultRes;
    if (code != 0) return message.error(msg || '修改失败');
    formData.password = ''
    formData.newPassword = ''
    message.success('修改成功');
}
</script>

<style lang="scss" scoped>
.ChangePassword {
    min-height: 100%;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    padding: 24px 0;

    .title {
        font-size: 24px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 8px;
        line-height: 1.4;
        padding: 0 24px;
    }
    :deep(.ant-divider) {
        margin: 16px 0 24px 0;
        border-color: #e5e7eb;
    }

    :deep(.ant-form) {
        flex: 1;
        padding: 0 24px;
        box-sizing: border-box;
    }

    :deep(.ant-form-item) {
        margin-bottom: 24px;
    }

    :deep(.ant-form-item-control) {
        width: 100%;
    }

    :deep(.ant-input-affix-wrapper) {
        min-height: 42px;
        display: flex;
        align-items: center;
        padding: 0 12px;
        border-radius: 4px;
    }

    :deep(.ant-input-affix-wrapper .ant-input) {
        border: none !important;
        background: transparent !important;
        box-shadow: none !important;
        padding: 0 0 0 8px !important;
        height: auto;
        line-height: 1.6;
    }

    :deep(.ant-input-affix-wrapper .ant-input:focus) {
        box-shadow: none !important;
    }
}
</style>
