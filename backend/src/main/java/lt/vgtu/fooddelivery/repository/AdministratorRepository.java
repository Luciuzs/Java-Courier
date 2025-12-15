package lt.vgtu.fooddelivery.repository;

import lt.vgtu.fooddelivery.model.Administrator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdministratorRepository extends JpaRepository<Administrator, Integer> {

    // Basic queries
    List<Administrator> findByIsActive(boolean isActive);
}