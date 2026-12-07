/**
 * API client for communicating with the Spring Boot backend.
 * Handles all HTTP requests with JWT authentication.
 *
 * <p>This module provides the {@link Api} object with methods for every
 * backend endpoint (auth, accounts, transactions, beneficiaries). It
 * automatically injects the JWT Bearer token from sessionStorage into
 * authenticated requests and handles 401 responses by redirecting to login.
 *
 * <p>Base URL: {@link API_BASE} (http://localhost:8081/api)
 */

/** Base URL for all backend API endpoints */
const API_BASE = "http://localhost:8081/api";

/**
 * API client object exposing methods for each backend endpoint.
 *
 * @typedef {Object} RequestOptions
 * @property {string} [method="GET"] - HTTP method (GET, POST, PUT, DELETE)
 * @property {Object|null} [body=null] - Request body for POST/PUT requests
 * @property {boolean} [auth=true] - Whether to include the JWT auth header
 */

const Api = {

    /**
     * Retrieves the current JWT token from session storage.
     * @returns {string|null} The stored JWT token, or null if not logged in
     */
    token() {
        return sessionStorage.getItem("ub_token");
    },

    /**
     * Makes an HTTP request to the backend API.
     * Automatically injects the Authorization header with the JWT token
     * for authenticated requests.
     *
     * @param {string} path - API endpoint path (e.g. "/accounts/me")
     * @param {RequestOptions} options - Request options
     * @returns {Promise<Object>} The response data payload from the server
     * @throws {Error} If the request fails or the server returns an error
     *
     * @example
     * const accounts = await Api.request("/accounts");
     * const token = await Api.request("/auth/login", {
     *   method: "POST",
     *   body: { username, password },
     *   auth: false
     * });
     */
    async request(path, { method = "GET", body = null, auth = true } = {}) {
        const headers = { "Content-Type": "application/json" };

        // Add Authorization header if auth is required
        if (auth) {
            const token = Api.token();
            if (!token) {
                window.location.href = "/pages/login.html";
                return Promise.reject(new Error("Not authenticated"));
            }
            headers["Authorization"] = `Bearer ${token}`;
        }

        const res = await fetch(`${API_BASE}${path}`, {
            method,
            headers,
            body: body ? JSON.stringify(body) : null
        });

        let payload;
        try {
            payload = await res.json();
        } catch {
            payload = { success: false, message: "Unexpected server response" };
        }

        // Handle unauthorized - redirect to login
        if (res.status === 401 && auth) {
            sessionStorage.removeItem("ub_token");
            window.location.href = "/pages/login.html";
            return Promise.reject(new Error("Session expired"));
        }

        // Throw error for failed requests
        if (!res.ok || payload.success === false) {
            throw new Error(payload.message || "Something went wrong");
        }

        return payload.data;
    },

    /* ── Authentication endpoints ────────────────────────────────────── */

    /**
     * Registers a new user account.
     * @param {Object} data - Registration data
     * @param {string} data.fullName - User's full name
     * @param {string} data.email - User's email address
     * @param {string} data.mobile - User's mobile number (10 digits)
     * @param {string} data.username - Desired username (min 5 chars)
     * @param {string} data.password - Desired password (min 8 chars)
     * @param {string} [data.panNumber] - PAN number (optional)
     * @param {number} data.initialDeposit - Initial deposit amount
     * @returns {Promise<Object>} Registration result with customerId
     */
    register(data) {
        return Api.request("/auth/register", { method: "POST", body: data, auth: false });
    },

    /**
     * Authenticates a user and returns a JWT token.
     * @param {Object} data - Login credentials
     * @param {string} data.username - Username
     * @param {string} data.password - Password
     * @returns {Promise<Object>} Login result with token and username
     */
    login(data) {
        return Api.request("/auth/login", { method: "POST", body: data, auth: false });
    },

    /* ── Account endpoints ───────────────────────────────────────────── */

    /**
     * Fetches the authenticated user's profile information.
     * @returns {Promise<Object>} User profile (fullName, customerId, etc.)
     */
    myProfile() {
        return Api.request("/accounts/me");
    },

    /**
     * Fetches all accounts belonging to the authenticated user.
     * @returns {Promise<Array<Object>>} List of account objects
     */
    myAccounts() {
        return Api.request("/accounts");
    },

    /* ── Transaction endpoints ───────────────────────────────────────── */

    /**
     * Transfers funds from one account to another.
     * @param {Object} data - Transfer request data
     * @param {string} data.fromAccount - Source account number
     * @param {string} data.toAccount - Destination account number
     * @param {number} data.amount - Amount to transfer
     * @param {string} data.transactionType - Transfer mode (IMPS, NEFT, SELF_TRANSFER)
     * @param {string} data.beneficiaryName - Beneficiary name
     * @param {string} [data.remarks] - Optional remarks
     * @param {string} data.mpin - Transaction PIN (4-6 digits)
     * @returns {Promise<Object>} Transaction result with reference number
     */
    transfer(data) {
        return Api.request("/transactions/transfer", { method: "POST", body: data });
    },

    /**
     * Deposits funds into an account.
     * @param {Object} data - Deposit request data
     * @param {string} data.accountNumber - Account to credit
     * @param {number} data.amount - Amount to deposit
     * @param {string} data.source - Funding source (UPI, DEBIT_CARD, etc.)
     * @param {string} [data.remarks] - Optional remarks
     * @returns {Promise<Object>} Transaction result with new balance
     */
    deposit(data) {
        return Api.request("/transactions/deposit", { method: "POST", body: data });
    },

    /**
     * Fetches the transaction statement for a given account.
     * @param {string} accountNumber - Account number to fetch statement for
     * @returns {Promise<Array<Object>>} List of transaction objects
     */
    statement(accountNumber) {
        return Api.request(`/transactions/statement/${accountNumber}`);
    },

    /* ── Beneficiary endpoints ───────────────────────────────────────── */

    /**
     * Fetches all saved beneficiaries for the authenticated user.
     * @returns {Promise<Array<Object>>} List of beneficiary objects
     */
    beneficiaries() {
        return Api.request("/beneficiaries");
    },

    /**
     * Adds a new beneficiary/payee.
     * @param {Object} data - Beneficiary data
     * @param {string} data.nickname - Display nickname for the payee
     * @param {string} data.accountNumber - Beneficiary account number
     * @param {string} data.ifscCode - Beneficiary bank IFSC code
     * @param {string} [data.bankName] - Beneficiary bank name (optional)
     * @returns {Promise<Object>} Created beneficiary object
     */
    addBeneficiary(data) {
        return Api.request("/beneficiaries", { method: "POST", body: data });
    },

    /**
     * Deletes a saved beneficiary by ID.
     * @param {number} id - Beneficiary ID to delete
     * @returns {Promise<Object>} Deletion confirmation
     */
    deleteBeneficiary(id) {
        return Api.request(`/beneficiaries/${id}`, { method: "DELETE" });
    }
};

