<template>
  <footer class="footer">
    <div class="container">
      <el-row :gutter="60" class="footer-grid">
        <el-col :span="8" :xs="24" :md="8">
          <div class="footer-brand">
            <h2 class="footer-logo">SmartMall</h2>
            <p class="footer-description">
              Curated home decor for the modern lifestyle. Handcrafted with passion,
              designed for living.
            </p>
            <div class="social-links">
              <el-button class="social-btn">
                <el-icon><Share /></el-icon>
              </el-button>
              <el-button class="social-btn">
                <el-icon><Message /></el-icon>
              </el-button>
              <el-button class="social-btn">
                <el-icon><Link /></el-icon>
              </el-button>
              <el-button class="social-btn">
                <el-icon><Star /></el-icon>
              </el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="4" :xs="12" :md="4">
          <div class="footer-links">
            <h4>Shop</h4>
            <el-link :underline="'never'" href="#">All Products</el-link>
            <el-link :underline="'never'" href="#">New Arrivals</el-link>
            <el-link :underline="'never'" href="#">Featured</el-link>
            <el-link :underline="'never'" href="#">Sale</el-link>
          </div>
        </el-col>
        <el-col :span="4" :xs="12" :md="4">
          <div class="footer-links">
            <h4>Customer Service</h4>
            <el-link :underline="'never'" href="#">Contact Us</el-link>
            <el-link :underline="'never'" href="#">FAQ</el-link>
            <el-link :underline="'never'" href="#">Shipping Policy</el-link>
            <el-link :underline="'never'" href="#">Returns & Refunds</el-link>
          </div>
        </el-col>
        <el-col :span="8" :xs="24" :md="8">
          <div class="footer-contact">
            <h4>Contact</h4>
            <p>
              <el-icon><Location /></el-icon> 123 Decor Street, New York, NY 10001
            </p>
            <p>
              <el-icon><Phone /></el-icon> +1 (555) 123-4567
            </p>
            <p>
              <el-icon><Message /></el-icon> info@smartmall.com
            </p>
          </div>
        </el-col>
      </el-row>
      <div class="footer-bottom">
        <div class="copyright">© {{ year }} SmartMall. All rights reserved.</div>
        <div class="payment-methods">
          <el-tag size="small">Visa</el-tag>
          <el-tag size="small">Mastercard</el-tag>
          <el-tag size="small">PayPal</el-tag>
          <el-tag size="small">Apple Pay</el-tag>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
import {
  Share,
  Star,
  Message,
  Link,
  Location,
  Phone,
  CreditCard,
  Money,
} from "@element-plus/icons-vue";
import { year } from "@/enums/SystemEnum";

// const year = new Date().getFullYear();
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

