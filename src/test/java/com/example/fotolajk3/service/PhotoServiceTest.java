package com.example.fotolajk3.service;

import com.example.fotolajk3.dto.PhotoDto;
import com.example.fotolajk3.model.Photo;
import com.example.fotolajk3.repository.PhotoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {

    @Mock
    private PhotoRepository photoRepository;

    @InjectMocks
    private PhotoService photoService;

    @Test
    void getAllPhotos_shouldReturnDtosAndCallRepository() {
        // given: repozitorijum vraća dve fotografije
        Photo p1 = new Photo();
        p1.setId(1L);
        p1.setTitle("Slika 1");

        Photo p2 = new Photo();
        p2.setId(2L);
        p2.setTitle("Slika 2");

        List<Photo> mockedList = List.of(p1, p2);
        given(photoRepository.findAll()).willReturn(mockedList);

        // when: pozivamo servis
        List<PhotoDto> result = photoService.getAllPhotos();

        // then: očekujemo da su vraćena 2 DTO objekta
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
        verify(photoRepository).findAll();
    }
}
