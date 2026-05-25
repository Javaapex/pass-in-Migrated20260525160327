package rocketseat.com.passin.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.util.UriComponentsBuilder;
import rocketseat.com.passin.domain.attendee.Attendee;
import rocketseat.com.passin.domain.attendee.exceptions.AttendeeAlreadyExistException;
import rocketseat.com.passin.domain.attendee.exceptions.AttendeeNotFoundException;
import rocketseat.com.passin.domain.checkin.CheckIn;
import rocketseat.com.passin.dto.attendee.AttendeeBadgeResponseDTO;
import rocketseat.com.passin.dto.attendee.AttendeeDetails;
import rocketseat.com.passin.dto.attendee.AttendeesListResponseDTO;
import rocketseat.com.passin.repositories.AttendeeRepository;
import rocketseat.com.passin.repositories.CheckinRepository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendeeServiceTest {

    @Mock
    private AttendeeRepository attendeeRepository;

    @Mock
    private CheckInService checkInService;

    @InjectMocks
    private AttendeeService attendeeService;

    private Attendee attendee;
    private rocketseat.com.passin.domain.event.Event event;

    @BeforeEach
    void setUp() {
        event = new rocketseat.com.passin.domain.event.Event();
        event.setId("event-123");
        event.setTitle("Test Event");
        event.setDetails("Test Details");
        event.setSlug("test-event");
        event.setMaximumAttendees(100);

        attendee = new Attendee();
        attendee.setId("attendee-123");
        attendee.setName("John Doe");
        attendee.setEmail("john.doe@example.com");
        attendee.setCreatedAt(LocalDateTime.now());
        attendee.setEvent(event);
    }

    // Tests for getAllAttendeesFromEvent
    @Test
    void getAllAttendeesFromEvent_shouldReturnListOfAttendees() {
        List<Attendee> expectedList = List.of(attendee);
        when(attendeeRepository.findByEventId("event-123")).thenReturn(expectedList);

        List<Attendee> result = attendeeService.getAllAttendeesFromEvent("event-123");

        assertEquals(1, result.size());
        assertEquals("attendee-123", result.get(0).getId());
        assertEquals("John Doe", result.get(0).getName());
        verify(attendeeRepository, times(1)).findByEventId("event-123");
    }

    @Test
    void getAllAttendeesFromEvent_shouldReturnEmptyListWhenNoAttendees() {
        when(attendeeRepository.findByEventId("event-999")).thenReturn(Collections.emptyList());

        List<Attendee> result = attendeeService.getAllAttendeesFromEvent("event-999");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(attendeeRepository, times(1)).findByEventId("event-999");
    }

    @Test
    void getAllAttendeesFromEvent_shouldReturnMultipleAttendees() {
        Attendee attendee2 = new Attendee();
        attendee2.setId("attendee-456");
        attendee2.setName("Jane Doe");
        attendee2.setEmail("jane.doe@example.com");
        attendee2.setCreatedAt(LocalDateTime.now());
        attendee2.setEvent(event);

        List<Attendee> expectedList = List.of(attendee, attendee2);
        when(attendeeRepository.findByEventId("event-123")).thenReturn(expectedList);

        List<Attendee> result = attendeeService.getAllAttendeesFromEvent("event-123");

        assertEquals(2, result.size());
        verify(attendeeRepository, times(1)).findByEventId("event-123");
    }

    // Tests for getEventsAttendee
    @Test
    void getEventsAttendee_shouldReturnAttendeesListWithCheckInInfo() {
        CheckIn checkIn = new CheckIn();
        checkIn.setCreatedAt(LocalDateTime.of(2024, 1, 15, 10, 0));
        checkIn.setAttendee(attendee);

        when(attendeeRepository.findByEventId("event-123")).thenReturn(List.of(attendee));
        when(checkInService.getCheckIn("attendee-123")).thenReturn(Optional.of(checkIn));

        AttendeesListResponseDTO result = attendeeService.getEventsAttendee("event-123");

        assertNotNull(result);
        assertNotNull(result.attendees());
        assertEquals(1, result.attendees().size());

        AttendeeDetails details = result.attendees().get(0);
        assertEquals("attendee-123", details.id());
        assertEquals("John Doe", details.name());
        assertEquals("john.doe@example.com", details.email());
        assertEquals(LocalDateTime.of(2024, 1, 15, 10, 0), details.checkedInAt());
    }

    @Test
    void getEventsAttendee_shouldReturnAttendeesListWithNullCheckInWhenNot