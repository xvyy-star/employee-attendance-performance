<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="search-area">
            <a-form ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item label="异常日期" name="exceptiondate">
                    <a-range-picker
                        v-model:value="formSearch.exceptiondate"
                        valueFormat="YYYY-MM-DD"
                        style="width: 260px"
                    />
                </a-form-item>
                <a-form-item label="异常类型" name="exceptiontype">
                    <a-select
                        v-model:value="formSearch.exceptiontype"
                        placeholder="请选择异常类型"
                        style="width: 160px"
                        allowClear
                    >
                        <a-select-option v-for="item in exceptionTypeOptions" :key="item" :value="item">
                            {{ item }}
                        </a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item label="申诉状态" name="shenhe">
                    <a-select
                        v-model:value="formSearch.shenhe"
                        placeholder="请选择申诉状态"
                        style="width: 140px"
                        allowClear
                    >
                        <a-select-option value="待处理">待处理</a-select-option>
                        <a-select-option value="申诉中">申诉中</a-select-option>
                        <a-select-option value="通过">通过</a-select-option>
                        <a-select-option value="驳回">驳回</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item>
                    <a-space>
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
                    <template v-if="column.dataIndex === 'exceptiondate'">
                        <span>{{ formatDate(record.exceptiondate) }}</span>
                    </template>
                    <template v-if="column.dataIndex === 'shenhe'">
                        <a-tag :color="getStatusColor(record.shenhe)">{{ record.shenhe || '待处理' }}</a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="canAppeal(record)" type="link" @click="OpenAppeal(record)">
                                {{ record.shenhe === '申诉中' ? '修改申诉' : '提交申诉' }}
                            </a-button>
                            <a-button v-else type="link" disabled>不可申诉</a-button>
                            <a-button type="text" @click="OpenDetails(record)">详情</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-modal v-model:open="appealVisible" title="异常考勤申诉" :width="700" :footer="null">
            <a-form :model="appealForm" :label-col="{ style: { width: '100px' } }" @finish="SubmitAppeal">
                <a-row :gutter="16">
                    <a-col :span="12">
                        <a-form-item label="异常日期">
                            <a-input :value="formatDate(appealForm.exceptiondate)" disabled />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="异常类型">
                            <a-input :value="appealForm.exceptiontype || '-'" disabled />
                        </a-form-item>
                    </a-col>
                </a-row>
                <a-form-item label="异常说明">
                    <a-textarea :value="appealForm.exceptiondetail || '-'" :rows="3" disabled />
                </a-form-item>
                <a-form-item label="申诉原因" name="appealreason" :rules="[{ required: true, message: '请输入申诉原因' }]">
                    <a-textarea v-model:value="appealForm.appealreason" :rows="4" placeholder="请输入异常情况说明" />
                </a-form-item>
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
                    <div class="upload-tip">支持上传 1 份证明材料，未上传可留空。</div>
                </a-form-item>
                <a-form-item label="审核回复">
                    <a-textarea :value="appealForm.shenhehuifu || '待处理'" :rows="3" disabled />
                </a-form-item>
                <a-form-item :wrapper-col="{ span: 0, offset: 16 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">提交</a-button>
                        <a-button @click="appealVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>

        <a-drawer v-model:open="detailVisible" :width="620" title="异常考勤详情" placement="right">
            <a-form layout="vertical" :model="detailState">
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="异常日期"><p>{{ formatDate(detailState.exceptiondate) }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="异常类型"><p>{{ detailState.exceptiontype || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="异常时长(分钟)"><p>{{ detailState.duration ?? '-' }}</p></a-form-item></a-col>
                    <a-col :span="12">
                        <a-form-item label="申诉状态">
                            <a-tag :color="getStatusColor(detailState.shenhe)">{{ detailState.shenhe || '待处理' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24"><a-form-item label="异常说明"><p>{{ detailState.exceptiondetail || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="申诉原因"><p>{{ detailState.appealreason || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="审核回复"><p>{{ detailState.shenhehuifu || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24">
                        <a-form-item label="证明材料">
                            <a
                                v-if="detailState.proofmaterial"
                                :href="SetImgUrl(detailState.proofmaterial)"
                                target="_blank"
                                rel="noopener noreferrer"
                            >
                                查看证明材料
                            </a>
                            <p v-else>-</p>
                        </a-form-item>
                    </a-col>
                </a-row>
            </a-form>
        </a-drawer>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue';
import { GetAppApiUrl, SetImgUrl } from '@/utils/auth/index';
import { POST } from '@/utils/axios';
import { columns } from './index';
import { useStore } from '@/store';

const apiUrl = GetAppApiUrl();
const useState = useStore();
const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]);
const exceptionTypeOptions = ['旷工', '迟到', '轻微迟到', '严重迟到', '早退', '早退(或缺卡)'];
const appealVisible = ref(false);
const detailVisible = ref(false);
const appealForm = reactive({});
const detailState = reactive({});
const proofFileList = ref([]);
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'exceptiondate',
});

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

const normalizeExceptionType = (type) => {
    const currentType = String(type || '').trim();
    if (!currentType) return '';

    const typeMap = {
        '\u65f7\u5de5': '\u65f7\u5de5',
        '\u8fdf\u5230': '\u8fdf\u5230',
        '\u8f7b\u5fae\u8fdf\u5230': '\u8f7b\u5fae\u8fdf\u5230',
        '\u4e25\u91cd\u8fdf\u5230': '\u4e25\u91cd\u8fdf\u5230',
        '\u65e9\u9000': '\u65e9\u9000',
        '\u65e9\u9000(\u6216\u7f3a\u5361)': '\u65e9\u9000(\u6216\u7f3a\u5361)',
        '鏃峰伐': '\u65f7\u5de5',
        '杩熷埌': '\u8fdf\u5230',
        '杞诲井杩熷埌': '\u8f7b\u5fae\u8fdf\u5230',
        '涓ラ噸杩熷埌': '\u4e25\u91cd\u8fdf\u5230',
        '鏃╅€€': '\u65e9\u9000',
        '鏃╅€€(鎴栫己鍗?': '\u65e9\u9000(\u6216\u7f3a\u5361)',
    };

    return typeMap[currentType] || currentType;
};

const normalizeStatus = (status, appealreason) => {
    const currentStatus = String(status || '').trim();
    if (!currentStatus || ['\u5f85\u5904\u7406', '\u672a\u5ba1\u6838', '\u5f85\u5ba1\u6838', '寰呭鐞?', '鏈鏍?', '寰呭鏍?'].includes(currentStatus)) {
        return String(appealreason || '').trim() ? '\u7533\u8bc9\u4e2d' : '\u5f85\u5904\u7406';
    }
    if (['\u7533\u8bc9\u4e2d', '鐢宠瘔涓?'].includes(currentStatus)) {
        return '\u7533\u8bc9\u4e2d';
    }
    if (['\u901a\u8fc7', '\u5ba1\u6838\u901a\u8fc7', '閫氳繃', '瀹℃牳閫氳繃'].includes(currentStatus)) {
        return '\u901a\u8fc7';
    }
    if (['\u9a73\u56de', '\u5ba1\u6838\u4e0d\u901a\u8fc7', '\u62d2\u7edd', '椹冲洖', '瀹℃牳涓嶉€氳繃', '鎷掔粷'].includes(currentStatus)) {
        return '\u9a73\u56de';
    }
    return currentStatus;
};

const normalizeRecord = (record = {}) => ({
    ...record,
    exceptiontype: normalizeExceptionType(record.exceptiontype),
    shenhe: normalizeStatus(record.shenhe, record.appealreason),
});

const formatDate = (value) => {
    if (!value) return '-';
    return String(value).slice(0, 10);
};

const resetReactive = (target) => {
    Object.keys(target).forEach((key) => delete target[key]);
};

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
    const { code, data, msg } = await POST('/attendanceexception/page', Object.assign({}, requireParams, formSearch, {
        userid: useState.$state.userid,
    }));
    if (code != 0) return message.error(msg || '获取异常考勤列表失败');
    dataSource.value = Array.isArray(data?.list) ? data.list.map(normalizeRecord) : [];
    requireParams.total = Number(data?.total || 0);
};

