<template>
  <div class="card" style="width: 50%">
    <div style="font-size: 15px">个人中心</div>
    <el-form ref="formRef" :model="data.user"  label-width="80px"  style="padding: 20px 30px 10px 0">
      <el-form-item prop="adminProfile"  label="头像:">
        <el-upload
            action="http://localhost:9999/files/upload"
            :headers="{ token:data.user.tokexn}"
            list-type="picture"
            :on-success="handleFileSuccess"
        >
          <el-button type="primary">上传头像</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item prop="adminId" label="账号:">
        <el-input v-model="data.user.adminId" autocomplete="off"  :disabled="true" readonly/>
      </el-form-item>
      <el-form-item prop="adminName" label="名称:">
        <el-input v-model="data.user.adminName" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="adminTel" label="电话:">
        <el-input v-model="data.user.adminTel" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="adminEmail" label="邮箱:">
        <el-input v-model="data.user.adminEmail" autocomplete="off" />
      </el-form-item>
      </el-form>
    <div style="text-align: center">
      <el-button type="primary" style="padding: 18px 35px" @click="update">保存</el-button>
    </div>
  </div>
</template>


<script setup="">
import {reactive} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const data= reactive({
  user:JSON.parse(localStorage.getItem('code_user')||'{}'),
})

const handleFileSuccess=(res)=>{
  data.user.adminProfile=res.data
}
const emit=defineEmits(['updateUser'])
const update=()=>{
  request.put('/admin/update',data.user).then(res=>{
    if(res.code==='200'){
      ElMessage.success("更新成功")
      localStorage.setItem("code_user",JSON.stringify(data.user))
      emit('updateUser');
    }
  })
}

</script>

<style >

</style>