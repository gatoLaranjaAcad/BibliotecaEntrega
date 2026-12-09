package br.edu.faculdade.biblioteca.genero;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface GeneroRepository extends JpaRepository<Genero, Integer> {
    List<Genero> findAllByOrderByNomeAsc();
}
