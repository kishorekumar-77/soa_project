import axios from 'axios';
import {
  ApiResponse,
  AuthResponse,
  Budget,
  Category,
  DashboardSummary,
  Expense,
  ExpenseSummary,
  CategorySummary,
  MonthlySummary,
  BudgetReconciliation,
  User,
  PageResponse,
} from '../types';

const API_BASE_URL = 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const withServiceRetry = async <T>(
  request: () => Promise<T>,
  attempts = 10,
  delayMs = 3000
): Promise<T> => {
  for (let attempt = 0; attempt < attempts; attempt += 1) {
    try {
      return await request();
    } catch (error: any) {
      const status = error?.response?.status;
      const canRetry = status === 502 || status === 503 || status === 504;
      if (!canRetry || attempt === attempts - 1) {
        throw error;
      }
      await new Promise((resolve) => setTimeout(resolve, delayMs));
    }
  }

  throw new Error('Service request failed after retries');
};

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('spendwise_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('spendwise_token');
      localStorage.removeItem('spendwise_user');
      if (window.location.pathname !== '/login' && window.location.pathname !== '/register') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

// Auth Services
export const authApi = {
  login: async (credentials: any): Promise<AuthResponse> => {
    const res = await api.post<ApiResponse<AuthResponse>>('/api/auth/login', credentials);
    return res.data.data;
  },
  register: async (userData: any): Promise<User> => {
    const res = await api.post<ApiResponse<User>>('/api/auth/register', userData);
    return res.data.data;
  },
  getMe: async (): Promise<User> => {
    const res = await api.get<ApiResponse<User>>('/api/auth/me');
    return res.data.data;
  },
};

// Expense Services
export const expenseApi = {
  getAll: async (params?: any): Promise<PageResponse<Expense> | Expense[]> => {
    const res = await api.get<ApiResponse<any>>('/api/expenses', { params });
    return res.data.data;
  },
  getById: async (id: number): Promise<Expense> => {
    const res = await api.get<ApiResponse<Expense>>(`/api/expenses/${id}`);
    return res.data.data;
  },
  create: async (data: any): Promise<Expense> => {
    const res = await api.post<ApiResponse<Expense>>('/api/expenses', data);
    return res.data.data;
  },
  update: async (id: number, data: any): Promise<Expense> => {
    const res = await api.put<ApiResponse<Expense>>(`/api/expenses/${id}`, data);
    return res.data.data;
  },
  delete: async (id: number): Promise<void> => {
    await api.delete(`/api/expenses/${id}`);
  },
};

// Category Services
export const categoryApi = {
  getAll: async (): Promise<Category[]> => {
    const res = await api.get<ApiResponse<Category[]>>('/api/categories');
    return res.data.data;
  },
  create: async (data: any): Promise<Category> => {
    const res = await api.post<ApiResponse<Category>>('/api/categories', data);
    return res.data.data;
  },
  update: async (id: number, data: any): Promise<Category> => {
    const res = await api.put<ApiResponse<Category>>(`/api/categories/${id}`, data);
    return res.data.data;
  },
  delete: async (id: number): Promise<void> => {
    await api.delete(`/api/categories/${id}`);
  },
};

// Budget Services
export const budgetApi = {
  getAll: async (params?: any): Promise<Budget[]> => {
    const res = await api.get<ApiResponse<Budget[]>>('/api/budgets', { params });
    return res.data.data;
  },
  create: async (data: any): Promise<Budget> => {
    const res = await api.post<ApiResponse<Budget>>('/api/budgets', data);
    return res.data.data;
  },
  update: async (id: number, data: any): Promise<Budget> => {
    const res = await api.put<ApiResponse<Budget>>(`/api/budgets/${id}`, data);
    return res.data.data;
  },
  delete: async (id: number): Promise<void> => {
    await api.delete(`/api/budgets/${id}`);
  },
};

// Report Services
export const reportApi = {
  getDashboard: async (): Promise<DashboardSummary> => {
    const res = await api.get<ApiResponse<DashboardSummary>>('/api/reports/dashboard');
    return res.data.data;
  },
  getSummary: async (): Promise<ExpenseSummary> => {
    const res = await api.get<ApiResponse<ExpenseSummary>>('/api/reports/summary');
    return res.data.data;
  },
  getCategorySummary: async (): Promise<CategorySummary[]> => {
    const res = await api.get<ApiResponse<CategorySummary[]>>('/api/reports/category-summary');
    return res.data.data;
  },
  getMonthlySummary: async (): Promise<MonthlySummary[]> => {
    const res = await api.get<ApiResponse<MonthlySummary[]>>('/api/reports/monthly-summary');
    return res.data.data;
  },
  getBudgetReconciliation: async (month?: number, year?: number): Promise<BudgetReconciliation[]> => {
    const res = await api.get<ApiResponse<BudgetReconciliation[]>>('/api/reports/budget-reconciliation', {
      params: { month, year },
    });
    return res.data.data;
  },
};

export default api;
