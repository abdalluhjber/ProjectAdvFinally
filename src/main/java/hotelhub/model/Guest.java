package hotelhub.model;

import hotelhub.error.InvalidBookingException;

import java.util.Optional;

public record Guest(String name, Email email, Optional<String> phone, Membership membership) {
    public Guest {
        if (name == null || name.isBlank() || email == null || membership == null || phone == null) {
            throw new InvalidBookingException("Guest name, email and membership are required.");
        }
        name = name.strip();
        phone = phone.map(String::strip).filter(number -> !number.isEmpty());
    }
}
