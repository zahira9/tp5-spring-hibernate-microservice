package com.microservice.product.dao;

import com.microservice.product.entity.Product;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductDaoImpl implements IDao<Product> {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void save(Product product) {
        sessionFactory.getCurrentSession().save(product);
    }

    @Override
    public void update(Product product) {
        // merge() évite NonUniqueObjectException quand une entité détachée du même id est déjà en session
        sessionFactory.getCurrentSession().merge(product);
    }

    @Override
    public void delete(Product product) {
        sessionFactory.getCurrentSession().delete(product);
    }

    @Override
    public Product findById(Long id) {
        return sessionFactory.getCurrentSession().get(Product.class, id);
    }

    @Override
    public List<Product> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product", Product.class)
                .list();
    }

    /**
     * Requête HQL : produits dont le prix est supérieur au seuil.
     */
    public List<Product> findExpensiveProducts(double minPrice) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product p WHERE p.price > :minPrice ORDER BY p.price DESC", Product.class)
                .setParameter("minPrice", minPrice)
                .list();
    }

    /**
     * Requête HQL : recherche par nom (LIKE, insensible à la casse côté Java).
     */
    public List<Product> findByNameContaining(String keyword) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Product p WHERE lower(p.name) LIKE :kw", Product.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .list();
    }
}
