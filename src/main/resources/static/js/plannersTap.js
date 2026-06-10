const menuDir = ["", "/member", "/schedule", "/review", "/admin"];

function initPage() {
  const path = window.location.pathname;
  const detail = document.querySelector(".detail");
  const member = document.querySelector(".member");
  const schedule = document.querySelector(".schedule");
  const review = document.querySelector(".review");
  const admin = document.querySelector(".admin");

  if (path.includes("member")) {
    member.classList.add("sel");
  } else if (path.includes("schedule")) {
    schedule.classList.add("sel");
  } else if (path.includes("review")) {
    review.classList.add("sel");
  } else if (path.includes("admin")) {
    admin.classList.add("sel");
  } else {
    detail.classList.add("sel");
  }
}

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

function goPlannersList(btn) {
  const {
    page = "",
    keyword = "",
    location = "",
    category = "",
    sort = "",
  } = btn.dataset;
  window.location.href =
    "/planners/list?page=" +
    page +
    "&keyword=" +
    keyword +
    "&location=" +
    location +
    "&category=" +
    category +
    "&sort=" +
    sort;
}
