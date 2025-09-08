async function getVapidKey() {
  const res = await fetch('http://localhost:8080/api/push/vapidPublicKey');
  const { key } = await res.json();
  return key;
}

function urlBase64ToUint8Array(base64String) {
  const padding = '='.repeat((4 - base64String.length % 4) % 4);
  const base64 = (base64String + padding).replace(/-/g, '+').replace(/_/g, '/');
  const raw = atob(base64);
  const output = new Uint8Array(raw.length);
  for (let i = 0; i < raw.length; ++i) output[i] = raw.charCodeAt(i);
  return output;
}

async function enablePush() {
  if (!('serviceWorker' in navigator) || !('PushManager' in window)) {
    alert('이 브라우저는 푸시를 지원하지 않습니다.');
    return;
  }
  const reg = await navigator.serviceWorker.register('/sw.js');
  const perm = await Notification.requestPermission();
  if (perm !== 'granted') {
    alert('알림 권한 거부됨');
    return;
  }
  const vapid = await getVapidKey();
  const sub = await reg.pushManager.subscribe({
    userVisibleOnly: true,
    applicationServerKey: urlBase64ToUint8Array(vapid)
  });
  await fetch('http://localhost:8080/api/push/subscribe', {
    method: 'POST',
    headers: {'Content-Type':'application/json'},
    body: JSON.stringify(sub)
  });
  alert('구독 완료');
}

async function sendTest() {
  await fetch('http://localhost:8080/api/push/test?userId=1', { method: 'POST' });
  alert('서버에서 푸시 전송 시도');
}

document.getElementById('enable').addEventListener('click', enablePush);
document.getElementById('test').addEventListener('click', sendTest);
