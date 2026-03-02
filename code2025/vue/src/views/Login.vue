<template>
  <div class="bg">
     <div style="width: 350px;background-color: #fff;opacity: 0.8; border-radius: 5px;margin-left: 1000px;box-shadow: 0 0 10px rgba(0,0,0,0.1);padding:40px 20px">
       <el-form ref="formRef" :model="data.form" :rules="data.rules" >
         <div style="margin-bottom: 40px ;text-align: center;font-weight: bold;font-size: 24px">欢 迎 登 录</div>
         <el-form-item prop="adminId" >
           <el-input size="large" v-model="data.form.Id" autocomplete="off" prefix-icon="User" placeholder="请输入账号"/>
         </el-form-item>
         <el-form-item prop="adminPassword" >
           <el-input size="large" show-password v-model="data.form.Password" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码"/>
         </el-form-item>
       </el-form>
       <div class="mb-2 ml-4">
         <el-radio-group v-model="radio1">
           <el-radio value="1" size="large">管理员</el-radio>
           <el-radio value="2" size="large">用户</el-radio>
         </el-radio-group>
       </div>
       <div>
         <el-button size="large" style="width: 100%" type="primary" @click="login()">登 录</el-button>
       </div>
       <div style="text-align: center">
         还没有账号？请<a href="/register" style="color:#274afa">注册</a>
       </div>
     </div>
  </div>
</template>

<script setup>
import {reactive,ref} from "vue";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
import request from "@/utils/request.js";

const radio1 = ref('1')
const formRef=ref()
const data=reactive({
  form:{},
  rules:{
    Id:[
      {required:true,message:'请输入账号',trigger:'blur'},
      {min:5,message: '账号不少于5位',trigger: 'blur'}
    ],
    Password:[
      {required:true,message:'请输入密码',trigger:'blur'},
      {min:6,message: '密码不少于' +
            '6位',trigger: 'blur'}
    ],
  }
})
let form1 = {
  adminId: '',
  adminPassword: ''
};

let form2 = {
  userId: '',
  userPassword: ''
};

const login = () => {
  if (radio1.value === '1') {
    // 手动映射属性
    form1.adminId = data.form.Id;
    form1.adminPassword = data.form.Password;
    request.post('/loginAdmin', form1).then(res => {
      if (res.code === '200') {
        // 存储用户信息
        ElMessage.success("登录成功");
        localStorage.setItem('code_user', JSON.stringify(res.data) || '{}');
        router.push({
          path: '/',
          query: res.data
        });
      } else {
        ElMessage.error(res.msg);
      }
    });
  } else if (radio1.value === '2') {
    // 手动映射属性
    form2.userId = data.form.Id;
    form2.userPassword = data.form.Password;
    request.post('/loginUser', form2).then(res => {
      console.log(res.data)
      if (res.code === '200') {
        // 存储用户信息
        request.post("/user/loginUpdate",form2).then(res=>{
          if(res.code=== '200'){
            console.log(res.data)
          }else console.log("用户在线状态未更新")
        })
        ElMessage.success("登录成功");
        localStorage.setItem('code_user', JSON.stringify(res.data) || '{}');
        router.push({
          path: '/front/Fhome',
        });
      } else {
        ElMessage.error(res.msg);
      }
    });
  }
};
</script>

<style>
.bg{
  height: 100vh;
  overflow: hidden;
  background-image:url("@/assets/imgs/login.jpg");
  background-size: cover;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>