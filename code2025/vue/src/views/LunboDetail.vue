<template>
  <div style="width: 70%;margin: 20px auto" class="card">
    <div style="text-align: center; font-size: 24px; font-weight: bold;margin-bottom: 20px">{{data.tableData.title}}</div>
    <div style="margin-top: 10px;display: flex;align-items: center;justify-content: center;">
      <span style="font-size: 15px">发布人：</span>
      <img :src="data.userProfile" alt="" style="width: 40px;height: 40px;border-radius: 50%">
      <div style="margin-left:5px;font-size: 15px">{{data.tableData.userName}}</div>
      <div style="margin-left:50px;font-size: 14px">发布时间：{{data.tableData.createTime}}</div>
      <div style="margin-left:50px;font-size: 14px">浏览次数：{{data.tableData.viewCount}}</div>
    </div>
    <div style="width: 100%;border: 1px solid #999999;margin-top:15px;margin-bottom: 15px"></div>
    <div>
      <div v-html="data.tableData.content" style="margin-top: 50px;padding: 0  50px"></div>
      <div style="padding: 10px 5px;font-size: 13px;color: rgba(0, 0, 0, 0.6);" >编辑于{{data.tableData.lastEditTime}}</div></div>
    <div>
    </div>
  </div>
</template>

<script setup>
import {reactive} from "vue";
import router from "@/router/index.js";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  lunId:router.currentRoute.value.query.id,
  tableData:[],
  userProfile:'',
  userId:''
});

const loadPost=()=>{
  request.get('/lunbo/selectById/'+data.lunId).then(res=>{
    data.tableData=res;
    data.userId=res.userId;
    request.put('/lunbo/updateViewCount/'+data.lunId);
    request.get('/admin/selectById/'+data.userId).then(res=>{
      data.userProfile=res.data.adminProfile;
    })
  })
}
loadPost();
</script>

<style scoped>

</style>