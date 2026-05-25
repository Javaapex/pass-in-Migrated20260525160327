package rocketseat.com.passin.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import rocketseat.com.passin.domain.attendee.exceptions.AttendeeAlreadyExistException;
import rocketseat.com.passin.domain.attendee.exceptions.AttendeeNotFoundException;
import rocketseat.com.passin.domain.checkin.exceptions.CheckInAlreadyExistsException;
import rocketseat.com.passin.domain.event.exceptions.EventFullException;
import rocketseat.com.passin.domain.event.exceptions.EventNotFoundException;
import rocketseat.com.passin.dto.general.ErrorResponseDTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExceptionEntityHandlerTest {

    private ExceptionEntityHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ExceptionEntityHandler();
    }

    @Test
    void handleEventNotFound_shouldReturn404NotFound() {
        EventNotFoundException exception = new EventNotFoundException("Event not found");
        ResponseEntity response = handler.handleEventNotFound(exception);
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleEventNotFound_shouldReturnNoBody() {
        EventNotFoundException exception = new EventNotFoundException("Some event missing");
        ResponseEntity response = handler.handleEventNotFound(exception);
        assertNull(response.getBody());
    }

    @Test
    void handleEventNotFound_shouldReturn404ForAnyMessage() {
        EventNotFoundException exception = new EventNotFoundException("");
        ResponseEntity response = handler.handleEventNotFound(exception);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleEventFull_shouldReturn400BadRequest() {
        EventFullException exception = new EventFullException("Event is full");
        ResponseEntity<ErrorResponseDTO> response = handler.handleEventFull(exception);
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleEventFull_shouldReturnBodyWithExceptionMessage() {
        String message = "Event is full";
        EventFullException exception = new EventFullException(message);
        ResponseEntity<ErrorResponseDTO> response = handler.handleEventFull(exception);
        assertNotNull(response.getBody());
        assertEquals(message, response.getBody().message());
    }

    @Test
    void handleEventFull_shouldReturnBodyWithDifferentMessage() {
        String message = "No more seats available";
        EventFullException exception = new EventFullException(message);
        ResponseEntity<ErrorResponseDTO> response = handler.handleEventFull(exception);
        assertNotNull(response.getBody());
        assertEquals(message, response.getBody().message());
    }

    @Test
    void handleEventFull_shouldReturnBodyWithEmptyMessage() {
        String message = "";
        EventFullException exception = new EventFullException(message);
        ResponseEntity<ErrorResponseDTO> response = handler.handleEventFull(exception);
        assertNotNull(response.getBody());
        assertEquals(message, response.getBody().message());
    }

    @Test
    void handleAttendeeNotFound_shouldReturn404NotFound() {
        AttendeeNotFoundException exception = new AttendeeNotFoundException("Attendee not found");
        ResponseEntity response = handler.handleAttendeeNotFound(exception);
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleAttendeeNotFound_shouldReturnNoBody() {
        AttendeeNotFoundException exception = new AttendeeNotFoundException("Missing attendee");
        ResponseEntity response = handler.handleAttendeeNotFound(exception);
        assertNull(response.getBody());
    }

    @Test
    void handleAttendeeNotFound_shouldReturn404ForAnyMessage() {
        AttendeeNotFoundException exception = new AttendeeNotFoundException("");
        ResponseEntity response = handler.handleAttendeeNotFound(exception);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleAttendeeAlreadyExists_shouldReturn409Conflict() {
        AttendeeAlreadyExistException exception = new AttendeeAlreadyExistException("Attendee already exists");
        ResponseEntity response = handler.handleAttendeeAlreadyExists(exception);
        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleAttendeeAlreadyExists_shouldReturnNoBody() {
        AttendeeAlreadyExistException exception = new AttendeeAlreadyExistException("Duplicate attendee");
        ResponseEntity response = handler.handleAttendeeAlreadyExists(exception);
        assertNull(response.getBody());
    }

    @Test
    void handleAttendeeAlreadyExists_shouldReturn409ForAnyMessage() {
        AttendeeAlreadyExistException exception = new AttendeeAlreadyExistException("");
        ResponseEntity response = handler.handleAttendeeAlreadyExists(exception);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleCheckInAlreadyExists_shouldReturn409Conflict() {
        CheckInAlreadyExistsException exception = new CheckInAlreadyExistsException("CheckIn already exists");
        ResponseEntity response = handler.handleCheckInAlreadyExists(exception);
        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleCheckInAlreadyExists_shouldReturnNoBody() {
        CheckInAlreadyExistsException exception = new CheckInAlreadyEx