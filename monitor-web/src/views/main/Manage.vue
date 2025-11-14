<script setup>
import PrevieCard from "@/component/PrevieCard.vue";
import {get} from "@/net/index.js"
import {computed, reactive, ref} from "vue";
import ClientDetails from "@/component/ClientDetails.vue";
import RegisterCard from "@/component/RegisterCard.vue";
import {Plus} from "@element-plus/icons-vue";
import {useRoute, useRouter} from "vue-router";
import {useStore} from "@/store";
import TerminalWindow from "@/component/TerminalWindow.vue";
const list=ref([])

const router=useRoute()
const store=useStore()
const locations = [
  {name: 'cn', desc: '中国大陆'},
  {name: 'hk', desc: '香港'},
  {name: 'jp', desc: '日本'},
  {name: 'us', desc: '美国'},
  {name: 'sg', desc: '新加坡'},
  {name: 'kr', desc: '韩国'},
  {name: 'de', desc: '德国'}
]
const updateList=()=>{
  if(router.name === 'manage')
   get('api/monitor/list',data=> list.value=data)
}
const checkedNodes = ref([])
const clientList =  computed(() => {
  if(checkedNodes.value.length === 0) {
    return list.value
  } else {
    return list.value.filter(item => checkedNodes.value.indexOf(item.location) >= 0)
  }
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
function openTerminal(id){
  terminal.show=true
  terminal.id=id
  detail.show=false
}
const terminal=reactive({
  show:false,
  id:-1,
})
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
        <el-button :icon="Plus" type="primary" plain="plain" @click="register.show=true"
        :disabled="!store.isAdmin">添加新主机</el-button>
      </div>
    </div>
    <el-divider style="margin: 10px 0" />
    <div style="margin-bottom: 20px">
      <el-checkbox-group v-model="checkedNodes">
        <el-checkbox v-for="node in locations" :key="node" :label="node.name" border>
          <span :class="`flag-icon flag-icon-${node.name}`"></span>
          <span style="font-size: 13px;margin-left: 10px">{{node.desc}}</span>
        </el-checkbox>
      </el-checkbox-group>
    </div>
    <div class="card-list" v-if="list.length">
      <previe-card v-for="item in clientList" :data="item" :update="updateList"
                   @click="displayClientDetails(item.id)"/>
    </div>
    <el-empty description="还没有任何主机哦,点击右上角添加一个吧" v-else/>
    <el-drawer :size="520" :show-close="false" v-model="detail.show"
               :with-header="false" v-if="list.length" @close="detail.id=-1">
        <client-details :id="detail.id" :update="updateList" @delete="updateList" @terminal="openTerminal"/>
    </el-drawer>
    <el-drawer v-model="register.show" direction="btt" style="width: 600px;margin: 10px auto;"
               :with-header="false" size="320" @open="refreshToken">
      <register-card :token="register.token" />
    </el-drawer>
    <el-drawer style="width: 800px" :size="500" direction="btt"
               v-model="terminal.show" :close-on-click-modal="false" @close="terminal.id=-1">
      <template #header>
        <div>
          <div style="font-size: 18px;color: dodgerblue;font-weight: bold;">SSH远程连接</div>
          <div style="font-size: 14px">
            远程连接的建立将由服务端完成，因此在内网环境下也可以正常使用。
          </div>
        </div>
      </template>
      <terminal-window :id="terminal.id"/>
    </el-drawer>
  </div>
</template>

<style scoped lang="less">
:deep(.el-checkbox-group .el-checkbox) {
  margin-right: 10px;
}
:deep(.el-drawer__header) {
  margin-bottom: 10px;
}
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