package com.hit.web;

import com.hit.seed.DataSeeder;
import com.hit.service.SchedulerService;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppListener implements ServletContextListener {
    private SchedulerService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DataSeeder.seedIfEmpty();
        } catch (Exception e) {
            sce.getServletContext().log("TenderNova seed failed: " + e.getMessage(), e);
        }
        scheduler = new SchedulerService();
        scheduler.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) scheduler.stop();
    }
}