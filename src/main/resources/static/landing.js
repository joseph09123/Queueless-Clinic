(() => {
  const nav = document.getElementById('mainNav');
  const toggle = document.getElementById('navToggle');
  const navLinks = [...document.querySelectorAll('.main-nav a')];

  toggle?.addEventListener('click', () => {
    const open = nav.classList.toggle('is-open');
    toggle.setAttribute('aria-expanded', String(open));
    toggle.setAttribute('aria-label', open ? 'Close navigation' : 'Open navigation');
  });

  navLinks.forEach(link => link.addEventListener('click', event => {
    nav.classList.remove('is-open');
    toggle?.setAttribute('aria-expanded', 'false');
    const target = document.querySelector(link.getAttribute('href'));
    if (target) {
      event.preventDefault();
      target.scrollIntoView({ behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth', block: 'start' });
      history.replaceState(null, '', link.getAttribute('href'));
    }
  }));

  const sections = navLinks.map(link => document.querySelector(link.getAttribute('href'))).filter(Boolean);
  if ('IntersectionObserver' in window) {
    const observer = new IntersectionObserver(entries => {
      entries.forEach(entry => {
        if (!entry.isIntersecting) return;
        navLinks.forEach(link => link.classList.toggle('active', link.getAttribute('href') === `#${entry.target.id}`));
      });
    }, { rootMargin: '-28% 0px -62% 0px' });
    sections.forEach(section => observer.observe(section));
  }

  document.getElementById('currentYear').textContent = new Date().getFullYear();

  const servicesContainer = document.getElementById('publicServices');
  const serviceStatus = document.getElementById('serviceLoadStatus');
  fetch('/api/services')
    .then(response => {
      if (!response.ok) throw new Error('Services are temporarily unavailable.');
      return response.json();
    })
    .then(services => {
      if (!Array.isArray(services) || services.length === 0) {
        servicesContainer.innerHTML = '<p class="service-empty">No consultation services are currently listed. Please check with clinic staff.</p>';
        serviceStatus.textContent = 'No services are currently listed.';
        return;
      }
      servicesContainer.innerHTML = services.map((service, index) => `
        <article class="service-item">
          <span class="service-index">${String(index + 1).padStart(2, '0')}</span>
          <span class="service-icon">✚</span>
          <div><h3>${escapeHtml(service)}</h3><p>Available for appointment requests through the patient portal.</p></div>
          <a class="service-arrow" href="/patient.html" aria-label="Book ${escapeHtml(service)}">↗</a>
        </article>`).join('');
      serviceStatus.textContent = `${services.length} clinic service${services.length === 1 ? '' : 's'} available`;
    })
    .catch(() => {
      serviceStatus.textContent = 'Open the patient portal to check current services.';
    });

  fetch('/api/clinic-settings')
    .then(response => response.ok ? response.json() : Promise.reject())
    .then(settings => {
      if (settings.clinicName) document.getElementById('clinicPublicName').textContent = settings.clinicName;
      if (settings.designatedBarangay) document.getElementById('clinicPublicBarangay').textContent = settings.designatedBarangay;
    })
    .catch(() => {});

  function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, character => ({
      '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[character]);
  }
})();
