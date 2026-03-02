  <template>
    <div class="bg">
      <div style="width: 350px;background-color: #fff;opacity: 0.8; border-radius: 5px;box-shadow: 0 0 10px rgba(0,0,0,0.1);padding:40px 20px">
        <el-form ref="formRef" :model="data.form" :rules="data.rules" >
          <div style="margin-bottom: 40px ;text-align: center;font-weight: bold;font-size: 24px">注  册</div>
          <el-form-item prop="username" >
            <el-input size="large" v-model="data.form.username" autocomplete="off" prefix-icon="User" placeholder="请输入用户名"/>
          </el-form-item>
          <el-form-item prop="userpassword" >
            <el-input size="large" show-password v-model="data.form.userpassword" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码"/>
          </el-form-item>
        <el-form-item prop="userpassword1" >
          <el-input size="large" show-password v-model="data.form.userpassword1" autocomplete="off" prefix-icon="Lock" placeholder="请再次输入密码"/>
        </el-form-item>
        </el-form>
        <div>
          <el-button size="large" style="width: 100%" type="primary" @click="register()">注册</el-button>
        </div>
      </div>
    </div>
  </template>

<script setup>
import {reactive,ref} from "vue";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
import request from "@/utils/request.js";

const formRef=ref()
const data=reactive({
  form:{},
  rules:{
    username:[
      {required:true,message:'请输入用户名',trigger:'blur'},
      {min:2,message: '用户名不少于2位',trigger: 'blur'}
    ],
    userpassword:[
      {required:true,message:'请输入密码',trigger:'blur'},
      {min:6,message: '密码不少于6位',trigger: 'blur'}
    ],
    userpassword1:[
      {required:true,message:'请再次输入密码',trigger:'blur'},
      {min:6,message: '密码不少于6位',trigger: 'blur'}
    ],
  }
})

const register=()=>{
  if(data.form.username && data.form.userpassword && data.form.userpassword1){
    if(data.form.userpassword === data.form.userpassword1){
      request.post('/user/register',data.form).then(res=>{
        if(res.code==='200'){
          //存储用户信息
          ElMessage.success("注册成功")
          router.push({
            path: '/getuerid',
            query: res.data
          });
        }else {
          ElMessage.error(res.msg)
        }
      })
    }
    else ElMessage.error("两次密码不一致，请重新输入！");
  } else {
    ElMessage.warning("用户名或密码未输入！");
  }
console.log(data.form)
}
</script>

<style>
.bg{
  height: 100vh;
  overflow: hidden;
  background-image:url("@/assets/imgs/register.jpg");
  background-size: cover;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>