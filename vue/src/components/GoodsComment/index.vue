<template>
    <GoodsCommentTemplate :data="orderCommentList"></GoodsCommentTemplate>
</template>
<script setup>
import { message } from 'ant-design-vue';
import { SetImgUrl } from '@/utils/auth/index';
import { ClearReactiveObj } from '@/utils/func/index';
import { POST } from '@/utils/axios';
import { commentPath } from '@/utils/const/reqUrlPath';
import { useStore } from '@/store';
const useState = useStore();
const props = defineProps({
    goodsId: {
        type: String,
    }
})
const orderCommentList = ref([]);
provide("like", (val) => LikeClick(val))
// 获取评论列表
const GetOrderCommentList = async () => {
    const { code, data } = await POST('/orders/orderDissList', {
        id: props.goodsId,
    });
    if (code != 0) return;
    orderCommentList.value = data;
}
// 点赞
const LikeClick = async (val) => {
    const { code } = await POST(`/${commentPath}/like`, { id: val.id });
    if (code != 0) return message.error('点赞失败');
    GetOrderCommentList()
}
watchEffect(() => {
    if (props.goodsId) {
        GetOrderCommentList()
    }
})
</script>

<style lang="scss" scoped>
:deep(.mainOpera){
    background-color: all.$mainOperaBack;
    color: all.$mainOperaColor;
    outline: none;

    &:hover {
        background-color: all.$hoverOperaBack;
        color: all.$hoverOperaColor;
        border: 1px solid #fff;
    }
}
</style>