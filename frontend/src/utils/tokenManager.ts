// Token管理模块，用于在本地存储中存储和管理token
import { ref, watch } from 'vue'

class TokenManager {
  private token = ref<string | null>(localStorage.getItem('token'));
  private user = ref<{ username: string; role: number; uid?: number } | null>(localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null);

  constructor() {
    // 监听token变化，同步到localStorage
    watch(this.token, (newToken) => {
      if (newToken) {
        localStorage.setItem('token', newToken);
      } else {
        localStorage.removeItem('token');
      }
    });

    // 监听user变化，同步到localStorage
    watch(this.user, (newUser) => {
      if (newUser) {
        localStorage.setItem('user', JSON.stringify(newUser));
      } else {
        localStorage.removeItem('user');
      }
    });
  }

  // 设置token
  setToken(token: string): void {
    this.token.value = token;
  }

  // 获取token
  getToken(): string | null {
    return this.token.value;
  }

  // 清除token
  clearToken(): void {
    this.token.value = null;
  }

  // 设置用户信息
  setUser(user: { username: string; role: number; uid?: number }): void {
    this.user.value = user;
  }

  // 获取用户信息
  getUser(): { username: string; role: number; uid?: number } | null {
    return this.user.value;
  }

  // 清除用户信息
  clearUser(): void {
    this.user.value = null;
  }

  // 检查token是否存在
  hasToken(): boolean {
    return this.token.value !== null;
  }

  // 获取响应式的token
  getReactiveToken() {
    return this.token;
  }

  // 获取响应式的用户信息
  getReactiveUser() {
    return this.user;
  }
}

// 导出单例实例
export default new TokenManager();