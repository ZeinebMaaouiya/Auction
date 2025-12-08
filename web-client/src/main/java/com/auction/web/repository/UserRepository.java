package com.auction.web.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.auction.web.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
