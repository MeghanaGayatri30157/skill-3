package com.yourpackage.demo;

import com.yourpackage.entity.Product;
import com.yourpackage.loader.ProductDataLoader;
import com.yourpackage.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;

public class HQLDemo {

    public static void main(String[] args) {

        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        try {

            // Run once only
            // ProductDataLoader.loadSampleProducts(session);

            sortByPriceAsc(session);
            sortByPriceDesc(session);
            sortByQuantityDesc(session);
            paginate(session, 1, 3);
            countProducts(session);
            countInStock(session);
            minMaxPrice(session);
            filterByPriceRange(session, 20, 100);
            findStartingWith(session, "D");

        } finally {
            session.close();
            factory.close();
        }
    }

    // SORT ASC
    public static void sortByPriceAsc(Session session) {
        Query<Product> q = session.createQuery(
                "FROM Product p ORDER BY p.price ASC", Product.class);
        List<Product> list = q.list();

        System.out.println("\n--- Price ASC ---");
        list.forEach(System.out::println);
    }

    // SORT DESC
    public static void sortByPriceDesc(Session session) {
        Query<Product> q = session.createQuery(
                "FROM Product p ORDER BY p.price DESC", Product.class);
        List<Product> list = q.list();

        System.out.println("\n--- Price DESC ---");
        list.forEach(System.out::println);
    }

    // SORT BY QUANTITY
    public static void sortByQuantityDesc(Session session) {
        Query<Product> q = session.createQuery(
                "FROM Product p ORDER BY p.quantity DESC", Product.class);
        List<Product> list = q.list();

        System.out.println("\n--- Quantity DESC ---");
        list.forEach(p ->
                System.out.println(p.getName() + " - " + p.getQuantity()));
    }

    // PAGINATION
    public static void paginate(Session session, int page, int size) {
        Query<Product> q = session.createQuery("FROM Product", Product.class);
        q.setFirstResult((page - 1) * size);
        q.setMaxResults(size);

        List<Product> list = q.list();

        System.out.println("\n--- Pagination ---");
        list.forEach(System.out::println);
    }

    // COUNT
    public static void countProducts(Session session) {
        Query<Long> q = session.createQuery(
                "SELECT COUNT(p) FROM Product p", Long.class);

        System.out.println("\nTotal Products: " + q.uniqueResult());
    }

    // COUNT IN STOCK
    public static void countInStock(Session session) {
        Query<Long> q = session.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.quantity > 0", Long.class);

        System.out.println("Products In Stock: " + q.uniqueResult());
    }

    // MIN MAX
    public static void minMaxPrice(Session session) {
        Query<Object[]> q = session.createQuery(
                "SELECT MIN(p.price), MAX(p.price) FROM Product p",
                Object[].class);

        Object[] result = q.uniqueResult();

        System.out.println("Min Price: " + result[0]);
        System.out.println("Max Price: " + result[1]);
    }

    // FILTER
    public static void filterByPriceRange(Session session,
                                          double min,
                                          double max) {

        Query<Product> q = session.createQuery(
                "FROM Product p WHERE p.price BETWEEN :min AND :max",
                Product.class);

        q.setParameter("min", min);
        q.setParameter("max", max);

        System.out.println("\n--- Price Between " + min + " & " + max + " ---");
        q.list().forEach(System.out::println);
    }

    // LIKE
    public static void findStartingWith(Session session, String prefix) {

        Query<Product> q = session.createQuery(
                "FROM Product p WHERE p.name LIKE :pattern",
                Product.class);

        q.setParameter("pattern", prefix + "%");

        System.out.println("\n--- Names Starting With " + prefix + " ---");
        q.list().forEach(p -> System.out.println(p.getName()));
    }
}