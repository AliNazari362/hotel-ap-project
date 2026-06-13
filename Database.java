import java.util.ArrayList;
import java.util.HashMap;

public class Database {

    private final HashMap<String, Hotel> hotels;
    private final HashMap<String, Category> categories;
    private final HashMap<String, User> users;

    public Database() {
        hotels = new HashMap<>();
        categories = new HashMap<>();
        users = new HashMap<>();
    }

    public void addUser(User newUser) {
        users.put(newUser.getId(), newUser);
    }

    public void addHotel(Hotel newHotel) {
        hotels.put(newHotel.getId(), newHotel);
    }

    public void addCategory(Category newCategory) {
        categories.put(newCategory.getId(), newCategory);
    }

    public User getUser(String id) {
        return users.get(id);
    }

    public Hotel getHotel(String id) {
        return hotels.get(id);
    }

    public Category getCategory(String id) {
        return categories.get(id);
    }

    public void removeUser(String id) {
        users.remove(id);
    }

    public void removeHotel(String id) {
        hotels.remove(id);
    }

    public void removeCategory(String id) {
        categories.remove(id);
    }

    public boolean isUserExist(String id) {
        return users.get(id) != null;
    }

    public boolean isCategoryExist(String id) {
        return categories.get(id) != null;
    }

    public boolean isHotelExist(String id) {
        return hotels.get(id) != null;
    }

    public HashMap<String, Hotel> getHotels() {
        return hotels;
    }

    public HashMap<String, Category> getCategories() {
        return categories;
    }

    public HashMap<String, User> getUsers() {
        return users;
    }
}
