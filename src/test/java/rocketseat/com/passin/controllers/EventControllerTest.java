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
import rocketseat.com.passin.dto.attendee.AttendeeIdDTO;
import rocketseat.com.passin.dto.attendee.AttendeeRequestDTO;
import rocketseat.com.passin.dto.attendee.AttendeesListResponseDTO;
import rocketseat.com.passin.dto.event.EventIdDTO;
import rocketseat.com.passin.dto.event.EventRequestDTO;
import rocketseat.com.passin.dto.event.EventResponseDTO;
import rocketseat.com.passin.services.AttendeeService;
import rocketseat.com.passin.services.EventService;

import java.net.URI;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

    @Mock
    private EventService eventService;

    @Mock
    private AttendeeService attendeeService;

    @InjectMocks
    private EventController eventController;

    private UriComponentsBuilder uriComponentsBuilder;

    @BeforeEach
    void setUp() {
        uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl("http://localhost:8080");
    }

    // ---- getEvent tests ----

    @Test
    void getEvent_shouldReturnOkWithEventResponseDTO_whenEventExists() {
        String eventId = "event-123";
        EventResponseDTO mockResponse = mock(EventResponseDTO.class);
        when(eventService.getEventDetail(eventId)).thenReturn(mockResponse);

        ResponseEntity<EventResponseDTO> response = eventController.getEvent(eventId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
        verify(eventService, times(1)).getEventDetail(eventId);
    }

    @Test
    void getEvent_shouldCallEventServiceWithCorrectId() {
        String eventId = "abc-456";
        EventResponseDTO mockResponse = mock(EventResponseDTO.class);
        when(eventService.getEventDetail(eventId)).thenReturn(mockResponse);

        ResponseEntity<EventResponseDTO> response = eventController.getEvent(eventId);

        assertNotNull(response);
        verify(eventService).getEventDetail(eq("abc-456"));
    }

    @Test
    void getEvent_shouldPropagateExceptionWhenServiceThrows() {
        String eventId = "nonexistent";
        when(eventService.getEventDetail(eventId)).thenThrow(new RuntimeException("Event not found"));

        assertThrows(RuntimeException.class, () -> eventController.getEvent(eventId));
        verify(eventService).getEventDetail(eventId);
    }

    // ---- createEvent tests ----

    @Test
    void createEvent_shouldReturnCreatedStatusWithEventIdDTO() {
        EventRequestDTO requestDTO = mock(EventRequestDTO.class);
        EventIdDTO eventIdDTO = new EventIdDTO("new-event-id");
        when(eventService.createEvent(requestDTO)).thenReturn(eventIdDTO);

        ResponseEntity<EventIdDTO> response = eventController.createEvent(requestDTO, uriComponentsBuilder);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("new-event-id", response.getBody().eventId());
    }

    @Test
    void createEvent_shouldReturnLocationHeaderWithCorrectUri() {
        EventRequestDTO requestDTO = mock(EventRequestDTO.class);
        EventIdDTO eventIdDTO = new EventIdDTO("event-xyz");
        when(eventService.createEvent(requestDTO)).thenReturn(eventIdDTO);

        ResponseEntity<EventIdDTO> response = eventController.createEvent(requestDTO, uriComponentsBuilder);

        URI location = response.getHeaders().getLocation();
        assertNotNull(location);
        assertTrue(location.toString().contains("event-xyz"));
        assertTrue(location.toString().contains("/events/"));
    }

    @Test
    void createEvent_shouldCallEventServiceWithProvidedBody() {
        EventRequestDTO requestDTO = mock(EventRequestDTO.class);
        EventIdDTO eventIdDTO = new EventIdDTO("event-abc");
        when(eventService.createEvent(requestDTO)).thenReturn(eventIdDTO);

        eventController.createEvent(requestDTO, uriComponentsBuilder);

        verify(eventService, times(1)).createEvent(requestDTO);
    }

    @Test
    void createEvent_shouldPropagateExceptionWhenServiceThrows() {
        EventRequestDTO requestDTO = mock(EventRequestDTO.class);
        when(eventService.createEvent(requestDTO)).thenThrow(new RuntimeException("Creation failed"));

        assertThrows(RuntimeException.class, () -> eventController.createEvent(requestDTO, uriComponentsBuilder));
    }

    // ---- registerParticipant tests ----

    @Test
    void registerParticipant_shouldReturnCreatedStatusWithAttendeeIdDTO() {
        String eventId = "event-001";
        AttendeeRequestDTO attendeeRequestDTO = mock(AttendeeRequestDTO.class);
        AttendeeIdDTO attendeeIdDTO = new AttendeeIdDTO("attendee-001");
        when(eventService.registerAttendeeOnEvent(eventId, attendeeRequestDTO)).thenReturn(attendeeIdDTO);