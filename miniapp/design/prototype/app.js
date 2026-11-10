const PAGES = [
  { id: "overview", group: "开始", name: "总览 · 怎么改" },
  { id: "shop-home", group: "主框架 Tab", name: "首页" },
  { id: "rooms", group: "主框架 Tab", name: "店铺" },
  { id: "recharge", group: "主框架 Tab", name: "充值" },
  { id: "orders", group: "主框架 Tab", name: "订单" },
  { id: "user", group: "主框架 Tab", name: "我的" },
  { id: "room-detail", group: "预约", name: "房间详情" },
  { id: "login", group: "下单", name: "登录" },
  { id: "order-create", group: "下单", name: "确认订单" },
  { id: "pay", group: "下单", name: "支付" },
  { id: "order-detail", group: "下单", name: "订单详情" },
  { id: "member", group: "我的", name: "会员与积分" },
  { id: "invite", group: "我的", name: "邀请新人" },
  { id: "cs", group: "我的", name: "在线客服" },
];

const TAB_IDS = ["shop-home", "rooms", "recharge", "orders", "user"];

const stack = ["shop-home"];
let marksOn = false;
let shopVariant = "open"; // open | closed | empty
let orderStatus = "CREATED"; // CREATED | PAID | IN_USE | COMPLETED
let selectedSlots = [2, 3];

function current() {
  return stack[stack.length - 1];
}

function switchTab(id) {
  stack.length = 0;
  stack.push(id);
  render();
}

function go(id, replace) {
  if (!document.getElementById(id)) return;
  if (TAB_IDS.includes(id)) {
    switchTab(id);
    return;
  }
  if (replace) stack[stack.length - 1] = id;
  else if (current() !== id) stack.push(id);
  render();
}

function back() {
  if (stack.length > 1) stack.pop();
  render();
}

function render() {
  const id = current();
  document.querySelectorAll(".screen").forEach((el) => {
    el.classList.toggle("active", el.id === id);
  });
  document.querySelectorAll(".nav-group a").forEach((a) => {
    a.classList.toggle("active", a.dataset.page === id);
  });
  document.querySelectorAll("[data-variant-btn]").forEach((b) => {
    b.classList.toggle("on", b.dataset.variantBtn === shopVariant);
  });
  document.querySelectorAll("[data-status-btn]").forEach((b) => {
    b.classList.toggle("on", b.dataset.statusBtn === orderStatus);
  });
  applyShopVariant();
  applyOrderStatus();
  applyTabbar(id);
  numberMarks();
  applyHomeNotice();
  location.hash = id;
}

function applyTabbar(id) {
  const tabbar = document.getElementById("tabbar");
  if (!tabbar) return;
  const onTab = TAB_IDS.includes(id);
  tabbar.hidden = !onTab;
  document.body.classList.toggle("has-tabbar", onTab);
  tabbar.querySelectorAll("[data-tab]").forEach((btn) => {
    btn.classList.toggle("on", btn.dataset.tab === id);
  });
}

function applyShopVariant() {
  const open = document.getElementById("shop-home-open");
  const closed = document.getElementById("shop-home-closed");
  const empty = document.getElementById("shop-home-empty");
  if (!open) return;
  open.hidden = shopVariant !== "open";
  closed.hidden = shopVariant !== "closed";
  empty.hidden = shopVariant !== "empty";
  open.style.display = shopVariant === "open" ? "flex" : "none";
}

function applyOrderStatus() {
  const map = {
    CREATED: { label: "待支付", hint: "", pay: 1, start: 0, finish: 0, cancel: 1 },
    PAID: { label: "已支付", hint: "未到预约开始时间", pay: 0, start: 0, finish: 0, cancel: 0 },
    IN_USE: { label: "使用中", hint: "电源已开", pay: 0, start: 0, finish: 1, cancel: 0 },
    COMPLETED: { label: "已完成", hint: "", pay: 0, start: 0, finish: 0, cancel: 0 },
  };
  const s = map[orderStatus] || map.CREATED;
  const label = document.getElementById("od-status");
  const hint = document.getElementById("od-hint");
  if (label) label.textContent = s.label;
  if (hint) {
    hint.textContent = s.hint;
    hint.style.display = s.hint ? "block" : "none";
  }
  const show = (id, on) => {
    const el = document.getElementById(id);
    if (el) el.style.display = on ? "" : "none";
  };
  show("od-pay", s.pay);
  show("od-start", s.start);
  show("od-finish", s.finish);
  show("od-cancel", s.cancel);
}

