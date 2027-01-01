<template>
    <div class="accounts">
        <header><h2>账号与角色</h2><a-button type="primary" @click="openCreate"><template #icon><PlusOutlined /></template>新增账号</a-button></header>
        <a-form layout="inline" class="filters" @finish="search">
            <a-form-item label="账号"><a-input v-model:value="filter.username" allow-clear /></a-form-item>
            <a-form-item label="角色"><a-select v-model:value="filter.backendrole" :options="roleOptions" allow-clear style="width: 160px" /></a-form-item>
            <a-form-item><a-space><a-button html-type="submit" :loading="loading"><template #icon><SearchOutlined /></template>查询</a-button><a-tooltip title="刷新"><a-button aria-label="刷新" @click="load"><template #icon><ReloadOutlined /></template></a-button></a-tooltip></a-space></a-form-item>
        </a-form>
        <a-alert v-if="error" type="error" :message="error" show-icon class="error" />
        <a-table :columns="columns" :data-source="rows" :loading="loading" row-key="id" :pagination="pagination" :scroll="{ x: 850 }" @change="changePage">
            <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'backendrole'"><a-tag>{{ roleLabels[record.backendrole] || record.backendrole }}</a-tag></template>
                <template v-else-if="column.key === 'accountEnabled'"><a-tag :color="record.accountEnabled ? 'green' : 'default'">{{ record.accountEnabled ? '启用' : '停用' }}</a-tag></template>
                <template v-else-if="column.key === 'actions'">
                    <a-space><a-tooltip title="编辑角色与状态"><a-button type="text" aria-label="编辑角色与状态" @click="openEdit(record)"><template #icon><EditOutlined /></template></a-button></a-tooltip><a-tooltip title="重置密码"><a-button type="text" aria-label="重置密码" @click="openPassword(record)"><template #icon><KeyOutlined /></template></a-button></a-tooltip></a-space>
                </template>
            </template>
        </a-table>
        <a-modal v-model:open="visible" :title="isCreate ? '新增账号' : '角色与状态'" :footer="null" :width="480" :mask-closable="false" destroy-on-close>
            <a-form :model="form" layout="vertical" @finish="save">
                <a-form-item label="账号" name="username" :rules="[{ required: true }]"><a-input v-model:value="form.username" :disabled="!isCreate" :maxlength="64" /></a-form-item>
                <a-form-item v-if="isCreate" label="姓名" name="name" :rules="[{ required: true }]"><a-input v-model:value="form.name" :maxlength="50" /></a-form-item>
                <a-form-item label="角色" name="backendrole" :rules="[{ required: true }]"><a-select v-model:value="form.backendrole" :options="roleOptions" /></a-form-item>
                <a-form-item label="账号启用"><a-switch v-model:checked="form.accountEnabled" /></a-form-item>
                <a-form-item v-if="isCreate" label="初始密码" name="password" :rules="passwordRules"><a-input-password v-model:value="form.password" autocomplete="new-password" /></a-form-item>
                <a-alert v-if="formError" :message="formError" type="error" show-icon class="error" />
                <div class="actions"><a-button @click="visible = false">取消</a-button><a-button type="primary" html-type="submit" :loading="saving">保存</a-button></div>
            </a-form>
        </a-modal>
        <a-modal v-model:open="passwordVisible" title="重置密码" :footer="null" :width="440" :mask-closable="false" destroy-on-close>
            <a-form :model="passwordForm" layout="vertical" @finish="resetPassword">
                <a-form-item label="账号"><a-input :value="passwordForm.username" disabled /></a-form-item>
                <a-form-item label="新密码" name="password" :rules="passwordRules"><a-input-password v-model:value="passwordForm.password" autocomplete="new-password" /></a-form-item>
                <a-form-item label="确认密码" name="confirmation" :rules="[{ required: true }]"><a-input-password v-model:value="passwordForm.confirmation" autocomplete="new-password" /></a-form-item>
                <a-alert v-if="formError" :message="formError" type="error" show-icon class="error" />
                <div class="actions"><a-button @click="passwordVisible = false">取消</a-button><a-button type="primary" html-type="submit" :loading="saving">重置密码</a-button></div>
            </a-form>
        </a-modal>
    </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { PlusOutlined, SearchOutlined, ReloadOutlined, EditOutlined, KeyOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import { POST } from '@/utils/axios';

const roleLabels = { ADMIN: '系统管理员', HR: 'HR人事', DEPT_MANAGER: '部门经理', EMPLOYEE: '员工' };
const roleOptions = Object.entries(roleLabels).map(([value, label]) => ({ value, label }));
const columns = [
    { title: '账号', dataIndex: 'username', key: 'username', width: 160 },
    { title: '姓名', dataIndex: 'name', key: 'name', width: 120 },
    { title: '角色', key: 'backendrole', width: 130 },
    { title: '部门', dataIndex: 'departmentname', key: 'departmentname', width: 140 },
    { title: '员工状态', dataIndex: 'employeestatus', key: 'employeestatus', width: 100 },
    { title: '账号状态', key: 'accountEnabled', width: 100 },
    { title: '操作', key: 'actions', width: 100, fixed: 'right' },
];
const rows = ref([]), loading = ref(false), saving = ref(false), error = ref(''), formError = ref('');
const visible = ref(false), passwordVisible = ref(false), isCreate = ref(false);
const filter = reactive({ username: '', backendrole: undefined, page: 1, limit: 20 });
const total = ref(0);
const pagination = computed(() => ({ current: filter.page, pageSize: filter.limit, total: total.value, showSizeChanger: true }));
const form = reactive({}), passwordForm = reactive({});
const passwordRules = [{ required: true, min: 8, max: 128, message: '请输入8至128位密码' }];

async function load() {
    loading.value = true;
    error.value = '';
    try {
        const result = await POST('/accounts/page', { ...filter });
        if (result.code != 0) throw new Error(result.msg || '账号查询失败');
        rows.value = result.data.list;
        total.value = Number(result.data.total);
    } catch (e) { error.value = e.message || '账号查询失败'; }
    finally { loading.value = false; }
}
function search() { filter.page = 1; load(); }
function changePage(page) { filter.page = page.current; filter.limit = page.pageSize; load(); }
function openCreate() {
    Object.keys(form).forEach(key => delete form[key]);
    Object.assign(form, { username: '', name: '', backendrole: 'EMPLOYEE', accountEnabled: true, password: '' });
    isCreate.value = true; formError.value = ''; visible.value = true;
}
function openEdit(row) {
    Object.keys(form).forEach(key => delete form[key]);
    Object.assign(form, { id: row.id, username: row.username, backendrole: row.backendrole, accountEnabled: row.accountEnabled });
    isCreate.value = false; formError.value = ''; visible.value = true;
}
function openPassword(row) {
    Object.assign(passwordForm, { id: row.id, username: row.username, password: '', confirmation: '' });
    formError.value = ''; passwordVisible.value = true;
}
async function save() {
    if (saving.value) return;
    saving.value = true; formError.value = '';
    try {
        const result = await POST(`/accounts/${isCreate.value ? 'create' : 'update'}`, { ...form });
        if (result.code != 0) throw new Error(result.msg || '保存失败');
        visible.value = false; form.password = ''; message.success('账号已保存'); await load();
    } catch (e) { formError.value = e.message || '保存失败'; }
    finally { saving.value = false; }
}
async function resetPassword() {
    if (passwordForm.password !== passwordForm.confirmation) { formError.value = '两次密码不一致'; return; }
    if (saving.value) return;
    saving.value = true; formError.value = '';
    try {
        const result = await POST('/accounts/resetPassword', { id: passwordForm.id, password: passwordForm.password });
        if (result.code != 0) throw new Error(result.msg || '重置失败');
        passwordVisible.value = false; passwordForm.password = ''; passwordForm.confirmation = ''; message.success('密码已重置');
    } catch (e) { formError.value = e.message || '重置失败'; }
    finally { saving.value = false; }
}
onMounted(load);
</script>

<style scoped>
.accounts { padding: 24px; min-width: 0; color: #202124; color-scheme: light; }
header { display: flex; justify-content: space-between; align-items: center; gap: 16px; margin-bottom: 24px; }
h2 { margin: 0; font-size: 20px; color: #202124; }
.filters { margin-bottom: 20px; display: flex; gap: 12px 0; }
.filters :deep(.ant-input-affix-wrapper > .ant-input) { border: 0 !important; padding: 0 !important; box-shadow: none !important; }
.error { margin-bottom: 16px; }
.actions { display: flex; justify-content: flex-end; gap: 8px; }
@media (max-width: 600px) {
    .accounts { padding: 12px; }
    header { flex-wrap: wrap; }
    .filters { display: block; }
    .filters :deep(.ant-form-item) { margin: 0 0 12px; }
    .filters :deep(.ant-form-item-row) { flex-direction: column; align-items: stretch; }
    .filters :deep(.ant-form-item-label) { text-align: left; }
    .filters :deep(.ant-select) { width: 100% !important; }
}
</style>
