<script setup lang="ts">
  defineProps(
      {
        name: String,
        active: Boolean,
      }
  )
</script>

<template>
   <div :class="`tab-item ${active ? 'active' : ''}`">
     {{name}}
   </div>
</template>

<style scoped>
.tab-item {
  font-size: 15px;
  width: 55px;
  text-align: center;
  height: 55px;
  line-height: 55px;
  box-sizing: border-box;
  transition: color .3s;
  &:hover{
    cursor: pointer;
    color: var(--el-color-primary);
  }
}
.active {
  border-bottom: 2px solid var(--el-color-primary);
}
</style>