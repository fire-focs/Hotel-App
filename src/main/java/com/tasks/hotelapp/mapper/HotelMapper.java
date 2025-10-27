package com.tasks.hotelapp.mapper;

import com.tasks.hotelapp.model.dto.HotelCreateDto;
import com.tasks.hotelapp.model.dto.HotelDto;
import com.tasks.hotelapp.model.entity.Hotel;
import org.springframework.stereotype.Component;

@Component
public class HotelMapper {

    public Hotel toEntity(HotelCreateDto dto) {
        if (dto == null) {
            return null;
        }
        
        Hotel hotel = new Hotel();
        hotel.setName(dto.getName());
        hotel.setDescription(dto.getDescription());
        hotel.setBrand(dto.getBrand());
        hotel.setAddress(dto.getAddress());
        hotel.setContacts(dto.getContacts());
        hotel.setArrivalTime(dto.getArrivalTime());
        
        return hotel;
    }

    public HotelDto toDto(Hotel entity) {
        if (entity == null) {
            return null;
        }
        
        HotelDto dto = new HotelDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setBrand(entity.getBrand());
        dto.setAddress(entity.getAddress());
        dto.setContacts(entity.getContacts());
        dto.setArrivalTime(entity.getArrivalTime());
        dto.setAmenities(entity.getAmenities());
        
        return dto;
    }
}