<template>
    <div class="Visualization">
        <div class="summary-grid">
            <a-card class="summary-card">
                <div class="summary-label">异常考勤总数</div>
                <div class="summary-value">{{ summary.exceptionTotal }}</div>
            </a-card>
            <a-card class="summary-card">
                <div class="summary-label">待办申诉</div>
                <div class="summary-value warning">{{ summary.pendingAppeals }}</div>
            </a-card>
            <a-card class="summary-card">
                <div class="summary-label">已通过加班时长</div>
                <div class="summary-value success">{{ summary.approvedHours }}</div>
                <div class="summary-unit">小时</div>
            </a-card>
            <a-card class="summary-card">
                <div class="summary-label">绩效平均分</div>
                <div class="summary-value primary">{{ summary.avgScore }}</div>
            </a-card>
            <a-card class="summary-card">
                <div class="summary-label">已完成绩效评估</div>
                <div class="summary-value">{{ summary.completedEvaluations }}</div>
            </a-card>
        </div>

        <div class="charts-grid">
            <a-card title="异常类型分布" class="chart-card">
                <div class="chart" ref="exceptionTypeRef"></div>
            </a-card>
            <a-card title="近 7 日异常趋势" class="chart-card">
                <div class="chart" ref="exceptionTrendRef"></div>
            </a-card>
            <a-card title="加班类型分布" class="chart-card">
                <div class="chart" ref="overtimeTypeRef"></div>
            </a-card>
            <a-card title="加班时长 TOP10" class="chart-card">
                <div class="chart" ref="overtimeDurationRef"></div>
            </a-card>
            <a-card title="绩效等级分布" class="chart-card">
                <div class="chart" ref="performanceLevelRef"></div>
            </a-card>
            <a-card title="绩效得分 TOP10" class="chart-card">
                <div class="chart" ref="performanceScoreRef"></div>
            </a-card>
        </div>
    </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue';
import { message } from 'ant-design-vue';
import * as echarts from 'echarts';
import { POST } from '@/utils/axios';

const summary = reactive({
    exceptionTotal: 0,
    pendingAppeals: 0,
    approvedHours: 0,
    avgScore: 0,
    completedEvaluations: 0,
});

const exceptionTypeRef = ref(null);
const exceptionTrendRef = ref(null);
const overtimeTypeRef = ref(null);
const overtimeDurationRef = ref(null);
const performanceLevelRef = ref(null);
const performanceScoreRef = ref(null);

const chartMap = {};

const getSafeSeriesData = (list, emptyName = '暂无数据') => {
    if (Array.isArray(list) && list.length > 0) {
        return list;
    }
    return [{ name: emptyName, value: 0 }];
};

const createChart = (key, element) => {
    if (!element) {
        return null;
    }
    if (chartMap[key]) {
        chartMap[key].dispose();
    }
    chartMap[key] = echarts.init(element);
    return chartMap[key];
};

const renderPie = (key, element, data) => {
    const chart = createChart(key, element);
    if (!chart) {
        return;
    }
    chart.setOption({
        tooltip: {
            trigger: 'item',
        },
        legend: {
            bottom: 0,
        },
        series: [
            {
                type: 'pie',
                radius: ['42%', '68%'],
                center: ['50%', '45%'],
                data: getSafeSeriesData(data),
                label: {
                    formatter: '{b}: {c}',
                },
            },
        ],
    });
};

const renderLine = (key, element, data) => {
    const chart = createChart(key, element);
    if (!chart) {
        return;
    }
    const safeData = getSafeSeriesData(data);
    chart.setOption({
        tooltip: {
            trigger: 'axis',
        },
        grid: {
            left: 36,
            right: 24,
            top: 24,
            bottom: 32,
        },
        xAxis: {
            type: 'category',
            data: safeData.map((item) => item.name),
        },
        yAxis: {
            type: 'value',
            minInterval: 1,
        },
        series: [
            {
                data: safeData.map((item) => item.value),
                type: 'line',
                smooth: true,
                areaStyle: {},
            },
        ],
    });
};

