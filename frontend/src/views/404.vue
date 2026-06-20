<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面未找到</p>
    <router-link to="/elderly" class="not-found__link">
      返回首页
    </router-link>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #ffffff;
}

.not-found h1 {
  margin: 0;
  color: #171717;
  font-size: clamp(5rem, 12vw, 8rem);
  font-weight: 800;
  line-height: 1;
}

.not-found p {
  margin: 1.5rem 0 0;
  color: #737373;
  font-size: 1.5rem;
}

.not-found__link {
  margin-top: 2rem;
  padding: 0.75rem 2rem;
  border: 2px solid #171717;
  border-radius: 999px;
  color: #171717;
  text-decoration: none;
  transition: background .2s ease, color .2s ease;
}

.not-found__link:hover {
  background: #171717;
  color: #ffffff;
}
</style>
