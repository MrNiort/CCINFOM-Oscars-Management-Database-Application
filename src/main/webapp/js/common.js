const API = '/oscars/api';

async function api(path, options = {}) {
    const res = await fetch(API + path, {
        headers: { 'Content-Type': 'application/json' },
        ...options
    });
    let data = null;
    try { 
        data = await res.json(); 
    } catch (e) {
        // this contains nothing atm
    } if (!res.ok) {
        throw new Error((data && data.error) || 'Request failed (' + res.status + ')');
    }
    return data;
}

function showMessage(text, isError) {
    const box = document.getElementById('message');
    if (!box) return;
    box.textContent = text;
    box.className = 'message ' + (isError ? 'error' : 'success');
}