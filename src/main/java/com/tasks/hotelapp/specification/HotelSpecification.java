package com.tasks.hotelapp.specification;

import com.tasks.hotelapp.model.entity.Hotel;
import jakarta.persistence.criteria.Join;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
//Specification for JPA filtering
@NoArgsConstructor
public class HotelSpecification {

    public static Specification<Hotel> byName(String name) {
        return (root, query, cb) ->
                name == null ? cb.conjunction() : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Hotel> hasBrand(String brand) {
        return (root, query, cb) ->
                brand == null ? cb.conjunction() : cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase() + "%");
    }

    public static Specification<Hotel> hasCity(String city) {
        return (root, query, cb) ->
                city == null ? cb.conjunction() : cb.equal(cb.lower(root.get("address").get("city")), city.toLowerCase());
    }

    public static Specification<Hotel> hasCountry(String country) {
        return (root, query, cb) ->
                country == null ? cb.conjunction() : cb.like(cb.lower(root.get("address").get("country")), "%" + country.toLowerCase() + "%");
    }

    public static Specification<Hotel> hasAmenities(List<String> amenities) {
        return (root, query, cb) -> {
            if (amenities == null || amenities.isEmpty()) {
                return cb.conjunction();
            }
            Join<Hotel, String> amenitiesJoin = root.join("amenities");
            return amenitiesJoin.in(amenities);
        };
    }

}

