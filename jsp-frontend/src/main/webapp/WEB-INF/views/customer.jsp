<section id="screen-customer" data-screen-view="customer" hidden>
<div class="min-h-screen bg-white flex flex-col font-sans antialiased text-slate-800" id="customer-page">
  <header class="bg-white border-b border-slate-200 px-8 py-4 flex flex-col md:flex-row justify-between items-center shrink-0 shadow-xs z-30 sticky top-0">
    <div class="flex items-center gap-3">
      <div class="w-[1px] h-6 bg-slate-200"></div>
      <span class="text-md font-sans font-bold tracking-tight text-slate-500">Hotel UiTM</span>
    </div>
    <nav class="flex items-center gap-8 my-4 md:my-0" aria-label="Customer navigation">
      <button id="nav-book" type="button" data-tab="book" data-action="switch-tab" class="text-sm font-semibold transition-colors duration-155 py-1.5 cursor-pointer text-slate-900 border-b-2 border-indigo-600 font-bold">Home</button>
      <button id="nav-status" type="button" data-tab="status" data-action="switch-tab" class="text-sm font-semibold transition-colors duration-155 py-1.5 cursor-pointer text-slate-500 hover:text-slate-950">Active Booking</button>
      <button id="nav-history" type="button" data-tab="history" data-action="switch-tab" class="text-sm font-semibold transition-colors duration-155 py-1.5 cursor-pointer text-slate-500 hover:text-slate-950">History</button>
      <button id="nav-profile" type="button" data-tab="profile" data-action="switch-tab" class="text-sm font-semibold transition-colors duration-155 py-1.5 cursor-pointer text-slate-500 hover:text-slate-950">Profile</button>
      <button id="nav-feedback" type="button" data-tab="feedback" data-action="switch-tab" class="text-sm font-semibold transition-colors duration-155 py-1.5 cursor-pointer text-slate-500 hover:text-slate-950">Submit Feedback</button>
    </nav>
    <div class="flex items-center gap-4">
      <div class="flex items-center gap-2">
        <span class="text-sm font-semibold text-slate-700" id="customer-name">User Name</span>
        <div class="w-8 h-8 rounded-full overflow-hidden bg-pink-100 border border-pink-200 flex items-center justify-center" aria-hidden="true">
          <svg class="w-full h-full text-pink-400" viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="16" cy="16" r="16" fill="#FBCFE8"></circle>
            <path d="M7 16C7 10 11 8 16 8C21 8 25 10 25 16C25 18 24 20 24 20C24 20 22 17 16 17C10 17 8 20 8 20C8 20 7 18 7 16Z" fill="#78350F"></path>
            <circle cx="16" cy="15" r="5" fill="#FDBA74"></circle>
            <path d="M12 11C14 11 15 12 16 13C17 12 18 11 20 11C21 11 23 12 23 14C23 14 16 15 12 14C12 12 12 11 12 11Z" fill="#78350F"></path>
            <circle cx="14.5" cy="15" r="0.5" fill="#000000"></circle>
            <circle cx="17.5" cy="15" r="0.5" fill="#000000"></circle>
            <path d="M9 25C9 21 11 20 16 20C21 20 23 21 23 25" fill="#F43F5E"></path>
          </svg>
        </div>
      </div>
      <button id="sign-out-button" type="button" data-action="logout" title="Sign Out" class="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition cursor-pointer" aria-label="Sign Out">Sign Out</button>
    </div>
  </header>

  <main class="flex-1 overflow-y-auto px-8 py-8 bg-slate-50/50">
    <div id="customer-success" class="max-w-7xl mx-auto mb-6 p-4 bg-emerald-50 border-l-4 border-emerald-500 rounded-xl text-emerald-800 text-sm font-semibold shadow-xs" role="status" hidden></div>
    <div id="customer-error" class="max-w-7xl mx-auto mb-6 p-4 bg-red-50 border-l-4 border-red-500 rounded-xl text-red-800 text-sm font-semibold shadow-xs" role="alert" hidden></div>
    <div class="max-w-7xl mx-auto">

      <section id="customer-tab-book" data-view="book" class="space-y-6">
        <h2 class="text-2xl font-sans font-bold text-slate-900 tracking-tight">Welcome back <span data-bind="custName">User Name</span>.</h2>
        <form id="booking-form" data-action="search-availability" class="bg-[#EFEFEF] rounded-2xl p-5 shadow-xs border border-slate-200/50 space-y-4">
          <div class="flex flex-col md:flex-row items-center gap-6">
            <div class="p-2 text-slate-800 hidden md:block" aria-hidden="true">⌕</div>
            <div class="w-[1px] h-8 bg-slate-300 hidden md:block"></div>
            <div class="flex-1 w-full space-y-1">
              <label for="booking-type" class="block text-[10px] font-bold text-slate-500 uppercase tracking-wider">Booking Type</label>
              <select id="booking-type" name="roomType" class="w-full bg-transparent text-slate-900 font-extrabold text-sm pr-8 py-1 focus:outline-none cursor-pointer appearance-none">
                <option value="Super Real Twins" data-booking-type="room">Super Real Twin</option>
                <option value="Super Real King" data-booking-type="room">Super Real King</option>
                <option value="Suite" data-booking-type="room">Suite</option>
                <option value="Family Room" data-booking-type="room">Family Room</option>
                <option value="Event Halls" data-booking-type="hall">Event Halls</option>
              </select>
            </div>
            <div class="w-[1px] h-8 bg-slate-300 hidden md:block"></div>
            <div class="flex-1 w-full space-y-1">
              <label for="bookDate" class="block text-[10px] font-bold text-slate-500 uppercase tracking-wider">Check-in/out</label>
              <div class="flex items-center gap-2">
                <input id="bookDate" name="bookDate" type="date" class="w-full bg-transparent text-slate-900 font-extrabold text-sm py-1">
                <input id="checkOutDate" name="checkOutDate" type="date" class="w-full bg-transparent text-slate-900 font-extrabold text-sm py-1">
              </div>
            </div>
            <div class="w-[1px] h-8 bg-slate-300 hidden md:block" data-room-only></div>
            <div class="flex-1 w-full space-y-1" data-room-only>
              <label for="numGuests" class="block text-[10px] font-bold text-slate-500 uppercase tracking-wider">No. of Guest</label>
              <select id="numGuests" name="numGuests" class="w-full bg-transparent text-slate-900 font-extrabold text-sm pr-8 py-1 focus:outline-none cursor-pointer appearance-none">
                <option value="1">1 Guest</option><option value="2">2 Guests</option><option value="3">3 Guests</option><option value="4">4 Guests</option><option value="5">5 Guests</option>
              </select>
            </div>
            <button id="search-availability-button" type="submit" data-action="search-availability" class="w-full md:w-auto px-8 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-xl transition shadow-xs cursor-pointer whitespace-nowrap text-sm font-sans">Search</button>
          </div>
          <div id="hall-booking-fields" class="pt-3 border-t border-slate-300/40 grid grid-cols-1 md:grid-cols-3 gap-6" data-hall-only>
            <div class="space-y-1">
              <label for="checkInTime" class="block text-[10px] font-bold text-slate-500 uppercase tracking-wider">Check-in Time</label>
              <input id="checkInTime" name="checkInTime" type="time" value="08:00" class="w-full bg-transparent text-slate-900 font-extrabold text-sm py-1 border-b border-slate-300 focus:outline-none focus:border-indigo-500">
            </div>
            <div class="space-y-1">
              <label for="checkOutTime" class="block text-[10px] font-bold text-slate-500 uppercase tracking-wider">Check-out Time</label>
              <input id="checkOutTime" name="checkOutTime" type="time" value="17:00" class="w-full bg-transparent text-slate-900 font-extrabold text-sm py-1 border-b border-slate-300 focus:outline-none focus:border-indigo-500">
            </div>
            <div class="space-y-1">
              <label for="eventType" class="block text-[10px] font-bold text-slate-500 uppercase tracking-wider">Event Type</label>
              <select id="eventType" name="eventType" class="w-full bg-transparent text-slate-900 font-extrabold text-sm py-1 border-b border-slate-300 focus:outline-none cursor-pointer appearance-none">
                <option value="Seminar">Seminar / Lecture</option><option value="Wedding">Wedding Banquet</option><option value="Meeting">Executive Meeting</option><option value="Dinner">Grand Annual Dinner</option><option value="Exhibition">Exhibition Space</option>
              </select>
            </div>
          </div>
          <input type="hidden" name="type" id="availability-type" value="room">
          <input type="hidden" name="bookType" id="bookType" value="room">
          <input type="hidden" name="custID" data-bind="custID">
          <input type="hidden" name="itemId" id="booking-item-id">
          <input type="hidden" name="itemName" id="booking-item-name">
          <input type="hidden" name="rate" id="booking-rate">
        </form>

        <div id="booking-results" class="bg-[#EAEAEA] rounded-3xl p-6 sm:p-8" data-list="available-items">
          <div id="available-items-list" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"></div>
          <div id="booking-empty-state" class="p-16 text-center text-slate-500 bg-white rounded-2xl border border-slate-200" hidden>
            <div class="w-12 h-12 text-slate-300 mx-auto mb-3" aria-hidden="true">⌂</div>
            <p class="text-sm font-semibold">No active assets matching your query criteria.</p>
            <p class="text-xs text-slate-400 mt-1">Please try modifying your date check-in filters or choosing a different type!</p>
          </div>
          <template id="available-item-template">
            <article class="bg-white rounded-2xl overflow-hidden shadow-xs hover:shadow-md transition duration-150 border border-slate-200 flex flex-col justify-between" data-item-card>
              <div class="w-full h-44 relative overflow-hidden border-b border-slate-100 bg-slate-100"><img data-field="image" alt="" class="w-full h-full object-cover transition duration-200 hover:scale-[1.02]"></div>
              <div class="p-5 flex-1 flex flex-col justify-between space-y-3">
                <div><div class="flex justify-between items-start mb-1.5"><h3 data-field="title" class="font-sans font-extrabold text-slate-900 text-sm tracking-tight leading-snug"></h3><span data-field="item-id" class="font-mono text-[9px] bg-slate-100 text-slate-600 px-1.5 py-0.5 rounded font-bold uppercase shrink-0"></span></div><p data-field="description" class="text-xs text-slate-500 leading-relaxed font-normal"></p></div>
                <div class="pt-2 border-t border-slate-100 space-y-2"><div data-field="availability-error" class="p-2 bg-red-50 border border-red-200 rounded-lg text-red-700 text-[11px] font-semibold leading-normal" hidden>🔴 E1: Selected Room is not available for the chosen date and time.</div><div class="flex justify-between items-end"><div><div class="text-[10px] text-slate-400 font-bold uppercase">Rate</div><span data-field="rate" class="text-sm font-black text-slate-900"></span><span data-field="rate-unit" class="text-[10px] text-slate-400 font-bold"></span><div data-field="total-rate" class="text-[10px] text-indigo-600 font-semibold mt-0.5"></div></div><button type="button" data-action="confirm-booking" class="px-3.5 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white text-[10px] font-bold rounded-lg transition shrink-0 cursor-pointer">Book Now</button></div></div>
              </div>
            </article>
          </template>
        </div>
      </section>

      <section id="customer-tab-status" data-view="status" class="space-y-6" hidden>
        <h2 class="text-2xl font-sans font-bold text-slate-900 tracking-tight flex items-center gap-2"><span class="w-6 h-6 text-indigo-600" aria-hidden="true">▦</span> Active Reservations</h2>
        <div class="bg-white p-6 rounded-2xl border border-slate-200 shadow-xs">
          <h3 class="text-md font-sans font-bold text-slate-800 mb-4">My Bookings Overview</h3>
          <div id="active-bookings-empty" class="p-12 text-center bg-slate-50 rounded-xl text-slate-400 text-sm" hidden>No active and ongoing bookings found. Visit the Home screen to check availability and place a booking stay!</div>
          <div id="active-bookings-list" class="space-y-4" data-list="active-bookings"></div>
          <template id="active-booking-template"><article class="p-4 rounded-xl border border-slate-200 hover:border-slate-300 bg-slate-50/30 transition-all flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4" data-booking-card>
            <div class="space-y-1 flex-1"><div class="flex items-center gap-2"><span data-field="bookID" class="text-xs font-bold text-indigo-600 font-mono"></span><span data-field="itemName" class="text-sm font-bold text-slate-800"></span></div><div class="text-xs text-slate-500 flex flex-wrap gap-x-4 gap-y-1"><span>Date: <strong data-field="dates" class="text-slate-700"></strong></span><span>Rate: <strong data-field="rate" class="text-slate-800"></strong></span></div></div>
            <div class="flex items-center gap-3 shrink-0 self-end sm:self-auto"><span data-field="hold-timer" class="px-2.5 py-1 bg-rose-100 text-rose-700 rounded-lg text-[10px] font-black font-mono animate-pulse" hidden></span><span data-field="status" class="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-bold"></span><button type="button" data-action="view-booking" class="p-1 text-slate-500 hover:text-indigo-600 hover:bg-slate-100 rounded-lg transition" title="View Full Booking Info">View</button><button type="button" data-action="open-payment" class="px-3 py-1 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-xs font-bold transition shadow-xs cursor-pointer">Pay Now</button></div>
          </article></template>
        </div>
      </section>

      <section id="customer-tab-history" data-view="history" class="space-y-8" hidden>
        <h2 class="text-2xl font-sans font-bold text-slate-900 tracking-tight flex items-center gap-2"><span class="w-6 h-6 text-indigo-600" aria-hidden="true">↺</span> Historic &amp; Invoices</h2>
        <div class="bg-white p-6 rounded-2xl border border-slate-200 shadow-xs">
          <h3 class="text-md font-sans font-bold text-slate-800 mb-4">Complete Reservations History</h3>
          <div id="booking-history-loading" class="py-16 text-center flex flex-col items-center justify-center gap-3" hidden><div class="w-8 h-8 border-3 border-indigo-600 border-t-transparent rounded-full animate-spin"></div><p class="text-xs font-semibold text-slate-500 animate-pulse">Loading booking history...</p></div>
          <div id="booking-history-error" class="p-6 bg-red-50 border border-red-200 rounded-2xl text-center space-y-3 my-2" hidden><p class="text-xs font-bold text-red-700 max-w-md mx-auto leading-relaxed"></p><button type="button" data-action="reload-history" class="mt-2 px-4 py-1.5 bg-red-600 hover:bg-red-700 text-white rounded-xl text-xs font-bold transition cursor-pointer">Try Again</button></div>
          <div id="booking-history-empty" class="p-12 text-center text-slate-400 text-xs font-medium" hidden>You have no past booking.</div>
          <div id="booking-history-list" class="overflow-x-auto" data-list="booking-history">
            <table class="w-full text-left text-xs"><thead><tr class="border-b border-slate-200 text-slate-400 uppercase tracking-widest font-bold"><th class="py-3 px-4">Booking ID</th><th class="py-3 px-4">Item Name</th><th class="py-3 px-4">Reservation Dates</th><th class="py-3 px-4">Rate</th><th class="py-3 px-4">Status</th><th class="py-3 px-4">Operation</th></tr></thead><tbody id="booking-history-rows"></tbody></table>
          </div>
          <template id="booking-history-row-template"><tr class="border-b border-slate-50 text-slate-600 hover:bg-slate-50/40"><td data-field="bookID" class="py-3 px-4 font-mono font-bold text-indigo-600"></td><td data-field="itemName" class="py-3 px-4 font-semibold text-slate-800"></td><td data-field="dates" class="py-3 px-4"></td><td data-field="rate" class="py-3 px-4 font-bold text-slate-800"></td><td data-field="status" class="py-3 px-4"></td><td class="py-3 px-4"><button type="button" data-action="view-booking" class="inline-flex items-center gap-1 px-2 py-1 bg-indigo-50 text-indigo-700 font-bold rounded-lg hover:bg-indigo-100 transition cursor-pointer text-[10px]">View</button></td></tr></template>
        </div>
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
          <section class="bg-white p-6 rounded-2xl border border-slate-200 shadow-xs">
            <h3 class="text-md font-sans font-bold text-slate-800 mb-4 flex items-center gap-1.5">Invoice Payment</h3>
            <div id="history-payment-empty" class="p-12 text-center text-slate-400 text-xs" hidden>No invoices payments submitted yet.</div>
            <div id="history-payment-list" class="overflow-x-auto" data-list="history-payments"></div>
          </section>
          <section class="bg-white p-6 rounded-2xl border border-slate-200 shadow-xs">
            <h3 class="text-md font-sans font-bold text-slate-800 mb-4 flex items-center gap-1.5">Generated Billing Invoices</h3>
            <div id="invoice-empty" class="p-12 text-center text-slate-400 text-xs" hidden>No invoices generated yet. Stays are automatically invoiced upon secure checkout.</div>
            <div id="invoice-list" class="overflow-x-auto" data-list="invoices"></div>
          </section>
        </div>
      </section>

      <section id="customer-tab-feedback" data-view="feedback" class="space-y-6" hidden>
        <h2 class="text-2xl font-sans font-bold text-slate-900 tracking-tight flex items-center gap-2"><span class="w-6 h-6 text-indigo-600" aria-hidden="true">✉</span> Give Your Feedback</h2>
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div class="lg:col-span-1 bg-white p-6 rounded-2xl border border-slate-200 shadow-xs self-start">
            <h3 class="text-md font-sans font-bold text-slate-800 mb-4">Post stay evaluation</h3>
            <div id="feedback-ineligible" class="p-4 bg-amber-50 border border-amber-200 rounded-xl text-amber-800 text-xs leading-relaxed" hidden><p class="font-bold mb-1">No past stays available for review</p><p>Only guests with past completed bookings can submit hospitality feedback reviews. Stays can only be reviewed once!</p></div>
            <form id="feedback-form" data-action="submit-feedback" class="space-y-4">
              <input type="hidden" name="custID" data-bind="custID"><input type="hidden" name="guestName" data-bind="custName">
              <div><label for="feedback-booking" class="block text-xs font-bold uppercase text-slate-500 mb-1">Choose booking</label><select id="feedback-booking" name="bookID" required class="w-full px-3.5 py-2.5 border border-slate-200 rounded-xl focus:outline-none text-xs font-semibold"><option value="">-- Select Reservation --</option></select></div>
              <div><label class="block text-xs font-bold uppercase text-slate-500 mb-1">Star Rating</label><div class="flex items-center gap-2" id="feedback-rating"><button type="button" data-action="set-feedback-rating" data-rating="1" class="p-1 transition transform hover:scale-110" aria-label="1 star">☆</button><button type="button" data-action="set-feedback-rating" data-rating="2" class="p-1 transition transform hover:scale-110" aria-label="2 stars">☆</button><button type="button" data-action="set-feedback-rating" data-rating="3" class="p-1 transition transform hover:scale-110" aria-label="3 stars">☆</button><button type="button" data-action="set-feedback-rating" data-rating="4" class="p-1 transition transform hover:scale-110" aria-label="4 stars">☆</button><button type="button" data-action="set-feedback-rating" data-rating="5" class="p-1 transition transform hover:scale-110" aria-label="5 stars">☆</button></div><input type="hidden" name="feedbackRating" value="5"></div>
              <div><label for="feedback-review" class="block text-xs font-bold uppercase text-slate-500 mb-1">Description review</label><textarea id="feedback-review" name="feedbackReview" rows="4" required placeholder="Write about the room's cleanliness, staff services, facilities..." class="w-full px-3.5 py-2.5 border border-slate-200 rounded-xl focus:outline-none text-xs"></textarea></div>
              <button type="submit" data-action="submit-feedback" class="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold uppercase tracking-wider transition shadow-xs cursor-pointer">Post Evaluation</button>
            </form>
          </div>
          <div class="lg:col-span-2 bg-white p-6 rounded-2xl border border-slate-200 shadow-xs">
            <h3 class="text-md font-sans font-bold text-slate-800 mb-4">Others' Feedbacks</h3>
            <div id="feedback-empty" class="p-12 text-center text-slate-400 text-xs" hidden>No active reviews posted yet. Be the first to share!</div>
            <div id="feedback-list" class="space-y-4 max-h-[500px] overflow-y-auto pr-2" data-list="feedbacks"></div>
            <template id="feedback-template"><article class="p-4 bg-slate-50/50 border border-slate-100/60 rounded-xl space-y-2"><div class="flex justify-between items-center text-xs text-slate-400"><div><span data-field="custName" class="font-extrabold text-slate-700"></span><span data-field="bookID" class="ml-2 px-1.5 py-0.5 bg-indigo-50 text-indigo-800 rounded text-[9px] uppercase tracking-wider font-semibold"></span></div><span data-field="feedbackDate" class="text-[10px]"></span></div><p data-field="feedbackReview" class="text-xs text-slate-600 leading-relaxed italic"></p></article></template>
          </div>
        </div>
      </section>

      <section id="customer-tab-profile" data-view="profile" class="space-y-8" hidden>
        <div id="profile-main-view" data-profile-view="main">
          <h2 class="text-2xl font-sans font-bold text-slate-900 tracking-tight flex items-center gap-2"><span class="w-6 h-6 text-indigo-600" aria-hidden="true">♙</span> Account Profile &amp; Settings</h2>
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 mt-6">
            <button type="button" data-action="profile-subview" data-subview="booking_history" class="p-4 bg-indigo-600 hover:bg-indigo-700 text-white rounded-2xl flex items-center justify-between shadow-xs transition duration-150 cursor-pointer text-left"><span><span class="block font-bold text-sm">View Booking History</span><span class="block text-xs text-indigo-100 mt-1">Review complete records of past and active stays</span></span><span class="w-5 h-5 opacity-80" aria-hidden="true">↺</span></button>
            <button type="button" data-action="profile-subview" data-subview="payment_history" class="p-4 bg-emerald-600 hover:bg-emerald-700 text-white rounded-2xl flex items-center justify-between shadow-xs transition duration-150 cursor-pointer text-left"><span><span class="block font-bold text-sm">View Payment History</span><span class="block text-xs text-emerald-100 mt-1">Check verified transactions and statement allocations</span></span><span class="w-5 h-5 opacity-80" aria-hidden="true">▤</span></button>
          </div>
          <div class="bg-white p-6 rounded-2xl border border-slate-200 shadow-xs mt-6">
            <form id="profile-form" data-action="update-profile">
              <div class="flex items-center justify-between mb-6"><h3 class="text-md font-sans font-bold text-slate-800">Account Information</h3><div class="flex items-center gap-2"><button type="button" id="edit-profile-button" data-action="edit-profile" class="px-4 py-1.5 bg-indigo-50 text-indigo-700 hover:bg-indigo-100 rounded-xl text-xs font-semibold transition cursor-pointer">Edit Profile</button><button type="submit" id="save-profile-button" data-action="update-profile" class="px-4 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-semibold transition cursor-pointer disabled:opacity-50" hidden>Save Changes</button><button type="button" id="cancel-profile-button" data-action="cancel-profile-edit" class="px-4 py-1.5 bg-slate-100 hover:bg-slate-200 text-slate-600 rounded-xl text-xs font-semibold transition cursor-pointer" hidden>Cancel</button></div></div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-2"><label for="custName" class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider">Full Name</label><input id="custName" name="custName" type="text" required class="w-full text-sm font-semibold text-slate-800 p-3 bg-white rounded-lg border border-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500" readonly></div>
                <div class="space-y-2"><label for="custEmail" class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider">Email Address</label><input id="custEmail" name="custEmail" type="email" required class="w-full text-sm font-semibold text-slate-800 p-3 bg-white rounded-lg border border-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500" readonly></div>
                <div class="space-y-2"><label for="custPhone" class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider">Phone Number</label><input id="custPhone" name="custPhone" type="text" required class="w-full text-sm font-semibold text-slate-800 p-3 bg-white rounded-lg border border-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500" readonly></div>
                <div class="space-y-2"><span class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider">Customer ID</span><div id="profile-customer-id" class="text-sm font-mono font-bold text-indigo-600 p-3 bg-indigo-50 rounded-lg border border-indigo-200"></div><input type="hidden" name="custID" data-bind="custID"></div>
                <div class="space-y-2"><span class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider">Total Bookings</span><div id="profile-total-bookings" class="text-sm font-semibold text-slate-800 p-3 bg-slate-50 rounded-lg border border-slate-200">0 reservations</div></div>
                <div class="space-y-2"><span class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider">Total Spend</span><div id="profile-total-spend" class="text-sm font-bold text-emerald-700 p-3 bg-emerald-50 rounded-lg border border-emerald-200">RM 0.00</div></div>
              </div>
            </form>
          </div>
        </div>

        <div id="profile-booking-history-view" data-profile-view="booking_history" hidden>
          <button type="button" data-action="profile-subview" data-subview="main" class="inline-flex items-center gap-2 text-sm font-semibold text-slate-600 hover:text-slate-900 transition bg-white border border-slate-200 px-3 py-1.5 rounded-xl shadow-xs cursor-pointer">&larr; Back to Profile</button>
          <div class="bg-white p-6 rounded-2xl border border-slate-200 shadow-xs space-y-4 mt-4"><h3 class="text-md font-sans font-bold text-slate-800 flex items-center gap-2">Complete Reservations History</h3><div id="profile-booking-history-list" class="overflow-x-auto" data-list="profile-bookings"></div></div>
        </div>

        <div id="profile-payment-history-view" data-profile-view="payment_history" hidden>
          <button type="button" data-action="profile-subview" data-subview="main" class="inline-flex items-center gap-2 text-sm font-semibold text-slate-600 hover:text-slate-900 transition bg-white border border-slate-200 px-3 py-1.5 rounded-xl shadow-xs cursor-pointer">&larr; Back to Profile</button>
          <div class="bg-white p-6 rounded-2xl border border-slate-200 shadow-xs space-y-4 mt-4">
            <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 border-b border-slate-100 pb-4"><h3 class="text-md font-sans font-bold text-slate-800 flex items-center gap-2">Complete Payment History</h3><div class="relative w-full sm:w-64"><input id="payment-history-search" name="search" type="search" placeholder="Search transactions..." data-action="filter-payment-history" class="w-full px-3 py-1.5 pl-8 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-indigo-500 text-xs font-medium text-slate-800 placeholder-slate-400 bg-white shadow-xs"></div></div>
            <div id="payment-history-empty" class="p-12 text-center text-slate-400 text-xs" hidden>No invoices payments submitted yet.</div>
            <div id="payment-history-no-match" class="p-12 text-center text-slate-400 text-xs" hidden>No transactions match your search.</div>
            <div id="payment-history-content" class="space-y-4">
              <div class="text-[10px] text-slate-400 font-medium flex items-center gap-1 bg-slate-50 p-2 rounded-lg"><span>Click on any transaction row to view detailed transaction info.</span></div>
              <div id="payment-history-list" class="overflow-x-auto" data-list="payment-history"></div>
            </div>
          </div>
        </div>
      </section>

      <div id="payment-modal" class="fixed inset-0 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4 z-50" role="dialog" aria-modal="true" aria-labelledby="payment-modal-title" hidden>
        <div class="bg-white rounded-2xl p-6 max-w-md w-full border border-slate-200 shadow-xl space-y-4">
          <div class="flex justify-between items-center pb-2 border-b border-slate-100"><h3 id="payment-modal-title" class="text-md font-sans font-bold text-slate-900 tracking-tight">Secure Checkout</h3><button type="button" data-action="close-payment" class="p-1 text-slate-400 hover:text-slate-600 transition" aria-label="Close">&times;</button></div>
          <form id="payment-form" data-action="submit-payment" class="space-y-4">
            <div id="payment-hold-counter" class="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-800 text-xs font-semibold flex items-center justify-between"><span>Payment Counter:</span><span id="hold-time-left" class="font-mono bg-rose-600 text-white px-2 py-0.5 rounded font-bold text-[11px]"></span></div>
            <div class="p-4 bg-slate-50 rounded-xl space-y-2 border border-slate-200/60"><span class="block text-[9px] font-bold text-slate-400 uppercase tracking-widest">Selected Item</span><div id="payment-item-name" class="text-sm font-bold text-slate-800"></div><div class="text-xs text-slate-500 font-mono mt-1 pt-1.5 border-t border-slate-100 flex justify-between"><span>BOOKING REF: <span id="payment-booking-id"></span></span><span id="payment-amount" class="font-bold text-indigo-600 text-xs"></span></div></div>
            <input type="hidden" name="bookID" id="payment-bookID">
            <div><label for="paymentMethod" class="block text-xs font-bold uppercase text-slate-500 mb-1.5">Payment Method</label><select id="paymentMethod" name="paymentMethod" class="w-full px-3.5 py-2.5 border border-slate-200 rounded-xl focus:outline-none text-xs font-extrabold text-slate-800"><option value="FPX Online Banking">FPX Online Banking</option><option value="Credit/Debit Card">Credit/Debit Card</option><option value="Standardized QR Network">Standardized QR Network</option></select></div>
            <button type="submit" data-action="submit-payment" class="w-full py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-xs font-bold uppercase tracking-wider transition shadow-xs cursor-pointer">Pay Now</button>
          </form>
        </div>
      </div>

      <div id="confirm-booking-modal" class="fixed inset-0 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4 z-50" role="dialog" aria-modal="true" aria-labelledby="confirm-booking-title" hidden>
        <div class="bg-white rounded-2xl p-6 max-w-md w-full border border-slate-200 shadow-xl space-y-4">
          <div class="flex justify-between items-center pb-2 border-b border-slate-100"><h3 id="confirm-booking-title" class="text-md font-sans font-bold text-slate-900 tracking-tight">Confirm Your Reservation</h3><button type="button" data-action="close-confirmation" class="p-1 text-slate-400 hover:text-slate-600 transition" aria-label="Close">&times;</button></div>
          <p class="text-xs text-slate-500 leading-relaxed">Are you sure you want to reserve <strong id="confirm-item-name" class="text-slate-800"></strong> for the chosen schedule? Clicking confirm will initiate a 5-minute checkout reservation hold.</p>
          <div class="bg-slate-50 p-3 rounded-xl border border-slate-100 text-xs text-slate-700 space-y-1"><div>Dates: <strong id="confirm-dates" class="text-slate-900"></strong></div><div id="confirm-guests">Guests Count: <strong></strong></div><div id="confirm-hall-capacity" hidden>Hall Capacity: <strong></strong></div><div id="confirm-event-details" hidden>Setup: <strong></strong></div></div>
          <div class="flex gap-3 pt-2"><button type="button" data-action="close-confirmation" class="flex-1 py-2 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-xl text-xs font-bold transition cursor-pointer">Cancel</button><button type="button" data-action="create-booking" class="flex-1 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold transition shadow-xs cursor-pointer">Confirm Booking</button></div>
        </div>
      </div>

      <div id="booking-detail-modal" class="fixed inset-0 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4 z-50" role="dialog" aria-modal="true" aria-labelledby="booking-detail-title" hidden>
        <div class="bg-white rounded-2xl p-6 max-w-lg w-full border border-slate-200 shadow-xl space-y-4">
          <div class="flex justify-between items-center pb-2 border-b border-slate-100"><h3 id="booking-detail-title" class="text-md font-sans font-bold text-slate-900 tracking-tight">Booking Detailed Information</h3><button type="button" data-action="close-booking-detail" class="p-1 text-slate-400 hover:text-slate-600 transition cursor-pointer" aria-label="Close">&times;</button></div>
          <div class="divide-y divide-slate-100 text-xs">
            <div class="py-2.5 grid grid-cols-3 gap-2"><span class="text-slate-400 font-bold uppercase tracking-wider">Booking ID</span><span id="detail-booking-id" class="col-span-2 font-mono font-bold text-indigo-600"></span></div>
            <div class="py-2.5 grid grid-cols-3 gap-2"><span class="text-slate-400 font-bold uppercase tracking-wider">Room/Hall ID</span><span id="detail-item-id" class="col-span-2 font-mono text-slate-800"></span></div>
            <div class="py-2.5 grid grid-cols-3 gap-2"><span class="text-slate-400 font-bold uppercase tracking-wider">Reserved Items</span><span id="detail-item-name" class="col-span-2 font-semibold text-slate-900"></span></div>
            <div class="py-2.5 grid grid-cols-3 gap-2"><span class="text-slate-400 font-bold uppercase tracking-wider">Date</span><span id="detail-booking-dates" class="col-span-2 font-medium text-slate-800"></span></div>
            <div class="py-2.5 grid grid-cols-3 gap-2"><span class="text-slate-400 font-bold uppercase tracking-wider">Total Price</span><span id="detail-booking-rate" class="col-span-2 font-extrabold text-slate-900"></span></div>
            <div class="py-2.5 grid grid-cols-3 gap-2"><span class="text-slate-400 font-bold uppercase tracking-wider">Status</span><span id="detail-booking-status" class="col-span-2"></span></div>
            <div class="py-2.5 grid grid-cols-3 gap-2 items-center"><span class="text-slate-400 font-bold uppercase tracking-wider">Operation</span><span class="col-span-2"><button type="button" data-action="proceed-payment" class="px-3 py-1 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg font-bold transition shadow-xs text-[10px]">Proceed Payment</button><span data-field="no-operations" class="text-slate-400 italic">No operations available</span></span></div>
          </div>
          <div class="pt-2 flex justify-end"><button type="button" data-action="close-booking-detail" class="px-4 py-2 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-xl text-xs font-bold transition cursor-pointer">Close View</button></div>
        </div>
      </div>

      <div id="payment-detail-modal" class="fixed inset-0 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4 z-50" role="dialog" aria-modal="true" aria-labelledby="payment-detail-title" hidden>
        <div class="bg-white rounded-2xl p-6 max-w-sm w-full border border-slate-200 shadow-xl space-y-4">
          <div class="flex justify-between items-center pb-2 border-b border-slate-100"><h3 id="payment-detail-title" class="text-md font-sans font-bold text-slate-900 tracking-tight">Payment Detail</h3><button type="button" data-action="close-payment-detail" class="p-1 text-slate-400 hover:text-slate-600 transition" aria-label="Close">&times;</button></div>
          <div class="space-y-3 text-xs">
            <div class="flex justify-between"><span class="text-slate-500 font-bold">Payment ID:</span><span id="detail-payment-id" class="font-mono font-bold text-slate-800"></span></div>
            <div class="flex justify-between"><span class="text-slate-500 font-bold">Book ID:</span><span id="detail-payment-book-id" class="font-mono text-slate-800"></span></div>
            <div class="flex justify-between"><span class="text-slate-500 font-bold">Room/Hall:</span><span id="detail-payment-item" class="font-semibold text-slate-800"></span></div>
            <div class="flex justify-between"><span class="text-slate-500 font-bold">Rate:</span><span id="detail-payment-rate" class="font-bold text-slate-800"></span></div>
            <div class="flex justify-between"><span class="text-slate-500 font-bold">Method:</span><span id="detail-payment-method" class="font-semibold text-slate-800"></span></div>
            <div class="flex justify-between"><span class="text-slate-500 font-bold">Date:</span><span id="detail-payment-date" class="font-semibold text-slate-800"></span></div>
            <div class="flex flex-col gap-1 pt-1 border-t border-slate-50"><span class="text-slate-500 font-bold">Description:</span><span id="detail-payment-description" class="text-slate-700 bg-slate-50 p-2 rounded-lg text-[11px] leading-relaxed font-medium"></span></div>
            <div class="flex justify-between pt-2 border-t border-slate-100"><span class="text-slate-500 font-bold">Status:</span><span id="detail-payment-status" class="font-bold"></span></div>
          </div>
          <button type="button" data-action="download-invoice" class="w-full flex items-center justify-center gap-2 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl font-bold text-xs transition shadow-xs">Download Invoice</button>
        </div>
      </div>
    </div>
  </main>
  <footer class="bg-[#EAEAEA]/40 border-t border-slate-200 py-6 px-8 flex justify-end shrink-0 select-none"><div class="flex items-center gap-1.5 opacity-90"></div></footer>
</div>

</section>
