<template>
    <div class="CreateTemplate">
        <div class="form-container">
            <a-alert
                v-if="ruleLoaded"
                type="info"
                show-icon
                class="ruleAlert"
                message="当前生效考勤规则"
            >
                <template #description>
                    <div class="ruleInfo">
                        <span>规则名称：{{ currentRule.name || '未命名规则' }}</span>
                        <span>考勤类型：{{ currentRule.ruletype || '固定排班' }}</span>
                        <span>上下班时间：{{ formatTimeRange(currentRule.workstarttime, currentRule.workendtime) }}</span>
                        <span>办公地点：{{ currentRule.worklocation || '未配置' }}</span>
                        <span>GPS范围：{{ currentRule.gpsrange ? `${currentRule.gpsrange} 米` : '未配置' }}</span>
                        <span>允许外勤：{{ currentRule.allowfieldattendance || '否' }}</span>
                    </div>
                </template>
            </a-alert>

            <a-form
                ref="formRef"
                layout="vertical"
                :model="formData"
                :rules="formRules"
                @finish="OnSubmit"
            >
                <div class="form-section">
                    <h3 class="section-title">打卡信息</h3>
                    <a-row :gutter="24">
                        <a-col :span="12">
                            <a-form-item label="考勤类别" name="attendancecategory">
                                <a-radio-group v-model:value="formData.attendancecategory">
                                    <a-radio value="内勤">内勤</a-radio>
                                    <a-radio value="外勤" :disabled="fieldAttendanceDisabled">外勤</a-radio>
                                </a-radio-group>
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="打卡状态" name="status">
                                <a-radio-group v-model:value="formData.status">
                                    <a-radio value="签到">签到</a-radio>
                                    <a-radio value="签退">签退</a-radio>
                                </a-radio-group>
                            </a-form-item>
                        </a-col>
                    </a-row>

                    <a-row :gutter="24">
                        <a-col :span="12">
                            <a-form-item label="打卡名称" name="name">
                                <a-input
                                    v-model:value="formData.name"
                                    placeholder="可不填，系统会自动生成"
                                    @input="nameTouched = true"
                                />
                            </a-form-item>
                        </a-col>
                        <a-col :span="12">
                            <a-form-item label="地点名称" name="locationname">
                                <a-input
                                    :value="formData.locationname || ''"
                                    placeholder="请通过定位或地图选点获取"
                                    readonly
                                />
                            </a-form-item>
                        </a-col>
                    </a-row>
                </div>

                <div class="form-section">
                    <h3 class="section-title">GPS定位</h3>

                    <div class="gpsToolBar">
                        <a-space wrap>
                            <a-button type="primary" :loading="locationLoading" @click.prevent="LocateByBrowser()">
                                获取当前位置
                            </a-button>
                            <a-button @click.prevent="OpenMapPicker">
                                地图选点
                            </a-button>
                            <a-button @click.prevent="ClearLocation">清空定位</a-button>
                        </a-space>
                        <p class="gpsHint">{{ gpsHint }}</p>
                    </div>

                    <a-descriptions bordered size="small" :column="2" class="gpsSummary">
                        <a-descriptions-item label="当前坐标">
                            {{ coordinateText }}
                        </a-descriptions-item>
                        <a-descriptions-item label="预计距离办公点">
                            {{ distancePreviewText }}
                        </a-descriptions-item>
                        <a-descriptions-item label="预计校验结果">
                            <a-tag :color="gpsPreviewColor">{{ gpsPreviewText }}</a-tag>
                        </a-descriptions-item>
                        <a-descriptions-item label="定位时间">
                            {{ locationUpdatedAt || '-' }}
                        </a-descriptions-item>
                    </a-descriptions>
                </div>

                <div class="form-actions">
                    <a-button type="primary" html-type="submit" size="large">
                        {{ formData.id ? '更新打卡' : '提交打卡' }}
                    </a-button>
                    <a-button size="large" @click="OnReset">重置</a-button>
                </div>
            </a-form>
        </div>

        <a-modal
            v-model:open="mapModalVisible"
            title="高德地图选点"
            :footer="null"
            :width="960"
            :force-render="true"
            @cancel="CloseMapPicker"
            @afterOpenChange="HandleMapModalVisibleChange"
        >
            <div class="mapPicker">
                <div class="mapToolbar">
                    <a-space wrap>
                        <a-button type="primary" :loading="mapLocating" @click="LocateByBrowser({ syncToForm: false, centerMap: true })">
                            定位到我的当前位置
                        </a-button>
                        <span class="mapStatus">{{ mapStatusText }}</span>
                    </a-space>
                </div>

                <div ref="mapContainerRef" class="mapContainer" style="width: 100%; height: 420px; min-height: 420px;"></div>

                <a-descriptions bordered size="small" :column="2" class="mapSummary">
                    <a-descriptions-item label="选中地点">
                        {{ selectedLocation.address || '请点击地图选择地点' }}
                    </a-descriptions-item>
                    <a-descriptions-item label="经纬度">
                        {{ selectedCoordinateText }}
                    </a-descriptions-item>
                </a-descriptions>

                <div class="mapActions">
                    <a-button @click="CloseMapPicker">取消</a-button>
                    <a-button type="primary" :disabled="!selectedLocation.longitude || !selectedLocation.latitude" @click="ConfirmMapSelection">
                        确认地点
                    </a-button>
                </div>
            </div>
        </a-modal>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue'
