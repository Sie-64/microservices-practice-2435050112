const slideCount = 9;
const slidePath = (number) => `slides/slide-${String(number).padStart(2, "0")}.png`;

const elements = {
  viewer: document.querySelector("#viewer"),
  stage: document.querySelector("#stage"),
  slideFrame: document.querySelector("#slideFrame"),
  currentSlide: document.querySelector("#currentSlide"),
  currentNumber: document.querySelector("#currentNumber"),
  totalNumber: document.querySelector("#totalNumber"),
  previousButton: document.querySelector("#previousButton"),
  nextButton: document.querySelector("#nextButton"),
  pagerPrevious: document.querySelector("#pagerPrevious"),
  pagerNext: document.querySelector("#pagerNext"),
  progressBar: document.querySelector("#progressBar"),
  slideDots: document.querySelector("#slideDots"),
  overview: document.querySelector("#overview"),
  overviewGrid: document.querySelector("#overviewGrid"),
  overviewButton: document.querySelector("#overviewButton"),
  closeOverviewButton: document.querySelector("#closeOverviewButton"),
  fullscreenButton: document.querySelector("#fullscreenButton"),
};

let currentIndex = 0;
let touchStartX = null;
let messageTimer = null;
const preloaded = new Set();

function parseLocation() {
  const match = window.location.hash.match(/^#(\d+)$/);
  if (!match) return 0;
  return Math.min(slideCount, Math.max(1, Number(match[1]))) - 1;
}

function preloadAround(index) {
  [index - 1, index, index + 1].forEach((candidate) => {
    if (candidate < 0 || candidate >= slideCount || preloaded.has(candidate)) return;
    const image = new Image();
    image.src = slidePath(candidate + 1);
    preloaded.add(candidate);
  });
}

function updateButtons(index) {
  const atStart = index === 0;
  const atEnd = index === slideCount - 1;
  elements.previousButton.disabled = atStart;
  elements.pagerPrevious.disabled = atStart;
  elements.nextButton.disabled = atEnd;
  elements.pagerNext.disabled = atEnd;
}

function updateDots(index) {
  [...elements.slideDots.children].forEach((dot, dotIndex) => {
    dot.classList.toggle("is-active", dotIndex === index);
    dot.setAttribute("aria-current", dotIndex === index ? "page" : "false");
  });
}

function updateOverview(index) {
  [...elements.overviewGrid.children].forEach((card, cardIndex) => {
    card.classList.toggle("is-active", cardIndex === index);
  });
}

function showSlide(index, options = {}) {
  const nextIndex = Math.min(slideCount - 1, Math.max(0, index));
  if (nextIndex === currentIndex && !options.force) return;

  currentIndex = nextIndex;
  const pageNumber = currentIndex + 1;
  const nextSource = slidePath(pageNumber);
  elements.slideFrame.classList.add("is-changing", "is-loading");

  const image = new Image();
  image.onload = () => {
    elements.currentSlide.src = nextSource;
    elements.currentSlide.alt = `智驾伴侣期中项目汇报，第 ${pageNumber} 页`;
    elements.slideFrame.classList.remove("is-changing", "is-loading");
  };
  image.onerror = () => {
    elements.slideFrame.classList.remove("is-changing", "is-loading");
  };
  image.src = nextSource;

  elements.currentNumber.textContent = String(pageNumber).padStart(2, "0");
  elements.progressBar.style.width = `${(pageNumber / slideCount) * 100}%`;
  updateButtons(currentIndex);
  updateDots(currentIndex);
  updateOverview(currentIndex);
  preloadAround(currentIndex);

  const nextHash = `#${pageNumber}`;
  if (window.location.hash !== nextHash) {
    window.history.replaceState(null, "", nextHash);
  }
}

function goPrevious() {
  showSlide(currentIndex - 1);
}

function goNext() {
  showSlide(currentIndex + 1);
}

function openOverview() {
  elements.overview.classList.add("is-open");
  elements.overview.setAttribute("aria-hidden", "false");
  elements.closeOverviewButton.focus();
}

function closeOverview() {
  elements.overview.classList.remove("is-open");
  elements.overview.setAttribute("aria-hidden", "true");
  elements.overviewButton.focus();
}

function toggleOverview() {
  if (elements.overview.classList.contains("is-open")) {
    closeOverview();
  } else {
    openOverview();
  }
}

async function toggleFullscreen() {
  try {
    if (!document.fullscreenElement) {
      await elements.viewer.requestFullscreen();
    } else {
      await document.exitFullscreen();
    }
  } catch {
    // Browsers can block fullscreen outside a direct user gesture.
  }
}

function makeDot(index) {
  const dot = document.createElement("button");
  dot.type = "button";
  dot.className = "slide-dot";
  dot.setAttribute("aria-label", `跳到第 ${index + 1} 页`);
  dot.addEventListener("click", () => showSlide(index));
  return dot;
}

function makeOverviewCard(index) {
  const card = document.createElement("button");
  card.type = "button";
  card.className = "overview-card";
  card.setAttribute("aria-label", `打开第 ${index + 1} 页`);

  const imageWrap = document.createElement("span");
  imageWrap.className = "overview-image-wrap";

  const image = document.createElement("img");
  image.src = slidePath(index + 1);
  image.alt = "";
  image.loading = index > 2 ? "lazy" : "eager";
  image.draggable = false;
  imageWrap.append(image);

  const label = document.createElement("span");
  label.className = "overview-label";

  const labelText = document.createElement("span");
  labelText.textContent = `第 ${String(index + 1).padStart(2, "0")} 页`;

  const labelArrow = document.createElement("strong");
  labelArrow.textContent = "打开";

  label.append(labelText, labelArrow);
  card.append(imageWrap, label);
  card.addEventListener("click", () => {
    showSlide(index);
    closeOverview();
  });
  return card;
}

function bindEvents() {
  elements.previousButton.addEventListener("click", goPrevious);
  elements.nextButton.addEventListener("click", goNext);
  elements.pagerPrevious.addEventListener("click", goPrevious);
  elements.pagerNext.addEventListener("click", goNext);
  elements.overviewButton.addEventListener("click", openOverview);
  elements.closeOverviewButton.addEventListener("click", closeOverview);
  elements.fullscreenButton.addEventListener("click", toggleFullscreen);

  elements.overview.addEventListener("click", (event) => {
    if (event.target === elements.overview) closeOverview();
  });

  window.addEventListener("hashchange", () => {
    showSlide(parseLocation(), { force: true });
  });

  window.addEventListener("keydown", (event) => {
    const overviewOpen = elements.overview.classList.contains("is-open");
    if (event.key === "Escape" && overviewOpen) {
      closeOverview();
      return;
    }

    if (!overviewOpen) {
      if (event.key === "ArrowLeft" || event.key === "PageUp") {
        event.preventDefault();
        goPrevious();
        return;
      }
      if (event.key === "ArrowRight" || event.key === "PageDown" || event.key === " ") {
        event.preventDefault();
        goNext();
        return;
      }
    }

    if (event.key === "Home") {
      event.preventDefault();
      showSlide(0);
      return;
    }
    if (event.key === "End") {
      event.preventDefault();
      showSlide(slideCount - 1);
      return;
    }
    if (event.key.toLowerCase() === "o") {
      event.preventDefault();
      toggleOverview();
      return;
    }
    if (event.key.toLowerCase() === "f") {
      event.preventDefault();
      toggleFullscreen();
    }
  });

  elements.stage.addEventListener(
    "touchstart",
    (event) => {
      touchStartX = event.changedTouches[0]?.clientX ?? null;
    },
    { passive: true },
  );

  elements.stage.addEventListener(
    "touchend",
    (event) => {
      if (touchStartX === null) return;
      const deltaX = (event.changedTouches[0]?.clientX ?? touchStartX) - touchStartX;
      touchStartX = null;
      if (Math.abs(deltaX) < 48) return;
      if (deltaX > 0) goPrevious();
      else goNext();
    },
    { passive: true },
  );

  document.addEventListener("fullscreenchange", () => {
    elements.fullscreenButton.setAttribute(
      "aria-label",
      document.fullscreenElement ? "退出全屏" : "全屏",
    );
    clearTimeout(messageTimer);
    messageTimer = setTimeout(() => window.dispatchEvent(new Event("resize")), 50);
  });
}

function initialize() {
  elements.totalNumber.textContent = String(slideCount).padStart(2, "0");
  for (let index = 0; index < slideCount; index += 1) {
    elements.slideDots.append(makeDot(index));
    elements.overviewGrid.append(makeOverviewCard(index));
  }
  bindEvents();
  showSlide(parseLocation(), { force: true });
}

initialize();
