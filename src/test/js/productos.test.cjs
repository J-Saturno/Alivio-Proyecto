const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const test = require('node:test');

function fakeElement() {
  const listeners = new Map();
  return {
    children: [],
    dataset: {},
    disabled: false,
    hidden: false,
    value: '',
    addEventListener(name, callback) {
      listeners.set(name, callback);
    },
    fire(name, event = {}) {
      return listeners.get(name)?.(event);
    },
    removeEventListener(name) {
      listeners.delete(name);
    },
    replaceChildren(...children) {
      this.children = children;
    },
    append(...children) {
      this.children.push(...children);
    },
    setAttribute() {},
    removeAttribute() {},
    querySelector() {
      return null;
    },
    querySelectorAll() {
      return [];
    },
    reset() {},
  };
}

test('checkout success clears the cart even if a previous save failed', async () => {
  const elements = new Map();
  const byId = (id) => {
    if (!elements.has(id)) elements.set(id, fakeElement());
    return elements.get(id);
  };
  const listeners = new Map();
  const savedCart = JSON.stringify([{
    code: 'ALV-P001',
    name: 'Silla de ruedas estándar',
    price: 450,
    quantity: 1,
  }]);
  const storedItems = new Map([['alivio-productos-carrito', savedCart]]);
  const sessionStorage = {
    getItem: (key) => storedItems.get(key) ?? null,
    setItem() {
      throw new Error('Storage quota exceeded');
    },
    removeItem: (key) => storedItems.delete(key),
  };
  const document = {
    addEventListener: (name, callback) => listeners.set(name, callback),
    getElementById: byId,
    createElement: fakeElement,
    querySelector: () => null,
  };
  const bootstrap = {
    Modal: { getOrCreateInstance: () => ({ hide() {}, show() {} }) },
    Offcanvas: { getOrCreateInstance: () => ({ hide() {}, show() {} }) },
  };
  const fetch = async () => ({
    ok: true,
    status: 201,
    json: async () => ({ codigo: 'COM-0001', mensaje: 'Pedido registrado.' }),
  });

  vm.runInNewContext(
    fs.readFileSync('src/main/resources/static/js/productos.js', 'utf8'),
    { document, sessionStorage, bootstrap, fetch, window: { alivioValidateForm: () => true } },
  );
  listeners.get('DOMContentLoaded')();

  const purchaseModal = byId('purchaseModal');
  purchaseModal.dataset.productCode = 'ALV-P001';
  purchaseModal.dataset.productName = 'Silla de ruedas estándar';
  purchaseModal.dataset.productPrice = '450';
  byId('purchaseQuantity').value = '1';
  byId('addToCartButton').fire('click');
  assert.equal(byId('cartStorageWarning').hidden, false);

  byId('paymentDemo').checked = true;

  await byId('checkoutForm').fire('submit', {
    preventDefault() {},
    currentTarget: byId('checkoutForm'),
  });

  assert.equal(storedItems.has('alivio-productos-carrito'), false);
  assert.equal(byId('cartCount').textContent, '0');
  assert.equal(byId('cartItems').children.length, 0);
  assert.equal(byId('cartEmpty').hidden, false);
  assert.equal(byId('checkoutButton').disabled, true);
  byId('checkoutModal').fire('hidden.bs.modal');
  assert.match(byId('purchaseSuccessMessage').textContent, /demostración/i);
  assert.match(byId('purchaseSuccessMessage').textContent, /no se realizó ningún cobro/i);
});
