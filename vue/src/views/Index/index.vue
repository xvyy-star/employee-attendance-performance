<template>
    <div class="Index">
        <Abouts></Abouts>
        <div class="announcement">
            <div class="announcement-header">
                <h4>—— OUR SERVICE ——</h4>
                <h2>
                    我们的
                    <span class="highlight">公告</span>
                </h2>
            </div>

            <div class="contentChunk">
                <a-row :gutter="[32, 16]">
                    <template v-for="(i, idx) in announcementList" :key="idx">
                        <a-col :span="8">
                            <div class="item" @click="GoAnnouncementDetails(i)">
                                <div class="blog-images">
                                    <img :src="SetImgUrl(i?.picture)" class="img-responsive" />
                                </div>
                                <div class="blog-description">
                                    <div class="link_info">
                                        <span class="block-date">
                                            <span class="day">{{ i?.addtime }}</span>
                                        </span>
                                        <span class="blog-comment"></span>
                                        <h4>{{ i?.title }}</h4>
                                        <div class="blog-text">
                                            <span>{{ i?.introduction }}</span>
                                        </div>
                                        <div class="blog-group">
                                            <a class="blog-read">查看更多</a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </a-col>
                    </template>
                </a-row>
            </div>
        </div>

    </div>
</template>
<script setup>
import Abouts from '@/views/Abouts/index.vue';
import { SetImgUrl } from '@/utils/auth/index';
import { Empty } from 'ant-design-vue';
import { POST } from '@/utils/axios';
import { useStore } from '@/store';
const useState = useStore();
const router = useRouter();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
const simpleImage = Empty.PRESENTED_IMAGE_SIMPLE;

