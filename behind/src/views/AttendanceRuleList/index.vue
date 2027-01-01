<template>
    <div class="ListTemplate">
        <div class="topChunk">
            <a-form
                ref="formSearchRef"
                class="formSearch"
                layout="inline"
                :model="formSearch"
                @finish="FinishSearch"
            >
                <a-form-item class="formSearch-item" label="规则名称" name="name">
                    <a-input v-model:value="formSearch.name" placeholder="请输入规则名称" style="width: 220px" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="考勤类型" name="ruletype">
                    <a-select
                        v-model:value="formSearch.ruletype"
                        placeholder="请选择考勤类型"
                        allowClear
                        style="width: 160px"
                        :options="ruleTypeOptions"
                    />
                </a-form-item>
                <a-form-item class="formSearch-item" label="状态" name="status">
                    <a-select
                        v-model:value="formSearch.status"
                        placeholder="请选择状态"
                        allowClear
                        style="width: 140px"
                        :options="statusOptions"
                    />
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space>
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                        <a-button v-if="!useState.isAdmin" type="primary" @click="CreateAndUpdateVisible(true)">新增规则</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table
                class="table"
                row-key="id"
                :data-source="dataSource"
                :columns="columns"
                :pagination="pagination"
                :scroll="{ x: 1600 }"
                @change="TableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'serialNo'">
                        {{ record.serialNo }}
                    </template>
                    <template v-else-if="column.dataIndex === 'departmentname'">
                        {{ record.departmentname || '全局通用' }}
                    </template>
                    <template v-else-if="column.dataIndex === 'ruletype'">
                        <a-tag color="blue">{{ record.ruletype || '固定排班' }}</a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'allowfieldattendance'">
                        <a-tag :color="record.allowfieldattendance === '是' ? 'green' : 'default'">
                            {{ record.allowfieldattendance || '否' }}
                        </a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'status'">
                        <a-tag :color="record.status === '启用' ? 'green' : 'red'">
                            {{ record.status || '启用' }}
                        </a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'gpsrange'">
                        {{ record.gpsrange ? `${record.gpsrange} 米` : '-' }}
                    </template>
                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space>
                            <a-button v-if="!useState.isAdmin" type="link" @click="CreateAndUpdateVisible(false, record)">修改</a-button>
                            <a-popconfirm v-if="!useState.isAdmin" title="确定删除这条考勤规则吗？" ok-text="确定" cancel-text="取消" @confirm="DelRow(record)">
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
            :width="900"
            :mask-closable="false"
            :footer="null"
            destroy-on-close
        >
            <a-form
                ref="formModalRef"
                layout="vertical"
                :model="formModal"
                :rules="formModalRules"
                @finish="CreateAndUpdateClick"
            >
                <div class="formSection">
                    <div class="sectionTitle">基础规则</div>
                    <a-row :gutter="16">
                        <a-col :span="12">
                            <a-form-item label="规则名称" name="name">
                                <a-input v-model:value="formModal.name" placeholder="请输入规则名称" />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="考勤类型" name="ruletype">
                                <a-radio-group v-model:value="formModal.ruletype">
                                    <a-radio value="固定排班">固定排班</a-radio>
                                    <a-radio value="弹性考勤">弹性考勤</a-radio>
                                </a-radio-group>
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="适用部门" name="departmentid">
                                <a-select
                                    v-model:value="formModal.departmentid"
                                    allowClear
                                    placeholder="不选即为全局规则"
                                    :options="departmentOptions"
                                    @change="DepartmentChange"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="状态" name="status">
                                <a-radio-group v-model:value="formModal.status">
                                    <a-radio value="启用">启用</a-radio>
                                    <a-radio value="停用">停用</a-radio>
                                </a-radio-group>
                            </a-form-item>
                        </a-col>
                    </a-row>

                    <a-row :gutter="16">
                        <a-col :span="12">
                            <a-form-item label="上班时间" name="workstarttime">
                                <a-time-picker
                                    v-model:value="formModal.workstarttime"
                                    valueFormat="HH:mm:ss"
                                    style="width: 100%"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="下班时间" name="workendtime">
                                <a-time-picker
                                    v-model:value="formModal.workendtime"
                                    valueFormat="HH:mm:ss"
                                    style="width: 100%"
                                />
                            </a-form-item>
                        </a-col>
                    </a-row>

                    <a-row :gutter="16">
                        <a-col :span="12">
                            <a-form-item label="允许提前签到(分钟)" name="earlysignin">
                                <a-input-number v-model:value="formModal.earlysignin" :min="0" style="width: 100%" />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="允许延后签退(分钟)" name="latesignout">
                                <a-input-number v-model:value="formModal.latesignout" :min="0" style="width: 100%" />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="轻微迟到(分钟)" name="latemild">
                                <a-input-number v-model:value="formModal.latemild" :min="0" style="width: 100%" />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="严重迟到(分钟)" name="lateserious">
                                <a-input-number v-model:value="formModal.lateserious" :min="0" style="width: 100%" />
                            </a-form-item>
                        </a-col>
                    </a-row>
                </div>

                <div class="formSection">
                    <div class="sectionTitle">GPS定位与外勤</div>
                    <a-row :gutter="16">
                        <a-col :span="12">
                            <a-form-item label="办公地点名称" name="worklocation">
                                <a-input
                                    v-model:value="formModal.worklocation"
                                    placeholder="如：总部A座 / 研发中心"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="允许外勤定位打卡" name="allowfieldattendance">
                                <a-radio-group v-model:value="formModal.allowfieldattendance">
                                    <a-radio value="是">是</a-radio>
                                    <a-radio value="否">否</a-radio>
                                </a-radio-group>
                            </a-form-item>
                        </a-col>
                    </a-row>

                    <a-row :gutter="16">
                        <a-col :span="8">
                            <a-form-item label="办公点纬度" name="worklatitude">
                                <a-input-number
                                    v-model:value="formModal.worklatitude"
                                    :min="-90"
                                    :max="90"
                                    :step="0.000001"
                                    :precision="6"
                                    style="width: 100%"
                                    placeholder="可选"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="8">
                            <a-form-item label="办公点经度" name="worklongitude">
                                <a-input-number
                                    v-model:value="formModal.worklongitude"
                                    :min="-180"
                                    :max="180"
                                    :step="0.000001"
                                    :precision="6"
                                    style="width: 100%"
                                    placeholder="可选"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="8">
                            <a-form-item label="打卡半径(米)" name="gpsrange">
                                <a-input-number
                                    v-model:value="formModal.gpsrange"
                                    :min="1"
                                    style="width: 100%"
                                    placeholder="如：300"
                                />
                            </a-form-item>
                        </a-col>
                    </a-row>
                    <p class="gpsNotice">办公点经纬度和打卡半径可同时留空，留空后内勤打卡不会做范围校验。</p>
                </div>

                <div class="formSection">
                    <div class="sectionTitle">补充配置</div>
                    <a-row :gutter="16">
                        <a-col :span="8">
                            <a-form-item label="工作日加班倍率" name="overtimeworkday">
                                <a-input-number v-model:value="formModal.overtimeworkday" :min="0" :step="0.5" style="width: 100%" />
                            </a-form-item>
                        </a-col>
                        <a-col :span="8">
                            <a-form-item label="周末加班倍率" name="overtimeweekend">
                                <a-input-number v-model:value="formModal.overtimeweekend" :min="0" :step="0.5" style="width: 100%" />
                            </a-form-item>
                        </a-col>
                        <a-col :span="8">
                            <a-form-item label="节假日加班倍率" name="overtimeholiday">
                                <a-input-number v-model:value="formModal.overtimeholiday" :min="0" :step="0.5" style="width: 100%" />
                            </a-form-item>
                        </a-col>
                    </a-row>
                    <a-form-item label="旷工判定说明" name="absentrule">
                        <a-textarea v-model:value="formModal.absentrule" :rows="2" placeholder="可填写缺卡、旷工等规则说明" />
                    </a-form-item>
                    <a-form-item label="备注" name="remark">
                        <a-textarea v-model:value="formModal.remark" :rows="2" placeholder="可填写规则备注" />
                    </a-form-item>
                </div>

                <div class="formActions">
                    <a-space>
                        <a-button type="primary" html-type="submit">确定</a-button>
                        <a-button @click="modalVisible = false">取消</a-button>
                    </a-space>
                </div>
            </a-form>
        </a-modal>

        <a-drawer
            v-model:open="messageVisible"
            title="考勤规则详情"
            :width="700"
            placement="right"
        >
            <a-descriptions bordered size="small" :column="2">
                <a-descriptions-item label="规则名称">{{ messageFormState.name || '-' }}</a-descriptions-item>
                <a-descriptions-item label="适用部门">{{ messageFormState.departmentname || '全局通用' }}</a-descriptions-item>
                <a-descriptions-item label="考勤类型">{{ messageFormState.ruletype || '-' }}</a-descriptions-item>
                <a-descriptions-item label="状态">{{ messageFormState.status || '-' }}</a-descriptions-item>
                <a-descriptions-item label="上班时间">{{ messageFormState.workstarttime || '-' }}</a-descriptions-item>
                <a-descriptions-item label="下班时间">{{ messageFormState.workendtime || '-' }}</a-descriptions-item>
                <a-descriptions-item label="允许提前签到">{{ showMinute(messageFormState.earlysignin) }}</a-descriptions-item>
                <a-descriptions-item label="允许延后签退">{{ showMinute(messageFormState.latesignout) }}</a-descriptions-item>
                <a-descriptions-item label="轻微迟到">{{ showMinute(messageFormState.latemild) }}</a-descriptions-item>
                <a-descriptions-item label="严重迟到">{{ showMinute(messageFormState.lateserious) }}</a-descriptions-item>
                <a-descriptions-item label="办公地点">{{ messageFormState.worklocation || '-' }}</a-descriptions-item>
                <a-descriptions-item label="允许外勤">{{ messageFormState.allowfieldattendance || '否' }}</a-descriptions-item>
                <a-descriptions-item label="办公点纬度">{{ messageFormState.worklatitude ?? '-' }}</a-descriptions-item>
                <a-descriptions-item label="办公点经度">{{ messageFormState.worklongitude ?? '-' }}</a-descriptions-item>
                <a-descriptions-item label="GPS打卡半径">{{ messageFormState.gpsrange ? `${messageFormState.gpsrange} 米` : '-' }}</a-descriptions-item>
                <a-descriptions-item label="工作日加班倍率">{{ showRatio(messageFormState.overtimeworkday) }}</a-descriptions-item>
                <a-descriptions-item label="周末加班倍率">{{ showRatio(messageFormState.overtimeweekend) }}</a-descriptions-item>
                <a-descriptions-item label="节假日加班倍率">{{ showRatio(messageFormState.overtimeholiday) }}</a-descriptions-item>
                <a-descriptions-item label="旷工判定说明" :span="2">{{ messageFormState.absentrule || '-' }}</a-descriptions-item>
                <a-descriptions-item label="备注" :span="2">{{ messageFormState.remark || '-' }}</a-descriptions-item>
                <a-descriptions-item label="创建时间" :span="2">{{ messageFormState.addtime || '-' }}</a-descriptions-item>
            </a-descriptions>
        </a-drawer>
    </div>
