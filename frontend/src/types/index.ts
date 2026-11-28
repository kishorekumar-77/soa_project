export type Role = 'USER' | 'ADMIN';

export interface User {
  id: number;
  username: string;
  email: string;
  fullName: string;
  role: Role;
  createdAt?: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  role: Role;
  expiresIn: number;
}

export type PaymentMethod = 'CASH' | 'CREDIT_CARD' | 'DEBIT_CARD' | 'UPI' | 'BANK_TRANSFER' | 'OTHER';

export interface Category {
  id: number;
  name: string;
  description: string;
  color: string;
  active: boolean;
  createdAt?: string;
}

export interface Budget {
  id: number;
  userId: number;
  categoryId: number;
  categoryName?: string;
  categoryColor?: string;
  budgetAmount: number;
  month: number;
  year: number;
}

export interface Expense {
  id: number;
  userId: number;
  amount: number;
  description: string;
  categoryId: number;
  categoryName?: string;
  categoryColor?: string;
  expenseDate: string;
  paymentMethod: PaymentMethod;
  merchant?: string;
  createdAt?: string;
}

export interface ExpenseSummary {
  totalExpenses: number;
  totalAmount: number;
  averageExpense: number;
  highestExpense: number;
}

export interface CategorySummary {
  category: string;
  categoryId: number;
  color: string;
  amount: number;
  percentage: number;
}

export interface MonthlySummary {
  month: string;
  year: number;
  amount: number;
}

export interface BudgetReconciliation {
  category: string;
  categoryId: number;
  color: string;
  budget: number;
  actual: number;
  variance: number;
  percentageUsed: number;
  status: 'UNDER_BUDGET' | 'NEAR_LIMIT' | 'OVER_BUDGET';
}

export interface DashboardSummary {
  totalSpending: number;
  currentMonthSpending: number;
  averageExpense: number;
  transactionCount: number;
  budgetUtilization: number;
  categorySummary: CategorySummary[];
  monthlySummary: MonthlySummary[];
  budgetReconciliation: BudgetReconciliation[];
  recentExpenses: Expense[];
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
