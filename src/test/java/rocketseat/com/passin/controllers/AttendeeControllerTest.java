package rocketseat.com.passin.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import rocketseat.com.passin.dto.attendee.AttendeeBadgeResponseDTO;
import rocketseat.com.passin.services.AttendeeService;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendeeControllerTest {

    @Mock
    private AttendeeService attendeeService;

    @InjectMocks
    private AttendeeController attendeeController;

    private UriComponentsBuilder uriComponentsBuilder;

    @BeforeEach
    void setUp() {
        uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl("http://localhost:8080");
    }

    @Test
    void getAttendeeBadge_shouldReturnOkWithBadgeResponse() {
        String attendeeId = "attendee-123";
        AttendeeBadgeResponseDTO mockResponse = mock(AttendeeBadgeResponseDTO.class);

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenReturn(mockResponse);

        ResponseEntity<AttendeeBadgeResponseDTO> result = attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(mockResponse, result.getBody());
        verify(attendeeService, times(1)).getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class));
    }

    @Test
    void getAttendeeBadge_shouldCallServiceWithCorrectAttendeeId() {
        String attendeeId = "specific-attendee-id";
        AttendeeBadgeResponseDTO mockResponse = mock(AttendeeBadgeResponseDTO.class);

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenReturn(mockResponse);

        ResponseEntity<AttendeeBadgeResponseDTO> result = attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(attendeeService).getAttendeeBadge(eq("specific-attendee-id"), any(UriComponentsBuilder.class));
    }

    @Test
    void getAttendeeBadge_shouldReturnResponseBodyFromService() {
        String attendeeId = "attendee-456";
        AttendeeBadgeResponseDTO expectedDto = mock(AttendeeBadgeResponseDTO.class);

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenReturn(expectedDto);

        ResponseEntity<AttendeeBadgeResponseDTO> result = attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        assertSame(expectedDto, result.getBody());
    }

    @Test
    void getAttendeeBadge_shouldPropagateExceptionFromService() {
        String attendeeId = "nonexistent-attendee";

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenThrow(new RuntimeException("Attendee not found"));

        assertThrows(RuntimeException.class, () ->
                attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder));
    }

    @Test
    void registerCheckIn_shouldReturnCreatedStatus() {
        String attendeeId = "attendee-789";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        ResponseEntity<?> result = attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test
    void registerCheckIn_shouldReturnLocationHeaderWithCorrectUri() {
        String attendeeId = "attendee-abc";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        ResponseEntity<?> result = attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        assertNotNull(result.getHeaders().getLocation());
        URI location = result.getHeaders().getLocation();
        assertTrue(location.toString().contains(attendeeId));
        assertTrue(location.toString().contains("/attendees/" + attendeeId + "/badge"));
    }

    @Test
    void registerCheckIn_shouldCallCheckInAttendeeServiceWithCorrectId() {
        String attendeeId = "attendee-xyz";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        verify(attendeeService, times(1)).checkInAttendee(eq("attendee-xyz"));
    }

    @Test
    void registerCheckIn_shouldReturnNullBody() {
        String attendeeId = "attendee-nullbody";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        ResponseEntity<?> result = attendeeController.registerCheckIn(attendeeId, u