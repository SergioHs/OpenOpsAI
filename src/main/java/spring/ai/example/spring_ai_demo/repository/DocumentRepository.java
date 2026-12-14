package spring.ai.example.spring_ai_demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import spring.ai.example.spring_ai_demo.entity.Document;
import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {
    List<Document> findBySource(String source);
    
    @Query("SELECT d FROM Document d WHERE LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(d.content) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY d.createdAt DESC")
    List<Document> searchByKeyword(@Param("keyword") String keyword);
    
    @Query(value = "SELECT d.*, (d.embedding <-> :embedding) AS distance FROM openops.document d, openops.document_embedding de WHERE d.id = de.document_id ORDER BY distance LIMIT :limit", nativeQuery = true)
    List<Document> searchByEmbeddingSimilarity(@Param("embedding") String embedding, @Param("limit") int limit);
}
