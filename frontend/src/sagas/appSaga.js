import { all, call, put, select, takeLatest } from 'redux-saga/effects';
import { api } from '../api/client';
import {
  API_FAILURE,
  CANCEL_RESERVATION_REQUEST,
  CREATE_RESERVATION_REQUEST,
  FETCH_AVAILABILITY_REQUEST,
  LOAD_AVAILABILITY_SUCCESS,
  LOAD_BOOTSTRAP_REQUEST,
  LOAD_REQUESTS_SUCCESS,
  LOAD_RESERVATIONS_SUCCESS,
  LOAD_THERAPIST_SCHEDULE_SUCCESS,
  PAY_RESERVATION_REQUEST,
  REVIEW_REQUEST,
  SUBMIT_BLOCK_REQUEST,
  SUBMIT_REASSIGNMENT_REQUEST,
  UPDATE_RESERVATION_REQUEST,
} from '../actions';

const tokenSelector = (state) => state.auth.token;
const roleSelector = (state) => state.auth.role;

function* bootstrapSaga() {
  try {
    const token = yield select(tokenSelector);
    const role = yield select(roleSelector);
    const reservations = yield call(api.reservations, token);
    yield put({ type: LOAD_RESERVATIONS_SUCCESS, payload: reservations });

    if (role === 'FRONT_COUNTER' || role === 'MANAGER_ADMIN') {
      const requests = yield call(api.reassignments, token);
      yield put({ type: LOAD_REQUESTS_SUCCESS, payload: requests });
    }

    if (role === 'THERAPIST') {
      const schedule = yield call(api.therapistSchedule, token);
      yield put({ type: LOAD_THERAPIST_SCHEDULE_SUCCESS, payload: schedule });
    }
  } catch (error) {
    yield put({ type: API_FAILURE, error: error.message });
  }
}

function* fetchAvailabilitySaga(action) {
  try {
    const token = yield select(tokenSelector);
    const data = yield call(api.availability, token, action.payload);
    yield put({ type: LOAD_AVAILABILITY_SUCCESS, payload: data });
  } catch (error) {
    yield put({ type: API_FAILURE, error: error.message });
  }
}

function* createReservationSaga(action) {
  const token = yield select(tokenSelector);
  yield call(api.createReservation, token, action.payload);
  yield put({ type: LOAD_BOOTSTRAP_REQUEST });
}

function* updateReservationSaga(action) {
  const token = yield select(tokenSelector);
  yield call(api.updateReservation, token, action.id, action.payload);
  yield put({ type: LOAD_BOOTSTRAP_REQUEST });
}

function* cancelReservationSaga(action) {
  const token = yield select(tokenSelector);
  yield call(api.cancelReservation, token, action.id);
  yield put({ type: LOAD_BOOTSTRAP_REQUEST });
}

function* payReservationSaga(action) {
  const token = yield select(tokenSelector);
  yield call(api.pay, token, action.payload);
  yield put({ type: LOAD_BOOTSTRAP_REQUEST });
}

function* submitReassignmentSaga(action) {
  const token = yield select(tokenSelector);
  yield call(api.createReassignment, token, action.payload);
  yield put({ type: LOAD_BOOTSTRAP_REQUEST });
}

function* submitBlockSaga(action) {
  const token = yield select(tokenSelector);
  yield call(api.createBlock, token, action.payload);
  yield put({ type: LOAD_BOOTSTRAP_REQUEST });
}

function* reviewRequestSaga(action) {
  const token = yield select(tokenSelector);
  if (action.kind === 'reassignment') {
    yield call(api.reviewReassignment, token, action.id, action.payload);
  } else {
    yield call(api.reviewBlock, token, action.id, action.payload);
  }
  yield put({ type: LOAD_BOOTSTRAP_REQUEST });
}

export default function* appSaga() {
  yield all([
    takeLatest(LOAD_BOOTSTRAP_REQUEST, bootstrapSaga),
    takeLatest(FETCH_AVAILABILITY_REQUEST, fetchAvailabilitySaga),
    takeLatest(CREATE_RESERVATION_REQUEST, createReservationSaga),
    takeLatest(UPDATE_RESERVATION_REQUEST, updateReservationSaga),
    takeLatest(CANCEL_RESERVATION_REQUEST, cancelReservationSaga),
    takeLatest(PAY_RESERVATION_REQUEST, payReservationSaga),
    takeLatest(SUBMIT_REASSIGNMENT_REQUEST, submitReassignmentSaga),
    takeLatest(SUBMIT_BLOCK_REQUEST, submitBlockSaga),
    takeLatest(REVIEW_REQUEST, reviewRequestSaga),
  ]);
}
