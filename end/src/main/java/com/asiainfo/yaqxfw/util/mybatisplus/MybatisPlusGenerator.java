package com.asiainfo.yaqxfw.util.mybatisplus;


import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;


import java.util.Collections;

/**
 * @author LinPeng
 * @date 2022/8/12
 * @description 代码生成器，用于生成实体类
 */
public class MybatisPlusGenerator {

    /**
     * 代码生成方法，用于生成数据库对应的Java实体类
     */
    public static void generatorCodes(){
        FastAutoGenerator.create("jdbc:mysql://162.14.115.217:3306/sms_project", "root", "root")
                .globalConfig(builder -> {
                    builder.author("LinPeng") // 设置作者
                            .enableSwagger() // 开启 swagger 模式
//                            .fileOverride() // 覆盖已生成文件
                            .outputDir("D://MyDoc//Projects//yaqxfw//src//main//java"); // 指定输出目录
                })
                .packageConfig(builder -> {
                    builder.parent("com.asiainfo") // 设置父包名
                            .moduleName("yaqxfw") // 设置父包模块名
                            .pathInfo(Collections.singletonMap(OutputFile.mapperXml, "D:\\MyDoc\\Projects\\yaqxfw\\src\\main\\resources\\mapper")); // 设置mapperXml生成路径
                })
                .strategyConfig(builder -> {
//                    builder.addInclude("log_sms") ;// 设置需要生成的表名
                    builder.addExclude(""); // 表示生成全部表的
//                            .addTablePrefix("t_", "c_"); // 设置过滤表前缀
                })
//                .templateEngine(new FreemarkerTemplateEngine()) // 使用Freemarker引擎模板，默认的是Velocity引擎模板
                .execute();
    }

    public static void main(String[] args) {
        generatorCodes();
    }

}
