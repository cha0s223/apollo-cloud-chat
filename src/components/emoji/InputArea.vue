<template>
  <el-row >
    <el-col :span="2">
      <el-button ref="buttonRef" @click="handleEmoji" v-click-outside="onClickOutside" size="small">😀</el-button>
    </el-col>
    <el-col :span="2">
      <el-upload
    class="avatar-uploader"
    action="/api/apollo-cloud-chat/chat/upload"
    :headers="{token: token}"
    :show-file-list="false"
    :data="{onlyId: store.get().onlyId}"
    :on-success="handleUploadSuccess"
  >
      <el-button :icon="Files" size="small"></el-button>
  </el-upload>
    </el-col>
    <el-col :span="20"></el-col>
  </el-row>
  

 <el-popover
            ref="popoverRef"
            placement="bottom"
            title="标题"
            width="500"
            height="700"
            trigger="click"
            :visible="emojiShow"
            :virtual-ref="buttonRef"
            virtual-triggering
          >
            <div class="browBox">
              <ul>
                <li
                  v-for="(item, index) in faceList"
                  :key="index"
                  @click="getBrow(index)"
                >
                  {{ item.char }}
                </li>
              </ul>
            </div>
  </el-popover>
  
   <el-input
            :rows="5"
            type="textarea"
            placeholder="请输入内容"
            @keyup.enter.native="submitMessage"
            v-model="content"
          >
    </el-input>
    <el-button
            class="submit-btn"
            type="primary"
            @click="submitMessage"
            :disabled="content == ''"
            >发送
   </el-button>

</template>
 
<script setup lang="ts">
import * as emojiData from '@/assets/emoji.json';
import { ref, unref, watchEffect } from 'vue';
import { Files } from '@element-plus/icons-vue';
import { ElMessage, UploadProps } from 'element-plus';
import { useTokenStore } from '@/stores/token';
import { useUserDataStore } from '@/stores/userData';

const popoverRef = ref();
const buttonRef = ref();
const loading=ref(true);
const emojiShow=ref(false);
const faceList=ref([]);
const getBrowString=ref("");
const token = useTokenStore().get();
const store = useUserDataStore();
const emit=defineEmits(['sendMsg','uploadFile']);
const content=ref("");
const getEmoji=()=>{
  let count=0;
  for (const i in emojiData) {
      if (count ==10){
        faceList.value.push(emojiData[i]["+1"]);
        faceList.value.push(emojiData[i]["-1"]);
      }else{
        faceList.value.push(emojiData[i]);
      }
      count++;
  }
  loading.value=false;
}
getEmoji();

const onClickOutside = () => {
  unref(popoverRef).popperRef?.delayHide?.()
}

const handleEmoji = () => {
  emojiShow.value = !emojiShow.value;
}
const getBrow=(index:number)=>{
  for (const i in faceList.value) {
        if (index.toString() == i) {
          getBrowString.value = faceList.value[index].char;
          content.value += getBrowString.value;
        }
      }
      emojiShow.value = false;
}

const submitMessage=()=>{
    //提交。。。
    if(content.value.endsWith("\n")){
      content.value = content.value.slice(0, -1);
    }
    if (content.value != ""&& content.value != null) {
      // 发送消息
      emit('sendMsg',content.value);
      content.value="";
    }else{
      // 提示用户输入内容
      ElMessage.error('请输入内容');
    }
}
const handleUploadSuccess: UploadProps['onSuccess'] = (
  response:ApiResponse<FileVo>,
  uploadFile
) => {
  emit('uploadFile',response);
  console.log(uploadFile)
}

</script>
 
<style scoped>

.browBox {
  width: 100%;
  height: 200px;
  background: #e6e6e6;
  position: absolute;
  z-index: 100;
  bottom: 0px;
  overflow: scroll;
  ul {
    display: flex;
    flex-wrap: wrap;
    padding: 10px;
    li {
      cursor: pointer;
      width: 10%;
      font-size: 26px;
      list-style: none;
      text-align: center;
    }
  }
}
.submit-btn {
  margin: 0 15px 10px 0;
  float: right;
}

</style>