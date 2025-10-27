package com.tasks.hotelapp.service;

import com.tasks.hotelapp.dao.HotelsRepository;
import com.tasks.hotelapp.exception.HotelAlreadyExistsException;
import com.tasks.hotelapp.exception.HotelNotFoundException;
import com.tasks.hotelapp.exception.NotValidDataException;
import com.tasks.hotelapp.mapper.HotelMapper;
import com.tasks.hotelapp.model.Address;
import com.tasks.hotelapp.model.ArrivalTime;
import com.tasks.hotelapp.model.Contacts;
import com.tasks.hotelapp.model.dto.HotelCreateDto;
import com.tasks.hotelapp.model.dto.HotelDto;
import com.tasks.hotelapp.model.entity.Hotel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelsRepository hotelsRepository;

    @Mock
    private HotelMapper hotelMapper;

    @InjectMocks
    private HotelService hotelService;

    private Hotel testHotel;
    private HotelDto testHotelDto;
    private HotelCreateDto testHotelCreateDto;
    private Address testAddress;
    private Contacts testContacts;
    private ArrivalTime testArrivalTime;

    @BeforeEach
    void setUp() {
        testAddress = new Address(123, "Main Street", "New York", "USA", "10001");
        testContacts = new Contacts("+1234567890", "test@hotel.com");
        testArrivalTime = new ArrivalTime("14:00", "12:00");

        testHotel = Hotel.builder()
                .id(1L)
                .name("Test Hotel")
                .description("Test Description")
                .brand("Test Brand")
                .address(testAddress)
                .contacts(testContacts)
                .arrivalTime(testArrivalTime)
                .amenities(Arrays.asList("WiFi", "Pool"))
                .build();

        testHotelDto = new HotelDto();
        testHotelDto.setId(1L);
        testHotelDto.setName("Test Hotel");
        testHotelDto.setDescription("Test Description");
        testHotelDto.setBrand("Test Brand");
        testHotelDto.setAddress(testAddress);
        testHotelDto.setContacts(testContacts);
        testHotelDto.setArrivalTime(testArrivalTime);
        testHotelDto.setAmenities(Arrays.asList("WiFi", "Pool"));

        testHotelCreateDto = new HotelCreateDto();
        testHotelCreateDto.setName("Test Hotel");
        testHotelCreateDto.setDescription("Test Description");
        testHotelCreateDto.setBrand("Test Brand");
        testHotelCreateDto.setAddress(testAddress);
        testHotelCreateDto.setContacts(testContacts);
        testHotelCreateDto.setArrivalTime(testArrivalTime);
    }

    @Test
    void getAllHotels_ShouldReturnListOfHotelDtos() {
        List<Hotel> hotels = Arrays.asList(testHotel);
        when(hotelsRepository.findAll()).thenReturn(hotels);
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        List<HotelDto> result = hotelService.getAllHotels();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testHotelDto, result.get(0));
        verify(hotelsRepository).findAll();
        verify(hotelMapper).toDto(testHotel);
    }

    @Test
    void getHotelById_WhenHotelExists_ShouldReturnHotelDto() {
        when(hotelsRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        HotelDto result = hotelService.getHotelById(1L);

        assertNotNull(result);
        assertEquals(testHotelDto, result);
        verify(hotelsRepository).findById(1L);
        verify(hotelMapper).toDto(testHotel);
    }

    @Test
    void getHotelById_WhenHotelNotExists_ShouldThrowHotelNotFoundException() {
        when(hotelsRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(HotelNotFoundException.class, () -> hotelService.getHotelById(1L));
        verify(hotelsRepository).findById(1L);
        verify(hotelMapper, never()).toDto(any());
    }

    @Test
    void getFilteredHotels_WithAllFilters_ShouldReturnFilteredHotels() {
        List<Hotel> hotels = Arrays.asList(testHotel);
        List<String> amenities = Arrays.asList("WiFi");
        when(hotelsRepository.findAll(any(Specification.class))).thenReturn(hotels);
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        List<HotelDto> result = hotelService.getFilteredHotels("Test Brand", "New York", "USA", amenities);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testHotelDto, result.get(0));
        verify(hotelsRepository).findAll(any(Specification.class));
        verify(hotelMapper).toDto(testHotel);
    }

    @Test
    void createHotel_WhenValidData_ShouldCreateAndReturnHotel() {
        when(hotelsRepository.existsHotelByAddressAndName(testAddress, "Test Hotel")).thenReturn(false);
        when(hotelMapper.toEntity(testHotelCreateDto)).thenReturn(testHotel);
        when(hotelsRepository.save(testHotel)).thenReturn(testHotel);
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        HotelDto result = hotelService.createHotel(testHotelCreateDto);

        assertNotNull(result);
        assertEquals(testHotelDto, result);
        verify(hotelsRepository).existsHotelByAddressAndName(testAddress, "Test Hotel");
        verify(hotelMapper).toEntity(testHotelCreateDto);
        verify(hotelsRepository).save(testHotel);
        verify(hotelMapper).toDto(testHotel);
    }

    @Test
    void createHotel_WhenHotelAlreadyExists_ShouldThrowHotelAlreadyExistsException() {
        when(hotelsRepository.existsHotelByAddressAndName(testAddress, "Test Hotel")).thenReturn(true);

        assertThrows(HotelAlreadyExistsException.class, () -> hotelService.createHotel(testHotelCreateDto));
        verify(hotelsRepository).existsHotelByAddressAndName(testAddress, "Test Hotel");
        verify(hotelMapper, never()).toEntity(any());
        verify(hotelsRepository, never()).save(any());
    }

    @Test
    void addAmenities_WhenHotelNotExists_ShouldThrowHotelNotFoundException() {
        List<String> newAmenities = Arrays.asList("Gym", "Spa");
        when(hotelsRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(HotelNotFoundException.class, () -> hotelService.addAmenities(1L, newAmenities));
        verify(hotelsRepository).findById(1L);
        verify(hotelsRepository, never()).save(any());
    }

    @Test
    void addAmenities_WhenAmenitiesAlreadyExist_ShouldThrowResponseStatusException() {
        List<String> existingAmenities = Arrays.asList("WiFi", "Pool");
        Hotel hotelWithAmenities = spy(testHotel);
        when(hotelsRepository.findById(1L)).thenReturn(Optional.of(hotelWithAmenities));
        when(hotelWithAmenities.addToAmenities(existingAmenities)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> hotelService.addAmenities(1L, existingAmenities));
        verify(hotelsRepository).findById(1L);
        verify(hotelWithAmenities).addToAmenities(existingAmenities);
        verify(hotelsRepository, never()).save(any());
    }

    @Test
    void getHistogram_WithBrandParameter_ShouldReturnBrandHistogram() {
        Hotel hotel2 = Hotel.builder()
                .brand("Another Brand")
                .address(testAddress)
                .build();
        List<Hotel> hotels = Arrays.asList(testHotel, hotel2);
        when(hotelsRepository.findAll()).thenReturn(hotels);

        Map<String, Integer> result = hotelService.getHistogram("brand");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get("Test Brand"));
        assertEquals(1, result.get("Another Brand"));
        verify(hotelsRepository).findAll();
    }

    @Test
    void getHistogram_WithCityParameter_ShouldReturnCityHistogram() {
        Address address2 = new Address(456, "Second Street", "Los Angeles", "USA", "90001");
        Hotel hotel2 = Hotel.builder()
                .brand("Test Brand")
                .address(address2)
                .build();
        List<Hotel> hotels = Arrays.asList(testHotel, hotel2);
        when(hotelsRepository.findAll()).thenReturn(hotels);

        Map<String, Integer> result = hotelService.getHistogram("city");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get("New York"));
        assertEquals(1, result.get("Los Angeles"));
        verify(hotelsRepository).findAll();
    }

    @Test
    void getHistogram_WithAmenitiesParameter_ShouldReturnAmenitiesHistogram() {
        Hotel hotel2 = Hotel.builder()
                .brand("Test Brand")
                .address(testAddress)
                .amenities(Arrays.asList("WiFi", "Gym"))
                .build();
        List<Hotel> hotels = Arrays.asList(testHotel, hotel2);
        when(hotelsRepository.findAll()).thenReturn(hotels);

        Map<String, Integer> result = hotelService.getHistogram("amenities");

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(2, result.get("WiFi"));
        assertEquals(1, result.get("Pool"));
        assertEquals(1, result.get("Gym"));
        verify(hotelsRepository).findAll();
    }

    @Test
    void getHistogram_WithInvalidParameter_ShouldThrowNotValidDataException() {
        when(hotelsRepository.findAll()).thenReturn(Arrays.asList(testHotel));

        assertThrows(NotValidDataException.class, () -> hotelService.getHistogram("invalid"));
        verify(hotelsRepository).findAll();
    }
}