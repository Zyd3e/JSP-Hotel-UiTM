<section id="screen-auth" data-screen-view="auth" hidden>
<main class="min-h-screen bg-slate-50 flex flex-col justify-center py-12 px-4 sm:px-6 lg:px-8 font-sans">
  <div class="sm:mx-auto sm:w-full sm:max-w-md mb-6 px-4 sm:px-0">
    <button type="button" data-screen="landing"
      class="inline-flex items-center gap-2 px-4 py-2 bg-white hover:bg-slate-100 text-slate-700 text-xs font-bold rounded-xl shadow-sm border border-slate-200 transition cursor-pointer">
      <span class="w-4 h-4 text-purple-900" aria-hidden="true">&larr;</span><span>Back</span>
    </button>
  </div>
  <div class="sm:mx-auto sm:w-full sm:max-w-md">
    <div class="flex flex-col justify-center items-center gap-2">
      <div class="flex items-center gap-2 mt-1">
        <span class="text-sm font-sans font-bold tracking-tight text-slate-500">Hotel UiTM</span>
        <span class="w-1 h-1 rounded-full bg-slate-300"></span>
        <span class="text-[10px] font-mono text-indigo-600 tracking-widest font-bold uppercase">Portal</span>
      </div>
    </div>
    <h2 id="auth-title" class="mt-6 text-center text-2xl font-sans font-bold text-slate-800">
      <span data-auth-title="login">Sign In</span><span data-auth-title="register" hidden>Enrol Guest Account</span>
    </h2>
    <p class="mt-2 text-center text-sm text-slate-600">
      Or
      <button type="button" data-action="toggle-auth"
        class="font-semibold text-indigo-600 hover:text-indigo-700 underline focus:outline-none cursor-pointer">
        <span data-auth-toggle="login">register new account</span>
        <span data-auth-toggle="register" hidden>already have an account? Log in</span>
      </button>
    </p>
  </div>

  <div class="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
    <div class="bg-white py-8 px-6 shadow-md rounded-xl border border-slate-200 sm:px-10">
      <div id="auth-error" class="mb-4 p-3 bg-red-50 border-l-4 border-red-500 rounded text-red-700 text-sm" role="alert" hidden></div>
      <div id="auth-success" class="mb-4 p-3 bg-emerald-50 border-l-4 border-emerald-500 rounded text-emerald-800 text-sm" role="status" hidden></div>

      <form id="register-form" data-action="register" class="space-y-4" novalidate hidden>
        <input id="register-username" name="userName" type="hidden" value="" data-derived-from="custEmail">
        <div>
          <label for="register-name" class="block text-xs font-semibold uppercase tracking-wider text-slate-500">Full Customer Name (as in Identity Card)</label>
          <div class="mt-1 relative rounded-md shadow-sm">
            <span class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400" aria-hidden="true">&#x2659;</span>
            <input id="register-name" name="custName" type="text" required
              class="block w-full pl-10 pr-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm placeholder:text-slate-300"
              placeholder="e.g. Demo Customer">
          </div>
          <span id="register-name-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E2: Incomplete Information - Name is required</span>
        </div>
        <div>
          <label for="register-phone" class="block text-xs font-semibold uppercase tracking-wider text-slate-500">Active Phone Number</label>
          <div class="mt-1 relative rounded-md shadow-sm">
            <span class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400" aria-hidden="true">&#9742;</span>
            <input id="register-phone" name="custPhone" type="tel" required
              class="block w-full pl-10 pr-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm placeholder:text-slate-300"
              placeholder="e.g. +1-202-555-0100">
          </div>
          <span id="register-phone-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E2: Incomplete Information - Phone number is required</span>
        </div>
        <div>
          <label for="register-email" class="block text-xs font-semibold uppercase tracking-wider text-slate-500">Email Address</label>
          <div class="mt-1 relative rounded-md shadow-sm">
            <span class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400" aria-hidden="true">&#9993;</span>
            <input id="register-email" name="custEmail" type="email" required
              class="block w-full pl-10 pr-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm placeholder:text-slate-300"
              placeholder="e.g. zaid@uitm.edu.my">
          </div>
          <span id="register-email-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E2: Incomplete Information - Email is required</span>
          <span id="register-email-registered-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E1: Email Already Registered</span>
        </div>
        <div>
          <label for="register-password" class="block text-xs font-semibold uppercase tracking-wider text-slate-500">Password</label>
          <div class="mt-1 relative rounded-md shadow-sm">
            <span class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400" aria-hidden="true">&#x26BF;</span>
            <input id="register-password" name="userPassword" type="password" required
              class="block w-full pl-10 pr-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm placeholder:text-slate-300"
              placeholder="Choose secure password">
          </div>
          <span id="register-password-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E2: Incomplete Information - Password is required</span>
        </div>
        <button type="submit"
          class="w-full flex justify-center items-center gap-2 py-2.5 px-4 rounded-xl text-white bg-indigo-600 hover:bg-indigo-700 font-semibold shadow-sm focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 cursor-pointer transition-all disabled:bg-indigo-300">
          <span class="w-4 h-4" aria-hidden="true">&#x2659;</span><span data-submit-label>Register as Guest</span>
        </button>
      </form>

      <form id="login-form" data-action="login" class="space-y-5" novalidate>
        <div>
          <label for="login-username" class="block text-xs font-semibold uppercase tracking-wider text-slate-500">Email Address / Username</label>
          <div class="mt-1 relative rounded-md shadow-sm">
            <span class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400" aria-hidden="true">&#x2659;</span>
            <input id="login-username" name="userName" type="text" required
              class="block w-full pl-10 pr-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm placeholder:text-slate-300"
              placeholder="Email or Username">
          </div>
          <span id="login-username-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E2: Incomplete Information - Email/Username is required</span>
        </div>
        <div>
          <div class="flex justify-between items-center">
            <label for="login-password" class="block text-xs font-semibold uppercase tracking-wider text-slate-500">Password</label>
          </div>
          <div class="mt-1 relative rounded-md shadow-sm">
            <span class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400" aria-hidden="true">&#x26BF;</span>
            <input id="login-password" name="userPassword" type="password" required
              class="block w-full pl-10 pr-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm placeholder:text-slate-300"
              placeholder="Password">
          </div>
          <span id="login-password-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E2: Incomplete Information - Password is required</span>
          <span id="login-credentials-error" class="text-[10px] text-red-600 font-bold block mt-1" hidden>E3: Invalid Credentials</span>
        </div>
        <button type="submit"
          class="w-full flex justify-center items-center gap-2 py-2.5 px-4 rounded-xl text-white bg-indigo-600 hover:bg-indigo-700 font-semibold shadow-sm focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 cursor-pointer transition-all disabled:bg-indigo-300">
          <span class="w-4 h-4" aria-hidden="true">&#x21AA;</span><span data-submit-label>Enter Portal</span>
        </button>
      </form>
    </div>
  </div>
</main>

</section>
