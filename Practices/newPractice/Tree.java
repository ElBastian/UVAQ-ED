package newPractice;

public class Tree {

    Node root;

    public void insert(Product product) {
        root = insertRecursive(root, product);
    }

    public Node insertRecursive(Node current, Product product) {
        if (current == null) {
            return new Node(product);
        }

        if (product.getPrice() < current.getProduct().getPrice()) {
            current.setLeft(insertRecursive(current.getLeft(), product));
        } else {
            current.setRight(insertRecursive(current.getRight(), product));
        }

        return current;
    }

    public void listProducts() {
        System.out.println("\n-----Products-----");
        listProductsRecursive(root);
    }

    private void listProductsRecursive(Node current) {
        if (current != null) {
            listProductsRecursive(current.getLeft());
            System.out.println(current.getProduct());
            listProductsRecursive(current.getRight());
        }
    }

    public Product search(String id) {
        return searchRec(root, id);
    }

    private Product searchRec(Node current, String id) {
        if (current == null) {
            return null;
        }
        
        if (current.getProduct().getID().equals(id)) {
            return current.getProduct();
        }

        Product left = searchRec(current.getLeft(), id);
        if (left != null) {
            return left;
        }
        
        return searchRec(current.getRight(), id);
    }
}