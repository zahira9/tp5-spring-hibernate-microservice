package com.microservice.product.service;

import com.microservice.product.config.AppConfig;
import com.microservice.product.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductServiceTest {

    @Test
    void ajoutEtLectureProduit() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            ProductService service = context.getBean(ProductService.class);
            Product p = new Product("Produit test " + System.nanoTime(), 42.5);

            service.addProduct(p);

            assertNotNull(p.getId());
            assertEquals("Produit test", p.getName().substring(0, 12));
            assertEquals(42.5, service.getProduct(p.getId()).getPrice(), 0.001);

            service.deleteProduct(p);
        }
    }

    @Test
    void prixNegatifEstRejeteEtNonPersiste() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            ProductService service = context.getBean(ProductService.class);
            int avant = service.getAllProducts().size();
            Product invalide = new Product("Produit invalide", -10);

            assertThrows(IllegalArgumentException.class, () -> service.addProduct(invalide));
            assertEquals(avant, service.getAllProducts().size());
        }
    }

    @Test
    void rechercheHqlEtFiltrePrix() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            ProductService service = context.getBean(ProductService.class);
            String suffixe = "" + System.nanoTime();
            Product cher = new Product("Scanner " + suffixe, 80);
            Product chere = new Product("Serveur " + suffixe, 2500);

            service.addProduct(cher);
            service.addProduct(chere);

            List<Product> trouves = service.searchByName(suffixe);
            assertEquals(2, trouves.size());

            List<Product> chers = service.getExpensiveProducts(1000);
            assertTrue(chers.stream().anyMatch(p -> p.getName().equals("Serveur " + suffixe)));
            assertTrue(chers.stream().noneMatch(p -> p.getName().equals("Scanner " + suffixe)));

            service.deleteProduct(cher);
            service.deleteProduct(chere);
        }
    }

    @Test
    void miseAJourProduit() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            ProductService service = context.getBean(ProductService.class);
            Product p = new Product("Ancien nom " + System.nanoTime(), 10);
            service.addProduct(p);

            p.setName("Nouveau nom");
            p.setPrice(19.99);
            service.updateProduct(p);

            Product recharge = service.getProduct(p.getId());
            assertEquals("Nouveau nom", recharge.getName());
            assertEquals(19.99, recharge.getPrice(), 0.001);

            service.deleteProduct(recharge);
        }
    }
}
