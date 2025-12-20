document.addEventListener('DOMContentLoaded', () => {
  const tabs = document.querySelectorAll('.tab');
  const lists = document.querySelectorAll('.list');

  if (tabs.length) {
    tabs.forEach(tab => {
      tab.addEventListener('click', () => {
        tabs.forEach(t => t.classList.remove('active'));
        tab.classList.add('active');

        lists.forEach(list => list.style.display = 'none');

        const targetId = tab.getAttribute('data-target');
        const targetElement = document.getElementById(targetId);
        if (targetElement) {
          targetElement.style.display = 'block';
        }
      });
    });
  }

  const alerts = document.querySelectorAll('.alert');
  if (alerts.length) {
    setTimeout(() => {
      alerts.forEach(a => {
        a.style.transition = 'opacity 300ms ease';
        a.style.opacity = '0';
        setTimeout(() => a.remove(), 300);
      });
    }, 2500);
  }
});
