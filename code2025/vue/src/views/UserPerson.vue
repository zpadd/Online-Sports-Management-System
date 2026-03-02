<template>
  <div class="card-1" style="width: 50%;">
    <div style="font-size: 20px;margin-bottom: 15px">个人中心</div>
    <el-form ref="formRef" :model="data.user" label-width="80px" style="padding: 20px 30px 10px 0">
      <el-form-item prop="userProfile" >
        <div class="avatar-container" style="width: fit-content;height: fit-content">
          <el-upload
              action="http://localhost:9999/files/upload"
              :headers="{ token: data.user.token }"
              list-type="picture"
              :on-success="handleFileSuccess"
              :show-file-list="false"
          >
            <img v-if="data.user.userProfile" :src="data.user.userProfile" class="avatar" style="width:150px;height: 150px;margin-left: 40px"/>
            <el-button v-else type="primary">上传头像</el-button>
          </el-upload>
        </div>
      </el-form-item>
      <el-form-item prop="userId" label="账号:">
        <el-input v-model="data.user.userId" autocomplete="off" :disabled="true" readonly />
      </el-form-item>
      <el-form-item prop="userName" label="名称:">
        <el-input v-model="data.user.userName" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="userSex" label="性别:">
        <el-radio v-model="data.user.userSex" label="男">男</el-radio>
        <el-radio v-model="data.user.userSex" label="女">女</el-radio>
      </el-form-item>
      <el-form-item prop="userAge" label="年龄:">
        <el-input v-model="data.user.userAge" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="userTel" label="电话:">
        <el-input v-model="data.user.userTel" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="userEmail" label="邮箱:">
        <el-input v-model="data.user.userEmail" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="userState" label="状态:">
        <span class="status-dot" :class="data.user.userState === '在线' ? 'green-dot' : 'red-dot'"></span>
      </el-form-item>
    </el-form>
    <div style="text-align: center">
      <el-button type="primary" style="padding: 18px 35px" @click="update">保存</el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem("code_user") || "{}"),
});
data.user.userState = '在线';

const handleFileSuccess = (res) => {
  data.user.userProfile = res.data;
};

const emit = defineEmits(["updateUser"]);
const update = () => {
  request.put("/user/update", data.user).then((res) => {
    if (res.code === "200") {
      ElMessage.success("更新成功");
      localStorage.setItem("code_user", JSON.stringify(data.user));
      // 触发更新用户信息的事件
      emit("updateUser", data.user);
    }
  });
};
</script>

<style>
.card-1{
  width: 60%;
  height: fit-content;
  background-color: white;
  padding:10px;
  border-radius: 6px;
  margin-left: 25%;
  font-size: 15px;
  margin-top: 40px;
  box-shadow: 0 0 8px rgba(0,0,0,.12);
}
.status-dot {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 5px;
}
.green-dot {
  background-color: #409e44;
}
.red-dot {
  background-color: #ff4d4f;
}
.avatar-container {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
  margin-left: 32%;
}
.avatar {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 50%;
}
.el-upload__input {
  display: none;
}
.el-upload--picture-card {
  width: 80px;
  height: 80px;
  border: 1px dashed #ccc;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
}
</style>