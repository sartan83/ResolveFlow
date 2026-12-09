package com.resolveflow.util;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class MongoDBContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        String uri = context.getInitParameter(MongoDBUtil.PARAM_MONGODB_URI);
        String database = context.getInitParameter(MongoDBUtil.PARAM_MONGODB_DATABASE);
        MongoDBUtil.configure(uri, database);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        MongoDBUtil.close();
    }
}
