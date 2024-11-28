package capstone.data.repository;

import capstone.core.labevaluation.GitProject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitProjectRepository extends JpaRepository<GitProject, Integer> {
}
