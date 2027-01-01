<template>
    <a-empty v-if="data.length == 0" :image="simpleImage" description="暂无评论"/>
    <template v-else>
        <a-comment v-for="(i, idx) in orderCommentList" :key="idx">
            <template #author>
                <a>{{ i.nickname }}</a>
            </template>
            <template #avatar>
                <a-avatar
                    :src="SetImgUrl(i.avatarurl)"
                />
            </template>
            <template #content>
                <div v-if="JSON.parse(i?.display) == true" class="comment-content-wrapper">
                    <p class="comment-text">{{ i.content }}</p>
                    <div class="media-container" v-if="i.all && i.all.length > 0">
                        <template v-for="c in i.all">
                            <div class="media-item">
                                <a-image
                                    v-if="IsImage(c)"
                                    :width="130"
                                    :height="130"
                                    :style="{
                                        borderRadius: '6px',
                                        objectFit: 'cover',
                                    }"
                                    :src="SetImgUrl(c)"
                                    :preview="true"
                                />
                                <video
                                    v-else-if="IsVideo(c)"
                                    :width="130"
                                    :height="130"
                                    :src="SetImgUrl(c)"
                                    controls
                                    :style="{
                                        borderRadius: '6px',
                                        objectFit: 'cover',
                                    }"
                                >
                                    您的浏览器不支持视频播放
                                </video>
                            </div>
                        </template>
                    </div>
                </div>
                <div v-else class="comment-content-wrapper">
                    <p class="comment-text"><EyeInvisibleOutlined /> 该评论已被隐藏</p>
                </div>
            </template>
            <template #actions>
                <div v-if="JSON.parse(i?.display) == true" class="action-container">
                    <div class="action-left">
                        <div class="rating-display" v-if="i?.star">
                            <a-rate :value="i?.star" disabled />
                        </div>
                        <div class="like-section" @click="LikeClick(i)">
                            <LikeFilled class="like-icon" :class="{
                                'like-iconActive': i.isLike 
                            }" />
                            <span class="like-count">{{ i.likesCount }}</span>
                        </div>
                    </div>
                    <div class="action-right">
                        <span>发表时间:</span>
                        <span class="comment-time">{{ i.createTime }}</span>
                    </div>
                </div>
            </template>
            <GoodsCommentTemplate 
                :is="'GoodsCommentTemplate'" 
                v-if="i.children != undefined"  
                :data="i.children"></GoodsCommentTemplate>
        </a-comment>
    </template>
</template>
<script setup>
import { Empty } from 'ant-design-vue';
import { SetImgUrl } from '@/utils/auth/index';
import { LikeFilled, MessageOutlined } from '@ant-design/icons-vue';
const simpleImage = Empty.PRESENTED_IMAGE_SIMPLE;
const emit = defineEmits()
const LikeClick  = inject("like");
const props = defineProps({
    data: {
        type: Array,
        default: []
    }
})
const orderCommentList = ref([]);

// 判断是否为图片文件
const IsImage = (url) => {
    if (!url) return false;
    const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp', '.svg'];
    return imageExtensions.some(ext => url.toLowerCase().includes(ext));
}

// 判断是否为视频文件
const IsVideo = (url) => {
    if (!url) return false;
    const videoExtensions = ['.mp4', '.avi', '.mov', '.wmv', '.flv', '.webm', '.mkv'];
    return videoExtensions.some(ext => url.toLowerCase().includes(ext));
}

watchEffect(() => {
    if (props.data) {
        orderCommentList.value = props.data.map(i => {
            const { picture, video } = i;
            return Object.assign(i, {
                star: Number(i?.star),
                all: (picture || video) ? [].concat( picture ? JSON.parse(picture) : [], video ? JSON.parse(video) : []) : []
            })
        })
    }
})
</script>
<style lang="scss" scoped>

:deep(.like-icon){
    margin-right: 5px !important;
    cursor: pointer;
    transition: color 0.3s ease;
}
:deep(.like-iconActive){
    color: #ff4d4f !important;
}

// 评论内容整体布局优化
.comment-content-wrapper {
    // padding: 12px 0;
}

.rating-section {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-right: 10px;
}

.like-section{
    display: flex;
    align-items: center;
    gap: 8px;
    margin-right: 10px;
    &-left{
        display: flex;
        align-items: center;
    }
}

.comment-text {
    color: #444;
    font-size: 14px;
    line-height: 1.7;
    margin-bottom: 16px;
    word-break: break-word;
    white-space: pre-wrap;
}

.media-container {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 8px;
}

.media-item {
    border-radius: 6px;
    overflow: hidden;
    // box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: transform 0.2s ease, box-shadow 0.2s ease;
    
    &:hover {
        transform: translateY(-2px);
        // box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
}

// 评论操作区域优化
:deep(.ant-comment-actions) {
    margin-top: 12px;
    
    .action-container {
        display: flex;
        justify-content: space-between;
        align-items: center;
        width: 100%;
    }
    
    .action-left {
        display: flex;
        align-items: center;
        // gap: 20px;
    }
    
    .action-right {
        display: flex;
        align-items: center;
    }
    
    .rating-display {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 4px 8px;
        border-radius: 4px;
        // background-color: #fffaf0;
        // border: 1px solid #ffe7ba;
        
       
    }
    
    .like-section {
        display: flex;
        align-items: center;
        gap: 4px;
        cursor: pointer;
        padding: 4px 8px;
        border-radius: 4px;
        transition: all 0.3s ease;
        
        &:hover {
            background-color: #fff2f0;
        }
        
        .like-icon {
            color: #666;
            font-size: 14px;
            transition: color 0.3s ease;
        }
        
        .like-iconActive {
            color: #ff4d4f !important;
        }
        
        .like-count {
            color: #666;
            font-size: 13px;
            font-weight: 500;
        }
    }
    
    .comment-time {
        color: #999;
        font-size: 12px;
        margin: 0;
        margin-left: 10px;
    }
}

// 头像样式优化
:deep(.ant-comment-avatar) {
    .ant-avatar {
        border: 2px solid #f0f0f0;
        transition: border-color 0.3s ease;
        
        &:hover {
            border-color: #1890ff;
        }
    }
}

// 评论整体卡片样式
:deep(.ant-comment) {
    border-bottom: 1px solid #f0f0f0;
    padding: 16px 0;
    
    &:last-child {
        border-bottom: none;
    }
}

</style>