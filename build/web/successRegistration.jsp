<%-- 
    Document   : successRegistration
    Created on : 27.05.2012, 0:47:17
    Author     : DIma
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Страница подтверждения успешной регистрации посетителя</title>
    </head>
    <body>
    <h1>Регистрация посетителя успешно завершена</h1>
   <jsp:useBean id="user" class="Login.User" scope="application"/>
   Пользователь: <%= user.getUser()%><br>
   Email: <%= user.getEmail()%><br>
   Телефон: <%= user.getPhone()%><br>
   Уровень допуска: Гость<br>(для изменения уровня доступа обратитесь к администратору)<br>
   Зарегистрирован.<br><br>
   <a href="login.jsp">Войти в систему</a>
    </body>
</html>
