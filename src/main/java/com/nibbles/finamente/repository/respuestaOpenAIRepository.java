package com.nibbles.finamente.repository;

import com.nibbles.finamente.entity.respuestaOpenAI;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface respuestaOpenAIRepository extends MongoRepository<respuestaOpenAI, String> {
    List<respuestaOpenAI> findAll();
}