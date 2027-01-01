<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="topChunk">
            <a-form ref="formSearchRef" class="formSearch" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item class="formSearch-item" label="计划名称" name="planname">
                    <a-input v-model:value="formSearch.planname" placeholder="请输入计划名称" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="考核年度" name="planyear">
                    <a-input v-model:value="formSearch.planyear" placeholder="请输入考核年度" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="考核季度" name="planquarter">
                    <a-select v-model:value="formSearch.planquarter" placeholder="请选择考核季度" style="width: 150px" allowClear>
                        <a-select-option value="Q1">Q1</a-select-option>
                        <a-select-option value="Q2">Q2</a-select-option>
                        <a-select-option value="Q3">Q3</a-select-option>
                        <a-select-option value="Q4">Q4</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item" label="计划状态" name="status">
                    <a-select v-model:value="formSearch.status" placeholder="请选择计划状态" style="width: 150px" allowClear>
                        <a-select-option value="草稿">草稿</a-select-option>
                        <a-select-option value="已确认">已确认</a-select-option>
                        <a-select-option value="进行中">进行中</a-select-option>
                        <a-select-option value="已完成">已完成</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space>
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-button v-if="useState.canApproveBusiness" type="primary" @click="CreateAndUpdateVisible(1)">新增计划</a-button>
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
                    <template v-if="column.dataIndex === 'status'">
                        <a-tag :color="getPlanStatusColor(record.status)">{{ record.status || '-' }}</a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'employeeconfirm'">
                        <a-tag :color="record.employeeconfirm === '是' ? 'green' : 'orange'">{{ record.employeeconfirm || '否' }}</a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'managerconfirm'">
                        <a-tag :color="record.managerconfirm === '是' ? 'green' : 'orange'">{{ record.managerconfirm || '否' }}</a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="useState.canApproveBusiness && String(record.userid) !== String(useState.$state.userid)" type="link" @click="CreateAndUpdateVisible(0, record)">修改</a-button>
                            <a-popconfirm v-if="useState.canApproveBusiness && String(record.userid) !== String(useState.$state.userid)" title="您确定要删除这条绩效计划吗？" ok-text="确定" cancel-text="取消" @confirm="DelRow(record)">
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
            :width="820"
            :bodyStyle="{ marginTop: '20px', maxHeight: '65vh', overflowY: 'auto' }"
            :footer="null"
        >
            <a-form ref="formModalRef" :model="formModal" :rules="formModalRules" v-bind="formModalLayout" @finish="CreateAndUpdateClick">
                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="计划名称" name="planname">
                            <a-input v-model:value="formModal.planname" placeholder="请输入计划名称" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="员工姓名" name="userid">
                            <a-select
                                v-model:value="formModal.userid"
                                :options="employeeOptions"
                                placeholder="请选择员工"
                                show-search
                                optionFilterProp="label"
                                allowClear
                                @focus="GetEmployeeList"
                                @change="EmployeeChange"
                            />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="考核年度" name="planyear">
                            <a-input v-model:value="formModal.planyear" placeholder="例如 2026" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="考核季度" name="planquarter">
                            <a-select v-model:value="formModal.planquarter" placeholder="请选择考核季度">
                                <a-select-option value="Q1">Q1</a-select-option>
                                <a-select-option value="Q2">Q2</a-select-option>
                                <a-select-option value="Q3">Q3</a-select-option>
                                <a-select-option value="Q4">Q4</a-select-option>
                            </a-select>
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="开始日期" name="startdate">
                            <a-date-picker v-model:value="formModal.startdate" valueFormat="YYYY-MM-DD" style="width: 100%" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="结束日期" name="enddate">
                            <a-date-picker v-model:value="formModal.enddate" valueFormat="YYYY-MM-DD" style="width: 100%" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-form-item label="绩效指标" name="indicatorIdList">
                    <a-select
                        v-model:value="formModal.indicatorIdList"
                        mode="multiple"
                        :options="indicatorOptions"
                        placeholder="请选择绩效指标"
                        show-search
                        optionFilterProp="label"
                        allowClear
                        @focus="GetIndicatorList"
                        @change="IndicatorChange"
                    />
                </a-form-item>

                <a-form-item label="工作目标" name="workobjective">
                    <a-textarea v-model:value="formModal.workobjective" :rows="3" placeholder="请输入本周期工作目标" />
                </a-form-item>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="目标值" name="targetvalue">
                            <a-textarea v-model:value="formModal.targetvalue" :rows="3" placeholder="例如：100万元，90分，85分" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="权重分配" name="weightallocation">
                            <a-textarea v-model:value="formModal.weightallocation" :rows="3" placeholder="例如：40%，30%，30%" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="8">
                        <a-form-item label="计划状态" name="status">
                            <a-select v-model:value="formModal.status" placeholder="由确认和评估进度自动流转" disabled>
                                <a-select-option value="草稿">草稿</a-select-option>
                                <a-select-option value="已确认">已确认</a-select-option>
                                <a-select-option value="进行中">进行中</a-select-option>
                                <a-select-option value="已完成">已完成</a-select-option>
                            </a-select>
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="员工确认" name="employeeconfirm">
                            <a-radio-group v-model:value="formModal.employeeconfirm">
                                <a-radio value="是">是</a-radio>
                                <a-radio value="否">否</a-radio>
                            </a-radio-group>
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="管理确认" name="managerconfirm">
                            <a-radio-group v-model:value="formModal.managerconfirm">
                                <a-radio value="是">是</a-radio>
                                <a-radio value="否">否</a-radio>
                            </a-radio-group>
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

        <a-drawer v-model:open="messageVisible" :width="600" title="绩效计划详情" placement="right">
            <a-form layout="vertical" :model="messageFormState">
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="计划名称"><p>{{ messageFormState.planname || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="员工姓名"><p>{{ messageFormState.username || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="考核年度"><p>{{ messageFormState.planyear || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="考核季度"><p>{{ messageFormState.planquarter || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="开始日期"><p>{{ messageFormState.startdate || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="结束日期"><p>{{ messageFormState.enddate || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="绩效指标"><p>{{ messageFormState.indicatornames || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="工作目标"><p>{{ messageFormState.workobjective || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="目标值"><p>{{ messageFormState.targetvalue || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="权重分配"><p>{{ messageFormState.weightallocation || '-' }}</p></a-form-item></a-col>
                    <a-col :span="8">
                        <a-form-item label="计划状态">
                            <a-tag :color="getPlanStatusColor(messageFormState.status)">{{ messageFormState.status || '-' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="员工确认">
                            <a-tag :color="messageFormState.employeeconfirm === '是' ? 'green' : 'orange'">{{ messageFormState.employeeconfirm || '否' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="管理确认">
                            <a-tag :color="messageFormState.managerconfirm === '是' ? 'green' : 'orange'">{{ messageFormState.managerconfirm || '否' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24"><a-form-item label="创建时间"><p>{{ messageFormState.addtime || '-' }}</p></a-form-item></a-col>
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
const employeeList = ref([]);
const indicatorList = ref([]);

const employeeOptions = computed(() => employeeList.value.map((item) => ({ value: item.id, label: item.name || item.username })));
const indicatorOptions = computed(() => indicatorList.value.map((item) => ({ value: item.id, label: item.name })));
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

const GetEmployeeList = async () => {
    const { code, data } = await POST('/user/list', { role: 10 });
    if (code != 0) return;
    employeeList.value = (Array.isArray(data) ? data : (data?.list || [])).filter(item => String(item.id) !== String(useState.$state.userid));
};

const GetIndicatorList = async () => {
    const { code, data } = await POST('/performanceindicator/list', { status: '启用' });
    if (code != 0) return;
    indicatorList.value = Array.isArray(data) ? data : (data?.list || []);
};

const GetData = async () => {
    const params = Object.assign({}, requireParams, formSearch);
    const { code, data } = await POST('/performanceplan/page', params);
    if (code != 0) return message.error('获取绩效计划列表失败');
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
    planname: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
    userid: [{ required: true, message: '请选择员工', trigger: 'change' }],
    planyear: [{ required: true, message: '请输入考核年度', trigger: 'blur' }],
    planquarter: [{ required: true, message: '请选择考核季度', trigger: 'change' }],
    startdate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
    enddate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
    indicatorIdList: [{ required: true, message: '请选择绩效指标', trigger: 'change' }],
};
const formModalLayout = {
    labelCol: { style: { width: '100px' } },
};

const mergeCurrentIndicators = (rowVal) => {
    if (!rowVal?.indicatorids) return;
    const ids = rowVal.indicatorids.split(',').map((item) => item.trim()).filter(Boolean);
    const names = (rowVal.indicatornames || '').split(/[，,]/).map((item) => item.trim());

    ids.forEach((id, index) => {
        const exists = indicatorList.value.some((item) => String(item.id) === String(id));
        if (!exists) {
            indicatorList.value.push({
                id,
                name: names[index] || `指标${id}`,
                weight: null,
            });
        }
    });
};

const buildWeightAllocation = (selectedItems) =>
    selectedItems
        .filter((item) => item.weight !== null && item.weight !== undefined && item.weight !== '')
        .map((item) => `${item.weight}%`)
        .join(',');

const fillIndicatorFields = (selectedIds = [], options = {}) => {
    const { forceWeightAllocation = false } = options;
    const idSet = new Set((selectedIds || []).map((item) => String(item)));
    const selectedItems = indicatorList.value.filter((item) => idSet.has(String(item.id)));
    formModal.indicatorids = selectedItems.map((item) => item.id).join(',');
    formModal.indicatornames = selectedItems.map((item) => item.name).join(',');

    const generatedWeightAllocation = buildWeightAllocation(selectedItems);
    if (forceWeightAllocation || !formModal.weightallocation) {
        formModal.weightallocation = generatedWeightAllocation || formModal.weightallocation || '';
    }
};

const EmployeeChange = (value) => {
    const employee = employeeList.value.find((item) => String(item.id) === String(value));
    formModal.username = employee ? (employee.name || employee.username) : '';
};

const IndicatorChange = (value) => {
    formModal.indicatorIdList = value || [];
    const selectedItems = indicatorList.value.filter((item) =>
        (value || []).map((selectedId) => String(selectedId)).includes(String(item.id)),
    );
    const canForceWeightAllocation = selectedItems.length > 0 && selectedItems.every((item) => item.weight !== null && item.weight !== undefined && item.weight !== '');
    fillIndicatorFields(value || [], { forceWeightAllocation: canForceWeightAllocation });
};

const CreateAndUpdateVisible = async (type, rowVal = undefined) => {
    modalTitle.value = type ? '新增绩效计划' : '修改绩效计划';
    modalVisible.value = true;
    await Promise.all([GetEmployeeList(), GetIndicatorList()]);
    ClearReactiveObj(formModal);

    if (!type && rowVal) {
        mergeCurrentIndicators(rowVal);
        Object.assign(formModal, rowVal, {
            indicatorIdList: rowVal.indicatorids ? rowVal.indicatorids.split(',').filter(Boolean) : [],
        });
    } else {
        Object.assign(formModal, {
            planyear: new Date().getFullYear().toString(),
            planquarter: 'Q1',
            status: '草稿',
            employeeconfirm: '否',
            managerconfirm: '否',
            indicatorIdList: [],
        });
    }
};

const CreateAndUpdateClick = async () => {
    fillIndicatorFields(formModal.indicatorIdList || [], { forceWeightAllocation: false });
    const submitData = Object.assign({}, formModal);
    delete submitData.indicatorIdList;
    const { code } = await POST(`/performanceplan/${formModal.id ? 'update' : 'save'}`, submitData);
    if (code != 0) return message.error(`${modalTitle.value}失败`);
    modalVisible.value = false;
    message.success(`${modalTitle.value}成功`);
    GetData();
};

const DelRow = async ({ id }) => {
    const { code } = await POST('/performanceplan/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetData();
};

const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/performanceplan/info', { id });
    if (code != 0) return message.error('获取详情失败');
    messageVisible.value = true;
    Object.assign(messageFormState, data);
};

const getPlanStatusColor = (status) => {
    if (status === '进行中') return 'processing';
    if (status === '已完成') return 'green';
    if (status === '已确认') return 'blue';
    return 'default';
};

onMounted(() => {
    GetData();
    GetEmployeeList();
    GetIndicatorList();
});

watch(
    () => [formModal.employeeconfirm, formModal.managerconfirm],
    ([employeeconfirm, managerconfirm]) => {
        if (!modalVisible.value) return;
        const fullyConfirmed = employeeconfirm === '是' && managerconfirm === '是';
        if (!fullyConfirmed) {
            formModal.status = '草稿';
            return;
        }
        if (!formModal.status || formModal.status === '草稿') {
            formModal.status = '已确认';
        }
    },
    { flush: 'sync' },
);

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
