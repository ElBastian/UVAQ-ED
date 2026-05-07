package newPractice;

import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Tree tree = new Tree();
        Scanner scan = new Scanner(System.in);

        tree.insert(new Product("1","p1","100"));
        tree.insert(new Product("2","p2","200"));
        tree.insert(new Product("3","p3","300"));

        while (true) {
            System.out.println("\nMENU");
            System.out.println("1. Insert product");
            System.out.println("2. List products");
            System.out.println("3. Search product");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");

            int option = scan.nextInt();
            scan.nextLine();

            switch (option) {
                case 1:
                    System.out.println("Enter product ID:");
                    String id = scan.nextLine();

                    System.out.println("Enter product name:");
                    String name = scan.nextLine();

                    System.out.println("Enter product price:");
                    float price = scan.nextFloat();
                    scan.nextLine();

                    tree.insert(new Product(id, price, name));
                    System.out.println("Product added");
                    break;

                case 2:
                    System.out.println("\nProduct List");
                    tree.listProducts();
                    break;

                case 3:
                    System.out.println("Enter product ID:");
                    String pID = scan.nextLine();
                    Product found = tree.search(pID);

                    if (found != null) {
                        System.out.println("Product found:");
                        System.out.println(found);
                    } else {
                        System.out.println("Product not found.");
                    }
                    break;

                case 4:
                    System.out.println("Exiting...");
                    scan.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option.");
                    break;
            }
        }
    }
}