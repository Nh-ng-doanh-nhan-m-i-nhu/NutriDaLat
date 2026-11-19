package vn.nutridalat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.nutridalat.backend.entity.TinNhanChatEntity;

import java.util.List;

@Repository
public interface TinNhanChatRepository extends JpaRepository<TinNhanChatEntity, Long> {
    List<TinNhanChatEntity> findByPhienChatIdOrderByCreatedAtAsc(String phienChatId);

    @Query("SELECT DISTINCT t.phienChatId FROM TinNhanChatEntity t ORDER BY t.createdAt DESC")
    List<String> findRecentPhienChatIds();
}
