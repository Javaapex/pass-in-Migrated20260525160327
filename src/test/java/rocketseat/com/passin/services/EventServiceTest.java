package rocketseat.com.passin.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rocketseat.com.passin.domain.attendee.Attendee;
import rocketseat.com.passin.domain.event.Event;
import rocketseat.com.passin.domain.event.exceptions.EventFullException;
import rocketseat.com.passin.domain.event.exceptions.EventNotFoundException;
import rocketseat.com.passin.dto.attendee.AttendeeIdDTO;
import rocketseat.com.passin.dto.attendee.AttendeeRequestDTO;
import rocketseat.com.passin.dto.event.EventIdDTO;
import rocketseat.com.passin.dto.event.EventRequestDTO;
import rocketseat.com.passin.dto.event.EventResponseDTO;
import rocketseat.com.passin.repositories.EventRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private AttendeeService attendeeService;

    @InjectMocks
    private EventService eventService;

    private Event sampleEvent;

    @BeforeEach
    void setUp() {
        sampleEvent = new Event();
        sampleEvent.setId("event-123");
        sampleEvent.setTitle("Test Event");
        sampleEvent.setDetails("Some details");
        sampleEvent.setMaximumAttendees(100);
        sampleEvent.setSlug("test-event");
    }

    // -------------------------
    // getEventDetail tests
    // -------------------------

    @Test
    void getEventDetail_shouldReturnEventResponseWithCorrectAttendeeCount() {
        List<Attendee> attendees = List.of(new Attendee(), new Attendee(), new Attendee());
        when(eventRepository.findById("event-123")).thenReturn(Optional.of(sampleEvent));
        when(attendeeService.getAllAttendeesFromEvent("event-123")).thenReturn(attendees);

        EventResponseDTO response = eventService.getEventDetail("event-123");

        assertNotNull(response);
        assertEquals(sampleEvent, response.event());
        assertEquals(3, response.attendeesAmount());
    }

    @Test
    void getEventDetail_shouldReturnZeroAttendeesWhenNoneRegistered() {
        when(eventRepository.findById("event-123")).thenReturn(Optional.of(sampleEvent));
        when(attendeeService.getAllAttendeesFromEvent("event-123")).thenReturn(Collections.emptyList());

        EventResponseDTO response = eventService.getEventDetail("event-123");

        assertNotNull(response);
        assertEquals(0, response.attendeesAmount());
        assertEquals(sampleEvent, response.event());
    }

    @Test
    void getEventDetail_shouldThrowEventNotFoundExceptionWhenEventDoesNotExist() {
        when(eventRepository.findById("nonexistent")).thenReturn(Optional.empty());

        EventNotFoundException exception = assertThrows(EventNotFoundException.class,
                () -> eventService.getEventDetail("nonexistent"));

        assertTrue(exception.getMessage().contains("nonexistent"));
    }

    // -------------------------
    // createEvent tests
    // -------------------------

    @Test
    void createEvent_shouldSaveEventAndReturnEventIdDTO() {
        EventRequestDTO requestDTO = new EventRequestDTO("My Event", "Details here", 50);

        Event savedEvent = new Event();
        savedEvent.setId("new-event-id");
        savedEvent.setTitle("My Event");
        savedEvent.setDetails("Details here");
        savedEvent.setMaximumAttendees(50);
        savedEvent.setSlug("my-event");

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event e = invocation.getArgument(0);
            e.setId("new-event-id");
            return e;
        });

        EventIdDTO result = eventService.createEvent(requestDTO);

        assertNotNull(result);
        assertEquals("new-event-id", result.eventId());
    }

    @Test
    void createEvent_shouldGenerateCorrectSlugFromTitle() {
        EventRequestDTO requestDTO = new EventRequestDTO("Hello World Event", "Details", 30);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event e = invocation.getArgument(0);
            e.setId("slug-event-id");
            return e;
        });

        eventService.createEvent(requestDTO);

        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());
        Event captured = captor.getValue();

        assertEquals("hello-world-event", captured.getSlug());
    }

    @Test
    void createEvent_shouldGenerateSlugWithSpecialCharactersNormalized() {
        EventRequestDTO requestDTO = new EventRequestDTO("Café & Música!", "Details", 20);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event e = invocation.getArgument(0);
            e.setId("special-event-id");
            return e;
        });

        eventService.createEvent(requestDTO);

        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event