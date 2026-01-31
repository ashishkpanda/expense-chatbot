import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  expenses: [],
  loading: false,
  error: null,
  filters: {
    startDate: null,
    endDate: null,
    categoryId: null,
  },
};

const expenseSlice = createSlice({
  name: 'expense',
  initialState,
  reducers: {
    fetchExpensesRequest: (state) => {
      state.loading = true;
      state.error = null;
    },
    
    fetchExpensesSuccess: (state, action) => {
      state.loading = false;
      state.expenses = action.payload;
    },
    
    fetchExpensesFailure: (state, action) => {
      state.loading = false;
      state.error = action.payload;
    },
    
    createExpenseRequest: (state) => {
      state.loading = true;
      state.error = null;
    },
    
    createExpenseSuccess: (state, action) => {
      state.loading = false;
      state.expenses.unshift(action.payload);
    },
    
    createExpenseFailure: (state, action) => {
      state.loading = false;
      state.error = action.payload;
    },
    
    setFilters: (state, action) => {
      state.filters = { ...state.filters, ...action.payload };
    },
  },
});

export const {
  fetchExpensesRequest,
  fetchExpensesSuccess,
  fetchExpensesFailure,
  createExpenseRequest,
  createExpenseSuccess,
  createExpenseFailure,
  setFilters,
} = expenseSlice.actions;

export default expenseSlice.reducer;
