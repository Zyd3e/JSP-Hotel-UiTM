<style>
  .receipt-picker { display:block; border:2px dashed #c7d2fe; border-radius:16px; padding:20px 12px; background:#f5f7ff; text-align:center; cursor:pointer; }
  .receipt-picker:hover, .receipt-picker.is-dragging { border-color:#6366f1; background:#eef2ff; }
  .receipt-picker:focus-within { outline:2px solid #6366f1; outline-offset:2px; }
  .receipt-picker-icon { display:grid; place-items:center; width:40px; height:40px; border-radius:12px; margin:0 auto 8px; background:#e0e7ff; color:#4338ca; }
  .receipt-picker input { display:block; width:100%; margin-top:12px; font-size:12px; color:#475569; cursor:pointer; }
  .receipt-picker input::file-selector-button { border:0; border-radius:8px; padding:8px 12px; margin-right:8px; background:#4338ca; color:white; font-weight:700; cursor:pointer; }
  .receipt-preview { display:flex; align-items:center; gap:10px; border:1px solid #e2e8f0; border-radius:12px; padding:10px; margin-top:10px; }
  .receipt-preview[hidden] { display:none; }
  .receipt-preview img { width:48px; height:48px; object-fit:cover; border-radius:8px; }
</style>
<div id="payment-modal" class="fixed inset-0 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4 z-50" role="dialog" aria-modal="true" aria-labelledby="payment-modal-title" hidden>
  <div class="bg-white rounded-2xl p-6 max-w-md w-full border border-slate-200 shadow-xl space-y-4" style="max-height:90vh;overflow-y:auto">
    <div class="flex justify-between items-center pb-2 border-b border-slate-100">
      <h3 id="payment-modal-title" class="text-md font-sans font-bold text-slate-900">Pay Invoice</h3>
      <button type="button" data-action="close-payment" class="p-1 text-slate-400" aria-label="Close">&times;</button>
    </div>
    <form id="payment-form" data-action="submit-payment" class="space-y-4">
      <div id="payment-hold-counter" class="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-800 text-xs font-semibold flex items-center justify-between"><span>Payment Counter</span><span id="hold-time-left"></span></div>
      <div class="p-4 bg-slate-50 rounded-xl space-y-2 border border-slate-200">
        <span class="block text-xs font-bold text-slate-500 uppercase">Invoice <span id="payment-invoice-id"></span></span>
        <div id="payment-item-name" class="text-sm font-bold text-slate-800"></div>
        <div class="text-xs text-slate-500 flex justify-between"><span>Booking <span id="payment-booking-id"></span></span><span id="payment-amount" class="font-bold text-indigo-600"></span></div>
        <a id="payment-invoice-download" class="text-xs font-bold text-indigo-600" download>Download Invoice</a>
      </div>
      <div class="text-center space-y-2">
        <p class="text-sm font-bold text-slate-800">DuitNow QR</p>
        <img src="assets/images/payment-qr-code.png" alt="Hotel payment QR for Zaid Zafar Bin Samuri" style="display:block;width:100%;max-width:230px;margin:0 auto">
        <p class="text-xs font-bold text-slate-700">Zaid Zafar Bin Samuri</p>
        <p class="text-xs text-slate-500">Scan using your banking app or eWallet. Pay the invoice amount, then upload your receipt.</p>
      </div>
      <input type="hidden" name="bookID" id="payment-bookID">
      <input type="hidden" name="paymentMethod" value="DuitNow QR">
      <div>
        <p class="block text-xs font-bold text-slate-700 mb-2">Payment Receipt</p>
        <div id="payment-receipt-picker" class="receipt-picker">
          <label for="payment-receipt">
          <span class="receipt-picker-icon" aria-hidden="true"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M12 16V4m-5 5 5-5 5 5M4 16v4h16v-4" stroke-linecap="round" stroke-linejoin="round"/></svg></span>
          <span class="block text-sm font-bold text-indigo-700">Choose a receipt</span>
          <span class="block text-xs text-slate-500 mt-1">or drag and drop here</span>
          <span class="block text-xs text-slate-500 mt-1">PNG or JPEG, up to 3 MB</span>
          </label>
          <input id="payment-receipt" name="receiptFile" type="file" accept="image/png,image/jpeg">
        </div>
        <div id="payment-receipt-preview" class="receipt-preview" hidden>
          <img id="payment-receipt-thumbnail" alt="Receipt preview">
          <div style="flex:1;min-width:0"><p id="payment-receipt-name" class="text-xs font-bold text-slate-700" style="overflow-wrap:anywhere"></p><p id="payment-receipt-size" class="text-xs text-slate-500"></p></div>
          <button type="button" id="payment-receipt-remove" class="text-xs font-bold text-rose-700">Remove</button>
        </div>
        <p id="payment-form-error" role="alert" class="text-xs font-semibold text-red-700 mt-2" hidden></p>
      </div>
      <button type="submit" class="w-full py-2.5 bg-emerald-600 text-white rounded-xl text-xs font-bold">Submit Payment</button>
    </form>
  </div>
</div>
