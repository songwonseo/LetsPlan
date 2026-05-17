const menuBtn = document.getElementById('menuBtn');
const notifBtn = document.getElementById('notifBtn');
const headerLeft = document.querySelector('.header-left');
const headerRight = document.querySelector('.header-right');
const notifTabs = document.querySelectorAll('.notif-tabs .tab');
const notifContents = document.querySelectorAll('.notif-content');
const filterDropdowns = document.querySelectorAll('.filter-dropdown');
const plannerSearchForm = document.querySelector('.planner-search');

function closeHeaderMenus() {
  headerLeft?.classList.remove('open');
  headerRight?.classList.remove('open');
}

function closeFilterDropdowns(exceptDropdown = null) {
  filterDropdowns.forEach((dropdown) => {
    if (dropdown !== exceptDropdown) {
      dropdown.classList.remove('open');
      const button = dropdown.querySelector('.filter-select');
      if (button) {
        button.setAttribute('aria-expanded', 'false');
      }
    }
  });
}

function setDropdownValue(dropdown, selectedItem) {
  const button = dropdown.querySelector('.filter-select');
  const label = dropdown.querySelector('.filter-label');
  const inputId = button ? button.dataset.input : '';
  const hiddenInput = inputId ? document.getElementById(inputId) : null;
  const selectedValue = selectedItem.dataset.value || '';
  const selectedLabel = selectedItem.textContent.trim();

  if (label) {
    label.textContent = selectedLabel || label.dataset.defaultLabel || '';
  }

  if (hiddenInput) {
    hiddenInput.value = selectedValue;
  }

  dropdown.querySelectorAll('.dropdown-item').forEach((item) => {
    item.classList.toggle('is-selected', item === selectedItem);
  });
}

if (menuBtn && headerLeft) {
  menuBtn.addEventListener('click', (e) => {
    e.stopPropagation();
    headerLeft.classList.toggle('open');
    headerRight?.classList.remove('open');
    closeFilterDropdowns();
  });
}

if (notifBtn && headerRight) {
  notifBtn.addEventListener('click', (e) => {
    e.stopPropagation();
    headerRight.classList.toggle('open');
    headerLeft?.classList.remove('open');
    closeFilterDropdowns();
  });
}

notifTabs.forEach((tab) => {
  tab.addEventListener('click', () => {
    notifTabs.forEach((item) => item.classList.remove('active'));
    notifContents.forEach((content) => content.classList.remove('active'));

    tab.classList.add('active');
    const targetId = tab.dataset.target;
    const target = document.getElementById(targetId);
    if (target) {
      target.classList.add('active');
    }
  });
});

filterDropdowns.forEach((dropdown) => {
  const button = dropdown.querySelector('.filter-select');
  const menu = dropdown.querySelector('.dropdown-menu');
  const items = dropdown.querySelectorAll('.dropdown-item');

  if (!button || !menu) return;

  button.addEventListener('click', (e) => {
    e.stopPropagation();

    const willOpen = !dropdown.classList.contains('open');
    closeFilterDropdowns(dropdown);

    dropdown.classList.toggle('open', willOpen);
    button.setAttribute('aria-expanded', String(willOpen));
  });

  menu.addEventListener('click', (e) => {
    e.stopPropagation();
  });

  items.forEach((item) => {
    item.addEventListener('click', () => {
      setDropdownValue(dropdown, item);
      dropdown.classList.remove('open');
      button.setAttribute('aria-expanded', 'false');
    });
  });
});

document.addEventListener('click', (e) => {
  const clickedInsideLeft = e.target.closest('.header-left');
  const clickedInsideRight = e.target.closest('.header-right');
  const clickedInsideDropdown = e.target.closest('.filter-dropdown');

  if (!clickedInsideLeft && !clickedInsideRight) {
    closeHeaderMenus();
  }

  if (!clickedInsideDropdown) {
    closeFilterDropdowns();
  }
});

if (plannerSearchForm) {
  const params = new URLSearchParams(window.location.search);

  filterDropdowns.forEach((dropdown) => {
    const button = dropdown.querySelector('.filter-select');
    const inputId = button ? button.dataset.input : '';
    const hiddenInput = inputId ? document.getElementById(inputId) : null;

    if (!hiddenInput) return;

    const requestValue = params.get(hiddenInput.name);
    if (requestValue) {
      const matchedItem = Array.from(dropdown.querySelectorAll('.dropdown-item')).find(
          (item) => item.dataset.value === requestValue
      );

      if (matchedItem) {
        setDropdownValue(dropdown, matchedItem);
      } else {
        hiddenInput.value = requestValue;
      }
    }
  });

  plannerSearchForm.addEventListener('submit', () => {
    plannerSearchForm.querySelectorAll('input[type="hidden"]').forEach((input) => {
      input.disabled = input.value === '';
    });
  });
}