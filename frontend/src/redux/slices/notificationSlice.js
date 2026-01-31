import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  notifications: []
};

const notificationSlice = createSlice({
  name: 'notification',
  initialState,
  reducers: {
    addNotification: (state, action) => {
      const { message, type = 'info', duration = 5000 } = action.payload;
      const id = Date.now();
      
      state.notifications.push({
        id,
        message,
        type, // success, error, warning, info
        duration
      });
      
      // Auto-remove after duration
      setTimeout(() => {
        state.notifications = state.notifications.filter(n => n.id !== id);
      }, duration);
    },
    
    removeNotification: (state, action) => {
      state.notifications = state.notifications.filter(
        n => n.id !== action.payload
      );
    },
    
    clearNotifications: (state) => {
      state.notifications = [];
    }
  }
});

export const { addNotification, removeNotification, clearNotifications } = notificationSlice.actions;
export default notificationSlice.reducer;
