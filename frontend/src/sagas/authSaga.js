import { call, put, takeLatest } from 'redux-saga/effects';
import { api } from '../api/client';
import { API_FAILURE, LOAD_BOOTSTRAP_REQUEST, LOGIN_REQUEST, LOGIN_SUCCESS, REGISTER_FAILURE, REGISTER_REQUEST, REGISTER_SUCCESS } from '../actions';

function persistSession(data) {
  localStorage.setItem('token', data.token);
  localStorage.setItem('userId', data.userId);
  localStorage.setItem('role', data.role);
  localStorage.setItem('fullName', data.fullName);
}

function* loginSaga(action) {
  try {
    const response = yield call(api.login, action.payload);
    persistSession(response);
    yield put({ type: LOGIN_SUCCESS, payload: response });
    yield put({ type: LOAD_BOOTSTRAP_REQUEST });
  } catch (error) {
    yield put({ type: API_FAILURE, error: error.message });
    yield put({ type: 'LOGIN_FAILURE', error: error.message });
  }
}

function* registerSaga(action) {
  try {
    yield call(api.register, action.payload);
    yield put({ type: REGISTER_SUCCESS });
  } catch (error) {
    yield put({ type: REGISTER_FAILURE, error: error.message });
  }
}

export default function* authSaga() {
  yield takeLatest(LOGIN_REQUEST, loginSaga);
  yield takeLatest(REGISTER_REQUEST, registerSaga);
}