import { POST } from '@/utils/axios'
import { AMAP_KEY_MISSING, hasAmapKey, loadAmapSdk, reverseGeocode } from '@/utils/amap'

const router = useRouter()
const formRef = ref(null)
const mapContainerRef = ref(null)
const ruleLoaded = ref(false)
const locationLoading = ref(false)
const mapLocating = ref(false)
const mapModalVisible = ref(false)
const mapPendingInit = ref(false)
const locationUpdatedAt = ref('')
const nameTouched = ref(false)
const mapStatusText = ref('点击地图选择地点')
const currentRule = reactive({})
const selectedLocation = reactive({
    latitude: undefined,
    longitude: undefined,
    address: '',
})
const formData = reactive({
    status: '签到',
    attendancecategory: '内勤',
    locationname: '',
    latitude: undefined,
    longitude: undefined,
})

let mapInstance = null
let markerInstance = null

const formRules = {
    status: [{ required: true, message: '请选择打卡状态', trigger: 'change' }],
    attendancecategory: [{ required: true, message: '请选择考勤类别', trigger: 'change' }],
}

const hasAmapConfigured = computed(() => hasAmapKey())

const fieldAttendanceDisabled = computed(() => {
    return ruleLoaded.value && currentRule.allowfieldattendance && currentRule.allowfieldattendance !== '是'
})

const hasRuleGps = computed(() => {
    return currentRule.worklatitude !== null
        && currentRule.worklatitude !== undefined
        && currentRule.worklongitude !== null
        && currentRule.worklongitude !== undefined
        && currentRule.gpsrange !== null
        && currentRule.gpsrange !== undefined
})

const coordinateText = computed(() => {
    if (formData.latitude === undefined || formData.latitude === null || formData.longitude === undefined || formData.longitude === null) {
        return '-'
    }
    return `${formData.latitude}, ${formData.longitude}`
})

const selectedCoordinateText = computed(() => {
    if (selectedLocation.latitude === undefined || selectedLocation.longitude === undefined) {
        return '-'
    }
    return `${selectedLocation.latitude}, ${selectedLocation.longitude}`
})

const distancePreview = computed(() => {
    if (!hasRuleGps.value) return null
    if (formData.latitude === undefined || formData.latitude === null || formData.longitude === undefined || formData.longitude === null) {
        return null
    }
    return roundDistance(calculateDistanceMeter(
        Number(formData.latitude),
        Number(formData.longitude),
        Number(currentRule.worklatitude),
        Number(currentRule.worklongitude),
    ))
})

const distancePreviewText = computed(() => {
    if (distancePreview.value === null) return '待定位'
    return formatDistance(distancePreview.value)
})

const gpsPreviewText = computed(() => {
    if (formData.attendancecategory === '外勤') {
        if (fieldAttendanceDisabled.value) return '当前规则未开启外勤'
        return coordinateText.value === '-' ? '需要先完成定位' : '外勤打卡'
    }
    if (!hasRuleGps.value) {
        return coordinateText.value === '-' ? '未校验' : '规则未配置办公地点'
    }
    if (distancePreview.value === null) {
        return '待定位'
    }
    return distancePreview.value <= Number(currentRule.gpsrange) ? '预计范围内' : '预计超出范围'
})

