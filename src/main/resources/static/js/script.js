fetch('/api/prices')
    .then(response => response.json())
    .then(data => {
        const tableBody = document.querySelector('#priceTable tbody');
        data.forEach(item => {
            const row = `<tr>
                <td>${item.timestamp}</td>
                <td>${item.price}</td>
            </tr>`;
            tableBody.innerHTML += row;
        });
    });