package cz.muni.fi.pb175.regsys.gui.entity.decorators;

import cz.muni.fi.pb175.regsys.model.User;

public class UserDecorator extends Decorator {
    public UserDecorator(User user) {
        super(new String[][]{
                {"Jméno", user.getName()},
        });
    }
}
