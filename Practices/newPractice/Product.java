package newPractice;

public class Product {

    private String ID;
    private float prices;
    private String name;

    public Product(String ID, float prices, String name) {
        this.ID = ID;
        this.prices = prices;
        this.name = name;
    }

    @Override
    public String toString() {
        return "ID: " + this.ID + ", Price: " + "$" + this.prices + ", Name: " + this.name;
    }

    public float getPrice() {
        return this.prices;
    }

    public String getID() {
        return this.ID;
    }
}