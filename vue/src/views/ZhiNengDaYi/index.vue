<template>
  <div class="onlineService">
    <div class="onlineService-title">
      <p class="titleName ellipsis">智能AI</p>
    </div>
    <div class="onlineService-content" ref="onlineServiceRef">
      <template v-for="(i, idx) in messageList" :key="idx">
        <!-- <div class="message-left" v-if="i.fromId != useState.$state.userid">
                    <p class="message-left-date">{{ new Date(i.updateTime).toLocaleString() }}</p>
                    <div class="message-left-content">
                        <a-avatar :src="i.avatarPath" size="large"></a-avatar>
                        <div class="left-content-message">
                            <p class="content-name">{{ i.name }}</p>
                            <p class="content-message">{{ i.content }}</p>
                        </div>
                    </div>
                </div> -->
        <div class="message-right">
          <p class="message-right-date">
            {{ new Date(i.addtime).toLocaleString() }}
          </p>
          <div class="message-right-content">
            <div class="right-content-message">
              <p class="content-message">{{ i.question }}</p>
            </div>
            <a-avatar :src="i.avatarurl" size="large"></a-avatar>
          </div>
          <div class="message-right-answer">
            <p class="content-message">{{ i.answer }}</p>
          </div>
        </div>
      </template>
      <div class="hint" v-if="hintFlag">
        <p>AI检索中</p>
        <loading-outlined />
      </div>
    </div>
    <div class="onlineService-textinput">
      <a-textarea class="onlineService-input" v-model:value="textareaVal" :autoSize="{
        minRows: 2,
        maxRows: 2,
      }" placeholder="按 Ctrl + Enter 发送" @keyup.ctrl.enter="SendMessage(0)" />
      <div class="onlineService-send">
        <a-button type="primary" size="small" :loading="false" @click="SendMessage(0)">发送</a-button>
      </div>
    </div>
  </div>
</template>
<script setup>
import { POST } from "@/utils/axios";
// import { zhinengdayi } from "@/utils/const/reqUrlPath";
import { message } from "ant-design-vue";
import { useStore } from "@/store";
import { onMounted } from "vue";
let textareaVal = ref(""); // 聊天输入框
let onlineServiceRef = ref(null);
let emojiShow = ref(false);
const onlineName = ref("");
const useState = useStore();
const messageList = ref([]);
// 关闭聊天
const CloseOnline = () => {
  useState.SetOnlineServiceIsShow(false);
};
let interval = ref();
let oldLen = ref(0);
let hintFlag = ref(false);
// 发送信息
const SendMessage = async (contentType) => {
  if (contentType == 0 && textareaVal.value.trim().length <= 0) {
    message.error("发送信息不能为空");
    return;
  }
  let { userid, username, avatarUrl } = useState.$state;
  let resultRes = await POST(`/zhinengdayi/save`, {
    avatarurl: avatarUrl,
    question: textareaVal.value.trim(),
  });
  if (resultRes.code == 500) return;
  oldLen.value = messageList.value.length;
  hintFlag.value = true;
  interval.value = setInterval(() => {
    GetMessage();
  }, 1000);
  textareaVal.value = "";
  setTimeout(() => {
    onlineServiceRef.value.scrollTop = onlineServiceRef.value.scrollHeight;
  }, 0);
};
const GetMessage = async () => {
  let resultRes = await POST(`/zhinengdayi/list`, {});
  if (resultRes.code == 500) return;
  if (resultRes.data.length > oldLen.value) {
    hintFlag.value = false;
    clearInterval(interval.value);
    setTimeout(() => {
      onlineServiceRef.value.scrollTop = onlineServiceRef.value.scrollHeight;
    }, 0);
  }
  messageList.value = resultRes.data;
};
onMounted(() => {
  GetMessage();
});
watchEffect(() => { });
</script>
<style lang="scss" scoped>
.onlineService {
  width: 60%;
  // height: 500px;
  display: flex;
  flex-direction: column;
  box-shadow: 0px 10px 15px -3px rgba(0, 0, 0, 0.3);
  background: #eee;
  margin: 20px auto;

  &-title {
    width: 100%;
    height: 50px;
    font-size: 20px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    border-bottom: 0.5px solid #c7d2db;
    padding: 0 20px;
    box-sizing: border-box;
  }

  &-content {
    height: 700px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    padding: 10px 20px 0;
    box-sizing: border-box;

    .message-left {
      width: 100%;
      margin: 10px 0;

      &-date {
        text-align: center;
        font-size: 12px;
        color: black;
      }

      &-content {
        display: flex;
        align-items: center;
        justify-content: flex-start;
        margin-top: 10px;

        .left-content-message {
          margin-left: 10px;

          .content-name {
            font-size: 12px;
          }

          .content-message {
            padding: 5px 10px;
            border-radius: 8px;
            background: #fff;
            position: relative;

            &::before {
              content: "";
              position: absolute;
              right: 100%;
              top: 50%;
              border-top: 5px solid transparent;
              border-right: 5px solid #fff;
              border-bottom: 5px solid transparent;
              transform: translateY(-50%);
            }
          }
        }
      }
    }

    .message-right {
      width: 100%;
      margin: 10px 0;

      &-date {
        text-align: center;
        font-size: 12px;
        color: black;
      }

      &-content {
        display: flex;
        align-items: center;
        justify-content: flex-end;
        margin-top: 10px;

        .right-content-message {
          margin-right: 10px;

          .content-message {
            padding: 5px 10px;
            border-radius: 8px;
            background: rgba(144, 238, 144, 0.7);
            position: relative;

            &::before {
              content: "";
              position: absolute;
              left: 100%;
              top: 50%;
              border-top: 5px solid transparent;
              border-left: 5px solid rgba(144, 238, 144, 0.7);
              border-bottom: 5px solid transparent;
              transform: translateY(-50%);
            }
          }
        }
      }

      &-answer {
        padding: 5px 10px;
        border-radius: 8px;
        background: #fff;
        position: relative;
        margin-top: 20px;
      }
    }

    .hint {
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 20px 0;

      >p {
        margin-right: 10px;
      }
    }
  }

  &-textinput {
    display: flex;
    flex-direction: column;
    width: 100%;
    background-color: white;
    border-top: 0.5px solid #c7d2db;

    .richtext {
      display: flex;
      align-items: center;
      width: 100%;
      height: 25px;
      padding: 0 11px;
      cursor: pointer;

      .emoji-chunk {
        position: relative;

        .v3-emoji-picker {
          position: absolute;
          left: 0;
          top: -320px;
          z-index: 999;
        }
      }
    }

    .onlineService-input {
      width: 100%;
      border: none;

      &:focus {
        box-shadow: none !important;
      }
    }

    .onlineService-send {
      display: flex;
      justify-content: flex-end;
      margin: 10px 10px 10px 0;
    }
  }

  &-service {
    width: 45px;
    height: 45px;
    background: skyblue;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border-radius: 50%;
    box-shadow: 0px 0px 50px 0px rgba(0, 0, 0, 0.1);
    margin: 20px 0 0;
    position: absolute;
    right: 36px;
    bottom: 50px;
  }
}
</style>
