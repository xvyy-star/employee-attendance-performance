<template>
  <div class="UserList ListTemplate">
    <div class="topChunk">
      <a-form ref="formSearchRef" class="formSearch" layout="inline" :model="formSearch" @finish="FinishSearch">
        <a-form-item class="formSearch-item" label="员工姓名" name="name">
          <a-input v-model:value="formSearch.name" placeholder="请输入员工姓名" style="width: 220px" />
        </a-form-item>
        <a-form-item class="formSearch-item" label="员工状态" name="employeestatus">
          <a-select v-model:value="formSearch.employeestatus" placeholder="请选择员工状态" allowClear :options="employeeStatusOptions" style="width: 160px" />
        </a-form-item>
        <a-form-item class="formSearch-item">
          <a-space class="space">
            <a-button type="primary" html-type="submit">搜索</a-button>
            <a-button @click="ResetSearch">重置</a-button>
            <a-button v-if="canManageUsers" :loading="exporting" @click="ExportUsers">{{ selectedRowKeys.length ? `导出已选(${selectedRowKeys.length})` : '导出员工' }}</a-button>
            <a-upload v-if="canManageUsers" name="file" :action="`${apiUrl}/api/file/upload`" :show-upload-list="false" accept=".xls,.xlsx" @change="ImportUsersChange">
              <a-button :loading="importing">导入员工</a-button>
            </a-upload>
            <a-button v-if="canManageUsers" type="primary" @click="CreateAndUpdateVisible(true)">新增员工</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </div>

    <div class="centerChunk">
      <a-table
        class="table"
        row-key="id"
        :row-selection="tableRowSelection"
        :data-source="dataSource"
        :columns="columns"
        :pagination="pagination"
        :scroll="{ x: 1780 }"
        @change="TableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'employeestatus'">
            <a-tag :color="employeeStatusColorMap[record.employeestatus || '在职'] || 'default'">{{ record.employeestatus || '在职' }}</a-tag>
          </template>
          <template v-else-if="column.dataIndex === 'backendrole'">
            <a-tag :color="backendRoleColorMap[record.backendrole || 'EMPLOYEE'] || 'default'">{{ backendRoleLabelMap[record.backendrole || 'EMPLOYEE'] || '普通员工' }}</a-tag>
          </template>
          <template v-else-if="column.dataIndex === 'opera'">
            <a-space class="operaList">
              <a-button type="text" @click="OpenDetailDrawer(record)">详情</a-button>
              <a-button v-if="canManageUsers" type="link" @click="CreateAndUpdateVisible(false, record)">修改</a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <a-modal v-model:open="userVisible" :title="modalTitle" :width="920" :mask-closable="false" :footer="null" destroy-on-close>
      <a-form ref="formUserRef" :model="formUser" :rules="formUserRules" layout="vertical" @finish="CreateAndUpdateClick">
        <div class="formSection">
          <div class="sectionTitle">基本信息</div>
          <a-row :gutter="16">
            <a-col :span="12"><a-form-item label="员工姓名" name="name"><a-input v-model:value="formUser.name" placeholder="请输入员工姓名" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="账号" name="username"><a-input v-model:value="formUser.username" :disabled="!isCreateMode" placeholder="请输入登录账号" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="性别" name="gender"><a-select v-model:value="formUser.gender" placeholder="请选择性别" :options="genderOptions" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="手机号" name="phone"><a-input v-model:value="formUser.phone" placeholder="请输入手机号" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="邮箱" name="email"><a-input v-model:value="formUser.email" placeholder="请输入邮箱" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="身份证号" name="idcard"><a-input v-model:value="formUser.idcard" placeholder="请输入身份证号" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="出生日期" name="birthday"><a-date-picker v-model:value="formUser.birthday" valueFormat="YYYY-MM-DD" style="width: 100%" /></a-form-item></a-col>
          </a-row>
        </div>

        <div class="formSection">
          <div class="sectionTitle">任职信息</div>
          <a-row :gutter="16">
            <a-col :span="12"><a-form-item label="所属部门" name="departmentId"><a-select v-model:value="formUser.departmentId" placeholder="请选择所属部门" allowClear show-search option-filter-prop="label" :options="departmentOptions" @change="DepartmentChange" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="账号角色"><a-input :value="backendRoleLabelMap[formUser.backendrole]" disabled /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="岗位名称" name="position"><a-input v-model:value="formUser.position" placeholder="请输入岗位名称" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="职级" name="joblevel"><a-select v-model:value="formUser.joblevel" placeholder="请选择职级" allowClear :options="jobLevelOptions" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="入职日期" name="entrydate"><a-date-picker v-model:value="formUser.entrydate" valueFormat="YYYY-MM-DD" style="width: 100%" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="薪酬等级" name="salarylevel"><a-input v-model:value="formUser.salarylevel" placeholder="例如 P3 / M1" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="员工状态" name="employeestatus"><a-select v-model:value="formUser.employeestatus" placeholder="请选择员工状态" :options="employeeStatusOptions" /></a-form-item></a-col>
          </a-row>
        </div>

        <div class="formSection">
          <div class="sectionTitle">教育与经历</div>
          <a-row :gutter="16">
            <a-col :span="12"><a-form-item label="学历" name="education"><a-select v-model:value="formUser.education" placeholder="请选择学历" allowClear :options="educationOptions" /></a-form-item></a-col>
            <a-col :span="12"><a-form-item label="专业" name="major"><a-input v-model:value="formUser.major" placeholder="请输入所学专业" /></a-form-item></a-col>
            <a-col :span="24"><a-form-item label="工作经历" name="workexperience"><a-textarea v-model:value="formUser.workexperience" :rows="4" placeholder="请输入工作经历、项目经历或技能概况" /></a-form-item></a-col>
          </a-row>
        </div>
        <div class="formActions"><a-space><a-button type="primary" html-type="submit">确定</a-button><a-button @click="userVisible = false">取消</a-button></a-space></div>
      </a-form>
    </a-modal>

    <a-drawer v-model:open="detailVisible" title="员工详情" :width="760" placement="right" destroy-on-close>
      <a-descriptions v-if="detailState.id" :column="2" bordered size="small">
        <a-descriptions-item label="员工姓名">{{ detailState.name || '-' }}</a-descriptions-item>
        <a-descriptions-item label="账号">{{ detailState.username || '-' }}</a-descriptions-item>
        <a-descriptions-item label="性别">{{ detailState.gender || '-' }}</a-descriptions-item>
        <a-descriptions-item label="后台角色">{{ backendRoleLabelMap[detailState.backendrole || 'EMPLOYEE'] || '普通员工' }}</a-descriptions-item>
        <a-descriptions-item label="手机号">{{ detailState.phone || '-' }}</a-descriptions-item>
        <a-descriptions-item label="邮箱">{{ detailState.email || '-' }}</a-descriptions-item>
        <a-descriptions-item label="身份证号">{{ detailState.idcard || '-' }}</a-descriptions-item>
        <a-descriptions-item label="出生日期">{{ displayValue(detailState.birthday) }}</a-descriptions-item>
        <a-descriptions-item label="所属部门">{{ detailState.departmentname || '-' }}</a-descriptions-item>
        <a-descriptions-item label="岗位">{{ detailState.position || '-' }}</a-descriptions-item>
        <a-descriptions-item label="职级">{{ detailState.joblevel || '-' }}</a-descriptions-item>
        <a-descriptions-item label="入职日期">{{ displayValue(detailState.entrydate) }}</a-descriptions-item>
        <a-descriptions-item label="薪酬等级">{{ detailState.salarylevel || '-' }}</a-descriptions-item>
        <a-descriptions-item label="员工状态">{{ detailState.employeestatus || '-' }}</a-descriptions-item>
        <a-descriptions-item label="学历">{{ detailState.education || '-' }}</a-descriptions-item>
        <a-descriptions-item label="专业">{{ detailState.major || '-' }}</a-descriptions-item>
        <a-descriptions-item label="工作经历" :span="2">{{ detailState.workexperience || '-' }}</a-descriptions-item>
      </a-descriptions>
      <a-empty v-else description="暂无员工详情" />
    </a-drawer>
  </div>
