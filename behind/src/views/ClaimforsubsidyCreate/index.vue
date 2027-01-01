
<template>
    <div class="CreateTemplate">
        <p class="title">{{ formData.id ? '修改' : '录入' }}补助申领</p><a-divider />
        
                <a-form 
                    ref="formRef"    
                    :model="formData"
                    :rules="formRules"
                    
                    v-bind="{ 
                        labelCol: { style: { width: '180px' } } 
                    }"
                
                    @finish="OnSubmit">
                    <a-row :gutter="24">
                        
                            <a-col :span="12" >
                                <a-form-item label="申领人姓名"  name="name">
                                    <a-input v-model:value="formData.name"
                                        placeholder="请输入申领人姓名"/>
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" >
                                <a-form-item label="申领人部门"  name="claimantdepartment">
                                    <a-input v-model:value="formData.claimantdepartment"
                                        placeholder="请输入申领人部门"/>
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" >
                                <a-form-item label="申领人职位"  name="claimantposition">
                                    <a-input v-model:value="formData.claimantposition"
                                        placeholder="请输入申领人职位"/>
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" >
                                <a-form-item label="申领日期"  name="applicationdate">
                                    <a-date-picker
                                        v-model:value="formData.applicationdate" format="YYYY-MM-DD"
                                        valueFormat="YYYY-MM-DD" placeholder="选择时间" />
                                </a-form-item>
                            </a-col>
                        
                                <a-col :span="12" >
                                    <a-form-item label="补助类型"  name="typeofsubsidy">
                                        <a-select v-model:value="formData.typeofsubsidy" placeholder="请选择补助类型" allowClear>
                                            
                                                        <a-select-option value="出差">出差</a-select-option>
                                                     
                                                        <a-select-option value="加班">加班</a-select-option>
                                                    
                                        </a-select>
                                    </a-form-item>
                                </a-col>
                            
                            <a-col :span="12" >
                                <a-form-item label="申领金额"  name="claimamount">
                                    <a-input-number 
                                        v-model:value="formData.claimamount" :min="0" :max="99999999999" />
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" >
                                <a-form-item label="备注信息"  name="remarkinformation">
                                    <a-textarea v-model:value="formData.remarkinformation" placeholder="请输入备注信息"
                                            :auto-size="{ minRows: 10, maxRows: 10 }" />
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
import { GetAppApiUrl, SetImgUrl } from "@/utils/auth/index";;
const apiUrl = GetAppApiUrl();
import { POST } from "@/utils/axios";
import { useStore } from "@/store";
const useState = useStore();
import { Editor, Toolbar } from "@wangeditor/editor-for-vue";
import "@wangeditor/editor/dist/css/style.css";
const router = useRouter();
const route = useRoute();

                // 基础form相关
                const formRef = ref(null);
                const formData = reactive({});
                const formRules = reactive({
                    
                });
                
                
                const GetBase64 = (img, callback) => {
                    const reader = new FileReader();
                    reader.addEventListener('load', () => callback(reader.result));
                    reader.readAsDataURL(img);
                }
                
                const mode = 'default';
                const toolbarConfig = {
                    excludeKeys: [
                        "group-video", "fullScreen"
                    ]
                };
                const editorConfig = {
                    placeholder: '请输入内容...',
                    MENU_CONF: {
                        uploadImage: {
                            server: `${apiUrl}/api/file/upload`,
                            fieldName: 'file',
                            methods: 'post',
                            // 单个文件上传成功之后
                            onSuccess(file, res) {},
                            // 自定义插入图片
                            customInsert(res, insertFn) {
                                const { code, data } = res;
                                if (code != 0) return;
                                const { url, alt, href } = data;
                                insertFn(SetImgUrl(url), alt, href);
                            },
                        },
                    },
                };
            
const typeofsubsidySelectList = ref([])                    

                // 提交
                const OnSubmit = async (values) => {
                    const { id } = formData;
                    const data = Object.assign(values, formData, {
                        id,
                        
                    })
                    const { code } = await POST(`/claimforsubsidy/${id != undefined ? "update" : "save"}`, data);
                    if (code != 0) return message.error('创建失败');
                    
                            router.push('/ClaimforsubsidyList');
                        
                }
                // 重置表单
                const OnReset = () => {
                    formRef.value.resetFields();
                }
            

onMounted(() => {
    
    const { type, editVal } = history.state;
    if (type == 1) {
        nextTick(() => {
            const editObj = JSON.parse(editVal);
             
                Object.assign(formData, editObj, {
                    
                })
            
        })
    }
})
// 组件销毁时，也及时销毁编辑器
onBeforeUnmount(() => {
    
                  
            
})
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
    :deep(.ant-image) {
        width: 100%;
        height: 100px;

        .ant-image-img {
            height: 100%;
        }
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
    
    .toolbarAndeditor {
        border-radius: 8px;
        :deep(.w-e-toolbar) {
            border-top-left-radius: 8px;
            border-top-right-radius: 8px;
        }
    }
}
        
</style>
        