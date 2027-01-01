<template>
    <div class="personal-container">
        <div class="personal-content">
            <div class="form-container">
                <a-form ref="formRef" :model="formData" :rules="formRules" layout="vertical">
                    <div class="form-section">
                        <h3 class="section-title">基本档案</h3>
                        <a-row :gutter="24">
                            <a-col :span="12">
                                <a-form-item label="账号" name="username">
                                    <a-input v-model:value="formData.username" disabled />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="姓名" name="name">
                                    <a-input
                                        v-model:value="formData.name"
                                        :disabled="!isEditing"
                                        placeholder="请输入姓名"
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="手机号" name="phone">
                                    <a-input
                                        v-model:value="formData.phone"
                                        :disabled="!isEditing"
                                        placeholder="请输入手机号"
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="邮箱" name="email">
                                    <a-input
                                        v-model:value="formData.email"
                                        :disabled="!isEditing"
                                        placeholder="请输入邮箱"
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="性别" name="gender">
                                    <a-select
                                        v-model:value="formData.gender"
                                        :disabled="!isEditing"
                                        allowClear
                                        placeholder="请选择性别"
                                        :options="genderOptions"
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="身份证号" name="idcard">
                                    <a-input
                                        v-model:value="formData.idcard"
                                        :disabled="!isEditing"
                                        placeholder="请输入身份证号"
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="出生日期" name="birthday">
                                    <a-date-picker
                                        v-model:value="formData.birthday"
                                        valueFormat="YYYY-MM-DD"
                                        style="width: 100%"
                                        :disabled="!isEditing"
                                    />
                                </a-form-item>
                            </a-col>
                        </a-row>
                    </div>

                    <div class="form-section">
                        <h3 class="section-title">任职信息</h3>
                        <a-row :gutter="24">
                            <a-col :span="12">
                                <a-form-item label="所属部门">
                                    <a-input v-model:value="formData.departmentname" disabled />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="岗位名称">
                                    <a-input v-model:value="formData.position" disabled />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="职级">
                                    <a-input v-model:value="formData.joblevel" disabled />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="入职日期">
                                    <a-date-picker
                                        v-model:value="formData.entrydate"
                                        valueFormat="YYYY-MM-DD"
                                        style="width: 100%"
                                        disabled
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="薪酬等级">
                                    <a-input v-model:value="formData.salarylevel" disabled />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="员工状态">
                                    <a-input v-model:value="formData.employeestatus" disabled />
                                </a-form-item>
                            </a-col>
                        </a-row>
                    </div>

                    <div class="form-section">
                        <h3 class="section-title">教育与经历</h3>
                        <a-row :gutter="24">
                            <a-col :span="12">
                                <a-form-item label="学历" name="education">
                                    <a-select
                                        v-model:value="formData.education"
                                        :disabled="!isEditing"
                                        allowClear
                                        placeholder="请选择学历"
                                        :options="educationOptions"
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="12">
                                <a-form-item label="专业" name="major">
                                    <a-input
                                        v-model:value="formData.major"
                                        :disabled="!isEditing"
                                        placeholder="请输入专业"
                                    />
                                </a-form-item>
                            </a-col>
                            <a-col :span="24">
                                <a-form-item label="工作经历" name="workexperience">
                                    <a-textarea
                                        v-model:value="formData.workexperience"
                                        :disabled="!isEditing"
                                        :rows="4"
                                        placeholder="请输入工作经历、项目经历或个人专长"
                                    />
                                </a-form-item>
                            </a-col>
                        </a-row>
                    </div>

                    <div class="form-section">
                        <h3 class="section-title">头像设置</h3>
                        <a-form-item label="个人头像">
                            <a-upload
                                class="avatar-uploader"
                                name="file"
                                :action="`${apiUrl}/api/file/upload`"
                                list-type="picture-card"
                                :show-upload-list="false"
                                :max-count="1"
                                :disabled="!isEditing"
                                @change="UploadChange"
                            >
                                <img
                                    v-if="imageUrl === '' && formData.avatarurl"
                                    class="avatar-image"
                                    :src="SetImgUrl(formData.avatarurl)"
                                    alt="avatar"
                                />
                                <img v-else-if="imageUrl" class="avatar-image" :src="imageUrl" alt="avatar" />
                                <div v-else class="upload-placeholder">
                                    <PlusOutlined />
                                    <div class="upload-text">上传头像</div>
                                </div>
                            </a-upload>
                        </a-form-item>
                    </div>
                </a-form>

                <div class="form-actions">
                    <a-space>
                        <a-button v-if="!isEditing" type="primary" size="large" @click="StartEdit">
                            编辑资料
                        </a-button>
                        <template v-else>
                            <a-button type="primary" size="large" @click="Save" :loading="saving">
                                保存资料
                            </a-button>
                            <a-button size="large" @click="Reset">重置</a-button>
                            <a-button size="large" @click="CancelEdit">取消</a-button>
                        </template>
                    </a-space>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { PlusOutlined } from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import { GetAppApiUrl, SetImgUrl } from '@/utils/auth/index'
import verify from '@/utils/verify'
import { POST } from '@/utils/axios'
import { userPath } from '@/utils/const/reqUrlPath.js'
import { useStore } from '@/store'