</template>

<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { columns } from './index'
import verify from '@/utils/verify'
import { ClearReactiveObj } from '@/utils/func'
import { POST } from '@/utils/axios'
import { GetAppApiUrl } from '@/utils/auth'
import { useStore } from '@/store'

const useState = useStore()
const formSearchRef = ref(null)
const formSearch = reactive({})
const dataSource = ref([])
const requireParams = reactive({ page: 1, limit: 10, total: 10, order: 'addtime' })
const departmentList = ref([])
const userVisible = ref(false)
const modalTitle = ref('')
const formUser = reactive({})
const detailVisible = ref(false)
const detailState = reactive({})
const exporting = ref(false)
const importing = ref(false)
const selectedRowKeys = ref([])
const apiUrl = GetAppApiUrl()

const canManageUsers = computed(() => useState.canManageUsers)
const genderOptions = [{ label: '男', value: '男' }, { label: '女', value: '女' }]
const educationOptions = [{ label: '大专', value: '大专' }, { label: '本科', value: '本科' }, { label: '硕士', value: '硕士' }, { label: '博士', value: '博士' }]
const jobLevelOptions = [{ label: '初级', value: '初级' }, { label: '中级', value: '中级' }, { label: '高级', value: '高级' }, { label: '主管', value: '主管' }, { label: '经理', value: '经理' }]
const employeeStatusOptions = [{ label: '在职', value: '在职' }, { label: '休假', value: '休假' }, { label: '离职', value: '离职' }]
const employeeStatusColorMap = { 在职: 'green', 休假: 'gold', 离职: 'default' }
const backendRoleOptions = [{ label: '普通员工', value: 'EMPLOYEE' }, { label: '人事', value: 'HR' }, { label: '部门负责人', value: 'DEPT_MANAGER' }]
const backendRoleLabelMap = { ADMIN: '系统管理员', EMPLOYEE: '普通员工', HR: '人事', DEPT_MANAGER: '部门负责人' }
const backendRoleColorMap = { EMPLOYEE: 'default', HR: 'blue', DEPT_MANAGER: 'green' }
const departmentOptions = computed(() => departmentList.value.map((item) => ({ label: item.name, value: item.id })))
const pagination = computed(() => ({ current: requireParams.page, pageSize: requireParams.limit, total: requireParams.total }))
const isCreateMode = computed(() => !formUser.id)
const rowSelection = computed(() => ({
  selectedRowKeys: selectedRowKeys.value,
  preserveSelectedRowKeys: true,
  onChange: (keys) => { selectedRowKeys.value = keys },
}))
const tableRowSelection = computed(() => canManageUsers.value ? rowSelection.value : null)

