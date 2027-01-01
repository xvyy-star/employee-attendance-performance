export const ClearReactiveObj = (obj) => {
    Object.keys(obj).forEach(key => {
        if (typeof obj[key] === 'object') {
            delete obj[key];
            // ClearReactiveObj(obj[key]); // 递归清空嵌套对象
        } else {
            // obj[key] = ''; // 字符串属性设置为空字符串
            delete obj[key];
        }
    });
}
export const GetImageUrl = (folder, name) => {
    return new URL(`/src/assets/${folder}/${name}`, import.meta.url).href
}
// 获取单个随机
export const GetRandom = (arr) => {
    if (arr.length === 0) return null; // 如果数组为空，返回null
    const index = Math.floor(Math.random() * arr.length); // 生成随机索引
    return arr[index]; // 返回随机元素
}
/**
 * 从数组中随机获取指定条数的不重复数据
 * @param {Array} arr - 源数据数组
 * @param {number} count - 需要返回的数据条数（默认返回1条）
 * @returns {Array} 包含指定条数随机数据的新数组（若源数组长度不足，返回所有数据）
 */
export const GetRandoms = (arr, count = 1) => {
      // 边界处理：非数组参数返回空数组
  if (!Array.isArray(arr)) {
    console.warn('传入的源数据不是数组');
    return [];
  }

  // 处理数量参数：确保是正整数，且不超过源数组长度
  const validCount = Math.min(
    Math.max(1, Math.floor(Number(count) || 1)), // 确保至少返回1条，且为整数
    arr.length
  );

  // 数组长度不足时，返回原数组的浅拷贝
  if (arr.length <= validCount) {
    return [...arr];
  }

  // 复制数组避免修改原数组，通过打乱顺序后取前N条实现随机
  const shuffled = [...arr].sort(() => Math.random() - 0.5);
  return shuffled.slice(0, validCount);
}

