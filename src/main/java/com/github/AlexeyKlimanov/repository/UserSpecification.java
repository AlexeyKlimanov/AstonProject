package com.github.AlexeyKlimanov.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import com.github.AlexeyKlimanov.entity.User;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    public static Specification<User> searchUsers(String name, String email, Integer age){
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(name != null && !name.isBlank()){
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                    )
                );
            }

            if(email != null && !email.isBlank()){
                predicates.add(criteriaBuilder.equal(root.get("email"), email));
            }

            if(age != null){
                predicates.add(criteriaBuilder.equal(root.get("age"), age));
            }

            if(predicates.isEmpty()){
                return null;
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
