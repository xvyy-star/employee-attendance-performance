<template>
    <div class="Announcement">
        <main class="middle">
            <a-space>
                <a-input v-model:value="title" placeholder="标题" />
                <a-button type="primary" class="mainOpera" @click="GetAnnouncementList">查询</a-button>
            </a-space>
            <div :gutter="[48,24]" class="content">
                <template v-for="(i,idx) in announcementList" :key="idx">
                    <div class="content-chunk" @click="GoAnnouncementDetails(i)">
                        <img :src="SetImgUrl(i.picture)" class="content-chunk-img" />
                        <div class="content-chunk-message">
                            <p class="message-title">{{ i.title }}</p>
                            <p class="message-content">{{ i.introduction }}</p>
                        </div>
                    </div>
                </template>
            </div>
        </main>
    </div>
</template>
<script setup>
import { SetImgUrl } from '@/utils/auth/index';
import { POST } from '@/utils/axios';
import { newsPath } from '@/utils/const/reqUrlPath';
const router = useRouter();
const title = ref('');
const announcementList = ref([]);
const GoAnnouncementDetails = (tarVal) => {
    router.push({
        name: 'AnnouncementDetails',
        state: {
            id: tarVal.id,
        },
    });
};
const GetAnnouncementList = async () => {
    const { code, data } = await POST(`/${newsPath}/list`, { title: title.value });
    if (code != '0') return;
    announcementList.value = data;
};
onMounted(() => {
    GetAnnouncementList();
});
</script>
<style lang="scss" scoped>
.Announcement {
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
        .mainOpera {
            background: all.$mainOperaBack;
            color: all.$mainOperaColor;
            font-weight: 700;

            &:hover {
                background: all.$hoverOperaBack;
                color: all.$hoverOperaColor;
                border: 1px solid #fff;
            }
        }
        .content {
            width: 100%;
            margin: 20px 0;
            display: flex;
            flex-wrap: wrap;
            &-chunk {
                width: calc(50% - 15px);
                background: #fff;
                box-shadow: 0px 10px 15px -3px rgba(0, 0, 0, 0.3);
                border-radius: 8px;
                display: flex;
                padding: 20px;
                box-sizing: border-box;
                cursor: pointer;
                margin-bottom: 20px;
                transition: all 0.3s ease; // 添加过渡动画
                transform-origin: center bottom; // 设置变换原点

                &:hover {
                    box-shadow: 0px 12px 20px -3px rgba(0, 0, 0, 0.4); // 增强阴影
                    transform: translateY(-5px) scale(1.01); // 上移并轻微放大

                    .content-chunk-img {
                        transform: scale(1.05); // 图片缩放
                    }

                    .message-title {
                        text-decoration: underline; // 添加下划线
                        text-underline-offset: 4px; // 下划线偏移
                    }

                    .message-content {
                        color: #666; // 内容颜色加深
                    }
                }
                &:nth-child(odd) {
                    margin-right: 15px;
                }
                &:nth-child(even) {
                    margin-left: 15px;
                }
                &-img {
                    width: 150px;
                    height: 150px;
                    border-radius: 8px;
                    transition: transform 0.3s ease; // 图片过渡动画
                    object-fit: cover; // 确保图片填充不拉伸
                }
                &-message {
                    flex: 1;
                    margin-left: 10px;
                    overflow: hidden; /* 隐藏溢出的部分 */
                    .message-title {
                        width: 320px;
                        font-size: 18px;
                        font-weight: 600;
                        white-space: nowrap; /* 防止文本换行 */
                        overflow: hidden; /* 隐藏溢出的部分 */
                        text-overflow: ellipsis;
                        transition: all 0.3s ease; // 标题过渡动画
                    }
                    .message-content {
                        width: 100%;
                        font-size: 12px;
                        color: #999;
                        display: -webkit-box;
                        -webkit-box-orient: vertical;
                        overflow: hidden;
                        -webkit-line-clamp: 6; /* 显示的行数 */
                        transition: color 0.3s ease; // 内容过渡动画
                    }
                }
            }
        }
    }
}
</style>