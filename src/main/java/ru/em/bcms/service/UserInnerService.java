package ru.em.bcms.service;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.server.ServerWebExchange;
import ru.em.bcms.model.entity.user.User;

public interface UserInnerService {

    User getById(long id);

    User getByUsername(String username);

    Long getUserIdFromContext(HttpServletRequest exchange);
}
