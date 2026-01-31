import { call, put, takeLatest, select } from 'redux-saga/effects';
import { 
  sendMessageRequest, 
  sendMessageSuccess, 
  sendMessageFailure,
  addBotMessage 
} from '../slices/chatSlice';
import chatService from '../../services/chatService';

function* handleSendMessage(action) {
  try {
    const { message, sessionId } = action.payload;
    const messages = yield select((state) => state.chat.messages);
    
    const response = yield call(chatService.sendMessage, {
      message,
      sessionId,
      context: messages.slice(-5)
    });
    
    yield put(addBotMessage({
      id: Date.now(),
      text: response.data.reply,
      timestamp: new Date().toISOString(),
      sender: 'bot'
    }));
    
    yield put(sendMessageSuccess(response.data));
  } catch (error) {
    yield put(sendMessageFailure(error.message));
    
    yield put(addBotMessage({
      id: Date.now(),
      text: "Sorry, I'm having trouble processing your request. Please try again.",
      timestamp: new Date().toISOString(),
      sender: 'bot',
      error: true
    }));
  }
}

export default function* chatSaga() {
  yield takeLatest(sendMessageRequest.type, handleSendMessage);
}