</template>

<script setup>
import { useStore } from '@/store'
const useState = useStore()
import { message } from 'ant-design-vue'
import { ClearReactiveObj } from '@/utils/func'
import { POST } from '@/utils/axios'
import { columns } from './index'

const formSearchRef = ref(null)
const dataSource = ref([])
const departmentList = ref([])
const modalVisible = ref(false)
const messageVisible = ref(false)
const modalTitle = ref('')
const formModalRef = ref(null)
const formSearch = reactive({})
const formModal = reactive({})
const messageFormState = reactive({})
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime',
})

const ruleTypeOptions = [
    { label: '固定排班', value: '固定排班' },
    { label: '弹性考勤', value: '弹性考勤' },
]
const statusOptions = [
    { label: '启用', value: '启用' },
    { label: '停用', value: '停用' },
]

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}))

const departmentOptions = computed(() => departmentList.value.map((item) => ({
    label: item.name,
    value: item.id,
})))

const validateGpsFields = () => {
    const hasLatitude = formModal.worklatitude !== undefined && formModal.worklatitude !== null
    const hasLongitude = formModal.worklongitude !== undefined && formModal.worklongitude !== null
    const hasRange = formModal.gpsrange !== undefined && formModal.gpsrange !== null
    const count = [hasLatitude, hasLongitude, hasRange].filter(Boolean).length
    if (count > 0 && count < 3) {
        return Promise.reject('办公点纬度、经度和打卡半径需要同时填写')
    }
    return Promise.resolve()
}