const gpsPreviewColor = computed(() => {
    if (gpsPreviewText.value.includes('超出') || gpsPreviewText.value.includes('未开启')) return 'red'
    if (gpsPreviewText.value.includes('范围内') || gpsPreviewText.value.includes('外勤')) return 'green'
    if (gpsPreviewText.value.includes('未配置')) return 'gold'
    return 'blue'
})

const gpsHint = computed(() => {
    if (formData.attendancecategory === '外勤') {
        return fieldAttendanceDisabled.value
            ? '当前生效规则未开启外勤打卡，如需演示请先在考勤规则里开启。'
            : '外勤打卡支持浏览器定位和地图选点，确认地点后系统会自动回填。'
    }
    if (!hasRuleGps.value) {
        return '当前规则未配置办公地点和半径，内勤打卡不会进行范围校验。'
    }
    return `当前内勤打卡会按办公坐标校验，允许范围 ${currentRule.gpsrange} 米。`
})

const formatTimeRange = (start, end) => {
    if (!start && !end) return '未配置'
    return `${start || '--'} - ${end || '--'}`
}

const fillDefaultName = () => {
    if (nameTouched.value) return
    formData.name = `${formData.attendancecategory || '内勤'}${formData.status || '签到'}打卡`
}

const roundDistance = (distance) => Math.round(distance * 100) / 100

const formatDistance = (distance) => {
    if (distance >= 1000) {
        return `${(distance / 1000).toFixed(2)} 公里`
    }
    return `${Math.round(distance)} 米`
}

const calculateDistanceMeter = (latitude1, longitude1, latitude2, longitude2) => {
    const earthRadius = 6371000
    const lat1 = (latitude1 * Math.PI) / 180
    const lat2 = (latitude2 * Math.PI) / 180
    const deltaLat = ((latitude2 - latitude1) * Math.PI) / 180
    const deltaLng = ((longitude2 - longitude1) * Math.PI) / 180
    const a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
        + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2)
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return earthRadius * c
}

const getDefaultMapCenter = () => {
    if (formData.longitude !== undefined && formData.latitude !== undefined) {
        return [Number(formData.longitude), Number(formData.latitude)]
    }
    if (hasRuleGps.value) {
        return [Number(currentRule.worklongitude), Number(currentRule.worklatitude)]
    }
    return [116.397428, 39.90923]
}

const getBrowserPosition = () => {
    return new Promise((resolve, reject) => {
        if (!navigator.geolocation) {
            reject(new Error('当前浏览器不支持定位，请改用地图选点。'))
            return
        }
        navigator.geolocation.getCurrentPosition(
            (position) => resolve(position),
            (error) => reject(error),
            {
                enableHighAccuracy: true,
                timeout: 15000,
                maximumAge: 0,
            },
        )
    })
}

const resolveAddressName = async (longitude, latitude, fallbackText = '当前位置') => {
    if (!hasAmapConfigured.value) {
        return fallbackText
    }
    try {
        const regeocode = await reverseGeocode(longitude, latitude)
        return regeocode.formattedAddress || fallbackText
    } catch {
        return fallbackText
    }
}

const setLocationToForm = ({ longitude, latitude, address }) => {
    formData.longitude = Number(longitude)
    formData.latitude = Number(latitude)
    formData.locationname = address || '当前位置'
    locationUpdatedAt.value = new Date().toLocaleString()
}

const updateMarkerPosition = (AMap, longitude, latitude) => {
    if (!markerInstance) {
        markerInstance = new AMap.Marker({
            position: [longitude, latitude],
            anchor: 'bottom-center',
        })
        markerInstance.setMap(mapInstance)
        return
    }
    markerInstance.setPosition([longitude, latitude])
}

const setMapSelection = async (longitude, latitude, address = '') => {
    selectedLocation.longitude = Number(longitude.toFixed(6))
    selectedLocation.latitude = Number(latitude.toFixed(6))
    selectedLocation.address = address || await resolveAddressName(selectedLocation.longitude, selectedLocation.latitude, '地图选点')
    mapStatusText.value = '已选中地点，确认后将自动回填'
}

