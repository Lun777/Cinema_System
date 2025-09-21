package com.server.utility.cases;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.AreaBreak;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.AreaBreakType;
import com.itextpdf.layout.properties.TextAlignment;
import com.server.enums.ResponseStatus;
import com.server.schemas.Ticket;
import com.server.utility.Request;
import com.server.utility.Response;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

public class TicketFormer {
    public void printTicket(Gson gson, Request request, Response response) {
        try {
            Ticket ticket = gson.fromJson(request.getRequestMessage(), Ticket.class);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(byteArrayOutputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            String fontPath = "D:\\Учёба\\3 курс\\5 сем\\Курсовая ПСП\\fonts\\ARIAL.TTF";
            PdfFont font = PdfFontFactory.createFont(fontPath);
            document.setFont(font);

            document.add(new Paragraph("Билет на фильм")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(16)
                    .setBold());

            document.add(new Paragraph("Жанр: " + ticket.getSeance().getMovie().getGenre().getGenreName())
                    .setTextAlignment(TextAlignment.LEFT));
            document.add(new Paragraph("Начало: " + localDateTimeToString(ticket.getSeance().getStartTime()))
                    .setTextAlignment(TextAlignment.LEFT));
            document.add(new Paragraph("Конец: " + localDateTimeToString(ticket.getSeance().getEndTime()))
                    .setTextAlignment(TextAlignment.LEFT));

            document.add(new Paragraph("Кинозал: " + ticket.getSeance().getCinemaRoom().getCinemaRoomName())
                    .setTextAlignment(TextAlignment.LEFT));
            document.add(new Paragraph("Ряд: " + (Character.getNumericValue(ticket.getSeat().getRow()) - 9) + ", Место: " + ticket.getSeat().getSeatNumber())
                    .setTextAlignment(TextAlignment.LEFT));

            document.add(new Paragraph("Время покупки: " + localDateTimeToString(ticket.getPurchaseTime()))
                    .setTextAlignment(TextAlignment.LEFT));

            document.add(new Paragraph("Цена: " + String.format("%.2f BYN", ticket.getSeance().getPrice()))
                    .setTextAlignment(TextAlignment.LEFT));

            document.close();

            response.setResponseStatus(ResponseStatus.OK);
            response.setResponseMessage(Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray()));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Ошибка при сохранении билета.");
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage("Не удалось получить билет");
        }
    }

    public String localDateTimeToString(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        String formattedDateTime = dateTime.format(formatter);
        return formattedDateTime;
    }
}
