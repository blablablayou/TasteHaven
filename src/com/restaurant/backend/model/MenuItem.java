package com.restaurant.backend.model;

/**
 * A dish or drink on the menu.
 *
 * [MODULE 5 - Encapsulation] Private fields with getX/isX getters and setX setters.
 *     The setters guard their input, so an item can never hold a negative price or blank name.
 * [MODULE 2 - Static Fields] {@code nextNumber} is one shared counter for all items, and it
 *     generates IDs MI-001, MI-002, and so on.
 * [MODULE 4 - Constructors] Overloaded constructors; the shorter one chains with this(...).
 */
public class MenuItem implements Identifiable {

    private static int nextNumber = 1;

    private final String id;
    private String name;
    private Category category;
    private double price;
    private boolean available;
    private String imagePath;   // e.g. "images/pork-adobo.jpg"; null or blank = no photo yet

    /** [MODULE 4] The full constructor; the others chain to it with this(...). */
    public MenuItem(String name, Category category, double price, boolean available, String imagePath) {
        this.id = Identifiable.formatId("MI-", nextNumber++, 3);
        setName(name);
        setCategory(category);
        setPrice(price);
        this.available = available;
        setImagePath(imagePath);
    }

    public MenuItem(String name, Category category, double price, boolean available) {
        this(name, category, price, available, null);
    }

    /** [MODULE 4] New items are available by default. */
    public MenuItem(String name, Category category, double price) {
        this(name, category, price, true);
    }

    /** [MODULE 2] Static method that reads the shared counter. */
    public static int getTotalItemsCreated() {
        return nextNumber - 1;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    /** [MODULE 5] Boolean getters start with "is". */
    public boolean isAvailable() {
        return available;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        this.name = name.trim();
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }
        this.category = category;
    }

    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        this.price = Money.round(price);
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /** Path to the dish photo, relative to the app folder. It is only a file name, so the backend never loads images. */
    public String getImagePath() {
        return imagePath;
    }

    public boolean hasImage() {
        return imagePath != null && !imagePath.isBlank();
    }

    public void setImagePath(String imagePath) {
        this.imagePath = (imagePath == null || imagePath.isBlank()) ? null : imagePath.trim();
    }

    @Override
    public String toString() {
        return name + " " + Money.format(price);
    }
}
