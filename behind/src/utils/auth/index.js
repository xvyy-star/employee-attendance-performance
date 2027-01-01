const { MODE, VITE_WEB_TITLE, VITE_APP_BASE_URL, VITE_STOCKET_BASE_URL } = import.meta.env;
/**
 * 获取系统标题
 * @returns {string}
 */
export const GetAppTitle = () =>{
    // 判断开发环境（一般用于本地代理）
    if (MODE === 'development') {
        return VITE_WEB_TITLE;
    }else {
        return window.Glob.VITE_WEB_TITLE;
    } 
}
/**
 * 获取服务端接口连接地址
 * @returns {string}
 */
export const GetAppApiUrl = () =>{
    // 判断开发环境（一般用于本地代理）
    if (MODE === 'development') {
        return VITE_APP_BASE_URL;
    }else {
        return window.Glob.VITE_APP_BASE_URL;
    }
}
/**
 * 获取websocket连接地址
 * @returns {string|*}
 */
export const GetAppWebsocketUrl = () =>{
    // 判断开发环境（一般用于本地代理）
    if (MODE === 'development') {
        return VITE_STOCKET_BASE_URL;
    }else {
        return window.Glob.VITE_STOCKET_BASE_URL;
    }
}
/**
 * 设置图片访问地址
 * @param {string} 地址
 * @returns {string}
 */
export const SetImgUrl = (img) =>{
    if(img === undefined || img === null) return '';
    if (img.startsWith('http://') || img.startsWith('https://')) {
        return img;
    }
    // 判断开发环境（一般用于本地代理）
    if (MODE === 'development') {
        return `${VITE_APP_BASE_URL}/${img}`;
    }else {
        return `${window.Glob.VITE_APP_BASE_URL}/${img}`;
    }
}
  
  