function numberMarks() {
  const screen = document.getElementById(current());
  if (!screen) return;
  let n = 0;
  screen.querySelectorAll("[data-mark]").forEach((el) => {
    n += 1;
    el.setAttribute("data-n", String(n));
  });
  const tabbar = document.getElementById("tabbar");
  if (tabbar && !tabbar.hidden) {
    n += 1;
    tabbar.setAttribute("data-n", String(n));
  }
}

const NOTICE_KEY = "booking-home-notice";

function applyHomeNotice() {
  const mask = document.getElementById("notice-mask");
  if (!mask) return;
  const unread = !sessionStorage.getItem(NOTICE_KEY);
  const show = current() === "shop-home" && shopVariant === "open" && unread;
  mask.classList.toggle("show", show);
}

function dismissHomeNotice() {
  sessionStorage.setItem(NOTICE_KEY, "1");
  const mask = document.getElementById("notice-mask");
  if (mask) mask.classList.remove("show");
}

function replayHomeNotice() {
  sessionStorage.removeItem(NOTICE_KEY);
  shopVariant = "open";
  go("shop-home", true);
}

function toast(text) {
  const el = document.getElementById("toast");
  el.textContent = text;
  el.style.display = "block";
  clearTimeout(toast._t);
  toast._t = setTimeout(() => {
    el.style.display = "none";
  }, 1800);
}

function modal(title, content, onOk) {
  document.getElementById("modal-title").textContent = title;
  document.getElementById("modal-body").textContent = content;
  document.getElementById("mask").classList.add("show");
  document.getElementById("modal-ok").onclick = () => {
    document.getElementById("mask").classList.remove("show");
    if (onOk) onOk();
  };
  document.getElementById("modal-cancel").onclick = () => {
    document.getElementById("mask").classList.remove("show");
  };
}

function toggleMarks() {
  marksOn = !marksOn;
  document.body.classList.toggle("marks-on", marksOn);
  document.getElementById("btn-marks").classList.toggle("on", marksOn);
}

function dropBanner() {
  const track = document.getElementById("banner-track");
  const dots = document.getElementById("banner-dots");
  if (!track || !dots) return;
  const n = track.children.length;
  let i = 0;
  let timer = null;

  function paint() {
    track.style.transform = `translateX(-${i * 100}%)`;
    dots.querySelectorAll("button").forEach((d, idx) => {
      d.classList.toggle("on", idx === i);
    });
  }

  function goTo(next) {
    i = (next + n) % n;
    paint();
  }

  function start() {
    clearInterval(timer);
    timer = setInterval(() => goTo(i + 1), 3200);
  }

  dots.addEventListener("click", (e) => {
    const btn = e.target.closest("[data-banner]");
    if (!btn) return;
    goTo(Number(btn.dataset.banner));
    start();
  });

  paint();
  start();
}

