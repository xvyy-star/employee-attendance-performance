<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="topChunk">
            <a-form ref="formSearchRef" class="formSearch" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item class="formSearch-item" label="员工姓名" name="username">
                    <a-input v-model:value="formSearch.username" placeholder="请输入员工姓名" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="评估周期" name="evaluationperiod">
                    <a-input v-model:value="formSearch.evaluationperiod" placeholder="请输入评估周期" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="绩效等级" name="performancelevel">
                    <a-select v-model:value="formSearch.performancelevel" placeholder="请选择绩效等级" style="width: 150px" allowClear>
                        <a-select-option value="优秀">优秀</a-select-option>
                        <a-select-option value="良好">良好</a-select-option>
                        <a-select-option value="合格">合格</a-select-option>
                        <a-select-option value="不合格">不合格</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item" label="评估状态" name="status">
                    <a-select v-model:value="formSearch.status" placeholder="请选择评估状态" style="width: 150px" allowClear>
                        <a-select-option value="待评估">待评估</a-select-option>
                        <a-select-option value="评估中">评估中</a-select-option>
                        <a-select-option value="已完成">已完成</a-select-option>
                        <a-select-option value="已申诉">已申诉</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space>
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-button v-if="useState.canApproveBusiness" type="primary" @click="CreateAndUpdateVisible(1)">新增评估</a-button>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table
                class="table"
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
                        <a-tag :color="getLevelColor(record.performancelevel)">{{ record.performancelevel || '-' }}</a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'status'">
                        <a-tag :color="getEvaluationStatusColor(record.status)">{{ record.status || '-' }}</a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="useState.canApproveBusiness && String(record.userid) !== String(useState.$state.userid)" type="link" @click="CreateAndUpdateVisible(0, record)">修改</a-button>
                            <a-popconfirm v-if="useState.canApproveBusiness && String(record.userid) !== String(useState.$state.userid)" title="您确定要删除这条绩效评估吗？" ok-text="确定" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-modal
            v-model:open="modalVisible"
            :title="modalTitle"
            :width="860"
            :bodyStyle="{ marginTop: '20px', maxHeight: '70vh', overflowY: 'auto' }"
            :footer="null"
        >
            <a-form ref="formModalRef" :model="formModal" :rules="formModalRules" v-bind="formModalLayout" @finish="CreateAndUpdateClick">
                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="绩效计划" name="planid">
                            <a-select
                                v-model:value="formModal.planid"
                                :options="planOptions"
                                placeholder="请选择绩效计划"
                                show-search
                                optionFilterProp="label"
                                allowClear
                                @focus="GetPlanList"
                                @change="PlanChange"
                            />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="评估周期" name="evaluationperiod">
                            <a-input v-model:value="formModal.evaluationperiod" placeholder="例如 2026年Q1" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="员工姓名">
                            <a-input :value="formModal.username" disabled placeholder="选择计划后自动带出" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="计划名称">
                            <a-input :value="formModal.planname" disabled placeholder="选择计划后自动带出" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="上级评分" name="supervisorscore">
                            <a-input-number v-model:value="formModal.supervisorscore" :min="0" :max="100" :precision="2" style="width: 100%" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="同事评分" name="peerscore">
                            <a-input-number v-model:value="formModal.peerscore" :min="0" :max="100" :precision="2" style="width: 100%" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="自评分数" name="selfscore">
                            <a-input-number v-model:value="formModal.selfscore" :min="0" :max="100" :precision="2" style="width: 100%" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="客户评分" name="clientscore">
                            <a-input-number v-model:value="formModal.clientscore" :min="0" :max="100" :precision="2" style="width: 100%" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="上级评语" name="supervisorcomment">
                            <a-textarea v-model:value="formModal.supervisorcomment" :rows="3" placeholder="请输入上级评语" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="同事评语" name="peercomment">
                            <a-textarea v-model:value="formModal.peercomment" :rows="3" placeholder="请输入同事评语" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="自评评语" name="selfcomment">
                            <a-textarea v-model:value="formModal.selfcomment" :rows="3" placeholder="请输入自评评语" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="客户评语" name="clientcomment">
                            <a-textarea v-model:value="formModal.clientcomment" :rows="3" placeholder="请输入客户评语" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-alert
                    style="margin-bottom: 16px"
                    type="info"
                    show-icon
                    :message="scorePreview.total === null ? '当前还未填写评分' : `预估综合得分：${formatScore(scorePreview.total)}，绩效等级：${scorePreview.level}`"
                />

                <a-row :gutter="24">
                    <a-col :span="8">
                        <a-form-item label="评估状态" name="status">
                            <a-select v-model:value="formModal.status" placeholder="请选择评估状态">
                                <a-select-option value="待评估">待评估</a-select-option>
                                <a-select-option value="评估中">评估中</a-select-option>
                                <a-select-option value="已完成">已完成</a-select-option>
                                <a-select-option value="已申诉">已申诉</a-select-option>
                            </a-select>
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="综合得分">
                            <a-input :value="formatScore(scorePreview.total)" disabled placeholder="自动计算" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="绩效等级">
                            <a-input :value="scorePreview.level" disabled placeholder="自动计算" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="申诉原因" name="appealreason">
                            <a-textarea v-model:value="formModal.appealreason" :rows="3" placeholder="如无申诉可不填" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="申诉结果" name="appealresult">
                            <a-textarea v-model:value="formModal.appealresult" :rows="3" placeholder="如无申诉结果可不填" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-form-item :wrapper-col="{ span: 0, offset: 17 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">确定</a-button>
                        <a-button @click="modalVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>

        <a-drawer v-model:open="messageVisible" :width="620" title="绩效评估详情" placement="right">
            <a-form layout="vertical" :model="messageFormState">
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="计划名称"><p>{{ messageFormState.planname || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="评估周期"><p>{{ messageFormState.evaluationperiod || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="员工姓名"><p>{{ messageFormState.username || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="评估人"><p>{{ messageFormState.evaluatorname || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="上级评分"><p>{{ formatScore(messageFormState.supervisorscore) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="同事评分"><p>{{ formatScore(messageFormState.peerscore) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="自评分数"><p>{{ formatScore(messageFormState.selfscore) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="客户评分"><p>{{ formatScore(messageFormState.clientscore) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="综合得分"><p>{{ formatScore(messageFormState.totalscore) }}</p></a-form-item></a-col>
                    <a-col :span="12">
                        <a-form-item label="绩效等级">
                            <a-tag :color="getLevelColor(messageFormState.performancelevel)">{{ messageFormState.performancelevel || '-' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="评估状态">
                            <a-tag :color="getEvaluationStatusColor(messageFormState.status)">{{ messageFormState.status || '-' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24"><a-form-item label="上级评语"><p>{{ messageFormState.supervisorcomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="同事评语"><p>{{ messageFormState.peercomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="自评评语"><p>{{ messageFormState.selfcomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="客户评语"><p>{{ messageFormState.clientcomment || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="申诉原因"><p>{{ messageFormState.appealreason || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="申诉结果"><p>{{ messageFormState.appealresult || '-' }}</p></a-form-item></a-col>
                </a-row>
            </a-form>
        </a-drawer>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue';
import { POST } from '@/utils/axios';
import { ClearReactiveObj } from '@/utils/func';
import { columns } from './index';
import { useStore } from '@/store';

const useState = useStore();

const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]);
const requireParams = reactive({ page: 1, limit: 10, total: 10, order: 'id' });
const planList = ref([]);

const planOptions = computed(() => planList.value.map((item) => ({
    value: item.id,
    label: `${item.planname} / ${item.username || '-'}`,
})));
const pagination = computed(() => ({ current: requireParams.page, pageSize: requireParams.limit, total: requireParams.total }));

const FinishSearch = () => {
    requireParams.page = 1;
    requireParams.limit = 10;
    GetData();
};

const ResetSearch = () => {
    formSearchRef.value?.resetFields();
    requireParams.page = 1;
    GetData();
};

const normalizePlanList = (plans, currentRecord) => {
    const availablePlans = (plans || []).filter((item) =>
        String(item.userid) !== String(useState.$state.userid)
        && item.employeeconfirm === '是'
        && item.managerconfirm === '是'
        && ['已确认', '进行中', '已完成'].includes(item.status),
    );

    if (currentRecord?.planid && !availablePlans.some((item) => String(item.id) === String(currentRecord.planid))) {
        availablePlans.push({
            id: currentRecord.planid,
            planname: currentRecord.planname,
            username: currentRecord.username,
            userid: currentRecord.userid,
            planyear: currentRecord.evaluationperiod?.split('年')?.[0] || '',
            planquarter: currentRecord.evaluationperiod?.split('年')?.[1] || '',
            employeeconfirm: '是',
            managerconfirm: '是',
            status: '已完成',
        });
    }

    return availablePlans;
};

const GetPlanList = async (currentRecord = undefined) => {
    const { code, data } = await POST('/performanceplan/list');
    if (code != 0) return;
    const plans = Array.isArray(data) ? data : (data?.list || []);
    planList.value = normalizePlanList(plans, currentRecord);
};

const GetData = async () => {
    const params = Object.assign({}, requireParams, formSearch);
    const { code, data } = await POST('/performanceevaluation/page', params);
    if (code != 0) return message.error('获取绩效评估列表失败');
    dataSource.value = Array.isArray(data?.list) ? data.list : [];
    requireParams.total = Number(data?.total || 0);
};

const TableChange = (paginationInfo) => {
    requireParams.page = paginationInfo.current;
    requireParams.limit = paginationInfo.pageSize;
    GetData();
};

const modalVisible = ref(false);
const modalTitle = ref('');
const formModalRef = ref(null);
const formModal = reactive({});
const formModalRules = {
    planid: [{ required: true, message: '请选择绩效计划', trigger: 'change' }],
    evaluationperiod: [{ required: true, message: '请输入评估周期', trigger: 'blur' }],
};
const formModalLayout = {
    labelCol: { style: { width: '100px' } },
};

const scorePreview = computed(() => {
    const parts = [
        { score: formModal.supervisorscore, weight: 0.4 },
        { score: formModal.peerscore, weight: 0.2 },
        { score: formModal.selfscore, weight: 0.2 },
        { score: formModal.clientscore, weight: 0.2 },
    ].filter((item) => item.score !== null && item.score !== undefined && item.score !== '');

    if (!parts.length) return { total: null, level: '' };

    const weightedSum = parts.reduce((sum, item) => sum + Number(item.score) * item.weight, 0);
    const totalWeight = parts.reduce((sum, item) => sum + item.weight, 0);
    const total = Number((weightedSum / totalWeight).toFixed(2));

    if (total >= 90) return { total, level: '优秀' };
    if (total >= 80) return { total, level: '良好' };
    if (total >= 60) return { total, level: '合格' };
    return { total, level: '不合格' };
});

const PlanChange = (value) => {
    const plan = planList.value.find((item) => String(item.id) === String(value));
    if (!plan) {
        formModal.planname = '';
        formModal.userid = '';
        formModal.username = '';
        formModal.evaluationperiod = '';
        return;
    }
    formModal.planname = plan.planname;
    formModal.userid = plan.userid;
    formModal.username = plan.username;
    formModal.evaluationperiod = plan.planyear && plan.planquarter ? `${plan.planyear}年${plan.planquarter}` : '';
};

const CreateAndUpdateVisible = async (type, rowVal = undefined) => {
    modalTitle.value = type ? '新增绩效评估' : '修改绩效评估';
    modalVisible.value = true;
    await GetPlanList(rowVal);
    ClearReactiveObj(formModal);

    if (!type && rowVal) {
        Object.assign(formModal, rowVal);
    } else {
        Object.assign(formModal, { status: '待评估' });
    }
};

const CreateAndUpdateClick = async () => {
    if (scorePreview.value.total === null) {
        return message.error('请至少填写一项评分');
    }
    const currentUser = JSON.parse(sessionStorage.behind || '{}');
    const submitData = Object.assign({}, formModal, {
        evaluatorid: currentUser.userid,
        evaluatorname: currentUser.name || currentUser.username,
    });
    const { code } = await POST(`/performanceevaluation/${formModal.id ? 'update' : 'save'}`, submitData);
    if (code != 0) return message.error(`${modalTitle.value}失败`);
    modalVisible.value = false;
    message.success(`${modalTitle.value}成功`);
    GetData();
};

const DelRow = async ({ id }) => {
    const { code } = await POST('/performanceevaluation/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetData();
};

const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/performanceevaluation/info', { id });
    if (code != 0) return message.error('获取详情失败');
    messageVisible.value = true;
    Object.assign(messageFormState, data);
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
    GetPlanList();
});

const contentRef = ref(null);
const tableWidth = ref(null);
watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = contentRef.value.offsetWidth;
    }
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
        min-height: 0;

        :deep(.ant-table) {
            border-radius: 8px;
        }
    }
}
</style>
