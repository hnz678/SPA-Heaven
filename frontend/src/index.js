import React from 'react';
import { createRoot } from 'react-dom/client';
import { Provider } from 'react-redux';
import { BrowserRouter } from 'react-router-dom';
import App from './App';
import configureStore from './store';
import './css/index.css';

const resizeObserverMessages = new Set([
  'ResizeObserver loop completed with undelivered notifications.',
  'ResizeObserver loop limit exceeded',
]);

function isResizeObserverMessage(message) {
  return resizeObserverMessages.has(message);
}

if (typeof window !== 'undefined' && 'ResizeObserver' in window) {
  const NativeResizeObserver = window.ResizeObserver;
  window.ResizeObserver = class extends NativeResizeObserver {
    constructor(callback) {
      super((entries, observer) => {
        window.requestAnimationFrame(() => callback(entries, observer));
      });
    }
  };
}

window.addEventListener('error', (event) => {
  if (isResizeObserverMessage(event.message)) {
    event.preventDefault();
    event.stopImmediatePropagation();
  }
}, true);

const originalError = window.console.error;
window.console.error = (...args) => {
  if (typeof args[0] === 'string' && isResizeObserverMessage(args[0])) {
    return;
  }
  originalError(...args);
};

const store = configureStore();
const root = createRoot(document.getElementById('root'));

root.render(
  <Provider store={store}>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </Provider>
);
