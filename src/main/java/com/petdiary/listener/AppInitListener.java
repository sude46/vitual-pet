package com.petdiary.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 启动监听器：初始化上传目录（体现 Listener 基础能力）
 */
public class AppInitListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppInitListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String base = System.getProperty("catalina.base");
        Path uploadDir = base == null
                ? Paths.get(System.getProperty("java.io.tmpdir"), "petdiary-uploads")
                : Paths.get(base, "petdiary-uploads");
        try {
            Files.createDirectories(uploadDir);
            log.info("上传目录已就绪：{}", uploadDir.toAbsolutePath());
        } catch (IOException e) {
            log.error("创建上传目录失败：{}", uploadDir, e);
        }
        log.info("虚拟宠物养成与日记系统启动完成");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("虚拟宠物养成与日记系统已停止");
    }
}
