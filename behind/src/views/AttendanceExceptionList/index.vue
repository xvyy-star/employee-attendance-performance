<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="topChunk">
            <a-form ref="formSearchRef" class="formSearch" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item class="formSearch-item" label="员工姓名" name="username">
                    <a-input v-model:value="formSearch.username" placeholder="请输入员工姓名" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="异常类型" name="exceptiontype">
                    <a-select v-model:value="formSearch.exceptiontype" placeholder="请选择异常类型" style="width: 150px" allowClear>
                        <a-select-option v-for="item in exceptionTypeOptions" :key="item" :value="item">{{ item }}</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item" label="申诉状态" name="shenhe">
                    <a-select v-model:value="formSearch.shenhe" placeholder="请选择申诉状态" style="width: 120px" allowClear>
                        <a-select-option v-for="item in reviewStatusOptions" :key="item.value" :value="item.value">{{ item.label }}</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table class="table" rowKey="id" :scroll="{ x: `calc(${tableWidth}px)` }" :dataSource="dataSource" :columns="columns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'exceptiondate'">
                        <span>{{ formatDate(record.exceptiondate) }}</span>
                    </template>
                    <template v-else-if="column.dataIndex === 'shenhe'">
                        <a-tag :color="getReviewColor(record.shenhe)">{{ record.shenhe || '待处理' }}</a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'exceptiontype'">
                        <a-tag :color="record.exceptiontype === '旷工' ? 'red' : 'volcano'">{{ record.exceptiontype || '-' }}</a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                            <a-button v-if="canReview(record)" type="link" style="color: #52c41a" @click="OpenReviewModal(record)">审核</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-drawer v-model:open="messageVisible" :width="600" title="考勤异常详情" placement="right">
            <a-form layout="inline" :model="messageFormState">
                <a-row :gutter="24">
                    <a-col :span="24"><a-form-item label="员工姓名"><p>{{ messageFormState.username || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="异常日期"><p>{{ formatDate(messageFormState.exceptiondate) }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="异常类型"><p>{{ messageFormState.exceptiontype || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="异常说明"><p>{{ messageFormState.exceptiondetail || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="异常时长"><p>{{ messageFormState.duration ?? '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="申诉原因"><p>{{ messageFormState.appealreason || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="证明材料"><a v-if="messageFormState.proofmaterial" :href="SetImgUrl(messageFormState.proofmaterial)" target="_blank" rel="noopener noreferrer">查看证明材料</a><p v-else>-</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="审核回复"><p>{{ messageFormState.shenhehuifu || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="申诉状态"><a-tag :color="getReviewColor(messageFormState.shenhe)">{{ messageFormState.shenhe || '待处理' }}</a-tag></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="审核人"><p>{{ messageFormState.addusername || '-' }}</p></a-form-item></a-col>
                </a-row>
            </a-form>
        </a-drawer>

        <a-modal v-model:open="reviewVisible" title="异常考勤申诉审核" :width="620" :footer="null">
            <a-form ref="formReviewRef" :model="formReview" :rules="formReviewRules" v-bind="{ labelCol: { style: { width: '100px' } } }" @finish="SubmitReview">
                <a-form-item label="员工姓名">
                    <a-input :value="formReview.username" disabled />
                </a-form-item>
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="异常日期"><a-input :value="formatDate(formReview.exceptiondate)" disabled /></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="异常类型"><a-input :value="formReview.exceptiontype" disabled /></a-form-item></a-col>
                </a-row>
                <a-form-item label="异常说明"><a-textarea :value="formReview.exceptiondetail || '-'" :rows="3" disabled /></a-form-item>
                <a-form-item label="申诉原因"><a-textarea :value="formReview.appealreason || '-'" :rows="4" disabled /></a-form-item>
                <a-form-item label="审核结果" name="shenhe">
                    <a-radio-group v-model:value="formReview.shenhe">
                        <a-radio value="通过">通过</a-radio>
                        <a-radio value="驳回">驳回</a-radio>
                    </a-radio-group>
                </a-form-item>
                <a-form-item label="审核回复" name="shenhehuifu">
                    <a-textarea v-model:value="formReview.shenhehuifu" :rows="3" placeholder="请输入审核回复" />
                </a-form-item>
                <a-form-item :wrapper-col="{ span: 0, offset: 16 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">确定</a-button>
                        <a-button @click="reviewVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>
    </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watchEffect } from 'vue';
import { message } from 'ant-design-vue';
import { POST } from '@/utils/axios';
import { SetImgUrl } from '@/utils/auth/index';
import { columns } from './index';
import { useStore } from '@/store';

const useState = useStore();
const formSearchRef = ref(null);
const formSearch = reactive({ username: undefined, exceptiontype: undefined, shenhe: undefined });
const exceptionTypeOptions = ['旷工', '迟到', '轻微迟到', '严重迟到', '早退', '早退(或缺卡)'];
const reviewStatusOptions = [
    { label: '待处理', value: '待处理' },
    { label: '申诉中', value: '申诉中' },
    { label: '通过', value: '通过' },
    { label: '驳回', value: '驳回' },
];

const dataSource = ref([]);
const requireParams = reactive({ page: 1, limit: 10, total: 0, order: 'id' });
const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

const normalizeStatus = (status, appealreason) => {
    const currentStatus = String(status || '').trim();
    if (!currentStatus || ['待处理', '未审核', '待审核'].includes(currentStatus)) {
        return String(appealreason || '').trim() ? '申诉中' : '待处理';
    }
    if (['申诉中'].includes(currentStatus)) {
        return '申诉中';
    }
    if (['通过', '审核通过'].includes(currentStatus)) {
        return '通过';
    }
    if (['驳回', '审核不通过', '拒绝'].includes(currentStatus)) {
        return '驳回';
    }
    return currentStatus;
};

const normalizeRecord = (record = {}) => ({
    ...record,
    shenhe: normalizeStatus(record.shenhe, record.appealreason),
});

const reviewVisible = ref(false);
const formReview = reactive({});
const formReviewRules = {
    shenhe: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
    shenhehuifu: [{
        validator: async (_rule, value) => {
            if (formReview.shenhe === '驳回' && !String(value || '').trim()) {
                throw new Error('驳回申诉时必须填写审核回复');
            }
        },
        trigger: 'blur',
    }],
};

const messageVisible = ref(false);
const messageFormState = reactive({});
const contentRef = ref(null);
const tableWidth = ref(null);

const formatDate = (value) => !value ? '-' : String(value).slice(0, 10);

const getReviewColor = (value) => {
    if (value === '通过') return 'green';
    if (value === '驳回') return 'red';
    if (value === '申诉中') return 'processing';
    return 'orange';
};

const canReview = (record) => useState.canApproveBusiness && String(record.userid) !== String(useState.$state.userid) && normalizeStatus(record.shenhe, record.appealreason) === '申诉中';

const GetData = async () => {
    const { code, data, msg } = await POST('/attendanceexception/page', { ...requireParams, ...formSearch });
    if (code != 0) return message.error(msg || '获取异常考勤列表失败');
    dataSource.value = Array.isArray(data?.list) ? data.list.map(normalizeRecord) : [];
    requireParams.total = Number(data?.total || 0);
};

const FinishSearch = () => {
    requireParams.page = 1;
    requireParams.limit = 10;
    GetData();
};

const ResetSearch = () => {
    formSearchRef.value?.resetFields();
    requireParams.page = 1;
    requireParams.limit = 10;
    GetData();
};

const TableChange = (pageInfo) => {
    requireParams.page = pageInfo.current;
    requireParams.limit = pageInfo.pageSize;
    GetData();
};

const OpenReviewModal = (record) => {
    Object.keys(formReview).forEach((key) => delete formReview[key]);
    Object.assign(formReview, normalizeRecord(record), {
        shenhe: '通过',
        shenhehuifu: '',
    });
    reviewVisible.value = true;
};

const SubmitReview = async () => {
    const submitData = {
        id: formReview.id,
        shenhe: formReview.shenhe,
        shenhehuifu: formReview.shenhehuifu,
        adduserid: useState.$state.userid,
        addusername: useState.$state.name,
    };
    const { code, msg } = await POST('/attendanceexception/review', submitData);
    if (code != 0) return message.error(msg || '审核失败');
    reviewVisible.value = false;
    message.success('审核成功');
    GetData();
};

const MessageRow = async ({ id }) => {
    const { code, data, msg } = await POST('/attendanceexception/info', { id });
    if (code != 0) return message.error(msg || '获取详情失败');
    Object.keys(messageFormState).forEach((key) => delete messageFormState[key]);
    Object.assign(messageFormState, normalizeRecord(data || {}));
    messageVisible.value = true;
};

watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = contentRef.value.offsetWidth - 0;
    }
});

onMounted(() => {
    GetData();
});
</script>

<style lang="scss" scoped>
.ListTemplate {
    width: 100%;
    height: calc(100vh - 32px);
    display: flex;
    flex-direction: column;
    box-sizing: border-box;

    .topChunk {
        width: 100%;
        background: #ffffff;
        border-radius: 8px;
        padding: 20px 24px;
        margin-bottom: 20px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        border: 1px solid #f0f0f0;
        flex-shrink: 0;
    }

    .centerChunk {
        flex: 1;
    }

    .table {
        height: 100%;
        background: #ffffff;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    }

    :deep(.ant-pagination) {
        margin: 16px;
    }
}
</style>
