<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <h1>用户注册</h1>
        <p>创建新账号</p>
      </div>
      <el-form
        ref="registerForm"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        auto-complete="on"
        label-position="left"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="用户名 (4-20个字符)"
            prefix-icon="el-icon-user"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            :type="passwordType"
            placeholder="密码 (6-20个字符)"
            prefix-icon="el-icon-lock"
          >
            <i
              :class="passwordType === 'password' ? 'el-icon-view' : 'el-icon-lock'"
              class="show-pwd"
              slot="suffix"
              @click="togglePassword"
            />
          </el-input>
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            :type="confirmPasswordType"
            placeholder="确认密码"
            prefix-icon="el-icon-lock"
          >
            <i
              :class="confirmPasswordType === 'password' ? 'el-icon-view' : 'el-icon-lock'"
              class="show-pwd"
              slot="suffix"
              @click="toggleConfirmPassword"
            />
          </el-input>
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            placeholder="昵称 (可选)"
            prefix-icon="el-icon-s-custom"
          />
        </el-form-item>
        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="邮箱 (可选)"
            prefix-icon="el-icon-message"
          />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input
            v-model="registerForm.phone"
            placeholder="手机号 (可选)"
            prefix-icon="el-icon-phone"
          />
        </el-form-item>
        <el-button
          :loading="loading"
          type="primary"
          class="register-btn"
          @click.native.prevent="handleRegister"
        >
          {{ loading ? '注册中...' : '注 册' }}
        </el-button>
      </el-form>
      <div class="register-footer">
        <span>已有账号？</span>
        <router-link class="login-link" to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { register } from '@/api/auth'

export default {
  name: 'Register',
  data() {
    const validateUsername = (rule, value, callback) => {
      if (!value) {
        return callback(new Error('请输入用户名'))
      }
      if (value.length < 4 || value.length > 20) {
        return callback(new Error('用户名长度必须在4-20个字符之间'))
      }
      callback()
    }
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        return callback(new Error('请输入密码'))
      }
      if (value.length < 6 || value.length > 20) {
        return callback(new Error('密码长度必须在6-20个字符之间'))
      }
      callback()
    }
    const validateConfirmPassword = (rule, value, callback) => {
      if (!value) {
        return callback(new Error('请再次输入密码'))
      }
      if (value !== this.registerForm.password) {
        return callback(new Error('两次输入的密码不一致'))
      }
      callback()
    }
    const validateEmail = (rule, value, callback) => {
      if (value) {
        const emailReg = /^[\w-]+(\.[\w-]+)*@[\w-]+(\.[\w-]+)+$/
        if (!emailReg.test(value)) {
          return callback(new Error('请输入正确的邮箱格式'))
        }
      }
      callback()
    }
    const validatePhone = (rule, value, callback) => {
      if (value) {
        const phoneReg = /^1[3-9]\d{9}$/
        if (!phoneReg.test(value)) {
          return callback(new Error('请输入正确的手机号格式'))
        }
      }
      callback()
    }
    return {
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        nickname: '',
        email: '',
        phone: ''
      },
      registerRules: {
        username: [{ required: true, trigger: 'blur', validator: validateUsername }],
        password: [{ required: true, trigger: 'blur', validator: validatePassword }],
        confirmPassword: [{ required: true, trigger: 'blur', validator: validateConfirmPassword }],
        email: [{ trigger: 'blur', validator: validateEmail }],
        phone: [{ trigger: 'blur', validator: validatePhone }]
      },
      loading: false,
      passwordType: 'password',
      confirmPasswordType: 'password'
    }
  },
  methods: {
    togglePassword() {
      this.passwordType = this.passwordType === 'password' ? 'text' : 'password'
    },
    toggleConfirmPassword() {
      this.confirmPasswordType = this.confirmPasswordType === 'password' ? 'text' : 'password'
    },
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (valid) {
          this.loading = true
          const { confirmPassword, ...data } = this.registerForm
          register(data)
            .then(res => {
              this.$message.success('注册成功，请登录')
              this.$router.push('/login')
            })
            .finally(() => {
              this.loading = false
            })
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.register-container {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow-y: auto;
  padding: 40px 0;
}

.register-box {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;

  h1 {
    font-size: 24px;
    color: #333;
    margin-bottom: 8px;
    font-weight: 600;
  }

  p {
    color: #999;
    font-size: 14px;
  }
}

.register-form {
  .el-form-item {
    margin-bottom: 20px;
  }

  .el-input {
    height: 40px;
  }

  :deep(.el-input__inner) {
    height: 40px;
    line-height: 40px;
    padding-left: 12px;
    padding-right: 30px;
  }
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 4px;
  margin-top: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;

  &:hover {
    opacity: 0.9;
  }
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;

  .login-link {
    color: #667eea;
    text-decoration: none;
    margin-left: 5px;
    font-weight: 500;

    &:hover {
      text-decoration: underline;
    }
  }
}

.show-pwd {
  cursor: pointer;
  margin-right: 10px;
  color: #909399;
  font-size: 16px;
}
</style>
