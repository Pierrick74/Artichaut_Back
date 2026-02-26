package com.hotelArtichaut.back.adapter.out.persistence.repository.user;

import com.hotelArtichaut.back.adapter.out.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSpringDataRepository extends JpaRepository<UserJpaEntity, Integer>
{
    Optional<UserJpaEntity> findByEmailUser(String email);
}
