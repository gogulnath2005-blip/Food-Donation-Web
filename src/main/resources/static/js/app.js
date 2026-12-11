
/* =========================================================
   FOODSHARE - COMPLETE SHARED CLIENT JAVASCRIPT
   ========================================================= */


/* ================= API CONFIGURATION ================= */

// Live Server frontend -> Spring Boot backend
// Spring Boot frontend -> same-origin backend

const API_BASE_URL =
    location.port === '5500'
        ? `${location.protocol}//${location.hostname}:8081/api`
        : '/api';


/* ================= SESSION ================= */

const S = {

    get token() {
        return localStorage.getItem('fs_token');
    },

    get user() {
        try {
            return JSON.parse(localStorage.getItem('fs_user'));
        } catch {
            return null;
        }
    }

};


/* ================= API HELPER ================= */

async function api(path, opts = {}) {

    let res;

    try {

        res = await fetch(API_BASE_URL + path, {

            method: opts.method || 'GET',

            headers: {
                'Content-Type': 'application/json',

                ...(S.token
                    ? { 'X-Auth-Token': S.token }
                    : {}),

                ...(opts.headers || {})
            },

            body: opts.body !== undefined
                ? JSON.stringify(opts.body)
                : undefined

        });

    } catch (error) {

        console.error('API connection error:', error);

        throw new Error(
            'Cannot connect to FoodShare server. Check whether Spring Boot is running on port 8081.'
        );

    }


    const text = await res.text();

    let data = {};

    try {

        data = text ? JSON.parse(text) : {};

    } catch {

        data = {
            message: text
        };

    }


    if (!res.ok) {

        if (res.status === 401 && S.token) {
            logout();
        }

        throw new Error(
            data.message ||
            data.detail ||
            data.error ||
            data.title ||
            `Request failed with status ${res.status}`
        );

    }

    return data;

}


/* ================= SAVE SESSION ================= */

function saveSession(data) {

    if (!data || !data.token || !data.user) {

        throw new Error(
            'Invalid server response. Please try again.'
        );

    }

    localStorage.setItem(
        'fs_token',
        data.token
    );

    localStorage.setItem(
        'fs_user',
        JSON.stringify(data.user)
    );

}


/* ================= LOGOUT ================= */

function logout() {

    localStorage.removeItem('fs_token');

    localStorage.removeItem('fs_user');

    location.href = 'login.html';

}


/* ================= DASHBOARD ROUTING ================= */

function dashboardOf(user) {

    if (!user || !user.role) {
        return 'login.html';
    }

    const dashboards = {

        RESTAURANT: 'restaurant.html',

        NGO: 'ngo.html',

        ADMIN: 'admin.html'

    };

    return dashboards[user.role] || 'login.html';

}


/* ================= PAGE GUARD ================= */

function guard(role) {

    const user = S.user;

    if (!user || !S.token) {

        location.href = 'login.html';

        return null;

    }

    if (role && user.role !== role) {

        location.href = dashboardOf(user);

        return null;

    }

    return user;

}


/* ================= NAVIGATION ================= */

function renderNav() {

    const user = S.user;

    const here =
        location.pathname.split('/').pop() || 'index.html';


    const link = (href, title) => {

        return `
            <a href="${href}"
               class="${here === href ? 'on' : ''}">
                ${title}
            </a>
        `;

    };


    const navigation = `

        <header class="top">

            <div class="wrap">

                <a class="brand" href="index.html">
                    Food<i>Share</i>
                </a>

                <nav>

                    ${link('index.html', 'Home')}

                    ${
                        user

                        ? `

                            ${link(dashboardOf(user), 'Dashboard')}

                            ${link('history.html', 'History')}

                            <span class="who">
                                ${esc(user.name)}
                            </span>

                            <a href="#"
                               onclick="logout();return false">
                                Log out
                            </a>

                        `

                        : link('login.html', 'Log in')
                    }

                </nav>

            </div>

        </header>

    `;


    document.body.insertAdjacentHTML(
        'afterbegin',
        navigation
    );


    document.body.insertAdjacentHTML(
        'beforeend',

        `
            <div id="toast" role="status"></div>

            <footer>
                <div class="wrap">
                    FoodShare: surplus food, shared with people who need it.
                </div>
            </footer>
        `

    );

}


/* ================= HTML ESCAPE ================= */

function esc(value) {

    return String(value ?? '').replace(
        /[&<>"']/g,

        character => ({

            '&': '&amp;',

            '<': '&lt;',

            '>': '&gt;',

            '"': '&quot;',

            "'": '&#39;'

        }[character])

    );

}


/* ================= TOAST NOTIFICATION ================= */

function toast(message, bad = false) {

    const element = document.getElementById('toast');

    if (!element) {

        console.error(message);

        return;

    }

    element.textContent = message;

    element.className =
        'show' + (bad ? ' err' : '');

    clearTimeout(element._t);

    element._t = setTimeout(() => {

        element.className = '';

    }, 3200);

}


/* ================= DATE FORMAT ================= */

const fmt = date => {

    return date

        ? new Date(date).toLocaleString([], {

            day: 'numeric',

            month: 'short',

            hour: '2-digit',

            minute: '2-digit'

        })

        : '';

};


/* ================= DONATION STATUS ================= */

const LABEL = {

    AVAILABLE: 'Available',

    REQUESTED: 'Requested',

    ACCEPTED: 'Accepted',

    PICKED_UP: 'Picked up',

    DELIVERED: 'Delivered',

    CANCELLED: 'Cancelled'

};


const badge = status => `

    <span class="badge b-${esc(status)}">
        ${esc(LABEL[status] || status)}
    </span>

`;


/* ================= COMMON ACTION HANDLER ================= */

async function run(fn, successMessage) {

    try {

        await fn();

        if (successMessage) {
            toast(successMessage);
        }

    } catch (error) {

        console.error('FoodShare error:', error);

        toast(
            error.message || 'Something went wrong.',
            true
        );

    }

}


/* ================= DONATION CARD ================= */

function donationCard(d, actions = '') {

    return `

        <article class="card">

            <div style="display:flex;justify-content:space-between;gap:8px">

                <h3>${esc(d.title)}</h3>

                ${badge(d.status)}

            </div>


            <p style="margin:0">
                ${esc(d.description)}
            </p>


            <div class="meta">

                <span>${esc(d.quantity)}</span>

                <span>${esc(d.location)}</span>

                <span>
                    Pick up before ${fmt(d.expiryTime)}
                </span>

                <span>
                    From ${esc(d.restaurant?.name)}
                </span>

                ${
                    d.ngo
                        ? `<span>To ${esc(d.ngo.name)}</span>`
                        : ''
                }

            </div>


            <div class="actions">

                ${actions}

                <a
                    class="btn ghost sm"
                    href="track.html?id=${encodeURIComponent(d.id)}">
                    Track
                </a>

            </div>

        </article>

    `;

}


/* ================= UPDATE DONATION STATUS ================= */

async function setStatus(id, status, msg, after) {

    await run(async () => {

        await api(`/donations/${id}/status`, {

            method: 'POST',

            body: {
                status: status
            }

        });

        if (typeof after === 'function') {
            await after();
        }

    }, msg);

}


/* ================= PAGE INITIALIZATION ================= */

document.addEventListener(
    'DOMContentLoaded',
    renderNav
);

