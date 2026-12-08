// jsdom implements <dialog>'s `open` attribute reflection but not the
// showModal()/close() methods yet — polyfill them so DOMManager's real
// calls to modal.showModal()/modal.close() work under test.
if (typeof HTMLDialogElement !== 'undefined') {
  if (!HTMLDialogElement.prototype.showModal) {
    HTMLDialogElement.prototype.showModal = function showModal() {
      this.setAttribute('open', '');
    };
  }
  if (!HTMLDialogElement.prototype.close) {
    HTMLDialogElement.prototype.close = function close() {
      this.removeAttribute('open');
      this.dispatchEvent(new Event('close'));
    };
  }
}

// Node 25+ ships an experimental global `localStorage` that is undefined unless
// --localstorage-file is set, and it shadows jsdom's implementation. Point the
// global back at jsdom's own storage so tests get a real Storage on every Node version.
const jsdomStorage = globalThis.jsdom?.window?.localStorage;
if (jsdomStorage && globalThis.localStorage !== jsdomStorage) {
  Object.defineProperty(globalThis, 'localStorage', {
    configurable: true,
    value: jsdomStorage,
  });
}
