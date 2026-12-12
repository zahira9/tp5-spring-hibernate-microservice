package com.microservice.product.service;

import com.microservice.product.dao.IDao;
import com.microservice.product.dao.ProductDaoImpl;
import com.microservice.product.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private IDao<Product> productDao;

    @Autowired
    private ProductDaoImpl productDaoImpl;

    @Transactional
    @Override
    public void addProduct(Product product) {
        valider(product);
        productDao.save(product);
    }
    @Transactional
    @Override
    public void updateProduct(Product product) {
        valider(product);
        if (productDao.findById(product.getId()) == null) {
            throw new IllegalArgumentException("Produit inexistant : id=" + product.getId());
        }
        productDao.update(product);
    }

    @Transactional
    @Override
    public void deleteProduct(Product product) {
        productDao.delete(product);
    }

    @Transactional(readOnly = true)
    @Override
    public Product getProduct(Long id) {
        return productDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Product> getAllProducts() {
        return productDao.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Product> getExpensiveProducts(double minPrice) {
        return productDaoImpl.findExpensiveProducts(minPrice);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Product> searchByName(String keyword) {
        return productDaoImpl.findByNameContaining(keyword);
    }

    private void valider(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }
    }
}
