// Token管理模块，用于在内存中存储和管理token
import { ref } from 'vue'

class TokenManager {
  private token = ref<string | null>(null);
  private user = ref<{ username: string; role: number } | null>(null);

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
  setUser(user: { username: string; role: number }): void {
    this.user.value = user;
  }

  // 获取用户信息
  getUser(): { username: string; role: number } | null {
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