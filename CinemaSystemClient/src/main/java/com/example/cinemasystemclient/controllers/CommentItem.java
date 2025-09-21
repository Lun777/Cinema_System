package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.schemas.Comment;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class CommentItem {
    @FXML
    private ImageView userImage;
    @FXML
    private Label loginAndTime;
    @FXML
    private Text text;

    private Comment comment;

    public void setComment(Comment comment) {
        this.comment = comment;
        userImage.setImage(new Image(comment.getUser().getUserData().getIconURL(), true));
        userImage.setCache(true);
        loginAndTime.setText(comment.getUser().getLogin() + " - " + getTimeDiff(comment.getCreationTime()));
        text.setText(comment.getBody());
    }

    public Comment getComment() {
        return comment;
    }

    public String getTimeDiff(LocalDateTime dateTime) {
        long secondsDiff = ChronoUnit.SECONDS.between(dateTime, LocalDateTime.now());

        if (secondsDiff >= 2419200) {
            int day = dateTime.getDayOfMonth();
            int month = dateTime.getMonthValue();
            int year = dateTime.getYear();
            int hours = dateTime.getHour();
            int minutes = dateTime.getMinute();

            return String.format("%02d:%02d:%04d в %02d:%02d", day, month, year, hours, minutes);
        } else if (secondsDiff >= 604800) {
            long weeks = secondsDiff / 604800;
            return weeks == 1 ? "1 неделю назад" : weeks + " недели назад";
        } else if (secondsDiff >= 86400) {
            long days = secondsDiff / 86400;
            return days == 1 ? "1 день назад" : days <= 4 ? days + " дня назад" : days + " дней назад";
        } else if (secondsDiff >= 3600) {
            long hours = secondsDiff / 3600;
            return hours == 1 ? "1 час назад" : hours <= 4 ? hours + " часа назад" : hours + " часов назад";
        } else if (secondsDiff >= 60) {
            long minutes = secondsDiff / 60;
            return minutes == 1 ? "1 минуту назад" : minutes <= 4 ? minutes + " минуты назад" : minutes + " минут назад";
        } else {
            return secondsDiff == 1 ? "1 секунду назад" : secondsDiff <= 4 ? secondsDiff + " секунды назад" : secondsDiff + " секунд назад";
        }
    }
}
