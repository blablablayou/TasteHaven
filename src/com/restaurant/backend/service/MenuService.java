package com.restaurant.backend.service;

import com.restaurant.backend.data.MockDatabase;
import com.restaurant.backend.model.Category;
import com.restaurant.backend.model.MenuItem;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MenuService extends ObservableService {

    public static final double MAX_PRICE = 10_000.00;
    public static final int MAX_NAME_LENGTH = 60;
    public static final String IMAGE_FOLDER = "images";
    private static final String[] IMAGE_TYPES = {".jpg", ".jpeg", ".png", ".gif"};

    public MenuService(MockDatabase db) {
        super(db);
    }

    // ---------------------------------------------------------------- queries

    public List<MenuItem> getAllItems() {
        List<MenuItem> items = db.getMenuItems();
        items.sort(Comparator.comparing(MenuItem::getCategory).thenComparing(MenuItem::getName));
        return items;
    }

    public List<MenuItem> getItems(Category category) {
        return getItems(category, false);
    }

    /** @param category null means every category */
    public List<MenuItem> getItems(Category category, boolean availableOnly) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : getAllItems()) {
            boolean categoryMatches = category == null || item.getCategory() == category;
            if (categoryMatches && (!availableOnly || item.isAvailable())) {
                result.add(item);
            }
        }
        return result;
    }

    public MenuItem findById(String id) {
        return db.findMenuItem(id);
    }

    // -------------------------------------------------------------- commands

    public MenuItem addItem(String name, Category category, double price) {
        return addItem(name, category, price, true);
    }

    public MenuItem addItem(String name, Category category, double price, boolean available) {
        return addItem(name, category, price, available, null);
    }

    /** [MODULE 3] Five-parameter overload that also sets the photo. */
    public MenuItem addItem(String name, Category category, double price, boolean available, String imagePath) {
        String clean = validate(null, name, category, price);
        MenuItem item = new MenuItem(clean, category, price, available, imagePath);
        db.saveMenuItem(item);
        fireChanged();
        return item;
    }

    public void updateItem(String id, String name, Category category, double price, boolean available) {
        updateItem(id, name, category, price, available, requireItem(id).getImagePath());
    }

    /** [MODULE 3] Overload that also changes the photo (null removes it). */
    public void updateItem(String id, String name, Category category, double price, boolean available,
                           String imagePath) {
        MenuItem item = requireItem(id);
        String clean = validate(id, name, category, price);
        item.setName(clean);
        item.setCategory(category);
        item.setPrice(price);
        item.setAvailable(available);
        item.setImagePath(imagePath);
        fireChanged();
    }

    public void deleteItem(String id) {
        if (!db.removeMenuItem(requireItem(id).getId())) {
            throw new ValidationException("That item was already removed.");
        }
        fireChanged();
    }

    /** @return the new availability */
    public boolean toggleAvailability(String id) {
        MenuItem item = requireItem(id);
        item.setAvailable(!item.isAvailable());
        fireChanged();
        return item.isAvailable();
    }

    /**
     * Copies a photo the manager picked into the images/ folder, so the menu keeps working even if
     * the original file is moved later.
     * @return the relative path to store on the MenuItem, e.g. "images/puto-cheese.png"
     */
    public String importImage(File source, String dishName) {
        if (source == null || !source.isFile()) {
            throw new ValidationException("Choose a photo file.");
        }
        String lower = source.getName().toLowerCase();
        String ext = null;
        for (String type : IMAGE_TYPES) {
            if (lower.endsWith(type)) {
                ext = type;
            }
        }
        if (ext == null) {
            throw new ValidationException("Use a JPG, PNG or GIF photo.");
        }
        if (source.length() > 5L * 1024 * 1024) {
            throw new ValidationException("That photo is over 5 MB. Choose a smaller one.");
        }
        String slug = (dishName == null ? "dish" : dishName).toLowerCase()
                .replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (slug.isEmpty()) {
            slug = "dish";
        }
        try {
            Path folder = Path.of(IMAGE_FOLDER);
            Files.createDirectories(folder);
            Path target = folder.resolve(slug + "-" + System.currentTimeMillis() + ext);
            Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            return IMAGE_FOLDER + "/" + target.getFileName();
        } catch (IOException e) {
            throw new ValidationException("Couldn't copy the photo: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------ validation

    /** Accepts "165", "165.50", "₱1,250.00". Throws for anything that is not a positive amount. */
    public static double parsePrice(String text) {
        if (text == null || text.isBlank()) {
            throw new ValidationException("Enter a price.");
        }
        String cleaned = text.replace("₱", "").replace(",", "").trim();
        double value;
        try {
            value = Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            throw new ValidationException("Price must be a number, like 165 or 165.50.");
        }
        validatePrice(value);
        return value;
    }

    public static void validatePrice(double price) {
        if (Double.isNaN(price) || price <= 0) {
            throw new ValidationException("Price must be greater than ₱0.00.");
        }
        if (price > MAX_PRICE) {
            throw new ValidationException("Price can't be more than ₱10,000.00.");
        }
    }

    public static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Enter a name for the dish.");
        }
        String clean = name.trim().replaceAll("\\s+", " ");
        if (clean.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Keep the name under " + MAX_NAME_LENGTH + " characters.");
        }
        return clean;
    }

    private String validate(String selfId, String name, Category category, double price) {
        String clean = validateName(name);
        if (category == null) {
            throw new ValidationException("Choose a category.");
        }
        validatePrice(price);
        for (MenuItem other : db.getMenuItems()) {
            if (other.getName().equalsIgnoreCase(clean) && !other.hasId(selfId)) {
                throw new ValidationException("\"" + other.getName() + "\" is already on the menu.");
            }
        }
        return clean;
    }

    private MenuItem requireItem(String id) {
        MenuItem item = db.findMenuItem(id);
        if (item == null) {
            throw new ValidationException("Select a menu item first.");
        }
        return item;
    }
}
