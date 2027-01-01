<template>
    <div class="ListTemplate" ref="contentRef">

        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">

                <a-form-item class="formSearch-item" label="指标名称" name="name">
                    <a-input v-model:value="formSearch.name" placeholder="请输入指标名称" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="指标类型" name="indicatortype">
                    <a-select v-model:value="formSearch.indicatortype" placeholder="请选择指标类型" style="width: 150px" allowClear>
                        <a-select-option value="定量指标">定量指标</a-select-option>
                        <a-select-option value="定性指标">定性指标</a-select-option>
                    </a-select>
                </a-form-item>
                
                <a-form-item class="formSearch-item" label="指标级别" name="indicatorlevel">
                    <a-select v-model:value="formSearch.indicatorlevel" placeholder="请选择指标级别" style="width: 150px" allowClear>
                        <a-select-option value="企业级">企业级</a-select-option>
                        <a-select-option value="部门级">部门级</a-select-option>
                        <a-select-option value="员工级">员工级</a-select-option>
                    </a-select>
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button v-if="!useState.isAdmin" type="primary" @click="CreateAndUpdateVisible(1)">新增指标库</a-button>
                    </a-space>
                </a-form-item>

            </a-form>
        </div>

        <div class="centerChunk">
            <a-table class="table" rowKey="id" :scroll="{ x: `calc(${tableWidth}px )` }" :dataSource="dataSource"
                :columns="columns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">

                    <template v-if="column.dataIndex === 'status'">
                        <a-tag :color="record.status === '启用' ? 'green' : 'red'">
                            {{ record.status || '启用' }}
                        </a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'indicatortype'">
                        <a-tag :color="record.indicatortype === '定量指标' ? 'blue' : 'purple'">
                            {{ record.indicatortype }}
                        </a-tag>
                    </template>
                     <template v-if="column.dataIndex === 'weight'">
                        <span>{{ record.weight }}%</span>
                    </template>

                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="!useState.isAdmin" type="link" @click="CreateAndUpdateVisible(0, record)">修改</a-button>
                            <a-popconfirm v-if="!useState.isAdmin" title="您确定要删除此项吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <!-- 新增/修改弹窗 -->
        <a-modal v-model:open="modalVisible" :title="modalTitle" :width="750" :bodyStyle="{ marginTop: '20px', maxHeight: '65vh', overflowY: 'auto'}" :footer="null">
            <a-form ref="formModalRef" :model="formModal" :rules="formModalRules" v-bind="formModalLayout"
                @finish="CreateAndUpdateClick">
                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="指标名称" name="name" :labelCol="{style:{width:'100px'}}">
                            <a-input v-model:value="formModal.name" placeholder="请输入指标名称" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="适用部门" name="departmentid" :labelCol="{style:{width:'100px'}}">
                            <a-select v-model:value="formModal.departmentid" placeholder="可选:适用部门(为空全局)" allowClear @change="DepartmentChange">
                                <a-select-option v-for="dept in departmentList" :key="dept.id" :value="dept.id" :label="dept.name">{{ dept.name }}</a-select-option>
                            </a-select>
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="指标类型" name="indicatortype" :labelCol="{style:{width:'100px'}}">
                            <a-radio-group v-model:value="formModal.indicatortype">
                                <a-radio value="定量指标">定量</a-radio>
                                <a-radio value="定性指标">定性</a-radio>
                            </a-radio-group>
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="指标级别" name="indicatorlevel" :labelCol="{style:{width:'100px'}}">
                            <a-select v-model:value="formModal.indicatorlevel">
                                <a-select-option value="企业级">企业级</a-select-option>
                                <a-select-option value="部门级">部门级</a-select-option>
                                <a-select-option value="员工级">员工级</a-select-option>
                            </a-select>
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-form-item label="指标定义" name="definition" :labelCol="{style:{width:'100px'}}">
                    <a-textarea v-model:value="formModal.definition" placeholder="详细描述该指标的含义" :rows="2" />
                </a-form-item>
                
                <a-form-item label="计算方式" name="calculationmethod" :labelCol="{style:{width:'100px'}}">
                    <a-textarea v-model:value="formModal.calculationmethod" placeholder="描述分数的计算公式, 如: (实际完成 / 目标) * 100" :rows="2" />
                </a-form-item>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="权重" name="weight" :labelCol="{style:{width:'100px'}}">
                            <a-input-number v-model:value="formModal.weight" :min="0" :max="100" style="width: 100%" placeholder="1-100间的数字,代表%比"/>
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="数据来源" name="datasource" :labelCol="{style:{width:'100px'}}">
                            <a-input v-model:value="formModal.datasource" placeholder="如: 销售系统, 部门上级评分" />
                        </a-form-item>
                    </a-col>
                </a-row>
                
                <a-divider style="margin: 12px 0;">评价标准分级 (定性判断)</a-divider>

                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="【优秀】" name="excellentstandard" :labelCol="{style:{width:'100px'}}">
                            <a-textarea v-model:value="formModal.excellentstandard" placeholder="判定为优秀的条件" :rows="2" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                         <a-form-item label="【良好】" name="goodstandard" :labelCol="{style:{width:'100px'}}">
                            <a-textarea v-model:value="formModal.goodstandard" placeholder="判定为良好的条件" :rows="2" />
                        </a-form-item>
                    </a-col>
                </a-row>

                 <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="【合格】" name="passstandard" :labelCol="{style:{width:'100px'}}">
                            <a-textarea v-model:value="formModal.passstandard" placeholder="判定为合格的条件" :rows="2" />
                        </a-form-item>
                    </a-col>
                    <a-col :span="12">
                         <a-form-item label="【不合格】" name="failstandard" :labelCol="{style:{width:'100px'}}">
                            <a-textarea v-model:value="formModal.failstandard" placeholder="判定为不合格的条件" :rows="2" />
                        </a-form-item>
                    </a-col>
                </a-row>

                <a-form-item label="状态" name="status" :labelCol="{style:{width:'100px'}}">
                    <a-radio-group v-model:value="formModal.status">
                        <a-radio value="启用">启用</a-radio>
                        <a-radio value="停用">停用</a-radio>
                    </a-radio-group>
                </a-form-item>

                <a-form-item :wrapper-col="{ span: 24 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">确定</a-button>
                        <a-button @click="modalVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>

        <!-- 详情抽屉 -->
        <a-drawer v-model:open="messageVisible" :width="600" title="绩效指标详情" placement="right">
            <a-form layout="vertical" :model="messageFormState">
                <a-row :gutter="24">
                    <a-col :span="12">
                        <a-form-item label="指标名称"><p v-html="messageFormState.name"></p></a-form-item>
                    </a-col>
                     <a-col :span="12">
                        <a-form-item label="适用部门"><p v-html="messageFormState.departmentname || '全局通用'"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="指标类型"><p v-html="messageFormState.indicatortype"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="指标级别"><p v-html="messageFormState.indicatorlevel"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="指标定义"><p v-html="messageFormState.definition"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                         <a-form-item label="计算方式"><p v-html="messageFormState.calculationmethod"></p></a-form-item>
                    </a-col>
                     <a-col :span="12">
                        <a-form-item label="权重"><p>{{ messageFormState.weight }} %</p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                         <a-form-item label="数据来源"><p v-html="messageFormState.datasource"></p></a-form-item>
                    </a-col>

                    <a-divider style="margin: 0px;" />

                    <a-col :span="24" style="margin-top:20px;">
                        <a-form-item label="优秀标准"><p v-html="messageFormState.excellentstandard"></p></a-form-item>
                    </a-col>
                     <a-col :span="24">
                        <a-form-item label="良好标准"><p v-html="messageFormState.goodstandard"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="合格标准"><p v-html="messageFormState.passstandard"></p></a-form-item>
                    </a-col>
                     <a-col :span="24">
                        <a-form-item label="不合格标准"><p v-html="messageFormState.failstandard"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="状态">
                            <a-tag :color="messageFormState.status === '启用' ? 'green' : 'red'">
                                {{ messageFormState.status || '启用' }}
                            </a-tag>
                        </a-form-item>
                    </a-col>
                </a-row>
            </a-form>
        </a-drawer>

    </div>
