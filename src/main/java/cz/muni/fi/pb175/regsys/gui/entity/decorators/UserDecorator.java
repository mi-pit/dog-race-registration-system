package cz.muni.fi.pb175.regsys.gui.entity.decorators;

import cz.muni.fi.pb175.regsys.model.User;

import java.time.format.DateTimeFormatter;

public class UserDecorator extends Decorator {
    public UserDecorator(User user) {
        super(new String[][]{
                {"Jméno", user.getName()},
                {"Datum registrace", user.getRegistrationDate().format(DateTimeFormatter.ISO_DATE)}
        });
    }
}
