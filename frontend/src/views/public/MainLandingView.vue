<template>
  <section class="landing">
    <header class="hero">
      <div class="hero-copy">
        <h1>校内一站式打印服务</h1>
        <p>
          无需排队等待，在线上传课件、作业或资料，我们会同步通知合作机主处理。
          管理端支持细粒度权限，让管理员、机主各司其职。
        </p>
        <div class="cta-group">
          <router-link to="/user" class="cta primary">用户立即下单</router-link>
          <router-link to="/owner" class="cta secondary">机主管理入口</router-link>
        </div>
      </div>
      <div class="hero-visual" aria-hidden="true">
        <div class="preview-card">
          <span>今日订单进度</span>
          <strong>24</strong>
          <p>店主实时接单 · 管理端统一监控</p>
        </div>
        <div class="preview-badge">全天候服务</div>
      </div>
    </header>

    <section class="feature-grid">
      <article class="feature-card">
        <h2>快速上传</h2>
        <p>用户可直接上传文件并补充打印需求，无需注册登录。</p>
      </article>
      <article class="feature-card">
        <h2>机主自管理</h2>
        <p>机主登录后仅能查看和维护自己的订单与打印设备。</p>
      </article>
      <article class="feature-card">
        <h2>管理员总览</h2>
        <p>通过专属后台查看全局统计、维护宿舍与设备数据。</p>
      </article>
    </section>

    <section class="steps">
      <h2>工作流程</h2>
      <ol>
        <li><span class="step-index">1</span>用户上传文件并填写打印要求。</li>
        <li><span class="step-index">2</span>系统根据宿舍/区域指派机主。</li>
        <li><span class="step-index">3</span>机主下载文件、打印并配送或等待自取。</li>
      </ol>
    </section>
  </section>
</template>

<script setup>
// static marketing copy
</script>

<style scoped>
.landing {
  display: flex;
  flex-direction: column;
  gap: 64px;
  padding-top: 32px;
  padding-bottom: 64px;
}

.hero {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 48px;
  align-items: center;
}

.hero-copy h1 {
  margin: 0;
  font-size: clamp(2.2rem, 2.5vw + 1.2rem, 3.4rem);
  color: #0f172a;
}

.hero-copy p {
  margin-top: 20px;
  font-size: 1.05rem;
  line-height: 1.7;
  color: #475569;
  max-width: 540px;
}

.cta-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 28px;
}

.cta {
  padding: 14px 24px;
  border-radius: 999px;
  text-decoration: none;
  font-weight: 600;
}

.cta.primary {
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  color: #fff;
  box-shadow: 0 20px 40px rgba(37, 99, 235, 0.2);
}

.cta.secondary {
  color: #1d4ed8;
  background: rgba(37, 99, 235, 0.12);
}

.hero-visual {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}

.preview-card {
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  width: 280px;
  box-shadow: 0 30px 60px rgba(15, 23, 42, 0.18);
  display: flex;
  flex-direction: column;
  gap: 16px;
  text-align: center;
}

.preview-card span {
  font-size: 0.9rem;
  color: #6b7280;
}

.preview-card strong {
  font-size: 3rem;
  color: #1d4ed8;
}

.preview-card p {
  font-size: 0.95rem;
  color: #475569;
}

.preview-badge {
  position: absolute;
  right: 36px;
  bottom: -12px;
  padding: 10px 18px;
  border-radius: 999px;
  background: #0ea5e9;
  color: #f8fafc;
  font-weight: 600;
  box-shadow: 0 18px 30px rgba(14, 165, 233, 0.3);
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 24px;
}

.feature-card {
  background: #fff;
  border-radius: 20px;
  padding: 28px;
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.08);
  border: 1px solid rgba(37, 99, 235, 0.1);
}

.feature-card h2 {
  margin: 0 0 12px;
  color: #1d4ed8;
  font-size: 1.3rem;
}

.feature-card p {
  margin: 0;
  color: #475569;
  line-height: 1.6;
}

.steps {
  background: rgba(37, 99, 235, 0.08);
  border-radius: 24px;
  padding: 32px;
}

.steps h2 {
  margin: 0 0 20px;
  color: #1e3a8a;
}

.steps ol {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 16px;
}

.steps li {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 1rem;
  color: #1f2937;
}

.step-index {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #2563eb;
  color: #fff;
  font-weight: 700;
}

@media (max-width: 1024px) {
  .hero {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
  .hero-visual {
    order: -1;
  }
  .feature-grid {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
}
</style>