</template>
<script setup>
import { message } from 'ant-design-vue';
import { ClearReactiveObj } from '@/utils/func';
import { POST, GET } from '@/utils/axios';
import { useStore } from "@/store";
import { columns } from './index';
const useState = useStore();
const router = useRouter();
const route = useRoute();

const formSearchRef = ref(null);
const formSearch = reactive({});

const FinishSearch = () => {
    requireParams.page = 1;
    requireParams.limit = 10;
    GetData();
}
const ResetSearch = () => {
    formSearchRef.value.resetFields();
    GetData();
}

const dataSource = ref([]);
const requireParams = reactive({
    page: 1, limit: 10, total: 10, order: 'id'
})
const pagination = computed(() => ({
    current: requireParams.page, pageSize: requireParams.limit, total: requireParams.total,
}));

const departmentList = ref([]);
const GetDepartmentList = async () => {
    try {
        const { code, data } = await POST('/department/list', {page: 1, limit: 9999});
        console.log('department list response:', code, typeof code, data);
        if (code == 0) {
            departmentList.value = Array.isArray(data) ? data : (data?.list || []);
        }
    } catch (e) {
        console.error("Fetch department failed", e);
    }
}

const GetData = async () => {
    const { code, data } = await POST('/performanceindicator/page', Object.assign(requireParams, formSearch));
    const { list, total } = data;
    if (code != 0) return message.error('获取表格数据失败');
    dataSource.value = list;
    requireParams.total = Number(total);
}
const TableChange = (pagination) => {
    const { current, pageSize } = pagination;
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetData();
}

