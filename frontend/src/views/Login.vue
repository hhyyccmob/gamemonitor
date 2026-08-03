<template>
  <div class="login-page">
    <!-- 装饰背景 -->
    <div class="bg-grid"></div>
    <div class="bg-blob blob-1"></div>
    <div class="bg-blob blob-2"></div>
    <div class="bg-blob blob-3"></div>

    <div class="login-card gm-anim">
      <div class="brand">
        <div class="brand-icon">GM</div>
        <h1 class="brand-name">GameMonitor</h1>
        <p class="brand-desc">游戏运营监控平台 · 数据驱动运营决策</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-button
          type="primary"
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          {{ loading ? '登录中...' : '登 录' }}
        </el-button>
      </el-form>

      <div class="tips">
        <el-divider><span class="text-secondary">测试账号</span></el-divider>
        <div class="tip-row">
          <span>管理员</span>
          <el-tag size="small" type="warning" effect="dark">admin / admin123</el-tag>
        </div>
        <div class="tip-row">
          <span>运营人员</span>
          <el-tag size="small" type="success" effect="dark">operator / 123456</el-tag>
        </div>
      </div>
    </div>

    <p class="copyright text-secondary">GameMonitor © 2026 游戏运营监控平台</p>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功, 欢迎回来!')
    router.push('/dashboard')
  } catch (e) {
    // 错误提示由拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: radial-gradient(1200px 600px at 20% 10%, #101b33 0%, #0b1220 55%, #070c16 100%);
}

/* 网格背景 */
.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(34, 211, 238, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(34, 211, 238, 0.05) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: radial-gradient(ellipse 80% 70% at 50% 40%, #000 30%, transparent 75%);
}

/* 光斑装饰 */
.bg-blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(90px);
  opacity: 0.5;
}
.blob-1 {
  width: 420px;
  height: 420px;
  background: #22d3ee;
  top: -120px;
  right: -80px;
}
.blob-2 {
  width: 380px;
  height: 380px;
  background: #3b82f6;
  bottom: -140px;
  left: -100px;
}
.blob-3 {
  width: 260px;
  height: 260px;
  background: #8b5cf6;
  top: 40%;
  left: 55%;
  opacity: 0.3;
}

.login-card {
  width: 400px;
  background: rgba(19, 28, 46, 0.75);
  border: 1px solid var(--gm-card-border);
  border-radius: 16px;
  padding: 40px 36px 28px;
  backdrop-filter: blur(20px);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.5);
  position: relative;
  z-index: 2;
}

.brand {
  text-align: center;
  margin-bottom: 30px;
}

.brand-icon {
  width: 60px;
  height: 60px;
  margin: 0 auto 14px;
  border-radius: 16px;
  background: linear-gradient(135deg, #22d3ee, #3b82f6);
  color: #0b1220;
  font-size: 24px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(34, 211, 238, 0.35);
}

.brand-name {
  font-size: 24px;
  margin: 0;
  color: #f1f5f9;
  letter-spacing: 1px;
}

.brand-desc {
  font-size: 13px;
  color: var(--gm-text-secondary);
  margin: 8px 0 0;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 6px;
  background: linear-gradient(90deg, #22d3ee, #3b82f6);
  border: none;
  border-radius: 10px;
  font-weight: 600;
  transition: transform 0.2s, box-shadow 0.2s;
}
.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.4);
}

.tips {
  margin-top: 8px;
}

.tip-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: var(--gm-text-secondary);
}

.copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  z-index: 2;
}
</style>
