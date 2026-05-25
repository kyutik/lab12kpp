package lab10;

import java.util.List;

public interface ServiceItemDAO {
    ServiceItem add(ServiceItem item);

    List<ServiceItem> findAll();

    void update(ServiceItem item);

    void deleteById(int id);
}