<template>
  <footer class="footer">
    <div class="footer-content">
      <div class="footer-section footer-left">
        <h3 class="footer-title">华师校园交流互助平台</h3>
        <p class="footer-desc">华南师范大学校内专属贴吧式论坛互助平台，面向校内师生提供全场景校园交流服务</p>
      </div>
      <div class="footer-section footer-center">
        <h4 class="section-title">相关链接</h4>
        <ul class="footer-links">
          <li><a href="#">关于我们</a></li>
          <li><a href="https://github.com/jessezen/scnu-campus-community" target="_blank" rel="noreferrer">GitHub</a></li>
          <li><a href="https://github.com/jessezen/scnu-campus-community" target="_blank" rel="noreferrer">源码仓库</a></li>
          <li><a href="https://github.com/jessezen/scnu-campus-community" target="_blank" rel="noreferrer">联系方式</a></li>
        </ul>
      </div>
      <div class="footer-section footer-right">
        <h4 class="section-title">关注我们</h4>
        <div class="social-links">
          <a href="#" class="social-item">微信公众号</a>
          <a href="#" class="social-item">微博</a>
          <a href="#" class="social-item">Bilibili</a>
        </div>
      </div>
    </div>
    <div class="footer-bottom">
      <p>© 2026 华师校园交流互助平台 版权所有</p>
    </div>
  </footer>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.footer {
  background-color: #2A2D34;
  color: #B8B8B8;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr;
  gap: 40px;
}

.footer-section {
  .footer-title {
    color: white;
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 12px;
  }

  .footer-desc {
    font-size: 14px;
    line-height: 1.6;
    color: #888;
  }

  .section-title {
    color: white;
    font-size: 15px;
    font-weight: 500;
    margin-bottom: 16px;
  }
}

.footer-links {
  li {
    margin-bottom: 10px;

    a {
      color: #B8B8B8;
      font-size: 14px;
      transition: color 0.3s;

      &:hover {
        color: #E63946;
      }
    }
  }
}

.social-links {
  display: flex;
  flex-direction: column;
  gap: 10px;

  .social-item {
    color: #B8B8B8;
    font-size: 14px;
    transition: color 0.3s;

    &:hover {
      color: #E63946;
    }
  }
}

.footer-bottom {
  border-top: 1px solid #3A3D44;
  padding: 20px;
  text-align: center;
  font-size: 13px;
  color: #666;
}

@media (max-width: 768px) {
  .footer-content {
    grid-template-columns: 1fr;
    gap: 30px;
    padding: 30px 20px;
  }
}
</style>
