import java.util.ArrayList;
import java.util.HashMap;

public class Hotel {

    private HashMap<String, Resource> resources;
    private HashMap<String, ServiceCategory> serviceCategories;

    private String id;
    private String name;
    private String city;
    private int rate;
    private int maxCapacity;
    private String address;
    private int value;

    public Hotel(
            String id, String name, String city,
            int rate, int maxCapacity, String address) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.rate = rate;
        this.maxCapacity = maxCapacity;
        this.address = address;
        this.value = 0;

        resources = new HashMap<>();
        serviceCategories = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public String getId() {
        return id;
    }

    public Resource getResource(String resourceId) {
        return resources.get(resourceId);
    }

    public void removeResource(String resourceId) {
        resources.remove(resourceId);
    }

    public void addResource(Resource resource) {
        resources.put(resource.getId(), resource);
    }

    public ServiceCategory getServiceCategory(String serviceId) {
        return serviceCategories.get(serviceId);
    }

    public void removeServiceCategory(String serviceId) {
        serviceCategories.remove(serviceId);
    }

    public void addServiceCategory(ServiceCategory serviceCategory) {
        serviceCategories.put(serviceCategory.getId(), serviceCategory);
    }

    public HashMap<String, Resource> getResources() {
        return resources;
    }

    public HashMap<String, ServiceCategory> getServiceCategories() {
        return serviceCategories;
    }
}