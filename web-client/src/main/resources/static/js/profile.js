// Tab switcher (only needed for profile/settings pages)
document.addEventListener('DOMContentLoaded', () => {
  const tabs = document.querySelectorAll('.tab');
  if(tabs.length){
    tabs.forEach((t, idx) => {
      t.addEventListener('click', () => {
        tabs.forEach(x => x.classList.remove('active'));
        t.classList.add('active');
        document.querySelectorAll('.list').forEach(el => el.style.display='none');
        const targets = ['recent','saved','settings'];
        document.getElementById(targets[idx]).style.display='block';
      });
    });
  }
});
