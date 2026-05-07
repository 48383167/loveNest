import AMapLoader from '@amap/amap-jsapi-loader'

const AMAP_KEY = process.env.VUE_APP_AMAP_KEY
const AMAP_SECURITY_CODE = process.env.VUE_APP_AMAP_SECURITY_CODE

let amapPromise = null

export function hasAmapConfig() {
  return Boolean(AMAP_KEY && AMAP_SECURITY_CODE)
}

export function loadAmap(plugins = []) {
  if (!hasAmapConfig()) {
    return Promise.reject(new Error('缺少高德地图 Key 或安全密钥'))
  }

  window._AMapSecurityConfig = {
    securityJsCode: AMAP_SECURITY_CODE
  }

  if (!amapPromise) {
    amapPromise = AMapLoader.load({
      key: AMAP_KEY,
      version: '2.0',
      plugins: []
    })
  }

  return amapPromise.then(AMap => {
    if (!plugins.length) return AMap

    return new Promise((resolve, reject) => {
      AMap.plugin(plugins, () => resolve(AMap), reject)
    })
  })
}
