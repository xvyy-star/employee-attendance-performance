<template>
    <div class="AnnouncementDetails">
        <main class="middle">
            <p class="title">{{title}}</p>
            <div class="content">
                <p class="content-title">{{ detailsData?.title }}</p>
                <p class="content-time">
                    <span>发布时间</span>
                    <span class="content-time-date">{{ detailsData?.addtime }}</span>
                </p>
                <a-divider />
                <div v-html="decodeURIComponent(detailsData?.content)"></div>
            </div>
        </main>
    </div>
</template>
<script setup>
import { SetImgUrl } from '@/utils/auth/index';
import { POST } from '@/utils/axios';
import { newsPath } from '@/utils/const/reqUrlPath';
const title = ref('');
const detailsData = reactive({});
// 获取公告数据
const GetAnnouncementDetails = async () => {
    const { code, data } = await POST(`/${newsPath}/info`, { id: history.state?.id });
    if (code != '0') return;
    Object.assign(detailsData, data);
};
onMounted(() => {
    GetAnnouncementDetails();
});
</script>
<style lang="scss" scoped>
.AnnouncementDetails {
    width: 100%;
    min-height: 100vh;
    background-color: #f8f9fa;
    padding: 16px 0;
    .middle {
        width: 100%;
        max-width: 1400px;
        margin: 0 auto;
        display: flex;
        flex-direction: column;
        background: #fff;
        border-radius: 8px;
        padding: 20px;
        .title {
        }
        .content {
            width: 100%;
            margin: 20px 0;
            border-radius: 19px;
            display: flex;
            flex-direction: column;
            align-items: center;
            &-title {
                font-size: 18px;
                font-weight: 700;
            }
            &-time {
                margin-top: 20px;
                font-size: 12px;
                color: #999;
                &-date {
                    margin-left: 12px;
                }
            }
        }
    }
}
</style>