package com.tcg.mathvideo.user.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tcg.mathvideo.user.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	// Spring Data JPA apne aap is method ko implement kar dega
    User findByEmail(String email);
}