function dropBookings() {
  const track = document.getElementById("book-track");
  const swiper = document.getElementById("book-swiper");
  const dots = document.getElementById("book-dots");
  if (!track || !dots) return;
  const n = track.children.length;
  let i = 0;
  let timer = null;
  let startX = 0;
  let dragging = false;
  let swiped = false;

  function paint() {
    track.style.transition = "transform 0.35s ease";
    track.style.transform = `translateX(-${i * 100}%)`;
    dots.querySelectorAll("button").forEach((d, idx) => {
      d.classList.toggle("on", idx === i);
    });
  }

  function goTo(next) {
    i = (next + n) % n;
    paint();
  }

  function start() {
    clearInterval(timer);
    timer = setInterval(() => goTo(i + 1), 3200);
  }

  dots.addEventListener("click", (e) => {
    const btn = e.target.closest("[data-book]");
    if (!btn) return;
    goTo(Number(btn.dataset.book));
    start();
  });

  track.addEventListener("pointerdown", (e) => {
    dragging = true;
    swiped = false;
    startX = e.clientX;
    track.setPointerCapture(e.pointerId);
    track.style.transition = "none";
    clearInterval(timer);
  });
  track.addEventListener("pointermove", (e) => {
    if (!dragging) return;
    const dx = e.clientX - startX;
    if (Math.abs(dx) > 8) swiped = true;
    const w = (swiper || track).offsetWidth;
    track.style.transform = `translateX(${-i * w + dx}px)`;
  });
  function endDrag(e) {
    if (!dragging) return;
    dragging = false;
    const dx = e.clientX - startX;
    if (dx < -40) goTo(i + 1);
    else if (dx > 40) goTo(i - 1);
    else paint();
    start();
  }
  track.addEventListener("pointerup", endDrag);
  track.addEventListener("pointercancel", endDrag);
  track.addEventListener(
    "click",
    (e) => {
      if (!swiped) return;
      e.preventDefault();
      e.stopImmediatePropagation();
      swiped = false;
    },
    true,
  );

  paint();
  start();
}

function tapSlot(el) {
  if (el.classList.contains("sold") || el.classList.contains("closed")) return;
  el.classList.toggle("on");
  const any = document.querySelectorAll("#room-detail .slot.on").length;
  document.getElementById("room-bar").style.display = any ? "flex" : "none";
}

function buildNav() {
  const box = document.getElementById("page-nav");
  const groups = [];
  PAGES.forEach((p) => {
    let g = groups.find((x) => x.name === p.group);
    if (!g) {
      g = { name: p.group, items: [] };
      groups.push(g);
    }
    g.items.push(p);
  });
  box.innerHTML = groups
    .map(
      (g) => `<div class="nav-group"><h2>${g.name}</h2>${g.items
        .map((p) => `<a href="#${p.id}" data-page="${p.id}">${p.name}</a>`)
        .join("")}</div>`
    )
    .join("");
  box.querySelectorAll("a").forEach((a) => {
    a.addEventListener("click", (e) => {
      e.preventDefault();
      stack.length = 0;
      stack.push(a.dataset.page);
      render();
    });
  });
}

window.addEventListener("DOMContentLoaded", () => {
  buildNav();
  const hash = location.hash.replace("#", "");
  if (hash === "shops" || hash === "entry") {
    stack[0] = "shop-home";
  } else if (hash && document.getElementById(hash)) {
    stack[0] = hash;
  }
  document.getElementById("btn-marks").addEventListener("click", toggleMarks);
  const noticeOk = document.getElementById("notice-ok");
  if (noticeOk) noticeOk.addEventListener("click", dismissHomeNotice);
  const noticeReplay = document.getElementById("btn-notice");
  if (noticeReplay) noticeReplay.addEventListener("click", replayHomeNotice);
  dropBanner();
  dropBookings();
  document.body.addEventListener("click", (e) => {
    const t = e.target.closest("[data-go]");
    if (t) {
      e.preventDefault();
      go(t.dataset.go);
    }
    const b = e.target.closest("[data-back]");
    if (b) back();
    const v = e.target.closest("[data-variant-btn]");
    if (v) {
      shopVariant = v.dataset.variantBtn;
      go("shop-home", true);
    }
    const s = e.target.closest("[data-status-btn]");
    if (s) {
      orderStatus = s.dataset.statusBtn;
      go("order-detail", true);
    }
    const pack = e.target.closest("[data-pack]");
    if (pack) {
      document.querySelectorAll(".pack").forEach((p) => p.classList.toggle("on", p === pack));
      const pay = document.querySelector("#recharge .bar .btn");
      if (pay) pay.textContent = `立即充值 ¥${pack.dataset.pack}`;
    }
    const tab = e.target.closest("[data-tab]");
    if (tab) {
      e.preventDefault();
      switchTab(tab.dataset.tab);
    }
  });
  render();
});
