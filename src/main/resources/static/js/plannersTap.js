const loginUser = /*[[${#authentication.principal}]]*/ null;
const adminEmail = /*[[${plannersDTO.adminEmail}]]*/ "";

const menuDir = ["", "/member", "/schedule", "/review", "/admin"];

document.addEventListener("DOMContentLoaded", () => {
  const adminTab = document.querySelector("[data-admin-tab]");

  if (
    adminTab &&
    loginUser &&
    typeof loginUser === "object" &&
    loginUser.email === adminEmail
  ) {
    adminTab.hidden = false;
  }
});

function goPage(midx) {
  location.href =
    location.origin + "/planners" + menuDir[midx] + location.search;
}

function tologin(tid) {
  if (confirm("찜하기는 로그인이 필요합니다.\n로그인하시겠습니까?")) {
    location.href =
      location.origin + "/user/login?redirect=/planners?tid=" + tid;
  }
}

function sharePlanner() {
  const shareUrl = location.href;

  if (navigator.share) {
    navigator.share({ title: document.title, url: shareUrl }).catch(() => {});
    return;
  }

  if (navigator.clipboard) {
    navigator.clipboard
      .writeText(shareUrl)
      .then(() => alert("링크가 복사되었습니다."));
    return;
  }

  prompt("플래너즈 링크", shareUrl);
}
