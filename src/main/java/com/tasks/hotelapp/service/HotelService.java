package com.tasks.hotelapp.service;

import com.tasks.hotelapp.constants.ErrorMessages;
import com.tasks.hotelapp.dao.HotelsRepository;
import com.tasks.hotelapp.exception.HotelAlreadyExistsException;
import com.tasks.hotelapp.exception.HotelNotFoundException;
import com.tasks.hotelapp.exception.NotValidDataException;
import com.tasks.hotelapp.mapper.HotelMapper;
import com.tasks.hotelapp.model.dto.HotelCreateDto;
import com.tasks.hotelapp.model.dto.HotelDto;
import com.tasks.hotelapp.model.entity.Hotel;
import com.tasks.hotelapp.specification.HotelSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class HotelService {

    private final HotelsRepository hotelsRepository;
    private final HotelMapper hotelMapper;

    public List<HotelDto> getAllHotels() {
        return hotelsRepository.findAll().stream()
                .map(hotelMapper::toDto)
                .collect(Collectors.toList());
    }

    public HotelDto getHotelById(Long id) {
        Hotel hotel = hotelsRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(ErrorMessages.HOTEL_NOT_FOUND.getMessage()));
        return hotelMapper.toDto(hotel);
    }

    public List<HotelDto> getFilteredHotels(String brand, String city, String country, List<String> amenities) {
        Specification<Hotel> spec = Specification.where(null);

        if (brand != null && !brand.isEmpty()) {
            spec = spec.and(HotelSpecification.hasBrand(brand));
        }
        if (city != null && !city.isEmpty()) {
            spec = spec.and(HotelSpecification.hasCity(city));
        }
        if (country != null && !country.isEmpty()) {
            spec = spec.and(HotelSpecification.hasCountry(country));
        }
        if (amenities != null && !amenities.isEmpty()) {
            spec = spec.and(HotelSpecification.hasAmenities(amenities));
        }

        return hotelsRepository.findAll(spec).stream()
                .map(hotelMapper::toDto)
                .collect(Collectors.toList());
    }

    public HotelDto createHotel(HotelCreateDto hotelCreateDto) {
        validateHotelCreation(hotelCreateDto);
        Hotel hotel = hotelMapper.toEntity(hotelCreateDto);
        Hotel savedHotel = hotelsRepository.save(hotel);
        return hotelMapper.toDto(savedHotel);
    }

    public void addAmenities(Long id, List<String> amenities) {
        Hotel hotel = hotelsRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(ErrorMessages.HOTEL_NOT_FOUND.getMessage()));
        if (hotel.addToAmenities(amenities)) {
            hotelsRepository.save(hotel);
        } else {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "These amenities are already added");
        }
    }

    public Map<String, Integer> getHistogram(String param) {
        List<Hotel> hotels = hotelsRepository.findAll();
        Map<String, Integer> histogram = new HashMap<>();

        for (Hotel hotel : hotels) {
            processHotel(hotel, param, histogram);
        }

        return histogram;
    }



    private void processHotel(Hotel hotel, String param, Map<String, Integer> histogram) {
        String key;

        switch (param.toLowerCase()) {
            case "brand":
                key = hotel.getBrand();
                break;
            case "city":
                key = hotel.getAddress().getCity();
                break;
            case "country":
                key = hotel.getAddress().getCountry();
                break;
            case "amenities":
                processAmenities(hotel.getAmenities(), histogram);
                return;
            default:
                throw new NotValidDataException(ErrorMessages.INVALID_HISTOGRAM_PARAMETER.getMessage());
        }

        updateHistogram(histogram, key);
    }

    private void processAmenities(List<String> amenities, Map<String, Integer> histogram) {
        amenities.forEach(amenity -> updateHistogram(histogram, amenity));
    }

    private void updateHistogram(Map<String, Integer> histogram, String key) {
        histogram.put(key, histogram.getOrDefault(key, 0) + 1);
    }

    private void validateHotelCreation(HotelCreateDto hotelCreateDto) {
        if (hotelsRepository.existsHotelByAddressAndName(hotelCreateDto.getAddress(), hotelCreateDto.getName())) {
            throw new HotelAlreadyExistsException(ErrorMessages.HOTEL_EXISTS.getMessage());
        }
    }




}