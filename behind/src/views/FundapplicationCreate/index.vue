
<template>
    <div class="CreateTemplate">
        <p class="title">{{ formData.id ? '修改' : '录入' }}出差申请</p><a-divider />
        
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
                                <a-form-item label="结束时间"  name="endtime">
                                    <a-date-picker
                                        v-model:value="formData.endtime" format="YYYY-MM-DD HH:mm:ss"
                                        valueFormat="YYYY-MM-DD HH:mm:ss" placeholder="选择时间"
                                        :show-time="{ defaultValue: dayjs('00:00:00', 'HH:mm:ss') }" />
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" >
                                <a-form-item label="开始时间"  name="starttime">
                                    <a-date-picker
                                        v-model:value="formData.starttime" format="YYYY-MM-DD HH:mm:ss"
                                        valueFormat="YYYY-MM-DD HH:mm:ss" placeholder="选择时间"
                                        :show-time="{ defaultValue: dayjs('00:00:00', 'HH:mm:ss') }" />
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" >
                                <a-form-item label="申请名称"  name="applicationname">
                                    <a-input v-model:value="formData.applicationname"
                                        placeholder="请输入申请名称"/>
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" >
                                <a-form-item label="申请原因"  name="reasonforapplication">
                                    <a-textarea v-model:value="formData.reasonforapplication" placeholder="请输入申请原因"
                                            :auto-size="{ minRows: 10, maxRows: 10 }" />
                                </a-form-item>
                            </a-col>
                        
                            <a-col :span="12" > 
                                <a-form-item label="图片"  name="photo">
                                    <a-upload v-model:file-list="formData.photo" name="file" list-type="picture-card"
                                        class="cover-uploader" :show-upload-list="false" :action="`${apiUrl}/api/file/upload`" :maxCount="1"
                                        @change="PhotoUploadChange">
                                        <a-image v-if="photoImageUrl" :src="photoImageUrl" :preview="false" />
                                        <a-image v-else-if="formData.photo" :src="SetImgUrl(formData.photo[0].url)" :preview="false" />
                                        <div v-else class="coverDefault">
                                            <PlusOutlined />
                                            <div class="ant-upload-text">上传图片</div>
                                        </div>
                                    </a-upload>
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
                let photoImageUrl = ref();
                      
                    const PhotoUploadChange = info => {
                        if (info.file.status === 'uploading') {
                            return;
                        }
                        if (info.file.status === 'done') {
                            // Get this url from response in real world.
                            GetBase64(info.file.originFileObj, base64Url => {
                                photoImageUrl.value = base64Url;
                            });
                        }
                        if (info.file.status === 'error') {
                            message.error('上传失败！');
                        }
                    }
                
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
            
                    

                // 提交
                const OnSubmit = async (values) => {
                    const { id } = formData;
                    const data = Object.assign(values, formData, {
                        id,
                        
                            photo: formData.photo ? formData.photo[0]?.url == undefined ? values.photo[0]?.response?.data?.url : values.photo[0]?.url : undefined,
                        
                    })
                    const { code } = await POST(`/fundapplication/${id != undefined ? "update" : "save"}`, data);
                    if (code != 0) return message.error('创建失败');
                    
                            router.push('/FundapplicationList');
                        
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
                    
                            photo: editObj.photo ? [Object.assign({ url: SetImgUrl(editObj.photo) })] : undefined,
                        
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
        