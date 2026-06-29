const POPUP_KEY = "patchnoteHideUntil";

document.addEventListener("DOMContentLoaded", () => {
  const popup = document.getElementById("patchnotePopup");
  const closeBtn = document.getElementById("closePatchnoteBtn");
  const hideTodayCheckbox = document.getElementById("hideTodayCheckbox");

  if (!popup || !closeBtn) {
    return;
  }

  if (shouldShowPopup()) {
    popup.classList.remove("hidden");
  }

  closeBtn.addEventListener("click", () => {
    if (hideTodayCheckbox.checked) {
      localStorage.setItem(POPUP_KEY, getTomorrowMidnight());
    }

    popup.classList.add("hidden");
  });
});

function shouldShowPopup() {
  const hideUntil = localStorage.getItem(POPUP_KEY);

  if (!hideUntil) {
    return true;
  }

  return Date.now() > Number(hideUntil);
}

function getTomorrowMidnight() {
  const tomorrow = new Date();

  tomorrow.setDate(tomorrow.getDate() + 1);
  tomorrow.setHours(0, 0, 0, 0);

  return tomorrow.getTime();
}
