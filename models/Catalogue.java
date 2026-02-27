package models;

import java.util.List;
import java.util.function.Predicate;

import exceptions.OrderNotFoundException;

import java.util.ArrayList;

public class Catalogue<T extends Product> {

    private List<T> items;

    public Catalogue() {
        this.items = new ArrayList<>();
    }

    public void add(T item) {
        if (item == null)
            throw new IllegalArgumentException("Cannot add a null product to the catalogue.");
        items.add(item);
    }

    public boolean remove(int productId) {
        return items.removeIf(item -> item.getProductId() == productId);
    }

    public T findById(int productId) throws OrderNotFoundException {
        for (T item : items) {
            if (item.getProductId() == productId)
                return item;
        }
        throw new OrderNotFoundException("Product #" + productId + " not found in catalogue.");
    }

    public List<T> filter(Predicate<T> predicate) {
        List<T> results = new ArrayList<>();
        for (T item : items) {
            if (predicate.test(item))
                results.add(item);
        }
        return results;
    }

    public List<T> getAll() {
        return items;
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    @Override
    public String toString() {
        if (items.isEmpty())
            return "  (empty catalogue)";
        StringBuilder sb = new StringBuilder();
        for (T item : items)
            sb.append("  . ").append(item).append("\n");
        return sb.toString();
    }
}