const renderBar = (key, element, data, color) => {
    const chart = createChart(key, element);
    if (!chart) {
        return;
    }
    const safeData = getSafeSeriesData(data);
    chart.setOption({
        tooltip: {
            trigger: 'axis',
            axisPointer: {
                type: 'shadow',
            },
        },
        grid: {
            left: 72,
            right: 24,
            top: 24,
            bottom: 24,
        },
        xAxis: {
            type: 'value',
        },
        yAxis: {
            type: 'category',
            data: safeData.map((item) => item.name),
            inverse: true,
        },
        series: [
            {
                data: safeData.map((item) => item.value),
                type: 'bar',
                itemStyle: {
                    color,
                    borderRadius: [0, 6, 6, 0],
                },
            },
        ],
    });
};

const resizeCharts = () => {
    Object.keys(chartMap).forEach((key) => {
        chartMap[key]?.resize();
    });
};

const loadDashboard = async () => {
    try {
        const [attendanceRes, overtimeRes, performanceRes] = await Promise.all([
            POST('/dashboard/attendance'),
            POST('/dashboard/overtime'),
            POST('/dashboard/performance'),
        ]);

        if (attendanceRes.code != 0) {
            return message.error(attendanceRes.msg || '获取考勤统计失败');
        }
        if (overtimeRes.code != 0) {
            return message.error(overtimeRes.msg || '获取加班统计失败');
        }
        if (performanceRes.code != 0) {
            return message.error(performanceRes.msg || '获取绩效统计失败');
        }

        const attendanceData = attendanceRes.data || {};
        const overtimeData = overtimeRes.data || {};
        const performanceData = performanceRes.data || {};

        summary.exceptionTotal = Number(attendanceData.overview?.totalCount || 0);
        summary.pendingAppeals = Number(attendanceData.overview?.pendingCount || 0) + Number(attendanceData.overview?.appealingCount || 0);
        summary.approvedHours = Number(overtimeData.overview?.approvedHours || 0);
        summary.avgScore = Number(performanceData.overview?.avgScore || 0);
        summary.completedEvaluations = Number(performanceData.overview?.completedCount || 0);

        await nextTick();

        renderPie('exceptionType', exceptionTypeRef.value, attendanceData.typeStats);
        renderLine('exceptionTrend', exceptionTrendRef.value, attendanceData.dailyTrend);
        renderPie('overtimeType', overtimeTypeRef.value, overtimeData.typeStats);
        renderBar('overtimeDuration', overtimeDurationRef.value, overtimeData.durationTop, '#4f6bed');
        renderPie('performanceLevel', performanceLevelRef.value, performanceData.levelStats);
        renderBar('performanceScore', performanceScoreRef.value, performanceData.scoreTop, '#52c41a');
    } catch (error) {
        message.error('统计分析数据加载失败');
    }
};

onMounted(() => {
    loadDashboard();
    window.addEventListener('resize', resizeCharts);
});

onBeforeUnmount(() => {
    window.removeEventListener('resize', resizeCharts);
    Object.keys(chartMap).forEach((key) => {
        chartMap[key]?.dispose();
    });
});
</script>

<style lang="scss" scoped>
.Visualization {
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.summary-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
    gap: 16px;
}

.summary-card {
    border-radius: 10px;

    :deep(.ant-card-body) {
        min-height: 108px;
        display: flex;
        flex-direction: column;
        justify-content: center;
    }
}

.summary-label {
    color: #8c8c8c;
    font-size: 14px;
    margin-bottom: 10px;
}

.summary-value {
    color: #1f1f1f;
    font-size: 30px;
    font-weight: 700;
    line-height: 1;
}

.summary-value.warning {
    color: #fa8c16;
}

.summary-value.success {
    color: #52c41a;
}

.summary-value.primary {
    color: #1677ff;
}

.summary-unit {
    color: #8c8c8c;
    margin-top: 8px;
}

.charts-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
}

.chart-card {
    border-radius: 10px;

    :deep(.ant-card-body) {
        padding-top: 12px;
    }
}

.chart {
    width: 100%;
    height: 360px;
}

@media (max-width: 1200px) {
    .charts-grid {
        grid-template-columns: 1fr;
    }
}
</style>
