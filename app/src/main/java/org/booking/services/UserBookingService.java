package org.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.booking.entities.Ticket;
import org.booking.entities.Train;
import org.booking.entities.User;
import org.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class UserBookingService
{
    private User user;

    private List<User> userList;

    private ObjectMapper objectMapper = new ObjectMapper();

    private static final String USERS_PATH = "app/src/main/java/org/booking/localDb/users.json";

    public UserBookingService(User user1) throws IOException
    {
        this.user = user1;
        loadUsers();
    }

    public UserBookingService() throws IOException{
        loadUsers();
    }
    public List<User> loadUsers() {
        File usersFile = new File(USERS_PATH);
        if (!usersFile.exists()) {
            userList = new java.util.ArrayList<>();
            return userList;
        }

        try {
            userList = objectMapper.readValue(usersFile, new com.fasterxml.jackson.core.type.TypeReference<List<User>>() {});
        } catch (IOException e) {
            System.err.println("Failed to load users: " + e.getMessage());
            userList = new java.util.ArrayList<>();
        }
        return userList;
    }


    public Boolean loginUser(){
        Optional<User> foundUser = userList.stream().filter(user1 -> {

            // stream has not completed yet
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getHashedPassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    public Boolean signUp(User user1){
        if (user1 == null) return Boolean.FALSE;
        try{
            if (userList == null) userList = new java.util.ArrayList<>();
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException ex){
            System.err.println("Failed to save users: " + ex.getMessage());
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile() throws IOException {
        File userFile = new File(USERS_PATH);
        File parent = userFile.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                throw new IOException("Could not create directories: " + parent.getAbsolutePath());
            }
        }
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(userFile, userList);
    }

    public void fetchBooking(){
        Optional<User> userFetched = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getHashedPassword());
        }).findFirst();
        userFetched.ifPresent(User::printTickets);

    }

    public List<Train> getTrains(String source, String destination) throws IOException{
        TrainService trainService = new TrainService();
        return trainService.searchTrains(source,destination);
    }

    public Boolean cancelBooking(String ticketId){
      Optional<Ticket> ticketFound = user.getTicketsBooked().stream().filter(t -> t.getTicketId().equals(ticketId)).findFirst();
      if(ticketFound.isPresent()){
          Ticket ticket = ticketFound.get();
          user.getTicketsBooked().remove(ticket);
          return true;
      }
      return false;
    }


}
