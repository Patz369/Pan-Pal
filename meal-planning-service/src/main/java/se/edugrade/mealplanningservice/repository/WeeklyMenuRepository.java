package se.edugrade.mealplanningservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.edugrade.mealplanningservice.model.WeeklyMenu;

import java.util.List;
import java.util.Optional;

public interface WeeklyMenuRepository extends JpaRepository<WeeklyMenu, Long> {

    List<WeeklyMenu> findByCreatedByOrderByWeekStartDateDesc(String createdBy);

    Optional<WeeklyMenu> findByIdAndCreatedBy(Long id, String createdBy);
}
