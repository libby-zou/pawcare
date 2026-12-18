const csrf = {
    [document.querySelector('meta[name="_csrf_header"]').content]: document.querySelector('meta[name="_csrf"]').content
};

document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll('.toggle-ban').forEach(btn => {
        btn.addEventListener('click', () => {
            const { userId, role } = btn.dataset;
            fetch(`/admin/users/${role}/${userId}/toggle-ban`, { method: 'PUT', headers: csrf })
                .then(res => {
                    if (!res.ok) throw new Error(`HTTP ${res.status}`);
                    return res.json();
                })
                .then(({ banned }) => {
                    btn.closest('tr').querySelector('.user-status').textContent = banned ? 'BANNED' : 'ACTIVE';
                    btn.textContent = banned ? 'Unban' : 'Ban';
                    btn.classList.toggle('btn-success', banned);
                    btn.classList.toggle('btn-danger', !banned);
                })
                .catch(err => console.error('Error:', err));
        });
    });

    document.getElementById('roleFilter').addEventListener('change', e => {
        document.querySelectorAll('#userTableBody tr').forEach(row => {
            row.hidden = e.target.value !== '' && row.dataset.role !== e.target.value;
        });
    });
});
