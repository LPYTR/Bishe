package com.asiainfo.yaqxfw.enums;

public enum DefaultAuthContent {
    //
    SKTJ("实况统计" ,"1"),
    TQLD("天气雷达", "2"),
    YLJCBJ("雨量监测报警","3"),
    QWJCBJ("气温监测报警","4"),
    SDSK("闪电实况","5"),
    YLSKYB("雨量实况预报","6"),
    WXYT("卫星云图","7"),

    //
    DZDYL("地灾点雨量","8"),
    DZYLYJ("（地灾）雨量预警","9"),
    SHWXQYL("山洪危险区雨量","10"),
    SHYLYJ("（山洪）雨量预警","11"),
    YLSKYYB("雨量实况与预报","12"),
    ONEHYLYBT("1h雨量预报图","13"),
    ZTHYLYBT("0-2h雨量预报图","14"),
    TFXSYB("24小时预报","15"),
    WLSTYB("未来三天预报","16"),
    SEVENTYB("7天预报","17"),
    YSQYB("延伸期预报","18"),
    TENTYB("10天预报","19"),
    GWDWYB("高危点位预报","20"),
    THREETYB("3天预报","21"),

    //
    LYYB("流域预报","22"),
    QXYB("区县预报","23"),
    ZB("周报","24"),
    YB("月报","25"),
    DZZB("电站周报","26"),
    DZXB("电站旬报","27"),
    DZYB("电站月报","28"),
    KQWRKSQXTJD("空气污染扩散气象条件等","29"),
    YLYBFBT("雨量预报分布图","31"),
    DSLJTQYB("短时临近天气预报","32"),
    QXXXKB("气象信息快报","33"),
    ZDQXXXZB("重大气象信息专报","34"),

    //
    DZZHQXFXDJYB("地质灾害气象风险等级预报","35"),
    SHZHQXFXDJYB("山洪灾害气象风险等级预报","36"),
    DQLJTQYB("短期临近天气预报","37"),
    YLXB("雨量现报","38"),
    ZYTQYB("专业天气预报","39"),
    YQKB("雨情快报","40"),
    DLYB("短临预报","41"),
    XXKB("信息快报","42"),
    ZHYJ("灾害预警","43"),
    YJXH("预警信号","44"),

    //
    DZYJHZ("地灾预警回执","45"),
    SHYJHZ("山洪预警回执","46"),
    JSDLHZDZ("降水短临回执（地灾）","47"),
    JSDLHZSH("降水短临回执（山洪）","48"),
    BYYJHZDZ("暴雨预警回执（地灾）","49"),
    BYYJHZSH("暴雨预警回执（山洪）","50"),
    BHLTJ("闭环率统计","51"),
    ELTQYJ("恶劣天气预警","52"),
    WLTHREETSLHXDJYB("未来3天森林火险等级预报","53"),
    WLTENTSLHXDJYB("未来10天森林火险等级预报","54"),
    SLHXDJYBYB("森林火险等级预报（预报）","55"),
    //
    YJJSGL("预警接收管理","56"),
    ZHDXXGL("灾害点信息管理","57"),
    YLBJ("雨量报警", "58"),
    TQSK("天气实况","59"),
    QXSK("气象实况","60"),
    YLSKCX("雨量实况查询","61"),
    SGXCYLYB("施工现场雨量预报","62"),
    JJSSDSGZYTQYB("夹金山隧道施工专业天气预报","63"),
    SLHXQXDJYB("森林火险气象等级预报","64"),
    QYLFYLSK("区域联防雨量实况", "65");


    private String name;

    private String num;

    public String getName() {
        return name;
    }

    public String getNum() {
        return num;
    }

    DefaultAuthContent(String name, String num) {
        this.name = name;
        this.num = num;
    }
}
