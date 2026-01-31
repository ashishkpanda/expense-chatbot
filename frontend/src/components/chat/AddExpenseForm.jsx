import React, { useState, useEffect } from 'react';
import { useDispatch } from 'react-redux';
import { fetchExpensesRequest } from '../../redux/slices/expenseSlice';
import { addNotification } from '../../redux/slices/notificationSlice';
import expenseService from '../../services/expenseService';
import apiClient from '../../services/apiClient';
import '../../styles/components/chat/AddExpenseForm.css';

const AddExpenseForm = ({ onClose, onSuccess }) => {
  const dispatch = useDispatch();
  const [formData, setFormData] = useState({
    description: '',
    amount: '',
    categoryId: '', // Will be set after fetching categories
    expenseDate: new Date().toISOString().split('T')[0],
    notes: ''
  });
  
  const [categories, setCategories] = useState([]);
  const [loadingCategories, setLoadingCategories] = useState(true);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [budgetWarning, setBudgetWarning] = useState('');
  
  // Fetch categories on component mount
  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await apiClient.get('/categories');
        const cats = response.data || [];
        setCategories(cats);
        // Set default to first category if available
        if (cats.length > 0) {
          setFormData(prev => ({
            ...prev,
            categoryId: cats[0].id
          }));
        }
      } catch (err) {
        console.error('Failed to fetch categories:', err);
        dispatch(addNotification({
          message: 'Failed to load categories',
          type: 'error',
          duration: 3000
        }));
      } finally {
        setLoadingCategories(false);
      }
    };
    
    fetchCategories();
  }, [dispatch]);
  
  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    setError('');
    setBudgetWarning('');
  };
  
  const validateForm = () => {
    if (!formData.description.trim()) {
      setError('Description is required');
      return false;
    }
    if (!formData.amount || parseFloat(formData.amount) <= 0) {
      setError('Amount must be greater than 0');
      return false;
    }
    if (!formData.categoryId) {
      setError('Category is required');
      return false;
    }
    return true;
  };
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateForm()) return;
    
    setLoading(true);
    try {
      const requestData = {
        ...formData,
        categoryId: parseInt(formData.categoryId),
        amount: parseFloat(formData.amount)
      };
      
      await expenseService.addExpense(requestData);
      
      // Refresh expenses list
      dispatch(fetchExpensesRequest());
      
      // Show success notification
      dispatch(addNotification({
        message: `✅ Added! ${formData.description} - $${formData.amount}`,
        type: 'success',
        duration: 4000
      }));
      
      // Show success message in chat
      if (onSuccess) {
        onSuccess(`✅ Added! ${formData.description} - $${formData.amount}`);
      }
      
      // Close form
      onClose();
    } catch (err) {
      const errorMsg = err.response?.data?.message || 'Failed to add expense';
      setError(errorMsg);
      dispatch(addNotification({
        message: errorMsg,
        type: 'error',
        duration: 4000
      }));
    } finally {
      setLoading(false);
    }
  };
  
  return (
    <div className="add-expense-overlay">
      <div className="add-expense-form-container">
        <div className="form-header">
          <h2>➕ Add Expense</h2>
          <button className="btn-close-form" onClick={onClose}>✕</button>
        </div>
        
        <form onSubmit={handleSubmit} className="add-expense-form">
          {error && <div className="form-error">{error}</div>}
          
          <div className="form-group">
            <label htmlFor="description">Description *</label>
            <input
              type="text"
              id="description"
              name="description"
              value={formData.description}
              onChange={handleInputChange}
              placeholder="e.g., Lunch at cafe, Taxi ride"
              required
            />
          </div>
          
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="amount">Amount ($) *</label>
              <input
                type="number"
                id="amount"
                name="amount"
                value={formData.amount}
                onChange={handleInputChange}
                placeholder="0.00"
                min="0"
                step="0.01"
                required
              />
            </div>
            
            <div className="form-group">
              <label htmlFor="categoryId">Category *</label>
              <select
                id="categoryId"
                name="categoryId"
                value={formData.categoryId}
                onChange={handleInputChange}
              >
                {categories.map(cat => (
                  <option key={cat.id} value={cat.id}>
                    {cat.name}
                  </option>
                ))}
              </select>
            </div>
          </div>
          
          <div className="form-group">
            <label htmlFor="expenseDate">Date *</label>
            <input
              type="date"
              id="expenseDate"
              name="expenseDate"
              value={formData.expenseDate}
              onChange={handleInputChange}
              required
            />
          </div>
          
          <div className="form-group">
            <label htmlFor="notes">Notes</label>
            <textarea
              id="notes"
              name="notes"
              value={formData.notes}
              onChange={handleInputChange}
              placeholder="Add any additional notes (optional)"
              rows="2"
            />
          </div>
          
          <div className="form-actions">
            <button
              type="button"
              className="btn-cancel"
              onClick={onClose}
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="btn-submit"
              disabled={loading}
            >
              {loading ? 'Adding...' : 'Add Expense'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default AddExpenseForm;
