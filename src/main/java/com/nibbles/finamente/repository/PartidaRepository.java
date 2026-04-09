package com.nibbles.finamente.repository;

import com.nibbles.finamente.entity.PartidaDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PartidaRepository extends MongoRepository<PartidaDocument, String> {

    /** Útil para analíticas: todas las partidas de un perfil específico */
    List<PartidaDocument> findByPartidaPerfilPerfil(String perfil);
}