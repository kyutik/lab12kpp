package lab10;

import java.util.ArrayList;
import java.util.List;

public class ServiceItemDAOImpl implements ServiceItemDAO {
    private final List<ServiceItem> items = new ArrayList<>();
    private int nextId = 1;

    @Override
    public ServiceItem add(ServiceItem item) {
        ServiceItem savedItem = new ServiceItem(
                nextId++,
                item.getName(),
                item.getDescription(),
                item.getCost()
        );

        items.add(savedItem);
        return savedItem;
    }

    @Override
    public List<ServiceItem> findAll() {
        return new ArrayList<>(items);
    }

    @Override
    public void update(ServiceItem item) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == item.getId()) {
                items.set(i, item);
                return;
            }
        }

        throw new IllegalArgumentException("Послугу з таким ID не знайдено.");
    }

    @Override
    public void deleteById(int id) {
        items.removeIf(item -> item.getId() == id);
    }
}