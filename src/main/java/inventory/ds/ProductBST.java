package inventory.ds;

import inventory.model.Product;
import java.util.ArrayList;
import java.util.List;

public class ProductBST {
    private class Node {
        Product data;
        Node left, right;

        Node(Product data) {
            this.data = data;
        }
    }

    private Node root;

    public void insert(Product product) {
        root = insertRec(root, product);
    }

    private Node insertRec(Node current, Product product) {
        if (current == null) {
            return new Node(product);
        }
        if (product.getPrice() < current.data.getPrice()) {
            current.left = insertRec(current.left, product);
        } else {
            current.right = insertRec(current.right, product);
        }
        return current;
    }

    // O(log n) direct binary search by exact price
    public Product searchByPrice(double targetPrice) {
        return searchPriceRec(root, targetPrice);
    }

    private Product searchPriceRec(Node current, double targetPrice) {
        if (current == null) {
            return null;
        }
        if (Double.compare(targetPrice, current.data.getPrice()) == 0) {
            return current.data;
        }
        return targetPrice < current.data.getPrice()
                ? searchPriceRec(current.left, targetPrice)
                : searchPriceRec(current.right, targetPrice);
    }

    // Search products matching a category through BST traversal
    public List<Product> searchByCategory(String category) {
        List<Product> matches = new ArrayList<>();
        searchCategoryRec(root, category.toLowerCase(), matches);
        return matches;
    }

    private void searchCategoryRec(Node current, String lowerCategory, List<Product> matches) {
        if (current != null) {
            searchCategoryRec(current.left, lowerCategory, matches);
            if (current.data.getCategory().toLowerCase().contains(lowerCategory)) {
                matches.add(current.data);
            }
            searchCategoryRec(current.right, lowerCategory, matches);
        }
    }

    public List<Product> inOrderTraversal() {
        List<Product> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(Node current, List<Product> result) {
        if (current != null) {
            inOrderRec(current.left, result);
            result.add(current.data);
            inOrderRec(current.right, result);
        }
    }
}