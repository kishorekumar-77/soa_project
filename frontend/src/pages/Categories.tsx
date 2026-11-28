import React, { useEffect, useState } from 'react';
import { categoryApi } from '../api/api';
import { Category } from '../types';
import Modal from '../components/Modal';
import { useNotifications } from '../context/NotificationContext';
import { Plus, Tag, Edit, Trash2 } from 'lucide-react';

export const Categories: React.FC = () => {
  const { notify } = useNotifications();
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [isModalOpen, setIsModalOpen] = useState<boolean>(false);
  const [editingCategory, setEditingCategory] = useState<Category | null>(null);

  // Form
  const [name, setName] = useState<string>('');
  const [description, setDescription] = useState<string>('');
  const [color, setColor] = useState<string>('#3B82F6');
  const [active, setActive] = useState<boolean>(true);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    fetchCategories();
  }, []);

  const fetchCategories = async () => {
    setLoading(true);
    try {
      const data = await categoryApi.getAll();
      setCategories(data);
    } catch (err) {
      console.error(err);
      notify('Unable to load categories.', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleOpenAddModal = () => {
    setEditingCategory(null);
    setName('');
    setDescription('');
    setColor('#3B82F6');
    setActive(true);
    setError('');
    setIsModalOpen(true);
  };

  const handleOpenEditModal = (cat: Category) => {
    setEditingCategory(cat);
    setName(cat.name);
    setDescription(cat.description || '');
    setColor(cat.color || '#3B82F6');
    setActive(cat.active);
    setError('');
    setIsModalOpen(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');

    if (!name.trim()) {
      setError('Category name is required');
      return;
    }

    const payload = { name, description, color, active };

    try {
      if (editingCategory) {
        await categoryApi.update(editingCategory.id, payload);
      } else {
        await categoryApi.create(payload);
      }
      setIsModalOpen(false);
      notify(editingCategory ? 'Category updated successfully.' : 'Category created successfully.', 'success');
      fetchCategories();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to save category');
    }
  };

  const handleDelete = async (id: number) => {
    if (window.confirm('Deactivate this category? Existing expenses will keep their category history.')) {
      try {
        await categoryApi.delete(id);
        notify('Category deactivated successfully.', 'success');
        fetchCategories();
      } catch (err: any) {
        notify(err.response?.data?.message || 'Failed to delete category.', 'error');
      }
    }
  };

  return (
    <div>
      <div className="card" style={{ marginBottom: '24px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h3 style={{ fontSize: '18px', fontWeight: 600 }}>Expense Category Taxonomy</h3>
            <p style={{ color: 'var(--text-secondary)', fontSize: '13px', marginTop: '2px' }}>
              Managed expense categories used across all services
            </p>
          </div>
          <button className="btn btn-primary" onClick={handleOpenAddModal}>
            <Plus size={16} />
            <span>Create Category</span>
          </button>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '20px' }}>
        {loading ? (
          <div>Loading categories...</div>
        ) : (
          categories.map((cat) => (
            <div className="card" key={cat.id} style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <div
                      style={{
                        width: '14px',
                        height: '14px',
                        borderRadius: '50%',
                        backgroundColor: cat.color || '#3b82f6',
                      }}
                    ></div>
                    <h4 style={{ fontSize: '16px', fontWeight: 600 }}>{cat.name}</h4>
                  </div>
                  <span
                    className={`badge ${cat.active ? 'badge-under' : 'badge-over'}`}
                    style={{ fontSize: '11px' }}
                  >
                    {cat.active ? 'Active' : 'Disabled'}
                  </span>
                </div>
                <p style={{ color: 'var(--text-secondary)', fontSize: '13px', lineHeight: 1.4 }}>
                  {cat.description || 'No description provided.'}
                </p>
              </div>

              <div
                style={{
                  display: 'flex',
                  justifyContent: 'flex-end',
                  gap: '8px',
                  marginTop: '20px',
                  paddingTop: '12px',
                  borderTop: '1px solid var(--border-color)',
                }}
              >
                <button
                  onClick={() => handleOpenEditModal(cat)}
                  style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--primary)' }}
                >
                  <Edit size={16} />
                </button>
                <button
                  onClick={() => handleDelete(cat.id)}
                  style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--danger)' }}
                >
                  <Trash2 size={16} />
                </button>
              </div>
            </div>
          ))
        )}
      </div>

      {/* Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingCategory ? 'Edit Category' : 'Create New Category'}
      >
        {error && <div className="alert-box alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Category Name</label>
            <input
              type="text"
              className="form-input"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
              placeholder="e.g. Travel & Hospitality"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Description</label>
            <textarea
              className="form-textarea"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Brief description of spending scope"
              rows={3}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Badge Color</label>
            <input
              type="color"
              className="form-input"
              style={{ height: '40px', padding: '2px' }}
              value={color}
              onChange={(e) => setColor(e.target.value)}
            />
          </div>

          <div className="form-group" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
            <input
              type="checkbox"
              id="cat-active"
              checked={active}
              onChange={(e) => setActive(e.target.checked)}
            />
            <label htmlFor="cat-active" className="form-label" style={{ marginBottom: 0 }}>
              Active Category
            </label>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '20px' }}>
            <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              {editingCategory ? 'Update' : 'Create'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default Categories;
