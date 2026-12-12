package com.microservice.product;

import com.microservice.product.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TestHibernate {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            System.out.println("Contexte Spring initialisé avec succès !");

            boolean sessionFactoryPresent = context.containsBean("sessionFactory");
            boolean dataSourcePresent = context.containsBean("dataSource");
            boolean txManagerPresent = context.containsBean("transactionManager");

            System.out.println("SessionFactory    : " + sessionFactoryPresent);
            System.out.println("DataSource        : " + dataSourcePresent);
            System.out.println("TransactionManager: " + txManagerPresent);
        }
    }
}
