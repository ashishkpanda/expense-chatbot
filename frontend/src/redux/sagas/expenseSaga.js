import { call, put, takeLatest } from 'redux-saga/effects';
import {
  fetchExpensesRequest,
  fetchExpensesSuccess,
  fetchExpensesFailure,
  createExpenseRequest,
  createExpenseSuccess,
  createExpenseFailure,
} from '../slices/expenseSlice';
import expenseService from '../../services/expenseService';

function* handleFetchExpenses(action) {
  try {
    const response = yield call(expenseService.getExpenses, action.payload);
    yield put(fetchExpensesSuccess(response.data));
  } catch (error) {
    yield put(fetchExpensesFailure(error.message));
  }
}

function* handleCreateExpense(action) {
  try {
    const response = yield call(expenseService.createExpense, action.payload);
    yield put(createExpenseSuccess(response.data));
  } catch (error) {
    yield put(createExpenseFailure(error.message));
  }
}

export default function* expenseSaga() {
  yield takeLatest(fetchExpensesRequest.type, handleFetchExpenses);
  yield takeLatest(createExpenseRequest.type, handleCreateExpense);
}
