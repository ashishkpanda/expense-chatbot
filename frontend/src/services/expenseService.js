import apiClient from './apiClient';

const expenseService = {
  getExpenses: async (filters = {}) => {
    const params = new URLSearchParams();
    if (filters.startDate) params.append('startDate', filters.startDate);
    if (filters.endDate) params.append('endDate', filters.endDate);
    if (filters.categoryId) params.append('categoryId', filters.categoryId);
    
    return apiClient.get(`/expenses?${params.toString()}`);
  },
  
  createExpense: async (expenseData) => {
    return apiClient.post('/expenses', expenseData);
  },
  
  addExpense: async (expenseData) => {
    return apiClient.post('/expenses', expenseData);
  },
  
  updateExpense: async (id, expenseData) => {
    return apiClient.put(`/expenses/${id}`, expenseData);
  },
  
  deleteExpense: async (id) => {
    return apiClient.delete(`/expenses/${id}`);
  },
  
  getTotalExpenses: async (startDate, endDate, categoryId = null) => {
    const params = new URLSearchParams({ startDate, endDate });
    if (categoryId) params.append('categoryId', categoryId);
    
    return apiClient.get(`/expenses/total?${params.toString()}`);
  },
};

export default expenseService;
