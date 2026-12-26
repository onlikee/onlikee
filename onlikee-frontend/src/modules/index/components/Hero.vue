<template>
  <div class="index-page">
    <div class="background-root">
      <div class="background-0" aria-hidden="true" />
      <div class="background-1" aria-hidden="true" />
      <div class="background-2" aria-hidden="true" />
      <div class="hero-stage">
        <div class="background-3" aria-hidden="true" />
        <div class="background-4" aria-hidden="true" />
        <div class="background-5" aria-hidden="true" />
        <div class="background-6" aria-hidden="true" />
        <div class="background-7" aria-hidden="true" />
        <div class="background-8" aria-hidden="true" />
        <div class="background-9" aria-hidden="true" />
        <div class="background-10" aria-hidden="true" />
        <div class="background-11" aria-hidden="true" />
        <div class="background-12" aria-hidden="true" />
      </div>
    </div>
    <div class="title">onlikee</div>
  </div>
</template>

<script setup lang="ts"></script>

<style scoped>
.index-page {
  position: relative;
  display: grid;
  place-items: center;
  isolation: isolate;
  height: calc(100svh - var(--header-height));
  overflow: hidden;
}

.background-root {
  position: absolute;
  inset: 0;
  z-index: -1;
  overflow: hidden;
}

.background-0,
.background-1,
.background-2,
.background-3 {
  position: absolute;
  inset: 0;
  background-position: center;
  background-repeat: no-repeat;
  background-size: cover;
}

.hero-stage {
  position: relative;
  margin: 0 auto;
  height: 100%;
  max-width: 1440px;
}

.background-0 {
  z-index: 0;
  background-image: url('../assests/background-0.svg');
}

.background-1 {
  z-index: 1;
  background-image: url('../assests/background-1.svg');
}

.background-2 {
  z-index: 3;
  background-image: url('../assests/background-2.svg');
}
.background-3 {
  z-index: 2;
  background-image: url('../assests/background-3.svg');
}

.background-4,
.background-5,
.background-6,
.background-7,
.background-8,
.background-9,
.background-10,
.background-11,
.background-12 {
  position: absolute;
  background-position: center;
  background-repeat: no-repeat;
  background-size: 100% 100%;
}

.background-4 {
  left: calc(-1 * min(8.255vw, 7.4295rem));
  top: calc(-1 * min(2.95vw, 2.655rem));
  width: min(125vw, 112.5rem);
  aspect-ratio: 2427 / 1503;
  background-image: url('../assests/background-4.svg');
  z-index: 4;
}

.background-5 {
  right: min(30.05vw, 27.045rem);
  top: min(1.5vw, 1.35rem);
  width: min(0.5vw, 0.45rem);
  aspect-ratio: 10 / 537;
  background-image: url('../assests/background-5.svg');
  z-index: 5;
}

.background-6 {
  right: min(20vw, 18rem);
  top: min(13.7vw, 12.33rem);
  width: min(20vw, 18rem);
  aspect-ratio: 355 / 10;
  background-image: url('../assests/background-6.svg');
  z-index: 6;
}

.background-7 {
  right: min(29.76vw, 26.784rem);
  top: min(13.35vw, 12.015rem);
  height: min(1.1vw, 0.99rem);
  width: min(1.1vw, 0.99rem);
  background-image: url('../assests/background-7.svg');
  z-index: 7;
}

.background-8 {
  right: min(34.82vw, 31.338rem);
  top: min(7.2vw, 6.48rem);
  width: min(0.55vw, 0.495rem);
  aspect-ratio: 11 / 135;
  background-image: url('../assests/background-8.svg');
  z-index: 8;
}

.background-9 {
  right: min(29.3vw, 26.37rem);
  top: min(10.3vw, 9.27rem);
  width: min(11.5vw, 10.35rem);
  aspect-ratio: 246 / 11;
  background-image: url('../assests/background-9.svg');
  z-index: 9;
}

.background-10 {
  right: min(34.5vw, 31.05rem);
  top: min(9.925vw, 8.9325rem);
  height: min(1.2vw, 1.08rem);
  width: min(1.2vw, 1.08rem);
  background-image: url('../assests/background-10.svg');
  z-index: 10;
}

.background-11 {
  right: calc(min(29.76vw, 26.784rem) + (min(1.1vw, 0.99rem) - min(4.2vw, 70px)) / 2);
  top: calc(min(13.35vw, 12.015rem) + (min(1.1vw, 0.99rem) - min(4.2vw, 70px)) / 2);
  width: min(4.2vw, 70px);
  aspect-ratio: 1 / 1;
  background-image: url('../assests/background-11.svg');
  z-index: 4;
}

.background-12 {
  right: calc(min(34.5vw, 31.05rem) + (min(1.2vw, 1.08rem) - min(3.6vw, 52px)) / 2);
  top: calc(min(9.925vw, 8.9325rem) + (min(1.2vw, 1.08rem) - min(3.6vw, 52px)) / 2);
  width: min(3.6vw, 52px);
  aspect-ratio: 1 / 1;
  background-image: url('../assests/background-12.svg');
  z-index: 4;
}

.background-5,
.background-8 {
  animation: pulse-vertical 1.6s ease-in-out infinite;
}

.background-6,
.background-9 {
  animation: pulse-horizontal 1.6s ease-in-out infinite;
}

@keyframes pulse-vertical {
  0%,
  100% {
    transform: scaleY(0.8);
  }
  50% {
    transform: scaleY(1);
  }
}

@keyframes pulse-horizontal {
  0%,
  100% {
    transform: scaleX(0.8);
  }
  50% {
    transform: scaleX(1);
  }
}

.title {
  font-family: 'Arial Black', sans-serif;
  font-size: 6rem;
  color: var(--fgColor-onEmphasis);
  text-shadow: 2px 2px 4px
    color-mix(in srgb, var(--fgColor-default) 70%, var(--bgColor-transparent));
  pointer-events: none;
  font-weight: bold;
}

@media (max-width: 768px) {
  .title {
    font-size: 3.5rem;
  }
}
</style>
