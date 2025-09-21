package com.server.utility;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.server.enums.ResponseStatus;
import com.server.rules.Validator;
import com.server.schemas.*;
import com.server.service.*;
import com.server.utility.adapters.LocalDateAdapter;
import com.server.utility.adapters.LocalDateTimeAdapter;
import com.server.utility.cases.Login;
import com.server.utility.cases.PersonalAccount;
import com.server.utility.cases.Signup;
import com.server.utility.cases.TicketFormer;
import com.server.utility.gson.DeserializeExclusionStrategy;
import com.server.utility.gson.SerializeExclusionStrategy;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientThread implements Runnable {
    private Socket clientSocket;
    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    private CinemaRoomService cinemaRoomService = new CinemaRoomService();
    private CommentService commentService = new CommentService();
    private GenreService genreService = new GenreService();
    private MovieService movieService = new MovieService();
    private PosterService posterService = new PosterService();
    private RatingService ratingService = new RatingService();
    private SeanceService seanceService = new SeanceService();
    private SeatReservationService seatReservationService = new SeatReservationService();
    private SeatService seatService = new SeatService();
    private TicketService ticketService = new TicketService();
    private UserDataService userDataService = new UserDataService();
    private UserService userService = new UserService();

    private User loggedInUser;

    public ClientThread(Socket clientSocket) throws IOException {
        this.clientSocket = clientSocket;
        gson = new GsonBuilder()
                .addSerializationExclusionStrategy(new SerializeExclusionStrategy())
                .addDeserializationExclusionStrategy(new DeserializeExclusionStrategy())
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        request = new Request();
        response = new Response();
        in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        out = new PrintWriter(clientSocket.getOutputStream());
        loggedInUser = null;
    }

    public void run() {
        try {
            while (clientSocket.isConnected()) {
                String message = in.readLine();
                request = gson.fromJson(message, request.getClass());
                switch (request.getRequestType()) {
                    case SIGNUP: {
                        if (loggedInUser != null) {
                            new Signup().register(gson, request, response, userDataService, userService);
                        }
                        else {
                            loggedInUser = new Signup().register(gson, request, response, userDataService, userService);
                        }
                        break;
                    }
                    case LOGIN: {
                        loggedInUser = new Login().auth(gson, request, response, userService);
                        break;
                    }
                    case UPDATE_USERDATA: {
                        new PersonalAccount().updateUserData(gson, request, response, userDataService, loggedInUser);
                        break;
                    }
                    case UPDATE_USER_PASSWORD: {
                        new PersonalAccount().updateUserPassword(gson, request, response, userService, loggedInUser);
                        break;
                    }
                    case CHECK_PASSWORD: {
                        new PersonalAccount().checkPass(gson, request, response, loggedInUser.getPassword());
                        break;
                    }
                    case UPDATE_USER_ICON: {
                        new PersonalAccount().updateUserIcon(gson, request, response, userDataService, loggedInUser);
                        break;
                    }
                    case UPDATE_USER_LOGIN: {
                        new PersonalAccount().updateLogin(gson, request, response, userService, loggedInUser);
                        break;
                    }
                    case ADD_CASH: {
                        new PersonalAccount().addCash(gson, request, response, userDataService, loggedInUser);
                        break;
                    }
                    case GET_ALL_POSTERS: {
                        try {
                            List<Poster> posters = posterService.findAllObjects();
                            System.out.println(posters.getFirst());
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(posters));
                            System.out.println(posters);
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных афиш");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_USER_RATING: {
                        try {
                            Rating rating = ratingService.findObjectPosterUserId(gson.fromJson(request.getRequestMessage(), Poster.class).getId(), loggedInUser.getId());
                            if (rating == null) {
                                response.setResponseStatus(ResponseStatus.NO_RESULT);
                                response.setResponseMessage("Нет реакции");
                            } else {
                                response.setResponseStatus(ResponseStatus.OK);
                                rating.setUser(loggedInUser);
                                rating.setPoster(gson.fromJson(request.getRequestMessage(), Poster.class));
                                response.setResponseMessage(gson.toJson(rating));
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Не удалось получить реакцию");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case INSERT_USER_RATING: {
                        try {
                            Rating rating = gson.fromJson(request.getRequestMessage(), Rating.class);
                            ratingService.saveObject(rating);
                            Rating newRating = ratingService.findObjectPosterUserId(rating.getPoster().getId(), loggedInUser.getId());
                            if (newRating != null) {
                                response.setResponseStatus(ResponseStatus.OK);
                                newRating.setUser(loggedInUser);
                                newRating.setPoster(rating.getPoster());
                                response.setResponseMessage(gson.toJson(newRating));
                            } else {
                                throw new IOException();
                            }
                        } catch (IOException e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Не удалось добавить рейтинг");
                        }
                        break;
                    }
                    case DELETE_USER_RATING: {
                        Rating rating = gson.fromJson(request.getRequestMessage(), Rating.class);
                        ratingService.deleteObject(rating);
                        response.setResponseStatus(ResponseStatus.OK);
                        response.setResponseMessage("");
                        break;
                    }
                    case UPDATE_USER_RATING: {
                        Rating rating = gson.fromJson(request.getRequestMessage(), Rating.class);
                        ratingService.updateObject(rating);
                        response.setResponseStatus(ResponseStatus.OK);
                        response.setResponseMessage("");
                        break;
                    }
                    case INSERT_COMMENT: {
                        Comment comment = gson.fromJson(request.getRequestMessage(), Comment.class);
                        commentService.saveObject(comment);
                        response.setResponseStatus(ResponseStatus.OK);
                        response.setResponseMessage("");
                        break;
                    }
                    case INSERT_RESERVATION: {
                        SeatReservation reservation = gson.fromJson(request.getRequestMessage(), SeatReservation.class);
                        SeatReservation foundReservation = seatReservationService.findObjectSeanceSeatId(reservation.getSeance().getId(), reservation.getSeat().getId());
                        if (foundReservation != null) {
                            if (foundReservation.getEndReservation().isBefore(LocalDateTime.now()) || foundReservation.getEndReservation().equals(LocalDateTime.now())) {
                                seatReservationService.deleteObject(foundReservation);
                            } else {
                                response.setResponseStatus(ResponseStatus.UNIQUE_RESULT_ERROR);
                                response.setResponseMessage("Это место уже забронировано");
                                return;
                            }
                        }
                        List<SeatReservation> reservations = seatReservationService.findAllObjectsSeanceUserId(reservation.getSeance().getId(), reservation.getUser().getId());
                        for (SeatReservation reservation1 : reservations) {
                            reservation1.setEndReservation(reservation.getEndReservation());
                            seatReservationService.updateObject(reservation1);
                        }
                        seatReservationService.saveObject(reservation);
                        response.setResponseStatus(ResponseStatus.OK);
                        response.setResponseMessage(gson.toJson(seatReservationService.findObjectSeanceSeatId(reservation.getSeance().getId(), reservation.getSeat().getId())));
                        break;
                    }
                    case DELETE_RESERVATION: {
                        SeatReservation reservation = gson.fromJson(request.getRequestMessage(), SeatReservation.class);
                        if (seatReservationService.findObjectId(reservation.getId()) != null) {
                            seatReservationService.deleteObject(reservation);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } else {
                            response.setResponseStatus(ResponseStatus.NO_RESULT);
                            response.setResponseMessage("Бронь уже была удалена");
                        }
                        break;
                    }
                    case GET_SEANCE_RESERVATIONS: {
                        try {
                            int seanceId = gson.fromJson(request.getRequestMessage(), Integer.class);
                            List<SeatReservation> reservations = seatReservationService.findAllObjects();
                            List<SeatReservation> seanceReservations = reservations.stream().filter(reservation -> reservation.getSeance().getId() == seanceId).toList();
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(seanceReservations));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных броней");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_SEANCE_USER_RESERVATION: {
                        try {
                            List<SeatReservation> reservations = seatReservationService.findAllObjectsSeanceUserId(gson.fromJson(request.getRequestMessage(), Seance.class).getId(), loggedInUser.getId());
                            if (reservations == null) {
                                response.setResponseStatus(ResponseStatus.NO_RESULT);
                                response.setResponseMessage("Нет броней");
                            } else {
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage(gson.toJson(reservations));
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Не удалось получить бронь");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_SEANCE_TICKETS: {
                        try {
                            int seanceId = gson.fromJson(request.getRequestMessage(), Integer.class);
                            List<Ticket> tickets = ticketService.findAllObjects();
                            List<Ticket> seanceTickets = tickets.stream().filter(ticket -> ticket.getSeance().getId() == seanceId).toList();
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(seanceTickets));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных билетов");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case INSERT_TICKET: {
                        try {
                            Ticket ticket = gson.fromJson(request.getRequestMessage(), Ticket.class);
                            ticketService.saveObject(ticket);
                            if (ticket.getUser() != null) {
                                UserData currUserData = new UserData(ticket.getUser().getUserData());
                                currUserData.setCash(currUserData.getCash() - ticket.getSeance().getPrice().doubleValue());
                                userDataService.updateObject(currUserData);
                                loggedInUser.getUserData().setCash(currUserData.getCash());
                            }
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Не удалось получить билет");
                        }
                        break;
                    }
                    case GET_USER: {
                        try {
                            User currUser = userService.findObjectLogin(gson.fromJson(response.getResponseMessage(), String.class));
                            if (currUser == null) {
                                response.setResponseStatus(ResponseStatus.NO_RESULT);
                                response.setResponseMessage("Не удалось найти пользователя");
                            } else {
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage(gson.toJson(currUser));
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Ошибка запроса");
                        }
                        break;
                    }
                    case DELETE_USER_ACCOUNT: {
                        User currUser = gson.fromJson(request.getRequestMessage(), User.class);
                        userDataService.deleteObject(currUser.getUserData());
                        response.setResponseStatus(ResponseStatus.OK);
                        response.setResponseMessage("");
                        break;
                    }
                    case GET_USER_RESERVATIONS: {
                        try {
                            int currUserId = gson.fromJson(request.getRequestMessage(), User.class).getId();
                            List<SeatReservation> reservations = seatReservationService.findAllObjects();
                            List<SeatReservation> userReservations = reservations.stream().filter(reservation -> reservation.getUser().getId() == currUserId).toList();
                            List<Integer> seanceIds = userReservations.stream().map(reservation -> reservation.getSeance().getId()).distinct().toList();
                            Map<Integer, List<SeatReservation>> userReservationsMap = new HashMap<>();
                            SerializeExclusionStrategy exclusionStrategy = new SerializeExclusionStrategy();
                            exclusionStrategy.setIncludeSeance(true);
                            exclusionStrategy.setIncludeMovie(true);
                            Gson gson1 = new GsonBuilder()
                                    .addSerializationExclusionStrategy(exclusionStrategy)
                                    .addDeserializationExclusionStrategy(new DeserializeExclusionStrategy())
                                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                                    .create();
                            int i = 0;
                            for (Integer id : seanceIds) {
                                  i++;
                                  List<SeatReservation> userSeanceReservations = userReservations.stream().filter(reservation -> reservation.getSeance().getId() == id).toList();
                                  for (SeatReservation reservation : userSeanceReservations) {
                                      reservation.getSeance().setSeatReservations(null);
                                      reservation.getSeance().getMovie().setSeances(null);
                                      reservation.getSeance().setTickets(null);
                                  }
                                  userReservationsMap.put(i, userSeanceReservations);
                            }
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson1.toJson(userReservationsMap));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных броней");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_USER_TICKETS: {
                        try {
                            int currUserId = gson.fromJson(request.getRequestMessage(), User.class).getId();
                            List<Ticket> tickets = ticketService.findAllObjects();
                            List<Ticket> userTickets = tickets.stream().filter(ticket -> ticket.getUser() != null && ticket.getUser().getId() == currUserId).toList();

                            Map<Integer, Ticket> userTicketsMap = new HashMap<>();
                            SerializeExclusionStrategy exclusionStrategy = new SerializeExclusionStrategy();
                            exclusionStrategy.setIncludeSeance(true);
                            exclusionStrategy.setIncludeMovie(true);
                            Gson gson1 = new GsonBuilder()
                                    .addSerializationExclusionStrategy(exclusionStrategy)
                                    .addDeserializationExclusionStrategy(new DeserializeExclusionStrategy())
                                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                                    .create();
                            int i = 0;
                            for (Ticket ticket : userTickets) {
                                i++;
                                ticket.getSeance().setTickets(null);
                                ticket.getSeance().getMovie().setSeances(null);
                                ticket.getSeance().setSeatReservations(null);
                                userTicketsMap.put(i, ticket);
                            }

                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson1.toJson(userTicketsMap));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных билетов");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_TICKET: {
                        new TicketFormer().printTicket(gson, request, response);
                        break;
                    }
                    case GET_ALL_GENRES: {
                        try {
                            List<Genre> genres = genreService.findAllObjects();
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(genres));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных афиш");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_FREE_MOVIES: {
                        try {
                            List<Movie> movies = movieService.findAllFreeMovies();
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(movies));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных фильмов");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_ALL_CINEMA_ROOMS: {
                        try {
                            List<CinemaRoom> rooms = cinemaRoomService.findAllObjects();
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(rooms));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных кинозалов");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_ALL_MOVIES: {
                        try {
                            List<Movie> movies = movieService.findAllObjects();
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(movies));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных фильмов");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_ALL_SEANCES: {
                        try {
                            List<Seance> seances = seanceService.findAllObjects();
                            response.setResponseStatus(ResponseStatus.OK);
                            SerializeExclusionStrategy exclusionStrategy = new SerializeExclusionStrategy();
                            exclusionStrategy.setIncludeMovie(true);
                            Gson gson1 = new GsonBuilder()
                                    .addSerializationExclusionStrategy(exclusionStrategy)
                                    .addDeserializationExclusionStrategy(new DeserializeExclusionStrategy())
                                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                                    .create();
                            for (Seance seance : seances) {
                                seance.getMovie().setSeances(null);
                            }
                            response.setResponseMessage(gson1.toJson(seances));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных афиш");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case GET_ALL_USERS: {
                        try {
                            List<User> users = userService.findAllObjects();
                            User userToRemove = users.stream().filter(user -> user.getRole().equals("Admin")).findFirst().get();
                            users.remove(userToRemove);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage(gson.toJson(users));
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Нет доступных афиш");
                            System.out.println(e.getMessage());
                        }
                        break;
                    }
                    case ADD_GENRE: {
                        try {
                            Genre genre = gson.fromJson(request.getRequestMessage(), Genre.class);
                            Genre foundGenre = genreService.findObjectName(genre.getGenreName());
                            if (foundGenre == null) {
                                genreService.saveObject(genre);
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage("");
                            } else {
                                response.setResponseStatus(ResponseStatus.UNIQUE_RESULT_ERROR);
                                response.setResponseMessage("Жанр с таким названием уже существует");
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case ADD_MOVIE: {
                        try {
                            Movie movie = gson.fromJson(request.getRequestMessage(), Movie.class);
                            Movie foundMovie = movieService.findObjectTitle(movie.getTitle());
                            if (foundMovie == null) {
                                movieService.saveObject(movie);
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage("");
                            } else {
                                response.setResponseStatus(ResponseStatus.UNIQUE_RESULT_ERROR);
                                response.setResponseMessage("Фильм с таким названием уже существует");
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case ADD_POSTER: {
                        try {
                            Poster poster = gson.fromJson(request.getRequestMessage(), Poster.class);
                            if (!Validator.checkIconURL(poster.getPosterURL())) {
                                response.setResponseStatus(ResponseStatus.BAD_ICON);
                                response.setResponseMessage("Форматы .jp(e)g, .png");
                                break;
                            }
                            try {
                                URL url = new URL(poster.getPosterURL());
                                BufferedImage image = ImageIO.read(url);
                            } catch (IOException e) {
                                response.setResponseStatus(ResponseStatus.BAD_ICON);
                                response.setResponseMessage("Нерабочая ссылка на фотографию");
                                break;
                            }
                            posterService.saveObject(poster);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case ADD_SEANCE: {
                        try {
                            Seance seance = gson.fromJson(request.getRequestMessage(), Seance.class);
                            if (seance.getStartTime().isBefore(LocalDateTime.now())) {
                                response.setResponseStatus(ResponseStatus.BAD_DATE);
                                response.setResponseMessage("Нельзя поставить сеанс в прошлом");
                                break;
                            }
                            if (seanceService.isTimeIsBusy(seance)) {
                                response.setResponseStatus(ResponseStatus.BAD_TIME);
                                response.setResponseMessage("В данное время уже планируется другой сеанс");
                                break;
                            }
                            seanceService.saveObject(seance);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case ADD_CINEMA_ROOM: {
                        try {
                            CinemaRoom room = gson.fromJson(request.getRequestMessage(), CinemaRoom.class);
                            CinemaRoom foundRoom = cinemaRoomService.findObjectName(room.getCinemaRoomName());
                            if (foundRoom == null) {
                                cinemaRoomService.saveObject(room);
                                int rows = room.getTotalSeats() / 9;
                                for (int i = 0; i < rows; i++) {
                                    char rowChar = (char) ('A' + i);
                                    for (int j = 0; j < 9; j++) {
                                        Seat seat = new Seat();
                                        seat.setCinemaRoom(room);
                                        seat.setRow(rowChar);
                                        seat.setSeatNumber(j + 1);
                                        seatService.saveObject(seat);
                                    }
                                }
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage("");
                            } else {
                                response.setResponseStatus(ResponseStatus.UNIQUE_RESULT_ERROR);
                                response.setResponseMessage("Кинозал с таким названием уже существует");
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case DELETE_GENRE: {
                        Genre genre = gson.fromJson(request.getRequestMessage(), Genre.class);
                        if (genreService.findObjectId(genre.getId()) != null) {
                            genreService.deleteObject(genre);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } else {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Такого жанра не существует!");
                        }
                        break;
                    }
                    case DELETE_MOVIE: {
                        Movie movie = gson.fromJson(request.getRequestMessage(), Movie.class);
                        if (movieService.findObjectId(movie.getId()) != null) {
                            movieService.deleteObject(movie);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } else {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Такого фильма не существует!");
                        }
                        break;
                    }
                    case DELETE_POSTER: {
                        Poster poster = gson.fromJson(request.getRequestMessage(), Poster.class);
                        if (posterService.findObjectId(poster.getId()) != null) {
                            posterService.deleteObject(poster);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } else {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Такой афиши не существует!");
                        }
                        break;
                    }
                    case DELETE_SEANCE: {
                        Seance seance = gson.fromJson(request.getRequestMessage(), Seance.class);
                        if (seanceService.findObjectId(seance.getId()) != null) {
                            seanceService.deleteObject(seance);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } else {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Такого сеанса не существует!");
                        }
                        break;
                    }
                    case DELETE_CINEMA_ROOM: {
                        CinemaRoom room = gson.fromJson(request.getRequestMessage(), CinemaRoom.class);
                        if (cinemaRoomService.findObjectId(room.getId()) != null) {
                            cinemaRoomService.deleteObject(room);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } else {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage("Такого кинозала не существует!");
                        }
                        break;
                    }
                    case UPDATE_GENRE: {
                        try {
                            Genre genre = gson.fromJson(request.getRequestMessage(), Genre.class);
                            Genre foundGenre = genreService.findObjectName(genre.getGenreName());
                            if (foundGenre != null && genre.getId() != foundGenre.getId()) {
                                response.setResponseStatus(ResponseStatus.UNIQUE_RESULT_ERROR);
                                response.setResponseMessage("Жанр с таким названием уже существует");
                            } else {
                                genreService.updateObject(genre);
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage("");
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case UPDATE_CINEMA_ROOM: {
                        try {
                            CinemaRoom room = gson.fromJson(request.getRequestMessage(), CinemaRoom.class);
                            CinemaRoom foundRoom = cinemaRoomService.findObjectName(room.getCinemaRoomName());
                            if (foundRoom != null && room.getId() != foundRoom.getId()) {
                                response.setResponseStatus(ResponseStatus.UNIQUE_RESULT_ERROR);
                                response.setResponseMessage("Кинозал с таким названием уже существует");
                            } else {
                                cinemaRoomService.updateObject(room);
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage("");
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case UPDATE_MOVIE: {
                        try {
                            Movie movie = gson.fromJson(request.getRequestMessage(), Movie.class);
                            Movie foundMovie = movieService.findObjectTitle(movie.getTitle());
                            if (foundMovie != null && movie.getId() != foundMovie.getId()) {
                                response.setResponseStatus(ResponseStatus.UNIQUE_RESULT_ERROR);
                                response.setResponseMessage("Фильм с таким названием уже существует");
                            } else {
                                movieService.updateObject(movie);
                                response.setResponseStatus(ResponseStatus.OK);
                                response.setResponseMessage("");
                            }
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case UPDATE_POSTER: {
                        try {
                            Poster poster = gson.fromJson(request.getRequestMessage(), Poster.class);
                            if (!Validator.checkIconURL(poster.getPosterURL())) {
                                response.setResponseStatus(ResponseStatus.BAD_ICON);
                                response.setResponseMessage("Форматы .jp(e)g, .png");
                            }
                            try {
                                URL url = new URL(poster.getPosterURL());
                                BufferedImage image = ImageIO.read(url);
                            } catch (IOException e) {
                                response.setResponseStatus(ResponseStatus.BAD_ICON);
                                response.setResponseMessage("Нерабочая ссылка на фотографию");
                                break;
                            }
                            posterService.updateObject(poster);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case UPDATE_SEANCE: {
                        try {
                            Seance seance = gson.fromJson(request.getRequestMessage(), Seance.class);
                            if (seance.getStartTime().isBefore(LocalDateTime.now())) {
                                response.setResponseStatus(ResponseStatus.BAD_DATE);
                                response.setResponseMessage("Нельзя поставить сеанс в прошлом");
                                break;
                            }
                            if (seanceService.isTimeIsBusy(seance)) {
                                response.setResponseStatus(ResponseStatus.BAD_TIME);
                                response.setResponseMessage("В данное время уже планируется другой сеанс");
                                break;
                            }
                            seanceService.updateObject(seance);
                            response.setResponseStatus(ResponseStatus.OK);
                            response.setResponseMessage("");
                        } catch (Exception e) {
                            response.setResponseStatus(ResponseStatus.ERROR);
                            response.setResponseMessage(e.getMessage());
                        }
                        break;
                    }
                    case UPDATE_USER_BLOCK_STATUS: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        userService.updateObject(user);
                        response.setResponseStatus(ResponseStatus.OK);
                        response.setResponseMessage("");
                        break;
                    }
                    default:
                        response = new Response(ResponseStatus.ERROR, "Неизвестный тип запроса");
                        break;
                }
                String responseMessage = gson.toJson(response);
                System.out.println(responseMessage);
                out.println(responseMessage);
                out.flush();
            }
        } catch (IOException e) {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (IOException err) {
                System.err.println("Ошибка при закрытии сокета: " + err.getMessage());
            }
        }
    }
}
