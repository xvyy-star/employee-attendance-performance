
<template>
    <div class="CreateTemplate">
        <p class="title">{{ formData.id ? '修改' : '录入' }}部门信息</p><a-divider />
        
                <a-form 
                    ref="formRef"    
                    :model="formData"
                    :rules="formRules"
                    v-bind="{ 
                        labelCol: { style: { width: '180px' } } 
                    }"
                    @finish="OnSubmit">
                    <a-row :gutter="24">
                        
                        <a-col :span="12">
                            <a-form-item label="部门名称" name="name">
                                <a-input v-model:value="formData.name" placeholder="请输入部门名称"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="负责人" name="leader">
                                <a-input v-model:value="formData.leader" placeholder="请输入负责人"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="联系电话" name="phone">
                                <a-input v-model:value="formData.phone" placeholder="请输入联系电话"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="邮箱" name="email">
                                <a-input v-model:value="formData.email" placeholder="请输入邮箱"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="状态" name="status">
                                <a-radio-group v-model:value="formData.status" placeholder="请选择状态">
                                    <a-radio value="启用">启用</a-radio>
                                    <a-radio value="停用">停用</a-radio>
                                </a-radio-group>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="排序" name="sort">
                                <a-input-number v-model:value="formData.sort" :min="0" placeholder="请输入排序号" style="width: 100%"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="24">
                            <a-form-item label="备注" name="remark">
                                <a-textarea v-model:value="formData.remark" placeholder="请输入备注" :rows="3"/>
                            </a-form-item>
                        </a-col>
                        
                    <a-col :span="24">
                        <a-form-item :wrapper-col="{ span: 10, offset: 10 }">
                            <a-button type="primary" html-type="submit">提交</a-button>
                            <a-button style="margin-left: 10px" @click="OnReset">重置</a-button>
                        </a-form-item>
                    </a-col>
                
                    </a-row>
                </a-form>
            
    </div>
</template>
<script setup>
import { message } from "ant-design-vue";
import dayjs from "dayjs";
import { POST } from "@/utils/axios";
import { useStore } from "@/store";
const useState = useStore();
const router = useRouter();
const route = useRoute();

const formRef = ref(null);
const formData = reactive({ status: '启用' });
const formRules = reactive({
    name: [
        {
            required: true,
            message: '请输入部门名称!',
            trigger: 'blur',
        }
    ],
});

const OnSubmit = async (values) => {
    const { id } = formData;
    const data = Object.assign(values, formData, { id });
    const { code } = await POST(`/department/${id != undefined ? "update" : "save"}`, data);
    if (code != 0) return message.error('操作失败');
    message.success('操作成功');
    router.push('/departmentList');
}
const OnReset = () => {
    formRef.value.resetFields();
}

onMounted(() => {
    const { type, editVal } = history.state;
    if (type == 1) {
        nextTick(() => {
            const editObj = JSON.parse(editVal);
            Object.assign(formData, editObj);
        })
    }
})
onBeforeUnmount(() => {})
</script>
<style lang="scss" scoped>
.CreateTemplate {
    min-height: 100%;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    padding: 24px 0;

    .title {
        font-size: 24px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 8px;
        line-height: 1.4;
        padding: 0 24px;
    }

    :deep(.ant-divider) {
        margin: 16px 0 24px 0;
        border-color: #e5e7eb;
    }
    :deep(.ant-form) {
        flex: 1;
        padding: 0 24px;
        box-sizing: border-box;
    }

    :deep(.ant-row) {
        margin-left: 0 !important;
        margin-right: 0 !important;
    }
}
</style>
