<template>
  <div v-if="data.user.role==='user'" class="card-1" style="width: 50%">
    <div style="font-size: 18px">修改密码</div>
    <el-form ref="formRef" :model="data.user" label-width="80px" style="padding: 20px 30px 10px 0">
      <el-form-item prop="Id">
        <el-input size="large" v-model="Id" autocomplete="off" prefix-icon="User" placeholder="请输入账号" :disabled="true" readonly />
      </el-form-item>
      <el-form-item prop="P">
        <el-input size="large" show-password v-model="P" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码" />
      </el-form-item>
      <el-form-item prop="P1">
        <el-input size="large" show-password v-model="P1" autocomplete="off" prefix-icon="Lock" placeholder="请再次输入密码" />
      </el-form-item>
    </el-form>
    <div style="text-align: center">
      <el-button type="primary" style="padding: 18px 35px" @click="update">保存</el-button>
    </div>
  </div>
  <div v-if="data.user.role==='admin'" class="card" style="width: 50%">
    <div style="font-size: 18px">修改密码</div>
    <el-form ref="formRef" :model="data.user" label-width="80px" style="padding: 20px 30px 10px 0">
      <el-form-item prop="Id">
        <el-input size="large" v-model="Id" autocomplete="off" prefix-icon="User" placeholder="请输入账号" :disabled="true" readonly />
      </el-form-item>
      <el-form-item prop="P">
        <el-input size="large" show-password v-model="P" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码" />
      </el-form-item>
      <el-form-item prop="P1">
        <el-input size="large" show-password v-model="P1" autocomplete="off" prefix-icon="Lock" placeholder="请再次输入密码" />
      </el-form-item>
    </el-form>
    <div style="text-align: center">
      <el-button type="primary" style="padding: 18px 35px" @click="update">保存</el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import request from "@/utils/request.js";
import router from "@/router/index.js";

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
});

const Id = ref("");
if (data.user.userId) {
  Id.value = data.user.userId;
} else {
  Id.value = data.user.adminId;
}

const P = ref("");
const P1 = ref("");

const update = () => {
  console.log(P._value);
  console.log(P1._value);
  if (P._value!== P1._value) {
    ElMessage.error("两次密码不一致，请重新输入！");
  } else {
    if (data.user.userId) {
      data.user.userPassword = P._value;
      request.post('/user/updatePassword', data.user).then((res) => {
        if (res.code === '200') {
          ElMessage.success('修改成功！');
          ElMessage.warning('密码失效，请重新登录！');
          router.push("/login");
        } else {
          ElMessage.error(res.msg);
        }
      });
    } else {
      data.user.adminPassword = P._value;
      request.post('/admin/updatePassword', data.user).then((res) => {
        if (res.code === '200') {
          ElMessage.success('修改成功！');
          ElMessage.warning('密码失效，请重新登录！');
          router.push("/login");
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
  }
};
</script>

<style>

</style>