package com.server.utility.gson;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.annotations.Expose;
import com.server.schemas.Seance;
import com.server.schemas.SeatReservation;
import com.server.schemas.Ticket;

public class SerializeExclusionStrategy implements ExclusionStrategy {
    private boolean includeSeance = false;
    private boolean includeMovie = false;

    public void setIncludeSeance(boolean includeSeance) {
        this.includeSeance = includeSeance;
    }

    public void setIncludeMovie(boolean includeMovie) {
        this.includeMovie = includeMovie;
    }

    @Override
    public boolean shouldSkipField(FieldAttributes fieldAttributes) {
        if ("seance".equals(fieldAttributes.getName()) && (fieldAttributes.getDeclaringClass().equals(SeatReservation.class) || fieldAttributes.getDeclaringClass().equals(Ticket.class)) && includeSeance) {
            return false;
        }
        if ("movie".equals(fieldAttributes.getName()) && fieldAttributes.getDeclaringClass().equals(Seance.class) && includeMovie) {
            return false;
        }

        final Expose expose = fieldAttributes.getAnnotation(Expose.class);
        return expose != null && !expose.serialize();
    }

    @Override
    public boolean shouldSkipClass(Class<?> aClass) {
        return false;
    }
}