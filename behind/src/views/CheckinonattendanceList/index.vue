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
                <a-form-item class="formSearch-item" label="员工姓名" name="username">
                    <a-input v-model:value="formSearch.username" placeholder="请输入员工姓名" style="width: 180px" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="打卡状态" name="status">
                    <a-select
                        v-model:value="formSearch.status"
                        placeholder="请选择状态"
                        allowClear
                        style="width: 140px"
                        :options="statusOptions"
                    />
                </a-form-item>
                <a-form-item class="formSearch-item" label="考勤类别" name="attendancecategory">
                    <a-select
                        v-model:value="formSearch.attendancecategory"
                        placeholder="请选择类别"
                        allowClear
                        style="width: 140px"
                        :options="attendanceCategoryOptions"
                    />
                </a-form-item>
                <a-form-item class="formSearch-item" label="GPS校验" name="gpsresult">
                    <a-select
                        v-model:value="formSearch.gpsresult"
                        placeholder="请选择GPS结果"
                        allowClear
                        style="width: 160px"
                        :options="gpsResultOptions"
                    />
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
            <a-table
                class="table"
                row-key="id"
                :data-source="dataSource"
                :columns="columns"
                :pagination="pagination"
                :scroll="{ x: 1450 }"
                @change="TableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'serialNo'">
                        {{ record.serialNo }}
                    </template>
                    <template v-else-if="column.dataIndex === 'status'">
                        <a-tag :color="record.status === '签到' ? 'green' : 'blue'">
                            {{ record.status || '-' }}
                        </a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'attendancecategory'">
                        <a-tag :color="record.attendancecategory === '外勤' ? 'orange' : 'default'">
                            {{ record.attendancecategory || '内勤' }}
                        </a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'checkinmethod'">
                        <a-tag color="processing">{{ record.checkinmethod || '普通打卡' }}</a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'gpsresult'">
                        <a-tag :color="gpsResultColor(record.gpsresult)">
                            {{ record.gpsresult || '未校验' }}
                        </a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space>
                            <a-popconfirm v-if="!useState.isAdmin" title="确定删除这条打卡记录吗？" ok-text="确定" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-drawer
            v-model:open="messageVisible"
            :width="720"
            title="打卡详情"
            placement="right"
        >
            <a-descriptions bordered size="small" :column="2">
                <a-descriptions-item label="员工姓名">{{ messageFormState.username || '-' }}</a-descriptions-item>
                <a-descriptions-item label="打卡名称">{{ messageFormState.name || '-' }}</a-descriptions-item>
                <a-descriptions-item label="打卡状态">{{ messageFormState.status || '-' }}</a-descriptions-item>
                <a-descriptions-item label="考勤类别">{{ messageFormState.attendancecategory || '内勤' }}</a-descriptions-item>
                <a-descriptions-item label="打卡方式">{{ messageFormState.checkinmethod || '普通打卡' }}</a-descriptions-item>
                <a-descriptions-item label="GPS校验">{{ messageFormState.gpsresult || '未校验' }}</a-descriptions-item>
                <a-descriptions-item label="打卡时间">{{ messageFormState.checkintime || '-' }}</a-descriptions-item>
                <a-descriptions-item label="地点名称">{{ messageFormState.locationname || '-' }}</a-descriptions-item>
                <a-descriptions-item label="纬度">{{ showCoordinate(messageFormState.latitude) }}</a-descriptions-item>
                <a-descriptions-item label="经度">{{ showCoordinate(messageFormState.longitude) }}</a-descriptions-item>
                <a-descriptions-item label="距离办公点">
                    {{ messageFormState.gpsdistance !== null && messageFormState.gpsdistance !== undefined ? `${messageFormState.gpsdistance} 米` : '-' }}
                </a-descriptions-item>
                <a-descriptions-item label="创建时间">{{ messageFormState.addtime || '-' }}</a-descriptions-item>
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
const messageVisible = ref(false)
const messageFormState = reactive({})
const formSearch = reactive({})
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'checkintime',
})

const statusOptions = [
    { label: '签到', value: '签到' },
    { label: '签退', value: '签退' },
]
const attendanceCategoryOptions = [
    { label: '内勤', value: '内勤' },
    { label: '外勤', value: '外勤' },
]
const gpsResultOptions = [
    { label: '范围内', value: '范围内' },
    { label: '外勤打卡', value: '外勤打卡' },
    { label: '未配置规则地点', value: '未配置规则地点' },
    { label: '未校验', value: '未校验' },
]

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}))

const gpsResultColor = (result) => {
    if (result === '范围内' || result === '外勤打卡') return 'green'
    if (result === '未配置规则地点') return 'gold'
    if (result === '范围外') return 'red'
    return 'default'
}

const showCoordinate = (value) => value === null || value === undefined ? '-' : value

const FinishSearch = () => {
    requireParams.page = 1
    GetData()
}

const ResetSearch = () => {
    formSearchRef.value?.resetFields?.()
    requireParams.page = 1
    GetData()
}

const GetData = async () => {
    const { code, data } = await POST('/checkinonattendance/page', { ...requireParams, ...formSearch })
    if (code != 0) return message.error('获取打卡列表失败')
    const list = data?.list || []
    dataSource.value = list.map((item, index) => ({
        ...item,
        serialNo: (requireParams.page - 1) * requireParams.limit + index + 1,
    }))
    requireParams.total = Number(data?.total || 0)
}

const TableChange = (pageInfo) => {
    requireParams.page = pageInfo.current
    requireParams.limit = pageInfo.pageSize
    GetData()
}

const DelRow = async ({ id }) => {
    const { code, msg } = await POST('/checkinonattendance/delete', [id])
    if (code != 0) return message.error(msg || '删除失败')
    message.success('删除成功')
    GetData()
}

const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/checkinonattendance/info', { id })
    if (code != 0) return message.error('获取打卡详情失败')
    messageVisible.value = true
    ClearReactiveObj(messageFormState)
    Object.assign(messageFormState, data || {})
}

onMounted(() => {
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

:deep(.ant-pagination) {
    margin: 16px;
}
</style>
