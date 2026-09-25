package br.edu.ifrn.demo01.repository;

import br.edu.ifrn.demo01.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    boolean existsBySku(String sku);
    List<Item> findByAtivoTrue();
}