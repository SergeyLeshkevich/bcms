package ru.em.bcms.service;


import ru.em.bcms.model.entity.user.User;

public interface UserInnerService {

    User getById(long id);

    User getByUsername(String username);
}
