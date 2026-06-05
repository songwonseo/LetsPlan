package com.example.project.repository;

import com.example.project.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
  @Query("select f.planners.tid from Favorite f where f.user.uid = :uid")
  List<Long> findFavoritePlannersIdsByUserId(@Param("uid") Long uid);

  @Query("delete from Favorite f where f.user.uid = :uid and f.planners.tid = :tid")
  void deleteFavoriteByUserIdAndPlannersId(@Param("uid") Long uid, @Param("tid") Long tid);

  @Query("select f from Favorite f where f.user.uid = :uid and f.planners.tid = :tid")
  Optional<Favorite> findByUidAndTid(@Param("uid") Long uid, @Param("tid") Long tid);

  @Query("select count(f) > 0 from Favorite f where f.user.uid = :uid and f.planners.tid = :tid")
  boolean existsByUidAndTid(@Param("uid") Long uid, @Param("tid") Long tid);
}
