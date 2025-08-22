<template>
 <div class="common-layout" style="height: 100vh;">
    <el-container style="height: 100vh;">
      <el-header style="height: 90%;">
        <el-container style="height: 100%;">
        <el-aside width="55%">
            <slot name="aside">
            </slot>
        </el-aside>
        <el-container style="max-width: 450px;">
            <el-header height="25%">
                <slot name="header">
                </slot>
            </el-header>
            <el-main>
              <slot>
              </slot>
            </el-main>
        </el-container>
        </el-container>
      </el-header>

      <el-footer style="height: 10%;">
        <slot name="footer">
        </slot>
      </el-footer>

    </el-container>
  </div>
</template>

<script setup lang="ts">

</script>

<style>

</style>