const formModalRules = {
    name: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
    workstarttime: [{ required: true, message: '请选择上班时间', trigger: 'change' }],
    workendtime: [{ required: true, message: '请选择下班时间', trigger: 'change' }],
    worklatitude: [{ validator: validateGpsFields, trigger: 'blur' }],
    worklongitude: [{ validator: validateGpsFields, trigger: 'blur' }],
    gpsrange: [{ validator: validateGpsFields, trigger: 'blur' }],
}

const normalizeRule = (row, index = -1) => ({
    ...row,
    serialNo: index >= 0 ? (requireParams.page - 1) * requireParams.limit + index + 1 : row?.serialNo,
    allowfieldattendance: row?.allowfieldattendance || '否',
    status: row?.status || '启用',
    ruletype: row?.ruletype || '固定排班',
})

const showMinute = (value) => value === undefined || value === null ? '-' : `${value} 分钟`
const showRatio = (value) => value === undefined || value === null ? '-' : `${value} 倍`

const FinishSearch = () => {
    requireParams.page = 1
    GetData()
}

const ResetSearch = () => {
    formSearchRef.value?.resetFields?.()
    requireParams.page = 1
    GetData()
}

const GetDepartmentList = async () => {
    const { code, data } = await POST('/department/list', { page: 1, limit: 9999 })
    if (code == 0) {
        departmentList.value = Array.isArray(data) ? data : (data?.list || [])
    }
}