const TableChange = (paginationInfo) => {
    requireParams.page = paginationInfo.current;
    requireParams.limit = paginationInfo.pageSize;
    GetData();
};

const canAppeal = (record) => ['待处理', '申诉中'].includes(record.shenhe || '待处理');

const OpenAppeal = (record) => {
    appealVisible.value = true;
    proofFileList.value = [];
    resetReactive(appealForm);
    Object.assign(appealForm, normalizeRecord(record));
    if (record.proofmaterial) {
        proofFileList.value = [{
            uid: '-1',
            name: '已上传材料',
            status: 'done',
            url: record.proofmaterial,
        }];
    }
};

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

const SubmitAppeal = async () => {
    const submitData = {
        id: appealForm.id,
        userid: useState.$state.userid,
        appealreason: appealForm.appealreason,
        proofmaterial: buildProofUrl(),
    };
    const { code, msg } = await POST('/attendanceexception/appeal', submitData);
    if (code != 0) return message.error(msg || '提交申诉失败');
    appealVisible.value = false;
    message.success('申诉已提交');
    GetData();
};

const OpenDetails = async (record) => {
    const { code, data, msg } = await POST('/attendanceexception/info', { id: record.id });
    if (code != 0) return message.error(msg || '获取详情失败');
    detailVisible.value = true;
    resetReactive(detailState);
    Object.assign(detailState, normalizeRecord(data || {}));
};

const getStatusColor = (status) => {
    if (status === '通过') return 'green';
    if (status === '驳回') return 'red';
    if (status === '申诉中') return 'processing';
    return 'orange';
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

    .upload-tip {
        margin-top: 8px;
        color: #999999;
        font-size: 12px;
    }

    :deep(.mainOpera) {
        background: all.$mainOperaBack !important;
        color: all.$mainOperaColor !important;
    }
}
</style>
