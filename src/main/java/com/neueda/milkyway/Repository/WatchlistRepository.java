package com.neueda.milkyway.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.neueda.milkyway.Entities.Watchlist;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    List<Watchlist> findByUserId(Long userId);
}
