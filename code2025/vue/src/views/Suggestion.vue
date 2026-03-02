<template>
  <div class="card-suggestion" style="background-color: white">
    <el-form ref="formRef" :model="form" :rules="form.rules" label-width="auto" style="max-width: 50%; background-color: white; border-radius: 6px; box-shadow: 0 0 8px rgba(0, 0, 0, 0.12); margin: 50px auto; padding: 25px;">
      <h2 style="font-size: 24px; text-align: center; margin-bottom: 50px; color: #333;">提交您的反馈信息</h2>
      <el-form-item label="问题" class="card-item" :rules="form.rules.question" prop="question">
        <el-input v-model="form.question" type="textarea" placeholder="请输入相关问题" class="card-input" :rows="5" style="font-size: 17px" />
      </el-form-item>
      <el-form-item label="建议" style="margin-top: 30px;" class="card-item" :rules="form.rules.suggestion" prop="suggestion">
        <el-input v-model="form.suggestion" type="textarea" placeholder="请输入您的建议" class="card-input" :rows="5" style="font-size: 17px" />
      </el-form-item>
      <el-form-item class="button-item" style="margin-left: 45%;">
        <el-button type="primary" @click="submitForm" style="width: fit-content;height: fit-content;font-size: 20px;margin-top: 20px">提交</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import request from "@/utils/request.js";

// 将用户数据提取到更外层，方便维护和复用
const userData = JSON.parse(localStorage.getItem('code_user') || '{}');

const form = reactive({
  question: '',
  suggestion: '',
  rules: {
    question: [
      { required: true, message: '请填写相关问题', trigger: 'blur' },
    ],
    suggestion: [
      { required: true, message: '请填写相关建议', trigger: 'blur' },
    ],
  },
});

const formRef = ref(null);

const submitForm = () => {
  const userId = userData.userId;
  if (!userId) {
    ElMessage.error('用户ID不能为空');
    return;
  }

  formRef.value.validate((valid) => {
    if (valid) {
      const Suggestion = {
        userId: userId,
        problem: form.question,
        suggestion: form.suggestion,
      };
      console.log('要发送的数据:', Suggestion);
      request.post('suggestion/add', Suggestion)
          .then(res => {
            if (res.code === '200') {
              ElMessage.success('提交成功！');
              // 提交成功后清空表单内容
              form.question = '';
              form.suggestion = '';
            } else {
              console.log(res);
              ElMessage.error('提交失败，请检查输入信息或稍后重试');
            }
          })
          .catch(error => {
            console.error('请求出错:', error);
            ElMessage.error('请求出错，请稍后重试');
          });
    } else {
      // 手动触发所有字段的验证，确保所有错误提示都显示出来
      Object.keys(form.rules).forEach(ruleKey => {
        formRef.value.validateField(ruleKey);
      });
    }
  });
};
</script>

<style scoped>
.card-item {
  width: 80%;
  margin-left: 100px;
}
/deep/ .el-form-item__label {
  font-size: 18px;
}
</style>