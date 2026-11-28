import React, { useEffect, useState } from 'react';
import { reportApi, withServiceRetry } from '../api/api';
import type { ExpenseSummary, CategorySummary, MonthlySummary } from '../types';
import {
  ResponsiveContainer,
  Tooltip,
  PieChart,
  Pie,
  Cell,
  LineChart,
  Line,
  XAxis,
  YAxis,
} from 'recharts';

export const Reports: React.FC = () => {
  const [summary, setSummary] = useState<ExpenseSummary | null>(null);
  const [categories, setCategories] = useState<CategorySummary[]>([]);
  const [monthly, setMonthly] = useState<MonthlySummary[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    fetchReportData();
  }, []);

  const fetchReportData = async () => {
    setLoading(true);
    setError('');
    try {
      const [sumRes, catRes, monthRes] = await Promise.all([
        withServiceRetry(() => reportApi.getSummary()),
        withServiceRetry(() => reportApi.getCategorySummary()),
        withServiceRetry(() => reportApi.getMonthlySummary()),
      ]);
      setSummary(sumRes);
      setCategories(catRes);
      setMonthly(monthRes);
    } catch (err) {
      console.error('Failed to load reports', err);
      setError('Reports are temporarily unavailable while the services finish starting.');
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = (val?: number) =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(val || 0);

  if (loading) {
    return <div style={{ padding: '24px' }}>Loading Financial Analytics. Connecting to report services...</div>;
  }

  if (error) {
    return (
      <div className="alert-box alert-error">
        <strong>Reports unavailable:</strong> {error}
        <button className="btn btn-secondary btn-sm" onClick={fetchReportData} style={{ marginTop: '12px' }}>
          Retry Reports
        </button>
      </div>
    );
  }

  return (
    <div>
      {/* Report Summary Cards */}
      <div className="grid-4">
        <div className="kpi-card">
          <span className="kpi-label">Total Expense Volume</span>
          <div className="kpi-value">{formatCurrency(summary?.totalAmount)}</div>
          <div className="kpi-subtext">Across {summary?.totalExpenses || 0} recorded entries</div>
        </div>

        <div className="kpi-card">
          <span className="kpi-label">Average Expense Ticket</span>
          <div className="kpi-value">{formatCurrency(summary?.averageExpense)}</div>
          <div className="kpi-subtext">Calculated mean transaction</div>
        </div>

        <div className="kpi-card">
          <span className="kpi-label">Single Peak Expense</span>
          <div className="kpi-value">{formatCurrency(summary?.highestExpense)}</div>
          <div className="kpi-subtext">Highest single transaction</div>
        </div>

        <div className="kpi-card">
          <span className="kpi-label">Active Categories</span>
          <div className="kpi-value">{categories.length}</div>
          <div className="kpi-subtext">Categories with spending</div>
        </div>
      </div>

      {/* Monthly Trend Chart */}
      <div className="card" style={{ marginBottom: '28px' }}>
        <h3 className="card-title">Monthly Expense Analytics & Spending Trends</h3>
        {monthly.length > 0 ? (
          <div style={{ height: '300px' }}>
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={monthly}>
                <XAxis dataKey="month" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip formatter={(val: any) => formatCurrency(Number(val))} />
                <Line type="monotone" dataKey="amount" name="Monthly Total (₹)" stroke="#2563eb" strokeWidth={3} dot={{ r: 5 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        ) : (
          <div style={{ padding: '30px', textAlign: 'center', color: 'var(--text-muted)' }}>
            No monthly trend data available.
          </div>
        )}
      </div>

      {/* Category Breakdown & Top Spend Analysis */}
      <div className="grid-2">
        <div className="card">
          <h3 className="card-title">Category Spending Distribution</h3>
          {categories.length > 0 ? (
            <div style={{ height: '260px' }}>
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={categories}
                    dataKey="amount"
                    nameKey="category"
                    cx="50%"
                    cy="50%"
                    outerRadius={85}
                  >
                    {categories.map((c, i) => (
                      <Cell key={i} fill={c.color || '#3b82f6'} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(val: any) => formatCurrency(Number(val))} />
                </PieChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <div style={{ padding: '30px', textAlign: 'center', color: 'var(--text-muted)' }}>
              No category distribution data.
            </div>
          )}
        </div>

        <div className="card">
          <h3 className="card-title">Top Expense Categories</h3>
          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Category</th>
                  <th>Amount</th>
                  <th>Share (%)</th>
                </tr>
              </thead>
              <tbody>
                {categories.slice(0, 5).map((cat, idx) => (
                  <tr key={idx}>
                    <td style={{ fontWeight: 600 }}>{cat.category}</td>
                    <td>{formatCurrency(cat.amount)}</td>
                    <td style={{ fontWeight: 700, color: 'var(--primary)' }}>{cat.percentage}%</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Reports;