/**
 * Checks if the user is authenticated before proceeding with protected
 * operations. Redirects to the login page if no token is present.
 *
 * @throws {Error} Redirects to login if not authenticated (no return)
 */
function requireAuth() {
    if (!sessionStorage.getItem("ub_token")) {
        window.location.href = "/pages/login.html";
    }
}

/**
 * Logs out the current user by clearing session storage
 * and redirecting to the login page.
 */
function logout() {
    sessionStorage.removeItem("ub_token");
    sessionStorage.removeItem("ub_username");
    window.location.href = "/pages/login.html";
}

/**
 * Formats a numeric amount as Indian Rupee currency.
 * @param {number} amount - The amount to format
 * @returns {string} Formatted currency string (e.g. "₹5,000.00")
 */
function formatCurrency(amount) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2
    }).format(amount);
}

/**
 * Formats an ISO date string to a human-readable format.
 * @param {string} iso - ISO date string
 * @returns {string} Formatted date string (e.g. "12 Jan, 2024, 03:45 PM")
 */
function formatDate(iso) {
    const date = new Date(iso);
    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}

/**
 * Masks an account number, showing only the last 4 digits.
 * @param {string} acc - Account number to mask
 * @returns {string} Masked account number (e.g. "•••• •••• 1234")
 */
function maskAccount(acc) {
    if (!acc || acc.length < 4) return acc;
    return "•••• •••• " + acc.slice(-4);
}