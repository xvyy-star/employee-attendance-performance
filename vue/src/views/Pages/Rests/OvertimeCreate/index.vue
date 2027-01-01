<template>
    <div class="CreateTemplate">
        <div class="form-container">
            <a-form
                ref="formRef"
                :layout="'vertical'"
                :model="formData"
                :rules="formRules"
                @finish="OnSubmit"
            >
                <div class="form-section">
                    <h3 class="section-title">加班信息</h3>
                    <a-row :gutter="24">
                        <a-col :span="12">
                            <a-form-item label="加班日期" name="overtimedate">
                                <a-date-picker
                                    v-model:value="formData.overtimedate"
                                    valueFormat="YYYY-MM-DD"
                                    style="width: 100%"
                                    placeholder="请选择加班日期"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="加班类型" name="overtimetype">
                                <a-select
                                    v-model:value="formData.overtimetype"
                                    placeholder="请选择加班类型"
                                    allowClear
                                >
                                    <a-select-option value="工作日">工作日</a-select-option>
                                    <a-select-option value="周末">周末</a-select-option>
                                    <a-select-option value="法定节假日">法定节假日</a-select-option>
                                </a-select>
                            </a-form-item>
                        </a-col>
                    </a-row>

                    <a-row :gutter="24">
                        <a-col :span="12">
                            <a-form-item label="开始时间" name="starttime">
                                <a-time-picker
                                    v-model:value="formData.starttime"
                                    valueFormat="HH:mm"
                                    format="HH:mm"
                                    style="width: 100%"
                                    placeholder="请选择开始时间"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="结束时间" name="endtime">
                                <a-time-picker
                                    v-model:value="formData.endtime"
                                    valueFormat="HH:mm"
                                    format="HH:mm"
                                    style="width: 100%"
                                    placeholder="请选择结束时间"
                                />
                            </a-form-item>
                        </a-col>
                    </a-row>

                    <a-row :gutter="24">
                        <a-col :span="12">
                            <a-form-item label="预计时长（小时）">
                                <a-input :value="durationText" disabled />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="证明材料">
                                <a-upload
                                    v-model:file-list="proofFileList"
                                    name="file"
                                    :action="`${apiUrl}/api/file/upload`"
                                    :maxCount="1"
                                    @change="ProofUploadChange"
                                >
                                    <a-button>上传材料</a-button>
                                </a-upload>
                            </a-form-item>
                        </a-col>
                    </a-row>
                </div>

                <div class="form-section">
                    <h3 class="section-title">申请说明</h3>
                    <a-form-item label="加班事由" name="reason">
                        <a-textarea
                            v-model:value="formData.reason"
                            :rows="5"
                            placeholder="请填写加班事由"
                        />
                    </a-form-item>
                </div>

                <div class="form-actions">
                    <a-button type="primary" html-type="submit" size="large">提交申请</a-button>
                    <a-button size="large" @click="OnReset">重置</a-button>
                </div>
            </a-form>
        </div>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue';
import { GetAppApiUrl } from '@/utils/auth/index';
import { POST } from '@/utils/axios';

const apiUrl = GetAppApiUrl();
const router = useRouter();

const formRef = ref(null);
const formData = reactive({
    overtimetype: '工作日',
});
const proofFileList = ref([]);

const formRules = {
    overtimedate: [{ required: true, message: '请选择加班日期', trigger: 'change' }],
    overtimetype: [{ required: true, message: '请选择加班类型', trigger: 'change' }],
    starttime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
    endtime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
    reason: [{ required: true, message: '请填写加班事由', trigger: 'blur' }],
};

const parseMinutes = (time) => {
    if (!time || typeof time !== 'string' || !time.includes(':')) return null;
    const [hour, minute] = time.split(':').map(Number);
    if (Number.isNaN(hour) || Number.isNaN(minute)) return null;
    return hour * 60 + minute;
};

const durationText = computed(() => {
    const startMinutes = parseMinutes(formData.starttime);
    const endMinutes = parseMinutes(formData.endtime);
    if (startMinutes === null || endMinutes === null || endMinutes <= startMinutes) {
        return '-';
    }
    return ((endMinutes - startMinutes) / 60).toFixed(2);
});

const ProofUploadChange = ({ file }) => {
    if (file.status === 'done') {
        message.success('证明材料上传成功');
    } else if (file.status === 'error') {
        message.error('证明材料上传失败');
    }
};

const buildProofUrl = () => {
    const currentFile = proofFileList.value?.[0];
    if (!currentFile) return undefined;
    if (currentFile.url) return currentFile.url;
    return currentFile.response?.data?.url;
};

const OnSubmit = async () => {
    const submitData = {
        id: formData.id || undefined,
        overtimedate: formData.overtimedate,
        starttime: formData.starttime,
        endtime: formData.endtime,
        overtimetype: formData.overtimetype,
        reason: formData.reason,
        proof: buildProofUrl(),
        shenhe: '待审核',
    };
    const { code, msg } = await POST(`/overtime/${formData.id ? 'update' : 'save'}`, submitData);
    if (code != 0) return message.error(msg || '提交失败');
    message.success(formData.id ? '加班申请修改成功' : '加班申请提交成功');
    router.push({ name: 'OvertimeList' });
};

const OnReset = () => {
    formRef.value?.resetFields?.();
    proofFileList.value = [];
};

onMounted(() => {
    const { type, editVal } = history.state;
    if (type === 1 && editVal) {
        const editObj = JSON.parse(editVal);
        Object.assign(formData, editObj);
        if (editObj.proof) {
            proofFileList.value = [{
                uid: '-1',
                name: '已上传材料',
                status: 'done',
                url: editObj.proof,
            }];
        }
    }
});
</script>

<style lang="scss" scoped>
.CreateTemplate {
    .form-container {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        padding: 24px;
        max-width: 1200px;
        margin: 0 auto;
    }

    .form-section {
        margin-bottom: 32px;
        padding-bottom: 24px;
        border-bottom: 1px solid #f0f0f0;

        &:last-child {
            border-bottom: none;
            margin-bottom: 0;
        }

        .section-title {
            margin: 0 0 20px 0;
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
        }
    }

    :deep(.ant-input),
    :deep(.ant-picker),
    :deep(.ant-select-selector) {
        border-radius: 6px;
    }
}
</style>