// 获取公告数据
const announcementList = ref([]);
const GetAnnouncementList = async () => {
    const { code, data } = await POST('/news/list', {});
    if (code != '0') return;
    announcementList.value = data;
};
const GoAnnouncementDetails = ({ id }) => {
    router.push({
        name: 'AnnouncementDetails',
        state: {
            id,
        },
    });
};
onMounted(() => {

    GetAnnouncementList();
});
const DisLogin = async () => {
    const resultRes = await useState.IsLogin();
    if (!resultRes) return router.push('/login');
};
</script>
<style lang="scss" scoped>
.Index {
    width: 100%;
    background-color: #f5f5f5;
    display: flex;
    flex-direction: column;
    align-items: center;

    .dataContent {
        width: 100%;
        padding: 50px 15%;
        box-sizing: border-box;
        background: url(@/assets/image/abs-bg4.png);
        background-size: 100% 100%;

        &-header {
            display: flex;
            flex-direction: column;
            align-items: start;
            justify-content: center;
            position: relative;
            margin-left: 100px;
            margin-bottom: 20px;

            &::before {
                content: '';
                position: absolute;
                background: #0c59db;
                height: 100%;
                width: 8px;
                top: 0;
                left: -50px;
            }

            img {
                width: 120px;
                position: absolute;
                z-index: 1;
                top: -20px;
            }

            h4 {
                font-size: 16px;
                font-weight: 700;
                color: #0c59db;
                margin: 0;
                z-index: 2;
            }

            h2 {
                z-index: 2;
                margin: 0;
                font-size: 40px;
                color: #222222;
                letter-spacing: 2px;

                .highlight {
                    color: #0c59db;
                }
            }
        }

        .empty {
            display: flex;
            flex-direction: column;
            align-items: center;
            margin: 20px 0;

            :deep(.ant-btn) {
                margin: 20px 0 0;
            }
        }

        .content1 {
            margin-top: 10px;

            .gutter-row {
                .gutter-box {
                    box-shadow: 0px 0px 8px 0px rgb(0 0 0 / 22%);
                    cursor: pointer;
                    border-radius: 10px;
                    overflow: hidden;
                    background: #fff;

                    &::after {
                        border-radius: 15px;
                        position: absolute;
                        background: #0c59db;
                        height: 3px;
                        z-index: 0;
                        width: 0;
                        left: 0;
                        bottom: 0;
                        content: '';
                        right: 0;
                        margin: 0 auto;
                        transition: all 400ms ease-out 0s;
                        opacity: 0.6;
                    }

                    &:hover::after {
                        width: 85%;
                    }

                    &:hover img {
                        transform: scale(1.2) rotate(3deg);
                    }

                    &-photo {
                        width: 100%;
                        height: 360px;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        overflow: hidden;

                        >img {
                            display: block;
                            width: 100%;
                            height: 100%;

                            // height: auto; /* 让高度自适应 */
                            // max-height: 500px;
                            transition: all 900ms ease;
                        }
                    }

                    &-content {
                        box-sizing: border-box;
                        padding: 20px;
                        text-align: center;
                        padding-bottom: 60px;
                    }

                    .content-classify {
                        color: #555;
                        font-size: 16px;
                        font-weight: 400;
                        margin-top: 15px;
                    }

                    .content-price {
                        color: #0c59db;
                        font-size: 18px;
                        font-weight: 400;
                        margin-top: 20px;
                    }

                    .content-name {
                        color: #222222;
                        font-size: 22px;
                        font-weight: 600;
                        margin-top: 10px;
                        line-height: 26px;
                    }

                    .content-more {
                        font-weight: 800;
                        position: absolute;
                        background: linear-gradient(45deg, #0e90d5, #3032a2) !important;
                        color: #fff;
                        height: 45px;
                        width: 85px;
                        line-height: 45px;
                        left: 0;
                        right: 0;
                        margin: 0 auto;
                        bottom: -20px;
                        border-radius: 30px;
                        z-index: 1;
                    }
                }
            }
        }
    }

    .announcement {
        width: 100%;
        display: flex;
        flex-direction: column;
        align-items: center;
        box-sizing: border-box;
        padding-bottom: 50px;
        background: url(../../assets/image/abs-bg1.png);
        background-size: 100% 100%;

        &-header {
            width: 100%;
            padding: 110px 0 150px;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            position: relative;
            background: url(../../assets/image/5.jpg);
            background-size: cover;
            background-position: center center;

            &::before {
                content: '';
                position: absolute;
                width: 100%;
                height: 100%;
                top: 0;
                left: 0;
                z-index: 0;
                background: #131c34;
                opacity: 0.8;
            }

            img {
                position: absolute;
                top: -20px;
            }

            h4 {
                font-size: 16px;
                font-weight: 700;
                color: #fff;
                margin: 0;
                z-index: 1;
            }

            h2 {
                margin: 0;
                font-size: 40px;
                color: #fff;
                letter-spacing: 2px;
                z-index: 1;
                margin-bottom: 200px;
            }
        }

        .contentChunk {
            width: 80%;
            background: #fff;
            padding: 55px;
            box-sizing: border-box;
            z-index: 1;
            cursor: pointer;
            box-shadow: 5px 10px 10px -12px rgba(0, 0, 0, 0.75);
            margin-top: -220px;

            .item {
                background-color: #fff;
                height: 100%;

                &:hover {
                    box-shadow: 0px 0px 20px 2px rgba(0, 0, 0, 0.1);
                }

                .blog-images {
                    img {
                        display: block;
                        width: 100%;
                        height: 287px;
                        object-fit: cover;
                    }
                }

                .blog-description {
                    position: relative;
                    padding: 18px 20px 30px;
                    text-align: left;
                    background: #ffffff;

                    h4 {
                        margin: 14px 0;
                        line-height: 20px;
                        font-size: 18px;
                        font-weight: 500;
                        text-transform: capitalize;
                        cursor: pointer;
                        color: #143d5e;

                        &:hover {
                            color: #0c59db;
                        }
                    }

                    .day {
                        font-size: 14px;
                        padding-right: 5px;
                        color: #777777;
                    }

                    .block-date {
                        position: relative;
                        padding: 0 4px 0 0;
                        margin: 0 10px 0 0;
                        border-right: 1px solid #ebebeb;
                    }

                    .blog-comment {
                        color: #777777;
                    }

                    .blog-text {
                        color: #777777;
                        margin: 0 0 20px;
                        line-height: 24px;
                        font-size: 15px;
                    }

                    .blog-read {
                        cursor: pointer;
                        text-transform: uppercase;
                        border: 2px solid #ebebeb;
                        padding: 8px 26px;
                        border-radius: 25px;
                        background: transparent;
                        color: #222222;
                        font-size: 14px;
                        font-weight: 400;

                        &:hover {
                            color: #ffffff;
                            background: #0c59db;
                            border-color: #0c59db;
                        }
                    }
                }
            }
        }
    }

    /* 定义一个淡入动画 */
    @keyframes fadeIn {
        from {
            opacity: 0;
        }

        to {
            opacity: 1;
        }
    }
}

:deep(.slick-slide) {
    height: 465px;
    overflow: hidden;

    >div {
        height: 100%;

        >img {
            height: 100%;
        }
    }
}
</style>