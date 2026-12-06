package hotelhub.model;

import hotelhub.error.InvalidEmailException;

import java.util.regex.Pattern;

public record Email(String value) {
    private static final int MAX_ADDRESS_LENGTH = 254;
    private static final int MAX_LOCAL_PART_LENGTH = 64;
    private static final Pattern ADDRESS = Pattern.compile(
            "[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*"
                    + "@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}");

    public Email {
        if (value == null || value.length() > MAX_ADDRESS_LENGTH || value.indexOf('@') > MAX_LOCAL_PART_LENGTH
                || !ADDRESS.matcher(value).matches()) {
            throw new InvalidEmailException("Invalid email address.");
        }
    }
}
