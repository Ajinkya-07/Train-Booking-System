package org.example.Services;

import java.io.File;
import java.io.IOException;
import java.util.*;

import org.example.Entities.Ticket;
import org.example.Entities.Train;
import org.example.Entities.User;
import org.example.Util.UserServiceUtil;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UserBookingService {
	
	private  User user;
	
	//private Train train;
	
	private List<User> userList;
	
	private ObjectMapper objectMapper = new ObjectMapper();
	
	private static final String USERS_PATH = "src/main/java/org/example/localDb/users.json";
	
	
	public UserBookingService(User user) throws IOException{
		this.user = user;
		loadUsers();
	}
	
	public UserBookingService() throws IOException{
		loadUsers();
	}
	
	public List<User> loadUsers() throws IOException{
		File users = new File(USERS_PATH);
		this.userList = objectMapper.readValue(users, new TypeReference<List<User>>() {});
		return this.userList;
	}
	
	public Boolean loginUser() {
		Optional<User> foundUser = userList.stream().filter(u -> {
			return u.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),u.getHashPassword());
		}).findFirst();
		
		if (foundUser.isPresent()) {
	        this.user = foundUser.get(); 
	        System.out.println("Login Successfull!!!");
	        return true;
	    }
		this.user =null;
		System.out.println("User not found!!!");
	    return false;
	}
	
	public Boolean signUp(User user) {
		try {
			userList.add(user);
			saveUserListToFile();
			return Boolean.TRUE;
		} catch (IOException e) {
			return  Boolean.FALSE;
		}
	}
	
	private void saveUserListToFile() throws IOException{
		File userFile = new File(USERS_PATH);
		objectMapper.writeValue(userFile, userList);
	}
	
	
	public void fetchBooking() {
		try {
			user.printTickets();
			
		} catch (Exception e) {
			System.out.println("Login into the account to check the bookings...");
		}
		
	}
	
	public List<Train> getTrains(String source,String destination) {
		try {
			if (this.user == null) {
				System.out.println("Please login first to book a seat!");
				return new ArrayList<>();
			}
			TrainService trainService = new TrainService();
			return trainService.searchTrains(source,destination);
		} catch (IOException e) {
			e.printStackTrace();
			System.out.print("Unable to fetch the trains currently...");
			return new ArrayList<>();
		}
	}
	
	public boolean bookTrainSeat(Train train, int row, int seat, String source, String destination,String dateOfTravel) {
		try {
			if (this.user == null) {
	            System.out.println("Please login first to book a seat!");
	            return Boolean.FALSE;
	        }

	        List<List<Integer>> seats = train.getSeats();
	        
	        // 1. Validate row and seat bounds
	        if (row < 0 || row >= seats.size() || seat < 0 || seat >= seats.get(row).size()) {
	            System.out.println("Invalid seat selection!");
	            return Boolean.FALSE;
	        }

	        // 2. Check if seat is available (0 = available, 1 = booked)
	        if (seats.get(row).get(seat) == 0) {
	            // Mark seat as booked
	            seats.get(row).set(seat, 1);
	            train.setSeats(seats);

	            // Save updated seat grid to trains.json
	            TrainService trainService = new TrainService();
	            trainService.addOrUpdateTrain(train);

	            // Create new Ticket with row & seat and add to logged-in user
	            Ticket newTicket = new Ticket(
	                    UUID.randomUUID().toString(),
	                    this.user.getUserId(),
	                    source,
	                    destination,
	                    dateOfTravel,
	                    train,
	                    row,
	                    seat
	            );
	            this.user.getTicketsBooked().add(newTicket);

	            // Save updated user list to users.json
	            saveUserListToFile();

	            System.out.println("Seat booked successfully! Ticket ID: " + newTicket.getTicketId());
	            return Boolean.TRUE;
	        } else {
	            System.out.println("Seat is already booked! Please choose another seat.");
	            return Boolean.FALSE;
	        }
		} catch (Exception e) {
			e.printStackTrace();
	        return Boolean.FALSE;
		}
	}
	
	public Boolean cancelBooking(String ticketId) {
	    try {
	        if (this.user == null) {
	            System.out.println("Please login first to cancel a booking!");
	            return Boolean.FALSE;
	        }

	        if (ticketId == null || ticketId.isEmpty()) {
	            System.out.println("Ticket ID cannot be empty.");
	            return Boolean.FALSE;
	        }

	        // 1. Find the ticket in the logged-in user's booked tickets
	        Optional<Ticket> ticketToCancel = this.user.getTicketsBooked().stream()
	                .filter(t -> t.getTicketId().equals(ticketId))
	                .findFirst();

	        if (ticketToCancel.isPresent()) {
	            Ticket ticket = ticketToCancel.get();

	            // 2. Free the seat (1 -> 0) in trains.json
	            TrainService trainService = new TrainService();
	            List<Train> allTrains = trainService.loadTrains();

	            for (Train t : allTrains) {
	                if (t.getTrainId().equalsIgnoreCase(ticket.getTrain().getTrainId())) {
	                    List<List<Integer>> seats = t.getSeats();
	                    int row = ticket.getRow();
	                    int seat = ticket.getSeat();

	                    if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
	                        seats.get(row).set(seat, 0);
	                        t.setSeats(seats);
	                        trainService.addOrUpdateTrain(t);
	                    }
	                    break;
	                }
	            }

	            // 3. Remove ticket from user's list and save users.json
	            this.user.getTicketsBooked().remove(ticket);
	            saveUserListToFile();

	            System.out.println("Ticket ID " + ticketId + " has been canceled.");
	            return Boolean.TRUE;
	        } else {
	            System.out.println("No ticket found with ID: " + ticketId);
	            return Boolean.FALSE;
	        }
	    } catch (IOException e) {
	        e.printStackTrace();
	        return Boolean.FALSE;
	    }
	}
}