/* 页脚样式 */
.footer {
  background: $color-background;
  padding: 80px 0 30px;

  .container {
    max-width: $container-max-width;
    margin: 0 auto;
    padding: 0 $container-padding;
    width: 100%;
    box-sizing: border-box;

    @media (max-width: $breakpoint-sm) {
      padding: 0 $container-padding-sm;
    }

    @media (max-width: $breakpoint-xs) {
      padding: 0 $container-padding-xs;
    }
  }

  .footer-grid {
    margin-bottom: 60px;
  }

  .footer-brand {
    .footer-logo {
      font-size: 28px;
      font-weight: 600;
      color: $color-text;
      margin-bottom: 20px;
    }

    .footer-description {
      font-size: 14px;
      color: $color-text-secondary;
      line-height: 1.8;
      margin-bottom: 24px;
    }

    .social-links {
      display: flex;
      align-items: center;
      justify-content: flex-start;
      gap: 12px;

      .social-btn {
        width: 40px;
        height: 40px;
        padding: 0;
        background: white;
        border: 1px solid rgba($color-text, 0.1);
        color: $color-text;
        transition: all 0.3s ease;
        border-radius: 50%;
        display: inline-flex;
        align-items: center;
        justify-content: center;

        &:hover {
          background: $color-primary;
          border-color: $color-primary;
          color: white;
        }
      }
    }
  }

  .footer-links {
    h4 {
      font-size: 16px;
      font-weight: 600;
      color: $color-text;
      margin-bottom: 20px;
    }

    .el-link {
      display: block;
      font-size: 14px;
      color: $color-text-secondary;
      margin-bottom: 12px;
      transition: color 0.3s ease;

      &:hover {
        color: $color-primary;
      }
    }
  }

  .footer-contact {
    h4 {
      font-size: 16px;
      font-weight: 600;
      color: $color-text;
      margin-bottom: 20px;
    }

    p {
      font-size: 14px;
      color: $color-text-secondary;
      line-height: 1.8;
      margin-bottom: 8px;
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .footer-bottom {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 30px;
    border-top: 1px solid rgba($color-text, 0.1);

    .copyright {
      font-size: 14px;
      color: $color-text-muted;
    }

    .payment-methods {
      display: flex;
      align-items: center;
      gap: 12px;

      .el-tag {
        background: white;
        border: 1px solid rgba($color-text, 0.1);
        color: $color-text-secondary;
      }
    }
  }

  /* 响应式设计 */
  @media (max-width: $breakpoint-sm) {
    .footer-grid {
      margin-bottom: 40px;
    }

    .footer-brand {
      text-align: center;

      .social-links {
        justify-content: center;
      }
    }

    .footer-links {
      text-align: center;

      h4 {
        text-align: center;
      }
    }

    .footer-contact {
      text-align: center;

      h4 {
        text-align: center;
      }

      p {
        justify-content: center;
      }
    }

    .footer-bottom {
      flex-direction: column;
      gap: 20px;
      text-align: center;
    }
  }

  @media (max-width: 360px) {
    padding: 40px 0 15px;

    .footer-grid {
      margin-bottom: 20px;
    }

    .footer-brand {
      .footer-logo {
        font-size: 22px;
        margin-bottom: 12px;
      }

      .footer-description {
        font-size: 12px;
        margin-bottom: 16px;
      }

      .social-links {
        gap: 8px;

        .social-btn {
          width: 32px;
          height: 32px;
          padding: 0;
          border-radius: 50%;
          display: inline-flex;
          align-items: center;
          justify-content: center;
        }
      }
    }

    .footer-links {
      h4 {
        font-size: 14px;
        margin-bottom: 12px;
      }

      .el-link {
        font-size: 12px;
        margin-bottom: 8px;
      }
    }

    .footer-contact {
      h4 {
        font-size: 14px;
        margin-bottom: 12px;
      }

      p {
        font-size: 12px;
        margin-bottom: 4px;
      }
    }

    .footer-bottom {
      padding-top: 15px;

      .copyright {
        font-size: 11px;
      }

      .payment-methods {
        gap: 6px;

        .el-tag {
          font-size: 11px;
        }
      }
    }
  }

  @media (max-width: $breakpoint-xs) {
    padding: 60px 0 20px;

    .footer-grid {
      margin-bottom: 30px;
    }

    .footer-brand {
      .footer-logo {
        font-size: 24px;
        margin-bottom: 16px;
      }

      .footer-description {
        font-size: 13px;
        margin-bottom: 20px;
      }

      .social-links {
        gap: 10px;

        .social-btn {
          width: 36px;
          height: 36px;
          padding: 0;
          border-radius: 50%;
          display: inline-flex;
          align-items: center;
          justify-content: center;
        }
      }
    }

    .footer-links {
      h4 {
        font-size: 15px;
        margin-bottom: 16px;
      }

      .el-link {
        font-size: 13px;
        margin-bottom: 10px;
      }
    }

    .footer-contact {
      h4 {
        font-size: 15px;
        margin-bottom: 16px;
      }

      p {
        font-size: 13px;
        margin-bottom: 6px;
      }
    }

    .footer-bottom {
      padding-top: 20px;

      .copyright {
        font-size: 12px;
      }

      .payment-methods {
        gap: 8px;

        .el-tag {
          font-size: 12px;
        }
      }
    }
  }

  @media (max-width: 360px) {
    padding: 40px 0 15px;

    .footer-grid {
      margin-bottom: 20px;
    }

    .footer-brand {
      .footer-logo {
        font-size: 22px;
        margin-bottom: 12px;
      }

      .footer-description {
        font-size: 12px;
        margin-bottom: 16px;
      }

      .social-links {
        gap: 8px;

        .social-btn {
          width: 32px;
          height: 32px;
        }
      }
    }

    .footer-links {
      h4 {
        font-size: 14px;
        margin-bottom: 12px;
      }

      .el-link {
        font-size: 12px;
        margin-bottom: 8px;
      }
    }

    .footer-contact {
      h4 {
        font-size: 14px;
        margin-bottom: 12px;
      }

      p {
        font-size: 12px;
        margin-bottom: 4px;
      }
    }

    .footer-bottom {
      padding-top: 15px;

      .copyright {
        font-size: 11px;
      }

      .payment-methods {
        gap: 6px;

        .el-tag {
          font-size: 11px;
        }
      }
    }
  }
}
</style>