// 新增/修改弹窗
const modalVisible = ref(false);
const modalTitle = ref('');
const formModalRef = ref(null);
const formModal = reactive({});
const formModalRules = {
    name: [{ required: true, message: '请输入指标名称!', trigger: 'blur' }],
    indicatortype: [{ required: true, message: '请选择指标类型!', trigger: 'change' }],
    indicatorlevel: [{ required: true, message: '请选择指标界别!', trigger: 'change' }],
};
const formModalLayout = {}; // 局部在form-item定义

const DepartmentChange = (val, option) => {
    if (!val) {
        formModal.departmentname = '';
        return;
    }
    const dept = departmentList.value.find(d => d.id === val);
    formModal.departmentname = dept ? dept.name : (option?.label || '');
}

const CreateAndUpdateVisible = (type, rowVal = undefined) => {
    modalTitle.value = type ? '新增绩效指标' : '修改绩效指标';
    modalVisible.value = true;
    ClearReactiveObj(formModal);
    if (!type) Object.assign(formModal, rowVal);
    else {
        formModal.status = '启用';
        formModal.indicatortype = '定量指标';
        formModal.indicatorlevel = '员工级';
        formModal.weight = null;
    }
}
const CreateAndUpdateClick = async () => {
    const { code } = await POST(`/performanceindicator/${formModal.id ? 'update' : 'save'}`, formModal);
    if (code != 0) return message.error(`${modalTitle.value}失败`);
    modalVisible.value = false;
    message.success(`${modalTitle.value}成功`);
    GetData();
}

// 删除
const DelRow = async ({ id }) => {
    const { code } = await POST('/performanceindicator/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetData();
}

// 详情
const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/performanceindicator/info', { id });
    if (code != 0) return;
    messageVisible.value = true;
    Object.assign(messageFormState, data);
}

onMounted(() => {
    GetDepartmentList();
    GetData();
})
const contentRef = ref(null);
const tableWidth = ref(null);
watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = contentRef.value.offsetWidth - 0;
    }
})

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
