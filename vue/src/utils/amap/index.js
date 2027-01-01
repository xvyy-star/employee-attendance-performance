const AMAP_SCRIPT_ID = 'amap-js-sdk'

let amapPromise = null

const createError = (message, code) => {
    const error = new Error(message)
    error.code = code
    return error
}

export const AMAP_KEY_MISSING = 'AMAP_KEY_MISSING'

export const hasAmapKey = () => Boolean(import.meta.env.VITE_AMAP_KEY?.trim())

export const loadAmapSdk = async () => {
    const key = import.meta.env.VITE_AMAP_KEY?.trim()
    const securityJsCode = import.meta.env.VITE_AMAP_SECURITY_JS_CODE?.trim()
    if (!key) {
        throw createError('未配置高德地图 Key，请先设置 VITE_AMAP_KEY。', AMAP_KEY_MISSING)
    }

    if (window.AMap) {
        return window.AMap
    }

    if (securityJsCode) {
        window._AMapSecurityConfig = {
            ...(window._AMapSecurityConfig || {}),
            securityJsCode,
        }
    }

    if (amapPromise) {
        return amapPromise
    }

    amapPromise = new Promise((resolve, reject) => {
        const existingScript = document.getElementById(AMAP_SCRIPT_ID)
        if (existingScript) {
            existingScript.addEventListener('load', () => resolve(window.AMap), { once: true })
            existingScript.addEventListener('error', () => reject(createError('高德地图脚本加载失败。')), { once: true })
            return
        }

        const script = document.createElement('script')
        script.id = AMAP_SCRIPT_ID
        script.type = 'text/javascript'
        script.src = `https://webapi.amap.com/maps?v=2.0&key=${encodeURIComponent(key)}&plugin=AMap.Geocoder,AMap.Geolocation`
        script.async = true
        script.onload = () => {
            if (!window.AMap) {
                reject(createError('高德地图脚本加载完成，但 AMap 对象不可用。'))
                return
            }
            resolve(window.AMap)
        }
        script.onerror = () => reject(createError('高德地图脚本加载失败，请检查网络或 Key 配置。'))
        document.head.appendChild(script)
    }).catch((error) => {
        amapPromise = null
        throw error
    })

    return amapPromise
}

export const createGeocoder = async () => {
    const AMap = await loadAmapSdk()
    return new Promise((resolve, reject) => {
        AMap.plugin(['AMap.Geocoder'], () => {
            try {
                const geocoder = new AMap.Geocoder({
                    radius: 1000,
                    extensions: 'all',
                })
                resolve(geocoder)
            } catch (error) {
                reject(error)
            }
        })
    })
}

export const reverseGeocode = async (longitude, latitude) => {
    const geocoder = await createGeocoder()
    return new Promise((resolve, reject) => {
        geocoder.getAddress([longitude, latitude], (status, result) => {
            if (status === 'complete' && result?.info === 'OK' && result?.regeocode) {
                resolve(result.regeocode)
                return
            }
            reject(createError('地址解析失败，请稍后重试。'))
        })
    })
}
