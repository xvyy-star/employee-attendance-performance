<template>
    <div class="change-password-container">
        <div class="change-password-content">
            <div class="form-container">
                <a-form 
                    ref="passwordForm" 
                    :model="passwordFormState" 
                    name="basic" 
                    layout="vertical"
                    autocomplete="off" 
                    @finish="EditPassword">
                    
                    <div class="form-section">
                        <h3 class="section-title">密码信息</h3>
                        
                        <a-form-item 
                            label="新密码" 
                            name="password" 
                            :rules="[
                                { required: true, message: '请输入新密码!' },
                                { min: 6, message: '密码长度至少6位!' }
                            ]">
                            <a-input-password 
                                v-model:value="passwordFormState.password" 
                                placeholder="请输入新密码（至少6位）"
                                size="large" />
                        </a-form-item>
                        
                        <a-form-item 
                            label="确认新密码" 
                            name="newPassword" 
                            :rules="[
                                { required: true, message: '请确认新密码!' },
                                { min: 6, message: '密码长度至少6位!' }
                            ]">
                            <a-input-password 
                                v-model:value="passwordFormState.newPassword" 
                                placeholder="请再次输入新密码"
                                size="large" />
                        </a-form-item>
                    </div>
                    
                    <div class="form-actions">
                        <a-button type="primary" html-type="submit" size="large" :loading="loading">
                            修改密码
                        </a-button>
                        <a-button size="large" @click="ResetForm">
                            重置
                        </a-button>
                    </div>
                </a-form>
            </div>
        </div>
    </div>
</template>

<script setup>
import { LockOutlined } from '@ant-design/icons-vue';
import { ClearReactiveObj } from '@/utils/func';
import { POST } from '@/utils/axios';
import { message } from "ant-design-vue"
import { useStore } from '@/store';
import { userPath } from "@/utils/const/reqUrlPath.js"
const userStore = useStore();
const passwordForm = ref();
const loading = ref(false);
const passwordFormState = reactive({
    password: '',
    newPassword: '',
});

// 修改密码
const EditPassword = async (value) => {
    if (value.password !== value.newPassword) {
        return message.error('两次密码不一致!');
    }
    
    if (value.password.length < 6) {
        return message.error('密码长度至少6位!');
    }
    
    loading.value = true;
    try {
        const { code } = await POST(`/${userPath}/update`, {
            id: userStore.$state.userid,
            password: value.password
        });
        if (code != 0) {
            message.error('修改失败');
            return;
        }
        passwordForm.value.resetFields();
        message.success('修改成功');
    } catch (error) {
        message.error('网络请求失败，请稍后重试');
        console.error('修改密码失败:', error);
    } finally {
        loading.value = false;
    }
}

// 重置表单
const ResetForm = () => {
    passwordForm.value.resetFields();
    message.info('表单已重置');
}
</script>

<style lang="scss" scoped>
.change-password-container {
    width: 100%;
    // min-height: 100vh;
    .change-password-content {
        background: #ffffff;
        border-radius: 8px;
        overflow: hidden;
    }
}

.form-container {
    padding: 32px;
    max-width: 600px;
    margin: 0 auto;

    .form-section {
        margin-bottom: 32px;

        .section-title {
            margin: 0 0 24px 0;
            font-size: 18px;
            font-weight: 600;
            color: #262626;
            padding-bottom: 8px;
            border-bottom: 2px solid all.$mainBack;
            display: inline-block;
        }
    }

    .form-actions {
        text-align: center;
        padding-top: 24px;
        border-top: 1px solid #f0f0f0;

        .ant-btn {
            min-width: 120px;
            height: 40px;
            margin: 0 8px;
            font-weight: 500;
        }
    }
}

// 表单项样式
:deep(.ant-form) {
    .ant-form-item {
        margin-bottom: 24px;

        .ant-form-item-label > label {
            font-weight: 500;
            color: #262626;
            font-size: 14px;
        }
    }
}

// 密码输入框样式
:deep(.ant-input-password) {
    border-radius: 6px;
    border-color: #d9d9d9;
    transition: all 0.2s ease;

    &:focus {
        border-color: all.$mainBack;
        box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
    }

    &:hover {
        border-color: all.$mainBack;
    }

    .ant-input {
        border-radius: 6px;
        border: none;
        box-shadow: none;

        &:focus {
            border: none;
            box-shadow: none;
        }
    }
}

// 按钮样式
:deep(.ant-btn) {
    border-radius: 6px;
    font-weight: 500;
    transition: all 0.2s ease;

    &.ant-btn-primary {
        background: all.$mainOperaBack;
        border-color: all.$mainOperaBack;
        color: all.$mainOperaColor;

        &:hover {
            background: all.$hoverOperaBack;
            border-color: all.$hoverOperaBack;
            color: all.$hoverOperaColor;
        }

        &:focus {
            background: all.$mainOperaBack;
            border-color: all.$mainOperaBack;
            color: all.$mainOperaColor;
        }
    }

    &:not(.ant-btn-primary) {
        background: #ffffff;
        border-color: #d9d9d9;
        color: #262626;

        &:hover {
            border-color: all.$mainOperaBack;
            color: all.$mainOperaBack;
        }
    }
}

// 安全提示信息
.security-tips {
    background: #e6f7ff;
    border: 1px solid #91d5ff;
    border-radius: 6px;
    padding: 16px;
    margin-top: 24px;

    .tips-title {
        font-weight: 600;
        color: all.$mainBack;
        margin-bottom: 8px;
    }

    .tips-list {
        margin: 0;
        padding-left: 20px;

        li {
            color: #595959;
            line-height: 1.6;
            margin-bottom: 4px;
        }
    }
}

// 响应式优化
@media (max-width: 768px) {
    .change-password-container {
        padding: 12px;

        .change-password-header {
            padding: 16px;
            margin-bottom: 12px;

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

        .form-container {
            padding: 20px;

            .form-section {
                margin-bottom: 24px;

                .section-title {
                    font-size: 16px;
                    margin-bottom: 16px;
                }
            }

            .form-actions {
                .ant-btn {
                    width: 100%;
                    margin: 8px 0;
                    min-width: auto;
                }
            }
        }
    }
}
</style>