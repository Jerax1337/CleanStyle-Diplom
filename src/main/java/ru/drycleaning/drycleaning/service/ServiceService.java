
package ru.drycleaning.drycleaning.service;

import ru.drycleaning.drycleaning.repository.ServiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceService {

    private final ServiceRepository serviceRepository;

    public ServiceService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public List<ru.drycleaning.drycleaning.entity.Service> getAllServices() {
        return serviceRepository.findByActiveTrue();
    }
}
