package com.tasks.hotelapp.controller;

import com.tasks.hotelapp.model.dto.HotelCreateDto;
import com.tasks.hotelapp.model.dto.HotelDto;
import com.tasks.hotelapp.service.HotelService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/property-view")
@Validated
public class HotelController {

    private HotelService hotelService;
    @GetMapping("/hotels")
    public List<HotelDto> getHotels(){
        return hotelService.getAllHotels();
    }

    @GetMapping("/hotels/{id}")
    public HotelDto getHotelById(@PathVariable @NotNull @Positive Long id) {
        return hotelService.getHotelById(id);
    }

    @GetMapping("/search")
    public List<HotelDto> searchHotel(@RequestParam(required = false) String brand,
                                      @RequestParam(required = false) String city,
                                      @RequestParam(required = false) String country,
                                      @RequestParam(required = false) List<String> amenities) {
        return hotelService.getFilteredHotels(brand, city, country, amenities);
    }

    @PostMapping("/hotels")
    public HotelDto createHotel(@RequestBody @Valid HotelCreateDto hotel) {
        return hotelService.createHotel(hotel);
    }

    @PostMapping("/hotels/{id}/amenities")
    public void createAmenities(
            @PathVariable @NotNull @Positive Long id,
            @RequestBody @NotNull List<String> amenities) {
        hotelService.addAmenities(id,amenities);
    }

    @GetMapping("/histogram/{param}")
    public Map<String, Integer> getHotelHistogram(@PathVariable String param) {
        return hotelService.getHistogram(param);
    }

}