const GetData = async () => {
    const { code, data } = await POST('/attendancerule/page', { ...requireParams, ...formSearch })
    if (code != 0) return message.error('获取考勤规则失败')
    const list = data?.list || []
    dataSource.value = list.map((item, index) => normalizeRule(item, index))
    requireParams.total = Number(data?.total || 0)
}

const TableChange = (pageInfo) => {
    requireParams.page = pageInfo.current
    requireParams.limit = pageInfo.pageSize
    GetData()
}

const DepartmentChange = (value, option) => {
    formModal.departmentid = value ?? undefined
    formModal.departmentname = option?.label || ''
}

const CreateAndUpdateVisible = (isCreate, rowVal = {}) => {
    modalTitle.value = isCreate ? '新增考勤规则' : '修改考勤规则'
    modalVisible.value = true
    ClearReactiveObj(formModal)
    Object.assign(formModal, {
        status: '启用',
        ruletype: '固定排班',
        earlysignin: 30,
        latesignout: 30,
        latemild: 15,
        lateserious: 60,
        workstarttime: '09:00:00',
        workendtime: '18:00:00',
        allowfieldattendance: '否',
        overtimeworkday: 1.5,
        overtimeweekend: 2,
        overtimeholiday: 3,
    })
    if (!isCreate) {
        Object.assign(formModal, normalizeRule(rowVal))
    }
}

const CreateAndUpdateClick = async () => {
    const payload = {
        ...formModal,
        departmentid: formModal.departmentid || undefined,
        departmentname: formModal.departmentname || '',
        worklocation: formModal.worklocation?.trim() || undefined,
        absentrule: formModal.absentrule?.trim() || undefined,
        remark: formModal.remark?.trim() || undefined,
    }
    const { code, msg } = await POST(`/attendancerule/${formModal.id ? 'update' : 'save'}`, payload)
    if (code != 0) return message.error(msg || `${modalTitle.value}失败`)
    modalVisible.value = false
    message.success(`${modalTitle.value}成功`)
    GetData()
}

const DelRow = async ({ id }) => {
    const { code, msg } = await POST('/attendancerule/delete', [id])
    if (code != 0) return message.error(msg || '删除失败')
    message.success('删除成功')
    GetData()
}

const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/attendancerule/info', { id })
    if (code != 0) return message.error('获取规则详情失败')
    messageVisible.value = true
    ClearReactiveObj(messageFormState)
    Object.assign(messageFormState, normalizeRule(data))
}

onMounted(() => {
    GetDepartmentList()
    GetData()
})
</script>

<style lang="scss" scoped>
.ListTemplate {
    width: 100%;
    min-height: calc(100vh - 32px);
    display: flex;
    flex-direction: column;
}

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

.formSearch {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    align-items: flex-end;
}

.formSearch-item {
    margin-bottom: 0;
}

.centerChunk {
    flex: 1;
    min-height: 0;
}

.table {
    height: 100%;
    background: #ffffff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.table :deep(.ant-table-thead > tr > th) {
    background: #fafafa;
    font-weight: 600;
}

.formSection {
    margin-bottom: 20px;
}

.sectionTitle {
    margin-bottom: 16px;
    font-size: 16px;
    font-weight: 600;
    color: #262626;
}

.gpsNotice {
    margin: 0;
    color: #8c8c8c;
    line-height: 22px;
}

.formActions {
    text-align: center;
    margin-top: 24px;
}

:deep(.ant-pagination) {
    margin: 16px;
}

:deep(.ant-input),
:deep(.ant-picker),
:deep(.ant-select-selector),
:deep(.ant-input-number),
:deep(.ant-input-number-input) {
    border-radius: 6px;
}
</style>