const ensureMapInstance = async () => {
    const AMap = await loadAmapSdk()
    await nextTick()

    if (!mapContainerRef.value) {
        throw new Error('地图容器初始化失败。')
    }

    if (!mapInstance) {
        mapInstance = new AMap.Map(mapContainerRef.value, {
            zoom: 15,
            center: getDefaultMapCenter(),
            resizeEnable: true,
        })

        mapInstance.on('click', async (event) => {
            const longitude = event.lnglat.getLng()
            const latitude = event.lnglat.getLat()
            await setMapSelection(longitude, latitude)
            updateMarkerPosition(AMap, longitude, latitude)
        })
    }

    const center = getDefaultMapCenter()
    mapInstance.setCenter(center)
    mapInstance.setZoom(15)

    if (formData.longitude !== undefined && formData.latitude !== undefined) {
        await setMapSelection(Number(formData.longitude), Number(formData.latitude), formData.locationname || '当前已选地点')
        updateMarkerPosition(AMap, Number(formData.longitude), Number(formData.latitude))
    } else if (hasRuleGps.value) {
        updateMarkerPosition(AMap, Number(currentRule.worklongitude), Number(currentRule.worklatitude))
    }

    nextTick(() => {
        mapInstance?.resize?.()
    })

    return AMap
}

const HandleMapModalVisibleChange = async (opened) => {
    if (!opened) return

    if (!mapPendingInit.value) {
        nextTick(() => {
            mapInstance?.resize?.()
        })
        return
    }

    mapPendingInit.value = false

    try {
        await ensureMapInstance()
        setTimeout(() => {
            mapInstance?.resize?.()
        }, 120)
    } catch (error) {
        mapModalVisible.value = false
        message.error(error.message || '地图加载失败，请检查高德 Key 配置。')
    }
}

const LoadCurrentRule = async () => {
    const { code, data, msg } = await POST('/attendancerule/current', {})
    if (code != 0 || !data) {
        ruleLoaded.value = false
        if (msg) {
            message.warning(msg)
        }
        return
    }
    Object.assign(currentRule, data)
    ruleLoaded.value = true
    if (fieldAttendanceDisabled.value && formData.attendancecategory === '外勤') {
        formData.attendancecategory = '内勤'
    }
}

const LocateByBrowser = async ({ syncToForm = true, centerMap = false } = {}) => {
    if (centerMap) {
        mapLocating.value = true
    } else {
        locationLoading.value = true
    }

    try {
        const position = await getBrowserPosition()
        const latitude = Number(position.coords.latitude.toFixed(6))
        const longitude = Number(position.coords.longitude.toFixed(6))
        const address = await resolveAddressName(longitude, latitude, '当前位置')

        if (syncToForm) {
            setLocationToForm({ longitude, latitude, address })
        }

        if (centerMap) {
            await setMapSelection(longitude, latitude, address)
            const AMap = await ensureMapInstance()
            mapInstance.setCenter([longitude, latitude])
            mapInstance.setZoom(17)
            updateMarkerPosition(AMap, longitude, latitude)
        }

        message.success('定位成功')
    } catch (error) {
        const errorMap = {
            1: '定位权限被拒绝，请允许浏览器定位后重试。',
            2: '无法获取当前位置，请稍后重试。',
            3: '定位超时，请稍后重试。',
        }
        if (error?.code === AMAP_KEY_MISSING) {
            message.warning(error.message)
        } else {
            message.error(errorMap[error?.code] || error?.message || '定位失败，请稍后重试。')
        }
    } finally {
        if (centerMap) {
            mapLocating.value = false
        } else {
            locationLoading.value = false
        }
    }
}

const OpenMapPicker = async () => {
    if (!hasAmapConfigured.value) {
        message.warning('请先在前台环境变量中配置 VITE_AMAP_KEY，再使用地图选点。')
        return
    }

    mapPendingInit.value = true
    mapModalVisible.value = true
    mapStatusText.value = '点击地图选择地点'
}

const CloseMapPicker = () => {
    mapPendingInit.value = false
    mapModalVisible.value = false
}

const ConfirmMapSelection = () => {
    if (selectedLocation.longitude === undefined || selectedLocation.latitude === undefined) {
        message.warning('请先在地图中选择地点。')
        return
    }
    setLocationToForm({
        longitude: selectedLocation.longitude,
        latitude: selectedLocation.latitude,
        address: selectedLocation.address || '地图选点',
    })
    mapModalVisible.value = false
    message.success('地点已回填')
}

const ClearLocation = () => {
    formData.latitude = undefined
    formData.longitude = undefined
    formData.locationname = ''
    locationUpdatedAt.value = ''
    selectedLocation.latitude = undefined
    selectedLocation.longitude = undefined
    selectedLocation.address = ''
    mapStatusText.value = '点击地图选择地点'
    markerInstance?.setMap?.(null)
    markerInstance = null
}