const apiUrl = GetAppApiUrl()
const useState = useStore()

const formRef = ref(null)
const formData = reactive({})
const originalData = ref({})
const imageUrl = ref('')
const isEditing = ref(false)
const saving = ref(false)

const genderOptions = [
    { label: '男', value: '男' },
    { label: '女', value: '女' }
]
const educationOptions = [
    { label: '大专', value: '大专' },
    { label: '本科', value: '本科' },
    { label: '硕士', value: '硕士' },
    { label: '博士', value: '博士' }
]

const formRules = {
    name: [
        {
            required: true,
            message: '请输入姓名',
            trigger: 'blur'
        }
    ],
    phone: [
        {
            required: true,
            trigger: 'blur',
            validator: verify.isPhoneNotNull
        }
    ],
    email: [
        {
            required: true,
            trigger: 'blur',
            validator: verify.isEmailNotNull
        }
    ],
    idcard: [
        {
            trigger: 'blur',
            validator: verify.isIdCard
        }
    ]
}

const normalizeProfileData = (data = {}) => ({
    ...data,
    birthday: typeof data.birthday === 'string' ? data.birthday.slice(0, 10) : data.birthday,
    entrydate: typeof data.entrydate === 'string' ? data.entrydate.slice(0, 10) : data.entrydate,
    employeestatus: data.employeestatus || '在职'
})

const GetBase64 = (img, callback) => {
    const reader = new FileReader()
    reader.addEventListener('load', () => callback(reader.result))
    reader.readAsDataURL(img)
}

const UploadChange = info => {
    if (!isEditing.value) return
    if (info.file.status === 'uploading') return
    if (info.file.status === 'done') {
        const { url } = info.file.response.data
        formData.avatarurl = url
        GetBase64(info.file.originFileObj, base64Url => {
            imageUrl.value = base64Url
        })
    }
    if (info.file.status === 'error') {
        message.error('头像上传失败')
    }
}

const ApplyUserInfo = data => {
    const normalized = normalizeProfileData(data)
    Object.keys(formData).forEach(key => delete formData[key])
    Object.assign(formData, normalized)
    originalData.value = JSON.parse(JSON.stringify(normalized))
}

const GetUserInfo = async () => {
    const { userid } = useState.$state
    const { code, data } = await POST(`/${userPath}/info`, { id: userid })
    if (code != 0) return message.error('获取个人资料失败')
    ApplyUserInfo(data)
}

const StartEdit = () => {
    isEditing.value = true
}

const CancelEdit = () => {
    isEditing.value = false
    imageUrl.value = ''
    ApplyUserInfo(originalData.value)
}

const Save = () => {
    formRef.value
        .validate()
        .then(async () => {
            saving.value = true
            try {
                const { userid } = useState.$state
                const { code } = await POST(`/${userPath}/update`, {
                    ...formData,
                    id: userid,
                    password: undefined
                })
                if (code != 0) return message.error('保存资料失败')
                useState.$state.avatarurl = formData.avatarurl
                useState.$state.name = formData.name
                isEditing.value = false
                imageUrl.value = ''
                originalData.value = JSON.parse(JSON.stringify(normalizeProfileData(formData)))
                message.success('保存资料成功')
            } catch (error) {
                console.error('保存个人资料失败:', error)
                message.error('网络请求失败，请稍后重试')
            } finally {
                saving.value = false
            }
        })
        .catch(() => {})
}

const Reset = () => {
    imageUrl.value = ''
    ApplyUserInfo(originalData.value)
}

onMounted(() => {
    GetUserInfo()
})
</script>

<style lang="scss" scoped>
.personal-container {
    width: 100%;

    .personal-content {
        background: #fff;
        border-radius: 8px;
        overflow: hidden;
    }
}

.form-container {
    padding: 32px;
    max-width: 1040px;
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

:deep(.ant-form) {
    .ant-form-item {
        margin-bottom: 20px;

        .ant-form-item-label > label {
            font-weight: 500;
            color: #262626;
            font-size: 14px;
        }
    }
}

:deep(.ant-input),
:deep(.ant-input-affix-wrapper),
:deep(.ant-select-selector),
:deep(.ant-picker) {
    border-radius: 6px !important;
}

.avatar-uploader {
    :deep(.ant-upload) {
        width: 120px;
        height: 120px;
        border: 2px dashed #d9d9d9;
        border-radius: 8px;
        background: #fafafa;
        transition: all 0.2s ease;

        &:hover {
            border-color: all.$mainBack;
            background: #f0f8ff;
        }

        .upload-placeholder {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            height: 100%;
            color: #8c8c8c;

            .upload-text {
                margin-top: 8px;
                font-size: 12px;
            }
        }
    }

    .avatar-image {
        width: 100%;
        height: 100%;
        border-radius: 6px;
        object-fit: cover;
    }
}

:deep(.ant-btn) {
    border-radius: 6px;
    font-weight: 500;
}

@media (max-width: 768px) {
    .form-container {
        padding: 20px;

        .form-actions .ant-btn {
            width: 100%;
            margin: 8px 0;
        }
    }
}
</style>
