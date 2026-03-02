<template>
  <div class="container">
    <p class="message" style="font-size: 30px">{{ message }}</p>
    <p v-if="showCountdown" style="font-size: 20px">{{ countdown }} 秒后自动跳转至登录页面</p>
    <button v-if="showCountdown"  @click="goToLogin">立 即 登 录</button>
  </div>
</template>

<script>
export default {
  data() {
    return {
      account: '',
      message: '注册成功！您的账号为: ',
      countdown: 60,
      showCountdown: true
    };
  },
  created() {
    const query = this.$route.query;
    const accountArray = [];
    for (const key in query) {
      if (/^\d+$/.test(key)) {  // 判断键是否为数字
        accountArray.push(query[key]);
      }
    }
    this.account = accountArray.join('');
    this.message += this.account;
    this.startCountdown();
  },
  methods: {
    startCountdown() {
      const timer = setInterval(() => {
        this.countdown--;
        if (this.countdown === 0) {
          this.goToLogin();
          clearInterval(timer);
        }
      }, 1000);
    },
    goToLogin() {
      this.$router.push('/login');
      this.showCountdown = false;
    }
  }
};
</script>

<style scoped>
.container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  text-align: center;
  background: url("@/assets/imgs/register.jpg");
}

.message {
  font-size: 18px;
  margin-bottom: 10px;
}
button {
  padding: 10px 20px; /* 增大内边距，使按钮变大 */
  font-size: 16px; /* 增大字体大小 */
  background-color: #007bff; /* 设置按钮背景颜色为蓝色 */
  color: white; /* 设置按钮文字颜色为白色 */
  border: none; /* 去除按钮边框 */
  border-radius: 5px; /* 添加圆角 */
  cursor: pointer; /* 鼠标悬停时显示指针 */
}
</style>