const formUserRules = {
  name: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  phone: [{ required: true, trigger: 'blur', validator: verify.isPhoneNotNull }],
  email: [{ required: true, trigger: 'blur', validator: verify.isEmailNotNull }],
  idcard: [{ trigger: 'blur', validator: verify.isIdCard }],
}

const normalizeUser = (row) => ({
  ...row,
  departmentId: row?.departmentId ?? row?.departmentid,
  birthday: row?.birthday ? String(row.birthday).slice(0, 10) : undefined,
  entrydate: row?.entrydate ? String(row.entrydate).slice(0, 10) : undefined,
  employeestatus: row?.employeestatus || '在职',
  backendrole: row?.backendrole || 'EMPLOYEE',
})

const displayValue = (value) => !value ? '-' : String(value).slice(0, 10)
const FinishSearch = () => { requireParams.page = 1; GetUserData() }
const ResetSearch = () => { formSearchRef.value?.resetFields(); requireParams.page = 1; GetUserData() }
const DepartmentChange = (value, option) => { formUser.departmentId = value ?? undefined; formUser.departmentname = option?.label || '' }

const CreateAndUpdateVisible = (isCreate, rowVal = {}) => {
  if (!canManageUsers.value) return
  modalTitle.value = isCreate ? '新增员工' : '修改员工'
  userVisible.value = true
  ClearReactiveObj(formUser)
  Object.assign(formUser, { employeestatus: '在职', backendrole: 'EMPLOYEE' })
  if (!isCreate) Object.assign(formUser, normalizeUser(rowVal))
}

const CreateAndUpdateClick = async () => {
  const payload = Object.assign({
    role: '10',
    employeestatus: formUser.employeestatus || '在职',
    departmentname: formUser.departmentname || '',
    backendrole: formUser.backendrole || 'EMPLOYEE',
  }, formUser, isCreateMode.value ? {} : { username: undefined, password: undefined })
  const { code, msg } = await POST(`/user/${formUser.id ? 'update' : 'save'}`, payload)
  if (code != 0) return message.error(msg || `${modalTitle.value}失败`)
  userVisible.value = false
  message.success(isCreateMode.value ? '员工已创建，账号待系统管理员启用并设置密码' : `${modalTitle.value}成功`)
  GetUserData()
}

const DownloadBlobFile = (blobData, fileName = '员工档案.xlsx') => {
  const blob = blobData instanceof Blob ? blobData : new Blob([blobData])
  const objectUrl = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = objectUrl
  link.download = fileName
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(objectUrl)
}

