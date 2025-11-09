<script setup>
import PrevieCard from "@/component/PrevieCard.vue";
import {get} from "@/net/index.js"
import {reactive, ref} from "vue";
import ClientDetails from "@/component/ClientDetails.vue";
import RegisterCard from "@/component/RegisterCard.vue";
import {Plus} from "@element-plus/icons-vue";
const list=ref([])
const updateList=()=>get('api/monitor/list',data=>{
  list.value=data
})
const detail=reactive({
  show:false,
  id:-1
})
const displayClientDetails=(id)=>{
  detail.show=true
  detail.id=id
}
const register=reactive({
  show:false,
  token:''
})
const refreshToken=()=>{
  get('api/monitor/register',token=> register.token=token)
}
setInterval(updateList,10000)
updateList()
</script>
<template>
  <div class="manage-main">
    <div style="display: flex;justify-content: space-between;align-items:end">
      <div>
        <div class="title">
          <i class="fa-solid fa-server"></i>
          管理主机列表
        </div>
        <div class="desc">
          在这里管理已注册的主机实例，实时监控主机运行状态，快速进行操作和管理。
        </div>
      </div>
      <div>
        <el-button :icon="Plus" type="success" plain="plain" @click="register.show=true">添加新主机</el-button>
      </div>
    </div>
    <el-divider style="margin: 10px 0" />
    <div class="card-list" v-if="list.length">
      <previe-card v-for="item in list" :data="item" :update="updateList"
                   @click="displayClientDetails(item.id)"/>
    </div>
    <el-empty description="还没有任何主机哦,点击右上角添加一个吧" v-else/>
    <el-drawer :size="520" :show-close="false" v-model="detail.show"
               :with-header="false" v-if="list.length" @close="detail.id=-1">
        <client-details :id="detail.id" :update="updateList" @delete="updateList"/>
    </el-drawer>
    <el-drawer v-model="register.show" direction="btt" style="width: 600px;margin: 10px auto;"
               :with-header="false" size="320" @open="refreshToken">
      <register-card :token="register.token" />
    </el-drawer>
  </div>
</template>

<style scoped>
:deep(.el-drawer){
  margin:10px;
  height: calc(100% - 20px);
  border-radius: 10px;
}
.manage-main {
  margin:0 50px;
  .title{
    font-size: 22px;
    font-weight: bold;
  }
  .desc{
    font-size: 15px;
    color: #999;
  }
  .card-list{
  display: flex;
  gap: 20px;
  margin-top: 20px;
  flex-wrap: wrap;
  }
}
</style>