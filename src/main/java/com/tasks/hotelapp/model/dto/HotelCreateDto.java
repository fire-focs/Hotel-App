package com.tasks.hotelapp.model.dto;

import com.tasks.hotelapp.model.Address;
import com.tasks.hotelapp.model.ArrivalTime;
import com.tasks.hotelapp.model.Contacts;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class HotelCreateDto {
    @NotBlank(message = "Hotel name is required")
    @Size(max = 255, message = "Hotel name must not exceed 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @NotBlank(message = "Brand is required")
    @Size(max = 100, message = "Brand must not exceed 100 characters")
    private String brand;

    @NotNull(message = "Address is required")
    @Valid
    private Address address;

    @NotNull(message = "Contacts are required")
    @Valid
    private Contacts contacts;

    @NotNull(message = "Arrival time is required")
    @Valid
    private ArrivalTime arrivalTime;

}
