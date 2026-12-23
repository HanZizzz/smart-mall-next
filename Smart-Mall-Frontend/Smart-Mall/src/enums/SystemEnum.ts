import { ref } from 'vue';

const date = new Date();

// 当前年份
const year = date.getFullYear();


// 倒计时目标时间（2026年9月20日）
const targetDate = new Date('2026-09-20 00:00:00').getTime();

// 倒计时数据
const countdown = ref({
  days: 0,
  hours: 0,
  minutes: 0,
  seconds: 0
});

let timer: number;

const updateCountdown = () => {
  const now = Date.now();
  const diff = targetDate - now;

  if (diff <= 0) {
    clearInterval(timer);
    return;
  }

  countdown.value = {
    days: Math.floor(diff / (1000 * 60 * 60 * 24)),
    hours: Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)),
    minutes: Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60)),
    seconds: Math.floor((diff % (1000 * 60)) / 1000)
  };
};

// 提供一个初始化函数，供组件调用
const startCountdown = () => {
  updateCountdown();
  timer = setInterval(updateCountdown, 1000);
};

// 提供一个清理函数，供组件调用
const stopCountdown = () => {
  clearInterval(timer);
};




export {
  year,
  targetDate,
  countdown,
  startCountdown,
  stopCountdown
}
