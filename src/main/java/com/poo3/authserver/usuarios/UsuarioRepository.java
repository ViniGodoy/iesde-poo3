package com.poo3.authserver.usuarios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository
    extends JpaRepository<Usuario, Long> {
    boolean existsByEmail(String email);

    Optional<Usuario> findByEmail(String email);

    @Query(
        """
                select distinct u from Usuario u
                join u.papeis p
                where p.nome = :papel
                order by u.nome
            """
    )
    List<Usuario> buscarPorPapel(String papel);
}
