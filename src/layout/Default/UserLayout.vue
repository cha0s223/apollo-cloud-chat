<template>
<div class="common-layout">

  <el-row>
    <el-col :span="1">
      <slot name="userInfo">

      </slot>
    </el-col>

    <el-col :offset="1" :span="6" >
      <slot name="chatList">
      </slot>

    </el-col>
    <el-col :span="15">
      <slot name="chat">
            loading
        </slot>
    </el-col>
  </el-row>
    <!-- <el-container>
      <el-aside width="64.9px">
        
      </el-aside>
      <el-main style="padding: 0px;">
        <div class="test" style="background-color: brown;height: 100%;width: 100%;">
        
        </div>
      </el-main>
      <el-aside width="200px">
        <div class="test" style="background-color:chartreuse;height: 100%;width: 100%;">  
        
        </div>
      </el-aside>
    </el-container> -->
  </div>
</template>
<script lang="ts" setup>

</script>
<style scoped>

.common-layout {
    /* height: 100%;
    width: 100%; */
    max-width: 1500px;
    max-height: 700px;
    
}
</style>