import React, { useEffect, useState } from 'react';
import { budgetApi, categoryApi, reportApi } from '../api/api';
import { Budget, Category, BudgetReconciliation } from '../types';
import Modal from '../components/Modal';
import { useNotifications } from '../context/NotificationContext';
import { Plus, CheckCircle2, AlertCircle, AlertTriangle, Edit, Trash2 } from 'lucide-react';

export const Budgets: React.FC = () => {
  const { notify } = useNotifications();
  const [reconciliations, setReconciliations] = useState<BudgetReconciliation[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [budgets, setBudgets] = useState<Budget[]>([]);
  const [loading, setLoading] = useState<boolean>(true);

  // Month & Year Filter
  const now = new Date();
  const [month, setMonth] = useState<number>(now.getMonth() + 1);
  const [year, setYear] = useState<number>(now.getFullYear());

  // Modal
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [editingBudget, setEditingBudget] = useState<Budget | null>(null);
  const [categoryId, setCategoryId] = useState<string>('');
  const [budgetAmount, setBudgetAmount] = useState<string>('');
  const [error, setError] = useState<string>('');

  useEffect(() => {
    fetchCategories();
  }, []);

  useEffect(() => {
    fetchBudgetsData();
  }, [month, year]);

  const fetchCategories = async () => {
    try {
      const data = await categoryApi.getAll();
      setCategories(data);
      if (data.length > 0) setCategoryId(data[0].id.toString());
    } catch (err) {
      console.error(err);
      notify('Unable to load categories.', 'error');
    }
  };

  const fetchBudgetsData = async () => {
    setLoading(true);
    try {
      const reconData = await reportApi.getBudgetReconciliation(month, year);
      setReconciliations(reconData);

      const rawBudgets = await budgetApi.getAll({ month, year });
      setBudgets(rawBudgets);
    } catch (err) {
      console.error(err);
      notify('Unable to load budget reconciliation.', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleOpenAddModal = () => {
    setEditingBudget(null);
    setBudgetAmount('');
    setError('');
    setIsModalOpen(true);
  };

  const handleOpenEditModal = (budget: Budget) => {
    setEditingBudget(budget);
    setCategoryId(budget.categoryId.toString());
    setBudgetAmount(budget.budgetAmount.toString());
    setError('');
    setIsModalOpen(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');

    if (!budgetAmount || parseFloat(budgetAmount) <= 0) {
      setError('Budget amount must be greater than zero');
      return;
    }

    const payload = {
      categoryId: parseInt(categoryId),
      budgetAmount: parseFloat(budgetAmount),
      month,
      year,
    };

    try {
      if (editingBudget) {
        await budgetApi.update(editingBudget.id, payload);
      } else {
        await budgetApi.create(payload);
      }
      setIsModalOpen(false);
      notify(editingBudget ? 'Budget updated successfully.' : 'Budget created successfully.', 'success');
      fetchBudgetsData();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to save budget entry');
    }
  };

  const handleDelete = async (id: number) => {
    if (window.confirm('Delete this budget entry?')) {
      try {
        await budgetApi.delete(id);
        notify('Budget deleted successfully.', 'success');
        fetchBudgetsData();
      } catch (err) {
        notify('Failed to delete budget.', 'error');
      }
    }
  };

  const formatCurrency = (val: number) =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(val);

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
      <div className="card" style={{ marginBottom: '24px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '16px' }}>
          <div>
            <h3 style={{ fontSize: '18px', fontWeight: 600 }}>Category Budget Management</h3>
            <p style={{ color: 'var(--text-secondary)', fontSize: '13px', marginTop: '2px' }}>
              Set monthly spending limits and reconcile against real-time actuals
            </p>
          </div>

          <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
            <select className="form-select" value={month} onChange={(e) => setMonth(parseInt(e.target.value))}>
              {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                <option key={m} value={m}>
                  {new Date(2026, m - 1, 1).toLocaleString('default', { month: 'long' })}
                </option>
              ))}
            </select>

            <select className="form-select" value={year} onChange={(e) => setYear(parseInt(e.target.value))}>
              <option value={2025}>2025</option>
              <option value={2026}>2026</option>
              <option value={2027}>2027</option>
            </select>

            <button className="btn btn-primary" onClick={handleOpenAddModal}>
              <Plus size={16} />
              <span>Set Budget</span>
            </button>
          </div>
        </div>
      </div>

      {/* Budget Reconciliation Table */}
      <div className="card">
        <div className="table-container">
          <table className="custom-table">
            <thead>
              <tr>
                <th>Category</th>
                <th>Monthly Budget</th>
                <th>Actual Spending</th>
                <th>Variance (Remaining)</th>
                <th>Utilization Progress</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={7} style={{ textAlign: 'center', padding: '24px' }}>
                    Reconciling budgets...
                  </td>
                </tr>
              ) : reconciliations.length > 0 ? (
                reconciliations.map((item, idx) => {
                  const matchedBudget = budgets.find((b) => b.categoryId === item.categoryId);
                  return (
                    <tr key={idx}>
                      <td style={{ fontWeight: 600 }}>{item.category}</td>
                      <td>{formatCurrency(item.budget)}</td>
                      <td>{formatCurrency(item.actual)}</td>
                      <td style={{ color: item.variance < 0 ? 'var(--danger)' : 'var(--success)', fontWeight: 700 }}>
                        {formatCurrency(item.variance)}
                      </td>
                      <td style={{ width: '200px' }}>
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
                      <td style={{ textAlign: 'right' }}>
                        {matchedBudget && (
                          <>
                            <button
                              onClick={() => handleOpenEditModal(matchedBudget)}
                              style={{ background: 'none', border: 'none', cursor: 'pointer', marginRight: '12px', color: 'var(--primary)' }}
                            >
                              <Edit size={16} />
                            </button>
                            <button
                              onClick={() => handleDelete(matchedBudget.id)}
                              style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--danger)' }}
                            >
                              <Trash2 size={16} />
                            </button>
                          </>
                        )}
                      </td>
                    </tr>
                  );
                })
              ) : (
                <tr>
                  <td colSpan={7} style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '24px' }}>
                    No budget allocations defined for {month}/{year}.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingBudget ? 'Update Budget Allocation' : 'Set Category Budget'}
      >
        {error && <div className="alert-box alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Category</label>
            <select
              className="form-select"
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              disabled={!!editingBudget}
            >
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Monthly Budget Amount (₹)</label>
            <input
              type="number"
              step="0.01"
              className="form-input"
              value={budgetAmount}
              onChange={(e) => setBudgetAmount(e.target.value)}
              required
              placeholder="e.g. 10000.00"
            />
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <div className="form-group">
              <label className="form-label">Month</label>
              <input type="number" className="form-input" value={month} disabled />
            </div>

            <div className="form-group">
              <label className="form-label">Year</label>
              <input type="number" className="form-input" value={year} disabled />
            </div>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '20px' }}>
            <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              {editingBudget ? 'Update Budget' : 'Save Budget'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default Budgets;
