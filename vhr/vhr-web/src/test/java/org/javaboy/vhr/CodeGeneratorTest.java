package org.javaboy.vhr;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.Collections;

public class CodeGeneratorTest {

    @Test
    void generate() {
        String project = System.getenv("VHR_CODEGEN_PROJECT");
        String host = System.getenv().getOrDefault("VHR_DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("VHR_DB_PORT", "3306");
        String database = System.getenv().getOrDefault("VHR_DB_NAME", "vhr2024");
        String username = System.getenv().getOrDefault("VHR_DB_USERNAME", "root");
        String password = System.getenv("VHR_DB_PASSWORD");
        Assumptions.assumeTrue(Boolean.getBoolean("run.generator") && project != null && password != null,
                "手动运行：设置 VHR_CODEGEN_PROJECT / VHR_DB_PASSWORD 并添加 -Drun.generator=true");

        FastAutoGenerator.create(
                        "jdbc:mysql://" + host + ":" + port + "/" + database + "?serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true",
                        username, password)
                .globalConfig(b -> b
                        .author("javaboy")
                        .outputDir(project + "/vhr-framework/src/main/java")
                        .commentDate("yyyy-MM-dd")
                        .dateType(DateType.TIME_PACK)
                        .disableOpenDir())
                .packageConfig(b -> b
                        .parent("org.javaboy.vhr.framework")
                        .entity("entity")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .controller("controller")
                        .pathInfo(Collections.singletonMap(
                                OutputFile.xml,
                                project + "/vhr-framework/src/main/resources/mapper")))
                .strategyConfig(b -> b
                        .addInclude("oplog")
                        .mapperBuilder()
                        .enableBaseResultMap()
                        .enableBaseColumnList()
                        .serviceBuilder()
                        .formatServiceFileName("I%sService")
                        .formatServiceImplFileName("%sServiceImpl")
                        .controllerBuilder()
                        .enableRestStyle())
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}
