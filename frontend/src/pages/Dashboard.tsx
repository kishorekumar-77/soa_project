import React, { useEffect, useState } from 'react';
import { reportApi, withServiceRetry } from '../api/api';
import { DashboardSummary } from '../types';
import {
  DollarSign,
  TrendingUp,
  CreditCard,
  PieChart as PieChartIcon,
  AlertTriangle,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  PieChart,
  Pie,
  Cell,
} from 'recharts';

export const Dashboard: React.FC = () => {
  const [dashboard, setDashboard] = useState<DashboardSummary | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await withServiceRetry(() => reportApi.getDashboard());
      setDashboard(data);
    } catch (err: any) {
      console.error(err);
      setError('Failed to connect to SpendWise Report Service. Ensure Gateway (8080) and Microservices are active.');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div style={{ padding: '24px' }}>Loading Financial Dashboard...</div>;
  }

  if (error) {
    return (
      <div className="alert-box alert-error">
        <strong>Gateway Communication Notice:</strong> {error}
        <button className="btn btn-secondary btn-sm" onClick={fetchDashboardData} style={{ marginTop: '12px' }}>
          Retry Dashboard
        </button>
      </div>
    );
  }

  const formatCurrency = (val?: number) => {
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(val || 0);
  };

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'UNDER_BUDGET':
        return <span className="badge badge-under"><CheckCircle2 size={12} style={{ marginRight: '4px' }} /> Under Budget</span>;
      case 'NEAR_LIMIT':
        return <span className="badge badge-near"><AlertCircle size={12} style={{ marginRight: '4px' }} /> Near Limit</span>;
      case 'OVER_BUDGET':
        return <span className="badge badge-over"><AlertTriangle size={12} style={{ marginRight: '4px' }} /> Over Budget</span>;
      default:
        return <span className="badge">{status}</span>;
    }
  };

  return (
    <div>
      {/* KPI Section */}
      <div className="grid-4">
        <div className="kpi-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="kpi-label">Total Spending</span>
            <DollarSign size={20} color="var(--primary)" />
          </div>
          <div className="kpi-value">{formatCurrency(dashboard?.totalSpending)}</div>
          <div className="kpi-subtext">All-time tracked transactions</div>
        </div>

        <div className="kpi-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="kpi-label">Current Month</span>
            <TrendingUp size={20} color="var(--success)" />
          </div>
          <div className="kpi-value">{formatCurrency(dashboard?.currentMonthSpending)}</div>
          <div className="kpi-subtext">Active month spending</div>
        </div>

        <div className="kpi-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="kpi-label">Average Expense</span>
            <CreditCard size={20} color="var(--warning)" />
          </div>
          <div className="kpi-value">{formatCurrency(dashboard?.averageExpense)}</div>
          <div className="kpi-subtext">Per transaction mean</div>
        </div>

        <div className="kpi-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="kpi-label">Budget Utilization</span>
            <PieChartIcon size={20} color="#8b5cf6" />
          </div>
          <div className="kpi-value">{dashboard?.budgetUtilization}%</div>
          <div className="kpi-subtext">Category budget quota used</div>
        </div>
      </div>

      {/* Charts Section */}
      <div className="grid-2">
        {/* Category Breakdown Donut Chart */}
        <div className="card">
          <h3 className="card-title">Category Spending Breakdown</h3>
          {dashboard?.categorySummary && dashboard.categorySummary.length > 0 ? (
            <div style={{ height: '280px' }}>
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={dashboard.categorySummary}
                    dataKey="amount"
                    nameKey="category"
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={90}
                    paddingAngle={3}
                  >
                    {dashboard.categorySummary.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color || '#3b82f6'} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(value: any) => formatCurrency(Number(value))} />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <div style={{ padding: '40px', textAlign: 'center', color: 'var(--text-muted)' }}>
              No category spending data available.
            </div>
          )}
        </div>

        {/* Budget vs Actual Reconciliation Bar Chart */}
        <div className="card">
          <h3 className="card-title">Budget vs. Actual Reconciliation</h3>
          {dashboard?.budgetReconciliation && dashboard.budgetReconciliation.length > 0 ? (
            <div style={{ height: '280px' }}>
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={dashboard.budgetReconciliation}>
                  <XAxis dataKey="category" tick={{ fontSize: 12 }} />
                  <YAxis tick={{ fontSize: 12 }} />
                  <Tooltip formatter={(value: any) => formatCurrency(Number(value))} />
                  <Legend />
                  <Bar dataKey="budget" name="Category Budget" fill="#cbd5e1" radius={[4, 4, 0, 0]} />
                  <Bar dataKey="actual" name="Actual Spending" fill="#2563eb" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <div style={{ padding: '40px', textAlign: 'center', color: 'var(--text-muted)' }}>
              No budget reconciliation data set for this month.
            </div>
          )}
        </div>
      </div>

      {/* Budget Status Table */}
      <div className="card" style={{ marginBottom: '28px' }}>
        <h3 className="card-title">Category Budget Status Alerts</h3>
        <div className="table-container">
          <table className="custom-table">
            <thead>
              <tr>
                <th>Category</th>
                <th>Monthly Budget</th>
                <th>Actual Spending</th>
                <th>Variance (Remaining)</th>
                <th>Utilization</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {dashboard?.budgetReconciliation && dashboard.budgetReconciliation.length > 0 ? (
                dashboard.budgetReconciliation.map((item, idx) => (
                  <tr key={idx}>
                    <td style={{ fontWeight: 600 }}>{item.category}</td>
                    <td>{formatCurrency(item.budget)}</td>
                    <td>{formatCurrency(item.actual)}</td>
                    <td style={{ color: item.variance < 0 ? 'var(--danger)' : 'var(--success)', fontWeight: 600 }}>
                      {formatCurrency(item.variance)}
                    </td>
                    <td style={{ width: '180px' }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                        <div className="progress-bar-bg" style={{ flex: 1 }}>
                          <div
                            className="progress-bar-fill"
                            style={{
                              width: `${Math.min(item.percentageUsed, 100)}%`,
                              backgroundColor:
                                item.percentageUsed > 100
                                  ? 'var(--danger)'
                                  : item.percentageUsed >= 80
                                  ? 'var(--warning)'
                                  : 'var(--success)',
                            }}
                          ></div>
                        </div>
                        <span style={{ fontSize: '12px', fontWeight: 600 }}>{item.percentageUsed}%</span>
                      </div>
                    </td>
                    <td>{getStatusBadge(item.status)}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={6} style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
                    No budget alerts found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Recent Expenses Table */}
      <div className="card">
        <h3 className="card-title">Recent Expense Transactions</h3>
        <div className="table-container">
          <table className="custom-table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Description</th>
                <th>Category</th>
                <th>Payment Method</th>
                <th>Merchant</th>
                <th>Amount</th>
              </tr>
            </thead>
            <tbody>
              {dashboard?.recentExpenses && dashboard.recentExpenses.length > 0 ? (
                dashboard.recentExpenses.map((exp) => (
                  <tr key={exp.id}>
                    <td>{exp.expenseDate}</td>
                    <td style={{ fontWeight: 500 }}>{exp.description}</td>
                    <td>
                      <span
                        style={{
                          padding: '2px 8px',
                          borderRadius: '4px',
                          backgroundColor: exp.categoryColor + '20',
                          color: exp.categoryColor,
                          fontWeight: 600,
                          fontSize: '12px',
                        }}
                      >
                        {exp.categoryName || `Category #${exp.categoryId}`}
                      </span>
                    </td>
                    <td>{exp.paymentMethod}</td>
                    <td>{exp.merchant || '-'}</td>
                    <td style={{ fontWeight: 700 }}>{formatCurrency(exp.amount)}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={6} style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
                    No recent expense entries.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
