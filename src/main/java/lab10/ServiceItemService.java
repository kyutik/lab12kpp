package lab10;

import java.util.List;

public class ServiceItemService {
    private final ServiceItemDAO dao;

    public ServiceItemService() {
        this.dao = new ServiceItemDAOImpl();
    }

    public ServiceItem addServiceItem(String name, String description, double cost) {
        validate(name, description, cost);

        ServiceItem item = new ServiceItem(0, name.trim(), description.trim(), cost);
        return dao.add(item);
    }

    public List<ServiceItem> getAllServiceItems() {
        return dao.findAll();
    }

    public void updateServiceItem(int id, String name, String description, double cost) {
        validate(name, description, cost);

        ServiceItem item = new ServiceItem(id, name.trim(), description.trim(), cost);
        dao.update(item);
    }

    public void deleteServiceItem(int id) {
        dao.deleteById(id);
    }

    private void validate(String name, String description, double cost) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва послуги не може бути порожньою.");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Опис послуги не може бути порожнім.");
        }

        if (cost <= 0) {
            throw new IllegalArgumentException("Вартість послуги повинна бути більшою за 0.");
        }
    }
}