async function api(url, data) {
    const message = document.getElementById('message');
    message.textContent = '';
    try {
        const response = await fetch(url, data ? {method: 'POST', body: new URLSearchParams(data)} : {});
        const json = await response.json();
        if (response.ok) return json;
        if (response.status === 401 && url !== 'login') location.href = 'index.html';
        message.textContent = json.error;
    } catch (e) {
        message.textContent = 'Server error. Try again.';
    }
    return null;
}

function addRow(body, values) {
    const row = body.insertRow();
    values.forEach(value => row.insertCell().textContent = value);
    return row;
}
