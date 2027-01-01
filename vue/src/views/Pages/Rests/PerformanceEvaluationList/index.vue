<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="search-area">
            <a-form ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item label="评估周期" name="evaluationperiod">
                    <a-input v-model:value="formSearch.evaluationperiod" placeholder="请输入评估周期" allow-clear />
                </a-form-item>
                <a-form-item label="绩效等级" name="performancelevel">
                    <a-select
                        v-model:value="formSearch.performancelevel"
                        placeholder="请选择绩效等级"
                        style="width: 160px"
                        allow-clear
                    >
                        <a-select-option value="优秀">优秀</a-select-option>
                        <a-select-option value="良好">良好</a-select-option>
                        <a-select-option value="合格">合格</a-select-option>
                        <a-select-option value="不合格">不合格</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item label="评估状态" name="status">
                    <a-select
                        v-model:value="formSearch.status"
                        placeholder="请选择评估状态"
                        style="width: 160px"
                        allow-clear
                    >
                        <a-select-option value="待评估">待评估</a-select-option>
                        <a-select-option value="评估中">评估中</a-select-option>
                        <a-select-option value="已完成">已完成</a-select-option>
                        <a-select-option value="已申诉">已申诉</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" class="mainOpera" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="table-area">
            <a-table
                rowKey="id"
                :scroll="{ x: `calc(${tableWidth}px)` }"
                :dataSource="dataSource"
                :columns="columns"
                :pagination="pagination"
                @change="TableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'totalscore'">
                        <span>{{ formatScore(record.totalscore) }}</span>
                    </template>
                    <template v-if="column.dataIndex === 'performancelevel'">
                        <a-tag :color="getLevelColor(record.performancelevel)">
                            {{ record.performancelevel || '-' }}
                        </a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'status'">
                        <a-tag :color="getEvaluationStatusColor(record.status)">
                            {{ record.status || '-' }}
                        </a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="canAppeal(record)" type="link" @click="OpenAppeal(record)">
                                {{ record.appealreason ? '修改申诉' : '提交申诉' }}
                            </a-button>
                            <a-button v-else type="link" disabled>暂不可申诉</a-button>
                            <a-button type="text" @click="OpenDetails(record)">详情</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-modal
            v-model:open="appealVisible"
            title="绩效申诉"
            :width="680"
            :footer="null"
        >
            <a-form :model="appealForm" :label-col="{ style: { width: '90px' } }" @finish="SubmitAppeal">
                <a-form-item label="计划名称">
                    <a-input :value="appealForm.planname" disabled />
                </a-form-item>
                <a-form-item label="评估周期">
                    <a-input :value="appealForm.evaluationperiod" disabled />
                </a-form-item>
                <a-form-item label="综合得分">
                    <a-input :value="formatScore(appealForm.totalscore)" disabled />
                </a-form-item>
                <a-form-item label="绩效等级">
                    <a-input :value="appealForm.performancelevel || '-'" disabled />
                </a-form-item>
                <a-form-item label="申诉原因" name="appealreason" :rules="[{ required: true, message: '请输入申诉原因' }]">
                    <a-textarea v-model:value="appealForm.appealreason" :rows="4" placeholder="请输入你对本次绩效结果的异议说明" />
                </a-form-item>
                <a-form-item label="申诉结果">
                    <a-textarea :value="appealForm.appealresult || '待处理'" :rows="3" disabled />
                </a-form-item>
                <a-form-item :wrapper-col="{ span: 0, offset: 15 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">提交</a-button>
                        <a-button @click="appealVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>

        <a-drawer v-model:open="detailVisible" :width="640" title="绩效结果详情" placement="right">
            <a-form layout="vertical" :model="detailState">
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="计划名称"><p>{{ detailState.planname || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="评估周期"><p>{{ detailState.evaluationperiod || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="综合得分"><p>{{ formatScore(detailState.totalscore) }}</p></a-form-item></a-col>
                    <a-col :span="12">
                        <a-form-item label="绩效等级">
                            <a-tag :color="getLevelColor(detailState.performancelevel)">{{ detailState.performancelevel || '-' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="评估状态">
                            <a-tag :color="getEvaluationStatusColor(detailState.status)">{{ detailState.status || '-' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="12"><a-form-item label="评估人"><p>{{ detailState.evaluatorname || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="上级评分"><p>{{ formatScore(detailState.supervisorscore) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="同事评分"><p>{{ formatScore(detailState.peerscore) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="自评分数"><p>{{ formatScore(detailState.selfscore) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="客户评分"><p>{{ formatScore(detailState.clientscore) }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="上级评语"><p>{{ detailState.supervisorcomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="同事评语"><p>{{ detailState.peercomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="自评评语"><p>{{ detailState.selfcomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="客户评语"><p>{{ detailState.clientcomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="申诉原因"><p>{{ detailState.appealreason || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="申诉结果"><p>{{ detailState.appealresult || '-' }}</p></a-form-item></a-col>
                </a-row>
            </a-form>
        </a-drawer>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue';
import { POST } from '@/utils/axios';
import { columns } from './index';
import { useStore } from '@/store';

const useState = useStore();
const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]);
const appealVisible = ref(false);
const detailVisible = ref(false);
const appealForm = reactive({});
const detailState = reactive({});
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'id',
});

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

const normalizeLevel = (level) => {
    const currentLevel = String(level || '').trim();
    const levelMap = {
        '\u4f18\u79c0': '\u4f18\u79c0',
        '\u826f\u597d': '\u826f\u597d',
        '\u5408\u683c': '\u5408\u683c',
        '\u4e0d\u5408\u683c': '\u4e0d\u5408\u683c',
        '浼樼': '\u4f18\u79c0',
        '鑹ソ': '\u826f\u597d',
        '鍚堟牸': '\u5408\u683c',
        '涓嶅悎鏍?': '\u4e0d\u5408\u683c',
    };
    return levelMap[currentLevel] || currentLevel;
};

const normalizeStatus = (status) => {
    const currentStatus = String(status || '').trim();
    const statusMap = {
        '\u5f85\u8bc4\u4f30': '\u5f85\u8bc4\u4f30',
        '\u8bc4\u4f30\u4e2d': '\u8bc4\u4f30\u4e2d',
        '\u5df2\u5b8c\u6210': '\u5df2\u5b8c\u6210',
        '\u5df2\u7533\u8bc9': '\u5df2\u7533\u8bc9',
        '寰呰瘎浼?': '\u5f85\u8bc4\u4f30',
        '璇勪及涓?': '\u8bc4\u4f30\u4e2d',
        '宸插畬鎴?': '\u5df2\u5b8c\u6210',
        '宸茬敵璇?': '\u5df2\u7533\u8bc9',
    };
    return statusMap[currentStatus] || currentStatus || '\u5f85\u8bc4\u4f30';
};

const normalizeRecord = (record = {}) => ({
    ...record,
    performancelevel: normalizeLevel(record.performancelevel),
    status: normalizeStatus(record.status),
});

const FinishSearch = () => {
    requireParams.page = 1;
    GetData();
};

const ResetSearch = () => {
    formSearchRef.value?.resetFields();
    requireParams.page = 1;
    GetData();
};

const GetData = async () => {
    try {
        const { code, data, msg } = await POST('/performanceevaluation/page', Object.assign({}, requireParams, formSearch, {
            userid: useState.$state.userid,
        }));
        if (code != 0) {
            return message.error(msg || '获取绩效结果失败');
        }
        dataSource.value = Array.isArray(data?.list) ? data.list.map(normalizeRecord) : [];
        requireParams.total = Number(data?.total || 0);
    } catch (error) {
        message.error('获取绩效结果失败，请稍后重试');
    }
};

const TableChange = (paginationInfo) => {
    requireParams.page = paginationInfo.current;
    requireParams.limit = paginationInfo.pageSize;
    GetData();
};

const canAppeal = (record) => ['已完成', '已申诉'].includes(record.status);

const OpenAppeal = (record) => {
    appealVisible.value = true;
    Object.keys(appealForm).forEach((key) => delete appealForm[key]);
    Object.assign(appealForm, normalizeRecord(record));
};

const SubmitAppeal = async () => {
    const { code, msg } = await POST('/performanceevaluation/appeal', {
        id: appealForm.id,
        appealreason: appealForm.appealreason,
    });
    if (code != 0) {
        return message.error(msg || '提交申诉失败');
    }
    appealVisible.value = false;
    message.success('申诉已提交');
    GetData();
};

const OpenDetails = (record) => {
    detailVisible.value = true;
    Object.keys(detailState).forEach((key) => delete detailState[key]);
    Object.assign(detailState, normalizeRecord(record));
};

const formatScore = (value) => {
    if (value === null || value === undefined || value === '') return '-';
    return Number(value).toFixed(2);
};

const getLevelColor = (level) => {
    if (level === '优秀') return 'green';
    if (level === '良好') return 'blue';
    if (level === '合格') return 'orange';
    if (level === '不合格') return 'red';
    return 'default';
};

const getEvaluationStatusColor = (status) => {
    if (status === '已完成') return 'green';
    if (status === '评估中') return 'processing';
    if (status === '已申诉') return 'orange';
    return 'default';
};

onMounted(() => {
    GetData();
});

const contentRef = ref(null);
const tableWidth = ref(1200);
watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = contentRef.value.offsetWidth || 1200;
    }
});
</script>

<style lang="scss" scoped>
.ListTemplate {
    width: 100%;
    box-sizing: border-box;

    .search-area {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        padding: 20px;
        margin-bottom: 16px;
    }

    .table-area {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        overflow: hidden;

        :deep(.ant-table-pagination) {
            margin: 16px;
        }
    }

    :deep(.mainOpera) {
        background: all.$mainOperaBack !important;
        color: all.$mainOperaColor !important;
    }
}
</style>
