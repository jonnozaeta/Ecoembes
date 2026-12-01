package es.deusto.sd.ecoembes.dao;

import es.deusto.sd.ecoembes.entity.Allocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AllocationDAO extends JpaRepository<Allocation, String> {
    List<Allocation> findByPlantId(String plantId);
    List<Allocation> findByContainerId(String containerId);
}
