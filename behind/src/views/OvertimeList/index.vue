<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="topChunk">
            <a-form ref="formSearchRef" class="formSearch" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item class="formSearch-item" label="员工姓名" name="username">
                    <a-input v-model:value="formSearch.username" placeholder="请输入员工姓名" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="加班日期" name="overtimedate">
                    <a-range-picker v-model:value="formSearch.overtimedate" valueFormat="YYYY-MM-DD" style="width: 260px" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="加班类型" name="overtimetype">
                    <a-select v-model:value="formSearch.overtimetype" placeholder="请选择加班类型" style="width: 160px" allowClear>
                        <a-select-option value="工作日">工作日</a-select-option>
                        <a-select-option value="周末">周末</a-select-option>
                        <a-select-option value="法定节假日">法定节假日</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item" label="审核状态" name="shenhe">
                    <a-select v-model:value="formSearch.shenhe" placeholder="请选择审核状态" style="width: 140px" allowClear>
                        <a-select-option value="待审核">待审核</a-select-option>
                        <a-select-option value="通过">通过</a-select-option>
                        <a-select-option value="拒绝">拒绝</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space>
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table class="table" rowKey="id" :scroll="{ x: `calc(${tableWidth}px)` }" :dataSource="dataSource" :columns="columns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'shenhe'">
                        <a-tag :color="getStatusColor(record.shenhe)">{{ record.shenhe || '待审核' }}</a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                            <a-button v-if="canReview(record)" type="link" style="color: #52c41a" @click="OpenShenhe(record)">审核</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-drawer v-model:open="messageVisible" :width="620" title="加班申请详情" placement="right">
            <a-form layout="vertical" :model="messageFormState">
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="申请人"><p>{{ messageFormState.username || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="审批人"><p>{{ messageFormState.addusername || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="加班日期"><p>{{ messageFormState.overtimedate || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="加班类型"><p>{{ messageFormState.overtimetype || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="开始时间"><p>{{ messageFormState.starttime || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="结束时间"><p>{{ messageFormState.endtime || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="时长(小时)"><p>{{ messageFormState.duration ?? '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="审核状态"><a-tag :color="getStatusColor(messageFormState.shenhe)">{{ messageFormState.shenhe || '待审核' }}</a-tag></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="加班事由"><p>{{ messageFormState.reason || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="审核回复"><p>{{ messageFormState.shenhehuifu || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="证明材料"><a v-if="messageFormState.proof" :href="SetImgUrl(messageFormState.proof)" target="_blank" rel="noopener noreferrer">查看证明材料</a><p v-else>-</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="创建时间"><p>{{ messageFormState.addtime || '-' }}</p></a-form-item></a-col>
                </a-row>
            </a-form>
        </a-drawer>

        <a-modal v-model:open="shenheVisible" title="加班审核" :width="520" :footer="null">
            <a-form ref="formShenheRef" :model="formShenhe" :rules="formShenheRules" v-bind="{ labelCol: { style: { width: '100px' } } }" @finish="ShenheSubmit">
                <a-form-item label="审核结果" name="shenhe">
                    <a-radio-group v-model:value="formShenhe.shenhe">
                        <a-radio value="通过">通过</a-radio>
                        <a-radio value="拒绝">拒绝</a-radio>
                    </a-radio-group>
                </a-form-item>
                <a-form-item label="审核回复" name="shenhehuifu">
                    <a-textarea v-model:value="formShenhe.shenhehuifu" :rows="3" placeholder="请输入审核回复" />
                </a-form-item>
                <a-form-item :wrapper-col="{ span: 0, offset: 16 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">提交</a-button>
                        <a-button @click="shenheVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>
    </div>
</template>

<script setup>
import { computed, reactive, ref, watchEffect, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import { POST } from '@/utils/axios';
import { SetImgUrl } from '@/utils/auth/index';
import { columns } from './index';
import { useStore } from '@/store';

const useState = useStore();
const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]);
const requireParams = reactive({ page: 1, limit: 10, total: 10, order: 'addtime' });

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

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
    const { code, data, msg } = await POST('/overtime/page', Object.assign({}, requireParams, formSearch));
    if (code != 0) return message.error(msg || '获取加班列表失败');
    dataSource.value = Array.isArray(data?.list) ? data.list : [];
    requireParams.total = Number(data?.total || 0);
};

const TableChange = (paginationInfo) => {
    requireParams.page = paginationInfo.current;
    requireParams.limit = paginationInfo.pageSize;
    GetData();
};

const canReview = (record) => useState.canApproveBusiness && String(record.userid) !== String(useState.$state.userid) && (record.shenhe || '待审核') === '待审核';

const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data, msg } = await POST('/overtime/info', { id });
    if (code != 0) return message.error(msg || '获取详情失败');
    Object.keys(messageFormState).forEach((key) => delete messageFormState[key]);
    Object.assign(messageFormState, data || {});
    messageVisible.value = true;
};

const shenheVisible = ref(false);
const formShenhe = reactive({});
const formShenheRules = {
    shenhe: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
};

const OpenShenhe = (record) => {
    shenheVisible.value = true;
    Object.keys(formShenhe).forEach((key) => delete formShenhe[key]);
    formShenhe.id = record.id;
    formShenhe.shenhe = '通过';
    formShenhe.shenhehuifu = '';
};

const ShenheSubmit = async () => {
    const { code, msg } = await POST('/overtime/review', formShenhe);
    if (code != 0) return message.error(msg || '审核提交失败');
    shenheVisible.value = false;
    message.success('审核成功');
    GetData();
};

const getStatusColor = (status) => {
    if (status === '通过') return 'green';
    if (status === '拒绝') return 'red';
    return 'orange';
};

onMounted(() => {
    GetData();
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
    }
}
</style>