const normalizePayload = () => ({
    id: formData.id || undefined,
    status: formData.status,
    attendancecategory: formData.attendancecategory,
    name: formData.name?.trim() || undefined,
    locationname: formData.locationname?.trim() || undefined,
    latitude: formData.latitude ?? undefined,
    longitude: formData.longitude ?? undefined,
})

const OnSubmit = async () => {
    const { code, msg } = await POST(`/checkinonattendance/${formData.id ? 'update' : 'save'}`, normalizePayload())
    if (code != 0) return message.error(msg || `${formData.id ? '更新' : '提交'}打卡失败`)
    message.success(formData.id ? '打卡更新成功' : '打卡提交成功')
    router.push({ name: 'CheckinonattendanceList' })
}

const OnReset = () => {
    formRef.value?.resetFields?.()
    nameTouched.value = false
    formData.status = '签到'
    formData.attendancecategory = '内勤'
    fillDefaultName()
    ClearLocation()
}

watch(
    () => [formData.status, formData.attendancecategory],
    () => {
        if (fieldAttendanceDisabled.value && formData.attendancecategory === '外勤') {
            formData.attendancecategory = '内勤'
            message.warning('当前生效规则未开启外勤打卡。')
            return
        }
        fillDefaultName()
    },
    { immediate: true },
)

onMounted(async () => {
    await LoadCurrentRule()
    const { type, editVal } = history.state || {}
    if (type === 1 && editVal) {
        const editObj = JSON.parse(editVal)
        Object.assign(formData, editObj)
        nameTouched.value = Boolean(editObj?.name)
        if (editObj?.latitude !== undefined && editObj?.longitude !== undefined) {
            selectedLocation.latitude = Number(editObj.latitude)
            selectedLocation.longitude = Number(editObj.longitude)
            selectedLocation.address = editObj.locationname || '当前已选地点'
        }
    }
})

onBeforeUnmount(() => {
    mapInstance?.destroy?.()
    mapInstance = null
    markerInstance = null
})
</script>

<style lang="scss" scoped>
.CreateTemplate {
    .form-container {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        padding: 24px;
        max-width: 1200px;
        margin: 0 auto;
    }

    .ruleAlert {
        margin-bottom: 20px;
    }

    .ruleInfo {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 8px 16px;
    }

    .form-section {
        margin-bottom: 32px;
        padding-bottom: 24px;
        border-bottom: 1px solid #f0f0f0;

        &:last-child {
            border-bottom: none;
            margin-bottom: 0;
        }

        .section-title {
            margin: 0 0 20px 0;
            font-size: 18px;
            font-weight: 600;
            color: #262626;
            padding-bottom: 8px;
            border-bottom: 2px solid all.$mainBack;
            display: inline-block;
        }
    }

    .gpsToolBar {
        margin-bottom: 16px;
    }

    .gpsHint {
        margin: 12px 0 0;
        color: #8c8c8c;
        line-height: 22px;
    }

    .gpsSummary {
        margin-top: 16px;
    }

    .form-actions {
        text-align: center;
        padding-top: 24px;
        border-top: 1px solid #f0f0f0;

        .ant-btn {
            min-width: 120px;
            height: 40px;
            margin: 0 8px;
        }
    }

    :deep(.ant-input),
    :deep(.ant-picker),
    :deep(.ant-select-selector) {
        border-radius: 6px;
    }
}

@media (max-width: 768px) {
    .CreateTemplate {
        .form-container {
            padding: 16px;
        }

        .ruleInfo {
            grid-template-columns: 1fr;
        }

        .form-actions .ant-btn {
            width: 100%;
            margin: 8px 0;
        }

    }
}

.mapPicker {
    .mapToolbar {
        margin-bottom: 16px;
    }

    .mapStatus {
        color: #595959;
        line-height: 32px;
    }

    .mapContainer {
        width: 100%;
        height: 420px;
        min-height: 420px;
        border-radius: 8px;
        overflow: hidden;
        border: 1px solid #e8e8e8;
        background: #fafafa;
    }

    .mapSummary {
        margin-top: 16px;
    }

    .mapActions {
        text-align: right;
        margin-top: 20px;

        .ant-btn + .ant-btn {
            margin-left: 12px;
        }
    }
}

@media (max-width: 768px) {
    .mapPicker .mapContainer {
        height: 320px;
        min-height: 320px;
    }
}
</style>
