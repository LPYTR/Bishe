// 负氧离子站点映射配置
export const NEGATIVE_ION_MAPPINGS = {
  '芦山县猴山飞瀑景区': { devicename: '芦山猴飞', tourismName: '大川' },
  '芦山县龙门溶洞景区监测站': { devicename: '芦山溶洞', tourismName: '芦山溶洞' },
  '荥经县花滩电站大坝': { devicename: '花滩电站', tourismName: '花滩' },
  '荥经县龙苍沟风景区': { devicename: '龙苍沟', tourismName: '龙苍沟' },
  '汉源县气象局大气负氧离子监测站': { devicename: '汉源县气象局', tourismName: '汉源县城' },
  '汉源县九襄镇大气负氧离子监测站': { devicename: '汉源九襄', tourismName: '花海果乡' },
  '雅安市上里古镇大气负氧离子自动监测站': { devicename: '上里古镇', tourismName: '上里古镇' },
  '雅安市海子山大气负氧离子自动监测站': { devicename: '海子山', tourismName: '海子山' },
  '雅安市气象局观测场大气负氧离子自动监测站': { devicename: '雅安市气象局', tourismName: '金凤山' },
  '雅安市名山区蒙顶山风景区': { devicename: '蒙顶山', tourismName: '蒙顶山' },
  '天全县喇叭河景区大气负（氧）离子监测站': { devicename: '喇叭河', tourismName: '喇叭河' },
  '汉源县人民公园大气负氧离子监测站': { devicename: '汉源人民公园', tourismName: '汉源人民公园' },
  '雅安天全县慈郎湖湿地公园大气负（氧）离子监测站': { devicename: '慈郎湖', tourismName: '慈郎湖' },
  '雅安市名山区建山乡横山村村委会': { devicename: '名山建山', tourismName: '名山建山' }
}

// 风向角度映射配置
export const WIND_DIRECTION_MAPPINGS = [
  { name: '北风', value: [0, 11.25] },
  { name: '北风', value: [348.76, 360] },
  { name: '东北东风', value: [11.26, 33.75] },
  { name: '东北风', value: [33.76, 56.25] },
  { name: '东东北风', value: [56.26, 78.75] },
  { name: '东风', value: [78.76, 101.25] },
  { name: '东东南风', value: [101.26, 123.75] },
  { name: '东南风', value: [123.76, 146.25] },
  { name: '南东南风', value: [146.26, 168.75] },
  { name: '南风', value: [168.76, 191.25] },
  { name: '南西南风', value: [191.26, 213.75] },
  { name: '西南风', value: [213.76, 236.25] },
  { name: '西西南风', value: [236.26, 258.75] },
  { name: '西风', value: [258.76, 281.25] },
  { name: '西西北风', value: [281.26, 303.75] },
  { name: '西北风', value: [303.76, 336.25] },
  { name: '北西北风', value: [336.26, 348.75] }
]

// 预警坐标映射
export const WARNING_COORDS = {
  '荥经': [102.846537, 29.793254],
  '宝兴': [102.810689, 30.377429],
  '石棉': [102.358364, 29.230963],
  '芦山': [102.933618, 30.145077],
  '名山': [103.109238, 30.069837],
  '汉源': [102.650417, 29.344275],
  '天全': [102.77014, 30.055941],
  '经开': [103.134475, 30.055428],
  '雅安': [103.041538, 30.009998]
}

// 景观颜色映射
export const LANDSCAPE_COLORS = {
  '日出': 'rgba(238,121,66,0.8)',
  '日落': 'rgba(244,80,0,0.8)',
  '云海': 'rgba(135,206,255,0.8)',
  '星空': 'rgba(79,79,79,0.8)',
  '雪景': '#58c7fa80'
}