const ExportUsers = async () => {
  if (!canManageUsers.value) return
  exporting.value = true
  try {
    const exportParams = selectedRowKeys.value.length ? { ids: selectedRowKeys.value } : { ...formSearch, order: requireParams.order }
    const result = await POST('/user/export', exportParams, { responseType: 'blob' })
    if (!result?.data) return message.error(result?.msg || '导出员工失败')
    DownloadBlobFile(result.data, result.name || '员工档案.xlsx')
    message.success('导出成功')
  } finally {
    exporting.value = false
  }
}

const ImportUsersChange = async (info) => {
  if (!canManageUsers.value) return
  if (info.file.status === 'uploading') {
    importing.value = true
    return
  }
  if (info.file.status === 'done') {
    const fileUrl = info.file.response?.data?.url
    if (!fileUrl) {
      importing.value = false
      return message.error('上传导入文件失败')
    }
    const { code, msg } = await POST('/user/importuser', { file: fileUrl })
    importing.value = false
    if (code != 0) return message.error(msg || '导入员工失败')
    message.success('导入员工成功，默认密码为 123456')
    requireParams.page = 1
    GetUserData()
    GetDepartmentList()
    return
  }
  if (info.file.status === 'error') {
    importing.value = false
    message.error('上传导入文件失败')
  }
}

const GetDepartmentList = async () => {
  if (!canManageUsers.value) return
  const { code, data } = await POST('/department/list', { page: 1, limit: 9999, order: 'addtime' })
  if (code == 0) departmentList.value = Array.isArray(data) ? data : data?.list || []
}

const GetUserData = async () => {
  const { code, data, msg } = await POST('/user/page', { ...formSearch, ...requireParams })
  if (code != 0) return message.error(msg || '获取员工列表失败')
  const { list = [], total = 0 } = data || {}
  dataSource.value = list.map((item, index) => normalizeUser({ ...item, serialNo: (requireParams.page - 1) * requireParams.limit + index + 1 }))
  requireParams.total = Number(total)
}

const OpenDetailDrawer = async (rowVal) => {
  const { code, data, msg } = await POST('/user/info', { id: rowVal.id })
  if (code != 0) return message.error(msg || '获取员工详情失败')
  ClearReactiveObj(detailState)
  Object.assign(detailState, normalizeUser(data || rowVal))
  detailVisible.value = true
}

const TableChange = (pageInfo) => {
  requireParams.page = pageInfo.current
  requireParams.limit = pageInfo.pageSize
  GetUserData()
}

const ResetPassword = async ({ id, username }) => {
  if (!canManageUsers.value) return
  const { code, data, msg } = await POST('/user/resetPass', { id, username })
  if (code != 0) return message.error(msg || '重置密码失败')
  message.success(data || '重置密码成功')
  GetUserData()
}

const DelRow = async ({ id }) => {
  if (!canManageUsers.value) return
  const { code, msg } = await POST('/user/delete', [id])
  if (code != 0) return message.error(msg || '删除失败')
  message.success('删除成功')
  GetUserData()
}

onMounted(() => {
  if (canManageUsers.value) {
    GetDepartmentList()
  }
  GetUserData()
})
</script>

<style lang="scss" scoped>
.UserList{width:100%;min-height:calc(100vh - 32px);display:flex;flex-direction:column}
.topChunk{width:100%;background:#fff;border-radius:8px;padding:20px 24px;margin-bottom:20px;box-shadow:0 2px 8px rgba(0,0,0,.06);border:1px solid #f0f0f0;flex-shrink:0}
.formSearch{display:flex;flex-wrap:wrap;gap:16px;align-items:flex-end}
.formSearch-item{margin-bottom:0}
.centerChunk{flex:1;min-height:0}
.table{height:100%;background:#fff;border-radius:8px;box-shadow:0 2px 8px rgba(0,0,0,.06)}
.table :deep(.ant-table-thead > tr > th){background:#fafafa;font-weight:600}
.formSection{margin-bottom:20px;padding:0 4px}
.sectionTitle{margin-bottom:16px;font-size:16px;font-weight:600;color:#262626}
.formActions{text-align:center;margin-top:8px}
.UserList :deep(.ant-pagination){margin:16px}
:deep(.operaList){display:flex;justify-content:center;gap:4px;flex-wrap:nowrap}
</style>
