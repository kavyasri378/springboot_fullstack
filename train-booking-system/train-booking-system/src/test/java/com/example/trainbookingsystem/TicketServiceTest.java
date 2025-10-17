package com.example.trainbookingsystem;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.trainbookingsystem.entity.Ticket;
import com.example.trainbookingsystem.entity.Train;
import com.example.trainbookingsystem.entity.User;
import com.example.trainbookingsystem.repository.TicketRepository;
import com.example.trainbookingsystem.service.TicketService;
import com.example.trainbookingsystem.service.TrainService;
import com.example.trainbookingsystem.service.UserService;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserService userService;

    @Mock
    private TrainService trainService;

    @InjectMocks
    private TicketService ticketService;

    private User user;
    private Train train;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setEmail("john.doe@example.com");

        train = new Train();
        train.setId(101L);
        train.setName("Express");
        train.setSource("Chennai");
        train.setDestination("Bangalore");
        train.setBasePrice(500.0);
        train.setDiscountPercentage(10.0);

        ticket = new Ticket();
        ticket.setId(1L);
        ticket.setUser(user);
        ticket.setTrain(train);
        ticket.setBookingDate(LocalDateTime.now());
        ticket.setFinalPrice(450.0);
    }

    // ---------- getAllTickets ----------
    @Test
    void getAllTickets_ShouldReturnListOfTickets() {
        when(ticketRepository.findAll()).thenReturn(Arrays.asList(ticket));
        List<Ticket> tickets = ticketService.getAllTickets();
        assertEquals(1, tickets.size());
        assertEquals(ticket.getFinalPrice(), tickets.get(0).getFinalPrice());
        verify(ticketRepository, times(1)).findAll();
    }

    // ---------- getTicketById ----------
    @Test
    void getTicketById_WhenTicketExists_ShouldReturnTicket() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        Optional<Ticket> result = ticketService.getTicketById(1L);
        assertTrue(result.isPresent());
        assertEquals(ticket.getUser().getName(), result.get().getUser().getName());
        verify(ticketRepository).findById(1L);
    }

    @Test
    void getTicketById_WhenTicketDoesNotExist_ShouldReturnEmpty() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<Ticket> result = ticketService.getTicketById(1L);
        assertFalse(result.isPresent());
        verify(ticketRepository).findById(1L);
    }

    // ---------- createTicket ----------
    @Test
    void createTicket_ShouldSaveTicket() {
        when(userService.getUserById(1L)).thenReturn(Optional.of(user));
        when(trainService.getTrainById(101L)).thenReturn(Optional.of(train));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        Ticket result = ticketService.createTicket(1L, 101L);

        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals(train, result.getTrain());
        assertEquals(450.0, result.getFinalPrice(), 0.001);
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void createTicket_WhenUserNotFound_ShouldThrowException() {
        when(userService.getUserById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> ticketService.createTicket(1L, 101L));
        verify(userService).getUserById(1L);
        verify(trainService, never()).getTrainById(anyLong());
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void createTicket_WhenTrainNotFound_ShouldThrowException() {
        when(userService.getUserById(1L)).thenReturn(Optional.of(user));
        when(trainService.getTrainById(101L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> ticketService.createTicket(1L, 101L));
        verify(userService).getUserById(1L);
        verify(trainService).getTrainById(101L);
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    // ---------- updateTicket ----------
    @Test
    void updateTicket_ShouldUpdateAllFields() {
        Ticket updatedTicket = new Ticket();
        updatedTicket.setUser(user);
        updatedTicket.setTrain(train);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        Ticket result = ticketService.updateTicket(1L, updatedTicket);

        assertEquals(user, result.getUser());
        assertEquals(train, result.getTrain());
        verify(ticketRepository).save(ticket);
    }

    @Test
    void updateTicket_WhenDetailsAreNull_ShouldKeepOldValues() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        Ticket result = ticketService.updateTicket(1L, new Ticket());

        assertEquals(ticket.getUser(), result.getUser());
        assertEquals(ticket.getTrain(), result.getTrain());
        verify(ticketRepository).save(ticket);
    }

    @Test
    void updateTicket_WhenTicketNotFound_ShouldThrowException() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> ticketService.updateTicket(1L, new Ticket()));
        verify(ticketRepository).findById(1L);
        verify(ticketRepository, never()).save(any());
    }

    // ---------- deleteTicket ----------
    @Test
    void deleteTicket_ShouldDeleteTicket() {
        doNothing().when(ticketRepository).deleteById(1L);
        ticketService.deleteTicket(1L);
        verify(ticketRepository).deleteById(1L);
    }

    // ---------- calculateTicketPrice ----------
    @Test
    void calculateTicketPrice_ShouldReturnCorrectPrice() {
        double price = ticketService.calculateTicketPrice(500, 10);
        assertEquals(450, price, 0.001);
    }
}
